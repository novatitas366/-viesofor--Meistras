package com.trafficgrid.controller;

import com.trafficgrid.model.Direction;
import com.trafficgrid.model.LightPhase;
import com.trafficgrid.model.TrafficLight;
import com.trafficgrid.system.CongestionSystem;

import java.util.Map;

public class AdaptiveController extends TrafficLightController {
    private static final double MIN_GREEN_TIME = 3.0;
    private static final double MAX_GREEN_TIME = 12.0;
    private static final double YELLOW_DURATION = 2.0;
    private static final double ALL_RED_CLEARANCE = 1.5;
    private static final int QUEUE_THRESHOLD = 3;

    private double currentPhaseTimer;
    private boolean northSouthGreen;
    private boolean inClearancePhase;
    private boolean switchScheduled;
    private boolean nextNorthSouthGreen;

    public AdaptiveController(Map<Direction, TrafficLight> trafficLights) {
        super(trafficLights);
        this.currentPhaseTimer = 0.0;
        this.northSouthGreen = true;
        this.inClearancePhase = false;
        this.switchScheduled = false;
        this.nextNorthSouthGreen = true;
    }

    @Override
    public void update(double deltaTime, CongestionSystem congestionSystem) {
        currentPhaseTimer += deltaTime;

        if (inClearancePhase) {
            handleClearancePhase();
            return;
        }

        LightPhase currentPhase = getCurrentPhase();

        if (currentPhase == LightPhase.YELLOW) {
            handleYellowPhase();
            return;
        }

        if (currentPhase == LightPhase.GREEN) {
            handleGreenPhase(congestionSystem);
        }
    }

    private void handleYellowPhase() {
        if (currentPhaseTimer >= YELLOW_DURATION) {
            beginClearancePhase();
        }
    }

    private void handleGreenPhase(CongestionSystem congestionSystem) {
        if (currentPhaseTimer < MIN_GREEN_TIME) {
            return;
        }

        if (shouldSwitchPhase(congestionSystem)) {
            schedulePhaseSwitch();
        }
    }

    private boolean shouldSwitchPhase(CongestionSystem congestionSystem) {
        if (currentPhaseTimer >= MAX_GREEN_TIME) {
            return true;
        }

        Map<Direction, Integer> queueLengths = congestionSystem.getQueueLengths();
        int northSouthQueue = queueLengths.get(Direction.NORTH) + queueLengths.get(Direction.SOUTH);
        int eastWestQueue = queueLengths.get(Direction.EAST) + queueLengths.get(Direction.WEST);

        if (northSouthGreen && eastWestQueue > northSouthQueue + QUEUE_THRESHOLD) {
            return true;
        }
        return !northSouthGreen && northSouthQueue > eastWestQueue + QUEUE_THRESHOLD;
    }

    @Override
    public void handleManualToggle(Direction direction) {
    }

    @Override
    public void reset() {
        currentPhaseTimer = 0.0;
        northSouthGreen = true;
        nextNorthSouthGreen = true;
        inClearancePhase = false;
        switchScheduled = false;

        trafficLights.get(Direction.NORTH).setPhase(LightPhase.GREEN);
        trafficLights.get(Direction.SOUTH).setPhase(LightPhase.GREEN);
        trafficLights.get(Direction.EAST).setPhase(LightPhase.RED);
        trafficLights.get(Direction.WEST).setPhase(LightPhase.RED);
    }

    @Override
    public String getName() {
        return "Adaptive";
    }

    private LightPhase getCurrentPhase() {
        Direction reference = northSouthGreen ? Direction.NORTH : Direction.EAST;
        return trafficLights.get(reference).getPhase();
    }

    private void schedulePhaseSwitch() {
        if (switchScheduled) {
            return;
        }

        switchScheduled = true;
        nextNorthSouthGreen = !northSouthGreen;

        if (northSouthGreen) {
            setAxisPhase(Direction.NORTH, Direction.SOUTH, LightPhase.YELLOW);
        } else {
            setAxisPhase(Direction.EAST, Direction.WEST, LightPhase.YELLOW);
        }
        currentPhaseTimer = 0.0;
    }

    private void beginClearancePhase() {
        setAxisPhase(Direction.NORTH, Direction.SOUTH, LightPhase.RED);
        setAxisPhase(Direction.EAST, Direction.WEST, LightPhase.RED);
        northSouthGreen = nextNorthSouthGreen;
        inClearancePhase = true;
        switchScheduled = false;
        currentPhaseTimer = 0.0;
    }

    private void handleClearancePhase() {
        if (currentPhaseTimer < ALL_RED_CLEARANCE) {
            return;
        }

        inClearancePhase = false;
        currentPhaseTimer = 0.0;

        if (northSouthGreen) {
            setAxisPhase(Direction.NORTH, Direction.SOUTH, LightPhase.GREEN);
            setAxisPhase(Direction.EAST, Direction.WEST, LightPhase.RED);
        } else {
            setAxisPhase(Direction.EAST, Direction.WEST, LightPhase.GREEN);
            setAxisPhase(Direction.NORTH, Direction.SOUTH, LightPhase.RED);
        }
    }

    private void setAxisPhase(Direction first, Direction second, LightPhase phase) {
        trafficLights.get(first).setPhase(phase);
        trafficLights.get(second).setPhase(phase);
    }
}
