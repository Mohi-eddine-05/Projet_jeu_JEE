package com.parkinggame.repository;

import com.parkinggame.model.PlayerProfile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PlayerRepository {

    private final JdbcTemplate jdbcTemplate;

    public PlayerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<PlayerProfile> findByPlayerName(String playerName) {
        String sql = "SELECT id, player_name, password_hash, player_level, completed_games, total_score " +
            "FROM players WHERE LOWER(TRIM(player_name)) = LOWER(TRIM(?))";
        List<PlayerProfile> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            PlayerProfile playerProfile = new PlayerProfile();
            playerProfile.setId(rs.getLong("id"));
            playerProfile.setPlayerName(rs.getString("player_name"));
            playerProfile.setPasswordHash(rs.getString("password_hash"));
            playerProfile.setPlayerLevel(rs.getInt("player_level"));
            playerProfile.setCompletedGames(rs.getInt("completed_games"));
            playerProfile.setTotalScore(rs.getInt("total_score"));
            return playerProfile;
        }, playerName);
        return results.stream().findFirst();
    }

    public void save(PlayerProfile playerProfile) {
        String sql = "INSERT INTO players (player_name, password_hash, player_level, completed_games, total_score) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
            playerProfile.getPlayerName(),
            playerProfile.getPasswordHash(),
            playerProfile.getPlayerLevel(),
            playerProfile.getCompletedGames(),
            playerProfile.getTotalScore());
    }

    public void registerVictory(String playerName, int victoryScore) {
        String sql = "UPDATE players " +
            "SET total_score = total_score + ?, " +
            "completed_games = completed_games + 1, " +
            "player_level = GREATEST(1, FLOOR((total_score + ?) / 1000) + 1) " +
            "WHERE LOWER(TRIM(player_name)) = LOWER(TRIM(?))";
        jdbcTemplate.update(sql, victoryScore, victoryScore, playerName);
    }
}
