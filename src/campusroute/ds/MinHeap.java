package campusroute.ds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Binary min-heap stored in an array list.
 * The children of index i are at 2i + 1 and 2i + 2.
 */
public class MinHeap<T> {

    private final List<T> items = new ArrayList<>();
    private final Comparator<? super T> order;

    public MinHeap(Comparator<? super T> order) {
        this.order = order;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    /** Adds an item. O(log n) */
    public void add(T item) {
        items.add(item);
        siftUp(items.size() - 1);
    }

    /** Removes and returns the smallest item. O(log n) */
    public T removeMin() {
        if (items.isEmpty()) {
            throw new NoSuchElementException("The heap is empty");
        }
        T smallest = items.get(0);
        T last = items.remove(items.size() - 1);
        if (!items.isEmpty()) {
            items.set(0, last);
            siftDown(0);
        }
        return smallest;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (order.compare(items.get(i), items.get(parent)) >= 0) {
                return;
            }
            swap(i, parent);
            i = parent;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int smallest = i;
            for (int child = 2 * i + 1; child <= 2 * i + 2; child++) {
                if (child < items.size()
                        && order.compare(items.get(child), items.get(smallest)) < 0) {
                    smallest = child;
                }
            }
            if (smallest == i) {
                return;
            }
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int i, int j) {
        T temp = items.get(i);
        items.set(i, items.get(j));
        items.set(j, temp);
    }
}
