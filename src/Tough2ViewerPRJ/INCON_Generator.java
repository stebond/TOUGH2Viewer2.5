/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Tough2ViewerPRJ;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Hashtable;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.ListModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.ui.RectangleInsets;
import org.mariuszgromada.math.mxparser.Expression;
import org.mariuszgromada.math.mxparser.Function;
import org.mariuszgromada.math.mxparser.License;

/**
 *
 * @author stefano.bondua
 */
public class INCON_Generator extends javax.swing.JFrame {

    /**
     * Creates new form INCON_Generator
     */
    ArrayList SelectedItemElements;
    ChartPanel panelchart1;
    JFreeChart chart;
    int VariableY;
    String FilePathString;
    String tough2viewer_dat_file_name = "none";
    String MESH_file_name = "none";
    String T2_data_file_name = "none";
    String INCON_file_name = "none";
    ArrayList xyz_csv_file = new ArrayList();
    ArrayList free_file_format_file = new ArrayList();
    int n_rows_csv;
    double[][] csv_val_array;
    String[][] format_val_array;
    double[] estimated_V_array;
    String IPRN_format_string;
    int num_of_rec_x_line_modflow=5;
    String[] doubles ={"G11.4","G10.3","G13.6","F7.1","F7.2","F7.3","F7.4","F5.0","F5.1","F5.2","F5.3","F5.4","G11.4","F6.0","F6.1","F6.2","F6.3","F6.4","F6.5","G12.5","G11.4","G9.2"};
    String[] integers={"I11"  ,"I1"  ,"I2"   ,"I3"  ,"I4"  ,"I5"  ,"I11" ,"I2"  ,"I4"  ,"I6"};
    int[] rec_x_line_doubles= {10,11, 9,15,15,15,15,20,20,20,20,20,10,10,10,10,10,10,10,5,6,7};
    int[] rec_x_line_integers={10,60,40,30,25,20,10,25,15,10};
    int IPRN_index=0;
    int mod_flow_variable_to_export=0;
    String var_names[] = {"icelltype", "K", "K22", "K33", "angle1", "angle2", "angle3", "wetdry"};
 
    // Table columns
    private static final int COL_VARIABLE = 0;
    private static final int COL_ENABLE   = 1;
    private static final int COL_TYPE     = 2;
    private static final int COL_VALUE    = 3;
    private static final int COL_ARRAY    = 4;
    private static final String TYPE_CONSTANT = "CONSTANT";
    private static final String TYPE_INTERNAL = "INTERNAL FACTOR";
    private  javax.swing.JComboBox comboArray = new  javax.swing.JComboBox<>();
    private String[] arrayItems = new String[0];
    public INCON_Generator() {
        initComponents();
        update_jLists();
        initTable3();
        
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(Tough2Viewer.dataobj.getVariableName()));
        
        jVar1.setModel(new javax.swing.DefaultComboBoxModel(Tough2Viewer.dataobj.getVariableName()));
        jVar2.setModel(new javax.swing.DefaultComboBoxModel(Tough2Viewer.dataobj.getVariableName()));
        jComboBox_modflow_variable.setModel(new javax.swing.DefaultComboBoxModel(Tough2Viewer.dataobj.getVariableName()));
        SelectedItemElements = new ArrayList();
        jComboBox2.setSelectedIndex(2);

        ArrayList rocksnames = Tough2Viewer.dataobj.get_rocknames();
        int tipirocce = rocksnames.size();
        String[] rocknames_str = new String[tipirocce];
        for (int i = 0; i < tipirocce; i++) {
            rocknames_str[i] = (String) rocksnames.get(i);
        }
        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel(rocknames_str));
        jComboBox8.setModel(new javax.swing.DefaultComboBoxModel(rocknames_str));
        jSlider1.setPaintTicks(true);
        jSlider1.setMinimum(0);
        jSlider1.setMaximum(Tough2Viewer.dataobj.get_TimeSteps() - 1);
        
        jSlider1.setMajorTickSpacing(10);
        jSlider1.setMinorTickSpacing(1);
        jSlider1.setValue(0);
        Font font = new Font("Serif", Font.ITALIC, 15);
        jSlider1.setFont(font);
        jSlider1.setSnapToTicks(true);
        
        SliderLabels.applyTime(jSlider1);//limited labels, first and last always shown
        
        
//        Hashtable labelTable = new Hashtable();
//        for (int i = 0; i < Tough2Viewer.dataobj.get_TimeSteps(); i++) {
//            String myTickLabel = String.valueOf(i);
//            labelTable.put(i, new JLabel(myTickLabel));
//        }
        jSlider1.setPaintLabels(true);
        jSlider2.setPaintTicks(true);
        jSlider2.setMinimum(0);
        jSlider2.setMaximum(Tough2Viewer.dataobj.get_TimeSteps() - 1);
        jSlider2.setMajorTickSpacing(1);
        jSlider2.setMinorTickSpacing(1);
        jSlider2.setValue(0);
        
        jSlider2.setFont(font);
        jSlider2.setSnapToTicks(true);
        
        SliderLabels.applyTime(jSlider2);//limited labels, first and last always shown
        jSlider2.setPaintLabels(true);
        updatelabelformat();
        jTable2.getModel().setValueAt("1.0", 0, 0); 
        jTable2.getModel().setValueAt("1.0", 1, 0); 
        jTable2.getModel().setValueAt("1.0", 2, 0); 
        jTable2.getModel().setValueAt("1.0", 0, 1); 
        jTable2.getModel().setValueAt("2.0", 1, 1); 
        jTable2.getModel().setValueAt("3.0", 2, 1);
        License.iConfirmNonCommercialUse("John Doe");
    }
   void initTable3() {

    String[] columnNames = {"Variable", "Use", "Type", "Value", "Array"};

    DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == COL_ENABLE) return Boolean.class;
            return String.class;
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return column != COL_VARIABLE;
        }
    };

    // Fill the rows

    for (String name : var_names) {
        // Default value: "0" for icelltype, "1.0" for all the others
        String defaultValue = name.equals("icelltype") ? "0" : "1.0";

        model.addRow(new Object[]{
            name,           // Variable
            Boolean.FALSE,  // check box
            TYPE_CONSTANT,  // default type
            defaultValue,   // value (String)
            null            // array selection
        });
    }

    jTable3.setModel(model);

        // ---- from here on: the code of modification 3 ----

        // Type column: editor + renderer
       String[] typeItems = {TYPE_CONSTANT, TYPE_INTERNAL};

    // Type column: editor + renderer
    jTable3.getColumnModel().getColumn(COL_TYPE)
           .setCellEditor(new DefaultCellEditor(new JComboBox<>(typeItems)));
    jTable3.getColumnModel().getColumn(COL_TYPE)
           .setCellRenderer(new ComboRenderer());

    // Array column: editor + renderer
    jTable3.getColumnModel().getColumn(COL_ARRAY)
           .setCellEditor(new DefaultCellEditor(comboArray));
    jTable3.getColumnModel().getColumn(COL_ARRAY)
           .setCellRenderer(new ComboRenderer());

    jTable3.setRowHeight(24);
    setArrayItems_Table3(Tough2Viewer.dataobj.getVariableName());
}


    // ============================================================
    // 3) Fill the column 5 combo box once the array is available
    // ============================================================
  private void setArrayItems_Table3(String[] items) {
    arrayItems = items;
    comboArray.setModel(new DefaultComboBoxModel<>(items));      // editor
    

    TableModel m = jTable3.getModel();

    for (int row = 0; row < m.getRowCount(); row++) {
        String variable = (String) m.getValueAt(row, COL_VARIABLE);

        String match = null;
        for (String item : items) {
            if (item.equalsIgnoreCase(variable)) {
                match = item;
                break;
            }
        }

        m.setValueAt(match, row, COL_ARRAY);

        if (match != null) {
            m.setValueAt(Boolean.TRUE, row, COL_ENABLE);
            m.setValueAt(TYPE_INTERNAL, row, COL_TYPE);
        }
    }
    jTable3.repaint();
}


    // ============================================================
    // 4) Optional renderer: displays a combo box in non-editing cells
    // ============================================================
