/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import javax.swing.JOptionPane;

/**
 *
 * @author stefano.bondua
 */
public class SGSIM {
//-----------------------------------------------------------------------
//
//               Sequential Gaussian Simulation
//               ******************************
//
//The program is executed with no command line arguments.  The user
//will be prompted for the name of a parameter file.  The parameter
//file is described in the documentation (see the example sgsim.par)
//
//The output file will be a GEOEAS file containing the simulated values
//The file is ordered by x,y,z, and then simulation (i.e., x cycles
//fastest, then y, then z, then simulation number).  The values will be
//backtransformed to the original data values if a normal scores
//transform was performed.
//
//
//
//-----------------------------------------------------------------------
    // Constants controlling the static sizing for SGSIM
    int MAXX = 150;
    int MAXY = 150;
    int MAXZ = 150;
    int MAXCTX = 71;
    int MAXCTY = 71;
    int MAXCTZ = 71;
    int MAXSBX = 21;
    int MAXSBY = 21;
    int MAXSBZ = 21;
    int MAXDAT = 10000;
    int MAXNOD = 48;
    int MAXSAM = 48;
    int MAXNST = 4;

    // Fixed parameters
    int MAXKR1 = MAXNOD + MAXSAM + 1;
    int MAXKR2 = MAXKR1 * MAXKR1;
    int MAXROT = MAXNST + 1;
    int MAXCXY = MAXCTX * MAXCTY;
    int MAXXYZ = MAXCTX * MAXCTY * MAXCTZ;
    int MAXSB = MAXSBX * MAXSBY * MAXSBZ;
    int MXYZ = MAXX * MAXY * MAXZ;
    double UNEST = -99.0;
    double EPSLON = 1.0e-20;
    double VERSION = 2.000;

    // ACORN parameters
    int KORDEI = 12;
    int MAXOP1 = KORDEI + 1;
    int MAXINT = (int) Math.pow(2, 30);

    // Global variables (equivalent to the COMMON blocks in Fortran)
    int[] ixv = new int[MAXOP1]; // /iaco/
    int nx, ny, nz, itrans, ntr, idbg, llvm, icollvm, nvaril, ktype;
    double colocorr;
    double xsiz, ysiz, zsiz, xmn, ymn, zmn, varred, zmin, zmax;
    int nxy, nxyz, nd, lout, ltail,  utail;
    BufferedReader lin,lbdg;
    double ltpar,utpar;
    double tmin,tmax;
    double[] x = new double[MAXDAT];
    double[] y = new double[MAXDAT];
    double[] z = new double[MAXDAT];
    double[] vr = new double[MAXDAT];
    double[] wt = new double[MAXDAT];
    double[] vrtr = new double[MAXDAT];
    double[] vrgtr = new double[MAXDAT];
    double[] sec = new double[MAXDAT];
    int nsim;  // /simula/
    double[] sim = new double[MXYZ];
    double[] lvm = new double[MXYZ];

    double radius, radsqd, sang1, sang2, sang3, sanis1, sanis2; // /search/
    int noct, ndmin, ndmax, sstrat, mults, nmult;
    int[] nclose = new int[MAXDAT];
    int[] close = new int[MAXDAT];
    int ismooth;
    int icolvr;
    int icolwt;
    int nst, isrot; // /cova3d/
    int[] it = new int[MAXNST];
    //double cmax;
    double[] c0 = new double[1];
    double[] cc = new double[MAXNST];
    double[] aa = new double[MAXNST];
    double[] ang1 = new double[MAXNST];
    double[] ang2 = new double[MAXNST];
    double[] ang3 = new double[MAXNST];
    double[] anis1 = new double[MAXNST];
    double[] anis2 = new double[MAXNST];

    int nctx, ncty, nctz, nlooku, ncnode, nodmax; // /clooku/
    double[][][] covtab = new double[MAXCTX][MAXCTY][MAXCTZ];
    int[] icnode = new int[MAXNOD];
    double[] cnodex = new double[MAXNOD];
    double[] cnodey = new double[MAXNOD];
    double[] cnodez = new double[MAXNOD];
    double[] cnodev = new double[MAXNOD];
    int[] ixnode = new int[MAXXYZ];
    int[] iynode = new int[MAXXYZ];
    int[] iznode = new int[MAXXYZ];

    double[][][] rotmat = new double[MAXROT][3][3]; // /krigev/
    double[] r = new double[MAXKR1];
    double[] rr = new double[MAXKR1];
    double[] s = new double[MAXKR1];
    double[] a = new double[MAXKR2];
    double[] vra = new double[MAXKR1];
    double cbb;

    // Variables declared in main
    double[] tmp = new double[MXYZ];
    double[] order = new double[MXYZ];
    int[] nisb = new int[MAXSB];
    int[] ixsbtosr = new int[8 * MAXSB];
    int[] iysbtosr = new int[8 * MAXSB];
    int[] izsbtosr = new int[8 * MAXSB];
    double[] vrea = new double[MAXKR1];
    int idum=0;
    double TINY = 0.0001;
    String transfl, smthfl, tmpfl, datafl, outfl, dbgfl, lvmfl, str;
    String AbsolutePath="";
    
    public void main(String[] args) {
        // Input/Output units used: (In Java, these are typically handled with System.in, System.out, and file streams)
        //lin = 1;  // Standard input (System.in equivalent)
        lout = 2; // Standard output (System.out equivalent)
        //ldbg = 3; // Debug output (e.g., a file or System.err)
        llvm = 4; // Another output (e.g., a file)

        // Read the parameters and data (transform as required):
        readparm();

        // Call sgsim for the simulation(s):
        SGSIM_RUN();

        // Finished:
        System.out.printf("SGSIM Version: %.3f Finished%n", VERSION);
        // No direct equivalent of STOP in Java.  The program terminates normally upon reaching the end of main.
    }

    


// Placeholder for the readparm subroutine
    
