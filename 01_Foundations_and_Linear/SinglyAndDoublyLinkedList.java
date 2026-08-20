/**
 * Linked lists store data in nodes connected by references instead of in a
 * contiguous array.
 *
 * A singly linked list has a next reference. A doubly linked list has both
 * next and previous references, making backward traversal and deletion of a
 * known node straightforward.
 *
 * With a node reference, insertion and deletion are Theta(1). Finding the
 * node at position i is Theta(i), so an index-based operation is not always
 * constant time. Both lists use Theta(n) space for n nodes.
 */
public class SinglyAndDoublyLinkedList {

	public static final class SinglyList {
		private Node head;
		private Node tail;
		private int size;

		private static final class Node {
			private final int value;
			private Node next;

			private Node(int value) {
				this.value = value;
			}
		}

		public int size() {
			return size;
		}

		public void addFirst(int value) {
			Node node = new Node(value);
			node.next = head;
			head = node;
			if (tail == null) {
				tail = node;
			}
			size++;
		}

		public void addLast(int value) {
			Node node = new Node(value);
			if (tail == null) {
				head = tail = node;
			} else {
				tail.next = node;
				tail = node;
			}
			size++;
		}

		public void addAt(int index, int value) {
			checkPosition(index, size);
			if (index == 0) {
				addFirst(value);
				return;
			}
			if (index == size) {
				addLast(value);
				return;
			}
			Node previous = nodeAt(index - 1);
			Node node = new Node(value);
			node.next = previous.next;
			previous.next = node;
			size++;
		}

		public int removeFirst() {
			ensureNotEmpty();
			int value = head.value;
			head = head.next;
			size--;
			if (size == 0) {
				tail = null;
			}
			return value;
		}

		public int removeAt(int index) {
			checkIndex(index, size);
			if (index == 0) {
				return removeFirst();
			}
			Node previous = nodeAt(index - 1);
			int value = previous.next.value;
			if (previous.next == tail) {
				tail = previous;
			}
			previous.next = previous.next.next;
			size--;
			return value;
		}

		public int get(int index) {
			checkIndex(index, size);
			return nodeAt(index).value;
		}

		private Node nodeAt(int index) {
			Node current = head;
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

	public static final class DoublyList {
		private Node head;
		private Node tail;
		private int size;

		private static final class Node {
			private final int value;
			private Node previous;
			private Node next;

			private Node(int value) {
				this.value = value;
			}
		}

		public int size() {
			return size;
		}

		public void addFirst(int value) {
			linkBetween(new Node(value), null, head);
		}

		public void addLast(int value) {
			linkBetween(new Node(value), tail, null);
		}

		public void addAt(int index, int value) {
			checkPosition(index, size);
			if (index == 0) {
				addFirst(value);
			} else if (index == size) {
				addLast(value);
			} else {
				Node next = nodeAt(index);
				linkBetween(new Node(value), next.previous, next);
			}
		}

		public int removeAt(int index) {
			checkIndex(index, size);
			Node node = nodeAt(index);
			unlink(node);
			return node.value;
		}

		public int get(int index) {
			checkIndex(index, size);
			return nodeAt(index).value;
		}

		private void linkBetween(Node node, Node previous, Node next) {
			node.previous = previous;
			node.next = next;
			if (previous == null) {
				head = node;
			} else {
				previous.next = node;
			}
			if (next == null) {
				tail = node;
			} else {
				next.previous = node;
			}
			size++;
		}

		private void unlink(Node node) {
			if (node.previous == null) {
				head = node.next;
			} else {
				node.previous.next = node.next;
			}
			if (node.next == null) {
				tail = node.previous;
			} else {
				node.next.previous = node.previous;
			}
			size--;
		}

		private Node nodeAt(int index) {
			if (index < size / 2) {
				Node current = head;
				for (int step = 0; step < index; step++) {
					current = current.next;
				}
				return current;
			}
			Node current = tail;
			for (int step = size - 1; step > index; step--) {
				current = current.previous;
			}
			return current;
		}
	}

	private static void checkIndex(int index, int size) {
		if (index < 0 || index >= size) {
			throw new IndexOutOfBoundsException("index: " + index);
		}
	}

	private static void checkPosition(int index, int size) {
		if (index < 0 || index > size) {
			throw new IndexOutOfBoundsException("index: " + index);
		}
	}

	public static void main(String[] args) {
		SinglyList singly = new SinglyList();
		singly.addLast(10);
		singly.addAt(1, 20);
		singly.addFirst(5);
		System.out.println("Singly list value at index 1: " + singly.get(1));

		DoublyList doubly = new DoublyList();
		doubly.addLast(10);
		doubly.addLast(30);
		doubly.addAt(1, 20);
		System.out.println("Doubly list removed value: " + doubly.removeAt(1));
	}
}
