package com.trafficgrid.system;

import com.trafficgrid.model.Vehicle;

import java.util.List;

public interface GameSystem {
    void update(List<Vehicle> vehicles, double deltaTime);

    void reset();
}
