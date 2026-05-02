package com.parkinggame.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parkinggame.model.Direction;
import com.parkinggame.model.GameState;
import com.parkinggame.model.LevelDefinition;
import com.parkinggame.model.SavedGame;
import com.parkinggame.model.Vehicle;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GameService {

    private final LevelService levelService;
    private final ObjectMapper objectMapper;

    public GameService(LevelService levelService) {
        this.levelService = levelService;
        this.objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public GameState createNewGame(int levelId) {
        return createNewGame(levelId, "Joueur", 1);
    }

    public GameState createNewGame(int levelId, String playerName) {
        return createNewGame(levelId, playerName, 1);
    }

    public GameState createNewGame(int levelId, String playerName, int playerLevel) {
        LevelDefinition level = levelService.generateLevel(levelId);
        GameState gameState = new GameState();
        gameState.setLevelId(level.getId());
        gameState.setLevelName(level.getName());
        gameState.setDifficulty(level.getDifficulty());
        gameState.setObjective(level.getDescription());
        gameState.setPlayerName(playerName);
        gameState.setPlayerLevel(playerLevel);
        gameState.setVehicles(level.copyVehicles());
        if (!gameState.getVehicles().isEmpty()) {
            gameState.setSelectedVehicleId(gameState.getVehiclesOrdered().get(0).getId());
        }
        gameState.setCompleted(gameState.isWinningState());
        gameState.setCompletionProcessed(false);
        gameState.setStartedAtEpochMillis(System.currentTimeMillis());
        gameState.setCompletedAtEpochMillis(gameState.isCompleted() ? System.currentTimeMillis() : null);
        gameState.setSourceSaveId(null);
        return gameState;
    }

    public boolean move(GameState gameState, String vehicleId, Direction direction) {
        return gameState.moveVehicle(vehicleId, direction);
    }

    public String serialize(GameState gameState) {
        GameSnapshot snapshot = new GameSnapshot();
        snapshot.levelId = gameState.getLevelId();
        snapshot.levelName = gameState.getLevelName();
        snapshot.difficulty = gameState.getDifficulty();
        snapshot.objective = gameState.getObjective();
        snapshot.playerName = gameState.getPlayerName();
        snapshot.playerLevel = gameState.getPlayerLevel();
        snapshot.selectedVehicleId = gameState.getSelectedVehicleId();
        snapshot.moves = gameState.getMoves();
        snapshot.completed = gameState.isCompleted();
        snapshot.completionProcessed = gameState.isCompletionProcessed();
        snapshot.startedAtEpochMillis = gameState.getStartedAtEpochMillis();
        snapshot.completedAtEpochMillis = gameState.getCompletedAtEpochMillis();
        snapshot.vehicles = gameState.getVehicles().stream().map(Vehicle::copy).collect(Collectors.toList());

        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Impossible de serialiser la partie.", ex);
        }
    }

    public GameState restore(SavedGame savedGame) {
        try {
            GameSnapshot snapshot = objectMapper.readValue(savedGame.getBoardState(), GameSnapshot.class);
            GameState gameState = new GameState();
            gameState.setLevelId(snapshot.levelId);
            gameState.setLevelName(snapshot.levelName);
            gameState.setDifficulty(snapshot.difficulty);
            gameState.setObjective(snapshot.objective);
            gameState.setPlayerName(snapshot.playerName);
            gameState.setPlayerLevel(snapshot.playerLevel);
            gameState.setMoves(snapshot.moves);
            gameState.setCompleted(snapshot.completed);
            gameState.setCompletionProcessed(snapshot.completionProcessed);
            gameState.setStartedAtEpochMillis(snapshot.startedAtEpochMillis > 0L
                ? snapshot.startedAtEpochMillis
                : System.currentTimeMillis() - (savedGame.getElapsedSeconds() * 1000L));
            gameState.setCompletedAtEpochMillis(snapshot.completedAtEpochMillis);
            gameState.setSourceSaveId(savedGame.getId());
            gameState.setVehicles(snapshot.vehicles.stream().map(Vehicle::copy).collect(Collectors.toList()));
            gameState.setSelectedVehicleId(snapshot.selectedVehicleId);
            if (gameState.isCompleted() && gameState.getCompletedAtEpochMillis() == null) {
                gameState.setCompletedAtEpochMillis(System.currentTimeMillis());
            }
            return gameState;
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Impossible de restaurer la partie sauvegardee.", ex);
        }
    }

    public int extractElapsedSeconds(String boardState) {
        if (boardState == null || boardState.isBlank()) {
            return 0;
        }
        try {
            GameSnapshot snapshot = objectMapper.readValue(boardState, GameSnapshot.class);
            long start = snapshot.startedAtEpochMillis;
            long end = snapshot.completedAtEpochMillis != null ? snapshot.completedAtEpochMillis : System.currentTimeMillis();
            if (start <= 0L || end < start) {
                return 0;
            }
            return (int) ((end - start) / 1000L);
        } catch (JsonProcessingException ex) {
            return 0;
        }
    }

    private static class GameSnapshot {
        public int levelId;
        public String levelName;
        public String difficulty;
        public String objective;
        public String playerName;
        public int playerLevel;
        public String selectedVehicleId;
        public int moves;
        public boolean completed;
        public boolean completionProcessed;
        public long startedAtEpochMillis;
        public Long completedAtEpochMillis;
        public List<Vehicle> vehicles;
    }
}
