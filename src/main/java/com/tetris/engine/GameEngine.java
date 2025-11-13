package com.tetris.engine;

import com.tetris.domain.model.Tetromino;
import com.tetris.domain.model.Position;
import com.tetris.domain.model.Board;
import com.tetris.domain.model.ScoreSystem;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * GameEngine: loop do jogo, manipulador de ações do usuario.
 * Thread-safe, expos API para UI.
 */
public class GameEngine implements Runnable {

    private final Board board;
    private Tetromino current;
    private Position currentPos;
    private int currentRotation;
    private final ScoreSystem scoreSystem;
    private int score = 0;
    private int level = 0;

    private final BlockingQueue<PlayerAction> actions = new LinkedBlockingQueue<>();
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean paused = new AtomicBoolean(false);

    private final int baseTick = 500; // ms

    public GameEngine() {
        this.board = new Board();
        this.scoreSystem = new ScoreSystem();
        spawnNext();
    }

    private void spawnNext() {
        this.current = Tetromino.random();
        this.currentRotation = 0;
        this.currentPos = new Position(Board.WIDTH / 2 - 2, 0);
    }

    @Override
    public void run() {
        running.set(true);
        long lastFall = System.currentTimeMillis();
        while (running.get()) {
            if (!paused.get()) {
                long now = System.currentTimeMillis();
                int tick = Math.max(100, baseTick - level * 25);
                if (now - lastFall >= tick) {
                    tickFall();
                    lastFall = now;
                }
                // process inputs
                PlayerAction a;
                while ((a = actions.poll()) != null)
                    handleAction(a);
            }
            try {
                Thread.sleep(8);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private synchronized void tickFall() {
        Position below = currentPos.translate(0, 1);
        if (board.canPlace(current, below, currentRotation)) {
            currentPos = below;
        } else {
            board.place(current, currentPos, currentRotation);
            int cleared = board.clearFullLines();
            if (cleared > 0) {
                score += scoreSystem.linesClearedToScore(cleared, level);
            }
            spawnNext();
            if (!board.canPlace(current, currentPos, currentRotation)) {
                // game over: stop
                running.set(false);
            }
        }
    }

private synchronized void handleAction(PlayerAction a) {
    switch (a) {
        case MOVE_LEFT -> {
            Position p = currentPos.translate(-1, 0);
            if (board.canPlace(current, p, currentRotation))
                currentPos = p;
        }
        case MOVE_RIGHT -> {
            Position p = currentPos.translate(1, 0);
            if (board.canPlace(current, p, currentRotation))
                currentPos = p;
        }

        // substituímos a rota problemática (não chamar moveDown() aqui)
        case SOFT_DROP -> {
            // lógica inline de descer 1 unidade sem re-enfileirar
            Position p = currentPos.translate(0, 1);
            if (board.canPlace(current, p, currentRotation)) {
                currentPos = p;
            } else {
                // se não pode descer, trava peça e spawn nova (mesma lógica do tick)
                board.place(current, currentPos, currentRotation);
                int cleared = board.clearFullLines();
                if (cleared > 0) {
                    score += scoreSystem.linesClearedToScore(cleared, level);
                }
                spawnNext();
                if (!board.canPlace(current, currentPos, currentRotation)) {
                    running.set(false);
                }
            }
        }

        case ROTATE -> {
            int nr = (currentRotation + 1) % 4;
            if (board.canPlace(current, currentPos, nr))
                currentRotation = nr;
        }
        case HARD_DROP -> {
            Position p = currentPos;
            while (board.canPlace(current, p.translate(0, 1), currentRotation))
                p = p.translate(0, 1);
            currentPos = p;
            board.place(current, currentPos, currentRotation);
            int cleared = board.clearFullLines();
            if (cleared > 0)
                score += scoreSystem.linesClearedToScore(cleared, level);
            spawnNext();
        }
        case TOGGLE_PAUSE -> paused.set(!paused.get());
        case RESTART -> {
            // reset mais correto
            // limpa board inteiro (crie método clear() se não tiver)
            board.clearFullLines();
            score = 0;
            level = 0;
            paused.set(false);
            running.set(true);
            spawnNext();
        }
    }
}


    // API para UI / InputController
    public void submitAction(PlayerAction a) {
        actions.offer(a);
    }

    public void moveLeft() {
        submitAction(PlayerAction.MOVE_LEFT);
    }

    public void moveRight() {
        submitAction(PlayerAction.MOVE_RIGHT);
    }

    public void moveDown() {
        submitAction(PlayerAction.SOFT_DROP);
    }

    public void rotatePiece() {
        submitAction(PlayerAction.ROTATE);
    }

    public void dropPiece() {
        submitAction(PlayerAction.HARD_DROP);
    }

    public void togglePause() {
        submitAction(PlayerAction.TOGGLE_PAUSE);
    }

    public void restartGame() {
        submitAction(PlayerAction.RESTART);
    }

    public synchronized Tetromino getCurrent() {
        return current;
    }

    public synchronized Position getCurrentPos() {
        return currentPos;
    }

    public synchronized int getCurrentRotation() {
        return currentRotation;
    }

    public Board getBoard() {
        return board;
    }

    public int getScore() {
        return score;
    }

    public boolean isRunning() {
        return running.get();
    }

    public boolean isPaused() {
        return paused.get();
    }

    // convenience: start engine thread
    public Thread startEngineThread() {
        Thread t = new Thread(this, "GameEngine");
        t.setDaemon(true);
        t.start();
        return t;
    }

    public void stop() {
        running.set(false);
    }
}
