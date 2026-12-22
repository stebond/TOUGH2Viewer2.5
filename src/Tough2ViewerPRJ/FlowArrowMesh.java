package Tough2ViewerPRJ;

/**
 * Arrows (thin shaft and cone head) as one indexed triangle mesh with smooth normals and one color per arrow. Every arrow is
 * centered on its position and points along its direction. The triangles are oriented so that the front side is the outer one.
 */
final class FlowArrowMesh {

    float[] vertices;
    float[] normals;
    float[] colors;
    int[] indices;

    private FlowArrowMesh() {
    }

    /**
     * @param pos centers of the arrows (x, y, z)
     * @param dir directions (unit vectors)
     * @param len total length of each arrow
     * @param rgb color of each arrow (r, g, b in 0..1)
     * @param sides number of sides of the shaft and of the cone (3 or more)
     */
    static FlowArrowMesh build(float[] pos, float[] dir, float[] len, float[] rgb, int sides) {
        int n = len.length;
        int N = Math.max(3, sides);
        FlowArrowMesh m = new FlowArrowMesh();
        m.vertices = new float[n * 6 * N * 3];
        m.normals = new float[n * 6 * N * 3];
        m.colors = new float[n * 6 * N * 3];
        m.indices = new int[n * (2 * N + 2 * N + N) * 3];
        int ni = 0;
        for (int a = 0; a < n; a++) {
            double dx = dir[a * 3], dy = dir[a * 3 + 1], dz = dir[a * 3 + 2];
            // orthonormal basis (u, v, d) with u x v = d
            double ux, uy, uz;
            if (Math.abs(dx) < 0.9) {
                ux = 0;
                uy = dz;
                uz = -dy;//d x (1,0,0) direction is (0, dz, -dy)
            } else {
                ux = -dz;
                uy = 0;
                uz = dx;//d x (0,1,0) = (-dz, 0, dx)
            }
            double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
            ux /= ul;
            uy /= ul;
            uz /= ul;
            // u must satisfy u x v = d with v = d x u
            double vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;
            double L = len[a];
            double rs = 0.035 * L, rc = 0.11 * L, hCone = 0.38 * L;
            double cx = pos[a * 3], cy = pos[a * 3 + 1], cz = pos[a * 3 + 2];
            double[] tail = {cx - 0.5 * L * dx, cy - 0.5 * L * dy, cz - 0.5 * L * dz};
            double[] neck = {tail[0] + (L - hCone) * dx, tail[1] + (L - hCone) * dy, tail[2] + (L - hCone) * dz};
            double[] tip = {cx + 0.5 * L * dx, cy + 0.5 * L * dy, cz + 0.5 * L * dz};
            double cl = Math.sqrt(hCone * hCone + rc * rc);
            int base = a * 6 * N;
            for (int i = 0; i < N; i++) {
                double th = 2 * Math.PI * i / N;
                double c = Math.cos(th), s = Math.sin(th);
                double rx = c * ux + s * vx, ry = c * uy + s * vy, rz = c * uz + s * vz;//radial direction
                double cnx = (hCone * rx + rc * dx) / cl, cny = (hCone * ry + rc * dy) / cl, cnz = (hCone * rz + rc * dz) / cl;
                put(m, base + i, tail, rs, rx, ry, rz, rx, ry, rz, rgb, a);
                put(m, base + N + i, neck, rs, rx, ry, rz, rx, ry, rz, rgb, a);
                put(m, base + 2 * N + i, neck, rs, rx, ry, rz, -dx, -dy, -dz, rgb, a);
                put(m, base + 3 * N + i, neck, rc, rx, ry, rz, -dx, -dy, -dz, rgb, a);
                put(m, base + 4 * N + i, neck, rc, rx, ry, rz, cnx, cny, cnz, rgb, a);
                put(m, base + 5 * N + i, tip, 0, rx, ry, rz, cnx, cny, cnz, rgb, a);
            }
            for (int i = 0; i < N; i++) {
                int j = (i + 1) % N;
                // shaft
                m.indices[ni++] = base + i;
                m.indices[ni++] = base + j;
                m.indices[ni++] = base + N + j;
                m.indices[ni++] = base + i;
                m.indices[ni++] = base + N + j;
                m.indices[ni++] = base + N + i;
                // annulus at the base of the cone (faces backwards)
                m.indices[ni++] = base + 2 * N + i;
                m.indices[ni++] = base + 3 * N + j;
                m.indices[ni++] = base + 3 * N + i;
                m.indices[ni++] = base + 2 * N + i;
                m.indices[ni++] = base + 2 * N + j;
                m.indices[ni++] = base + 3 * N + j;
                // cone
                m.indices[ni++] = base + 4 * N + i;
                m.indices[ni++] = base + 4 * N + j;
                m.indices[ni++] = base + 5 * N + i;
            }
        }
        return m;
    }

    private static void put(FlowArrowMesh m, int v, double[] c, double r, double rx, double ry, double rz,
            double nx, double ny, double nz, float[] rgb, int a) {
        m.vertices[v * 3] = (float) (c[0] + r * rx);
        m.vertices[v * 3 + 1] = (float) (c[1] + r * ry);
        m.vertices[v * 3 + 2] = (float) (c[2] + r * rz);
        m.normals[v * 3] = (float) nx;
        m.normals[v * 3 + 1] = (float) ny;
        m.normals[v * 3 + 2] = (float) nz;
        m.colors[v * 3] = rgb[a * 3];
        m.colors[v * 3 + 1] = rgb[a * 3 + 1];
        m.colors[v * 3 + 2] = rgb[a * 3 + 2];
    }
}
