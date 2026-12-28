package campusroute.ds;

import java.util.HashMap;
import java.util.Map;

/** Union-find with path compression and union by size. Used by Kruskal's algorithm. */
public class DisjointSet<T> {

    private final Map<T, T> parent = new HashMap<>();
    private final Map<T, Integer> size = new HashMap<>();

    public void add(T item) {
        parent.putIfAbsent(item, item);
        size.putIfAbsent(item, 1);
    }

    /** Returns the leader of the group this item belongs to. */
    public T find(T item) {
        T root = item;
        while (!parent.get(root).equals(root)) {
            root = parent.get(root);
        }
        // path compression: point everything on the way directly to the root
        while (!parent.get(item).equals(root)) {
            T next = parent.get(item);
            parent.put(item, root);
            item = next;
        }
        return root;
    }

    /** Joins two groups. Returns false if they were already one group. */
    public boolean union(T a, T b) {
        T rootA = find(a);
        T rootB = find(b);
        if (rootA.equals(rootB)) {
            return false;
        }
        if (size.get(rootA) < size.get(rootB)) {
            T temp = rootA;
            rootA = rootB;
            rootB = temp;
        }
        parent.put(rootB, rootA);
        size.put(rootA, size.get(rootA) + size.get(rootB));
        return true;
    }
}
