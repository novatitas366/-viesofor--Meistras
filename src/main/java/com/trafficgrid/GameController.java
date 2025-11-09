package com.trafficgrid;

import com.trafficgrid.model.*;
import com.trafficgrid.system.*;
import com.trafficgrid.ui.GameRenderer;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

import java.util.*;

public class GameController {
    private Grid grid;
    private List<Vehicle> vehicles;
    private Map<Direction, TrafficLight> trafficLights;
    private GameState gameState;

    private SpawnSystem spawnSystem;
    private MovementSystem movementSystem;
    private CollisionSystem collisionSystem;
    private CongestionSystem congestionSystem;

    private final GameRenderer renderer;
    private final Canvas canvas;
    private final Scene scene;

    private AnimationTimer gameLoop;
    private long lastFrameTime;
    private double accumulator;

    private double gameTime;
    private int vehiclesPassed;
    private String lossReason;

    public GameController(Canvas canvas, Scene scene) {
        this.canvas = canvas;
        this.scene = scene;
        this.renderer = new GameRenderer(canvas.getGraphicsContext2D());
        this.gameState = GameState.START;
        this.lossReason = "";

        setupInputHandlers();
    }

    public void start() {
        startGameLoop();
    }

    private void initializeGame() {
        grid = new Grid(Config.GRID_WIDTH, Config.GRID_HEIGHT);
        vehicles = new ArrayList<>();
        trafficLights = new HashMap<>();

        for (Direction dir : Direction.values()) {
            trafficLights.put(dir, new TrafficLight(dir));
        }

        trafficLights.get(Direction.NORTH).setPhase(LightPhase.GREEN);
        trafficLights.get(Direction.SOUTH).setPhase(LightPhase.GREEN);
        trafficLights.get(Direction.EAST).setPhase(LightPhase.RED);
        trafficLights.get(Direction.WEST).setPhase(LightPhase.RED);

        spawnSystem = new SpawnSystem(grid);
        movementSystem = new MovementSystem(grid, trafficLights);
        collisionSystem = new CollisionSystem();
        congestionSystem = new CongestionSystem(grid);

        gameTime = 0.0;
        vehiclesPassed = 0;
        lossReason = "";

        gameState = GameState.PLAYING;
    }

    private void startGameLoop() {
        lastFrameTime = System.nanoTime();
        accumulator = 0.0;

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double dt = (now - lastFrameTime) / 1_000_000_000.0;
                lastFrameTime = now;

                if (dt > 0.25) {
                    dt = 0.25;
                }

                update(dt);
                render();
            }
        };

        gameLoop.start();
    }

    private void update(double dt) {
        if (gameState == GameState.START) {
            return;
        }

        if (gameState == GameState.PAUSED) {
            return;
        }

        if (gameState == GameState.WON || gameState == GameState.LOST) {
            return;
        }

        accumulator += dt;
        int steps = 0;
        while (accumulator >= Config.LOGIC_DT && steps < 5) {
            fixedUpdate(Config.LOGIC_DT);
            accumulator -= Config.LOGIC_DT;
            steps++;
        }
    }

    private void fixedUpdate(double dt) {
        gameTime += dt;

        spawnSystem.update(dt, vehicles);

        movementSystem.computeIntents(vehicles, dt);
        movementSystem.resolveAndCommit(vehicles, dt);

        collisionSystem.checkCollisions(vehicles);
        if (collisionSystem.isCollisionDetected()) {
            gameState = GameState.LOST;
            lossReason = collisionSystem.getCollisionReason();
            return;
        }

        congestionSystem.update(vehicles, dt);
        if (congestionSystem.isCongestionFailure()) {
            gameState = GameState.LOST;
            lossReason = congestionSystem.getFailureReason();
            return;
        }

        int beforeCount = vehicles.size();
        vehicles.removeIf(Vehicle::hasExited);
        int afterCount = vehicles.size();
        vehiclesPassed += (beforeCount - afterCount);

        if (gameTime >= Config.TARGET_SURVIVE_TIME) {
            gameState = GameState.WON;
        }
    }

    private void render() {
        switch (gameState) {
            case START -> renderer.renderStartScreen();
            case PLAYING, PAUSED -> renderer.render(
                    grid, vehicles, trafficLights, gameState,
                    gameTime, congestionSystem.getMaxQueueLength(),
                    congestionSystem.getAverageWaitTime(), vehiclesPassed
            );
            case WON -> renderer.renderGameOver(true, gameTime, vehiclesPassed, "");
            case LOST -> renderer.renderGameOver(false, gameTime, vehiclesPassed, lossReason);
        }
    }

    private void setupInputHandlers() {
        scene.setOnKeyPressed(this::handleKeyPress);
        canvas.setOnMouseClicked(this::handleMouseClick);
    }

    private void handleKeyPress(KeyEvent event) {
        KeyCode code = event.getCode();

        if (gameState == GameState.START && code == KeyCode.SPACE) {
            initializeGame();
            return;
        }

        if ((gameState == GameState.WON || gameState == GameState.LOST) && code == KeyCode.N) {
            initializeGame();
            return;
        }

        if (gameState == GameState.PLAYING || gameState == GameState.PAUSED) {
            switch (code) {
                case DIGIT1 -> {
                    cycleLightPhase(Direction.NORTH);
                    cycleLightPhase(Direction.SOUTH);
                }
                case DIGIT2 -> {
                    cycleLightPhase(Direction.EAST);
                    cycleLightPhase(Direction.WEST);
                }

                case P -> togglePause();
                case N -> initializeGame();
            }
        }
    }

    private void handleMouseClick(MouseEvent event) {
        if (gameState != GameState.PLAYING && gameState != GameState.PAUSED) {
            return;
        }

        int gridX = (int) (event.getX() / Config.CELL_SIZE);
        int gridY = (int) (event.getY() / Config.CELL_SIZE);
        int centerX = grid.getWidth() / 2;
        int centerY = grid.getHeight() / 2;
        int offset = 3;

        if (gridY == centerY + offset && Math.abs(gridX - centerX) <= 1) {
            cycleLightPhase(Direction.NORTH);
            cycleLightPhase(Direction.SOUTH);
        } else if (gridY == centerY - offset && Math.abs(gridX - centerX) <= 1) {
            cycleLightPhase(Direction.NORTH);
            cycleLightPhase(Direction.SOUTH);
        } else if (gridX == centerX - offset && Math.abs(gridY - centerY) <= 1) {
            cycleLightPhase(Direction.EAST);
            cycleLightPhase(Direction.WEST);
        } else if (gridX == centerX + offset && Math.abs(gridY - centerY) <= 1) {
            cycleLightPhase(Direction.EAST);
            cycleLightPhase(Direction.WEST);
        }
    }

    private void cycleLightPhase(Direction direction) {
        TrafficLight light = trafficLights.get(direction);
        LightPhase currentPhase = light.getPhase();

        LightPhase nextPhase = switch (currentPhase) {
            case RED -> LightPhase.GREEN;
            case YELLOW -> LightPhase.RED;
            case GREEN -> LightPhase.YELLOW;
        };

        light.setPhase(nextPhase);
    }

    private void togglePause() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
        }
    }

    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }
}
