/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.apache.commons.math3.distribution.BetaDistribution;
import org.apache.commons.math3.special.BesselJ;
import org.apache.commons.math3.special.Gamma;
import org.apache.commons.math3.random.MersenneTwister;
import org.apache.commons.math3.random.RandomGenerator;
import org.apache.commons.math3.distribution.NormalDistribution;
import org.apache.commons.math3.distribution.GammaDistribution;

/**
 *
 * @author stefano.bondua
 */
public class TBSIM {
    
    boolean scattered=false;
    String fileWithCoordinates="none";
    String WorkingFolder="";
    int coord_colx=1;
    int coord_coly=2;
    int coord_colz=3;
    int yvariable_col=6;
    boolean nscore_transformData=false;
    int nst_coord_colx=1;
    int nst_coord_coly=2;
    int nst_coord_colz=3;
    String fileWith_nscore_transorm="none";
    
    double x0=1.0;
    double y0=2.0;
    double z0=3.0;

    int nx = 140;
    int ny = 160;
    int nz = 2;
    double dx = 1.0;
    double dy = 1.0;
    double dz = 1.0;
    int[] nd = {1, 1, 1}; // point-support simulation

    // No data or transformation table needed
    double[] limits = {-90, 90};
    double zmin = 0;
    double zmax = 1;
    int[] tail = {1, 1};

    // Model parameters
    int it = 13;   // model type
    double a1 = 10;
    double a2 = 10;
    double a3 = 10;
    double ang1 = 0;
    double ang2 = 0;
    double ang3 = 0;
    double[][] model = {{it, a1, a2, a3, ang1, ang2, ang3},{it,a1, a2, a3, ang1, ang2, ang3}};
    double cc[] = {0.7,0.2};
    double b[] = {3,3};
    double nugget = 0.1;

    // Simulation parameters
    int[] nlines = {1000};
    int nrealiz = 10;
    int seed = 9784498;
    int ntok = 200;

    // No neighborhood needed (non-conditional realizations)
    double[] radius = {0, 0, 0};
    double[] angles = {0, 0, 0};
    int octant = 0;
    int ndata = 0;
    double[][] simucoord;
    double[][] datacoord;
    double[] ydata;
    double[][] tableZY;

    // Output file
    String output_filename = "tbsim.out";
    int nbdecimal = 4;
    int header=0;
    double eps=1.0e-25;
    
    //this is used for the RADN (equal distribution
    private RandomGenerator RANDgenerator;
    
    //these two are used for the RANDN_matlab function (gaussian distribution!)
    private RandomGenerator RANDNgenerator;
    private NormalDistribution RANDNnormal;
    //SEARCH VARIABLES
    private int nxsup, nysup, nzsup;
    private double xmnsup, ymnsup, zmnsup, xsizsup, ysizsup, zsizsup;
    private int[] ixsbtosr, iysbtosr, izsbtosr, nisb;
    
    private double[][] SimuResults;//the first 3 columns are x,y,z.
    public double [][][][] SimuResults4DMtx;
    
    
    public int[] I_superblock;
   

    
    
/**
*
* CONDITIONAL SIMULATIONS OF GRADES IN A BENCH OF A COPPER DEPOSIT
*
*
* This is an undocumented case study to test the post-processing of the realizations:
* conditioning to Gaussian data, back-transformation and change of support. 
*
* The original data and normal scores transforms are available in the file nscore.out.
* The transformation table is contained in the file nscore.trn. Both files have been obtained thanks 
* to the GSLIB program nscore.exe. The normal scores variogram is a nested exponential + nugget model.
* The grid to simulate contains 40*60 blocks along the east and north directions, with a size of 10m*10m,
* and a single block along the elevation with height 12m (length of the composite data).
*
*--------------------------------------------------------------------------------------------------------     
*/
    public void setTestN2()
    {
        x0 = 5;
        y0 = 5;
        z0 = 60;
        nx = 40;
        ny = 60;//40*60=2400
        nz = 1;
        dx = 10;
        dy = 10;
        dz = 12;
//        nd = [5 5 1];
        nd[0]=5;
        nd[1]=5;
        nd[2]=1;

//% Data and transformation table
//load 'nscore.out';
//datacoord = nscore(:,1:3);
double[][] nscore=new double[1][1];
    try
    {
        Map<String, double[][]> matrices = readMatrix("nscore.out");
        nscore = matrices.get("nscore");
//        datacoord = matrices.get("datacoord");
    }catch (IOException e) {
            e.printStackTrace();
    }
    datacoord=new double[nscore.length][3];
    for(int i=0;i<nscore.length;i++)
    {
        datacoord[i][0]=nscore[i][coord_colx];
        datacoord[i][1]=nscore[i][coord_coly];
        datacoord[i][2]=nscore[i][coord_colz];
    }
//ydata = nscore(:,6);

ydata=getColumn1(nscore,5);
//limits = [-90 90];--->aready defined



//load 'nscore.trn';
//tableZY = nscore;
try
    {
        Map<String, double[][]> matrices = readMatrix("nscore.trn");
        tableZY = matrices.get("nscore");
        
    }catch (IOException e) {
            e.printStackTrace();
    }

zmin = 0;
zmax = 10;
//tail = [1 5];
tail[0]=1;
tail[1]=5;

//% Model parameters
//model = [2 100 100 150 0 0 0;2 100 100 1e5 0 0 0];
//{{it, a1, a2, a3, ang1, ang2, ang3},{it,a1, a2, a3, ang1, ang2, ang3}};
//model = {{2, 100, 100, 150, 0, 0, 0},{2, 100, 100, 1e5, 0, 0, 0}};
//cc = [0.45;0.45];
model[0][0]=2;
model[0][1]=100;
model[0][2]=100;
model[0][3]=150;
model[0][4]=0;
model[0][5]=0;
model[0][6]=0;
model[1][0]=2;
model[1][1]=100;
model[1][2]=100;
model[1][3]=1e5;
model[1][4]=0;
model[1][5]=0;
model[1][6]=0;


cc[0]=0.45;
cc[1]=0.45;
//b = [1;1];
b[0]=1.0;
b[1]=1.0;
nugget = 0.1;

//% Simulation parameters
nlines=new int[2];
nlines[0] = 1000;
nlines[1] = 1000;
nrealiz = 10;
seed = 9784498;
ntok = 500;

//% Neighborhood parameters
//radius = [100 100 150];
radius[0]=100;
radius[1]=100;
radius[2]=100;
//angles = [0 0 0];
angles[0]=0.0;
angles[1]=0.0;
angles[2]=0.0;
octant = 1;
ndata = 4;

//% Output file
output_filename = "tbsim_cu.out";
nbdecimal = 3;
header = 0;
    
    }
    public double[][] test()
    {
        //--------------------------------------------------------------------------------------------------------
        // NON-CONDITIONAL SIMULATIONS
        // TESTING THE REPRODUCTION OF THE VARIOGRAM
        //--------------------------------------------------------------------------------------------------------

        // Grid parameters
        // Run the turning bands algorithm (placeholder)
        return runTurningBandsSimulation();
    }
    public void test2()
    {
        //--------------------------------------------------------------------------------------------------------
        // CONDITIONAL SIMULATIONS
        // TESTING THE REPRODUCTION OF THE VARIOGRAM
        //--------------------------------------------------------------------------------------------------------

        // Grid parameters
        // Run the turning bands algorithm (placeholder)
    
        runTurningBandsSimulation();
    }
    private double[][] gridgenerator(double[] block)
    
    {
        
        int ng = Arrays.stream(nd).reduce(1, (a, b) -> a * b);
        double[][] t2 = new double[ng][3];
        for (int i = 0; i < 3; i++) {
            int nl = 1;
            for (int j = 0; j < i; j++) nl *= nd[j];
            int nr = 1;
            for (int j = i + 1; j < 3; j++) nr *= nd[j];
            int ni = nd[i];
            double[] t1 = new double[ni];
            for (int k = 0; k < ni; k++) {
                t1[k] = 0.5 * ((double)(2 * k + 1 - ni) / ni);
            }
            double[] kron1 = kron(ones(nl), t1);
            double[] kron2 = kron(kron1, ones(nr));
            for (int row = 0; row < ng; row++) {
                t2[row][i] = kron2[row];
            }
        }
        // Scale by block dimensions
        double[][] grid = new double[ng][3];
        for (int i = 0; i < ng; i++) {
            for (int j = 0; j < 3; j++) {
                grid[i][j] = t2[i][j] * block[j];
            }
        }
        // Print a few grid points
        for (int i = 0; i < Math.min(5, ng); i++) {
            System.out.println(Arrays.toString(grid[i]));
        }
        return grid;
    }

    // Helper to create an array of ones
    private double[] ones(int n) {
        double[] result = new double[n];
        Arrays.fill(result, 1.0);
        return result;
    }

    // Kronecker product of two vectors
    private double[] kron(double[] a, double[] b) {
        double[] result = new double[a.length * b.length];
        int index = 0;
        for (double v : a) {
            for (double w : b) {
                result[index++] = v * w;
            }
        }
        return result;
    }

