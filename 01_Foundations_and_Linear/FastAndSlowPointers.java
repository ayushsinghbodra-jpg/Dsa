/*
 * Learning perspective for FastAndSlowPointers
 *
 * 1. Core idea:
 *    The Fast and Slow Pointers pattern (Floyd's Tortoise and Hare algorithm) employs two pointers
 *    traversing a sequence or state space at different relative velocities (typically 1 step vs 2 steps).
 *
 * 2. Mathematical Foundation (Cycle Entry Proof):
 *    - Let L = distance from list head to the cycle start node.
 *    - Let C = length (perimeter) of the cycle.
 *    - Let d = distance from cycle start node to the point where slow and fast meet.
 *    When they meet:
 *      Distance(slow) = L + d
 *      Distance(fast) = L + d + k * C   (where k is the number of full cycle laps fast completed)
 *    Since fast moves at 2x speed:
 *      2 * Distance(slow) = Distance(fast)
 *      2(L + d) = L + d + k * C
 *      L + d = k * C
 *      L = k * C - d = (k - 1) * C + (C - d)
 *    Note that (C - d) is the exact remaining distance from the meeting point to the cycle start!
 *    Therefore, resetting one pointer to head and moving BOTH at 1 step/iteration guarantees they meet
 *    at the cycle start node after exactly L steps!
 *
 * 3. Applications Demonstrated:
 *    1. Cycle detection (boolean)
 *    2. Cycle entry node detection
 *    3. Cycle length calculation
 *    4. Middle of linked list
 *    5. Palindrome linked list in O(1) space
 *    6. Finding duplicate number in array [1..n] using functional graph cycle detection
 */

/**
 * Fast and Slow Pointers (Floyd's Tortoise and Hare) Pattern.
 */
public class FastAndSlowPointers {

    /**
     * Singly Linked List Node definition.
     */
    public static class ListNode {
        public int val;        // Stored value
        public ListNode next;  // Reference to next node

        public ListNode(int val) {
            this.val = val;
            this.next = null;
        }
    }

    /**
     * 1. Checks if a linked list contains a cycle.
     *
     * Time Complexity:  Theta(n) - Fast pointer covers at most 2n steps.
     * Space Complexity: Theta(1) - Constant auxiliary memory.
     *
     * @param head reference to the first node of the list
     * @return true if there is a cycle, false otherwise
     */
    public static boolean hasCycle(ListNode head) {
        // Base case: an empty list or single-node list with no cycle cannot have a loop
        if (head == null || head.next == null) {
            return false;
        }

        // Initialize slow (tortoise) and fast (hare) pointers at head
        ListNode slow = head;
        ListNode fast = head;

        // Traverse while fast pointer has room to take 2 steps.
        // Why check 'fast != null && fast.next != null'?
        // 1. fast != null: ensure fast hasn't run off the end of an even-length acyclic list.
        // 2. fast.next != null: ensure fast.next.next won't throw NullPointerException on odd-length list.
        while (fast != null && fast.next != null) {
            // Slow advances 1 node per iteration
            slow = slow.next;

            // Fast advances 2 nodes per iteration
            fast = fast.next.next;

            // If slow and fast point to the EXACT same object reference in memory,
            // the fast pointer has lapped the slow pointer inside a cycle!
            if (slow == fast) {
                return true; // Cycle detected
            }
        }

        // Fast pointer reached the end of the list (null), so no cycle exists
        return false;
    }

