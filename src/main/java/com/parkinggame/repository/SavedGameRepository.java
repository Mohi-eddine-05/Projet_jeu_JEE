package com.parkinggame.repository;

import com.parkinggame.model.SavedGame;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class SavedGameRepository {

    private final JdbcTemplate jdbcTemplate;

    public SavedGameRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean ping() {
        Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
        return result != null && result == 1;
    }

    public Long save(SavedGame savedGame) {
        if (savedGame.getId() != null) {
            int updatedRows = update(savedGame);
            if (updatedRows > 0) {
                return savedGame.getId();
            }
        }

        String sql = "INSERT INTO saved_games (player_name, level_id, moves, score, completed, board_state) VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, savedGame.getPlayerName());
            statement.setInt(2, savedGame.getLevelId());
            statement.setInt(3, savedGame.getMoves());
            statement.setInt(4, savedGame.getScore());
            statement.setBoolean(5, savedGame.isCompleted());
            statement.setString(6, savedGame.getBoardState());
            return statement;
        }, keyHolder);

        Number key = keyHolder.getKey();
        return key == null ? null : key.longValue();
    }

    private int update(SavedGame savedGame) {
        String sql = "UPDATE saved_games " +
            "SET level_id = ?, moves = ?, score = ?, completed = ?, board_state = ?, saved_at = CURRENT_TIMESTAMP " +
            "WHERE id = ? AND LOWER(TRIM(player_name)) = LOWER(TRIM(?))";
        return jdbcTemplate.update(sql,
            savedGame.getLevelId(),
            savedGame.getMoves(),
            savedGame.getScore(),
            savedGame.isCompleted(),
            savedGame.getBoardState(),
            savedGame.getId(),
            savedGame.getPlayerName());
    }

    public List<SavedGame> findByPlayerName(String playerName) {
        String sql = "SELECT id, player_name, level_id, moves, score, completed, board_state, saved_at " +
            "FROM saved_games WHERE LOWER(TRIM(player_name)) = LOWER(TRIM(?)) ORDER BY saved_at DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SavedGame savedGame = new SavedGame();
            savedGame.setId(rs.getLong("id"));
            savedGame.setPlayerName(rs.getString("player_name"));
            savedGame.setLevelId(rs.getInt("level_id"));
            savedGame.setMoves(rs.getInt("moves"));
            savedGame.setScore(rs.getInt("score"));
            savedGame.setCompleted(rs.getBoolean("completed"));
            savedGame.setBoardState(rs.getString("board_state"));
            Timestamp timestamp = rs.getTimestamp("saved_at");
            if (timestamp != null) {
                savedGame.setSavedAt(timestamp.toLocalDateTime());
            }
            return savedGame;
        }, playerName);
    }

    public Optional<SavedGame> findByIdAndPlayerName(Long id, String playerName) {
        String sql = "SELECT id, player_name, level_id, moves, score, completed, board_state, saved_at " +
            "FROM saved_games WHERE id = ? AND LOWER(TRIM(player_name)) = LOWER(TRIM(?))";
        List<SavedGame> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            SavedGame savedGame = new SavedGame();
            savedGame.setId(rs.getLong("id"));
            savedGame.setPlayerName(rs.getString("player_name"));
            savedGame.setLevelId(rs.getInt("level_id"));
            savedGame.setMoves(rs.getInt("moves"));
            savedGame.setScore(rs.getInt("score"));
            savedGame.setCompleted(rs.getBoolean("completed"));
            savedGame.setBoardState(rs.getString("board_state"));
            Timestamp timestamp = rs.getTimestamp("saved_at");
            if (timestamp != null) {
                savedGame.setSavedAt(timestamp.toLocalDateTime());
            }
            return savedGame;
        }, id, playerName);
        return results.stream().findFirst();
    }

    public void deleteByIdAndPlayerName(Long id, String playerName) {
        String sql = "DELETE FROM saved_games WHERE id = ? AND LOWER(TRIM(player_name)) = LOWER(TRIM(?))";
        jdbcTemplate.update(sql, id, playerName);
    }
}