    public double[][] runTurningBandsSimulation()
    {
        int startline=0;
        SimuResults=new double[nx*ny*nz][nrealiz+3];
        SimuResults4DMtx=new double[nx][ny][nz][nrealiz];
        double max_intervalnumber = 1e4; 
        double[] block = {dx, dy, dz};  // block dimensions
        int ng = nd[0]*nd[1]*nd[2];  // number of points discretizing the block
        int nst = model.length;         // number of nested structures
        double sigma_nugget = Math.sqrt(nugget);
        //cc = cc(:);
        //b = b(:);
        //nlines = nlines(:);
        if (ng == 1)
        {
            block[0] = 0;
            block[1] = 0;
            block[2] = 0;
        }
        double[][] grid=gridgenerator(block);
        if (ntok <10) {
            ntok = 5000;
        }

        if (nlines.length != nst) {
            int[] newNlines = new int[nst];
            Arrays.fill(newNlines, nlines[0]);
            nlines = newNlines;
        }

        
        for (int i = 0; i < nst; i++) {
            if (cc[i] < eps) {
                //invalid structure
                return null;
            }
        }
        
        int[] order = new int[nst];
        Arrays.fill(order, -1);

        double maxModelCol1 = Arrays.stream(model)
                                    .mapToDouble(row -> row[0])
                                    .max()
                                    .orElse(Double.NaN);

        int flag;
        if (maxModelCol1 < 11.5) {
            // Modello stazionario
            flag = 0;
            double variance = Arrays.stream(cc).sum() + nugget;

            if (Math.abs(variance - 1.0) > eps) {
                System.out.println();
                System.out.println("WARNING - The variogram sill is not equal to 1");
                System.out.println();
            }
        } else {
            // Modello non limitato (unbounded)
            flag = 1;
        }

        // Normalizza radius se non ha lunghezza 3
        if (radius.length != 3) {
            double[] newRadius = new double[3];
            Arrays.fill(newRadius, radius[0]);
            radius = newRadius;
        }

        // Controlla se tableZY non è vuota
        if (tableZY != null && tableZY.length > 0) {
            // Prendi solo le prime due colonne
            double[][] trimmedTable = new double[tableZY.length][2];
            for (int i = 0; i < tableZY.length; i++) {
                trimmedTable[i][0] = tableZY[i][0];
                trimmedTable[i][1] = tableZY[i][1] + 1e-10; // evita valori duplicati
            }
            tableZY = trimmedTable;
        }
        
        for (int i = 0; i < nst; i++) {
            double modelType = model[i][0];
            double param = b[i];

            if (modelType == 3)
            { // Gamma model
                if (param <= 0) {
                    throw new IllegalArgumentException("The parameter of the gamma model must be positive");
                }
            } else if (modelType == 4) { // Stable model
                if (param > 2)
                {
                    throw new IllegalArgumentException("The parameter of the stable model must be less than 2");
                } else if (param <= 0) {
                    throw new IllegalArgumentException("The parameter of the stable model must be positive");
                } else if (param == 2) {
                    model[i][0] = 6; // Gaussian model
                } else if (param == 1) {
                    model[i][0] = 2; // Exponential model
                } else if (param > 1) {
                    model[i][0] = 4.5; // Spectral method
                }
            } else if (modelType == 8) { // Bessel-J model
                if (param < 0.5) {
                    throw new IllegalArgumentException("The parameter of the Bessel-J model must be greater than 0.5");
                } else if (param == 0.5) {
                    model[i][0] = 7; // Cardinal sine model
                }
            } else if (modelType == 9) { // Bessel-K model
                if (param <= 0) {
                    throw new IllegalArgumentException("The parameter of the Bessel-K model must be positive");
                } else if (param == 0.5) {
                    model[i][0] = 2; // Exponential model
                } else if (param > 0.5) {
                    model[i][0] = 9.5; // Spectral method
                }
            } else if (modelType == 10) { // Generalized Cauchy model
                if (param <= 0) {
                    throw new IllegalArgumentException("The parameter of the generalized Cauchy model must be positive");
                }
            } else if (modelType == 12) { // Linear model
                order[i] = 0;
            } else if (modelType == 13) { // Power model
                if (param <= 0) {
                    throw new IllegalArgumentException("The exponent of the power model must be positive");
                }
                if (param / 2 == Math.floor(param / 2)) {
                    model[i][0] = 13.1;
                } else if (param > 1) {
                    model[i][0] = 13.5;
                }
                order[i] = (int) Math.ceil(param / 2) - 1;
            } else if (modelType == 14) { // Mixed power model
                if (param <= 0) {
                    throw new IllegalArgumentException("The exponent of the mixed power model must be positive");
                }
                if (param > 2) {
                    throw new IllegalArgumentException("The exponent of the mixed power model must be less than 2");
                }
                order[i] = 0;
            } else if (modelType == 15) { // Spline model
                if (param < 0) {
                    throw new IllegalArgumentException("The exponent of the spline model must be positive");
                }
                if (param / 2 != Math.floor(param / 2)) {
                    throw new IllegalArgumentException("The exponent of the spline model must be an even integer");
                }
                order[i] = (int) (param / 2);
            }
        }

        // Calcola il massimo ordine
        int maxOrder = Arrays.stream(order).max().orElse(-1);
        if (simucoord != null && simucoord.length > 0)
        {
            double[] minsimucoord = new double[3];
            double[] maxsimucoord = new double[3];
            if (simucoord.length > 1)
            {
                Arrays.fill(minsimucoord, Double.POSITIVE_INFINITY);
                Arrays.fill(maxsimucoord, Double.NEGATIVE_INFINITY);
                for (double[] coord : simucoord)
                {
                    for (int i = 0; i < 3; i++){
                        minsimucoord[i] = Math.min(minsimucoord[i], coord[i]);
                        maxsimucoord[i] = Math.max(maxsimucoord[i], coord[i]);
                    }
                }
            } else {
                minsimucoord = simucoord[0];
                maxsimucoord = simucoord[0];
            }
            x0 = minsimucoord[0];
            y0 = minsimucoord[1];
            z0 = minsimucoord[2];
            if (maxsimucoord[0] > minsimucoord[0] + eps) {
                nx = 100;
                dx = (maxsimucoord[0] - minsimucoord[0]) / (nx - 1);
            } else {
                nx = 1;
                dx = 1;
            }
            if (maxsimucoord[1] > minsimucoord[1] + eps) {
                ny = 100;
                dy = (maxsimucoord[1] - minsimucoord[1]) / (ny - 1);
            } else {
                ny = 1;
                dy = 1;
            }
            if (maxsimucoord[2] > minsimucoord[2] + eps) {
                nz = 100;
                dz = (maxsimucoord[2] - minsimucoord[2]) / (nz - 1);
            } else {
                nz = 1;
                dz = 1;
            }
            // Stampa dei parametri
            System.out.println("x0 = " + x0 + ", dx = " + dx + ", nx = " + nx);
            System.out.println("y0 = " + y0 + ", dy = " + dy + ", ny = " + ny);
            System.out.println("z0 = " + z0 + ", dz = " + dz + ", nz = " + nz);
        }
        int m0 = 0;
        if(datacoord!=null)m0=datacoord.length;
        if (m0 > 0) {
            List<double[]> filteredDatacoord = new ArrayList<>();
            List<Double> filteredYdata = new ArrayList<>();
            for (int i = 0; i < ydata.length; i++) {
                if (ydata[i] > limits[0] && ydata[i] < limits[1]) {
                    filteredDatacoord.add(datacoord[i]);
                    filteredYdata.add(ydata[i]);
                }
            }
             // Convert lists back to arrays if needed
            datacoord = filteredDatacoord.toArray(new double[0][]);
            ydata = filteredYdata.stream().mapToDouble(Double::doubleValue).toArray();
        }
        m0=0;
        double[][] searchRotationMatrix=new double[3][3];
        if(datacoord!=null)m0=datacoord.length;
        if (m0 > 0) {
            flag *= 2;
            // Rotation-reduction matrix         
            searchRotationMatrix = setrot(1);
            // Apply rotation to data coordinates
            double[][] tmp = multiplyMatrix(datacoord, searchRotationMatrix);
            // Define extremal points of the simulation grid
            double[][] x = {
                {x0, y0, z0},
                {x0, y0, z0 + (nz - 1) * dz},
                {x0, y0 + (ny - 1) * dy, z0},
                {x0, y0 + (ny - 1) * dy, z0 + (nz - 1) * dz},
                {x0 + (nx - 1) * dx, y0, z0},
                {x0 + (nx - 1) * dx, y0, z0 + (nz - 1) * dz},
                {x0 + (nx - 1) * dx, y0 + (ny - 1) * dy, z0},
                {x0 + (nx - 1) * dx, y0 + (ny - 1) * dy, z0 + (nz - 1) * dz}
            };

            // Rotate extremal points
            double[][] rotatedX = multiplyMatrix(x, searchRotationMatrix);
            // Find min and max for each dimension
            double minx = minColumn(rotatedX, 0);
            double maxx = maxColumn(rotatedX, 0);
            double miny = minColumn(rotatedX, 1);
            double maxy = maxColumn(rotatedX, 1);
            double minz = minColumn(rotatedX, 2);
            double maxz = maxColumn(rotatedX, 2);
            // Filter out data outside the bounds
            List<double[]> filteredDatacoord = new ArrayList<>();
            List<Double> filteredYdata = new ArrayList<>();
            for (int i = 0; i < tmp.length; i++) {
                double xVal = tmp[i][0];
                double yVal = tmp[i][1];
                double zVal = tmp[i][2];
                if (xVal >= minx - 1 && xVal <= maxx + 1 &&
                    yVal >= miny - 1 && yVal <= maxy + 1 &&
                    zVal >= minz - 1 && zVal <= maxz + 1) {
                    filteredDatacoord.add(datacoord[i]);
                    filteredYdata.add(ydata[i]);
                }
            }
            // Convert back to arrays if needed
            datacoord = filteredDatacoord.toArray(new double[0][]);
            ydata = filteredYdata.stream().mapToDouble(Double::doubleValue).toArray();
        }
   
        // Generate seed_vdc
        
        RANDNgenerator = new MersenneTwister(seed);
        RANDNnormal = new NormalDistribution(RANDNgenerator, 0.0, 1.0);
        //% Create seed numbers
        //%--------------------
        //
        //rand('state',seed);
        //randn('state',seed);
        //seed_vdc = ceil(1e7*rand(1,nst));
        //seed_line = ceil(1e7*rand(nst*nrealiz,max(nlines)));
        RANDgenerator = new MersenneTwister(seed);
        RANDNgenerator = new MersenneTwister(seed);
        RANDNnormal = new NormalDistribution(RANDNgenerator, 0.0, 1.0);
        //Random rand = new Random(seed);
        int[] seed_vdc = new int[nst];
        for (int i = 0; i < nst; i++) {
            seed_vdc[i] = (int) Math.ceil(1.0e7 * RANDgenerator.nextDouble());
        }
        // Generate seed_line
        int[][] seed_line = new int[nst * nrealiz][findMaxArray(nlines)];
        for (int i = 0; i < nst * nrealiz; i++) {
            for (int j = 0; j < findMaxArray(nlines); j++) {
                seed_line[i][j] = (int) Math.ceil(1e7 * RANDgenerator.nextDouble());
            }
        }
        double minx, miny, minz, maxx, maxy, maxz;
        m0=0;
        if(datacoord!=null)m0=datacoord.length;
        if (m0 > 0) {
            double[] xData = Arrays.stream(datacoord).mapToDouble(row -> row[0]).toArray();
            double[] yData = Arrays.stream(datacoord).mapToDouble(row -> row[1]).toArray();
            double[] zData = Arrays.stream(datacoord).mapToDouble(row -> row[2]).toArray();
            xData = append(xData, x0 - block[0] / 2);
            yData = append(yData, y0 - block[1] / 2);
            zData = append(zData, z0 - block[2] / 2);
            minx = Arrays.stream(xData).min().getAsDouble();
            miny = Arrays.stream(yData).min().getAsDouble();
            minz = Arrays.stream(zData).min().getAsDouble();
            xData = append(xData, x0 + (nx - 1) * dx + block[0] / 2);
            yData = append(yData, y0 + (ny - 1) * dy + block[1] / 2);
            zData = append(zData, z0 + (nz - 1) * dz + block[2] / 2);
            maxx = Arrays.stream(xData).max().getAsDouble();
            maxy = Arrays.stream(yData).max().getAsDouble();
            maxz = Arrays.stream(zData).max().getAsDouble();
        } else {
            double[] radius = {0, 0, 0};
            minx = x0 - block[0] / 2;
            miny = y0 - block[1] / 2;
            minz = z0 - block[2] / 2;
            maxx = x0 + (nx - 1) * dx + block[0] / 2;
            maxy = y0 + (ny - 1) * dy + block[1] / 2;
            maxz = z0 + (nz - 1) * dz + block[2] / 2;
        }
        double[][] extremeCoord = {
            {minx, miny, minz}, {minx, miny, maxz},
            {minx, maxy, minz}, {minx, maxy, maxz},
            {maxx, miny, minz}, {maxx, miny, maxz},
            {maxx, maxy, minz}, {maxx, maxy, maxz}
        };
        // Initialization
        double[][][] all_lines = new double[nrealiz * Arrays.stream(nlines).max().getAsInt()][3][nst];
        double[][] all_offset = new double[nrealiz * Arrays.stream(nlines).max().getAsInt()][nst];
        double[][][] all_r = new double[Arrays.stream(nlines).max().getAsInt()][nrealiz][nst];
        double[][][] all_phi = new double[Arrays.stream(nlines).max().getAsInt()][nrealiz][nst];
        double[][][] all_theta =new double[Arrays.stream(nlines).max().getAsInt()][nrealiz][nst];
        
        int[][] valid_lines = new int[nrealiz * Arrays.stream(nlines).max().getAsInt()][nst];
        double[] total_nugget = new double[nrealiz];
        Arrays.fill(total_nugget, nugget);
        double[][][] model_rotationmatrix = new double[3][3][nst];
        double[] sigma = new double[nst];
        for (int i = 0; i < nst; i++) {
            // Line generation (Van der Corput sequence)
            double[][] V = vdc(nlines[i], nrealiz, seed_vdc[i]);
            double[][] R = setrot( i);
            copyToSlice(R,model_rotationmatrix,i);
            //[i] = R;
            double[][] lines = multiplyMatrix(V, transpose(R));
            for (int j = 0; j < lines.length; j++) {
                all_lines[j][0][i] = lines[j][0];
                all_lines[j][1][i] = lines[j][1];
                all_lines[j][2][i] = lines[j][2];
            }
            // Spherical covariance model?
            if (model[i][0]== 1) {
                double[][] x = multiplyMatrix(extremeCoord, transpose(lines));
                sigma[i] = 2 * Math.sqrt(3 * cc[i] / nlines[i]);
                double [][] minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                double[][] minValCols_x_t=transpose(minValCols_x);//matrix 10000x1
                double[][] rand_tmp=rand_matlab(nrealiz*nlines[i],1);//matrix 10000x1
                //rand_tmp=multiply_scalar(rand_tmp,-1.0);
//all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
                double[][] all_offset_col=matrix_subtract(minValCols_x_t,rand_tmp);//matrix1 1000x1
                for(int ir=0;ir<all_offset_col.length;ir++)
                {
                    all_offset[ir][i]=all_offset_col[ir][0];
                }
                double[] interval_number = new double[x[0].length];
                for (int j = 0; j < x[0].length; j++) {
                    double minVal =minColumn(x,j);//Arrays.stream(x).mapToDouble(row -> row[j]).min().getAsDouble();
                    double maxVal =maxColumn(x,j);// Arrays.stream(x).mapToDouble(row -> row[j]).max().getAsDouble();
                    interval_number[j] = maxVal - minVal;
                }
                for (int j = 0; j < interval_number.length; j++) {
                    valid_lines[j][i] = (interval_number[j] < max_intervalnumber) ? 1 : 0;
                }
                int invalidCount = 0;
                for (int j = 0; j < valid_lines.length; j++) {
                    if (valid_lines[j][i] == 0.0) invalidCount++;
                }
                for (int r = 0; r < total_nugget.length; r++) {
                    total_nugget[r] += invalidCount * cc[i] / nlines[i];
                }
            // Exponential covariance model?
            // ------------------------------
            } else if (model[i][0] == 2) { 
                int size = nlines[i] * nrealiz;                
                // v = randn(6, size)
                double[][] v = randn_matlab(6, size); 
                // w = 3 * rand(1, size)
                double[] w = ScalarArray(3.0,rand_matlab(1, size)[0]); // assuming rand returns double[][]
                // v[4][j] = v[4][j] * (w[j] > 1)
                // v[5][j] = v[5][j] * (w[j] > 1)
                for (int j = 0; j < size; j++) {
                if (w[j] <= 1) {
                    v[4][j] = 0.0;
                    v[5][j] = 0.0;
                    }
                }
                // G = 0.5 * sum(v.^2)' * ones(1,3)
                double[] G = new double[size];
                for (int j = 0; j < size; j++) {
                    double sumSq = 0.0;
                    for (int k = 0; k < 6; k++) {
                        sumSq += v[k][j] * v[k][j];
                        }
                        G[j] = 0.5 * sumSq;
                }
                // lines = lines ./ G
                for (int j = 0; j < lines.length; j++) {
                    for (int k = 0; k < lines[0].length; k++) {
                        lines[j][k] /= G[j];
                    }
                }
//              x = extreme_coord*lines';
//              sigma(i) = 2*sqrt(3*cc(i)./nlines(i));
                double[][] x = multiplyMatrix(extremeCoord, transpose(lines));
                sigma[i] = 2 * Math.sqrt(3.0 * cc[i] / nlines[i]);
                //all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);
//                for (int row = 0; row < size; row++) {
//                    for (int col = 0; col < 3; col++) {
//                        all_lines[row][col][i] = lines[row][col];
//                    }
//                }
                double [][] minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                double[][] minValCols_x_t=transpose(minValCols_x);//matrix 10000x1
                double[][] rand_tmp=rand_matlab(nrealiz*nlines[i],1);//matrix 10000x1
                //all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
                double[][] all_offset_col=matrix_subtract(minValCols_x_t,rand_tmp);//matrix1 1000x1
                for(int ir=0;ir<all_offset_col.length;ir++)
                {
                    all_offset[ir][i]=all_offset_col[ir][0];
                }
        //    % Identify the lines for which the scale factor is too small
        //    % The simulation along these lines will be replaced by a nugget effect
        //    interval_number = max(x)'-min(x)';
        //    nottoosmall = (interval_number < max_intervalnumber);
        //    valid_lines(1:nrealiz*nlines(i),i) = nottoosmall;
        //    invalid_lines = reshape(1-nottoosmall,nlines(i),nrealiz);
        //    total_nugget = total_nugget + sum(invalid_lines)*cc(i)./nlines(i);
                double[] interval_number = new double[x[0].length];
                for (int j = 0; j < x[0].length; j++) {
                    double minVal =minColumn(x,j);//Arrays.stream(x).mapToDouble(row -> row[j]).min().getAsDouble();
                    double maxVal =maxColumn(x,j);// Arrays.stream(x).mapToDouble(row -> row[j]).max().getAsDouble();
                    interval_number[j] = maxVal - minVal;
                }
                for (int j = 0; j < interval_number.length; j++) {
                    valid_lines[j][i] = (interval_number[j] < max_intervalnumber) ? 1 : 0;
                }
                int invalidCount = 0;
                for (int j = 0; j < valid_lines.length; j++) {
                    if (valid_lines[j][i] == 0.0) invalidCount++;
                }
                for (int r = 0; r < total_nugget.length; r++) {
                    total_nugget[r] += invalidCount * cc[i] / nlines[i];
                }
                
            }else if (model[i][0] == 3) {
//                % Gamma covariance model?
//                %------------------------
                
                int size = nlines[i] * nrealiz;                
                // v = randn(6, size)
                double[][] v = randn_matlab(6, size); 
                // w = 3 * rand(1, size)
                double[] w = ScalarArray(3.0,rand_matlab(1, size)[0]); // assuming rand returns double[][]
                // v[4][j] = v[4][j] * (w[j] > 1)
                // v[5][j] = v[5][j] * (w[j] > 1)
                for (int j = 0; j < size; j++) {
                if (w[j] <= 1) {
                    v[4][j] = 0.0;
                    v[5][j] = 0.0;
                    }
                }
                //G = 0.5*(sum(v.^2)'./gamrnd(b(i),1,nlines(i)*nrealiz,1)) * ones(1,3); 
                double[][] gammarnd=gamrnd_matlab(b[i],1,nlines[i]*nrealiz,1);
                double[][] v2=elementWiseMultiply(v,v);
                double[][] sumv2=matrix_sum_col(v2);
                double[][] sumv2_t=transpose(sumv2);
                double[][] sumv2_t_div_gammarnd=elementWiseDivision(sumv2_t,gammarnd);
                double[][] G=multiply(sumv2_t_div_gammarnd,ones_matlab(1,3));
                G=multiply_scalar(G,0.5);
                lines=elementWiseDivision(lines,G);

//              x = extreme_coord*lines';
//              sigma(i) = 2*sqrt(3*cc(i)./nlines(i));
                double[][] x = multiplyMatrix(extremeCoord, transpose(lines));
                sigma[i] = 2 * Math.sqrt(3.0 * cc[i] / nlines[i]);
                //all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);
//                for (int row = 0; row < size; row++) {
//                    for (int col = 0; col < 3; col++) {
//                        all_lines[row][col][i] = lines[row][col];
//                    }
//                }
                double [][] minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                double[][] minValCols_x_t=transpose(minValCols_x);//matrix 10000x1
                double[][] rand_tmp=rand_matlab(nrealiz*nlines[i],1);//matrix 10000x1
                //all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
                double[][] all_offset_col=matrix_subtract(minValCols_x_t,rand_tmp);//matrix1 1000x1
                for(int ir=0;ir<all_offset_col.length;ir++)
                {
                    all_offset[ir][i]=all_offset_col[ir][0];
                }        //    % Identify the lines for which the scale factor is too small
        //    % The simulation along these lines will be replaced by a nugget effect
        //    interval_number = max(x)'-min(x)';
        //    nottoosmall = (interval_number < max_intervalnumber);
        //    valid_lines(1:nrealiz*nlines(i),i) = nottoosmall;
        //    invalid_lines = reshape(1-nottoosmall,nlines(i),nrealiz);
        //    total_nugget = total_nugget + sum(invalid_lines)*cc(i)./nlines(i);
                double[] interval_number = new double[x[0].length];
                for (int j = 0; j < x[0].length; j++) {
                    double minVal =minColumn(x,j);//Arrays.stream(x).mapToDouble(row -> row[j]).min().getAsDouble();
                    double maxVal =maxColumn(x,j);// Arrays.stream(x).mapToDouble(row -> row[j]).max().getAsDouble();
                    interval_number[j] = maxVal - minVal;
                }
                for (int j = 0; j < interval_number.length; j++) {
                    valid_lines[j][i] = (interval_number[j] < max_intervalnumber) ? 1 : 0;
                }
                int invalidCount = 0;
                for (int j = 0; j < valid_lines.length; j++) {
                    if (valid_lines[j][i] == 0.0) invalidCount++;
                }
                for (int r = 0; r < total_nugget.length; r++) {
                    total_nugget[r] += invalidCount * cc[i] / nlines[i];
                }
            }else if (model[i][0] == 4) {
//            % Stable covariance model with parameter <1?
//            %-------------------------------------------
                int size = nlines[i] * nrealiz;                
                // v = randn(6, size)
                double[][] v = randn_matlab(6, size); 
                // w = 3 * rand(1, size)
                double[] w = ScalarArray(3.0,rand_matlab(1, size)[0]); // assuming rand returns double[][]
                // v[4][j] = v[4][j] * (w[j] > 1)
                // v[5][j] = v[5][j] * (w[j] > 1)
                for (int j = 0; j < size; j++) {
                if (w[j] <= 1) {
                    v[4][j] = 0.0;
                    v[5][j] = 0.0;
                    }
                }
//    e = -log(rand(nlines(i)*nrealiz,1));
//    f = pi*rand(nlines(i)*nrealiz,1)-pi/2;            
                double[][] e=matrix_log(rand_matlab(size,1));
                double[][] zeros=new double[size][1];
                double[][] f1=multiply_scalar(rand_matlab(size,1),Math.PI);
                double[][] f=subtract(f1,zeros,-Math.PI/2.0);
                double[][] f_minus_piDiv2=subtract(f,zeros,-Math.PI/2.0);
                double[][] b_x_f_minus_piDiv2=multiply_scalar(f_minus_piDiv2,b[i]);
                double[][] sin1=matrix_sin(b_x_f_minus_piDiv2);
                double[][] cosf=matrix_cos(f);
                double[][] cosf_elev_1_div_b=matrix_pow(cosf,1.0/b[i]);
                double[][] cos2=matrix_cos(subtract(f,b_x_f_minus_piDiv2,0.0));
                double[][] cos2_div_e=elementWiseDivision(cos2,e);
                double c=(1-b[i])/b[i];
                double[][] cos2_div_e_elevated_c=matrix_pow(cos2_div_e,c);
                double[][] M1=elementWiseDivision(sin1,cosf_elev_1_div_b);
                double[][] M2=elementWiseMultiply(M1,cos2_div_e_elevated_c); 
                double[][] stable=matrix_abs(M2);
        //    stable = abs( sin(b(i)*(f-pi/2))./(cos(f).^(1./b(i))).*(cos(f-b(i)*(f-pi/2))./e).^((1-b(i))./b(i)) );
        //                 b_x_f_minus_piDiv2               
        //    G = 0.5*(sum(v.^2)'./stable) * ones(1,3); 
                double[][] v2=elementWiseMultiply(v,v);
                double[][] sumv2=matrix_sum_col(v2);
                double[][] sumv2_t=transpose(sumv2);
                double[][] P1=elementWiseDivision(sumv2_t,stable);
                double[][] G=multiply(P1,ones_matlab(1,3));
                G=multiply_scalar(G,0.5);
                lines=elementWiseDivision(lines,G);
                //    lines = lines./G;
        //      x = extreme_coord*lines';
        //      sigma(i) = 2*sqrt(3*cc(i)./nlines(i));
                double[][] x = multiplyMatrix(extremeCoord, transpose(lines));
                sigma[i] = 2 * Math.sqrt(3.0 * cc[i] / nlines[i]);
                //all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);
//                for (int row = 0; row < size; row++) {
//                    for (int col = 0; col < 3; col++) {
//                        all_lines[row][col][i] = lines[row][col];
//                    }
//                }
                double [][] minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                double[][] minValCols_x_t=transpose(minValCols_x);//matrix 10000x1
                double[][] rand_tmp=rand_matlab(nrealiz*nlines[i],1);//matrix 10000x1
                //all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
                double[][] all_offset_col=matrix_subtract(minValCols_x_t,rand_tmp);//matrix1 1000x1
                for(int ir=0;ir<all_offset_col.length;ir++)
                {
                    all_offset[ir][i]=all_offset_col[ir][0];
                }        //    % Identify the lines for which the scale factor is too small
        //    % The simulation along these lines will be replaced by a nugget effect
        //    interval_number = max(x)'-min(x)';
        //    nottoosmall = (interval_number < max_intervalnumber);
        //    valid_lines(1:nrealiz*nlines(i),i) = nottoosmall;
        //    invalid_lines = reshape(1-nottoosmall,nlines(i),nrealiz);
        //    total_nugget = total_nugget + sum(invalid_lines)*cc(i)./nlines(i);
                double[] interval_number = new double[x[0].length];
                for (int j = 0; j < x[0].length; j++) {
                    double minVal =minColumn(x,j);//Arrays.stream(x).mapToDouble(row -> row[j]).min().getAsDouble();
                    double maxVal =maxColumn(x,j);// Arrays.stream(x).mapToDouble(row -> row[j]).max().getAsDouble();
                    interval_number[j] = maxVal - minVal;
                }
                for (int j = 0; j < interval_number.length; j++) {
                    valid_lines[j][i] = (interval_number[j] < max_intervalnumber) ? 1 : 0;
                }
                int invalidCount = 0;
                for (int j = 0; j < valid_lines.length; j++) {
                    if (valid_lines[j][i] == 0.0) invalidCount++;
                }
                for (int r = 0; r < total_nugget.length; r++) {
                    total_nugget[r] += invalidCount * cc[i] / nlines[i];
                }

            }else if (model[i][0] == 4.5)
            {
//                 % Stable model with parameter >1?
//                 %--------------------------------
//    elseif (model(i,1) == 4.5)
//    sigma(i) = sqrt(2*cc(i)./nlines(i));
                sigma[i] = 2 * Math.sqrt(210.0 * cc[i] / nlines[i]);
                int size = nlines[i] * nrealiz;                
//    t = randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2;
                double[][] t1=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t2=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t3=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t=matrix_add(t1,matrix_add(t2,t3));
                double[][] sqrt_t=matrix_sqrt(multiply_scalar(t,6.0));
                copyToSlice(sqrt_t,all_r,i);
                
//    all_r(1:nlines(i),1:nrealiz,i) = sqrt(6*t);
//    e = -log(rand(nlines(i)*nrealiz,1));
//    f = pi*rand(nlines(i)*nrealiz,1)-pi/2;
                double[][] zeros=new double[size][1];
                double[][] e=subtract(zeros,matrix_log(rand_matlab(size,1)),0);
                
                double[][] f1=multiply_scalar(rand_matlab(size,1),Math.PI);
                double[][] f=subtract(f1,zeros,-Math.PI/2.0);
                double[][] f_minus_piDiv2=subtract(f,zeros,-Math.PI/2.0);
                double[][] b_x_f_minus_piDiv2=multiply_scalar(f_minus_piDiv2,b[i]/2.0);//Here is different from the previous case!!!
                double[][] sin1=matrix_sin(b_x_f_minus_piDiv2);
                double[][] cosf=matrix_cos(f);
                double[][] cosf_elev_2_div_b=matrix_pow(cosf,2.0/b[i]);//Here is different from the previous case!!!
                double[][] cos2=matrix_cos(subtract(f,b_x_f_minus_piDiv2,0.0));
                double[][] cos2_div_e=elementWiseDivision(cos2,e);
                double c=(1-b[i])/b[i]*2.0;//Here is different from the previous case!!!
                double[][] cos2_div_e_elevated_c=matrix_pow(cos2_div_e,c);
                double[][] M1=elementWiseDivision(sin1,cosf_elev_2_div_b);
                double[][] M2=elementWiseMultiply(M1,cos2_div_e_elevated_c); 
                double[][] G=matrix_abs(M2);
                G=multiply(G,ones_matlab(1,3));
                G=matrix_sqrt(multiply_scalar(G,1.0/3.0));
                lines=elementWiseMultiply(lines,G);
                copyToSlice(lines,all_lines,i);
//                for(int i_row=0;i_row<size;i_row++)
//                {
//                    for(int j_col=0;j_col<lines[0].length;j_col++)
//                    {
//                        all_lines[i_row][j_col][i]=lines[i_row][j_col];
//                    }
//                }
                double[][] twopirand=multiply_scalar(rand_matlab(nlines[i],nrealiz),2.0*Math.PI);
                copyToSlice(twopirand,all_phi,i);
//    G = abs( sin(b(i)/2*(f-pi/2))./(cos(f).^(2./b(i))).*(cos(f-b(i)/2*(f-pi/2))./e).^((1-b(i)/2)./b(i)*2) )*ones(1,3);
//    lines = lines.*sqrt(G/3);
//    all_lines(1:nrealiz*nlines(i),:,i) = lines;
//    all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                
                
            }else if (model[i][0] == 5)
            {
//                % Cubic covariance model?
//                %------------------------
////                elseif (model(i,1) == 5)
//    x = extreme_coord*lines';
//    sigma(i) = 2*sqrt(210*cc(i)./nlines(i));
//    all_lines(1:nrealiz*nlines(i),:,i) = lines;
//    all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
//
//    % Identify the lines for which the scale factor is too small
//    % The simulation along these lines will be replaced by a nugget effect
//    interval_number = max(x)'-min(x)';
//    nottoosmall = (interval_number < max_intervalnumber);
//    valid_lines(1:nrealiz*nlines(i),i) = nottoosmall;
//    invalid_lines = reshape(1-nottoosmall,nlines(i),nrealiz);
//    total_nugget = total_nugget + sum(invalid_lines)*cc(i)./nlines(i);
                double[][] x = multiplyMatrix(extremeCoord, transpose(lines));                
                sigma[i] = 2 * Math.sqrt(210.0 * cc[i] / nlines[i]);
                double [][] minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                double[][] minValCols_x_t=transpose(minValCols_x);//matrix 10000x1
                double[][] rand_tmp=rand_matlab(nrealiz*nlines[i],1);//matrix 10000x1
                //rand_tmp=multiply_scalar(rand_tmp,-1.0);
//all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
                double[][] all_offset_col=matrix_subtract(minValCols_x_t,rand_tmp);//matrix1 1000x1
                for(int ir=0;ir<all_offset_col.length;ir++)
                {
                    all_offset[ir][i]=all_offset_col[ir][0];
                }
                double[] interval_number = new double[x[0].length];
                for (int j = 0; j < x[0].length; j++) {
                    double minVal =minColumn(x,j);//Arrays.stream(x).mapToDouble(row -> row[j]).min().getAsDouble();
                    double maxVal =maxColumn(x,j);// Arrays.stream(x).mapToDouble(row -> row[j]).max().getAsDouble();
                    interval_number[j] = maxVal - minVal;
                }
                for (int j = 0; j < interval_number.length; j++) {
                    valid_lines[j][i] = (interval_number[j] < max_intervalnumber) ? 1 : 0;
                }
                int invalidCount = 0;
                for (int j = 0; j < valid_lines.length; j++) {
                    if (valid_lines[j][i] == 0.0) invalidCount++;
                }
                for (int r = 0; r < total_nugget.length; r++) {
                    total_nugget[r] += invalidCount * cc[i] / nlines[i];
                }
                
                
            }else if (model[i][0] == 6)
            {
//              % Gaussian covariance model?
//              %---------------------------
//              elseif (model(i,1) == 6)
//              sigma(i) = sqrt(2*cc(i)./nlines(i));
                sigma[i] = Math.sqrt(2.0 * cc[i] / nlines[i]);
//              t = randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2;
                double[][] t1=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t2=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t3=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t=matrix_add(t1,matrix_add(t2,t3));
              //all_r(1:nlines(i),1:nrealiz,i) = sqrt(2*t);
                double[][] sqrt_t_2=matrix_sqrt(multiply_scalar(t,2.0));
                copyToSlice(sqrt_t_2,all_r,i);
//              
//              all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                double[][] twopirand=multiply_scalar(rand_matlab(nlines[i],nrealiz),2.0*Math.PI);
                copyToSlice(twopirand,all_phi,i);
            }else if (model[i][0] == 7)
            {
//          % Cardinal sine covariance model?
//          %--------------------------------
//              elseif (model(i,1) == 7)
//              sigma(i) = sqrt(2*cc(i)./nlines(i));
                sigma[i] = Math.sqrt(2.0 * cc[i] / nlines[i]);
//              t = 2*rand(nlines(i),nrealiz)-1;
                double[][] zeros=zeros_matlab(nlines[i],nrealiz);
                double[][] t0=multiply_scalar(rand_matlab(nlines[i],nrealiz),2.0);
                double[][] t=subtract(t0,zeros,-1.0);
                double[][] signt=matrix_sign(t);
 //             all_r(1:nlines(i),1:nrealiz,i) = sign(t);
                copyToSlice(signt,all_r,i);
//              all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                double[][] twopirand=multiply_scalar(rand_matlab(nlines[i],nrealiz),2.0*Math.PI);
                copyToSlice(twopirand,all_phi,i);
            
            
            }else if (model[i][0] == 8)
            {
//                % Bessel-J covariance model?
//                %---------------------------
//                elseif (model(i,1) == 8)
//                sigma(i) = sqrt(2*cc(i)./nlines(i));
                  sigma[i] = Math.sqrt(2.0 * cc[i] / nlines[i]);
//                t = betarnd(1.5,b(i)-0.5,nlines(i),nrealiz);
                  double[][] t=matrix_sqrt(betarnd_matlab(1.5,b[i]-0.5,nlines[i],nrealiz));
//                all_r(1:nlines(i),1:nrealiz,i) = sqrt(t);
                  copyToSlice(t,all_r,i);
//                all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                  double[][] twopirand=multiply_scalar(rand_matlab(nlines[i],nrealiz),2.0*Math.PI);
                  copyToSlice(twopirand,all_phi,i);

            }else if (model[i][0] == 9)
            {
//                % Bessel-K covariance model (b<0.5)?
//                %-----------------------------------
//                elseif (model(i,1) == 9)
//                
//                w = 3*rand(1,nlines(i)*nrealiz);
//                v(5,:) = v(5,:).*(w>1);
//                v(6,:) = v(6,:).*(w>1);
//                G = 0.5*(sum(v.^2)'.*sqrt(betarnd(b(i),0.5-b(i),nlines(i)*nrealiz,1))) * ones(1,3);  
//                lines = lines./G;
//                x = extreme_coord*lines';
//                sigma(i) = 2*sqrt(3*cc(i)./nlines(i));
//                all_lines(1:nrealiz*nlines(i),:,i) = lines;
//                all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
//
//                % Identify the lines for which the scale factor is too small
//                % The simulation along these lines will be replaced by a nugget effect
//                interval_number = max(x)'-min(x)';
//                nottoosmall = (interval_number < max_intervalnumber);
//                valid_lines(1:nrealiz*nlines(i),i) = nottoosmall;
//                invalid_lines = reshape(1-nottoosmall,nlines(i),nrealiz);
//                total_nugget = total_nugget + sum(invalid_lines)*cc(i)./nlines(i);
                int size = nlines[i] * nrealiz;                
                // v = randn(6, size)
                double[][] v = randn_matlab(6, size); 
                // w = 3 * rand(1, size)
                double[] w = ScalarArray(3.0,rand_matlab(1, size)[0]); // assuming rand returns double[][]
                // v[4][j] = v[4][j] * (w[j] > 1)
                // v[5][j] = v[5][j] * (w[j] > 1)
                for (int j = 0; j < size; j++) {
                if (w[j] <= 1) {
                    v[4][j] = 0.0;
                    v[5][j] = 0.0;
                    }
                }
                
//                G = 0.5*(sum(v.^2)'.*sqrt(betarnd(b(i),0.5-b(i),nlines(i)*nrealiz,1))) * ones(1,3);  
                double[][] betarnd=betarnd_matlab(b[i],0.5-b[i],nlines[i]*nrealiz,1);
                double[][] sqrtbeta=matrix_sqrt(betarnd);
                double[][] v2=elementWiseMultiply(v,v);
                double[][] sumv2=matrix_sum_col(v2);
                double[][] sumv2_t=transpose(sumv2);
                double[][] sumv2_t_div_gammarnd=elementWiseMultiply(sumv2_t,sqrtbeta);
                double[][] G=multiply(sumv2_t_div_gammarnd,ones_matlab(1,3));
                G=multiply_scalar(G,0.5);
                lines=elementWiseDivision(lines,G);
//              x = extreme_coord*lines';
//              sigma(i) = 2*sqrt(3*cc(i)./nlines(i));
                double[][] x = multiplyMatrix(extremeCoord, transpose(lines));
                sigma[i] = 2 * Math.sqrt(3.0 * cc[i] / nlines[i]);
                //all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);
//                for (int row = 0; row < size; row++) {
//                    for (int col = 0; col < 3; col++) {
//                        all_lines[row][col][i] = lines[row][col];
//                    }
//                }
                double [][] minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                double[][] minValCols_x_t=transpose(minValCols_x);//matrix 10000x1
                double[][] rand_tmp=rand_matlab(nrealiz*nlines[i],1);//matrix 10000x1
                //all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
                double[][] all_offset_col=matrix_subtract(minValCols_x_t,rand_tmp);//matrix1 1000x1
                for(int ir=0;ir<all_offset_col.length;ir++)
                {
                    all_offset[ir][i]=all_offset_col[ir][0];
                }        
        //    % Identify the lines for which the scale factor is too small
        //    % The simulation along these lines will be replaced by a nugget effect
        //    interval_number = max(x)'-min(x)';
        //    nottoosmall = (interval_number < max_intervalnumber);
        //    valid_lines(1:nrealiz*nlines(i),i) = nottoosmall;
        //    invalid_lines = reshape(1-nottoosmall,nlines(i),nrealiz);
        //    total_nugget = total_nugget + sum(invalid_lines)*cc(i)./nlines(i);
                double[] interval_number = new double[x[0].length];
                for (int j = 0; j < x[0].length; j++) {
                    double minVal =minColumn(x,j);//Arrays.stream(x).mapToDouble(row -> row[j]).min().getAsDouble();
                    double maxVal =maxColumn(x,j);// Arrays.stream(x).mapToDouble(row -> row[j]).max().getAsDouble();
                    interval_number[j] = maxVal - minVal;
                }
                for (int j = 0; j < interval_number.length; j++) {
                    valid_lines[j][i] = (interval_number[j] < max_intervalnumber) ? 1 : 0;
                }
                int invalidCount = 0;
                for (int j = 0; j < valid_lines.length; j++) {
                    if (valid_lines[j][i] == 0.0) invalidCount++;
                }
                for (int r = 0; r < total_nugget.length; r++) {
                    total_nugget[r] += invalidCount * cc[i] / nlines[i];
                }
            }else if (model[i][0] == 9.5)
            {
//              elseif (model(i,1) == 9.5)
//              sigma(i) = sqrt(2*cc(i)./nlines(i));
                sigma[i] = Math.sqrt(2.0 * cc[i] / nlines[i]);
//              t = randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2;
                double[][] t1=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t2=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t3=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t=matrix_add(t1,matrix_add(t2,t3));
//              all_r(1:nlines(i),1:nrealiz,i) = sqrt(6*t);
                double[][] sqrt_t=matrix_sqrt(multiply_scalar(t,6.0));
                copyToSlice(sqrt_t,all_r,i);
//              G = gamrnd(b(i),1,nlines(i)*nrealiz,1)*ones(1,3);
                double[][] gammarnd=gamrnd_matlab(b[i],1,nlines[i]*nrealiz,1);
                double[][] G=multiply(gammarnd,ones_matlab(1,3));
//              lines = lines./sqrt(G*12);
                lines=elementWiseDivision(lines,matrix_sqrt(multiply_scalar(G,12.0)));

//              all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);  
//              all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
//              all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                double[][] twopirand=multiply_scalar(rand_matlab(nlines[i],nrealiz),2.0*Math.PI);
                copyToSlice(twopirand,all_phi,i); 
            }else if (model[i][0] == 10)
            {
//                 % Generalized Cauchy model? 
//  %--------------------------
//  elseif (model(i,1) == 10)
//    sigma(i) = sqrt(2*cc(i)./nlines(i));
                sigma[i] = Math.sqrt(2.0 * cc[i] / nlines[i]);
//    t = randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2;
                double[][] t1=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t2=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t3=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t=matrix_add(t1,matrix_add(t2,t3));
//    all_r(1:nlines(i),1:nrealiz,i) = sqrt(6*t);
                double[][] sqrt_t=matrix_sqrt(multiply_scalar(t,6.0));
                copyToSlice(sqrt_t,all_r,i);
//    G = gamrnd(b(i),1,nlines(i)*nrealiz,1)*ones(1,3);
                double[][] gammarnd=gamrnd_matlab(b[i],1,nlines[i]*nrealiz,1);
                double[][] G=multiply(gammarnd,ones_matlab(1,3));
//    lines = lines.*sqrt(G/3);
                lines=elementWiseDivision(lines,matrix_sqrt(multiply_scalar(G,3.0)));
                copyToSlice(lines,all_lines,i);  
//    all_lines(1:nrealiz*nlines(i),:,i) = lines;
//    all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                double[][] twopirand=multiply_scalar(rand_matlab(nlines[i],nrealiz),2.0*Math.PI);
                copyToSlice(twopirand,all_phi,i); 

            }else if (model[i][0] == 11)
            {
            
//            % Exponential sine model?
//            %------------------------
//  elseif (model(i,1) == 11)
//    sigma(i) = sqrt(2*cc(i)./nlines(i));
                sigma[i] = Math.sqrt(2.0 * cc[i] / nlines[i]);
//    t2 = zeros(nlines(i),nrealiz);
                double[][] t2=zeros_matlab(nlines[i],nrealiz);
                for(int k=0;k<nrealiz;k++){
                  for(int j=0;j<nlines[i];j++){
                        int iflag = -1;
                        while (iflag < 0)
                        {
                            t2[j][k] = gamrnd_matlab(0.5,1);
                            double u=rand_matlab();
                            double c=1.0;
                            double puis=1.0;
                            int n=0;
                            iflag=0;
                            while (iflag ==0)
                            {
                                n++;
                                puis = puis * Math.PI*Math.PI/4.0/(2.0*(double)n*(2*(double)n-1.0));
                                if (n/2.0 == Math.round(n/2.0)){
                                    c = c+puis*Math.exp(-4*t2[j][k]*n*(n+1));
                                    if (u > c)iflag = -1; 
                                    c = c-puis*Math.exp(-4*t2[j][k]*n*(n+1));
                                   if (u < c) iflag = 1; 
                                }
                            }
                        }  
                    }
                }
//    for k = 1:nrealiz
//      for j = 1:nlines(i)
//        iflag = -1;
//        while (iflag < 0)  
//          t2(j,k) = gamrnd(0.5,1);
//          u = rand;
//          c = 1;
//          puis = 1;
//          n = 0;
//          iflag = 0;
//          while (iflag == 0)
//            n = n+1;
//            puis = puis * pi*pi/4 / (2*n*(2*n-1));
//            if (n/2 == round(n/2))
//              c = c+puis*exp(-4*t2(j,k)*n*(n+1));
//              if (u > c), iflag = -1; end
//            else
//              c = c-puis*exp(-4*t2(j,k)*n*(n+1));
//              if (u < c), iflag = 1; end
//            end
//          end
//        end
//      end
//    end
//    t1 = randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2 + randn(nlines(i),nrealiz).^2;
                double[][] ta=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] tb=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] tc=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t1=matrix_add(ta,matrix_add(tb,tc));
                t1=multiply_scalar(t1,1.0/2.0);
                double[][] sqrt_t1_t2=matrix_sqrt(elementWiseMultiply(t1,t2));
                
//    all_r(1:nlines(i),1:nrealiz,i) = sqrt(t1/2./t2);
                copyToSlice(sqrt_t1_t2,all_r,i);
//    all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                double[][] twopirand=multiply_scalar(rand_matlab(nlines[i],nrealiz),2.0*Math.PI);
                copyToSlice(twopirand,all_phi,i); 
            
            
            } else if (model[i][0] == 12)
            { 
            
//            % Linear model?
//            %--------------
//  elseif (model(i,1) == 12)
//    x = extreme_coord*lines';
//    sigma(i) = 2*sqrt(cc(i)./nlines(i));
                double[][] x = multiplyMatrix(extremeCoord, transpose(lines));
                sigma[i] = 2 * Math.sqrt(3 * cc[i] / nlines[i]);
                double [][] minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                double [][] maxValCols_x=findMaxMatrixCols(x);//matrix 1x10000
                double[][] delta=matrix_subtract(maxValCols_x,minValCols_x);
                double factor=maxMatrix(delta)/max_intervalnumber;
                if(factor>1)
                {
                    lines=multiply_scalar(lines,1.0/factor);
                }
//    
//    % Modify the slope and scale factor if the latter is too small
//    delta = max(x) - min(x);
//    factor = max(delta)/max_intervalnumber;
//    if (factor > 1)
//      lines = lines./factor;
//      sigma(i) = sigma(i)*sqrt(factor);
//      x = extreme_coord*lines';
//    end
//    
//    all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);
          //    all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
               
                double[][] minValCols_x_t=transpose(minValCols_x);//matrix 10000x1
                double[][] rand_tmp=rand_matlab(nrealiz*nlines[i],1);//matrix 10000x1
                //all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
                double[][] all_offset_col=matrix_subtract(minValCols_x_t,rand_tmp);//matrix1 1000x1
                for(int ir=0;ir<all_offset_col.length;ir++)
                {
                    all_offset[ir][i]=all_offset_col[ir][0];
                }           
            
            }else if (model[i][0] == 13)
            { 
////                % Power model with exponent <=1?
////                %-------------------------------
////                elseif (model(i,1) == 13)
////
////                % Set the scale factor equal to the diameter of the domain to simulate
////                x = extreme_coord*lines';
////                delta = max(x)-min(x);
////                factor = max(delta);
                double[][] x = multiplyMatrix(extremeCoord, transpose(lines));
                sigma[i] = 2 * Math.sqrt(3 * cc[i] / nlines[i]);
                double [][] minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                double [][] maxValCols_x=findMaxMatrixCols(x);//matrix 1x10000
                double[][] delta=matrix_subtract(maxValCols_x,minValCols_x);
                double factor=maxMatrix(delta);
////            model(i,2:4) = factor*model(i,2:4);
                for(int j=1;j<4;j++)model[i][j]=factor*model[i][j];
////            cc(i) = (factor.^b(i))*cc(i);
                cc[i] = (Math.pow(factor,b[i])*cc[i]);  
////            R = setrot(model,i);
                R=setrot(model,i);
////            model_rotationmatrix(:,:,i) = R;
                copyToSlice(R,model_rotationmatrix,i);
////            lines = V*R';
                lines=multiply(V,transpose(R));
                
////
////                % The power covariance is simulated as a mixture of triangular models
////                sigma(i) = sqrt(2*gamma(b(i)/2+1.5)/gamma(b(i)/2+0.5)*cc(i)./nlines(i));
                    sigma[i] = Math.sqrt(2.0*gamma(b[i]/2.0+1.5)/gamma(b[i]/2.0+0.5)*cc[i]/nlines[i]);
////                u = rand(nlines(i)*nrealiz,1);
                    double[][] u=rand_matlab(nlines[i]*nrealiz,1);
////                G = max(0.001,min(1,(u/(1-b(i))).^(1/b(i)))) * ones(1,3);
                    double[][] min_term=matrix_min(1.0,matrix_pow(multiply_scalar(u,1.0-b[i]),1.0/b[i]));
                    double[][] max_term=matrix_max(0.001,min_term);
                    
                    double[][] G=multiply(max_term,ones_matlab(1,3));
 ////                lines = lines./G;
                    lines=elementWiseDivision(lines,G);    
                    ////                x = extreme_coord*lines';
                    x = multiplyMatrix(extremeCoord, transpose(lines));
////
////                % Modify the slope and scale factor if the latter is too small
////                delta = max(x) - min(x);
////                factor = max(delta)/max_intervalnumber;
                    minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                    maxValCols_x=findMaxMatrixCols(x);//matrix 1x10000
                    delta=matrix_subtract(maxValCols_x,minValCols_x);
                    factor=maxMatrix(delta)/max_intervalnumber;
////                if (factor > 1)
                    if(factor>1)
                    {
////                    model(i,2:4) = factor*model(i,2:4);
                        for(int j=1;j<4;j++)model[i][j]=factor*model[i][j];
////                    cc(i) = (factor.^b(i))*cc(i);
                        cc[i]=Math.pow(factor,b[i])*cc[i]; 
////                    R = setrot(model,i);
                        R = setrot(model,i);
////                    model_rotationmatrix(:,:,i) = R;                       
                        copyToSlice(R,model_rotationmatrix,i);
////                    lines = V*R'; 
                        lines=multiply(V,transpose(R));
////                    lines = lines./G;
                        lines=elementWiseDivision(lines,G);
////                    sigma(i) = sqrt(2*gamma(b(i)/2+1.5)/gamma(b(i)/2+0.5)*cc(i)./nlines(i));
                        sigma[i] = Math.sqrt(2.0*gamma(b[i]/2.0+1.5)/gamma(b[i]/2.0+0.5)*cc[i]/nlines[i]);
////                    x = extreme_coord*lines';
                        x = multiplyMatrix(extremeCoord, transpose(lines));

////                end
                    }
////                    all_lines(1:nrealiz*nlines(i),:,i) = lines;
                    copyToSlice(lines,all_lines,i);
////                all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
                    double[][] rand_tmp=rand_matlab(nrealiz*nlines[i],1);//matrix 10000x1
                    //all_offset(1:nrealiz*nlines(i),i) = min(x)' - rand(nrealiz*nlines(i),1);
                    minValCols_x=findMinMatrixCols(x);//matrix 1x10000
                    double[][] minValCols_x_t=transpose(minValCols_x);//matrix 10000x1
                    double[][] all_offset_col=matrix_subtract(minValCols_x_t,rand_tmp);//matrix1 1000x1
                    for(int ir=0;ir<all_offset_col.length;ir++)
                    {
                        all_offset[ir][i]=all_offset_col[ir][0];
                    }
            }else if (model[i][0] == 13.1)
            {
////            % Pure drift model?
////            %------------------
////            elseif (model(i,1) == 13.1)
////            igma(i) = sqrt(cc(i)./nlines(i));
                sigma[i] = Math.sqrt(b[i]*cc[i]/nlines[i]);
////            all_r(1:nlines(i),1:nrealiz,i) = ...
////            exp(0.5*gammaln(2*order(i)+4)-gammaln(order(i)+2))*randn(nlines(i),nrealiz); 
                double c1=Math.exp(0.5*gammaln(2*order[i]+4)-gammaln(order[i]+2));
                double[][] mat_2=randn_matlab(nlines[i],nrealiz);
                double[][]mat_3=multiply_scalar(mat_2,c1);
                copyToSlice(mat_3,all_r,i);
////            all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);
////            all_phi(1,1,i) = order(i)+1;
                all_phi[0][0][i]=order[i]+1;    
            
            }else if (model[i][0] == 13.5)
            {
////            % Power model with exponent >1?
////            %------------------------------
////            elseif (model(i,1) == 13.5)
////            sigma(i) = sqrt(cc(i)./nlines(i)*gamma(b(i)+2)/gamma(b(i)+2-2*order(i)));
                sigma[i] = Math.sqrt(cc[i]/nlines[i]*gamma(b[i]+2.0)/gamma(b[i]+2.0-2.0*order[i]));
////            t = (randn(nlines(i),nrealiz)./randn(nlines(i),nrealiz)).^2;
                double[][] t1=randn_matlab(nlines[i],nrealiz);
                double[][] t2=randn_matlab(nlines[i],nrealiz);
                double[][] t=matrix_pow(elementWiseDivision(t1,t2),2);
////            all_r(1:nlines(i),1:nrealiz,i) = 2*pi*t;
                copyToSlice(multiply_scalar(t,2.0*Math.PI),all_r,i);
////            all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);
////            all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                double[][] rand_m1=rand_matlab(nlines[i],nrealiz);
                copyToSlice(multiply_scalar(rand_m1,2.0*Math.PI),all_phi,i);
////            all_theta(1:nlines(i),1:nrealiz,i) = sqrt( -pi.^(0.5-b(i)).*gamma(b(i)/2+1.5-order(i))./ ...
////            2.^(2*order(i)-3)./gamma(order(i)-b(i)/2).*(1+t)./t.^(b(i)+0.5) );
                double c1=-(Math.pow(Math.PI,0.5-b[i]));
                double c2=gamma(b[i]/2+1.5-order[i]);//gamma(b(i)/2+1.5-order(i))
                double c3=Math.pow(2.0, 2.0*order[i]-3.0);
                double c4=gamma(order[i]-b[i]/2.0);
                double[][] mat_5=matrix_add(t,1.0);//(1+t)
                double[][] mat_6=matrix_pow(t,b[i]+0.5);//t^(b(i)+0.5)
                double c_tot=c1*c2/c3/c4;
                double[][]mat_final=multiply_scalar(mat_5,c_tot);
                mat_final=elementWiseDivision(mat_final,mat_6);
                mat_final=matrix_sqrt(mat_final);
                copyToSlice(mat_final,all_theta,i);
                  
            }else if (model[i][0] == 14)
            {

//              % Mixed power model?
//              %-------------------
//              elseif (model(i,1) == 14)
//              sigma(i) = sqrt(b(i)*cc(i)./nlines(i));
                sigma[i] = Math.sqrt(b[i]*cc[i]/nlines[i]);
//              t = (randn(nlines(i),nrealiz)./randn(nlines(i),nrealiz)).^2;
                double[][] t1=randn_matlab(nlines[i],nrealiz);
                double[][] t2=randn_matlab(nlines[i],nrealiz);
                double[][] t=matrix_pow(elementWiseDivision(t1,t2),2);
//              all_r(1:nlines(i),1:nrealiz,i) = 2*pi*t;
                copyToSlice(multiply_scalar(t,2.0*Math.PI),all_r,i);
//              all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);
//              all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                copyToSlice(multiply_scalar(t,2.0*Math.PI),all_phi,i);
//              pow = rand(nlines(i),nrealiz)*b(i);
                double[][] pow=multiply_scalar(rand_matlab(nlines[i],nrealiz),b[i]);
//              all_theta(1:nlines(i),1:nrealiz,i) = sqrt( -8*pi.^(0.5-pow).*gamma(pow/2+1.5)./ ...
//                    gamma(-pow/2).*(1+t)./exp((pow+0.5).*log(t)) );
                double[][] mat_1=new double[nlines[i]][nrealiz];//-8*pi.^(0.5-pow)
                for(int ir=0;ir<nlines[i];ir++)
                {
                    for(int ic=0;ic<nlines[i];ic++)
                    {
                        mat_1[ir][ic]=-8*Math.pow(Math.PI, (0.5-pow[ir][ic]));
                    }
                }
                double[][] mat_2a=multiply_scalar(pow,1.0/2.0);
                double[][] mat_2b=matrix_add(mat_2a,1.5);
                double[][] mat_2=gamma(mat_2b);//gamma(pow/2+1.5)
                double[][] mat_3a=multiply_scalar(pow,-0.5);
                double[][] mat_3=gamma(mat_3a);//gamma(-pow/2)
                double[][] mat_4=matrix_add(t,1.0);//(1+t)
                double[][] mat_5=matrix_exp(matrix_add(pow,0.5));//exp)
                double[][] mat_6=matrix_log(t);//log
                double[][] mat_final=elementWiseMultiply(mat_1,mat_2);
                mat_final=elementWiseDivision(mat_final,mat_3);
                mat_final=elementWiseMultiply(mat_final,mat_4);
                mat_final=elementWiseDivision(mat_final,mat_5);
                mat_final=elementWiseMultiply(mat_final,mat_6);
                mat_final=matrix_sqrt(mat_final);
                copyToSlice(mat_final,all_theta,i);
            }else if (model[i][0] == 15)
            {
//              % Spline model?
//              %--------------
//              elseif (model(i,1) == 15)
//              sigma(i) = sqrt(cc(i)./nlines(i));
                sigma[i] = Math.sqrt(cc[i]/nlines[i]);
//              t = (randn(nlines(i),nrealiz)./randn(nlines(i),nrealiz)).^2;
                double[][] t1=randn_matlab(nlines[i],nrealiz);
                double[][] t2=matrix_pow(randn_matlab(nlines[i],nrealiz),2.0);
                double[][] t=elementWiseDivision(t1,t2);
//              all_r(1:nlines(i),1:nrealiz,i) = 2*pi*t;
                copyToSlice(multiply_scalar(t,2.0*Math.PI),all_r,i);
//              all_lines(1:nrealiz*nlines(i),:,i) = lines;
                copyToSlice(lines,all_lines,i);
//              all_phi(1:nlines(i),1:nrealiz,i) = 2*pi*rand(nlines(i),nrealiz);
                copyToSlice(multiply_scalar(t,2.0*Math.PI),all_phi,i);
//              all_theta(1:nlines(i),1:nrealiz,i) = sqrt( pi.^(1-b(i)).*gamma(b(i)+2)./ ...
//              2.^(b(i)-1).*(1+t)./t.^(b(i)+0.5) );
                double[][] mat_1=new double[nlines[i]][nrealiz];//pi.^(1-b(i))
                for(int ir=0;ir<nlines[i];ir++)
                {
                    for(int ic=0;ic<nlines[i];ic++)
                    {
                        mat_1[ir][ic]=-Math.pow(Math.PI, 1-b[i]);
                    }
                }
                double c2=gamma(b[i]+2.0);
                double c3=Math.pow(2.0,b[i]-1.0);
                double[][] mat_4=matrix_add(t,1.0);//(1+t)
                double[][] mat_5=matrix_pow(t,b[i]+0.5);//t^
                double[][] mat_final=multiply_scalar(mat_1,c2/c3);
                mat_final=elementWiseMultiply(mat_final,mat_4);
                mat_final=elementWiseDivision(mat_final,mat_5);
                mat_final=matrix_sqrt(mat_final);
                copyToSlice(mat_final,all_theta,i);
            }
            int fineciclo=1;            
        }
        
    
        total_nugget = sqrt_array_matlab(total_nugget);
        double max_nugget = findMaxArray(total_nugget);

        //%--------------------------------------------------------------------------------------------
        //% NON CONDITIONAL SIMULATION AT THE DATA LOCATIONS
        //%-------------------------------------------------
        //1111
        double[][] simudata = new double[m0][nrealiz];
        double[][] weights=null;
        double[][] residuals=null;

        if (m0 > 0)
        {
            System.out.println("\nSimulation at data locations");
            // How many data locations can be simulated simultaneously?
            int m2 = Math.max(1, Math.min(m0, ntok));
            // Build sequence array: [0, m2, 2*m2, ..., m0]
            List<Integer> sequence = new ArrayList<>();
            for (int s = 0; s < m0; s += m2) {
                sequence.add(s);
            }
            sequence.add(m0);
        // Seed for nugget simulation
            int seed_nugget_data = (int) Math.ceil(1e7 * RANDgenerator.nextDouble());
        // Loop over the sequences of datapoint
            for (int n = 0; n < sequence.size() - 1; n++){
                int start = sequence.get(n);
                int end = sequence.get(n + 1);
                int[] index = new int[end - start];
                for (int j = 0; j < index.length; j++)
                {
                    index[j] = start + j;
                }
                // Extract datacoord subset
                double[][] datacoordSubset = new double[index.length][];
                for (int j = 0; j < index.length; j++) {
                    datacoordSubset[j] = datacoord[index[j]];
                }
                // Call tbmain
                double[][] result = tbmain(
                datacoordSubset, model, sigma, nlines, nrealiz, seed_line,
                all_lines, all_offset,
                all_r,
                all_phi,
                all_theta,
                valid_lines
                );
            // Assign result to simudata
                for (int j = 0; j < index.length; j++) {
                    simudata[index[j]] = result[j];
                }
            }
//          % Add nugget effect NUGGETEFFECT_01
//          %------------------
//          if max_nugget > eps
//              randn('state',seed_nugget_data);
//              simudata = simudata + (ones(m0,1)*total_nugget).*randn(m0,nrealiz);
//                                               A                      B
//          end
            if(max_nugget>eps)
            {
                RANDNgenerator = new MersenneTwister(seed_nugget_data);
                double[][] A=multiply(ones_matlab(m0,1),total_nugget);
                double[][] B=randn_matlab(m0,nrealiz);
                double[][] C=elementWiseMultiply(A,B);
                simudata=matrix_add(simudata,C);
            } 
//          %-----------------------------                
//          % Prepare conditioning kriging
//          %-----------------------------
                        if (Double.isInfinite(radius[0])) {
                residuals=matrix_subtract(multiply(ydata,ones_matlab(1,nrealiz)),simudata);
                weights=dual(datacoord,residuals,model,cc,b,nugget+1e-7,model_rotationmatrix,maxOrder);
            }
            else // prepare super-block search strategy
            {
                superblk(datacoord,nx,ny,nz,x0,y0,z0,dx,dy,dz);
//              % sort data according to ascending super-block number
//              datacoord = datacoord(I,:);
                datacoord=matrix_ordering(datacoord,I_superblock);
//              ydata = ydata(I,:);
                ydata=matrix_ordering(ydata,I_superblock);
//              simudata = simudata(I,:);
                simudata=matrix_ordering(simudata,I_superblock);
                double[][] A=multiply(ydata,ones_matlab(1,nrealiz));
                residuals = matrix_subtract(A,simudata);
                picksupr(nxsup,xsizsup,nysup,ysizsup,nzsup,zsizsup,searchRotationMatrix);
            }
        }
        
        
        
