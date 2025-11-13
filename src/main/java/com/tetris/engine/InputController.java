package com.tetris.engine;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class InputController extends KeyAdapter {

    private final GameEngine engine;
    private boolean downPressed = false;
    private Thread softDropThread;

    public InputController(GameEngine engine) {
        this.engine = engine;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT -> engine.moveLeft();
            case KeyEvent.VK_RIGHT -> engine.moveRight();
            case KeyEvent.VK_UP -> engine.rotatePiece();
            case KeyEvent.VK_SPACE -> engine.dropPiece();
            case KeyEvent.VK_P -> engine.togglePause();
            case KeyEvent.VK_R -> engine.restartGame();
            case KeyEvent.VK_C -> engine.holdPiece(); // hold com 'C'
            case KeyEvent.VK_DOWN -> startSoftDrop();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            stopSoftDrop();
        }
    }

    private void startSoftDrop() {
        if (downPressed)
            return;
        downPressed = true;
        softDropThread = new Thread(() -> {
            try {
                while (downPressed && engine.isRunning() && !engine.isPaused() && !engine.isGameOver()) {
                    engine.moveDown(); // enfileira/execução do soft drop (+1 ponto por célula no engine)
                    Thread.sleep(50); // velocidade da queda rápida
                }
            } catch (InterruptedException ignored) {
            }
        }, "SoftDropThread");
        softDropThread.setDaemon(true);
        softDropThread.start();
    }

    private void stopSoftDrop() {
        downPressed = false;
        if (softDropThread != null && softDropThread.isAlive()) {
            softDropThread.interrupt();
        }
    }
}
