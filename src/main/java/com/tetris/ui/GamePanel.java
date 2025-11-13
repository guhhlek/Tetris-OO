package com.tetris.ui;

import com.tetris.domain.model.Board;
import com.tetris.domain.model.Position;
import com.tetris.domain.model.Tetromino;
import com.tetris.engine.GameEngine;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GamePanel extends JPanel {
    private final GameEngine engine;
    private static final int CELL_SIZE = 30;

    public GamePanel(GameEngine engine) {
        this.engine = engine;
        setBackground(Color.BLACK);
        setFocusable(true);
        setDoubleBuffered(true);
        setPreferredSize(new Dimension(Board.WIDTH * CELL_SIZE + 300, Board.HEIGHT * CELL_SIZE + 120));

        // garante foco quando clicar (útil após restart)
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
            }
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // quando o componente for adicionado à hierarchy, pede foco para receber teclas
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawBoard((Graphics2D) g);
        if (engine.isGameOver())
            drawGameOverOverlay((Graphics2D) g);
    }

    private void drawBoard(Graphics2D g2d) {
        Board board = engine.getBoard();
        boolean[][] grid = board.getGridCopy();

        int boardWidth = Board.WIDTH * CELL_SIZE;
        int boardHeight = Board.HEIGHT * CELL_SIZE;

        int startX = (getWidth() - boardWidth) / 2;
        int startY = Math.max(20, (getHeight() - boardHeight) / 2);

        // background gradient
        GradientPaint bg = new GradientPaint(0, 0, new Color(6, 6, 6), getWidth(), getHeight(), new Color(22, 22, 22));
        g2d.setPaint(bg);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // placa do tabuleiro
        g2d.setColor(new Color(28, 28, 30, 230));
        g2d.fillRoundRect(startX - 10, startY - 10, boardWidth + 20, boardHeight + 20, 24, 24);

        // desenha células vazias / ocupadas
        for (int y = 0; y < Board.HEIGHT; y++) {
            for (int x = 0; x < Board.WIDTH; x++) {
                int px = startX + x * CELL_SIZE;
                int py = startY + y * CELL_SIZE;
                if (grid[y][x]) {
                    drawBlock(g2d, px, py, new Color(120, 120, 135));
                } else {
                    // célula vazia - leve sombra
                    g2d.setColor(new Color(18, 18, 20));
                    g2d.fillRect(px, py, CELL_SIZE, CELL_SIZE);
                }
            }
        }

        // ghost (posição projetada)
        Tetromino cur = engine.getCurrent();
        if (cur != null) {
            Position ghost = engine.computeGhostPosition();
            int rot = engine.getCurrentRotation();
            int[][] shape = cur.getShape(rot);
            Color ghostColor = new Color(255, 255, 255, 30);
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    if (shape[r][c] == 1) {
                        int drawX = startX + (ghost.x() + c) * CELL_SIZE;
                        int drawY = startY + (ghost.y() + r) * CELL_SIZE;
                        g2d.setColor(ghostColor);
                        g2d.fillRoundRect(drawX + 3, drawY + 3, CELL_SIZE - 6, CELL_SIZE - 6, 6, 6);
                    }
                }
            }
        }

        // peça ativa
        if (cur != null) {
            Position pos = engine.getCurrentPos();
            int rot = engine.getCurrentRotation();
            int[][] shape = cur.getShape(rot);
            Color pieceColor = getPieceColor(cur);
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    if (shape[r][c] == 1) {
                        int drawX = startX + (pos.x() + c) * CELL_SIZE;
                        int drawY = startY + (pos.y() + r) * CELL_SIZE;
                        drawBlock(g2d, drawX, drawY, pieceColor);
                    }
                }
            }
        }

        // grade e borda
        g2d.setColor(new Color(32, 32, 36, 200));
        for (int x = 0; x <= Board.WIDTH; x++)
            g2d.drawLine(startX + x * CELL_SIZE, startY, startX + x * CELL_SIZE, startY + boardHeight);
        for (int y = 0; y <= Board.HEIGHT; y++)
            g2d.drawLine(startX, startY + y * CELL_SIZE, startX + boardWidth, startY + y * CELL_SIZE);

        g2d.setStroke(new BasicStroke(3f));
        g2d.setColor(new Color(60, 60, 68));
        g2d.drawRoundRect(startX - 10, startY - 10, boardWidth + 20, boardHeight + 20, 24, 24);

        // painel lateral com next/score/level/hold
        drawSidePanel(g2d, startX + boardWidth + 20, startY);
    }

    private void drawSidePanel(Graphics2D g2d, int x, int y) {
        int w = 240;
        int h = 360;
        g2d.setColor(new Color(18, 18, 20, 220));
        g2d.fillRoundRect(x, y, w, h, 14, 14);

        g2d.setColor(new Color(150, 150, 160));
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2d.drawString("SCORE", x + 16, y + 28);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        g2d.drawString(String.valueOf(engine.getScore()), x + 16, y + 56);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.drawString("LEVEL", x + 16, y + 96);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        g2d.drawString(String.valueOf(engine.getLevel()), x + 16, y + 120);

        // next piece box
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.drawString("NEXT", x + 16, y + 160);
        Tetromino next = engine.getNextPiece();
        if (next != null) {
            int boxX = x + 16;
            int boxY = y + 168;
            drawNextPiecePreview(g2d, next, boxX, boxY);
        }

        // held piece
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.drawString("HOLD (C)", x + 16, y + 240);
        Tetromino held = engine.getHeldPiece();
        if (held != null) {
            drawNextPiecePreview(g2d, held, x + 16, y + 248);
        }
    }

    private void drawNextPiecePreview(Graphics2D g2d, Tetromino t, int x, int y) {
        int cell = CELL_SIZE - 10;
        int[][] shape = t.getShape(0);
        Color color = getPieceColor(t);
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (shape[r][c] == 1) {
                    int dx = x + c * cell;
                    int dy = y + r * cell;
                    drawBlock(g2d, dx, dy, color);
                }
            }
        }
    }

    private void drawBlock(Graphics2D g2d, int x, int y, Color baseColor) {
        GradientPaint gp = new GradientPaint(x, y, baseColor.brighter(), x + CELL_SIZE, y + CELL_SIZE,
                baseColor.darker());
        g2d.setPaint(gp);
        g2d.fillRoundRect(x + 3, y + 3, CELL_SIZE - 6, CELL_SIZE - 6, 8, 8);

        g2d.setColor(new Color(255, 255, 255, 70));
        g2d.drawRoundRect(x + 3, y + 3, CELL_SIZE - 6, CELL_SIZE - 6, 8, 8);
    }

    private Color getPieceColor(Tetromino t) {
        return switch (t) {
            case I -> new Color(0, 200, 220);
            case O -> new Color(240, 220, 30);
            case T -> new Color(170, 60, 240);
            case S -> new Color(30, 200, 80);
            case Z -> new Color(220, 40, 50);
            case J -> new Color(40, 70, 220);
            case L -> new Color(250, 140, 40);
        };
    }

    private void drawGameOverOverlay(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Mantive estilo bonito (amarelo suave)
        g2d.setColor(new Color(255, 220, 60));
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 48));
        String txt = "GAME OVER";
        FontMetrics fm = g2d.getFontMetrics();
        int tx = (getWidth() - fm.stringWidth(txt)) / 2;
        int ty = getHeight() / 2 - fm.getHeight();
        g2d.drawString(txt, tx, ty);

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        String sub = "Press R to restart";
        int sx = (getWidth() - g2d.getFontMetrics().stringWidth(sub)) / 2;
        g2d.drawString(sub, sx, ty + 40);
    }
}
