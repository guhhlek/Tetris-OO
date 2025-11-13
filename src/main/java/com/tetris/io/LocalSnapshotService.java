package com.tetris.io;

import com.tetris.domain.model.Board;

import java.io.*;

public class LocalSnapshotService {

    public static void saveSnapshot(File file, Board board) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(boardToPrimitive(board));
        }
    }

    public static boolean[][] loadSnapshot(File file) throws IOException, ClassNotFoundException {
        try (FileInputStream fis = new FileInputStream(file);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (boolean[][]) ois.readObject();
        }
    }

    // Convert board to a simple primitive array (easier to serialize/restore)
    private static boolean[][] boardToPrimitive(Board board) {
        return board.getGridCopy();
    }
}
