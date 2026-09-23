/*
 * Learning perspective for SinglyAndDoublyLinkedList
 *
 * 1. Core idea:
 *    Unlike arrays which occupy contiguous blocks of memory, Linked Lists store elements as discrete
 *    Node objects in heap memory, connected dynamically through reference pointers.
 *    - Singly Linked List: Each node holds data and a 'next' pointer (forward-only traversal).
 *    - Doubly Linked List: Each node holds data, a 'next' pointer, AND a 'previous' pointer (bidirectional traversal).
 *
 * 2. Why it matters:
 *    - Insertions and deletions at known pointer locations are strictly O(1) without requiring memory shifting.
 *    - Dynamic sizing: No need to pre-allocate capacity or reallocate/copy memory on resize.
 *    - Doubly linked lists allow O(1) node deletion and two-way traversal, making them the backbone
 *      of LRU caches, Deques, and OS process schedulers.
 *
 * 3. Line-by-Line Mental Model:
 *    - Inserting node X between A and B:
 *        X.next = B
 *        X.prev = A
 *        A.next = X
 *        B.prev = X
 *    - Unlinking node X between A and B:
 *        A.next = X.next
 *        B.prev = X.prev
 *        (X is now disconnected and reclaimed by Garbage Collector)
 *    - Bidirectional search optimization in DoublyList:
 *        If index < size / 2 -> scan forward from head.
 *        If index >= size / 2 -> scan backward from tail!
 */

/**
 * Singly and Doubly Linked List Implementation.
 */
public class SinglyAndDoublyLinkedList {

	/**
	 * ==========================================
	 * 1. SINGLY LINKED LIST IMPLEMENTATION
	 * ==========================================
	 */
	public static final class SinglyList {
		private Node head;  // Reference to the first node in the list (null if empty)
		private Node tail;  // Reference to the last node in the list (null if empty)
		private int size;   // Number of active nodes currently stored

		/** Internal node structure for singly linked list */
		private static final class Node {
			private final int value; // Data payload
			private Node next;       // Pointer to succeeding node in sequence

			private Node(int value) {
				this.value = value;
				this.next = null;
			}
		}

		/**
		 * Returns the current element count in O(1) time.
		 */
		public int size() {
			return size;
		}

		/**
		 * Inserts a new node at the very beginning of the list in O(1) time.
		 *
		 * @param value integer value to insert
		 */
		public void addFirst(int value) {
			// Allocate new node with the specified value
			Node node = new Node(value);

			// Point new node's next reference to the current head
			node.next = head;

			// Reassign head pointer to this newly created node
			head = node;

			// If list was previously empty, the head node is ALSO the tail node
			if (tail == null) {
				tail = node;
			}

			// Increment element counter
			size++;
		}

		/**
		 * Appends a new node at the end of the list in O(1) time using the tail pointer.
		 *
		 * @param value integer value to append
		 */
		public void addLast(int value) {
			Node node = new Node(value);

			// If list is empty, both head and tail point to this sole node
			if (tail == null) {
				head = tail = node;
			} else {
				// Link current tail's next to the new node
				tail.next = node;
				// Advance tail pointer to the new node
				tail = node;
			}

			size++;
		}

		/**
		 * Inserts an element at an arbitrary zero-based index in O(index) time.
		 *
		 * @param index 0-based position to insert at
		 * @param value value to insert
		 */
		public void addAt(int index, int value) {
			// Ensure requested index is within valid insertion bounds [0 ... size]
			checkPosition(index, size);

			// Fast path 1: Inserting at head
			if (index == 0) {
				addFirst(value);
				return;
			}

			// Fast path 2: Inserting at tail
			if (index == size) {
				addLast(value);
				return;
			}

			// General path: Find node immediately preceding target index (index - 1)
			Node previous = nodeAt(index - 1);
			Node node = new Node(value);

			// Splice new node into the chain:
			// 1. Connect new node's next to previous's next
			node.next = previous.next;
			// 2. Point previous's next to new node
			previous.next = node;

			size++;
		}

		/**
		 * Removes and returns the element at the head of the list in O(1) time.
		 *
		 * @return value of the removed head node
		 */
		public int removeFirst() {
			// Cannot remove from an empty list
			ensureNotEmpty();

			// Store value to return
			int value = head.value;

			// Advance head reference to skip the first node
			head = head.next;
			size--;

			// If list became empty after removal, tail must also be reset to null
			if (size == 0) {
				tail = null;
			}

			return value;
		}

		/**
		 * Removes and returns the element at a specific index in O(index) time.
		 *
		 * @param index 0-based index of element to remove
		 * @return value of the removed node
		 */
		public int removeAt(int index) {
			// Bounds check: 0 <= index < size
			checkIndex(index, size);

			// Special case: removing head
			if (index == 0) {
				return removeFirst();
			}

			// Find node right before the one to be deleted
			Node previous = nodeAt(index - 1);
			int value = previous.next.value;

			// If we are deleting the current tail, previous becomes the new tail!
			if (previous.next == tail) {
				tail = previous;
			}

			// Bypass the deleted node: connect previous directly to previous.next.next
			previous.next = previous.next.next;
			size--;

			return value;
		}

		/**
		 * Returns the element value at the specified index in O(index) time.
		 *
		 * @param index 0-based index
		 * @return stored integer value
		 */
		public int get(int index) {
			checkIndex(index, size);
			return nodeAt(index).value;
		}

