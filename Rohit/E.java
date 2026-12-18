import java.util.*;

public class E {
    static final double EPS = 1e-6;

    static class Pt implements Comparable<Pt> {
        double x, y;
        Pt(double x, double y) {
            this.x = x;
            this.y = y;
        }
        public int compareTo(Pt o) {
            if (Math.abs(this.x - o.x) > EPS) return this.x < o.x ? -1 : 1;
            if (Math.abs(this.y - o.y) > EPS) return this.y < o.y ? -1 : 1;
            return 0;
        }
        public boolean equals(Object o) {
            if (!(o instanceof Pt)) return false;
            Pt p = (Pt) o;
            return Math.abs(x - p.x) <= EPS && Math.abs(y - p.y) <= EPS;
        }
        public int hashCode() {
            long hx = Math.round(x * 10000.0);
            long hy = Math.round(y * 10000.0);
            return (int) (hx * 31 + hy);
        }
    }

    static class Seg {
        Pt a, b;
        Seg(Pt a, Pt b) {
            if (a.compareTo(b) <= 0) {
                this.a = a;
                this.b = b;
            } else {
                this.a = b;
                this.b = a;
            }
        }
        public boolean equals(Object o) {
            if (!(o instanceof Seg)) return false;
            Seg s = (Seg) o;
            return a.equals(s.a) && b.equals(s.b);
        }
        public int hashCode() {
            return a.hashCode() * 31 + b.hashCode();
        }
    }

    static class Face {
        List<Pt> poly;
        double area;
        Face(List<Pt> poly, double area) {
            this.poly = poly;
            this.area = area;
        }
    }

    static class PlanarGraph {
        List<Pt> pts = new ArrayList<Pt>();
        Set<Seg> edges = new HashSet<Seg>();
        List<Face> faces = new ArrayList<Face>();
    }

    static class TransformKey {
        long tx, ty, c, s;
        int ref;
        TransformKey(double tx, double ty, double cos, double sin, boolean reflect) {
            this.tx = Math.round(tx * 10000.0);
            this.ty = Math.round(ty * 10000.0);
            this.c = Math.round(cos * 100000.0);
            this.s = Math.round(sin * 100000.0);
            this.ref = reflect ? 1 : 0;
        }
        public boolean equals(Object o) {
            if (!(o instanceof TransformKey)) return false;
            TransformKey k = (TransformKey) o;
            return tx == k.tx && ty == k.ty && c == k.c && s == k.s && ref == k.ref;
        }
        public int hashCode() {
            long h = tx;
            h = h * 31 + ty;
            h = h * 31 + c;
            h = h * 31 + s;
            h = h * 31 + ref;
            return (int) h;
        }
    }

