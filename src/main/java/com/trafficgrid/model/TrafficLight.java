package com.trafficgrid.model;

public class TrafficLight {
    private final Direction approach;
    private LightPhase phase;

    public TrafficLight(Direction approach) {
        this.approach = approach;
        this.phase = LightPhase.RED;
    }

    public void setPhase(LightPhase newPhase) {
        this.phase = newPhase;
    }

    public LightPhase getPhase() {
        return phase;
    }

    public Direction getApproach() {
        return approach;
    }
}
