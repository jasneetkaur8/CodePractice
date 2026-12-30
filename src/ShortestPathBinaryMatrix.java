/*
 * Shortest Path in Binary Matrix  (LC 1091)
 *
 * Given an n x n grid of 0s (open) and 1s (blocked), return the length of
 * the shortest CLEAR path from the top-left cell (0, 0) to the bottom-right
 * cell (n-1, n-1), or -1 if there is none.
 *
 *   - You may move in all 8 directions (including diagonals).
 *   - Every cell on the path must be 0.
 *   - The length is the number of CELLS visited, including start and end.
 *
 * Examples:
 *   [[0,1],
 *    [1,0]]          -> 2   (one diagonal step)
 *
 *   [[0,0,0],
 *    [1,1,0],
 *    [1,1,0]]        -> 4   (0,0) -> (0,1) -> (1,2) -> (2,2)
 *
 *   [[1,0,0],
 *    [1,1,0],
 *    [1,1,0]]        -> -1  (start is blocked)
 *
 * Constraints:
 *   1 <= n <= 100
 *   grid[i][j] is 0 or 1
 *
 * Interview follow-ups:
 *   - Why BFS and not DFS? BFS explores by distance, so the first time it
 *       reaches the target is the shortest path. DFS would need to try all.
 *   - Don't mutate the input: use a boolean[][] visited instead.
 *   - Mark visited when ENQUEUING, not when polling -- otherwise a cell can
 *       be added many times.
 *   - Return the PATH itself: store a parent for each cell, walk back.
 *   - Bidirectional BFS from both ends (fewer cells explored).
 *   - A* with Chebyshev distance max(|dr|, |dc|) as the heuristic.
 *   - Weighted cells -> Dijkstra. Only 4 directions -> same BFS, 4 moves.
 *
 * Run:  java src/ShortestPathBinaryMatrix.java
 */
import java.util.*;

public class ShortestPathBinaryMatrix {

    private static final int[][] DIRS = {
        {-1, -1}, {-1, 0}, {-1, 1},
        { 0, -1},          { 0, 1},
        { 1, -1}, { 1, 0}, { 1, 1},
    };

    // ---------------------------------------------------------------------
    // Level-by-level BFS from (0, 0). Cells are marked visited (set to 1)
    // as soon as they are queued. Note: this MODIFIES the grid.
    //
    // Time O(n^2), Space O(n^2) for the queue in the worst case
    // ---------------------------------------------------------------------
    public static int shortestPathBinaryMatrix(int[][] grid) {
        int n = grid.length;
        if (grid[0][0] == 1 || grid[n - 1][n - 1] == 1) return -1;

        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{0, 0});
        grid[0][0] = 1;

        int length = 1;
        while (!queue.isEmpty()) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                int[] cell = queue.poll();
                if (cell[0] == n - 1 && cell[1] == n - 1) return length;
                for (int[] d : DIRS) {
                    int r = cell[0] + d[0], c = cell[1] + d[1];
                    if (r >= 0 && r < n && c >= 0 && c < n && grid[r][c] == 0) {
                        grid[r][c] = 1;
                        queue.add(new int[]{r, c});
                    }
                }
            }
            length++;
        }
        return -1;
    }

    // ---------------------------------------------------------------------
    // Test harness
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            { new int[][]{{0, 1}, {1, 0}},                         2 },
            { new int[][]{{0, 0, 0}, {1, 1, 0}, {1, 1, 0}},        4 },
            { new int[][]{{1, 0, 0}, {1, 1, 0}, {1, 1, 0}},       -1 },  // start blocked
            { new int[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 1}},       -1 },  // end blocked
            { new int[][]{{0}},                                    1 },  // start == end
            { new int[][]{{1}},                                   -1 },
            { new int[][]{{0, 1, 1}, {1, 0, 1}, {1, 1, 0}},        3 },  // pure diagonal
            { new int[][]{{0, 0, 0}, {0, 0, 0}, {0, 0, 0}},        3 },  // diagonal beats straight
            { new int[][]{{0, 1}, {1, 1}},                        -1 },  // walled in
            // has to snake around the wall in the middle column
            { new int[][]{{0, 1, 0, 0, 0},
                          {0, 1, 0, 1, 0},
                          {0, 1, 0, 1, 0},
                          {0, 1, 0, 1, 0},
                          {0, 0, 0, 1, 0}},                        13 },
        };

        int passed = 0;
        for (Object[] t : tests) {
            int[][] grid = (int[][]) t[0];
            int expected = (Integer) t[1];
            String shown = Arrays.deepToString(grid);
            String actual;
            boolean ok;
            try {
                int[][] copy = new int[grid.length][];
                for (int i = 0; i < grid.length; i++) copy[i] = grid[i].clone();
                int result = shortestPathBinaryMatrix(copy);
                actual = String.valueOf(result);
                ok = result == expected;
            } catch (Exception e) {
                actual = "threw " + e;
                ok = false;
            }
            if (ok) passed++;
            System.out.printf("%s  grid=%s  expected=%d  actual=%s%n",
                    ok ? "PASS" : "FAIL", shown, expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }
}
