/*
 * Learning perspective for BinaryHeapAndPriorityQueue
 *
 * 1. Core idea:
 *    A Binary Heap is a Complete Binary Tree represented efficiently within a contiguous array
 *    without storing explicit pointer references:
 *      - Parent of index i:      (i - 1) / 2
 *      - Left child of index i:   2 * i + 1
 *      - Right child of index i:  2 * i + 2
 *    Heap Invariant (Min-Heap): The value of every parent node is <= the values of its children.
 *    Thus, the minimum element ALWAYS resides at index 0 (the root).
 *
 * 2. Why it matters (The Indexed Priority Queue Breakthrough):
 *    - Standard PriorityQueues allow O(1) peek, O(log n) push, and O(log n) poll,
 *      BUT updating an existing item (decreaseKey) takes O(n) because searching for the item is linear.
 *    - An Indexed Priority Queue (IPQ) solves this by maintaining an INVERSE INDEX TABLE (qp):
 *        pq[i]     = the keyId sitting at heap position i
 *        qp[keyId] = the heap position i of keyId (qp is the mathematical inverse: qp[pq[i]] == i)
 *      This allows decreaseKey / updateKey in strictly O(log n) time, which is essential
 *      for optimal Dijkstra's Shortest Path and Prim's Minimum Spanning Tree algorithms!
 *
 * 3. Line-by-Line Mental Model:
 *    - Sift Up (Bubble Up): Compare with parent ((i - 1) / 2). If smaller, swap and repeat up to root.
 *    - Sift Down (Bubble Down): Compare with both left (2*i + 1) and right (2*i + 2) children.
 *      Swap with the smaller child and repeat down to leaves.
 *    - Heapify in O(n): Sift down from (size / 2 - 1) down to 0. Leaves are already valid heaps.
 */

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * Binary Heap, Priority Queue, and Indexed Priority Queue (IPQ).
 * Implements standard array-backed Min-Heap and Indexed Min-Priority Queue.
 */
public class BinaryHeapAndPriorityQueue {

    // ==========================================
    // 1. MIN-HEAP IMPLEMENTATION FROM SCRATCH
    // ==========================================
    public static class MinHeap {
        private int[] data; // Dynamic array storing heap elements in level order
        private int size;   // Number of active elements in heap

        /**
         * Initializes an empty Min-Heap with specified initial capacity.
         */
        public MinHeap(int capacity) {
            this.data = new int[Math.max(capacity, 10)];
            this.size = 0;
        }

        /**
         * Builds a valid Min-Heap from an arbitrary array in O(n) linear time.
         * (Floyd's Heap Construction Algorithm).
         */
        public MinHeap(int[] initial) {
            // Clone array so external mutations don't alter heap state
            this.data = initial.clone();
            this.size = initial.length;

            // Sift down all non-leaf nodes in reverse order:
            // Indices [size / 2 ... size - 1] are leaves and already satisfy heap invariant.
            // Sifting down from the lowest internal node (size / 2 - 1) down to root 0
            // constructs the heap in Sigma (n / 2^(h+1)) * O(h) = Theta(n) time!
            for (int i = size / 2 - 1; i >= 0; i--) {
                siftDown(i);
            }
        }

        public int size() { return size; }
        public boolean isEmpty() { return size == 0; }

        /**
         * Returns the minimum element without removing it in O(1) time.
         */
        public int peek() {
            if (isEmpty()) {
                throw new NoSuchElementException("Heap is empty");
            }
            // Root is always at index 0
            return data[0];
        }

        /**
         * Inserts a new element into the heap in O(log n) time.
         */
        public void push(int val) {
            // Expand backing array if capacity is reached
            ensureCapacity();

            // Step 1: Place new value at the next available leaf position (at index 'size')
            data[size] = val;

            // Step 2: Sift up the newly inserted value to restore heap invariant
            siftUp(size);

            // Step 3: Increment heap size
            size++;
        }

