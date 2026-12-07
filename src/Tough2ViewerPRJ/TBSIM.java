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
import java.util.Comparator;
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
    boolean conditioned=false;
    String fileWithCoordinates="none";
    String fileWithCondiotiningData="none";
    
    String WorkingFolder="";
    int coord_colx=0;
    int coord_coly=1;
    int coord_colz=2;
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
    int it = 1;   // model type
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
    int nrealiz = 4;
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
    String output_filename = Tough2ViewerPRJ.AppFiles.work("tbsim.out");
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
    
    public double x_max,y_max,z_max;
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
        nd[0]=1;
        nd[1]=1;
        nd[2]=1;

//% Data and transformation table
//load 'nscore.out';
//datacoord = nscore(:,1:3);
double[][] nscore=new double[1][1];
    try
    {
        Map<String, Object> matrices = readMatrix(Tough2ViewerPRJ.AppFiles.work("nscore.out"),false);
        nscore = (double[][])matrices.get("matrix");
//        datacoord = matrices.get("datacoord");
    }catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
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
        Map<String, Object> matrices = readMatrix("nscore.trn",false);
        tableZY =(double[][]) matrices.get("matrix");
        
    }catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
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
radius[0]=Double.POSITIVE_INFINITY;
radius[1]=100;
radius[2]=150;
//new test
radius[0]=250;
radius[1]=250;
radius[2]=250;
//angles = [0 0 0];
angles[0]=0.0;
angles[1]=0.0;
angles[2]=0.0;
octant = 1;
ndata = 4;

//% Output file
output_filename = Tough2ViewerPRJ.AppFiles.work("tbsim_cu.out");
nbdecimal = 3;
header = 0;
    
    }
    public int set_simu_scattered_coord()
    {
        double[][] locations=new double[1][1];
        String[] header_str;
        try
        {
            Map<String, Object> matrices = readMatrix(fileWithCoordinates,true);
            locations = (double[][])matrices.get("matrix");
            header_str=(String[])matrices.get("header");
        }catch (IOException e) {
                Tough2ViewerPRJ.ErrorReporter.report(e);
        }
        simucoord=new double[locations.length][3];
        for(int i=0;i<locations.length;i++)
        {
            simucoord[i][0]=locations[i][coord_colx];
            simucoord[i][1]=locations[i][coord_coly];
            simucoord[i][2]=locations[i][coord_colz];
        }
    
     return 0;
    }
    public int set_simu_conditioning_data()
    {
        double[][] nscore=new double[1][1];
            try
            {
                Map<String, Object> matrices = readMatrix(fileWithCondiotiningData,false);
                nscore = (double[][])matrices.get("matrix");
        //        datacoord = matrices.get("datacoord");
            }catch (IOException e) {
                    Tough2ViewerPRJ.ErrorReporter.report(e);
            }
            datacoord=new double[nscore.length][3];
            for(int i=0;i<nscore.length;i++)
            {
                datacoord[i][0]=nscore[i][coord_colx];
                datacoord[i][1]=nscore[i][coord_coly];
                datacoord[i][2]=nscore[i][coord_colz];
            }
        //ydata = nscore(:,6);
        if(yvariable_col<nscore[0].length)
        {
            ydata=getColumn1(nscore,yvariable_col);
        }
        else
        {
            return -yvariable_col;
        }
        return 0;
    }
    public int set_back_transform()
    {
        
        
            try
            {
                Map<String, Object> matrices = readMatrix(fileWith_nscore_transorm,false);
                tableZY = (double[][])matrices.get("matrix");
        //        datacoord = matrices.get("datacoord");
            }catch (IOException e) {
                    Tough2ViewerPRJ.ErrorReporter.report(e);
            }
        if(tableZY.length<1||tableZY==null)return 1;
        if(tableZY[0].length!=2)return 2;
        return 0;
        
    }
    public void setTestN3()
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
        nd[0]=1;
        nd[1]=1;
        nd[2]=1;

//% Data and transformation table
//load 'nscore.out';
//datacoord = nscore(:,1:3);
    double[][] locations=new double[1][1];
    String[] header_str;
    try
    {
        Map<String, Object> matrices = readMatrix(Tough2ViewerPRJ.AppFiles.work("small_subset.txt"),true);
        locations = (double[][])matrices.get("matrix");
        header_str=(String[])matrices.get("header");
    }catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
    }
    simucoord=new double[locations.length][3];
    for(int i=0;i<locations.length;i++)
    {
        simucoord[i][0]=locations[i][coord_colx];
        simucoord[i][1]=locations[i][coord_coly];
        simucoord[i][2]=locations[i][coord_colz];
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
    //radius = [0 0 0];->0,0,0=unconditional
    radius[0]=0;//
    radius[1]=0;
    radius[2]=0;
    //angles = [0 0 0];
    angles[0]=0.0;
    angles[1]=0.0;
    angles[2]=0.0;
    octant = 1;
    ndata = 4;

    //% Output file
    output_filename = Tough2ViewerPRJ.AppFiles.work("tbsim_scattered.out");
    nbdecimal = 3;
    header = 0;
    
}
    public void setTestN4()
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
        nd[0]=1;
        nd[1]=1;
        nd[2]=1;

//% Data and transformation table
//load 'nscore.out';
//datacoord = nscore(:,1:3);
    double[][] locations=new double[1][1];
    String[] header_str;
    try
    {
        Map<String, Object> matrices = readMatrix(Tough2ViewerPRJ.AppFiles.work("coords_sim.txt"),true);
        locations = (double[][])matrices.get("matrix");
        header_str=(String[])matrices.get("header");
    }catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
    }
    simucoord=new double[locations.length][3];
    for(int i=0;i<locations.length;i++)
    {
        simucoord[i][0]=locations[i][coord_colx];
        simucoord[i][1]=locations[i][coord_coly];
        simucoord[i][2]=locations[i][coord_colz];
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
    //radius = [0 0 0];->0,0,0=unconditional
    radius[0]=250;//
    radius[1]=250;
    radius[2]=250;
    //angles = [0 0 0];
    angles[0]=0.0;
    angles[1]=0.0;
    angles[2]=0.0;
    octant = 1;
    ndata = 4;

    //% Output file
    output_filename = Tough2ViewerPRJ.AppFiles.work("tbsim_scattered.out");
    nbdecimal = 3;
    header = 0;
    double[][] nscore=new double[1][1];
    try
    {
        Map<String, Object> matrices = readMatrix(Tough2ViewerPRJ.AppFiles.work("nscore.out"),false);
        nscore = (double[][])matrices.get("matrix");
//        datacoord = matrices.get("datacoord");
    }catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
    }
    datacoord=new double[nscore.length][3];
    for(int i=0;i<nscore.length;i++)
    {
        datacoord[i][0]=nscore[i][coord_colx];
        datacoord[i][1]=nscore[i][coord_coly];
        datacoord[i][2]=nscore[i][coord_colz];
    }
//ydata = nscore(:,6);
    if(ntok<simucoord.length)ntok=simucoord.length;
