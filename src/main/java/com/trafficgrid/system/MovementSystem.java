package com.trafficgrid.system;

import com.trafficgrid.model.*;

import java.util.List;
import java.util.Map;

public class MovementSystem {
    private final Grid grid;
    private final Map<Direction, TrafficLight> lights;

    public MovementSystem(Grid grid, Map<Direction, TrafficLight> lights) {
        this.grid = grid;
        this.lights = lights;
    }

    public void computeIntents(List<Vehicle> vehicles, double dt) {
        for (Vehicle v : vehicles) {
            if (v.hasExited()) {
                continue;
            }

            v.updateCooldown(dt);

            if (v.canMoveNow() && canMove(v)) {
                v.computeIntent();
            } else {
                v.stayInPlace();
                if (v.canMoveNow() && !canMove(v)) {
                    v.addWaitTime(dt);
                }
            }
        }
    }

    public void resolveAndCommit(List<Vehicle> vehicles, double dt) {
        grid.clearOccupancy();

        for (Vehicle v : vehicles) {
            if (v.hasExited()) {
                continue;
            }

            int nextX = v.getIntentX();
            int nextY = v.getIntentY();

            // Check if out of bounds (exit)
            if (!grid.isInBounds(nextX, nextY)) {
                v.setExited(true);
                continue;
            }

            Cell nextCell = grid.getCell(nextX, nextY);
            if (nextCell == null) {
                v.setExited(true);
                continue;
            }

            boolean blocked = false;
            for (Vehicle other : vehicles) {
                if (other.getId() != v.getId() && !other.hasExited()) {
                    if (other.getDirection() == v.getDirection()) {
                        if (other.getX() == nextX && other.getY() == nextY) {
                            blocked = true;
                            break;
                        }
                        if (other.getIntentX() == nextX && other.getIntentY() == nextY) {
                            blocked = true;
                            break;
                        }
                    }
                }
            }

            if (blocked) {
                v.stayInPlace();
                v.commitIntent();
                v.addWaitTime(dt);
            } else {
                boolean actuallyMoved = (v.getIntentX() != v.getX() || v.getIntentY() != v.getY());

                v.commitIntent();

                if (actuallyMoved) {
                    v.resetCooldown(com.trafficgrid.Config.VEHICLE_MOVE_COOLDOWN);
                }
            }

            grid.getCell(v.getX(), v.getY()).setOccupied(true);
        }
    }

    private boolean canMove(Vehicle v) {
        int nextX = v.getX() + v.getDirection().dx;
        int nextY = v.getY() + v.getDirection().dy;

        if (!grid.isInBounds(nextX, nextY)) {
            return true;
        }

        Cell currentCell = grid.getCell(v.getX(), v.getY());
        Cell nextCell = grid.getCell(nextX, nextY);

        if (nextCell == null) {
            return false;
        }

        if (currentCell.getType() == CellType.STOP_LINE) {
            Direction approach = getApproachDirection(v);
            if (approach != null) {
                TrafficLight light = lights.get(approach);
                if (light != null && light.getPhase() == LightPhase.RED) {
                    return false;
                }
            }
        }

        return true;
    }

    private Direction getApproachDirection(Vehicle v) {
        return v.getDirection().opposite();
    }
}
