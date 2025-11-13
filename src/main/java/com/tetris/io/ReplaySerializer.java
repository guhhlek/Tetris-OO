import java.io.*;
import java.util.List;

import com.tetris.domain.model.GameEvent;

public class ReplaySerializer {
    public static void save(File file, List<GameEvent> events) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(events);
        }
    }

    @SuppressWarnings("unchecked")
    public static List<GameEvent> load(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<GameEvent>) ois.readObject();
        }
    }
}

// GameEvent must implement Serializable
