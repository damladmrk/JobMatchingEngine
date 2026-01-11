import java.util.ArrayList; // ArrayList is allowed by the project rules

/**
 * A custom implementation of a Set, using an AVL Tree.
 * It ensures that all elements are unique (per the 'add' method)
 * and that key operations (add, remove, contains)
 * @param <E> The type of elements, which must implement Comparable.
 */
public class MyTreeSet<E extends Comparable<E>> {

    /* -------------------- NODE -------------------- */

    /**
     * Inner class representing a single node in the AVL tree.
     * It stores the value, links to children, and the node's height.
     */
    private static class Node<E> {
        E val;
        Node<E> left, right;
        int height; // Height of the *subtree* rooted at this node

        /**
         * Constructs a new node (a leaf).
         * @param v The value to store.
         */
        Node(E v) {
            val = v;
            left = null;
            right = null;
            height = 1; // A new leaf node has height 1
        }
    }

    private Node<E> root;
    private int size = 0;

    /**
     * @return The number of elements currently in the set.
     */
    public int size() { return size; }

    /* -------------------- HEIGHT & BALANCE -------------------- */

    /**
     * A null-safe helper to get the height of a node.
     * @param n The node to check.
     * @return The node's height, or 0 if the node is null.
     */
    private int height(Node<E> n) {
        return (n == null) ? 0 : n.height;
    }

    /**
     * Calculates the balance factor of a node (left height - right height).
     * @param n The node to check.
     * @return The balance factor (0 if null).
     */
    private int balance(Node<E> n) {
        return (n == null) ? 0 : height(n.left) - height(n.right);
    }

    /* -------------------- ROTATIONS -------------------- */

    /**
     * Performs a right rotation on the subtree rooted at 'y'.
     * Used to fix Left-Left or Left-Right imbalances.
     * @param y The root of the subtree to rotate.
     * @return The new root of the (rotated) subtree.
     */
    private Node<E> rotateRight(Node<E> y) {
        // Perform the rotation
        Node<E> x = y.left;
        Node<E> T2 = x.right;

        x.right = y;
        y.left = T2;

        // Update heights *after* rotation (bottom-up)
        y.height = 1 + max(height(y.left), height(y.right));
        x.height = 1 + max(height(x.left), height(x.right));

        // Return the new root
        return x;
    }

    /**
     * Performs a left rotation on the subtree rooted at 'x'.
     * Used to fix Right-Right or Right-Left imbalances.
     * @param x The root of the subtree to rotate.
     * @return The new root of the (rotated) subtree.
     */
    private Node<E> rotateLeft(Node<E> x) {
        // Perform the rotation
        Node<E> y = x.right;
        Node<E> T2 = y.left;

        y.left = x;
        x.right = T2;

        // Update heights *after* rotation (bottom-up)
        x.height = 1 + max(height(x.left), height(x.right));
        y.height = 1 + max(height(y.left), height(y.right));

        // Return the new root
        return y;
    }

    /**
     * Simple helper to find the maximum of two integers.
     */
    private int max(int a, int b) {
        return (a > b) ? a : b;
    }

    /* -------------------- ADD -------------------- */

    /**
     * Adds a value to the set.
     * @param value The value to add.
     * @return true if the value was added, false if it already exists.
     */
    public boolean add(E value) {
        // A Set does not allow duplicates.
        // Check first to avoid rebalancing a tree for no reason.
        if (contains(value)) return false;

        root = insert(root, value);
        size++;
        return true;
    }

