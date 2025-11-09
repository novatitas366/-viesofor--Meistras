package com.trafficgrid;

import com.trafficgrid.model.*;
import com.trafficgrid.model.Path.TurnType;
import com.trafficgrid.system.CongestionSystem;

import java.util.ArrayList;
import java.util.List;

public class CongestionSystemTest {

    public static void main(String[] args) {
        System.out.println("Running CongestionSystem tests...");

        testEmptyGrid();
        testQueueCounting();
        testAverageWaitTime();

        System.out.println("All tests passed!");
    }

    private static void testEmptyGrid() {
        Grid grid = new Grid(30, 30);
        CongestionSystem system = new CongestionSystem(grid);

        List<Vehicle> vehicles = new ArrayList<>();
        system.update(vehicles, 0.1);

        assert !system.isCongestionFailure() : "Empty grid should not fail";
        assert system.getMaxQueueLength() == 0 : "Max queue should be 0";
        assert system.getAverageWaitTime() == 0.0 : "Average wait should be 0";

        System.out.println("✓ testEmptyGrid");
    }

    private static void testQueueCounting() {
        Grid grid = new Grid(30, 30);
        CongestionSystem system = new CongestionSystem(grid);

        List<Vehicle> vehicles = new ArrayList<>();

        int centerX = grid.getWidth() / 2;
        int centerY = grid.getHeight() / 2;

        for (int i = 0; i < 5; i++) {
            Vehicle v = new Vehicle(centerX + 1, centerY + 10 + i, Direction.NORTH, TurnType.STRAIGHT, false);
            vehicles.add(v);
        }

        system.update(vehicles, 0.1);

        int maxQueue = system.getMaxQueueLength();
        assert maxQueue > 0 : "Should detect queued vehicles";

        System.out.println("✓ testQueueCounting (maxQueue=" + maxQueue + ")");
    }

    private static void testAverageWaitTime() {
        Grid grid = new Grid(30, 30);
        CongestionSystem system = new CongestionSystem(grid);

        List<Vehicle> vehicles = new ArrayList<>();

        Vehicle v1 = new Vehicle(15, 20, Direction.NORTH, TurnType.STRAIGHT, false);
        v1.addWaitTime(5.0);
        vehicles.add(v1);

        Vehicle v2 = new Vehicle(15, 21, Direction.NORTH, TurnType.STRAIGHT, false);
        v2.addWaitTime(10.0);
        vehicles.add(v2);

        system.update(vehicles, 0.1);

        double avgWait = system.getAverageWaitTime();
        assert avgWait > 0 : "Average wait should be positive";

        System.out.println("✓ testAverageWaitTime (avgWait=" + avgWait + ")");
    }
}
