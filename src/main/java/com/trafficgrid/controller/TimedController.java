package com.trafficgrid.controller;

import com.trafficgrid.model.Direction;
import com.trafficgrid.model.LightPhase;
import com.trafficgrid.model.TrafficLight;
import com.trafficgrid.system.CongestionSystem;

import java.util.Map;

public class TimedController extends TrafficLightController {
    private static final double GREEN_DURATION = 8.0;
    private static final double YELLOW_DURATION = 2.0;
    private static final double RED_DURATION = 10.0;

    private double timer;
    private boolean northSouthGreen;

    public TimedController(Map<Direction, TrafficLight> trafficLights) {
        super(trafficLights);
        this.timer = 0.0;
        this.northSouthGreen = true;
    }

    @Override
    public void update(double deltaTime, CongestionSystem congestionSystem) {
        timer += deltaTime;

        double phaseDuration;
        if (northSouthGreen) {
            LightPhase nsPhase = trafficLights.get(Direction.NORTH).getPhase();
            phaseDuration = switch (nsPhase) {
                case GREEN -> GREEN_DURATION;
                case YELLOW -> YELLOW_DURATION;
                case RED -> RED_DURATION;
            };
        } else {
            LightPhase ewPhase = trafficLights.get(Direction.EAST).getPhase();
            phaseDuration = switch (ewPhase) {
                case GREEN -> GREEN_DURATION;
                case YELLOW -> YELLOW_DURATION;
                case RED -> RED_DURATION;
            };
        }

        if (timer >= phaseDuration) {
            timer = 0.0;

            if (northSouthGreen) {
                cycleLightPhase(Direction.NORTH);
                cycleLightPhase(Direction.SOUTH);

                if (trafficLights.get(Direction.NORTH).getPhase() == LightPhase.RED) {
                    northSouthGreen = false;
                    trafficLights.get(Direction.EAST).setPhase(LightPhase.GREEN);
                    trafficLights.get(Direction.WEST).setPhase(LightPhase.GREEN);
                }
            } else {
                cycleLightPhase(Direction.EAST);
                cycleLightPhase(Direction.WEST);

                if (trafficLights.get(Direction.EAST).getPhase() == LightPhase.RED) {
                    northSouthGreen = true;
                    trafficLights.get(Direction.NORTH).setPhase(LightPhase.GREEN);
                    trafficLights.get(Direction.SOUTH).setPhase(LightPhase.GREEN);
                }
            }
        }
    }

    @Override
    public void handleManualToggle(Direction direction) {
    }

    @Override
    public void reset() {
        timer = 0.0;
        northSouthGreen = true;
    }

    @Override
    public String getName() {
        return "Timed";
    }
}