ydata=getColumn1(nscore,5);
scattered=true;
conditioned=true;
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
        if (simucoord != null && simucoord.length > 0)
        {
            SimuResults=new double[simucoord.length][nrealiz+3];
        }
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
            // Stationary model
            flag = 0;
            double variance = Arrays.stream(cc).sum() + nugget;

            if (Math.abs(variance - 1.0) > eps) {
                System.out.println();
                System.out.println("WARNING - The variogram sill is not equal to 1");
                System.out.println();
            }
        } else {
            // Unbounded model
            flag = 1;
        }

        // Normalize radius if it does not have length 3
        if (radius.length != 3) {
            double[] newRadius = new double[3];
            Arrays.fill(newRadius, radius[0]);
            radius = newRadius;
        }

        // Check whether tableZY is not empty
        if (tableZY != null && tableZY.length > 0) {
            // Take only the first two columns
            double[][] trimmedTable = new double[tableZY.length][2];
            for (int i = 0; i < tableZY.length; i++) {
                trimmedTable[i][0] = tableZY[i][0];
                trimmedTable[i][1] = tableZY[i][1] + 1e-10; // avoid duplicate values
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

        // Compute the maximum order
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
            x_max=maxsimucoord[0];
            y_max=maxsimucoord[1];
            z_max=maxsimucoord[2];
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
            // Print the parameters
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
        if(datacoord!=null)m0=datacoord.length;
        double[][] searchRotationMatrix=new double[3][3];
        if(datacoord!=null)m0=datacoord.length;
        if (m0 > 0) {
            flag *= 2;
            // Rotation-reduction matrix         
            searchRotationMatrix = setrot(-1);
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
                }else
                {
                    int iii=1;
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
        double[][] datacoord_ntok=new double[ntok][3];
        int m0_backup=-1;
        if (m0 > 0)
        {
            
            if(m0<ntok) 
            {
                m0_backup=m0;
                for(int i=0;i<m0;i++)
                {
                    datacoord_ntok[i][0]=datacoord[i][0];
                    datacoord_ntok[i][1]=datacoord[i][1];
                    datacoord_ntok[i][2]=datacoord[i][2];
                }
                for(int i=m0;i<ntok;i++)
                {
                    datacoord_ntok[i][0]=datacoord[0][0];
                    datacoord_ntok[i][1]=datacoord[0][1];
                    datacoord_ntok[i][2]=datacoord[0][2];
                }
                m0=ntok;
            }
            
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
                    //datacoordSubset[j] = datacoord[index[j]]; was like this 2026-02-05
                    datacoordSubset[j] = datacoord_ntok[index[j]];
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
                m0=m0_backup;
            // Assign result to simudata
                for (int j = 0; j < index.length; j++) {
                    if(index[j]>=m0)break;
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
        // Write the header if requested
            if (true) {
                writer.write("Simulated values\n");
                for (int i = 1; i <= nrealiz; i++) {
                    writer.write("Realization_n." + i+" ");
                }
            }
            writer.write("\n");
            System.out.println("Header created. Header written to " + output_filename);
        } catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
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

            // Building the sequence [0, m2, 2*m2, ..., m1]
            List<Integer> sequence = new ArrayList<>();
            for (int i = 0; i < m1; i += m2) {
                sequence.add(i);
            }
            if (sequence.get(sequence.size() - 1) != m1) {
                sequence.add(m1);
            }

            int lengthsequence = sequence.size() - 1;

            // Generation of the random seeds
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
//                      simu(i,:) = simu(i,:) + k0*weights;
                        double[][] tmp=multiply(k0,weights);
                        // Add to row i: simu[i][c] += prod[0][c]
                        for (int c = 0; c < tmp[0].length; c++) {
                            simu[i][c] += tmp[0][c];
                        }

//      end
                    }
           //    elseif radius(1) > eps % kriging in a moving neighborhood
                }
                else if(radius[0]>eps)
                {
                //      for i = 1:m1
                //        % Coordinates of the centre of the ith block to simulate                
                    for(int i=0;i<m1;i++)
                    {
                        //        block_centre = [mean(coord((i-1)*ng+1:i*ng,1)) mean(coord((i-1)*ng+1:i*ng,2)) mean(coord((i-1)*ng+1:i*ng,3))];
                        double[] block_centre = computeBlockCentre(coord,i,ng);
                        //        % Search for neighboring data
//        [datacoord_i,residuals_i] = search(datacoord,residuals,block_centre,search_rotationmatrix,octant,ndata,nxsup, ...
//                         nysup,nzsup,xmnsup,ymnsup,zmnsup,xsizsup,ysizsup,zsizsup,ixsbtosr,iysbtosr,izsbtosr,nisb);                        
                        //search(datacoord, residuals, block_centre, searchRotationMatrix, octant, ndata,datacoord_i,datavalue_i);
                        List<double[][]> SearchResults=search(datacoord, residuals, block_centre, searchRotationMatrix, octant, ndata);
                        double[][] datacoord_i=SearchResults.get(0);
                        double[][] residuals_i=SearchResults.get(1);    
                        //% Substitution of residuals
//                      if ~isempty(datacoord_i) % samples are found in the kriging neighborhood
                        if(datacoord_i!=null&&datacoord_i.length>0)
                        {
 
                            double[][] coord_i=new double[ng][3];
                            //coord((i-1)*ng+1:i*ng,:) this instruction get only the 25 data around the node...
                            for(int i1=0;i1<ng;i1++)
                            {   
                                for(int j1=0;j1<3;j1++)
                                {
                                    coord_i[i1][j1]=coord[i*ng+i1][j1];
                                }
                                
                            }
                            weights= krige(datacoord_i,coord_i,model,cc,b,nugget+1e-7,model_rotationmatrix,maxOrder);
//                          simu((i-1)*ng+1:i*ng,:) = simu((i-1)*ng+1:i*ng,:) + weights'*residuals_i;                      
                            updateSimuBlock(simu,i,ng,weights,residuals_i);
                        }
                    }
                } 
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
            
            //may be miss backtransform?
            for(int i=0;i<simu.length;i++)
                {
                    SimuResults[i+startline][0]=simucoord[i+startline][0];//also fix the coordinates!!!!!
                    SimuResults[i+startline][1]=simucoord[i+startline][1];
                    SimuResults[i+startline][2]=simucoord[i+startline][2];
                    
                    for(int j=0;j<simu[0].length;j++)
                    {
                        SimuResults[i+startline][3+j]=simu[i][j];
                    }
                }
                startline+=simu.length;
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
            rows_tmp.add((double)ny); // adds ny at the end
            double[] rows=new double[rows_tmp.size()];
            for(int i=0;i<rows_tmp.size();i++)rows[i]=rows_tmp.get(i);
            int m2=rows.length-1;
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
                double[][] simu = tbmain(coord, model, sigma, nlines, nrealiz, seed_line, all_lines, all_offset,
                             all_r, all_phi, all_theta, valid_lines);
//6666
//             % Add nugget effect NUGGETEFFECT_03
//             %------------------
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
                
                if (Double.isInfinite(radius[0])) {//%dual kriging
//                  for i = 1:m6
//                        % Substitution of residuals
//                        k0 = setdual(model,coord(i,:),cc,b,datacoord,model_rotationmatrix,maxorder); 
//                        simu(i,:) = simu(i,:) + k0*weights;
//                  end  
                    for(int i=0;i<m6;i++)
                    {
                       //% Substitution of residuals
//                      k0 = setdual(model,coord(i,:),cc,b,datacoord,model_rotationmatrix,maxorder);
                        double[][] k0 = setdual(model,coord[i],cc,b,datacoord,model_rotationmatrix,maxOrder);
//                      simu(i,:) = simu(i,:) + k0*weights;
                        double[][] tmp=multiply(k0,weights);
                        // Add to row i: simu[i][c] += prod[0][c]
                        for (int c = 0; c < tmp[0].length; c++) {
                            simu[i][c] += tmp[0][c];
                        } 
                    }
                    
                    
                } else if (radius[0] > eps) {
                    for (int i = 0; i < m5; i++) {
                        double[] block_centre = computeBlockCentre(coord,i,ng);
                        List<double[][]> SearchResults=search(datacoord, residuals, block_centre, searchRotationMatrix, octant, ndata);
                        double[][] datacoord_i=SearchResults.get(0);
                        double[][] residuals_i=SearchResults.get(1);
                        if (datacoord_i.length > 0) {
                            double[][] coord_i=new double[ng][3];
                            //coord((i-1)*ng+1:i*ng,:) this instruction get only the 25 data around the node...
                            for(int i1=0;i1<ng;i1++)
                            {   
                                for(int j1=0;j1<3;j1++)
                                {
                                    coord_i[i1][j1]=coord[i*ng+i1][j1];
                                }
                                
                            }
                            
                            weights= krige(datacoord_i,coord_i,model,cc,b,nugget+1e-7,model_rotationmatrix,maxOrder);
//                          simu((i-1)*ng+1:i*ng,:) = simu((i-1)*ng+1:i*ng,:) + weights'*residuals_i;                      
                            updateSimuBlock(simu,i,ng,weights,residuals_i);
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

//    writeSimuToFile(fid, outputformat, simu); // <-- to be implemented
                for(int i=0;i<simu.length;i++)
                {
                    SimuResults[i+startline][0]=blk_coord[i][0];//also fix the coordinates!!!!!
                    SimuResults[i+startline][1]=blk_coord[i][1];
                    SimuResults[i+startline][2]=blk_coord[i][2];
                    int ix=(int)((blk_coord[i][0]-x0)/dx);
                    int iy=(int)((blk_coord[i][1]-y0)/dy);
                    int iz=(int)((blk_coord[i][2]-z0)/dz);
                    for(int j=0;j<simu[0].length;j++)
                    {
                        SimuResults[i+startline][3+j]=simu[i][j];
                        if(true)//fix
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
    try (FileWriter writer = new FileWriter(output_filename)) {
        // Write the header if requested
            if (true) {
                writer.write("x y z");
                for (int i = 0; i < nrealiz; i++) {
                    writer.write(" R_" + i);
                }
            }
            writer.write("\n");
            for (double[] riga : SimuResults) {
                for (int i = 0; i < riga.length; i++) {
                    writer.write(Double.toString(riga[i]));
                    if (i < riga.length - 1) {
                        writer.write(" ");
                    }
                }
                writer.write("\n"); // New line after each row
            }
            System.out.println("Header created. Header written to " + output_filename);
        } catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }
    System.out.println("TBMAIN COMPLETED!\n");
    return  SimuResults;   
    }
public void updateSimuBlock(
        double[][] simu,
        int i,
        double ng,
        double[][] weights,
        double[][] residuals_i
) {
    // Convert ng from double to int (it represents a count of rows)
    int ngInt = (int) ng;

    // Compute inclusive-exclusive row range for the target block.
    // MATLAB slice (i-1)*ng+1 : i*ng translates to Java rows [(i-1)*ng .. i*ng-1].
    int startRow = i  * ngInt;
    int endRowExcl = (i+1) * ngInt;

    // Basic bounds checking to avoid IndexOutOfBounds.
    if (startRow < 0 || endRowExcl > simu.length) {
        throw new IllegalArgumentException("Block rows out of range: startRow=" + startRow + ", endRowExcl=" + endRowExcl
                + ", simu.length=" + simu.length);
    }

    // Extract the existing block from 'simu' into 'simuBlock' (shape: ng × numCols).
    int numCols = simu[0].length;
    double[][] simuBlock = new double[ngInt][numCols];
    for (int r = startRow; r < endRowExcl; r++) {
        // Copy each row to avoid modifying 'simu' before we compute the sum
        simuBlock[r - startRow] = Arrays.copyOf(simu[r], numCols);
    }

    // Compute weights' (transpose of weights).
    // Expected shapes:
    //   weights:    ng × K
    //   weights^T:  K × ng
    double[][] weightsT = transpose(weights);

    // Compute product = weights' * residuals_i.
    // Expected shapes:
    //   weights^T:  K × ng
    //   residuals_i: K × N
    //   product:    (weights^T * residuals_i) => ng × N
    double[][] product = multiply(weightsT, residuals_i);

    // Sanity check: product must match the block shape (ng × numCols).
    if (product.length != ngInt || product[0].length != numCols) {
        throw new IllegalArgumentException("Dimension mismatch: product is " +
                product.length + "\u00d7" + product[0].length + ", expected " + ngInt + "\u00d7" + numCols);
    }

    // Add the product to the extracted block.
    // updatedBlock = simuBlock + product (element-wise).
    double[][] updatedBlock = matrix_add(simuBlock, product);

    // Write the updated block back into 'simu'.
    for (int r = startRow; r < endRowExcl; r++) {
        simu[r] = Arrays.copyOf(updatedBlock[r - startRow], numCols);
    }
}
   
public double[][] elementWiseMultiply(double[][] A, double[][] B) {
    int rows = A.length;
    int cols = A[0].length;

    // Check that the dimensions are compatible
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

    // Check that the dimensions are compatible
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
   
/**
 * EN: Java equivalent of MATLAB function "dual" (TBSIM), adapted to multiple RHS.
 *     It computes dual kriging weights for an augmented system with polynomial drift.
 *     The solution returns only the first n rows (weights on data), for all RHS columns.
 *
 * MATLAB reference:
 *   function weights = dual(datacoord, ydata, model, cc, b, nugget, model_rotationmatrix, maxorder)
 *
 * Inputs:
 *   @param datacoord            (n×3)  data coordinates
 *   @param ydata                (n×k)  right-hand sides (e.g., k = 10)
 *   @param model                (nst×7) model table; model[s][0] is type code for cova
 *   @param cc                   (nst)  sill/weight per structure
 *   @param b                    (nst)  range/parameter per structure
 *   @param nugget               scalar nugget effect
 *   @param model_rotationmatrix (3×3×nst) rotation matrices per structure
 *   @param maxorder             max polynomial drift order
 *
 * Output:
 *   @return weights              (n×k) dual kriging weights (first n rows of the augmented solution)
 */
public double[][] dual(
        double[][] datacoord,
        double[][] ydata,
        double[][] model,
        double[] cc,
        double[] b,
        double nugget,
        double[][][] model_rotationmatrix,
        int maxorder
) {
    // -----------------------------
    // EN: Basic dimensions and guards
    // -----------------------------
    int n = datacoord.length;                 // number of data
    if (n == 0) return new double[0][0];
    if (datacoord[0].length != 3) {
        throw new IllegalArgumentException("datacoord must be of shape n\u00d73 (3D coordinates).");
    }

    int nst = model.length;                   // number of nested structures
    if (nst <= 0) {
        throw new IllegalArgumentException("model must have at least one nested structure (nst > 0).");
    }
    if (cc.length != nst || b.length != nst) {
        throw new IllegalArgumentException("Arrays cc and b must have length nst.");
    }
    if (model_rotationmatrix.length != 3 ||
        model_rotationmatrix[0].length != 3 ||
        model_rotationmatrix[0][0].length != nst) {
        throw new IllegalArgumentException("model_rotationmatrix must be of shape 3\u00d73\u00d7nst.");
    }

    // EN: ydata must have n rows and at least one column (multiple RHS are allowed)
    if (ydata.length != n) {
        throw new IllegalArgumentException("ydata must have the same number of rows as datacoord (n).");
    }
    int kRHS = ydata[0].length;
    if (kRHS <= 0) {
        throw new IllegalArgumentException("ydata must have at least one RHS column (k >= 1).");
    }

    // -----------------------------------------
    // EN: Number of drift monomials:
    //     j = C(maxorder+3, 3)  (binomial choose)
    //     Same formula used in your krige() via binomialChoose.
    // -----------------------------------------
    int j = binomialChoose(maxorder + 3, 3);

    // EN: Check singularity risk: not enough data to support given drift basis
    if (j > n) {
        System.out.println();
        System.out.println("ERROR - Not enough data found in unique neighborhood. Conditioning kriging system is singular");
        System.out.println("        You should lower the exponent of the power model.");
        System.out.println();
        return new double[0][0];
    }

    // -----------------------------------------------------
    // EN: Build left covariance matrix K (n×n)
    //     K = sum_s [ cc[s] * cova( model[s][0], h_s, b[s] ) ] + nugget*I
    // -----------------------------------------------------
    double[][] K = new double[n][n]; // zero-initialized

    for (int s = 0; s < nst; s++) {
        // EN: Extract rotation matrix R (3×3) for structure s
        double[][] R = extractRotationMatrix3x3xN(model_rotationmatrix, s);

        // EN: Rotate data coordinates: t = datacoord * R  (n×3)
        double[][] t = multiply(datacoord, R);

        // EN: Compute pairwise distances among rotated data points.
        //     We reuse the same utility used in krige: pairwiseDistancesFirstNRows(t, n).
        //     Here total points = n, so taking the first n rows yields an n×n distance matrix.
        double[][] h = pairwiseDistancesFirstNRows(t, n); // n×n

        // EN: Evaluate covariance of current structure at distances h
        int typeCode = (int) Math.round(model[s][0]);  // MATLAB: model(i,1)
        double[][] C = cova(typeCode, h, b[s]);        // shape n×n

        // EN: Accumulate contribution: K += cc[s] * C
        addScaledMatrixInPlace(K, C, cc[s]);
    }

    // EN: Add nugget effect to diagonal: K = K + nugget * I
    addNuggetToDiagonal(K, nugget);

    // -------------------------------------------------------------
    // EN: Build drift matrix FL (n×j) with monomials up to 'maxorder'
    //     Reuse the same helper as in krige to guarantee identical column ordering.
    // -------------------------------------------------------------
    double[][] FL = buildDriftMatrix(datacoord, maxorder); // n×j

    // -------------------------------------------------------------
    // EN: Form augmented kriging matrix K_aug of shape (n+j)×(n+j):
    //     [ K    FL ]
    //     [ FL'   0 ]
    //     We reuse assembleAugmentedK used in krige.
    // -------------------------------------------------------------
    double[][] K_aug = assembleAugmentedK(K, FL); // (n+j)×(n+j)

    // -------------------------------------------------------------
    // EN: Augment RHS with zeros for drift constraints:
    //     Y_aug = [ ydata ; zeros(j, kRHS) ]  => shape (n+j)×kRHS
    //     We build it explicitly here; no new helper needed.
    // -------------------------------------------------------------
    double[][] Y_aug = new double[n + j][kRHS];
    // EN: Copy ydata in the top n rows
    for (int i = 0; i < n; i++) {
        System.arraycopy(ydata[i], 0, Y_aug[i], 0, kRHS);
    }
    // EN: Bottom j rows are already zeros by default

    // -------------------------------------------------------------
    // EN: Solve augmented linear system for multiple RHS:
    //     K_aug * SOL = Y_aug
    //     SOL is (n+j)×kRHS; the dual weights are the first n rows.
    // -------------------------------------------------------------
    double[][] SOL = solveLinearSystemMultipleRHS(K_aug, Y_aug);

    // EN: Extract the first n rows as the output weights (n×kRHS)
    double[][] weights = new double[n][kRHS];
    for (int i = 0; i < n; i++) {
        System.arraycopy(SOL[i], 0, weights[i], 0, kRHS);
    }

    return weights;
}


    // Function to build the monomial basis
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

    // Helper functions: multiplication, transposition, system solving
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
    // Helper functions: multiplication, transposition, system solving
    private  double[][] multiply(double[] A, double[][] B) {
        int m = A.length, n = B[0].length, p = B.length;
        double[][] A_matrix=new double[m][1];
        
        for (int i = 0; i < m; i++)
                   A_matrix[i][0]= A[i];
        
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
   

    public double[][] backtr(double[][] y, double[][] table, double zmin, double zmax, int[] tail)
    {
        if (table == null || table.length == 0) {
            return y;
        }
        int p = table.length;
        int n = y.length;
        int m=y[0].length;
        double[][] z = new double[n][m];

        // If the table is empty, return y
        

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

        // Interpolation for the intermediate values
        for(int j=0;j<m;j++){
                for (int i = 0; i < n; i++) {
                if (y[i][j] >= y1 && y[i][j] <= yp) {
                    z[i][j] = linearInterp(table, y[i][j]);
                }
            }
        }
        return z;
    }

    // Linear interpolation similar to MATLAB's interp1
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
        // If outside the limits, return the nearest value
        return (yVal < table[0][1]) ? table[0][0] : table[table.length - 1][0];
    }


   
    
    
    
public double kv(double v, double x) {
        if (x <= 0) throw new IllegalArgumentException("x must be positive");

        int n = 1000; // number of subdivisions
        double t0 = 0.0;
        double t1 = 20.0; // upper limit of the integration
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
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Tough2ViewerPRJ.AppFiles.work("tbsim.par")))) {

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
            System.err.println("Error writing file: " + e.getMessage());
            Tough2ViewerPRJ.ErrorReporter.report(e);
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
        nxsup = Math.min(MAXSBX, nx);
        nysup = Math.min(MAXSBY, ny);
        nzsup = Math.min(MAXSBZ, nz);
        xsizsup = nx * xsiz / nxsup;
        ysizsup = ny * ysiz / nysup;
        zsizsup = nz * zsiz / nzsup;
        xmnsup = (xmn - 0.5 * xsiz) + 0.5 * xsizsup;
        ymnsup = (ymn - 0.5 * ysiz) + 0.5 * ysizsup;
        zmnsup = (zmn - 0.5 * zsiz) + 0.5 * zsizsup;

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
        nisb = new int[nSuperBlocks];
        for (int i = 0; i < ndata; i++) {
            nisb[index[i] - 1] += 1; // -1 for zero-based index
        }

        // Cumulative sum with leading zero
        int[] nisbCum = new int[nSuperBlocks + 1];
        for (int i = 0; i < nSuperBlocks; i++) {
            nisbCum[i + 1] = nisbCum[i] + nisb[i];
        }
        nisb=nisbCum;
        // Sort by ascending super block number
        Integer[] order = new Integer[ndata];
        for (int i = 0; i < ndata; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Integer.compare(index[a], index[b]));

        I_superblock = new int[ndata];
        for (int i = 0; i < ndata; i++) I_superblock[i] = order[i];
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
        double[] ranges = new double[3];
        double[] angles_it=new double[3];
        if(it>-1)
        {
            ranges[0]=model[it][1];
            ranges[1]=model[it][2];
            ranges[2]=model[it][3];
            angles_it[0]=model[it][4];
            angles_it[1]=model[it][5];
            angles_it[2]=model[it][6];
        }
        else
        {
            ranges=radius;
            angles_it=angles;
        }
        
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
   * Covariance C(h) of the nested model (without the nugget effect) between two
   * points whose separation vector in the x-y plane is (dist_x, dist_y).
   * Every structure is evaluated with its own ranges and angles: the vector is
   * rotated and scaled by the ranges (same matrix used by the simulation) and the
   * covariance function of the structure (cova) is applied to its length.
   * The model fields (model, cc, b) must be set.
   */
  double computeCovariance2Points(double dist_x,double dist_y)
  {
      double covariance=0.0;
      for (int s = 0; s < model.length; s++) {
          double[][] R = setrot(s);
          double rx = R[0][0] * dist_x + R[0][1] * dist_y;
          double ry = R[1][0] * dist_x + R[1][1] * dist_y;
          double rz = R[2][0] * dist_x + R[2][1] * dist_y;
          double hRed = Math.sqrt(rx * rx + ry * ry + rz * rz);
          double[][] C = cova(model[s][0], new double[][]{{hRed}}, b[s]);
          covariance += cc[s] * C[0][0];
      }
      return covariance;
  }

  /**
   * Variogram gamma(h) = nugget + sum(cc) - C(h) of the model, for h > 0.
   * gamma(0) is 0 by definition (the nugget effect is a jump at the origin).
   */
  public double computeVariogram2Points(double dist_x, double dist_y)
  {
      if (dist_x == 0.0 && dist_y == 0.0) {
          return 0.0;
      }
      double sill = nugget;
      for (int s = 0; s < cc.length; s++) {
          sill += cc[s];
      }
      return sill - computeCovariance2Points(dist_x, dist_y);
  }

  /**
   * Values to draw the variogram model in the four directions 0, 90, 45 and 135
   * degrees (columns 0 to 3), at nh lags 0, 1, ..., nh-1 of the grid cell size.
   * The lag along the diagonals is the diagonal of the cell.
   *
   * @param nh number of lags
   * @param dx cell size along x
   * @param dy cell size along y
   * @return array [2][nh][4]: [0] = distance h, [1] = variogram gamma(h)
   */
  public double[][][] getVariogramCurves2D(int nh, double dx, double dy)
  {
      int[][] dir = {{1, 0}, {0, 1}, {1, 1}, {-1, 1}};
      double[][][] out = new double[2][nh][4];
      for (int k = 0; k < 4; k++) {
          for (int i = 0; i < nh; i++) {
              double distX = i * dx * dir[k][0];
              double distY = i * dy * dir[k][1];
              out[0][i][k] = Math.sqrt(distX * distX + distY * distY);
              out[1][i][k] = computeVariogram2Points(distX, distY);
          }
      }
      return out;
  }
    

/**
 * Java equivalent of MATLAB function "setdual" from TBSIM, with row output.
 *
 * <p><b>EN:</b> Compute the right-hand-side (RHS) member of the dual kriging system
 * for a single target location {@code coord}, returned as a single row:
 * <pre>
 *     K0_row = [ k0_data_row , fl0_row ]   // shape 1 × (n + j)
 * </pre>
 * where:
 * <ul>
 *   <li>{@code k0_data_row} (1×n) contains covariances between the target point and the n data,</li>
 *   <li>{@code fl0_row} (1×j) contains the drift monomials evaluated at the target point.</li>
 * </ul>
 *
 * <p><b>Edge-case:</b> if {@code datacoord} is empty, mimic MATLAB behavior and return a 1×1 matrix {{0.0}}.</p>
 *
 * @param model                 (nst×7) nested structure table; {@code model[s][0]} is the covariance type code for {@code cova}
 * @param coord                 (3) target location (x, y, z)
 * @param cc                    (nst) sill/weight per structure
 * @param b                     (nst) range/parameter per structure (passed to {@code cova})
 * @param datacoord             (n×3) data coordinates
 * @param model_rotationmatrix  (3×3×nst) rotation matrices, one per nested structure
 * @param maxorder              maximum polynomial drift order
 * @return                      (1 × (n + j)) augmented RHS row: {@code [k0_data_row , fl0_row]}
 */
public double[][] setdual(
        double[][] model,
        double[] coord,
        double[] cc,
        double[] b,
        double[][] datacoord,
        double[][][] model_rotationmatrix,
        int maxorder
) {
    // -----------------------------
    // EN: Early exit: mimic MATLAB behavior when datacoord is empty.
    //     Return a 1×1 zero row.
    // -----------------------------
    if (datacoord == null || datacoord.length == 0) {
        return new double[][] {{0.0}};
    }

    // -----------------------------
    // EN: Basic dimension checks
    // -----------------------------
    int nst = model.length;                      // number of nested structures
    int n   = datacoord.length;                  // number of data
    if (datacoord[0].length != 3) {
        throw new IllegalArgumentException("datacoord must be of shape n\u00d73 (3D coordinates).");
    }
    if (coord == null || coord.length != 3) {
        throw new IllegalArgumentException("coord must be a 3-element array (x, y, z).");
    }
    if (nst <= 0) {
        throw new IllegalArgumentException("model must have at least one nested structure (nst > 0).");
    }
    if (cc.length != nst || b.length != nst) {
        throw new IllegalArgumentException("Arrays cc and b must have length nst.");
    }
    if (model_rotationmatrix.length != 3 ||
        model_rotationmatrix[0].length != 3 ||
        model_rotationmatrix[0][0].length != nst) {
        throw new IllegalArgumentException("model_rotationmatrix must be of shape 3\u00d73\u00d7nst.");
    }

    // -----------------------------------------
    // EN: Number of drift monomials j = C(maxorder+3, 3)
    //     Reuse the same helper as in krige/dual.
    // -----------------------------------------
    int j = binomialChoose(maxorder + 3, 3);

    // ---------------------------------------------------------
    // EN: Compute k0_data_row (1×n): covariance between coord and each data point
    //     For each structure s:
    //       1) Rotate both coord and datacoord by R_s (3×3)
    //       2) Compute Euclidean distances between rotated coord and rotated datacoord
    //       3) Evaluate covariance at those distances via cova()
    //       4) Accumulate with weight cc[s]
    // ---------------------------------------------------------
    double[][] k0_data_row = new double[1][n]; // 1×n (row)

    // EN: Prepare a 1×3 matrix for coord to reuse existing multiply(A,B)
    double[][] coordRow = new double[][] { new double[] { coord[0], coord[1], coord[2] } };

    for (int s = 0; s < nst; s++) {
        // EN: Extract 3×3 rotation matrix for the s-th structure
        double[][] R = extractRotationMatrix3x3xN(model_rotationmatrix, s);

        // EN: Rotate data and the single coord:
        //     t_data  = datacoord * R     (n×3)
        //     t_coord = [coord]  * R      (1×3)
        double[][] t_data  = multiply(datacoord, R);
        double[][] t_coord = multiply(coordRow,  R); // 1×3

        // EN: Build the distance column vector h (n×1) between t_coord and each row of t_data
        double[][] hCol = new double[n][1];
        double tc0 = t_coord[0][0], tc1 = t_coord[0][1], tc2 = t_coord[0][2];
        for (int i = 0; i < n; i++) {
            double dx = tc0 - t_data[i][0];
            double dy = tc1 - t_data[i][1];
            double dz = tc2 - t_data[i][2];
            double r  = Math.sqrt(dx*dx + dy*dy + dz*dz); // EN: Euclidean distance after rotation
            hCol[i][0] = r;
        }

        // EN: Evaluate the current basic structure covariance at distances hCol
        int typeCode = (int) Math.round(model[s][0]); // MATLAB: model(i,1)
        double[][] C = cova(typeCode, hCol, b[s]);    // expected shape: n×1

        // EN: Accumulate into the 1×n row: k0_data_row += cc[s] * C'
        for (int i = 0; i < n; i++) {
            k0_data_row[0][i] += cc[s] * C[i][0];
        }
    }

    // -------------------------------------------------------------
    // EN: Build drift matrix at the single point "coord":
    //     fl0 is (1×j), monomials up to 'maxorder'.
    //     Reuse the same helper as in krige/dual.
    // -------------------------------------------------------------
    double[][] coordAsMatrix = new double[][] { new double[] { coord[0], coord[1], coord[2] } }; // 1×3
    double[][] fl0_row = buildDriftMatrix(coordAsMatrix, maxorder); // 1×j

    // -------------------------------------------------------------
    // EN: Concatenate horizontally to produce a single row:
    //     K0_row = [ k0_data_row , fl0_row ]  => 1×(n + j)
    // -------------------------------------------------------------
    double[][] K0_row = new double[1][n + j];
    // EN: Copy k0_data_row into the first n columns
    System.arraycopy(k0_data_row[0], 0, K0_row[0], 0, n);
    // EN: Copy fl0_row into the next j columns
    System.arraycopy(fl0_row[0], 0, K0_row[0], n, j);

    return K0_row;
}



    
    
/**
     * @param datacoord             N x 3 (data coordinates)
     * @param datavalue             N x K (data values; K=1 in your case)
     * @param coord                 1 x 3 (target location)
     * @param searchRotationMatrix  3 x 3 (rotation/scaling to reduced space)
     * @param octant                0 => single sector; otherwise 8 octants
     * @param ndata                 maximum number of data per sector
     * @ param nxsup                 number of super-blocks in X
     * @ param nysup                 number of super-blocks in Y
     * @ param nzsup                 number of super-blocks in Z
     * @ param xmnsup origin (minimum) of super-block grid
     * @ param ymnsup
     * @ param zmnsup 
     * @ param xsizsup super-block sizes
     * @ param ysizsup
     * @ param zsizsup 
     * @ param ixsbtosr offsets defining acceptable neighbor super-blocks (same length)
     * @ param iysbtosr
     * @ param izsbtosr
     * @ param nisb                  cumulative 0-based index array of length (nxsup*nysup*nzsup + 1):
     *                              nisb[0]=0, nisb[last]=N; block b contains rows [nisb[b], nisb[b+1]-1].
     * @return                      List with [ datacoord(M x 3), datavalue(M x K) ]
     */
    public List<double[][]> search(
            double[][] datacoord,
            double[][] datavalue,
            double[] coord,
            double[][] searchRotationMatrix,
            int octant,
            int ndata//,
           // int nxsup, int nysup, int nzsup,
//            double xmnsup, double ymnsup, double zmnsup,
//            double xsizsup, double ysizsup, double zsizsup,
//            int[] ixsbtosr, int[] iysbtosr, int[] izsbtosr,
//            int[] nisb
    ) {

        // ---- Basic validations ----
        if (datacoord == null || datacoord.length == 0) {
            return Arrays.asList(new double[0][3], new double[0][0]);
        }
        int N = datacoord.length;
        if (datavalue == null || datavalue.length != N) {
            throw new IllegalArgumentException("datavalue must have the same number of rows as datacoord.");
        }
        if (datacoord[0].length != 3) {
            throw new IllegalArgumentException("datacoord must be N x 3 (x,y,z).");
        }
        int K = datavalue[0].length;
        if (coord == null || coord.length != 3) {
            throw new IllegalArgumentException("coord must be a double[3].");
        }
        if (searchRotationMatrix == null || searchRotationMatrix.length != 3
                || searchRotationMatrix[0].length != 3
                || searchRotationMatrix[1].length != 3
                || searchRotationMatrix[2].length != 3) {
            throw new IllegalArgumentException("searchRotationMatrix must be 3 x 3.");
        }
        if (ixsbtosr == null || iysbtosr == null || izsbtosr == null
                || ixsbtosr.length != iysbtosr.length
                || ixsbtosr.length != izsbtosr.length) {
            throw new IllegalArgumentException("ixsbtosr, iysbtosr, izsbtosr must have the same length.");
        }
        int nBlocks = nxsup * nysup * nzsup;
        if (nisb == null || nisb.length != nBlocks + 1) {
            throw new IllegalArgumentException("nisb length must be nxsup*nysup*nzsup + 1.");
        }
        if (nisb[0] != 0 || nisb[nisb.length - 1] != N) {
            throw new IllegalArgumentException("nisb must be cumulative 0-based: nisb[0]=0 and nisb[last]=N.");
        }

        // ---- FIRST SELECTION: super-block search ----

        // 1-based indices of the super-block containing 'coord' (as in MATLAB)
        int ix = clamp((int) Math.floor((coord[0] - xmnsup) / xsizsup + 1.5), 1, nxsup);
        int iy = clamp((int) Math.floor((coord[1] - ymnsup) / ysizsup + 1.5), 1, nysup);
        int iz = clamp((int) Math.floor((coord[2] - zmnsup) / zsizsup + 1.5), 1, nzsup);

        // Apply offsets and collect valid neighbor blocks (linearized 0-based)
        int L = ixsbtosr.length;
        List<Integer> candidateBlocks = new ArrayList<>(L);
        for (int k = 0; k < L; k++) {
            int ixx = ix + ixsbtosr[k];
            int iyy = iy + iysbtosr[k];
            int izz = iz + izsbtosr[k];
            if (ixx >= 1 && iyy >= 1 && izz >= 1 && ixx <= nxsup && iyy <= nysup && izz <= nzsup) {
                int blockIdx0 = (ixx - 1) + (iyy - 1) * nxsup + (izz - 1) * nxsup * nysup;
                candidateBlocks.add(blockIdx0);
            }
        }

        // Union of data indices for accepted blocks: for block b take [nisb[b], nisb[b+1]-1]
        List<Integer> firstIndices = new ArrayList<>();
        for (int b1 : candidateBlocks) {
            int start0 = nisb[b1];
            int end0Inclusive = nisb[b1 + 1] - 1;
            for (int idx = start0; idx <= end0Inclusive; idx++) {
                firstIndices.add(idx);
            }
        }

        // Apply first-stage selection
        double[][] datacoord1, datavalue1;
        if (firstIndices.isEmpty()) {
            return Arrays.asList(new double[0][3], new double[0][K]);
        } else {
            datacoord1 = selectRows(datacoord, firstIndices);
            datavalue1 = selectRows(datavalue, firstIndices);
        }

        // ---- SECOND SELECTION: radius/angles/octants ----

        int M = datacoord1.length;
        if (M == 0) {
            return Arrays.asList(new double[0][3], new double[0][K]);
        }

        // Compute reduced coordinates: (datacoord - coord) * searchRotationMatrix
        double[] rx = new double[M];
        double[] ry = new double[M];
        double[] rz = new double[M];
        double[] dist2 = new double[M];

        for (int i = 0; i < M; i++) {
            double dx1 = datacoord1[i][0] - coord[0];
            double dy1 = datacoord1[i][1] - coord[1];
            double dz1 = datacoord1[i][2] - coord[2];

            // row-vector times 3x3 matrix (v * M)
            double r0 = dx1 * searchRotationMatrix[0][0] + dy1 * searchRotationMatrix[1][0] + dz1 * searchRotationMatrix[2][0];
            double r1 = dx1 * searchRotationMatrix[0][1] + dy1 * searchRotationMatrix[1][1] + dz1 * searchRotationMatrix[2][1];
            double r2 = dx1 * searchRotationMatrix[0][2] + dy1 * searchRotationMatrix[1][2] + dz1 * searchRotationMatrix[2][2];

            rx[i] = r0; ry[i] = r1; rz[i] = r2;
            dist2[i] = r0 * r0 + r1 * r1 + r2 * r2; // squared distance in reduced space
        }

        // Build sectors (octants) or single sector
        int nsector = (octant == 0) ? 1 : 8;
        List<List<Integer>> sectors = new ArrayList<>(nsector);
        for (int s = 0; s < nsector; s++) sectors.add(new ArrayList<>());

        if (octant == 0) {
            // Single sector: all points
            for (int i = 0; i < M; i++) sectors.get(0).add(i);
        } else {
            // Eight octants: sign-based partition ( >0 vs <=0 )
            for (int i = 0; i < M; i++) {
                boolean px = rx[i] > 0;
                boolean py = ry[i] > 0;
                boolean pz = rz[i] > 0;

                int sector;
                if (px && py && pz) sector = 1;
                else if (px && py && !pz) sector = 2;
                else if (px && !py && pz) sector = 3;
                else if (px && !py && !pz) sector = 4;
                else if (!px && py && pz) sector = 5;
                else if (!px && py && !pz) sector = 6;
                else if (!px && !py && pz) sector = 7;
                else sector = 8;

                sectors.get(sector - 1).add(i);
            }
        }

        // For each sector: sort by distance, keep only within radius (dist2 < 1), take up to 'ndata'
        List<Integer> finalIndices = new ArrayList<>();
        for (int s = 0; s < nsector; s++) {
            List<Integer> idxs = sectors.get(s);
            if (idxs.isEmpty()) continue;

            // Sort by increasing squared distance
            idxs.sort(Comparator.comparingDouble(i -> dist2[i]));

            // Keep those within unit radius, up to ndata
            int taken = 0;
            for (int i : idxs) {
                if (dist2[i] < 1.0) {
                    finalIndices.add(i);
                    if (++taken >= ndata) break;
                } else {
                    // Since sorted, we can break as soon as we exceed radius
                    break;
                }
            }
        }

        // Apply second-stage selection
        double[][] datacoord2, datavalue2;
        if (finalIndices.isEmpty()) {
            datacoord2 = new double[0][3];
            datavalue2 = new double[0][K];
        } else {
            datacoord2 = selectRows(datacoord1, finalIndices);
            datavalue2 = selectRows(datavalue1, finalIndices);
        }

        return Arrays.asList(datacoord2, datavalue2);
    }

    // ---- Utility methods ----

    /** Clamp integer value to [lo, hi]. */
    private int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** Select rows from a 2D double matrix (0-based row indices). */
    private double[][] selectRows(double[][] src, List<Integer> rows) {
        int r = rows.size();
        int c = (src.length == 0 ? 0 : src[0].length);
        double[][] out = new double[r][c];
        for (int i = 0; i < r; i++) {
            int idx = rows.get(i);
            System.arraycopy(src[idx], 0, out[i], 0, c);
        }
        return out;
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
    
  
    public double[][] cova(double it, double[][] h, double b) {
        
        double epsilon = 1e-12;
        // Basic checks
        if (h == null || h.length == 0 || h[0] == null) {
            throw new IllegalArgumentException("Input matrix h must be non-null and rectangular.");
        }
        int rows = h.length;
        int cols = h[0].length;
        for (int i = 1; i < rows; i++) {
            if (h[i].length != cols) {
                throw new IllegalArgumentException("Input matrix h must have consistent row lengths.");
            }
        }

        // Prepare output matrix C with same shape
        double[][] C = new double[rows][cols];

        // --------------------------------------------------------------------------------------
        // Model selection (mirrors MATLAB's if-elseif ladder using thresholds on 'it')
        // --------------------------------------------------------------------------------------

        if (it < 2) {
            // Spherical model
            // C = 1 - 1.5*min(h,1) + 0.5*(min(h,1).^3)
            double[][] m = minElementwise(h, 1.0);
            double[][] m3 = matrix_pow(m, 3.0);
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    C[i][j] = 1.0 - 1.5 * m[i][j] + 0.5 * m3[i][j];
                }
            }

        } else if (it < 3) {
            // Exponential model
            // C = exp(-h)
            C = matrix_exp(multiply_scalar(h, -1.0));

        } else if (it < 4) {
            // Gamma model
            // C = 1./(1+h).^b
            double[][] onePlusH = matrix_add(h, 1.0);
            double[][] denom = matrix_pow(onePlusH, b);
            C = safeReciprocal(denom, epsilon);

        } else if (it < 5) {
            // Stable model
            // C = exp(-h.^b)
            double[][] hPowB = matrix_pow(h, b);
            C = matrix_exp(multiply_scalar(hPowB, -1.0));

        } else if (it < 6) {
            // Cubic model
            // C = 1 - 7*(min(h,1).^2) + 35/4*(min(h,1).^3) - 7/2*(min(h,1).^5) + 3/4*(min(h,1).^7)
            double[][] m = minElementwise(h, 1.0);
            double[][] m2 = matrix_pow(m, 2.0);
            double[][] m3 = matrix_pow(m, 3.0);
            double[][] m5 = matrix_pow(m, 5.0);
            double[][] m7 = matrix_pow(m, 7.0);
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    C[i][j] = 1.0
                            - 7.0 * m2[i][j]
                            + (35.0 / 4.0) * m3[i][j]
                            - (7.0 / 2.0) * m5[i][j]
                            + (3.0 / 4.0) * m7[i][j];
                }
            }

        } else if (it < 7) {
            // Gaussian model
            // C = exp(-h.^2)
            double[][] h2 = matrix_pow(h, 2.0);
            C = matrix_exp(multiply_scalar(h2, -1.0));

        } else if (it < 8) {
            // Cardinal sine model
            // C = sin(h)./(h+epsilon)
            double[][] sinH = matrix_sin(h);
            double[][] denom = matrix_add(h, eps);
            C = elementWiseDivision(sinH, denom);

        } else if (it < 9) {
            // J-Bessel model
            // C = (h/2).^(-b) * gamma(b+1) .* besselj(b, h+epsilon)
            // Element-wise operations:
            double gammaB1 = gamma(b + 1.0);
            double[][] hDiv2 = multiply_scalar(h, 0.5);
            double[][] hDiv2PowMinusB = matrix_pow(hDiv2, -b);
            double[][] hPlusEps = matrix_add(h, epsilon);
            double[][] J = besselJElementwise(b, hPlusEps); // requires special function implementation
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    C[i][j] = hDiv2PowMinusB[i][j] * gammaB1 * J[i][j];
                }
            }

        } else if (it < 10) {
            // K-Bessel model
            // C = ((h/2).^b) * 2/gamma(b) .* besselk(b, h+epsilon)
            double gammaB = gamma(b);
            if (gammaB == 0.0 || Double.isInfinite(gammaB) || Double.isNaN(gammaB)) {
                throw new IllegalArgumentException("gamma(b) is invalid for b=" + b);
            }
            double scale = 2.0 / gammaB;
            double[][] hDiv2 = multiply_scalar(h, 0.5);
            double[][] hDiv2PowB = matrix_pow(hDiv2, b);
            double[][] hPlusEps = matrix_add(h, eps);
            double[][] K = besselKElementwise(b, hPlusEps); // requires special function implementation
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    C[i][j] = hDiv2PowB[i][j] * scale * K[i][j];
                }
            }

        } else if (it < 11) {
            // Generalized Cauchy model
            // C = 1./(1+h.^2).^b
            double[][] h2 = matrix_pow(h, 2.0);
            double[][] onePlusH2 = matrix_add(h2, 1.0);
            double[][] denom = matrix_pow(onePlusH2, b);
            C = safeReciprocal(denom, epsilon);

        } else if (it < 12) {
            // Exponential sine model
            // C = sin(pi/2 * exp(-h))
            double[][] negH = multiply_scalar(h, -1.0);
            double[][] expNegH = matrix_exp(negH);
            double[][] arg = multiply_scalar(expNegH, Math.PI / 2.0);
            C = matrix_sin(arg);

        } else if (it < 13) {
            // Linear model
            // C = -h
            C = multiply_scalar(h, -1.0);

        } else if (it < 14) {
            // Power model
            // k = ceil(b/2); C = (-1).^k * h.^b
            int k = (int) Math.ceil(b / 2.0);
            double sign = (k % 2 == 0) ? 1.0 : -1.0; // (-1)^k
            double[][] hPowB = matrix_pow(h, b);
            C = multiply_scalar(hPowB, sign);

        } else if (it < 15) {
            // Mixed power model
            // h = (h==1).*(h+epsilon) + (h~=1).*h; C = (1 - h.^b)./log(h)
            double[][] hAdjusted = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    double hij = h[i][j];
                    hAdjusted[i][j] = (Math.abs(hij - 1.0) < 1e-15) ? (hij + epsilon) : hij;
                }
            }
            double[][] hPowB = matrix_pow(hAdjusted, b);
            double[][] num = matrix_add(multiply_scalar(hPowB, -1.0), 1.0); // 1 - h^b
            double[][] denom = logElementwise(hAdjusted, epsilon);                // log(h)
            C = elementWiseDivision(num, denom);

        } else if (it < 16) {
            // Spline model
            // k = ceil(b/2); C = (-1).^(k+1) * h.^b .* log(h+epsilon)
            int k = (int) Math.ceil(b / 2.0);
            double sign = ((k + 1) % 2 == 0) ? 1.0 : -1.0; // (-1)^(k+1)
            double[][] hPowB = matrix_pow(h, b);
            double[][] logH = logElementwise(matrix_add(h, eps), 0.0);
            double[][] prod = elementWiseMultiply(hPowB, logH);
            C = multiply_scalar(prod, sign);

        } else {
            // Unavailable covariance model
            throw new IllegalArgumentException("Unavailable covariance model for it=" + it);
        }

        return C;
    }
    /** EN: Element-wise minimum with a scalar (min(h, scalar)) */
    private double[][] minElementwise(double[][] h, double scalar) {
        int r = h.length, c = h[0].length;
        double[][] out = new double[r][c];
        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++) {
                out[i][j] = Math.min(h[i][j], scalar);
            }
        }
        return out;
    }
