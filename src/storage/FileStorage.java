package storage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic file persistence helper using Java Object Serialization.
 * Saves and loads List<T> records to/from a dedicated binary .ser file.
 */
public class FileStorage<T extends Serializable> {
    private final File file;

    public FileStorage(String filePath) {
        this.file = new File(filePath);
        File parent = this.file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    public boolean exists() {
        return file.exists() && file.length() > 0;
    }

    public String getFilePath() {
        return file.getPath();
    }

    public void saveAll(List<T> records) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(new ArrayList<>(records));
        }
    }

    @SuppressWarnings("unchecked")
    public List<T> loadAll() throws IOException, ClassNotFoundException {
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                return (List<T>) obj;
            }
            return new ArrayList<>();
        }
    }
}