//    class ComboRenderer extends JComboBox<String> implements TableCellRenderer {
//
//    @Override
//    public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
//            boolean isSelected, boolean hasFocus, int row, int column) {
//
//        // The renderer only needs to DISPLAY the current value,
//        // so it holds a single item and never goes out of sync
//        removeAllItems();
//        if (value != null) {
//            addItem(value.toString());
//        }
//
//        // Match the table selection colors
//        setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
//        setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
//        return this;
//    }
//}
    class ComboRenderer extends DefaultTableCellRenderer {
    @Override
    public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setText(value == null ? "" : value.toString() + "  \u25BE");
        return this;
    }
}
     
    
    public void plot_graph() {
        String Title = "";
        XYSeries series = new XYSeries(Title);
        String VariableName[] = Tough2Viewer.dataobj.getVariableName();
        String VariableNameUM[] = Tough2Viewer.dataobj.getVariablesUM();
        int i = jList2.getSelectedIndex();
        VariableY = (Integer) SelectedItemElements.get(i);
        String VariableYName = VariableName[VariableY] + " (" + VariableNameUM[VariableY] + ")";
        int VariableX = jComboBox2.getSelectedIndex();
        double x;
        double y_of_x;
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        int time_step = jSlider1.getValue();
        String VariableXName = (String) jComboBox2.getSelectedItem();
        for (int i_b = 0; i_b < nxyz; i_b++) {
            y_of_x = (double) Tough2Viewer.dataobj.get_dataArray(i_b, time_step, VariableY);
            if (VariableX == 0) {
                x = (double) Tough2Viewer.dataobj.get_Xo(i_b);
            } else if (VariableX == 1) {
                x = (double) Tough2Viewer.dataobj.get_Yo(i_b);
            } else {
                x = (double) Tough2Viewer.dataobj.get_Zo(i_b);
            }
            series.add(x, y_of_x);
        }
        XYDataset dataset = new XYSeriesCollection(series);

        {
            chart = ChartFactory.createXYLineChart(
                    Title,
                    VariableXName,
                    VariableYName,
                    dataset,
                    org.jfree.chart.plot.PlotOrientation.HORIZONTAL,
                    false,
                    false,
                    false);
        }

        panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart);
        Dimension d = jPanel4.getSize();
        if (d.width > 80) {
            d.width = (int) d.width - 10;
        }

        panelchart1.setSize(d);
        panelchart1.setVisible(true);
        jPanel4.removeAll();
        jPanel4.repaint();
        jPanel4.add(panelchart1, BorderLayout.CENTER);
        jPanel4.setVisible(true);
        jPanel4.repaint();
    }

    public void plot_graph2() {

        String Title = "";
        XYSeries series = new XYSeries(Title);
        XYSeries series_preview = new XYSeries("preview");
        String VariableName[] = Tough2Viewer.dataobj.getVariableName();
        String VariableNameUM[] = Tough2Viewer.dataobj.getVariablesUM();
        int i = jList2.getSelectedIndex();
        if (i<0)
        {
            return;
        }
        VariableY = (Integer) SelectedItemElements.get(i);
        String VariableYName = VariableName[VariableY] + " (" + VariableNameUM[VariableY] + ")";
        int VariableX = jComboBox2.getSelectedIndex();
        double x;
        double y_of_x;
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        int time = 0;
        String VariableXName = (String) jComboBox2.getSelectedItem();
        for (int i_b = 0; i_b < nxyz; i_b++) {
            y_of_x = (double) Tough2Viewer.dataobj.get_dataArray(i_b, time, VariableY);
            if (VariableX == 0) {
                x = (double) Tough2Viewer.dataobj.get_Xo(i_b);
            } else if (VariableX == 1) {
                x = (double) Tough2Viewer.dataobj.get_Yo(i_b);
            } else {
                x = (double) Tough2Viewer.dataobj.get_Zo(i_b);
            }
            series.add(x, y_of_x);
            series_preview.add(x, estimated_V_array[i_b]);
        }

        XYSeriesCollection dataset = new XYSeriesCollection(series);
        dataset.addSeries(series_preview);
        {
            chart = ChartFactory.createXYLineChart(
                    Title,
                    VariableXName,
                    VariableYName,
                    dataset,
                    org.jfree.chart.plot.PlotOrientation.HORIZONTAL,
                    false,
                    false,
                    false);
        }

        panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart);
        Dimension d = jPanel4.getSize();
        if (d.width > 80) {
            d.width = (int) d.width - 10;
        }

        panelchart1.setSize(d);
        panelchart1.setVisible(true);
        jPanel4.removeAll();
        jPanel4.repaint();
        jPanel4.add(panelchart1, BorderLayout.CENTER);
        jPanel4.setVisible(true);
        jPanel4.repaint();
    }

    public void update_variable_combobox() {
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(Tough2Viewer.dataobj.getVariableName()));
        jVar1.setModel(new javax.swing.DefaultComboBoxModel(Tough2Viewer.dataobj.getVariableName()));
        jVar2.setModel(new javax.swing.DefaultComboBoxModel(Tough2Viewer.dataobj.getVariableName()));
    }

    void format_plot() {
        XYPlot myPlot = chart.getXYPlot();
        //add here for ymin,ymax...
        NumberAxis YAxis = (NumberAxis) myPlot.getRangeAxis();
        double[] variableMinMax = new double[4];
        Tough2Viewer.dataobj.minmaxDataArray(VariableY, variableMinMax);
        //YAxis.setRange(variableMinMax[0], variableMinMax[1]);
        Tough2Viewer.dataobj.ScientificNotationAxis(myPlot);

        XYPlot plot = (XYPlot) chart.getPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesLinesVisible(0, false);
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesStroke(0, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
        double Width = Tough2Viewer.dataobj.ShapeDimension;
        double Height = Tough2Viewer.dataobj.ShapeDimension;

        if (Tough2Viewer.dataobj.seriesShape == 0) {
            renderer.setSeriesShape(0, new Ellipse2D.Double(-Width, -Height, 2 * Width, 2 * Height));
        } else {
            renderer.setSeriesShape(0, new Rectangle2D.Double(-Width, -Height, 2 * Width, 2 * Height));
        }

        renderer.setSeriesPaint(0, Tough2Viewer.dataobj.SeriesColor);
        if (Tough2Viewer.dataobj.fillSeriesShape) {
            renderer.setUseFillPaint(true);
        } else {
            renderer.setUseFillPaint(false);
        }
        plot.setDomainGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        plot.setRangeGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        BasicStroke theGridLineStroke = (BasicStroke) plot.getDomainGridlineStroke();
        float linewidth = theGridLineStroke.getLineWidth();
        linewidth = linewidth * Tough2Viewer.dataobj.GridAxisThickness;
        float[] theDashArray = theGridLineStroke.getDashArray();
        for (int i = 0; i < theDashArray.length; i++) {
            theDashArray[i] = theDashArray[i] * Tough2Viewer.dataobj.StretchDashlines;
        }
        int cap = theGridLineStroke.getEndCap();
        int join = theGridLineStroke.getLineJoin();
        float miterlimit = theGridLineStroke.getMiterLimit();
        float dashphase = theGridLineStroke.getDashPhase();
        BasicStroke myGridLineStroke = new BasicStroke(linewidth, cap, join, miterlimit, theDashArray, dashphase);
        float offset = Tough2Viewer.dataobj.GridOffSet;
        plot.setAxisOffset(new RectangleInsets(offset, offset, offset, offset));
        plot.setDomainGridlineStroke(myGridLineStroke);
        plot.setRangeGridlineStroke(myGridLineStroke);
        plot.setBackgroundPaint(Tough2Viewer.dataobj.PlotAreaColor);
        plot.setRenderer(renderer);

    }

    void format_plot2() {
        XYPlot myPlot = chart.getXYPlot();
        //add here for ymin,ymax...
        NumberAxis YAxis = (NumberAxis) myPlot.getRangeAxis();
        double[] variableMinMax = new double[4];
        Tough2Viewer.dataobj.minmaxDataArray(VariableY, variableMinMax);
        //YAxis.setRange(variableMinMax[0], variableMinMax[1]);
        Tough2Viewer.dataobj.ScientificNotationAxis(myPlot);

        XYPlot plot = (XYPlot) chart.getPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesLinesVisible(0, false);
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesLinesVisible(1, false);
        renderer.setSeriesShapesVisible(1, true);
        //renderer.setSeriesStroke(0, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
        double Width = Tough2Viewer.dataobj.ShapeDimension;
        double Height = Tough2Viewer.dataobj.ShapeDimension;

//    if(Tough2Viewer.dataobj.seriesShape==0)
//    {
//        renderer.setSeriesShape(0, new Ellipse2D.Double(-Width,-Height,2*Width,2*Height)); 
//    }
//    else
//    {
//        renderer.setSeriesShape(0,new Rectangle2D.Double(-Width,-Height,2*Width,2*Height));
//    }
        renderer.setSeriesPaint(0, Tough2Viewer.dataobj.SeriesColor);
        if (Tough2Viewer.dataobj.fillSeriesShape) {
            renderer.setUseFillPaint(true);
        } else {
            renderer.setUseFillPaint(false);
        }
        plot.setDomainGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        plot.setRangeGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        BasicStroke theGridLineStroke = (BasicStroke) plot.getDomainGridlineStroke();
        float linewidth = theGridLineStroke.getLineWidth();
        linewidth = linewidth * Tough2Viewer.dataobj.GridAxisThickness;
        float[] theDashArray = theGridLineStroke.getDashArray();
        for (int i = 0; i < theDashArray.length; i++) {
            theDashArray[i] = theDashArray[i] * Tough2Viewer.dataobj.StretchDashlines;
        }
        int cap = theGridLineStroke.getEndCap();
        int join = theGridLineStroke.getLineJoin();
        float miterlimit = theGridLineStroke.getMiterLimit();
        float dashphase = theGridLineStroke.getDashPhase();
        BasicStroke myGridLineStroke = new BasicStroke(linewidth, cap, join, miterlimit, theDashArray, dashphase);
        float offset = Tough2Viewer.dataobj.GridOffSet;
        plot.setAxisOffset(new RectangleInsets(offset, offset, offset, offset));
        plot.setDomainGridlineStroke(myGridLineStroke);
        plot.setRangeGridlineStroke(myGridLineStroke);
        plot.setBackgroundPaint(Tough2Viewer.dataobj.PlotAreaColor);
        plot.setRenderer(renderer);

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        buttonGroup3 = new javax.swing.ButtonGroup();
        buttonGroup4 = new javax.swing.ButtonGroup();
        buttonGroup5 = new javax.swing.ButtonGroup();
        btnGrpMltplImprts = new javax.swing.ButtonGroup();
        jTabbedPane2 = new javax.swing.JTabbedPane();
        jPanel6 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jList2 = new javax.swing.JList<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jButton4 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jTextField1 = new javax.swing.JTextField();
        jTextField11 = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        jList1 = new javax.swing.JList<>();
        jButton24 = new javax.swing.JButton();
        jTextField16 = new javax.swing.JTextField();
        jButton25 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jButton13 = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jComboBox4 = new javax.swing.JComboBox<>();
        jComboBox5 = new javax.swing.JComboBox<>();
        jComboBox6 = new javax.swing.JComboBox<>();
        jComboBox7 = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jTextField7 = new javax.swing.JTextField();
        jCheckBox1 = new javax.swing.JCheckBox();
        jCheckBox2 = new javax.swing.JCheckBox();
        jCheckBox3 = new javax.swing.JCheckBox();
        jButton14 = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jRadioButton4 = new javax.swing.JRadioButton();
        jRadioButton5 = new javax.swing.JRadioButton();
        jRadioButton6 = new javax.swing.JRadioButton();
        jComboBox8 = new javax.swing.JComboBox<>();
        jButton15 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        jRadioButton3 = new javax.swing.JRadioButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        jComboBox3 = new javax.swing.JComboBox<>();
        jButton9 = new javax.swing.JButton();
        jButton10 = new javax.swing.JButton();
        jPanel12 = new javax.swing.JPanel();
        jButton16 = new javax.swing.JButton();
        jTextField12 = new javax.swing.JTextField();
        jTextField13 = new javax.swing.JTextField();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jTextField14 = new javax.swing.JTextField();
        jLabel33 = new javax.swing.JLabel();
        jTextField15 = new javax.swing.JTextField();
        jPanel14 = new javax.swing.JPanel();
        jButton26 = new javax.swing.JButton();
        jTextField17 = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        jTextArea3 = new javax.swing.JTextArea();
        jRadioButton7 = new javax.swing.JRadioButton();
        jRadioButton9 = new javax.swing.JRadioButton();
        jPanel15 = new javax.swing.JPanel();
        jScrollPane8 = new javax.swing.JScrollPane();
        jList3 = new javax.swing.JList<>();
        jScrollPane9 = new javax.swing.JScrollPane();
        jList4 = new javax.swing.JList<>();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        jTabbedPane3 = new javax.swing.JTabbedPane();
        jPanel16 = new javax.swing.JPanel();
        jLabel38 = new javax.swing.JLabel();
        jScrollPane10 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel37 = new javax.swing.JLabel();
        jTextField18 = new javax.swing.JTextField();
        jButton27 = new javax.swing.JButton();
        jPanel17 = new javax.swing.JPanel();
        jLabel39 = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        jLabel40 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        jScrollPane12 = new javax.swing.JScrollPane();
        jList6 = new javax.swing.JList<>();
        jScrollPane13 = new javax.swing.JScrollPane();
        jList7 = new javax.swing.JList<>();
        jButton29 = new javax.swing.JButton();
        jTextField19 = new javax.swing.JTextField();
        jButton30 = new javax.swing.JButton();
        jTextField20 = new javax.swing.JTextField();
        jLabel42 = new javax.swing.JLabel();
        jLabel43 = new javax.swing.JLabel();
        jTextField21 = new javax.swing.JTextField();
        jLabel44 = new javax.swing.JLabel();
        jSlider1 = new javax.swing.JSlider();
        jPanel5 = new javax.swing.JPanel();
        jButton11 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jLabel9 = new javax.swing.JLabel();
        jButton12 = new javax.swing.JButton();
        jTextField8 = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jTextField9 = new javax.swing.JTextField();
        jTextField10 = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jCheckBox4 = new javax.swing.JCheckBox();
        jVar1 = new javax.swing.JComboBox<>();
        jCheckBox5 = new javax.swing.JCheckBox();
        jVar2 = new javax.swing.JComboBox<>();
        jTextFieldVar2 = new javax.swing.JTextField();
        jTextFieldVar1 = new javax.swing.JTextField();
        jSlider2 = new javax.swing.JSlider();
        jLabel29 = new javax.swing.JLabel();
        jProgressBar1 = new javax.swing.JProgressBar();
        jCheckBox6 = new javax.swing.JCheckBox();
        jScrollPane11 = new javax.swing.JScrollPane();
        jList5 = new javax.swing.JList<>();
        jButton28 = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTextAreaModFlow = new javax.swing.JTextArea();
        jLabel21 = new javax.swing.JLabel();
        jButtonSaveIC_modflow = new javax.swing.JButton();
        jComboBox_modflow_variable = new javax.swing.JComboBox<>();
        jLabel23 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jTextField_Threshold = new javax.swing.JTextField();
        jTabbedPane4 = new javax.swing.JTabbedPane();
        jPanel10 = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        jRadioButtonDoubleModflow = new javax.swing.JRadioButton();
        jRadioButton8 = new javax.swing.JRadioButton();
        jComboBoxIPRN = new javax.swing.JComboBox<>();
        jLabelPreviewFormat = new javax.swing.JLabel();
        jButtonUpdatePreview_modflow = new javax.swing.JButton();
        jLabel22 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jButtonCHD = new javax.swing.JButton();
        jPanel19 = new javax.swing.JPanel();
        jScrollPane14 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jButton31 = new javax.swing.JButton();
        jLabel20 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTextArea2 = new javax.swing.JTextArea();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton17 = new javax.swing.JButton();
        jButton18 = new javax.swing.JButton();
        jButton19 = new javax.swing.JButton();
        jButton21 = new javax.swing.JButton();
        jProgressBar2 = new javax.swing.JProgressBar();
        jButton20 = new javax.swing.JButton();
        jButton22 = new javax.swing.JButton();
        jButton23 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("INCON Generator");

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder("Plot"));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 653, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jLabel1.setText("INCON VARIABLES");

        jScrollPane2.setViewportView(jList2);

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "X", "Y", "Z" }));

        jButton4.setText("UpdatePlot");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton8.setText("Change plot Orientation");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        jTabbedPane1.setToolTipText("Basic");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jButton1.setText("Add");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Add new ...");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("Remove");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel27.setText("Variable name");

        jLabel28.setText("MU");

        jList1.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane6.setViewportView(jList1);

        jButton24.setText("Add selected");
        jButton24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton24ActionPerformed(evt);
            }
        });

        jTextField16.setText("13");

        jButton25.setText("Add multiple");
        jButton25.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton25ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel27)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel28))
                            .addComponent(jScrollPane6)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton24, javax.swing.GroupLayout.DEFAULT_SIZE, 186, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jTextField1)
                                .addGap(93, 93, 93))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jTextField16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 109, Short.MAX_VALUE)
                            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton25, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                        .addGap(16, 16, 16)))
                .addGap(38, 38, 38))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1))
                .addGap(3, 3, 3)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel27)
                    .addComponent(jLabel28))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(11, 11, 11)
                .addComponent(jButton3)
                .addGap(9, 9, 9)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton25))
                .addGap(119, 119, 119)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jButton24)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.DEFAULT_SIZE, 392, Short.MAX_VALUE))
                .addContainerGap())
        );

        jTabbedPane1.addTab("Variable Selector", jPanel1);

        jButton13.setText("CSV file");
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });

        jLabel15.setText("x");

        jLabel16.setText("y");

        jLabel17.setText("z");

        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox6.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox7.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel18.setText("Variable");

        jPanel7.setBorder(javax.swing.BorderFactory.createTitledBorder("IDW options"));

        jLabel19.setText("N. of Points");

        jTextField7.setHorizontalAlignment(javax.swing.JTextField.TRAILING);
        jTextField7.setText("10");

        jCheckBox1.setSelected(true);
        jCheckBox1.setText("Use x");

        jCheckBox2.setSelected(true);
        jCheckBox2.setText("Use y");

        jCheckBox3.setSelected(true);
        jCheckBox3.setText("Use z");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel19)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jCheckBox1)
                    .addComponent(jCheckBox2)
                    .addComponent(jCheckBox3))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jCheckBox1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jButton14.setText("Preview");
        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });

        jPanel8.setBorder(javax.swing.BorderFactory.createTitledBorder("Apply mode"));

        buttonGroup3.add(jRadioButton4);
        jRadioButton4.setSelected(true);
        jRadioButton4.setText("Apply to all blocks");

        buttonGroup3.add(jRadioButton5);
        jRadioButton5.setText("Apply to selected blocks");

        buttonGroup3.add(jRadioButton6);
        jRadioButton6.setText("Apply to rocktypes:");

        jComboBox8.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(jRadioButton6)
                        .addGap(18, 18, 18)
                        .addComponent(jComboBox8, 0, 158, Short.MAX_VALUE))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jRadioButton4)
                            .addComponent(jRadioButton5))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jRadioButton4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jRadioButton5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jRadioButton6)
                    .addComponent(jComboBox8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jButton15.setText("Apply");
        jButton15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton15ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton13)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(jLabel15, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 49, Short.MAX_VALUE)
                                        .addComponent(jLabel16, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel17, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(jLabel18))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jComboBox6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jComboBox7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jButton14, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton15, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGap(0, 198, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton13)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel16))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel17))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18))
                .addGap(18, 18, 18)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton15)
                .addContainerGap(119, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("From XYZ Data", jPanel3);

        jLabel2.setText("Linear INCON generation");

        jLabel3.setText("New Var=a*X+b*Y+c*Z+Constant");

        jLabel4.setText("a=");

        jTextField2.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField2.setText("0.0");
        jTextField2.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                jTextField2FocusLost(evt);
            }
        });
        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });

        jLabel5.setText("Cost=");

        jTextField3.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField3.setText("1.013E5");
        jTextField3.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                jTextField3FocusLost(evt);
            }
        });

        jLabel6.setText("b=");

        jTextField4.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField4.setText("0.0");
        jTextField4.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                jTextField4FocusLost(evt);
            }
        });
        jTextField4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField4ActionPerformed(evt);
            }
        });

        jTextField5.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField5.setText("-1.013E4");
        jTextField5.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                jTextField5FocusLost(evt);
            }
        });
        jTextField5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField5ActionPerformed(evt);
            }
        });

        jLabel7.setText("c=");

        buttonGroup1.add(jRadioButton1);
        jRadioButton1.setSelected(true);
        jRadioButton1.setText("Apply to all blocks");

        buttonGroup1.add(jRadioButton2);
        jRadioButton2.setText("Apply to selected blocks");
        jRadioButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRadioButton2ActionPerformed(evt);
            }
        });

        buttonGroup1.add(jRadioButton3);
        jRadioButton3.setText("Apply to selected rocktypes");

        jButton5.setText("Preview");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton6.setText("Apply");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jButton7.setText("Zero to top");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jLabel8.setText("Zero");

        jTextField6.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField6.setText("1.013E5");
        jTextField6.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                jTextField6FocusLost(evt);
            }
        });
        jTextField6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField6ActionPerformed(evt);
            }
        });

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jButton9.setText("P");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jButton10.setText("T");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        jPanel12.setBorder(javax.swing.BorderFactory.createTitledBorder("C and Constant calculator"));

        jButton16.setText("compute");
        jButton16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton16ActionPerformed(evt);
            }
        });

        jTextField12.setText("0.0");

        jTextField13.setText("15.0");
        jTextField13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField13ActionPerformed(evt);
            }
        });

        jLabel30.setText("z1");

        jLabel31.setText("Value1");

        jLabel32.setText("z2");

        jTextField14.setText("0.0");
        jTextField14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField14ActionPerformed(evt);
            }
        });

        jLabel33.setText("value2");

        jTextField15.setText("61.0");

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jButton16))
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel32))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jTextField12)
                    .addComponent(jTextField14))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, 62, Short.MAX_VALUE)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                        .addComponent(jLabel31)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                        .addComponent(jLabel33)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jTextField15, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel30)
                    .addComponent(jLabel31))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel32)
                    .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel33)
                    .addComponent(jTextField15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 38, Short.MAX_VALUE)
                .addComponent(jButton16)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addGap(12, 12, 12)
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel5)
                                            .addComponent(jLabel4)
                                            .addComponent(jLabel6)))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addContainerGap()
                                        .addComponent(jLabel7)))
                                .addGap(65, 65, 65)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jTextField4, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 102, Short.MAX_VALUE)
                                    .addComponent(jTextField5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 102, Short.MAX_VALUE)
                                    .addComponent(jTextField3))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jButton9, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jButton10, javax.swing.GroupLayout.Alignment.TRAILING)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel8)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(28, 28, 28)
                                        .addComponent(jButton7))
                                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jPanel12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(51, 51, 51))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jRadioButton3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jComboBox3, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jButton5)
                                    .addComponent(jRadioButton1)
                                    .addComponent(jRadioButton2)
                                    .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(jButton9)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(jButton10))
                .addGap(4, 4, 4)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(22, 22, 22)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton7)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addGap(7, 7, 7)
                .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jRadioButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jRadioButton2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jRadioButton3)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jButton5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton6)
                .addContainerGap(93, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Basic", jPanel2);

        jButton26.setText("CSV File...");
        jButton26.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton26ActionPerformed(evt);
            }
        });

        jTextField17.setText("0.1");

        jLabel34.setText("Tolerance dist:");

        jTextArea3.setColumns(20);
        jTextArea3.setRows(5);
        jTextArea3.setText("Multiple imports of X Y Z COL1 ... COLN.\nGeostatistical Simulated file are compatible\nTip: Generate a Simulated grid file with the same node location.\nTolerance dist: used to optimize node association.\nThe vale to a ELEME node is assigned when dist(ELEME->Simulated Node)<tolerance dist\nNo interpolation.\nIf no node fond with dist<tolerance dist, then assigned value=-1e20.\nA number of N Columns is added to the Variable List.\n");
        jScrollPane7.setViewportView(jTextArea3);

        btnGrpMltplImprts.add(jRadioButton7);
        jRadioButton7.setSelected(true);
        jRadioButton7.setText("2D dist");

        btnGrpMltplImprts.add(jRadioButton9);
        jRadioButton9.setText("3D dist");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel34, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton26))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jRadioButton7)
                    .addComponent(jRadioButton9))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jButton26)
                .addGap(18, 18, 18)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel34))
                .addGap(18, 18, 18)
                .addComponent(jRadioButton7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jRadioButton9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 195, Short.MAX_VALUE)
                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(97, 97, 97))
        );

        jTabbedPane1.addTab("Multiple Imports (SIM)", jPanel14);

        jList3.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane8.setViewportView(jList3);

        jList4.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane9.setViewportView(jList4);

        jLabel35.setText("Source (x):");

        jLabel36.setText("Destination (y):");

        jLabel38.setText("c:");

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "a(i)", "b(i)"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane10.setViewportView(jTable2);

        jLabel37.setText("y=c+a1*x^b1+a2*x^b2+a3*x^b3..an*x^bn");

        jTextField18.setText("0.0");
        jTextField18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField18ActionPerformed(evt);
            }
        });

        jButton27.setText("Apply");
        jButton27.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton27ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addComponent(jLabel38)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jScrollPane10, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addComponent(jTextField18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton27, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jLabel37))
                .addContainerGap())
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel37)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel38)
                    .addComponent(jTextField18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane10, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton27)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane3.addTab("Polyn.", jPanel16);

        jLabel39.setText("k=C*Por/(1-Por)^2");

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel39)
                .addContainerGap(163, Short.MAX_VALUE))
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addComponent(jLabel39)
                .addContainerGap(324, Short.MAX_VALUE))
        );

        jTabbedPane3.addTab("Por/Perm", jPanel17);

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel15Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jTabbedPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel35))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel36))))
                .addGap(28, 28, 28))
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel35)
                    .addComponent(jLabel36))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addComponent(jTabbedPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Polynomial", jPanel15);

        jLabel40.setText("Source(x):");

        jLabel41.setText("Destination(y):");

        jList6.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane12.setViewportView(jList6);

        jList7.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane13.setViewportView(jList7);

        jButton29.setText("Apply");
        jButton29.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton29ActionPerformed(evt);
            }
        });

        jTextField19.setText("y(x)=x/(1-x)^2");
        jTextField19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField19ActionPerformed(evt);
            }
        });

        jButton30.setText("Test");
        jButton30.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton30ActionPerformed(evt);
            }
        });

        jTextField20.setText("0.2");
        jTextField20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField20ActionPerformed(evt);
            }
        });

        jLabel42.setText("x=");

        jLabel43.setText("y=");

        jLabel44.setText("[https://mathparser.org/]");

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel18Layout.createSequentialGroup()
                            .addGap(12, 12, 12)
                            .addComponent(jLabel42)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jTextField20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(jLabel43)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jTextField21))
                        .addGroup(jPanel18Layout.createSequentialGroup()
                            .addContainerGap()
                            .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel18Layout.createSequentialGroup()
                                    .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jScrollPane12, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel40))
                                    .addGap(18, 18, 18)
                                    .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jScrollPane13, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel41)))
                                .addComponent(jTextField19, javax.swing.GroupLayout.PREFERRED_SIZE, 285, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jButton29)
                                .addComponent(jButton30))))
                    .addGroup(jPanel18Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel44)))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel40)
                    .addComponent(jLabel41))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel44)
                .addGap(9, 9, 9)
                .addComponent(jTextField19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel42)
                    .addComponent(jLabel43)
                    .addComponent(jTextField21, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jButton30)
                .addGap(45, 45, 45)
                .addComponent(jButton29)
                .addContainerGap(221, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("ExpressionBuilder", jPanel18);

        jSlider1.setMajorTickSpacing(1);
        jSlider1.setMaximum(4);
        jSlider1.setMinorTickSpacing(1);
        jSlider1.setPaintLabels(true);
        jSlider1.setPaintTicks(true);
        jSlider1.setSnapToTicks(true);
        jSlider1.setToolTipText("");
        jSlider1.setValue(0);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jComboBox2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jSlider1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(31, 31, 31))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(7, 7, 7)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 285, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jSlider1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton8)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jTabbedPane1)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jTabbedPane2.addTab("Prepare INCON", jPanel6);

        jPanel5.setBorder(javax.swing.BorderFactory.createTitledBorder("Write INCON to a file..."));
        jPanel5.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jPanel5FocusGained(evt);
            }
        });

        jButton11.setText("Choose File to save as...");
        jButton11.setToolTipText("Choose a file in the correct path. The INCON file extension will be added to the file name.");
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });

        jTextArea1.setColumns(80);
        jTextArea1.setFont(new java.awt.Font("Courier", 0, 12)); // NOI18N
        jTextArea1.setRows(5);
        jTextArea1.setText("INCON----1----*----2----*----3----*----4----*----5----*----6----*----7----*----8\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n");
        jScrollPane1.setViewportView(jTextArea1);

        jLabel9.setText("Preview:");

        jButton12.setText("Update Preview");
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });

        jTextField8.setFont(new java.awt.Font("Courier New", 1, 14)); // NOI18N
        jTextField8.setText("\\n");

        jLabel10.setText("Format Strings:");

        jLabel11.setText("BLOCKNAME (5 CHARS)+");

        jLabel12.setText("INCON VARIABLES");

        jTextField9.setFont(new java.awt.Font("Courier New", 0, 14)); // NOI18N
        jTextField9.setText(" %19e");

        jTextField10.setFont(new java.awt.Font("Courier New", 0, 14)); // NOI18N
        jTextField10.setText("\\n");

        jLabel13.setText("END OF LINE");

        jLabel14.setText("Select a file name for saving:");

        jCheckBox4.setText("Var1");
        jCheckBox4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox4ActionPerformed(evt);
            }
        });

        jVar1.setEnabled(false);
        jVar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jVar1ActionPerformed(evt);
            }
        });

        jCheckBox5.setText("Var2");
        jCheckBox5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox5ActionPerformed(evt);
            }
        });

        jVar2.setEnabled(false);

        jTextFieldVar2.setFont(new java.awt.Font("Courier New", 0, 14)); // NOI18N
        jTextFieldVar2.setText("%2d");
        jTextFieldVar2.setToolTipText("<html> \nUSE:<br>\n\" %19e\" 20 chars variable lenght (for DOUBLE), space separated<br>\n\"%2d\" 2 chars variable lenght (for INTEGER)<br>\n </html>");

        jTextFieldVar1.setFont(new java.awt.Font("Courier New", 0, 14)); // NOI18N
        jTextFieldVar1.setText(" %19e");
        jTextFieldVar1.setToolTipText("<html> \nUSE:<br>\n\" %19e\" 20 chars variable lenght (for DOUBLE), space separated<br>\n\"%2d\" 2 chars variable lenght (for INTEGER)<br>\n </html>");

        jSlider2.setMajorTickSpacing(1);
        jSlider2.setMaximum(4);
        jSlider2.setPaintLabels(true);
        jSlider2.setPaintTicks(true);
        jSlider2.setValue(0);

        jLabel29.setText("Time step Selector");

        jCheckBox6.setText("Recursive Incon Generator:");
        jCheckBox6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox6ActionPerformed(evt);
            }
        });

        jList5.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane11.setViewportView(jList5);

        jButton28.setText("GENERATE recursive INCON");
        jButton28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton28ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton11))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 898, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel5Layout.createSequentialGroup()
                                        .addComponent(jLabel9)
                                        .addGap(29, 29, 29)
                                        .addComponent(jButton12)
                                        .addGap(18, 18, 18)
                                        .addComponent(jProgressBar1, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(52, 52, 52))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                                .addComponent(jCheckBox6)
                                .addGap(18, 18, 18)))
                        .addComponent(jScrollPane11, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel5Layout.createSequentialGroup()
                                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jTextFieldVar1, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGroup(jPanel5Layout.createSequentialGroup()
                                                    .addComponent(jCheckBox4)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(jVar1, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(jPanel5Layout.createSequentialGroup()
                                                .addGap(18, 18, 18)
                                                .addComponent(jCheckBox5)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(jVar2, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                                                .addGap(74, 74, 74)
                                                .addComponent(jTextFieldVar2, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGap(18, 18, 18)
                                        .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel29)
                                .addGap(45, 45, 45)
                                .addComponent(jSlider2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel10))
                        .addGap(40, 40, 40)
                        .addComponent(jButton28)))
                .addContainerGap(70, Short.MAX_VALUE))
        );

        jPanel5Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jVar1, jVar2});

        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSlider2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel29))
                .addGap(15, 15, 15)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel10)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jTextFieldVar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jTextFieldVar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel11)
                            .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jCheckBox4)
                            .addComponent(jVar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jCheckBox5)
                            .addComponent(jVar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jCheckBox6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12)
                            .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel13)
                            .addComponent(jButton28))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton12)
                            .addComponent(jLabel9)
                            .addComponent(jProgressBar1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 355, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane11, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton11)
                    .addComponent(jLabel14))
                .addGap(89, 89, 89))
        );

        jTabbedPane2.addTab("Write OUT (TOUGH format)", jPanel5);

        jTextAreaModFlow.setColumns(20);
        jTextAreaModFlow.setRows(5);
        jScrollPane3.setViewportView(jTextAreaModFlow);

        jLabel21.setText("Select a file name for saving:");

        jButtonSaveIC_modflow.setText("Choose File to save as...");
        jButtonSaveIC_modflow.setToolTipText("Choose a file in the correct path. The INCON file extension will be added to the file name.");
        jButtonSaveIC_modflow.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonSaveIC_modflowActionPerformed(evt);
            }
        });

        jComboBox_modflow_variable.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox_modflow_variable.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox_modflow_variableActionPerformed(evt);
            }
        });

        jLabel23.setText("Variable:");

        jLabel25.setText("Threshold for exporting:");
        jLabel25.setToolTipText("Note: The CHD (constant head) blocks are identified by modflow (DISU package)\\n by placing in a CHD file the <node number> and the value of the constant head.\\n This function allow to write out only blocks with a setted chd values.\\n By default unsetted blocks have CHD=-1.E-10. ");

        jTextField_Threshold.setText("-1000");

        jPanel10.setBorder(javax.swing.BorderFactory.createTitledBorder("Table format"));

        jLabel24.setText("Variable type:");

        buttonGroup4.add(jRadioButtonDoubleModflow);
        jRadioButtonDoubleModflow.setSelected(true);
        jRadioButtonDoubleModflow.setText("Double");

        buttonGroup4.add(jRadioButton8);
        jRadioButton8.setText("Integer");
        jRadioButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRadioButton8ActionPerformed(evt);
            }
        });

        jComboBoxIPRN.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21" }));
        jComboBoxIPRN.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxIPRNActionPerformed(evt);
            }
        });

        jLabelPreviewFormat.setText("jLabelPreviewFormat");

        jButtonUpdatePreview_modflow.setText("Update preview");
        jButtonUpdatePreview_modflow.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonUpdatePreview_modflowActionPerformed(evt);
            }
        });

        jLabel22.setText("IPRN");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel24)
                    .addComponent(jLabel22))
                .addGap(54, 54, 54)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jComboBoxIPRN, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButtonUpdatePreview_modflow))
                    .addComponent(jRadioButtonDoubleModflow))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jRadioButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabelPreviewFormat, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jRadioButtonDoubleModflow)
                    .addComponent(jRadioButton8)
                    .addComponent(jLabel24))
                .addGap(18, 18, 18)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBoxIPRN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabelPreviewFormat)
                    .addComponent(jLabel22))
                .addGap(29, 29, 29)
                .addComponent(jButtonUpdatePreview_modflow)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jTabbedPane4.addTab("General", jPanel10);

        jPanel11.setBorder(javax.swing.BorderFactory.createTitledBorder("Format: <node> <var> Example:  CHD"));

        jButtonCHD.setText("Update preview");
        jButtonCHD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonCHDActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(jButtonCHD, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(jButtonCHD)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane4.addTab("Format<node> <var>", jPanel11);

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane14.setViewportView(jTable3);

        jButton31.setText("Update preview");
        jButton31.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton31ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addGap(315, 315, 315)
                        .addComponent(jButton31))
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane14, javax.swing.GroupLayout.PREFERRED_SIZE, 782, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(88, Short.MAX_VALUE))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel19Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane14, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton31)
                .addGap(249, 249, 249))
        );

        jTabbedPane4.addTab("NPF", jPanel19);

        jLabel20.setText("Preview:");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel9Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel23)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jComboBox_modflow_variable, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel25)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField_Threshold, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel9Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jTabbedPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 876, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel9Layout.createSequentialGroup()
                                .addGap(45, 45, 45)
                                .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(41, 41, 41)
                                .addComponent(jButtonSaveIC_modflow))
                            .addGroup(jPanel9Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel20)))
                        .addGap(0, 332, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox_modflow_variable, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel23)
                    .addComponent(jLabel25)
                    .addComponent(jTextField_Threshold, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 335, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButtonSaveIC_modflow)
                    .addComponent(jLabel21))
                .addContainerGap(155, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("Write OUT (MODFLOW format)", jPanel9);

        jTextArea2.setColumns(20);
        jTextArea2.setRows(5);
        jScrollPane4.setViewportView(jTextArea2);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Variable", "Format", "TerminateLine"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane5.setViewportView(jTable1);

        jButton17.setText("TMGAS");
        jButton17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton17ActionPerformed(evt);
            }
        });

        jButton18.setText("Preview");
        jButton18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton18ActionPerformed(evt);
            }
        });

        jButton19.setText("Save");
        jButton19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton19ActionPerformed(evt);
            }
        });

        jButton21.setText("Load");
        jButton21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton21ActionPerformed(evt);
            }
        });

        jButton20.setText("TMGAS_ENI_1C.inp");
        jButton20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton20ActionPerformed(evt);
            }
        });

        jButton22.setText("Free format");
        jButton22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton22ActionPerformed(evt);
            }
        });

        jButton23.setText("T2Well_ECO2M");
        jButton23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton23ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jButton21)
                        .addGap(9, 9, 9)
                        .addComponent(jButton19)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 721, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton22)
                .addGap(37, 37, 37)
                .addComponent(jButton17)
                .addGap(18, 18, 18)
                .addComponent(jButton20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton23)
                .addGap(198, 198, 198)
                .addComponent(jButton18)
                .addGap(18, 18, 18)
                .addComponent(jProgressBar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton17)
                        .addComponent(jButton18)
                        .addComponent(jButton20)
                        .addComponent(jButton22)
                        .addComponent(jButton23))
                    .addComponent(jProgressBar2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 129, Short.MAX_VALUE)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton19)
                            .addComponent(jButton21)))
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 548, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(140, 140, 140))
        );

        jTabbedPane2.addTab("Write OUT (CUSTOM)", jPanel13);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane2)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jTabbedPane2)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
    DefaultListModel listModel = new DefaultListModel();
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        addvariable();
        if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D != null) {
            String[] var_name = Tough2Viewer.dataobj.getVariableName();
            Tough2Viewer.tough2viewerGUI.VoronoiModel3D.chooseVariable.setModel(new javax.swing.DefaultComboBoxModel(var_name));
            // Tough2Viewer.tough2viewerGUI.ReBuild3DVoronoi();(not working)
        }
            if (Tough2Viewer.tough2viewerGUI.INCON_Generator_frm != null) {

            Tough2Viewer.tough2viewerGUI.INCON_Generator_frm.update_variable_combobox();
            // Tough2Viewer.tough2viewerGUI.ReBuild3DVoronoi();(not working)
        }
        update_jLists();
    }//GEN-LAST:event_jButton2ActionPerformed
    private int addvariable()
    {
        String name_to_add = jTextField1.getText();
        String um_to_add=jTextField11.getText();
        if (name_to_add.isEmpty()) {
            return 1;
        }
        Tough2Viewer.dataobj.add_empty_variable(name_to_add,um_to_add);
        return 0;
    }
    private int multiple_addvariables(int var_to_add,String[] variable_names)
    {
//        String name_to_add = jTextField1.getText();
//        String um_to_add=jTextField11.getText();
//        if (name_to_add.isEmpty()) {
//            return 1;
//        }
//        //int var_to_add=Integer.parseInt(jTextField16.getText());
        for(int j=0;j<var_to_add;j++)
        {
            //String new_variablename=name_to_add+"_"+Integer.toString(j);
            //Tough2Viewer.dataobj.add_empty_variable(new_variablename,new_variablename);
            //String new_variablename=name_to_add+"_"+Integer.toString(j);
            Tough2Viewer.dataobj.add_empty_variable(variable_names[j],variable_names[j]);
        }
        
        return 0;
    }
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        int index_to_add = jComboBox1.getSelectedIndex();
        String name_to_add = (String) jComboBox1.getSelectedItem();
        for (int i = 0; i < SelectedItemElements.size(); i++) {
            if (index_to_add == (int) SelectedItemElements.get(i)) {
                return;
            }
        }
        SelectedItemElements.add(index_to_add);
        listModel.addElement(name_to_add);
        //jList1.setModel(listModel);
        jList2.setModel(listModel);

    }//GEN-LAST:event_jButton1ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        if (jList2.getSelectedIndex() > -1) {
            plot_graph();        // TODO add your handling code here:
            format_plot();
        }
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        int index_to_remove = jList2.getSelectedIndex();
        if (index_to_remove > -1) {
            SelectedItemElements.remove(index_to_remove);
            listModel.remove(index_to_remove);
        }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
       
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
       
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed
      
    }//GEN-LAST:event_jTextField5ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        float z_max = (float) Tough2Viewer.dataobj.zmax_node;
        float var_top = (float) Double.parseDouble(jTextField6.getText());
        float m = (float) Double.parseDouble(jTextField5.getText());
        float Cost = var_top - m * z_max;
        //var_top=m*z_max+Cost;
        //cost=var_top-m*z_max;
        jTextField3.setText(Double.toString(Cost));
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        float z_max = (float) Tough2Viewer.dataobj.zmax_node;
        float z_min = (float) Tough2Viewer.dataobj.zmin_node;
        float var_top = var(0.0f, 0.0f, z_max);
        float var_bottom = var(0.0f, 0.0f, z_min);
        String Title = "Preview";
        XYSeries series = new XYSeries(Title);
        series.add(z_min, var_bottom);
        series.add(z_max, var_top);
        XYSeriesCollection dataset = new XYSeriesCollection(series);
        XYPlot plot = chart.getXYPlot();
        plot.setDataset(1, dataset);

        plot.getDataset();

        int num_dataset = plot.getDatasetCount();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        XYItemRenderer renderer1 = plot.getRenderer(0);

        renderer.setSeriesLinesVisible(0, true);
        renderer.setSeriesShapesVisible(0, false);
        renderer.setSeriesStroke(0, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
        renderer.setSeriesPaint(0, Tough2Viewer.dataobj.SeriesColor);

        plot.setRenderer(1, renderer);
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        XYPlot plot = chart.getXYPlot();
        PlotOrientation orientation = plot.getOrientation();
        if (orientation == org.jfree.chart.plot.PlotOrientation.HORIZONTAL) {
            orientation = org.jfree.chart.plot.PlotOrientation.VERTICAL;
        } else {
            orientation = org.jfree.chart.plot.PlotOrientation.HORIZONTAL;
        }
        plot.setOrientation(orientation);
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        applyproperties();
        if (jList2.getSelectedIndex() > -1) {
            plot_graph();        // TODO add your handling code here:
            format_plot();
            Tough2Viewer.dataobj.CreateGlobalStatistics();
        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        jTextField5.setText("-1.013E4");
        jTextField6.setText("1.013E5");        // TODO add your handling code here:
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        jTextField5.setText("-0.03");
        jTextField6.setText("15.0");
    }//GEN-LAST:event_jButton10ActionPerformed
    public void UpdatePreview(JProgressBar progressBar)
    {
        int old_prg_value=0;
        String first_line = "INCON----1----*----2----*----3----*----4----*----5----*----6----*----7----*----8\n";
        String afterblock = jTextField8.getText();
        afterblock = afterblock.replace("\\n", "\n");
        String aftervariables = jTextField10.getText();
        aftervariables = aftervariables.replace("\\n", "\n");
        String total = first_line;
        String formatvariables = jTextField9.getText();
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        for (int i_b = 0; i_b < nxyz; i_b++) {
            total += Tough2Viewer.dataobj.get_BlockName(i_b)+"     ";
            if(jCheckBox4.isSelected())
            {
                int time_step = jSlider2.getValue();
                int k=jVar1.getSelectedIndex();
                
                double var = Tough2Viewer.dataobj.get_dataArray(i_b, time_step, k);
                String formatvar1=jTextFieldVar1.getText();
                String var1;
                if(formatvar1.contains("d"))
                {
                    var1=String.format(formatvar1, (int)var);
                }else
                {
                    var1=String.format(formatvar1, var);
                }
                String var_string = var1.replaceAll(",", ".");
                total += var_string;
            }
            if(jCheckBox5.isSelected())
            {
                int time_step = jSlider1.getValue();
                int k=jVar2.getSelectedIndex();
                
                double var = Tough2Viewer.dataobj.get_dataArray(i_b, time_step, k);
                String formatvar2=jTextFieldVar2.getText();
                String var2;
                if(formatvar2.contains("d"))
                {
                    var2=String.format(formatvar2, (int)var);
                }else
                {
                    var2=String.format(formatvar2, var);
                }
                String var_string = var2.replaceAll(",", ".");
                total += var_string;
            }
            total += afterblock;

            for (int i = 0; i < SelectedItemElements.size(); i++) {
                int variable_index = (int) SelectedItemElements.get(i);
                int time_step = jSlider2.getValue();
                double var = Tough2Viewer.dataobj.get_dataArray(i_b, time_step, variable_index);

                String var_string = String.format(formatvariables, var).replaceAll(",", ".");
                total = total + var_string;

            }
            total = total + aftervariables;
            
            int progressbar = (int) (((float) i_b) / ((float) nxyz) * 10.0f);
            if(progressbar>old_prg_value)
            {
                old_prg_value=progressbar;
                try {
                    progressBar.setValue(progressbar*10);
                    Thread.sleep(100);
                    progressBar.setValue(progressbar*10);
                } 
                catch (InterruptedException e) 
                {
                    e.printStackTrace();
                }
            }
            
        }
        total = total + "\n";

        jTextArea1.setText(total);
    
    }
    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
       INCON_Generator_Activity update_preview_activity = new INCON_Generator_Activity(10, jProgressBar1);
       update_preview_activity.execute();
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            String FileNameINCON = fc.getSelectedFile().toString();
            FileNameINCON = FileNameINCON + ".INCON";

            try {
                FileOutputStream fos = new FileOutputStream(FileNameINCON, false);

                PrintStream ps;

                ps = new PrintStream(fos);

                ps.println(jTextArea1.getText());
                ps.close();
                fos.close();
            } catch (IOException e) {
                String error = "Export_INCON-> Unable to write file";
                Tough2Viewer.toLogFile(error);
                JOptionPane.showMessageDialog(null, error);
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
        String delimiter = " ";
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        fc.setDialogTitle("Open the table file csv ; separator");
        int returnVal = fc.showOpenDialog(INCON_Generator.this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            FilePathString = fc.getCurrentDirectory().toString();
            File file = fc.getSelectedFile();
            String fileName = file.getName();
            xyz_csv_file = read_csv_file(file, delimiter);
        }
        int n_rows = xyz_csv_file.size()-1;
        String header = (String) xyz_csv_file.get(0);
        String[] header_cols = JoeStringUtils1.parseString(header, delimiter);
        int n_cols = header_cols.length;
        if (n_rows > 0) {
            // The number of columns is taken from the first data row: the header can have fewer names
            // (e.g. two names written without a separator).
            String[] first_row = JoeStringUtils1.parseString((String) xyz_csv_file.get(1), delimiter);
            if (first_row != null && first_row.length > n_cols) {
                String[] names = new String[first_row.length];
                for (int i = 0; i < names.length; i++) {
                    names[i] = i < header_cols.length ? header_cols[i] : "Column_" + (i + 1);
                }
                header_cols = names;
                n_cols = names.length;
                JOptionPane.showMessageDialog(this, "The header has fewer names than the data columns (" + first_row.length
                        + "). The missing names have been generated as Column_N.", "Multiple import", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        csv_val_array = new double[n_rows][n_cols];
        for (int i = 1; i < n_rows+1; i++) {
            String linea = (String) xyz_csv_file.get(i);
            String[] vars_string = JoeStringUtils1.parseString(linea, delimiter);
            if (vars_string.length != n_cols) {
                //uhm error here

            } else {
                for (int j = 0; j < n_cols; j++) {
                    csv_val_array[i - 1][j] = Double.parseDouble(vars_string[j]);
                }
            }
        }
        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel(header_cols));
        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel(header_cols));
        jComboBox6.setModel(new javax.swing.DefaultComboBoxModel(header_cols));
        jComboBox7.setModel(new javax.swing.DefaultComboBoxModel(header_cols));
        n_rows_csv = n_rows;
    }//GEN-LAST:event_jButton13ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        int var_x_index = jComboBox4.getSelectedIndex();
        int var_y_index = jComboBox5.getSelectedIndex();
        int var_z_index = jComboBox6.getSelectedIndex();
        int var_V_index = jComboBox7.getSelectedIndex();
        double use_x = 1.0;
        double use_y = 1.0;
        double use_z = 1.0;
        int n_neighbourgh = Integer.parseInt(jTextField7.getText());
        if (!jCheckBox1.isSelected()) {
            use_x = 0.0;
        }
        if (!jCheckBox2.isSelected()) {
            use_y = 0.0;
        }
        if (!jCheckBox3.isSelected()) {
            use_z = 0.0;
        }
        estimated_V_array = new double[nxyz];
        for (int i_b = 0; i_b < nxyz; i_b++) {
            double[][] array = new double[n_rows_csv][2];
            double xo = Tough2Viewer.dataobj.get_Xo(i_b);
            double yo = Tough2Viewer.dataobj.get_Yo(i_b);
            double zo = Tough2Viewer.dataobj.get_Zo(i_b);
            for (int j = 0; j < n_rows_csv; j++) {
                double xp = csv_val_array[j][var_x_index];
                double yp = csv_val_array[j][var_y_index];
                double zp = csv_val_array[j][var_z_index];
                double dx2 = use_x * (xo - xp) * (xo - xp);
                double dy2 = use_y * (yo - yp) * (yo - yp);
                double dz2 = use_z * (zo - zp) * (zo - zp);
                double d = Math.sqrt(dx2 + dy2 + dz2);
                array[j][0] = d;
                array[j][1] = j;
            }
            Tough2Viewer.dataobj.sort(array, n_rows_csv);

            double estimatedV = 0.0;
            if (array[0][0] < 1.0E-4) {
                int index_neigh = (int) array[0][1];

                estimatedV = csv_val_array[index_neigh][var_V_index];
            } else {
                double sumw = 0.0;
                for (int j = 0; j < Math.min(n_rows_csv, n_neighbourgh); j++) {

                    double w = 1.0 / array[j][0];
                    estimatedV = csv_val_array[(int) array[j][1]][var_V_index] * w;
                    sumw = sumw + w;
                }
                estimatedV = estimatedV / sumw;

            }
            estimated_V_array[i_b] = estimatedV;
        }
        plot_graph2();
        format_plot2();
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jRadioButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton2ActionPerformed

    private void jButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton15ActionPerformed
        applyproperties2();
        if (jList2.getSelectedIndex() > -1) {
            plot_graph();        // TODO add your handling code here:
            format_plot();
             Tough2Viewer.dataobj.CreateGlobalStatistics();
        }
        
    }//GEN-LAST:event_jButton15ActionPerformed

    private void jButtonSaveIC_modflowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonSaveIC_modflowActionPerformed
        String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            String FileNameINCON = fc.getSelectedFile().toString();
            

            try {
                FileOutputStream fos = new FileOutputStream(FileNameINCON, false);

                PrintStream ps;

                ps = new PrintStream(fos);

                ps.println(jTextAreaModFlow.getText());
                ps.close();
                fos.close();
            } catch (IOException e) {
                String error = "Export_INCON-> Unable to write file";
                Tough2Viewer.toLogFile(error);
                JOptionPane.showMessageDialog(null, error);
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
    }//GEN-LAST:event_jButtonSaveIC_modflowActionPerformed

    private void jButtonUpdatePreview_modflowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonUpdatePreview_modflowActionPerformed
//IPRN DOUBLE  INT
//0 10G11.4 10I11
//1 11G10.3 60I1
//2 9G13.6  40I2
//3 15F7.1  30I3
//4 15F7.2  25I4
//5 15F7.3  20I5
//6 15F7.4  10I11
//7 20F5.0  25I2
//8 20F5.1  15I4
//9 20F5.2  10I6
//10 20F5.3
//11 20F5.4
//12 10G11.4
//13 10F6.0
//14 10F6.1
//15 10F6.2
//16 10F6.3
//17 10F6.4
//18 10F6.5
//19 5G12.5
//20 6G11.4
//21 7G9.2

    update_format_preview();
    }//GEN-LAST:event_jButtonUpdatePreview_modflowActionPerformed
    private void updatelabelformat()
    {
        IPRN_index=jComboBoxIPRN.getSelectedIndex();
        mod_flow_variable_to_export=jComboBox_modflow_variable.getSelectedIndex();
        if(jRadioButtonDoubleModflow.isSelected())
        {
            //
            IPRN_format_string=doubles[IPRN_index];
            num_of_rec_x_line_modflow=rec_x_line_doubles[IPRN_index];
        }
        else
        {
            //
            // 
            if(IPRN_index>=rec_x_line_integers.length)
            {
                
            }
            else
            {
                IPRN_format_string=integers[IPRN_index];
                num_of_rec_x_line_modflow=rec_x_line_integers[IPRN_index];
            }
        }
        String fortran_string=Integer.toString(num_of_rec_x_line_modflow)+IPRN_format_string;
        jLabelPreviewFormat.setText(fortran_string);
    }
    private void jComboBoxIPRNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxIPRNActionPerformed
        updatelabelformat();
    }//GEN-LAST:event_jComboBoxIPRNActionPerformed

    private void jComboBox_modflow_variableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox_modflow_variableActionPerformed
        
    }//GEN-LAST:event_jComboBox_modflow_variableActionPerformed

    private void jRadioButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton8ActionPerformed
         updatelabelformat();
    }//GEN-LAST:event_jRadioButton8ActionPerformed

    private void jButtonCHDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonCHDActionPerformed
        double threshold_value=Double.parseDouble(jTextField_Threshold.getText());
        mod_flow_variable_to_export=jComboBox_modflow_variable.getSelectedIndex();
        int nxyz=Tough2Viewer.dataobj.get_nxyz();
        int time_step = 0;
        int elecount=0;
        
        for (int i=0;i<nxyz;i++)
        {
            
            double var = Tough2Viewer.dataobj.get_dataArray(i, time_step, mod_flow_variable_to_export);
        
            if(var>threshold_value)elecount++;
        }
        

        String str_out="# Basic package file for MODFLOW, generated by TOUGH2-DISU (modflow)Viewer.\n";
        str_out+="begin options\n";
        str_out+=" PRINT_INPUT\n";
        str_out+=" PRINT_FLOWS\n";
        str_out+=" SAVE_FLOWS\n";
        str_out+="end options\n";
        str_out+="begin dimensions\n";
        str_out+="MAXBOUND "+Integer.toString(elecount)+"\n";
        str_out+="end dimensions\n\n";
        str_out+="begin period 1\n";
      
        
        for ( int i=0;i<nxyz;i++)
        {
            double var = Tough2Viewer.dataobj.get_dataArray(i, time_step, mod_flow_variable_to_export);
        
            if(var>threshold_value)
            {
                String tmp=Integer.toString(i+1)+ " "+ Double.toString(var)+"\n";
                str_out+=tmp;
            }
        }
        str_out+="end period\n";
        jTextAreaModFlow.setText(str_out);
    }//GEN-LAST:event_jButtonCHDActionPerformed

    private void jCheckBox4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox4ActionPerformed
        jVar1.setEnabled(jCheckBox4.isSelected());
    }//GEN-LAST:event_jCheckBox4ActionPerformed

    private void jCheckBox5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox5ActionPerformed
        jVar2.setEnabled(jCheckBox5.isSelected());
    }//GEN-LAST:event_jCheckBox5ActionPerformed

    private void jPanel5FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jPanel5FocusGained
        
        
       
    }//GEN-LAST:event_jPanel5FocusGained

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        
    }//GEN-LAST:event_jTextField6ActionPerformed

    private void jTextField5FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jTextField5FocusLost
       check_text_fields(jTextField5);
    }//GEN-LAST:event_jTextField5FocusLost
    private void check_text_fields(javax.swing.JTextField field)
    {
        double num1;
        
        if(field.getText().isEmpty())
        {
            field.setText("0.0");
           
        }
        try
        {
            num1 = Double.parseDouble(field.getText());
            field.setBackground(Color.WHITE);
        } 
        catch (NumberFormatException e) 
        {
            field.setBackground(Color.red);
            JOptionPane.showConfirmDialog(null, "Please enter numbers only", "Number input error!", JOptionPane.CANCEL_OPTION);
           
        }
        
    }
    private void jTextField3FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jTextField3FocusLost
         check_text_fields(jTextField3);
    }//GEN-LAST:event_jTextField3FocusLost

    private void jTextField4FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jTextField4FocusLost
       check_text_fields(jTextField4);
    }//GEN-LAST:event_jTextField4FocusLost

    private void jTextField2FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jTextField2FocusLost
       check_text_fields(jTextField2);
    }//GEN-LAST:event_jTextField2FocusLost

    private void jTextField6FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jTextField6FocusLost
         check_text_fields(jTextField6);
    }//GEN-LAST:event_jTextField6FocusLost

    private void jTextField14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField14ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField14ActionPerformed

    private void jTextField13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField13ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField13ActionPerformed

    private void jButton16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton16ActionPerformed
        double z1=Double.parseDouble(jTextField12.getText());
        double z2=Double.parseDouble(jTextField14.getText());
        double Y1=Double.parseDouble(jTextField13.getText());
        double Y2=Double.parseDouble(jTextField15.getText());
        
        double Cost=Y1-(Y1-Y2)/(z1-z2)*z1;
        double c=(Y1-Y2)/(z1-z2);
        jTextField5.setText(Double.toString(c));
        jTextField3.setText(Double.toString(Cost));
    }//GEN-LAST:event_jButton16ActionPerformed

    private void jVar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jVar1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jVar1ActionPerformed

    private void jButton17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton17ActionPerformed
        DefaultTableModel model= (DefaultTableModel)jTable1.getModel();
        while(model.getRowCount() > 0)
        {
            model.removeRow(0);
        }
        int n_var=jList2.getModel().getSize();
        Object rowData[][]=new Object[n_var][3];
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            String var= jList2.getModel().getElementAt(i);
            rowData[i][0]=var;
        }
       
        rowData[0][1]="%5d";
        rowData[0][2]="";
        rowData[1][1]="%5d";
        rowData[1][2]="";
        rowData[2][1]=" %14.8e";
        rowData[2][2]="";
        rowData[3][1]=" %14.8e";
        rowData[3][2]="";
        rowData[4][1]=" %14.8e";
        rowData[4][2]="";
        rowData[5][1]=" %14.8e";
        rowData[5][2]="";
        rowData[6][1]="%2d";
        rowData[6][2]="\\n";
        rowData[7][1]=" %19.13e";
        rowData[7][2]="";
        rowData[8][1]=" %19.13e";
        rowData[8][2]="";
        rowData[9][1]=" %19.13e";
        rowData[9][2]="";
        rowData[10][1]=" %19.13e";
        rowData[10][2]="\\n";
        rowData[11][1]=" %19.13e";
        rowData[11][2]="\\n";
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            model.addRow(rowData[i]);
        }
        
        
       
    }//GEN-LAST:event_jButton17ActionPerformed
    public void UpdatePreview_custom(JProgressBar progressBar)
    {
        int old_prg_value=0;
        int nxyz=Tough2Viewer.dataobj.get_nxyz();
        String first_line = "INCON----1----*----2----*----3----*----4----*----5----*----6----*----7----*----8\n";
        String total=first_line;
        for (int i_b = 0; i_b < nxyz; i_b++)
        {
            total += Tough2Viewer.dataobj.get_BlockName(i_b);
            int time_step = jSlider2.getValue();
            for (int i = 0; i < SelectedItemElements.size(); i++)
            {
                int variable_index = (int) SelectedItemElements.get(i);
                double var = Tough2Viewer.dataobj.get_dataArray(i_b, time_step, variable_index);
                String formatvariables=(String)jTable1.getModel().getValueAt(i, 1);
                String var1;
                if(formatvariables.contains("d"))
                {
                    var1=String.format(formatvariables, (int)var);
                }else
                {
                    var1=String.format(formatvariables, var);
                }
                String var_string = var1.replaceAll(",", ".");
                total += var_string;
                String endline=(String)jTable1.getModel().getValueAt(i, 2);
                endline=endline.replace("\\n", "\n");
                total +=endline;
            }
            int progressbar = (int) (((float) i_b) / ((float) nxyz) * 10.0f);
            if(progressbar>old_prg_value)
            {
                old_prg_value=progressbar;
                try {
                    progressBar.setValue(progressbar*10);
                    Thread.sleep(100);
                    progressBar.setValue(progressbar*10);
                } 
                catch (InterruptedException e) 
                {
                    e.printStackTrace();
                }
            }
          }
          jTextArea2.setText(total);
    }
    private void jButton18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton18ActionPerformed
        INCON_Generator_Activity_custom update_preview_activity_custom = new INCON_Generator_Activity_custom(10, jProgressBar2);
       update_preview_activity_custom.execute();
    }//GEN-LAST:event_jButton18ActionPerformed

    private void jButton19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton19ActionPerformed
    String FilePathString1 = Tough2Viewer.dataobj.get_WorkingPath();
    final JFileChooser fc = new JFileChooser(FilePathString1);
    int returnVal = fc.showSaveDialog(this);
    if (returnVal == JFileChooser.APPROVE_OPTION)
    {
        String strFilePath = fc.getSelectedFile().toString();
        try {
            //Open an output stream
            FileOutputStream fos = new FileOutputStream(strFilePath, false);
            //DataOutputStream dos = new DataOutputStream(fos);
            PrintStream ps;
            // Print a line of text
            ps = new PrintStream(fos);
                    
            String lineaOUT;
            lineaOUT = "FORMATINCONFIELDS";
            ps.println(lineaOUT);
            lineaOUT="Variable;format;terminatedLine;";
             ps.println(lineaOUT);
            int n_var=jList2.getModel().getSize();
            for(int i=0;i<n_var;i++)
            {
                lineaOUT="";
                for (int j=0;j<3;j++)
                {
                    String formatvariables=(String)jTable1.getModel().getValueAt(i, j);
                    if(formatvariables.isEmpty())
                    {
                        formatvariables="null";
                    }
                    lineaOUT=lineaOUT+formatvariables+";";
                }
                ps.println(lineaOUT);
            }
           
          
            fos.close();
        } catch (IOException e)// Catches any error conditions
        {
            String output = "Unable to write file";
            Tough2Viewer.toLogFile(output);
            //System.exit(-1);
        }
        //String error = "Not implemented! I'm working on it...";
        //JOptionPane.showMessageDialog(null, error);
    }//GEN-LAST:event_jButton19ActionPerformed
    }
    private void jButton21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton21ActionPerformed
        String delimiter = ";";
        FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        fc.setDialogTitle("Open the table file csv ; separator");
        int returnVal = fc.showOpenDialog(INCON_Generator.this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            FilePathString = fc.getCurrentDirectory().toString();
            File file = fc.getSelectedFile();
            String fileName = file.getName();
            free_file_format_file = read_csv_file(file, delimiter);
        }           
        int n_rows = free_file_format_file.size();
        String header = (String) free_file_format_file.get(1);
        String[] header_cols = JoeStringUtils1.parseString(header, delimiter);
        int n_cols = header_cols.length;
        format_val_array = new String[n_rows][n_cols];
        for (int i = 2; i < n_rows; i++) {
            String linea = (String) free_file_format_file.get(i);
            String[] vars_string = JoeStringUtils1.parseString_mantainspaces(linea, delimiter);
            if (vars_string.length != n_cols) {
                //uhm error here

            } else {
                for (int j = 0; j < n_cols; j++) {
                    if(vars_string[j].contentEquals("null"))
                    {
                        vars_string[j]="";
                    }
                    format_val_array[i - 2][j] = vars_string[j];
                }
            }
        }
        DefaultTableModel model= (DefaultTableModel)jTable1.getModel();
        while(model.getRowCount() > 0)
        {
            model.removeRow(0);
        }
        int n_var=jList2.getModel().getSize();
        Object rowData[][]=new Object[n_var][3];
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            String var= jList2.getModel().getElementAt(i);
            rowData[i][0]=var;
            rowData[i][1]=format_val_array[i][1];
            rowData[i][2]=format_val_array[i][2];
        }
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            model.addRow(rowData[i]);
        }
        
        //String error = "Not implemented! I'm working on it...";
        //JOptionPane.showMessageDialog(null, error);
    }//GEN-LAST:event_jButton21ActionPerformed

    private void jButton20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton20ActionPerformed
       DefaultTableModel model= (DefaultTableModel)jTable1.getModel();
        while(model.getRowCount() > 0)
        {
            model.removeRow(0);
        }
        int n_var=jList2.getModel().getSize();
        Object rowData[][]=new Object[n_var][3];
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            String var= jList2.getModel().getElementAt(i);
            rowData[i][0]=var;
        }
       
        rowData[0][1]="%5d";
        rowData[0][2]="";
        rowData[1][1]="%5d";
        rowData[1][2]="";
        rowData[2][1]=" %14.8e";
        rowData[2][2]="";
        rowData[3][1]="%2d";
        rowData[3][2]="\\n";
        rowData[4][1]=" %19.13e";
        rowData[4][2]="";
        rowData[5][1]=" %19.13e";
        rowData[5][2]="";
        rowData[6][1]=" %19.13e";
        rowData[6][2]="";
        rowData[7][1]=" %19.13e";
        rowData[7][2]="\\n";
        rowData[8][1]=" %19.13e";
        rowData[8][2]="";
        rowData[9][1]=" %19.13e";
        rowData[9][2]="\\n";
        
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            model.addRow(rowData[i]);
        }
    }//GEN-LAST:event_jButton20ActionPerformed

    private void jButton22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton22ActionPerformed
        DefaultTableModel model= (DefaultTableModel)jTable1.getModel();
        while(model.getRowCount() > 0)
        {
            model.removeRow(0);
        }
        
        Object rowData[][]=new Object[jList2.getModel().getSize()][3];
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            String var= jList2.getModel().getElementAt(i);
            rowData[i][0]=var;
            rowData[i][1]="";
            rowData[i][2]="";
        }
       
        
        
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            model.addRow(rowData[i]);
        }
    }//GEN-LAST:event_jButton22ActionPerformed

    private void jButton23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton23ActionPerformed
        // T2Well-ECO2M
        DefaultTableModel model= (DefaultTableModel)jTable1.getModel();
        while(model.getRowCount() > 0)
        {
            model.removeRow(0);
        }
        int n_var=jList2.getModel().getSize();
        Object rowData[][]=new Object[n_var][3];
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            String var= jList2.getModel().getElementAt(i);
            rowData[i][0]=var;
        }
       
        rowData[0][1]="          %15.8e";
        rowData[0][2]="";
        rowData[1][1]="%2d";
        rowData[1][2]="\\n";
        rowData[2][1]=" %19.13e";
        rowData[2][2]="";
        rowData[3][1]=" %19.13e";
        rowData[3][2]="";
        rowData[4][1]=" %19.13e";
        rowData[4][2]="";
        rowData[5][1]=" %19.13e";
        rowData[5][2]="\\n";
        
        for(int i=0;i<jList2.getModel().getSize();i++)
        {
            model.addRow(rowData[i]);
        }
        
    }//GEN-LAST:event_jButton23ActionPerformed

    private void jButton24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton24ActionPerformed
        //add element to the jList2
        int element_to_add = jList1.getSelectedIndex();
        ListModel leftLM = jList1.getModel();
        //ListModel rightLM =jList2.getModel();
        String name_element_to_add;
        if (element_to_add > -1) {
            int[] to_add = jList1.getSelectedIndices();
            for (int i = 0; i < to_add.length; i++) {
                int index_to_add=to_add[i];
                name_element_to_add = (String) leftLM.getElementAt(to_add[i]);
                boolean insert = true;
                for (int j = 0; j < listModel.getSize(); j++) {
                    String temp = (String) listModel.get(j);
                    if (temp.contentEquals(name_element_to_add)) {
                        insert = false;
                    }
                }
                if (insert) {
                    listModel.addElement(name_element_to_add);
                    SelectedItemElements.add(index_to_add);
                    //jList1.setModel(listModel);
                    jList2.setModel(listModel);
                }
            }
        }
    }//GEN-LAST:event_jButton24ActionPerformed

    private void jButton25ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton25ActionPerformed
        int var_to_add=Integer.parseInt(jTextField16.getText());
        String name_to_add = jTextField1.getText();
        String um_to_add=jTextField11.getText();
        if (name_to_add.isEmpty()) {
            return;
        }
        //int var_to_add=Integer.parseInt(jTextField16.getText());
        String[] new_variablename=new String[var_to_add];
        for(int j=0;j<var_to_add;j++)
        {
            new_variablename[j]=name_to_add+"_"+Integer.toString(j);
        }
        multiple_addvariables(var_to_add,new_variablename);
        if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D != null) {
            String[] var_name = Tough2Viewer.dataobj.getVariableName();
            Tough2Viewer.tough2viewerGUI.VoronoiModel3D.chooseVariable.setModel(new javax.swing.DefaultComboBoxModel(var_name));
            // Tough2Viewer.tough2viewerGUI.ReBuild3DVoronoi();(not working)
        }
            if (Tough2Viewer.tough2viewerGUI.INCON_Generator_frm != null) {

            Tough2Viewer.tough2viewerGUI.INCON_Generator_frm.update_variable_combobox();
            // Tough2Viewer.tough2viewerGUI.ReBuild3DVoronoi();(not working)
        }
        update_jLists();
    }//GEN-LAST:event_jButton25ActionPerformed
