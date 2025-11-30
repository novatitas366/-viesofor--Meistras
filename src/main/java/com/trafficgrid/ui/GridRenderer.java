package com.trafficgrid.ui;

import com.trafficgrid.Config;
import com.trafficgrid.model.Cell;
import com.trafficgrid.model.Grid;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class GridRenderer {
    private final GraphicsContext gc;

    public GridRenderer(GraphicsContext gc) {
        this.gc = gc;
    }

    public void render(Grid grid) {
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
}
