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
            if (v1.hasExited()) {
                continue;
            }

            for (int j = i + 1; j < vehicles.size(); j++) {
                Vehicle v2 = vehicles.get(j);
                if (v2.hasExited()) {
                    continue;
                }

                if (v1.getDirection() == v2.getDirection()) {
                    continue;
                }

                boolean collision = false;
                String location = "";

                if (v1.getX() == v2.getX() && v1.getY() == v2.getY()) {
                    collision = true;
                    location = "(" + v1.getX() + "," + v1.getY() + ")";
                }

                if (collision) {
                    collisionDetected = true;
                    collisionReason = "T-bone crash! Vehicles from " + v1.getDirection() +
                                     " and " + v2.getDirection() + " collided at " + location;
                    System.out.println("COLLISION DETECTED: " + collisionReason);
                    System.out.println("Vehicle 1: " + v1);
                    System.out.println("Vehicle 2: " + v2);
                    return;
                }
            }
        }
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
