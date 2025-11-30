package com.trafficgrid.ui;

import com.trafficgrid.Config;
import com.trafficgrid.model.Direction;
import com.trafficgrid.model.Grid;
import com.trafficgrid.model.TrafficLight;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.Map;

public class TrafficLightRenderer {
    private static final int LIGHT_OFFSET = 3;
    private static final int LIGHT_RADIUS = 5;

    private final GraphicsContext gc;

    public TrafficLightRenderer(GraphicsContext gc) {
        this.gc = gc;
    }

    public void render(Map<Direction, TrafficLight> lights, Grid grid) {
        int centerX = grid.getWidth() / 2;
        int centerY = grid.getHeight() / 2;

        for (Map.Entry<Direction, TrafficLight> entry : lights.entrySet()) {
            Direction dir = entry.getKey();
            TrafficLight light = entry.getValue();

            int[] position = calculateLightPosition(centerX, centerY, dir);
            Color color = getLightColor(light);

            drawLight(position[0], position[1], color);
        }
    }

    private int[] calculateLightPosition(int centerX, int centerY, Direction dir) {
        int lx = centerX;
        int ly = centerY;

        switch (dir) {
            case NORTH -> ly = centerY + LIGHT_OFFSET;
            case SOUTH -> ly = centerY - LIGHT_OFFSET;
            case EAST -> lx = centerX - LIGHT_OFFSET;
            case WEST -> lx = centerX + LIGHT_OFFSET;
        }

        int px = lx * Config.CELL_SIZE + Config.CELL_SIZE / 2;
        int py = ly * Config.CELL_SIZE + Config.CELL_SIZE / 2;

        return new int[]{px, py};
    }

    private Color getLightColor(TrafficLight light) {
        return switch (light.getPhase()) {
            case GREEN -> Color.GREEN;
            case YELLOW -> Color.YELLOW;
            case RED -> Color.RED;
        };
    }

    private void drawLight(int px, int py, Color color) {
        gc.setFill(color);
        gc.fillOval(px - LIGHT_RADIUS, py - LIGHT_RADIUS, LIGHT_RADIUS * 2, LIGHT_RADIUS * 2);
        gc.setStroke(Color.BLACK);
        gc.strokeOval(px - LIGHT_RADIUS, py - LIGHT_RADIUS, LIGHT_RADIUS * 2, LIGHT_RADIUS * 2);
    }
}