////    %-------------------------------------------------------------------------------------------
////    % PREPARE OUTPUT FILE
////    %-------------------------------------------------------------------------------------------
////    %-------------------------------------------------------------------------------------------
////    % Open output file and prepare output format
////    %-------------------------------------------------------------------------------------------
// 2222
        try (FileWriter writer = new FileWriter(output_filename)) {
        // Scrittura dell'intestazione se richiesta
            if (true) {
                writer.write("Simulated values\n");
                for (int i = 1; i <= nrealiz; i++) {
                    writer.write("Realization_n." + i+" ");
                }
            }
            writer.write("\n");
            System.out.println("Header created. Header written to " + output_filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        int progress=0; //3333       
      
        
//        %--------------------------------------------------------------------------------------------
//        % if simucoord is not empty, we proceed withe the given location, else we produce the grid...
//        %--------------------------------------------------------------------------------------------
        if (simucoord != null && simucoord.length > 0) {
            
//        %--------------------------------------------------------------------------------------------
//        % CONDITIONAL SIMULATION AT specified Points LOCATIONS
//        %--------------------------------------------------------------------------------------------
            
            System.out.println();
            System.out.println("Simulation at specified Points coordinates");
            System.out.println();

            int m1 = simucoord.length;
            ntok = (int) Math.ceil((double) ntok / ng);
            int m2 = Math.max(1, Math.min(m1, ntok));

            // Costruzione della sequenza [0, m2, 2*m2, ..., m1]
            List<Integer> sequence = new ArrayList<>();
            for (int i = 0; i < m1; i += m2) {
                sequence.add(i);
            }
            if (sequence.get(sequence.size() - 1) != m1) {
                sequence.add(m1);
            }

            int lengthsequence = sequence.size() - 1;

            // Generazione dei seed casuali
            int[] seed_nugget = new int[lengthsequence];
            
            for (int i = 0; i < lengthsequence; i++) {
                seed_nugget[i] = (int) Math.ceil(1e7 * RANDgenerator.nextDouble());
            }
            for (int n = 0; n < sequence.size() - 1; n++) {
                int start = sequence.get(n);
                int end = sequence.get(n + 1);
                m1 = end - start;
                double[][] coord = new double[m1 * (int)ng][3];

                for (int i = 0; i < m1; i++) {
                    for (int j = 0; j < ng; j++) {
                        for (int d = 0; d < 3; d++) {
                            coord[i * (int)ng + j][d] = simucoord[start + i][d] - grid[j][d];
                        }
                    }
                }

                m2 = m1 * (int)ng;
                // Non-conditional simulation
                double[][] simu = tbmain(coord, model, sigma, nlines, nrealiz, seed_line,
                                     all_lines, all_offset, all_r, all_phi, all_theta, valid_lines);
                // Add nugget effect NUGGETEFFECT_02
                
                if (max_nugget > eps) {
//              if max_nugget > eps
//                  randn('state',seed_nugget(n));
                    RANDNgenerator.setSeed(seed_nugget[n]);
                    double[][] A=multiply(ones_matlab(m2,1),total_nugget);
                    double[][] B=randn_matlab(m2,nrealiz);
                    double[][] C=elementWiseMultiply(A,B);
//                  simu = simu + (ones(m2,1)*total_nugget).*randn(m2,nrealiz);
                    simu=matrix_add(simu,C);
//              end
                }
//             % Conditioning
//             %-------------
//              if isinf(radius(1)) % dual kriging
                if (Double.isInfinite(radius[0])) {
//                  for i = 1:m2                    
                    for(int i=0;i<m2;i++)
                    {
//                    % Substitution of residuals
//                      k0 = setdual(model,coord(i,:),cc,b,datacoord,model_rotationmatrix,maxorder);
                        double[][] k0 = setdual(model,coord[i],cc,b,datacoord,model_rotationmatrix,maxOrder);
//                        simu(i,:) = simu(i,:) + k0*weights;
                        for(int j=0;j<nrealiz;j++)
                        {
                            //simu[i][j]=matrix_add(multiply(k0,weights);
                        }
//      end
                    }
           //    elseif radius(1) > eps % kriging in a moving neighborhood
                }else if(radius[0]>eps)
                {
                //      for i = 1:m1
                //        % Coordinates of the centre of the ith block to simulate                
                    for(int i=0;i<m1;i++)
                    {
                        //        block_centre = [mean(coord((i-1)*ng+1:i*ng,1)) mean(coord((i-1)*ng+1:i*ng,2)) mean(coord((i-1)*ng+1:i*ng,3))];
                        double[] block_centre = computeBlockCentre(coord,i,ng);
                        double[][] datacoord_i=null; 
                        double[][] datavalue_i=null ;
                        //        % Search for neighboring data
//        [datacoord_i,residuals_i] = search(datacoord,residuals,block_centre,search_rotationmatrix,octant,ndata,nxsup, ...
//                         nysup,nzsup,xmnsup,ymnsup,zmnsup,xsizsup,ysizsup,zsizsup,ixsbtosr,iysbtosr,izsbtosr,nisb);                        
                        search(datacoord, residuals, block_centre, searchRotationMatrix, octant, ndata,datacoord_i,datavalue_i);
//                      % Substitution of residuals
//                      if ~isempty(datacoord_i) % samples are found in the kriging neighborhood
                        if(datacoord_i==null)
                        {
 //                         weights = krige(datacoord_i,coord((i-1)*ng+1:i*ng,:),model,cc,b,nugget+1e-7,model_rotationmatrix,maxorder);
                            weights= krige(datacoord_i,coord,model,cc,b,nugget+1e-7,model_rotationmatrix,maxOrder);
///                         simu((i-1)*ng+1:i*ng,:) = simu((i-1)*ng+1:i*ng,:) + weights'*residuals_i;

                        }
            
                    }
                } 


 
//      




 
//        % Substitution of residuals
//        if ~isempty(datacoord_i) % samples are found in the kriging neighborhood
//          
//        elseif (flag > 1) % intrinsic model, no conditioning data found
//          disp(' ');
//          disp('WARNING - No data found in moving neighborhood. Corresponding results may be senseless');
//          disp(' ');
//          flag = flag - 1;
//        end
//      end
//    end
                
            
            }
            
        }
        else
        {
////    %--------------------------------------------------------------------------------------------
////    %  SIMULATION AT GRIDDED LOCATIONS->>we create the grid location and, in case, the subgridding
////    %--------------------------------------------------------------------------------------------
            ///5555
            System.out.println();
            System.out.println("Simulation at GRIDDED locations");
            System.out.println();
            //% How many rows can be simulated simultaneously?
            //%-----------------------------------------------
            //
            //ntok = ceil(ntok/ng);
            //m1 = max(1,min(ny,floor(ntok/nx)));
            //rows = [[0:m1:ny-0.5] ny];
            //m2 = length(rows)-1;
            //m3 = m2*nz;
            
            ntok=(int)Math.ceil((double)ntok/(double)ng);
            int m1 =(int) Math.max(1,Math.min(ny,Math.floor(ntok/nx)));
            
            List<Double> rows_tmp = new ArrayList<>();
            for (double val = 0; val <= ny - 0.5; val += m1) {
                rows_tmp.add(val);
            }
            rows_tmp.add((double)ny); // aggiunge ny alla fine
            double[] rows=new double[rows_tmp.size()];
            for(int i=0;i<rows_tmp.size();i++)rows[i]=rows_tmp.get(i);
            int m2=ny;
            int m3 =m2*nz;
            //seed_nugget = ceil(1e7*rand(1,m3));
            
            double[][] seed_nugget=rand_matlab(1,m3);
            seed_nugget=multiply_scalar(seed_nugget,1e7);
            seed_nugget=ceil(seed_nugget,0.0);
          
//      %------------------------
//      % Loop over the grid rows
//      %------------------------
            for (int n = 0; n < m3; n++) {
                int nnz = (int) Math.floor(n / m2);
                int nny = n - nnz * m2;
                // index = [rows(nny):rows(nny+1)-1]'
                List<Integer> index = new ArrayList<>();
                for (int i = (int) rows[nny]; i <= (int) rows[nny + 1] - 1; i++) {
                    index.add(i);
                }
                int m4 = index.size(); // number of rows to simulate
                int m5 = m4 * nx;      // number of blocks to simulate
                int m6 = m5 * (int)ng;      // number of points discretizing the blocks
                // Coordinates of the points to simulate
                double[][] coord0 = new double[m4][3];
                for (int i = 0; i < m4; i++) {
                    coord0[i][0] = x0;
                    coord0[i][1] = y0 + index.get(i) * dy;
                    coord0[i][2] = z0 + nnz * dz;
                }
                double[][] blk_coord = new double[m4 * nx][3];
                for (int i = 0; i < m4; i++) {
                    for (int j = 0; j < nx; j++) {
                        int idx = i * nx + j;
                        blk_coord[idx][0] = coord0[i][0] + j * dx;
                        blk_coord[idx][1] = coord0[i][1];
                        blk_coord[idx][2] = coord0[i][2];
                    }
                }
                int blkSize = blk_coord.length;
                double[][] coord = new double[blkSize * (int)ng][3];
                for (int i = 0; i < blkSize; i++) {
                    for (int j = 0; j < ng; j++) {
                        int idx = i * (int)ng + j;
                        coord[idx][0] = blk_coord[i][0] - grid[j % m5][0];
                        coord[idx][1] = blk_coord[i][1] - grid[j % m5][1];
                        coord[idx][2] = blk_coord[i][2] - grid[j % m5][2];
                    }
                }
               //% Non-conditional simulation
               //%---------------------------
               //6666
//             % Add nugget effect NUGGETEFFECT_03
//             %------------------

                double[][] simu = tbmain(coord, model, sigma, nlines, nrealiz, seed_line, all_lines, all_offset,
                             all_r, all_phi, all_theta, valid_lines); // <-- placeholder
                if (max_nugget > eps) {
                    RANDNgenerator.setSeed((int)seed_nugget[0][n]);
                    //simu = simu + (ones(m6,1)*total_nugget).*randn(m6,nrealiz);
                    // Step 1: Create a column vector of ones with size m6 × 1
                    double[][] onesCol = ones_matlab(m6, 1); // 140 × 1
                    // Step 2: Multiply onesCol (140×1) with total_nugget (10×1)
                    // This results in a 140×10 matrix where each column is repeated total_nugget value
                    double[][] nuggetMatrix = multiply(onesCol, total_nugget); // 140 × 10
                    // Step 3: Generate a matrix of Gaussian random numbers with size 140 × 10
                    double[][] randnMatrix = randn_matlab(m6, nrealiz); // 140 × 10
                    // Step 4: Perform element-wise multiplication between nuggetMatrix and randnMatrix
                    double[][] noiseMatrix = elementWiseMultiply(nuggetMatrix, randnMatrix); // 140 × 10
                    // Step 5: Add the noiseMatrix to the existing simu matrix
                    simu = matrix_add(simu, noiseMatrix); // 140 × 10
                }
    //          %-----------------------------                
    //          % conditioning kriging
    //          %-----------------------------
                
                if (Double.isInfinite(radius[0])) {
                    residuals=matrix_subtract(multiply(ydata,ones_matlab(1,nrealiz)),simudata);
                    weights=dual(datacoord,residuals,model,cc,b,nugget+1e-7,model_rotationmatrix,maxOrder);
                } else if (radius[0] > eps) {
                    for (int i = 0; i < m5; i++) {
                        double[] block_centre = computeBlockCentre(coord,i,ng);
                        double[][] datacoord_i=null; 
                        double[][] datavalue_i=null ;
                        search(datacoord, residuals, block_centre, searchRotationMatrix, octant, ndata,datacoord_i,datavalue_i);
                        if (datacoord_i.length > 0) {
//                              weights = krige(datacoord_i, slice3D(coord, i * ng, (i + 1) * ng), model, cc, b,
//                                           nugget + 1e-7, model_rotationmatrix, maxOrder); // <-- placeholder
//                              simu = addWeights(simu, weights, residuals_i, i, ng); // <-- da implementare
                        } else if (flag > 1) {
                            System.out.println("\nWARNING - No data found in moving neighborhood. Corresponding results may be senseless\n");
                            flag--;
                        }
                    }
                }
                simu = backtr(simu, tableZY, zmin, zmax, tail); // <-- placeholder

//              % Average the values over the blocks
//              %-----------------------------------
                if (ng > 1) {
//                  simu = reshape(simu,ng,m5*nrealiz);
                    simu = matrix_reshape(simu, ng, m5* nrealiz);
//                  simu = mean(simu);
                    simu = matrix_mean_cols(simu);
//                  simu = reshape(simu,m5,nrealiz); 
                    simu = matrix_reshape(simu, m5, nrealiz);
                }
//    progress[n + 1] = 10 * (int) Math.floor((10.0 * (n + 1)) / m3);
//    if (progress[n + 1] > progress[n]) {
//        System.out.println("  " + progress[n + 1] + "% completed");
//        try { Thread.sleep(1); } catch (InterruptedException e) {}
//    }

//    writeSimuToFile(fid, outputformat, simu); // <-- da implementare
                
                for(int i=0;i<simu.length;i++)
                {
                    SimuResults[i+startline][0]=blk_coord[i][0];//correggere anche le coordinate!!!!!
                    SimuResults[i+startline][1]=blk_coord[i][1];
                    SimuResults[i+startline][2]=blk_coord[i][2];
                    int ix=(int)((blk_coord[i][0]-x0)/dx);
                    int iy=(int)((blk_coord[i][1]-y0)/dy);
                    int iz=(int)((blk_coord[i][2]-z0)/dz);
                    for(int j=0;j<simu[0].length;j++)
                    {
                        SimuResults[i+startline][3+j]=simu[i][j];
                        if(true)//correggere
                        {
                            SimuResults4DMtx[ix][iy][iz][j]=simu[i][j];
                        }
                    }
                }
                startline+=simu.length;
            }
          //////////////////////////////////////////
          //////////////////////////////////////////
        }
    System.out.println("TBMAIN COMPLETED!\n");
    return  SimuResults;   
    }
    
public double[][] elementWiseMultiply(double[][] A, double[][] B) {
    int rows = A.length;
    int cols = A[0].length;

    // Verifica che le dimensioni siano compatibili
    if (B.length != rows || B[0].length != cols) {
        throw new IllegalArgumentException("Le matrici devono avere le stesse dimensioni.");
    }
    double[][] result = new double[rows][cols];
    for (int i = 0; i < rows; i++) {
        for (int j = 0; j < cols; j++) {
            result[i][j] = A[i][j] * B[i][j];
        }
    }
    return result;
}
public double[][] elementWiseDivision(double[][] A, double[][] B) {
    int rows = A.length;
    int cols = A[0].length;

    // Verifica che le dimensioni siano compatibili
    if (B.length != rows || B[0].length != cols) {
        throw new IllegalArgumentException("Le matrici devono avere le stesse dimensioni.");
    }
    double[][] result = new double[rows][cols];
    for (int i = 0; i < rows; i++) {
        for (int j = 0; j < cols; j++) {
            result[i][j] = A[i][j] / B[i][j];
        }
    }
    return result;
}


    public double[] computeBlockCentre(double[][] coord, int i, double ng) {
    double[] blockCentre = new double[3];
    int start = i * (int)ng;
    int end = (i+1) * (int)ng;

    for (int dim = 0; dim < 3; dim++) {
        double sum = 0.0;
        for (int j = start; j < end; j++) {
            sum += coord[j][dim];
        }
        blockCentre[dim] = sum / ng;
    }

    return blockCentre;
}
public double[][] randn_matlab(int row, int col)
{
    double[][] matrix=new double[row][col];
    for(int i=0;i<row;i++){
        for(int j=0;j<col;j++){
           matrix[i][j] = RANDNnormal.sample(); 
        }
    }
    return matrix;
}
public double[][] rand_matlab(int nrow, int ncol)
{
    double[][] matrix=new double[nrow][ncol];
    for(int i=0;i<nrow;i++){
        for(int j=0;j<ncol;j++){
           matrix[i][j] = RANDgenerator.nextDouble(); 
        }
    }
    return matrix;
}
public double rand_matlab()
{
    return RANDgenerator.nextDouble(); 
}
double[] sqrt_array_matlab(double[] array)
{
    
    double[] results=new double[array.length];
    for (int i=0;i<array.length;i++)
    {
        results[i]=Math.sqrt(array[i]);
    }
    return results;
}
// Helper method to append a value to an array
    public double[] append(double[] array, double value) {
        double[] result = Arrays.copyOf(array, array.length + 1);
        result[array.length] = value;
        return result;
    }
    
public double[][] multiplyMatrix(double[][] A, double[][] B) {
        int rows = A.length;
        int cols = B[0].length;
        int shared = B.length;
        double[][] result = new double[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                for (int k = 0; k < shared; k++) {
                    result[i][j] += A[i][k] * B[k][j];
                }
            }
        }
        return result;
    }

