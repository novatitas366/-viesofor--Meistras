package com.trafficgrid;

public class Config {

    public static final int GRID_WIDTH = 30;
    public static final int GRID_HEIGHT = 30;
    public static final int CELL_SIZE = 20;

    public static final int RENDER_FPS = 60;
    public static final int LOGIC_TPS = 15;
    public static final double LOGIC_DT = 1.0 / LOGIC_TPS;

    public static final double TARGET_SURVIVE_TIME = 100;
    public static final int MAX_QUEUE_LENGTH = 8;
    public static final double CONGESTION_TIMEOUT = 7.0;
    public static final double MAX_AVERAGE_WAIT = 30.0;

    public static final double INITIAL_SPAWN_RATE = 0.5;
    public static final double SPAWN_RATE_INCREASE = 0.05;
    public static final long RANDOM_SEED = 42L;

    public static final double VEHICLE_MOVE_COOLDOWN = 0.4;

    public static final int WINDOW_WIDTH = GRID_WIDTH * CELL_SIZE;
    public static final int WINDOW_HEIGHT = GRID_HEIGHT * CELL_SIZE + 100;

    private Config() {
    }
}