private void update_jLists()
{
    DefaultListModel model_list = new DefaultListModel();
        String[] var_name=Tough2Viewer.dataobj.getVariableName();
        for (int i = 0; i < var_name.length; i++) {
            model_list.add(i, var_name[i]);
        }
        jList1.setModel(model_list);
        jList3.setModel(model_list);
        jList4.setModel(model_list);
        jList5.setModel(model_list);
        jList6.setModel(model_list);
        jList7.setModel(model_list);
        initTable3();
}
        
    private void jButton26ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton26ActionPerformed
        String delimiter = " ";
        FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        fc.setDialogTitle("Open the table file csv ; separator");
        int returnVal = fc.showOpenDialog(INCON_Generator.this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            FilePathString = fc.getCurrentDirectory().toString();
            File file = fc.getSelectedFile();
            String fileName = file.getName();
            xyz_csv_file = read_csv_file(file, delimiter);
        }else
        {
            return;
        }
        int n_rows = xyz_csv_file.size()-1;
        String header = (String) xyz_csv_file.get(0);
        String[] header_cols = JoeStringUtils1.parseString(header, delimiter);
        int n_cols = header_cols.length;
        if (n_rows > 0) {
            // The number of columns is taken from the first data row: the header can have fewer names
            // (e.g. two names written without a separator).
            String[] first_row = JoeStringUtils1.parseString((String) xyz_csv_file.get(1), delimiter);
            if (first_row != null && first_row.length > n_cols) {
                String[] names = new String[first_row.length];
                for (int i = 0; i < names.length; i++) {
                    names[i] = i < header_cols.length ? header_cols[i] : "Column_" + (i + 1);
                }
                header_cols = names;
                n_cols = names.length;
                JOptionPane.showMessageDialog(this, "The header has fewer names than the data columns (" + first_row.length
                        + "). The missing names have been generated as Column_N.", "Multiple import", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        csv_val_array = new double[n_rows][n_cols];
        for (int i = 1; i < n_rows+1; i++) {
            String linea = (String) xyz_csv_file.get(i);
            String[] vars_string = JoeStringUtils1.parseString(linea, delimiter);
            if (vars_string.length != n_cols) {
                //uhm error here

            } else {
                for (int j = 0; j < n_cols; j++) {
                    csv_val_array[i - 1][j] = Double.parseDouble(vars_string[j]);
                }
            }
        }
        int n_varibles_to_add=n_cols-3;
        String[] name_to_add=new String[n_varibles_to_add];
        for(int i=0;i<n_varibles_to_add;i++)
        {
            name_to_add[i]=header_cols[3+i];
        }
        multiple_addvariables(n_varibles_to_add,name_to_add);
        if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D != null) {
            String[] var_name = Tough2Viewer.dataobj.getVariableName();
            Tough2Viewer.tough2viewerGUI.VoronoiModel3D.chooseVariable.setModel(new javax.swing.DefaultComboBoxModel(var_name));
            // Tough2Viewer.tough2viewerGUI.ReBuild3DVoronoi();(not working)
        }
            if (Tough2Viewer.tough2viewerGUI.INCON_Generator_frm != null) {

            Tough2Viewer.tough2viewerGUI.INCON_Generator_frm.update_variable_combobox();
            // Tough2Viewer.tough2viewerGUI.ReBuild3DVoronoi();(not working)
        }
        update_jLists();
        double use_x = 1.0;
        double use_y = 1.0;
        double use_z = 1.0;
        
        if (jRadioButton7.isSelected()) {
            use_z = 0.0;
        }
        if (jRadioButton9.isSelected()) {
            use_z = 1.0;
        }
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        double toler_dist=Double.parseDouble(jTextField17.getText());
        int n_var_model=Tough2Viewer.dataobj.get_number_of_variables();
        // Rows sorted by X, so that only the rows with |x - xo| <= tolerance are tested for each block.
        final double[][] rows = csv_val_array;
        Integer[] order = new Integer[n_rows];
        for (int j = 0; j < n_rows; j++) order[j] = j;
        java.util.Arrays.sort(order, new java.util.Comparator<Integer>() {
            public int compare(Integer p, Integer q) { return Double.compare(rows[p][0], rows[q][0]); }
        });
        double[] sorted_x = new double[n_rows];
        for (int j = 0; j < n_rows; j++) sorted_x[j] = rows[order[j]][0];
        int n_matched = 0;
        double max_dist = 0.0;
        for (int i_b = 0; i_b < nxyz; i_b++) {
            double xo = Tough2Viewer.dataobj.get_Xo(i_b);
            double yo = Tough2Viewer.dataobj.get_Yo(i_b);
            double zo = Tough2Viewer.dataobj.get_Zo(i_b);
            int lo = 0, hi = n_rows;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (sorted_x[mid] < xo - toler_dist) lo = mid + 1; else hi = mid;
            }
            int best = -1;
            double best_d = Double.MAX_VALUE;
            for (int k = lo; k < n_rows && sorted_x[k] <= xo + toler_dist; k++) {
                int j = order[k];
                double dx2 = use_x * (xo - rows[j][0]) * (xo - rows[j][0]);
                double dy2 = use_y * (yo - rows[j][1]) * (yo - rows[j][1]);
                double dz2 = use_z * (zo - rows[j][2]) * (zo - rows[j][2]);
                double d = Math.sqrt(dx2 + dy2 + dz2);
                if (d < toler_dist && d < best_d) {
                    best_d = d;
                    best = j;
                }
            }
            if (best >= 0) {
                n_matched++;
                max_dist = Math.max(max_dist, best_d);
                for (int icol = 0; icol < n_varibles_to_add; icol++) {
                    Tough2Viewer.dataobj.set_dataArray(i_b, 0, n_var_model - n_varibles_to_add + icol, rows[best][3 + icol]);
                }
            }
        }
     Tough2Viewer.dataobj.CreateGlobalStatistics();        
        if (n_matched < nxyz) {
            JOptionPane.showMessageDialog(this, "Only " + n_matched + " of " + nxyz + " blocks have a value in the file (" + (nxyz - n_matched)
                    + " blocks keep the undefined value -1E10).\nCheck that X Y Z of the file are the block centres (also the sign of Z) and increase the tolerance if needed.",
                    "Multiple import", JOptionPane.WARNING_MESSAGE);
        }
        

    }//GEN-LAST:event_jButton26ActionPerformed

    private void jTextField18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField18ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField18ActionPerformed

    private void jCheckBox6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox6ActionPerformed

    private void jButton27ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton27ActionPerformed
      int[] i_x=jList3.getSelectedIndices();
      int[] i_y=jList4.getSelectedIndices();
      if(i_x.length>i_y.length||i_x.length<i_y.length)
      {
          return;
      }
      if(i_x.length<0||i_y.length<0)return;
      double c=Double.parseDouble(jTextField18.getText());
      int n=jTable2.getRowCount();
      double[] a=new double[n];
      double[] b=new double[n];
      for(int i=0;i<n;i++)
      {
          String a_str=(String)jTable2.getModel().getValueAt(i, 0);
          String b_str=(String)jTable2.getModel().getValueAt(i, 1);
          a[i]=Double.parseDouble(a_str);
          b[i]=Double.parseDouble(b_str);
      }
      int nxyz=Tough2Viewer.dataobj.get_nxyz();
      int i_t=jSlider1.getValue();
      for(int i=0;i<nxyz;i++)
      {
          for(int ii_x=0;ii_x<i_x.length;ii_x++)
          {
            double x=Tough2Viewer.dataobj.get_dataArray(i, i_t, i_x[ii_x]);
            double y=c;
            for(int j=0;j<n;j++)
            {
              y+=a[j]*Math.pow(x, b[j]);
                
            }
            Tough2Viewer.dataobj.set_dataArray(i, i_t, i_y[ii_x],y);
          }
      }
      T4GridSync.variablesChanged(this, i_t, i_y);//volume, AHTX, PMX, X, Y, Z are part of ELEME of the TOUGH4 input
    }//GEN-LAST:event_jButton27ActionPerformed

    private void jButton29ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton29ActionPerformed
        
        int[] i_x=jList6.getSelectedIndices();
        int[] i_y=jList7.getSelectedIndices();
        if(i_x.length>i_y.length||i_x.length<i_y.length)
        {
            return;
        }
        if(i_x.length<0||i_y.length<0)return;
        String myFunction_str=jTextField19.getText();
        Function myFunc=new Function(myFunction_str);
        int nxyz=Tough2Viewer.dataobj.get_nxyz();
        int i_t=jSlider1.getValue();
        for(int i=0;i<nxyz;i++)
        {
            for(int ii_x=0;ii_x<i_x.length;ii_x++)
            {
                double x=Tough2Viewer.dataobj.get_dataArray(i, i_t, i_x[ii_x]);
                String y_of_x="y(x)".replace("x",Double.toString(x) );
                Expression e1=new Expression(y_of_x,myFunc);
                double y=e1.calculate();
                Tough2Viewer.dataobj.set_dataArray(i, i_t, i_y[ii_x],y);
            }
        }       

    Tough2Viewer.dataobj.CreateGlobalStatistics();
    T4GridSync.variablesChanged(this, i_t, i_y);//volume, AHTX, PMX, X, Y, Z are part of ELEME of the TOUGH4 input

        
    }//GEN-LAST:event_jButton29ActionPerformed

    private void jTextField19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField19ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField19ActionPerformed

    private void jTextField20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField20ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField20ActionPerformed

    private void jButton30ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton30ActionPerformed
        
        String myFunction_str=jTextField19.getText();
        Function myFunc=new Function(myFunction_str);
        String x_str=jTextField20.getText();
        String y_of_x="y(x)".replace("x",x_str );
        Expression e1=new Expression(y_of_x,myFunc);
        double y=e1.calculate();
        jTextField21.setText(Double.toString(y));
    }//GEN-LAST:event_jButton30ActionPerformed

    private void jButton28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton28ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton28ActionPerformed

    private void jButton31ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton31ActionPerformed
        // IMPORTANT: commit any cell still being edited,
    // otherwise the last typed value is not read
    if (jTable3.isEditing()) {
        jTable3.getCellEditor().stopCellEditing();
    }
    TableModel m = jTable3.getModel();
    String str_out="# Basic package file for MODFLOW, generated by TOUGH2-DISU (modflow)Viewer.\n";
    str_out+="begin options\n";
    str_out+="  PRINT_FLOWS\n";
    str_out+="end options\n";
    str_out+="BEGIN GRIDDATA\n";
    for (int row = 0; row < m.getRowCount(); row++) {
        String  variable = (String)  m.getValueAt(row, COL_VARIABLE);
        Boolean enabled  = (Boolean) m.getValueAt(row, COL_ENABLE);
        String  type     = (String)  m.getValueAt(row, COL_TYPE);
        String  value    = (String)  m.getValueAt(row, COL_VALUE);
        String  arraySel = (String)  m.getValueAt(row, COL_ARRAY);
        int arrayIndex = java.util.Arrays.asList(arrayItems).indexOf(arraySel);
        // Skip variables that are not checked
        if (enabled == null || !enabled) continue;
        str_out+="  "+variable+"\n";
        if ("CONSTANT".equals(type)) {
            // PSEUDO-CODE:
            // convert 'value' to a number (Double.parseDouble) inside try/catch
            // apply the constant value to the variable 'variable'
            // (e.g. fill the whole layer with that value)
            str_out+="    CONSTANT "+value+"\n";
        }
        else if ("INTERNAL FACTOR".equals(type)) {
            // PSEUDO-CODE:
            // use 'arraySel' to retrieve the selected array/layer
            // use 'value' as a multiplicative factor (or per your own logic)
            // compute resulting_array = selected_array * factor
            str_out+="    INTERNAL  FACTOR  "+value+"\n";
            int nxyz=Tough2Viewer.dataobj.get_nxyz();
            String formatvariables="%"+IPRN_format_string.substring(1)+IPRN_format_string.substring(0, 1);
            int counter_el=0;
            int time_step = 0;
            for (int i=0;i<nxyz;i++)
            {
                double var = Tough2Viewer.dataobj.get_dataArray(i, time_step, arrayIndex);
                if(jRadioButtonDoubleModflow.isSelected()){
                    String var_string = String.format(formatvariables, var).replaceAll(",", ".");
                    str_out+=var_string;
                }
                else
                {
                    int int_var=(int)var;
                    String var_string = String.format(formatvariables, int_var).replaceAll(",", ".");
                    str_out+=var_string;
                }
                counter_el++;
                if(counter_el==num_of_rec_x_line_modflow)
                {
                    str_out+="\n";
                    counter_el=0;
                }
            }
            str_out+="\n";
        }
        
    }
    str_out+="\n";
    str_out+="END GRIDDATA\n";
    jTextAreaModFlow.setText(str_out);
        
        
    }//GEN-LAST:event_jButton31ActionPerformed
    private void update_format_preview()
    {
        
        updatelabelformat();
        String str_out="# Basic package file for MODFLOW, generated by TOUGH2-DISU (modflow)Viewer.\n";
        str_out+="begin options\n";
        str_out+="  PRINT_FLOWS\n";
        str_out+="end options\n";
        str_out+="BEGIN GRIDDATA\n";
        str_out+="strt\n";
        str_out+="INTERNAL  FACTOR         1           IPRN "+Integer.toString(IPRN_index)+"\n";
        int nxyz=Tough2Viewer.dataobj.get_nxyz();
        String formatvariables="%"+IPRN_format_string.substring(1)+IPRN_format_string.substring(0, 1);
        int counter_el=0;
        int time_step = 0;
        for (int i=0;i<nxyz;i++)
        {
            
            double var = Tough2Viewer.dataobj.get_dataArray(i, time_step, mod_flow_variable_to_export);
            if(jRadioButtonDoubleModflow.isSelected()){
            String var_string = String.format(formatvariables, var).replaceAll(",", ".");
            str_out+=var_string;
            }
            else
            {
                int int_var=(int)var;
                String var_string = String.format(formatvariables, int_var).replaceAll(",", ".");
                str_out+=var_string;
            }
            counter_el++;
            if(counter_el==num_of_rec_x_line_modflow)
            {
                str_out+="\n";
                counter_el=0;
            }
        }
        str_out+="\n";
        str_out+="END GRIDDATA\n";
        jTextAreaModFlow.setText(str_out);

    
    }
    
    private ArrayList read_csv_file(File file, String delimiter) {

        ArrayList file_array = new ArrayList();
        FileInputStream fis;
        InputStreamReader InStrReader;
        BufferedReader dis;
        String linea;

        try {
            fis = new FileInputStream(file);
            InStrReader = new InputStreamReader(fis);
            dis = new BufferedReader(InStrReader);

            while ((linea = dis.readLine()) != null) {
                file_array.add(linea);

            }
            dis.close();
            int ok = 1;
        } catch (Exception ex) {
            return null;
        }
        return file_array;
    }

    private void applyproperties() {
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        
        int time_step = jSlider1.getValue();;
        int index = jList2.getSelectedIndex();
        int variable_to_be_changed = (int) SelectedItemElements.get(index);
        for (int i_b = 0; i_b < nxyz; i_b++) {
            double x = Tough2Viewer.dataobj.get_Xo(i_b);
            double y = Tough2Viewer.dataobj.get_Yo(i_b);
            double z = Tough2Viewer.dataobj.get_Zo(i_b);
            double new_var = var(x, y, z);
            if (jRadioButton1.isSelected()) {
                Tough2Viewer.dataobj.set_dataArray(i_b, time_step, variable_to_be_changed, new_var);
            } else if (jRadioButton2.isSelected()) {
                if (Tough2Viewer.dataobj.Block_is_selected[i_b]) {
                    Tough2Viewer.dataobj.set_dataArray(i_b, time_step, variable_to_be_changed, new_var);
                }
            } else {
                int rocktype = Tough2Viewer.dataobj.get_RockType(i_b);
                if (rocktype == jComboBox3.getSelectedIndex()) {
                    Tough2Viewer.dataobj.set_dataArray(i_b, time_step, variable_to_be_changed, new_var);
                }
            }

        }

        T4GridSync.variablesChanged(this, time_step, variable_to_be_changed);//volume, AHTX, PMX, X, Y, Z are part of ELEME of the TOUGH4 input
    }

    private void applyproperties2() {
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        int time_step = jSlider1.getValue();
        int index = jList2.getSelectedIndex();
        int variable_to_be_changed = (int) SelectedItemElements.get(index);
        for (int i_b = 0; i_b < nxyz; i_b++) {
            double new_var =  estimated_V_array[i_b];
            if (jRadioButton4.isSelected()) {
                Tough2Viewer.dataobj.set_dataArray(i_b, time_step, variable_to_be_changed, new_var);
            } else if (jRadioButton5.isSelected()) {
                if (Tough2Viewer.dataobj.Block_is_selected[i_b]) {
                    Tough2Viewer.dataobj.set_dataArray(i_b, time_step, variable_to_be_changed, new_var);
                }
            } else {
                int rocktype = Tough2Viewer.dataobj.get_RockType(i_b);
                if (rocktype == jComboBox8.getSelectedIndex()) {
                    Tough2Viewer.dataobj.set_dataArray(i_b, time_step, variable_to_be_changed, new_var);
                }
            }

        }

        T4GridSync.variablesChanged(this, time_step, variable_to_be_changed);//volume, AHTX, PMX, X, Y, Z are part of ELEME of the TOUGH4 input
    }

    private float var(double x, double y, double z) {
        float var;
        float a = (float) Double.parseDouble(jTextField4.getText());
        float b = (float) Double.parseDouble(jTextField2.getText());
        float c = (float) Double.parseDouble(jTextField5.getText());
        float cost = (float) Double.parseDouble(jTextField3.getText());
        var = (float) (a * x + b * y + c * z + cost);
        return var;
    }
    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup btnGrpMltplImprts;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.ButtonGroup buttonGroup3;
    private javax.swing.ButtonGroup buttonGroup4;
    private javax.swing.ButtonGroup buttonGroup5;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton15;
    private javax.swing.JButton jButton16;
    private javax.swing.JButton jButton17;
    private javax.swing.JButton jButton18;
    private javax.swing.JButton jButton19;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton20;
    private javax.swing.JButton jButton21;
    private javax.swing.JButton jButton22;
    private javax.swing.JButton jButton23;
    private javax.swing.JButton jButton24;
    private javax.swing.JButton jButton25;
    private javax.swing.JButton jButton26;
    private javax.swing.JButton jButton27;
    private javax.swing.JButton jButton28;
    private javax.swing.JButton jButton29;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton30;
    private javax.swing.JButton jButton31;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JButton jButtonCHD;
    private javax.swing.JButton jButtonSaveIC_modflow;
    private javax.swing.JButton jButtonUpdatePreview_modflow;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JCheckBox jCheckBox4;
    private javax.swing.JCheckBox jCheckBox5;
    private javax.swing.JCheckBox jCheckBox6;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JComboBox<String> jComboBox4;
    private javax.swing.JComboBox<String> jComboBox5;
    private javax.swing.JComboBox<String> jComboBox6;
    private javax.swing.JComboBox<String> jComboBox7;
    private javax.swing.JComboBox<String> jComboBox8;
    private javax.swing.JComboBox<String> jComboBoxIPRN;
    private javax.swing.JComboBox<String> jComboBox_modflow_variable;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelPreviewFormat;
    private javax.swing.JList<String> jList1;
    private javax.swing.JList<String> jList2;
    private javax.swing.JList<String> jList3;
    private javax.swing.JList<String> jList4;
    private javax.swing.JList<String> jList5;
    private javax.swing.JList<String> jList6;
    private javax.swing.JList<String> jList7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JProgressBar jProgressBar1;
    private javax.swing.JProgressBar jProgressBar2;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    private javax.swing.JRadioButton jRadioButton4;
    private javax.swing.JRadioButton jRadioButton5;
    private javax.swing.JRadioButton jRadioButton6;
    private javax.swing.JRadioButton jRadioButton7;
    private javax.swing.JRadioButton jRadioButton8;
    private javax.swing.JRadioButton jRadioButton9;
    private javax.swing.JRadioButton jRadioButtonDoubleModflow;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane11;
    private javax.swing.JScrollPane jScrollPane12;
    private javax.swing.JScrollPane jScrollPane13;
    private javax.swing.JScrollPane jScrollPane14;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JSlider jSlider1;
    private javax.swing.JSlider jSlider2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JTabbedPane jTabbedPane3;
    private javax.swing.JTabbedPane jTabbedPane4;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextArea jTextArea2;
    private javax.swing.JTextArea jTextArea3;
    private javax.swing.JTextArea jTextAreaModFlow;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField11;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField13;
    private javax.swing.JTextField jTextField14;
    private javax.swing.JTextField jTextField15;
    private javax.swing.JTextField jTextField16;
    private javax.swing.JTextField jTextField17;
    private javax.swing.JTextField jTextField18;
    private javax.swing.JTextField jTextField19;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField20;
    private javax.swing.JTextField jTextField21;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JTextField jTextField9;
    private javax.swing.JTextField jTextFieldVar1;
    private javax.swing.JTextField jTextFieldVar2;
    private javax.swing.JTextField jTextField_Threshold;
    private javax.swing.JComboBox<String> jVar1;
    private javax.swing.JComboBox<String> jVar2;
    // End of variables declaration//GEN-END:variables
}
