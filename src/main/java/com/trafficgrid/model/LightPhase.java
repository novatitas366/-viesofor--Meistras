package com.trafficgrid.model;

public enum LightPhase {
    GREEN,

    YELLOW,

    RED;

    public LightPhase next() {
        return switch (this) {
            case GREEN -> YELLOW;
            case YELLOW -> RED;
            case RED -> GREEN;
        };
    }
}
