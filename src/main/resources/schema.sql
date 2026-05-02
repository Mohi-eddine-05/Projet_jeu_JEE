CREATE DATABASE IF NOT EXISTS parking_game;
USE parking_game;

CREATE TABLE IF NOT EXISTS players (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    player_name VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    player_level INT NOT NULL DEFAULT 1,
    completed_games INT NOT NULL DEFAULT 0,
    total_score INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE players ADD COLUMN IF NOT EXISTS total_score INT NOT NULL DEFAULT 0;
UPDATE players
SET player_level = GREATEST(1, FLOOR(total_score / 1000) + 1)
WHERE player_level <> GREATEST(1, FLOOR(total_score / 1000) + 1);

CREATE TABLE IF NOT EXISTS saved_games (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    player_name VARCHAR(100) NOT NULL,
    level_id INT NOT NULL,
    moves INT NOT NULL,
    score INT NOT NULL,
    completed BOOLEAN NOT NULL,
    board_state TEXT NOT NULL,
    saved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_players_player_name ON players(player_name);
CREATE INDEX idx_saved_games_player_name ON saved_games(player_name);
