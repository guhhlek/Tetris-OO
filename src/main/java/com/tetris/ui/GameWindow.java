package com.tetris.ui;

import com.tetris.engine.GameEngine;
import com.tetris.engine.InputController;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {
    private final GameEngine engine;
    private final GamePanel panel;

    public GameWindow() {
        super("Tetris - Projeto");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        engine = new GameEngine(); // usa seu construtor atual
        panel = new GamePanel(engine); // passa engine pro painel

        setLayout(new BorderLayout());
        add(panel, BorderLayout.CENTER);

        // tamanho agradável (ajusta se quiser)
        setSize(900, 760);
        setLocationRelativeTo(null);

        // após criar panel e engine
        panel.setFocusable(true);
        panel.requestFocusInWindow();
        panel.addKeyListener(new InputController(engine));

    }

    public void start() {
        // start engine thread (método que você já tem)
        Thread t = engine.startEngineThread(); // se seu engine tem outro método, ajuste
        t.setName("GameEngine");

        // repaint loop (Swing Timer)
        Timer rep = new Timer(16, e -> panel.repaint());
        rep.start();

        // e logo após window visível (para forçar foco)
        SwingUtilities.invokeLater(() -> panel.requestFocusInWindow());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameWindow w = new GameWindow();
            w.setVisible(true);
            w.start();
        });
    }
}