public double minColumn(double[][] matrix, int col) {
        double min = Double.MAX_VALUE;
        for (double[] row : matrix) {
            if (row[col] < min) min = row[col];
        }
        return min;
    }

public double maxColumn(double[][] matrix, int col) {
        double max = -Double.MIN_VALUE;
        for (double[] row : matrix) {
            if (row[col] > max) max = row[col];
        }
        return max;
    }

    public double findMaxArray(double[] array) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException("Array must not be null or empty.");
        }
        double max = array[0];
        for (int i = 1; i < array.length; i++) {
            if (array[i] > max) {
                max = array[i];
            }
        }
        return max;
    }
    public double[] ScalarArray(double scalar, double[] array) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException("Array must not be null or empty.");
        }
        
        for (int i = 0; i < array.length; i++) {
            array[i]=scalar*array[i];
            }
        return array;
    }
    public int findMaxArray(int[] array) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException("Array must not be null or empty.");
        }
        int max = array[0];
        for (int i = 1; i < array.length; i++) {
            if (array[i] > max) {
                max = array[i];
            }
        }
        return max;
    }
    public double findMinArray(double[] array) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException("Array must not be null or empty.");
        }
        double min = array[0];
        for (int i = 1; i < array.length; i++) {
            if (array[i] < min) {
                min = array[i];
            }
        }
        return min;
    }
    public double[][] findMinMatrixCols(double[][] A) {
        
        if (A == null || A.length == 0) {
            throw new IllegalArgumentException("Array must not be null or empty.");
        }
        int rows = A.length;
        int cols = A[0].length; 
        double[][] min=new double[1][cols];
        for (int j = 0; j < cols; j++) {
            min[0][j]=A[0][j];
            for (int i = 0; i < rows; i++) {
                if (A[i][j] < min[0][j]) {
                min[0][j] = A[i][j];
                }
            }
        }
        return min;
    }
    public double[][] findMaxMatrixCols(double[][] A) {
        
        if (A == null || A.length == 0) {
            throw new IllegalArgumentException("Array must not be null or empty.");
        }
        int rows = A.length;
        int cols = A[0].length; 
        double[][] max=new double[1][cols];
        for (int j = 0; j < cols; j++) {
            max[0][j]=A[0][j];
            for (int i = 0; i < rows; i++) {
                if (A[i][j] > max[0][j]) {
                max[0][j] = A[i][j];
                }
            }
        }
        return max;
    }
    public double[][] dual(
        double[][] datacoord,
        double[][] ydata,
        double[][] model,
        double[] cc,
        double[] b,
        double nugget,
        double[][][] modelRotationMatrix,
        int maxorder
    )
    {
        int n = datacoord.length;
        int nst = model.length;

        int j = (int) Math.floor(Gamma.gamma(maxorder + 4) / Gamma.gamma(maxorder + 1 + 1e-12) / 6 + 0.1);
        if (j > n) {
            System.out.println("\nERROR - Not enough data found in unique neighborhood. Conditioning kriging system is singular");
            System.out.println("        You should lower the exponent of the power model.\n");
            return null;
        }

        // Calcolo della matrice di covarianza sinistra K
        double[][] k = new double[n][n];

        for (int i = 0; i < nst; i++) {
            double[][] R = modelRotationMatrix[i];
            double[][] t = multiply(datacoord, R);
            double[][] tt = multiply(t, transpose(t));
            double[][] h = new double[n][n];

            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
                    double val = -2 * tt[r][c] + tt[r][r] + tt[c][c];
                    h[r][c] = Math.sqrt(Math.max(0, val));
                }
            }

