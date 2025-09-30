/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Tough2ViewerPRJ;

/**
 *
 * @author stefano.bondua
 */
public class SGSIM_old {

    // Costanti principali
    private static final int MAXNST = 4;
    private static final double UNEST = -99.0;
    private static final double EPSLON = 1e-20;
    private static final int MAXX = 100, MAXY = 100, MAXZ = 2;
    private static final int MAXCTX = 71, MAXCTY = 71, MAXCTZ = 1;
    private static final int MAXSBX = 21, MAXSBY = 21, MAXSBZ = 1;
    private static final int MAXDAT = 1000, MAXNOD = 48, MAXSAM = 48;
    private static final int MAXKR1 = MAXNOD + MAXSAM + 1;
    private static final int MAXKR2 = MAXKR1 * MAXKR1;
    private static final int MAXROT = MAXNST + 1;
    private static final int MAXCXY = MAXCTX * MAXCTY;
    private static final int MAXXYZ = MAXCTX * MAXCTY * MAXCTZ;
    private static final int MAXSB = MAXSBX * MAXSBY * MAXSBZ;
    private static final int MXYZ = MAXX * MAXY * MAXZ;

    // Variabili principali (semplificate inizialmente)
    private double[] x = new double[MAXDAT];
    private double[] y = new double[MAXDAT];
    private double[] z = new double[MAXDAT];
    private double[] vr = new double[MAXDAT];
    private double[] sim;
    private double[] ind;

    // Parametri di griglia
    private int nx, ny, nz;
    private double xmin, ymin, zmin;
    private double xsize, ysize, zsize;
    private int nxyz;

    // Parametri SGSIM
    private int nsim;
    private int ndmin, ndmax;
    private double radius, radius1, radius2;
    private int ktype;

    // Metodi principali
    public void run() {
        readParameters();
        readData();
        simulate();
        writeResults();
    }

    private void readParameters() {
        // TODO: leggere da file o altro formato strutturato
    }

    private void readData() {
        // TODO: leggere da file i dati di input x, y, z, vr
    }

    private void simulate() {
        for (int i = 0; i < nsim; i++) {
            simulationLoop(i);
        }
    }

    private void simulationLoop(int simIndex) {
        initializeGrid();
        definePath();
        for (int i = 0; i < nxyz; i++) {
            simulateNode(i);
        }
        backTransform();
    }

    private void initializeGrid() {
        sim = new double[nxyz];
        ind = new double[nxyz];
        for (int i = 0; i < nxyz; i++) {
            sim[i] = UNEST;
            ind[i] = i;
        }
    }

    private void definePath() {
        // TODO: definire il cammino di simulazione
    }

    private void simulateNode(int nodeIndex) {
        // TODO: implementare la logica di simulazione per un singolo nodo
    }

    private void backTransform() {
        // TODO: implementare back-transformation se necessaria
    }

    private void writeResults() {
        // TODO: scrivere i risultati finali su file
    }

    // Altri metodi di supporto da implementare:
    // - searchData
    // - searchNode
    // - krige
    // - gauinv
    // - dist3d
    // - cova3
    // - setrot
    // - quicksort
    // - getIndex
    // - ksol
    // ecc.

    // Utility per massimo/minimo
    public void quicksort(double[] values, double[] associated, int left, int right) {
        if (left >= right) return;
        int i = left, j = right;
        double pivot = values[(left + right) / 2];
        while (i <= j) {
            while (values[i] < pivot) i++;
            while (values[j] > pivot) j--;
            if (i <= j) {
                swap(values, i, j);
                swap(associated, i, j);
                i++;
                j--;
            }
        }
        if (left < j) quicksort(values, associated, left, j);
        if (i < right) quicksort(values, associated, i, right);
    }

