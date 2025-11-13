package com.tetris.ui;

import com.tetris.services.GameSessionService;

import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {
    private final GameSessionService sessionService;
    private final GameWindow window;

    public MenuPanel(GameSessionService sessionService, GameWindow window) {
        this.sessionService = sessionService;
        this.window = window;
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.gridx = 0;

        JLabel title = new JLabel("TETRIS");
        title.setFont(new Font("Futura", Font.BOLD, 64));
        title.setForeground(Color.CYAN);
        add(title, gbc);

        gbc.gridy = 1;
        JTextField nameField = new JTextField(15);
        nameField.setFont(new Font("Arial", Font.PLAIN, 24));
        nameField.setHorizontalAlignment(JTextField.CENTER);
        add(nameField, gbc);

        gbc.gridy = 2;
        JButton startButton = new JButton("COMEÇAR");
        startButton.setFont(new Font("Futura", Font.BOLD, 28));
        startButton.setForeground(Color.WHITE);
        startButton.setBackground(Color.DARK_GRAY);
        startButton.setFocusPainted(false);
        add(startButton, gbc);

        startButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Digite seu nome!");
                return;
            }
            window.startGame(name);
        });
    }
}
