import java.util.Scanner;
import java.util.ArrayList;
import java.util.Arrays;
import java.io.BufferedInputStream;

public class B {

    static final int INF = 1000000000;

    static class Road {

        int u, v;
        int[] time, weight;

        Road(int u, int v, int[] time, int[] weight) {
            this.u = u;
            this.v = v;
            this.time = time;
            this.weight = weight;
        }

        int arrival(int t) {

            if (t == INF) {
                return INF;
            }

            int w = weight[0];
            int ans = INF;

            for (int i = 1; i < time.length; i++) {

                if (time[i] <= t) {
                    w = weight[i];
                } else if (weight[i] != -1) {
                    ans = Math.min(ans, time[i] + weight[i]);
                }
            }

            if (w != -1) {
                ans = Math.min(ans, t + w);
            }

            return ans;
        }

        int latestDeparture(int deadline) {

            if (deadline < 0) {
                return -1;
            }

            int ans = -1;

            for (int i = 0; i < time.length; i++) {

                if (weight[i] == -1) {
                    continue;
                }

                int end = deadline - weight[i];

                if (i + 1 < time.length) {
                    end = Math.min(end, time[i + 1] - 1);
                }

                if (end >= time[i]) {
                    ans = Math.max(ans, end);
                }
            }

            return ans;
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(
            new BufferedInputStream(System.in)
        );

        int n = sc.nextInt();
        int m = sc.nextInt();

        ArrayList<Road> roads = new ArrayList<Road>();

        for (int i = 0; i < m; i++) {

            int u = sc.nextInt();
            int v = sc.nextInt();
            int initial = sc.nextInt();
            int k = sc.nextInt();

            int[] time = new int[k + 1];
            int[] weight = new int[k + 1];

            time[0] = 0;
            weight[0] = initial;

            for (int j = 1; j <= k; j++) {

                time[j] = sc.nextInt();
                weight[j] = sc.nextInt();
            }

            roads.add(new Road(u, v, time, weight));
        }

        int s = sc.nextInt();
        int d = sc.nextInt();

        if (s == d) {

            System.out.print("0\n" + s + "\n1");
            return;
        }

        int[][] dp = new int[n][n + 1];

        for (int i = 0; i < n; i++) {
            Arrays.fill(dp[i], INF);
        }

        dp[0][s] = 0;

        for (int h = 1; h < n; h++) {

            for (Road r : roads) {

                dp[h][r.v] = Math.min(
                    dp[h][r.v],
                    r.arrival(dp[h - 1][r.u])
                );

                dp[h][r.u] = Math.min(
                    dp[h][r.u],
                    r.arrival(dp[h - 1][r.v])
                );
            }
        }

        int bestTime = INF;
        int minEdges = -1;

        for (int h = 1; h < n; h++) {

            if (dp[h][d] < bestTime) {

                bestTime = dp[h][d];
                minEdges = h;
            }
        }

        if (bestTime == INF) {

            System.out.print("NO ROUTE");
            return;
        }

        int[][] latest = new int[minEdges + 1][n + 1];

        for (int i = 0; i <= minEdges; i++) {
            Arrays.fill(latest[i], -1);
        }

        latest[0][d] = bestTime;

        for (int h = 1; h <= minEdges; h++) {

            for (Road r : roads) {

                latest[h][r.u] = Math.max(
                    latest[h][r.u],
                    r.latestDeparture(latest[h - 1][r.v])
                );

                latest[h][r.v] = Math.max(
                    latest[h][r.v],
                    r.latestDeparture(latest[h - 1][r.u])
                );
            }
        }

        ArrayList<Integer> path = new ArrayList<Integer>();

        int current = s;
        int currentTime = 0;

        path.add(s);

        for (int h = minEdges; h > 0; h--) {

            int chosen = -1;
            int chosenTime = INF;

            for (Road r : roads) {

                int next;

                if (r.u == current) {
                    next = r.v;
                } else if (r.v == current) {
                    next = r.u;
                } else {
                    continue;
                }

                int arrival = r.arrival(currentTime);

                if (arrival == INF) {
                    continue;
                }

                if (arrival > latest[h - 1][next]) {
                    continue;
                }

                if (chosen == -1 || next < chosen) {

                    chosen = next;
                    chosenTime = arrival;

                } else if (next == chosen) {

                    chosenTime = Math.min(
                        chosenTime, arrival
                    );
                }
            }

            if (chosen == -1) {

                System.out.print("NO ROUTE");
                return;
            }

            path.add(chosen);

            current = chosen;
            currentTime = chosenTime;
        }

        StringBuilder output = new StringBuilder();

        output.append(bestTime).append('\n');

        for (int i = 0; i < path.size(); i++) {

            if (i > 0) {
                output.append(' ');
            }

            output.append(path.get(i));
        }

        output.append('\n').append(path.size());

        System.out.print(output.toString());

        sc.close();
    }
}