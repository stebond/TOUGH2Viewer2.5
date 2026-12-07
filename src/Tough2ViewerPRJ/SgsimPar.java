/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Tough2ViewerPRJ;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 *
 * @author stefano.bondua
 */
public class SgsimPar {
int nx, ny, nz, itrans, ntr, idbg, llvm, icollvm, nvaril, ktype;
double colocorr;
double xsiz, ysiz, zsiz, xmn, ymn, zmn, varred, zmin, zmax,tmin,tmax;
double ltpar,utpar;
int nxy, nxyz, nd, lin, lout, ldbg, ltail,  utail;
int nsim,ismooth;  // /simula/
double radius, radsqd, sang1, sang2, sang3, sanis1, sanis2; // /search/
double radius1,radius2;
int noct, ndmin, ndmax, sstrat, mults, nmult;
int nst, isrot; // /cova3d/
int[] it;
double[] c0=new double[1];
double[] cc ;
double[] aa ;
double[] aa1;
double[] aa2;
double[] ang1 ;
double[] ang2 ;
double[] ang3 ;
double[] anis1 ;
double[] anis2 ;
String transfl, smthfl, tmpfl, datafl, outfl, dbgfl, lvmfl;
String AbsolutePath;
int seedNumber;
int nodmax;
int ixl;
int iyl;
int izl;
int ivrl;
int iwt;
int isecvr;
int isvr;
int iswt;


    /**
     * Rotation and scaling matrix of one nested structure (same as SETROT of GSLIB):
     * applied to a separation vector it gives the reduced vector whose length is the
     * distance in units of the range aa of the structure.
     */
    private double[][] structureRotation(int is) {
        final double DEG2RAD = Math.PI / 180.0;
        double a1 = ang1[is];
        double alpha = (a1 >= 0.0 && a1 < 270.0) ? (90.0 - a1) * DEG2RAD : (450.0 - a1) * DEG2RAD;
        double beta = -ang2[is] * DEG2RAD;
        double theta = ang3[is] * DEG2RAD;
        double sina = Math.sin(alpha), cosa = Math.cos(alpha);
        double sinb = Math.sin(beta), cosb = Math.cos(beta);
        double sint = Math.sin(theta), cost = Math.cos(theta);
        double an1 = aa1[is] / aa[is];
        double an2 = aa2[is] / aa[is];
        double afac1 = 1.0 / Math.max(an1, 1.0e-20);
        double afac2 = 1.0 / Math.max(an2, 1.0e-20);
        double[][] r = new double[3][3];
        r[0][0] = cosb * cosa;
        r[0][1] = cosb * sina;
        r[0][2] = -sinb;
        r[1][0] = afac1 * (-cost * sina + sint * sinb * cosa);
        r[1][1] = afac1 * (cost * cosa + sint * sinb * sina);
        r[1][2] = afac1 * sint * cosb;
        r[2][0] = afac2 * (sint * sina + cost * sinb * cosa);
        r[2][1] = afac2 * (-sint * cosa + cost * sinb * sina);
        r[2][2] = afac2 * cost * cosb;
        return r;
    }

    /**
     * Variogram gamma(h) = cmax - C(h) of the nested model (nugget c0 and the structures it, cc,
     * ang1-3, aa, aa1, aa2) for the separation vector (hx, hy, hz). Same model types and
     * conventions as SGSIM (GSLIB): 1 spherical, 2 exponential, 3 Gaussian (practical range),
     * 4 power, 5 hole effect. gamma(0) = 0.
     */
    public double computeVariogram3D(double hx, double hy, double hz) {
        final double PMX = 999.0;
        double cmax = c0[0];
        for (int is = 0; is < nst; is++) {
            cmax += (it[is] == 4) ? PMX : cc[is];
        }
        if (hx * hx + hy * hy + hz * hz < 1.0e-20) {
            return 0.0;
        }
        double cova = 0.0;
        for (int is = 0; is < nst; is++) {
            double[][] r = structureRotation(is);
            double sq = 0.0;
            for (int i = 0; i < 3; i++) {
                double c = r[i][0] * hx + r[i][1] * hy + r[i][2] * hz;
                sq += c * c;
            }
            double h = Math.sqrt(sq);
            switch (it[is]) {
                case 1:
                    double hr = h / aa[is];
                    if (hr < 1.0) {
                        cova += cc[is] * (1.0 - hr * (1.5 - 0.5 * hr * hr));
                    }
                    break;
                case 2:
                    cova += cc[is] * Math.exp(-3.0 * h / aa[is]);
                    break;
                case 3:
                    cova += cc[is] * Math.exp(-(3.0 * h / aa[is]) * (3.0 * h / aa[is]));
                    break;
                case 4:
                    cova += cmax - cc[is] * Math.pow(h, aa[is]);
                    break;
                case 5:
                    cova += cc[is] * Math.cos(h / aa[is] * Math.PI);
                    break;
                default:
                    break;
            }
        }
        return cmax - cova;
    }