    static double dist(Pt a, Pt b) {
        double dx = a.x - b.x;
        double dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    static double cross(Pt o, Pt a, Pt b) {
        return (a.x - o.x) * (b.y - o.y) - (a.y - o.y) * (b.x - o.x);
    }

    static boolean onSegment(Pt p, Pt a, Pt b) {
        double len = dist(a, b);
        if (len <= EPS) return dist(p, a) <= EPS;
        if (Math.abs(cross(a, b, p)) > EPS * len) return false;
        return p.x >= Math.min(a.x, b.x) - EPS && p.x <= Math.max(a.x, b.x) + EPS &&
               p.y >= Math.min(a.y, b.y) - EPS && p.y <= Math.max(a.y, b.y) + EPS;
    }

    static Pt lineIntersect(Pt a, Pt b, Pt c, Pt d) {
        double a1 = b.y - a.y;
        double b1 = a.x - b.x;
        double c1 = a1 * a.x + b1 * a.y;

        double a2 = d.y - c.y;
        double b2 = c.x - d.x;
        double c2 = a2 * c.x + b2 * c.y;

        double det = a1 * b2 - a2 * b1;
        if (Math.abs(det) <= 1e-11) return null;

        Pt p = new Pt((b2 * c1 - b1 * c2) / det, (a1 * c2 - a2 * c1) / det);
        if (onSegment(p, a, b) && onSegment(p, c, d)) return p;
        return null;
    }

    static void addUniquePt(List<Pt> list, Pt p) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equals(p)) return;
        }
        list.add(p);
    }

    static PlanarGraph buildPlanarGraph(List<Seg> rawSegs) {
        List<Pt> allPts = new ArrayList<Pt>();
        for (int i = 0; i < rawSegs.size(); i++) {
            addUniquePt(allPts, rawSegs.get(i).a);
            addUniquePt(allPts, rawSegs.get(i).b);
        }
        for (int i = 0; i < rawSegs.size(); i++) {
            for (int j = i + 1; j < rawSegs.size(); j++) {
                Pt inter = lineIntersect(rawSegs.get(i).a, rawSegs.get(i).b, rawSegs.get(j).a, rawSegs.get(j).b);
                if (inter != null) addUniquePt(allPts, inter);
            }
        }
        Collections.sort(allPts);

        Set<Seg> atomicEdges = new HashSet<Seg>();
        for (int k = 0; k < rawSegs.size(); k++) {
            Seg s = rawSegs.get(k);
            List<Pt> onSeg = new ArrayList<Pt>();
            for (int i = 0; i < allPts.size(); i++) {
                Pt p = allPts.get(i);
                if (onSegment(p, s.a, s.b)) onSeg.add(p);
            }
            for (int i = 0; i < onSeg.size(); i++) {
                int minIdx = i;
                double minD = dist(s.a, onSeg.get(i));
                for (int j = i + 1; j < onSeg.size(); j++) {
                    double d = dist(s.a, onSeg.get(j));
                    if (d < minD) {
                        minD = d;
                        minIdx = j;
                    }
                }
                Pt tmp = onSeg.get(i);
                onSeg.set(i, onSeg.get(minIdx));
                onSeg.set(minIdx, tmp);
            }
            for (int i = 0; i + 1 < onSeg.size(); i++) {
                if (!onSeg.get(i).equals(onSeg.get(i + 1))) {
                    atomicEdges.add(new Seg(onSeg.get(i), onSeg.get(i + 1)));
                }
            }
        }

        PlanarGraph pg = new PlanarGraph();
        pg.pts = allPts;
        pg.edges = atomicEdges;

        int n = allPts.size();
        Map<Pt, Integer> idxMap = new HashMap<Pt, Integer>();
        for (int i = 0; i < n; i++) idxMap.put(allPts.get(i), i);

        List<List<Integer>> adj = new ArrayList<List<Integer>>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<Integer>());
        for (Seg e : atomicEdges) {
            int u = idxMap.get(e.a);
            int v = idxMap.get(e.b);
            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        for (int u = 0; u < n; u++) {
            List<Integer> nb = adj.get(u);
            Pt pu = allPts.get(u);
            for (int i = 0; i < nb.size(); i++) {
                int minIdx = i;
                Pt pv1 = allPts.get(nb.get(i));
                double minAng = Math.atan2(pv1.y - pu.y, pv1.x - pu.x);
                for (int j = i + 1; j < nb.size(); j++) {
                    Pt pv2 = allPts.get(nb.get(j));
                    double ang = Math.atan2(pv2.y - pu.y, pv2.x - pu.x);
                    if (ang < minAng) {
                        minAng = ang;
                        minIdx = j;
                    }
                }
                Integer tmp = nb.get(i);
                nb.set(i, nb.get(minIdx));
                nb.set(minIdx, tmp);
            }
        }

        Set<Long> visitedHalf = new HashSet<Long>();
        for (int u = 0; u < n; u++) {
            List<Integer> uNb = adj.get(u);
            for (int ni = 0; ni < uNb.size(); ni++) {
                int v = uNb.get(ni);
                long key = (((long) u) << 32) | (v & 0xffffffffL);
                if (visitedHalf.contains(key)) continue;

                List<Pt> cycle = new ArrayList<Pt>();
                int currU = u, currV = v;
                boolean valid = true;
                while (true) {
                    long hKey = (((long) currU) << 32) | (currV & 0xffffffffL);
                    if (visitedHalf.contains(hKey)) {
                        if (currU != u || currV != v) valid = false;
                        break;
                    }
                    visitedHalf.add(hKey);
                    cycle.add(allPts.get(currU));

                    List<Integer> neighbors = adj.get(currV);
                    int idx = neighbors.indexOf(currU);
                    int nextV = neighbors.get((idx - 1 + neighbors.size()) % neighbors.size());
                    currU = currV;
                    currV = nextV;
                    if (cycle.size() > 2 * atomicEdges.size() + 5) {
                        valid = false;
                        break;
                    }
                }

                if (valid && cycle.size() >= 3) {
                    double signedArea = 0;
                    for (int i = 0; i < cycle.size(); i++) {
                        Pt p1 = cycle.get(i);
                        Pt p2 = cycle.get((i + 1) % cycle.size());
                        signedArea += (p1.x * p2.y - p2.x * p1.y);
                    }
                    signedArea *= 0.5;
                    if (signedArea > EPS) {
                        pg.faces.add(new Face(cycle, signedArea));
                    }
                }
            }
        }
        return pg;
    }

    static Pt transform(Pt p, Pt origFrom, double angFrom, Pt origTo, double angTo, boolean reflect) {
        double dx = p.x - origFrom.x;
        double dy = p.y - origFrom.y;
        double c1 = Math.cos(-angFrom), s1 = Math.sin(-angFrom);
        double lx = dx * c1 - dy * s1;
        double ly = dx * s1 + dy * c1;
        if (reflect) ly = -ly;
        double c2 = Math.cos(angTo), s2 = Math.sin(angTo);
        double rx = lx * c2 - ly * s2;
        double ry = lx * s2 + ly * c2;
        return new Pt(origTo.x + rx, origTo.y + ry);
    }

    static boolean pointInPolyStrict(Pt p, List<Pt> poly) {
        boolean inside = false;
        int sz = poly.size();
        for (int i = 0, j = sz - 1; i < sz; j = i++) {
            Pt pi = poly.get(i), pj = poly.get(j);
            if (onSegment(p, pi, pj)) return false;
            boolean intersect = ((pi.y > p.y) != (pj.y > p.y)) &&
                    (p.x < (pj.x - pi.x) * (p.y - pi.y) / (pj.y - pi.y + 1e-18) + pi.x);
            if (intersect) inside = !inside;
        }
        return inside;
    }

    static boolean pointInPolyInclusive(Pt p, List<Pt> poly) {
        int sz = poly.size();
        for (int i = 0, j = sz - 1; i < sz; j = i++) {
            if (onSegment(p, poly.get(j), poly.get(i))) return true;
        }
        return pointInPolyStrict(p, poly);
    }

    static Pt getInteriorPoint(List<Pt> poly) {
        double cx = 0, cy = 0;
        for (int i = 0; i < poly.size(); i++) {
            cx += poly.get(i).x;
            cy += poly.get(i).y;
        }
        Pt c = new Pt(cx / poly.size(), cy / poly.size());
        if (pointInPolyStrict(c, poly)) return c;

        int m = poly.size();
        for (int i = 0; i < m; i++) {
            Pt a = poly.get((i - 1 + m) % m);
            Pt b = poly.get(i);
            Pt d = poly.get((i + 1) % m);
            if (cross(a, b, d) > EPS) {
                Pt mid = new Pt((a.x + b.x + d.x) / 3.0, (a.y + b.y + d.y) / 3.0);
                if (pointInPolyStrict(mid, poly)) return mid;
            }
        }
        return c;
    }

    static boolean segmentPassesThroughShapeInterior(Pt p1, Pt p2, List<Face> shapeFaces, List<Seg> shapeEdges) {
        // Check midpoints of subdivisions created by shapeEdges along segment (p1, p2)
        List<Pt> splits = new ArrayList<Pt>();
        splits.add(p1);
        splits.add(p2);
        for (int i = 0; i < shapeEdges.size(); i++) {
            Seg se = shapeEdges.get(i);
            Pt inter = lineIntersect(p1, p2, se.a, se.b);
            if (inter != null) addUniquePt(splits, inter);
        }
        // Sort along p1 -> p2
        for (int i = 0; i < splits.size(); i++) {
            int minIdx = i;
            double minD = dist(p1, splits.get(i));
            for (int j = i + 1; j < splits.size(); j++) {
                double d = dist(p1, splits.get(j));
                if (d < minD) {
                    minD = d;
                    minIdx = j;
                }
            }
            Pt tmp = splits.get(i);
            splits.set(i, splits.get(minIdx));
            splits.set(minIdx, tmp);
        }
        for (int i = 0; i + 1 < splits.size(); i++) {
            Pt m = new Pt((splits.get(i).x + splits.get(i + 1).x) * 0.5,
                          (splits.get(i).y + splits.get(i + 1).y) * 0.5);
            for (int f = 0; f < shapeFaces.size(); f++) {
                if (pointInPolyStrict(m, shapeFaces.get(f).poly)) return true;
            }
        }
        return false;
    }

    static int countMinimumLineCuts(List<Seg> cutSegments, List<Face> mappedBFaces, List<Seg> mappedBEdges) {
        if (cutSegments.isEmpty()) return 0;
        List<Seg> remaining = new ArrayList<Seg>(cutSegments);
        int cuts = 0;

        while (!remaining.isEmpty()) {
            Seg base = remaining.get(0);
            List<Seg> collinear = new ArrayList<Seg>();
            List<Seg> nextRem = new ArrayList<Seg>();

            double baseLen = dist(base.a, base.b);
            for (int i = 0; i < remaining.size(); i++) {
                Seg s = remaining.get(i);
                if (Math.abs(cross(base.a, base.b, s.a)) <= EPS * baseLen &&
                    Math.abs(cross(base.a, base.b, s.b)) <= EPS * baseLen) {
                    collinear.add(s);
                } else {
                    nextRem.add(s);
                }
            }

            // Sort collinear segments along the line direction
            double ux = (base.b.x - base.a.x) / baseLen;
            double uy = (base.b.y - base.a.y) / baseLen;

            int k = collinear.size();
            double[] tMin = new double[k];
            double[] tMax = new double[k];
            Pt[] pMin = new Pt[k];
            Pt[] pMax = new Pt[k];

            for (int i = 0; i < k; i++) {
                Seg s = collinear.get(i);
                double t1 = (s.a.x - base.a.x) * ux + (s.a.y - base.a.y) * uy;
                double t2 = (s.b.x - base.a.x) * ux + (s.b.y - base.a.y) * uy;
                if (t1 <= t2) {
                    tMin[i] = t1; pMin[i] = s.a;
                    tMax[i] = t2; pMax[i] = s.b;
                } else {
                    tMin[i] = t2; pMin[i] = s.b;
                    tMax[i] = t1; pMax[i] = s.a;
                }
            }

            for (int i = 0; i < k; i++) {
                int minIdx = i;
                for (int j = i + 1; j < k; j++) {
                    if (tMin[j] < tMin[minIdx]) minIdx = j;
                }
                double tmpD = tMin[i]; tMin[i] = tMin[minIdx]; tMin[minIdx] = tmpD;
                tmpD = tMax[i]; tMax[i] = tMax[minIdx]; tMax[minIdx] = tmpD;
                Pt tmpP = pMin[i]; pMin[i] = pMin[minIdx]; pMin[minIdx] = tmpP;
                tmpP = pMax[i]; pMax[i] = pMax[minIdx]; pMax[minIdx] = tmpP;
            }

            // Merge collinear cuts unless Shape B's interior blocks the straight cut between them
            int lineGroups = 1;
            Pt curEndPt = pMax[0];
            double curEndT = tMax[0];
            for (int i = 1; i < k; i++) {
                if (tMin[i] > curEndT + EPS) {
                    if (segmentPassesThroughShapeInterior(curEndPt, pMin[i], mappedBFaces, mappedBEdges)) {
                        lineGroups++;
                    }
                }
                if (tMax[i] > curEndT) {
                    curEndT = tMax[i];
                    curEndPt = pMax[i];
                }
            }

            cuts += lineGroups;
            remaining = nextRem;
        }
        return cuts;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;

        int n = sc.nextInt();
        List<Seg> segsA = new ArrayList<Seg>();
        for (int i = 0; i < n; i++) {
            segsA.add(new Seg(new Pt(sc.nextDouble(), sc.nextDouble()), new Pt(sc.nextDouble(), sc.nextDouble())));
        }

        int m = sc.nextInt();
        List<Seg> segsB = new ArrayList<Seg>();
        for (int i = 0; i < m; i++) {
            segsB.add(new Seg(new Pt(sc.nextDouble(), sc.nextDouble()), new Pt(sc.nextDouble(), sc.nextDouble())));
        }

        PlanarGraph pgA = buildPlanarGraph(segsA);
        PlanarGraph pgB = buildPlanarGraph(segsB);

        if (pgB.faces.isEmpty() || pgA.faces.isEmpty()) {
            System.out.println(-1);
            return;
        }

        double areaB = 0;
        for (int i = 0; i < pgB.faces.size(); i++) areaB += pgB.faces.get(i).area;
        double areaA = 0;
        for (int i = 0; i < pgA.faces.size(); i++) areaA += pgA.faces.get(i).area;

        if (areaB > areaA + 1e-4) {
            System.out.println(-1);
            return;
        }

        // Collect all directed segments in A and B
        List<Pt[]> dirEdgesA = new ArrayList<Pt[]>();
        for (Seg e : pgA.edges) {
            dirEdgesA.add(new Pt[]{e.a, e.b});
            dirEdgesA.add(new Pt[]{e.b, e.a});
        }
        for (int i = 0; i < segsA.size(); i++) {
            Seg s = segsA.get(i);
            dirEdgesA.add(new Pt[]{s.a, s.b});
            dirEdgesA.add(new Pt[]{s.b, s.a});
        }

        List<Pt[]> dirEdgesB = new ArrayList<Pt[]>();
        for (Seg e : pgB.edges) {
            dirEdgesB.add(new Pt[]{e.a, e.b});
            dirEdgesB.add(new Pt[]{e.b, e.a});
        }
        for (int i = 0; i < segsB.size(); i++) {
            Seg s = segsB.get(i);
            dirEdgesB.add(new Pt[]{s.a, s.b});
            dirEdgesB.add(new Pt[]{s.b, s.a});
        }

        // Build list of candidate alignment pairs: (bStart, bEnd, aStart, aEnd)
        List<Pt[]> alignments = new ArrayList<Pt[]>();

        // 1. Align ANY directed edge of B to ANY directed edge of A
        for (int i = 0; i < dirEdgesB.size(); i++) {
            Pt[] eb = dirEdgesB.get(i);
            for (int j = 0; j < dirEdgesA.size(); j++) {
                Pt[] ea = dirEdgesA.get(j);
                alignments.add(new Pt[]{eb[0], eb[1], ea[0], ea[1]});
            }
        }

        // 2. Align ANY vertex pair of B to ANY vertex pair of A of matching Euclidean distance
        for (int i = 0; i < pgB.pts.size(); i++) {
            for (int j = i + 1; j < pgB.pts.size(); j++) {
                Pt b1 = pgB.pts.get(i);
                Pt b2 = pgB.pts.get(j);
                double dB = dist(b1, b2);
                if (dB <= EPS) continue;
                for (int u = 0; u < pgA.pts.size(); u++) {
                    for (int v = u + 1; v < pgA.pts.size(); v++) {
                        Pt a1 = pgA.pts.get(u);
                        Pt a2 = pgA.pts.get(v);
                        if (Math.abs(dist(a1, a2) - dB) <= 1e-4) {
                            alignments.add(new Pt[]{b1, b2, a1, a2});
                            alignments.add(new Pt[]{b1, b2, a2, a1});
                        }
                    }
                }
            }
        }

        int minCuts = Integer.MAX_VALUE;
        boolean[] reflections = new boolean[]{false, true};
        Set<TransformKey> seenTransforms = new HashSet<TransformKey>();

        for (int rIdx = 0; rIdx < 2; rIdx++) {
            boolean reflect = reflections[rIdx];
            for (int alIdx = 0; alIdx < alignments.size(); alIdx++) {
                Pt[] al = alignments.get(alIdx);
                Pt bStart = al[0], bEnd = al[1];
                Pt aStart = al[2], aEnd = al[3];

                double angB = Math.atan2(bEnd.y - bStart.y, bEnd.x - bStart.x);
                double angA = Math.atan2(aEnd.y - aStart.y, aEnd.x - aStart.x);

                Pt originMapped = transform(new Pt(0, 0), bStart, angB, aStart, angA, reflect);
                Pt unitMapped = transform(new Pt(1, 0), bStart, angB, aStart, angA, reflect);
                TransformKey tKey = new TransformKey(
                        originMapped.x, originMapped.y,
                        unitMapped.x - originMapped.x, unitMapped.y - originMapped.y,
                        reflect
                );
                if (seenTransforms.contains(tKey)) continue;
                seenTransforms.add(tKey);

                boolean allVertsInA = true;
                for (int i = 0; i < pgB.pts.size(); i++) {
                    Pt mp = transform(pgB.pts.get(i), bStart, angB, aStart, angA, reflect);
                    boolean inAnyFace = false;
                    for (int j = 0; j < pgA.faces.size(); j++) {
                        if (pointInPolyInclusive(mp, pgA.faces.get(j).poly)) {
                            inAnyFace = true;
                            break;
                        }
                    }
                    if (!inAnyFace) {
                        allVertsInA = false;
                        break;
                    }
                }
                if (!allVertsInA) continue;

                List<Seg> mappedBEdges = new ArrayList<Seg>();
                for (Seg e : pgB.edges) {
                    Pt p1 = transform(e.a, bStart, angB, aStart, angA, reflect);
                    Pt p2 = transform(e.b, bStart, angB, aStart, angA, reflect);
                    mappedBEdges.add(new Seg(p1, p2));
                }

                List<Face> mappedBFaces = new ArrayList<Face>();
                for (int i = 0; i < pgB.faces.size(); i++) {
                    Face f = pgB.faces.get(i);
                    List<Pt> mPoly = new ArrayList<Pt>();
                    for (int j = 0; j < f.poly.size(); j++) {
                        mPoly.add(transform(f.poly.get(j), bStart, angB, aStart, angA, reflect));
                    }
                    mappedBFaces.add(new Face(mPoly, f.area));
                }

                List<Seg> combinedSegs = new ArrayList<Seg>(pgA.edges);
                combinedSegs.addAll(mappedBEdges);
                PlanarGraph combined = buildPlanarGraph(combinedSegs);

                boolean validPlacement = true;
                double coveredBInA = 0;
                Set<Face> keptFaces = new HashSet<Face>();

                for (int i = 0; i < combined.faces.size(); i++) {
                    Face cf = combined.faces.get(i);
                    Pt cen = getInteriorPoint(cf.poly);
                    boolean inA = false;
                    for (int j = 0; j < pgA.faces.size(); j++) {
                        if (pointInPolyStrict(cen, pgA.faces.get(j).poly)) {
                            inA = true;
                            break;
                        }
                    }
                    boolean inB = false;
                    for (int j = 0; j < mappedBFaces.size(); j++) {
                        if (pointInPolyStrict(cen, mappedBFaces.get(j).poly)) {
                            inB = true;
                            break;
                        }
                    }

                    if (inB && !inA) {
                        validPlacement = false;
                        break;
                    }
                    if (inB && inA) {
                        coveredBInA += cf.area;
                        keptFaces.add(cf);
                    }
                }

                if (!validPlacement || Math.abs(coveredBInA - areaB) > 1e-3) continue;

                // Ensure A doesn't have unwanted internal cuts inside B that aren't part of B
                boolean extraInternalInB = false;
                for (Seg ae : pgA.edges) {
                    Pt mid = new Pt((ae.a.x + ae.b.x) / 2.0, (ae.a.y + ae.b.y) / 2.0);
                    boolean insideB = false;
                    for (int j = 0; j < mappedBFaces.size(); j++) {
                        if (pointInPolyStrict(mid, mappedBFaces.get(j).poly)) {
                            insideB = true;
                            break;
                        }
                    }
                    if (insideB) {
                        boolean onBEdge = false;
                        for (int j = 0; j < mappedBEdges.size(); j++) {
                            Seg be = mappedBEdges.get(j);
                            if (onSegment(mid, be.a, be.b)) {
                                onBEdge = true;
                                break;
                            }
                        }
                        if (!onBEdge) {
                            extraInternalInB = true;
                            break;
                        }
                    }
                }
                if (extraInternalInB) continue;

                // Combinatorial half-edge check: find edges separating keptFaces (B) from discarded faces (A \ B)
                List<Seg> cutEdges = new ArrayList<Seg>();
                for (Seg ce : combined.edges) {
                    boolean side1Kept = false, side1InA = false;
                    boolean side2Kept = false, side2InA = false;

                    // Directed half-edge ce.a -> ce.b
                    for (int j = 0; j < combined.faces.size(); j++) {
                        Face cf = combined.faces.get(j);
                        List<Pt> poly = cf.poly;
                        int psz = poly.size();
                        for (int k = 0; k < psz; k++) {
                            Pt u = poly.get(k);
                            Pt v = poly.get((k + 1) % psz);
                            if (u.equals(ce.a) && v.equals(ce.b)) {
                                side1InA = true;
                                if (keptFaces.contains(cf)) side1Kept = true;
                            } else if (u.equals(ce.b) && v.equals(ce.a)) {
                                side2InA = true;
                                if (keptFaces.contains(cf)) side2Kept = true;
                            }
                        }
                    }

                    // Also check if side outside combined faces is inside A
                    Pt mid = new Pt((ce.a.x + ce.b.x) * 0.5, (ce.a.y + ce.b.y) * 0.5);
                    double dx = ce.b.x - ce.a.x, dy = ce.b.y - ce.a.y;
                    double l = Math.sqrt(dx * dx + dy * dy);
                    if (l > EPS) {
                        double nx = -dy / l * 1e-5, ny = dx / l * 1e-5;
                        Pt pLeft = new Pt(mid.x + nx, mid.y + ny);
                        Pt pRight = new Pt(mid.x - nx, mid.y - ny);
                        for (int j = 0; j < pgA.faces.size(); j++) {
                            if (pointInPolyStrict(pLeft, pgA.faces.get(j).poly)) side1InA = true;
                            if (pointInPolyStrict(pRight, pgA.faces.get(j).poly)) side2InA = true;
                        }
                    }

                    if ((side1Kept && side2InA && !side2Kept) || (side2Kept && side1InA && !side1Kept)) {
                        cutEdges.add(ce);
                    }
                }

                int cutsNeeded = countMinimumLineCuts(cutEdges, mappedBFaces, mappedBEdges);
                if (cutsNeeded < minCuts) minCuts = cutsNeeded;
            }
        }

        if (minCuts == Integer.MAX_VALUE) {
            System.out.print(-1);
        } else {
            System.out.print(minCuts);
        }
    }
}