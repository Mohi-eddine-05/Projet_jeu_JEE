package com.parkinggame.service;

import com.parkinggame.model.GameState;
import com.parkinggame.model.SavedGame;
import com.parkinggame.repository.SavedGameRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SavedGameService {

    private final SavedGameRepository savedGameRepository;
    private final GameService gameService;

    public SavedGameService(SavedGameRepository savedGameRepository, GameService gameService) {
        this.savedGameRepository = savedGameRepository;
        this.gameService = gameService;
    }

    public boolean isDatabaseAvailable() {
        try {
            return savedGameRepository.ping();
        } catch (DataAccessException ex) {
            return false;
        }
    }

    public List<SavedGame> listSavedGames(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return savedGameRepository.findByPlayerName(playerName).stream()
                .peek(savedGame -> savedGame.setElapsedSeconds(gameService.extractElapsedSeconds(savedGame.getBoardState())))
                .collect(Collectors.toList());
        } catch (DataAccessException ex) {
            return Collections.emptyList();
        }
    }

    public Long saveGame(GameState gameState) {
        try {
            SavedGame savedGame = new SavedGame();
            savedGame.setId(gameState.getSourceSaveId());
            savedGame.setPlayerName(gameState.getPlayerName());
            savedGame.setLevelId(gameState.getLevelId());
            savedGame.setMoves(gameState.getMoves());
            savedGame.setScore(gameState.getScore());
            savedGame.setCompleted(gameState.isCompleted());
            savedGame.setBoardState(gameService.serialize(gameState));
            savedGame.setElapsedSeconds(gameState.getElapsedSeconds());
            Long saveId = savedGameRepository.save(savedGame);
            gameState.setSourceSaveId(saveId);
            return saveId;
        } catch (DataAccessException ex) {
            throw new IllegalStateException("Sauvegarde indisponible.", ex);
        }
    }

    public GameState loadGame(Long id, String playerName) {
        try {
            SavedGame savedGame = savedGameRepository.findByIdAndPlayerName(id, playerName)
                .orElseThrow(() -> new IllegalArgumentException("Sauvegarde introuvable."));
            savedGame.setElapsedSeconds(gameService.extractElapsedSeconds(savedGame.getBoardState()));
            return gameService.restore(savedGame);
        } catch (DataAccessException ex) {
            throw new IllegalStateException("Chargement indisponible.", ex);
        }
    }

    public void deleteSave(Long id, String playerName) {
        if (id == null || playerName == null || playerName.isBlank()) {
            return;
        }
        try {
            savedGameRepository.deleteByIdAndPlayerName(id, playerName);
        } catch (DataAccessException ex) {
            throw new IllegalStateException("Suppression indisponible.", ex);
        }
    }
}
