//safe exit
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

public class B {
    static final int[] DR = {-1, 1, 0, 0};
    static final int[] DC = {0, 0, -1, 1};

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String line = nextNonEmptyLine(br);
        if (line == null) return;

        StringTokenizer st = new StringTokenizer(line);
        int N = Integer.parseInt(st.nextToken());
        int M = Integer.parseInt(st.nextToken());

        char[][] grid = new char[N][M];
        int startR = -1, startC = -1;
        int endR = -1, endC = -1;
        int allKeysMask = 0;
        int allSwitchesMask = 0;

        // Track teleporter pairs (A-Z indexing)
        int[][] tpFirstR = new int[26][1];
        int[][] tpFirstC = new int[26][1];
        for (int i = 0; i < 26; i++) tpFirstR[i][0] = -1;

        int[][] tpDestR = new int[N][M];
        int[][] tpDestC = new int[N][M];
        for (int r = 0; r < N; r++) {
            Arrays.fill(tpDestR[r], -1);
            Arrays.fill(tpDestC[r], -1);
        }

        for (int r = 0; r < N; r++) {
            String row = nextNonEmptyLine(br);
            for (int c = 0; c < M; c++) {
                char ch = row.charAt(c);
                grid[r][c] = ch;

                if (ch == 'S') {
                    startR = r;
                    startC = c;
                } else if (ch == 'X') {
                    endR = r;
                    endC = c;
                } else if (ch >= 'a' && ch <= 'f') {
                    allKeysMask |= (1 << (ch - 'a'));
                } else if (ch >= '1' && ch <= '3') {
                    allSwitchesMask |= (1 << (ch - '1'));
                } else if (isTeleporter(ch)) {
                    int idx = ch - 'A';
                    if (tpFirstR[idx][0] == -1) {
                        tpFirstR[idx][0] = r;
                        tpFirstC[idx][0] = c;
                    } else {
                        int r1 = tpFirstR[idx][0];
                        int c1 = tpFirstC[idx][0];
                        tpDestR[r1][c1] = r;
                        tpDestC[r1][c1] = c;
                        tpDestR[r][c] = r1;
                        tpDestC[r][c] = c1;
                    }
                }
            }
        }

        int totalStates = N * M * 1024;
        int[] dist = new int[totalStates];
        Arrays.fill(dist, Integer.MAX_VALUE);

        // 4-bucket circular queue for edge weights in {1, 2, 3}
        @SuppressWarnings("unchecked")
        ArrayDeque<Integer>[] buckets = new ArrayDeque[4];
        for (int i = 0; i < 4; i++) {
            buckets[i] = new ArrayDeque<>();
        }

        int startState = encode(startR * M + startC, 0, 0, 0);
        dist[startState] = 0;
        buckets[0].add(startState);

        int remainingInBuckets = 1;
        int curDist = 0;

        while (remainingInBuckets > 0) {
            ArrayDeque<Integer> q = buckets[curDist & 3];
            while (!q.isEmpty()) {
                int state = q.poll();
                remainingInBuckets--;

                if (dist[state] < curDist) continue;

                int hammer = state & 1;
                int switchMask = (state >> 1) & 7;
                int keyMask = (state >> 4) & 63;
                int pos = state >> 10;
                int r = pos / M;
                int c = pos % M;

                if (r == endR && c == endC && keyMask == allKeysMask) {
                    System.out.print(curDist);
                    return;
                }

                for (int d = 0; d < 4; d++) {
                    int nr = r + DR[d];
                    int nc = c + DC[d];

                    if (nr < 0 || nr >= N || nc < 0 || nc >= M) continue;

                    char cell = grid[nr][nc];
                    if (cell == '#') continue;

                    int cost = 1;
                    int nKeyMask = keyMask;
                    int nSwitchMask = switchMask;
                    int nHammer = hammer;
                    int destR = nr;
                    int destC = nc;

                    if (cell >= 'A' && cell <= 'F') {
                        if ((keyMask & (1 << (cell - 'A'))) == 0) continue;
                    } else if (cell >= 'a' && cell <= 'f') {
                        nKeyMask |= (1 << (cell - 'a'));
                    } else if (cell >= '1' && cell <= '3') {
                        nSwitchMask ^= (1 << (cell - '1'));
                    } else if (cell == '!') {
                        if ((switchMask & allSwitchesMask) != allSwitchesMask) continue;
                    } else if (cell == '*') {
                        if (hammer == 1) continue;
                        nHammer = 1;
                        cost = 2;
                    } else if (cell == '^') {
                        cost = 3;
                    } else if (isTeleporter(cell)) {
                        destR = tpDestR[nr][nc];
                        destC = tpDestC[nr][nc];
                    }

                    int nextState = encode(destR * M + destC, nKeyMask, nSwitchMask, nHammer);
                    int nextDist = curDist + cost;

                    if (nextDist < dist[nextState]) {
                        dist[nextState] = nextDist;
                        buckets[nextDist & 3].add(nextState);
                        remainingInBuckets++;
                    }
                }
            }
            curDist++;
        }

        System.out.print(-1);
    }

    static int encode(int pos, int keyMask, int switchMask, int hammer) {
        return (pos << 10) | (keyMask << 4) | (switchMask << 1) | hammer;
    }

    static boolean isTeleporter(char ch) {
        return ch == 'P' || ch == 'Q' || ch == 'R' || ch == 'T' ||
               ch == 'U' || ch == 'V' || ch == 'W' || ch == 'Y' || ch == 'Z';
    }

    static String nextNonEmptyLine(BufferedReader br) throws Exception {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) return line;
        }
        return null;
    }
}