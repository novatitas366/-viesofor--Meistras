package com.trafficgrid.controller;

import com.trafficgrid.model.Direction;
import com.trafficgrid.model.TrafficLight;
import com.trafficgrid.system.CongestionSystem;

import java.util.Map;

public abstract class TrafficLightController {
    protected final Map<Direction, TrafficLight> trafficLights;

    public TrafficLightController(Map<Direction, TrafficLight> trafficLights) {
        this.trafficLights = trafficLights;
    }

    public abstract void update(double deltaTime, CongestionSystem congestionSystem);

    public abstract void handleManualToggle(Direction direction);

    public abstract void reset();

    public abstract String getName();

    protected void cycleLightPhase(Direction direction) {
        TrafficLight light = trafficLights.get(direction);
        light.setPhase(light.getPhase().next());
    }
}