//            double[][] C = cova(model[i][0], h, b[i]);
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
  //                  k[r][c] += cc[i] * C[r][c];
                }
            }
        }

        // Aggiunta del nugget
        for (int i = 0; i < n; i++) {
            k[i][i] += nugget;
        }

        // Costruzione della base dei monomi
        double[][] fl = buildDriftBasis(datacoord, maxorder);
        double[][] Kfull = new double[n + j][n + j];
        double[] yfull = new double[n + j];

        // Costruzione della matrice estesa
        for (int r = 0; r < n; r++) {
            System.arraycopy(k[r], 0, Kfull[r], 0, n);
            System.arraycopy(fl[r], 0, Kfull[r], n, j);
        }
        for (int r = 0; r < j; r++) {
            for (int c = 0; c < n; c++) {
                Kfull[n + r][c] = fl[c][r];
            }
        }

        // Parte inferiore destra è zero
        // ydata esteso
        System.arraycopy(ydata, 0, yfull, 0, n);

        // Risoluzione del sistema lineare
        return solveLinearSystem(Kfull, yfull);
    }

    // Funzione per costruire la base dei monomi
    private  double[][] buildDriftBasis(double[][] coords, int maxorder) {
        int n = coords.length;
        List<double[]> basis = new ArrayList<>();

        for (int i1 = 0; i1 <= maxorder; i1++) {
            for (int i2 = 0; i2 <= maxorder - i1; i2++) {
                for (int i3 = 0; i3 <= maxorder - i1 - i2; i3++) {
                    double[] col = new double[n];
                    for (int i = 0; i < n; i++) {
                        col[i] = Math.pow(coords[i][0], i1) * Math.pow(coords[i][1], i2) * Math.pow(coords[i][2], i3);
                    }
                    basis.add(col);
                }
            }
        }

        double[][] result = new double[n][basis.size()];
        for (int i = 0; i < basis.size(); i++) {
            for (int j = 0; j < n; j++) {
                result[j][i] = basis.get(i)[j];
            }
        }
        return result;
    }

    // Funzioni ausiliarie: moltiplicazione, trasposizione, risoluzione sistema
    private  double[][] multiply(double[][] A, double[][] B) {
        int m = A.length, n = B[0].length, p = B.length;
        double[][] result = new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                for (int k = 0; k < p; k++)
                    result[i][j] += A[i][k] * B[k][j];
        return result;
    }
    private  double multiply(double[] A, double[] B) {
        int m = A.length, n = B.length;
        double R=0.0;
        
        for (int i = 0; i < m; i++)
                   R+= A[i]*B[i];
        
        return R;
    }
    // Funzioni ausiliarie: moltiplicazione, trasposizione, risoluzione sistema
    private  double[][] multiply(double[] A, double[][] B) {
        int m = A.length, n = B[0].length, p = B.length;
        double[][] A_matrix=new double[1][m];
        
        for (int i = 0; i < m; i++)
                   A_matrix[0][m]= A[i];
        
        return multiply(A_matrix,B);
    }
    private  double[][] matrix_add(double[][] A, double[][] B) {
        int m = A.length, n = A[0].length;
        double[][] result = new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = A[i][j] + B[i][j];
        return result;
    }
    private  double[][] matrix_add(double[][] A, double b) {
        int m = A.length, n = A[0].length;
        double[][] result = new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = A[i][j] + b;
        return result;
    }
    private  double[][] matrix_subtract(double[][] A, double[][] B) {
        int m = A.length, n = A[0].length;
        double[][] result = new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = A[i][j] - B[i][j];
        return result;
    }
    private  double[][] multiply_scalar(double[][] A, double B) {
        int m = A.length;
        int n=A[0].length;
        double[][] result = new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = A[i][j] * B;
        return result;
    }
    private  double[][] multiply(double[][] A, double[] B) {
        double[][] matrix=new double[1][B.length];
        for(int i=0;i<B.length;i++)
        {
            matrix[0][i]=B[i];
        }
        return multiply(A,matrix);
    }
    private  double[][] transpose(double[][] A) {
        int m = A.length, n = A[0].length;
        double[][] result = new double[n][m];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                result[j][i] = A[i][j];
        return result;
    }
    
    private  double[][] matrix_log(double[][] A) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.log( A[i][j]);
        return results;
    }
    private  double[][] matrix_sin(double[][] A) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.sin( A[i][j]);
        return results;
    }
    private  double[][] matrix_exp(double[][] A) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.exp(A[i][j]);
        return results;
    }

    private  double[][] matrix_sqrt(double[][] A) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.sqrt(A[i][j]);
        return results;
    }
    private  double[][] matrix_min(double min,double[][] A) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.min(A[i][j],min);
        return results;
    }
    private  double[][] matrix_max(double max,double[][] A) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.max(A[i][j],max);
        return results;
    }
    
    
        private  double[][] matrix_abs(double[][] A) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.abs( A[i][j]);
        return results;
    }
    private  double[][] matrix_cos(double[][] A) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.cos( A[i][j]);
        return results;
    }
    private  double[][] matrix_pow(double[][] A,double pow) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.pow(A[i][j],pow);
        return results;
    }
    private  double[][] matrix_sign(double[][] A) {
        
        int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=Math.signum(A[i][j]);
        return results;
    }
    private  double matrix_sum(double[][] A) {
        double sum=0.0;
        int m = A.length, n = A[0].length;
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                sum += A[i][j];
        return sum;
    }
    private  double[][] transpose(double[] A) {
        int m = A.length;
        double[][] B = new double[m][1];
        for (int i = 0; i < m; i++){
            B[i][0] = A[i];
        }
        double[][] results=transpose(B);
        return results;
    }
    private  double[][] solveLinearSystem(double[][] A, double[] b) {
        // Puoi usare una libreria come EJML, Apache Commons Math, o implementare la decomposizione LU
        // Qui metto un placeholder
        throw new UnsupportedOperationException("Linear system solver not implemented");
    }

    public double[][] backtr(double[][] y, double[][] table, double zmin, double zmax, int[] tail)
    {
        if (table == null || table.length == 0) {
            return y;
        }
        int p = table.length;
        int n = y.length;
        int m=y[0].length;
        double[][] z = new double[n][m];

        // Se la tabella è vuota, restituisci y
        

        // Lower tail extrapolation
        double z1 = table[0][0];
        double y1 = table[0][1];
        for(int j=0;j<m;j++){
            for (int i = 0; i < n; i++) {
                if (y[i][j] < y1) {
                    double b0 = (z1 - zmin) * Math.exp(-(double)tail[0] * y1);
                    z[i][j] = zmin + b0 * Math.exp((double)tail[0] * y[i][j]);
                }
            }
        }

        // Upper tail extrapolation
        double zp = table[p - 1][0];
        double yp = table[p - 1][1];
        for(int j=0;j<m;j++){
            for (int i = 0; i < n; i++) {
                if (y[i][j] > yp) {
                    double bp = (zp - zmax) * Math.exp(tail[1] * yp);
                    z[i][j] = zmax + bp * Math.exp(-tail[1] * y[i][j]);
                }
            }
        }

        // Interpolazione per i valori intermedi
        for(int j=0;j<m;j++){
                for (int i = 0; i < n; i++) {
                if (y[i][j] >= y1 && y[i][j] <= yp) {
                    z[i][j] = linearInterp(table, y[i][j]);
                }
            }
        }
        return z;
    }

    // Interpolazione lineare simile a interp1 di MATLAB
    private double linearInterp(double[][] table, double yVal) {
        for (int i = 0; i < table.length - 1; i++) {
            double y0 = table[i][1];
            double y1 = table[i + 1][1];
            if (yVal >= y0 && yVal <= y1) {
                double z0 = table[i][0];
                double z1 = table[i + 1][0];
                double t = (yVal - y0) / (y1 - y0);
                return z0 + t * (z1 - z0);
            }
        }
        // Se fuori dai limiti, restituisci valore più vicino
        return (yVal < table[0][1]) ? table[0][0] : table[table.length - 1][0];
    }


    public double cova(int it, double h, double b) {
        double epsilon = 1e-12;
        double C;

        if (it < 2) { // Spherical model
            double x = Math.min(h, 1.0);
            C = 1 - 1.5 * x + 0.5 * Math.pow(x, 3);
        } else if (it < 3) { // Exponential model
            C = Math.exp(-h);
        } else if (it < 4) { // Gamma model
            C = 1.0 / Math.pow(1 + h, b);
        } else if (it < 5) { // Stable model
            C = Math.exp(-Math.pow(h, b));
        } else if (it < 6) { // Cubic model
            double x = Math.min(h, 1.0);
            C = 1 - 7 * Math.pow(x, 2) + (35.0 / 4) * Math.pow(x, 3)
                - (7.0 / 2) * Math.pow(x, 5) + (3.0 / 4) * Math.pow(x, 7);
        } else if (it < 7) { // Gaussian model
            C = Math.exp(-Math.pow(h, 2));
        } else if (it < 8) { // Cardinal sine model
            C = Math.sin(h) / (h + epsilon);
        } else if (it < 9) { // J-Bessel model
            C = Math.pow(h / 2.0, -b) * Gamma.gamma(b + 1) * BesselJ.value(b, h + epsilon);
        } else if (it < 10) { // K-Bessel model
            C = Math.pow(h / 2.0, b) * 2 / Gamma.gamma(b) * kv(b, h + epsilon);
        } else if (it < 11) { // Generalized Cauchy model
            C = 1.0 / Math.pow(1 + h * h, b);
        } else if (it < 12) { // Exponential sine model
            C = Math.sin(Math.PI / 2 * Math.exp(-h));
        } else if (it < 13) { // Linear model
            C = -h;
        } else if (it < 14) { // Power model
            int k = (int) Math.ceil(b / 2.0);
            C = Math.pow(-1, k) * Math.pow(h, b);
        } else if (it < 15) { // Mixed power model
            h = (h == 1.0) ? h + epsilon : h;
            C = (1 - Math.pow(h, b)) / Math.log(h);
        } else if (it < 16) { // Spline model
            int k = (int) Math.ceil(b / 2.0);
            C = Math.pow(-1, k + 1) * Math.pow(h, b) * Math.log(h + epsilon);
        } else {
            throw new IllegalArgumentException("Unavailable covariance model");
        }

        return C;
    }
