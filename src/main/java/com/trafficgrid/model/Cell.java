package com.trafficgrid.model;

public class Cell {
    private final int x;
    private final int y;
    private final CellType type;
    private boolean occupied;

    public Cell(int x, int y, CellType type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.occupied = false;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public CellType getType() {
        return type;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    @Override
    public String toString() {
        return "Cell{" + x + "," + y + "," + type + "}";
    }
}
