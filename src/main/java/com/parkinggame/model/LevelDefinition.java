package com.parkinggame.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LevelDefinition {

    private int id;
    private String name;
    private String difficulty;
    private String description;
    private List<Vehicle> vehicles = new ArrayList<>();

    public LevelDefinition() {
    }

    public LevelDefinition(int id, String name, String difficulty, String description, List<Vehicle> vehicles) {
        this.id = id;
        this.name = name;
        this.difficulty = difficulty;
        this.description = description;
        this.vehicles = vehicles;
    }

    public List<Vehicle> copyVehicles() {
        return vehicles.stream().map(Vehicle::copy).collect(Collectors.toList());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
    }
}
