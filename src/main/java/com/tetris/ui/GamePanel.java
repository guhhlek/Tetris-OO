package com.tetris.ui;

import com.tetris.domain.model.Board;
import com.tetris.domain.model.Tetromino;
import com.tetris.domain.model.Position;
import com.tetris.engine.GameEngine;

import javax.swing.*;
import java.awt.*;

/**
 * Painel de jogo com rendering moderno (fundo preto, peças com degradê).
 */
public class GamePanel extends JPanel {
    private final GameEngine engine;
    private final int cellSize = 28; // pixels
    private final int border = 10;

    public GamePanel(GameEngine engine) {
        this.engine = engine;
        int w = Board.WIDTH * cellSize + border * 2;
        int h = Board.HEIGHT * cellSize + border * 2;
        setPreferredSize(new Dimension(w, h));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // background subtle vignette
        Paint old = g.getPaint();
        int w = getWidth(), h = getHeight();
        g.setPaint(new RadialGradientPaint(w / 2f, h / 3f, Math.max(w, h),
                new float[] { 0f, 1f }, new Color[] { new Color(0x222222), Color.BLACK }));
        g.fillRect(0, 0, w, h);
        g.setPaint(old);

        // draw grid lines (thin, subtle)
        Board board = engine.getBoard();
        boolean[][] grid = board.getGridCopy();
        g.setColor(new Color(0x202020));
        for (int y = 0; y <= Board.HEIGHT; y++) {
            g.drawLine(border, border + y * cellSize, border + Board.WIDTH * cellSize, border + y * cellSize);
        }
        for (int x = 0; x <= Board.WIDTH; x++) {
            g.drawLine(border + x * cellSize, border, border + x * cellSize, border + Board.HEIGHT * cellSize);
        }

        // draw locked cells
        for (int y = 0; y < Board.HEIGHT; y++) {
            for (int x = 0; x < Board.WIDTH; x++) {
                if (grid[y][x]) {
                    drawCell(g, x, y, new Color(0x505050), true);
                }
            }
        }

        // draw current piece
        Tetromino cur = engine.getCurrent();
        Position p = engine.getCurrentPos();
        int rot = engine.getCurrentRotation();
        if (cur != null && p != null) {
            int[][] shape = cur.getShape(rot);
            Color base = cur.getBaseColor();
            for (int ry = 0; ry < 4; ry++) {
                for (int rx = 0; rx < 4; rx++) {
                    if (shape[ry][rx] == 1) {
                        int bx = p.x() + rx;
                        int by = p.y() + ry;
                        if (by >= 0)
                            drawCell(g, bx, by, base, false);
                    }
                }
            }
        }

        // HUD: score
        g.setColor(Color.LIGHT_GRAY);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 14f));
        g.drawString("Score: " + engine.getScore(), border, border + Board.HEIGHT * cellSize + 24);

        g.dispose();
    }

    private void drawCell(Graphics2D g, int boardX, int boardY, Color base, boolean locked) {
        int x = border + boardX * cellSize;
        int y = border + boardY * cellSize;
        int pad = 3;
        int w = cellSize - pad * 2;
        int h = cellSize - pad * 2;

        // gradient from brighter to darker for "degrade"
        Color c1 = base.brighter();
        Color c2 = base.darker().darker();
        GradientPaint gp = new GradientPaint(x + pad, y + pad, c1, x + pad, y + pad + h, c2);
        Paint old = g.getPaint();
        g.setPaint(gp);
        g.fillRoundRect(x + pad, y + pad, w, h, 8, 8);

        // border glow
        if (!locked) {
            g.setColor(new Color(255, 255, 255, 30));
            g.drawRoundRect(x + pad, y + pad, w, h, 8, 8);
        } else {
            g.setColor(new Color(0, 0, 0, 120));
            g.drawRoundRect(x + pad, y + pad, w, h, 6, 6);
        }
        g.setPaint(old);
    }
}