        /**
         * Removes and returns the minimum element (root) in O(log n) time.
         */
        public int poll() {
            if (isEmpty()) {
                throw new NoSuchElementException("Heap is empty");
            }

            // Step 1: Save the root minimum value to return
            int minVal = data[0];

            // Step 2: Move the last leaf element to the root position
            data[0] = data[size - 1];
            size--; // Decrement size to remove the last leaf

            // Step 3: Sift down the new root if any elements remain
            if (size > 0) {
                siftDown(0);
            }

            return minVal;
        }

        /**
         * Sifts an element up the tree until parent <= element.
         */
        private void siftUp(int idx) {
            int current = idx;

            // While we have not reached the root (current > 0)
            while (current > 0) {
                // Compute index of parent node in complete binary tree
                int parent = (current - 1) / 2;

                // If current child is strictly smaller than parent, heap invariant is violated!
                if (data[current] < data[parent]) {
                    swap(current, parent); // Swap child with parent
                    current = parent;      // Move current pointer up to parent position
                } else {
                    // Invariant satisfied: child is >= parent, stop sifting
                    break;
                }
            }
        }

        /**
         * Sifts an element down the tree until element <= both children.
         */
        private void siftDown(int idx) {
            int current = idx;

            // While current node has at least a left child (2 * current + 1 < size)
            while (2 * current + 1 < size) {
                int left = 2 * current + 1;
                int right = 2 * current + 2;

                // Determine which child holds the smaller value
                int smallest = left; // Assume left child is smaller initially

                // If right child exists and is strictly smaller than left child
                if (right < size && data[right] < data[left]) {
                    smallest = right; // Right child is smaller
                }

                // If the smaller child is strictly smaller than current node, swap!
                if (data[smallest] < data[current]) {
                    swap(current, smallest);
                    current = smallest; // Follow element down into the child position
                } else {
                    // Invariant satisfied: current is <= both children
                    break;
                }
            }
        }

        private void swap(int i, int j) {
            int tmp = data[i];
            data[i] = data[j];
            data[j] = tmp;
        }

        private void ensureCapacity() {
            if (size == data.length) {
                data = Arrays.copyOf(data, data.length * 2);
            }
        }
    }

    // ==========================================
    // 2. INDEXED PRIORITY QUEUE (IPQ)
    // ==========================================
    /**
     * An Indexed Min-Priority Queue associates integer keys (keyId in [0 ... maxN - 1])
     * with comparable priority values.
     *
     * Enables O(log n) decreaseKey, delete, and contains checks by tracking heap indices.
     */
    public static class IndexedMinPriorityQueue<T extends Comparable<T>> {
        private final int maxN;  // Maximum number of distinct key IDs
        private int size;        // Current number of keys stored
        private final int[] pq;  // Priority Queue: pq[i] = keyId at heap position i
        private final int[] qp;  // Inverse Map:     qp[keyId] = heap position i (-1 if keyId not in queue)
        private final T[] keys;  // Value Table:     keys[keyId] = priority value of keyId

        @SuppressWarnings("unchecked")
        public IndexedMinPriorityQueue(int maxN) {
            this.maxN = maxN;
            this.size = 0;
            this.keys = (T[]) new Comparable[maxN];
            this.pq = new int[maxN];
            this.qp = new int[maxN];

            // Initialize all inverse positions to -1 (indicating key is not present)
            Arrays.fill(qp, -1);
        }

        /** Checks if a key ID is currently in the queue in O(1) time */
        public boolean contains(int keyId) {
            validateKey(keyId);
            return qp[keyId] != -1;
        }

        /**
         * Associates keyId with priority 'key' and inserts into IPQ in O(log n) time.
         */
        public void insert(int keyId, T key) {
            validateKey(keyId);
            if (contains(keyId)) {
                throw new IllegalArgumentException("Key already in IPQ: " + keyId);
            }

            // Store priority value
            keys[keyId] = key;

            // Place keyId at the end of the heap
            pq[size] = keyId;

            // Record heap position in the inverse map
            qp[keyId] = size;

            // Sift up to restore heap invariant
            siftUp(size);

            size++;
        }

        /** Returns keyId with minimum priority in O(1) */
        public int minKeyId() {
            if (size == 0) throw new NoSuchElementException("IPQ is empty");
            return pq[0];
        }

        /** Returns minimum priority value in O(1) */
        public T minKey() {
            if (size == 0) throw new NoSuchElementException("IPQ is empty");
            return keys[pq[0]];
        }

