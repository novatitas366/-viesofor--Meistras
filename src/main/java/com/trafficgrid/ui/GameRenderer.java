package com.trafficgrid.ui;

import com.trafficgrid.Config;
import com.trafficgrid.model.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.Map;

public class GameRenderer {
    private final GraphicsContext gc;

    private final GridRenderer gridRenderer;
    private final VehicleRenderer vehicleRenderer;
    private final TrafficLightRenderer trafficLightRenderer;
    private final HUDRenderer hudRenderer;

    public GameRenderer(GraphicsContext gc) {
        this.gc = gc;

        this.gridRenderer = new GridRenderer(gc);
        this.vehicleRenderer = new VehicleRenderer(gc);
        this.trafficLightRenderer = new TrafficLightRenderer(gc);
        this.hudRenderer = new HUDRenderer(gc);
    }

    public void render(Grid grid, List<Vehicle> vehicles, Map<Direction, TrafficLight> lights,
                       GameState state, double gameTime, int maxQueue, double avgWait, int vehiclesPassed,
                       String controllerName) {
        gc.setFill(Color.gray(0.2));
        gc.fillRect(0, 0, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);

        gridRenderer.render(grid);
        trafficLightRenderer.render(lights, grid);
        vehicleRenderer.render(vehicles);
        hudRenderer.renderHUD(state, gameTime, maxQueue, avgWait, vehiclesPassed, controllerName);
    }

    public void renderStartScreen() {
        hudRenderer.renderStartScreen();
    }

    public void renderGameOver(boolean won, double finalTime, int vehiclesPassed, String reason) {
        hudRenderer.renderGameOver(won, finalTime, vehiclesPassed, reason);
    }
}
