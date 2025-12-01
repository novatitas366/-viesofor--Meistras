package com.trafficgrid.system;

import com.trafficgrid.Config;
import com.trafficgrid.model.*;

import java.util.*;

public class CongestionSystem implements GameSystem {
    private final Grid grid;
    private final Map<Direction, Integer> queueLengths;
    private final Map<Direction, Double> congestionTimers;
    private double totalWaitTime;
    private int totalVehiclesSampled;
    private boolean congestionFailure;
    private String failureReason;

    public CongestionSystem(Grid grid) {
        this.grid = grid;
        this.queueLengths = new HashMap<>();
        this.congestionTimers = new HashMap<>();
        for (Direction d : Direction.values()) {
            queueLengths.put(d, 0);
            congestionTimers.put(d, 0.0);
        }
        this.totalWaitTime = 0.0;
        this.totalVehiclesSampled = 0;
        this.congestionFailure = false;
        this.failureReason = "";
    }

    @Override
    public void update(List<Vehicle> vehicles, double dt) {
        resetQueueLengths();
        countQueuedVehicles(vehicles);
        boolean anyQueues = checkCongestionFailure(dt);
        logQueueStatus(anyQueues);
    }

    private void resetQueueLengths() {
        for (Direction d : Direction.values()) {
            queueLengths.put(d, 0);
        }
    }

    private void countQueuedVehicles(List<Vehicle> vehicles) {
        for (Vehicle v : vehicles) {
            if (v.hasExited()) continue;

            Cell cell = grid.getCell(v.getX(), v.getY());
            if (cell == null) continue;

            if (isVehicleQueued(cell, v)) {
                Direction approach = determineApproach(v);
                if (approach != null) {
                    queueLengths.put(approach, queueLengths.get(approach) + 1);
                }
            }
        }
    }

    private boolean isVehicleQueued(Cell cell, Vehicle v) {
        return (cell.getType() == CellType.ROAD || cell.getType() == CellType.STOP_LINE) && v.getWaitTime() > 0.6;
    }

    private boolean checkCongestionFailure(double dt) {
        boolean anyQueues = false;
        for (Direction d : Direction.values()) {
            int queueLen = queueLengths.get(d);
            if (queueLen > 0) anyQueues = true;

            if (queueLen > Config.MAX_QUEUE_LENGTH) {
                updateCongestionTimer(d, dt, queueLen);
            } else {
                congestionTimers.put(d, 0.0);
            }
        }
        return anyQueues;
    }

    private void updateCongestionTimer(Direction d, double dt, int queueLen) {
        congestionTimers.put(d, congestionTimers.get(d) + dt);
        System.out.println("WARNING: " + d + " queue = " + queueLen +
                " (limit: " + Config.MAX_QUEUE_LENGTH +
                "), timer: " + String.format("%.1f", congestionTimers.get(d)) +
                "s / " + Config.CONGESTION_TIMEOUT + "s");

        if (congestionTimers.get(d) >= Config.CONGESTION_TIMEOUT) {
            congestionFailure = true;
            failureReason = "Queue from " + d + " exceeded " + Config.MAX_QUEUE_LENGTH +
                    " vehicles for " + Config.CONGESTION_TIMEOUT + " seconds";
            System.out.println("GAME OVER: " + failureReason);
        }
    }

    private void logQueueStatus(boolean anyQueues) {
        if (anyQueues && Math.random() < 0.05) {
            System.out.println("Queue status: N=" + queueLengths.get(Direction.NORTH) +
                    " S=" + queueLengths.get(Direction.SOUTH) +
                    " E=" + queueLengths.get(Direction.EAST) +
                    " W=" + queueLengths.get(Direction.WEST));
        }
    }

    private Direction determineApproach(Vehicle v) {
        int centerX = grid.getWidth() / 2;
        int centerY = grid.getHeight() / 2;

        if (v.getY() > centerY + 3) {
            return Direction.NORTH;
        } else if (v.getY() < centerY - 3) {
            return Direction.SOUTH;
        } else if (v.getX() < centerX - 3) {
            return Direction.EAST;
        } else if (v.getX() > centerX + 3) {
            return Direction.WEST;
        }

        return null;
    }

    public boolean isCongestionFailure() {
        return congestionFailure;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Map<Direction, Integer> getQueueLengths() {
        return queueLengths;
    }

    public int getMaxQueueLength() {
        return queueLengths.values().stream().max(Integer::compare).orElse(0);
    }

    public double getAverageWaitTime() {
        if (totalVehiclesSampled == 0) {
            return 0.0;
        }
        return totalWaitTime / totalVehiclesSampled;
    }

    @Override
    public void reset() {
        for (Direction d : Direction.values()) {
            queueLengths.put(d, 0);
            congestionTimers.put(d, 0.0);
        }
        totalWaitTime = 0.0;
        totalVehiclesSampled = 0;
        congestionFailure = false;
        failureReason = "";
    }
}