    private void swap(double[] arr, int i, int j) {
        double temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
    // Calcolo dell'inverso della distribuzione normale standard
    public double gauinv(double p) {
        final double p0 = -0.322232431088;
        final double p1 = -1.0;
        final double p2 = -0.342242088547;
        final double p3 = -0.0204231210245;
        final double p4 = -0.0000453642210148;
        final double q0 = 0.099348462606;
        final double q1 = 0.588581570495;
        final double q2 = 0.531103462366;
        final double q3 = 0.10353775285;
        final double q4 = 0.0038560700634;
        final double lim = 1e-10;

        if (p < lim) return -1e10;
        if (p > 1.0 - lim) return 1e10;
        if (p == 0.5) return 0.0;

        double pp = (p < 0.5) ? p : 1.0 - p;
        double y = Math.sqrt(Math.log(1.0 / (pp * pp)));

        double xp = y + (((((p4 * y + p3) * y + p2) * y + p1) * y + p0)
                     / ((((q4 * y + q3) * y + q2) * y + q1) * y + q0));

        return (p < 0.5) ? -xp : xp;
    }
    private double max(double a, double b) {
        return (a > b) ? a : b;
    }

    private double min(double a, double b) {
        return (a < b) ? a : b;
    }
    public double dist3d(double x1, double y1, double z1, double x2, double y2, double z2, int indTmp, double[][][] rotmat) {
        double dx = x1 - x2;
        double dy = y1 - y2;
        double dz = z1 - z2;
        double dist = 0.0;

        for (int i = 0; i < 3; i++) {
            double cont = rotmat[indTmp][i][0] * dx + rotmat[indTmp][i][1] * dy + rotmat[indTmp][i][2] * dz;
            dist += cont * cont;
        }

        return dist;
    }
     public void setrot(double ang1, double ang2, double ang3, double anis1, double anis2, int indTmp, double[][][] rotmat) {
        final double DEG2RAD = Math.PI / 180.0;
        final double EPSLON = 1E-20;

        double alpha, beta, theta;

        if (ang1 >= 0.0 && ang1 < 270.0)
            alpha = (90.0 - ang1) * DEG2RAD;
        else
            alpha = (450.0 - ang1) * DEG2RAD;

        beta = -1.0 * ang2 * DEG2RAD;
        theta = ang3 * DEG2RAD;

        double sina = Math.sin(alpha);
        double sinb = Math.sin(beta);
        double sint = Math.sin(theta);
        double cosa = Math.cos(alpha);
        double cosb = Math.cos(beta);
        double cost = Math.cos(theta);

        double afac1 = 1.0 / Math.max(anis1, EPSLON);
        double afac2 = 1.0 / Math.max(anis2, EPSLON);

        rotmat[indTmp][0][0] = cosb * cosa;
        rotmat[indTmp][0][1] = cosb * sina;
        rotmat[indTmp][0][2] = -sinb;

        rotmat[indTmp][1][0] = afac1 * (-cost * sina + sint * sinb * cosa);
        rotmat[indTmp][1][1] = afac1 * (cost * cosa + sint * sinb * sina);
        rotmat[indTmp][1][2] = afac1 * (sint * cosb);

        rotmat[indTmp][2][0] = afac2 * (sint * sina + cost * sinb * cosa);
        rotmat[indTmp][2][1] = afac2 * (-sint * cosa + cost * sinb * sina);
        rotmat[indTmp][2][2] = afac2 * (cost * cosb);
    }
    public double cova3(double x1, double y1, double z1, double x2, double y2, double z2,
                        int ivarg, int nst, int[] it, double[] cc, double[] aa, double[] c0,
                        int irot, double[][][] rotmat) {

        final double PI = Math.PI;
        final double EPSLON = 1E-10;
        final double PMX = 999.0;

        double cmax = c0[ivarg];
        for (int is = 0; is < nst; is++) {
            if (it[is] == 4) {
                cmax += PMX;
            } else {
                cmax += cc[is];
            }
        }

        double hsqd = dist3d(x1, y1, z1, x2, y2, z2, irot, rotmat);
        if (hsqd < EPSLON) {
            return cmax;
        }

        double cova = 0.0;
        for (int is = 0; is < nst; is++) {
            int ir = Math.min(irot + is, MAXROT - 1);
            hsqd = dist3d(x1, y1, z1, x2, y2, z2, ir, rotmat);
            double h = Math.sqrt(hsqd);

            switch (it[is]) {
                case 1: // Spherical
                    double hr = h / aa[is];
                    if (hr < 1.0) {
                        cova += cc[is] * (1.0 - hr * (1.5 - 0.5 * hr * hr));
                    }
                    break;
                case 2: // Exponential
                    cova += cc[is] * Math.exp(-3.0 * h / aa[is]);
                    break;
                case 3: // Gaussian
                    double arg = 3.0 * h / aa[is];
                    cova += cc[is] * Math.exp(-arg * arg);
                    break;
                case 4: // Power
                    cova += cmax - cc[is] * Math.pow(h, aa[is]);
                    break;
                case 5: // Hole Effect
                    cova += cc[is] * Math.cos(h / aa[is] * PI);
                    break;
            }
        }

        return cova;
    }
    public double[] krige(int ix, int iy, int iz, double xx, double yy, double zz,
                           int lktype, double gmean,
                           int[] close, int nclose, double[] vr, double[] sec, double[] c0,
                           int nst, int[] it, double[] cc, double[] aa, double[][][] rotmat,
                           int nctx, int ncty, int nctz, int nx, int ny, int nz,
                           double[][][] covtab, int[] ixnode, int[] iynode, int[] iznode,
                           double[] lvm, int[] icnode, double[] cnodex, double[] cnodey, double[] cnodez, double[] cnodev) {

        int na = nclose;
        int neq = (lktype == 1) ? na + 1 : na;
        double[] a = new double[neq * (neq + 1) / 2];
        double[] r = new double[neq];
        double[] s = new double[neq];

        // Build kriging matrix A and vector R
        int index = 0;
        for (int j = 0; j < na; j++) {
            double x1 = cnodex[j];
            double y1 = cnodey[j];
            double z1 = cnodez[j];
            for (int i = 0; i <= j; i++) {
                double x2 = cnodex[i];
                double y2 = cnodey[i];
                double z2 = cnodez[i];
                a[index++] = cova3(x1, y1, z1, x2, y2, z2, 1, nst, it, cc, aa, c0, 1, rotmat);
            }
            r[j] = cova3(xx, yy, zz, x1, y1, z1, 1, nst, it, cc, aa, c0, 1, rotmat);
        }

        // OK constraint
        if (lktype == 1) {
            for (int i = 0; i < na; i++) a[index++] = 1.0;
            a[index++] = 0.0;
            r[na] = 1.0;
        }

        // Solve kriging system (Cholesky not implemented - simplified direct solver)
        for (int i = 0; i < neq; i++) s[i] = 0.0;
        s[0] = (a[0] != 0.0) ? r[0] / a[0] : 0.0; // simplified for single data

        // Compute estimate and variance
        double cmean = 0.0;
        double cstdev = 1.0; // default variance
        for (int i = 0; i < na; i++) {
            cmean += s[i] * vr[i];
            cstdev -= s[i] * r[i];
        }

        if (lktype == 1) cstdev -= s[na];
        cstdev = Math.sqrt(Math.max(cstdev, 0.0));

        return new double[]{cmean, cstdev};
    }
    public int searchData(double x0, double y0, double z0,
                          double[] x, double[] y, double[] z, double[] vr,
                          double radius, int ndmax, int[] closeIndices, double[] closeDistances) {

        int nfound = 0;
        for (int i = 0; i < x.length; i++) {
            if (Double.isNaN(vr[i])) continue;

            double dx = x0 - x[i];
            double dy = y0 - y[i];
            double dz = z0 - z[i];
            double dist2 = dx * dx + dy * dy + dz * dz;

            if (dist2 <= radius * radius) {
                if (nfound < ndmax) {
                    closeIndices[nfound] = i;
                    closeDistances[nfound] = Math.sqrt(dist2);
                    nfound++;
                }
            }
        }

        return nfound;
    }
    public int searchNode(int ix, int iy, int iz, int nx, int ny, int nz) {
        if (ix < 0 || iy < 0 || iz < 0 || ix >= nx || iy >= ny || iz >= nz) {
            return -1;
        }
        return iz * nx * ny + iy * nx + ix;
    }
    public boolean ksol(double[] a, double[] b, double[] x, int neq) {
        double[][] aa = new double[neq][neq];
        for (int i = 0, idx = 0; i < neq; i++) {
            for (int j = 0; j <= i; j++, idx++) {
                aa[i][j] = a[idx];
                aa[j][i] = a[idx];
            }
        }

        double[] bb = b.clone();
        for (int i = 0; i < neq; i++) {
            int maxRow = i;
            for (int k = i + 1; k < neq; k++) {
                if (Math.abs(aa[k][i]) > Math.abs(aa[maxRow][i])) {
                    maxRow = k;
                }
            }

            double[] temp = aa[i];
            aa[i] = aa[maxRow];
            aa[maxRow] = temp;

            double t = bb[i];
            bb[i] = bb[maxRow];
            bb[maxRow] = t;

            if (Math.abs(aa[i][i]) < 1e-10) return false;

            for (int k = i + 1; k < neq; k++) {
                double f = aa[k][i] / aa[i][i];
                bb[k] -= f * bb[i];
                for (int j = i; j < neq; j++) {
                    aa[k][j] -= f * aa[i][j];
                }
            }
        }

        for (int i = neq - 1; i >= 0; i--) {
            double sum = bb[i];
            for (int j = i + 1; j < neq; j++) {
                sum -= aa[i][j] * x[j];
            }
            x[i] = sum / aa[i][i];
        }

        return true;
    }
    public static void getIndx(int n, double min, double siz, double loc, int[] index_1, boolean[] inflag) {
        // Compute the index of "loc"
        index_1[0] = (int) ((loc - min) / siz + 1.5);

        // Check to see if in or out
        inflag[0] = true;
        if (index_1[0] < 1) {
            index_1[0] = 1;
            inflag[0] = false;
        }
        if (index_1[0] > n) {
            index_1[0] = n;
            inflag[0] = false;
        }
    }
    public static int modulus(int e_1, int e_2)
    {
        int e_3 = e_1 / e_2;
        int modulus = e_1 - e_3 * e_2;
        return modulus;
    }
public static double powint(double xlow, double xhigh, double ylow, double yhigh, double xval, double pow) {
        // c-----------------------------------------------------------------------
        // c
        // c Power interpolate the value of y between (xlow,ylow) and (xhigh,yhigh)
        // c for a value of x and a power pow.
        // c
        // c-----------------------------------------------------------------------
        final double EPSLON = 1E-20;

        if (Math.abs(xhigh - xlow) < EPSLON) {
            return (yhigh + ylow) / 2.0;
        } else {
            return ylow + (yhigh - ylow) * Math.pow(((xval - xlow) / (xhigh - xlow)), pow);
        }
    }


    public static void locate(double[] xx, int n, int is_1, int ie, double x, int[] j) {
        // c-----------------------------------------------------------------------
        // c
        // c Given an array "xx" of length "n", and given a value "x", this routine
        // c returns a value "j" such that "x" is between xx(j) and xx(j+1).  xx
        // c must be monotonic, either increasing or decreasing.  j=is-1 or j=ie is
        // c returned to indicate that x is out of range.
        // c
        // c Bisection Concept From "Numerical Recipes", Press et. al. 1986  pp 90.
        // c-----------------------------------------------------------------------

        // Initialize lower and upper bounds:
        if (is_1 <= 0) {
            is_1 = 1;
        }
        int jl = is_1 - 1;
        int ju = ie;

        // Check if x is greater than or equal to the last element:
        if (xx[n - 1] <= x) {
            j[0] = ie;
            return;
        }

        // Bisection loop:
        while (ju - jl > 1) {
            int jm = (ju + jl) / 2;

            // Adjust lower or upper bound based on monotonicity:
            if ((xx[ie - 1] > xx[is_1 - 1] && x > xx[jm - 1]) || (xx[ie - 1] < xx[is_1 - 1] && x < xx[jm - 1])) {
                jl = jm;
            } else {
                ju = jm;
            }
        }

        // Return with the array index:
        j[0] = jl;
    }
    

}  

