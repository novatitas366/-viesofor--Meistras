package com.trafficgrid.system;

import com.trafficgrid.Config;
import com.trafficgrid.model.*;

import java.util.List;
import java.util.Random;

public class SpawnSystem implements GameSystem {
    private final Grid grid;
    private final Random random;
    private double gameTime;
    private double currentSpawnRate;

    public SpawnSystem(Grid grid) {
        this.grid = grid;
        this.random = new Random();
        this.gameTime = 0.0;
        this.currentSpawnRate = Config.INITIAL_SPAWN_RATE;
    }

    @Override
    public void update(List<Vehicle> vehicles, double dt) {
        gameTime += dt;

        int timeBracket = (int) (gameTime / 30.0);
        currentSpawnRate = Config.INITIAL_SPAWN_RATE + timeBracket * Config.SPAWN_RATE_INCREASE;
        currentSpawnRate = Math.min(currentSpawnRate, 0.5);

        for (Direction entry : Direction.values()) {
            if (random.nextDouble() < currentSpawnRate * Config.LOGIC_DT) {
                trySpawn(entry, vehicles);
            }
        }
    }

    private void trySpawn(Direction entry, List<Vehicle> vehicles) {
        int[] spawnPos = grid.getSpawnPosition(entry);
        if (spawnPos == null) {
            return;
        }

        int x = spawnPos[0];
        int y = spawnPos[1];

        Cell cell = grid.getCell(x, y);
        if (cell == null || cell.isOccupied()) {
            return;
        }

        for (Vehicle v : vehicles) {
            if (Math.abs(v.getX() - x) <= 1 && Math.abs(v.getY() - y) <= 1) {
                return;
            }
        }

        Direction heading = entry.opposite();
        Vehicle newVehicle = new Vehicle(x, y, heading);
        vehicles.add(newVehicle);
    }

    public double getCurrentSpawnRate() {
        return currentSpawnRate;
    }

    @Override
    public void reset() {
        this.gameTime = 0.0;
        this.currentSpawnRate = Config.INITIAL_SPAWN_RATE;
    }
}