		/**
		 * Helper: Traverses from head step-by-step to find the node at the given index.
		 */
		private Node nodeAt(int index) {
			Node current = head;
			// Follow 'next' pointers exactly 'index' times
			for (int step = 0; step < index; step++) {
				current = current.next;
			}
			return current;
		}

		private void ensureNotEmpty() {
			if (size == 0) {
				throw new IllegalStateException("list is empty");
			}
		}
	}

	/**
	 * ==========================================
	 * 2. DOUBLY LINKED LIST IMPLEMENTATION
	 * ==========================================
	 */
	public static final class DoublyList {
		private Node head;  // Reference to head node
		private Node tail;  // Reference to tail node
		private int size;   // Number of active nodes

		/** Internal node structure with two-way pointer references */
		private static final class Node {
			private final int value; // Data payload
			private Node previous;   // Backward pointer to previous node
			private Node next;       // Forward pointer to next node

			private Node(int value) {
				this.value = value;
			}
		}

		public int size() {
			return size;
		}

		/**
		 * Inserts at head in O(1) time.
		 */
		public void addFirst(int value) {
			// Link new node between null (on left) and current head (on right)
			linkBetween(new Node(value), null, head);
		}

		/**
		 * Appends at tail in O(1) time.
		 */
		public void addLast(int value) {
			// Link new node between current tail (on left) and null (on right)
			linkBetween(new Node(value), tail, null);
		}

		/**
		 * Inserts at index in O(min(index, size - index)) time.
		 */
		public void addAt(int index, int value) {
			checkPosition(index, size);

			if (index == 0) {
				addFirst(value);
			} else if (index == size) {
				addLast(value);
			} else {
				// Locate node currently at this index
				Node next = nodeAt(index);
				// Insert new node immediately before 'next' (between next.previous and next)
				linkBetween(new Node(value), next.previous, next);
			}
		}

		/**
		 * Removes node at index in O(min(index, size - index)) time.
		 */
		public int removeAt(int index) {
			checkIndex(index, size);
			Node node = nodeAt(index); // Locate node to delete
			unlink(node);              // Unlink in O(1) time
			return node.value;
		}

		/**
		 * Retrieves value at index in O(min(index, size - index)) time.
		 */
		public int get(int index) {
			checkIndex(index, size);
			return nodeAt(index).value;
		}

		/**
		 * Core Doubly-Linked splice routine: links 'node' between 'previous' and 'next'.
		 */
		private void linkBetween(Node node, Node previous, Node next) {
			// Configure internal pointers of the new node
			node.previous = previous;
			node.next = next;

			// Handle left neighbor
			if (previous == null) {
				head = node; // Node is new head
			} else {
				previous.next = node;
			}

			// Handle right neighbor
			if (next == null) {
				tail = node; // Node is new tail
			} else {
				next.previous = node;
			}

			size++;
		}

		/**
		 * Core Doubly-Linked unlink routine: removes 'node' in O(1) time.
		 */
		private void unlink(Node node) {
			// Update left neighbor's forward pointer
			if (node.previous == null) {
				head = node.next; // Removing head
			} else {
				node.previous.next = node.next;
			}

			// Update right neighbor's backward pointer
			if (node.next == null) {
				tail = node.previous; // Removing tail
			} else {
				node.next.previous = node.previous;
			}

			size--;
		}

		/**
		 * Bidirectional search optimization:
		 * If index is in the first half of the list (< size / 2), search forward from head.
		 * If index is in the second half of the list (>= size / 2), search backward from tail!
		 * Cuts maximum traversal steps in half to at most size / 2 operations.
		 */
		private Node nodeAt(int index) {
			// Search from head forward
			if (index < size / 2) {
				Node current = head;
				for (int step = 0; step < index; step++) {
					current = current.next;
				}
				return current;
			}
			// Search from tail backward
			Node current = tail;
			for (int step = size - 1; step > index; step--) {
				current = current.previous;
			}
			return current;
		}
	}

	/** Validates that an index is in range [0, size - 1] for element access/removal */
	private static void checkIndex(int index, int size) {
		if (index < 0 || index >= size) {
			throw new IndexOutOfBoundsException("index: " + index + ", size: " + size);
		}
	}

	/** Validates that an index is in range [0, size] for element insertion */
	private static void checkPosition(int index, int size) {
		if (index < 0 || index > size) {
			throw new IndexOutOfBoundsException("index: " + index + ", size: " + size);
		}
	}

	/**
	 * Demonstration harness.
	 */
	public static void main(String[] args) {
		// Singly Linked List Test
		SinglyList singly = new SinglyList();
		singly.addLast(10);
		singly.addAt(1, 20);
		singly.addFirst(5);
		// List: 5 -> 10 -> 20. Index 1 should be 10.
		System.out.println("Singly list value at index 1: " + singly.get(1));

		// Doubly Linked List Test
		DoublyList doubly = new DoublyList();
		doubly.addLast(10);
		doubly.addLast(30);
		doubly.addAt(1, 20); // List: 10 <-> 20 <-> 30
		System.out.println("Doubly list removed value at index 1: " + doubly.removeAt(1));
		System.out.println("Doubly list value now at index 1: " + doubly.get(1)); // Should be 30
	}
}