public double kv(double v, double x) {
        if (x <= 0) throw new IllegalArgumentException("x must be positive");

        int n = 1000; // numero di suddivisioni
        double t0 = 0.0;
        double t1 = 20.0; // limite superiore dell'integrazione
        double h = (t1 - t0) / n;
        double sum = 0.0;

        for (int i = 0; i <= n; i++) {
            double t = t0 + i * h;
            double weight = (i == 0 || i == n) ? 0.5 : 1.0;
            double integrand = Math.cosh(v * t) * Math.exp(-x * Math.cosh(t));
            sum += weight * integrand;
        }

        return h * sum;
    }
    public void WriteDummyParametersFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("tbsim.par"))) {

            writer.write("                  Parameters for TBSIM\n");
            writer.write("                  ********************\n");
            writer.write("\n");
            writer.write("START OF PARAMETERS:\n");
            writer.write("0                                % type of simulation: 0=gridded locations; 1=scattered locations\n");
            writer.write("locations.prn                    % if =1: file with coordinates of locations to simulate\n");
            writer.write("1 2 3                            %        columns for location coordinates\n");
            writer.write("5.0 5.0 60.0                     % if =0: x0, y0, z0\n");
            writer.write("40 60 1                          %        nx, ny, nz\n");
            writer.write("10.0 10.0 12.0                   %        dx, dy, dz\n");
            writer.write("5 5 1                            % block discretization (1 1 1 for point-support simulation)\n");
            writer.write("nscore.out                       % file with conditioning data\n");
            writer.write("1 2 3                            %        columns for coordinates\n");
            writer.write("6                                %        column for Gaussian data\n");
            writer.write("-90  90                          %        trimming limits for Gaussian data\n");
            writer.write("nscore.trn                       % file with conversion table (raw-Gaussian)\n");
            writer.write("0.0 10.0                         % minimum and maximum values for untransformed variable\n");
            writer.write("1.0 5.0                          % parameters for lower-tail and upper-tail extrapolation\n");
            writer.write("2 0.1                            % number of nested structures, nugget effect\n");
            writer.write("2 0.45 100 100 150 0 0 0 1 1000  %        1st structure: it cc a1 a2 a3 ang1 ang2 ang3 b nlines\n");
            writer.write("2 0.45 100 100 1e9 0 0 0 1 1000  %        2nd structure: it cc a1 a2 a3 ang1 ang2 ang3 b nlines\n");
            writer.write("10                               % number of realizations\n");
            writer.write("9784498                          % seed for random number generation\n");
            writer.write("100 100 150                      % maximum search radii in the rotated system\n");
            writer.write("0 0 0                            % angles for search ellipsoid\n");
            writer.write("1                                % divide in octants? 1=yes, 0=no\n");
            writer.write("4                                % optimal number of data per octant (if octant=1) or in total (if 0)\n");
            writer.write("tbsim.out                        % name of output file\n");
            writer.write("3                                % number of decimals for values in the output file\n");
            writer.write("1                                % create a header in the output file? 1=yes, 0=no\n");
            writer.write("5000                             % maximum number of locations to simulate simultaneously\n");
            writer.write("\n");
            writer.write("Available model types:\n");
            writer.write("        1: spherical\n");
            writer.write("        2: exponential\n");
            writer.write("        3: gamma (parameter b > 0)\n");
            writer.write("        4: stable (parameter b < 2)\n");
            writer.write("        5: cubic\n");
            writer.write("        6: Gaussian\n");
            writer.write("        7: cardinal sine\n");
            writer.write("        8: J-Bessel (parameter b > 0.5)\n");
            writer.write("        9: K-Bessel (parameter b > 0)\n");
            writer.write("       10: generalized Cauchy (parameter b > 0)\n");
            writer.write("       11: exponential sine\n");
            writer.write("       12: linear\n");
            writer.write("       13: power (exponent b > 0)\n");
            writer.write("       14: mixed power (exponent b <= 2)\n");
            writer.write("       15: spline (exponent b = even integer)\n");

        } catch (IOException e) {
            System.err.println("Errore nella scrittura del file: " + e.getMessage());
        }
    }
   
    /**
     * Generation of equidistributed lines over the unit 3D sphere
     * according to a van der Corput sequence
     *
     * @param nlines   number of lines to generate for each realization
     * @param nrealiz  number of realizations
     * @param seed     seed for generation of random numbers
     * @return         lines: n*3 matrix representing the lines
     */
    public  double[][] vdc(int nlines, int nrealiz, long seed) {
        // This program uses the following subroutine:
        //     setrot: set up matrix for rotation and reduction of coordinates

        double[][] lines = new double[nlines * nrealiz][3];

        // Set random seed
        Random rand = new Random(seed);
        long seed2 = (long) Math.ceil(1e7 * rand.nextDouble());
        Random randn = new Random(seed2);

        // i = [1:nlines]'
        int[] i = new int[nlines];
        for (int idx = 0; idx < nlines; idx++) {
            i[idx] = idx + 1;
        }

        // Binary decomposition of i
        int[] j = i.clone();
        double[] u = new double[nlines];
        int p = 0;
        boolean hasNonZero = true;
        while (hasNonZero) {
            p++;
            hasNonZero = false;
            for (int idx = 0; idx < nlines; idx++) {
                int t = j[idx] / 2;
                u[idx] += 2.0 * ((j[idx] / 2.0) - t) / Math.pow(2, p);
                j[idx] = t;
                if (j[idx] > 0) hasNonZero = true;
            }
        }

        // Ternary decomposition of i
        j = i.clone();
        double[] v = new double[nlines];
        p = 0;
        hasNonZero = true;
        while (hasNonZero) {
            p++;
            hasNonZero = false;
            for (int idx = 0; idx < nlines; idx++) {
                int t = j[idx] / 3;
                v[idx] += 3.0 * ((j[idx] / 3.0) - t) / Math.pow(3, p);
                j[idx] = t;
                if (j[idx] > 0) hasNonZero = true;
            }
        }

        // Directing vector of the i-th line
        double[][] x = new double[nlines][3];
        for (int idx = 0; idx < nlines; idx++) {
            double phi = 2 * Math.PI * u[idx];
            double z = v[idx];
            double r = Math.sqrt(1 - z * z);
            x[idx][0] = Math.cos(phi) * r;
            x[idx][1] = Math.sin(phi) * r;
            x[idx][2] = z;
        }

        // Random rotation
        for (int k = 0; k < nrealiz; k++) {
            double[] angles_1 = new double[3];
            for (int a = 0; a < 3; a++) {
                angles_1[a] = 360.0 * rand.nextDouble();
            }
            double[][] mytmpmodel=new double[1][7];
            mytmpmodel[0][0]=1;
            mytmpmodel[0][1]=1;
            mytmpmodel[0][2]=1;
            mytmpmodel[0][3]=1;
            mytmpmodel[0][4]=angles_1[0];
            mytmpmodel[0][5]=angles_1[1];
            mytmpmodel[0][6]=angles_1[2];
            double[][] R = setrot(mytmpmodel, 0);
            for (int idx = 0; idx < nlines; idx++) {
                double[] rotated = matVecMul(R, x[idx]);
                lines[k * nlines + idx] = rotated;
            }
        }

        return lines;
    }

    // Matrix-vector multiplication
    private  double[] matVecMul(double[][] mat, double[] vec) {
        double[] result = new double[3];
        for (int i = 0; i < 3; i++) {
            result[i] = 0;
            for (int j = 0; j < 3; j++) {
                result[i] += mat[i][j] * vec[j];
            }
        }
        return result;
    }

    
    
    
    

    // Result class to hold all outputs
     /**
     * Set up super-block strategy
     *
     * @param datacoord  n x 3 array of data coordinates
     * @param nx         number of blocks in x
     * @param ny         number of blocks in y
     * @param nz         number of blocks in z
     * @param xmn        minimum x
     * @param ymn        minimum y
     * @param zmn        minimum z
     * @param xsiz       block size x
     * @param ysiz       block size y
     * @param zsiz       block size z
     * 
     */
    public void superblk(
            double[][] datacoord, int nx, int ny, int nz,
            double xmn, double ymn, double zmn,
            double xsiz, double ysiz, double zsiz) {

        // Default parameters
        int MAXSBX = 21;
        int MAXSBY = 21;
        int MAXSBZ = 21;
        int ndata = datacoord.length;

        // Establish the number and size of the super blocks
        int nxsup = Math.min(MAXSBX, nx);
        int nysup = Math.min(MAXSBY, ny);
        int nzsup = Math.min(MAXSBZ, nz);
        double xsizsup = nx * xsiz / nxsup;
        double ysizsup = ny * ysiz / nysup;
        double zsizsup = nz * zsiz / nzsup;
        double xmnsup = (xmn - 0.5 * xsiz) + 0.5 * xsizsup;
        double ymnsup = (ymn - 0.5 * ysiz) + 0.5 * ysizsup;
        double zmnsup = (zmn - 0.5 * zsiz) + 0.5 * zsizsup;

        // Assign the data to a super block
        int[] ix = new int[ndata];
        int[] iy = new int[ndata];
        int[] iz = new int[ndata];
        int[] index = new int[ndata];
        for (int i = 0; i < ndata; i++) {
            ix[i] = Math.max(1, Math.min(nxsup, (int) Math.floor((datacoord[i][0] - xmnsup) / xsizsup + 1.5)));
            iy[i] = Math.max(1, Math.min(nysup, (int) Math.floor((datacoord[i][1] - ymnsup) / ysizsup + 1.5)));
            iz[i] = Math.max(1, Math.min(nzsup, (int) Math.floor((datacoord[i][2] - zmnsup) / zsizsup + 1.5)));
            index[i] = ix[i] + (iy[i] - 1) * nxsup + (iz[i] - 1) * nxsup * nysup;
        }

        // Accumulate how many data belong to each super block
        int nSuperBlocks = nxsup * nysup * nzsup;
        int[] nisb = new int[nSuperBlocks];
        for (int i = 0; i < ndata; i++) {
            nisb[index[i] - 1] += 1; // -1 for zero-based index
        }

        // Cumulative sum with leading zero
        int[] nisbCum = new int[nSuperBlocks + 1];
        for (int i = 0; i < nSuperBlocks; i++) {
            nisbCum[i + 1] = nisbCum[i] + nisb[i];
        }

        // Sort by ascending super block number
        Integer[] order = new Integer[ndata];
        for (int i = 0; i < ndata; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Integer.compare(index[a], index[b]));

        int[] I = new int[ndata];
        for (int i = 0; i < ndata; i++) I[i] = order[i];

        // Prepare result
    
        
    }
    
    
    
     /**
     * Calculate the right-hand side member of the kriging system
     *
     * This program uses the following subroutine:
     *     CovarianceModel.cova : compute covariance values for reduced distances
     *
     * @param model                nested variogram model (2D array)
     * @param coord                coordinate (double[3])
     * @param cc                   array of structure coefficients
     * @param b                    array of structure parameters
     * @param datacoord            data coordinates (n x 3 array)
     * @param modelRotationMatrix  3D array of rotation matrices (nst x 3 x 3)
     * @param maxOrder             maximum order for drift monomials
     * @return                     k0 vector (right-hand side of kriging system)
     */
    
