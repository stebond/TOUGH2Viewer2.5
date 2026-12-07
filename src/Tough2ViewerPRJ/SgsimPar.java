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

