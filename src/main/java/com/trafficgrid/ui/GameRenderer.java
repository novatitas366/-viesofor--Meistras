package com.trafficgrid.ui;

import com.trafficgrid.Config;
import com.trafficgrid.model.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.List;
import java.util.Map;

public class GameRenderer {
    private final GraphicsContext gc;

    public GameRenderer(GraphicsContext gc) {
        this.gc = gc;
    }

    public void render(Grid grid, List<Vehicle> vehicles, Map<Direction, TrafficLight> lights,
                       GameState state, double gameTime, int maxQueue, double avgWait, int vehiclesPassed) {
        gc.setFill(Color.gray(0.2));
        gc.fillRect(0, 0, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);

        drawGrid(grid);

        drawLights(lights, grid);

        drawVehicles(vehicles);

        drawHUD(state, gameTime, maxQueue, avgWait, vehiclesPassed);
    }

    private void drawGrid(Grid grid) {
        for (int y = 0; y < grid.getHeight(); y++) {
            for (int x = 0; x < grid.getWidth(); x++) {
                Cell cell = grid.getCell(x, y);
                if (cell == null) {
                    continue;
                }

                int px = x * Config.CELL_SIZE;
                int py = y * Config.CELL_SIZE;

                Color color = switch (cell.getType()) {
                    case SIDEWALK -> Color.gray(0.3);
                    case ROAD -> Color.gray(0.5);
                    case STOP_LINE -> Color.YELLOW;
                    case INTERSECTION -> Color.gray(0.6);
                };

                gc.setFill(color);
                gc.fillRect(px, py, Config.CELL_SIZE, Config.CELL_SIZE);

                gc.setStroke(Color.gray(0.25));
                gc.strokeRect(px, py, Config.CELL_SIZE, Config.CELL_SIZE);
            }
        }
    }

    private void drawLights(Map<Direction, TrafficLight> lights, Grid grid) {
        int centerX = grid.getWidth() / 2;
        int centerY = grid.getHeight() / 2;
        int offset = 3;

        for (Map.Entry<Direction, TrafficLight> entry : lights.entrySet()) {
            Direction dir = entry.getKey();
            TrafficLight light = entry.getValue();

            int lx = centerX;
            int ly = centerY;

            switch (dir) {
                case NORTH -> ly = centerY + offset;
                case SOUTH -> ly = centerY - offset;
                case EAST -> lx = centerX - offset;
                case WEST -> lx = centerX + offset;
            }

            int px = lx * Config.CELL_SIZE + Config.CELL_SIZE / 2;
            int py = ly * Config.CELL_SIZE + Config.CELL_SIZE / 2;

            Color lightColor = switch (light.getPhase()) {
                case GREEN -> Color.GREEN;
                case YELLOW -> Color.YELLOW;
                case RED -> Color.RED;
            };

            gc.setFill(lightColor);
            gc.fillOval(px - 5, py - 5, 10, 10);
            gc.setStroke(Color.BLACK);
            gc.strokeOval(px - 5, py - 5, 10, 10);
        }
    }

    private void drawVehicles(List<Vehicle> vehicles) {
        for (Vehicle v : vehicles) {
            if (v.hasExited()) {
                continue;
            }

            gc.setFill(Color.CYAN);

            int px = v.getX() * Config.CELL_SIZE;
            int py = v.getY() * Config.CELL_SIZE;
            int size = Config.CELL_SIZE - 4;
            gc.fillRect(px + 2, py + 2, size, size);

            gc.setFill(Color.DARKBLUE);
            int cx = px + Config.CELL_SIZE / 2;
            int cy = py + Config.CELL_SIZE / 2;
            int arrowSize = 3;

            switch (v.getDirection()) {
                case NORTH -> gc.fillPolygon(
                        new double[]{cx, cx - arrowSize, cx + arrowSize},
                        new double[]{cy - arrowSize, cy + arrowSize, cy + arrowSize},
                        3
                );
                case SOUTH -> gc.fillPolygon(
                        new double[]{cx, cx - arrowSize, cx + arrowSize},
                        new double[]{cy + arrowSize, cy - arrowSize, cy - arrowSize},
                        3
                );
                case EAST -> gc.fillPolygon(
                        new double[]{cx + arrowSize, cx - arrowSize, cx - arrowSize},
                        new double[]{cy, cy - arrowSize, cy + arrowSize},
                        3
                );
                case WEST -> gc.fillPolygon(
                        new double[]{cx - arrowSize, cx + arrowSize, cx + arrowSize},
                        new double[]{cy, cy - arrowSize, cy + arrowSize},
                        3
                );
            }
        }
    }

    private void drawHUD(GameState state, double gameTime, int maxQueue, double avgWait, int vehiclesPassed) {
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

        gc.fillText(timeStr, 10, hudY);
        gc.fillText(queueStr, 10, hudY + 20);
        gc.fillText(waitStr, 10, hudY + 40);
        gc.fillText(passedStr, 10, hudY + 60);
        gc.fillText(stateStr, 300, hudY);

        if (maxQueue > Config.MAX_QUEUE_LENGTH) {
            gc.setFill(Color.RED);
            gc.setFont(Font.font("Monospaced", 12));
            gc.fillText("!! CONGESTION WARNING !!", 10, hudY + 80);
            gc.setFill(Color.WHITE);
        }

        if (state == GameState.PLAYING || state == GameState.PAUSED) {
            gc.setFont(Font.font("Monospaced", 10));
            gc.fillText("Controls: 1=Cycle N-S, 2=Cycle E-W, Click lights, P=Pause, N=Restart", 250, hudY + 20);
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

        gc.setFont(Font.font("Monospaced", 14));
        gc.fillText("Controls:", 100, 280);
        gc.fillText("  1 - Cycle North-South lights", 100, 300);
        gc.fillText("  2 - Cycle East-West lights", 100, 320);
        gc.fillText("  Click on lights to cycle them", 100, 340);
        gc.fillText("  P - Pause/Resume", 100, 360);
        gc.fillText("  N - Restart game", 100, 380);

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

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", 18));
        gc.fillText("Press N to restart", Config.WINDOW_WIDTH / 2 - 90, Config.WINDOW_HEIGHT - 80);
    }
}
