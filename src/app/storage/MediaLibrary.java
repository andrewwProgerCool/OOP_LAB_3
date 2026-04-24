package app.storage;

import java.util.ArrayList;
import java.util.List;

import app.domain.MediaItem;

/**
 * Stores the current working list of media items.
 */
public final class MediaLibrary {
    private final List<MediaItem> items = new ArrayList<>();

    /**
     * Returns a snapshot of the current item list.
     *
     * @return immutable item list
     */
    public List<MediaItem> items() {
        return List.copyOf(items);
    }

    /**
     * Adds a new item to the list.
     *
     * @param item item to add
     */
    public void add(MediaItem item) {
        items.add(item);
    }

    /**
     * Removes one item by zero-based index.
     *
     * @param index item index
     * @return removed item
     */
    public MediaItem remove(int index) {
        return items.remove(index);
    }

    /**
     * Returns one item by zero-based index.
     *
     * @param index item index
     * @return selected item
     */
    public MediaItem get(int index) {
        return items.get(index);
    }

    /**
     * Replaces one item at the specified zero-based index.
     *
     * @param index item index
     * @param item replacement item
     */
    public void set(int index, MediaItem item) {
        items.set(index, item);
    }

    /**
     * Returns the current number of stored items.
     *
     * @return item count
     */
    public int size() {
        return items.size();
    }

    /**
     * Replaces the current list with a new one.
     *
     * @param newItems replacement items
     */
    public void replaceAll(List<MediaItem> newItems) {
        items.clear();
        items.addAll(newItems);
    }
}
