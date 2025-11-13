package com.tetris.ui;

import com.tetris.engine.GameEngine;
import com.tetris.engine.InputController;
import com.tetris.services.GameSessionService;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {
    private GameEngine engine;
    private GamePanel panel;
    private final GameSessionService sessionService;

    public GameWindow() {
        super("Tetris - Projeto");

        sessionService = new GameSessionService();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // menu inicial
        MenuPanel menu = new MenuPanel(sessionService, this);
        add(menu, BorderLayout.CENTER);

        setSize(900, 760);
        setLocationRelativeTo(null);
    }

    public void startGame(String playerName) {
        try {
            sessionService.loginOrCreatePlayer(playerName);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar jogador: " + e.getMessage());
            return;
        }

        this.engine = new GameEngine();
        this.panel = new GamePanel(engine);
        setContentPane(this.panel);
        revalidate();

        panel.setFocusable(true);
        panel.requestFocusInWindow();
        panel.addKeyListener(new InputController(engine));

        Thread t = engine.startEngineThread();
        t.setName("GameEngine");

        Timer rep = new Timer(16, e -> panel.repaint());
        rep.start();

        SwingUtilities.invokeLater(panel::requestFocusInWindow);
    }
}
