package com.parkinggame.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parkinggame.model.Direction;
import com.parkinggame.model.GameState;
import com.parkinggame.model.LevelDefinition;
import com.parkinggame.model.Vehicle;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class LevelService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final LevelSolverService levelSolverService;
    private volatile List<LevelDefinition> templateLevels;

    public LevelService(LevelSolverService levelSolverService) {
        this.levelSolverService = levelSolverService;
    }

    public List<LevelDefinition> getLevels() {
        return loadTemplateLevels().stream()
            .sorted(Comparator.comparingInt(LevelDefinition::getId))
            .map(level -> new LevelDefinition(
                level.getId(),
                "Mode " + level.getDifficulty(),
                level.getDifficulty(),
                "Nouvelle partie aleatoire.",
                new ArrayList<>()))
            .collect(Collectors.toList());
    }

    public LevelDefinition generateLevel(int levelId) {
        LevelDefinition template = loadTemplateLevels().stream()
            .filter(level -> level.getId() == levelId)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Niveau introuvable : " + levelId));

        GameState state = createStateFromTemplate(template);
        String initialKey = stateKey(state);
        int attempts = 0;

        do {
            state = createStateFromTemplate(template);
            scrambleState(state, scrambleStepsFor(levelId) + attempts);
            attempts++;
        } while (stateKey(state).equals(initialKey) && attempts < 8);

        LevelDefinition generated = new LevelDefinition();
        generated.setId(template.getId());
        generated.setName("Mission " + template.getDifficulty() + " " + ThreadLocalRandom.current().nextInt(1000, 9999));
        generated.setDifficulty(template.getDifficulty());
        generated.setDescription(template.getDescription());
        generated.setVehicles(state.getVehicles().stream().map(Vehicle::copy).collect(Collectors.toList()));
        return generated;
    }

    private List<LevelDefinition> loadTemplateLevels() {
        if (templateLevels == null) {
            templateLevels = readTemplateLevels();
        }
        return templateLevels;
    }

    private List<LevelDefinition> readTemplateLevels() {
        try (InputStream inputStream = new ClassPathResource("levels.json").getInputStream()) {
            List<LevelDefinition> levels = objectMapper.readValue(inputStream, new TypeReference<List<LevelDefinition>>() { });
            List<LevelDefinition> solvableLevels = levels.stream()
                .filter(levelSolverService::isSolvable)
                .sorted(Comparator.comparingInt(LevelDefinition::getId))
                .collect(Collectors.toList());

            if (solvableLevels.size() < 3) {
                throw new IllegalStateException("Il faut au moins 3 gabarits de niveaux solvables dans levels.json.");
            }
            return solvableLevels;
        } catch (IOException ex) {
            throw new IllegalStateException("Impossible de charger les niveaux dynamiques depuis levels.json.", ex);
        }
    }

    private GameState createStateFromTemplate(LevelDefinition template) {
        GameState state = new GameState();
        state.setLevelId(template.getId());
        state.setLevelName(template.getName());
        state.setDifficulty(template.getDifficulty());
        state.setObjective(template.getDescription());
        state.setPlayerName("Joueur");
        state.setVehicles(template.copyVehicles());
        state.setMoves(0);
        state.setCompleted(false);
        return state;
    }

    private void scrambleState(GameState state, int steps) {
        CandidateMove previous = null;

        for (int i = 0; i < steps; i++) {
            List<CandidateMove> moves = collectMoves(state);
            if (moves.isEmpty()) {
                break;
            }

            List<CandidateMove> filtered = new ArrayList<>();
            for (CandidateMove move : moves) {
                if (previous == null || !move.isReverseOf(previous)) {
                    filtered.add(move);
                }
            }

            List<CandidateMove> source = filtered.isEmpty() ? moves : filtered;
            CandidateMove selected = source.get(ThreadLocalRandom.current().nextInt(source.size()));
            state.moveVehicle(selected.vehicleId(), selected.direction());
            state.setCompleted(false);
            previous = selected;
        }

        state.setMoves(0);
        state.setCompleted(false);
    }

    private List<CandidateMove> collectMoves(GameState state) {
        List<CandidateMove> result = new ArrayList<>();
        for (Vehicle vehicle : state.getVehicles()) {
            for (Direction direction : Direction.values()) {
                if (state.canMove(vehicle, direction)) {
                    result.add(new CandidateMove(vehicle.getId(), direction));
                }
            }
        }
        return result;
    }

    private String stateKey(GameState state) {
        return state.getVehicles().stream()
            .sorted(Comparator.comparing(Vehicle::getId))
            .map(vehicle -> vehicle.getId() + ":" + vehicle.getRow() + ":" + vehicle.getCol())
            .collect(Collectors.joining("|"));
    }

    private int scrambleStepsFor(int levelId) {
        if (levelId == 1) {
            return 6;
        }
        if (levelId == 2) {
            return 12;
        }
        return 18;
    }

    private record CandidateMove(String vehicleId, Direction direction) {
        boolean isReverseOf(CandidateMove other) {
            return vehicleId.equals(other.vehicleId()) && direction == opposite(other.direction());
        }

        private Direction opposite(Direction current) {
            return switch (current) {
                case UP -> Direction.DOWN;
                case DOWN -> Direction.UP;
                case LEFT -> Direction.RIGHT;
                case RIGHT -> Direction.LEFT;
            };
        }
    }
}
