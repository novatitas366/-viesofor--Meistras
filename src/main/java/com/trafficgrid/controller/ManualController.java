package com.trafficgrid.controller;

import com.trafficgrid.model.Direction;
import com.trafficgrid.model.TrafficLight;
import com.trafficgrid.system.CongestionSystem;

import java.util.Map;

public class ManualController extends TrafficLightController {

    public ManualController(Map<Direction, TrafficLight> trafficLights) {
        super(trafficLights);
    }

    @Override
    public void update(double deltaTime, CongestionSystem congestionSystem) {
    }

    @Override
    public void handleManualToggle(Direction direction) {
        cycleLightPhase(direction);
    }

    @Override
    public void reset() {
    }

    @Override
    public String getName() {
        return "Manual";
    }
}
