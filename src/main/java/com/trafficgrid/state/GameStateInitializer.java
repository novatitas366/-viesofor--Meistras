package com.trafficgrid.state;

import com.trafficgrid.Config;
import com.trafficgrid.controller.TrafficLightController;
import com.trafficgrid.controller.TrafficLightControllerFactory;
import com.trafficgrid.model.*;
import com.trafficgrid.system.*;

import java.util.*;

public class GameStateInitializer {

    public static class InitializedState {
        public Grid grid;
        public List<Vehicle> vehicles;
        public Map<Direction, TrafficLight> trafficLights;
        public List<GameSystem> gameSystems;
        public TrafficLightController[] availableControllers;
        public TrafficLightController initialController;

        public CollisionSystem collisionSystem;
        public CongestionSystem congestionSystem;
    }

    public static InitializedState initializeGame() {
        InitializedState state = new InitializedState();

        state.grid = new Grid(Config.GRID_WIDTH, Config.GRID_HEIGHT);
        state.vehicles = new ArrayList<>();

        state.trafficLights = createTrafficLights();

        SpawnSystem spawnSystem = new SpawnSystem(state.grid);
        MovementSystem movementSystem = new MovementSystem(state.grid, state.trafficLights);
        state.collisionSystem = new CollisionSystem();
        state.congestionSystem = new CongestionSystem(state.grid);

        state.gameSystems = new ArrayList<>();
        state.gameSystems.add(spawnSystem);
        state.gameSystems.add(movementSystem);
        state.gameSystems.add(state.collisionSystem);
        state.gameSystems.add(state.congestionSystem);

        state.availableControllers = TrafficLightControllerFactory.createAllControllers(state.trafficLights);
        state.initialController = state.availableControllers[0];

        return state;
    }

    private static Map<Direction, TrafficLight> createTrafficLights() {
        Map<Direction, TrafficLight> lights = new HashMap<>();

        for (Direction dir : Direction.values()) {
            lights.put(dir, new TrafficLight(dir));
        }

        lights.get(Direction.NORTH).setPhase(LightPhase.GREEN);
        lights.get(Direction.SOUTH).setPhase(LightPhase.GREEN);
        lights.get(Direction.EAST).setPhase(LightPhase.RED);
        lights.get(Direction.WEST).setPhase(LightPhase.RED);

        return lights;
    }
}
