package com.parkinggame.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class GameState {

    public static final int BOARD_SIZE = 6;

    private int levelId;
    private String levelName;
    private String difficulty;
    private String objective;
    private String playerName;
    private int playerLevel;
    private int moves;
    private boolean completed;
    private boolean completionProcessed;
    private long startedAtEpochMillis;
    private Long completedAtEpochMillis;
    private Long sourceSaveId;
    private String selectedVehicleId;
    private List<Vehicle> vehicles = new ArrayList<>();

    public Vehicle findVehicle(String vehicleId) {
        Optional<Vehicle> vehicle = vehicles.stream()
            .filter(item -> item.getId().equals(vehicleId))
            .findFirst();
        return vehicle.orElse(null);
    }

    public boolean moveVehicle(String vehicleId, Direction direction) {
        if (completed) {
            return false;
        }

        Vehicle vehicle = findVehicle(vehicleId);
        if (vehicle == null || !canMove(vehicle, direction)) {
            return false;
        }

        selectedVehicleId = vehicleId;
        vehicle.setRow(vehicle.getRow() + direction.getRowDelta());
        vehicle.setCol(vehicle.getCol() + direction.getColDelta());
        moves++;
        completed = isWinningState();
        if (completed && completedAtEpochMillis == null) {
            completedAtEpochMillis = System.currentTimeMillis();
        }
        return true;
    }

    public boolean canMove(Vehicle vehicle, Direction direction) {
        if (vehicle == null || completed) {
            return false;
        }

        if (vehicle.isHorizontal() && (direction == Direction.UP || direction == Direction.DOWN)) {
            return false;
        }
        if (vehicle.isVertical() && (direction == Direction.LEFT || direction == Direction.RIGHT)) {
            return false;
        }

        int nextRow = vehicle.getRow();
        int nextCol = vehicle.getCol();

        if (direction == Direction.UP) {
            nextRow--;
            return nextRow >= 0 && isCellFree(nextRow, vehicle.getCol(), vehicle.getId());
        }

        if (direction == Direction.DOWN) {
            nextRow = vehicle.getRow() + vehicle.getLength();
            return nextRow < BOARD_SIZE && isCellFree(nextRow, vehicle.getCol(), vehicle.getId());
        }

        if (direction == Direction.LEFT) {
            nextCol--;
            return nextCol >= 0 && isCellFree(vehicle.getRow(), nextCol, vehicle.getId());
        }

        nextCol = vehicle.getCol() + vehicle.getLength();
        return nextCol < BOARD_SIZE && isCellFree(vehicle.getRow(), nextCol, vehicle.getId());
    }

    public boolean canMove(Vehicle vehicle, String directionName) {
        if (directionName == null || directionName.isBlank()) {
            return false;
        }
        return canMove(vehicle, Direction.valueOf(directionName));
    }

    public boolean isWinningState() {
        return vehicles.stream()
            .filter(Vehicle::isTarget)
            .anyMatch(vehicle -> vehicle.getRow() == 2 && vehicle.getCol() + vehicle.getLength() - 1 == BOARD_SIZE - 1);
    }

    public int getScore() {
        return Math.max(0, 1000 - (moves * 10));
    }

    public List<Vehicle> getVehiclesOrdered() {
        return vehicles.stream()
            .sorted(Comparator.comparing(Vehicle::isTarget).reversed().thenComparing(Vehicle::getId))
            .collect(Collectors.toList());
    }

    public Vehicle getSelectedVehicle() {
        Vehicle selectedVehicle = findVehicle(selectedVehicleId);
        if (selectedVehicle != null) {
            return selectedVehicle;
        }

        Vehicle defaultVehicle = vehicles.stream()
            .filter(Vehicle::isTarget)
            .findFirst()
            .orElse(vehicles.isEmpty() ? null : vehicles.get(0));

        if (defaultVehicle != null) {
            selectedVehicleId = defaultVehicle.getId();
        }
        return defaultVehicle;
    }

    private boolean isCellFree(int row, int col, String movingVehicleId) {
        return vehicles.stream().noneMatch(vehicle -> occupiesCell(vehicle, row, col) && !vehicle.getId().equals(movingVehicleId));
    }

    private boolean occupiesCell(Vehicle vehicle, int row, int col) {
        if (vehicle.isHorizontal()) {
            return vehicle.getRow() == row && col >= vehicle.getCol() && col < vehicle.getCol() + vehicle.getLength();
        }
        return vehicle.getCol() == col && row >= vehicle.getRow() && row < vehicle.getRow() + vehicle.getLength();
    }

    public int getLevelId() {
        return levelId;
    }

    public void setLevelId(int levelId) {
        this.levelId = levelId;
    }

    public String getLevelName() {
        return levelName;
    }

    public void setLevelName(String levelName) {
        this.levelName = levelName;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getObjective() {
        return objective;
    }

    public void setObjective(String objective) {
        this.objective = objective;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getMoves() {
        return moves;
    }

    public void setMoves(int moves) {
        this.moves = moves;
    }

    public int getPlayerLevel() {
        return playerLevel;
    }

    public void setPlayerLevel(int playerLevel) {
        this.playerLevel = Math.max(1, playerLevel);
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isCompletionProcessed() {
        return completionProcessed;
    }

    public void setCompletionProcessed(boolean completionProcessed) {
        this.completionProcessed = completionProcessed;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
        if (findVehicle(selectedVehicleId) == null) {
            selectedVehicleId = null;
        }
    }

    public long getStartedAtEpochMillis() {
        return startedAtEpochMillis;
    }

    public void setStartedAtEpochMillis(long startedAtEpochMillis) {
        this.startedAtEpochMillis = startedAtEpochMillis;
    }

    public Long getCompletedAtEpochMillis() {
        return completedAtEpochMillis;
    }

    public void setCompletedAtEpochMillis(Long completedAtEpochMillis) {
        this.completedAtEpochMillis = completedAtEpochMillis;
    }

    public int getElapsedSeconds() {
        long referenceTime = completedAtEpochMillis != null ? completedAtEpochMillis : System.currentTimeMillis();
        if (startedAtEpochMillis <= 0L || referenceTime < startedAtEpochMillis) {
            return 0;
        }
        return (int) ((referenceTime - startedAtEpochMillis) / 1000L);
    }

    public String getElapsedTimeLabel() {
        int elapsedSeconds = getElapsedSeconds();
        int hours = elapsedSeconds / 3600;
        int minutes = (elapsedSeconds % 3600) / 60;
        int seconds = elapsedSeconds % 60;
        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }

    public Long getSourceSaveId() {
        return sourceSaveId;
    }

    public void setSourceSaveId(Long sourceSaveId) {
        this.sourceSaveId = sourceSaveId;
    }

    public String getSelectedVehicleId() {
        Vehicle selectedVehicle = getSelectedVehicle();
        return selectedVehicle == null ? null : selectedVehicle.getId();
    }

    public void setSelectedVehicleId(String selectedVehicleId) {
        if (findVehicle(selectedVehicleId) != null) {
            this.selectedVehicleId = selectedVehicleId;
        }
    }
}
