package com.trafficgrid.model;

public class Vehicle {
    private static int nextId = 0;

    private final int id;
    private int x;
    private int y;
    private Direction direction;
    private double waitTime;
    private boolean hasExited;
    private double moveCooldown;

    private int intentX;
    private int intentY;

    public Vehicle(int x, int y, Direction direction) {
        this.id = nextId++;
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.waitTime = 0.0;
        this.hasExited = false;
        this.moveCooldown = 0.0;
        this.intentX = x;
        this.intentY = y;
    }

    public void computeIntent() {
        intentX = x + direction.dx;
        intentY = y + direction.dy;
    }

    public void stayInPlace() {
        intentX = x;
        intentY = y;
    }

    public void commitIntent() {
        this.x = intentX;
        this.y = intentY;
    }

    public int getId() {
        return id;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public double getWaitTime() {
        return waitTime;
    }

    public void addWaitTime(double dt) {
        this.waitTime += dt;
    }

    public void resetWaitTime() {
        this.waitTime = 0.0;
    }

    public boolean hasExited() {
        return hasExited;
    }

    public void setExited(boolean exited) {
        this.hasExited = exited;
    }

    public int getIntentX() {
        return intentX;
    }

    public int getIntentY() {
        return intentY;
    }

    public double getMoveCooldown() {
        return moveCooldown;
    }

    public void updateCooldown(double dt) {
        if (moveCooldown > 0) {
            moveCooldown -= dt;
        }
    }

    public void resetCooldown(double cooldownTime) {
        this.moveCooldown = cooldownTime;
    }

    public boolean canMoveNow() {
        return moveCooldown <= 0;
    }

    @Override
    public String toString() {
        return "Vehicle{id=" + id + ",pos=(" + x + "," + y + "),dir=" + direction + "}";
    }
}
