/**
 * This class is used for the Customer's 'blacklist'.
 * @param <K> The type of elements to be stored in the set.
 */
public class MyHashSet<K> {

    // --- Class Fields ---

    /**
     * The internal map that backs this set.
     * The Key (K) is the element we store.
     * The Value (Boolean) is a dummy placeholder.
     */
    private MyHashMap<K, Boolean> map;
    /**
     * A single, static dummy object to use as the "value" in the map.
     * This saves memory by not creating a new Boolean for every entry as used is real java class.
     */
    private static final Boolean PRESENT = Boolean.TRUE;
    /**
     * Constructs a new, empty MyHashSet.
     * Initializes the internal MyHashMap.
     */
    public MyHashSet() {
        map = new MyHashMap<>();
    }

    // --- CORE PUBLIC METHODS ---

    /**
     * Adds the specified element to this set if it is not already present.
     * @param key The element to be added to the set.
     * @return {@code true} if the set did not already contain the element {@code false} otherwise.
     */
    public boolean add(K key) {
        // map.put returns the *old* value if the key existed, or null if it's new.
        // We only care if the return value is null (meaning it was a new addition).
        Boolean old = map.put(key, PRESENT);
        return old == null;
    }

    /**
     * Removes the specified element from this set if it is present.
     *
     * @param key The element to be removed from the set.
     * @return {@code true} if the set contained the element, {@code false} otherwise.
     */
    public boolean remove(K key) {
        // map.remove returns the *value* of the key being removed, or null if the key was not found.
        Boolean old = map.remove(key);
        return old != null; // 'true' if we successfully removed the 'PRESENT' value.
    }

    /**
     * Checks if this set contains the specified element.
     *
     * @param key The element to check for.
     * @return {@code true} if this set contains the element, {@code false} otherwise.
     */
    public boolean contains(K key) {
        return map.containsKey(key);
    }

    /**
     * @return {@code true} if this set contains no elements.
     */
    public boolean isEmpty() {
        return map.getSize() == 0;
    }

    /**
     * @return The number of elements in this set.
     */
    public int size() {
        return map.getSize();
    }

    /**
     * Generates a string representation of the set's keys.
     * @return A string representation of all keys in the set.
     */
    @Override
    public String toString() {
        return map.keySet().toString();
    }
}


