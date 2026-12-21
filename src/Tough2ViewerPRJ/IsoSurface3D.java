/*
VisAD Tutorial
Copyright (C) 2000 Ugo Taddei
 */
package Tough2ViewerPRJ;

// Import needed classes
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import visad.*;
import visad.util.*;
import visad.java3d.DisplayImplJ3D;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.Hashtable;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.vecmath.Color3f;

/**
 * VisAD Tutorial example 4_13 Use ContourWidget with 3D data We have the
 * function rgbVal = h(RED, GREEN, BLUE)
 *
 * represented by the MathType ( (RED, GREEN, BLUE) -> rgbVal ) Run program with
 * "java P4_13"
 */
public class IsoSurface3D {

    // Declare variables
    // The domain quantities longitude and latitude
    // and the dependent quantity rgbVal
    private RealType red, green, blue;
    private RealType rgbVal;

    // Tuple to pack longitude and latitude together
    private RealTupleType domain_tuple;

    // The function (domain_tuple -> rgbVal )
    private FunctionType func_domain_rgbVal;

    // Our Data values for the domain are represented by the Set
    private Set domain_set;

    // The Data class FlatField
    private FlatField vals_ff;

    // The DataReference from data to display
    private DataReferenceImpl data_ref;

    // The 2D display, and its the maps
    DisplayImpl display;
    private ScalarMap redXMap, greenYMap, blueZMap;
    private ScalarMap rgbMap, rgbIsoMap;
    private ContourWidget contWid;
    int NCOLS;
    int NROWS;
    int NLEVS;
    double[][][][] temp;
    JFrame jframe;
    String variablename;
    String timeis;
    IsoSurfaceProperties prop = null;

    // data of the display: structured grid (x fastest, then y, then z), possibly refined (smoothing)
    private boolean regular = false;
    private int smooth = 1;
    private int bnx, bny, bnz;//size of the grid before the refinement
    private float[][] rawVals = null;//[time][n] of the interpolated grid (not regular models)

    /** Values of the time step t on the grid of the display (refined when the smoothing is selected). */
    private double[][] samplesAt(int t) {
        float[] v;
        if (regular) {
            v = Tough2Viewer.dataobj.regularGridValues(t);
        } else {
            v = rawVals[t];
        }
        v = GridRefine.values(v, bnx, bny, bnz, smooth);
        double[][] d = new double[1][v.length];
        for (int i = 0; i < v.length; i++) {
            d[0][i] = v[i];
        }
        return d;
    }

    public IsoSurface3D(int nx, int ny, int nz, int neigh) throws RemoteException, VisADException {
        this(nx, ny, nz, neigh, 1);
    }

