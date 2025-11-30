package com.trafficgrid.ui;

import com.trafficgrid.Config;
import com.trafficgrid.model.Vehicle;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class VehicleRenderer {
    private final GraphicsContext gc;

    public VehicleRenderer(GraphicsContext gc) {
        this.gc = gc;
    }

    public void render(List<Vehicle> vehicles) {
        for (Vehicle v : vehicles) {
            if (v.hasExited()) {
                continue;
            }

            gc.setFill(Color.CYAN);
            int px = v.getX() * Config.CELL_SIZE;
            int py = v.getY() * Config.CELL_SIZE;
            int size = Config.CELL_SIZE - 4;
            gc.fillRect(px + 2, py + 2, size, size);

            drawDirectionArrow(v, px, py);
        }
    }

    private void drawDirectionArrow(Vehicle v, int px, int py) {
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
