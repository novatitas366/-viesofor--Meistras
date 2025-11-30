package com.trafficgrid.input;

import com.trafficgrid.Config;
import com.trafficgrid.controller.TrafficLightController;
import com.trafficgrid.model.Direction;
import com.trafficgrid.model.GameState;
import com.trafficgrid.model.Grid;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public class InputHandler {
    private final InputCallbacks callbacks;

    public InputHandler(InputCallbacks callbacks) {
        this.callbacks = callbacks;
    }

    public void handleKeyPress(KeyEvent event, GameState gameState, TrafficLightController lightController) {
        KeyCode code = event.getCode();

        if (gameState == GameState.START && code == KeyCode.SPACE) {
            callbacks.onNewGame();
            return;
        }

        if ((gameState == GameState.WON || gameState == GameState.LOST) && code == KeyCode.N) {
            callbacks.onNewGame();
            return;
        }

        if (gameState == GameState.PLAYING || gameState == GameState.PAUSED) {
            handleGameplayKeys(code, lightController);
        }
    }

    public void handleMouseClick(MouseEvent event, GameState gameState, Grid grid,
                                  TrafficLightController lightController) {
        if (gameState != GameState.PLAYING && gameState != GameState.PAUSED) {
            return;
        }

        int gridX = (int) (event.getX() / Config.CELL_SIZE);
        int gridY = (int) (event.getY() / Config.CELL_SIZE);
        int centerX = grid.getWidth() / 2;
        int centerY = grid.getHeight() / 2;
        int offset = 3;

        if (gridY == centerY + offset && Math.abs(gridX - centerX) <= 1) {
            toggleNorthSouthLights(lightController);
        } else if (gridY == centerY - offset && Math.abs(gridX - centerX) <= 1) {
            toggleNorthSouthLights(lightController);
        } else if (gridX == centerX - offset && Math.abs(gridY - centerY) <= 1) {
            toggleEastWestLights(lightController);
        } else if (gridX == centerX + offset && Math.abs(gridY - centerY) <= 1) {
            toggleEastWestLights(lightController);
        }
    }

    private void handleGameplayKeys(KeyCode code, TrafficLightController lightController) {
        switch (code) {
            case DIGIT1 -> toggleNorthSouthLights(lightController);
            case DIGIT2 -> toggleEastWestLights(lightController);
            case C -> callbacks.onSwitchController();
            case P -> callbacks.onTogglePause();
            case N -> callbacks.onNewGame();
        }
    }

    private void toggleNorthSouthLights(TrafficLightController lightController) {
        lightController.handleManualToggle(Direction.NORTH);
        lightController.handleManualToggle(Direction.SOUTH);
    }

    private void toggleEastWestLights(TrafficLightController lightController) {
        lightController.handleManualToggle(Direction.EAST);
        lightController.handleManualToggle(Direction.WEST);
    }

    public interface InputCallbacks {
        void onNewGame();
        void onTogglePause();
        void onSwitchController();
    }
}
