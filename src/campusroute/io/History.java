package campusroute.io;

import campusroute.model.Place;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/** The last few searches, kept between runs with Java serialization. */
public class History implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int LIMIT = 8;

    /** Only the ids are stored, so the history still works after the map is edited. */
    public static class Entry implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String fromId;
        private final String toId;
        private final String label;

        Entry(Place from, Place to) {
            fromId = from.getId();
            toId = to.getId();
            label = from.getName() + " to " + to.getName();
        }

        public String getFromId() {
            return fromId;
        }

        public String getToId() {
            return toId;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final LinkedList<Entry> entries = new LinkedList<>();

    /** Newest first. Searching for the same thing again moves it to the top. */
    public void add(Place from, Place to) {
        Entry entry = new Entry(from, to);
        entries.removeIf(e -> e.fromId.equals(entry.fromId) && e.toId.equals(entry.toId));
        entries.addFirst(entry);
        if (entries.size() > LIMIT) {
            entries.removeLast();
        }
    }

    public List<Entry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /** A missing or damaged file just means an empty history. */
    public static History load(File file) {
        if (file.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                return (History) in.readObject();
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                System.err.println("Could not read the history: " + e.getMessage());
            }
        }
        return new History();
    }

    public void save(File file) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(this);
        }
    }
}
