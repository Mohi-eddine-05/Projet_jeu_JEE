package com.parkinggame.service;

import com.parkinggame.model.Direction;
import com.parkinggame.model.GameState;
import com.parkinggame.model.Vehicle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameServiceTest {

    private final LevelSolverService levelSolverService = new LevelSolverService();
    private final LevelService levelService = new LevelService(levelSolverService);
    private final GameService gameService = new GameService(levelService);

    @Test
    void shouldCreateThreeLevels() {
        assertTrue(levelService.getLevels().size() >= 3);
    }

    @Test
    void shouldMoveVehicleAndDecreaseScore() {
        GameState gameState = gameService.createNewGame(1, "Brahim");
        Vehicle movableVehicle = gameState.getVehicles().stream()
            .filter(vehicle -> gameState.canMove(vehicle, Direction.LEFT)
                || gameState.canMove(vehicle, Direction.RIGHT)
                || gameState.canMove(vehicle, Direction.UP)
                || gameState.canMove(vehicle, Direction.DOWN))
            .findFirst()
            .orElseThrow();
        Direction validDirection = findValidDirection(gameState, movableVehicle);

        boolean moved = gameService.move(gameState, movableVehicle.getId(), validDirection);

        assertTrue(moved);
        assertEquals(1, gameState.getMoves());
        assertEquals(990, gameState.getScore());
    }

    @Test
    void shouldRejectInvalidMove() {
        GameState gameState = gameService.createNewGame(1, "Brahim");
        Vehicle vehicle = gameState.getVehicles().get(0);
        Direction invalidDirection = vehicle.isHorizontal() ? Direction.UP : Direction.LEFT;

        boolean moved = gameService.move(gameState, vehicle.getId(), invalidDirection);

        assertFalse(moved);
        assertEquals(0, gameState.getMoves());
    }

    @Test
    void shouldSerializeAndRestoreGame() {
        GameState original = gameService.createNewGame(2, "Brahim");
        Vehicle movableVehicle = original.getVehicles().stream()
            .filter(vehicle -> gameStateHasMove(original, vehicle))
            .findFirst()
            .orElseThrow();
        Direction validDirection = findValidDirection(original, movableVehicle);
        gameService.move(original, movableVehicle.getId(), validDirection);
        if (original.canMove(movableVehicle, validDirection)) {
            gameService.move(original, movableVehicle.getId(), validDirection);
        }

        com.parkinggame.model.SavedGame savedGame = new com.parkinggame.model.SavedGame();
        savedGame.setPlayerName(original.getPlayerName());
        savedGame.setLevelId(original.getLevelId());
        savedGame.setMoves(original.getMoves());
        savedGame.setCompleted(original.isCompleted());
        savedGame.setBoardState(gameService.serialize(original));

        GameState restored = gameService.restore(savedGame);

        assertNotNull(restored.findVehicle(movableVehicle.getId()));
        assertEquals("Brahim", restored.getPlayerName());
        assertEquals(original.getMoves(), restored.getMoves());
        assertEquals(original.findVehicle(movableVehicle.getId()).getRow(), restored.findVehicle(movableVehicle.getId()).getRow());
        assertEquals(original.findVehicle(movableVehicle.getId()).getCol(), restored.findVehicle(movableVehicle.getId()).getCol());
    }

    @Test
    void shouldKeepElapsedTimeWhenSerializing() {
        GameState gameState = gameService.createNewGame(1, "Brahim");
        gameState.setStartedAtEpochMillis(System.currentTimeMillis() - 125000L);

        String snapshot = gameService.serialize(gameState);

        assertTrue(gameService.extractElapsedSeconds(snapshot) >= 120);
    }

    private Direction findValidDirection(GameState gameState, Vehicle vehicle) {
        for (Direction direction : Direction.values()) {
            if (gameState.canMove(vehicle, direction)) {
                return direction;
            }
        }
        throw new IllegalStateException("No valid direction found for vehicle " + vehicle.getId());
    }

    private boolean gameStateHasMove(GameState gameState, Vehicle vehicle) {
        for (Direction direction : Direction.values()) {
            if (gameState.canMove(vehicle, direction)) {
                return true;
            }
        }
        return false;
    }
}
