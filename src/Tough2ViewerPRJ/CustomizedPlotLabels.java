/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Tough2ViewerPRJ;

import java.util.ArrayList;
import org.jfree.chart.labels.StandardXYItemLabelGenerator;
import org.jfree.chart.labels.StandardXYToolTipGenerator;
import org.jfree.data.xy.XYDataset;

/**
 *
 * @author stefano.bondua
 */
public class CustomizedPlotLabels extends StandardXYItemLabelGenerator{
            ArrayList[] labels;
            String labelformat;
            int pippo=1;
            @Override
            public String generateLabel(XYDataset dataset, int series, int item)
            {
                //ArrayList[] labels=this.labels;
                String label=(String)labels[series].get(item);
                String var1 = String.format(labelformat, dataset.getXValue(series, item)).replace(",",".");
                String var2 = String.format(labelformat, dataset.getYValue(series, item)).replace(",",".");
                
                String mylabel= label+"("+ var1 + ","+ var2+")";
                return mylabel;
            }
            public void SetLabelFormat(String in)
            {
                labelformat=in;
            }
            public void SetToolTipArray(ArrayList[] in)
            {
                labels=in;
            }
        }   

