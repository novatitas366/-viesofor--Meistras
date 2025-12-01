package com.trafficgrid.model;

public class Grid {
    private static final int INTERSECTION_SIZE = 5;
    private static final int LANE_WIDTH = 2;
    private static final int SPAWN_EDGE_OFFSET = 3;

    private final Cell[][] cells;
    private final int width;
    private final int height;

    public Grid(int width, int height) {
        this.width = width;
        this.height = height;
        this.cells = new Cell[height][width];
        initializeCells();
    }

    private void initializeCells() {
        int centerX = width / 2;
        int centerY = height / 2;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells[y][x] = new Cell(x, y, determineCellType(x, y, centerX, centerY));
            }
        }
    }

    private CellType determineCellType(int x, int y, int centerX, int centerY) {
        boolean inIntersectionX = x >= centerX - INTERSECTION_SIZE / 2 && x <= centerX + INTERSECTION_SIZE / 2;
        boolean inIntersectionY = y >= centerY - INTERSECTION_SIZE / 2 && y <= centerY + INTERSECTION_SIZE / 2;

        if (inIntersectionX && inIntersectionY) {
            return CellType.INTERSECTION;
        }

        return determineRoadType(x, y, centerX, centerY);
    }

    private CellType determineRoadType(int x, int y, int centerX, int centerY) {
        if (x >= centerX - LANE_WIDTH && x <= centerX + LANE_WIDTH) {
            if (y == centerY - INTERSECTION_SIZE / 2 - 1 || y == centerY + INTERSECTION_SIZE / 2 + 1) {
                return CellType.STOP_LINE;
            }
            return CellType.ROAD;
        }
        if (y >= centerY - LANE_WIDTH && y <= centerY + LANE_WIDTH) {
            if (x == centerX - INTERSECTION_SIZE / 2 - 1 || x == centerX + INTERSECTION_SIZE / 2 + 1) {
                return CellType.STOP_LINE;
            }
            return CellType.ROAD;
        }
        return CellType.SIDEWALK;
    }

    public Cell getCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return null;
        }
        return cells[y][x];
    }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public void clearOccupancy() {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                cell.setOccupied(false);
            }
        }
    }

    public int[] getSpawnPosition(Direction entry) {
        int centerX = width / 2;
        int centerY = height / 2;

        return switch (entry) {
            case NORTH -> new int[]{centerX + 1, SPAWN_EDGE_OFFSET};
            case SOUTH -> new int[]{centerX - 1, height - SPAWN_EDGE_OFFSET};
            case EAST -> new int[]{width - SPAWN_EDGE_OFFSET, centerY - 1};
            case WEST -> new int[]{SPAWN_EDGE_OFFSET, centerY + 1};
        };
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Cell[][] getCells() {
        return cells;
    }
}
