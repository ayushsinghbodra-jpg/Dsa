/*
 * Learning perspective for LruAndLfuCache
 *
 * 1. Core idea:
 *    - LRU (Least Recently Used): Evicts the element that hasn't been accessed for the longest time.
 *      Mechanism: Combines a HashMap (O(1) key lookup) with a Doubly Linked List (O(1) insertion/deletion).
 *      Most recently accessed items sit at the HEAD; least recently used items sit at the TAIL.
 *    - LFU (Least Frequently Used): Evicts the element accessed the fewest number of times.
 *      Tie-breaker: If multiple keys share the minimum frequency, evict the LRU among them!
 *      Mechanism: Uses keyToNode map + freqToList map (mapping each frequency to its own DoublyLinkedList)
 *      and tracks 'minFreq'.
 *
 * 2. Why it matters:
 *    - Caching is ubiquitous across computer systems: CPU caches, OS page replacement, Redis, and database query caching.
 *    - Achieving strictly O(1) time for BOTH get() and put() is a classic system design / DSA challenge.
 *
 * 3. Line-by-Line Mental Model:
 *    - LRU Cache:
 *        Dummy sentinels head and tail eliminate messy null edge cases.
 *        get(key): map.get() -> moveToHead(node) -> return value.
 *        put(key, val):
 *          - If exists: update val, moveToHead(node).
 *          - If full: removeTail() (LRU), remove from map.
 *          - Insert new node at head, put in map.
 *    - LFU Cache:
 *        updateFrequency(node):
 *          - Remove node from its current frequency list.
 *          - If old frequency was minFreq and that list is now empty, increment minFreq++.
 *          - node.freq++.
 *          - Add node to head of list for node.freq.
 */

import java.util.HashMap;
import java.util.Map;

/**
 * LRU (Least Recently Used) and LFU (Least Frequently Used) Cache Implementations.
 * All get() and put() operations run in strictly O(1) time.
 */
public class LruAndLfuCache {

    // ==========================================
    // 1. LRU CACHE IMPLEMENTATION
    // ==========================================
    public static class LRUCache {
        /** Internal node storing key, value, and bidirectional pointers */
        private static class Node {
            int key;        // Needed during eviction to remove entry from the map
            int val;        // Data payload
            Node prev;      // Link toward head (more recently used)
            Node next;      // Link toward tail (less recently used)

            Node(int key, int val) { 
                this.key = key; 
                this.val = val; 
            }
        }

        private final int capacity;            // Maximum number of entries allowed
        private final Map<Integer, Node> map;  // Fast O(1) key -> Node lookup
        private final Node head;               // Pseudo-head sentinel (always points to MRU)
        private final Node tail;               // Pseudo-tail sentinel (always points to LRU)

        /**
         * Initializes LRU cache with given capacity.
         * Creates dummy head and tail sentinel nodes.
         *
         * @param capacity positive maximum capacity
         */
        public LRUCache(int capacity) {
            this.capacity = capacity;
            this.map = new HashMap<>();

            // Sentinels: Dummy head and tail nodes avoid null pointer checks during link/unlink!
            this.head = new Node(-1, -1);
            this.tail = new Node(-1, -1);
            head.next = tail; // Head points forward to tail
            tail.prev = head; // Tail points backward to head
        }

        /**
         * Retrieves the value associated with key in O(1) time.
         * Accessing a key marks it as Most Recently Used (moves it to head).
         *
         * @param key lookup key
         * @return stored value, or -1 if key does not exist
         */
        public int get(int key) {
            // Case 1: Key does not exist in cache
            if (!map.containsKey(key)) {
                return -1;
            }

            // Case 2: Key exists
            Node node = map.get(key);

            // Since it was accessed, move it to the front (Most Recently Used)
            moveToHead(node);

            // Return its value
            return node.val;
        }

        /**
         * Inserts or updates a key-value pair in O(1) time.
         * If capacity is exceeded, evicts the Least Recently Used item.
         *
         * @param key   entry key
         * @param value entry value
         */
        public void put(int key, int value) {
            if (capacity <= 0) {
                return;
            }

            // Case 1: Key already present in cache -> update value and refresh recency
            if (map.containsKey(key)) {
                Node node = map.get(key);
                node.val = value; // Update value
                moveToHead(node); // Move to MRU position
            } 
            // Case 2: Brand new key
            else {
                // If capacity is full, evict the least recently used element (right before tail)
                if (map.size() >= capacity) {
                    Node lru = removeTail();   // Unlink from list
                    map.remove(lru.key);       // Remove from hash map using the stored key
                }

                // Allocate and insert the new node
                Node newNode = new Node(key, value);
                map.put(key, newNode);         // Register in map
                addToHead(newNode);            // Place at head as MRU
            }
        }

        /** Inserts node right after head sentinel (marks as most recently used) */
        private void addToHead(Node node) {
            node.next = head.next;
            node.prev = head;
            head.next.prev = node;
            head.next = node;
        }

        /** Unlinks an existing node from its neighbors in O(1) time */
        private void removeNode(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
        }

        /** Moves an existing node to the head of the list */
        private void moveToHead(Node node) {
            removeNode(node); // Step 1: Detach from current position
            addToHead(node);  // Step 2: Attach immediately behind head
        }

        /** Removes and returns the least recently used node (node immediately before tail sentinel) */
        private Node removeTail() {
            Node res = tail.prev; // Identify true LRU element
            removeNode(res);      // Unlink it
            return res;           // Return for map eviction
        }
    }

    // ==========================================
    // 2. LFU CACHE IMPLEMENTATION
    // ==========================================
    public static class LFUCache {
        /** Internal node tracking key, val, usage frequency, and list pointers */
        private static class Node {
            int key, val, freq;
            Node prev, next;