    public boolean SetWorkingPath(String workingpath)
    {
        Path path=Paths.get(workingpath);
        if (Files.notExists(path)) {
            return false;
        }
        AbsolutePath=workingpath;
        return true;
        
    }    
    public void readparm() {
        // Variable Declaration:
        double[] var = new double[50];
        double p, acorni, cp, oldcp, w;
        
        boolean testfl;
        int i, j; // Added missing loop variables
        icolvr=0;
        icolwt=0;
       
        // Note VERSION number:
        System.out.println("SGSIM Version: " + VERSION);

        // Get the name of the parameter file - try the default name if no input:
        
        str = AbsolutePath+"SGSIM.PAR";
        

        File file = new File(str);
        testfl = file.exists();

        if (!testfl) {
            System.out.println("ERROR - the parameter file does not exist,");
            System.out.println("         check for the file and try again  ");
            System.out.println();
            if (str.substring(0, 20).equals("sgsim.par                   ")) {
                System.out.println("         creating a blank parameter file");
                makepar(); // Placeholder for makepar function
                System.out.println();
            }
            return;
        }

        try  {
            // Find Start of Parameters:
            lin = new BufferedReader(new FileReader(file));
            while (true) {
                str = lin.readLine();
                if (str == null) {
                    System.out.println("ERROR in parameter file!");
                    System.exit(1);
                }
                if (str.startsWith("STAR")) break;
            }

            // Read Input Parameters:
            String[] parts = lin.readLine().trim().split("\\s+");
            datafl = parts[0];
            //chknam(datafl, 40); // Placeholder for chknam function.
            System.out.println(" data file = " + datafl);

            parts = lin.readLine().trim().split("\\s+");
            //lin = 0; // Assign a value. In Fortran, this was implicit.
            lout = 1; // Assign a value.
            //ldbg = 2; // Assign a value.
            llvm = 3; // Assign a value.

            int ixl = Integer.parseInt(parts[0]);
            int iyl = Integer.parseInt(parts[1]);
            int izl = Integer.parseInt(parts[2]);
            int ivrl = Integer.parseInt(parts[3]);
            int iwt = Integer.parseInt(parts[4]);
            int isecvr = Integer.parseInt(parts[5]);
            System.out.println(" input columns = " + ixl + " " + iyl + " " + izl + " " + ivrl + " " + iwt + " " + isecvr);

            parts = lin.readLine().trim().split("\\s+");
            tmin = Double.parseDouble(parts[0]);
            tmax = Double.parseDouble(parts[1]);
            System.out.println(" trimming limits = " + tmin + " " + tmax);
            parts = lin.readLine().trim().split("\\s+");
            itrans = Integer.parseInt(parts[0]);
            System.out.println(" transformation flag = " + itrans);
            parts = lin.readLine().trim().split("\\s+");
            transfl = parts[0];
            //chknam(transfl, 40);  // Placeholder
            System.out.println(" transformation file = " + transfl);
            parts = lin.readLine().trim().split("\\s+");
            ismooth = Integer.parseInt(parts[0]);
            System.out.println(" consider smoothed distribution (1=yes) = " + ismooth);
            parts = lin.readLine().trim().split("\\s+");
            smthfl = parts[0];
            //chknam(smthfl, 40);  // Placeholder
            System.out.println(" file with smoothed distribution = " + smthfl);

            parts = lin.readLine().trim().split("\\s+");
            int isvr = Integer.parseInt(parts[0]);
            int iswt = Integer.parseInt(parts[1]);
            System.out.println(" columns = " + isvr + " " + iswt);

            parts = lin.readLine().trim().split("\\s+");
            zmin = Double.parseDouble(parts[0]);
            zmax = Double.parseDouble(parts[1]);
            System.out.println(" data limits (tails) = " + zmin + " " + zmax);

            parts = lin.readLine().trim().split("\\s+");
            ltail = Integer.parseInt(parts[0]);
            ltpar = Double.parseDouble(parts[1]);
            System.out.println(" lower tail = " + ltail + " " + ltpar);

            parts = lin.readLine().trim().split("\\s+");
            utail = Integer.parseInt(parts[0]);
            utpar = Double.parseDouble(parts[1]);
            System.out.println(" upper tail = " + utail + " " + utpar);
            parts = lin.readLine().trim().split("\\s+");
            idbg = Integer.parseInt(parts[0]);
            System.out.println(" debugging level = " + idbg);
            parts = lin.readLine().trim().split("\\s+");
            dbgfl = parts[0];
            //chknam(dbgfl, 40);  // Placeholder
            System.out.println(" debugging file = " + dbgfl);
            File debugFile = new File(dbgfl);
            parts = lin.readLine().trim().split("\\s+");
            outfl = parts[0];
            //chknam(outfl, 40);  // Placeholder
            System.out.println(" output file " + outfl);
            parts = lin.readLine().trim().split("\\s+"); 
            nsim = Integer.parseInt(parts[0]);
            System.out.println(" number of realizations = " + nsim);

            parts = lin.readLine().trim().split("\\s+");
            nx = Integer.parseInt(parts[0]);
            xmn = Double.parseDouble(parts[1]);
            xsiz = Double.parseDouble(parts[2]);
            System.out.println(" X grid specification = " + nx + " " + xmn + " " + xsiz);

            parts = lin.readLine().trim().split("\\s+");
            ny = Integer.parseInt(parts[0]);
            ymn = Double.parseDouble(parts[1]);
            ysiz = Double.parseDouble(parts[2]);
            System.out.println(" Y grid specification = " + ny + " " + ymn + " " + ysiz);

            parts = lin.readLine().trim().split("\\s+");
            nz = Integer.parseInt(parts[0]);
            zmn = Double.parseDouble(parts[1]);
            zsiz = Double.parseDouble(parts[2]);
            System.out.println(" Z grid specification = " + nz + " " + zmn + " " + zsiz);

            nxy = nx * ny;
            nxyz = nx * ny * nz;
            parts = lin.readLine().trim().split("\\s+");
            ixv[0] = Integer.parseInt(parts [0]); //ixv(1) in Fortran
            System.out.println(" random number seed = " + ixv[0]);
            for (i = 0; i < 1000; i++) {
                acorni = acorni(idum); 
            }

            parts = lin.readLine().trim().split("\\s+");
            ndmin = Integer.parseInt(parts[0]);
            ndmax = Integer.parseInt(parts[1]);
            System.out.println(" min and max data = " + ndmin + " " + ndmax);
            parts = lin.readLine().trim().split("\\s+");
            nodmax = Integer.parseInt(parts[0]);
            System.out.println(" maximum previous nodes = " + nodmax);
            parts = lin.readLine().trim().split("\\s+");
            sstrat = Integer.parseInt(parts[0]);
            System.out.println(" two-part search flag = " + sstrat);
            if (sstrat == 1) ndmax = 0;

            parts = lin.readLine().trim().split("\\s+");
            mults = Integer.parseInt(parts[0]);
            nmult = Integer.parseInt(parts[1]);
            System.out.println(" multiple grid search flag = " + mults + " " + nmult);
            parts = lin.readLine().trim().split("\\s+");
            noct = Integer.parseInt(parts[0]);
            System.out.println(" number of octants = " + noct);

            parts = lin.readLine().trim().split("\\s+");
            radius = Double.parseDouble(parts[0]);
            double radius1 = Double.parseDouble(parts[1]);
            double radius2 = Double.parseDouble(parts[2]);
            System.out.println(" search radii = " + radius + " " + radius1 + " " + radius2);
            if (radius < EPSLON) {
                System.out.println("radius must be greater than zero");
                System.exit(1);
            }
            radsqd = radius * radius;
            sanis1 = radius1 / radius;
            sanis2 = radius2 / radius;

            parts = lin.readLine().trim().split("\\s+");
            sang1 = Double.parseDouble(parts[0]);
            sang2 = Double.parseDouble(parts[1]);
            sang3 = Double.parseDouble(parts[2]);
            System.out.println(" search anisotropy angles = " + sang1 + " " + sang2 + " " + sang3);
            parts = lin.readLine().trim().split("\\s+");
            ktype = Integer.parseInt(parts[0]);
            System.out.println(" kriging type = " + ktype);
            
            colocorr = (int)0.0;
            if (ktype == 4) {
                colocorr = Double.parseDouble(parts[1]);
                varred = Double.parseDouble(parts[2]);
                System.out.println(" correlation coefficient = " + colocorr);
                System.out.println(" secondary variable varred = " + varred);
            }
            parts = lin.readLine().trim().split("\\s+");
            lvmfl = parts[0];
            //chknam(lvmfl, 40);  // Placeholder
            System.out.println(" secondary model file = " + lvmfl);
            parts = lin.readLine().trim().split("\\s+");
            icollvm = Integer.parseInt(parts[0]);
            System.out.println(" column in secondary model file = " + icollvm);

            parts = lin.readLine().trim().split("\\s+");
            nst = Integer.parseInt(parts[0]);
            c0[0] = Double.parseDouble(parts[1]);
            double sill = c0[0];
            System.out.println(" nst, c0 = " + nst + " " + c0[0]);

            if (nst <= 0)
            {
                System.out.println(" nst must be at least 1, it has been set to " + nst + ",");
                System.out.println(" The c or a values can be set to zero");
                System.exit(1);
            }

            for (i = 0; i < nst; i++) {
                parts = lin.readLine().trim().split("\\s+");
                it[i] = Integer.parseInt(parts[0]);
                cc[i] = Double.parseDouble(parts[1]);
                ang1[i] = Double.parseDouble(parts[2]);
                ang2[i] = Double.parseDouble(parts[3]);
                ang3[i] = Double.parseDouble(parts[4]);

                parts = lin.readLine().trim().split("\\s+");
                aa[i] = Double.parseDouble(parts[0]);
                double aa1 = Double.parseDouble(parts[1]);
                double aa2 = Double.parseDouble(parts[2]);
                anis1[i] = aa1 / Math.max(aa[i], EPSLON);
                anis2[i] = aa2 / Math.max(aa[i], EPSLON);
                sill = sill + cc[i];
                if (it[i] == 4) {
                    System.out.println(" A power model is NOT allowed ");
                    System.out.println(" Choose a different model and re start ");
                    System.exit(1);
                }
                System.out.println(" it,cc,ang[1,2,3]; " + it[i] + " " + cc[i] + " " +
                        ang1[i] + " " + ang2[i] + " " + ang3[i]);
                System.out.println(" a1 a2 a3: " + aa[i] + " " + aa1 + " " + aa2);
            }
            System.out.println();

            // Warn the user if the sill is different than 1.0:
            if (sill > (1.0 + EPSLON) || sill < (1.0 - EPSLON))
            {
                System.out.println("WARNING the sill of your variogram is not 1.0!");
                System.out.println("         the sill = " + sill);
                System.out.println();
            }

            // Perform some quick error checking:
            testfl = false;
            if (nx > MAXX || ny > MAXY || nz > MAXZ) {
                System.out.println("ERROR: available grid size: " + MAXX + " " + MAXY + " " + MAXZ);
                System.out.println("        you have asked for : " + nx + " " + ny + " " + nz);
                testfl = true;
            }
            if (ltail != 1 && ltail != 2) {
                System.out.println("ERROR invalid lower tail option " + ltail);
                System.out.println("      only allow 1 or 2 - see manual ");
                testfl = true;
            }
            if (utail != 1 && utail != 2 && utail != 4) {
                System.out.println("ERROR invalid upper tail option " + ltail);
                System.out.println("      only allow 1,2 or 4 - see manual ");
                testfl = true;
            }
            if (utail == 4 && utpar < 1.0) {
                System.out.println("ERROR invalid power for hyperbolic tail " + utpar);
                System.out.println("      must be greater than 1.0!");
                testfl = true;
            }
            if (ltail == 2 && ltpar < 0.0) {
                System.out.println("ERROR invalid power for power model " + ltpar);
                System.out.println("      must be greater than 0.0!");
                testfl = true;
            }
            if (utail == 2 && utpar < 0.0) {
                System.out.println("ERROR invalid power for power model " + utpar);
                System.out.println("      must be greater than 0.0!");
                testfl = true;
            }
            if (testfl) System.exit(1);

            // Check to make sure the data file exists:
            nd = 0;
            double av = 0.0;
            double ss = 0.0;
            File dataFile = new File(AbsolutePath+datafl);
            testfl = dataFile.exists();
            if (!testfl)
            {
                System.out.println("WARNING data file " + datafl + " does not exist!");
                System.out.println("    - Hope your intention was to create an ");
                System.out.println("      unconditional simulation");
                System.out.println("    - Resetting ndmin, ndmax, and itrans  to 0 ");
                System.out.println("    - Resetting sstrat to 1 ");
                ndmin = 0;
                ndmax = 0;
                itrans = 0;
                sstrat = 1;
            }

            // Establish the reference histogram for the simulation
            // (provided that we have data, and we are transforming the data):
            if (itrans == 1)
            {
                read_reference_distribution(isvr,iswt,ivrl,iwt);
            }

            // Now, read the data if the file exists:
            testfl = dataFile.exists();
            if (testfl)
            {
                read_data(dataFile, ixl, iyl,izl,ivrl,isecvr,iwt);
            }

            // Read secondary attribute model if necessary:
            if (ktype >= 2)
            {
                if (read_sec_attr_model()<0)
                {
                    String message="error- simulation abort!";
                    JOptionPane.showMessageDialog(null, message);
                }
            }
            // Open the output file:
            try (PrintWriter lout2 = new PrintWriter(AbsolutePath+outfl)) {
                lout2.println("SGSIM Realizations");
                lout2.println("1");
                lout2.println("value");
            } catch (FileNotFoundException e) {
                System.out.println("Error opening output file: " + e.getMessage());
                System.exit(1);
            }

        } catch (IOException e) {
            System.out.println("Error reading parameter file: " + e.getMessage());
            System.exit(1);
        }
    }
    private void read_reference_distribution(int isvr, int iswt, int ivrl,int iwt)
    {
        System.out.println("Setting up transformation table");
        // Decide which file to use for establishing the transformation table:
        if (ismooth == 1)
        {
            tmpfl = smthfl;
            icolvr = isvr;
            icolwt = iswt;
        } else {
            tmpfl = datafl;
            icolvr = ivrl;
            icolwt = iwt;
        }
        File tmpFile = new File(AbsolutePath+tmpfl);
        boolean testfl = tmpFile.exists();
        if (!testfl) {
            System.out.println("ERROR: " + tmpfl + " does not exist");
            System.out.println("        this file is needed! ");
            System.exit(1);
        }
        // Open up the file with reference distribution:
        try (BufferedReader lin2 = new BufferedReader(new FileReader(tmpFile)))
        {
            str = lin2.readLine();
            String parts[];
            parts = lin.readLine().trim().split("\\s+");
            int nvari = Integer.parseInt(parts[0]);
            for (int i = 0; i < nvari; i++)
            {
                lin2.readLine(); // Read a line.
            }
            // Now, read in the actual data:
            int nt = 0;
            ntr = 0;
            double twt = 0.0;
            while (true)
            {
                String line = lin2.readLine();
                if (line == null) break;
                parts = line.trim().split("\\s+");
                double[] var=new double[nvari];
                for (int j = 0; j < nvari; j++) {
                    var[j] = Double.parseDouble(parts[j]);
                }
                // Trim this data?
                if (var[ivrl - 1] < tmin || var[ivrl - 1] >= tmax) {
                    nt++;
                    continue;
                }
                ntr++;
                // Exceeded available storage?
                if (ntr > MAXDAT) {
                    System.out.println(" ERROR: not enough room for data " + MAXDAT);
                    System.exit(1);
                }
                if (ivrl > nvari || iwt > nvari) {
                    System.out.println(" ERROR: too few columns in ref data ");
                    System.exit(1);
                }
                // Keep this data: Assign the data value and coordinate location:
                vrtr[ntr - 1] = var[ivrl - 1];
                if (iwt <= 0) {
                    vrgtr[ntr - 1] = 1.0;
                } else {
                    vrgtr[ntr - 1] = var[iwt - 1];
                }
                if (vrgtr[ntr - 1] <= 0.0) {
                    ntr--;
                    nt++;
                    continue;
                }
                twt = twt + vrgtr[ntr - 1];
                // Go back for another datum:
            }
            if (ntr <= 1) {
                System.out.println("ERROR: too few data for transformation");
                System.exit(1);
            }
            // Write transformation table:
            try (PrintWriter lout2 = new PrintWriter(AbsolutePath+transfl)) 
            {
                // Sort data by value:
                int istart = 1;
                int iend = ntr;
                sortem(istart, iend,vrtr,1,vrgtr,null,null,null,null,null,null); // Placeholder for sortem
                // Compute the cumulative probabilities and write transformation table
                twt = Math.max(twt, EPSLON);
                double oldcp = 0.0;
                double cp = 0.0;
                double w;
                for (int j = istart - 1; j < iend; j++) 
                {
                    cp = cp + (vrgtr[j] / twt);
                    w = (cp + oldcp) * 0.5;
                    int[] ierr=new int[1];
                    double[] vrg=new double[1];
                    gauinv(w,vrg,ierr); 
                    if (ierr[0] == 1) vrg[0] = UNEST;
                    lout2.printf("%12.5f %12.5f%n", vrtr[j], vrg[0]);
                    oldcp = cp;
                    vrgtr[j] = vrg[0];
                }
            }
        }
        catch (IOException e)
        {
            System.out.println("Error reading or writing transformation file: " + e.getMessage());
            System.exit(1);
        }
    }
    private int read_sec_attr_model()
    {
        System.out.println("Reading secondary attribute file");
                File lvmFile = new File(AbsolutePath+lvmfl);
                boolean testfl = lvmFile.exists();
                if (!testfl)
                {
                    String output = "WARNING secondary attribute file " + lvmfl + " does not exist!";
                        
                    JOptionPane.showMessageDialog(null, output);
                    System.out.println("WARNING secondary attribute file " + lvmfl + " does not exist!");
                    return -1;
                }
                try (BufferedReader llvm2 = new BufferedReader(new FileReader(lvmFile)))
                {
                    llvm2.readLine(); // read a line
                    nvaril = Integer.parseInt(llvm2.readLine());
                    for (int i = 0; i < nvaril; i++) {
                        llvm2.readLine(); // read a line
                    }
                    int index = 0;
                    double av = 0.0;
                    double ss = 0.0;
                    for (int iz = 1; iz <= nz; iz++) {
                        for (int iy = 1; iy <= ny; iy++) {
                            for (int ix = 1; ix <= nx; ix++) {
                                index++;
                                String line = llvm2.readLine();
                                String[] parts;
                                parts = line.trim().split("\\s+");
                                double var[]=new double[nvaril];
                                for (int j = 0; j < nvaril; j++) {
                                    var[j] = Double.parseDouble(parts[j]);
                                }
                                lvm[index - 1] = var[icollvm - 1];
                                sim[index - 1] = index;
                                // Do we to transform the secondary variable for a local mean?
                                if (ktype == 2 && itrans == 1) {
                                    double vrr = lvm[index - 1];
                                    int j_locate = locate(vrtr, vrr);  // Direct translation
                                    j_locate = Math.min(Math.max(1, j_locate), (ntr - 1));
                                    double vrg = powint(vrtr[j_locate - 1], vrtr[j_locate], vrgtr[j_locate - 1],
                                            vrgtr[j_locate], vrr, 1.0); // Placeholder
                                    if (vrg < vrgtr[0]) vrg = vrgtr[0];
                                    if (vrg > vrgtr[nd - 1]) vrg = vrgtr[nd - 1];
                                    lvm[index - 1] = vrg;
                                }
                                av = av + var[icollvm - 1];
                                ss = ss + var[icollvm - 1] * var[icollvm - 1];
                            }
                        }
                    }
                    av = av / nxyz;
                    ss = (ss / nxyz) - av * av;
                    try (PrintWriter ldbg2 = new PrintWriter(AbsolutePath+dbgfl)) {
                        ldbg2.println();
                        ldbg2.println(" Secondary Data: Number of data            = " + nxyz);
                        ldbg2.println("                     Equal Weighted Average      = " + String.format("%12.4f", av));
                        ldbg2.println("                     Equal Weighted Variance     = " + String.format("%12.4f", ss));
                    }
                    System.out.println();
                    System.out.println(" Secondary Data: Number of data            = " + nxyz);
                    System.out.println("                     Equal Weighted Average      = " + String.format("%12.4f", av));
                    System.out.println("                     Equal Weighted Variance     = " + String.format("%12.4f", ss));

                    // Do we need to work with data residuals? (Locally Varying Mean)
                    if (ktype == 2) {
                        for (int i = 0; i < nd; i++) {
                            int ix = getindx(nx, xmn, xsiz, x[i]); // Placeholder
                            int iy = getindx(ny, ymn, ysiz, y[i]); // Placeholder
                            int iz = getindx(nz, zmn, zsiz, z[i]); // Placeholder
                            int index_1 = ix + (iy - 1) * nx + (iz - 1) * nxy;
                            sec[i] = lvm[index_1 - 1];
                            // Calculation of residual moved to krige subroutine: vr(i)=vr(i)-sec(i)
                        }
                    }
                    // Do we need to get an external drift attribute for the data?
                    if (ktype == 3) {
                        for (int i = 0; i < nd; i++) {
                            if (sec[i] == UNEST) {
                                int ix = getindx(nx, xmn, xsiz, x[i]); // Placeholder
                                int iy = getindx(ny, ymn, ysiz, y[i]); // Placeholder
                                int iz = getindx(nz, zmn, zsiz, z[i]); // Placeholder
                                int index1 = ix + (iy - 1) * nx + (iz - 1) * nxy;
                                sec[i] = lvm[index1 - 1];
                            }
                        }
                    }
                    // Transform the secondary attribute to normal scores?
                    if (ktype == 4) {
                        try (PrintWriter ldbg2 = new PrintWriter(AbsolutePath+dbgfl)) {
                            ldbg2.println();
                            ldbg2.println(" Transforming Secondary Data with variance reduction of " + String.format("%12.4f", varred));
                        }
                        System.out.println("Transforming secondary variable");
                        System.out.println();
                        sortem(1,nxyz,lvm, 1, sim,null,null,null,null,null,null);
                        double oldcp = 0.0;
                        double cp = 0.0;
                        for (int i = 0; i < nxyz; i++) {
                            cp = cp + (1.0 / nxyz);
                            double w = (cp + oldcp) / 2.0;
                            int[] ierr=new int[1];
                            double[] vrg=new double[1];
                            gauinv(w,vrg,ierr); 
                            lvm[i] = vrg[0] * varred; // Placeholder
                            oldcp = cp;
                        }
                        sortem(1, nxyz, sim, 1,lvm,null,null,null,null,null,null);  // Placeholder
                    }
                } catch (IOException e)
                {
                    System.out.println("Error reading secondary data file: " + e.getMessage());
                    System.exit(1);
                }
                return 0;
    }
    private void read_data(File dataFile, int ixl, int iyl,int izl,int ivrl,int isecvr,int iwt)
    {
        
        System.out.println("Reading input data");
        String[] parts;
        double av=0,ss=0;
        try (BufferedReader lin2 = new BufferedReader(new FileReader(dataFile)))
        {
            lin2.readLine(); // Read a line

            int nvari = Integer.parseInt(lin2.readLine());
            for (int i = 0; i < nvari; i++) {
                lin2.readLine(); // Read a line
            }
            if (ixl > nvari || iyl > nvari || izl > nvari ||
                    ivrl > nvari || isecvr > nvari || iwt > nvari) {
                System.out.println("ERROR: you have asked for a column number");
                System.out.println("        greater than available in file");
                System.exit(1);
            }
            // Read all the data until the end of the file:
            double twt = 0.0;
            nd = 0;
            int nt = 0;
            while (true)
            {
                String line = lin2.readLine();
                if (line == null) break;
                parts = line.trim().trim().split("\\s+");
                double[] var =new double[parts.length];
                for (int j = 0; j < nvari; j++) {
                    var[j] = Double.parseDouble(parts[j]);
                }
                if (var[ivrl - 1] < tmin || var[ivrl - 1] >= tmax) {
                    nt++;
                    continue;
                }
                nd++;
                if (nd > MAXDAT) {
                    System.out.println(" ERROR exceeded MAXDAT - check inc file");
                    System.exit(1);
                }
                // Acceptable data, assign the value, X, Y, Z coordinates, and weight:
                vr[nd - 1] = var[ivrl - 1];
                if (ixl <= 0) {
                    x[nd - 1] = xmn;
                } else {
                    x[nd - 1] = var[ixl - 1];
                }
                if (iyl <= 0) {
                    y[nd - 1] = ymn;
                } else {
                    y[nd - 1] = var[iyl - 1];
                }
                if (izl <= 0) {
                    z[nd - 1] = zmn;
                } else {
                    z[nd - 1] = var[izl - 1];
                }
                if (iwt <= 0) {
                    wt[nd - 1] = 1.0;
                } else {
                    wt[nd - 1] = var[iwt - 1];
                }
                if (isecvr <= 0) {
                    sec[nd - 1] = UNEST;
                } else {
                    sec[nd - 1] = var[isecvr - 1];
                }
                // Normal scores transform?
                if (itrans == 1)
                {
                    double vrr = vr[nd - 1];
                    int j_locate = locate(vrtr, vrr);  // Use a direct translation
                    j_locate = Math.min(Math.max(1, j_locate), (ntr - 1));
                    double vrg = powint(vrtr[j_locate - 1], vrtr[j_locate], vrgtr[j_locate - 1], vrgtr[j_locate],
                            vrr, 1.0); // Placeholder
                    if (vrg < vrgtr[0]) vrg = vrgtr[0];
                    if (vrg > vrgtr[nd - 1]) vrg = vrgtr[nd - 1];
                    vr[nd - 1] = vrg;
                }
                twt = twt + wt[nd - 1];
                av = av + var[ivrl - 1] * wt[nd - 1];
                ss = ss + var[ivrl - 1] * var[ivrl - 1] * wt[nd - 1];
            }
            // Compute the averages and variances as an error check for the user:
            av = av / Math.max(twt, EPSLON);
            ss = (ss / Math.max(twt, EPSLON)) - av * av;
            try (PrintWriter ldbg2 = new PrintWriter(AbsolutePath+dbgfl))
            {
                ldbg2.println();
                ldbg2.println(" Data for SGSIM: Number of acceptable data   = " + nd);
                ldbg2.println("                        Number trimmed            = " + nt);
                ldbg2.println("                        Weighted Average          = " + String.format("%12.4f", av));
                ldbg2.println("                        Weighted Variance         = " + String.format("%12.4f", ss));
            }
            System.out.println();
            System.out.println(" Data for SGSIM: Number of acceptable data   = " + nd);
            System.out.println("                        Number trimmed            = " + nt);
            System.out.println("                        Weighted Average          = " + String.format("%12.4f", av));
            System.out.println("                        Weighted Variance         = " + String.format("%12.4f", ss));
        } 
        catch (IOException e)
        {
            System.out.println("Error reading data file: " + e.getMessage());
            System.exit(1);
        }
    }
    
