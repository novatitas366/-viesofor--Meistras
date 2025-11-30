package com.trafficgrid;

import com.trafficgrid.model.Direction;
import com.trafficgrid.model.Vehicle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {

    @Test
    void testVehicleCreation_ShouldHaveCorrectInitialState() {
        Vehicle vehicle = new Vehicle(10, 15, Direction.NORTH);

        assertEquals(10, vehicle.getX());
        assertEquals(15, vehicle.getY());
        assertEquals(Direction.NORTH, vehicle.getDirection());
        assertEquals(0.0, vehicle.getWaitTime());
        assertFalse(vehicle.hasExited());
    }

    @Test
    void testAddWaitTime_ShouldIncreaseWaitTime() {
        Vehicle vehicle = new Vehicle(5, 5, Direction.EAST);

        vehicle.addWaitTime(2.5);
        vehicle.addWaitTime(1.5);

        assertEquals(4.0, vehicle.getWaitTime(), 0.001);
    }

    @Test
    void testComputeIntent_ShouldMoveInDirection() {
        Vehicle vehicle = new Vehicle(10, 10, Direction.NORTH);

        vehicle.computeIntent();

        assertEquals(10, vehicle.getIntentX(), "Intent X should match direction");
        assertEquals(9, vehicle.getIntentY(), "Intent Y should be 10-1 (NORTH)");
    }

    @Test
    void testCommitIntent_ShouldUpdatePosition() {
        Vehicle vehicle = new Vehicle(10, 10, Direction.EAST);
        vehicle.computeIntent();

        vehicle.commitIntent();

        assertEquals(11, vehicle.getX(), "X should move east");
        assertEquals(10, vehicle.getY(), "Y should stay same");
    }

    @Test
    void testMoveCooldown_ShouldDecreaseOverTime() {
        Vehicle vehicle = new Vehicle(5, 5, Direction.SOUTH);
        vehicle.resetCooldown(1.0);

        vehicle.updateCooldown(0.3);

        assertTrue(vehicle.getMoveCooldown() > 0.6);
        assertTrue(vehicle.getMoveCooldown() < 0.8);
    }

    @Test
    void testCanMoveNow_ShouldBeTrueWhenCooldownExpired() {
        Vehicle vehicle = new Vehicle(5, 5, Direction.WEST);

        assertTrue(vehicle.canMoveNow());

        vehicle.resetCooldown(0.5);

        assertFalse(vehicle.canMoveNow());

        vehicle.updateCooldown(0.6);

        assertTrue(vehicle.canMoveNow());
    }

    @Test
    void testSetExited_ShouldMarkVehicleAsExited() {
        Vehicle vehicle = new Vehicle(0, 0, Direction.NORTH);
        assertFalse(vehicle.hasExited());

        vehicle.setExited(true);

        assertTrue(vehicle.hasExited());
    }
}
