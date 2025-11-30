package com.trafficgrid;

import com.trafficgrid.controller.*;
import com.trafficgrid.input.InputHandler;
import com.trafficgrid.loop.GameLoopManager;
import com.trafficgrid.model.*;
import com.trafficgrid.state.GameStateInitializer;
import com.trafficgrid.system.*;
import com.trafficgrid.ui.GameRenderer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;

import java.util.*;

public class GameController implements InputHandler.InputCallbacks, GameLoopManager.GameLoopCallbacks {
    private Grid grid;
    private List<Vehicle> vehicles;
    private Map<Direction, TrafficLight> trafficLights;
    private GameState gameState;

    private List<GameSystem> gameSystems;

    private CollisionSystem collisionSystem;
    private CongestionSystem congestionSystem;

    private TrafficLightController lightController;
    private TrafficLightController[] availableControllers;
    private int currentControllerIndex;

    private final GameRenderer renderer;
    private final InputHandler inputHandler;
    private final GameLoopManager gameLoopManager;

    private double gameTime;
    private int vehiclesPassed;
    private String lossReason;

    public GameController(Canvas canvas, Scene scene) {
        this.renderer = new GameRenderer(canvas.getGraphicsContext2D());
        this.inputHandler = new InputHandler(this);
        this.gameLoopManager = new GameLoopManager(this);
        this.gameState = GameState.START;
        this.lossReason = "";

        scene.setOnKeyPressed(event -> inputHandler.handleKeyPress(event, gameState, lightController));
        canvas.setOnMouseClicked(event -> inputHandler.handleMouseClick(event, gameState, grid, lightController));
    }

    public void start() {
        gameLoopManager.start();
    }

    public void stop() {
        gameLoopManager.stop();
    }

    private void initializeGame() {
        GameStateInitializer.InitializedState state = GameStateInitializer.initializeGame();

        this.grid = state.grid;
        this.vehicles = state.vehicles;
        this.trafficLights = state.trafficLights;
        this.gameSystems = state.gameSystems;
        this.collisionSystem = state.collisionSystem;
        this.congestionSystem = state.congestionSystem;
        this.availableControllers = state.availableControllers;
        this.lightController = state.initialController;
        this.currentControllerIndex = 0;

        gameTime = 0.0;
        vehiclesPassed = 0;
        lossReason = "";
        gameState = GameState.PLAYING;
    }

    @Override
    public GameState getCurrentState() {
        return gameState;
    }

    @Override
    public TrafficLightController getLightController() {
        return lightController;
    }

    @Override
    public List<GameSystem> getGameSystems() {
        return gameSystems;
    }

    @Override
    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    @Override
    public CollisionSystem getCollisionSystem() {
        return collisionSystem;
    }

    @Override
    public CongestionSystem getCongestionSystem() {
        return congestionSystem;
    }

    @Override
    public double getGameTime() {
        return gameTime;
    }

    @Override
    public void updateGameTime(double dt) {
        gameTime += dt;
    }

    @Override
    public void onVehiclesPassed(int count) {
        vehiclesPassed += count;
    }

    @Override
    public void onGameWon() {
        gameState = GameState.WON;
    }

    @Override
    public void onGameLost(String reason) {
        gameState = GameState.LOST;
        lossReason = reason;
    }

    @Override
    public void onRender() {
        render();
    }

    private void render() {
        switch (gameState) {
            case START -> renderer.renderStartScreen();
            case PLAYING, PAUSED -> renderer.render(grid, vehicles, trafficLights, gameState, gameTime,
                    congestionSystem.getMaxQueueLength(), congestionSystem.getAverageWaitTime(),
                    vehiclesPassed, lightController.getName());
            case WON -> renderer.renderGameOver(true, gameTime, vehiclesPassed, "");
            case LOST -> renderer.renderGameOver(false, gameTime, vehiclesPassed, lossReason);
        }
    }

    @Override
    public void onNewGame() {
        initializeGame();
    }

    @Override
    public void onTogglePause() {
        togglePause();
    }

    @Override
    public void onSwitchController() {
        switchController();
    }

    private void switchController() {
        currentControllerIndex = (currentControllerIndex + 1) % availableControllers.length;
        lightController = availableControllers[currentControllerIndex];
        lightController.reset();

        System.out.println("Switched to " + lightController.getName() + " controller");
    }

    private void togglePause() {
        gameState = (gameState == GameState.PLAYING) ? GameState.PAUSED : GameState.PLAYING;
    }
}