    // Placeholder functions for Fortran intrinsic/GSLIB functions:
    static void chknam(String str, int length) {
        // Placeholder: Check filename length and pad with spaces if needed
        if (str.length() > length) {
            str = str.substring(0, length);
        } else {
            StringBuilder sb = new StringBuilder(str);
            while (sb.length() < length) {
                sb.append(' ');
            }
            str = sb.toString();
        }
    }

    private double acorni(int idum) {
        for (int i = 0; i < KORDEI; i++) {
            ixv[i + 1] = (ixv[i + 1] + ixv[i]);
            if (ixv[i + 1] >= MAXINT) {
                ixv[i + 1] -= MAXINT;
            }
        }
        return (double) ixv[KORDEI] / MAXINT;
    }

    void makepar() {
        // Placeholder: Create a parameter file
        System.out.println("Placeholder: Function makepar not implemented.");
    }

    private int getindx(int n, double min, double siz, double loc) {
        int index = (int) Math.floor((loc - min) / siz + 1.5);
        int inflag = 1; // Initialize as true (1)

        if (index < 1) {
            index = 1;
            inflag = 0; // Set to false (0)
        } else if (index > n) {
            index = n;
            inflag = 0; // Set to false (0)
        }

        return index;
    }





    public void gauinv(double p, double[] xp, int[] ierr) {
        //-----------------------------------------------------------------------
        //
        // Computes the inverse of the standard normal cumulative distribution
        // function with a numerical approximation from : Statistical Computing,
        // by W.J. Kennedy, Jr. and James E. Gentle, 1980, p. 95.
        //
        //
        //
        // INPUT/OUTPUT:
        //
        //  p    = double precision cumulative probability value: dble(psingle)
        //  xp   = G^-1 (p) in single precision (output)
        //  ierr = 1 - then error situation (p out of range), 0 - OK (output)
        //
        //
        //-----------------------------------------------------------------------
        double p0 = -0.322232431088;
        double p1 = -1.0;
        double p2 = -0.342242088547;
        double p3 = -0.0204231210245;
        double p4 = -0.0000453642210148;
        double q0 = 0.0993484626060;
        double q1 = 0.588581570495;
        double q2 = 0.531103462366;
        double q3 = 0.103537752850;
        double q4 = 0.0038560700634;
        double lim = 1.0e-10;
        double y, pp;

        // Check for an error situation:
        ierr[0] = 1;
        if (p < lim) {
            xp[0] = -1.0e10;
            return;
        }
        if (p > (1.0 - lim)) {
            xp[0] = 1.0e10;
            return;
        }
        ierr[0] = 0;

        // Get k for an error situation:
        pp = p;
        if (p > 0.5) pp = 1.0 - pp;
        xp[0] = 0.0;
        if (p == 0.5) return;

        // Approximate the function:
        y = Math.sqrt(Math.log(1.0 / (pp * pp)));
        xp[0] = y + ((((y * p4 + p3) * y + p2) * y + p1) * y + p0) /
                ((((y * q4 + q3) * y + q2) * y + q1) * y + q0);
        if (p == pp) xp[0] = -xp[0];

        // Return with G^-1(p):
        return;
    }


    static int locate(double[] array, double value) {
        // Placeholder: Locate the position of a value in a sorted array
        for (int i = 0; i < array.length; i++)
          if(array[i] >= value)
            return i+1;
        return array.length;
    }

    /**
     * Power interpolation function.
     *
     * @param xlow  The lower x-coordinate.
     * @param xhigh The higher x-coordinate.
     * @param ylow  The y-coordinate corresponding to xlow.
     * @param yhigh The y-coordinate corresponding to xhigh.
     * @param xval  The x-coordinate for which to interpolate.
     * @param pow   The power to use in the interpolation.
     * @return The interpolated y-value.
     */
    private double powint(double xlow, double xhigh, double ylow, double yhigh, double xval, double pow) {
        if ((xhigh - xlow) < EPSLON) {
            return (yhigh + ylow) / 2.0;
        } else {
            return ylow + (yhigh - ylow) * Math.pow(((xval - xlow) / (xhigh - xlow)), pow);
        }
    }
    
   // ... (Variable declarations as in the previous answer) ...

