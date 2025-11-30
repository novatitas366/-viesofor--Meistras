package com.trafficgrid.controller;

import com.trafficgrid.model.Direction;
import com.trafficgrid.model.TrafficLight;

import java.util.Map;

public class TrafficLightControllerFactory {

    private TrafficLightControllerFactory() {
        throw new UnsupportedOperationException("Factory class cannot be instantiated");
    }

    public static TrafficLightController createController(
            ControllerType type,
            Map<Direction, TrafficLight> trafficLights) {

        if (type == null) {
            throw new IllegalArgumentException("Controller type cannot be null");
        }

        return switch (type) {
            case MANUAL -> new ManualController(trafficLights);
            case TIMED -> new TimedController(trafficLights);
            case ADAPTIVE -> new AdaptiveController(trafficLights);
        };
    }

    public static TrafficLightController[] createAllControllers(
            Map<Direction, TrafficLight> trafficLights) {

        ControllerType[] types = ControllerType.values();
        TrafficLightController[] controllers = new TrafficLightController[types.length];

        for (int i = 0; i < types.length; i++) {
            controllers[i] = createController(types[i], trafficLights);
        }

        return controllers;
    }

    public static int getControllerCount() {
        return ControllerType.values().length;
    }
}
