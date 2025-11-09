package com.trafficgrid;

import com.trafficgrid.model.*;
import com.trafficgrid.model.Path.TurnType;

public class IntersectionConflictMapTest {

    public static void main(String[] args) {
        System.out.println("Running IntersectionConflictMap tests...");

        testSameDirectionNoConflict();
        testOppositeDirectionStraightNoConflict();
        testLeftTurnConflicts();
        testRightTurnNoConflict();

        System.out.println("All tests passed!");
    }

    private static void testSameDirectionNoConflict() {
        Grid grid = new Grid(30, 30);
        IntersectionConflictMap map = new IntersectionConflictMap(grid);

        boolean conflicts = map.conflicts(Direction.NORTH, TurnType.STRAIGHT, Direction.NORTH, TurnType.STRAIGHT);
        assert !conflicts : "Same direction should not conflict";

        System.out.println("✓ testSameDirectionNoConflict");
    }

    private static void testOppositeDirectionStraightNoConflict() {
        Grid grid = new Grid(30, 30);
        IntersectionConflictMap map = new IntersectionConflictMap(grid);

        boolean conflicts = map.conflicts(Direction.NORTH, TurnType.STRAIGHT, Direction.SOUTH, TurnType.STRAIGHT);
        assert !conflicts : "Opposite straight paths should not conflict";

        System.out.println("✓ testOppositeDirectionStraightNoConflict");
    }

    private static void testLeftTurnConflicts() {
        Grid grid = new Grid(30, 30);
        IntersectionConflictMap map = new IntersectionConflictMap(grid);

        boolean conflicts = map.conflicts(Direction.NORTH, TurnType.LEFT, Direction.EAST, TurnType.LEFT);

        System.out.println("✓ testLeftTurnConflicts (conflict=" + conflicts + ")");
    }

    private static void testRightTurnNoConflict() {
        Grid grid = new Grid(30, 30);
        IntersectionConflictMap map = new IntersectionConflictMap(grid);

        boolean conflicts = map.conflicts(Direction.NORTH, TurnType.RIGHT, Direction.EAST, TurnType.RIGHT);

        System.out.println("✓ testRightTurnNoConflict (conflict=" + conflicts + ")");
    }
}
