import java.util.ArrayList;
/**
 * A custom HashMap implementation using Separate Chaining like the original java class implementation.
 *
 * @param <K> The type of keys maintained by this map.
 * @param <V> The type of mapped values.
 */
public class MyHashMap<K, V> {

    /**
     * Inner class representing a node in a linked list.
     * Each Entry stores a key-value pair and a pointer
     * to the next Entry in the same bucket.
     */
    private static class Entry<K, V> {
        K key;
        V value;
        Entry<K, V> next; // Pointer to the next node in the chain

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    // --- Class Fields ---

    /** The array of buckets, each storing the head of a linked list. */
    private Entry<K,V>[] buckets;
    private int size;
    private int capacity;

    /**
     * Constructs a new, empty MyHashMap with a default initial capacity (16).
     */
    @SuppressWarnings("unchecked")
    public MyHashMap() {
        this.capacity = 16;
        this.buckets = new Entry[capacity];
        this.size = 0;
    }

    /**
     * Internal hash function to map a key to a bucket index.
     * @param key The key to hash.
     * @return An index in the range [0, capacity-1].
     */
    private int hash(K key) {
        // Use key.hashCode() and apply a bitmask to ensure positivity
        // before applying modulo to fit within the array's capacity.
        return (key.hashCode() & 0x7fffffff) % capacity;
    }

    /**
     * @return The number of key-value pairs in this map.
     */
    public int getSize() {
        return size;
    }

    /**
     * Checks if the map contains a specific key.
     * @param key The key to search for.
     * @return true if the key is found, false otherwise.
     */
    public boolean containsKey(K key) {
        int idx = hash(key); // Find the bucket
        Entry<K,V> e = buckets[idx]; // Get the head of the list

        // Traverse the linked list in this bucket
        while (e != null) {
            if (e.key.equals(key)) return true;
            e = e.next;
        }
        return false; // Not found
    }

    /**
     * Retrieves the value associated with a specific key.
     * @param key The key whose associated value is to be returned.
     * @return The value, or null if the key was not found.
     */
    public V get(K key) {
        int idx = hash(key);
        Entry<K,V> e = buckets[idx];

        // Traverse the linked list, looking for the key
        while (e != null) {
            if (e.key.equals(key)) return e.value;
            e = e.next;
        }
        return null; // Not found
    }

    /**
     * Associates the specified value with the specified key.
     * If the key already exists, its value is updated.
     * @param key The key.
     * @param value The value.
     * @return The old value if the key existed, or null if it's a new entry.
     */
    public V put(K key, V value) {
        int idx = hash(key);
        Entry<K,V> e = buckets[idx];

        // 1. Check if the key already exists in this bucket's list
        while (e != null) {
            if (e.key.equals(key)) {
                V old = e.value;  // Store the old value
                e.value = value;  // Update with the new value
                return old;       // Return the old value
            }
            e = e.next;
        }

        // 2. Key not found - create a new Entry
        Entry<K,V> newEntry = new Entry<>(key, value, buckets[idx]);

        buckets[idx] = newEntry;
        size++;

        // 3. Check load factor and rehash if necessary
        if (size >= capacity * 0.75) {
            rehash();
        }

        // Return null because this was a new key
        return null;
    }


    /**
     * @return An ArrayList containing all keys in the map.
     */
    public ArrayList<K> keySet() {
        ArrayList<K> list = new ArrayList<>();

        // Iterate through every bucket
        for (int i = 0; i < buckets.length; i++) {
            Entry<K, V> current = buckets[i];
            while (current != null) {
                list.add(current.key);
                current = current.next;
            }
        }
        return list;
    }


    /**
     * @return An ArrayList containing all values in the map.
     */
    public ArrayList<V> values() {
        ArrayList<V> list = new ArrayList<>();

        // Iterate through every bucket
        for (int i = 0; i < buckets.length; i++) {
            Entry<K, V> current = buckets[i];
            while (current != null) {
                list.add(current.value);
                current = current.next;
            }
        }
        return list;
    }


    /**
     * Doubles the capacity of the map and re-distributes all entries.
     * This is called when the load factor (0.75) is exceeded.
     */
    @SuppressWarnings("unchecked")
    private void rehash() {
        // Store a reference to the old, smaller array
        Entry<K,V>[] old = buckets;

        // Double the capacity and create a new, empty array
        capacity *= 2;
        buckets = new Entry[capacity];
        size = 0;
        // Iterate through every bucket in the old array
        for (Entry<K,V> head : old) {
            Entry<K,V> e = head;
            // Traverse each old linked list
            while (e != null) {
                // The 'put' method handles the rehashing logic automatically
                put(e.key, e.value);
                e = e.next;
            }
        }
    }

    /**
     * Removes the mapping for a key from this map if it is present.
     * @param key The key to remove.
     * @return The value associated with the key, or null if the key was not found.
     */
    public V remove(K key) {
        int idx = hash(key);

        Entry<K,V> e = buckets[idx];
        Entry<K,V> prev = null;

        // Traverse the linked list
        while (e != null) {
            if (e.key.equals(key)) {
                // Key found, now we need to remove 'e'

                if (prev == null) {
                    // Case 1: The node to remove is the *head* of the list
                    buckets[idx] = e.next;
                } else {
                    // Case 2: The node is in the middle or end
                    prev.next = e.next;
                }

                size--;
                return e.value; // Return the value of the removed node
            }
            // Move pointers forward
            prev = e;
            e = e.next;
        }
        // Key was not found
        return null;
    }
}

