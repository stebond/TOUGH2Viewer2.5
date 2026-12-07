/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Tough2ViewerPRJ;

/**
 *
 * @author stefano.bondua
 */

import java.io.*;
import java.util.*;

public class SpecSim2 {
    // Constants
    private  final double PI = Math.PI;
    private  final int MAX_NESTED = 5;
    
    // Parameters
    private double xmin, ymin, DX, DY, rnugget;
    private int NX, NY, nested, iaRandom;
    private int[] itype = new int[MAX_NESTED];
    private double[] sill = new double[MAX_NESTED];
    private double[] range = new double[MAX_NESTED];
    private double[] angle = new double[MAX_NESTED];
    private double[] ratio = new double[MAX_NESTED];
    private double[][] simulated_values;
    private static final int MAX_SIZE = 65536;
    
    
    private int IDIMEN, NPX, NPY, NPZ;
    private double DNX, DNY, DNZ;
    private int[] NPUN = new int[3];
    private double[] VAL = new double[MAX_SIZE];
    
    private double[] frex = new double[8192];
    private double[] frey = new double[256];
    
    private double[] caa = new double[5];
    private double[] cab = new double[5];
    private double[] cac = new double[5];
    int IALEA=1;
    double ZERO=0.0001;
    
    
    
    

    
    public void readParameters(String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        
        String[] line = reader.readLine().trim().split("\\s+");
        xmin = Double.parseDouble(line[0]);
        ymin = Double.parseDouble(line[1]);
        
        line = reader.readLine().trim().split("\\s+");
        DX = Double.parseDouble(line[0]);
        DY = Double.parseDouble(line[1]);
        
        line = reader.readLine().trim().split("\\s+");
        NX = Integer.parseInt(line[0]);
        NY = Integer.parseInt(line[1]);
        
        line = reader.readLine().trim().split("\\s+");
        rnugget = Double.parseDouble(line[0]);
        nested = Integer.parseInt(line[1]);
        
        for (int i = 0; i < nested; i++) {
            line = reader.readLine().trim().split("\\s+");
            itype[i] = Integer.parseInt(line[0]);
            sill[i] = Double.parseDouble(line[1]);
            range[i] = Double.parseDouble(line[2]);
            angle[i] = Double.parseDouble(line[3]) * (PI / 180.0);
            ratio[i] = Double.parseDouble(line[4]);
        }
        reader.close();
    }
    
    public void generateSimulation() {
        
        IDIMEN=2;
        DNZ=1.0;
        NPZ=1;
        computeCovarianceScaling();
        amspec4();
        fcoe2d();
        computeFFT(1.0);
    }
    
    public void writeOutput(String filename) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
        double mean = 0.0, variance = 0.0;
        int IN=0;
        writer.write("x y z\n");
        for (int i = 0; i < NX; i++) {
            for (int j = 0; j < NY; j++) {
                double xcor = xmin + i * DX;
                double ycor = ymin + j * DY;
                IN=IN+1;
                int indd=(IN-1)*2+1;
                writer.write(xcor + " " + ycor + " " + VAL[(IN-1)*2+1-1] + "\n");
                simulated_values[i][j]=VAL[(IN-1)*2+1-1];
                mean += VAL[(IN-1)*2+1-1];
                variance += VAL[(IN-1)*2+1-1] * VAL[(IN-1)*2+1-1];
            }
        }
        writer.close();
        
        mean /= (NX * NY);
        variance = (variance / (NX * NY)) - (mean * mean);
        