public double[] setDual(
        double[][] model,         // [nst][...]
        double[] coord,           // [3]
        double[] cc,              // [nst]
        double[] b,               // [nst]
        double[][] datacoord,     // [m0][3]
        double[][][] modelRotationMatrix, // [nst][3][3]
        int maxOrder
    ) {
        if (datacoord == null || datacoord.length == 0) {
            return new double[] {0.0};
        }

        int nst = model.length;
        int m0 = datacoord.length;
        double[] k0 = new double[m0];

        for (int i = 0; i < nst; i++) {
            double[][] R = modelRotationMatrix[i];
            double[] hNorm = new double[m0];

            for (int j = 0; j < m0; j++) {
                double[] diff = new double[3];
                for (int k = 0; k < 3; k++) {
                    diff[k] = coord[k] - datacoord[j][k];
                }

                double[][] rotated = multiply(R, diff);
                hNorm[j] = Math.sqrt(rotated[0][0]*rotated[0][0] + rotated[1][0]*rotated[1][0] + rotated[2][0]*rotated[2][0]);
            }

//            double[] C = cova(model[i][0], hNorm, b[i]);
            for (int j = 0; j < m0; j++) {
//                k0[j] += cc[i] * C[j];
            }
        }

        // Polynomial terms
        List<Double> fl0 = new ArrayList<>();
        for (int i1 = 0; i1 <= maxOrder; i1++) {
            for (int i2 = 0; i2 <= maxOrder - i1; i2++) {
                for (int i3 = 0; i3 <= maxOrder - i1 - i2; i3++) {
                    double term = Math.pow(coord[0], i1) * Math.pow(coord[1], i2) * Math.pow(coord[2], i3);
                    fl0.add(term);
                }
            }
        }

        // Combine k0 and fl0
        double[] result = new double[k0.length + fl0.size()];
        System.arraycopy(k0, 0, result, 0, k0.length);
        for (int i = 0; i < fl0.size(); i++) {
            result[k0.length + i] = fl0.get(i);
        }

        return result;
    }
 public  double[][] setrot(double[][] model,int it) {
        double deg2rad = Math.PI / 180.0;

        // Extract ranges and angles
        double[] ranges = new double[] { model[it][1], model[it][2], model[it][3] };
        double[] angles_it = new double[] { model[it][4], model[it][5], model[it][6] };

        // Matrix of coordinate reduction
        double[][] redmat = new double[3][3];
        for (int i = 0; i < 3; i++) {
            redmat[i][i] = 1.0 / (Double.MIN_VALUE + ranges[i]);
        }

        // Rotation angles
        double a_1 = (90.0 - angles_it[0]) * deg2rad;
        double b_1 = -angles_it[1] * deg2rad;
        double c_1 = angles_it[2] * deg2rad;

        double cosa = Math.cos(a_1);
        double sina = Math.sin(a_1);
        double cosb = Math.cos(b_1);
        double sinb = Math.sin(b_1);
        double cosc = Math.cos(c_1);
        double sinc = Math.sin(c_1);

        // Rotation matrix
        double[][] rotmat = new double[3][3];
        rotmat[0][0] = cosb * cosa;
        rotmat[0][1] = cosb * sina;
        rotmat[0][2] = -sinb;
        rotmat[1][0] = -cosc * sina + sinc * sinb * cosa;
        rotmat[1][1] = cosc * cosa + sinc * sinb * sina;
        rotmat[1][2] = sinc * cosb;
        rotmat[2][0] = sinc * sina + cosc * sinb * cosa;
        rotmat[2][1] = -sinc * cosa + cosc * sinb * sina;
        rotmat[2][2] = cosc * cosb;

        // rotred_matrix = inv(rotmat) * redmat;
        double[][] rotmatInv = invert3x3(rotmat);
        double[][] rotred_matrix = multiply3x3(rotmatInv, redmat);

        return rotred_matrix;
    }
    public  double[][] setrot(int it) {
        double deg2rad = Math.PI / 180.0;

        // Extract ranges and angles
        double[] ranges = new double[] { model[it][1], model[it][2], model[it][3] };
        double[] angles_it = new double[] { model[it][4], model[it][5], model[it][6] };

        // Matrix of coordinate reduction
        double[][] redmat = new double[3][3];
        for (int i = 0; i < 3; i++) {
            redmat[i][i] = 1.0 / (Double.MIN_VALUE + ranges[i]);
        }

        // Rotation angles
        double a_1 = (90.0 - angles_it[0]) * deg2rad;
        double b_1 = -angles_it[1] * deg2rad;
        double c_1 = angles_it[2] * deg2rad;

        double cosa = Math.cos(a_1);
        double sina = Math.sin(a_1);
        double cosb = Math.cos(b_1);
        double sinb = Math.sin(b_1);
        double cosc = Math.cos(c_1);
        double sinc = Math.sin(c_1);

        // Rotation matrix
        double[][] rotmat = new double[3][3];
        rotmat[0][0] = cosb * cosa;
        rotmat[0][1] = cosb * sina;
        rotmat[0][2] = -sinb;
        rotmat[1][0] = -cosc * sina + sinc * sinb * cosa;
        rotmat[1][1] = cosc * cosa + sinc * sinb * sina;
        rotmat[1][2] = sinc * cosb;
        rotmat[2][0] = sinc * sina + cosc * sinb * cosa;
        rotmat[2][1] = -sinc * cosa + cosc * sinb * sina;
        rotmat[2][2] = cosc * cosb;

        // rotred_matrix = inv(rotmat) * redmat;
        double[][] rotmatInv = invert3x3(rotmat);
        double[][] rotred_matrix = multiply3x3(rotmatInv, redmat);

        return rotred_matrix;
    }

    // Multiply two 3x3 matrices
    private  double[][] multiply3x3(double[][] A, double[][] B) {
        double[][] C = new double[3][3];
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                for (int k = 0; k < 3; k++)
                    C[i][j] += A[i][k] * B[k][j];
        return C;
    }

    // Invert a 3x3 matrix
    private  double[][] invert3x3(double[][] m) {
        double[][] inv = new double[3][3];
        double det =
                m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1]) -
                m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0]) +
                m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]);
        if (Math.abs(det) < 1e-12) throw new RuntimeException("Matrix is singular");

        inv[0][0] = (m[1][1] * m[2][2] - m[1][2] * m[2][1]) / det;
        inv[0][1] = (m[0][2] * m[2][1] - m[0][1] * m[2][2]) / det;
        inv[0][2] = (m[0][1] * m[1][2] - m[0][2] * m[1][1]) / det;
        inv[1][0] = (m[1][2] * m[2][0] - m[1][0] * m[2][2]) / det;
        inv[1][1] = (m[0][0] * m[2][2] - m[0][2] * m[2][0]) / det;
        inv[1][2] = (m[0][2] * m[1][0] - m[0][0] * m[1][2]) / det;
        inv[2][0] = (m[1][0] * m[2][1] - m[1][1] * m[2][0]) / det;
        inv[2][1] = (m[0][1] * m[2][0] - m[0][0] * m[2][1]) / det;
        inv[2][2] = (m[0][0] * m[1][1] - m[0][1] * m[1][0]) / det;
        return inv;
    }
  
    /**
     * Calculate the right-hand side member of the kriging system
     *
     * This program uses the following subroutine:
     *     CovarianceModel.cova : compute covariance values for reduced distances
     *
     * @param model                nested variogram model (2D array)
     * @param coord                coordinate (double[3])
     * @param cc                   array of structure coefficients
     * @param b                    array of structure parameters
     * @param datacoord            data coordinates (n x 3 array)
     * @param modelRotationMatrix  3D array of rotation matrices (nst x 3 x 3)
     * @param maxorder             maximum order for drift monomials
     * @return                     k0 vector (right-hand side of kriging system)
     */
    public  double[][] setdual(
            double[][] model,
            double[] coord,
            double[] cc,
            double[] b,
            double[][] datacoord,
            double[][][] modelRotationMatrix,
            int maxorder
    ) {
        // If datacoord is empty, return 0
        if (datacoord == null || datacoord.length == 0) {
            double[][] A=new double[0][0];
            return A;
        }

        int nst = model.length; // number of basic structures
        int m0 = datacoord.length; // number of data
        double[] k0 = new double[m0];

        for (int i = 0; i < nst; i++) {
            // Calculation of matrix of reduced rotated distances
            double[][] R = modelRotationMatrix[i];
            double[][] ones = new double[m0][3];
            for (int j = 0; j < m0; j++) {
                for (int d = 0; d < 3; d++) {
                    ones[j][d] = coord[d];
                }
            }
            double[][] diff = new double[m0][3];
            for (int j = 0; j < m0; j++) {
                for (int d = 0; d < 3; d++) {
                    diff[j][d] = ones[j][d] - datacoord[j][d];
                }
            }
            double[][] hmat = new double[m0][3];
            for (int j = 0; j < m0; j++) {
                hmat[j] = matVecMul(R, diff[j]);
            }
            double[] h = new double[m0];
            for (int j = 0; j < m0; j++) {
                double sum = 0;
                for (int d = 0; d < 3; d++) {
                    sum += hmat[j][d] * hmat[j][d];
                }
                h[j] = Math.sqrt(sum);
            }

            // Evaluation of the current basic structure
//            double[] C = cova(model[i][0], h, b[i]);
            for (int j = 0; j < m0; j++) {
//                k0[j] += cc[i] * C[j];
            }
        }

        // Build drift monomials
        List<Double> fl0 = new ArrayList<>();
        for (int i1 = 0; i1 <= maxorder; i1++) {
            for (int i2 = 0; i2 <= maxorder - i1; i2++) {
                for (int i3 = 0; i3 <= maxorder - i1 - i2; i3++) {
                    fl0.add(Math.pow(coord[0], i1) * Math.pow(coord[1], i2) * Math.pow(coord[2], i3));
                }
            }
        }

        // Concatenate k0 and fl0
        double[][] result = new double[k0.length + fl0.size()][1];
        System.arraycopy(k0, 0, result, 0, k0.length);
        for (int i = 0; i < fl0.size(); i++) {
            result[k0.length + i][0] = fl0.get(i);
        }

        return result;
    }

    
    

 /**
     * Search for the data located near location "coord" according to the neighborhood parameters
     * (search_rotationmatrix, octant, ndata), using the superblock search strategy
     */
    public void search(
            double[][] datacoord,
            double[][] datavalue,
            double[] coord,
            double[][] search_rotationmatrix,
            int octant,
            int ndata,
            double[][] datacoordSel, 
            double[][] datavalueSel
//            ,
//            int nxsup, int nysup, int nzsup,
//            double xmnsup, double ymnsup, double zmnsup,
//            double xsizsup, double ysizsup, double zsizsup,
//            int[] ixsbtosr, int[] iysbtosr, int[] izsbtosr,
//            int[] nisb
    ) {
        // If datacoord is empty, return as is
        if (datacoord == null || datacoord.length == 0) {
            return;
        }

        // First selection of data according to super-block search
        int ix = Math.max(1, Math.min(nxsup, (int) Math.floor((coord[0] - xmnsup) / xsizsup + 1.5)));
        int iy = Math.max(1, Math.min(nysup, (int) Math.floor((coord[1] - ymnsup) / ysizsup + 1.5)));
        int iz = Math.max(1, Math.min(nzsup, (int) Math.floor((coord[2] - zmnsup) / zsizsup + 1.5)));

        // Indices of the acceptable super-blocks for searching the data
        List<Integer> indBlockList = new ArrayList<>();
        for (int i = 0; i < ixsbtosr.length; i++) {
            int iix = ix + ixsbtosr[i];
            int iiy = iy + iysbtosr[i];
            int iiz = iz + izsbtosr[i];
            if (iix >= 1 && iiy >= 1 && iiz >= 1 && iix <= nxsup && iiy <= nysup && iiz <= nzsup) {
                int indBlock = iix + (iiy - 1) * nxsup + (iiz - 1) * nxsup * nysup;
                indBlockList.add(indBlock);
            }
        }

        // Indices of acceptable data
        List<Integer> Ilist = new ArrayList<>();
        for (int indBlock : indBlockList) {
            int start = nisb[indBlock - 1] + 1; // -1 for zero-based index
            int finish = nisb[indBlock];
            for (int j = start; j <= finish; j++) {
                Ilist.add(j - 1); // -1 for zero-based index
            }
        }

        // Select the acceptable neighboring data
        datacoordSel = new double[Ilist.size()][3];
        datavalueSel = new double[Ilist.size()][datavalue[0].length];
        for (int i = 0; i < Ilist.size(); i++) {
            datacoordSel[i] = datacoord[Ilist.get(i)];
            datavalueSel[i] = datavalue[Ilist.get(i)];
        }

        // Second selection of data according to radius, angles and octant
        int n = datacoordSel.length;
        if (n == 0) {
            return;
        }

        // Compute the reduced distances between data and location to estimate
        double[][] deltacoord = new double[n][3];
        for (int i = 0; i < n; i++) {
            for (int d = 0; d < 3; d++) {
                deltacoord[i][d] = datacoordSel[i][d] - coord[d];
            }
        }
        double[][] deltacoordRot = new double[3][n];
        for (int i = 0; i < n; i++) {
            double[] rotated = matVecMul(search_rotationmatrix, deltacoord[i]);
            for (int d = 0; d < 3; d++) {
                deltacoordRot[d][i] = rotated[d];
            }
        }

        // Create flags to indicate the belonging to angular sectors
        int nsector;
        boolean[][] flag;
        if (octant == 0) {
            nsector = 1;
            flag = new boolean[1][n];
            Arrays.fill(flag[0], true);
        } else {
            nsector = 8;
            flag = new boolean[8][n];
            for (int i = 0; i < n; i++) {
                flag[0][i] = deltacoordRot[0][i] > 0 && deltacoordRot[1][i] > 0 && deltacoordRot[2][i] > 0;
                flag[1][i] = deltacoordRot[0][i] > 0 && deltacoordRot[1][i] > 0 && deltacoordRot[2][i] <= 0;
                flag[2][i] = deltacoordRot[0][i] > 0 && deltacoordRot[1][i] <= 0 && deltacoordRot[2][i] > 0;
                flag[3][i] = deltacoordRot[0][i] > 0 && deltacoordRot[1][i] <= 0 && deltacoordRot[2][i] <= 0;
                flag[4][i] = deltacoordRot[0][i] <= 0 && deltacoordRot[1][i] > 0 && deltacoordRot[2][i] > 0;
                flag[5][i] = deltacoordRot[0][i] <= 0 && deltacoordRot[1][i] > 0 && deltacoordRot[2][i] <= 0;
                flag[6][i] = deltacoordRot[0][i] <= 0 && deltacoordRot[1][i] <= 0 && deltacoordRot[2][i] > 0;
                flag[7][i] = deltacoordRot[0][i] <= 0 && deltacoordRot[1][i] <= 0 && deltacoordRot[2][i] <= 0;
            }
        }

        // Select the neighboring data
        List<Integer> Ifinal = new ArrayList<>();
        for (int i = 0; i < nsector; i++) {
            List<Integer> sectorIndices = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if (flag[i][j]) sectorIndices.add(j);
            }
            if (!sectorIndices.isEmpty()) {
                double[] squareddist = new double[sectorIndices.size()];
                for (int k = 0; k < sectorIndices.size(); k++) {
                    int idx = sectorIndices.get(k);
                    squareddist[k] = deltacoordRot[0][idx] * deltacoordRot[0][idx]
                                   + deltacoordRot[1][idx] * deltacoordRot[1][idx]
                                   + deltacoordRot[2][idx] * deltacoordRot[2][idx];
                }
                Integer[] sortedIdx = new Integer[sectorIndices.size()];
                for (int k = 0; k < sectorIndices.size(); k++) sortedIdx[k] = k;
                Arrays.sort(sortedIdx, (a, b) -> Double.compare(squareddist[a], squareddist[b]));
                List<Integer> sortedSector = new ArrayList<>();
                for (int k = 0; k < sectorIndices.size(); k++) {
                    if (squareddist[sortedIdx[k]] < 1) {
                        sortedSector.add(sectorIndices.get(sortedIdx[k]));
                    }
                }
                int nKeep = Math.min(ndata, sortedSector.size());
                for (int k = 0; k < nKeep; k++) {
                    Ifinal.add(sortedSector.get(k));
                }
            }
        }

        // Final selection
        double[][] datacoordFinal = new double[Ifinal.size()][3];
        double[][] datavalueFinal = new double[Ifinal.size()][datavalueSel[0].length];
        for (int i = 0; i < Ifinal.size(); i++) {
            datacoordFinal[i] = datacoordSel[Ifinal.get(i)];
            datavalueFinal[i] = datavalueSel[Ifinal.get(i)];
        }

        return;
    } 

    
      /**
     * Build template of super-blocks centered at the block containing the node to simulate
     *
     * @param nxsup   number of superblocks in x
     * @param xsizsup size of superblocks in x
     * @param nysup   number of superblocks in y
     * @param ysizsup size of superblocks in y
     * @param nzsup   number of superblocks in z
     * @param zsizsup size of superblocks in z
     * @param search_rotationmatrix 3x3 rotation matrix
     *      */
    public  void picksupr(
            int nxsup, double xsizsup,
            int nysup, double ysizsup,
            int nzsup, double zsizsup,
            double[][] search_rotationmatrix
    ) {
        // Main Loop over all possible super blocks
        List<Integer> ixsbtosr_list = new ArrayList<>();
        List<Integer> iysbtosr_list = new ArrayList<>();
        List<Integer> izsbtosr_list = new ArrayList<>();

        for (int i = -nxsup + 1; i <= nxsup - 1; i++) {
            for (int j = -nysup + 1; j <= nysup - 1; j++) {
                for (int k = -nzsup + 1; k <= nzsup - 1; k++) {
                    double xo = i * xsizsup;
                    double yo = j * ysizsup;
                    double zo = k * zsizsup;
                    double[] coord = {xo, yo, zo};

                    // Calculate the closest distance between the corners of the super block and the block at the origin
                    double[][] corners = new double[27][3];
                    int idx = 0;
                    for (int dx_local = -1; dx_local <= 1; dx_local++) {
                        for (int dy_local = -1; dy_local <= 1; dy_local++) {
                            for (int dz_local = -1; dz_local <= 1; dz_local++) {
                                corners[idx][0] = coord[0] + dx_local * xsizsup;
                                corners[idx][1] = coord[1] + dy_local * ysizsup;
                                corners[idx][2] = coord[2] + dz_local * zsizsup;
                                idx++;
                            }
                        }
                    }

                    // Rotate all corners
                    double[][] rotated = new double[27][3];
                    for (int m = 0; m < 27; m++) {
                        rotated[m] = matVecMul(search_rotationmatrix, corners[m]);
                    }

                    // Compute squared distances from origin
                    double minDist = Double.POSITIVE_INFINITY;
                    for (int m = 0; m < 27; m++) {
                        double dist2 = rotated[m][0] * rotated[m][0] +
                                       rotated[m][1] * rotated[m][1] +
                                       rotated[m][2] * rotated[m][2];
                        if (dist2 < minDist) minDist = dist2;
                    }

                    // Keep this super block if it is close enough
                    if (minDist < 1.0) {
                        ixsbtosr_list.add(i);
                        iysbtosr_list.add(j);
                        izsbtosr_list.add(k);
                    }
                }
            }
        }
        // Convert lists to arrays
        ixsbtosr = ixsbtosr_list.stream().mapToInt(Integer::intValue).toArray();
        iysbtosr = iysbtosr_list.stream().mapToInt(Integer::intValue).toArray();
        izsbtosr = izsbtosr_list.stream().mapToInt(Integer::intValue).toArray();

    }

        
    /**
     * Compute kriging weights at locations "coord"
     *
     * This program uses the following subroutine:
     *     CovarianceModel.cova : compute covariance values for reduced distances
     */
    public  double[][] krige(
            double[][] datacoord,
            double[][] coord,
            double[][] model,
            double[] cc,
            double[] b,
            double nugget,
            double[][][] modelRotationMatrix,
            int maxorder
    ) {
        int n = datacoord.length;      // number of data
        int p = coord.length;          // number of points to estimate
        int nst = model.length;        // number of nested structures

        int j = (int) Math.floor(gamma(maxorder + 4) / gamma(maxorder + 1 + 1e-12) / 6 + 0.1); // number of drift monomials
        if (j > n) {
            System.out.println();
            System.out.println("ERROR - Not enough data found in moving neighborhood. Conditioning kriging system is singular");
            System.out.println("        You should increase the search radius or the number of data per octant.");
            System.out.println();
            return null;
        }

        // Calculation of the left covariance matrix K and right covariance matrix K0
        double[][] x = concatRows(datacoord, coord); // coordinates of data + locations to estimate
        int nAll = n + p;
        double[][] k = new double[n][nAll];

        for (int i = 0; i < nst; i++) {
            double[][] R = modelRotationMatrix[i];
            double[][] t = multiply(x, R);
            double[][] tt = multiply(t, transpose(t));
            double[][] h = new double[nAll][nAll];
            double[] diag = new double[nAll];
            for (int d = 0; d < nAll; d++) diag[d] = tt[d][d];
            for (int r = 0; r < nAll; r++) {
                for (int c = 0; c < nAll; c++) {
                    double val = -2 * tt[r][c] + diag[r] + diag[c];
                    h[r][c] = Math.sqrt(Math.max(0, val));
                }
            }
            double[][] hSub = new double[n][nAll];
            for (int r = 0; r < n; r++)
                System.arraycopy(h[r], 0, hSub[r], 0, nAll);

   //         double[][] C = cova(model[i][0], hSub, b[i]);
            for (int r = 0; r < n; r++){
                for (int c = 0; c < nAll; c++){
 //                   k[r][c] += cc[i] * C[r][c];
                }
            }
        }

        // k0 = k(:,n+1:n+p); k = k(:,1:n);
        double[][] k0 = new double[n][p];
        for (int r = 0; r < n; r++)
            System.arraycopy(k[r], n, k0[r], 0, p);

        double[][] kLeft = new double[n][n];
        for (int r = 0; r < n; r++)
            System.arraycopy(k[r], 0, kLeft[r], 0, n);

        // k = k + nugget*eye(n)
        for (int i = 0; i < n; i++)
            kLeft[i][i] += nugget;

        // Build drift monomials
        double[][] fl = buildDriftBasis(datacoord, maxorder);
        double[][] fl0 = buildDriftBasis(coord, maxorder);

        // Build extended kriging matrices
        double[][] kExt = new double[n + j][n + j];
        double[][] k0Ext = new double[n + j][p];

        // Fill kExt
        for (int r = 0; r < n; r++) {
            System.arraycopy(kLeft[r], 0, kExt[r], 0, n);
            System.arraycopy(fl[r], 0, kExt[r], n, j);
        }
        for (int r = 0; r < j; r++) {
            for (int c = 0; c < n; c++) {
                kExt[n + r][c] = fl[c][r];
            }
        }
        // Lower-right block is zeros (already initialized)

        // Fill k0Ext
        for (int r = 0; r < n; r++)
            System.arraycopy(k0[r], 0, k0Ext[r], 0, p);
        for (int r = 0; r < j; r++)
            System.arraycopy(fl0[r], 0, k0Ext[n + r], 0, p);

        // Solve the kriging system
        double[][] weightsFull = solveLinearSystem(kExt, k0Ext);
        // Return only the weights for the data (first n rows)
        double[][] weights = new double[n][p];
        for (int r = 0; r < n; r++)
            System.arraycopy(weightsFull[r], 0, weights[r], 0, p);

        return weights;
    }

    // Helper: concatenate two 2D arrays vertically
    private  double[][] concatRows(double[][] A, double[][] B) {
        double[][] result = new double[A.length + B.length][A[0].length];
        for (int i = 0; i < A.length; i++)
            System.arraycopy(A[i], 0, result[i], 0, A[0].length);
        for (int i = 0; i < B.length; i++)
            System.arraycopy(B[i], 0, result[A.length + i], 0, B[0].length);
        return result;
    }

    

    // Helper: build drift basis (monomials)
   

    // Helper: gamma function (use Apache Commons Math or similar in production)
    private  double gamma(double x) {
        // Use a library for production code!
        return org.apache.commons.math3.special.Gamma.gamma(x);
    }
     private  double gammaln(double x) {
        // Use a library for production code!
        return Math.log(org.apache.commons.math3.special.Gamma.gamma(x));
    }
    private  double[][] gamma(double[][] A) {
        // Use a library for production code!
       int m = A.length, n = A[0].length;
        double[][] results=new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                results[i][j]=gamma(A[i][j]);
        return results;
    }
    public double [][] betarnd_matlab(double alpha,double beta, int rows,int cols)
    {
        BetaDistribution betaDist = new BetaDistribution(alpha, beta);
        double[][] t = new double[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                t[r][c] = betaDist.sample();
            }
        }
        return t;
    }
    public double[][] gamrnd_matlab(double shape,double scale, int rows, int cols) {
        double[][] result = new double[rows][cols];
        GammaDistribution gamma = new GammaDistribution(shape, scale);
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result[i][j] = gamma.sample();
            }
        }
        return result;
    }
     public double gamrnd_matlab(double shape,double scale) {
        
        GammaDistribution gamma = new GammaDistribution(shape, scale);
        
        return gamma.sample();
    }
    public double[][] ones_matlab(int rows,int cols)
    {
        double[][] results=new double[rows][cols];
        for(int i=0;i<rows;i++){
            for(int j=0;j<cols;j++){
                results[i][j]=1.0;
            }
        }
        return results;
    }
    public double[][] zeros_matlab(int rows,int cols)
    {
        double[][] results=new double[rows][cols];
        for(int i=0;i<rows;i++){
            for(int j=0;j<cols;j++){
                results[i][j]=0.0;
            }
        }
        return results;
    }

    // Helper: solve linear system (use a library like EJML, JAMA, or Apache Commons Math)
    private  double[][] solveLinearSystem(double[][] A, double[][] B) {
        // Placeholder: use a real linear solver in production!
        throw new UnsupportedOperationException("Linear system solver not implemented");
    }
    /**
     * Non conditional simulation by the turning bands method
     * Main routine for program tbsim (simulation along the lines)
     */
    public  double[][] tbmain(
        double[][] coord,
        double[][] model,
        double[] sigma,
        int[] nlines,
        int nrealiz,
        int[][] seed,
        double[][][] all_lines,
        double[][] all_offset,
        double[][][] all_r,
        double[][][] all_phi,
        double[][][] all_theta,
        int[][] valid_lines
    )
    {
        int nst = model.length;
        int m = coord.length;
        double[][] simu = new double[m][nrealiz];

        for (int i = 0; i < nst; i++) {
            double modelType = model[i][0];
            for (int k = 0; k < nrealiz; k++) {
                int start = k * nlines[i];
                int end = (k + 1) * nlines[i];
                double[][] lines=slice(all_lines, i,start, end);//check
                int[] valid = getValidIndices(getColumn(valid_lines, i), start, end);
                int nbvalid = valid.length;
                double[][] x = multiply(coord, transpose(lines));//140x1000
                double[] mySlice=slice(all_offset,i, start, end);
                double[][] mySlice_t=transpose(mySlice);
                double[][] offset = multiply(ones_matlab(m,1),mySlice_t);
                double[][] x_meno_offset=subtract(x, offset,0);
                double[][] intervalNumber = floor(x_meno_offset, 1);
                double min=minMatrix(intervalNumber);
                double max=maxMatrix(intervalNumber);
                double[][] position= subtract(subtract(x, offset,0), intervalNumber, 0.5);
                int[] state = seed[k * nst + i];
                if (modelType < 4.5 || modelType == 9) {
                   // Spherical, exponential, gamma, stable (b<1) and K-Bessel (b<0.5) models
                    for (int j = 0; j < nbvalid; j++) {
                        int lineIdx = valid[j] - start;
                    //setRandomSeed(state[lineIdx]);
                        int minnum=(int)minColumn(intervalNumber, lineIdx);
                        int maxnum = (int)maxColumn(intervalNumber, lineIdx);
                        
                        double[] slope = generateSlope(sigma[i], maxnum,state[j]);//portare dentro slope seed!!
                        
                        for (int row = 0; row < m; row++) {
                            int idx = (int)intervalNumber[row][lineIdx]-1;
                            if(idx<0||idx>=slope.length){
                                scriviMatriceSuFile(all_offset,"all_offset.txt");
                                scriviMatriceSuFile(offset,"offset.txt");
                                scriviMatriceSuFile(x_meno_offset,"all_offset.txt");
                                int erroreqiu=0;
                            }
                            simu[row][k] += slope[idx] * position[row][lineIdx];
                        }
                        int pippo=0;
                    }
                    int pippo=0;   
                } else if (modelType == 5) {
                    // Cubic model
                    for (int j = 0; j < nbvalid; j++) {
                        int lineIdx = valid[j] - start;
                        
                        int maxnum =(int) max(intervalNumber, lineIdx);
                        double[] slope = generateSlope(sigma[i], maxnum,0);
                        for (int row = 0; row < m; row++) {
                            int idx = (int)intervalNumber[row][lineIdx] - 1;
                            double pos = position[row][lineIdx];
                            simu[row][k] += slope[idx] * (0.25 * pos - Math.pow(pos, 3));
                        }
                    }

                } else if (modelType < 12) {
               
//                    % Stable (b>1), Gaussian, cardinal sine, Bessel J, Bessel K (b>0.5), 
//                    % generalized Cauchy and exponential sine models

//                    % Loop over the realizations
//                    %---------------------------
//                    % Project the points to simulate over the lines of the i-th nested structure
//                    %---------------------------------------------------------------------------
//      
//                    index = [(k-1)*nlines(i)+1:k*nlines(i)];
//                    lines = all_lines(index,:,i);
//                    x = coord*lines';    
//                    r = all_r(1:nlines(i),k,i) * ones(1,m);
//                    phi = all_phi(1:nlines(i),k,i) * ones(1,m);
//                    simu(:,k) = simu(:,k) + sigma(i)*sum(cos(r.*x'+phi))';

                    double[][] all_r_slice=slice3D_2D(all_r,i);
                    double[][] all_phi_slice=slice3D_2D(all_phi,i);
                    double[][] r=multiply(all_r_slice,ones_matlab(1,m));
                    double[][] phi=multiply(all_phi_slice,ones_matlab(1,m));
                    double[][] r_multiply_xt=elementWiseMultiply(r,transpose(x));
                    double[][] cos_rxt_phi=matrix_cos(matrix_add(r_multiply_xt,phi));
                    double[][] sum=matrix_sum_col(cos_rxt_phi);
                    double[][] sumt=transpose(sum);
                    double[][] sigma_sum=multiply_scalar(sumt,sigma[i]);
                    for (int row = 0; row < sigma_sum.length; row++) {
                        //simu[row][k] += sigma(i)*sum(cos(r.*x'+phi))';
                        simu[row][k]+=sigma_sum[row][0];
                    }
                } else if (modelType == 12) {
//    LINEAR MODEL
//    % Loop over the realizations
//    %---------------------------
//    for k = 1:nrealiz
//      index = [(k-1)*nlines(i)+1:k*nlines(i)];   --->>>>>>Already computed!!!
//      lines = all_lines(index,:,i);              --->>>>>>Already computed!!!
//      % Project the points to simulate over the lines of the i-th nested structure
//      %---------------------------------------------------------------------------
//      x = coord*lines';                          --->>>>>>Already computed!!!
//      offset = ones(m,1)*all_offset(index,i)';   --->>>>>>Already computed!!!
//      interval_number = floor(x-offset) + 1;     --->>>>>>Already computed!!!
//      state = seed((k-1)*nst+i,1:nlines(i));     --->>>>>>Already computed!!!
        
//      % Loop over the lines
//      %--------------------
//      for j = 1:nlines(i)
//        % Simulate the values by a partition method
//        %------------------------------------------
//        randn('state',state(j));
//        maxnum = max(interval_number(:,j));
//        stairs = sigma(i)*cumsum(2*(randn(maxnum,1)>0)-1);                      
//        simu(:,k) = simu(:,k) + stairs(interval_number(:,j));
//      end
//    end
                    for (int j = 0; j < nlines[i]; j++) {
                        int maxnum = (int)max(intervalNumber, j);
                        double[] stairs = generateStairs(sigma[i], maxnum,state[j]);
                        for (int row = 0; row < m; row++) {
                            int idx = (int)intervalNumber[row][j] - 1;
                            simu[row][k] += stairs[idx];
                        }
                    }

                } else if (modelType == 13) {
                    // Power model (b <= 1)
//    % Loop over the realizations
//    %---------------------------
//    for k = 1:nrealiz
//      index = [(k-1)*nlines(i)+1:k*nlines(i)]; --->>>>>>Already computed!!!
//      lines = all_lines(index,:,i);            --->>>>>>Already computed!!!
//      % Project the points to simulate over the lines of the i-th nested structure
//      %---------------------------------------------------------------------------
//      x = coord*lines';                        --->>>>>>Already computed!!!
//      offset = ones(m,1)*all_offset(index,i)'; --->>>>>>Already computed!!!
//      interval_number = floor(x-offset) + 1;   --->>>>>>Already computed!!!
//      state = seed((k-1)*nst+i,1:nlines(i));   --->>>>>>Already computed!!!
//      % Loop over the lines
//      %--------------------
//      for j = 1:nlines(i)
//        % Simulate the values by a partition method
//        %------------------------------------------
//        randn('state',state(j));
//        maxnum = max(interval_number(:,j));            
//        value = sigma(i)*randn(maxnum,1);
//        simu(:,k) = simu(:,k) + value(interval_number(:,j));
//      end
//    end

                    for (int j = 0; j < nlines[i]; j++) {
                        RANDNgenerator = new MersenneTwister(state[j]);
                        RANDNnormal = new NormalDistribution(RANDNgenerator, 0.0, 1.0);
                        int maxnum = (int)max(intervalNumber, j);
                        double[][] value = multiply_scalar(randn_matlab(maxnum,1),sigma[i]);
                        for (int row = 0; row < m; row++) {
                            int idx = (int)intervalNumber[row][j] - 1;
                            simu[row][k] += value[idx][0];
                        }
                    }

                } else if (modelType == 13.1) {
//    % Loop over the realizations
//    %---------------------------
//    for k = 1:nrealiz
//      % Project the points to simulate over the lines of the i-th nested structure
//      %---------------------------------------------------------------------------
//      index = [(k-1)*nlines(i)+1:k*nlines(i)];                --->>>>>>Already computed!!!
//      lines = all_lines(index,:,i);                           --->>>>>>Already computed!!!
//      x = coord*lines';                                       --->>>>>>Already computed!!!
//      % Simulate the values by a monomial
//      %----------------------------------
//      x = x.^all_phi(1,1,i);
        x=matrix_pow(x,all_phi[0][0][i]); //140x1000
//      r = all_r(1:nlines(i),k,i) * ones(1,m);
        double[][] r=multiply(slice3D_2D(all_r,i),ones_matlab(1,m));//1000x140
        double[][] rxt=elementWiseMultiply(r,transpose(x));
        double[][] sum_rxt=matrix_sum_col(rxt);
        double[][] sum_rxt_t=transpose(sum_rxt);
        for (int row = 0; row < m; row++) {
            simu[row][k] += sigma[i]*sum_rxt_t[row][0];
        }
//      simu(:,k) = simu(:,k) + sigma(i)*sum(r.*x')';
        
//    end

                } else if (modelType >= 13.2) {
//    % Loop over the realizations
//    %---------------------------
//    for k = 1:nrealiz
//      % Project the points to simulate over the lines of the i-th nested structure
//      %---------------------------------------------------------------------------
//      index = [(k-1)*nlines(i)+1:k*nlines(i)];         --->>>>>>Already computed!!!
//      lines = all_lines(index,:,i);                    --->>>>>>Already computed!!!
//      x = coord*lines';    
//      % Simulate the values by a continuous spectral method
//      %----------------------------------------------------
//      r = all_r(1:nlines(i),k,i) * ones(1,m);
        double[][] r=multiply(slice3D_2D(all_r,i),ones_matlab(1,m));//1000x140
//      phi = all_phi(1:nlines(i),k,i) * ones(1,m);
        double[][] phi1=slice3D_2D(all_phi,i);
        double[][] phi=multiply(getColumn(phi1,k),ones_matlab(1,m));
        double[][] theta1=slice3D_2D(all_theta,i);
 //     theta = all_theta(1:nlines(i),k,i) * ones(1,m);
        double[][] theta=multiply(getColumn(theta1,k),ones_matlab(1,m));
        double[][] r_multiply_xt=elementWiseMultiply(r,transpose(x));
        double[][] cos_rxt_phi=matrix_cos(matrix_add(r_multiply_xt,phi));
        double[][] theta_cos=elementWiseMultiply(theta,cos_rxt_phi);
        double[][] sum=matrix_sum_col(theta_cos);
        double[][] sumt=transpose(sum);
        double[][] sigma_sum=multiply_scalar(sumt,sigma[i]);
//        simu(:,k) = simu(:,k) + sigma(i)* sum( theta.*cos(r.*x'+phi)  )';
        for (int row = 0; row < sigma_sum.length; row++) {
            simu[row][k]+=sigma_sum[row][0];
        }
//      
//    end
             }
            }
        }
        return simu;
    }