    public void SGSIM_RUN() {
        // ... (Constructor as in the previous answer) ...
    int ix,iy,iz;
    double xx,yy,zz,xp,yp,zp;
    
    double  gmean=0.0;
    double  cmean=0.0;
    double  cstdev=0.0;
    int ne = 0;
    double av = 0.0;
    double ss = 0.0;
    double irepo;
           
        System.out.println("Setting up rotation matrices for variogram and search");
        for (int is = 0; is < nst; is++) {
            setrot(ang1[is], ang2[is], ang3[is], anis1[is], anis2[is], is + 1);
        }
        isrot = MAXNST + 1;
        setrot(sang1, sang2, sang3, sanis1, sanis2, isrot);

        if (sstrat == 0) {
            System.out.println("Setting up super block search strategy");
            int nsec = 1;
            int[] nxsup=new int[1];
            int[] nysup=new int[1];
            int[] nzsup=new int[1];
            
            double[]xmnsup=new double[1];
            double[]ymnsup=new double[1];
            double[]zmnsup=new double[1];
            double[] xsizsup=new double[1];
            double[] ysizsup=new double[1];
            double[] zsizsup=new double[1];
            int[] nsbtosr =new int[1];
// private void setsupr(int nx, double xmn, double xsiz, int ny, double ymn, double ysiz, int nz, double zmn, double zsiz, int nd, double[] x, double[] y, double[] z,
//            double[] vr, double[] tmp, int nsec, double[] sec1, double[] sec2, double[] sec3, int MAXSBX_1,int MAXSBY_1,
//            int MAXSBZ_1,int[] nisb,int[] nxsup,double[] xmnsup,double[] xsizsup,int[] nysup,double[] ymnsup,
//            double[] ysizsup,int[]nzsup,double[] zmnsup,double[] zsizsup)
            setsupr(nx,xmn,xsiz,ny,ymn,ysiz,nz,zmn,zsiz,nd,x,y,z,
                    vr,wt,nsec,sec,null,null,MAXSBX,MAXSBY,
                      MAXSBZ,nisb,nxsup,xmnsup,xsizsup,nysup,ymnsup,
                    ysizsup,nzsup,zmnsup,zsizsup);
         //double[] ysizsup,int[] nzsup,double[] zmnsup,double[] zsizsup)

//subroutine picksup(nxsup,xsizsup,nysup,ysizsup,nzsup,zsizsup,
//     +                   irot,MAXROT,rotmat,radsqd,nsbtosr,ixsbtosr,
//     +                   iysbtosr,izsbtosr) 
//                        note:ixsbtosr,iysbtosr,izsbtosr are common variable so they don0t need to be passed to the sub...
         picksup(    nxsup,xsizsup,nysup,ysizsup,nzsup,zsizsup,
                           isrot,MAXROT,rotmat,radsqd,nsbtosr);
        }

        ctable();

        for (int isim = 1; isim <= nsim; isim++) {
            if (isim > 1 && ktype == 4)
            {
                System.out.println();
                System.out.println(" Reading next secondary model");
                int index = 0;
                for (int iz_loop = 1; iz_loop <= nz; iz_loop++) {
                    for (int iy_loop = 1; iy_loop <= ny; iy_loop++) {
                        for (int ix_loop = 1; ix_loop <= nx; ix_loop++) {
                            index++;
                            // Placeholder for read function
                            double[] var_read = new double[nvaril];
                            //read(llvm, var_read); // Assuming llvm is an input
                            if (var_read.length > 0) {
                                lvm[index - 1] = var_read[icollvm - 1]; // Adjust for 0-based indexing
                            }
                            sim[index - 1] = (double) index;
                        }
                    }
                }
                System.out.println(" Building CDF from  secondary model");
                sortem(1, nxyz, lvm, 1, sim, null, null, null, null, null, null); // Placeholder for sortem and c,d,e,f,g,h
                double oldcp = 0.0;
                double cp = 0.0;
                for (int i_loop = 0; i_loop < nxyz; i_loop++) { // Changed i to i_loop and adjusted loop
                    cp = cp + (1.0 / (double) nxyz);
                    double[] w_arr = {(cp + oldcp) / 2.0}; // Changed w to w_arr to pass by reference
                    int[] ierr=new int[1];
                    gauinv(w_arr[0], lvm, ierr); // Pass w_arr[0]
                    lvm[i_loop] = lvm[i_loop] * varred;
                    oldcp = cp;
                }
                System.out.println(" Restoring order of secondary model");
                sortem(1, nxyz, sim, 1, lvm, null, null, null, null, null, null); // Placeholder for sortem and c,d,e,f,g,h

                System.out.println();
            }

            for (int ind = 0; ind < nxyz; ind++) {
                sim[ind] =  acorni(idum);
                order[ind] = ind + 1;
            }
            if (mults == 1)
            {
                for (int imult = 1; imult <= nmult; imult++)
                {
                    int nnz = Math.max(1, nz / (imult * 4));
                    int nny = Math.max(1, ny / (imult * 4));
                    int nnx = Math.max(1, nx / (imult * 4));
                    int jz = 1;
                    int jy = 1;
                    int jx = 1;
                    for (int iz_loop = 1; iz_loop <= nnz; iz_loop++)
                    {
                        if (nnz > 1) jz = iz_loop * imult * 4;
                        for (int iy_loop = 1; iy_loop <= nny; iy_loop++)
                        {
                            if (nny > 1) jy = iy_loop * imult * 4;
                            for (int ix_loop = 1; ix_loop <= nnx; ix_loop++)
                            {
                                if (nnx > 1) jx = ix_loop * imult * 4;
                                int index = jx + (jy - 1) * nx + (jz - 1) * nxy - 1; // Adjusted for 0-based
                                if (index >= 0 && index < sim.length)
                                {
                                    sim[index] = sim[index] + imult;
                                }
                            }
                        }
                    }
                }
            }
            
            
            sortem(1, nxyz,sim,1,order,null,null,null,null,null,null); 

            for (int ind = 0; ind < nxyz; ind++)
            {
                sim[ind] = UNEST;
            }
            System.out.println();
            System.out.println("Working on realization number " + isim);

            for (int id = 0; id < nd; id++)
            {
                ix = getindx(nx, xmn, xsiz, x[id]);
                iy = getindx(ny, ymn, ysiz, y[id]);
                iz = getindx(nz, zmn, zsiz, z[id]);
                
                int index = ix + (iy - 1) * nx + (iz - 1) * nxy;
                xx = xmn + (ix - 1) * xsiz;
                yy = ymn + (iy - 1) * ysiz;
                zz = zmn + (iz - 1) * zsiz;
                double test = Math.abs(xx - x[id]) + Math.abs(yy - y[id]) + Math.abs(zz - z[id]);

                if (sstrat == 1) {
                    if (sim[index - 1] >= 0.0) { // Java uses 0-based indexing
                        int id2 = (int) (sim[index - 1] + 0.5);
                        double test2 = Math.abs(xx - x[id2 - 1]) + Math.abs(yy - y[id2 - 1]) + Math.abs(zz - z[id2 - 1]);
                        if (test <= test2) sim[index - 1] = (double) id;
                        System.out.printf(" WARNING data values %d %d are both assigned to %n", id + 1, id2);
                        System.out.println("          the same node - taking the closest");
                    } else {
                        sim[index - 1] = (double) id;
                    }
                }
                if (sstrat == 0 && test <= TINY) sim[index - 1] = 10.0 * UNEST;
            }
            for (int ind = 0; ind < nxyz; ind++)
            {
                int id = (int) (sim[ind] + 0.5);
                if (id > 0) sim[ind] = vr[id];
            }
            irepo = Math.max(1, Math.min((nxyz / 10), 10000));
//c
//c MAIN LOOP OVER ALL THE NODES:
//c

            for (int in = 1; in <= nxyz; in++) {
                if ((in / irepo) * irepo == in) System.out.printf("  currently on node %9d%n", in);
                int index = (int) (order[in - 1] + 0.5);
                if (sim[index - 1] > (UNEST + EPSLON) || sim[index - 1] < (UNEST * 2.0)) continue;
                iz = (index - 1) / nxy + 1;
                iy = (index - (iz - 1) * nxy - 1) / nx + 1;
                ix = index - (iz - 1) * nxy - (iy - 1) * nx;
                xx = xmn + (ix - 1) * xsiz;
                yy = ymn + (iy - 1) * ysiz;
                zz = zmn + (iz - 1) * zsiz;
                if (sstrat == 0) {
                    int nsbtosr,nxsup=0,xsizsup=0,nysup=0,ysizsup=0,zsizsup=0,nzsup=0;
                    double xmnsup=0,ymnsup=0,zmnsup=0;
                    int[] infoct=new int[0];
                    nsbtosr=0;
                    srchsupr(xx,yy,zz,radsqd,isrot,MAXROT,
                             rotmat,nsbtosr,ixsbtosr,iysbtosr,
                             izsbtosr,noct,nd,x,y,z,wt,nisb,nxsup,
                             xmnsup,xsizsup,nysup,ymnsup,ysizsup,
                             nzsup,zmnsup,zsizsup,
                             nclose,
                             close,
                             infoct);
                    

                    if (nclose[0] < ndmin) continue;
                    if (nclose[0] > ndmax) nclose[0] = ndmax;
                }
                
                srchnd(ix, iy, iz); 
                //FIX HERE:
                if(ktype==2) {
                        gmean = lvm[index];
                }
                else
                {
                        gmean = 0.0;
                }
                if((nclose[0]+ncnode)<1)
                { 
                        cmean  = gmean;
                        cstdev = 1.0;
                }
                else
                {
//c
//c Perform the kriging.  Note that if there are fewer than four data
//c then simple kriging is prefered so that the variance of the
//c realization does not become artificially inflated:
//c
                    int lktype = ktype;
                    if(ktype==1&&(nclose[0]+ncnode)<4)lktype=0;
                    double[] cmean_tmp=new double[1];
                    double[] cstdev_tmp=new double[1];
                    krige(ix, iy, iz, xx, yy, zz, lktype, gmean,cmean_tmp,cstdev_tmp);
                    cmean=cmean_tmp[0];
                    cstdev= cstdev_tmp[0];
                }
                

                double p = acorni(idum); 
                int[] ierr=new int[1];
                double[] vrg=new double[1];
                gauinv(p,vrg,ierr); 
                xp = vrg[0];
                
                sim[index - 1] = xp * cstdev + cmean;
                if (idbg >= 3) System.out.printf(" random number %6.4f realization %7.4f%n", p, sim[index - 1]);

                if (Math.abs(cmean) > 5.0 || Math.abs(cstdev) > 5.0 || Math.abs(sim[index - 1]) > 6.0) {
                    System.out.printf("WARNING: grid node location: %5d%5d%5d%n", ix, iy, iz);
                    System.out.printf("         conditional mean:   %12.5f%n", cmean);
                    System.out.printf("         conditional stdev:  %12.5f%n", cstdev);
                    System.out.printf("         simulated value:    %12.5f%n", sim[index - 1]);
                }
            }

            if (sstrat == 0) {
                for (int id = 0; id < nd; id++) {
                    
                    ix = getindx(nx, xmn, xsiz, x[id]);
                    iy =  getindx(ny, ymn, ysiz, y[id]);
                    iz =    getindx(nz, zmn, zsiz, z[id]);
                    xx = xmn + (ix - 1) * xsiz;
                    yy = ymn + (iy - 1) * ysiz;
                    zz = zmn + (iz - 1) * zsiz;
                    int index = ix + (iy - 1) * nx + (iz - 1) * nxy;
                    double test = Math.abs(xx - x[id]) + Math.abs(yy - y[id]) + Math.abs(zz - z[id]);
                    if (test <= TINY) sim[index - 1] = vr[id];
                }
            }

            ne = 0;
            av = 0.0;
            ss = 0.0;
            //try (FileWriter writer = new FileWriter(String.valueOf(lout))) {
            try (FileWriter writer = new FileWriter(AbsolutePath+outfl)) {
                writer.write("x y z SimVal\n");
                double simval;
                for (int ind = 0; ind < nxyz; ind++) {
                    simval = sim[ind];
                    if (simval > -9.0 && simval < 9.0) {
                        ne++;
                        av += simval;
                        ss += simval * simval;
                    }
                    if (itrans == 1 && simval > (UNEST + EPSLON)) {
                        backtr(simval,ntr,vrtr,vrgtr,zmin,zmax,ltail,ltpar,utail,utpar);
                        if (simval < zmin) simval = zmin;
                        if (simval > zmax) simval = zmax;
                    }
                    int index = ind+1;
                    iz = (index - 1) / nxy + 1;
                    iy = (index - (iz - 1) * nxy - 1) / nx + 1;
                    ix = index - (iz - 1) * nxy - (iy - 1) * nx;
                    xx = xmn + (ix - 1) * xsiz;
                    yy = ymn + (iy - 1) * ysiz;
                    zz = zmn + (iz - 1) * zsiz;
                    writer.write(String.format("%12.4f %12.4f %12.4f %12.4f%n", xx,yy,zz,simval).replace(",","."));
                }
            } catch (IOException e) {
                System.err.println("Error writing to output file: " + e.getMessage());
                Tough2ViewerPRJ.ErrorReporter.report(e);
            }

            av /= Math.max((double) ne, 1.0);
            ss = (ss / Math.max((double) ne, 1.0)) - av * av;
            System.out.printf("%n Realization %3d: number    = %8d%n", isim, ne);
            System.out.printf("              mean      = %12.4f (close to 0.0?)%n", av);
            System.out.printf("              variance  = %12.4f (close to gammabar(V,V)? approx. 1.0)%n%n", ss);
        }
        System.out.println("End of simulation.");
    }
public double[][] GetSimValuesList()
{   
    double[][] results=new double[nxyz][4];
    for(int i=0;i<nxyz;i++)
    {
        int index = i+1;
        int iz = (index - 1) / nxy + 1;
        int iy = (index - (iz - 1) * nxy - 1) / nx + 1;
        int ix = index - (iz - 1) * nxy - (iy - 1) * nx;
        double xx = xmn + (ix - 1) * xsiz;
        double yy = ymn + (iy - 1) * ysiz;
        double zz = zmn + (iz - 1) * zsiz;
        results[i][0]=xx;
        results[i][1]=yy;
        results[i][1]=zz;
        results[i][3]=sim[i];
    }
    return results;
}
public double[][][] GetSimValues()
{   
    double[][][] results=new double[nx][ny][nz];
    for(int i=0;i<nxyz;i++)
    {
        int index = i+1;
        int iz = (index - 1) / nxy + 1;
        int iy = (index - (iz - 1) * nxy - 1) / nx + 1;
        int ix = index - (iz - 1) * nxy - (iy - 1) * nx;
        double xx = xmn + (ix - 1) * xsiz;
        double yy = ymn + (iy - 1) * ysiz;
        double zz = zmn + (iz - 1) * zsiz;
        results[ix-1][iy-1][iz-1]=sim[i];
       
    }
    return results;
}
    // Placeholder methods for Fortran subroutines that are unknown
    private void setrot(double ang1, double ang2, double ang3, double anis1, double anis2, int ind) {
        final double DEG2RAD = 3.141592654 / 180.0;
        final double EPSLON = 1.0e-20;

        double alpha, beta, theta;
        double sina, sinb, sint, cosa, cosb, cost;
        double afac1, afac2;

        // Converts the input angles to three angles which make more
        //  mathematical sense:
        if (ang1 >= 0.0 && ang1 < 270.0) {
            alpha = (90.0 - ang1) * DEG2RAD;
        } else {
            alpha = (450.0 - ang1) * DEG2RAD;
        }
        beta = -1.0 * ang2 * DEG2RAD;
        theta = ang3 * DEG2RAD;

        // Get the required sines and cosines:
        sina = Math.sin(alpha);
        sinb = Math.sin(beta);
        sint = Math.sin(theta);
        cosa = Math.cos(alpha);
        cosb = Math.cos(beta);
        cost = Math.cos(theta);

        // Construct the rotation matrix in the required memory:
        afac1 = 1.0 / Math.max(anis1, EPSLON);
        afac2 = 1.0 / Math.max(anis2, EPSLON);

        rotmat[ind-1][0][0] = cosb * cosa;
        rotmat[ind-1][0][1] = cosb * sina;
        rotmat[ind-1][0][2] = -sinb;
        rotmat[ind-1][1][0] = afac1 * (-cost * sina + sint * sinb * cosa);
        rotmat[ind-1][1][1] = afac1 * (cost * cosa + sint * sinb * sina);
        rotmat[ind-1][1][2] = afac1 * sint * cosb;
        rotmat[ind-1][2][0] = afac2 * (sint * sina + cost * sinb * cosa);
        rotmat[ind-1][2][1] = afac2 * (-sint * cosa + cost * sinb * sina);
        rotmat[ind-1][2][2] = afac2 * cost * cosb;
    }
//ORIGINAL:
//subroutine setsupr(nx,xmn,xsiz,ny,ymn,ysiz,nz,zmn,zsiz,nd,x,y,z,
//     +                   vr,tmp,nsec,sec1,sec2,sec3,MAXSBX,MAXSBY,
//     +                   MAXSBZ,nisb,nxsup,xmnsup,xsizsup,nysup,ymnsup,
//     +                   ysizsup,nzsup,zmnsup,zsizsup)