    /**
     * 2. Finds the node where the cycle begins (returns null if acyclic).
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: Theta(1)
     *
     * @param head head of the linked list
     * @return the ListNode where cycle begins, or null if no cycle
     */
    public static ListNode detectCycleEntry(ListNode head) {
        // Empty or single-node acyclic list check
        if (head == null || head.next == null) {
            return null;
        }

        ListNode slow = head;
        ListNode fast = head;
        boolean hasLoop = false; // Flag to record whether a loop was found

        // Phase 1: Determine if a cycle exists and locate a meeting point
        while (fast != null && fast.next != null) {
            slow = slow.next;         // 1 step
            fast = fast.next.next;    // 2 steps

            if (slow == fast) {
                hasLoop = true; // Meeting point found!
                break;
            }
        }

        // If fast reached null, list has no cycle
        if (!hasLoop) {
            return null;
        }

        // Phase 2: Find the cycle entrance using mathematical property L = (k - 1)C + (C - d).
        // Reset slow pointer back to the list head.
        slow = head;

        // Advance both slow and fast at the SAME speed (1 step at a time).
        // The point where they collide is GUARANTEED to be the entry node of the cycle!
        while (slow != fast) {
            slow = slow.next; // 1 step from head
            fast = fast.next; // 1 step from meeting point
        }

        // Both now point to the start of the cycle
        return slow;
    }

    /**
     * 3. Calculates the exact number of nodes inside the cycle (0 if no cycle).
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: Theta(1)
     *
     * @param head head of the linked list
     * @return number of nodes in cycle, or 0 if acyclic
     */
    public static int getCycleLength(ListNode head) {
        // Null or single node check
        if (head == null || head.next == null) {
            return 0;
        }

        ListNode slow = head;
        ListNode fast = head;

        // Find meeting point inside the cycle
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;

            if (slow == fast) {
                // Meeting point reached!
                // Freeze 'fast' at current node, and move 'slow' step-by-step around the cycle
                // until it returns back to 'fast'.
                int length = 0;
                do {
                    slow = slow.next; // Advance 1 step
                    length++;         // Increment node count
                } while (slow != fast); // Stop when a full loop is completed

                return length;
            }
        }

