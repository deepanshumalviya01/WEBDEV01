import java.util.Scanner;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.io.BufferedInputStream;

public class D {

    static class State {

        int rodId;

        int entryX, entryY;
        int exitX, exitY;

        int entryStrength;
        int exitStrength;

        int direction;

        State(int rodId, int entryX, int entryY,
              int exitX, int exitY,
              int entryStrength, int exitStrength,
              int direction) {

            this.rodId = rodId;

            this.entryX = entryX;
            this.entryY = entryY;

            this.exitX = exitX;
            this.exitY = exitY;

            this.entryStrength = entryStrength;
            this.exitStrength = exitStrength;

            this.direction = direction;
        }
    }

    static ArrayList<State> states =
        new ArrayList<State>();

    static void addOrientation(
            int rodId,
            int nx, int ny,
            int sx, int sy,
            int ns, int ss) {

        states.add(new State(
            rodId,
            nx, ny,
            sx, sy,
            ns, ss,
            0
        ));

        states.add(new State(
            rodId,
            sx, sy,
            nx, ny,
            ss, ns,
            1
        ));
    }

    static void generateRotations(
            int rodId,
            int nx, int ny,
            int sx, int sy,
            int steps,
            int ns, int ss) {

        addOrientation(
            rodId, nx, ny, sx, sy, ns, ss
        );

        int cx = nx + sx;
        int cy = ny + sy;

        int dx = nx - sx;
        int dy = ny - sy;

        if (steps >= 1) {

            int newNX = cx - dy;
            int newNY = cy + dx;

            int newSX = cx + dy;
            int newSY = cy - dx;

            if (newNX % 2 == 0 &&
                newNY % 2 == 0 &&
                newSX % 2 == 0 &&
                newSY % 2 == 0) {

                addOrientation(
                    rodId,
                    newNX / 2,
                    newNY / 2,
                    newSX / 2,
                    newSY / 2,
                    ns, ss
                );
            }

            newNX = cx + dy;
            newNY = cy - dx;

            newSX = cx - dy;
            newSY = cy + dx;

            if (newNX % 2 == 0 &&
                newNY % 2 == 0 &&
                newSX % 2 == 0 &&
                newSY % 2 == 0) {

                addOrientation(
                    rodId,
                    newNX / 2,
                    newNY / 2,
                    newSX / 2,
                    newSY / 2,
                    ns, ss
                );
            }
        }

        if (steps >= 2) {

            addOrientation(
                rodId,
                sx, sy,
                nx, ny,
                ns, ss
            );
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(
            new BufferedInputStream(System.in)
        );

        int sourceX = sc.nextInt();
        int sourceY = sc.nextInt();

        int destinationX = sc.nextInt();
        int destinationY = sc.nextInt();

        int n = sc.nextInt();
        int requiredStrength = sc.nextInt();

        for (int i = 0; i < n; i++) {

            int nx = sc.nextInt();
            int ny = sc.nextInt();

            int sx = sc.nextInt();
            int sy = sc.nextInt();

            int rotationSteps = sc.nextInt();

            int northStrength = sc.nextInt();
            int southStrength = sc.nextInt();

            generateRotations(
                i,
                nx, ny,
                sx, sy,
                rotationSteps,
                northStrength,
                southStrength
            );
        }

        if (sourceX == destinationX &&
            sourceY == destinationY) {

            System.out.print(0);
            return;
        }

        int total = states.size();

        boolean[] visited = new boolean[total];

        int[] distance = new int[total];

        Queue<Integer> queue =
            new LinkedList<Integer>();

        for (int i = 0; i < total; i++) {

            State state = states.get(i);

            if (state.entryX == sourceX &&
                state.entryY == sourceY) {

                queue.add(i);

                visited[i] = true;

                distance[i] = 1;
            }
        }

        while (!queue.isEmpty()) {

            int currentIndex = queue.poll();

            State current = states.get(currentIndex);

            if (current.exitX == destinationX &&
                current.exitY == destinationY) {

                System.out.print(
                    distance[currentIndex]
                );

                return;
            }

            for (int i = 0; i < total; i++) {

                if (visited[i]) {
                    continue;
                }

                State next = states.get(i);

                if (current.rodId == next.rodId) {
                    continue;
                }

                if (current.direction != next.direction) {
                    continue;
                }

                if (current.exitX != next.entryX ||
                    current.exitY != next.entryY) {

                    continue;
                }

                if (current.exitStrength +
                    next.entryStrength <
                    requiredStrength) {

                    continue;
                }

                visited[i] = true;

                distance[i] =
                    distance[currentIndex] + 1;

                queue.add(i);
            }
        }

        System.out.print(-1);

        sc.close();
    }
}