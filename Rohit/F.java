import java.util.*;

public class F {
    static class Robot {
        String name;
        char team;
        int r, c;
        int dir; // 0: North, 1: East, 2: South, 3: West
        int strength = 0;
        int range;
        int cooldown = 0;
        boolean alive = true;
        String commands = "";

        // Revival checkpoint state
        boolean hasCheckpoint = false;
        int revR, revC, revDir, revStrength;

        // Track checkpoints collected by this robot
        Set<String> collectedCheckpoints = new HashSet<>();

        Robot(String name, int r, int c, int range) {
            this.name = name;
            this.team = name.charAt(0);
            this.r = r;
            this.c = c;
            this.range = range;
        }
    }

    // Directions: North (-1,0), East (0,1), South (1,0), West (0,-1)
    static final int[] DR = {-1, 0, 1, 0};
    static final int[] DC = {0, 1, 0, -1};

    static int parseDir(String d) {
        switch (d.toLowerCase()) {
            case "north": return 0;
            case "east":  return 1;
            case "south": return 2;
            case "west":  return 3;
            default:      return 0;
        }
    }

    static int reflectSlash(int dir) { // '/' mirror
        if (dir == 0) return 1;
        if (dir == 2) return 3;
        if (dir == 1) return 0;
        return 2;
    }