        return 0; // Acyclic list
    }

    /**
     * 4. Finds the middle node of a linked list in a single pass.
     * For even lengths, returns the second middle node (standard LeetCode convention).
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: Theta(1)
     *
     * @param head head of the linked list
     * @return middle node reference
     */
    public static ListNode findMiddle(ListNode head) {
        // Empty list has no middle
        if (head == null) {
            return null;
        }

        ListNode slow = head;
        ListNode fast = head;

        // When fast travels at 2x speed and reaches the end:
        // Slow has traveled exactly half the distance, landing right at the middle!
        while (fast != null && fast.next != null) {
            slow = slow.next;      // Moves 1 step
            fast = fast.next.next; // Moves 2 steps
        }

        return slow; // Points to middle node
    }

    /**
     * 5. Checks if a linked list is a palindrome in O(n) time and O(1) space.
     *
     * Algorithmic Strategy:
     *   1. Find middle of list using slow/fast pointers.
     *   2. Reverse the second half of the list in-place.
     *   3. Compare values of first half and reversed second half.
     *   4. Restore original list structure by reversing second half back.
     *
     * @param head head of the linked list
     * @return true if list is a palindrome, false otherwise
     */
    public static boolean isPalindrome(ListNode head) {
        // Empty or 1-node list is trivially a palindrome
        if (head == null || head.next == null) {
            return true;
        }

        // Step 1: Find the end of the first half using modified fast/slow pointers.
        // Using fast.next != null && fast.next.next != null ensures 'slow' lands on the
        // FIRST middle node for even-length lists (e.g. 1->2->2->1 stops at first 2).
        ListNode slow = head;
        ListNode fast = head;
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        // Step 2: Reverse the second half of the list starting from slow.next
        ListNode secondHalfHead = reverseList(slow.next);

        // Step 3: Compare values node by node from both halves
        ListNode p1 = head;
        ListNode p2 = secondHalfHead;
        boolean isPal = true;

        while (p2 != null) {
            // If values don't match, it's not a palindrome
            if (p1.val != p2.val) {
                isPal = false;
                break; // Mismatch found
            }
            p1 = p1.next; // Advance first half pointer
            p2 = p2.next; // Advance second half pointer
        }

        // Step 4: Restore original list structure (best practice for production code)
        slow.next = reverseList(secondHalfHead);

        return isPal;
    }

    /**
     * 6. Finds duplicate number in an array of (n + 1) integers where each integer is in [1..n].
     * (LeetCode 287 - Find the Duplicate Number)
     *
     * Key insight: Treat the array as a Functional Directed Graph where edge is: i -> nums[i].
     * Since values are in [1..n], index 0 is NEVER pointed to (no node points to 0).
     * Therefore, starting at index 0 and traversing leads into a cycle, and the node with
     * multiple incoming edges (duplicate value) is the cycle entry!
     *
     * Time Complexity:  Theta(n)
     * Space Complexity: Theta(1) (Does NOT modify array and uses O(1) space)
     *
     * @param nums array containing duplicate
     * @return the duplicate integer
     */
    public static int findDuplicate(int[] nums) {
        // Validation check
        if (nums == null || nums.length <= 1) {
            throw new IllegalArgumentException("invalid input array");
        }

        // Phase 1: Locate meeting point inside functional graph cycle
        int slow = nums[0];          // Moves 1 step: slow = f(slow)
        int fast = nums[nums[0]];    // Moves 2 steps: fast = f(f(fast))

        while (slow != fast) {
            slow = nums[slow];          // 1 step
            fast = nums[nums[fast]];    // 2 steps
        }

        // Phase 2: Find cycle entrance (the duplicate number)
        // Reset slow pointer to start of sequence
        slow = 0;

        // Move both at 1 step per iteration until they meet at cycle entrance
        while (slow != fast) {
            slow = nums[slow];
            fast = nums[fast];
        }

        // Entrance node is the duplicate number!
        return slow;
    }

    /**
     * Helper to reverse a linked list in-place in Theta(n) time and Theta(1) space.
     *
     * @param head head of list to reverse
     * @return new head of reversed list
     */
    private static ListNode reverseList(ListNode head) {
        ListNode prev = null;   // Previous pointer starts as null (new tail's next)
        ListNode curr = head;   // Current pointer starts at head

        while (curr != null) {
            ListNode next = curr.next; // Save reference to next node
            curr.next = prev;          // Reverse direction of current node's pointer
            prev = curr;               // Advance prev pointer to current node
            curr = next;               // Advance curr pointer to next node
        }

        return prev; // Prev now points to the new head of the reversed list
    }

    /**
     * Demonstration harness.
     */
    public static void main(String[] args) {
        System.out.println("=== Fast & Slow Pointers (Floyd's Algorithm) Study Demo ===");

        // Build linked list: 1 -> 2 -> 3 -> 4 -> 5 -> cycle back to 3
        ListNode n1 = new ListNode(1);
        ListNode n2 = new ListNode(2);
        ListNode n3 = new ListNode(3);
        ListNode n4 = new ListNode(4);
        ListNode n5 = new ListNode(5);
        n1.next = n2; 
        n2.next = n3; 
        n3.next = n4; 
        n4.next = n5; 
        n5.next = n3; // Cycle back to node 3

        System.out.println("1. Has cycle: " + hasCycle(n1));
        ListNode entry = detectCycleEntry(n1);
        System.out.println("2. Cycle entry node value: " + (entry != null ? entry.val : "none"));
        System.out.println("3. Cycle length: " + getCycleLength(n1));

        // Test Palindrome: 1 -> 2 -> 3 -> 2 -> 1
        ListNode p1 = new ListNode(1);
        ListNode p2 = new ListNode(2);
        ListNode p3 = new ListNode(3);
        ListNode p4 = new ListNode(2);
        ListNode p5 = new ListNode(1);
        p1.next = p2; p2.next = p3; p3.next = p4; p4.next = p5;
        System.out.println("4. Is 1->2->3->2->1 palindrome? " + isPalindrome(p1));

        // Test Find Duplicate in array
        int[] nums = {1, 3, 4, 2, 2};
        System.out.println("5. Duplicate in [1, 3, 4, 2, 2]: " + findDuplicate(nums));
    }
}
