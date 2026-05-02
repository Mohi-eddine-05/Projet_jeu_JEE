package com.parkinggame.service;

import com.parkinggame.model.PlayerProfile;
import com.parkinggame.repository.PlayerRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public PlayerProfile authenticateOrRegister(String playerName, String password) {
        String cleanedPlayerName = normalizePlayerName(playerName);
        String cleanedPassword = password == null ? "" : password.trim();

        if (cleanedPlayerName.isBlank()) {
            throw new IllegalArgumentException("Entre ton nom d'utilisateur.");
        }
        if (cleanedPassword.isBlank()) {
            throw new IllegalArgumentException("Entre aussi ton mot de passe.");
        }

        try {
            Optional<PlayerProfile> existingPlayer = playerRepository.findByPlayerName(cleanedPlayerName);
            if (existingPlayer.isPresent()) {
                PlayerProfile playerProfile = existingPlayer.get();
                if (!cleanedPassword.equals(playerProfile.getPasswordHash())) {
                    throw new IllegalArgumentException("Mot de passe incorrect pour ce joueur.");
                }
                return playerProfile;
            }

            PlayerProfile newPlayer = new PlayerProfile();
            newPlayer.setPlayerName(cleanedPlayerName);
            newPlayer.setPasswordHash(cleanedPassword);
            newPlayer.setPlayerLevel(1);
            newPlayer.setCompletedGames(0);
            newPlayer.setTotalScore(0);
            playerRepository.save(newPlayer);
            return playerRepository.findByPlayerName(cleanedPlayerName)
                .orElseThrow(() -> new IllegalStateException("Le compte joueur vient d'etre cree mais reste introuvable."));
        } catch (DataAccessException ex) {
            throw new IllegalStateException("Connexion indisponible pour le moment.", ex);
        }
    }

    public PlayerProfile registerVictory(String playerName, int victoryScore) {
        String cleanedPlayerName = normalizePlayerName(playerName);
        try {
            playerRepository.registerVictory(cleanedPlayerName, Math.max(0, victoryScore));
            return playerRepository.findByPlayerName(cleanedPlayerName)
                .orElseThrow(() -> new IllegalStateException("Le joueur est introuvable apres la mise a jour du niveau."));
        } catch (DataAccessException ex) {
            throw new IllegalStateException("Progression non mise a jour.", ex);
        }
    }

    public PlayerProfile findByPlayerName(String playerName) {
        String cleanedPlayerName = normalizePlayerName(playerName);
        if (cleanedPlayerName.isBlank()) {
            return null;
        }
        try {
            return playerRepository.findByPlayerName(cleanedPlayerName).orElse(null);
        } catch (DataAccessException ex) {
            return null;
        }
    }

    private String normalizePlayerName(String playerName) {
        return playerName == null ? "" : playerName.trim();
    }
}
