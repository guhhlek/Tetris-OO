package com.tetris.services;

import com.tetris.domain.model.Match;
import com.tetris.domain.model.Player;
import com.tetris.persistence.jdbc.dao.MatchDAO;
import com.tetris.persistence.jdbc.dao.PlayerDAO;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class GameSessionService {

    private final PlayerDAO playerDAO = new PlayerDAO();
    private final MatchDAO matchDAO = new MatchDAO();

    private Player currentPlayer;

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public void loginOrCreatePlayer(String name) throws SQLException {
        Player player = playerDAO.findByName(name);
        if (player == null) {
            player = new Player();
            player.setName(name);
            player.setBest_score(0);
            player = playerDAO.insert(player);
        }
        this.currentPlayer = player;
    }

    public void saveScore(int score) throws SQLException {
        if (currentPlayer == null)
            return;

        // salva no match
        Match match = new Match();
        match.setPlayerId(currentPlayer.getId());
        match.setScore(score);
        match.setTimestamp(LocalDateTime.now());
        matchDAO.insert(match);

        // atualiza best_score se necessário
        if (score > currentPlayer.getBest_score()) {
            playerDAO.updateBestScore(currentPlayer.getId(), score);
            currentPlayer.setBest_score(score);
        }
    }
}