    /**
     * Values to draw the variogram model along the three coordinate axes: column 0 = x (E-W),
     * 1 = y (N-S), 2 = z (vertical), at nh lags 0, 1, ..., nh-1 of the cell size of each axis.
     *
     * @return array [2][nh][3]: [0] = distance h, [1] = variogram gamma(h)
     */
    public double[][][] getVariogramCurves3D(int nh, double dx, double dy, double dz) {
        double[][][] out = new double[2][nh][3];
        for (int i = 0; i < nh; i++) {
            out[0][i][0] = i * dx;
            out[1][i][0] = computeVariogram3D(i * dx, 0.0, 0.0);
            out[0][i][1] = i * dy;
            out[1][i][1] = computeVariogram3D(0.0, i * dy, 0.0);
            out[0][i][2] = i * dz;
            out[1][i][2] = computeVariogram3D(0.0, 0.0, i * dz);
        }
        return out;
    }

public void WriteParametersFile()
    {
        try
        {
            PrintWriter writer = new PrintWriter(new FileWriter(AbsolutePath+"SGSIM.PAR"));
            writer.write("                  Parameters for SGSIM\n");  
            writer.write("                  ********************\n");
            writer.write("\n");
            writer.write("START OF PARAMETERS:\n");
            writer.write(datafl+"                    \\file with data\n");
            String out=" "+Integer.toString(ixl);
            out = out+" "+Integer.toString(iyl);
            out = out+" "+Integer.toString(izl);
            out = out+" "+Integer.toString(ivrl);
            out = out+" "+Integer.toString(iwt);
            out = out+" "+Integer.toString(isecvr);
            out = out+"                   \\columns for X,Y,Z,vr,wt,sec.var.\n";
            writer.write(out);
            out=Double.toString(tmin);
            out+=" "+Double.toString(tmax)+"                    \\trimming limits\n";
            writer.write(out);
            out=Integer.toString(itrans)+"                              \\transform the data (0=no, 1=yes)\n";
            writer.write(out);
            out=transfl+"                      \\file for output trans table\n";
            writer.write(out);
            out=Integer.toString(ismooth)+"                              \\consider ref. dist (0=no, 1=yes\n";
            writer.write(out);
            out=smthfl+"                   \\file with ref. dist distribution\n";
            writer.write(out);
            out = Integer.toString(isvr)+" "+Integer.toString(iswt)+"                            \\columns for vr and wt\n";
            writer.write(out);
            //0.0    15.0                   \  zmin,zmax(tail extrapolation)
            out=Double.toString(zmin)+" "+Double.toString(zmax)+"                       \\zmin,zmax(tail extrapolation)\n";
            writer.write(out);
            out=Integer.toString(ltail)+" "+Double.toString(ltpar)+"                          \\lower tail option, parameter\n";
            writer.write(out);
            out=Integer.toString(utail)+" "+Double.toString(utpar)+"                         \\upper tail option, parameter\n";
            writer.write(out);
            out=Integer.toString(idbg)+"                              \\debugging level: 0,1,2,3\n";
            writer.write(out);
            out=dbgfl+"                      \\file for debugging output\n";
            writer.write(out);
            out=outfl+"                      \\file for simulation output\n";
            writer.write(out);
            out=Integer.toString(nsim)+"                              \\number of realizations to generate\n";
            writer.write(out);
            out=Integer.toString(nx)+"   "+Double.toString(xmn)+"   "+Double.toString(xsiz)+"                \\nx,xmn,xsiz\n";
            writer.write(out);
            out=Integer.toString(ny)+"   "+Double.toString(ymn)+"   "+Double.toString(ysiz)+"                \\ny,ymn,ysiz\n";
            writer.write(out);
            out=Integer.toString(nz)+"   "+Double.toString(zmn)+"   "+Double.toString(zsiz)+"                \\nz,zmn,zsiz\n";
            writer.write(out);
            out=Integer.toString(seedNumber)+"                         \\random number seed\n";
            writer.write(out);
            out=Integer.toString(ndmin)+" "+Integer.toString(ndmax)+"                           \\min and max original data for sim\n";
            writer.write(out);
            out=Integer.toString(nodmax)+"                            \\number of simulated nodes to use\n";
            writer.write(out);
            out=Integer.toString(sstrat)+"                             \\assign data to nodes (0=no, 1=yes)\n";
            writer.write(out);
            out=Integer.toString(mults)+" "+Integer.toString(nmult)+"                           \\multiple grid search (0=no, 1=yes),num\n";
            writer.write(out);
            out=Integer.toString(noct)+"                            \\maximum data per octant (0=not used\n";
            writer.write(out);
            //10.0  10.0  10.0              
            out=Double.toString(radius)+" "+Double.toString(radius1)+" "+Double.toString(radius2)+"                           \\maximum search radii (hmax,hmin,vert)\n";
            writer.write(out);
            out=Double.toString(sang1)+" "+Double.toString(sang2)+" "+Double.toString(sang3)+"                                 \\angles for search ellipsoid\n";
            writer.write(out);
            //4     0.60   1.0              \ktype: 0=SK,1=OK,2=LVM,3=EXDR,4=COLC
            out=Integer.toString(ktype)+" "+Double.toString(colocorr)+" "+Double.toString(varred)+"                           \\ktype: 0=SK,1=OK,2=LVM,3=EXDR,4=COLC\n";
            writer.write(out);
            //ydata.dat                     \  file with LVM, EXDR, or COLC variable
            out=lvmfl+"                     \\file with LVM, EXDR, or COLC variable\n";
            writer.write(out);
            //4                             \  column for secondary variable
            out=Integer.toString(icollvm)+"                     \\column for secondary variable\n";
            writer.write(out);
            //1    0.1                      \nst, nugget effect
            out=Integer.toString(nst)+" "+Double.toString(c0[0])+"                           \\nst, nugget effect\n";
            writer.write(out);
            for(int i=0;i<nst;i++)
            {
                //1    0.9  0.0   0.0   0.0     \it,cc,ang1,ang2,ang3
                out=Integer.toString(it[i])+" "+Double.toString(cc[i])+" "+Double.toString(ang1[i])+" "+Double.toString(ang2[i])+" "+Double.toString(ang3[i])+"                           \\it,cc,ang1,ang2,ang3\n";
                writer.write(out);
                out=" "+Double.toString(aa[i])+" "+Double.toString(aa1[i])+" "+Double.toString(aa2[i])+"                           \\a_hmax, a_hmin, a_vert\n";
                writer.write(out);
            }
//                  Parameters for SGSIM
//                  ********************
//
//START OF PARAMETERS:
//cluster.dat                    \file with data
//1  2  0  3  5  0              \  columns for X,Y,Z,vr,wt,sec.var.
//-1.0       1.0e21             \  trimming limits
//0                             \transform the data (0=no, 1=yes)
//sgsim.trn                     \  file for output trans table
//0                             \  consider ref. dist (0=no, 1=yes)
//histsmth.out                  \  file with ref. dist distribution
//1  2                          \  columns for vr and wt
//0.0    15.0                   \  zmin,zmax(tail extrapolation)
//1       0.0                   \  lower tail option, parameter
//1      15.0                   \  upper tail option, parameter
//1                             \debugging level: 0,1,2,3
//sgsim.dbg                     \file for debugging output
//sgsim.out                     \file for simulation output
//1                             \number of realizations to generate
//50    0.5    1.0              \nx,xmn,xsiz
//50    0.5    1.0              \ny,ymn,ysiz
//1     0.5    1.0              \nz,zmn,zsiz
//69069                         \random number seed
//0     8                       \min and max original data for sim
//12                            \number of simulated nodes to use
//1                             \assign data to nodes (0=no, 1=yes)
//1     3                       \multiple grid search (0=no, 1=yes),num
//0                             \maximum data per octant (0=not used)
//10.0  10.0  10.0              \maximum search radii (hmax,hmin,vert)
//0.0   0.0   0.0              \angles for search ellipsoid
//4     0.60   1.0              \ktype: 0=SK,1=OK,2=LVM,3=EXDR,4=COLC
//ydata.dat                     \  file with LVM, EXDR, or COLC variable
//4                             \  column for secondary variable
//1    0.1                      \nst, nugget effect
//1    0.9  0.0   0.0   0.0     \it,cc,ang1,ang2,ang3
//10.0  10.0  10.0              \a_hmax, a_hmin, a_vert            
            
            
            writer.close();
        }
        catch (IOException e)
        {
            System.err.println("Error writing to output file: " + e.getMessage());
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }
    }
}

