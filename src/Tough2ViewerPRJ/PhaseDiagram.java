/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Tough2ViewerPRJ;

import java.util.ArrayList;
import javax.swing.DefaultListModel;

/**
 *
 * @author stefano.bondua
 */
public class PhaseDiagram {
    String Title;
    int n_lines;
    ArrayList series=new ArrayList();
    ArrayList serie_names=new ArrayList();
    ArrayList variable_names=new ArrayList();
    ArrayList serie_varname=new ArrayList();
    
    public void setTitle(String TitleName)
    {
        Title=TitleName;
    }
    public String getTitle()
    {
        return Title;
    }
    public void set_N_Llines(int n)
    {
        n_lines=n;
        
    }
    public void addData(String seriename,double[][] xy,String[] varnames)
    {
        series.add(xy);
        serie_names.add(seriename);
        serie_varname.add(varnames);
    }
    
}
