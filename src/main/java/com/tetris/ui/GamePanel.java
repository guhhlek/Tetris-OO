package com.tetris.ui;

import com.tetris.engine.GameEngine;
import com.tetris.domain.model.Board;
import com.tetris.domain.model.Position;
import com.tetris.domain.model.Tetromino;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {

    private final GameEngine engine;

    private final int cellSize = 30;

    // offsets calculados dinamicamente para centralizar o board
    private int boardOffsetX;
    private final int boardOffsetY = 50;

    // laterais
    private final int sidePanelWidth = 180;

    public GamePanel(GameEngine engine) {
        this.engine = engine;
        setBackground(new Color(15, 15, 25)); // fundo escuro futurista
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // recalcular offset X para centralizar o board
        int panelWidth = getWidth();
        boardOffsetX = (panelWidth - Board.WIDTH * cellSize) / 2;

        drawBoard(g);
        drawGhostPiece(g);
        drawCurrentPiece(g);
        drawHeldPiece(g);
        drawNextPiece(g);
        drawScorePanel(g);
        drawGameOver(g);
    }

    private void drawBoard(Graphics g) {
        Board board = engine.getBoard();

        for (int y = 0; y < Board.HEIGHT; y++) {
            for (int x = 0; x < Board.WIDTH; x++) {
                boolean occupied = board.getCell(x, y);
                int drawX = boardOffsetX + x * cellSize;
                int drawY = boardOffsetY + y * cellSize;

                if (occupied) {
                    g.setColor(new Color(100, 200, 255)); // tom futurista
                    g.fillRect(drawX, drawY, cellSize, cellSize);
                    g.setColor(new Color(50, 50, 80));
                    g.drawRect(drawX, drawY, cellSize, cellSize);
                } else {
                    g.setColor(new Color(40, 40, 60)); // grade futurista discreta
                    g.drawRect(drawX, drawY, cellSize, cellSize);
                }
            }
        }

        // contorno do board
        g.setColor(new Color(80, 160, 255));
        g.drawRect(boardOffsetX - 2, boardOffsetY - 2, Board.WIDTH * cellSize + 3, Board.HEIGHT * cellSize + 3);
    }

    private void drawCurrentPiece(Graphics g) {
        Tetromino current = engine.getCurrent();
        Position pos = engine.getCurrentPos();
        int rotation = engine.getCurrentRotation();

        if (current == null || pos == null)
            return;

        int[][] shape = current.getShape(rotation);
        g.setColor(current.getBaseColor());

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (shape[r][c] != 0) {
                    int x = boardOffsetX + (pos.x() + c) * cellSize;
                    int y = boardOffsetY + (pos.y() + r) * cellSize;
                    g.fillRect(x, y, cellSize, cellSize);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(x, y, cellSize, cellSize);
                    g.setColor(current.getBaseColor());
                }
            }
        }
    }

    private void drawGhostPiece(Graphics g) {
        Tetromino current = engine.getCurrent();
        Position ghostPos = engine.computeGhostPosition();
        int rotation = engine.getCurrentRotation();

        if (current == null || ghostPos == null)
            return;

        int[][] shape = current.getShape(rotation);
        g.setColor(new Color(150, 150, 150, 100)); // translúcido

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (shape[r][c] != 0) {
                    int x = boardOffsetX + (ghostPos.x() + c) * cellSize;
                    int y = boardOffsetY + (ghostPos.y() + r) * cellSize;
                    g.fillRect(x, y, cellSize, cellSize);
                }
            }
        }
    }

    private void drawHeldPiece(Graphics g) {
        Tetromino held = engine.getHeldPiece();
        if (held == null)
            return;

        int[][] shape = held.getShape(0);
        g.setColor(held.getBaseColor());

        int offsetX = boardOffsetX - sidePanelWidth;
        int offsetY = boardOffsetY + 50;

        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.setColor(Color.WHITE);
        g.drawString("HOLD", offsetX + 40, offsetY - 10);
        g.setColor(held.getBaseColor());

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (shape[r][c] != 0) {
                    int x = offsetX + c * cellSize;
                    int y = offsetY + r * cellSize;
                    g.fillRect(x, y, cellSize, cellSize);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(x, y, cellSize, cellSize);
                    g.setColor(held.getBaseColor());
                }
            }
        }
    }

    private void drawNextPiece(Graphics g) {
        Tetromino next = engine.getNextPiece();
        if (next == null)
            return;

        int[][] shape = next.getShape(0);
        g.setColor(next.getBaseColor());

        int offsetX = boardOffsetX + Board.WIDTH * cellSize + 40;
        int offsetY = boardOffsetY + 50;

        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.setColor(Color.WHITE);
        g.drawString("NEXT", offsetX, offsetY - 10);
        g.setColor(next.getBaseColor());

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (shape[r][c] != 0) {
                    int x = offsetX + c * cellSize;
                    int y = offsetY + r * cellSize;
                    g.fillRect(x, y, cellSize, cellSize);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(x, y, cellSize, cellSize);
                    g.setColor(next.getBaseColor());
                }
            }
        }
    }

    private void drawScorePanel(Graphics g) {
        int offsetX = boardOffsetX + Board.WIDTH * cellSize + 40;
        int offsetY = boardOffsetY + 200;

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + engine.getScore(), offsetX, offsetY);
        g.drawString("Level: " + engine.getLevel(), offsetX, offsetY + 30);
        g.drawString("Lines: " + engine.getTotalLines(), offsetX, offsetY + 60);
    }

    private void drawGameOver(Graphics g) {
        if (!engine.isGameOver())
            return;

        String text = "GAME OVER";
        g.setFont(new Font("Arial", Font.BOLD, 48));

        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();

        int x = boardOffsetX + (Board.WIDTH * cellSize - textWidth) / 2;
        int y = boardOffsetY + (Board.HEIGHT * cellSize) / 2 + textHeight / 2;

        g.setColor(new Color(255, 50, 50, 200)); // vermelho leve futurista
        g.drawString(text, x + 2, y + 2); // sombra
        g.setColor(new Color(255, 180, 180)); // texto principal
        g.drawString(text, x, y);
    }
}
