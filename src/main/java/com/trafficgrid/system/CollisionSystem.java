package com.trafficgrid.system;

import com.trafficgrid.model.*;

import java.util.List;

public class CollisionSystem implements GameSystem {
    private boolean collisionDetected;
    private String collisionReason;

    public CollisionSystem() {
        this.collisionDetected = false;
        this.collisionReason = "";
    }

    @Override
    public void update(List<Vehicle> vehicles, double deltaTime) {
        checkCollisions(vehicles);
    }

    private void checkCollisions(List<Vehicle> vehicles) {
        collisionDetected = false;
        collisionReason = "";

        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v1 = vehicles.get(i);
            if (v1.hasExited()) continue;

            for (int j = i + 1; j < vehicles.size(); j++) {
                Vehicle v2 = vehicles.get(j);
                if (shouldCheckCollision(v1, v2) && detectCollision(v1, v2)) {
                    reportCollision(v1, v2);
                    return;
                }
            }
        }
    }

    private boolean shouldCheckCollision(Vehicle v1, Vehicle v2) {
        return !v2.hasExited() && v1.getDirection() != v2.getDirection();
    }

    private boolean detectCollision(Vehicle v1, Vehicle v2) {
        return v1.getX() == v2.getX() && v1.getY() == v2.getY();
    }

    private void reportCollision(Vehicle v1, Vehicle v2) {
        collisionDetected = true;
        String location = "(" + v1.getX() + "," + v1.getY() + ")";
        collisionReason = "T-bone crash! Vehicles from " + v1.getDirection() +
                " and " + v2.getDirection() + " collided at " + location;
        System.out.println("COLLISION DETECTED: " + collisionReason);
        System.out.println("Vehicle 1: " + v1);
        System.out.println("Vehicle 2: " + v2);
    }

    public boolean isCollisionDetected() {
        return collisionDetected;
    }

    public String getCollisionReason() {
        return collisionReason;
    }

    @Override
    public void reset() {
        collisionDetected = false;
        collisionReason = "";
    }
}
