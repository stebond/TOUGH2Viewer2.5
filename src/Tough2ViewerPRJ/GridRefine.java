package Tough2ViewerPRJ;

/**
 * Refinement of a structured 3D grid (x fastest, then y, then z): the coordinates of the points are interpolated linearly and the
 * values with a cubic Catmull-Rom spline along each axis, so that the original points keep their values. The refined values stay
 * inside the range of the original ones.
 */
final class GridRefine {

    private GridRefine() {
    }

    static int refinedLength(int n, int f) {
        return n <= 1 ? n : (n - 1) * f + 1;
    }

    private static float cr(float p0, float p1, float p2, float p3, float t) {
        return p1 + 0.5f * t * (p2 - p0 + t * (2f * p0 - 5f * p1 + 4f * p2 - p3 + t * (3f * (p1 - p2) + p3 - p0)));
    }

    /** One pass along an axis. stride = distance in the array between neighbours along the axis, n = points along the axis. */
    private static float[] pass(float[] v, int[] dims, int axis, int f, boolean cubic) {
        int[] nd = dims.clone();
        nd[axis] = refinedLength(dims[axis], f);
        float[] r = new float[nd[0] * nd[1] * nd[2]];
        int[] strideOld = {1, dims[0], dims[0] * dims[1]};
        int[] strideNew = {1, nd[0], nd[0] * nd[1]};
        int n = dims[axis];
        int m = nd[axis];
        int a1 = (axis + 1) % 3;
        int a2 = (axis + 2) % 3;
        for (int i2 = 0; i2 < dims[a2]; i2++) {
            for (int i1 = 0; i1 < dims[a1]; i1++) {
                int baseOld = i1 * strideOld[a1] + i2 * strideOld[a2];
                int baseNew = i1 * strideNew[a1] + i2 * strideNew[a2];
                for (int j = 0; j < m; j++) {
                    float val;
                    if (n <= 1) {
                        val = v[baseOld];
                    } else {
                        int i = Math.min(j / f, n - 2);
                        float t = (j - i * f) / (float) f;
                        float p1 = v[baseOld + i * strideOld[axis]];
                        float p2 = v[baseOld + (i + 1) * strideOld[axis]];
                        if (cubic) {
                            float p0 = v[baseOld + Math.max(0, i - 1) * strideOld[axis]];
                            float p3 = v[baseOld + Math.min(n - 1, i + 2) * strideOld[axis]];
                            val = cr(p0, p1, p2, p3, t);
                        } else {
                            val = p1 + (p2 - p1) * t;
                        }
                    }
                    r[baseNew + j * strideNew[axis]] = val;
                }
            }
        }
        return r;
    }

    private static float[] all(float[] v, int nx, int ny, int nz, int f, boolean cubic) {
        int[] dims = {nx, ny, nz};
        float[] r = v;
        for (int axis = 0; axis < 3; axis++) {
            r = pass(r, dims, axis, f, cubic);
            dims[axis] = refinedLength(dims[axis], f);
        }
        return r;
    }

    /** Refined values (cubic), limited to the range of the original ones. */
    static float[] values(float[] v, int nx, int ny, int nz, int f) {
        if (f <= 1) {
            return v;
        }
        float lo = Float.MAX_VALUE;
        float hi = -Float.MAX_VALUE;
        for (float x : v) {
            lo = Math.min(lo, x);
            hi = Math.max(hi, x);
        }
        float[] r = all(v, nx, ny, nz, f, true);
        for (int i = 0; i < r.length; i++) {
            r[i] = Math.max(lo, Math.min(hi, r[i]));
        }
        return r;
    }

    /** Refined coordinates (linear) of samples[3][n]. */
    static float[][] coords(float[][] s, int nx, int ny, int nz, int f) {
        if (f <= 1) {
            return s;
        }
        float[][] r = new float[3][];
        for (int c = 0; c < 3; c++) {
            r[c] = all(s[c], nx, ny, nz, f, false);
        }
        return r;
    }
}
