package com.parkinggame.service;

import com.parkinggame.model.Direction;
import com.parkinggame.model.GameState;
import com.parkinggame.model.LevelDefinition;
import com.parkinggame.model.Vehicle;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LevelSolverService {

    public boolean isStructurallyValid(LevelDefinition level) {
        if (level == null || level.getVehicles() == null || level.getVehicles().isEmpty()) {
            return false;
        }

        long targetCount = level.getVehicles().stream().filter(Vehicle::isTarget).count();
        if (targetCount != 1) {
            return false;
        }

        Vehicle targetVehicle = level.getVehicles().stream().filter(Vehicle::isTarget).findFirst().orElse(null);
        if (targetVehicle == null || !targetVehicle.isHorizontal() || targetVehicle.getRow() != 2) {
            return false;
        }

        Set<String> vehicleIds = new HashSet<>();
        boolean noOverlap = true;
        Set<String> occupiedCells = new HashSet<>();

        for (Vehicle vehicle : level.getVehicles()) {
            if (vehicle.getId() == null || vehicle.getId().isBlank() || !vehicleIds.add(vehicle.getId())) {
                return false;
            }
            if (vehicle.getLength() < 2 || vehicle.getLength() > 3) {
                return false;
            }
            if (vehicle.getRow() < 0 || vehicle.getCol() < 0) {
                return false;
            }

            int lastRow = vehicle.isVertical() ? vehicle.getRow() + vehicle.getLength() - 1 : vehicle.getRow();
            int lastCol = vehicle.isHorizontal() ? vehicle.getCol() + vehicle.getLength() - 1 : vehicle.getCol();
            if (lastRow >= GameState.BOARD_SIZE || lastCol >= GameState.BOARD_SIZE) {
                return false;
            }

            for (int offset = 0; offset < vehicle.getLength(); offset++) {
                int row = vehicle.isHorizontal() ? vehicle.getRow() : vehicle.getRow() + offset;
                int col = vehicle.isHorizontal() ? vehicle.getCol() + offset : vehicle.getCol();
                noOverlap = occupiedCells.add(row + ":" + col) && noOverlap;
            }
        }

        return noOverlap;
    }

    public boolean isSolvable(LevelDefinition level) {
        if (!isStructurallyValid(level)) {
            return false;
        }

        GameState initial = createState(level);
        Queue<GameState> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();

        queue.add(initial);
        visited.add(serializeState(initial));

        while (!queue.isEmpty()) {
            GameState current = queue.poll();
            if (current.isWinningState()) {
                return true;
            }

            for (Vehicle vehicle : current.getVehicles()) {
                for (Direction direction : Direction.values()) {
                    if (!current.canMove(vehicle, direction)) {
                        continue;
                    }

                    GameState next = cloneState(current);
                    if (next.moveVehicle(vehicle.getId(), direction)) {
                        String key = serializeState(next);
                        if (visited.add(key)) {
                            queue.add(next);
                        }
                    }
                }
            }
        }

        return false;
    }

    private GameState createState(LevelDefinition level) {
        GameState gameState = new GameState();
        gameState.setLevelId(level.getId());
        gameState.setLevelName(level.getName());
        gameState.setDifficulty(level.getDifficulty());
        gameState.setObjective(level.getDescription());
        gameState.setPlayerName("Solver");
        gameState.setVehicles(level.copyVehicles());
        gameState.setCompleted(false);
        return gameState;
    }

    private GameState cloneState(GameState source) {
        GameState clone = new GameState();
        clone.setLevelId(source.getLevelId());
        clone.setLevelName(source.getLevelName());
        clone.setDifficulty(source.getDifficulty());
        clone.setObjective(source.getObjective());
        clone.setPlayerName(source.getPlayerName());
        clone.setMoves(source.getMoves());
        clone.setCompleted(source.isCompleted());
        clone.setVehicles(source.getVehicles().stream().map(Vehicle::copy).collect(Collectors.toList()));
        return clone;
    }

    private String serializeState(GameState gameState) {
        return gameState.getVehicles().stream()
            .sorted(Comparator.comparing(Vehicle::getId))
            .map(vehicle -> vehicle.getId() + ":" + vehicle.getRow() + ":" + vehicle.getCol())
            .collect(Collectors.joining("|"));
    }
}
