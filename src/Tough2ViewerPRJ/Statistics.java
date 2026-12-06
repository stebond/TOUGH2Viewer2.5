/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Tough2ViewerPRJ;

/**
 *
 * @author stefano.bondua
 */

public class Statistics {
    double mean=0.0;
    double variance=0.0;
    double min;
    double max;
    double dev_std=0.0;
    void compute(double[] variable)
    {
        min=variable[0];
        max=variable[0];
        
        for(int i=0;i<variable.length;i++)
        {
            
                min=Math.min(min, variable[i]);
                max=Math.max(min, variable[i]);
                mean+=variable[i];
                variance+=variable[i]*variable[i];
            
        }
        mean=mean/(double)variable.length;
        variance=variance/(double)(variable.length)-mean*mean;
        dev_std=Math.sqrt(variance);
    }
    void compute(double[][] variable)
    {
        min=variable[0][0];
        max=variable[0][0];
        
        for(int i=0;i<variable.length;i++)
        {
            for(int j=0;j<variable[0].length;j++)
            {
                min=Math.min(min, variable[i][j]);
                max=Math.max(min, variable[i][j]);
                mean+=variable[i][j];
                variance+=variable[i][j]*variable[i][j];
            }
        }
        mean=mean/(variable.length*variable[0].length);
        variance=variance/((double)variable.length*(double)variable[0].length)-mean*mean;
        dev_std=Math.sqrt(variance);
    }
    void compute(double[][][] variable)
    {
        int nx=variable.length;
        int ny=variable[0].length;
        int nz=variable[0][0].length;
        min=variable[0][0][0];
        max=variable[0][0][0];
        
        for(int i=0;i<nx;i++)
        {
            for(int j=0;j<ny;j++)
            {
                for(int k=0;k<nz;k++)
                {
                    min=Math.min(min, variable[i][j][k]);
                    max=Math.max(max, variable[i][j][k]);
                    mean+=variable[i][j][k];
                    variance+=variable[i][j][k]*variable[i][j][k];
                }
            }
        }
        mean=mean/(double)(nx*ny*nz);
        variance=variance/((double)(nx*ny*nz))-mean*mean; 
        dev_std=Math.sqrt(variance);
    }
    
}