    /**
     * @param smooth 1 = none; 2, 4, 8 = each cell of the grid is divided in smooth x smooth x smooth (cubic interpolation of the
     * values). In a regular grid (no refinements) the points are the centers of the blocks.
     */
    public IsoSurface3D(int nx, int ny, int nz, int neigh, int smooth) throws RemoteException, VisADException {

        // Create the quantities
        // Use RealType(String name, Unit unit, Set set);
        JSlider slider;
        red = RealType.getRealType("X", null, null);
        green = RealType.getRealType("Y", null, null);
        blue = RealType.getRealType("Z", null, null);
        domain_tuple = new RealTupleType(red, green, blue);
        // The independent variable
        int actual_time_to_plot = Tough2Viewer.dataobj.get_actualTimeToPlot();
        int actual_variable_to_plot = Tough2Viewer.dataobj.get_actualVariableToPlot();
        variablename = Tough2Viewer.dataobj.get_variables_name(actual_variable_to_plot);

        String newVariableName;

        newVariableName = variablename.replace('.', '_');
        newVariableName = newVariableName.replace(' ', '_');
        // the first time shown is the last one: the first one is often the uniform initial state, with no surface to show
        final int firstStep = Math.max(0, Tough2Viewer.dataobj.get_TimeSteps() - 1);
        timeis = Float.toString(Tough2Viewer.dataobj.get_Times(firstStep));
        rgbVal = RealType.getRealType(newVariableName, null, null);
        // Create a FunctionType (domain_tuple -> range_tuple )
        // Use FunctionType(MathType domain, MathType range)
        func_domain_rgbVal = new FunctionType(domain_tuple, rgbVal);
        // Create the domain Set
        // Integer3DSet(MathType type, int lengthX, int lengthY, int lengthZ)
        NCOLS = nx;
        NROWS = ny;
        NLEVS = nz;
        float xmin =(float) Tough2Viewer.dataobj.get_xmin();
        float xmax =(float) Tough2Viewer.dataobj.get_xmax();
        float ymin =(float) Tough2Viewer.dataobj.get_ymin();
        float ymax =(float) Tough2Viewer.dataobj.get_ymax();
        float zmin =(float) Tough2Viewer.dataobj.get_zmin();
        float zmax =(float) Tough2Viewer.dataobj.get_zmax();
        float lx = xmax - xmin;
        float ly = ymax - ymin;
        float lz = zmax - zmin;
        float lmax = lx;
        if (lmax <= ly) {
            lmax = ly;
        }
        if (lmax <= lz) {
            lmax = lz;
        }
        if (lmax == 0) {
            String error = "L max=0. Check IN file or MESH file";
            JOptionPane.showMessageDialog(null, error);
        }
        double stat[] = new double[4];
        int[] rsize = Tough2Viewer.dataobj.regularGridSize();
        regular = rsize != null;
        float[][] coords;
        int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
        if (regular) {
            // regular grid: the points of the estimation are the centers of the blocks
            bnx = rsize[0];
            bny = rsize[1];
            bnz = rsize[2];
            coords = Tough2Viewer.dataobj.regularGridSamples();
            stat[0] = 1e45;
            stat[1] = -1e45;
            for (int t = 0; t < timesteps; t++) {
                for (float v : Tough2Viewer.dataobj.regularGridValues(t)) {
                    stat[0] = Math.min(stat[0], v);
                    stat[1] = Math.max(stat[1], v);
                }
            }
        } else {
            temp = Tough2Viewer.dataobj.makeTough2Data4D(neigh, NROWS, NCOLS, NLEVS, stat);
            bnx = NROWS;
            bny = NCOLS;
            bnz = NLEVS;
            domain_set = new Linear3DSet(domain_tuple, xmin, xmax, NROWS, ymin, ymax, NCOLS, zmin, zmax, NLEVS);
            coords = domain_set.getSamples(true);
            rawVals = new float[timesteps][NROWS * NCOLS * NLEVS];
            for (int t = 0; t < timesteps; t++) {
                int index = 0;
                for (int l = 0; l < NLEVS; l++) {
                    for (int c = 0; c < NCOLS; c++) {
                        for (int r = 0; r < NROWS; r++) {
                            rawVals[t][index++] = (float) temp[c][r][l][t];
                        }
                    }
                }
            }
        }
        // smoothing: limited so that the refined grid has no more than 4 million points
        this.smooth = Math.max(1, smooth);
        while (this.smooth > 1 && (double) GridRefine.refinedLength(bnx, this.smooth) * GridRefine.refinedLength(bny, this.smooth)
                * GridRefine.refinedLength(bnz, this.smooth) > 4.0e6) {
            this.smooth /= 2;
        }
        if (regular || this.smooth > 1) {
            float[][] rc = GridRefine.coords(coords, bnx, bny, bnz, this.smooth);
            domain_set = new Gridded3DSet(domain_tuple, rc, GridRefine.refinedLength(bnx, this.smooth),
                    GridRefine.refinedLength(bny, this.smooth), GridRefine.refinedLength(bnz, this.smooth));
        }
        double[][] flat_samples = samplesAt(firstStep);
        //    20/03/2012
        //    float[] values = ... // values for 'value' RealType
        //  // repeat same values for 'value' and 'value2'
        //  float[][] field_values = {values, values};
        //  field.setSamples(field_values, false); // 'false' for don't copy
        // Create a FlatField
        // Use FlatField(FunctionType type, Set domain_set)
        vals_ff = new FlatField(func_domain_rgbVal, domain_set);
        // ...and put the rgbVal values above into it
        // Note the argument false, meaning that the array won't be copied
        vals_ff.setSamples(flat_samples, false);
        // Create Display and its maps
        // This is new: a 3D display
        display = new DisplayImplJ3D("display1");
        // Get display's graphics mode control and draw scales
        GraphicsModeControl dispGMC = (GraphicsModeControl) display.getGraphicsModeControl();
        dispGMC.setScaleEnable(true);
        dispGMC.setProjectionPolicy(DisplayImplJ3D.PARALLEL_PROJECTION);
        if (Tough2Viewer.dataobj.isosurfacePerspective) {
            dispGMC.setProjectionPolicy(DisplayImplJ3D.PERSPECTIVE_PROJECTION);
        }
        //Put aspect ratio
        ProjectionControl projCont = display.getProjectionControl();
        // thin models (reservoirs much wider than thick) would be a flat sheet: the vertical scale is exaggerated (at least 15% of the
        // largest side), the axes show the real values
        double[] aspect = new double[]{lx / lmax, ly / lmax, Math.max(lz / lmax, 0.15)};
        projCont.setAspect(aspect);
        // Create the ScalarMaps: latitude to XAxis, longitude to YAxis and
        // rgbVal to ZAxis and to RGB
        // Use ScalarMap(ScalarType scalar, DisplayRealType display_scalar)
        redXMap = new ScalarMap(red, Display.XAxis);
        greenYMap = new ScalarMap(green, Display.YAxis);
        blueZMap = new ScalarMap(blue, Display.ZAxis);
        rgbMap = new ScalarMap(rgbVal, Display.RGB);
        // The IsoContour map to be used with the widget
        rgbIsoMap = new ScalarMap(rgbVal, Display.IsoContour);
        // Add maps to display

        display.addMap(redXMap);
        display.addMap(greenYMap);
        display.addMap(blueZMap);
        display.addMap(rgbMap);
        display.addMap(rgbIsoMap);
        // Create a data reference and set the FlatField as our data
        data_ref = new DataReferenceImpl("data_ref");
        data_ref.setData(vals_ff);
        // Add reference to display
        display.addReference(data_ref);
        double min = stat[0];
        double max = stat[1];

        //blueZMap.setRange(stat[0], stat[1] );
        // Create ContourWidget
        ContourControl RangeControl = (ContourControl) rgbIsoMap.getControl();
        double[] myrange = rgbIsoMap.getRange();
        myrange[0] = min;
        myrange[1] = max;
        rgbIsoMap.setRange(min, max);
        //here I force either the min or the max..who knows if it works

        // first surface in the middle of the range of the values (the default is the minimum, where there is no surface)
        try {
            ((ContourControl) rgbIsoMap.getControl()).setSurfaceValue((float) (0.5 * (min + max)));
        } catch (Exception e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }
        contWid = new ContourWidget(rgbIsoMap);

        // Create application window and add display to window
        jframe = new JFrame("IsoSurface for " + variablename + " at " + timeis + Tough2Viewer.dataobj.time_UM);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentY(JPanel.TOP_ALIGNMENT);
        panel.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        jframe.getContentPane().add(panel);
        // add s l i d e r and di spl a y to JPanel
        panel.add(display.getComponent());
        panel.add(contWid);
        // Set window size and make it visible

        ////
        slider = new JSlider(JSlider.HORIZONTAL, 0, 2, 0);
        slider.setPaintTicks(true);

        slider.setMinimum(0);
        slider.setMaximum(Tough2Viewer.dataobj.get_TimeSteps() - 1);
        slider.setMajorTickSpacing(1);
        slider.setMinorTickSpacing(1);
        slider.setValue(firstStep);
        Font font = new Font("Serif", Font.ITALIC, 15);
        slider.setFont(font);
        slider.setSnapToTicks(true);
        SliderLabels.applyTime(slider);//limited number of labels, first and last always shown
        slider.setPaintLabels(true);
        String Tooltip = Float.toString(Tough2Viewer.dataobj.get_Times(0)) + Tough2Viewer.dataobj.time_UM;
        slider.setToolTipText(SliderLabels.timeText(slider.getValue()));
        slider.addChangeListener(new SliderListener());

//        slider.setUnitIncrement(1);
        panel.add(slider);
        JButton b1;
        b1 = new JButton("Properties");
        b1.setVerticalTextPosition(AbstractButton.CENTER);
        b1.setHorizontalTextPosition(AbstractButton.CENTER);
        b1.addActionListener(new ButtonListener());
        panel.add(b1);

        JButton b2;
        b2 = new JButton("Close");
        b2.setVerticalTextPosition(AbstractButton.CENTER);
        b2.setHorizontalTextPosition(AbstractButton.CENTER);
        b2.addActionListener(new ButtonListener2());
        b2.setSize(b1.getSize());
        panel.add(b2);

        ////
        jframe.setSize(350, 450);
        jframe.setVisible(true);
    }

