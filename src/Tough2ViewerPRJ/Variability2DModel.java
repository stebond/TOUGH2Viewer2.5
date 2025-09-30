/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Tough2ViewerPRJ;

/**
 *
 * @author stefano.bondua
 */
public class Variability2DModel {
    int Nested;
    double Nugget;
    int[] Model_type;
    double[] Sill;
    double[] Range;
    double[] Angle;
    double[] Ratio;
    public void set_Nested(int n_of_struct)
    {
        Nested=n_of_struct;
        Model_type=new int[n_of_struct];
        Sill=new double[n_of_struct];
        Range=new double[n_of_struct];
        Angle=new double[n_of_struct];
        Ratio=new double[n_of_struct];
        
    }
}
