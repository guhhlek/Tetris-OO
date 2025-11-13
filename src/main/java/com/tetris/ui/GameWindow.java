package com.tetris.ui;

import com.tetris.engine.GameEngine;
import com.tetris.engine.InputController;

import javax.swing.*;
import java.awt.*;

/**
 * Janela principal. Inicia engine e loop de repintura.
 */
public class GameWindow {

    private final JFrame frame;
    private final GamePanel panel;
    private final GameEngine engine;
    private Thread engineThread;

    public GameWindow() {
        engine = new GameEngine();
        panel = new GamePanel(engine);
        panel.addKeyListener(new InputController(engine));

        frame = new JFrame("Tetris - Futurista");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(220, 0));
        frame.add(right, BorderLayout.EAST);

        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    public void start() {
        engineThread = engine.startEngineThread();
        // repintura Swing no EDT
        Timer t = new Timer(16, e -> panel.repaint());
        t.start();
    }

    public void stop() {
        engine.stop();
        if (engineThread != null)
            engineThread.interrupt();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameWindow gw = new GameWindow();
            gw.frame.setVisible(true);
            gw.start();
            gw.panel.requestFocusInWindow();
        });
    }
}