    public void change_background(Color3f c) throws RemoteException, VisADException {
        DisplayRenderer dRenderer = display.getDisplayRenderer();
        dRenderer.setBackgroundColor(c.x, c.y, c.z);
    }

    public void change_boxcolor(Color3f c) throws RemoteException, VisADException {
        DisplayRenderer dRenderer = display.getDisplayRenderer();
        dRenderer.setForegroundColor(c.x, c.y, c.z);
    }

    public void close() {
        jframe.setVisible(false);
    }

    public void show_prop() {
        if (prop == null) {
            prop = new IsoSurfaceProperties(this);
        }
        prop.setVisible(true);
    }

    class SliderListener implements ChangeListener {

        public void stateChanged(ChangeEvent e) {
            JSlider source = (JSlider) e.getSource();
            if (!source.getValueIsAdjusting()) {
                int timestep = (int) source.getValue();
                String Tooltip = Float.toString(Tough2Viewer.dataobj.get_Times(source.getValue())) + Tough2Viewer.dataobj.time_UM;
                source.setToolTipText(Tooltip);
                double[][] flat_samples = samplesAt(timestep);
                try {
                    vals_ff.setSamples(flat_samples, false);
                    timeis = Float.toString(Tough2Viewer.dataobj.get_Times(timestep));
                    jframe.setTitle("IsoSurface for " + variablename + " at " + timeis + Tough2Viewer.dataobj.time_UM);
//                contWid = new ContourWidget(rgbIsoMap);
                } catch (Exception ee) {
                    Tough2ViewerPRJ.ErrorReporter.report(ee);
                }

            }
        }
    }

    class ButtonListener implements ActionListener {

        public void actionPerformed(ActionEvent e) {

            show_prop();

        }
    }

    class ButtonListener2 implements ActionListener {

        public void actionPerformed(ActionEvent e) {
            close();
        }
    }
} //end of Visad Tutorial Program 4_13