public int[][] readMatrix2D_int(String filename) throws IOException {
    List<int[]> rows = new ArrayList<>();
    try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] tokens = line.trim().split("\t|,|\\s+"); // supporta tab, virgole o spazi
            int[] row = new int[tokens.length];
            for (int i = 0; i < tokens.length; i++) {
                row[i] = Integer.parseInt(tokens[i]);
            }
            rows.add(row);
        }
    }
    return rows.toArray(new int[0][]);
}
public double[][] readMatrix2D_double(String filename) throws IOException {
    List<double[]> rows = new ArrayList<>();
    try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] tokens = line.trim().split("\t|,|\\s+"); // supporta tab, virgole o spazi
            double[] row = new double[tokens.length];
            for (int i = 0; i < tokens.length; i++) {
                row[i] = Double.parseDouble(tokens[i]);
            }
            rows.add(row);
        }
    }
    return rows.toArray(new double[0][]);
}

/**
 * Reads a text file containing numeric data and returns both:
 * - nscore: full matrix with all columns
 * - datacoord: matrix with the first 3 columns
 *
 * Lines starting with '#' are treated as comments and ignored.
 * Throws an exception if any line has fewer than 3 columns.
 *
 * @param inputFile Path to the input file
 * @return Map<String, double[][]> with keys "nscore" and "datacoord"
 * @throws IOException if file reading fails
 */
private Map<String, double[][]> readMatrix(String inputFile) throws IOException {
    List<double[]> nscoreList = new ArrayList<>();
    //List<double[]> datacoordList = new ArrayList<>();

    try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue; // Skip comments and empty lines
            }

            String[] parts = line.split("\\s+");
//            if (parts.length < 3) {
//                throw new IllegalArgumentException("Error: line has fewer than 3 columns -> " + line);
//            }

            // Full row
            double[] fullRow = new double[parts.length];
            for (int i = 0; i < parts.length; i++) {
                fullRow[i] = Double.parseDouble(parts[i]);
            }
            nscoreList.add(fullRow);

//            // First 3 columns
//            double[] firstThree = new double[3];
//            for (int i = 0; i < 3; i++) {
//                firstThree[i] = fullRow[i];
//            }
//            datacoordList.add(firstThree);
        }
    }

    // Convert lists to arrays
    double[][] nscore1 = new double[nscoreList.size()][];
    for (int i = 0; i < nscoreList.size(); i++) {
        nscore1[i] = nscoreList.get(i);
    }

//    double[][] datacoord1 = new double[datacoordList.size()][3];
//    for (int i = 0; i < datacoordList.size(); i++) {
//        datacoord1[i] = datacoordList.get(i);
//    }

    // Return both matrices in a map
    Map<String, double[][]> result = new HashMap<>();
    result.put("nscore", nscore1);
//    result.put("datacoord", datacoord1);

    return result;
}

public void scriviMatriceSuFile(double[][] matrice, String percorsoFile) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(percorsoFile))) {
            for (double[] riga : matrice) {
                for (int i = 0; i < riga.length; i++) {
                    writer.write(Double.toString(riga[i]));
                    if (i < riga.length - 1) {
                        writer.write(" ");
                    }
                }
                writer.newLine(); // Vai a capo dopo ogni riga
            }
        } catch (IOException e) {
            System.err.println("Errore durante la scrittura del file: " + e.getMessage());
        }
    }

/**
 * Copy the Matrix B[][] in to the matrix A[][][] at the sliceIndex
 * @param B Matrix B[][]
 * @param A MATRIX A[][][] (output)
 * @param sliceIndex the position n which B is copied in A
 */
public void copyToSlice(double[][] B, double[][][] A, int sliceIndex)
{
    for (int i = 0; i < B.length; i++) {
        for (int j = 0; j < B[i].length; j++) {
            A[i][j][sliceIndex] = B[i][j];
        }
    }
}
    // Slice a 3D array from start to end (exclusive)
    public  double[][] slice(double[][][] array,int i, int start, int end) {
        double [][] matrix=new double[end-start][3];
        for(int j=0;j<end-start;j++)
            for(int k=0;k<3;k++){
            {
                matrix[j][k]=array[j+start][k][i];
            }
        }
        return matrix;
    }
    public  double[][] slice3D_2D(double[][][] matrix3D,int sliceIndex) {
        int rows=matrix3D.length;
        int cols=matrix3D[0].length;
        int slices=matrix3D[0][0].length;
        double [][] matrix2D=new double[rows][cols];
        for(int i_row=0;i_row<rows;i_row++)
            for(int j_col=0;j_col<cols;j_col++){
            {
                matrix2D[i_row][j_col]=matrix3D[i_row][j_col][sliceIndex];
            }
        }
        return matrix2D;
    }
// Slice a 2D array from start to end (exclusive)
    public  double[] slice(double[][] array,int i, int start, int end) {
        double [] matrix=new double[end-start];
        for(int j=0;j<end-start;j++)
        { 
                matrix[j]=array[j+start][i];
            
        }
        return matrix;
    }
    
    // Subtract two matrices and add scalar offset
    public  double[][] subtract(double[][] A, double[][] B, double offset) {
        int rows = A.length, cols = A[0].length;
        double[][] result = new double[rows][cols];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                result[i][j] = A[i][j] - B[i][j] + offset;
        return result;
    }
    public  double[][] matrix_sum_col(double[][] A) {
        int rows = A.length, cols = A[0].length;
        double[][] result = new double[1][cols];
        for (int j = 0; j < cols; j++)
            for (int i = 0; i < rows; i++)
                result[0][j] += A[i][j];
        return result;
    }
    public  double[][] matrix_ordering(double[][] A, int[] I) {
        int rows = A.length, cols = A[0].length;
        double[][] result = new double[rows][cols];
        for (int j = 0; j < cols; j++)
            for (int i = 0; i < rows; i++)
                result[i][j] = A[I[i]][j];
        return result;
    }
    public  double[] matrix_ordering(double[] A, int[] I) {
        int rows = A.length;
        double[] result = new double[rows];
        for (int i = 0; i < rows; i++)
             result[i] = A[I[i]];
        return result;
    }
    public double[][] matrix_reshape(double[][] simu,int ng,int  newCols)
    {
        int rows=simu.length;
        int cols=simu[0].length;
        // Nuove dimensioni
        int newRows = ng; // 25
        
        double[][] reshaped = new double[newRows][newCols];

        // Riempimento colonna per colonna (come MATLAB)
        int index = 0;
        for (int j = 0; j < cols; j++) {
            for (int i = 0; i < rows; i++) {
                int newRow = index % newRows;
                int newCol = index / newRows;
                reshaped[newRow][newCol] = simu[i][j];
                index++;
            }
        }
        return reshaped;
    }
   public double[][] matrix_mean_cols(double[][] A)
   {
       int rows=A.length;
       int cols=A[0].length;
       
// Calcolo della media per colonna
        double[][] meanCols = new double[1][cols];
        for (int j = 0; j < cols; j++) {
            double sum = 0;
            for (int i = 0; i < rows; i++) {
                sum += A[i][j];
            }
            meanCols[0][j] = sum / rows;
        }
        return meanCols;
   }
public  int[][] subtract(int[][] A, int[][] B, int offset) {
        int rows = A.length, cols = A[0].length;
        int[][] result = new int[rows][cols];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                result[i][j] = A[i][j] - B[i][j] + offset;
        return result;
    }
    // Floor operation and convert to integer
    public  double[][] floor(double[][] matrix, double offset) {
        int rows = matrix.length, cols = matrix[0].length;
        double[][] result = new double[rows][cols];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                result[i][j] =  Math.floor(matrix[i][j])+offset;
                //result[i][j] =(int)matrix[i][j]+offset;
        return result;
    }
public  double[][] ceil(double[][] matrix, double offset) {
        int rows = matrix.length, cols = matrix[0].length;
        double[][] result = new double[rows][cols];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                result[i][j] =  Math.ceil(matrix[i][j])+offset;
                //result[i][j] =(int)matrix[i][j]+offset;
        return result;
    }
    // Repeat a row vector into a matrix with m rows
    public  double[][] repeatRow(double[] row, int m) {
        int cols = row.length;
        double[][] result = new double[m][cols];
        for (int i = 0; i < m; i++)
            System.arraycopy(row, 0, result[i], 0, cols);
        return result;
    }

    // Repeat a column vector into a matrix with m columns
    public  double[][] repeatColumn(double[] column, int m) {
        int rows = column.length;
        double[][] result = new double[rows][m];
        for (int i = 0; i < rows; i++)
            Arrays.fill(result[i], column[i]);
        return result;
    }

   
    // Generate slope values for partition method
    public  double[] generateSlope(double sigma, int size, int state) {
        double[] slope = new double[size];
        Random rand = new Random(state);
        for (int i = 0; i < size; i++) {
            slope[i] = sigma * (rand.nextBoolean() ? 1 : -1);
        }
        return slope;
    }
    public double[] generateStairs(double sigma_i, int maxnum,int state) {
    RandomGenerator randn1 = new MersenneTwister(state);
    NormalDistribution RANDNnormal1 = new NormalDistribution(randn1, 0.0, 1.0);
    double[][] randn = new double [maxnum][1]; 
    for(int i=0;i<maxnum;i++)randn[i][0]=RANDNnormal1.sample();
    int[] steps = new int[maxnum];
    double[] stairs = new double[maxnum];

    // Genera passi ±1
    for (int j = 0; j < maxnum; j++) {
        steps[j] = (randn[j][0] > 0) ? 1 : -1;
    }

    // Calcola somma cumulativa
    stairs[0] = 2.0*sigma_i * steps[0];
    for (int j = 1; j < maxnum; j++) {
        stairs[j] = stairs[j - 1] + 2.0*sigma_i * steps[j];
    }

    return stairs;
}

    // Generate cumulative sum for linear model
    public  double[] cumulativeSum(double sigma, int size) {
        double[] steps = new double[size];
        Random rand = new Random();
        steps[0] = sigma * (rand.nextBoolean() ? 1 : -1);
        for (int i = 1; i < size; i++) {
            steps[i] = steps[i - 1] + sigma * (rand.nextBoolean() ? 1 : -1);
        }
        return steps;
    }

    // Generate random values for power model
    public  double[] generateRandomValues(double sigma, int size) {
        double[] values = new double[size];
        Random rand = new Random();
        for (int i = 0; i < size; i++) {
            values[i] = sigma * rand.nextGaussian();
        }
        return values;
    }

    // Get valid indices from a boolean array
    public  int[] getValidIndices(int[] validArray, int start, int end) {
        List<Integer> valid = new ArrayList<>();
        for (int i = start; i < end; i++) {
            if (validArray[i] > 0) valid.add(i);
        }
        return valid.stream().mapToInt(Integer::intValue).toArray();
    }

    public int[] getColumn(int[][] A, int colIndex) {
    int[] B = new int[A.length];
    for (int i = 0; i < A.length; i++) B[i] = A[i][colIndex];
    return B;
}
    public double[][] getColumn(double[][] A, int colIndex) {
    double[][] B = new double[A.length][1];
    for (int i = 0; i < A.length; i++) B[i][0] = A[i][colIndex];
    return B;
}
    public double[] getColumn1(double[][] A, int colIndex) {
    double[] B = new double[A.length];
    for (int i = 0; i < A.length; i++) B[i] = A[i][colIndex];
    return B;
}
    // Get max value from a column in a 2D array
    public  int max(int[][] matrix, int colIndex) {
        int maxVal = Integer.MIN_VALUE;
        for (int[] row : matrix) {
            if (row[colIndex] > maxVal) maxVal = row[colIndex];
        }
        return maxVal;
    }
    public  double max(double[][] matrix, int colIndex) {
        double maxVal = -Double.MIN_VALUE;
        for (double[] row : matrix) {
            if (row[colIndex] > maxVal) maxVal = row[colIndex];
        }
        return maxVal;
    }
    public  double maxMatrix(double[][] matrix) {
        double maxVal = matrix[0][0];
        int rows=matrix.length;
        int cols=matrix[0].length;
        for(int i=0;i<rows;i++){
            for(int j=0;j<cols;j++)
            {
                if (matrix[i][j] > maxVal) maxVal = matrix[i][j];
            }
        }
        return maxVal;
    }
    public  double minMatrix(double[][] matrix) {
        double minVal = matrix[0][0];
        int rows=matrix.length;
        int cols=matrix[0].length;
        for(int i=0;i<rows;i++){
            for(int j=0;j<cols;j++)
            {
                if (matrix[i][j] < minVal) minVal = matrix[i][j];
            }
        }
        return minVal;
    }
    
public void ParameterWriteToFile(String filename) {
    int commentColumn = 50;
            try (FileWriter writer = new FileWriter(filename)) {
            writer.write("                  Parameters for TBSIM\n");
            writer.write("                  ********************");
            writer.write("\n");
            writer.write("\n");
            writer.write("START OF PARAMETERS:\n");
            // Simulation type
            writer.write(formatLine((scattered ? "1" : "0"), "type of simulation: 0=gridded; 1=scattered",commentColumn));
            writer.write(formatLine(fileWithCoordinates, "file with coordinates",commentColumn));
            writer.write(formatLine(coord_colx + " " + coord_coly + " " + coord_colz , "coordinate columns",commentColumn));
            writer.write(formatLine(x0 + " " + y0 + " " + z0 ,"origin coordinates",commentColumn));

            // Grid dimensions
            writer.write(formatLine(nx + " " + ny + " " + nz ,"grid size",commentColumn));
            writer.write(formatLine(dx + " " + dy + " " + dz ,"cell size",commentColumn));
            writer.write(formatLine(nd[0] + " " + nd[1] + " " + nd[2] ,"block discretization",commentColumn));

            // Conditioning data
            writer.write(formatLine(fileWith_nscore_transorm ,"conditioning data file",commentColumn));
            writer.write(formatLine(nst_coord_colx + " " + nst_coord_coly + " " + nst_coord_colz ,"coordinate columns",commentColumn));
            writer.write(formatLine(Integer.toString(yvariable_col) ,"column for Gaussian data",commentColumn));
            writer.write(formatLine(limits[0] + " " + limits[1] ,"trimming limits",commentColumn));
            writer.write(formatLine("nscore.trn","transformation table file",commentColumn));
            writer.write(formatLine(zmin + " " + zmax ,"min and max values",commentColumn));
            writer.write(formatLine(tail[0] + " " + tail[1] ,"tail extrapolation parameters",commentColumn));

            // Model parameters
            writer.write(formatLine(model.length + " " + nugget ,"number of structures and nugget",commentColumn));
            for (int i = 0; i < model.length; i++) {
                writer.write(formatLine((int)model[i][0] + " " + cc[i] + " " +
                             model[i][1] + " " + model[i][2] + " " + model[i][3] + " " +
                             model[i][4] + " " + model[i][5] + " " + model[i][6] + " " +
                             b[i] + " " + nlines[i] ,"structure " + (i + 1) ,commentColumn));
            }

            // Simulation settings
            writer.write(formatLine(Integer.toString(nrealiz) ,"number of realizations",commentColumn));
            writer.write(formatLine(Integer.toString(seed) ,"random seed",commentColumn));
            writer.write(formatLine(radius[0] + " " + radius[1] + " " + radius[2] ,"search radii",commentColumn));
            writer.write(formatLine(angles[0] + " " + angles[1] + " " + angles[2] ,"search angles",commentColumn));
            writer.write(formatLine(Integer.toString(octant) ,"divide in octants",commentColumn));
            writer.write(formatLine(Integer.toString(ndata) ,"number of data",commentColumn));

            // Output
            writer.write(formatLine(output_filename ,"output file name",commentColumn));
            writer.write(formatLine(Integer.toString(nbdecimal) ,"number of decimals",commentColumn));
            writer.write(formatLine(Integer.toString(header) ,"header flag",commentColumn));
            writer.write(formatLine(Integer.toString(ntok) ,"maximum number of locations to simulate simultaneously",commentColumn));

            writer.write("\n");
            writer.write("Available model types:\n");
            writer.write("        1: spherical\n");
            writer.write("        2: exponential\n");
            writer.write("        3: gamma (parameter b > 0)\n");
            writer.write("        4: stable (parameter b < 2)\n");
            writer.write("        5: cubic\n");
            writer.write("        6: Gaussian\n");
            writer.write("        7: cardinal sine\n");
            writer.write("        8: J-Bessel (parameter b > 0.5)\n");
            writer.write("        9: K-Bessel (parameter b > 0)\n");
            writer.write("       10: generalized Cauchy (parameter b > 0)\n");
            writer.write("       11: exponential sine\n");
            writer.write("       12: linear\n");
            writer.write("       13: power (exponent b > 0)\n");
            writer.write("       14: mixed power (exponent b <= 2)\n");
            writer.write("       15: spline (exponent b = even integer)\n");

            
            System.out.println("File written successfully: " + filename);
        } catch (IOException e) {
            System.err.println("Error writing file: " + e.getMessage());
        }
    }
    String formatLine(String value, String comment, int commentColumn) {
                StringBuilder line = new StringBuilder(value);
                while (line.length() < commentColumn) {
                    line.append(" ");
                }
                line.append("% ").append(comment).append("\n");
                return line.toString();
    }
    public void ParameterReadFromFile(String filename) {
    try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
        String line;
        int lineIndex = 0;
        int modelIndex = 0;

        while ((line = reader.readLine()) != null) {
            // Skip empty lines and header
            
            if (line.trim().isEmpty() || line.contains("START OF PARAMETERS:") || line.contains("Parameters for TBSIM")||line.contains("*****")) {
                continue;
            }


            // Remove comment
            int commentPos = line.indexOf('%');
            if (commentPos != -1) {
                line = line.substring(0, commentPos).trim();
            }

            if (line.isEmpty()) continue;

            String[] tokens = line.split("\\s+");

            switch (lineIndex) {
                case 0: scattered = tokens[0].equals("1"); break;
                case 1: fileWithCoordinates = tokens[0]; break;
                case 2:
                    coord_colx =(int)Double.parseDouble(tokens[0]);
                    coord_coly = (int)Double.parseDouble(tokens[1]);
                    coord_colz =(int)Double.parseDouble(tokens[2]);
                    break;
                case 3:
                    x0 = Double.parseDouble(tokens[0]);
                    y0 = Double.parseDouble(tokens[1]);
                    z0 = Double.parseDouble(tokens[2]);
                    break;
                case 4:
                    nx = Integer.parseInt(tokens[0]);
                    ny = Integer.parseInt(tokens[1]);
                    nz = Integer.parseInt(tokens[2]);
                    break;
                case 5:
                    dx = Double.parseDouble(tokens[0]);
                    dy = Double.parseDouble(tokens[1]);
                    dz = Double.parseDouble(tokens[2]);
                    break;
                case 6:
                    nd[0] = Integer.parseInt(tokens[0]);
                    nd[1] = Integer.parseInt(tokens[1]);
                    nd[2] = Integer.parseInt(tokens[2]);
                    break;
                case 7: fileWith_nscore_transorm = tokens[0]; break;
                case 8:
                    nst_coord_colx = Integer.parseInt(tokens[0]);
                    nst_coord_coly = Integer.parseInt(tokens[1]);
                    nst_coord_colz = Integer.parseInt(tokens[2]);
                    break;
                case 9: yvariable_col = Integer.parseInt(tokens[0]); break;
                case 10:
                    limits[0] = Double.parseDouble(tokens[0]);
                    limits[1] = Double.parseDouble(tokens[1]);
                    break;
                case 11: /* skip transformation table filename */ break;
                case 12:
                    zmin = Double.parseDouble(tokens[0]);
                    zmax = Double.parseDouble(tokens[1]);
                    break;
                case 13:
                    tail[0] = Integer.parseInt(tokens[0]);
                    tail[1] = Integer.parseInt(tokens[1]);
                    break;
                case 14:
                    int nStruct = Integer.parseInt(tokens[0]);
                    nugget = Double.parseDouble(tokens[1]);
                    model = new double[nStruct][7];
                    cc = new double[nStruct];
                    b = new double[nStruct];
                    nlines = new int[nStruct];
                    break;
                default:
                    int structStart = 15;
                    if (lineIndex >= structStart && modelIndex < model.length) {
                        model[modelIndex][0] = Double.parseDouble(tokens[0]);
                        cc[modelIndex] = Double.parseDouble(tokens[1]);
                        for (int i = 0; i < 6; i++) {
                            model[modelIndex][i + 1] = Double.parseDouble(tokens[i + 2]);
                        }
                        b[modelIndex] = Double.parseDouble(tokens[8]);
                        nlines[modelIndex] = Integer.parseInt(tokens[9]);
                        modelIndex++;
                    } else {
                        int offset = structStart + model.length;
                        switch (lineIndex - offset) {
                            case 0: nrealiz = Integer.parseInt(tokens[0]); break;
                            case 1: seed = Integer.parseInt(tokens[0]); break;
                            case 2:
                                radius[0] = Double.parseDouble(tokens[0]);
                                radius[1] = Double.parseDouble(tokens[1]);
                                radius[2] = Double.parseDouble(tokens[2]);
                                break;
                            case 3:
                                angles[0] = Double.parseDouble(tokens[0]);
                                angles[1] = Double.parseDouble(tokens[1]);
                                angles[2] = Double.parseDouble(tokens[2]);
                                break;
                            case 4: octant = Integer.parseInt(tokens[0]); break;
                            case 5: ndata = Integer.parseInt(tokens[0]); break;
                            case 6: output_filename = tokens[0]; break;
                            case 7: nbdecimal = Integer.parseInt(tokens[0]); break;
                            case 8: header = Integer.parseInt(tokens[0]); break;
                            case 9: ntok = Integer.parseInt(tokens[0]); break;
                        }
                    }
                    break;
            }

            lineIndex++;
        }

        System.out.println("Parameters read successfully from: " + filename);
    } catch (IOException e) {
        System.err.println("Error reading file: " + e.getMessage());
    }
}
}


    // Helper methods (slice, transpose, multiply, subtract, floor, repeatRow, repeatColumn, setRandomSeed,
    // generateSlope, cumulativeSum, generateRandomValues, getValidIndices, max) need to be implemented separately.
