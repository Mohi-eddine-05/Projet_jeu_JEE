package com.parkinggame.service;

import com.parkinggame.model.LevelDefinition;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelServiceTest {

    private final LevelSolverService levelSolverService = new LevelSolverService();
    private final LevelService levelService = new LevelService(levelSolverService);

    @Test
    void shouldExposeThreeDifficultyModes() {
        List<LevelDefinition> levels = levelService.getLevels();

        assertEquals(3, levels.size());
        assertEquals("Facile", levels.get(0).getDifficulty());
        assertEquals("Moyen", levels.get(1).getDifficulty());
        assertEquals("Difficile", levels.get(2).getDifficulty());
    }

    @Test
    void shouldGenerateSolvableRandomLevel() {
        LevelDefinition generatedLevel = levelService.generateLevel(2);

        assertTrue(levelSolverService.isSolvable(generatedLevel));
    }
}
