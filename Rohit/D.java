import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

public class D {
    static BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;

    static String nextToken() throws Exception {
        while (st == null || !st.hasMoreTokens()) {
            String line = br.readLine();
            if (line == null) return null;
            st = new StringTokenizer(line);
        }
        return st.nextToken();
    }

    static int nextInt() throws Exception {
        return Integer.parseInt(nextToken());
    }

    public static void main(String[] args) throws Exception {
        String first = nextToken();
        if (first == null) return;

        int W = Integer.parseInt(first);
        int H = nextInt();
        int N = nextInt();
        int K = nextInt();

        int[] x1 = new int[K];
        int[] y1 = new int[K];
        int[] x2 = new int[K];
        int[] y2 = new int[K];
        int[] L = new int[K];
        int[] R = new int[K];

        for (int i = 0; i < K; i++) {
            nextToken(); // building id
            int x = nextInt();
            int y = nextInt();
            int w = nextInt();
            int h = nextInt();
            L[i] = nextInt();
            R[i] = nextInt();

            x1[i] = x;
            y1[i] = y;
            x2[i] = x + w;
            y2[i] = y + h;
        }

        int QL = nextInt();
        int QR = nextInt();

        long maxArea = 0;

        for (int t = QL; t <= QR; t++) {
            // Collect active shadow indices at time t
            int[] active = new int[K];
            int count = 0;
            for (int i = 0; i < K; i++) {
                if (t >= L[i] && t <= R[i]) {
                    active[count++] = i;
                }
            }

            if (count == 0) continue;

            // Collect all x-coordinates of active shadows
            int[] xs = new int[count * 2];
            for (int i = 0; i < count; i++) {
                int idx = active[i];
                xs[2 * i] = x1[idx];
                xs[2 * i + 1] = x2[idx];
            }
            Arrays.sort(xs);

            long area = 0;
            int[][] yIntervals = new int[count][2];

            // Sweep across each vertical strip [xs[j], xs[j + 1]]
            for (int j = 0; j < xs.length - 1; j++) {
                int left = xs[j];
                int right = xs[j + 1];
                if (left == right) continue;

                int yCount = 0;
                for (int i = 0; i < count; i++) {
                    int idx = active[i];
                    if (x1[idx] <= left && x2[idx] >= right) {
                        yIntervals[yCount][0] = y1[idx];
                        yIntervals[yCount][1] = y2[idx];
                        yCount++;
                    }
                }

                if (yCount == 0) continue;

                Arrays.sort(yIntervals, 0, yCount, (a, b) -> {
                    if (a[0] != b[0]) return Integer.compare(a[0], b[0]);
                    return Integer.compare(a[1], b[1]);
                });

                long coveredY = 0;
                int curStart = yIntervals[0][0];
                int curEnd = yIntervals[0][1];

                for (int i = 1; i < yCount; i++) {
                    if (yIntervals[i][0] <= curEnd) {
                        if (yIntervals[i][1] > curEnd) {
                            curEnd = yIntervals[i][1];
                        }
                    } else {
                        coveredY += (curEnd - curStart);
                        curStart = yIntervals[i][0];
                        curEnd = yIntervals[i][1];
                    }
                }
                coveredY += (curEnd - curStart);

                area += (long) (right - left) * coveredY;
            }

            if (area > maxArea) {
                maxArea = area;
            }
        }

        System.out.print(maxArea);
    }
}