        /**
         * Removes and returns the keyId with minimum priority in O(log n) time.
         */
        public int pollMinKeyId() {
            if (size == 0) throw new NoSuchElementException("IPQ is empty");

            int minId = pq[0]; // Key ID with minimum priority

            // Swap root with the last element
            swap(0, size - 1);
            size--;

            // Sift down new root
            siftDown(0);

            // Mark evicted keyId as absent
            qp[minId] = -1;
            keys[minId] = null;

            return minId;
        }

        /**
         * Decreases the priority value associated with keyId in O(log n) time.
         * The cornerstone of Dijkstra's algorithm!
         */
        public void decreaseKey(int keyId, T newKey) {
            validateKey(keyId);
            if (!contains(keyId)) {
                throw new NoSuchElementException("Key not in IPQ: " + keyId);
            }
            if (newKey.compareTo(keys[keyId]) >= 0) {
                throw new IllegalArgumentException("New key must be strictly smaller than current key");
            }

            // Update priority value
            keys[keyId] = newKey;

            // Sift up from its known position in O(log n) using inverse table lookup qp[keyId]!
            siftUp(qp[keyId]);
        }

        private void siftUp(int i) {
            while (i > 0) {
                int p = (i - 1) / 2;
                // Compare priority values of keys at heap positions i and p
                if (keys[pq[i]].compareTo(keys[pq[p]]) < 0) {
                    swap(i, p);
                    i = p;
                } else {
                    break;
                }
            }
        }

        private void siftDown(int i) {
            while (2 * i + 1 < size) {
                int left = 2 * i + 1;
                int right = 2 * i + 2;
                int best = left;

                if (right < size && keys[pq[right]].compareTo(keys[pq[left]]) < 0) {
                    best = right;
                }

                if (keys[pq[best]].compareTo(keys[pq[i]]) < 0) {
                    swap(i, best);
                    i = best;
                } else {
                    break;
                }
            }
        }

        /**
         * Swaps heap positions i and j, updating both pq and inverse map qp simultaneously.
         */
        private void swap(int i, int j) {
            int keyI = pq[i];
            int keyJ = pq[j];

            // Swap keys in heap array
            pq[i] = keyJ;
            pq[j] = keyI;

            // Update inverse lookup table so qp points to new heap positions
            qp[keyI] = j;
            qp[keyJ] = i;
        }

        private void validateKey(int keyId) {
            if (keyId < 0 || keyId >= maxN) {
                throw new IndexOutOfBoundsException("Invalid keyId: " + keyId);
            }
        }
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== Binary Heap & Priority Queue Demonstration ===");

        // 1. MinHeap O(n) construction and drain
        int[] values = {15, 10, 20, 8, 12, 25, 6, 18};
        System.out.println("1. Testing O(N) Bottom-Up MinHeap Construction with: " + Arrays.toString(values));
        MinHeap heap = new MinHeap(values);
        System.out.print("   Extracted elements in sorted order: ");
        while (!heap.isEmpty()) {
            System.out.print(heap.poll() + " ");
        }
        System.out.println();

        // 2. Indexed Priority Queue test
        System.out.println("\n2. Testing Indexed Min Priority Queue (IPQ):");
        IndexedMinPriorityQueue<Integer> ipq = new IndexedMinPriorityQueue<>(10);
        ipq.insert(0, 50); // node 0 has dist 50
        ipq.insert(1, 30); // node 1 has dist 30
        ipq.insert(2, 70); // node 2 has dist 70
        System.out.printf("   Current Min: Node %d (dist %d)%n", ipq.minKeyId(), ipq.minKey());

        // Decrease distance of node 2 from 70 to 10
        System.out.println("   Decreasing node 2 distance from 70 to 10 via decreaseKey()...");
        ipq.decreaseKey(2, 10);
        System.out.printf("   New Min: Node %d (dist %d)%n", ipq.minKeyId(), ipq.minKey());

        System.out.print("   Draining IPQ: ");
        while (ipq.size > 0) {
            int id = ipq.pollMinKeyId();
            System.out.printf("[Node %d] ", id);
        }
        System.out.println();
    }
}
