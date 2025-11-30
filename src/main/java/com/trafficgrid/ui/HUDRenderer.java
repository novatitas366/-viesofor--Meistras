package com.trafficgrid.ui;

import com.trafficgrid.Config;
import com.trafficgrid.model.GameState;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class HUDRenderer {
    private final GraphicsContext gc;

    public HUDRenderer(GraphicsContext gc) {
        this.gc = gc;
    }

    public void renderHUD(GameState state, double gameTime, int maxQueue, double avgWait,
                         int vehiclesPassed, String controllerName) {
        int hudY = Config.GRID_HEIGHT * Config.CELL_SIZE + 10;

        gc.setFill(Color.gray(0.15));
        gc.fillRect(0, Config.GRID_HEIGHT * Config.CELL_SIZE, Config.WINDOW_WIDTH, 100);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", 14));

        String timeStr = String.format("Time: %.1f / %.0f s", gameTime, Config.TARGET_SURVIVE_TIME);
        String queueStr = String.format("Max Queue: %d / %d", maxQueue, Config.MAX_QUEUE_LENGTH);
        String waitStr = String.format("Avg Wait: %.1f / %.0f s", avgWait, Config.MAX_AVERAGE_WAIT);
        String passedStr = "Vehicles Passed: " + vehiclesPassed;
        String stateStr = "State: " + state;
        String controllerStr = "Controller: " + controllerName;

        gc.fillText(timeStr, 10, hudY);
        gc.fillText(queueStr, 10, hudY + 20);
        gc.fillText(waitStr, 10, hudY + 40);
        gc.fillText(passedStr, 10, hudY + 60);
        gc.fillText(stateStr, 300, hudY);
        gc.fillText(controllerStr, 300, hudY + 40);

        if (maxQueue > Config.MAX_QUEUE_LENGTH) {
            gc.setFill(Color.RED);
            gc.setFont(Font.font("Monospaced", 12));
            gc.fillText("!! CONGESTION WARNING !!", 10, hudY + 80);
            gc.setFill(Color.WHITE);
        }

        if (state == GameState.PLAYING || state == GameState.PAUSED) {
            gc.setFont(Font.font("Monospaced", 10));
            gc.fillText("Controls: 1=N-S, 2=E-W, C=Switch Controller, P=Pause, N=Restart", 230, hudY + 20);
        }
    }

    public void renderStartScreen() {
        gc.setFill(Color.gray(0.1));
        gc.fillRect(0, 0, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", 32));
        gc.fillText("TRAFFICGRID", Config.WINDOW_WIDTH / 2 - 120, 150);

        gc.setFont(Font.font("Monospaced", 16));
        gc.fillText("Control the traffic lights to prevent crashes", Config.WINDOW_WIDTH / 2 - 200, 200);
        gc.fillText("and congestion for " + (int) Config.TARGET_SURVIVE_TIME + " seconds!", Config.WINDOW_WIDTH / 2 - 150, 220);

        renderControls();

        gc.setFont(Font.font("Monospaced", 12));
        gc.fillText("Prevent T-bone crashes for " + (int)Config.TARGET_SURVIVE_TIME + " seconds!", 100, 420);

        gc.setFont(Font.font("Monospaced", 16));
        gc.fillText("Press SPACE to start", Config.WINDOW_WIDTH / 2 - 100, Config.WINDOW_HEIGHT - 100);
    }

    public void renderGameOver(boolean won, double finalTime, int vehiclesPassed, String reason) {
        gc.setFill(Color.gray(0.1, 0.8));
        gc.fillRect(0, 0, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);

        gc.setFill(won ? Color.GREEN : Color.RED);
        gc.setFont(Font.font("Monospaced", 48));
        String title = won ? "YOU WON!" : "GAME OVER";
        gc.fillText(title, Config.WINDOW_WIDTH / 2 - 120, 150);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", 16));
        gc.fillText("Time survived: " + String.format("%.1f", finalTime) + " seconds", 150, 230);
        gc.fillText("Vehicles passed: " + vehiclesPassed, 150, 260);

        if (!won && !reason.isEmpty()) {
            renderFailureReason(reason);
        }

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", 18));
        gc.fillText("Press N to restart", Config.WINDOW_WIDTH / 2 - 90, Config.WINDOW_HEIGHT - 80);
    }

    private void renderControls() {
        gc.setFont(Font.font("Monospaced", 14));
        gc.fillText("Controls:", 100, 280);
        gc.fillText("  1 - Cycle North-South lights", 100, 300);
        gc.fillText("  2 - Cycle East-West lights", 100, 320);
        gc.fillText("  Click on lights to cycle them", 100, 340);
        gc.fillText("  P - Pause/Resume", 100, 360);
        gc.fillText("  N - Restart game", 100, 380);
    }

    private void renderFailureReason(String reason) {
        gc.setFill(Color.ORANGE);
        gc.setFont(Font.font("Monospaced", 14));

        String prefix = "Reason: ";

        if (reason.length() > 50) {
            gc.fillText(prefix, 50, 310);
            gc.fillText(reason, 50, 330);
        } else {
            gc.fillText(prefix + reason, 50, 310);
        }
    }
}
