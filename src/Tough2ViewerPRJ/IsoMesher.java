package Tough2ViewerPRJ;

import java.util.HashMap;

/**
 * Isosurface of a scalar field defined on a structured grid (x fastest, then y, then z). The nodes can have any position
 * (curvilinear grid), so dipping layers and graded spacing are handled. Each hexahedral cell is split in 6 tetrahedra along the
 * same diagonal (the faces of neighbouring cells match, so there are no cracks); vertices on the edges are shared and the
 * normals are smooth and point towards increasing values. No external library is needed.
 */
final class IsoMesher {

    /** Triangles of one isosurface. */
    static final class Mesh {

        float[] vertices = new float[0];//x,y,z
        float[] normals = new float[0];//x,y,z (unit)
        int[] indices = new int[0];//3 per triangle

        int vertexCount() {
            return vertices.length / 3;
        }

        int triangleCount() {
            return indices.length / 3;
        }
    }

    private IsoMesher() {
    }

    // corners of the hexahedron: bit 0 = i, bit 1 = j, bit 2 = k, in the order 0..7 of the usual numbering
    private static final int[][] CORNER = {{0, 0, 0}, {1, 0, 0}, {1, 1, 0}, {0, 1, 0}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}};
    private static final int[][] TETS = {{0, 1, 2, 6}, {0, 2, 3, 6}, {0, 3, 7, 6}, {0, 7, 4, 6}, {0, 4, 5, 6}, {0, 5, 1, 6}};

    private static final class Builder {

        final float[][] xyz;
        final float iso;
        final long nodes;
        final HashMap<Long, Integer> map = new HashMap<Long, Integer>();
        float[] pos = new float[3 * 1024];
        int nv = 0;
        int[] idx = new int[3 * 1024];
        int ni = 0;

        Builder(float[][] xyz, float iso, long nodes) {
            this.xyz = xyz;
            this.iso = iso;
            this.nodes = nodes;
        }

        int vertex(int a, int b, float va, float vb) {
            int lo = Math.min(a, b);
            int hi = Math.max(a, b);
            Long key = Long.valueOf(lo * nodes + hi);
            Integer found = map.get(key);
            if (found != null) {
                return found.intValue();
            }
            float t = (iso - va) / (vb - va);
            if (nv * 3 + 3 > pos.length) {
                pos = java.util.Arrays.copyOf(pos, pos.length * 2);
            }
            for (int c = 0; c < 3; c++) {
                pos[nv * 3 + c] = xyz[c][a] + t * (xyz[c][b] - xyz[c][a]);
            }
            map.put(key, Integer.valueOf(nv));
            return nv++;
        }

        void triangle(int a, int b, int c, float[] g) {
            // orientation: the normal must point towards increasing values (gradient g of the tetrahedron)
            float ux = pos[b * 3] - pos[a * 3];
            float uy = pos[b * 3 + 1] - pos[a * 3 + 1];
            float uz = pos[b * 3 + 2] - pos[a * 3 + 2];
            float vx = pos[c * 3] - pos[a * 3];
            float vy = pos[c * 3 + 1] - pos[a * 3 + 1];
            float vz = pos[c * 3 + 2] - pos[a * 3 + 2];
            float nx = uy * vz - uz * vy;
            float ny = uz * vx - ux * vz;
            float nz = ux * vy - uy * vx;
            if (nx == 0 && ny == 0 && nz == 0) {
                return;//degenerate
            }
            if (nx * g[0] + ny * g[1] + nz * g[2] < 0) {
                int tmp = b;
                b = c;
                c = tmp;
            }
            if (ni + 3 > idx.length) {
                idx = java.util.Arrays.copyOf(idx, idx.length * 2);
            }
            idx[ni++] = a;
            idx[ni++] = b;
            idx[ni++] = c;
        }
    }

    /** Gradient of the linear field in a tetrahedron (zero if the tetrahedron is degenerate). */
    private static void gradient(float[][] xyz, int[] n, float[] v, float[] g) {
        double[][] m = new double[3][3];
        double[] r = new double[3];
        for (int r1 = 0; r1 < 3; r1++) {
            for (int c = 0; c < 3; c++) {
                m[r1][c] = xyz[c][n[r1 + 1]] - xyz[c][n[0]];
            }
            r[r1] = v[r1 + 1] - v[0];
        }
        double det = m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1]) - m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0])
                + m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]);
        if (Math.abs(det) < 1e-300) {
            g[0] = g[1] = g[2] = 0;
            return;
        }
        for (int c = 0; c < 3; c++) {
            double[][] t = new double[3][3];
            for (int a = 0; a < 3; a++) {
                for (int b = 0; b < 3; b++) {
                    t[a][b] = (b == c) ? r[a] : m[a][b];
                }
            }
            double d = t[0][0] * (t[1][1] * t[2][2] - t[1][2] * t[2][1]) - t[0][1] * (t[1][0] * t[2][2] - t[1][2] * t[2][0])
                    + t[0][2] * (t[1][0] * t[2][1] - t[1][1] * t[2][0]);
            g[c] = (float) (d / det);
        }
    }

    /**
     * @param xyz coordinates [3][n] of the nodes
     * @param nx nodes along x (fastest); ny along y; nz along z
     * @param values value at each node (NaN = no data: the cells that use it are skipped)
     * @param iso level of the surface
     */
    static Mesh build(float[][] xyz, int nx, int ny, int nz, float[] values, float iso) {
        long total = (long) nx * ny * nz;
        Builder bd = new Builder(xyz, iso, total);
        int[] node = new int[8];
        float[] val = new float[8];
        int[] tn = new int[4];
        float[] tv = new float[4];
        float[] g = new float[3];
        int[] in = new int[4];
        int[] out = new int[4];
        for (int k = 0; k < nz - 1; k++) {
            for (int j = 0; j < ny - 1; j++) {
                for (int i = 0; i < nx - 1; i++) {
                    float lo = Float.MAX_VALUE;
                    float hi = -Float.MAX_VALUE;
                    boolean bad = false;
                    for (int c = 0; c < 8; c++) {
                        int n = (i + CORNER[c][0]) + nx * ((j + CORNER[c][1]) + ny * (k + CORNER[c][2]));
                        node[c] = n;
                        float v = values[n];
                        if (v != v) {
                            bad = true;
                            break;
                        }
                        val[c] = v;
                        lo = Math.min(lo, v);
                        hi = Math.max(hi, v);
                    }
                    if (bad || iso < lo || iso > hi || lo == hi) {
                        continue;
                    }
                    for (int[] tet : TETS) {
                        int nin = 0;
                        int nout = 0;
                        for (int q = 0; q < 4; q++) {
                            tn[q] = node[tet[q]];
                            tv[q] = val[tet[q]];
                            if (tv[q] >= iso) {
                                in[nin++] = q;
                            } else {
                                out[nout++] = q;
                            }
                        }
                        if (nin == 0 || nin == 4) {
                            continue;
                        }
                        gradient(xyz, tn, tv, g);
                        if (g[0] == 0 && g[1] == 0 && g[2] == 0) {
                            continue;
                        }
                        if (nin == 1) {
                            int a = in[0];
                            int v0 = bd.vertex(tn[a], tn[out[0]], tv[a], tv[out[0]]);
                            int v1 = bd.vertex(tn[a], tn[out[1]], tv[a], tv[out[1]]);
                            int v2 = bd.vertex(tn[a], tn[out[2]], tv[a], tv[out[2]]);
                            bd.triangle(v0, v1, v2, g);
                        } else if (nin == 3) {
                            int a = out[0];
                            int v0 = bd.vertex(tn[a], tn[in[0]], tv[a], tv[in[0]]);
                            int v1 = bd.vertex(tn[a], tn[in[1]], tv[a], tv[in[1]]);
                            int v2 = bd.vertex(tn[a], tn[in[2]], tv[a], tv[in[2]]);
                            bd.triangle(v0, v1, v2, g);
                        } else {
                            int v0 = bd.vertex(tn[in[0]], tn[out[0]], tv[in[0]], tv[out[0]]);
                            int v1 = bd.vertex(tn[in[0]], tn[out[1]], tv[in[0]], tv[out[1]]);
                            int v2 = bd.vertex(tn[in[1]], tn[out[1]], tv[in[1]], tv[out[1]]);
                            int v3 = bd.vertex(tn[in[1]], tn[out[0]], tv[in[1]], tv[out[0]]);
                            bd.triangle(v0, v1, v2, g);
                            bd.triangle(v0, v2, v3, g);
                        }
                    }
                }
            }
        }
        Mesh m = new Mesh();
        m.vertices = java.util.Arrays.copyOf(bd.pos, bd.nv * 3);
        m.indices = java.util.Arrays.copyOf(bd.idx, bd.ni);
        // smooth normals: area weighted sum of the normals of the triangles around each vertex
        float[] nrm = new float[bd.nv * 3];
        for (int t = 0; t < bd.ni; t += 3) {
            int a = m.indices[t];
            int b = m.indices[t + 1];
            int c = m.indices[t + 2];
            float ux = m.vertices[b * 3] - m.vertices[a * 3];
            float uy = m.vertices[b * 3 + 1] - m.vertices[a * 3 + 1];
            float uz = m.vertices[b * 3 + 2] - m.vertices[a * 3 + 2];
            float vx = m.vertices[c * 3] - m.vertices[a * 3];
            float vy = m.vertices[c * 3 + 1] - m.vertices[a * 3 + 1];
            float vz = m.vertices[c * 3 + 2] - m.vertices[a * 3 + 2];
            float fx = uy * vz - uz * vy;
            float fy = uz * vx - ux * vz;
            float fz = ux * vy - uy * vx;
            for (int q = 0; q < 3; q++) {
                int v = m.indices[t + q];
                nrm[v * 3] += fx;
                nrm[v * 3 + 1] += fy;
                nrm[v * 3 + 2] += fz;
            }
        }
        for (int v = 0; v < bd.nv; v++) {
            float l = (float) Math.sqrt(nrm[v * 3] * nrm[v * 3] + nrm[v * 3 + 1] * nrm[v * 3 + 1] + nrm[v * 3 + 2] * nrm[v * 3 + 2]);
            if (l > 0) {
                nrm[v * 3] /= l;
                nrm[v * 3 + 1] /= l;
                nrm[v * 3 + 2] /= l;
            } else {
                nrm[v * 3 + 2] = 1;
            }
        }
        m.normals = nrm;
        return m;
    }
}