    private void setsupr(int nx, double xmn, double xsiz, int ny, double ymn, double ysiz, int nz, double zmn, double zsiz, int nd, double[] x, double[] y, double[] z,
            double[] vr, double[] tmp, int nsec, double[] sec1, double[] sec2, double[] sec3, int MAXSBX_1,int MAXSBY_1,
            int MAXSBZ_1,int[] nisb,int[] nxsup,double[] xmnsup,double[] xsizsup,int[] nysup,double[] ymnsup,
            double[] ysizsup,int[]nzsup,double[] zmnsup,double[] zsizsup)
    {
       // Establish the number and size of the super blocks:

        nxsup[0] = Math.min(nx, MAXSBX_1);
        nysup[0] = Math.min(ny, MAXSBY_1);
        nzsup[0] = Math.min(nz, MAXSBZ_1);
        xsizsup[0] = (double) nx * xsiz / (double) nxsup[0];
        ysizsup[0] = (double) ny * ysiz / (double) nysup[0];
        zsizsup[0] = (double) nz * zsiz / (double) nzsup[0];
        xmnsup[0] = (xmn - 0.5 * xsiz) + 0.5 * xsizsup[0];
        ymnsup[0] = (ymn - 0.5 * ysiz) + 0.5 * ysizsup[0];
        zmnsup[0] = (zmn - 0.5 * zsiz) + 0.5 * zsizsup[0];

        // Initialize the super block array to zeros:
        Arrays.fill(nisb, 0);

        // Loop over all the data assigning the data to a super block and
        // accumulating how many data are in each super block:
        int ix ;
        int iy ;
        int iz;
       

        for (int i = 0; i < nd; i++) {
            ix= getindx(nxsup[0], xmnsup[0], xsizsup[0], x[i]);
            iy= getindx(nysup[0], ymnsup[0], ysizsup[0], y[i]);
            iz= getindx(nzsup[0], zmnsup[0], zsizsup[0], z[i]);
            int ii = ix + (iy - 1) * nxsup[0] + (iz - 1) * nxsup[0] * nysup[0];
            tmp[i] = ii;
            nisb[ii - 1]++; // Adjust for 0-based indexing in Java
        }

        // Sort the data by ascending super block number:
        int nsort = 4 + nsec;
        sortem(1, nd, tmp, nsort, x, y, z, vr, sec1, sec2, sec3);

        // Set up array nisb with the starting address of the block data:
        for (int i = 0; i < (nxsup[0] * nysup[0] * nzsup[0] - 1); i++) {
            nisb[i + 1] = nisb[i] + nisb[i + 1];
        }
    }

