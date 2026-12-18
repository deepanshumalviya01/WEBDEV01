import java.util.*;

public class C {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;

        int R = sc.nextInt();
        if (!sc.hasNextInt()) return;
        int C_cols = sc.nextInt();

        int[][] grid = new int[R][C_cols];
        Set<Integer> seen = new HashSet<Integer>();
        boolean invalid = false;

        for (int i = 0; i < R; i++) {
            for (int j = 0; j < C_cols; j++) {
                if (!sc.hasNextInt()) return;
                int val = sc.nextInt();
                grid[i][j] = val;
                if (val < 1 || val > 50 || seen.contains(val)) {
                    invalid = true;
                }
                seen.add(val);
            }
        }

        if (!sc.hasNextInt()) return;
        int K = sc.nextInt();

        if (invalid) {
            System.out.print(-1);
            return;
        }

        // Direct lookup table: rot[shape][steps] where steps = (K - 1) % 4
        // steps: 0 = 0 deg, 1 = 90 deg CW, 2 = 180 deg, 3 = 270 deg CW
        int[][] rot = new int[51][4];
        for (int i = 1; i <= 50; i++) {
            rot[i][0] = i;
        }

        // 1: Up thick arrow -> 11 (Right) -> 45 (Down) -> 32 (Left)
        setCycle4(rot, 1, 11, 45, 32);

        // 2: 'i' -> 0 -> 40 ('!') -> 0
        setPair180(rot, 2, 40);

        // 3: 'ii' -> 0 -> 20 (upside-down ii) -> 0
        setPair180(rot, 3, 20);

        // 4: vertical bar -> 21 (horizontal bar)
        setCycle2(rot, 4, 21);

        // Self-symmetric under 90-degree rotations: 5, 7, 18, 28, 31, 34, 49
        setSelf(rot, 5);
        setSelf(rot, 7);
        setSelf(rot, 18);
        setSelf(rot, 28);
        setSelf(rot, 31);
        setSelf(rot, 34);
        setSelf(rot, 49);

        // 8: filled 8 -> 0 -> 8 -> 0
        setPair180(rot, 8, 8);

        // T-shapes: 9 -> 44 -> 33 -> 13 (verified from Fig-1.3 & Example 2)
        setCycle4(rot, 9, 44, 33, 13);

        // 12: vertical double arrow -> 48 (horizontal double arrow)
        setCycle2(rot, 12, 48);

        // 14 -> 17 -> 35 -> 47 (verified from Fig-1.2, Fig-1.3 & Examples 1-2)
        setCycle4(rot, 14, 17, 35, 47);

        // 15 -> 38 -> 36 -> 0 (verified from Fig-1.3 & Example 2)
        rot[15][1] = 38; rot[15][2] = 36; rot[15][3] = 0;
        rot[38][1] = 36; rot[38][2] = 0;  rot[38][3] = 15;
        rot[36][1] = 0;  rot[36][2] = 15; rot[36][3] = 38;

        // 16 -> 27 -> 29 -> 37 (verified from Examples 1 & 2)
        setCycle4(rot, 16, 27, 29, 37);

        // 19 -> 42 -> 0 -> 0
        rot[19][1] = 42; rot[19][2] = 0; rot[19][3] = 0;
        rot[42][1] = 0;  rot[42][2] = 0; rot[42][3] = 19;

        // 22 -> 30 -> 0 -> 0 (verified from Fig-1.2 & Fig-1.3)
        rot[22][1] = 30; rot[22][2] = 0; rot[22][3] = 0;
        rot[30][1] = 0;  rot[30][2] = 0; rot[30][3] = 22;

        // 23 -> 39 -> 0 -> 0 (verified from Fig-1.2, Fig-1.3 & Examples 1-2)
        rot[23][1] = 39; rot[23][2] = 0; rot[23][3] = 0;
        rot[39][1] = 0;  rot[39][2] = 0; rot[39][3] = 23;

        // 41 (left thin arrow) <-> 50 (right thin arrow) at 180 deg
        setPair180(rot, 41, 50);

        // 43 (NE-SW diagonal double arrow) -> 0 -> 43 -> 0
        setPair180(rot, 43, 43);

        // 46 (hollow 8) -> 0 -> 46 -> 0
        setPair180(rot, 46, 46);

        int steps = ((K - 1) % 4 + 4) % 4;
        long totalSum = 0;

        for (int i = 0; i < R; i++) {
            for (int j = 0; j < C_cols; j++) {
                totalSum += rot[grid[i][j]][steps];
            }
        }

        System.out.print(totalSum);
    }

    static void setSelf(int[][] rot, int a) {
        rot[a][1] = a;
        rot[a][2] = a;
        rot[a][3] = a;
    }

    static void setCycle2(int[][] rot, int a, int b) {
        rot[a][1] = b; rot[a][2] = a; rot[a][3] = b;
        rot[b][1] = a; rot[b][2] = b; rot[b][3] = a;
    }

    static void setPair180(int[][] rot, int a, int b) {
        rot[a][1] = 0; rot[a][2] = b; rot[a][3] = 0;
        rot[b][1] = 0; rot[b][2] = a; rot[b][3] = 0;
    }

    static void setCycle4(int[][] rot, int a, int b, int c, int d) {
        rot[a][1] = b; rot[a][2] = c; rot[a][3] = d;
        rot[b][1] = c; rot[b][2] = d; rot[b][3] = a;
        rot[c][1] = d; rot[c][2] = a; rot[c][3] = b;
        rot[d][1] = a; rot[d][2] = b; rot[d][3] = c;
    }
}