            Node(int key, int val) {
                this.key = key;
                this.val = val;
                this.freq = 1; // New nodes start with access frequency = 1
            }
        }

        /** Doubly linked list of nodes sharing the exact same frequency */
        private static class DoublyLinkedList {
            Node head, tail; // Dummy sentinels
            int size;        // Node count in this frequency list

            DoublyLinkedList() {
                head = new Node(-1, -1);
                tail = new Node(-1, -1);
                head.next = tail;
                tail.prev = head;
                size = 0;
            }

            /** Adds node at the head (Most Recently Used among this frequency group) */
            void addFirst(Node node) {
                node.next = head.next;
                node.prev = head;
                head.next.prev = node;
                head.next = node;
                size++;
            }

            /** Removes specified node in O(1) */
            void remove(Node node) {
                node.prev.next = node.next;
                node.next.prev = node.prev;
                size--;
            }

            /** Removes and returns the Least Recently Used node in this frequency list */
            Node removeLast() {
                if (size == 0) return null;
                Node last = tail.prev; // Item closest to tail is the least recently used
                remove(last);
                return last;
            }
        }

        private final int capacity;                                  // Cache capacity
        private int minFreq;                                         // Smallest active frequency count
        private final Map<Integer, Node> keyToNode;                  // Key -> Node mapping
        private final Map<Integer, DoublyLinkedList> freqToList;     // Frequency -> DoublyLinkedList of nodes

        /**
         * Initializes LFU cache.
         *
         * @param capacity maximum allowed elements
         */
        public LFUCache(int capacity) {
            this.capacity = capacity;
            this.minFreq = 0;
            this.keyToNode = new HashMap<>();
            this.freqToList = new HashMap<>();
        }

        /**
         * Retrieves value of key in O(1) time and increments its access frequency.
         *
         * @param key lookup key
         * @return value or -1 if not found
         */
        public int get(int key) {
            if (!keyToNode.containsKey(key)) {
                return -1;
            }
            Node node = keyToNode.get(key);
            // Increment frequency and promote node to next frequency list
            updateFrequency(node);
            return node.val;
        }

        /**
         * Inserts or updates key-value pair in O(1) time.
         *
         * @param key   entry key
         * @param value entry value
         */
        public void put(int key, int value) {
            if (capacity <= 0) {
                return;
            }

            // Case 1: Key already exists -> update value and increment frequency
            if (keyToNode.containsKey(key)) {
                Node node = keyToNode.get(key);
                node.val = value;
                updateFrequency(node);
            } 
            // Case 2: New key
            else {
                // If capacity is reached, evict the LFU node (breaking ties via LRU)
                if (keyToNode.size() >= capacity) {
                    // Get list of nodes with minimum frequency
                    DoublyLinkedList minList = freqToList.get(minFreq);
                    // Remove least recently used node from that list
                    Node evicted = minList.removeLast();
                    // Remove evicted node from key map
                    keyToNode.remove(evicted.key);
                }

                // Create new node with frequency = 1
                Node newNode = new Node(key, value);
                keyToNode.put(key, newNode);

                // For a brand new node, minimum frequency is reset to 1
                minFreq = 1;

                // Add node to frequency list for frequency 1
                freqToList.computeIfAbsent(1, k -> new DoublyLinkedList()).addFirst(newNode);
            }
        }

        /**
         * Increments node frequency and moves it from freqToList[f] to freqToList[f + 1].
         */
        private void updateFrequency(Node node) {
            int oldFreq = node.freq;
            DoublyLinkedList oldList = freqToList.get(oldFreq);

            // Step 1: Remove node from its current frequency list
            oldList.remove(node);

            // Step 2: If this was the minFreq list and it is now empty,
            // the new global minimum frequency must be oldFreq + 1!
            if (oldFreq == minFreq && oldList.size == 0) {
                minFreq++;
            }

            // Step 3: Increment node's frequency counter
            node.freq++;

            // Step 4: Insert node into the list for the incremented frequency
            freqToList.computeIfAbsent(node.freq, k -> new DoublyLinkedList()).addFirst(node);
        }
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== LRU & LFU Cache Demonstration ===");

        // 1. LRU Cache Test (Capacity = 2)
        System.out.println("\n--- 1. Testing LRU Cache (Capacity = 2) ---");
        LRUCache lru = new LRUCache(2);
        lru.put(1, 10);
        lru.put(2, 20);
        System.out.println("get(1): " + lru.get(1)); // returns 10, marks key 1 as MRU
        lru.put(3, 30);                             // evicts key 2 (key 1 was accessed, so 2 was LRU)
        System.out.println("get(2) (evicted): " + lru.get(2)); // returns -1
        System.out.println("get(3): " + lru.get(3)); // returns 30
        System.out.println("get(1): " + lru.get(1)); // returns 10

        // 2. LFU Cache Test (Capacity = 2)
        System.out.println("\n--- 2. Testing LFU Cache (Capacity = 2) ---");
        LFUCache lfu = new LFUCache(2);
        lfu.put(1, 100);
        lfu.put(2, 200);
        System.out.println("get(1): " + lfu.get(1)); // key 1 freq=2, key 2 freq=1
        lfu.put(3, 300);                             // evicts key 2 (least frequent, freq=1)
        System.out.println("get(2) (evicted): " + lfu.get(2)); // returns -1
        System.out.println("get(3): " + lfu.get(3)); // returns 300, key 3 freq=2
        System.out.println("get(1): " + lfu.get(1)); // returns 100, key 1 freq=3
    }
}