/** EN: Element-wise natural log; option to add epsilon externally if desired */
    private  double[][] logElementwise(double[][] h, double extraEps) {
        int r = h.length, c = h[0].length;
        double[][] out = new double[r][c];
        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++) {
                out[i][j] = Math.log(h[i][j] + extraEps);
            }
        }
        return out;
    }
/**
     * EN: Element-wise Bessel J of order 'nu' evaluated at each entry of 'x'.
     *     Tries Apache Commons Math via reflection; otherwise throws.
     */
    private  double[][] besselJElementwise(double nu, double[][] x) {
        int r = x.length, c = x[0].length;
        double[][] out = new double[r][c];

        // Try Apache Commons Math: org.apache.commons.math3.special.BesselJ
        Object besselJObj = null;
        java.lang.reflect.Method valueMethod = null;
        try {
            Class<?> clazz = Class.forName("org.apache.commons.math3.special.BesselJ");
            besselJObj = clazz.getConstructor(double.class).newInstance(nu);
            valueMethod = clazz.getMethod("value", double.class);
        } catch (Exception e) {
            throw new UnsupportedOperationException(
                    "BesselJ (J-Bessel model) requires Apache Commons Math (org.apache.commons.math3.special.BesselJ). " +
                    "Please add the dependency or provide an implementation.");
        }

        try {
            for (int i = 0; i < r; i++) {
                for (int j = 0; j < c; j++) {
                    double val = (double) valueMethod.invoke(besselJObj, x[i][j]);
                    out[i][j] = val;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error invoking BesselJ.value via reflection: " + e.getMessage(), e);
        }
        return out;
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
/** EN: Safe element-wise reciprocal 1./M with epsilon guard to avoid division-by-zero blow-ups */
    private  double[][] safeReciprocal(double[][] M, double eps) {
        int r = M.length, c = M[0].length;
        double[][] out = new double[r][c];
        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++) {
                double denom = M[i][j];
                if (Math.abs(denom) < eps) denom = (denom >= 0 ? eps : -eps);
                out[i][j] = 1.0 / denom;
            }
        }
        return out;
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
                        
                        double[] slope = generateSlope(sigma[i], maxnum,state[j]);//bring in the slope seed!!
                        
                        for (int row = 0; row < m; row++) {
                            int idx = (int)intervalNumber[row][lineIdx]-1;
                            if(idx<0||idx>=slope.length){
                                scriviMatriceSuFile(all_offset,Tough2ViewerPRJ.AppFiles.work("all_offset.txt"));
                                scriviMatriceSuFile(offset,Tough2ViewerPRJ.AppFiles.work("offset.txt"));
                                scriviMatriceSuFile(x_meno_offset,Tough2ViewerPRJ.AppFiles.work("all_offset.txt"));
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
            String[] tokens = line.trim().split("\t|,|\\s+"); // supports tabs, commas or spaces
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
            String[] tokens = line.trim().split("\t|,|\\s+"); // supports tabs, commas or spaces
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
 * @return Map<String, double[][]> with keys "matrix", "datacoord", String[]
 * @throws IOException if file reading fails
 */
private Map<String, Object> readMatrix(String inputFile,boolean withheader) throws IOException {
    List<double[]> matrixList = new ArrayList<>();
    //List<double[]> datacoordList = new ArrayList<>();
    String[] header_str=null;
    boolean header_read=true;
    try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue; // Skip comments and empty lines
            }

            String[] parts = line.split("\\s+");
            //case 1
            if(withheader&&header_read)
            {
                header_str=parts;
                header_read=false;
                continue;
            }
            //case 2 we have an header?
            double[] fullRow = tryParseNumericRow(parts);
            if(fullRow==null)continue;
            
//            double[] fullRow = new double[parts.length];
//            for (int i = 0; i < parts.length; i++) {
//                fullRow[i] = Double.parseDouble(parts[i]);
//            }
            matrixList.add(fullRow);

//            // First 3 columns
//            double[] firstThree = new double[3];
//            for (int i = 0; i < 3; i++) {
//                firstThree[i] = fullRow[i];
//            }
//            datacoordList.add(firstThree);
        }
    }

    // Convert lists to arrays
    double[][] matrix1 = new double[matrixList.size()][];
    for (int i = 0; i < matrixList.size(); i++) {
        matrix1[i] = matrixList.get(i);
    }

//    double[][] datacoord1 = new double[datacoordList.size()][3];
//    for (int i = 0; i < datacoordList.size(); i++) {
//        datacoord1[i] = datacoordList.get(i);
//    }

    // Return both matrices in a map
    Map<String, Object> result = new HashMap<>();
    result.put("matrix", matrix1);
    result.put("header", header_str);

    return result;
}

/**
     * Tries to convert all tokens to double.
     * Returns:
     *  - a double[] if all tokens are numeric;
     *  - null if at least one token is non-numeric (used for header auto-detection/skip).
     *
     * Notes:
     *  - To support locales with decimal comma, enable normalization below.
     *  - To support special tokens like NaN/Inf, add handling as commented below.
     */
    private double[] tryParseNumericRow(String[] parts) {
        double[] numericRow = new double[parts.length];

        for (int i = 0; i < parts.length; i++) {
            String token = parts[i];
            if (token.isEmpty()) {
                // Empty token → treat the whole line as non-numeric
                return null;
            }

            // Enable this if you need to accept "1,23" as 1.23
            // token = token.replace(',', '.');

            // Optional handling of NaN/Inf (uncomment if needed)
            // if (token.equalsIgnoreCase("NaN")) {
            //     numericRow[i] = Double.NaN;
            //     continue;
            // }
            // if (token.equalsIgnoreCase("Inf") || token.equalsIgnoreCase("+Inf")
            //     || token.equalsIgnoreCase("Infinity") || token.equalsIgnoreCase("+Infinity")) {
            //     numericRow[i] = Double.POSITIVE_INFINITY;
            //     continue;
            // }
            // if (token.equalsIgnoreCase("-Inf") || token.equalsIgnoreCase("-Infinity")) {
            //     numericRow[i] = Double.NEGATIVE_INFINITY;
            //     continue;
            // }

            try {
                numericRow[i] = Double.parseDouble(token);
            } catch (NumberFormatException nfe) {
                // At least one non-numeric token → signal caller to treat this as a non-numeric line
                return null;
            }
        }
        return numericRow;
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
                writer.newLine(); // New line after each row
            }
        } catch (IOException e) {
            System.err.println("Error while writing file: " + e.getMessage());
            Tough2ViewerPRJ.ErrorReporter.report(e);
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
    public  double[][] sliceRows(double[][] array,int start, int end) {
        int nr=array.length;
        int nc=array[0].length;
        double [][] matrix=new double[end-start][nc];
        for(int j=0;j<end-start;j++)
        { 
            for(int i=0;i<nc;i++)
            {
                matrix[j][i]=array[j+start][i];
            }    
            
            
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
        // New dimensions
        int newRows = ng; // 25
        
        double[][] reshaped = new double[newRows][newCols];

        // Fill column by column (as in MATLAB)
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
       
// Computation of the mean per column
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

    // Generate ±1 steps
    for (int j = 0; j < maxnum; j++) {
        steps[j] = (randn[j][0] > 0) ? 1 : -1;
    }

    // Compute cumulative sum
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
            writer.write(formatLine(fileWithCondiotiningData ,"conditioning data file",commentColumn));
            writer.write(formatLine(nst_coord_colx + " " + nst_coord_coly + " " + nst_coord_colz ,"coordinate columns",commentColumn));
            writer.write(formatLine(Integer.toString(yvariable_col) ,"column for Gaussian data",commentColumn));
            writer.write(formatLine(limits[0] + " " + limits[1] ,"trimming limits",commentColumn));
            writer.write(formatLine(fileWith_nscore_transorm,"transformation table file",commentColumn));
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
            Tough2ViewerPRJ.ErrorReporter.report(e);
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
    private static int parInt(String t) {
        return (int) Math.round(parDbl(t));
    }

    private static double parDbl(String t) {
        // Fortran style exponents (1.0D3) and a decimal comma are accepted
        return Double.parseDouble(t.replace('D', 'E').replace('d', 'e').replace(',', '.'));
    }

    /**
     * Reads a TBSIM parameter file. Returns false (after telling the user which
     * line is wrong) when the file cannot be read completely.
     */
    public boolean ParameterReadFromFile(String filename) {
        int lineNumber = 0;
        String line = "";
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            int lineIndex = 0;
            int modelIndex = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                // Skip empty lines and header
                if (line.trim().isEmpty() || line.contains("START OF PARAMETERS:") || line.contains("Parameters for TBSIM") || line.contains("*****")) {
                    continue;
                }
                // Remove comment
                int commentPos = line.indexOf('%');
                if (commentPos != -1) {
                    line = line.substring(0, commentPos);
                }
                // Leading and trailing blanks must go in every case (not only when there is a comment)
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] tokens = line.split("[\\s,]+");
                // After the last parameter the file only lists the available model types
                if (lineIndex >= 15 + (model == null ? 0 : model.length) + 10) {
                    break;
                }

                switch (lineIndex) {
                    case 0: scattered = tokens[0].equals("1"); break;
                    case 1: fileWithCoordinates = line; break; // names may contain blanks
                    case 2:
                        coord_colx = parInt(tokens[0]);
                        coord_coly = parInt(tokens[1]);
                        coord_colz = parInt(tokens[2]);
                        break;
                    case 3:
                        x0 = parDbl(tokens[0]);
                        y0 = parDbl(tokens[1]);
                        z0 = parDbl(tokens[2]);
                        break;
                    case 4:
                        nx = parInt(tokens[0]);
                        ny = parInt(tokens[1]);
                        nz = parInt(tokens[2]);
                        break;
                    case 5:
                        dx = parDbl(tokens[0]);
                        dy = parDbl(tokens[1]);
                        dz = parDbl(tokens[2]);
                        break;
                    case 6:
                        nd[0] = parInt(tokens[0]);
                        nd[1] = parInt(tokens[1]);
                        nd[2] = parInt(tokens[2]);
                        break;
                    case 7: fileWithCondiotiningData = line; break;
                    case 8:
                        nst_coord_colx = parInt(tokens[0]);
                        nst_coord_coly = parInt(tokens[1]);
                        nst_coord_colz = parInt(tokens[2]);
                        break;
                    case 9: yvariable_col = parInt(tokens[0]); break;
                    case 10:
                        limits[0] = parDbl(tokens[0]);
                        limits[1] = parDbl(tokens[1]);
                        break;
                    case 11: fileWith_nscore_transorm = line; break;
                    case 12:
                        zmin = parDbl(tokens[0]);
                        zmax = parDbl(tokens[1]);
                        break;
                    case 13:
                        tail[0] = parInt(tokens[0]);
                        tail[1] = parInt(tokens[1]);
                        break;
                    case 14:
                        int nStruct = parInt(tokens[0]);
                        if (nStruct < 1) {
                            throw new NumberFormatException("number of structures must be at least 1");
                        }
                        nugget = parDbl(tokens[1]);
                        model = new double[nStruct][7];
                        cc = new double[nStruct];
                        b = new double[nStruct];
                        nlines = new int[nStruct];
                        break;
                    default:
                        if (modelIndex < model.length) {
                            model[modelIndex][0] = parDbl(tokens[0]);
                            cc[modelIndex] = parDbl(tokens[1]);
                            for (int i = 0; i < 6; i++) {
                                model[modelIndex][i + 1] = parDbl(tokens[i + 2]);
                            }
                            b[modelIndex] = parDbl(tokens[8]);
                            nlines[modelIndex] = parInt(tokens[9]);
                            modelIndex++;
                        } else {
                            int rel = lineIndex - (15 + model.length);
                            switch (rel) {
                                case 0: nrealiz = parInt(tokens[0]); break;
                                case 1: seed = parInt(tokens[0]); break;
                                case 2:
                                    radius[0] = parDbl(tokens[0]);
                                    radius[1] = parDbl(tokens[1]);
                                    radius[2] = parDbl(tokens[2]);
                                    break;
                                case 3:
                                    angles[0] = parDbl(tokens[0]);
                                    angles[1] = parDbl(tokens[1]);
                                    angles[2] = parDbl(tokens[2]);
                                    break;
                                case 4: octant = parInt(tokens[0]); break;
                                case 5: ndata = parInt(tokens[0]); break;
                                case 6: output_filename = line; break;
                                case 7: nbdecimal = parInt(tokens[0]); break;
                                case 8: header = parInt(tokens[0]); break;
                                case 9: ntok = parInt(tokens[0]); break;
                            }
                        }
                        break;
                }
                lineIndex++;
            }
            if (model == null || lineIndex < 15 + model.length + 10) {
                throw new NumberFormatException("the file is incomplete: " + lineIndex + " parameter lines were found");
            }
            System.out.println("Parameters read successfully from: " + filename);
            return true;
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            Tough2ViewerPRJ.ErrorReporter.report(e);
            javax.swing.JOptionPane.showMessageDialog(null, "The parameter file could not be read.\n" + e.getMessage(),
                    "TBSIM parameters", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            String msg = "The parameter file is not valid (line " + lineNumber + "):\n" + line + "\n" + e.getMessage();
            System.err.println(msg);
            javax.swing.JOptionPane.showMessageDialog(null, msg, "TBSIM parameters", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    private  final double EULER_GAMMA = 0.5772156649015328606;

    /**
     * EN: Element-wise modified Bessel function of the second kind K_nu(x).
     *     This implementation covers small, moderate, and large x using:
     *       - Small-argument expansion when x is tiny,
     *       - Asymptotic expansion when x is large,
     *       - Relation with I_nu for intermediate x (non-integer nu).
     *
     *     Notes:
     *       - Domain: x > 0. Returns NaN for x <= 0 (not defined).
     *       - For nu near integers, we avoid singular sin(pi*nu) by a tiny offset.
     *       - For extremely large x, we truncate the asymptotic series after a few terms.
     */
private double[][] besselKElementwise(double nu, double[][] x) {
    int r = x.length, c = x[0].length;
    double[][] out = new double[r][c];

    for (int i = 0; i < r; i++) {
        for (int j = 0; j < c; j++) {
            double xv = x[i][j];
            out[i][j] = besselKSingle(nu, xv);
        }
    }
    return out;
}

    /** EN: Single-value K_nu(x): dispatch by x regime with careful guards. */
    private double besselKSingle(double nu, double x) {
        if (x <= 0.0) {
            return Double.NaN; // K_nu(x) undefined for non-positive x
        }

        // Thresholds for regime selection (you can tune these if needed)
        final double SMALL_X = 1e-6;
        final double LARGE_X = 50.0;

        // 1) Very small x: use small-argument expansion
        if (x < SMALL_X) {
            // For non-integer nu:
            if (!isNearInteger(nu)) {
                // K_nu(x) ~ 0.5*Gamma(nu)*(x/2)^(-nu) + 0.5*Gamma(-nu)*(x/2)^(nu)
                double half = 0.5 * x;
                double term1 = 0.5 * gamma(nu) * Math.pow(half, -nu);
                double term2 = 0.5 * gamma(-nu) * Math.pow(half,  nu);
                return term1 + term2;
            } else {
                // Special case near integer orders, especially nu ~ 0
                int n = (int) Math.round(nu);
                if (n == 0) {
                    // K0(x) ~ -ln(x/2) - gamma + O(x^2)
                    return -Math.log(x / 2.0) - EULER_GAMMA;
                } else if (n == 1) {
                    // K1(x) ~ 1/x + O(x * log x)
                    return 1.0 / x;
                } else {
                    // For higher integer orders near 0, fallback to slight offset on nu
                    double nud = n + 1e-8; // tiny offset to avoid sin(pi*nu)=0
                    return besselKViaI(nud, x);
                }
            }
        }

        // 2) Very large x: use asymptotic expansion
        if (x > LARGE_X) {
            // K_nu(x) ~ sqrt(pi/(2x)) * e^{-x} * [1 + (4nu^2 -1)/(8x) + (4nu^2 -1)(4nu^2 -9)/(2!(8x)^2) + ...]
            double pref = Math.sqrt(Math.PI / (2.0 * x)) * Math.exp(-x);
            double mu = 4.0 * nu * nu;
            double t1 = (mu - 1.0) / (8.0 * x);
            double t2 = (mu - 1.0) * (mu - 9.0) / (2.0 * Math.pow(8.0 * x, 2));
            double series = 1.0 + t1 + t2; // truncate after 2 correction terms
            return pref * series;
        }

        // 3) Moderate x: use the relation with I_nu for non-integer nu
        if (!isNearInteger(nu)) {
            return besselKViaI(nu, x);
        } else {
            // For nu near integers, avoid singularity via tiny offset
            double nud = nu + 1e-8 * (nu >= 0 ? 1.0 : -1.0);
            return besselKViaI(nud, x);
        }
    }

    /** EN: Use K_nu(x) = (pi/2) * (I_{-nu}(x) - I_{nu}(x)) / sin(pi*nu) */
    private double besselKViaI(double nu, double x) {
        double s = Math.sin(Math.PI * nu);
        if (Math.abs(s) < 1e-15) {
            // Guard against accidental singularity
            nu += 1e-8;
            s = Math.sin(Math.PI * nu);
        }
        double Ipos = besselI(nu, x);
        double Ineg = besselI(-nu, x);
        return (Math.PI / 2.0) * (Ineg - Ipos) / s;
    }

    /**
     * EN: Modified Bessel function of the first kind I_nu(x), via power series:
     *     I_nu(x) = sum_{k=0}^\infty ( (x/2)^{2k+nu} / (Gamma(k+1) * Gamma(k+nu+1)) )
     *     We stop when the term is small relative to the running sum or after max iterations.
     *     This converges well for moderate |x|; for very large x it may overflow (we avoid via regime split).
     */
    private double besselI(double nu, double x) {
        // Handle simple case x ~ 0: I_nu(0) = 0 for nu > 0; I_0(0) = 1
        if (x == 0.0) {
            return (Math.abs(nu) < 1e-15) ? 1.0 : 0.0;
        }

        double half = x / 2.0;
        double sum = 0.0;
        double term;
        int k = 0;
        final int MAX_IT = 10000;        // generous upper bound
        final double REL_TOL = 1e-15;    // relative tolerance

        while (k < MAX_IT) {
            // term_k = (x/2)^(2k+nu) / (Gamma(k+1) * Gamma(k+nu+1))
            double num = Math.pow(half, 2.0 * k + nu);
            double den = gamma(k + 1.0) * gamma(k + nu + 1.0);

            // Guard against poles in Gamma for negative integer (k+nu+1). If encountered, break.
            if (Double.isNaN(den) || Double.isInfinite(den) || den == 0.0) {
                break;
            }

            term = num / den;
            sum += term;

            // Stop when term is tiny compared to sum
            if (Math.abs(term) < REL_TOL * Math.abs(sum)) {
                break;
            }
            k++;
        }
        return sum;
    }

    /** EN: Check if a double is close to an integer (within a tight tolerance). */
    private  boolean isNearInteger(double x) {
        double rx = Math.rint(x);
        return Math.abs(x - rx) < 1e-12;
    }
     
/*
 * ----------------------------------------------------------------------------------
 * Authors: Xavier Emery and Christian Lantuéjoul
 * Paper: "TBSIM: A computer program for conditional simulation of three-dimensional
 *         Gaussian random fields via the turning bands method"
 * ----------------------------------------------------------------------------------
 *
 * function weights = krige(datacoord,coord,model,cc,b,nugget,model_rotationmatrix,maxorder);
 *
 * ---------------------------------------------
 * Compute kriging weights at locations "coord"
 * ---------------------------------------------
 *
 * This program uses the following subroutine:
 *     cova.m : compute covariance values for reduced distances
 *
 * --------------------------------------------------------------------------------------
 */

/**
 * Java port of the MATLAB function {@code krige} that computes kriging weights with optional drift,
 * handling rotation matrices provided as a 3D array with shape {@code 3×3×nst}.
 */

    /**
     * Java port of MATLAB 'krige' function (3D coordinates, rotation as 3×3×nst).
     *
     * <p><b>MATLAB original behavior:</b> builds the kriging system with optional polynomial
     * drift constraints, computes the covariance blocks for each nested structure with rotation,
     * assembles the augmented linear system, and solves for the kriging weights.</p>
     *
     * <p><b>Assumptions:</b>
     * <ul>
     *   <li>Coordinates are 3D: {@code datacoord[n][3]} and {@code coord[p][3]}.</li>
     *   <li>{@code model_rotationmatrix} is {@code double[3][3][nst]}: a stack of 3×3 rotation matrices along the 3rd dimension.</li>
     *   <li>The covariance subroutine {@code Cova.cova(it, h, b)} exists and returns {@code double[][]} of same shape as {@code h}.</li>
     * </ul>
     * </p>
     *
     * @param datacoord            coordinates of the conditioning data, shape {@code n×3}
     * @param coord                coordinates of locations to estimate, shape {@code p×3}
     * @param model                per-structure descriptors, shape {@code nst×*}; the first column {@code model[s][0]} is the model code (double)
     * @param cc                   partial sills per nested structure, length {@code nst}
     * @param b                    range/shape parameter per structure for covariance, length {@code nst}
     * @param nugget               nugget effect (added to the diagonal of the left covariance block)
     * @param model_rotationmatrix rotation matrices per structure, shape {@code 3×3×nst}
     * @param maxorder             maximum polynomial drift order (non-negative integer)
     * @return                     kriging weights matrix of shape {@code n×p}; empty (size 0×0) if the system is singular due to insufficient data vs drift monomials
     *
     * <p><b>Step-by-step (English):</b>
     * <ol>
     *   <li>Compute the number of drift monomials {@code j} in 3D up to {@code maxorder}: {@code j = C(maxorder+3, 3)} (matches MATLAB gamma formula).</li>
     *   <li>Concatenate coordinates {@code x = [datacoord; coord]}.</li>
     *   <li>For each structure: extract 3×3 rotation {@code R} from {@code model_rotationmatrix[3][3][nst]}, rotate points, compute pairwise distances, evaluate covariance via {@code Cova.cova}, accumulate into {@code k}.</li>
     *   <li>Split {@code k} into left (data-data) {@code kLeft} and right (data-estimate) {@code k0}; add nugget to diagonal of {@code kLeft}.</li>
     *   <li>Build drift matrices {@code fl} (for data) and {@code fl0} (for estimate points).</li>
     *   <li>Assemble augmented system {@code K} and right-hand side {@code K0}; solve {@code K * W = K0} with LU pivoting.</li>
     *   <li>Return the top {@code n} rows of {@code W} as the kriging weights.</li>
     * </ol>
     * </p>
     */
    public   double[][] krige(
            double[][] datacoord,
            double[][] coord,
            double[][] model,
            double[] cc,
            double[] b,
            double nugget,
            double[][][] model_rotationmatrix,
            int maxorder
    ) {
        // -------------------------
        // Definition of parameters
        // -------------------------
        int n = datacoord.length;   // number of data
        int p = coord.length;       // number of points to estimate
        int nst = model.length;     // number of nested structures

        if (n == 0 || p == 0) return new double[0][0];
        if (datacoord[0].length != 3 || coord[0].length != 3) {
            throw new IllegalArgumentException("Coordinates must be 3D (columns = 3).");
        }
        if (cc.length != nst || b.length != nst) {
            throw new IllegalArgumentException("Arrays cc and b must have length nst.");
        }
        // Expect rotation shape 3×3×nst
        if (model_rotationmatrix.length != 3 || model_rotationmatrix[0].length != 3 || model_rotationmatrix[0][0].length != nst) {
            throw new IllegalArgumentException("model_rotationmatrix must be of shape 3\u00d73\u00d7nst (first dims 3\u00d73, third dim = nst).");
        }

        // j = floor(gamma(maxorder+4)/gamma(maxorder+1+eps)/6 + 0.1)
        // EN: Equivalent closed form in 3D: j = C(maxorder+3, 3)
        int j = binomialChoose(maxorder + 3, 3);

        if (j > n) {
            // MATLAB-like diagnostic and early return
            System.out.println();
            System.out.println("ERROR - Not enough data found in moving neighborhood. Conditioning kriging system is singular");
            System.out.println("        You should increase the search radius or the number of data per octant.");
            System.out.println();
            return new double[0][0];
        }

        // ---------------------------------------------------------------------------
        // Calculation of the left covariance matrix K and right covariance matrix K0
        // ---------------------------------------------------------------------------

        // x = [datacoord; coord] : coordinates of data + locations to estimate
        double[][] x = new double[n + p][3];
        for (int i = 0; i < n; i++) x[i] = Arrays.copyOf(datacoord[i], 3);
        for (int i = 0; i < p; i++) x[n + i] = Arrays.copyOf(coord[i], 3);

        // k accumulates covariance blocks across all nested structures
        double[][] k = new double[n][n + p];

        for (int s = 0; s < nst; s++) {
            // ------------------------------------------
            // Calculation of matrix of reduced rotated distances
            // ------------------------------------------
            // R = model_rotationmatrix(:,:,i);
            // EN: Extract 3×3 rotation block from a 3×3×nst array (first two dims are 3×3, third index is the structure).
            double[][] R = extractRotationMatrix3x3xN(model_rotationmatrix, s); // 3×3

            // t = x * R   (rotate all points for structure s)
            double[][] t = multiply(x, R); // (n+p)×3

            // t = t*t'; h = sqrt(max(0,-2*t+diag(t)*ones + ones*diag(t)'))
            // EN: Equivalent: compute pairwise Euclidean distances of rotated points; then keep only first n rows.
            double[][] h = pairwiseDistancesFirstNRows(t, n); // n×(n+p)

            // Evaluation of the current basic structure
            // C = cova(model(i,1), h, b(i));
            int typeCode = (int) Math.round(model[s][0]);   // MATLAB uses model(i,1); here first column
            double[][] C = cova(typeCode, h, b[s]);     // cova must return same shape as h

            // k = k + cc(i) * C
            addScaledMatrixInPlace(k, C, cc[s]);
        }

        // k0 = k(:,n+1:n+p)  (right member, data vs estimate points)
        // k  = k(:,1:n)      (left member, data vs data)
        double[][] k0 = submatrix(k, 0, n - 1, n, n + p - 1); // n×p
        double[][] kLeft = submatrix(k, 0, n - 1, 0, n - 1);  // n×n

        // k = k + nugget * eye(n)
        addNuggetToDiagonal(kLeft, nugget);

        // Build drift matrices fl (n×j) and fl0 (p×j)
        double[][] fl  = buildDriftMatrix(datacoord, maxorder); // n×j
        double[][] fl0 = buildDriftMatrix(coord,     maxorder); // p×j

        // k = [k fl; fl' zeros(j,j)];
        // k0= [k0; fl0'];
        double[][] K  = assembleAugmentedK(kLeft, fl);      // (n+j)×(n+j)
        double[][] K0 = assembleAugmentedRHS(k0, fl0);      // (n+j)×p

        // ----------------
        // Kriging weights
        // ----------------
        // weights = k\k0; weights = weights(1:n,1:p);
        double[][] W = solveLinearSystemMultipleRHS(K, K0);
        double[][] weights = submatrix(W, 0, n - 1, 0, p - 1);
        return weights;
    }

    // =========================================================================================
    // Helper methods (with Javadoc + English step-by-step comments)
    // =========================================================================================

    /**
     * Compute binomial coefficient {@code n choose k} exactly for small integers (using long arithmetic).
     *
     * @param n the top of binomial, non-negative integer
     * @param k the bottom of binomial, {@code 0 <= k <= n}
     * @return  the integer value of {@code n choose k}
     * @throws ArithmeticException if the result exceeds {@link Integer#MAX_VALUE}
     *
     * <p><b>EN:</b> We use symmetry to reduce multiplications and avoid overflow.</p>
     */
    private  int binomialChoose(int n, int k) {
        if (k < 0 || k > n) return 0;
        if (k == 0 || k == n) return 1;
        k = Math.min(k, n - k);
        long result = 1;
        for (int i = 1; i <= k; i++) {
            result = result * (n - k + i) / i;
        }
        if (result > Integer.MAX_VALUE) {
            throw new ArithmeticException("binomialChoose overflow for n=" + n + ", k=" + k);
        }
        return (int) result;
    }

    /**
     * Extract the 3×3 rotation matrix for a given structure index from a 3×3×nst array.
     *
     * @param rot a 3D array of shape {@code 3×3×nst}, where the third index selects the structure
     * @param s   the structure index (0-based), {@code 0 <= s < nst}
     * @return    a new {@code double[3][3]} rotation matrix for structure {@code s}
     *
     * <p><b>EN:</b> Reads {@code R[i][j] = rot[i][j][s]}. This matches MATLAB's {@code R = M(:,:,i)} when
     * the array is stored as first two dims 3×3, third dim = structure.</p>
     */
    private  double[][] extractRotationMatrix3x3xN(double[][][] rot, int s) {
        double[][] R = new double[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                R[i][j] = rot[i][j][s];
            }
        }
        return R;
    }

    

    /**
     * Compute pairwise Euclidean distances between the first {@code nFirst} rows and all rows of {@code t}.
     *
     * @param t       rotated coordinates matrix of shape {@code (n+p)×3}
     * @param nFirst  number of leading rows (data points) to compute against all rows
     * @return        distance matrix {@code h} of shape {@code nFirst×(n+p)}
     *
     * <p><b>EN:</b> Each entry {@code h[i][j]} equals {@code ||t[i] - t[j]||}. We guard against rounding by {@code max(0, d2)}.</p>
     */
    private  double[][] pairwiseDistancesFirstNRows(double[][] t, int nFirst) {
        int m = t.length; // n+p
        double[][] h = new double[nFirst][m];
        for (int i = 0; i < nFirst; i++) {
            for (int j = 0; j < m; j++) {
                double dx1 = t[i][0] - t[j][0];
                double dy1 = t[i][1] - t[j][1];
                double dz1 = t[i][2] - t[j][2];
                double d2 = dx1 * dx1 + dy1 * dy1 + dz1 * dz1;
                h[i][j] = Math.sqrt(Math.max(0.0, d2));
            }
        }
        return h;
    }

    /**
     * Accumulate scaled matrix: {@code k += scale * C}, element-wise.
     *
     * @param k     accumulator matrix to be updated, shape {@code r×c}
     * @param C     matrix to add (same shape as {@code k})
     * @param scale scalar multiplier
     *
     * <p><b>EN:</b> Matches MATLAB {@code k = k + cc(i)*C} semantics.</p>
     */
    private  void addScaledMatrixInPlace(double[][] k, double[][] C, double scale) {
        int r = k.length;
        int c = k[0].length;
        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++) {
                k[i][j] += scale * C[i][j];
            }
        }
    }

    /**
     * Extract a submatrix by inclusive ranges.
     *
     * @param M         source matrix
     * @param rowStart  start row (inclusive)
     * @param rowEnd    end row (inclusive)
     * @param colStart  start column (inclusive)
     * @param colEnd    end column (inclusive)
     * @return          submatrix of shape {@code (rowEnd-rowStart+1) × (colEnd-colStart+1)}
     *
     * <p><b>EN:</b> Uses {@link System#arraycopy(Object, int, Object, int, int)} for each row.</p>
     */
    private  double[][] submatrix(double[][] M, int rowStart, int rowEnd, int colStart, int colEnd) {
        int rows = rowEnd - rowStart + 1;
        int cols = colEnd - colStart + 1;
        double[][] S = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            System.arraycopy(M[rowStart + i], colStart, S[i], 0, cols);
        }
        return S;
    }

    /**
     * Add nugget effect (scalar) to the diagonal of a square matrix.
     *
     * @param A      square matrix to modify in-place, shape {@code n×n}
     * @param nugget scalar nugget value to add to each diagonal entry
     *
     * <p><b>EN:</b> Implements MATLAB {@code k = k + nugget * eye(n)}.</p>
     */
    private  void addNuggetToDiagonal(double[][] A, double nugget) {
        int n = A.length;
        for (int i = 0; i < n; i++) {
            A[i][i] += nugget;
        }
    }

    /**
     * Build the 3D drift monomial matrix up to a given maximum total order.
     *
     * @param coords   coordinates array of shape {@code (#points)×3}
     * @param maxorder maximum polynomial drift order (total degree), {@code >= 0}
     * @return         drift matrix of shape {@code (#points)×j}, where {@code j = C(maxorder+3, 3)}
     *
     * <p><b>EN:</b> Columns enumerate all triples (i1,i2,i3) with {@code i1+i2+i3 <= maxorder},
     * ordered lexicographically as in the original MATLAB loops. Each entry is
     * {@code x^i1 * y^i2 * z^i3} for the point coordinates.</p>
     */
    private  double[][] buildDriftMatrix(double[][] coords, int maxorder) {
        int n = coords.length;
        int j = binomialChoose(maxorder + 3, 3);
        double[][] fl = new double[n][j];

        int col = 0;
        for (int i1 = 0; i1 <= maxorder; i1++) {
            for (int i2 = 0; i2 <= maxorder - i1; i2++) {
                for (int i3 = 0; i3 <= maxorder - i1 - i2; i3++) {
                    for (int r = 0; r < n; r++) {
                        double v = Math.pow(coords[r][0], i1)
                                 * Math.pow(coords[r][1], i2)
                                 * Math.pow(coords[r][2], i3);
                        fl[r][col] = v;
                    }
                    col++;
                }
            }
        }
        return fl;
    }

    /**
     * Assemble the augmented kriging matrix {@code K = [kLeft, fl; fl^T, zeros(j,j)]}.
     *
     * @param kLeft left covariance block (data-data), shape {@code n×n}
     * @param fl    drift matrix for data, shape {@code n×j}
     * @return      augmented matrix {@code K} of shape {@code (n+j)×(n+j)}
     *
     * <p><b>EN:</b> Top-left is {@code kLeft}, top-right is {@code fl}, bottom-left is {@code fl^T},
     * bottom-right is a zero block (implicitly initialized).</p>
     */
    private  double[][] assembleAugmentedK(double[][] kLeft, double[][] fl) {
        int n = kLeft.length;
        int j = fl[0].length;
        double[][] K = new double[n + j][n + j];

        // Top-left: kLeft
        for (int i = 0; i < n; i++) {
            System.arraycopy(kLeft[i], 0, K[i], 0, n);
        }
        // Top-right: fl
        for (int i = 0; i < n; i++) {
            System.arraycopy(fl[i], 0, K[i], n, j);
        }
        // Bottom-left: fl^T
        for (int r = 0; r < j; r++) {
            for (int c = 0; c < n; c++) {
                K[n + r][c] = fl[c][r];
            }
        }
        // Bottom-right: zeros(j,j) by default
        return K;
    }

    /**
     * Assemble the augmented right-hand side {@code K0 = [k0; fl0^T]}.
     *
     * @param k0  right member (data vs estimate points), shape {@code n×p}
     * @param fl0 drift matrix for estimate points, shape {@code p×j}
     * @return    augmented RHS {@code K0} of shape {@code (n+j)×p}
     *
     * <p><b>EN:</b> The top block is {@code k0}, the bottom block is the transpose of {@code fl0}.</p>
     */
    private  double[][] assembleAugmentedRHS(double[][] k0, double[][] fl0) {
        int n = k0.length;
        int p = k0[0].length;
        int j = fl0[0].length;
        double[][] K0 = new double[n + j][p];

        // Top: k0
        for (int i = 0; i < n; i++) {
            System.arraycopy(k0[i], 0, K0[i], 0, p);
        }
        // Bottom: fl0^T
        for (int r = 0; r < j; r++) {
            for (int c = 0; c < p; c++) {
                K0[n + r][c] = fl0[c][r];
            }
        }
        return K0;
    }

    /**
     * Solve a linear system with multiple right-hand sides: {@code A * X = B}.
     *
     * @param A square coefficient matrix of shape {@code m×m}
     * @param B right-hand side matrix of shape {@code m×k}
     * @return  solution matrix {@code X} of shape {@code m×k}
     * @throws IllegalArgumentException if {@code A} is not square or the row count of {@code B} does not match
     * @throws ArithmeticException      if a singular pivot is detected during LU factorization
     *
     * <p><b>EN:</b> Performs LU decomposition with partial pivoting, applies permutation to {@code B},
     * then forward and back substitution to produce {@code X}. Suitable for kriging systems.</p>
     */
    private  double[][] solveLinearSystemMultipleRHS(double[][] A, double[][] B) {
        int m = A.length;
        if (A[0].length != m) throw new IllegalArgumentException("Matrix A must be square.");
        if (B.length != m) throw new IllegalArgumentException("RHS B must have same number of rows as A.");

        // Copy A -> LU
        double[][] LU = new double[m][m];
        for (int i = 0; i < m; i++) LU[i] = Arrays.copyOf(A[i], m);

        int[] piv = new int[m];
        for (int i = 0; i < m; i++) piv[i] = i;

        // LU factorization with partial pivoting
        for (int k = 0; k < m; k++) {
            // Pivot search
            int pivot = k;
            double max = Math.abs(LU[k][k]);
            for (int i = k + 1; i < m; i++) {
                double val = Math.abs(LU[i][k]);
                if (val > max) {
                    max = val;
                    pivot = i;
                }
            }
            if (Math.abs(LU[pivot][k]) < 1e-15) {
                throw new ArithmeticException("Singular matrix detected at column " + k + " (pivot ~ 0).");
            }
            // Swap rows
            if (pivot != k) {
                double[] tmp = LU[pivot]; LU[pivot] = LU[k]; LU[k] = tmp;
                int tp = piv[pivot]; piv[pivot] = piv[k]; piv[k] = tp;
            }
            // Elimination
            for (int i = k + 1; i < m; i++) {
                LU[i][k] /= LU[k][k];
                double factor = LU[i][k];
                for (int j = k + 1; j < m; j++) {
                    LU[i][j] -= factor * LU[k][j];
                }
            }
        }

        // Apply permutation to B -> PB
        int kCols = B[0].length;
        double[][] PB = new double[m][kCols];
        for (int i = 0; i < m; i++) {
            System.arraycopy(B[piv[i]], 0, PB[i], 0, kCols);
        }

        // Forward substitution: L * Y = PB
        double[][] Y = new double[m][kCols];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < kCols; j++) {
                double sum = PB[i][j];
                for (int k2 = 0; k2 < i; k2++) sum -= LU[i][k2] * Y[k2][j];
                Y[i][j] = sum; // L has unit diagonal
            }
        }

        // Back substitution: U * X = Y
        double[][] X = new double[m][kCols];
        for (int i = m - 1; i >= 0; i--) {
            for (int j = 0; j < kCols; j++) {
                double sum = Y[i][j];
                for (int k2 = i + 1; k2 < m; k2++) sum -= LU[i][k2] * X[k2][j];
                X[i][j] = sum / LU[i][i];
            }
        }
        return X;
    }
}



    
    
   




    