    /**
     * Recursive helper for inserting a value and rebalancing the tree.
     * @param node The current node in the traversal.
     * @param value The value to insert.
     * @return The root of the modified subtree.
     */
    private Node<E> insert(Node<E> node, E value) {
        // 1. Standard BST insertion
        if (node == null) return new Node<>(value);

        int cmp = value.compareTo(node.val);

        if (cmp < 0) {
            node.left = insert(node.left, value);
        } else {
            node.right = insert(node.right, value);
        }

        // 2. Update the height of this ancestor node
        node.height = 1 + max(height(node.left), height(node.right));

        // 3. Get the balance factor to check for imbalance
        int bf = balance(node);

        // 4. Rebalance the tree if necessary (4 cases)

        // Case 1: Left Left
        if (bf > 1 && value.compareTo(node.left.val) < 0)
            return rotateRight(node);

        // Case 2: Right Right
        if (bf < -1 && value.compareTo(node.right.val) > 0)
            return rotateLeft(node);

        // Case 3: Left Right
        if (bf > 1 && value.compareTo(node.left.val) > 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Case 4: Right Left
        if (bf < -1 && value.compareTo(node.right.val) < 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        // No imbalance, return the unchanged node
        return node;
    }

    /* -------------------- CONTAINS -------------------- */

    /**
     * Checks if a value exists in the set. (O(log N))
     * @param value The value to search for.
     * @return true if the value is found, false otherwise.
     */
    public boolean contains(E value) {
        Node<E> cur = root;
        while (cur != null) {
            int cmp = value.compareTo(cur.val);
            if (cmp == 0) return true; // Found it
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        return false;
    }

    /* -------------------- REMOVE -------------------- */

    /**
     * Removes a value from the set.
     * @param value The value to remove.
     * @return true if the value was found and removed, false otherwise.
     */
    public boolean remove(E value) {
        // Does it exist
        if (!contains(value)) return false;

        root = removeRec(root, value);
        size--;
        return true;
    }

    /**
     * Recursive helper for removing a value and rebalancing the tree.
     * @param node The current node in the traversal.
     * @param value The value to remove.
     * @return The root of the modified subtree.
     */
    private Node<E> removeRec(Node<E> node, E value) {
        // 1. Standard BST delete
        if (node == null) return null;

        int cmp = value.compareTo(node.val);

        if (cmp < 0) {
            node.left = removeRec(node.left, value);
        } else if (cmp > 0) {
            node.right = removeRec(node.right, value);
        } else {
            // Node to delete found

            // Case 1 or 2: Node has 0 or 1 child
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                // Case 3: Node has 2 children
                Node<E> min = getMin(node.right);
                node.val = min.val;
                node.right = removeRec(node.right, min.val);
            }
        }

        // 1. Is it one node tree, 'node' is now null
        if (node == null) return null;

        // 2. Update height
        node.height = 1 + max(height(node.left), height(node.right));

        // 3. Get balance factor and rebalance
        int bf = balance(node);

        // Case 1: Left Left
        if (bf > 1 && balance(node.left) >= 0)
            return rotateRight(node);

        // Case 2: Left Right
        if (bf > 1 && balance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Case 3: Right Right
        if (bf < -1 && balance(node.right) <= 0)
            return rotateLeft(node);

        // Case 4: Right Left
        if (bf < -1 && balance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        // No imbalance, return the node
        return node;
    }

    /**
     * Helper to find the smallest (left-most) node in a subtree.
     * @param n The root of the subtree to search.
     * @return The node with the minimum value.
     */
    private Node<E> getMin(Node<E> n) {
        while (n.left != null) n = n.left;
        return n;
    }

    /* -------------------- ITERATOR -------------------- */

    /**
     * A custom, simplified iterator interface.
     * This avoids importing java.util.Iterator.
     */
    public interface MyIterator<T> {
        boolean hasNext();
        T next();
    }

    /**
     * Creates and returns a new iterator for this set.
     * The iterator performs an in-order traversal using a stack.
     * @return A 'MyIterator' object.
     */
    public MyIterator<E> iterator() {
        return new MyIterator<E>() {
            MiniStack<Node<E>> st = new MiniStack<>();
            Node<E> cur = root;

            /**
             * @return true if the iteration has more elements.
             */
            public boolean hasNext() {
                return (cur != null || !st.isEmpty());
            }

            /**
             * @return The next element in the in-order traversal.
             */
            public E next() {
                // 1. Traverse all the way down the left-most branch
                while (cur != null) {
                    st.push(cur); // Push each node onto the stack
                    cur = cur.left;
                }

                // 2. Pop the last (left-most) node
                Node<E> node = st.pop();

                // 3. Prepare for the next call:
                // Move to the right subtree to find the *next* smallest
                cur = node.right;

                // 4. Return the value of the popped node
                return node.val;
            }
        };
    }

    /* -------------------- MINI STACK -------------------- */

    /**
     * A very simple Stack implementation, built on top of the
     * allowed java.util.ArrayList.
     * This is required for the non-recursive iterator.
     */
    private static class MiniStack<T> {
        private ArrayList<T> list = new ArrayList<>();

        /** Pushes an item onto the top of this stack. */
        void push(T x) { list.add(x); }

        /** Removes and returns the item at the top of this stack. */
        T pop() {
            int n = list.size();
            T val = list.get(n - 1); // Get the last item
            list.remove(n - 1);     // Remove the last item
            return val;
        }


        /** @return true if the stack is empty. */
        boolean isEmpty() { return list.size() == 0; }
    }
}