    static int reflectBackslash(int dir) { // '\' mirror
        if (dir == 0) return 3;
        if (dir == 2) return 1;
        if (dir == 1) return 2;
        return 0;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;

        int R = sc.nextInt();
        int C = sc.nextInt();

        String[][] grid = new String[R][C];
        Map<String, Robot> robotMap = new LinkedHashMap<>();
        Map<String, int[]> initialPos = new HashMap<>();

        for (int i = 0; i < R; i++) {
            for (int j = 0; j < C; j++) {
                String cell = sc.next();
                if (cell.equals(".") || cell.equals("#") || cell.equals("/") || cell.equals("\\") || cell.startsWith("c")) {
                    grid[i][j] = cell;
                } else {
                    grid[i][j] = ".";
                    initialPos.put(cell, new int[]{i, j});
                }
            }
        }

        int L = sc.nextInt();
        int S = sc.nextInt();

        int numRobots = initialPos.size();
        List<Robot> robots = new ArrayList<>();
        for (int i = 0; i < numRobots; i++) {
            String rName = sc.next();
            int[] pos = initialPos.get(rName);
            Robot rob = new Robot(rName, pos[0], pos[1], L);
            robotMap.put(rName, rob);
            robots.add(rob);
        }

        int maxTurns = 0;
        for (int i = 0; i < numRobots; i++) {
            String seq = sc.next();
            robots.get(i).commands = seq;
            maxTurns = Math.max(maxTurns, seq.length());
        }

        for (int i = 0; i < numRobots; i++) {
            String rName = sc.next();
            String dirStr = sc.next();
            robotMap.get(rName).dir = parseDir(dirStr);
        }

        Set<String> globallyClaimedCheckpoints = new HashSet<>();

        // Simulate Turn by Turn
        for (int turn = 0; turn < maxTurns; turn++) {

            // 1. Simultaneous Movement
            for (Robot rob : robots) {
                if (!rob.alive) continue;
                if (turn >= rob.commands.length()) continue;

                char cmd = rob.commands.charAt(turn);
                if (cmd == 'L') {
                    rob.dir = (rob.dir + 3) % 4;
                } else if (cmd == 'R') {
                    rob.dir = (rob.dir + 1) % 4;
                }

                int nr = rob.r + DR[rob.dir];
                int nc = rob.c + DC[rob.dir];

                if (nr >= 0 && nr < R && nc >= 0 && nc < C) {
                    String dest = grid[nr][nc];
                    if (!dest.equals("#") && !dest.equals("/") && !dest.equals("\\")) {
                        rob.r = nr;
                        rob.c = nc;
                    }
                }
            }

            // 2. Checkpoint Collection
            Set<String> newlyClaimedThisTurn = new HashSet<>();
            for (Robot rob : robots) {
                if (!rob.alive) continue;
                String cell = grid[rob.r][rob.c];
                if (cell.startsWith("c")) {
                    if (!globallyClaimedCheckpoints.contains(cell) && !rob.collectedCheckpoints.contains(cell)) {
                        rob.collectedCheckpoints.add(cell);
                        rob.strength += 10;
                        rob.range += 1;
                        rob.hasCheckpoint = true;
                        rob.revR = rob.r;
                        rob.revC = rob.c;
                        rob.revDir = rob.dir;
                        rob.revStrength = rob.strength;
                        newlyClaimedThisTurn.add(cell);
                    }
                }
            }
            globallyClaimedCheckpoints.addAll(newlyClaimedThisTurn);

            // 3. Laser Attacks & Same-Cell Battles
            Map<String, List<Robot>> cellOccupants = new HashMap<>();
            for (Robot rob : robots) {
                if (rob.alive) {
                    String key = rob.r + "," + rob.c;
                    cellOccupants.computeIfAbsent(key, k -> new ArrayList<>()).add(rob);
                }
            }

            Map<Robot, Set<Robot>> hitsGiven = new HashMap<>();
            for (Robot rob : robots) {
                hitsGiven.put(rob, new HashSet<>());
            }

            // 3a. Same-cell opposing robot battles
            for (List<Robot> group : cellOccupants.values()) {
                if (group.size() > 1) {
                    for (int i = 0; i < group.size(); i++) {
                        for (int j = 0; j < group.size(); j++) {
                            if (i != j && group.get(i).team != group.get(j).team) {
                                hitsGiven.get(group.get(i)).add(group.get(j));
                            }
                        }
                    }
                }
            }

            // 3b. Laser beam firing (only if cooldown == 0)
            for (Robot shooter : robots) {
                if (!shooter.alive || shooter.cooldown > 0) continue;

                int cr = shooter.r;
                int cc = shooter.c;
                int cdir = shooter.dir;
                int remRange = shooter.range;

                while (remRange > 0) {
                    cr += DR[cdir];
                    cc += DC[cdir];

                    if (cr < 0 || cr >= R || cc < 0 || cc >= C) break;

                    String cell = grid[cr][cc];
                    if (cell.equals("#")) break;

                    if (cell.equals("/")) {
                        cdir = reflectSlash(cdir);
                        continue;
                    } else if (cell.equals("\\")) {
                        cdir = reflectBackslash(cdir);
                        continue;
                    }

                    remRange--;

                    String key = cr + "," + cc;
                    if (cellOccupants.containsKey(key)) {
                        List<Robot> targets = cellOccupants.get(key);
                        for (Robot target : targets) {
                            if (target.team != shooter.team) {
                                hitsGiven.get(shooter).add(target);
                            }
                        }
                        break;
                    }
                }
            }

            // 4. Resolve Combat using pre-combat strengths
            Set<Robot> destroyed = new HashSet<>();
            Set<Robot> gotKill = new HashSet<>();
            Map<Robot, Integer> strengthGain = new HashMap<>();

            for (Robot a : robots) {
                if (!a.alive) continue;
                for (Robot b : hitsGiven.get(a)) {
                    boolean mutual = hitsGiven.get(b).contains(a);
                    if (mutual) {
                        if (a.name.compareTo(b.name) < 0) {
                            if (a.strength > b.strength) {
                                destroyed.add(b);
                                gotKill.add(a);
                                strengthGain.put(a, strengthGain.getOrDefault(a, 0) + 5);
                            } else if (b.strength > a.strength) {
                                destroyed.add(a);
                                gotKill.add(b);
                                strengthGain.put(b, strengthGain.getOrDefault(b, 0) + 5);
                            } else {
                                destroyed.add(a);
                                destroyed.add(b);
                            }
                        }
                    } else {
                        destroyed.add(b);
                        gotKill.add(a);
                        strengthGain.put(a, strengthGain.getOrDefault(a, 0) + 5);
                    }
                }
            }

            // Apply strength gains to surviving killers
            for (Map.Entry<Robot, Integer> entry : strengthGain.entrySet()) {
                Robot killer = entry.getKey();
                if (!destroyed.contains(killer)) {
                    killer.strength += entry.getValue();
                }
            }

            // 5. Cooldown updates at end of turn
            for (Robot rob : robots) {
                if (!rob.alive) continue;
                if (rob.cooldown > 0) {
                    rob.cooldown--;
                }
                if (gotKill.contains(rob)) {
                    rob.cooldown = S;
                }
            }

            // 6. Destruction & Revival resolution
            for (Robot dead : destroyed) {
                if (dead.hasCheckpoint) {
                    dead.r = dead.revR;
                    dead.c = dead.revC;
                    dead.dir = dead.revDir;
                    dead.strength = dead.revStrength;
                } else {
                    dead.alive = false;
                }
            }
        }

        // 7. Find winning surviving robot
        Robot winner = null;
        for (Robot rob : robots) {
            if (!rob.alive) continue;
            if (winner == null || rob.strength > winner.strength ||
               (rob.strength == winner.strength && rob.name.compareTo(winner.name) < 0)) {
                winner = rob;
            }
        }

        if (winner == null) {
            System.out.print("0");
        } else {
            System.out.print(winner.name + " " + winner.strength);
        }
    }
}