        System.out.println("Mean = " + mean + " Variance = " + variance);
    }
    public double[][] GetSimulatedValues(){
        
        int IN=0;
        
        for (int i = 0; i < NX; i++) {
            for (int j = 0; j < NY; j++) {
                double xcor = xmin + i * DX;
                double ycor = ymin + j * DY;
                IN=IN+1;
                int indd=(IN-1)*2+1;
                simulated_values[i][j]=VAL[(IN-1)*2+1-1];
            }
        }
        return simulated_values;
    }
    
    public void setVarModelParameters(Variability2DModel varModel)
    {
        rnugget = varModel.Nugget;
        nested = varModel.Nested;
        itype=new int[nested];
        sill = new double[nested];
        range = new double[nested];
        angle = new double[nested];
        ratio = new double[nested];
        for (int i = 0; i < nested; i++) {
            
            itype[i] = varModel.Model_type[i];
            sill[i] = varModel.Sill[i];
            range[i] = varModel.Range[i];
            angle[i] = varModel.Angle[i] * (PI / 180.0);
            ratio[i] = varModel.Ratio[i];
        } 
    
    }
    public void setGridParamters(double xmin_call,double ymin_call,double dx_call, double dy_call, int nx_call, int ny_call)
    {
        xmin=xmin_call;
        ymin=ymin_call;
        DX=dx_call;
        DY=dy_call;
        NX=nx_call;
        NY=ny_call;
        simulated_values=new double[NX][NY];
    }
    public void setSpecSimParam(int seed_number)
    {
        IALEA=seed_number;
    }
    public static void main(String[] args) {
        args=new String[2];
        args[0]=Tough2ViewerPRJ.AppFiles.work("FILE.PAR");
        args[1]=Tough2ViewerPRJ.AppFiles.work("SPECSIM.CSV");
        if (args.length < 2) {
            System.out.println("Usage: java SpecSim2 <input file> <output file>");
            return;
        }
        
        SpecSim2 sim = new SpecSim2();
        try {
            sim.readParameters(args[0]);
            sim.generateSimulation();
            sim.writeOutput(args[1]);
        } catch (IOException e) {
            System.out.println("Error reading or writing file: " + e.getMessage());
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }
    }
    public double random(int ix) {
        
    int A = 16807;
    int B15 = 32768;
    int B16 = 65536;
    int P = 2147483647;
      
      int xhi = ix / B16;
        int xalo = (ix - xhi * B16) * A;
        int leftlo = xalo / B16;
        int fhi = xhi * A + leftlo;
        int k = fhi / B15;
        
        ix = (((xalo - leftlo * B16) - P) + (fhi - k * B15) * B16) + k;
        if (ix < 0) {
            ix += P;
        }
        IALEA=ix;
        return (double) ix * 4.656612875E-10;
    }
    public void computeFFT(double sign) {
        int[] NN = new int[3];
        
        
        
        int NDIM = IDIMEN;
        System.arraycopy(NPUN, 0, NN, 0, IDIMEN);

        int NTOT = 1;
        for (int i = 0; i < NDIM; i++) {
            NTOT *= NN[i];
        }

        int NPREV = 1;
        for (int i = NDIM - 1; i >= 0; i--) {
            int N = NN[i];
            int NREM = NTOT / (N * NPREV);
            int IP1 = NPREV * 2;
            int IP2 = IP1 * N;
            int IP3 = IP2 * NREM;
            int I2REV = 1;

            for (int I2 = 1; I2 <= IP2; I2 += IP1) {
                if (I2 < I2REV) {
                    for (int I1 = I2; I1 <= I2 + IP1 - 2; I1 += 2) {
                        for (int I3 = I1; I3 <= IP3; I3 += IP2) {
                            int I3REV = I2REV + I3 - I2;
                            swap(I3-1, I3REV-1);
                            swap(I3 + 1-1, I3REV + 1-1);
                        }
                    }
                }
                int IBIT = IP2 / 2;
                while (IBIT >= IP1 && I2REV > IBIT) {
                    I2REV -= IBIT;
                    IBIT /= 2;
                }
                I2REV += IBIT;
            }

            int IFP1 = IP1;
            while (IFP1 < IP2) {
                int IFP2 = IFP1 * 2;
                double THETA = sign * 2*PI / (IFP2 / IP1);
                double WTEMP = Math.sin(0.5 * THETA);
                double WPR = -2.0 * WTEMP * WTEMP;
                double WPI = Math.sin(THETA);
                double WR = 1.0;
                double WI = 0.0;

                for (int I3 = 1; I3 <= IFP1; I3 += IP1) {
                    for (int I1 = I3; I1 <= I3 + IP1 - 2; I1 += 2) {
                        for (int I2 = I1; I2 <= IP3; I2 += IFP2) {
                            int K1 = I2;
                            int K2 = K1 + IFP1;
                            double TEMPR = WR * VAL[K2-1] - WI * VAL[K2 + 1-1];
                            double TEMPI = WR * VAL[K2 + 1-1] + WI * VAL[K2-1];
                            VAL[K2-1] = VAL[K1-1] - TEMPR;
                            VAL[K2 + 1-1] = VAL[K1 + 1-1] - TEMPI;
                            VAL[K1-1] = VAL[K1-1] + TEMPR;
                            VAL[K1 + 1-1] = VAL[K1 + 1-1] + TEMPI;
                        }
                    }
                    WTEMP = WR;
                    WR = WTEMP * WPR - WI * WPI + WR;
                    WI = WI * WPR + WTEMP * WPI + WI;
                }
                IFP1 = IFP2;
            }
            NPREV *= N;
        }

        if (sign < 0.0) {
            for (int i = 0; i < 2 * NTOT; i++) {
                VAL[i] /= NTOT;
            }
        }
    }

    private void swap(int i, int j) {
        double temp = VAL[i];
        VAL[i] = VAL[j];
        VAL[j] = temp;
    }
    
    public void fcoe2d() {
        int NP1 = NPX;
        int NP2 = (IDIMEN == 1) ? NPX : NPY;
        int NY2 = NP2 / 2;
        int NX2 = NP1 / 2;
        int ID = 1;
        
        
        
        // First row
        double ANGU = 2.0 * PI * random(IALEA);
        VAL[0] *= Math.cos(ANGU);
        VAL[1] = 0.0;

        for (int i = 1; i < NY2; i++) {
            ID++;
            ANGU = 2.0 * PI * random(IALEA);
            double FACT = VAL[(ID - 1) * 2];
            VAL[(ID - 1) * 2] = FACT * Math.cos(ANGU);
            VAL[(ID - 1) * 2 + 1] = FACT * Math.sin(ANGU);
        }
        
        ID++;
        ANGU = 2.0 * PI * random(IALEA);
        double vall=VAL[(ID - 1) * 2];
        vall=vall*Math.cos(ANGU);
        VAL[(ID - 1) * 2] *= Math.cos(ANGU);
        VAL[(ID - 1) * 2 + 1] = 0.0;

        for (int i = NY2 + 1; i < NP2; i++) {
            ID++;
            int IN = (NP2 - i) * 2;
            VAL[(ID - 1) * 2] = VAL[IN];
            VAL[(ID - 1) * 2 + 1] = -VAL[IN + 1];
        }

        if (IDIMEN == 1) return;

        // Rows 2 to NP1/2
        for (int i = 1; i < NX2; i++) {
            for (int j = 0; j < NP2; j++) {
                ID++;
                ANGU = 2.0 * PI * random(IALEA);
                double FACT = VAL[(ID - 1) * 2];
                VAL[(ID - 1) * 2] = FACT * Math.cos(ANGU);
                VAL[(ID - 1) * 2 + 1] = FACT * Math.sin(ANGU);
            }
        }

        // Row NP1/2+1
        ID++;
        ANGU = 2.0 * PI * random(IALEA);
        VAL[(ID - 1) * 2] *= Math.cos(ANGU);
        VAL[(ID - 1) * 2 + 1] = 0.0;

        for (int i = 1; i < NY2; i++) {
            ID++;
            ANGU = 2.0 * PI * random(IALEA);
            double FACT = VAL[(ID - 1) * 2];
            VAL[(ID - 1) * 2] = FACT * Math.cos(ANGU);
            VAL[(ID - 1) * 2 + 1] = FACT * Math.sin(ANGU);
        }
        
        ID++;
        ANGU = 2.0 * PI * random(IALEA);
        VAL[(ID - 1) * 2] *= Math.cos(ANGU);
        VAL[(ID - 1) * 2 + 1] = 0.0;
        
        int ITO = NX2 * NP2 * 2;
        for (int i = NY2 + 1; i < NP2; i++) {
            ID++;
            int IN = (NP2 - i) * 2;
            VAL[(ID - 1) * 2] = VAL[ITO + IN];
            VAL[(ID - 1) * 2 + 1] = -VAL[ITO + IN + 1];
        }

        // Rows NP1/2+2 to NP1
        for (int i = NX2 + 1; i < NP1; i++) {
            for (int j = 0; j < NP2; j++) {
                ID++;
                int IPO;
                if (j == 0) {
                    IPO = (NP1 - i) * NP2 * 2;
                } else {
                    IPO = (NP1 - i) * NP2 * 2 + (NP2 - j) * 2;
                }
                VAL[(ID - 1) * 2] = VAL[IPO];
                VAL[(ID - 1) * 2 + 1] = -VAL[IPO + 1];
            }
        }
    }
    
    public void amspec4() {
        double rangemax = 0.0;
        for (int i = 0; i < nested; i++) {
            double despla = 0.0;
            if(itype[i]==1)despla = range[i];
            if(itype[i]==2)despla =4.0*range[i];
            if(itype[i]==3)despla = 2.0*range[i];
            
            if (despla > rangemax) rangemax = despla;
        }

        // Covariance sampling
        double xshift = rangemax;
        double yshift = 0.0;

        int NX1 = (int) (xshift / DNX);
        double dmx = Math.min(Math.abs(NX1 * DNX - xshift), Math.abs((NX1 + 1) * DNX - xshift));

        yshift = rangemax;
        int NY1 = (int) (yshift / DNY);
        double dmy = Math.min(Math.abs(NY1 * DNY - yshift), Math.abs((NY1 + 1) * DNY - yshift));

        for (int i = 0; i < nested; i++) {
            double a1 = angle[i];
            double r1 = ratio[i];
            caa[i] = Math.cos(a1) * Math.cos(a1) + r1 * Math.sin(a1) * Math.sin(a1);
            cab[i] = Math.sin(a1) * Math.sin(a1) + r1 * Math.cos(a1) * Math.cos(a1);
            cac[i] = (1.0 - r1) * Math.sin(a1) * Math.cos(a1);
        }

        int id = 0;
        for (int i = 1; i <= NPX; i++) {
            double hdix = (i - 1) * DNX - xshift;
            for (int j = 1; j <= NPY; j++) {
                double hdiy = (j - 1) * DNY - yshift;
                id++;
                VAL[2 * id - 2] = 0.0;  // K(ID)
                VAL[2 * id - 1] = 0.0;  // L(ID)

                for (int ii = 0; ii < nested; ii++) {
                    double dx = hdix * caa[ii] + hdiy * cac[ii];
                    double dy = hdix * cac[ii] + hdiy * cab[ii];
                    double h = Math.sqrt(dx * dx + dy * dy);
                    double cova = 0.0;
                    if(itype[ii]==1)
                    {
                            cova = sill[ii] * (1.0 - 1.5 * h / range[ii] + 0.5 * Math.pow(h / range[ii], 3));
                            if (h > range[ii]) cova = 0.0;
                    }
                    if(itype[ii]==2)
                    {
                        cova = sill[ii] * Math.exp(-h / range[ii]);
                            if (h > 4.0 * range[ii]) cova = 0.0;
                    }
                    if(itype[ii]==3)
                    {
                         cova = sill[ii] * Math.exp(-h * h / (range[ii] * range[ii]));
                            if (h > 2.0 * range[ii]) cova = 0.0;
                    }
                    VAL[2 * id - 2] += cova;
                }

                if (Math.abs(hdix) <= dmx && Math.abs(hdiy) <= dmy) {
                    VAL[2 * id - 2] += rnugget;
                }
            }
        }

        // FFT transformation
        computeFFT(-1.0);

        // Frequency scaling
        double wiNX = 1.0 / (DNX * NPX);
        double wiNY = 1.0 / (DNY * NPY);

        for (int i = 0; i < NPX / 2; i++) {
            frex[i] = i * wiNX;
            frex[NPX / 2 + i] = -(NPX / 2 - i ) * wiNX;
        }
        for (int i = 0; i < NPY / 2; i++) {
            frey[i] = i * wiNY;
            frey[NPY / 2 + i] = -(NPY / 2 - i ) * wiNY;
        }

        // Spectral density shift
        int ntotal = NPX * NPY;
        id = 0;
        for (int i = 0; i < NPX; i++) {
            for (int j = 0; j < NPY; j++) {
                id++;
                double v1 = VAL[2 * id - 2];
                double v2 = VAL[2 * id - 1];
                double argum = 2.0 * PI * (xshift * frex[i] + yshift * frey[j]);
                double seno = Math.sin(argum);
                double cose = Math.cos(argum);
                int indd1=2 * id - 2;
                int indd2=2 * id - 1;
                VAL[indd1] = v1 * cose - v2 * seno;
                VAL[indd2] = v2 * cose + v1 * seno;
            }
        }

        // Amplitude Spectrum Calculation
        for (int i = 0; i < ntotal; i++) {
            if (i == 0) VAL[0] *= 2.0;
            VAL[2 * i] = Math.sqrt(Math.abs(VAL[2 * i]));
        }
    }
    double computeCovariance2Points(double dx1, double dy1)
    {
        double cova_tot = 0.0;
        
        for (int i = 0; i < nested; i++) {
            double a1 = angle[i];
            double r1 = ratio[i];
            caa[i] = Math.cos(a1) * Math.cos(a1) + r1 * Math.sin(a1) * Math.sin(a1);
            cab[i] = Math.sin(a1) * Math.sin(a1) + r1 * Math.cos(a1) * Math.cos(a1);
            cac[i] = (1.0 - r1) * Math.sin(a1) * Math.cos(a1);
        }
        for (int ii = 0; ii < nested; ii++)
        {
            double dx = dx1 * caa[ii] + dy1 * cac[ii];
            double dy = dx1 * cac[ii] + dy1 * cab[ii];
            double h = Math.sqrt(dx * dx + dy * dy);
            double cova=0.0;
            if(itype[ii]==1)
            {
                    cova = sill[ii] * (1.0 - 1.5 * h / range[ii] + 0.5 * Math.pow(h / range[ii], 3));
                    if (h > range[ii]) cova = 0.0;
            }
            if(itype[ii]==2)
            {
                cova = sill[ii] * Math.exp(-h / range[ii]);
                    if (h > 4.0 * range[ii]) cova = 0.0;
            }
            if(itype[ii]==3)
            {
                 cova = sill[ii] * Math.exp(-h * h / (range[ii] * range[ii]));
                    if (h > 2.0 * range[ii]) cova = 0.0;
            }
            cova_tot+=cova;        
        }
        return cova_tot;
    }
    void computeCovarianceScaling() {
        double DMINIMO = Math.min(DX, DY);
        DNX = DX / DMINIMO;
        DNY = DY / DMINIMO;
        NPX = findNextPowerOfTwo(NX);
        NPY = findNextPowerOfTwo(NY);
        for (int i = 0; i < nested; i++)
        {
          range[i]=range[i]/DMINIMO;
        }
        NPUN[0] = NPX;
        NPUN[1] = NPY;
        NPUN[2] = NPZ;
    }
    int findNextPowerOfTwo(int num) {
        int power = 1;
        while (power < num) power *= 2;
        return power;
    }
    

    
    
}

