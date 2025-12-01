package com.trafficgrid.system;

import com.trafficgrid.model.*;

import java.util.List;
import java.util.Map;

public class MovementSystem implements GameSystem {
    private final Grid grid;
    private final Map<Direction, TrafficLight> lights;

    public MovementSystem(Grid grid, Map<Direction, TrafficLight> lights) {
        this.grid = grid;
        this.lights = lights;
    }

    @Override
    public void update(List<Vehicle> vehicles, double dt) {
        computeIntents(vehicles, dt);
        resolveAndCommit(vehicles, dt);
    }

    @Override
    public void reset() {
    }

    private void computeIntents(List<Vehicle> vehicles, double dt) {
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

    private void resolveAndCommit(List<Vehicle> vehicles, double dt) {
        grid.clearOccupancy();

        for (Vehicle v : vehicles) {
            if (v.hasExited()) continue;

            if (handleVehicleExit(v)) continue;

            boolean blocked = isBlockedBySameDirection(v, vehicles);
            processMovement(v, blocked, dt);

            grid.getCell(v.getX(), v.getY()).setOccupied(true);
        }
    }

    private boolean handleVehicleExit(Vehicle v) {
        int nextX = v.getIntentX();
        int nextY = v.getIntentY();

        if (!grid.isInBounds(nextX, nextY)) {
            v.setExited(true);
            return true;
        }

        Cell nextCell = grid.getCell(nextX, nextY);
        if (nextCell == null) {
            v.setExited(true);
            return true;
        }

        return false;
    }

    private boolean isBlockedBySameDirection(Vehicle v, List<Vehicle> vehicles) {
        int nextX = v.getIntentX();
        int nextY = v.getIntentY();

        for (Vehicle other : vehicles) {
            if (other.getId() == v.getId() || other.hasExited()) continue;
            if (other.getDirection() != v.getDirection()) continue;

            if ((other.getX() == nextX && other.getY() == nextY) ||
                (other.getIntentX() == nextX && other.getIntentY() == nextY)) {
                return true;
            }
        }
        return false;
    }

    private void processMovement(Vehicle v, boolean blocked, double dt) {
        if (blocked) {
            v.stayInPlace();
            v.commitIntent();
            v.addWaitTime(dt);
        } else {
            boolean actuallyMoved = (v.getIntentX() != v.getX() || v.getIntentY() != v.getY());
            v.commitIntent();

            if (actuallyMoved) {
                v.resetCooldown(com.trafficgrid.Config.VEHICLE_MOVE_COOLDOWN);
                v.resetWaitTime();
            }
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

        if (currentCell.getType() == CellType.INTERSECTION) {
            return true;
        }

        return canEnterIntersection(v, currentCell, nextCell);
    }

    private boolean canEnterIntersection(Vehicle v, Cell currentCell, Cell nextCell) {
        if (currentCell.getType() != CellType.STOP_LINE || nextCell.getType() != CellType.INTERSECTION) {
            return true;
        }

        Direction approach = getApproachDirection(v);
        if (approach == null) {
            return true;
        }

        TrafficLight light = lights.get(approach);
        return light == null || light.getPhase() != LightPhase.RED;
    }

    private Direction getApproachDirection(Vehicle v) {
        return v.getDirection().opposite();
    }
}
