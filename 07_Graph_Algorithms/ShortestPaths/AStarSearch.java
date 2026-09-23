/*
 * Learning perspective for AStarSearch
 *
 * 1. Core idea:
 *    A* is Dijkstra's algorithm pointed at a goal. Each candidate cell is a Node {r, c, g, f}
 *    where g is the true cost already paid and f = g + h; h is an ADMISSIBLE heuristic -- here
 *    Manhattan distance, which can never overestimate the walking cost to the goal. The openSet
 *    PriorityQueue orders by f, so promising cells that head toward the goal are explored first;
 *    when the goal is popped, its path is provably optimal (thanks to admissibility).
 *
 * 2. Why it matters:
 *    - Pathfinding in games, robotics, and navigation uses A* because the heuristic prunes huge
 *      regions Dijkstra would waste time on. Understanding admissibility and the f = g + h split
 *      is a core AI concept; A* also unifies BFS (h = 0) and greedy best-first search (g = 0).
 *
 * 3. Step-by-step walk-through:
 *    1) main() builds a 5x5 grid (0 = walkable, 1 = obstacle) shaped like a serpentine maze and
 *       calls findPathGrid(grid, 0, 0, 4, 4) for the shortest route from corner to corner.
 *    2) The method sizes gScore[][] (best cost so far, started at Double.MAX_VALUE), parent[][][]
 *       (two ints per cell, initialised to -1), and the openSet PQ. It seeds (0,0) with g = 0 and
 *       f = heuristic(0,0,goal) then loops.
 *    3) Each poll takes the open cell with the smallest f. If it is the goal, walk parent pointers
 *       backward to (-1,-1), addFirst each cell into a LinkedList, and return the path. If the
 *       entry is stale (curr.g > gScore), skip it.
 *    4) Otherwise expand the 4 neighbours in dirs[]. Skip out-of-bounds cells and obstacles.
 *       Movement costs 1.0; when tentativeG improves gScore[nr][nc], update gScore, record
 *       parent, and push Node(nr, nc, tentativeG, tentativeG + heuristic(nr, nc)).
 *    5) If the PQ empties without reaching the goal, no path exists and the method returns an
 *       empty list. The demo prints the discovered (0,0)->(4,4) step list.
 *
 * 4. Time & space complexity:
 *    - Worst case O(E log V) like heap Dijkstra (each cell/edge visited); the Manhattan heuristic
 *      massively shrinks the explored region in practice.
 *    - O(V) space for gScore, parent, and openSet, where V = rows * cols cells.
 */

import java.util.*;

/**
 * A* (A-Star) Search Algorithm: Heuristic-Guided Shortest Path.
 *
 * <h2>Core Concept & Invariant</h2>
 * A* evaluates candidate nodes using evaluation function:
 * <pre>
 *   f(n) = g(n) + h(n)
 * </pre>
 * where:
 * <ul>
 *   <li>{@code g(n)}: Exact cost of the path from start node to {@code n}.</li>
 *   <li>{@code h(n)}: Admissible heuristic estimating cost from {@code n} to goal (never overestimates).</li>
 * </ul>
 *
 * <h2>Heuristics:</h2>
 * <ul>
 *   <li><b>Manhattan Distance:</b> {@code |x1 - x2| + |y1 - y2|} for 4-directional grid movement.</li>
 *   <li><b>Euclidean Distance:</b> {@code sqrt((x1 - x2)^2 + (y1 - y2)^2)} for continuous/any-angle movement.</li>
 * </ul>
 */
public class AStarSearch {

    public static class Node implements Comparable<Node> {
        public final int r, c;
        public final double g, f;
        public Node(int r, int c, double g, double f) {
            this.r = r; this.c = c; this.g = g; this.f = f;
        }
        public int compareTo(Node o) { return Double.compare(this.f, o.f); }
    }

    public static List<int[]> findPathGrid(int[][] grid, int startR, int startC, int goalR, int goalC) {
        int rows = grid.length, cols = grid[0].length;
        double[][] gScore = new double[rows][cols];
        for (int r = 0; r < rows; r++) Arrays.fill(gScore[r], Double.MAX_VALUE);

        int[][][] parent = new int[rows][cols][2];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                parent[r][c][0] = -1;
                parent[r][c][1] = -1;
            }
        }

        PriorityQueue<Node> openSet = new PriorityQueue<>();
        gScore[startR][startC] = 0;
        openSet.offer(new Node(startR, startC, 0, heuristic(startR, startC, goalR, goalC)));

        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!openSet.isEmpty()) {
            Node curr = openSet.poll();
            if (curr.r == goalR && curr.c == goalC) {
                // Reconstruct path
                LinkedList<int[]> path = new LinkedList<>();
                int cr = goalR, cc = goalC;
                while (cr != -1 && cc != -1) {
                    path.addFirst(new int[]{cr, cc});
                    int pr = parent[cr][cc][0];
                    int pc = parent[cr][cc][1];
                    cr = pr; cc = pc;
                }
                return path;
            }

            if (curr.g > gScore[curr.r][curr.c]) continue;

            for (int[] d : dirs) {
                int nr = curr.r + d[0], nc = curr.c + d[1];
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] == 0) {
                    double tentativeG = curr.g + 1.0;
                    if (tentativeG < gScore[nr][nc]) {
                        gScore[nr][nc] = tentativeG;
                        parent[nr][nc][0] = curr.r;
                        parent[nr][nc][1] = curr.c;
                        double fScore = tentativeG + heuristic(nr, nc, goalR, goalC);
                        openSet.offer(new Node(nr, nc, tentativeG, fScore));
                    }
                }
            }
        }

        return Collections.emptyList();
    }

    private static double heuristic(int r1, int c1, int r2, int c2) {
        // Manhattan distance heuristic
        return Math.abs(r1 - r2) + Math.abs(c1 - c2);
    }

    public static void main(String[] args) {
        System.out.println("=== A* Search Grid Pathfinding Demonstration ===");

        // 0: Walkable, 1: Obstacle
        int[][] grid = {
            {0, 0, 0, 0, 0},
            {1, 1, 1, 1, 0},
            {0, 0, 0, 0, 0},
            {0, 1, 1, 1, 1},
            {0, 0, 0, 0, 0}
        };

        List<int[]> path = findPathGrid(grid, 0, 0, 4, 4);
        System.out.println("Optimal Path from (0,0) to (4,4):");
        for (int[] step : path) {
            System.out.printf("  (%d, %d)", step[0], step[1]);
        }
        System.out.printf("%nTotal steps: %d%n", path.size() - 1);
    }
}