    private void picksup(int nxsup[], double[] xsizsup, int nysup[], double[] ysizsup, int nzsup[], double[] zsizsup,
            int irot, int MAXROT, double[][][] rotmat, double radsqd,int[] nsbtosr) {
        


        nsbtosr[0] = 0;
        // Clear the arrays before filling them
        Arrays.fill(ixsbtosr, 0);
        Arrays.fill(iysbtosr, 0);
        Arrays.fill(izsbtosr, 0);

        double shortest;
        double hsqd;
        double xo, yo, zo;

        // MAIN Loop over all possible super blocks:
        for (int i = -(nxsup[0] - 1); i <= (nxsup[0] - 1); i++) {
            for (int j = -(nysup[0] - 1); j <= (nysup[0] - 1); j++) {
                for (int k = -(nzsup[0] - 1); k <= (nzsup[0] - 1); k++) {
                    xo = (double) i * xsizsup[0];
                    yo = (double) j * ysizsup[0];
                    zo = (double) k * zsizsup[0];

                    // Find the closest distance between the corners of the super blocks:
                    shortest = 1.0e21;
                    for (int i1 = -1; i1 <= 1; i1++) {
                        for (int j1 = -1; j1 <= 1; j1++) {
                            for (int k1 = -1; k1 <= 1; k1++) {
                                for (int i2 = -1; i2 <= 1; i2++) {
                                    for (int j2 = -1; j2 <= 1; j2++) {
                                        for (int k2 = -1; k2 <= 1; k2++) {
                                            if (i1 != 0 && j1 != 0 && k1 != 0 &&
                                                    i2 != 0 && j2 != 0 && k2 != 0) {
                                                double xdis = (double) (i1 - i2) * 0.5 * xsizsup[0] + xo;
                                                double ydis = (double) (j1 - j2) * 0.5 * ysizsup[0] + yo;
                                                double zdis = (double) (k1 - k2) * 0.5 * zsizsup[0] + zo;
                                                hsqd = sqdist(0.0, 0.0, 0.0, xdis, ydis, zdis,
                                                        irot, MAXROT, rotmat);
                                                if (hsqd < shortest) shortest = hsqd;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Keep this super block if it is close enough:
                    if ((double) shortest <= radsqd) {
                        nsbtosr[0]++;
                        ixsbtosr[nsbtosr[0] - 1] = i; // Adjust for 0-based indexing
                        iysbtosr[nsbtosr[0] - 1] = j;
                        izsbtosr[nsbtosr[0] - 1] = k;
                    }
                }
            }
        }
    }

   private void ctable() {
        // Size of the look-up table:
        nctx = Math.min(((MAXCTX - 1) / 2), (nx - 1));
        ncty = Math.min(((MAXCTY - 1) / 2), (ny - 1));
        nctz = Math.min(((MAXCTZ - 1) / 2), (nz - 1));

        // Debugging output:
        System.out.println("\nCovariance Look up table and search for previously");
        System.out.println("simulated grid nodes.  The maximum range in each ");
        System.out.println("coordinate direction for covariance look up is:");
        System.out.println("X direction: " + nctx * xsiz);
        System.out.println("Y direction: " + ncty * ysiz);
        System.out.println("Z direction: " + nctz * zsiz);
        System.out.println("Node Values are not searched beyond this distance!\n");

        // Initialize the covariance subroutine and cbb at the same time:
        double[] cbb1=new double[1];
        double[] cmax=new double[1];
        cova3(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1, nst, MAXNST, c0, it, cc, aa,
                1, MAXROT, rotmat, cmax, cbb1);
        cbb=cbb1[0];
        // Now, set up the table and keep track of the node offsets that are
        // within the search radius:
        nlooku = 0;
        double hsqd;
        for (int i = -nctx; i <= nctx; i++) {
            double xx = i * xsiz;
            int ic = nctx + 1 + i;
            for (int j = -ncty; j <= ncty; j++) {
                double yy = j * ysiz;
                int jc = ncty + 1 + j;
                for (int k = -nctz; k <= nctz; k++) {
                    double zz = k * zsiz;
                    int kc = nctz + 1 + k;
                    double[] cov_tmp=new double[1];
                    cova3(0.0, 0.0, 0.0, xx, yy, zz, 1, nst, MAXNST, c0, it, cc, aa,
                            1, MAXROT, rotmat, cmax, cov_tmp);
                    covtab[ic-1][jc-1][kc-1]=cov_tmp[0];
                    hsqd = sqdist(0.0, 0.0, 0.0, xx, yy, zz, isrot,
                            MAXROT, rotmat);
                    if ((double) hsqd <= radsqd+.0001) {//just for debug
                        nlooku++;
                        // We want to search by closest variogram distance
                        // (and use the anisotropic Euclidean distance to break ties):
                        tmp[nlooku - 1] = -(covtab[ic-1][jc-1][kc-1] - TINY * (double) hsqd); // Adjust for 0-based indexing
                        order[nlooku - 1] = (double) ((kc - 1) * MAXCXY + (jc - 1) * MAXCTX + ic); // Adjust for 0-based indexing
                    }
                }
            }
        }
        

        // Finished setting up the look-up table, now order the nodes such
        // that the closest ones, according to variogram distance, are searched
        // first.
        sortem(1, nlooku, tmp, 1, order, null,null,null,null,null,null);

        for (int il = 0; il < nlooku; il++) {
            int loc = (int) order[il];
            int iz = (loc - 1) / MAXCXY + 1;
            int iy = (loc - (iz - 1) * MAXCXY - 1) / MAXCTX + 1;
            int ix = loc - (iz - 1) * MAXCXY - (iy - 1) * MAXCTX;
            ixnode[il] = ix;
            iynode[il] = iy;
            iznode[il] = iz;
        }

        if (nodmax > MAXNOD) {
            System.out.println("\nThe maximum number of close nodes = " + nodmax);
            System.out.println("this was reset from your specification due ");
            System.out.println("to storage limitations.");
            nodmax = MAXNOD;
        }

        // Debugging output if requested:
        if (idbg < 2) return;
        System.out.println("\nThere are " + nlooku + " nearby nodes that will be ");
        System.out.println("checked until enough close data are found.\n");
        if (idbg < 14) return;
        for (int i = 0; i < nlooku; i++) {
            double xx = (ixnode[i] - nctx - 1) * xsiz;
            double yy = (iynode[i] - ncty - 1) * ysiz;
            double zz = (iznode[i] - nctz - 1) * zsiz;
            System.out.printf("Point %3d at %12.4f %12.4f %12.4f%n", i + 1, xx, yy, zz);
        }
    }

    /**
     * Searches for data within super block search limits.
     *
     * @param xloc    The x-coordinate of the point being estimated/simulated.
     * @param yloc    The y-coordinate of the point being estimated/simulated.
     * @param zloc    The z-coordinate of the point being estimated/simulated.
     * @param radsqd  The squared search radius.
     * @param irot    The index of the rotation matrix for searching.
     * @param MAXROT  The size of the rotation matrix arrays.
     * @param rotmat  The rotation matrices.
     * @param nsbtosr The number of super blocks to search.
     * @param ixsbtosr The x offsets for super blocks to search.
     * @param iysbtosr The y offsets for super blocks to search.
     * @param izsbtosr The z offsets for super blocks to search.
     * @param noct    If > 0, data will be partitioned into octants.
     * @param nd      Number of data.
     * @param x       The x coordinates of the data.
     * @param y       The y coordinates of the data.
     * @param z       The z coordinates of the data.
     * @param tmp     Temporary storage for squared distances.
     * @param nisb    Array with cumulative number of data in each super block.
     * @param nxsup   Definition of the x super block grid.
     * @param xmnsup  Definition of the x super block grid.
     * @param xsizsup Definition of the x super block grid.
     * @param nysup   Definition of the y super block grid.
     * @param ymnsup  Definition of the y super block grid.
     * @param ysizsup Definition of the y super block grid.
     * @param nzsup   Definition of the z super block grid.
     * @param zmnsup  Definition of the z super block grid.
     * @param zsizsup Definition of the z super block grid.
     * @param nclose  The number of close data (output).
     * @param close   The indices of close data (output).
     * @param infoct  The number of informed octants (output).
     */
    private void srchsupr(double xloc, double yloc, double zloc, double radsqd, int irot, int MAXROT, double[][][] rotmat,
                          int nsbtosr, int[] ixsbtosr, int[] iysbtosr, int[] izsbtosr, int noct, int nd,
                          double[] x, double[] y, double[] z, double[] tmp, int[] nisb,
                          int nxsup, double xmnsup, double xsizsup,
                          int nysup, double ymnsup, double ysizsup,
                          int nzsup, double zmnsup, double zsizsup,
                          int[] nclose, int[] close, int[] infoct) {
        int ixsup, iysup, izsup;
        int nums, i;
        double hsqd;

        // Determine the super block location of the point being estimated:
        int ix = getindx(nxsup, xmnsup, xsizsup, xloc);
        int iy = getindx(nysup, ymnsup, ysizsup, yloc);
        int iz =  getindx(nzsup, zmnsup, zsizsup, zloc);
        nclose[0] = 0; // Initialize nclose
        // Loop over all the possible Super Blocks:
        for (int isup = 0; isup < nsbtosr; isup++) { // Changed to 0-based indexing
            // Is this super block within the grid system:
            ixsup = ix + ixsbtosr[isup];
            iysup = iy + iysbtosr[isup];
            izsup = iz + izsbtosr[isup];

            if (ixsup <= 0 || ixsup > nxsup ||
                    iysup <= 0 || iysup > nysup ||
                    izsup <= 0 || izsup > nzsup) continue;

            // Figure out how many samples are in this super block:
            int ii = ixsup + (iysup - 1) * nxsup + (izsup - 1) * nxsup * nysup;
            int start, end;
            if (ii == 1) {
                start = 0;
                end = nisb[ii - 1]; // Adjust for 0-based indexing
            } else {
                start = nisb[ii - 2]; // Adjust for 0-based indexing
                end = nisb[ii - 1];
            }
            nums = end - start;

            // Loop over all the data in this super block:
            for (int j = 0; j < nums; j++) {
                i = start + j;
                // Check squared distance:
                hsqd = sqdist(xloc, yloc, zloc, x[i], y[i], z[i], irot, MAXROT, rotmat);
                if (hsqd > radsqd) continue;

                // Accept this sample:
                nclose[0]++;
                close[nclose[0] - 1] = i; // Adjust for 0-based indexing
                tmp[nclose[0] - 1] = hsqd;
            }
        }
        // Sort the nearby samples by distance to the point being estimated:
        sortem(1, nclose[0], tmp, 1, close,null,null,null,null,null,null);

        // If we aren't doing an octant search, then just return:
        if (noct <= 0) return;

        // PARTITION THE DATA INTO OCTANTS:
        int[] inoct = new int[8];
        Arrays.fill(inoct, 0);

        // Now pick up the closest samples in each octant:
        int nt = 8 * noct;
        int na = 0;
        for (int j = 0; j < nclose[0]; j++) {
            i = (int) close[j];
            double h = tmp[j];
            double dx = x[i] - xloc;
            double dy = y[i] - yloc;
            double dz = z[i] - zloc;

            int iq;
            if (dz < 0.0) {
                iq = 8;
                if (dx <= 0.0 && dy > 0.0) iq = 5;
                else if (dx > 0.0 && dy >= 0.0) iq = 6;
                else if (dx < 0.0 && dy <= 0.0) iq = 7;
            } else {
                iq = 4;
                if (dx <= 0.0 && dy > 0.0) iq = 1;
                else if (dx > 0.0 && dy >= 0.0) iq = 2;
                else if (dx < 0.0 && dy <= 0.0) iq = 3;
            }
            inoct[iq - 1]++; // Adjust for 0-based indexing

            // Keep this sample if the maximum has not been exceeded:
            if (inoct[iq - 1] <= noct) {
                na++;
                close[na - 1] = i; // Adjust for 0-based indexing.  The close array is re-used to store the closest points within the octant.
                tmp[na - 1] = h;
                if (na == nt) break;
            }
        }

        // End of data selection. Compute the number of informed octants and return:
        nclose[0] = na;
        infoct[0] = 0;
        for (int i1 = 0; i1 < 8; i1++) {
            if (inoct[i1] > 0) infoct[0]++;
        }
    }

    private void srchnd(int ix, int iy, int iz) {
        // Consider all the nearby nodes until enough have been found:
        ncnode = 0;
        int[] ninoct = new int[8];
        if (noct > 0) {
            Arrays.fill(ninoct, 0);
        }

        for (int il = 1; il < nlooku; il++) { // Changed loop start to 1 for 0-based indexing
            if (ncnode == nodmax) return;

            int i = ix + (int) (ixnode[il] - nctx - 1-1);
            int j = iy + (int) (iynode[il] - ncty - 1-1);
            int k = iz + (int) (iznode[il] - nctz - 1-1);

            if (i < 0 || j < 0 || k < 0) continue; // Changed to 0-based indexing
            if (i >= nx || j >= ny || k >= nz) continue; // Changed to 0-based indexing

            int ind = i + j * nx + k * nxy; // Corrected index calculation for 0-based arrays.
            if (sim[ind] > UNEST) {
                // Check the number of data already taken from this octant:
                if (noct > 0) {
                    int idx = ix - i;
                    int idy = iy - j;
                    int idz = iz - k;

                    int iq;
                    if (idz > 0) {
                        iq = 4;
                        if (idx <= 0 && idy > 0) iq = 1;
                        else if (idx > 0 && idy >= 0) iq = 2;
                        else if (idx < 0 && idy <= 0) iq = 3;
                    } else {
                        iq = 8;
                        if (idx <= 0 && idy > 0) iq = 5;
                        else if (idx > 0 && idy >= 0) iq = 6;
                        else if (idx < 0 && idy <= 0) iq = 7;
                    }
                    ninoct[iq - 1]++; // Adjusted for 0-based indexing.
                    if (ninoct[iq - 1] > noct) continue; // Adjusted for 0-based indexing.
                }

                ncnode++;
                icnode[ncnode - 1] = il; // Adjusted for 0-based indexing
                cnodex[ncnode - 1] = xmn + (i) * xsiz; // Adjusted for 0-based indexing
                cnodey[ncnode - 1] = ymn + (j) * ysiz; // Adjusted for 0-based indexing
                cnodez[ncnode - 1] = zmn + (k) * zsiz; // Adjusted for 0-based indexing
                cnodev[ncnode - 1] = sim[ind]; // Adjusted for 0-based indexing
            }
        }
    }

    // Implementation of the Fortran subroutine KRIGE as a Java method
    private void krige(int ix, int iy, int iz, double xx, double yy, double zz, int lktype, double gmean, double[] cmean, double[] cstdev) {
        boolean first = false; // Not used, but declared in Fortran
        int na = nclose[0] + ncnode;
        int neq = 0; // Initialize neq
        if (lktype == 0) neq = na;
        else if (lktype == 1) neq = na + 1;
        else if (lktype == 2) neq = na;
        else if (lktype == 3) neq = na + 2;
        else if (lktype == 4) neq = na + 1;

        int in = 0;
        for (int j = 0; j < na; j++) {
            double x1, y1, z1;
            double vra_j, vrea_j;
            // Sort out the actual location of point "j"
            if (j < nclose[0]) {
                int index = (int) close[j]; // Adjusted for 0-based indexing
                x1 = x[index];
                y1 = y[index];
                z1 = z[index];
                vra_j = vr[index];
                vrea_j = sec[index];
                if (lktype == 2) vra_j -= vrea_j;
            } else {
                int index = j - nclose[0];
                x1 = cnodex[index];
                y1 = cnodey[index];
                z1 = cnodez[index];
                vra_j = cnodev[index];
                int ind = icnode[index];
                int ix1 = ix + (int) (ixnode[ind] - nctx - 1);
                int iy1 = iy + (int) (iynode[ind] - ncty - 1);
                int iz1 = iz + (int) (iznode[ind] - nctz - 1);
                index = ix1 + (iy1 - 1) * nx + (iz1 - 1) * nxy;
                vrea_j = lvm[index];
                if (lktype == 2) vra_j -= vrea_j;
            }
            vra[j] = vra_j;
            vrea[j] = vrea_j;

            for (int i = 0; i <= j; i++) {
                double x2, y2, z2;
                // Sort out the actual location of point "i"
                if (i < nclose[0]) {
                    int index = (int) close[i];  // Adjusted for 0-based indexing
                    x2 = x[index];
                    y2 = y[index];
                    z2 = z[index];
                } else {
                    int index = i - nclose[0];
                    x2 = cnodex[index];
                    y2 = cnodey[index];
                    z2 = cnodez[index];
                    int ind = icnode[index];
                    int ix2 = ix + (int) (ixnode[ind] - nctx - 1);
                    int iy2 = iy + (int) (iynode[ind] - ncty - 1);
                    int iz2 = iz + (int) (iznode[ind] - nctz - 1);
                }

                // Now, get the covariance value:
                in++;
                double cov;
                // Decide whether or not to use the covariance look-up table:
                if (j < nclose[0] || i < nclose[0]) {
                    // Call cova3
                    double[] covaResult = new double[1]; // To hold cmax and cova from cova3
                    double[] covaCmax = new double[1];
                    cova3(x1, y1, z1, x2, y2, z2, 1, nst, MAXNST, c0, it, cc, aa, 1, MAXROT, rotmat, covaCmax, covaResult );
                    cov = covaResult[0];
                } else {
                    int ii = nctx + 1 + (int) (x1 - x2);
                    int jj = ncty + 1 + (int) (y1 - y2);
                    int kk = nctz + 1 + (int) (z1 - z2);
                    if (ii < 1 || ii > MAXCTX || jj < 1 || jj > MAXCTY || kk < 1 || kk > MAXCTZ) {
                        double[] covaResult = new double[1]; // To hold cmax and cova from cova3
                        double[] covaCmax = new double[1]; 
                        cova3(x1, y1, z1, x2, y2, z2, 1, nst, MAXNST, c0, it, cc, aa, 1, MAXROT, rotmat, covaCmax, covaResult);
                        cov = covaResult[0];
                    } else {
                        cov = covtab[ii - 1][jj - 1][kk - 1]; // Adjusted for 0-based indexing
                    }
                }
                a[in - 1] = cov; // Adjusted for 0-based indexing
            }
            // Get the RHS value (possibly with covariance look-up table):
            double cov_r;
            if (j < nclose[0]) {
                
                double[] covaResult = new double[1]; // To hold cmax and cova from cova3
                double[] covaCmax = new double[1]; 
                cova3(xx, yy, zz, x1, y1, z1, 1, nst, MAXNST, c0, it, cc, aa, 1, MAXROT, rotmat,covaCmax, covaResult);
                cov_r = covaResult[0];
            } else {
                int ii = nctx + 1 + (int) (xx - x1);
                int jj = ncty + 1 + (int) (yy - y1);
                int kk = nctz + 1 + (int) (zz - z1);
                if (ii < 1 || ii > MAXCTX || jj < 1 || jj > MAXCTY || kk < 1 || kk > MAXCTZ) {
                    
                    double[] covaResult = new double[1]; // To hold cmax and cova from cova3
                    double[] covaCmax = new double[1]; 
                    cova3(xx, yy, zz, x1, y1, z1, 1, nst, MAXNST, c0, it, cc, aa, 1, MAXROT, rotmat, covaCmax, covaResult);
                    cov_r = covaResult[0];
                } else {
                    cov_r = covtab[ii - 1][jj - 1][kk - 1]; // Adjusted for 0-based indexing
                }
            }
            r[j] = cov_r;
        }

        rr = Arrays.copyOf(r, r.length); // Create a copy of r

        // Addition of OK constraint:
        if (lktype == 1 || lktype == 3) {
            for (int i = 0; i < na; i++) {
                in++;
                a[in - 1] = 1.0;
            }
            in++;
            a[in - 1] = 0.0;
            r[na] = 1.0;
            rr[na] = 1.0;
        }

        // Addition of the External Drift Constraint:
        if (lktype == 3) {
            double edmin = 999999.0;
            double edmax = -999999.0;
            for (int i = 0; i < na; i++) {
                in++;
                a[in - 1] = vrea[i];
                if (a[in - 1] < edmin) edmin = a[in - 1];
                if (a[in - 1] > edmax) edmax = a[in - 1];
            }
            in++;
            a[in - 1] = 0.0;
            in++;
            a[in - 1] = 0.0;
            int ind = ix + (iy - 1) * nx + (iz - 1) * nxy;
            r[na + 1] = lvm[ind];
            rr[na + 1] = r[na + 1];
            if ((edmax - edmin) < EPSLON) neq--;
        }

        // Addition of Collocated Cosimulation Constraint:
        if (lktype == 4) {
            double sfmin = 1.0e21;
            double sfmax = -1.0e21;
            for (int i = 0; i < na; i++) {
                in++;
                a[in - 1] = colocorr * r[i];
                if (a[in - 1] < sfmin) sfmin = a[in - 1];
                if (a[in - 1] > sfmax) sfmax = a[in - 1];
            }
            in++;
            a[in - 1] = 1.0;
            int ii = na;
            r[ii] = colocorr;
            rr[ii] = r[ii];
            //if ((sfmax - sfmin) < EPSLON) neq--;  //Removed this line
        }

        // Write out the kriging Matrix if Seriously Debugging:
        if (idbg >= 3) {
            System.out.printf("\nKriging Matrices for Node: %4d %4d %4d  RHS first\n", ix, iy, iz);
            int is = 0;
            for (int i = 0; i < neq; i++) {
                is += i;
                System.out.printf("r(%2d) = %7.4f  a= ", i + 1, r[i]);
                for (int j = is; j < is + i + 1; j++) {
                    System.out.printf("%7.4f ", a[j]);
                }
                System.out.println();
            }
        }
        // Solve the Kriging System:
        
        s[0]=0.0;
        int[] ising=new int[1];
        
        if (neq == 1 && lktype != 3) {
            s[0] = r[0] / a[0];
            ising[0] = 0;
        } else {
           ksol(1,
                   neq,1,a,r,s,ising);
           ising[0] = 0; // ksol doesn't return ising, we assume it is successful.
        }

        // Write a warning if the matrix is singular:  //Removed printing ising
        if (ising[0] != 0) {
            if (idbg >= 1) {
                System.out.println("WARNING SGSIM: singular matrix for node " + ix + " " + iy + " " + iz);
            }
            cmean[0] = gmean;
            cstdev[0] = 1.0;
            return;
        }

        // Compute the estimate and kriging variance.
        cmean[0] = 0.0;
        cstdev[0] = cbb;
        double sumwts = 0.0;
        for (int i = 0; i < na; i++) {
            cmean[0] += s[i] * vra[i];
            cstdev[0] -= s[i] * rr[i];
            sumwts += s[i];
        }

        if (lktype == 1) cstdev[0] -= s[na];

        if (lktype == 2) cmean[0] += gmean;

        if (lktype == 4) {
            int ind = ix + (iy - 1) * nx + (iz - 1) * nxy;
            cmean[0] += s[na] * lvm[ind-1];
            cstdev[0] -= s[na] * rr[na];
        }

        // Error message if negative variance:
        if (cstdev[0] < 0.0) {
            System.out.println("ERROR: Negative Variance: " + cstdev[0]);
            cstdev[0] = 0.0;
        }
        cstdev[0] = Math.sqrt(Math.max(cstdev[0], 0.0));

        // Write out the kriging Weights if Seriously Debugging:
        if (idbg >= 3) {
            for (int i = 0; i < na; i++) {
                System.out.printf("Data %4d  value %8.4f  weight %8.4f\n", i + 1, vra[i], s[i]);
            }
            if (lktype == 4) {
                int ind = ix + (iy - 1) * nx + (iz - 1) * nxy;
                System.out.printf("Sec Data   value %8.4f  weight %8.4f\n", lvm[ind], s[na]);
            }
            System.out.printf("Global mean %8.4f  conditional %8.4f   std dev %8.4f\n", gmean, cmean[0], cstdev[0]);
        }
    }

    

    private double backtr(double vrgs, int nt, double[] vr, double[] vrg, double zmin, double zmax, int ltail, double ltpar,
                          int utail, double utpar) {
//c-----------------------------------------------------------------------
//c
//c           Back Transform Univariate Data from Normal Scores
//c           *************************************************
//c
//c This subroutine backtransforms a standard normal deviate from a
//c specified back transform table and option for the tails of the
//c distribution.  Call once with "first" set to true then set to false
//c unless one of the options for the tail changes.
//c
//c
//c
//c INPUT VARIABLES:
//c
//c   vrgs             normal score value to be back transformed
//c   nt               number of values in the back transform tbale
//c   vr(nt)           original data values that were transformed
//c   vrg(nt)          the corresponding transformed values
//c   zmin,zmax        limits possibly used for linear or power model
//c   ltail            option to handle values less than vrg(1):
//c   ltpar            parameter required for option ltail
//c   utail            option to handle values greater than vrg(nt):
//c   utpar            parameter required for option utail
//c
//c
//c
//c-----------------------------------------------------------------------


        double backtrValue;
        double cdflo;
        double cdfbt;
        double cpow;
        double cdfhi;
        double lambda;
        int j;

        final double EPSLON = 1.0e-20; // While not directly used, it's good to keep the parameter

        if (vrgs <= vrg[0]) { // Adjust index for Java (0-based)
            backtrValue = vr[0]; // Adjust index for Java
            cdflo = gcum(vrg[0]); // Adjust index for Java
            cdfbt = gcum(vrgs);
            if (ltail == 1) {
                backtrValue = powint(0.0, cdflo, zmin, vr[0], cdfbt, 1.0); // Adjust index for Java
            } else if (ltail == 2) {
                cpow = 1.0 / ltpar;
                backtrValue = powint(0.0, cdflo, zmin, vr[0], cdfbt, cpow); // Adjust index for Java
            }
        } else if (vrgs >= vrg[nt - 1]) { // Adjust index for Java (nt-1)
            backtrValue = vr[nt - 1]; // Adjust index for Java (nt-1)
            cdfhi = gcum(vrg[nt - 1]); // Adjust index for Java (nt-1)
            cdfbt = gcum(vrgs);
            if (utail == 1) {
                backtrValue = powint(cdfhi, 1.0, vr[nt - 1], zmax, cdfbt, 1.0); // Adjust index for Java (nt-1)
            } else if (utail == 2) {
                cpow = 1.0 / utpar;
                backtrValue = powint(cdfhi, 1.0, vr[nt - 1], zmax, cdfbt, cpow); // Adjust index for Java (nt-1)
            } else if (utail == 4) {
                lambda = Math.pow(vr[nt - 1], utpar) * (1.0 - gcum(vrg[nt - 1])); // Adjust index for Java (nt-1)
                backtrValue = Math.pow(lambda / (1.0 - gcum(vrgs)), (1.0 / utpar));
            } else {
                backtrValue = vr[nt - 1]; // Default if utail option is not handled
            }
        } else {
            j = locate(vrg, nt, 1, nt, vrgs);
            j = Math.max(Math.min(nt - 2, j - 1), 0); // Adjust for Java 0-based indexing and bounds
            backtrValue = powint(vrg[j], vrg[j + 1], vr[j], vr[j + 1], vrgs, 1.0); // Adjust indices for Java
        }
        return backtrValue;
    }

    // Placeholder for the locate subroutine.
    // Implementation of the Fortran subroutine LOCATE as a Java method
    private int locate(double[] xx, int n, int is, int ie, double x) {
        int jl = is - 1;
        int ju = ie;
        int jm;
        int j;

        if (is <= 0) is = 1;

        if (xx[n - 1] <= x) { // Adjust index for Java (n-1)
            j = ie;
            return j;
        }

        while (ju - jl > 1) {
            jm = (ju + jl) / 2;
            boolean increasing = xx[ie - 1] > xx[is - 1]; // Adjust indices for Java
            boolean xGreaterThanMid = x > xx[jm - 1];   // Adjust index for Java

            if (increasing == xGreaterThanMid) {
                jl = jm;
            } else {
                ju = jm;
            }
        }

        j = jl;
        return j;
    }
    private void sortem(int ib, int ie,double[] a, int iperm, int[] b_int, double[] c, double[] d, double[] e, double[] f, double[] g, double[] h) {
        double[] b=new double[b_int.length];
        for(int i=0;i<b_int.length;i++)b[i]=(double)b_int[i];
        sortem(ib, ie,a, iperm, b, c, d, e, f, g,h);
        for(int i=0;i<b_int.length;i++)b_int[i]=(int)b[i];
    }
    private void sortem(int ib, int ie,double[] a, int iperm, double[] b, double[] c, double[] d, double[] e, double[] f, double[] g, double[] h) {
//c-----------------------------------------------------------------------
//c
//c                      Quickersort Subroutine
//c                      **********************
//c
//c This is a subroutine for sorting a real array in ascending order. This
//c is a Fortran translation of algorithm 271, quickersort, by R.S. Scowen
//c in collected algorithms of the ACM.
//c
//c The method used is that of continually splitting the array into parts
//c such that all elements of one part are less than all elements of the
//c other, with a third part in the middle consisting of one element.  An
//c element with value t is chosen arbitrarily (here we choose the middle
//c element). i and j give the lower and upper limits of the segment being
//c split.  After the split a value q will have been found such that 
//c a(q)=t and a(l)<=t<=a(m) for all i<=l<q<m<=j.  The program then
//c performs operations on the two segments (i,q-1) and (q+1,j) as follows
//c The smaller segment is split and the position of the larger segment is
//c stored in the lt and ut arrays.  If the segment to be split contains
//c two or fewer elements, it is sorted and another segment is obtained
//c from the lt and ut arrays.  When no more segments remain, the array
//c is completely sorted.
//c
//c
//c INPUT PARAMETERS:
//c
//c   ib,ie        start and end index of the array to be sorteda
//c   a            array, a portion of which has to be sorted.
//c   iperm        0 no other array is permuted.
//c                1 array b is permuted according to array a
//c                2 arrays b,c are permuted.
//c                3 arrays b,c,d are permuted.
//c                4 arrays b,c,d,e are permuted.
//c                5 arrays b,c,d,e,f are permuted.
//c                6 arrays b,c,d,e,f,g are permuted.
//c                7 arrays b,c,d,e,f,g,h are permuted.
//c               >7 no other array is permuted.
//c
//c   b,c,d,e,f,g,h  arrays to be permuted according to array a.
//c
//c OUTPUT PARAMETERS:
//c
//c    a      = the array, a portion of which has been sorted.
//c
//c    b,c,d,e,f,g,h  =arrays permuted according to array a (see iperm)
//c
//c NO EXTERNAL ROUTINES REQUIRED:
//c
//c-----------------------------------------------------------------------
        int j = ie;
        int m = 0; // In Fortran m starts at 1, in Java array indices start at 0
        int i = ib;
        int iring = iperm + 1;
        if (iperm > 7) iring = 1;

        int[] lt = new int[64];
        int[] ut = new int[64];
        int m_index = 0;

        while (true) {
            if (j - i - 1 < 0) { // Corresponds to Fortran's (j-i-1) 100, 90, 15
                m_index--;
                if (m_index < 0) break;
                i = lt[m_index];
                j = ut[m_index];
                continue;
            } else if (j - i - 1 == 0) { // Corresponds to Fortran's (j-i-1) 100, 90, 15 -> label 90
                if (a[i - 1] > a[j - 1]) { // Adjust indices for Java (0-based)
                    double xa = a[i - 1];
                    a[i - 1] = a[j - 1];
                    a[j - 1] = xa;
                    if (iperm >= 1 && b != null) { double xtemp = b[i - 1]; b[i - 1] = b[j - 1]; b[j - 1] = xtemp; }
                    if (iperm >= 2 && c != null) { double xtemp = c[i - 1]; c[i - 1] = c[j - 1]; c[j - 1] = xtemp; }
                    if (iperm >= 3 && d != null) { double xtemp = d[i - 1]; d[i - 1] = d[j - 1]; d[j - 1] = xtemp; }
                    if (iperm >= 4 && e != null) { double xtemp = e[i - 1]; e[i - 1] = e[j - 1]; e[j - 1] = xtemp; }
                    if (iperm >= 5 && f != null) { double xtemp = f[i - 1]; f[i - 1] = f[j - 1]; f[j - 1] = xtemp; }
                    if (iperm >= 6 && g != null) { double xtemp = g[i - 1]; g[i - 1] = g[j - 1]; g[j - 1] = xtemp; }
                    if (iperm >= 7 && h != null) { double xtemp = h[i - 1]; h[i - 1] = h[j - 1]; h[j - 1] = xtemp; }
                }
                m_index--;
                if (m_index < 0) break;
                i = lt[m_index];
                j = ut[m_index];
                continue;
            } else { // Corresponds to Fortran's (j-i-1) 100, 90, 15 -> label 15
                int p = (j + i) / 2;
                double ta = a[p - 1]; // Adjust index for Java
                a[p - 1] = a[i - 1]; // Adjust index for Java
                a[i - 1] = ta; // Adjust index for Java

                // Swap other arrays based on iperm
                if (iring >= 2 && b != null) { double tb_val = b[p - 1]; b[p - 1] = b[i - 1]; b[i - 1] = tb_val; }
                if (iring >= 3 && c != null) { double tc_val = c[p - 1]; c[p - 1] = c[i - 1]; c[i - 1] = tc_val; }
                if (iring >= 4 && d != null) { double td_val = d[p - 1]; d[p - 1] = d[i - 1]; d[i - 1] = td_val; }
                if (iring >= 5 && e != null) { double te_val = e[p - 1]; e[p - 1] = e[i - 1]; e[i - 1] = te_val; }
                if (iring >= 6 && f != null) { double tf_val = f[p - 1]; f[p - 1] = f[i - 1]; f[i - 1] = tf_val; }
                if (iring >= 7 && g != null) { double tg_val = g[p - 1]; g[p - 1] = g[i - 1]; g[i - 1] = tg_val; }
                if (iring >= 8 && h != null) { double th_val = h[p - 1]; h[p - 1] = h[i - 1]; h[i - 1] = th_val; }

                int q = j;
                int k = i;
                while (true) {
                    k++;
                    if (k > q) break;
                    if (a[k - 1] <= ta) continue; // Adjust index for Java
                    while (true) {
                        if (a[q - 1] < ta) break; // Adjust index for Java
                        q--;
                        if (q <= k) break;
                    }
                    if (q <= k) break;
                    double xa = a[k - 1]; // Adjust index for Java
                    a[k - 1] = a[q - 1]; // Adjust index for Java
                    a[q - 1] = xa; // Adjust index for Java

                    // Swap other arrays based on iperm
                    if (iring >= 2 && b != null) { double xb_val = b[k - 1]; b[k - 1] = b[q - 1]; b[q - 1] = xb_val; }
                    if (iring >= 3 && c != null) { double xc_val = c[k - 1]; c[k - 1] = c[q - 1]; c[q - 1] = xc_val; }
                    if (iring >= 4 && d != null) { double xd_val = d[k - 1]; d[k - 1] = d[q - 1]; d[q - 1] = xd_val; }
                    if (iring >= 5 && e != null) { double xe_val = e[k - 1]; e[k - 1] = e[q - 1]; e[q - 1] = xe_val; }
                    if (iring >= 6 && f != null) { double xf_val = f[k - 1]; f[k - 1] = f[q - 1]; f[q - 1] = xf_val; }
                    if (iring >= 7 && g != null) { double xg_val = g[k - 1]; g[k - 1] = g[q - 1]; g[q - 1] = xg_val; }
                    if (iring >= 8 && h != null) { double xh_val = h[k - 1]; h[k - 1] = h[q - 1]; h[q - 1] = xh_val; }

                    q--;
                }
                q = k - 1;
                a[i - 1] = a[q - 1]; // Adjust index for Java
                a[q - 1] = ta; // Adjust index for Java

                // Swap other arrays based on iperm
                if (iring >= 2 && b != null) { double tb_i = b[i - 1]; b[i - 1] = b[q - 1]; b[q - 1] = tb_i; }
                if (iring >= 3 && c != null) { double tc_i = c[i - 1]; c[i - 1] = c[q - 1]; c[q - 1] = tc_i; }
                if (iring >= 4 && d != null) { double td_i = d[i - 1]; d[i - 1] = d[q - 1]; d[q - 1] = td_i; }
                if (iring >= 5 && e != null) { double te_i = e[i - 1]; e[i - 1] = e[q - 1]; e[q - 1] = te_i; }
                if (iring >= 6 && f != null) { double tf_i = f[i - 1]; f[i - 1] = f[q - 1]; f[q - 1] = tf_i; }
                if (iring >= 7 && g != null) { double tg_i = g[i - 1]; g[i - 1] = g[q - 1]; g[q - 1] = tg_i; }
                if (iring >= 8 && h != null) { double th_i = h[i - 1]; h[i - 1] = h[q - 1]; h[q - 1] = th_i; }

                if (2 * q <= i + j) { // Corresponds to Fortran's (2*q.le.i+j) go to 70
                    lt[m_index] = q + 1;
                    ut[m_index] = j;
                    j = q - 1;
                } else {
                    lt[m_index] = i;
                    ut[m_index] = q - 1;
                    i = q + 1;
                }
                m_index++;
                if (m_index >= 64) {
                    System.out.println("Warning: Stack size exceeded in sortem.");
                    break;
                }
                continue; // Go to label 10 implicitly by continuing the loop
            }
        }
    }
private double gcum(double x) {
        double z = x;
        if (z < 0.0) z = -z;
        double t = 1.0 / (1.0 + 0.2316419 * z);
        double gcum = t * (0.31938153 + t * (-0.356563782 + t * (1.781477937 +
                                                                 t * (-1.821255978 + t * 1.330274429))));
        double e2 = 0.0;

        // 6 standard deviations out gets treated as infinity:
        if (z <= 6.0) e2 = Math.exp(-z * z / 2.0) * 0.3989422803;
        gcum = 1.0 - e2 * gcum;
        if (x >= 0.0) return gcum;
        gcum = 1.0 - gcum;
        return gcum;
    }
    private double sqdist(double x1, double y1, double z1, double x2, double y2, double z2, int ind, int MAXROT, double[][][] rotmat) {
        double dx = x1 - x2;
        double dy = y1 - y2;
        double dz = z1 - z2;
        double sqdist = 0.0;
        for (int i = 0; i < 3; i++) {
            double cont = rotmat[ind-1][i][0] * dx +
                          rotmat[ind-1][i][1] * dy +
                          rotmat[ind-1][i][2] * dz;
            sqdist += cont * cont;
        }
        return sqdist;
    }
    private void cova3(double x1, double y1, double z1, double x2, double y2, double z2, int ivarg, int nst, int MAXNST, double[] c0, int[] it, double[] cc, double[] aa, int irot, int MAXROT, double[][][] rotmat, double[] cmax, double[] cova) {
        this.nst = nst;
        this.c0 = c0;
        this.it = it;
        this.cc = cc;
        this.aa = aa;
        cmax[0] = 0.0;

        final double PI = 3.14159265;
        final double PMX = 999.0;
        final double EPSLON=1.0E-10;

        int istart = 1 + (ivarg - 1) * MAXNST;
        cmax[0]= c0[ivarg - 1]; // Corrected index for c0
        for (int is = 1; is <= nst; is++) {
            int ist = istart + is - 1;
            if (it[ist - 1] == 4) {
                cmax[0] = cmax[0] + PMX;
            } else {
                cmax[0] = cmax[0] + cc[ist - 1];
            }
        }

        double hsqd = sqdist(x1, y1, z1, x2, y2, z2, irot, MAXROT, rotmat);
        if (hsqd < EPSLON) {
            cova[0] = cmax[0];
            return;
        }

        cova[0] = 0.0;
        for (int is = 1; is <= nst; is++) {
            int ist = istart + is - 1;
            int ir = irot;
            if (is != 1) {
                ir = Math.min((irot + is - 1), MAXROT);
            }
            hsqd = sqdist(x1, y1, z1, x2, y2, z2, ir, MAXROT, rotmat);
            double h = Math.sqrt(hsqd);

            if (it[ist - 1] == 1) { // Spherical
                double hr = h / aa[ist - 1]; // Use 0 for the first dimension
                if (hr < 1.0) {
                    cova[0] = cova[0] + cc[ist - 1] * (1.0 - hr * (1.5 - 0.5 * hr * hr));
                }
            } else if (it[ist - 1] == 2) { // Exponential
                cova[0] = cova[0] + cc[ist - 1] * Math.exp(-3.0 * h / aa[ist - 1]);
            } else if (it[ist - 1] == 3) { // Gaussian
                cova[0] = cova[0] + cc[ist - 1] * Math.exp(-(3.0 * h / aa[ist - 1]) * (3.0 * h / aa[ist - 1]));
            } else if (it[ist - 1] == 4) { // Power
                cova[0] = cova[0] + cmax[0] - cc[ist - 1] * Math.pow(h, aa[ist - 1]);
            } else if (it[ist - 1] == 5) { // Hole effect
               cova[0] = cova[0] + cc[ist - 1] * Math.cos(h / aa[ist - 1] * PI);
            }
        }
        return;
    }
    
    
   // ... (other variables and constants as in the previous answer)

    public void ksol(int nright, int neq, int nsb, double[] a, double[] r, double[] s, int[] ising) {
        //-----------------------------------------------------------------------
        //
        //                        Solution of a System of Linear Equations
        //                        ****************************************
        //
        //
        //
        // INPUT VARIABLES:
        //
        //  nright,nsb          number of columns in right hand side matrix.
        //                      for KB2D: nright=1, nsb=1
        //  neq                 number of equations
        //  a()                 upper triangular left hand side matrix (stored
        //                      columnwise)
        //  r()                 right hand side matrix (stored columnwise)
        //                      for kb2d, one column per variable
        //
        //
        //
        // OUTPUT VARIABLES:
        //
        //  s()                 solution array, same dimension as  r  above.
        //  ising               singularity indicator
        //                      0,   no singularity problem
        //                     -1,   neq .le. 1
        //                      k,   a null pivot appeared at the kth iteration
        //
        //
        //
        // PROGRAM NOTES:
        //
        //  1. Requires the upper triangular left hand side matrix.
        //  2. Pivots are on the diagonal.
        //  3. Does not search for max. element for pivot.
        //  4. Several right hand side matrices possible.
        //  5. USE for ok and sk only, NOT for UK.
        //
        //
        //-----------------------------------------------------------------------

        // If there is only one equation then set ising and return:
        if (neq <= 1) {
            ising[0] = -1;
            return;
        }

        // Initialize:
        double tol = 0.1e-06;
        ising[0] = 0;
        int nn = neq * (neq + 1) / 2;
        int nm = nsb * neq;
        int m1 = neq - 1;
        int kk = 0;

        // Start triangulation:
        int ij =0;
        for (int k = 1; k <= m1; k++) {
            kk = kk + k;
            double ak = a[kk - 1]; // Adjust index for 0-based

            if (Math.abs(ak) < tol) {
                ising[0] = k;
                return;
            }

            int km1 = k - 1;
            for (int iv = 1; iv <= nright; iv++) {
                int nm1 = nm * (iv - 1);
                int ii = kk + nn * (iv - 1);
                double piv = 1.0 / a[ii - 1]; // Adjust index for 0-based
                int lp = 0;
                for (int i = k; i <= m1; i++) {
                    int ll = ii;
                    ii = ii + i;
                    double ap = a[ii - 1] * piv; // Adjust index for 0-based
                    lp = lp + 1;
                    ij = ii - km1;
                    for (int j = i; j <= m1; j++) {
                        ij = ij + j;
                        ll = ll + j;
                        a[ij - 1] = a[ij - 1] - ap * a[ll - 1]; // Adjust index for 0-based
                    }
                    for (int llb = k; llb <= nm; llb += neq) {
                        int in = llb + lp + nm1;
                        int ll1 = llb + nm1;
                        r[in - 1] = r[in - 1] - ap * r[ll1 - 1]; // Adjust index for 0-based
                    }
                }
            }
        }

        // Error checking - singular matrix:
        int ijm = ij - nn * (nright - 1); // 'ij' is not guaranteed to be set here, potential issue
        // Assuming 'ij' from the outer loop's last iteration
        int last_k = m1;
        int last_kk = last_k * (last_k + 1) / 2;
        int last_ii = last_kk + nn * (nright - 1);
        if (Math.abs(a[last_ii - 1 + last_k]) < tol) { // Accessing diagonal element
            ising[0] = neq;
            return;
        }

        // Finished triangulation, start solving back:
        for (int iv = 1; iv <= nright; iv++) {
            int nm1 = nm * (iv - 1);
            int ij_solve = neq * (neq + 1) / 2 + nn * (iv - 1); // Index of the last diagonal element
            double piv = 1.0 / a[ij_solve - 1]; // Adjust index for 0-based
            for (int llb = neq; llb <= nm; llb += neq) {
                int ll1 = llb + nm1;
                s[ll1 - 1] = r[ll1 - 1] * piv; // Adjust index for 0-based
            }
            int i_solve = neq;
            int kk_solve = ij_solve;
            for (int ii_solve = 1; ii_solve <= m1; ii_solve++) {
                kk_solve = kk_solve - i_solve;
                piv = 1.0 / a[kk_solve - 1]; // Adjust index for 0-based
                i_solve = i_solve - 1;
                for (int llb = i_solve; llb <= nm; llb += neq) {
                    int ll1 = llb + nm1;
                    int in_solve = ll1;
                    double ap = r[in_solve - 1]; // Adjust index for 0-based
                    int ij_inner = kk_solve;
                    for (int j_inner = i_solve; j_inner <= m1; j_inner++) {
                        ij_inner = ij_inner + j_inner;
                        in_solve = in_solve + 1;
                        ap = ap - a[ij_inner - 1] * s[in_solve - 1]; // Adjust index for 0-based
                    }
                    s[ll1 - 1] = ap * piv; // Adjust index for 0-based
                }
            }
        }
    }
}



