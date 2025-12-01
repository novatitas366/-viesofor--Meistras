package com.trafficgrid.loop;

import com.trafficgrid.Config;
import com.trafficgrid.controller.TrafficLightController;
import com.trafficgrid.model.GameState;
import com.trafficgrid.model.Vehicle;
import com.trafficgrid.system.*;
import javafx.animation.AnimationTimer;

import java.util.List;

public class GameLoopManager {
    private final GameLoopCallbacks callbacks;

    private AnimationTimer gameLoop;
    private long lastFrameTime;
    private double accumulator;

    public GameLoopManager(GameLoopCallbacks callbacks) {
        this.callbacks = callbacks;
    }

    public void start() {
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
                callbacks.onRender();
            }
        };

        gameLoop.start();
    }

    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }

    private void update(double dt) {
        GameState state = callbacks.getCurrentState();

        if (state == GameState.START || state == GameState.PAUSED ||
            state == GameState.WON || state == GameState.LOST) {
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
        callbacks.updateGameTime(dt);

        updateGameLogic(dt);

        if (checkFailureConditions()) {
            return;
        }

        cleanupExitedVehicles();
        checkWinCondition();
    }

    private void updateGameLogic(double dt) {
        TrafficLightController lightController = callbacks.getLightController();
        CongestionSystem congestionSystem = callbacks.getCongestionSystem();
        List<GameSystem> gameSystems = callbacks.getGameSystems();
        List<Vehicle> vehicles = callbacks.getVehicles();

        lightController.update(dt, congestionSystem);

        for (GameSystem system : gameSystems) {
            system.update(vehicles, dt);
        }
    }

    private boolean checkFailureConditions() {
        CollisionSystem collisionSystem = callbacks.getCollisionSystem();
        CongestionSystem congestionSystem = callbacks.getCongestionSystem();

        if (collisionSystem.isCollisionDetected()) {
            callbacks.onGameLost(collisionSystem.getCollisionReason());
            return true;
        }

        if (congestionSystem.isCongestionFailure()) {
            callbacks.onGameLost(congestionSystem.getFailureReason());
            return true;
        }

        return false;
    }

    private void cleanupExitedVehicles() {
        List<Vehicle> vehicles = callbacks.getVehicles();
        int beforeCount = vehicles.size();
        vehicles.removeIf(Vehicle::hasExited);
        int afterCount = vehicles.size();
        callbacks.onVehiclesPassed(beforeCount - afterCount);
    }

    private void checkWinCondition() {
        if (callbacks.getGameTime() >= Config.TARGET_SURVIVE_TIME) {
            callbacks.onGameWon();
        }
    }

    public interface GameLoopCallbacks {
        GameState getCurrentState();
        TrafficLightController getLightController();
        List<GameSystem> getGameSystems();
        List<Vehicle> getVehicles();
        CollisionSystem getCollisionSystem();
        CongestionSystem getCongestionSystem();
        double getGameTime();

        void updateGameTime(double dt);
        void onVehiclesPassed(int count);
        void onGameWon();
        void onGameLost(String reason);
        void onRender();
    }
}
