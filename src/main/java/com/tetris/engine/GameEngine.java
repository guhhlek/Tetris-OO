package com.tetris.engine;

import com.tetris.domain.model.Board;
import com.tetris.domain.model.Position;
import com.tetris.domain.model.ScoreSystem;
import com.tetris.domain.model.Tetromino;

import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Engine do jogo: loop principal, fila de ações do jogador, gravidade e geração
 * de peças.
 * Thread-safe nas APIs expostas.
 */
public class GameEngine implements Runnable {

    private final Board board;
    private Tetromino current;
    private Position currentPos;
    private int currentRotation;
    private Tetromino nextPiece;
    private Tetromino heldPiece;
    private boolean holdUsedThisTurn = false;

    private final ScoreSystem scoreSystem;
    private int score = 0;
    private int level = 0;
    private int totalLines = 0;

    private boolean gameOver = false;

    private final BlockingQueue<PlayerAction> actions = new LinkedBlockingQueue<>();
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean paused = new AtomicBoolean(false);

    private final int baseTick = 500; // ms base (nível 0)
    private final Random rnd = new Random();

    public GameEngine() {
        this.board = new Board();
        this.scoreSystem = new ScoreSystem();
        // prepara próxima e spawn inicial
        this.nextPiece = Tetromino.random();
        spawnNext();
    }

    private synchronized void spawnNext() {
        this.current = this.nextPiece;
        this.currentRotation = 0;
        this.currentPos = new Position(Board.WIDTH / 2 - 2, 0);
        this.nextPiece = Tetromino.random();
        this.holdUsedThisTurn = false;

        // se a peça não couber ao spawnar -> game over (não mata thread)
        if (!board.canPlace(current, currentPos, currentRotation)) {
            gameOver = true;
            paused.set(true);
            System.out.println("GAME OVER!");
        }
    }

    @Override
    public void run() {
        running.set(true);
        long lastFall = System.currentTimeMillis();

        while (running.get()) {
            if (!paused.get() && !gameOver) {
                long now = System.currentTimeMillis();
                // velocidade diminui com o level (mais level -> menos intervalo)
                int tick = Math.max(50, baseTick - level * 35);
                if (now - lastFall >= tick) {
                    tickFall();
                    lastFall = now;
                }

                // processa ações do jogador (rápido)
                PlayerAction a;
                while ((a = actions.poll()) != null) {
                    handleAction(a);
                }
            } else {
                // mesmo quando pausado / gameover, processamos ações que são importantes (ex:
                // RESTART)
                PlayerAction a;
                while ((a = actions.poll()) != null) {
                    handleAction(a);
                }
            }

            try {
                Thread.sleep(8);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private synchronized void tickFall() {
        if (current == null)
            return;
        Position below = currentPos.translate(0, 1);
        if (board.canPlace(current, below, currentRotation)) {
            currentPos = below;
        } else {
            // trava a peça e spawn next
            lockCurrentPieceAndSpawn();
        }
    }

    private void lockCurrentPieceAndSpawn() {
        board.place(current, currentPos, currentRotation);
        int cleared = board.clearFullLines();
        if (cleared > 0) {
            score += scoreSystem.linesClearedToScore(cleared, level);
            totalLines += cleared;
            int newLevel = totalLines / 10;
            if (newLevel > level)
                level = newLevel;
        }
        // apos fixar, libera hold para proxima peça
        this.holdUsedThisTurn = false;
        spawnNext();

        // checar game over pela board: não mata thread, apenas sinaliza
        if (board.isGameOver()) {
            gameOver = true;
            paused.set(true);
            System.out.println("GAME OVER! (board)");
        }
    }

    private synchronized void handleAction(PlayerAction a) {
        // TRATAMOS RESTART sempre, mesmo se estiver em gameOver
        if (a == PlayerAction.RESTART) {
            // reset completo e volta a rodar
            board.clearAll();
            score = 0;
            level = 0;
            totalLines = 0;
            paused.set(false);
            gameOver = false;
            this.nextPiece = Tetromino.random();
            this.heldPiece = null;
            this.holdUsedThisTurn = false;
            spawnNext();
            return;
        }

        // Se for outro comando e estamos em gameOver, ignora
        if (gameOver)
            return;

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
            case SOFT_DROP -> {
                Position p = currentPos.translate(0, 1);
                if (board.canPlace(current, p, currentRotation)) {
                    currentPos = p;
                    // pontuação por soft-drop: +1 por célula
                    score += 1;
                } else {
                    lockCurrentPieceAndSpawn();
                }
            }
            case ROTATE -> {
                int nr = (currentRotation + 1) % 4;
                if (board.canPlace(current, currentPos, nr)) {
                    currentRotation = nr;
                } else {
                    // tentativa simples de SRS kick lateral
                    Position left = currentPos.translate(-1, 0);
                    Position right = currentPos.translate(1, 0);
                    if (board.canPlace(current, left, nr))
                        currentPos = left;
                    else if (board.canPlace(current, right, nr))
                        currentPos = right;
                }
            }
            case HARD_DROP -> {
                // hard drop: move até não poder e pontua 2 por célula
                Position p = currentPos;
                int dist = 0;
                while (board.canPlace(current, p.translate(0, 1), currentRotation)) {
                    p = p.translate(0, 1);
                    dist++;
                }
                currentPos = p;
                // pontos por hard drop
                score += dist * 2;
                lockCurrentPieceAndSpawn();
            }
            case HOLD -> {
                // hold apenas 1 vez por peça
                if (holdUsedThisTurn)
                    break;
                holdUsedThisTurn = true;
                if (heldPiece == null) {
                    heldPiece = current;
                    spawnNext();
                } else {
                    // troca
                    Tetromino temp = heldPiece;
                    heldPiece = current;
                    // current vira temp
                    this.current = temp;
                    this.currentRotation = 0;
                    this.currentPos = new Position(Board.WIDTH / 2 - 2, 0);
                    // se não cabe, signal game over
                    if (!board.canPlace(current, currentPos, currentRotation)) {
                        gameOver = true;
                        paused.set(true);
                    }
                }
            }
            case TOGGLE_PAUSE -> paused.set(!paused.get());
            default -> {
            }
        }
    }

    // ---------- API pública para UI / InputController ----------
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

    public void holdPiece() {
        submitAction(PlayerAction.HOLD);
    }

    public void togglePause() {
        submitAction(PlayerAction.TOGGLE_PAUSE);
    }

    public void restartGame() {
        submitAction(PlayerAction.RESTART);
    }

    // ---------- getters sincronizados para UI ----------
    public synchronized Tetromino getCurrent() {
        return current;
    }

    public synchronized Position getCurrentPos() {
        return currentPos;
    }

    public synchronized int getCurrentRotation() {
        return currentRotation;
    }

    public synchronized Tetromino getNextPiece() {
        return nextPiece;
    }

    public synchronized Tetromino getHeldPiece() {
        return heldPiece;
    }

    public Board getBoard() {
        return board;
    }

    public int getScore() {
        return score;
    }

    public int getLevel() {
        return level;
    }

    public int getTotalLines() {
        return totalLines;
    }

    public boolean isRunning() {
        return running.get();
    }

    public boolean isPaused() {
        return paused.get();
    }

    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Retorna a posição 'fantasma' (ghost) — onde a peça cairia se fizesse
     * hard-drop.
     */
    public synchronized Position computeGhostPosition() {
        Position p = currentPos;
        while (board.canPlace(current, p.translate(0, 1), currentRotation)) {
            p = p.translate(0, 1);
        }
        return p;
    }

    // Conveniência: dispara engine em thread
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
