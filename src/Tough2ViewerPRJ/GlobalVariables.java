/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Tough2ViewerPRJ;

import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.vecmath.Color3f;
import javax.vecmath.Point2d;
import javax.vecmath.Point3d;
import javax.vecmath.Point3f;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;
import org.apache.commons.math3.geometry.euclidean.threed.Vector3D;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.XYPlot;
import static visad.formula.FormulaUtil.dot;

/**
 *
 * @author stebond
 */
public class GlobalVariables {

    String creationdate = "";
    int T2V_version_build = 0;
    String T2V_version_tag = ""; // release version (e.g. 2.5.2), empty for non-release builds
    int background_image_dimension = 2000;
    public boolean modflow_model = false;
    float big_float = 1.0e38f;
    private int nx = 0;
    private int ny = 0;
    private int nz = 0;
    private int nxyz = 0;
    private double[][][] dataArray;
    private String[] BlockNames;
    private String[] BlockNames_ordered;
    private double xmin = +1.0E20f;
    private double xmax = -1.0E20f;
    private double ymin = +1.0E20f;
    private double ymax = -1.0E20f;
    private double zmin = +1.0E20f;
    private double zmax = -1.0E20f;
    double xmin_node = +1.0E50;
    double xmax_node = -1.0E50;
    double ymin_node = +1.0E50;
    double ymax_node = -1.0E50;
    double zmin_node = +1.0E50;
    double zmax_node = -1.0E50;
    private boolean dataLoaded = false;
    private boolean TecDataLoaded=false;
    private float deltaZGV = 4;
    private int TimeSteps;
    private float Times[];
    private int nxy = 0;//for voronoi layer number of layer=nz
    private String DataFilePath;
    private String DataFileName;
    private String InconFileName;
    private String SegmtFileName;
    private String InFileName;
    private float[] ThicknessBlock;
    private float[] DimBlockX_Left;
    private float[] DimBlockY_Front;
    private float[] DimBlockZ_Bottom;
    private float[] DimBlockX_Right;
    private float[] DimBlockY_Back;
    private float[] DimBlockZ_Top;
    public int MINC[][];
    public int tmgas_mesh_type = 0;
    public String time_UM = " S";
    public String INCON_STR[][];
    public boolean[] Block_is_selected;
    public double ROI_tolerance=0.01;//1%
    private int number_of_variables = -1;
    private int number_of_flow_variables = -1;
    private boolean KperActivate = false;
    private String[] variables_name_eos;

    private String[] variables_unit_eos;

    private String[] FLOW_name_eos;
    private String[] FLOW_variables_unit_eos;
    private float VectorFlowLenght = .1f;

    public String[] grid_type = {"Structured grid", "Unstructured grid", "Voronoi grid"};
    public int ID_grid_type;//0=STRUCTURED,1=UNSTUCTURED,2=RADIAL
    private double[] Xo;
    private double[] Yo;
    private double[] Zo;
    private double[] BlockVolume;
    public double[] AHTX;
    public double[] PermModifiers;
    
    float[] Block_n_conne;
    private int actualVariableToPlot = 0;
    private int actualFluxToPlot = 0;
    private int actualTimeToPlot = 0;
    private float actuaZToPlot;
    private double globalStatistics[][];
    private double GlobalScale[][];
    private float VectorModuleStatistics[];
    private int n_connections = 0;

    private int ConnectionBlocks[][];//[index][0=block1][0=block2]
    private float[][][] FluxDataArray;
    private float[][][] VectorDataArray;
    private float ROI_xmin, ROI_ymin, ROI_xmax, ROI_ymax, ROI_zmin, ROI_zmax;
    private float HideROI_xmin = 1.0f, HideROI_ymin = 1.0f, HideROI_xmax = 0.0f, HideROI_ymax = 0.0f,
            HideROI_zmin = 1.0f, HideROI_zmax = 0.0f;
    private boolean useHideROI = false;
    private Color3f colore[];//=new Color3f[240];
    public Color3f selection_color = new Color3f(1.0f, 1.0f, 1.0f);
    private Color3f[] colore1 = new Color3f[101];
    private int scalascelta = 0;
    private ArrayList voronoiGeometryBox[];
    public ArrayList rocksnames = new ArrayList();
    public int[] RockType;
    private int selectedindex = -1;
    private boolean xoyoloaded = false;
    private boolean voronoi = false;
    private String WorkingPath = null;
    private boolean useMoreRealisticColor = true;
    private ArrayList Gener = new ArrayList();
    public boolean[] rocktype_visible;
    public ArrayList Surfaces_Data = new ArrayList();
    private ArrayList shapes = new ArrayList();
    private ArrayList shapesColor = new ArrayList();
    private ArrayList PolyShapesVisible = new ArrayList();
    private ArrayList shapesFileName = new ArrayList();
    private ArrayList shapesSurface = new ArrayList();
    private ArrayList SurfaceShapesVisible = new ArrayList();
    private ArrayList SurfaceShapesVisiblePLY = new ArrayList();
    public ArrayList myPlyFiles = new ArrayList();
    /** Pathlines imported from VTP files (TOUGH2Path), drawn in the 3D views. */
    public java.util.ArrayList<PathLineData> pathLines = new java.util.ArrayList<PathLineData>();
    /** Quantity of the pathlines that gives their colour (see PathLineData.colorNames); null: one colour per file. */
    public String pathColorKey = null;
    public float pathLineWidth = 1.5f;
    public boolean pathVisible = true;
    /** Cones along the pathlines that show the direction of the flow. */
    public boolean pathVectorsVisible = true;
    /** True: size and distance of the cones are computed from the size of the model (PathLines3D.autoCone). */
    public boolean pathConeAuto = true;
    /** Length, base radius and distance between the cones (units of the model), used when pathConeAuto is false. */
    public double pathConeLength = 0, pathConeRadius = 0, pathConeSpacing = 0;
    /** True: the cones have the colour of the pathline at their position; false: pathConeColor. */
    public boolean pathConeSameColor = true;
    public java.awt.Color pathConeColor = new java.awt.Color(30, 30, 30);
    public double[] pathRange = null;//null = automatic colour range
    public double[][] time_step_info_array;
    public ArrayList modflow_data_head_array = new ArrayList();
    //************************************************************************+
    public modflow_data_GRB modflow_grid = new modflow_data_GRB();
    public modflow_data_DISV_GRB myDISV_GRB = new modflow_data_DISV_GRB();
    public modflow_data_DIS_GRB myDIS_GRB = new modflow_data_DIS_GRB();
    public ArrayList modflow_data_flows_array = new ArrayList();
    public boolean disv_grid = false;
    public boolean dis_grid = false;
    public boolean voro2mesh_grid = false;
    //**************************************************************************
    private double contrazione = 0.85d;
    private double Zfactor = 1.0;
    private boolean hideoutofrange = false;
    private boolean normalizeVector = true;
    String gridType;
    private double exp_factor_estimation = 1.0f;
    private String[] SciNotX = {"0.0E00", "0.00E00", "0.000E00", "0.000E00", "0.0000E00", "0.0E000", "0.00E000", "0.000E000", "0.000E000", "0.0000E000"};
    private String[] SciNotY = {"0.0E00", "0.00E00", "0.000E00", "0.000E00", "0.0000E00", "0.0E000", "0.00E000", "0.000E000", "0.000E000", "0.0000E000"};
    private int SciNotIndexX = 0;
    private int SciNotIndexY = 0;
    private boolean UseScientificNotationX = true;
    private boolean UseScientificNotationY = true;
    private ArrayList[][][] cubecontainer = null;
    private int ni = 10;
    private int nj = 10;
    private int nk = 10;
    private boolean cubecontainerdone = false;
    int searchmethod = 0;//0=hipercube,1=bruteforce
    int[][] ConnectionTable = new int[0][0];
    private boolean ConnectionTableToBeCreate = true;
    private boolean blockname_ordered = false;
    boolean FluxFound = false;
    private float[] InterfaceArea;
    /** Area of the interface of every connection (m2), or null. */
    float[] getInterfaceArea() {
        return InterfaceArea;
    }
    private int[] FlowOrVel;//if flow=1,  else =0 (vel)
    boolean isosurfacePerspective = false;
    float LineThicness = 1.0f;
    double ShapeDimension = (double) 1.0f;
    float GridAxisThickness = 1.0f;
    Color GridAxisColor = Color.darkGray;
    float StretchDashlines = 1.0f;
    Color PlotAreaColor = Color.white;
    float GridOffSet = 5.0f;
    Color SeriesColor = Color.red;
    int seriesShape = 0;
    boolean fillSeriesShape = false;
    private ArrayList balla = new ArrayList();
    boolean[] plotFlow = {false, false, true, false};
    boolean[] light_3D = {false, false, true, false};
    private int[] Indexs;
    private float campo = 1.0f;
    private boolean FlowError = false;
    ArrayList VoroPPData = new ArrayList();
    boolean logaritmic_scale = false;
    boolean use_multiProcessors = true;
    boolean axis3dvisible = true;
    boolean boundVisible3D = true; // bound (box around the blocks) in the 3D windows, saved in the .ini file
    boolean isoVisible3D = true; // isosurfaces in the 3D windows (check box of the Option window), not saved
    boolean slicesVisible3D = true; // slice planes in the 3D windows, not saved
    boolean axisCoordVisible = true; // axes with coordinates (ParaView-like), saved in the .ini file
    int MultiSelectionLevel = 2;
    Font ScaleFont = new Font("SansSerif", Font.PLAIN, 16);
    String FormatDouble = "%8.3f";
    boolean mesh_file_is_loaded = false;
    int eleme_lenght = 5;//DEFAULT TOUGH2 value. IF MOMOP(2)>5 then eleme_lenght=MOMOP(2)
    int scale_color_orientation = 0;//0:growth from bottom to top; 1:from top to bottom
    Color3f bgColor = new Color3f(1, 1, 1);
    Vector3f lDir1 = new Vector3f(-2.0f, -1.0f, -1.0f);
    Vector3f lDir2 = new Vector3f(0.0f, 0.0f, -1.0f);
    Vector3f lDir3 = new Vector3f(2.0f, 1.0f, +1.0f);
    ArrayList conneArrayList;
    ArrayList tough2viewerdatfile;
    String tough2viewer_dat_file_name = "";
    int Normalize_FLOW_by_connection_surface=0;
    ArrayList ColorScaleGlobal=new ArrayList();
    String MonitoringFileLINEQFolder = null;
    // last folder used to open files, per kind of model (BOAST, STRUCTURED, VORONOI, MODFLOW): saved in the .ini file
    java.util.Map<String, String> lastFolders = new java.util.HashMap<String, String>();
    /** Settings of the Multiple simulations window, saved in the .ini file as lines "MultiSim_KEY=value" (line breaks written as \\n). */
    java.util.Map<String, String> multiSimSettings = new java.util.LinkedHashMap<String, String>();
    String GeoStatToolSGSIMFolder=null;
    String GeoStatToolTBSIMFolder=null;
    GlobalVariables() {
        //constructor

    }

    /**
     *
     * @param value
     */
    void set_VectorFlowLenght(Float value) {
        VectorFlowLenght = value;
    }

    float get_VectorFlowLenght() {
        return VectorFlowLenght;
    }

    void set_logaritmicscale(boolean value) {
        logaritmic_scale = value;
    }

    boolean get_logaritmicscale() {
        return logaritmic_scale;
    }

    void ScientificNotationAxis(XYPlot plot) {
        NumberAxis XAxis = (NumberAxis) plot.getDomainAxis();

        NumberFormat inFormatX = new DecimalFormat(SciNotX[SciNotIndexX]);
        if (UseScientificNotationX) {
            XAxis.setNumberFormatOverride(inFormatX);
        }
        NumberAxis YAxis = (NumberAxis) plot.getRangeAxis();
        NumberFormat inFormatY = new DecimalFormat(SciNotY[SciNotIndexY]);
        if (UseScientificNotationY) {
            YAxis.setNumberFormatOverride(inFormatY);
        }

        NumberAxis Y2Axis = (NumberAxis) plot.getRangeAxis(1);

        if (Y2Axis != null) {

            if (UseScientificNotationY) {
                Y2Axis.setNumberFormatOverride(inFormatY);
            }
        }
    }

    ArrayList get_Balla() {
        return balla;
    }

    void set_SciNotX(int value) {
        SciNotIndexX = value;
    }

    void set_SciNotY(int value) {
        SciNotIndexY = value;
    }

    void set_UseScientificNotationX(boolean value) {
        UseScientificNotationX = value;
    }

    void set_UseScientificNotationY(boolean value) {
        UseScientificNotationY = value;
    }

    void set_normalizeVector(boolean value) {
        normalizeVector = value;
    }

    void set_exp_factor_estimation(double value) {
        exp_factor_estimation = value;
    }

    double get_exp_factor_estimation() {
        return exp_factor_estimation;
    }

    boolean get_normalizeVector() {
        return normalizeVector;
    }

    String[] get_ScientificNotationX() {
        return SciNotX;
    }

    String[] get_ScientificNotationY() {
        return SciNotY;
    }

    int[] get_position_ix_iy_iz(int i_b) {
        int[] pos = new int[3];
        int nxz = nx * nz;
        int ix = (int) ((i_b) / nxz);
        int iy = (int) ((i_b - (ix) * nxz) / nz);
        int iz = i_b - (ix) * nxz - (iy) * nz;
        pos[0] = ix;
        pos[1] = iy;
        pos[2] = iz;
        return pos;
    }

    double get_ShrinkFactor() {
        return contrazione;
    }

    double get_Zfactor() {
        return Zfactor;
    }

    float get_Campo() {
        return campo;
    }

    void set_Campo(float value) {
        campo = value;
    }

    void set_ContrazioneFactor(double value) {
        contrazione = value;
    }

    void set_Zfactor(double value) {
        Zfactor = value;
    }

    void set_hideoutofrange(boolean value) {
        hideoutofrange = value;
    }

    boolean get_hideoutofrange() {
        return hideoutofrange;
    }

    boolean get_useMoreRealisticColor() {
        return useMoreRealisticColor;
    }

    void addShape(ArrayList newshape) {
        shapes.add(newshape);
    }

    void addShapesSurface(GraphData newSurfaceshape) {
        shapesSurface.add(newSurfaceshape);
    }

    ArrayList get_shapes() {
        return shapes;
    }

    ArrayList get_ShapesSurface() {
        return shapesSurface;
    }

    void addShapeColor(float r, float g, float b) {
        Color3f newvalue = new Color3f(r, g, b);
        shapesColor.add(newvalue);
    }

    void addShapesFileName(String newvalue) {

        shapesFileName.add(newvalue);
    }

    void addPolyShapeVisible(boolean value) {
        PolyShapesVisible.add(value);
    }

    void addSurfaceShapeVisible(boolean value) {
        SurfaceShapesVisible.add(value);
    }

    void addSurfaceShapeVisiblePLY(boolean value) {
        SurfaceShapesVisiblePLY.add(value);
    }

    void set_ColorPolyShape(int index, float r, float g, float b) {
        Color3f c = new Color3f(r, g, b);
        shapesColor.set(index, c);
    }

    void set_ColorPolyShape2(int index, float r, float g, float b) {
        Color3f c = new Color3f(r, g, b);
        SurfaceData a = (SurfaceData) Surfaces_Data.get(index);
        a.set_shape_color3f(c);
        Surfaces_Data.set(index, a);
    }

    Color3f[] get_ShapesColor() {
        Color3f[] color3fShape = new Color3f[shapesColor.size()];
        for (int j = 0; j < shapesColor.size(); j++) {
            color3fShape[j] = new Color3f();
            color3fShape[j] = (Color3f) shapesColor.get(j);
        }
        return color3fShape;
    }

    Color3f[] get_ShapesColor2() {
        Color3f[] color3fShape = new Color3f[Surfaces_Data.size()];

        for (int j = 0; j < Surfaces_Data.size(); j++) {
            SurfaceData a = (SurfaceData) Surfaces_Data.get(j);
            color3fShape[j] = a.get_shape_color3f();
        }
        return color3fShape;
    }

    String[] get_shapeFileNames() {
        String[] nameShape = new String[shapesFileName.size()];
        for (int j = 0; j < shapesFileName.size(); j++) {
            nameShape[j] = new String();
            nameShape[j] = (String) shapesFileName.get(j);
        }
        return nameShape;
    }

    String[] get_shapeFileNames2() {

        String[] nameShape = new String[Surfaces_Data.size()];
        for (int j = 0; j < Surfaces_Data.size(); j++) {
            SurfaceData a = (SurfaceData) Surfaces_Data.get(j);
            nameShape[j] = a.get_file_name();
        }
        return nameShape;
    }

    boolean[] get_PolyShapesVisible() {
        boolean[] VisibleShape = new boolean[PolyShapesVisible.size()];
        for (int j = 0; j < PolyShapesVisible.size(); j++) {
            // PolyShapesVisible[j]=new boolean();
            VisibleShape[j] = Boolean.valueOf(PolyShapesVisible.get(j).toString());
        }
        return VisibleShape;
    }

    boolean[] get_PolyShapesVisible2() {
        boolean[] VisibleShape = new boolean[Surfaces_Data.size()];
        for (int j = 0; j < Surfaces_Data.size(); j++) {
            // PolyShapesVisible[j]=new boolean();
            SurfaceData a = (SurfaceData) Surfaces_Data.get(j);
            VisibleShape[j] = a.isPolyVisible();
        }
        return VisibleShape;
    }

    double ComputeZ_surface(int index, double x, double y, double z) {
        double z_estimated = -1.0E20;
        SurfaceData S = (SurfaceData) Surfaces_Data.get(index);
        if (S.get_type() == 0) {
            z_estimated = estimated_z_surface(S.get_GraphData(), x, y, z);
        } else if (S.get_type() == 1) {
            z_estimated = estimated_z_surface(S.get_PLYParser(), x, y, z);
        }
        return z_estimated;
    }

    double estimated_z_surface(PLYParser mySurface, double x, double y, double z) {
        double z_estimated = -1.0E20;
        Point3d P = new Point3d(x, y, z);
        List ply_coord_vector3D = mySurface.getVertices();
        int n_vertex_of_ply = ply_coord_vector3D.size();
        Point3d[] vertex3d = new Point3d[n_vertex_of_ply];
        for (int i = 0; i < n_vertex_of_ply; i++) {
            Vector3D tmp = (Vector3D) ply_coord_vector3D.get(i);
            vertex3d[i] = new Point3d(tmp.getX(), tmp.getY(), tmp.getZ());
        }
        List ply_face_indices = mySurface.getFaces();
        int n_of_faces = ply_face_indices.size();
        for (int i = 0; i < n_of_faces; i++) {
            int[] tmp = (int[]) ply_face_indices.get(i);
            if (tmp.length != 3) {
                //warning, we handle just triangulate faces
            }
            Point3d[] verts = new Point3d[3];
            for (int j = 0; j < tmp.length; j++) {

                verts[j] = vertex3d[tmp[j]];
            }
            double[] lambda = barycentric_coordinate(P, verts);
            boolean is_inside = true;
            for (int i_l = 0; i_l < 3; i_l++) {
                if (lambda[i_l] < 0 || lambda[i_l] > 1.0) {
                    is_inside = false;
                }
            }
            if (is_inside) {
                z_estimated = verts[0].z * lambda[0] + verts[1].z * lambda[1] + verts[2].z * lambda[2];
                return z_estimated;
            }

        }
        return z_estimated;
    }

    double[] barycentric_coordinate(Point3d P, Point3d[] verts) {
        double[] lambda = new double[3];
        double num1 = (verts[1].y - verts[2].y) * (P.x - verts[2].x) + (verts[2].x - verts[1].x) * (P.y - verts[2].y);
        double den = (verts[1].y - verts[2].y) * (verts[0].x - verts[2].x) + (verts[2].x - verts[1].x) * (verts[0].y - verts[2].y);
        double num2 = (verts[2].y - verts[0].y) * (P.x - verts[2].x) + (verts[0].x - verts[2].x) * (P.y - verts[2].y);
        if (den != 0.0) {
            lambda[0] = num1 / den;
            lambda[1] = num2 / den;
            lambda[2] = 1.0 - lambda[0] - lambda[1];
        } else {
            lambda[0] = -1.0;
            lambda[1] = -1.0;
            lambda[2] = -1.0;
        }

        return lambda;
    }

    double estimated_z_surface(GraphData mySurface, double x, double y, double z) {

        double z_estimated = -1.0E20;
        if (x <= mySurface.get_X_Max() && x >= mySurface.get_X_Min() && y <= mySurface.get_Y_Max() && y >= mySurface.get_Y_Min()) {

            double[][] z_data = mySurface.getData();
            double x_rel = x - mySurface.get_X_Min();
            double y_rel = y - mySurface.get_Y_Min();
            double dx = (mySurface.get_X_Max() - mySurface.get_X_Min()) / (mySurface.nx - 1);
            double dy = (mySurface.get_Y_Max() - mySurface.get_Y_Min()) / (mySurface.ny - 1);
            int i_x = (int) ((x_rel) / dx);
            int i_y = (int) ((y_rel) / dy);
            double z00 = z_data[i_y][i_x];
            double z10 = z_data[i_y][i_x + 1];
            double z11 = z_data[i_y + 1][i_x + 1];
            double z01 = z_data[i_y + 1][i_x];
            if (z00 == -1.0e20 || z10 == -1.0e20 || z11 == -1.0e20 || z01 == -1.0e20) {
                return z_estimated;
            }

            double z_x_top;
            double z_x_bot;
            if (i_x == mySurface.nx) {
                z_x_top = z11;
                z_x_bot = z10;
            } else {
                z_x_top = ((i_x + 1) * dx - x_rel) / (dx) * z01 + (x_rel - i_x * dx) / (dx) * z11;
                z_x_bot = ((i_x + 1) * dx - x_rel) / (dx) * z00 + (x_rel - i_x * dx) / (dx) * z10;
            }

            z_estimated = ((i_y + 1) * dy - y_rel) / (dy) * z_x_top + (y_rel - i_y * dy) / (dy) * z_x_bot;

        }

        return z_estimated;

    }

    void set_PolyShapesVisible(int index, boolean newvalue) {
        PolyShapesVisible.set(index, newvalue);
    }

    void set_PolyShapesVisible2(int index, boolean newvalue) {
        SurfaceData i_s = (SurfaceData) Surfaces_Data.get(index);
        i_s.set_isPolyVisible(newvalue);
        Surfaces_Data.set(index, i_s);
    }

    boolean[] get_SurfaceShapesVisible2() {
        boolean[] VisibleShape = new boolean[Surfaces_Data.size()];
        for (int j = 0; j < Surfaces_Data.size(); j++) {
            // PolyShapesVisible[j]=new boolean();
            SurfaceData a = (SurfaceData) Surfaces_Data.get(j);
            VisibleShape[j] = a.isSurfaceVisible();
        }
        return VisibleShape;
    }

    boolean[] get_SurfaceShapesVisible() {
        boolean[] VisibleShape = new boolean[SurfaceShapesVisible.size()];
        for (int j = 0; j < SurfaceShapesVisible.size(); j++) {
            // PolyShapesVisible[j]=new boolean();
            VisibleShape[j] = Boolean.valueOf(SurfaceShapesVisible.get(j).toString());
        }
        return VisibleShape;
    }

    boolean[] get_SurfaceShapesVisiblePLY() {
        boolean[] VisibleShapePLY = new boolean[SurfaceShapesVisiblePLY.size()];
        for (int j = 0; j < SurfaceShapesVisiblePLY.size(); j++) {
            // PolyShapesVisible[j]=new boolean();
            VisibleShapePLY[j] = Boolean.valueOf(SurfaceShapesVisiblePLY.get(j).toString());
        }
        return VisibleShapePLY;
    }

    void set_SurfaceShapesVisible(int index, boolean newvalue) {
        SurfaceShapesVisible.set(index, newvalue);
    }

    void set_SurfaceShapesVisible2(int index, boolean newvalue) {
        SurfaceData i_s = (SurfaceData) Surfaces_Data.get(index);
        i_s.set_isSurfaceVisible(newvalue);
        Surfaces_Data.set(index, i_s);
    }

    void set_SurfaceShapesVisiblePLY(int index, boolean newvalue) {
        SurfaceShapesVisiblePLY.set(index, newvalue);

    }

    void set_SurfaceShapesVisiblePLY2(int index, boolean newvalue) {
        SurfaceData i_s = (SurfaceData) Surfaces_Data.get(index);
        i_s.set_isPolyVisible(newvalue);
        Surfaces_Data.set(index, i_s);

    }

    int get_nx() {
        return nx;
    }

    int get_selectedIndex() {
        return selectedindex;
    }

    int get_ny() {
        return ny;
    }

    int get_nz() {
        return nz;
    }

    int get_number_of_flux_variables() {
        return number_of_flow_variables;
    }

    int get_nxy() {
        return nxy;
    }

    int get_nxyz() {
        return nxyz;
    }

    int get_actualVariableToPlot() {
        return actualVariableToPlot;
    }

    int get_actualFluxToPlot() {
        return actualFluxToPlot;
    }

    int get_actualTimeToPlot() {
        return actualTimeToPlot;
    }

    float get_actualZToPlot() {
        return actuaZToPlot;
    }

    /**
     * Real extent of the model measured on the block faces (not on the block centres):
     * xmin, xmax, ymin, ymax, zmin, zmax. The first one is the centre of the first block
     * minus its half size, the last one the centre of the last block plus its half size.
     * Models without block sizes (and the Voronoi grids) fall back on the block centres.
     */
    double[] get_blockExtent() {
        double[] e = {xmin, xmax, ymin, ymax, zmin, zmax};
        try {
            if (ID_grid_type >= 2 || DimBlockX_Left == null || DimBlockX_Right == null
                    || DimBlockY_Front == null || DimBlockY_Back == null
                    || DimBlockZ_Bottom == null || DimBlockZ_Top == null) {
                return e;
            }
            int n = Math.min(nxyz, DimBlockX_Left.length);
            if (n <= 0) {
                return e;
            }
            // same rule as GetRegularGeometryBox: 1D and 2D models get a thickness in the missing directions
            fillThinDimensions();
            float dxmax = 0, dymax = 0, dzmax = 0;
            for (int i = 0; i < n; i++) {
                dxmax = Math.max(dxmax, DimBlockX_Left[i] + DimBlockX_Right[i]);
                dymax = Math.max(dymax, DimBlockY_Front[i] + DimBlockY_Back[i]);
                dzmax = Math.max(dzmax, DimBlockZ_Bottom[i] + DimBlockZ_Top[i]);
            }
            double dimension_max = Math.max(xmax - xmin, Math.max(ymax - ymin, zmax - zmin));
            boolean thin = gridType != null && gridType.length() <= 2;
            double fx = (thin && dxmax == 0) ? dimension_max / 20.0 : -1;
            double fy = (thin && dymax == 0) ? dimension_max / 20.0 : -1;
            double fz = (thin && dzmax == 0) ? dimension_max / 20.0 : -1;
            double x0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE;
            double y0 = Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
            double z0 = Double.MAX_VALUE, z1 = -Double.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                double xo = get_Xo(i), yo = get_Yo(i), zo = get_Zo(i);
                x0 = Math.min(x0, xo - (fx >= 0 ? fx : DimBlockX_Left[i]));
                x1 = Math.max(x1, xo + (fx >= 0 ? fx : DimBlockX_Right[i]));
                y0 = Math.min(y0, yo - (fy >= 0 ? fy : DimBlockY_Front[i]));
                y1 = Math.max(y1, yo + (fy >= 0 ? fy : DimBlockY_Back[i]));
                z0 = Math.min(z0, zo - (fz >= 0 ? fz : DimBlockZ_Bottom[i]));
                z1 = Math.max(z1, zo + (fz >= 0 ? fz : DimBlockZ_Top[i]));
            }
            // never smaller than the centres
            e[0] = Math.min(xmin, x0);
            e[1] = Math.max(xmax, x1);
            e[2] = Math.min(ymin, y0);
            e[3] = Math.max(ymax, y1);
            e[4] = Math.min(zmin, z0);
            e[5] = Math.max(zmax, z1);
        } catch (RuntimeException ex) {
            return new double[]{xmin, xmax, ymin, ymax, zmin, zmax};
        }
        return e;
    }

    double get_xmin() {
        return xmin;
    }

    double get_ymin() {
        return ymin;
    }

    double get_zmin() {
        return zmin;
    }

    double get_xmax() {
        return xmax;
    }

    double get_ymax() {
        return ymax;
    }

    double get_zmax() {
        return zmax;
    }

    float get_ROI_xmin() {
        return ROI_xmin;
    }

    float get_ROI_ymin() {
        return ROI_ymin;
    }

    float get_ROI_zmin() {
        return ROI_zmin;
    }

    float get_ROI_xmax() {
        return ROI_xmax;
    }

    float get_ROI_ymax() {
        return ROI_ymax;
    }

    float get_ROI_zmax() {
        return ROI_zmax;
    }

    float get_HideROI_xmin() {
        return HideROI_xmin;
    }

    float get_HideROI_ymin() {
        return HideROI_ymin;
    }

    float get_HideROI_zmin() {
        return HideROI_zmin;
    }

    float get_HideROI_xmax() {
        return HideROI_xmax;
    }

    float get_HideROI_ymax() {
        return HideROI_ymax;
    }

    float get_HideROI_zmax() {
        return HideROI_zmax;
    }

    boolean get_useHideROI() {
        return useHideROI;
    }

    boolean get_voronoi() {
        return voronoi;
    }

    double get_Xo(int index) {
        return Xo[index];
    }

    float get_DimBlockX_Left(int index) {
        return DimBlockX_Left[index];
    }

    float get_DimBlockY_Front(int index) {
        return DimBlockY_Front[index];
    }

    float get_DimBlockZ_Bottom(int index) {
        return DimBlockZ_Bottom[index];
    }

    float get_DimBlockX_Right(int index) {
        return DimBlockX_Right[index];
    }

    float get_DimBlockY_Back(int index) {
        return DimBlockY_Back[index];
    }

    float get_DimBlockZ_Top(int index) {
        return DimBlockZ_Top[index];
    }

    double get_Yo(int index) {
        return Yo[index];
    }

    float get_deltaZGV() {
        return deltaZGV;
    }

    int get_TimeSteps() {
        return TimeSteps;
    }

    int get_n_connections() {
        return n_connections;
    }

    int get_number_of_variables() {
        return number_of_variables;
    }

    float get_Times(int index) {
        return Times[index];
    }

    double get_Zo(int index) {
        return Zo[index];
    }

    double get_BlockVolume(int index) {
        return BlockVolume[index];
    }

    void set_BlockVolume(int index, double vol) {
        BlockVolume[index] = vol;
    }

    float get_ThicknessLayer(int index) {
        return ThicknessBlock[index];
    }

    double get_globalStatistics(int index1, int index2) {
        return globalStatistics[index1][index2];
    }

    double get_GlobalScale(int index1, int index2) {
        return GlobalScale[index1][index2];
    }

    ArrayList get_rocknames() {
        return rocksnames;
    }

    void set_useMoreRealisticColor(boolean value) {
        useMoreRealisticColor = value;
    }

    void set_GlobalScale(int index1, int index2, float value) {
        GlobalScale[index1][index2] = value;
    }

    /**
     * The working path is always the FOLDER of the model, with a final separator. Some windows pass the path of a file
     * (the mesh file has no extension, so the folder cannot be found from the name): in that case the folder that contains the file is used.
     */
    void set_WorkingPath(String value) {
        WorkingPath = folderOf(value);
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (Tough2Viewer.tough2viewerGUI != null) {
                    Tough2Viewer.tough2viewerGUI.updateToughMenu();
                }
            }
        });
    }

    static String folderOf(String value) {
        if (value == null || value.trim().isEmpty()) {
            return value;
        }
        try {
            File f = new File(value);
            if (f.isFile()) {
                File parent = f.getAbsoluteFile().getParentFile();
                if (parent != null) {
                    String s = parent.getPath();
                    return s.endsWith(File.separator) ? s : s + File.separator;
                }
            }
        } catch (SecurityException e) {
            //the value is kept as it is
        }
        return value;
    }

    void addGener(String blockName) {
        Gener.add(blockName);
    }

    void set_Kper(boolean value) {
        KperActivate = value;
    }

    boolean get_dataLoaded() {
        return dataLoaded;
    }

    String get_BlockName(int BlockIndex) {
        return BlockNames[BlockIndex];
    }

    int get_RockType(int BlockIndex) {
        return RockType[BlockIndex];
    }

    boolean get_Kper() {
        return KperActivate;
    }

    public String get_WorkingPath() {
        return WorkingPath;
    }

    String get_RockType_name(int index) {
        String name = (String) rocksnames.get(index);
        return name;
    }

    String[] get_RockType_name_str() {
        String[] name = new String[rocksnames.size()];
        for (int i = 0; i < rocksnames.size(); i++) {
            name[i] = (String) rocksnames.get(i);
        }
        return name;
    }

    String get_variables_name(int Index) {
        return variables_name_eos[Index];
    }

    String get_variables_unit(int Index) {
        return variables_unit_eos[Index];
    }

    void set_variables_UM(String[] value) {
        variables_unit_eos = value;
    }

    void set_variables_UMFLOW(String[] value) {
        FLOW_variables_unit_eos = value;
    }

    void set_variables_FLOW(String[] value) {
        FLOW_name_eos = value;
        number_of_flow_variables = FLOW_name_eos.length;
    }

    float min(float x, float y) {
        if (x <= y) {
            return x;
        } else {
            return y;
        }
    }
    double min(double x, double y) {
        if (x <= y) {
            return x;
        } else {
            return y;
        }
    }
    float max(float x, float y) {
        if (x >= y) {
            return x;
        } else {
            return y;
        }
    }
double max(double x, double y) {
        if (x >= y) {
            return x;
        } else {
            return y;
        }
    }
    int min(int x, int y) {
        if (x <= y) {
            return x;
        } else {
            return y;
        }
    }

    int max(int x, int y) {
        if (x >= y) {
            return x;
        } else {
            return y;
        }
    }

    String get_DataFileName() {
        return DataFileName;
    }

    String get_InconFileName() {
        return InconFileName;
    }

    String get_DataFilePath() {
        return DataFilePath;
    }

    String get_SegmtFileName() {
        return SegmtFileName;
    }

    ArrayList[] GetvoronoiGeometryBox() {
        return voronoiGeometryBox;
    }

    String getGridType() {
        String uno = "";
        String due = "";
        String tre = "";
        int d = 0;
        if (xmax - xmin > 0) {
            uno = "x";
            d++;
        }
        if (ymax - ymin > 0) {
            due = "y";
            d++;
        }
        if (zmax - zmin > 0) {
            tre = "z";
            d++;
        }
        if (d == 0) {
            gridType = "";
        } else {
            gridType = uno + due + tre;
        }

        return gridType;
    }

    /**
     * 2D models ("xy", "xz" or "yz") have no size in the missing direction. It is calculated from the volume of the blocks
     * (volume / area of the block in the plane), so it is the real thickness of the model. The blocks without a usable volume
     * (boundary blocks, with a huge or zero volume) get the median of the others. When the size is already known, or there is no
     * volume, nothing is changed (the display falls back on an arbitrary thickness).
     */
    void fillThinDimensions() {
        String gt = getGridType();
        if (gt == null || gt.length() != 2 || BlockVolume == null || nxyz <= 0 || DimBlockX_Left == null || DimBlockX_Right == null
                || DimBlockY_Front == null || DimBlockY_Back == null || DimBlockZ_Bottom == null || DimBlockZ_Top == null) {
            return;
        }
        int axis = !gt.contains("x") ? 0 : (!gt.contains("y") ? 1 : 2);
        float[] lo = axis == 0 ? DimBlockX_Left : (axis == 1 ? DimBlockY_Front : DimBlockZ_Bottom);
        float[] hi = axis == 0 ? DimBlockX_Right : (axis == 1 ? DimBlockY_Back : DimBlockZ_Top);
        float[] aLo = axis == 0 ? DimBlockY_Front : DimBlockX_Left;
        float[] aHi = axis == 0 ? DimBlockY_Back : DimBlockX_Right;
        float[] bLo = axis == 2 ? DimBlockY_Front : DimBlockZ_Bottom;
        float[] bHi = axis == 2 ? DimBlockY_Back : DimBlockZ_Top;
        int n = Math.min(nxyz, Math.min(BlockVolume.length, Math.min(lo.length, Math.min(aLo.length, bLo.length))));
        for (int i = 0; i < n; i++) {
            if (lo[i] + hi[i] != 0) {
                return;//the size is defined
            }
        }
        double[] h = new double[n];
        ArrayList<Double> good = new ArrayList<Double>();
        for (int i = 0; i < n; i++) {
            double l1 = aLo[i] + aHi[i];
            double l2 = bLo[i] + bHi[i];
            if (BlockVolume[i] > 0 && BlockVolume[i] < 1.0e20 && l1 > 0 && l2 > 0) {
                h[i] = BlockVolume[i] / (l1 * l2);
                good.add(h[i]);
            }
        }
        if (good.isEmpty()) {
            return;
        }
        java.util.Collections.sort(good);
        double median = good.get(good.size() / 2);
        for (int i = 0; i < n; i++) {
            double t = h[i] > 0 ? h[i] : median;
            lo[i] = (float) (t / 2.0);
            hi[i] = (float) (t / 2.0);
        }
    }

    ArrayList[] GetRegularGeometryBox() {

        fillThinDimensions();
        voronoiGeometryBox = new ArrayList[nxyz];

        //preliminary check.
        //if one dimension is zero, then we set it to the max/10 of the others....
        float dxmax = 0;
        float dymax = 0;
        float dzmax = 0;

        for (int i = 0; i < nxyz; i++) {
            dxmax = max(dxmax, DimBlockX_Left[i] + DimBlockX_Right[i]);
            dymax = max(dymax, DimBlockY_Front[i] + DimBlockY_Back[i]);
            dzmax = max(dzmax, DimBlockZ_Bottom[i] + DimBlockZ_Top[i]);
        }
        float dimension_max = (float)max(xmax - xmin, ymax - ymin);
        dimension_max = (float)max(dimension_max, zmax - zmin);

        for (int i = 0; i < nxyz; i++) {
            voronoiGeometryBox[i] = new ArrayList();
            double x = get_Xo(i);
            double y = get_Yo(i);
            Point2d vertice = new Point2d(x, y);
            voronoiGeometryBox[i].add(vertice);
            //1
            float dimx_l = DimBlockX_Left[i];
            float dimx_r = DimBlockX_Right[i];
            float dimy_f = DimBlockY_Front[i];
            float dimy_b = DimBlockY_Back[i];
            //This series of instructions enables the creation of a third dimension that does not exist for 2D and 1D models
            if (gridType.length() == 1)//1D case only
            {
                if (dxmax == 0) {
                    dimx_l = dimension_max / 20.0f;
                    dimx_r = dimx_l;
                }
                if (dymax == 0) {
                    dimy_f = dimension_max / 20.0f;
                    dimy_b = dimension_max / 20.0f;
                }
                if (dzmax == 0) {
                    DimBlockZ_Bottom[i] = dimension_max / 20.0f;
                    DimBlockZ_Top[i] = dimension_max / 20.0f;
                }
            }
            if (gridType.length() == 2)// 2D case
            {
                if (dxmax == 0) {
                    dimx_l = dimension_max / 20.0f;
                    dimx_r = dimx_l;
                }
                if (dymax == 0) {
                    dimy_f = dimension_max / 20.0f;
                    dimy_b = dimension_max / 20.0f;
                }
                if (dzmax == 0) {
                    DimBlockZ_Bottom[i] = dimension_max / 20.0f;
                    DimBlockZ_Top[i] = dimension_max / 20.0f;
                }
            }
            x = get_Xo(i) - dimx_l;
            y = get_Yo(i) - dimy_f;
            vertice = new Point2d(x, y);
            voronoiGeometryBox[i].add(vertice);
            //2
            x = get_Xo(i) + dimx_r;
            y = get_Yo(i) - dimy_f;
            vertice = new Point2d(x, y);
            voronoiGeometryBox[i].add(vertice);
            //3
            x = get_Xo(i) + dimx_r;
            y = get_Yo(i) + dimy_b;
            vertice = new Point2d(x, y);
            voronoiGeometryBox[i].add(vertice);
            //4
            x = get_Xo(i) - dimx_l;
            y = get_Yo(i) + dimy_b;
            vertice = new Point2d(x, y);
            voronoiGeometryBox[i].add(vertice);
        }
        return voronoiGeometryBox;
    }

    String get_InFileName() {
        return InFileName;
    }

    void set_BlockName(String BlockName, int BlockIndex) {
        BlockNames[BlockIndex] = BlockName;
    }

    void set_DataFileName(String Value) {
        DataFileName = Value;
    }

    void set_InconFileName(String Value) {
        InconFileName = Value;
    }

    void set_DataFilePath(String Value) {
        DataFilePath = Value;
    }

    void set_SegmtFileName(String Value) {
        SegmtFileName = Value;
    }

    void set_InFileName(String Value) {
        InFileName = Value;
    }

    void set_voronoi(boolean Value) {
        voronoi = Value;
    }

    void set_Zo(double value, int index) {
        Zo[index] = value;
    }

    void set_ThicknessLayer(int index, float value) {
        ThicknessBlock[index] = value;
    }

    void set_selectedindex(int value) {
        selectedindex = value;
    }

    void set_Times(int index, float value) {
        Times[index] = value;
    }

    void set_n_connections(int value) {
        n_connections = value;
    }

    void set_xmin(double value) {
        xmin = value;
    }

    void set_ymin(double value) {
        ymin = value;
    }

    void set_zmin(double value) {
        zmin = value;
    }

    void set_xmax(double value) {
        xmax = value;
    }

    void set_ymax(double value) {
        ymax = value;
    }

    void set_zmax(double value) {
        zmax = value;
    }

    void set_ROI_xmin(float value) {
        ROI_xmin = value;
    }

    void set_ROI_ymin(float value) {
        ROI_ymin = value;
    }

    void set_ROI_zmin(float value) {
        ROI_zmin = value;
    }

    void set_ROI_xmax(float value) {
        ROI_xmax = value;
    }

    void set_ROI_ymax(float value) {
        ROI_ymax = value;
    }

    void set_ROI_zmax(float value) {
        ROI_zmax = value;
    }

    void set_HideROI_xmin(float value) {
        HideROI_xmin = value;
    }

    void set_HideROI_ymin(float value) {
        HideROI_ymin = value;
    }

    void set_HideROI_zmin(float value) {
        HideROI_zmin = value;
    }

    void set_HideROI_xmax(float value) {
        HideROI_xmax = value;
    }

    void set_HideROI_ymax(float value) {
        HideROI_ymax = value;
    }

    void set_HideROI_zmax(float value) {
        HideROI_zmax = value;
    }

    void set_UseHideROI(boolean value) {
        useHideROI = value;
    }

    void set_INIT_ROI() {
        ROI_xmin = (float)xmin;
        ROI_ymin = (float)ymin;
        ROI_zmin = (float)zmin;
        ROI_xmax = (float)xmax;
        ROI_ymax = (float)ymax;
        ROI_zmax = (float)zmax;
    }

    void set_default_HideROI() {
        HideROI_xmin = (float)xmin;
        HideROI_ymin = (float)ymin;
        HideROI_zmin = (float)(zmin + zmax) / 2;
        HideROI_xmax = (float)(xmax + xmin) / 2;
        HideROI_ymax = (float)(ymin + ymax) / 2;
        HideROI_zmax = (float)zmax;
    }

    void set_Xo(double value, int index) {
        Xo[index] = value;
    }

    void set_DimBlockX_Left(float value, int index) {
        DimBlockX_Left[index] = value;
    }

    void set_DimBlockY_Front(float value, int index) {
        DimBlockY_Front[index] = value;
    }

    void set_DimBlockZ_Bottom(float value, int index) {
        DimBlockZ_Bottom[index] = value;
    }

    void set_DimBlockX_Right(float value, int index) {
        DimBlockX_Right[index] = value;
    }

    void set_DimBlockY_Back(float value, int index) {
        DimBlockY_Back[index] = value;
    }

    void set_DimBlockZ_Top(float value, int index) {
        DimBlockZ_Top[index] = value;
    }

    void set_Yo(double value, int index) {
        Yo[index] = value;
    }

    void set_nx(int value) {
        nx = value;
    }

    void set_number_of_flux_variables(int value) {
        number_of_flow_variables = value;
    }

    void set_ConnectionBlocks(int value1, int value2, int value3) {
        ConnectionBlocks[value1][0] = value2;
        ConnectionBlocks[value1][1] = value3;
    }

    int[][] get_ConnectionBlocks() {
        return ConnectionBlocks;
    }

    int[][] get_ConnectionTable() {
        return ConnectionTable;
    }

    void set_actualVariableToPlot(int value) {
        actualVariableToPlot = value;
    }

    void set_actualFluxToPlot(int value) {
        actualFluxToPlot = value;
    }

    void set_actualTimeToPlot(int value) {
        actualTimeToPlot = value;
    }

    void set_actualLayerToPlot(int value) {
        actuaZToPlot = value;
    }

    void set_eos_number(int value) {

    }

    private boolean checkDuplicateNames(String[] values) {
        for (int i = 0; i < values.length - 1; i++) {
            for (int j = i + 1; j < values.length; j++) {
                if (values[i].contentEquals(values[j])) {
                    return true;
                }
            }
        }
        return false;
    }

    void set_VariableNames(String[] values) {

        if (checkDuplicateNames(values)) {
            for (int i = 0; i < values.length; i++) {
                values[i] = Integer.toString(i) + "_" + values[i];
            }
        }

        variables_name_eos = values;
        number_of_variables = variables_name_eos.length;
        variableGroup = null;//a new set of variables: every variable belongs to the first group
    }

    // ------------------------------------------------------------------ groups of variables
    /** Names of the groups of variables, the items of the "Block Appearance" combo box of the 3D windows (the first is the default group). */
    public static final String[] VARIABLE_GROUPS = {"Variable", "GENER", "GOFT", "Fixed state", "Fixed flow"};
    /** Group of every variable (index of VARIABLE_GROUPS); null if all the variables are in the first group. */
    int[] variableGroup = null;

    /** A variable to be added to the model: one value for every block (the same for all the time steps). */
    static final class NewVariable {

        final String name;
        final String unit;
        final double[] values;
        final int group;

        NewVariable(String name, String unit, double[] values, int group) {
            this.name = name;
            this.unit = unit;
            this.values = values;
            this.group = group;
        }
    }

    int groupOfVariable(int index) {
        return variableGroup != null && index >= 0 && index < variableGroup.length ? variableGroup[index] : 0;
    }

    /** Indices of the variables of a group (all the variables if the groups are not used). */
    int[] getVariableIndicesOfGroup(int group) {
        int n = Math.max(number_of_variables, 0);
        int c = 0;
        for (int i = 0; i < n; i++) {
            if (groupOfVariable(i) == group) {
                c++;
            }
        }
        int[] r = new int[c];
        c = 0;
        for (int i = 0; i < n; i++) {
            if (groupOfVariable(i) == group) {
                r[c++] = i;
            }
        }
        return r;
    }

    String[] getVariableNamesOfGroup(int group) {
        int[] idx = getVariableIndicesOfGroup(group);
        String[] r = new String[idx.length];
        for (int i = 0; i < idx.length; i++) {
            r[i] = variables_name_eos[idx[i]];
        }
        return r;
    }

    boolean hasVariableGroup(int group) {
        return group > 0 && getVariableIndicesOfGroup(group).length > 0;
    }

    /** Index of the variable with this name, or -1. */
    int indexOfVariableName(String name) {
        if (name == null || variables_name_eos == null) {
            return -1;
        }
        for (int i = 0; i < variables_name_eos.length; i++) {
            if (name.equals(variables_name_eos[i])) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Adds variables to the model (the values are the same for every time step). The variables of the model that are
     * already there are kept. Returns false if there is no model with data or the variables cannot be added.
     */
    boolean appendVariables(java.util.List<NewVariable> add) {
        if (add == null || add.isEmpty() || dataArray == null || dataArray.length == 0 || dataArray[0].length == 0
                || variables_name_eos == null || nxyz <= 0) {
            return false;
        }
        int n0 = variables_name_eos.length;
        if (dataArray[0][0].length != n0) {
            return false;
        }
        java.util.HashSet<String> used = new java.util.HashSet<String>(java.util.Arrays.asList(variables_name_eos));
        java.util.List<NewVariable> ok = new ArrayList<NewVariable>();
        java.util.List<String> names = new ArrayList<String>();
        for (NewVariable v : add) {
            if (v.values == null || v.values.length < nxyz || used.contains(v.name)) {
                continue;//already there (the model was read twice) or not valid
            }
            used.add(v.name);
            ok.add(v);
            names.add(v.name);
        }
        if (ok.isEmpty()) {
            return false;
        }
        int k = ok.size(), n1 = n0 + k;
        String[] nn = new String[n1], uu = new String[n1];
        int[] gg = new int[n1];
        for (int i = 0; i < n0; i++) {
            nn[i] = variables_name_eos[i];
            uu[i] = variables_unit_eos != null && i < variables_unit_eos.length ? variables_unit_eos[i] : "-";
            gg[i] = groupOfVariable(i);
        }
        for (int j = 0; j < k; j++) {
            nn[n0 + j] = ok.get(j).name;
            uu[n0 + j] = ok.get(j).unit;
            gg[n0 + j] = ok.get(j).group;
        }
        for (int b = 0; b < dataArray.length; b++) {
            for (int t = 0; t < dataArray[b].length; t++) {
                double[] row = java.util.Arrays.copyOf(dataArray[b][t], n1);
                for (int j = 0; j < k; j++) {
                    row[n0 + j] = ok.get(j).values[b];
                }
                dataArray[b][t] = row;
            }
        }
        variables_name_eos = nn;
        variables_unit_eos = uu;
        variableGroup = gg;
        number_of_variables = n1;
        globalStatistics = new double[n1][4];
        GlobalScale = new double[n1][2];
        if (dataLoaded) {
            CreateGlobalStatistics();
        }
        return true;
    }

    /** For every time of the axis, the index of the last time of src that is not after it (0 if there is none). */
    private static int[] mapTimeIndex(double[] src, double[] axis) {
        int[] r = new int[axis.length];
        for (int a = 0; a < axis.length; a++) {
            double tol = 1e-6 * Math.max(1.0, Math.abs(axis[a]));
            int idx = 0;
            for (int i = 0; i < src.length; i++) {
                if (src[i] <= axis[a] + tol) {
                    idx = i;
                }
            }
            r[a] = idx;
        }
        return r;
    }

    private static float[][][] remapTimeAxis(float[][][] arr, int[] map) {
        if (arr == null) {
            return null;
        }
        float[][][] r = new float[arr.length][map.length][];
        for (int b = 0; b < arr.length; b++) {
            for (int t = 0; t < map.length; t++) {
                r[b][t] = arr[b][Math.min(map[t], arr[b].length - 1)];
            }
        }
        return r;
    }

    /**
     * Adds a variable that changes with time (e.g. the concentration or the temperature of a transport model) to a model that
     * has already been loaded. times: the times of the variable, values[t][block]. If the model has one time only (steady
     * flow) the times of the new variable become the times of the model and the old variables are repeated; if the new variable has
     * one time only the times of the model are kept; otherwise the times of the model are the union of the two series and every
     * variable has, at a time, the value of its last time not after it. Returns false if the variable cannot be added.
     */
    boolean appendTimeVariable(String name, String unit, double[] times, double[][] values) {
        if (times == null || times.length == 0 || values == null || values.length != times.length || dataArray == null
                || dataArray.length == 0 || dataArray[0].length == 0 || variables_name_eos == null || nxyz <= 0
                || Times == null || indexOfVariableName(name) >= 0) {
            return false;
        }
        int n0 = variables_name_eos.length;
        if (dataArray[0][0].length != n0) {
            return false;
        }
        for (double[] v : values) {
            if (v == null || v.length < nxyz) {
                return false;
            }
        }
        int T = dataArray[0].length;
        double[] old = new double[T];
        for (int i = 0; i < T; i++) {
            old[i] = Times[i];
        }
        double[] axis;
        if (T == 1) {
            axis = times.clone();
        } else if (times.length == 1) {
            axis = old;
        } else {
            double[] all = new double[T + times.length];
            System.arraycopy(old, 0, all, 0, T);
            System.arraycopy(times, 0, all, T, times.length);
            java.util.Arrays.sort(all);
            double[] tmp = new double[all.length];
            int c = 0;
            for (double v : all) {
                if (c == 0 || v - tmp[c - 1] > 1e-6 * Math.max(1.0, Math.abs(v))) {
                    tmp[c++] = v;
                }
            }
            axis = java.util.Arrays.copyOf(tmp, c);
        }
        int A = axis.length;
        int[] mapOld = mapTimeIndex(old, axis);
        int[] mapNew = mapTimeIndex(times, axis);
        int n1 = n0 + 1;
        double[][][] nd = new double[nxyz][A][n1];
        for (int b = 0; b < nxyz; b++) {
            for (int t = 0; t < A; t++) {
                System.arraycopy(dataArray[b][mapOld[t]], 0, nd[b][t], 0, n0);
                nd[b][t][n0] = values[mapNew[t]][b];
            }
        }
        String[] nn = java.util.Arrays.copyOf(variables_name_eos, n1);
        String[] uu = new String[n1];
        int[] gg = new int[n1];
        for (int i = 0; i < n0; i++) {
            uu[i] = variables_unit_eos != null && i < variables_unit_eos.length ? variables_unit_eos[i] : "-";
            gg[i] = groupOfVariable(i);
        }
        nn[n0] = name;
        uu[n0] = unit;
        gg[n0] = 0;
        float[] nt = new float[A];
        for (int t = 0; t < A; t++) {
            nt[t] = (float) axis[t];
        }
        // flows and vectors that have been read before follow the new times
        FluxDataArray = remapTimeAxis(FluxDataArray, mapOld);
        VectorDataArray = remapTimeAxis(VectorDataArray, mapOld);
        dataArray = nd;
        Times = nt;
        TimeSteps = A;
        variables_name_eos = nn;
        variables_unit_eos = uu;
        variableGroup = gg;
        number_of_variables = n1;
        globalStatistics = new double[n1][4];
        GlobalScale = new double[n1][2];
        if (dataLoaded) {
            CreateGlobalStatistics();
        }
        return true;
    }

    void addVariableName(String[] values) {
        if (checkDuplicateNames(values)) {
            for (int i = 0; i < values.length; i++) {
                values[i] = Integer.toString(i) + "_" + values[i];
            }
        }
        for(int i=0;i<variables_name_eos.length;i++)
        {
            for (int j=0;j<values.length;j++)
            {
                if(variables_name_eos[i].contentEquals(values[j]))
                {
                    values[j] = Integer.toString(j) + "_" + values[j];
                }
            }
        }
        int old_n = variables_name_eos.length;
        String[] temp = new String[old_n + values.length];
        for (int i = 0; i < old_n; i++) {
            temp[i] = variables_name_eos[i];
        }
        for (int i = 0; i < values.length; i++) {
            temp[i + old_n] = values[i];
        }
        variables_name_eos = new String[old_n + values.length];
        for (int i = 0; i < old_n + values.length; i++) {
            variables_name_eos[i] = temp[i];
        }
        number_of_variables = variables_name_eos.length;
    }

    void addVariablesFLOW(String[] values) {
        if (checkDuplicateNames(values)) {
            for (int i = 0; i < values.length; i++) {
                values[i] = Integer.toString(i) + "_" + values[i];
            }
        }

        int old_n = FLOW_name_eos.length;
        String[] temp = new String[old_n + values.length];
        for (int i = 0; i < old_n; i++) {
            temp[i] = FLOW_name_eos[i];
        }
        for (int i = 0; i < values.length; i++) {
            temp[i + old_n] = values[i];
        }
        FLOW_name_eos = new String[old_n + values.length];
        for (int i = 0; i < old_n + values.length; i++) {
            FLOW_name_eos[i] = temp[i];
        }
        number_of_flow_variables = FLOW_name_eos.length;
    }

    void addVariableNameUM(String[] values) {
        int old_n = variables_unit_eos.length;
        String[] temp = new String[old_n + values.length];
        for (int i = 0; i < old_n; i++) {
            temp[i] = variables_unit_eos[i];
        }
        for (int i = 0; i < values.length; i++) {
            temp[i + variables_unit_eos.length] = values[i];
        }
        variables_unit_eos = new String[old_n + values.length];
        for (int i = 0; i < old_n + values.length; i++) {
            variables_unit_eos[i] = temp[i];
        }

    }

    void addFLOWNameUM(String[] values) {
        int old_n = FLOW_variables_unit_eos.length;
        String[] temp = new String[old_n + values.length];
        for (int i = 0; i < old_n; i++) {
            temp[i] = FLOW_variables_unit_eos[i];
        }
        for (int i = 0; i < values.length; i++) {
            temp[i + FLOW_variables_unit_eos.length] = values[i];
        }
        FLOW_variables_unit_eos = new String[old_n + values.length];
        for (int i = 0; i < old_n + values.length; i++) {
            FLOW_variables_unit_eos[i] = temp[i];
        }

    }

    void set_scalasceta(int value) {
        scalascelta = value;
    }

    void set_nxy(int value) {
        nxy = value;
    }

    void set_nxyz(int value) {
        nxyz = value;
    }

    void set_ny(int value) {
        ny = value;
    }

    void set_nz(int value) {
        nz = value;
    }

    void set_number_of_variables(int value) {
        number_of_variables = value;
    }

    void set_dataLoaded(boolean value) {
        dataLoaded = value;
        CreateGlobalStatistics();
        GetColorArray3f();
    }

    void set_deltaZGV(float value) {
        deltaZGV = value;
    }

    void set_dataArray(int index1, int index2, int index3, double value) {
        //index1: n_block
        //index2: timestep
        //index3: variable
        dataArray[index1][index2][index3] = value;
    }

    void set_dataFluxArray(int index1, int index2, int index3, float value) {
        //index1: n_block
        //index2: timestep
        //index3: variable
        FluxDataArray[index1][index2][index3] = value;
    }

    String[] getVariableName() {
        return variables_name_eos;
    }

    String[] getFLOWName() {
        return FLOW_name_eos;
    }

    String[] getVariablesUM() {

        return variables_unit_eos;

    }

    String[] getFluxUM() {

        return FLOW_variables_unit_eos;

    }

    double get_dataArray(int index1, int index2, int index3) {
        return dataArray[index1][index2][index3];
    }

    float get_VectorDataArray(int index1, int index2, int index3) {
        return VectorDataArray[index1][index2][index3];
    }

    float get_VectorModuleStatistics(int index1) {
        return VectorModuleStatistics[index1];
    }

    void BlockNamesArrayCreate(int n_blocks) {
        BlockNames = new String[n_blocks];
        blockname_ordered = false;//the sorted copy used by the connection search belongs to the previous grid
    }

    void RockTypeArrayCreate(int n_blocks) {

        RockType = new int[n_blocks];
    }

    void XoYoZoArrayCreate(int n_blocks) {

        cubecontainerdone = false;//the search structure must be rebuilt for the new geometry
        blockReach = null;
        structureChecked = false; regOrder = null;//same for the check of the regular structure of the grid
        Xo = new double[n_blocks];
        Yo = new double[n_blocks];
        Zo = new double[n_blocks];
        Block_is_selected = new boolean[n_blocks];
        for (int i = 0; i < n_blocks; i++) {
            Block_is_selected[i] = false;
        }

    }

    void dataArrayCreate(int n_blocks, int timesteps) {
        TimeSteps = timesteps;
        dataArray = new double[n_blocks][timesteps][number_of_variables];
        Times = new float[timesteps];
        nxyz = n_blocks;
        globalStatistics = new double[number_of_variables][4]; //0=min,1=max,2=mean,3=std;
        GlobalScale = new double[number_of_variables][2];//0=min,1=max
//         RockType=new int[n_blocks];
        createcolorRockTypes();
    }

    Boolean is_rocktype_visible(int index) {
        return rocktype_visible[index];
    }

    void set_rocktype_visible(int index, boolean value) {
        rocktype_visible[index] = value;
    }

    int getRockTypesNumber() {
        return rocksnames.size();
    }

    void connectionsArrayCreate(int n_blocks) {

        ConnectionBlocks = new int[n_connections][2];//[index][0=block1][0=block2]
        FluxDataArray = new float[n_connections][TimeSteps][number_of_flow_variables];

        VectorModuleStatistics = new float[number_of_flow_variables];
    }

    void dimXArrayCreate(int nx) {
        DimBlockX_Left = new float[nx];
        DimBlockX_Right = new float[nx];
    }

    void dimYArrayCreate(int ny) {
        DimBlockY_Front = new float[ny];
        DimBlockY_Back = new float[ny];
    }

    void dimZArrayCreate(int nz) {
        DimBlockZ_Bottom = new float[nz];
        DimBlockZ_Top = new float[nz];
    }

    void GetColorArray3f()
    {
        
        if(scalascelta<ColorScaleGlobal.size())
        {
            ColorMapClass colormapselected=(ColorMapClass)ColorScaleGlobal.get(scalascelta);
            colore=new Color3f[colormapselected.Color3fValues.size()];
            
            for(int i=0;i<colormapselected.Color3fValues.size();i++)
            {
                colore[i]=(Color3f)colormapselected.Color3fValues.get(i);
            }
        }
        else
        {
            //error
        }
        

    }
    void GetColorArray3f_OLD()
    {
        if (scalascelta == 0) {

            float rgb[] = new float[3];
            if (colore != null) {
                colore = (Color3f[]) resizeArray(colore, 240);
            } else {
                colore = new Color3f[240];
            }

            for (int i = 0; i < 240; i = i + 1) {

                hsv2rgb((float) ((239.0f - (float) i)), 100.0f, 100.0f, rgb);

                colore[i] = new Color3f(rgb[0], rgb[1], rgb[2]);

            }
        } // JET COLOR SCALE (copied from ..mtlb hehe
        if (scalascelta == 1) {
            if (colore != null) {
                colore = (Color3f[]) resizeArray(colore, 64);
            } else {
                colore = new Color3f[64];
            }

            colore[0] = new Color3f(0.0000000f, 0.0000000f, 0.5546875f);
            colore[1] = new Color3f(0.0000000f, 0.0000000f, 0.6210938f);
            colore[2] = new Color3f(0.0000000f, 0.0000000f, 0.6835938f);
            colore[3] = new Color3f(0.0000000f, 0.0000000f, 0.7460938f);
            colore[4] = new Color3f(0.0000000f, 0.0000000f, 0.8085938f);
            colore[5] = new Color3f(0.0000000f, 0.0000000f, 0.8710938f);
            colore[6] = new Color3f(0.0000000f, 0.0000000f, 0.9335938f);
            colore[7] = new Color3f(0.0000000f, 0.0000000f, 0.9960938f);
            colore[8] = new Color3f(0.0000000f, 0.0585938f, 0.9960938f);
            colore[9] = new Color3f(0.0000000f, 0.1210938f, 0.9960938f);
            colore[10] = new Color3f(0.0000000f, 0.1835938f, 0.9960938f);
            colore[11] = new Color3f(0.0000000f, 0.2460938f, 0.9960938f);
            colore[12] = new Color3f(0.0000000f, 0.3085938f, 0.9960938f);
            colore[13] = new Color3f(0.0000000f, 0.3710938f, 0.9960938f);
            colore[14] = new Color3f(0.0000000f, 0.4335938f, 0.9960938f);
            colore[15] = new Color3f(0.0000000f, 0.4960938f, 0.9960938f);
            colore[16] = new Color3f(0.0000000f, 0.5585938f, 0.9960938f);
            colore[17] = new Color3f(0.0000000f, 0.6210938f, 0.9960938f);
            colore[18] = new Color3f(0.0000000f, 0.6835938f, 0.9960938f);
            colore[19] = new Color3f(0.0000000f, 0.7460938f, 0.9960938f);
            colore[20] = new Color3f(0.0000000f, 0.8085938f, 0.9960938f);
            colore[21] = new Color3f(0.0000000f, 0.8710938f, 0.9960938f);
            colore[22] = new Color3f(0.0000000f, 0.9335938f, 0.9960938f);
            colore[23] = new Color3f(0.0000000f, 0.9960938f, 0.9960938f);
            colore[24] = new Color3f(0.0585938f, 0.9960938f, 0.9335938f);
            colore[25] = new Color3f(0.1210938f, 0.9960938f, 0.8710938f);
            colore[26] = new Color3f(0.1835938f, 0.9960938f, 0.8085938f);
            colore[27] = new Color3f(0.2460938f, 0.9960938f, 0.7460938f);
            colore[28] = new Color3f(0.3085938f, 0.9960938f, 0.6835938f);
            colore[29] = new Color3f(0.3710938f, 0.9960938f, 0.6210938f);
            colore[30] = new Color3f(0.4335938f, 0.9960938f, 0.5585938f);
            colore[31] = new Color3f(0.4960938f, 0.9960938f, 0.4960938f);
            colore[32] = new Color3f(0.5585938f, 0.9960938f, 0.4335938f);
            colore[33] = new Color3f(0.6210938f, 0.9960938f, 0.3710938f);
            colore[34] = new Color3f(0.6835938f, 0.9960938f, 0.3085938f);
            colore[35] = new Color3f(0.7460938f, 0.9960938f, 0.2460938f);
            colore[36] = new Color3f(0.8085938f, 0.9960938f, 0.1835938f);
            colore[37] = new Color3f(0.8710938f, 0.9960938f, 0.1210938f);
            colore[38] = new Color3f(0.9335938f, 0.9960938f, 0.0585938f);
            colore[39] = new Color3f(0.9960938f, 0.9960938f, 0.0000000f);
            colore[40] = new Color3f(0.9960938f, 0.9335938f, 0.0000000f);
            colore[41] = new Color3f(0.9960938f, 0.8710938f, 0.0000000f);
            colore[42] = new Color3f(0.9960938f, 0.8085938f, 0.0000000f);
            colore[43] = new Color3f(0.9960938f, 0.7460938f, 0.0000000f);
            colore[44] = new Color3f(0.9960938f, 0.6835938f, 0.0000000f);
            colore[45] = new Color3f(0.9960938f, 0.6210938f, 0.0000000f);
            colore[46] = new Color3f(0.9960938f, 0.5585938f, 0.0000000f);
            colore[47] = new Color3f(0.9960938f, 0.4960938f, 0.0000000f);
            colore[48] = new Color3f(0.9960938f, 0.4335938f, 0.0000000f);
            colore[49] = new Color3f(0.9960938f, 0.3710938f, 0.0000000f);
            colore[50] = new Color3f(0.9960938f, 0.3085938f, 0.0000000f);
            colore[51] = new Color3f(0.9960938f, 0.2460938f, 0.0000000f);
            colore[52] = new Color3f(0.9960938f, 0.1835938f, 0.0000000f);
            colore[53] = new Color3f(0.9960938f, 0.1210938f, 0.0000000f);
            colore[54] = new Color3f(0.9960938f, 0.0585938f, 0.0000000f);
            colore[55] = new Color3f(0.9960938f, 0.0000000f, 0.0000000f);
            colore[56] = new Color3f(0.9335938f, 0.0000000f, 0.0000000f);
            colore[57] = new Color3f(0.8710938f, 0.0000000f, 0.0000000f);
            colore[58] = new Color3f(0.8085938f, 0.0000000f, 0.0000000f);
            colore[59] = new Color3f(0.7460938f, 0.0000000f, 0.0000000f);
            colore[60] = new Color3f(0.6835938f, 0.0000000f, 0.0000000f);
            colore[61] = new Color3f(0.6210938f, 0.0000000f, 0.0000000f);
            colore[62] = new Color3f(0.5585938f, 0.0000000f, 0.0000000f);
            colore[63] = new Color3f(0.4960938f, 0.0000000f, 0.0000000f);

        }
        if (scalascelta == 2) {
            if (colore != null) {
                colore = (Color3f[]) resizeArray(colore, 24);
            } else {
                colore = new Color3f[24];
            }

            colore[0] = new Color3f(0.0000000f, 0.0000000f, 0.6484375f);
            colore[1] = new Color3f(0.0000000f, 0.0000000f, 0.8203125f);
            colore[2] = new Color3f(0.0000000f, 0.0000000f, 0.9960938f);
            colore[3] = new Color3f(0.0000000f, 0.1640625f, 0.9960938f);
            colore[4] = new Color3f(0.0000000f, 0.3320313f, 0.9960938f);
            colore[5] = new Color3f(0.0000000f, 0.4960938f, 0.9960938f);
            colore[6] = new Color3f(0.0000000f, 0.6640625f, 0.9960938f);
            colore[7] = new Color3f(0.0000000f, 0.8281250f, 0.9960938f);
            colore[8] = new Color3f(0.0000000f, 0.9960938f, 0.9960938f);
            colore[9] = new Color3f(0.1679688f, 0.9960938f, 0.9960938f);
            colore[10] = new Color3f(0.3320313f, 0.9960938f, 0.8281250f);
            colore[11] = new Color3f(0.4960938f, 0.9960938f, 0.6640625f);
            colore[12] = new Color3f(0.6640625f, 0.9960938f, 0.4960938f);
            colore[13] = new Color3f(0.8281250f, 0.9960938f, 0.3320313f);
            colore[14] = new Color3f(0.9960938f, 0.9960938f, 0.1679688f);
            colore[15] = new Color3f(0.9960938f, 0.9960938f, 0.0000000f);
            colore[16] = new Color3f(0.9960938f, 0.8281250f, 0.0000000f);
            colore[17] = new Color3f(0.9960938f, 0.6640625f, 0.0000000f);
            colore[18] = new Color3f(0.9960938f, 0.4960938f, 0.0000000f);
            colore[19] = new Color3f(0.9960938f, 0.3320313f, 0.0000000f);
            colore[20] = new Color3f(0.9960938f, 0.1640625f, 0.0000000f);
            colore[21] = new Color3f(0.9960938f, 0.0000000f, 0.0000000f);
            colore[22] = new Color3f(0.8203125f, 0.0000000f, 0.0000000f);
            colore[23] = new Color3f(0.6484375f, 0.0000000f, 0.0000000f);

        }
        if (scalascelta == 3)
        {
            if (colore != null) {
                colore = (Color3f[]) resizeArray(colore, 256);
            } else {
                colore = new Color3f[256];
            }

            colore[0] = new Color3f(0.0000000f, 0.0000000f, 0.0000000f);
            colore[1] = new Color3f(0.0039216f, 0.0039216f, 0.0039216f);
            colore[2] = new Color3f(0.0078431f, 0.0078431f, 0.0078431f);
            colore[3] = new Color3f(0.0117647f, 0.0117647f, 0.0117647f);
            colore[4] = new Color3f(0.0156863f, 0.0156863f, 0.0156863f);
            colore[5] = new Color3f(0.0196078f, 0.0196078f, 0.0196078f);
            colore[6] = new Color3f(0.0235294f, 0.0235294f, 0.0235294f);
            colore[7] = new Color3f(0.0274510f, 0.0274510f, 0.0274510f);
            colore[8] = new Color3f(0.0313725f, 0.0313725f, 0.0313725f);
            colore[9] = new Color3f(0.0352941f, 0.0352941f, 0.0352941f);
            colore[10] = new Color3f(0.0392157f, 0.0392157f, 0.0392157f);
            colore[11] = new Color3f(0.0431373f, 0.0431373f, 0.0431373f);
            colore[12] = new Color3f(0.0470588f, 0.0470588f, 0.0470588f);
            colore[13] = new Color3f(0.0509804f, 0.0509804f, 0.0509804f);
            colore[14] = new Color3f(0.0549020f, 0.0549020f, 0.0549020f);
            colore[15] = new Color3f(0.0588235f, 0.0588235f, 0.0588235f);
            colore[16] = new Color3f(0.0627451f, 0.0627451f, 0.0627451f);
            colore[17] = new Color3f(0.0666667f, 0.0666667f, 0.0666667f);
            colore[18] = new Color3f(0.0705882f, 0.0705882f, 0.0705882f);
            colore[19] = new Color3f(0.0745098f, 0.0745098f, 0.0745098f);
            colore[20] = new Color3f(0.0784314f, 0.0784314f, 0.0784314f);
            colore[21] = new Color3f(0.0823529f, 0.0823529f, 0.0823529f);
            colore[22] = new Color3f(0.0862745f, 0.0862745f, 0.0862745f);
            colore[23] = new Color3f(0.0901961f, 0.0901961f, 0.0901961f);
            colore[24] = new Color3f(0.0941176f, 0.0941176f, 0.0941176f);
            colore[25] = new Color3f(0.0980392f, 0.0980392f, 0.0980392f);
            colore[26] = new Color3f(0.1019608f, 0.1019608f, 0.1019608f);
            colore[27] = new Color3f(0.1058824f, 0.1058824f, 0.1058824f);
            colore[28] = new Color3f(0.1098039f, 0.1098039f, 0.1098039f);
            colore[29] = new Color3f(0.1137255f, 0.1137255f, 0.1137255f);
            colore[30] = new Color3f(0.1176471f, 0.1176471f, 0.1176471f);
            colore[31] = new Color3f(0.1215686f, 0.1215686f, 0.1215686f);
            colore[32] = new Color3f(0.1254902f, 0.1254902f, 0.1254902f);
            colore[33] = new Color3f(0.1294118f, 0.1294118f, 0.1294118f);
            colore[34] = new Color3f(0.1333333f, 0.1333333f, 0.1333333f);
            colore[35] = new Color3f(0.1372549f, 0.1372549f, 0.1372549f);
            colore[36] = new Color3f(0.1411765f, 0.1411765f, 0.1411765f);
            colore[37] = new Color3f(0.1450980f, 0.1450980f, 0.1450980f);
            colore[38] = new Color3f(0.1490196f, 0.1490196f, 0.1490196f);
            colore[39] = new Color3f(0.1529412f, 0.1529412f, 0.1529412f);
            colore[40] = new Color3f(0.1568627f, 0.1568627f, 0.1568627f);
            colore[41] = new Color3f(0.1607843f, 0.1607843f, 0.1607843f);
            colore[42] = new Color3f(0.1647059f, 0.1647059f, 0.1647059f);
            colore[43] = new Color3f(0.1686275f, 0.1686275f, 0.1686275f);
            colore[44] = new Color3f(0.1725490f, 0.1725490f, 0.1725490f);
            colore[45] = new Color3f(0.1764706f, 0.1764706f, 0.1764706f);
            colore[46] = new Color3f(0.1803922f, 0.1803922f, 0.1803922f);
            colore[47] = new Color3f(0.1843137f, 0.1843137f, 0.1843137f);
            colore[48] = new Color3f(0.1882353f, 0.1882353f, 0.1882353f);
            colore[49] = new Color3f(0.1921569f, 0.1921569f, 0.1921569f);
            colore[50] = new Color3f(0.1960784f, 0.1960784f, 0.1960784f);
            colore[51] = new Color3f(0.2000000f, 0.2000000f, 0.2000000f);
            colore[52] = new Color3f(0.2039216f, 0.2039216f, 0.2039216f);
            colore[53] = new Color3f(0.2078431f, 0.2078431f, 0.2078431f);
            colore[54] = new Color3f(0.2117647f, 0.2117647f, 0.2117647f);
            colore[55] = new Color3f(0.2156863f, 0.2156863f, 0.2156863f);
            colore[56] = new Color3f(0.2196078f, 0.2196078f, 0.2196078f);
            colore[57] = new Color3f(0.2235294f, 0.2235294f, 0.2235294f);
            colore[58] = new Color3f(0.2274510f, 0.2274510f, 0.2274510f);
            colore[59] = new Color3f(0.2313725f, 0.2313725f, 0.2313725f);
            colore[60] = new Color3f(0.2352941f, 0.2352941f, 0.2352941f);
            colore[61] = new Color3f(0.2392157f, 0.2392157f, 0.2392157f);
            colore[62] = new Color3f(0.2431373f, 0.2431373f, 0.2431373f);
            colore[63] = new Color3f(0.2470588f, 0.2470588f, 0.2470588f);
            colore[64] = new Color3f(0.2509804f, 0.2509804f, 0.2509804f);
            colore[65] = new Color3f(0.2549020f, 0.2549020f, 0.2549020f);
            colore[66] = new Color3f(0.2588235f, 0.2588235f, 0.2588235f);
            colore[67] = new Color3f(0.2627451f, 0.2627451f, 0.2627451f);
            colore[68] = new Color3f(0.2666667f, 0.2666667f, 0.2666667f);
            colore[69] = new Color3f(0.2705882f, 0.2705882f, 0.2705882f);
            colore[70] = new Color3f(0.2745098f, 0.2745098f, 0.2745098f);
            colore[71] = new Color3f(0.2784314f, 0.2784314f, 0.2784314f);
            colore[72] = new Color3f(0.2823529f, 0.2823529f, 0.2823529f);
            colore[73] = new Color3f(0.2862745f, 0.2862745f, 0.2862745f);
            colore[74] = new Color3f(0.2901961f, 0.2901961f, 0.2901961f);
            colore[75] = new Color3f(0.2941176f, 0.2941176f, 0.2941176f);
            colore[76] = new Color3f(0.2980392f, 0.2980392f, 0.2980392f);
            colore[77] = new Color3f(0.3019608f, 0.3019608f, 0.3019608f);
            colore[78] = new Color3f(0.3058824f, 0.3058824f, 0.3058824f);
            colore[79] = new Color3f(0.3098039f, 0.3098039f, 0.3098039f);
            colore[80] = new Color3f(0.3137255f, 0.3137255f, 0.3137255f);
            colore[81] = new Color3f(0.3176471f, 0.3176471f, 0.3176471f);
            colore[82] = new Color3f(0.3215686f, 0.3215686f, 0.3215686f);
            colore[83] = new Color3f(0.3254902f, 0.3254902f, 0.3254902f);
            colore[84] = new Color3f(0.3294118f, 0.3294118f, 0.3294118f);
            colore[85] = new Color3f(0.3333333f, 0.3333333f, 0.3333333f);
            colore[86] = new Color3f(0.3372549f, 0.3372549f, 0.3372549f);
            colore[87] = new Color3f(0.3411765f, 0.3411765f, 0.3411765f);
            colore[88] = new Color3f(0.3450980f, 0.3450980f, 0.3450980f);
            colore[89] = new Color3f(0.3490196f, 0.3490196f, 0.3490196f);
            colore[90] = new Color3f(0.3529412f, 0.3529412f, 0.3529412f);
            colore[91] = new Color3f(0.3568627f, 0.3568627f, 0.3568627f);
            colore[92] = new Color3f(0.3607843f, 0.3607843f, 0.3607843f);
            colore[93] = new Color3f(0.3647059f, 0.3647059f, 0.3647059f);
            colore[94] = new Color3f(0.3686275f, 0.3686275f, 0.3686275f);
            colore[95] = new Color3f(0.3725490f, 0.3725490f, 0.3725490f);
            colore[96] = new Color3f(0.3764706f, 0.3764706f, 0.3764706f);
            colore[97] = new Color3f(0.3803922f, 0.3803922f, 0.3803922f);
            colore[98] = new Color3f(0.3843137f, 0.3843137f, 0.3843137f);
            colore[99] = new Color3f(0.3882353f, 0.3882353f, 0.3882353f);
            colore[100] = new Color3f(0.3921569f, 0.3921569f, 0.3921569f);
            colore[101] = new Color3f(0.3960784f, 0.3960784f, 0.3960784f);
            colore[102] = new Color3f(0.4000000f, 0.4000000f, 0.4000000f);
            colore[103] = new Color3f(0.4039216f, 0.4039216f, 0.4039216f);
            colore[104] = new Color3f(0.4078431f, 0.4078431f, 0.4078431f);
            colore[105] = new Color3f(0.4117647f, 0.4117647f, 0.4117647f);
            colore[106] = new Color3f(0.4156863f, 0.4156863f, 0.4156863f);
            colore[107] = new Color3f(0.4196078f, 0.4196078f, 0.4196078f);
            colore[108] = new Color3f(0.4235294f, 0.4235294f, 0.4235294f);
            colore[109] = new Color3f(0.4274510f, 0.4274510f, 0.4274510f);
            colore[110] = new Color3f(0.4313725f, 0.4313725f, 0.4313725f);
            colore[111] = new Color3f(0.4352941f, 0.4352941f, 0.4352941f);
            colore[112] = new Color3f(0.4392157f, 0.4392157f, 0.4392157f);
            colore[113] = new Color3f(0.4431373f, 0.4431373f, 0.4431373f);
            colore[114] = new Color3f(0.4470588f, 0.4470588f, 0.4470588f);
            colore[115] = new Color3f(0.4509804f, 0.4509804f, 0.4509804f);
            colore[116] = new Color3f(0.4549020f, 0.4549020f, 0.4549020f);
            colore[117] = new Color3f(0.4588235f, 0.4588235f, 0.4588235f);
            colore[118] = new Color3f(0.4627451f, 0.4627451f, 0.4627451f);
            colore[119] = new Color3f(0.4666667f, 0.4666667f, 0.4666667f);
            colore[120] = new Color3f(0.4705882f, 0.4705882f, 0.4705882f);
            colore[121] = new Color3f(0.4745098f, 0.4745098f, 0.4745098f);
            colore[122] = new Color3f(0.4784314f, 0.4784314f, 0.4784314f);
            colore[123] = new Color3f(0.4823529f, 0.4823529f, 0.4823529f);
            colore[124] = new Color3f(0.4862745f, 0.4862745f, 0.4862745f);
            colore[125] = new Color3f(0.4901961f, 0.4901961f, 0.4901961f);
            colore[126] = new Color3f(0.4941176f, 0.4941176f, 0.4941176f);
            colore[127] = new Color3f(0.4980392f, 0.4980392f, 0.4980392f);
            colore[128] = new Color3f(0.5019608f, 0.5019608f, 0.5019608f);
            colore[129] = new Color3f(0.5058824f, 0.5058824f, 0.5058824f);
            colore[130] = new Color3f(0.5098039f, 0.5098039f, 0.5098039f);
            colore[131] = new Color3f(0.5137255f, 0.5137255f, 0.5137255f);
            colore[132] = new Color3f(0.5176471f, 0.5176471f, 0.5176471f);
            colore[133] = new Color3f(0.5215686f, 0.5215686f, 0.5215686f);
            colore[134] = new Color3f(0.5254902f, 0.5254902f, 0.5254902f);
            colore[135] = new Color3f(0.5294118f, 0.5294118f, 0.5294118f);
            colore[136] = new Color3f(0.5333333f, 0.5333333f, 0.5333333f);
            colore[137] = new Color3f(0.5372549f, 0.5372549f, 0.5372549f);
            colore[138] = new Color3f(0.5411765f, 0.5411765f, 0.5411765f);
            colore[139] = new Color3f(0.5450980f, 0.5450980f, 0.5450980f);
            colore[140] = new Color3f(0.5490196f, 0.5490196f, 0.5490196f);
            colore[141] = new Color3f(0.5529412f, 0.5529412f, 0.5529412f);
            colore[142] = new Color3f(0.5568627f, 0.5568627f, 0.5568627f);
            colore[143] = new Color3f(0.5607843f, 0.5607843f, 0.5607843f);
            colore[144] = new Color3f(0.5647059f, 0.5647059f, 0.5647059f);
            colore[145] = new Color3f(0.5686275f, 0.5686275f, 0.5686275f);
            colore[146] = new Color3f(0.5725490f, 0.5725490f, 0.5725490f);
            colore[147] = new Color3f(0.5764706f, 0.5764706f, 0.5764706f);
            colore[148] = new Color3f(0.5803922f, 0.5803922f, 0.5803922f);
            colore[149] = new Color3f(0.5843137f, 0.5843137f, 0.5843137f);
            colore[150] = new Color3f(0.5882353f, 0.5882353f, 0.5882353f);
            colore[151] = new Color3f(0.5921569f, 0.5921569f, 0.5921569f);
            colore[152] = new Color3f(0.5960784f, 0.5960784f, 0.5960784f);
            colore[153] = new Color3f(0.6000000f, 0.6000000f, 0.6000000f);
            colore[154] = new Color3f(0.6039216f, 0.6039216f, 0.6039216f);
            colore[155] = new Color3f(0.6078431f, 0.6078431f, 0.6078431f);
            colore[156] = new Color3f(0.6117647f, 0.6117647f, 0.6117647f);
            colore[157] = new Color3f(0.6156863f, 0.6156863f, 0.6156863f);
            colore[158] = new Color3f(0.6196078f, 0.6196078f, 0.6196078f);
            colore[159] = new Color3f(0.6235294f, 0.6235294f, 0.6235294f);
            colore[160] = new Color3f(0.6274510f, 0.6274510f, 0.6274510f);
            colore[161] = new Color3f(0.6313725f, 0.6313725f, 0.6313725f);
            colore[162] = new Color3f(0.6352941f, 0.6352941f, 0.6352941f);
            colore[163] = new Color3f(0.6392157f, 0.6392157f, 0.6392157f);
            colore[164] = new Color3f(0.6431373f, 0.6431373f, 0.6431373f);
            colore[165] = new Color3f(0.6470588f, 0.6470588f, 0.6470588f);
            colore[166] = new Color3f(0.6509804f, 0.6509804f, 0.6509804f);
            colore[167] = new Color3f(0.6549020f, 0.6549020f, 0.6549020f);
            colore[168] = new Color3f(0.6588235f, 0.6588235f, 0.6588235f);
            colore[169] = new Color3f(0.6627451f, 0.6627451f, 0.6627451f);
            colore[170] = new Color3f(0.6666667f, 0.6666667f, 0.6666667f);
            colore[171] = new Color3f(0.6705882f, 0.6705882f, 0.6705882f);
            colore[172] = new Color3f(0.6745098f, 0.6745098f, 0.6745098f);
            colore[173] = new Color3f(0.6784314f, 0.6784314f, 0.6784314f);
            colore[174] = new Color3f(0.6823529f, 0.6823529f, 0.6823529f);
            colore[175] = new Color3f(0.6862745f, 0.6862745f, 0.6862745f);
            colore[176] = new Color3f(0.6901961f, 0.6901961f, 0.6901961f);
            colore[177] = new Color3f(0.6941176f, 0.6941176f, 0.6941176f);
            colore[178] = new Color3f(0.6980392f, 0.6980392f, 0.6980392f);
            colore[179] = new Color3f(0.7019608f, 0.7019608f, 0.7019608f);
            colore[180] = new Color3f(0.7058824f, 0.7058824f, 0.7058824f);
            colore[181] = new Color3f(0.7098039f, 0.7098039f, 0.7098039f);
            colore[182] = new Color3f(0.7137255f, 0.7137255f, 0.7137255f);
            colore[183] = new Color3f(0.7176471f, 0.7176471f, 0.7176471f);
            colore[184] = new Color3f(0.7215686f, 0.7215686f, 0.7215686f);
            colore[185] = new Color3f(0.7254902f, 0.7254902f, 0.7254902f);
            colore[186] = new Color3f(0.7294118f, 0.7294118f, 0.7294118f);
            colore[187] = new Color3f(0.7333333f, 0.7333333f, 0.7333333f);
            colore[188] = new Color3f(0.7372549f, 0.7372549f, 0.7372549f);
            colore[189] = new Color3f(0.7411765f, 0.7411765f, 0.7411765f);
            colore[190] = new Color3f(0.7450980f, 0.7450980f, 0.7450980f);
            colore[191] = new Color3f(0.7490196f, 0.7490196f, 0.7490196f);
            colore[192] = new Color3f(0.7529412f, 0.7529412f, 0.7529412f);
            colore[193] = new Color3f(0.7568627f, 0.7568627f, 0.7568627f);
            colore[194] = new Color3f(0.7607843f, 0.7607843f, 0.7607843f);
            colore[195] = new Color3f(0.7647059f, 0.7647059f, 0.7647059f);
            colore[196] = new Color3f(0.7686275f, 0.7686275f, 0.7686275f);
            colore[197] = new Color3f(0.7725490f, 0.7725490f, 0.7725490f);
            colore[198] = new Color3f(0.7764706f, 0.7764706f, 0.7764706f);
            colore[199] = new Color3f(0.7803922f, 0.7803922f, 0.7803922f);
            colore[200] = new Color3f(0.7843137f, 0.7843137f, 0.7843137f);
            colore[201] = new Color3f(0.7882353f, 0.7882353f, 0.7882353f);
            colore[202] = new Color3f(0.7921569f, 0.7921569f, 0.7921569f);
            colore[203] = new Color3f(0.7960784f, 0.7960784f, 0.7960784f);
            colore[204] = new Color3f(0.8000000f, 0.8000000f, 0.8000000f);
            colore[205] = new Color3f(0.8039216f, 0.8039216f, 0.8039216f);
            colore[206] = new Color3f(0.8078431f, 0.8078431f, 0.8078431f);
            colore[207] = new Color3f(0.8117647f, 0.8117647f, 0.8117647f);
            colore[208] = new Color3f(0.8156863f, 0.8156863f, 0.8156863f);
            colore[209] = new Color3f(0.8196078f, 0.8196078f, 0.8196078f);
            colore[210] = new Color3f(0.8235294f, 0.8235294f, 0.8235294f);
            colore[211] = new Color3f(0.8274510f, 0.8274510f, 0.8274510f);
            colore[212] = new Color3f(0.8313725f, 0.8313725f, 0.8313725f);
            colore[213] = new Color3f(0.8352941f, 0.8352941f, 0.8352941f);
            colore[214] = new Color3f(0.8392157f, 0.8392157f, 0.8392157f);
            colore[215] = new Color3f(0.8431373f, 0.8431373f, 0.8431373f);
            colore[216] = new Color3f(0.8470588f, 0.8470588f, 0.8470588f);
            colore[217] = new Color3f(0.8509804f, 0.8509804f, 0.8509804f);
            colore[218] = new Color3f(0.8549020f, 0.8549020f, 0.8549020f);
            colore[219] = new Color3f(0.8588235f, 0.8588235f, 0.8588235f);
            colore[220] = new Color3f(0.8627451f, 0.8627451f, 0.8627451f);
            colore[221] = new Color3f(0.8666667f, 0.8666667f, 0.8666667f);
            colore[222] = new Color3f(0.8705882f, 0.8705882f, 0.8705882f);
            colore[223] = new Color3f(0.8745098f, 0.8745098f, 0.8745098f);
            colore[224] = new Color3f(0.8784314f, 0.8784314f, 0.8784314f);
            colore[225] = new Color3f(0.8823529f, 0.8823529f, 0.8823529f);
            colore[226] = new Color3f(0.8862745f, 0.8862745f, 0.8862745f);
            colore[227] = new Color3f(0.8901961f, 0.8901961f, 0.8901961f);
            colore[228] = new Color3f(0.8941176f, 0.8941176f, 0.8941176f);
            colore[229] = new Color3f(0.8980392f, 0.8980392f, 0.8980392f);
            colore[230] = new Color3f(0.9019608f, 0.9019608f, 0.9019608f);
            colore[231] = new Color3f(0.9058824f, 0.9058824f, 0.9058824f);
            colore[232] = new Color3f(0.9098039f, 0.9098039f, 0.9098039f);
            colore[233] = new Color3f(0.9137255f, 0.9137255f, 0.9137255f);
            colore[234] = new Color3f(0.9176471f, 0.9176471f, 0.9176471f);
            colore[235] = new Color3f(0.9215686f, 0.9215686f, 0.9215686f);
            colore[236] = new Color3f(0.9254902f, 0.9254902f, 0.9254902f);
            colore[237] = new Color3f(0.9294118f, 0.9294118f, 0.9294118f);
            colore[238] = new Color3f(0.9333333f, 0.9333333f, 0.9333333f);
            colore[239] = new Color3f(0.9372549f, 0.9372549f, 0.9372549f);
            colore[240] = new Color3f(0.9411765f, 0.9411765f, 0.9411765f);
            colore[241] = new Color3f(0.9450980f, 0.9450980f, 0.9450980f);
            colore[242] = new Color3f(0.9490196f, 0.9490196f, 0.9490196f);
            colore[243] = new Color3f(0.9529412f, 0.9529412f, 0.9529412f);
            colore[244] = new Color3f(0.9568627f, 0.9568627f, 0.9568627f);
            colore[245] = new Color3f(0.9607843f, 0.9607843f, 0.9607843f);
            colore[246] = new Color3f(0.9647059f, 0.9647059f, 0.9647059f);
            colore[247] = new Color3f(0.9686275f, 0.9686275f, 0.9686275f);
            colore[248] = new Color3f(0.9725490f, 0.9725490f, 0.9725490f);
            colore[249] = new Color3f(0.9764706f, 0.9764706f, 0.9764706f);
            colore[250] = new Color3f(0.9803922f, 0.9803922f, 0.9803922f);
            colore[251] = new Color3f(0.9843137f, 0.9843137f, 0.9843137f);
            colore[252] = new Color3f(0.9882353f, 0.9882353f, 0.9882353f);
            colore[253] = new Color3f(0.9921569f, 0.9921569f, 0.9921569f);
            colore[254] = new Color3f(0.9960784f, 0.9960784f, 0.9960784f);
            colore[255] = new Color3f(1.0000000f, 1.0000000f, 1.0000000f);

        }

    }
    void CreteColorArray3f()
    {
        
        ColorMapClass HSV240=new ColorMapClass();
        HSV240.ColorMap_name="HSV240";
        HSV240.ColorMap_space="RGB";
        float rgb[] = new float[3];
        for (int i = 0; i < 240; i ++)
        {
            hsv2rgb((float) ((239.0f - (float) i)), 100.0f, 100.0f, rgb);
            Color3f colortmp = new Color3f(rgb[0], rgb[1], rgb[2]);
            HSV240.Color3fValues.add(colortmp);
        }
        
        ColorMapClass JET64=new ColorMapClass();
        JET64.ColorMap_name="JET64";
        JET64.ColorMap_space="RGB";
        // JET COLOR SCALE (copied from ..mtlb hehe
        Color3f[] colore_tmp = new Color3f[64];
        colore_tmp[0] = new Color3f(0.0000000f, 0.0000000f, 0.5546875f);
        colore_tmp[1] = new Color3f(0.0000000f, 0.0000000f, 0.6210938f);
        colore_tmp[2] = new Color3f(0.0000000f, 0.0000000f, 0.6835938f);
        colore_tmp[3] = new Color3f(0.0000000f, 0.0000000f, 0.7460938f);
        colore_tmp[4] = new Color3f(0.0000000f, 0.0000000f, 0.8085938f);
        colore_tmp[5] = new Color3f(0.0000000f, 0.0000000f, 0.8710938f);
        colore_tmp[6] = new Color3f(0.0000000f, 0.0000000f, 0.9335938f);
        colore_tmp[7] = new Color3f(0.0000000f, 0.0000000f, 0.9960938f);
        colore_tmp[8] = new Color3f(0.0000000f, 0.0585938f, 0.9960938f);
        colore_tmp[9] = new Color3f(0.0000000f, 0.1210938f, 0.9960938f);
        colore_tmp[10] = new Color3f(0.0000000f, 0.1835938f, 0.9960938f);
        colore_tmp[11] = new Color3f(0.0000000f, 0.2460938f, 0.9960938f);
        colore_tmp[12] = new Color3f(0.0000000f, 0.3085938f, 0.9960938f);
        colore_tmp[13] = new Color3f(0.0000000f, 0.3710938f, 0.9960938f);
        colore_tmp[14] = new Color3f(0.0000000f, 0.4335938f, 0.9960938f);
        colore_tmp[15] = new Color3f(0.0000000f, 0.4960938f, 0.9960938f);
        colore_tmp[16] = new Color3f(0.0000000f, 0.5585938f, 0.9960938f);
        colore_tmp[17] = new Color3f(0.0000000f, 0.6210938f, 0.9960938f);
        colore_tmp[18] = new Color3f(0.0000000f, 0.6835938f, 0.9960938f);
        colore_tmp[19] = new Color3f(0.0000000f, 0.7460938f, 0.9960938f);
        colore_tmp[20] = new Color3f(0.0000000f, 0.8085938f, 0.9960938f);
        colore_tmp[21] = new Color3f(0.0000000f, 0.8710938f, 0.9960938f);
        colore_tmp[22] = new Color3f(0.0000000f, 0.9335938f, 0.9960938f);
        colore_tmp[23] = new Color3f(0.0000000f, 0.9960938f, 0.9960938f);
        colore_tmp[24] = new Color3f(0.0585938f, 0.9960938f, 0.9335938f);
        colore_tmp[25] = new Color3f(0.1210938f, 0.9960938f, 0.8710938f);
        colore_tmp[26] = new Color3f(0.1835938f, 0.9960938f, 0.8085938f);
        colore_tmp[27] = new Color3f(0.2460938f, 0.9960938f, 0.7460938f);
        colore_tmp[28] = new Color3f(0.3085938f, 0.9960938f, 0.6835938f);
        colore_tmp[29] = new Color3f(0.3710938f, 0.9960938f, 0.6210938f);
        colore_tmp[30] = new Color3f(0.4335938f, 0.9960938f, 0.5585938f);
        colore_tmp[31] = new Color3f(0.4960938f, 0.9960938f, 0.4960938f);
        colore_tmp[32] = new Color3f(0.5585938f, 0.9960938f, 0.4335938f);
        colore_tmp[33] = new Color3f(0.6210938f, 0.9960938f, 0.3710938f);
        colore_tmp[34] = new Color3f(0.6835938f, 0.9960938f, 0.3085938f);
        colore_tmp[35] = new Color3f(0.7460938f, 0.9960938f, 0.2460938f);
        colore_tmp[36] = new Color3f(0.8085938f, 0.9960938f, 0.1835938f);
        colore_tmp[37] = new Color3f(0.8710938f, 0.9960938f, 0.1210938f);
        colore_tmp[38] = new Color3f(0.9335938f, 0.9960938f, 0.0585938f);
        colore_tmp[39] = new Color3f(0.9960938f, 0.9960938f, 0.0000000f);
        colore_tmp[40] = new Color3f(0.9960938f, 0.9335938f, 0.0000000f);
        colore_tmp[41] = new Color3f(0.9960938f, 0.8710938f, 0.0000000f);
        colore_tmp[42] = new Color3f(0.9960938f, 0.8085938f, 0.0000000f);
        colore_tmp[43] = new Color3f(0.9960938f, 0.7460938f, 0.0000000f);
        colore_tmp[44] = new Color3f(0.9960938f, 0.6835938f, 0.0000000f);
        colore_tmp[45] = new Color3f(0.9960938f, 0.6210938f, 0.0000000f);
        colore_tmp[46] = new Color3f(0.9960938f, 0.5585938f, 0.0000000f);
        colore_tmp[47] = new Color3f(0.9960938f, 0.4960938f, 0.0000000f);
        colore_tmp[48] = new Color3f(0.9960938f, 0.4335938f, 0.0000000f);
        colore_tmp[49] = new Color3f(0.9960938f, 0.3710938f, 0.0000000f);
        colore_tmp[50] = new Color3f(0.9960938f, 0.3085938f, 0.0000000f);
        colore_tmp[51] = new Color3f(0.9960938f, 0.2460938f, 0.0000000f);
        colore_tmp[52] = new Color3f(0.9960938f, 0.1835938f, 0.0000000f);
        colore_tmp[53] = new Color3f(0.9960938f, 0.1210938f, 0.0000000f);
        colore_tmp[54] = new Color3f(0.9960938f, 0.0585938f, 0.0000000f);
        colore_tmp[55] = new Color3f(0.9960938f, 0.0000000f, 0.0000000f);
        colore_tmp[56] = new Color3f(0.9335938f, 0.0000000f, 0.0000000f);
        colore_tmp[57] = new Color3f(0.8710938f, 0.0000000f, 0.0000000f);
        colore_tmp[58] = new Color3f(0.8085938f, 0.0000000f, 0.0000000f);
        colore_tmp[59] = new Color3f(0.7460938f, 0.0000000f, 0.0000000f);
        colore_tmp[60] = new Color3f(0.6835938f, 0.0000000f, 0.0000000f);
        colore_tmp[61] = new Color3f(0.6210938f, 0.0000000f, 0.0000000f);
        colore_tmp[62] = new Color3f(0.5585938f, 0.0000000f, 0.0000000f);
        colore_tmp[63] = new Color3f(0.4960938f, 0.0000000f, 0.0000000f);
        for(int i=0;i<64;i++)
        {
            JET64.Color3fValues.add(colore_tmp[i]);
        }
        ColorMapClass JET24=new ColorMapClass();
        JET24.ColorMap_name="JET24";
        JET24.ColorMap_space="RGB";
        // JET COLOR SCALE (copied from ..mtlb hehe
        colore_tmp = new Color3f[24];
        colore_tmp[0] = new Color3f(0.0000000f, 0.0000000f, 0.6484375f);
        colore_tmp[1] = new Color3f(0.0000000f, 0.0000000f, 0.8203125f);
        colore_tmp[2] = new Color3f(0.0000000f, 0.0000000f, 0.9960938f);
        colore_tmp[3] = new Color3f(0.0000000f, 0.1640625f, 0.9960938f);
        colore_tmp[4] = new Color3f(0.0000000f, 0.3320313f, 0.9960938f);
        colore_tmp[5] = new Color3f(0.0000000f, 0.4960938f, 0.9960938f);
        colore_tmp[6] = new Color3f(0.0000000f, 0.6640625f, 0.9960938f);
        colore_tmp[7] = new Color3f(0.0000000f, 0.8281250f, 0.9960938f);
        colore_tmp[8] = new Color3f(0.0000000f, 0.9960938f, 0.9960938f);
        colore_tmp[9] = new Color3f(0.1679688f, 0.9960938f, 0.9960938f);
        colore_tmp[10] = new Color3f(0.3320313f, 0.9960938f, 0.8281250f);
        colore_tmp[11] = new Color3f(0.4960938f, 0.9960938f, 0.6640625f);
        colore_tmp[12] = new Color3f(0.6640625f, 0.9960938f, 0.4960938f);
        colore_tmp[13] = new Color3f(0.8281250f, 0.9960938f, 0.3320313f);
        colore_tmp[14] = new Color3f(0.9960938f, 0.9960938f, 0.1679688f);
        colore_tmp[15] = new Color3f(0.9960938f, 0.9960938f, 0.0000000f);
        colore_tmp[16] = new Color3f(0.9960938f, 0.8281250f, 0.0000000f);
        colore_tmp[17] = new Color3f(0.9960938f, 0.6640625f, 0.0000000f);
        colore_tmp[18] = new Color3f(0.9960938f, 0.4960938f, 0.0000000f);
        colore_tmp[19] = new Color3f(0.9960938f, 0.3320313f, 0.0000000f);
        colore_tmp[20] = new Color3f(0.9960938f, 0.1640625f, 0.0000000f);
        colore_tmp[21] = new Color3f(0.9960938f, 0.0000000f, 0.0000000f);
        colore_tmp[22] = new Color3f(0.8203125f, 0.0000000f, 0.0000000f);
        colore_tmp[23] = new Color3f(0.6484375f, 0.0000000f, 0.0000000f);

        for(int i=0;i<24;i++)
        {
            JET24.Color3fValues.add(colore_tmp[i]);
        }
        ColorMapClass B_W_256=new ColorMapClass();
        B_W_256.ColorMap_name="B_W_256";
        B_W_256.ColorMap_space="RGB";
        colore_tmp = new Color3f[256];
        colore_tmp[0] = new Color3f(0.0000000f, 0.0000000f, 0.0000000f);
        colore_tmp[1] = new Color3f(0.0039216f, 0.0039216f, 0.0039216f);
        colore_tmp[2] = new Color3f(0.0078431f, 0.0078431f, 0.0078431f);
        colore_tmp[3] = new Color3f(0.0117647f, 0.0117647f, 0.0117647f);
        colore_tmp[4] = new Color3f(0.0156863f, 0.0156863f, 0.0156863f);
        colore_tmp[5] = new Color3f(0.0196078f, 0.0196078f, 0.0196078f);
        colore_tmp[6] = new Color3f(0.0235294f, 0.0235294f, 0.0235294f);
        colore_tmp[7] = new Color3f(0.0274510f, 0.0274510f, 0.0274510f);
        colore_tmp[8] = new Color3f(0.0313725f, 0.0313725f, 0.0313725f);
        colore_tmp[9] = new Color3f(0.0352941f, 0.0352941f, 0.0352941f);
        colore_tmp[10] = new Color3f(0.0392157f, 0.0392157f, 0.0392157f);
        colore_tmp[11] = new Color3f(0.0431373f, 0.0431373f, 0.0431373f);
        colore_tmp[12] = new Color3f(0.0470588f, 0.0470588f, 0.0470588f);
        colore_tmp[13] = new Color3f(0.0509804f, 0.0509804f, 0.0509804f);
        colore_tmp[14] = new Color3f(0.0549020f, 0.0549020f, 0.0549020f);
        colore_tmp[15] = new Color3f(0.0588235f, 0.0588235f, 0.0588235f);
        colore_tmp[16] = new Color3f(0.0627451f, 0.0627451f, 0.0627451f);
        colore_tmp[17] = new Color3f(0.0666667f, 0.0666667f, 0.0666667f);
        colore_tmp[18] = new Color3f(0.0705882f, 0.0705882f, 0.0705882f);
        colore_tmp[19] = new Color3f(0.0745098f, 0.0745098f, 0.0745098f);
        colore_tmp[20] = new Color3f(0.0784314f, 0.0784314f, 0.0784314f);
        colore_tmp[21] = new Color3f(0.0823529f, 0.0823529f, 0.0823529f);
        colore_tmp[22] = new Color3f(0.0862745f, 0.0862745f, 0.0862745f);
        colore_tmp[23] = new Color3f(0.0901961f, 0.0901961f, 0.0901961f);
        colore_tmp[24] = new Color3f(0.0941176f, 0.0941176f, 0.0941176f);
        colore_tmp[25] = new Color3f(0.0980392f, 0.0980392f, 0.0980392f);
        colore_tmp[26] = new Color3f(0.1019608f, 0.1019608f, 0.1019608f);
        colore_tmp[27] = new Color3f(0.1058824f, 0.1058824f, 0.1058824f);
        colore_tmp[28] = new Color3f(0.1098039f, 0.1098039f, 0.1098039f);
        colore_tmp[29] = new Color3f(0.1137255f, 0.1137255f, 0.1137255f);
        colore_tmp[30] = new Color3f(0.1176471f, 0.1176471f, 0.1176471f);
        colore_tmp[31] = new Color3f(0.1215686f, 0.1215686f, 0.1215686f);
        colore_tmp[32] = new Color3f(0.1254902f, 0.1254902f, 0.1254902f);
        colore_tmp[33] = new Color3f(0.1294118f, 0.1294118f, 0.1294118f);
        colore_tmp[34] = new Color3f(0.1333333f, 0.1333333f, 0.1333333f);
        colore_tmp[35] = new Color3f(0.1372549f, 0.1372549f, 0.1372549f);
        colore_tmp[36] = new Color3f(0.1411765f, 0.1411765f, 0.1411765f);
        colore_tmp[37] = new Color3f(0.1450980f, 0.1450980f, 0.1450980f);
        colore_tmp[38] = new Color3f(0.1490196f, 0.1490196f, 0.1490196f);
        colore_tmp[39] = new Color3f(0.1529412f, 0.1529412f, 0.1529412f);
        colore_tmp[40] = new Color3f(0.1568627f, 0.1568627f, 0.1568627f);
        colore_tmp[41] = new Color3f(0.1607843f, 0.1607843f, 0.1607843f);
        colore_tmp[42] = new Color3f(0.1647059f, 0.1647059f, 0.1647059f);
        colore_tmp[43] = new Color3f(0.1686275f, 0.1686275f, 0.1686275f);
        colore_tmp[44] = new Color3f(0.1725490f, 0.1725490f, 0.1725490f);
        colore_tmp[45] = new Color3f(0.1764706f, 0.1764706f, 0.1764706f);
        colore_tmp[46] = new Color3f(0.1803922f, 0.1803922f, 0.1803922f);
        colore_tmp[47] = new Color3f(0.1843137f, 0.1843137f, 0.1843137f);
        colore_tmp[48] = new Color3f(0.1882353f, 0.1882353f, 0.1882353f);
        colore_tmp[49] = new Color3f(0.1921569f, 0.1921569f, 0.1921569f);
        colore_tmp[50] = new Color3f(0.1960784f, 0.1960784f, 0.1960784f);
        colore_tmp[51] = new Color3f(0.2000000f, 0.2000000f, 0.2000000f);
        colore_tmp[52] = new Color3f(0.2039216f, 0.2039216f, 0.2039216f);
        colore_tmp[53] = new Color3f(0.2078431f, 0.2078431f, 0.2078431f);
        colore_tmp[54] = new Color3f(0.2117647f, 0.2117647f, 0.2117647f);
        colore_tmp[55] = new Color3f(0.2156863f, 0.2156863f, 0.2156863f);
        colore_tmp[56] = new Color3f(0.2196078f, 0.2196078f, 0.2196078f);
        colore_tmp[57] = new Color3f(0.2235294f, 0.2235294f, 0.2235294f);
        colore_tmp[58] = new Color3f(0.2274510f, 0.2274510f, 0.2274510f);
        colore_tmp[59] = new Color3f(0.2313725f, 0.2313725f, 0.2313725f);
        colore_tmp[60] = new Color3f(0.2352941f, 0.2352941f, 0.2352941f);
        colore_tmp[61] = new Color3f(0.2392157f, 0.2392157f, 0.2392157f);
        colore_tmp[62] = new Color3f(0.2431373f, 0.2431373f, 0.2431373f);
        colore_tmp[63] = new Color3f(0.2470588f, 0.2470588f, 0.2470588f);
        colore_tmp[64] = new Color3f(0.2509804f, 0.2509804f, 0.2509804f);
        colore_tmp[65] = new Color3f(0.2549020f, 0.2549020f, 0.2549020f);
        colore_tmp[66] = new Color3f(0.2588235f, 0.2588235f, 0.2588235f);
        colore_tmp[67] = new Color3f(0.2627451f, 0.2627451f, 0.2627451f);
        colore_tmp[68] = new Color3f(0.2666667f, 0.2666667f, 0.2666667f);
        colore_tmp[69] = new Color3f(0.2705882f, 0.2705882f, 0.2705882f);
        colore_tmp[70] = new Color3f(0.2745098f, 0.2745098f, 0.2745098f);
        colore_tmp[71] = new Color3f(0.2784314f, 0.2784314f, 0.2784314f);
        colore_tmp[72] = new Color3f(0.2823529f, 0.2823529f, 0.2823529f);
        colore_tmp[73] = new Color3f(0.2862745f, 0.2862745f, 0.2862745f);
        colore_tmp[74] = new Color3f(0.2901961f, 0.2901961f, 0.2901961f);
        colore_tmp[75] = new Color3f(0.2941176f, 0.2941176f, 0.2941176f);
        colore_tmp[76] = new Color3f(0.2980392f, 0.2980392f, 0.2980392f);
        colore_tmp[77] = new Color3f(0.3019608f, 0.3019608f, 0.3019608f);
        colore_tmp[78] = new Color3f(0.3058824f, 0.3058824f, 0.3058824f);
        colore_tmp[79] = new Color3f(0.3098039f, 0.3098039f, 0.3098039f);
        colore_tmp[80] = new Color3f(0.3137255f, 0.3137255f, 0.3137255f);
        colore_tmp[81] = new Color3f(0.3176471f, 0.3176471f, 0.3176471f);
        colore_tmp[82] = new Color3f(0.3215686f, 0.3215686f, 0.3215686f);
        colore_tmp[83] = new Color3f(0.3254902f, 0.3254902f, 0.3254902f);
        colore_tmp[84] = new Color3f(0.3294118f, 0.3294118f, 0.3294118f);
        colore_tmp[85] = new Color3f(0.3333333f, 0.3333333f, 0.3333333f);
        colore_tmp[86] = new Color3f(0.3372549f, 0.3372549f, 0.3372549f);
        colore_tmp[87] = new Color3f(0.3411765f, 0.3411765f, 0.3411765f);
        colore_tmp[88] = new Color3f(0.3450980f, 0.3450980f, 0.3450980f);
        colore_tmp[89] = new Color3f(0.3490196f, 0.3490196f, 0.3490196f);
        colore_tmp[90] = new Color3f(0.3529412f, 0.3529412f, 0.3529412f);
        colore_tmp[91] = new Color3f(0.3568627f, 0.3568627f, 0.3568627f);
        colore_tmp[92] = new Color3f(0.3607843f, 0.3607843f, 0.3607843f);
        colore_tmp[93] = new Color3f(0.3647059f, 0.3647059f, 0.3647059f);
        colore_tmp[94] = new Color3f(0.3686275f, 0.3686275f, 0.3686275f);
        colore_tmp[95] = new Color3f(0.3725490f, 0.3725490f, 0.3725490f);
        colore_tmp[96] = new Color3f(0.3764706f, 0.3764706f, 0.3764706f);
        colore_tmp[97] = new Color3f(0.3803922f, 0.3803922f, 0.3803922f);
        colore_tmp[98] = new Color3f(0.3843137f, 0.3843137f, 0.3843137f);
        colore_tmp[99] = new Color3f(0.3882353f, 0.3882353f, 0.3882353f);
        colore_tmp[100] = new Color3f(0.3921569f, 0.3921569f, 0.3921569f);
        colore_tmp[101] = new Color3f(0.3960784f, 0.3960784f, 0.3960784f);
        colore_tmp[102] = new Color3f(0.4000000f, 0.4000000f, 0.4000000f);
        colore_tmp[103] = new Color3f(0.4039216f, 0.4039216f, 0.4039216f);
        colore_tmp[104] = new Color3f(0.4078431f, 0.4078431f, 0.4078431f);
        colore_tmp[105] = new Color3f(0.4117647f, 0.4117647f, 0.4117647f);
        colore_tmp[106] = new Color3f(0.4156863f, 0.4156863f, 0.4156863f);
        colore_tmp[107] = new Color3f(0.4196078f, 0.4196078f, 0.4196078f);
        colore_tmp[108] = new Color3f(0.4235294f, 0.4235294f, 0.4235294f);
        colore_tmp[109] = new Color3f(0.4274510f, 0.4274510f, 0.4274510f);
        colore_tmp[110] = new Color3f(0.4313725f, 0.4313725f, 0.4313725f);
        colore_tmp[111] = new Color3f(0.4352941f, 0.4352941f, 0.4352941f);
        colore_tmp[112] = new Color3f(0.4392157f, 0.4392157f, 0.4392157f);
        colore_tmp[113] = new Color3f(0.4431373f, 0.4431373f, 0.4431373f);
        colore_tmp[114] = new Color3f(0.4470588f, 0.4470588f, 0.4470588f);
        colore_tmp[115] = new Color3f(0.4509804f, 0.4509804f, 0.4509804f);
        colore_tmp[116] = new Color3f(0.4549020f, 0.4549020f, 0.4549020f);
        colore_tmp[117] = new Color3f(0.4588235f, 0.4588235f, 0.4588235f);
        colore_tmp[118] = new Color3f(0.4627451f, 0.4627451f, 0.4627451f);
        colore_tmp[119] = new Color3f(0.4666667f, 0.4666667f, 0.4666667f);
        colore_tmp[120] = new Color3f(0.4705882f, 0.4705882f, 0.4705882f);
        colore_tmp[121] = new Color3f(0.4745098f, 0.4745098f, 0.4745098f);
        colore_tmp[122] = new Color3f(0.4784314f, 0.4784314f, 0.4784314f);
        colore_tmp[123] = new Color3f(0.4823529f, 0.4823529f, 0.4823529f);
        colore_tmp[124] = new Color3f(0.4862745f, 0.4862745f, 0.4862745f);
        colore_tmp[125] = new Color3f(0.4901961f, 0.4901961f, 0.4901961f);
        colore_tmp[126] = new Color3f(0.4941176f, 0.4941176f, 0.4941176f);
        colore_tmp[127] = new Color3f(0.4980392f, 0.4980392f, 0.4980392f);
        colore_tmp[128] = new Color3f(0.5019608f, 0.5019608f, 0.5019608f);
        colore_tmp[129] = new Color3f(0.5058824f, 0.5058824f, 0.5058824f);
        colore_tmp[130] = new Color3f(0.5098039f, 0.5098039f, 0.5098039f);
        colore_tmp[131] = new Color3f(0.5137255f, 0.5137255f, 0.5137255f);
        colore_tmp[132] = new Color3f(0.5176471f, 0.5176471f, 0.5176471f);
        colore_tmp[133] = new Color3f(0.5215686f, 0.5215686f, 0.5215686f);
        colore_tmp[134] = new Color3f(0.5254902f, 0.5254902f, 0.5254902f);
        colore_tmp[135] = new Color3f(0.5294118f, 0.5294118f, 0.5294118f);
        colore_tmp[136] = new Color3f(0.5333333f, 0.5333333f, 0.5333333f);
        colore_tmp[137] = new Color3f(0.5372549f, 0.5372549f, 0.5372549f);
        colore_tmp[138] = new Color3f(0.5411765f, 0.5411765f, 0.5411765f);
        colore_tmp[139] = new Color3f(0.5450980f, 0.5450980f, 0.5450980f);
        colore_tmp[140] = new Color3f(0.5490196f, 0.5490196f, 0.5490196f);
        colore_tmp[141] = new Color3f(0.5529412f, 0.5529412f, 0.5529412f);
        colore_tmp[142] = new Color3f(0.5568627f, 0.5568627f, 0.5568627f);
        colore_tmp[143] = new Color3f(0.5607843f, 0.5607843f, 0.5607843f);
        colore_tmp[144] = new Color3f(0.5647059f, 0.5647059f, 0.5647059f);
        colore_tmp[145] = new Color3f(0.5686275f, 0.5686275f, 0.5686275f);
        colore_tmp[146] = new Color3f(0.5725490f, 0.5725490f, 0.5725490f);
        colore_tmp[147] = new Color3f(0.5764706f, 0.5764706f, 0.5764706f);
        colore_tmp[148] = new Color3f(0.5803922f, 0.5803922f, 0.5803922f);
        colore_tmp[149] = new Color3f(0.5843137f, 0.5843137f, 0.5843137f);
        colore_tmp[150] = new Color3f(0.5882353f, 0.5882353f, 0.5882353f);
        colore_tmp[151] = new Color3f(0.5921569f, 0.5921569f, 0.5921569f);
        colore_tmp[152] = new Color3f(0.5960784f, 0.5960784f, 0.5960784f);
        colore_tmp[153] = new Color3f(0.6000000f, 0.6000000f, 0.6000000f);
        colore_tmp[154] = new Color3f(0.6039216f, 0.6039216f, 0.6039216f);
        colore_tmp[155] = new Color3f(0.6078431f, 0.6078431f, 0.6078431f);
        colore_tmp[156] = new Color3f(0.6117647f, 0.6117647f, 0.6117647f);
        colore_tmp[157] = new Color3f(0.6156863f, 0.6156863f, 0.6156863f);
        colore_tmp[158] = new Color3f(0.6196078f, 0.6196078f, 0.6196078f);
        colore_tmp[159] = new Color3f(0.6235294f, 0.6235294f, 0.6235294f);
        colore_tmp[160] = new Color3f(0.6274510f, 0.6274510f, 0.6274510f);
        colore_tmp[161] = new Color3f(0.6313725f, 0.6313725f, 0.6313725f);
        colore_tmp[162] = new Color3f(0.6352941f, 0.6352941f, 0.6352941f);
        colore_tmp[163] = new Color3f(0.6392157f, 0.6392157f, 0.6392157f);
        colore_tmp[164] = new Color3f(0.6431373f, 0.6431373f, 0.6431373f);
        colore_tmp[165] = new Color3f(0.6470588f, 0.6470588f, 0.6470588f);
        colore_tmp[166] = new Color3f(0.6509804f, 0.6509804f, 0.6509804f);
        colore_tmp[167] = new Color3f(0.6549020f, 0.6549020f, 0.6549020f);
        colore_tmp[168] = new Color3f(0.6588235f, 0.6588235f, 0.6588235f);
        colore_tmp[169] = new Color3f(0.6627451f, 0.6627451f, 0.6627451f);
        colore_tmp[170] = new Color3f(0.6666667f, 0.6666667f, 0.6666667f);
        colore_tmp[171] = new Color3f(0.6705882f, 0.6705882f, 0.6705882f);
        colore_tmp[172] = new Color3f(0.6745098f, 0.6745098f, 0.6745098f);
        colore_tmp[173] = new Color3f(0.6784314f, 0.6784314f, 0.6784314f);
        colore_tmp[174] = new Color3f(0.6823529f, 0.6823529f, 0.6823529f);
        colore_tmp[175] = new Color3f(0.6862745f, 0.6862745f, 0.6862745f);
        colore_tmp[176] = new Color3f(0.6901961f, 0.6901961f, 0.6901961f);
        colore_tmp[177] = new Color3f(0.6941176f, 0.6941176f, 0.6941176f);
        colore_tmp[178] = new Color3f(0.6980392f, 0.6980392f, 0.6980392f);
        colore_tmp[179] = new Color3f(0.7019608f, 0.7019608f, 0.7019608f);
        colore_tmp[180] = new Color3f(0.7058824f, 0.7058824f, 0.7058824f);
        colore_tmp[181] = new Color3f(0.7098039f, 0.7098039f, 0.7098039f);
        colore_tmp[182] = new Color3f(0.7137255f, 0.7137255f, 0.7137255f);
        colore_tmp[183] = new Color3f(0.7176471f, 0.7176471f, 0.7176471f);
        colore_tmp[184] = new Color3f(0.7215686f, 0.7215686f, 0.7215686f);
        colore_tmp[185] = new Color3f(0.7254902f, 0.7254902f, 0.7254902f);
        colore_tmp[186] = new Color3f(0.7294118f, 0.7294118f, 0.7294118f);
        colore_tmp[187] = new Color3f(0.7333333f, 0.7333333f, 0.7333333f);
        colore_tmp[188] = new Color3f(0.7372549f, 0.7372549f, 0.7372549f);
        colore_tmp[189] = new Color3f(0.7411765f, 0.7411765f, 0.7411765f);
        colore_tmp[190] = new Color3f(0.7450980f, 0.7450980f, 0.7450980f);
        colore_tmp[191] = new Color3f(0.7490196f, 0.7490196f, 0.7490196f);
        colore_tmp[192] = new Color3f(0.7529412f, 0.7529412f, 0.7529412f);
        colore_tmp[193] = new Color3f(0.7568627f, 0.7568627f, 0.7568627f);
        colore_tmp[194] = new Color3f(0.7607843f, 0.7607843f, 0.7607843f);
        colore_tmp[195] = new Color3f(0.7647059f, 0.7647059f, 0.7647059f);
        colore_tmp[196] = new Color3f(0.7686275f, 0.7686275f, 0.7686275f);
        colore_tmp[197] = new Color3f(0.7725490f, 0.7725490f, 0.7725490f);
        colore_tmp[198] = new Color3f(0.7764706f, 0.7764706f, 0.7764706f);
        colore_tmp[199] = new Color3f(0.7803922f, 0.7803922f, 0.7803922f);
        colore_tmp[200] = new Color3f(0.7843137f, 0.7843137f, 0.7843137f);
        colore_tmp[201] = new Color3f(0.7882353f, 0.7882353f, 0.7882353f);
        colore_tmp[202] = new Color3f(0.7921569f, 0.7921569f, 0.7921569f);
        colore_tmp[203] = new Color3f(0.7960784f, 0.7960784f, 0.7960784f);
        colore_tmp[204] = new Color3f(0.8000000f, 0.8000000f, 0.8000000f);
        colore_tmp[205] = new Color3f(0.8039216f, 0.8039216f, 0.8039216f);
        colore_tmp[206] = new Color3f(0.8078431f, 0.8078431f, 0.8078431f);
        colore_tmp[207] = new Color3f(0.8117647f, 0.8117647f, 0.8117647f);
        colore_tmp[208] = new Color3f(0.8156863f, 0.8156863f, 0.8156863f);
        colore_tmp[209] = new Color3f(0.8196078f, 0.8196078f, 0.8196078f);
        colore_tmp[210] = new Color3f(0.8235294f, 0.8235294f, 0.8235294f);
        colore_tmp[211] = new Color3f(0.8274510f, 0.8274510f, 0.8274510f);
        colore_tmp[212] = new Color3f(0.8313725f, 0.8313725f, 0.8313725f);
        colore_tmp[213] = new Color3f(0.8352941f, 0.8352941f, 0.8352941f);
        colore_tmp[214] = new Color3f(0.8392157f, 0.8392157f, 0.8392157f);
        colore_tmp[215] = new Color3f(0.8431373f, 0.8431373f, 0.8431373f);
        colore_tmp[216] = new Color3f(0.8470588f, 0.8470588f, 0.8470588f);
        colore_tmp[217] = new Color3f(0.8509804f, 0.8509804f, 0.8509804f);
        colore_tmp[218] = new Color3f(0.8549020f, 0.8549020f, 0.8549020f);
        colore_tmp[219] = new Color3f(0.8588235f, 0.8588235f, 0.8588235f);
        colore_tmp[220] = new Color3f(0.8627451f, 0.8627451f, 0.8627451f);
        colore_tmp[221] = new Color3f(0.8666667f, 0.8666667f, 0.8666667f);
        colore_tmp[222] = new Color3f(0.8705882f, 0.8705882f, 0.8705882f);
        colore_tmp[223] = new Color3f(0.8745098f, 0.8745098f, 0.8745098f);
        colore_tmp[224] = new Color3f(0.8784314f, 0.8784314f, 0.8784314f);
        colore_tmp[225] = new Color3f(0.8823529f, 0.8823529f, 0.8823529f);
        colore_tmp[226] = new Color3f(0.8862745f, 0.8862745f, 0.8862745f);
        colore_tmp[227] = new Color3f(0.8901961f, 0.8901961f, 0.8901961f);
        colore_tmp[228] = new Color3f(0.8941176f, 0.8941176f, 0.8941176f);
        colore_tmp[229] = new Color3f(0.8980392f, 0.8980392f, 0.8980392f);
        colore_tmp[230] = new Color3f(0.9019608f, 0.9019608f, 0.9019608f);
        colore_tmp[231] = new Color3f(0.9058824f, 0.9058824f, 0.9058824f);
        colore_tmp[232] = new Color3f(0.9098039f, 0.9098039f, 0.9098039f);
        colore_tmp[233] = new Color3f(0.9137255f, 0.9137255f, 0.9137255f);
        colore_tmp[234] = new Color3f(0.9176471f, 0.9176471f, 0.9176471f);
        colore_tmp[235] = new Color3f(0.9215686f, 0.9215686f, 0.9215686f);
        colore_tmp[236] = new Color3f(0.9254902f, 0.9254902f, 0.9254902f);
        colore_tmp[237] = new Color3f(0.9294118f, 0.9294118f, 0.9294118f);
        colore_tmp[238] = new Color3f(0.9333333f, 0.9333333f, 0.9333333f);
        colore_tmp[239] = new Color3f(0.9372549f, 0.9372549f, 0.9372549f);
        colore_tmp[240] = new Color3f(0.9411765f, 0.9411765f, 0.9411765f);
        colore_tmp[241] = new Color3f(0.9450980f, 0.9450980f, 0.9450980f);
        colore_tmp[242] = new Color3f(0.9490196f, 0.9490196f, 0.9490196f);
        colore_tmp[243] = new Color3f(0.9529412f, 0.9529412f, 0.9529412f);
        colore_tmp[244] = new Color3f(0.9568627f, 0.9568627f, 0.9568627f);
        colore_tmp[245] = new Color3f(0.9607843f, 0.9607843f, 0.9607843f);
        colore_tmp[246] = new Color3f(0.9647059f, 0.9647059f, 0.9647059f);
        colore_tmp[247] = new Color3f(0.9686275f, 0.9686275f, 0.9686275f);
        colore_tmp[248] = new Color3f(0.9725490f, 0.9725490f, 0.9725490f);
        colore_tmp[249] = new Color3f(0.9764706f, 0.9764706f, 0.9764706f);
        colore_tmp[250] = new Color3f(0.9803922f, 0.9803922f, 0.9803922f);
        colore_tmp[251] = new Color3f(0.9843137f, 0.9843137f, 0.9843137f);
        colore_tmp[252] = new Color3f(0.9882353f, 0.9882353f, 0.9882353f);
        colore_tmp[253] = new Color3f(0.9921569f, 0.9921569f, 0.9921569f);
        colore_tmp[254] = new Color3f(0.9960784f, 0.9960784f, 0.9960784f);
        colore_tmp[255] = new Color3f(1.0000000f, 1.0000000f, 1.0000000f);
        for(int i=0;i<256;i++)
        {
            B_W_256.Color3fValues.add(colore_tmp[i]);
        }
        ColorScaleGlobal.add(HSV240);
        ColorScaleGlobal.add(JET64);
        ColorScaleGlobal.add(JET24);
        ColorScaleGlobal.add(B_W_256);
    }

    public void set_rock_type(String rockname, int blocknumber) {
        boolean nuovo = true;
        int type = -1;
//        if (blocknumber == 0) {
//            rocksnames.add(rockname);
//            type = rocksnames.size();
//            RockType[blocknumber] = type;
//        } else {
        for (int i = 0; i < rocksnames.size(); i++) {
            String test = (String) rocksnames.get(i);
            if (rockname.equals(test)) {
                nuovo = false;
                type = i + 1;
            }
        }
        if (nuovo) {
            rocksnames.add(rockname);
            type = rocksnames.size();
            RockType[blocknumber] = type;
        } else {
            RockType[blocknumber] = type;
        }
//        }

//Collections.sort(rocksnames);
        RockType[blocknumber] = RockType[blocknumber] - 1;
    }

    public ArrayList mylineAL(String lineainput) {
        ArrayList myline = new ArrayList();
        int tot_lung = lineainput.length();
        int inizio = 0;
        int fine = 0;
        String chiave = ",";
        while (fine != -1) {
            fine = lineainput.indexOf(chiave, inizio);
            if (fine > 0) {
                String sottostringa = lineainput.substring(inizio, fine);
                myline.add(sottostringa);
                inizio = fine + 1;
            }
        }
        String sottostringa = lineainput.substring(inizio, tot_lung);
        myline.add(sottostringa);
        return myline;
    }

public boolean read_INCON_file(File file, int incon_type) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea;
        String linea2 = "";
        String linea_tmp = "";
        //scanning the file to see how many blocks it consists of....
        double[][] tmp_values = new double[1][1];
        int n_var = 0;
        boolean read2lines = true;
        String[] INCON_name = new String[1];
        String[] INCON_MU = new String[1];
        Boolean header = false;
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();
            if (!linea.contains("INCON")) {
                String error = "The file is not a valid INCON file";
                JOptionPane.showMessageDialog(null, error);
                return false;
            }

            int n_var_incon = 0;
            int pos_var_name = -1;

            if (linea.contains("TOUGH2ViewerHeader")) {
                header = true;
                pos_var_name = linea.lastIndexOf("TOUGH2ViewerHeader") + 18;
                String[] tmp = JoeStringUtils1.parseSpace(linea.substring(pos_var_name));
                n_var_incon = tmp.length / 2;
                INCON_name = new String[n_var_incon];
                INCON_MU = new String[n_var_incon];
                for (int i = 0; i < n_var_incon; i++) {
                    INCON_name[i] = tmp[i * 2];
                    INCON_MU[i] = tmp[i * 2 + 1];
                }
            }
            boolean endfile = true;

            int i_incon = 0;
            if (incon_type == 0) {
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    //if (linea.startsWith(" ") && linea.substring(6, 7) != " ") {
                    //    linea = linea.substring(1);//this remove the first space..
                    //}
                    if (read2lines) {
                        linea2 = (String) dis.readLine();
                    }
                    if (i_incon == 0) {
                        if (read2lines && linea2.contains(BlockNames[i_incon + 1])) {
                            linea_tmp = linea2;
                            if (linea_tmp.startsWith(" ")) {
                                linea_tmp = linea_tmp.substring(1);//this remove the first space..
                            }
                            read2lines = false;
                        }
                    }
                    if (read2lines) {
                        linea = linea + " " + linea2;
                    }
                    String[] lineaarray = JoeStringUtils1.parseSpace(linea.substring(5));

                    if (i_incon == 0) {
                        n_var = lineaarray.length;
                        tmp_values = new double[nxyz][n_var];
                        for (int i = 0; i < n_var; i++) {
                            tmp_values[i_incon][i] = Double.valueOf(lineaarray[i]);
                        }
                    } else {
                        if (n_var != lineaarray.length) {
                            //
                            String error = "At eleme=[" + Integer.toString(i_incon) + "]we have different number of values...";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            return false;
                        }
                        for (int i = 0; i < n_var; i++) {
                            tmp_values[i_incon][i] = Double.valueOf(lineaarray[i]);
                        }
                    }

                    i_incon++;
                    //here we recover the lost line...just the for the first losted one
                    if (i_incon == 1 && read2lines == false) {
                        String[] lineaarray2 = JoeStringUtils1.parseSpace(linea_tmp.substring(5));
                        for (int i = 0; i < n_var; i++) {
                            tmp_values[i_incon][i] = Double.valueOf(lineaarray2[i]);
                        }
                        i_incon++;
                    }

                }
            } else if (incon_type == 1) {
                n_var = 12;
                tmp_values = new double[nxyz][n_var];
                INCON_STR = new String[nxyz][3];
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    INCON_STR[i_incon][0] = linea;
                    String v1 = linea.substring(5, 10);
                    String v2 = linea.substring(10, 15);
                    if (v1.contentEquals("     ")) {
                        v1 = "0.0";
                    }
                    if (v2.contentEquals("     ")) {
                        v2 = "0.0";
                    }
                    tmp_values[i_incon][0] = Double.parseDouble(v1);
                    tmp_values[i_incon][1] = Double.parseDouble(v2);
                    tmp_values[i_incon][2] = Double.parseDouble(linea.substring(15, 30));
                    tmp_values[i_incon][3] = Double.parseDouble(linea.substring(30, 45));
                    tmp_values[i_incon][4] = Double.parseDouble(linea.substring(45, 60));
                    tmp_values[i_incon][5] = Double.parseDouble(linea.substring(60, 75));
                    tmp_values[i_incon][6] = Double.parseDouble(linea.substring(75, 77));

                    linea2 = (String) dis.readLine();
                    INCON_STR[i_incon][1] = linea2;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    tmp_values[i_incon][7] = Double.parseDouble(linea2.substring(0, 20));
                    tmp_values[i_incon][8] = Double.parseDouble(linea2.substring(20, 40));
                    tmp_values[i_incon][9] = Double.parseDouble(linea2.substring(40, 60));
                    tmp_values[i_incon][10] = Double.parseDouble(linea2.substring(60, 80));

                    String linea3 = (String) dis.readLine();
                    INCON_STR[i_incon][2] = linea3;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    tmp_values[i_incon][11] = Double.parseDouble(linea3.substring(0, 20));

                    i_incon++;
                }
            } else if (incon_type == 2) {
                n_var = 10;
                tmp_values = new double[nxyz][n_var];
                INCON_STR = new String[nxyz][3];
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    INCON_STR[i_incon][0] = linea;
                    String v1 = linea.substring(5, 10);
                    String v2 = linea.substring(10, 15);
                    if (v1.contentEquals("     ")) {
                        v1 = "0.0";
                    }
                    if (v2.contentEquals("     ")) {
                        v2 = "0.0";
                    }
                    tmp_values[i_incon][0] = Double.parseDouble(v1);
                    tmp_values[i_incon][1] = Double.parseDouble(v2);
                    tmp_values[i_incon][2] = Double.parseDouble(linea.substring(15, 30));
                    tmp_values[i_incon][3] = Double.parseDouble(linea.substring(30, 32));
                    linea2 = (String) dis.readLine();
                    INCON_STR[i_incon][1] = linea2;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }

                    tmp_values[i_incon][4] = Double.parseDouble(linea2.substring(0, 20));
                    tmp_values[i_incon][5] = Double.parseDouble(linea2.substring(20, 40));
                    tmp_values[i_incon][6] = Double.parseDouble(linea2.substring(40, 60));
                    tmp_values[i_incon][7] = Double.parseDouble(linea2.substring(60, 80));

                    String linea3 = (String) dis.readLine();
                    INCON_STR[i_incon][2] = linea3;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    tmp_values[i_incon][8] = Double.parseDouble(linea3.substring(0, 20));
                    tmp_values[i_incon][9] = Double.parseDouble(linea3.substring(20, 40));
                    i_incon++;
                }
            } else if (incon_type == 3) {
                n_var = 6;
                tmp_values = new double[nxyz][n_var];
                INCON_STR = new String[nxyz][3];
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    INCON_STR[i_incon][0] = linea;
                    String v1 = linea.substring(15, 30);
                    String v2 = linea.substring(30, 32);
                    if (v1.contentEquals("     ")) {
                        v1 = "0.0";
                    }
                    if (v2.contentEquals("     ")) {
                        v2 = "0.0";
                    }
                    tmp_values[i_incon][0] = Double.parseDouble(v1);
                    tmp_values[i_incon][1] = Double.parseDouble(v2);
                    //tmp_values[i_incon][2]=Double.parseDouble(linea.substring(15, 30));
                    //tmp_values[i_incon][3]=Double.parseDouble(linea.substring(30, 32));
                    linea2 = (String) dis.readLine();
                    INCON_STR[i_incon][1] = linea2;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }

                    tmp_values[i_incon][2] = Double.parseDouble(linea2.substring(0, 20));
                    tmp_values[i_incon][3] = Double.parseDouble(linea2.substring(20, 40));
                    tmp_values[i_incon][4] = Double.parseDouble(linea2.substring(40, 60));
                    tmp_values[i_incon][5] = Double.parseDouble(linea2.substring(60, 80));

//                    String linea3 = (String) dis.readLine();
//                    INCON_STR[i_incon][2]=linea3;
//                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
//                        break;
//                    }
//                    tmp_values[i_incon][8]=Double.parseDouble(linea3.substring(0, 20));
//                    tmp_values[i_incon][9]=Double.parseDouble(linea3.substring(20, 40));
                    i_incon++;
                }
            }
            if (i_incon != nxyz) {
                String error = "Number of INCON differ from number of MESH file";
                JOptionPane.showMessageDialog(null, error);
                return false;
            }
            //adding points..
            String var_name[] = new String[n_var];

            for (int i = 0; i < n_var; i++) {
                var_name[i] = filename + "_" + Integer.toString(i);
            }
            int offset = var_name.length;

            int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
            double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i] = dataArray[i_b][i_t][i];
                    }

                }
            }
            if (header && n_var == n_var_incon) {
                Tough2Viewer.dataobj.addVariableName(INCON_name);
                Tough2Viewer.dataobj.addVariableNameUM(INCON_MU);
            } else {
                Tough2Viewer.dataobj.addVariableName(var_name);
                Tough2Viewer.dataobj.addVariableNameUM(var_name);
            }
            float[] Times_tmp = new float[timesteps];
            for (int i_t = 0; i_t < timesteps; i_t++) {
                Times_tmp[i_t] = Times[i_t];
            }
            Tough2Viewer.dataobj.dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables - offset; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray[i_b][i_t][i] = dataArray_tmp[i_b][i_t][i];
                    }

                }
            }
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < n_var; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        Tough2Viewer.dataobj.set_dataArray(i_b, i_t, i + number_of_variables - offset, (float) tmp_values[i_b][i]);
                    }
                }
            }
            for (int i_t = 0; i_t < timesteps; i_t++) {
                Times[i_t] = Times_tmp[i_t];
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        set_dataLoaded(true);
        set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        set_INIT_ROI();
        return true;
    }
public boolean read_INCON_file2(File file, int incon_type) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea;
        String linea2 = "";
        String linea_total = "";
        //scanning the file to see how many blocks it consists of....
        double[][] tmp_values = new double[1][1];
        int n_var = 0;
        boolean read_multiple_lines = true;
        String[] INCON_name = new String[1];
        String[] INCON_MU = new String[1];
        Boolean header = false;
        int[] numbers=new int[n_var];
        int n_numbers=0;
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();
            if (!linea.contains("INCON")) {
                String error = "The file is not a valid INCON file";
                JOptionPane.showMessageDialog(null, error);
                return false;
            }

            int n_var_incon = 0;
            int pos_var_name = -1;

            if (linea.contains("TOUGH2ViewerHeader")) {
                header = true;
                pos_var_name = linea.lastIndexOf("TOUGH2ViewerHeader") + 18;
                String[] tmp = JoeStringUtils1.parseSpace(linea.substring(pos_var_name));
                n_var_incon = tmp.length / 2;
                INCON_name = new String[n_var_incon];
                INCON_MU = new String[n_var_incon];
                for (int i = 0; i < n_var_incon; i++) {
                    INCON_name[i] = tmp[i * 2];
                    INCON_MU[i] = tmp[i * 2 + 1];
                }
            }
            boolean endfile = true;

            int i_incon = 0;
            linea = (String) dis.readLine();//First line reading.
            if (incon_type == 0) {
                while (dis.available() != 0 && endfile && i_incon < nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    while(true)
                    {
                        linea2 = (String) dis.readLine();
                        //if (linea2.length() < 5 || linea2.contains("+++") || linea2 == null|| linea2.startsWith("     "))
                        if (linea2.length() <= 5 || linea2.contains("+++") || linea2 == null)
                        {
                            endfile=false;
                            break;
                        }
                        
                        if(i_incon<nxyz-1){
                            if (linea2.contains(BlockNames[i_incon + 1]))
                            {
                                break;
                            }    
                        }
                        
                        
                        if(linea.contains(","))
                        {
                            linea=linea+","+linea2;
                        }
                        else
                        {
                            linea+=linea2;
                        }
                    }
                    String[] lineaarray;
                    if(linea.contains(","))
                    {
                        lineaarray= JoeStringUtils1.parseCSV(linea.substring(6));
                    }else
                    {
                        lineaarray= JoeStringUtils1.parseSpace(linea.substring(5));
                    }
                    linea=linea2;
                    if (i_incon == 0)
                    {
                        n_var = lineaarray.length;
                        //Here we must check for STRINGs VALUES!
                        numbers=new int[n_var];
                        for (int i = 0; i < n_var; i++)
                        {
                            if(isNumeric(lineaarray[i]))
                            {
                                numbers[i]=1;
                                n_numbers++;
                            }
                            else
                            {
                                numbers[i]=0;
                            }
                        }
                        //
                        tmp_values = new double[nxyz][n_var];
                        n_numbers=0;
                        for (int i = 0; i < n_var; i++)
                        {
                            if(numbers[i]==1)
                            {
                                
                                tmp_values[i_incon][i] = Double.valueOf(lineaarray[i]);
                                n_numbers++;
                            }
                            else
                            {
                                //adding code and variables for code values...
                            }
                            
                        }
                    }
                    else
                    {
                        if (n_var != lineaarray.length)
                        {
                            //
                            String error = "At eleme=[" + Integer.toString(i_incon) + "]we have different number of values...";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            return false;
                        }
                        n_numbers=0;
                        for (int i = 0; i < n_var; i++) {
                            if(numbers[i]==1)
                            {
                                if(isNumeric(lineaarray[i]))
                                {
                                    tmp_values[i_incon][i] = Double.valueOf(lineaarray[i]);
                                }else
                                {
                                    tmp_values[i_incon][i]=-1;
                                }
                                n_numbers++;
                            }
                            else
                            {
                                //adding code and variables for code values...
                            }
                        }
                    }
                    i_incon++;
               
               

                }
            } else if (incon_type == 1) {
                n_var = 12;
                tmp_values = new double[nxyz][n_var];
                INCON_STR = new String[nxyz][3];
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    INCON_STR[i_incon][0] = linea;
                    String v1 = linea.substring(5, 10);
                    String v2 = linea.substring(10, 15);
                    if (v1.contentEquals("     ")) {
                        v1 = "0.0";
                    }
                    if (v2.contentEquals("     ")) {
                        v2 = "0.0";
                    }
                    tmp_values[i_incon][0] = Double.parseDouble(v1);
                    tmp_values[i_incon][1] = Double.parseDouble(v2);
                    tmp_values[i_incon][2] = Double.parseDouble(linea.substring(15, 30));
                    tmp_values[i_incon][3] = Double.parseDouble(linea.substring(30, 45));
                    tmp_values[i_incon][4] = Double.parseDouble(linea.substring(45, 60));
                    tmp_values[i_incon][5] = Double.parseDouble(linea.substring(60, 75));
                    tmp_values[i_incon][6] = Double.parseDouble(linea.substring(75, 77));

                    linea2 = (String) dis.readLine();
                    INCON_STR[i_incon][1] = linea2;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    tmp_values[i_incon][7] = Double.parseDouble(linea2.substring(0, 20));
                    tmp_values[i_incon][8] = Double.parseDouble(linea2.substring(20, 40));
                    tmp_values[i_incon][9] = Double.parseDouble(linea2.substring(40, 60));
                    tmp_values[i_incon][10] = Double.parseDouble(linea2.substring(60, 80));

                    String linea3 = (String) dis.readLine();
                    INCON_STR[i_incon][2] = linea3;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    tmp_values[i_incon][11] = Double.parseDouble(linea3.substring(0, 20));

                    i_incon++;
                }
            } else if (incon_type == 2) {
                n_var = 10;
                tmp_values = new double[nxyz][n_var];
                INCON_STR = new String[nxyz][3];
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    INCON_STR[i_incon][0] = linea;
                    String v1 = linea.substring(5, 10);
                    String v2 = linea.substring(10, 15);
                    if (v1.contentEquals("     ")) {
                        v1 = "0.0";
                    }
                    if (v2.contentEquals("     ")) {
                        v2 = "0.0";
                    }
                    tmp_values[i_incon][0] = Double.parseDouble(v1);
                    tmp_values[i_incon][1] = Double.parseDouble(v2);
                    tmp_values[i_incon][2] = Double.parseDouble(linea.substring(15, 30));
                    tmp_values[i_incon][3] = Double.parseDouble(linea.substring(30, 32));
                    linea2 = (String) dis.readLine();
                    INCON_STR[i_incon][1] = linea2;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }

                    tmp_values[i_incon][4] = Double.parseDouble(linea2.substring(0, 20));
                    tmp_values[i_incon][5] = Double.parseDouble(linea2.substring(20, 40));
                    tmp_values[i_incon][6] = Double.parseDouble(linea2.substring(40, 60));
                    tmp_values[i_incon][7] = Double.parseDouble(linea2.substring(60, 80));

                    String linea3 = (String) dis.readLine();
                    INCON_STR[i_incon][2] = linea3;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    tmp_values[i_incon][8] = Double.parseDouble(linea3.substring(0, 20));
                    tmp_values[i_incon][9] = Double.parseDouble(linea3.substring(20, 40));
                    i_incon++;
                }
            } else if (incon_type == 3) {
                n_var = 6;
                tmp_values = new double[nxyz][n_var];
                INCON_STR = new String[nxyz][3];
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    INCON_STR[i_incon][0] = linea;
                    String v1 = linea.substring(15, 30);
                    String v2 = linea.substring(30, 32);
                    if (v1.contentEquals("     ")) {
                        v1 = "0.0";
                    }
                    if (v2.contentEquals("     ")) {
                        v2 = "0.0";
                    }
                    tmp_values[i_incon][0] = Double.parseDouble(v1);
                    tmp_values[i_incon][1] = Double.parseDouble(v2);
                    //tmp_values[i_incon][2]=Double.parseDouble(linea.substring(15, 30));
                    //tmp_values[i_incon][3]=Double.parseDouble(linea.substring(30, 32));
                    linea2 = (String) dis.readLine();
                    INCON_STR[i_incon][1] = linea2;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }

                    tmp_values[i_incon][2] = Double.parseDouble(linea2.substring(0, 20));
                    tmp_values[i_incon][3] = Double.parseDouble(linea2.substring(20, 40));
                    tmp_values[i_incon][4] = Double.parseDouble(linea2.substring(40, 60));
                    tmp_values[i_incon][5] = Double.parseDouble(linea2.substring(60, 80));

//                    String linea3 = (String) dis.readLine();
//                    INCON_STR[i_incon][2]=linea3;
//                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
//                        break;
//                    }
//                    tmp_values[i_incon][8]=Double.parseDouble(linea3.substring(0, 20));
//                    tmp_values[i_incon][9]=Double.parseDouble(linea3.substring(20, 40));
                    i_incon++;
                }
            }
            if (i_incon != nxyz) {
                String error = "Number of INCON differ from number of MESH file";
                JOptionPane.showMessageDialog(null, error);
                return false;
            }
            //adding points..
            String var_name[] = new String[n_var];

            for (int i = 0; i < n_var; i++) {
                var_name[i] = filename + "_" + Integer.toString(i);
            }
            int offset = var_name.length;

            int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
            double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i] = dataArray[i_b][i_t][i];
                    }

                }
            }
            if (header && n_var == n_var_incon) {
                Tough2Viewer.dataobj.addVariableName(INCON_name);
                Tough2Viewer.dataobj.addVariableNameUM(INCON_MU);
            } else {
                Tough2Viewer.dataobj.addVariableName(var_name);
                Tough2Viewer.dataobj.addVariableNameUM(var_name);
            }
            float[] Times_tmp = new float[timesteps];
            for (int i_t = 0; i_t < timesteps; i_t++) {
                Times_tmp[i_t] = Times[i_t];
            }
            Tough2Viewer.dataobj.dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables - offset; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray[i_b][i_t][i] = dataArray_tmp[i_b][i_t][i];
                    }

                }
            }
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < n_var; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        Tough2Viewer.dataobj.set_dataArray(i_b, i_t, i + number_of_variables - offset, tmp_values[i_b][i]);
                    }
                }
            }
            for (int i_t = 0; i_t < timesteps; i_t++) {
                Times[i_t] = Times_tmp[i_t];
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }
public  boolean isNumeric(String str) {
  try
    {
        Double.parseDouble(str);
        return true;
    }
    catch(NumberFormatException e)
    {
        return false;
    }
  
}
public boolean read_CSV(File file, int n_lines_to_skip) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea;
        //scanning the file to see how many blocks it consists of....
        double[][] tmp_values = new double[1][1];
        int n_var = 0;
        String[] INCON_name = new String[1];
        String[] INCON_MU = new String[1];
        Boolean header = false;
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            for(int i=0;i<n_lines_to_skip;i++)
            {
                linea = (String) dis.readLine();
            }
            linea = (String) dis.readLine();
            int n_var_incon = 0;
            int pos_var_name = -1;
            if (linea.contains("TOUGH2ViewerHeader")) {
                header = true;
                pos_var_name = linea.lastIndexOf("TOUGH2ViewerHeader") + 18;
                String[] tmp = JoeStringUtils1.parseSpace(linea.substring(pos_var_name));
                n_var_incon = tmp.length / 2;
                INCON_name = new String[n_var_incon];
                INCON_MU = new String[n_var_incon];
                for (int i = 0; i < n_var_incon; i++) {
                    INCON_name[i] = tmp[i * 2];
                    INCON_MU[i] = tmp[i * 2 + 1];
                }
            }
            boolean endfile = true;
            int csv_type=0;
            int i_incon = 0;
            if (csv_type == 0)
            {
                while (dis.available() != 0 && endfile && i_incon < nxyz)
                {
                    ///CONTINUE HERE
                    if (i_incon > nxyz)
                    {
                        String error = "Number of CSV lines is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea= (String) dis.readLine();
                    if (linea.length() < 5 || linea.contains("+++"))
                    {
                        endfile=false;
                        break;
                    }
                    String[] lineaarray = JoeStringUtils1.parseSpace(linea);
                    if (i_incon == 0)
                    {
                        n_var = lineaarray.length;
                        tmp_values = new double[nxyz][n_var];
                        for (int i = 0; i < n_var; i++)
                        {
                            tmp_values[i_incon][i] = Double.valueOf(lineaarray[i]);
                        }
                    }
                    else
                    {
                        if (n_var != lineaarray.length)
                        {
                            //
                            String error = "At eleme=[" + Integer.toString(i_incon) + "]we have different number of values...";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            return false;
                        }
                        for (int i = 0; i < n_var; i++)
                        {
                            tmp_values[i_incon][i] = Double.valueOf(lineaarray[i]);
                        }
                    }
                    i_incon++;
                }
            } 
            if (i_incon != nxyz) {
                String error = "Number of CSV differ from number of MESH file";
                JOptionPane.showMessageDialog(null, error);
                return false;
            }
            //adding points..
            String var_name[] = new String[n_var];
            for (int i = 0; i < n_var; i++)
            {
                var_name[i] = filename + "_" + Integer.toString(i);
            }
            int offset = var_name.length;
            int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
            double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i] = dataArray[i_b][i_t][i];
                    }
                }
            }
            if (header && n_var == n_var_incon)
            {
                Tough2Viewer.dataobj.addVariableName(INCON_name);
                Tough2Viewer.dataobj.addVariableNameUM(INCON_MU);
            }
            else
            {
                Tough2Viewer.dataobj.addVariableName(var_name);
                Tough2Viewer.dataobj.addVariableNameUM(var_name);
            }
            float[] Times_tmp = new float[timesteps];
            for (int i_t = 0; i_t < timesteps; i_t++)
            {
                Times_tmp[i_t] = Times[i_t];
            }
            Tough2Viewer.dataobj.dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables - offset; i++)
                {
                    for (int i_t = 0; i_t < timesteps; i_t++)
                    {
                        dataArray[i_b][i_t][i] = dataArray_tmp[i_b][i_t][i];
                    }
                }
            }
            for (int i_b = 0; i_b < nxyz; i_b++)
            {
                for (int i = 0; i < n_var; i++)
                {
                    for (int i_t = 0; i_t < timesteps; i_t++)
                    {
                        Tough2Viewer.dataobj.set_dataArray(i_b, i_t, i + number_of_variables - offset, tmp_values[i_b][i]);
                    }
                }
            }
            for (int i_t = 0; i_t < timesteps; i_t++)
            {
                Times[i_t] = Times_tmp[i_t];
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }
public boolean read_GENER_file(File file, int gener_type) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea;
        String linea2 = "";
        ArrayList GENER_file=new ArrayList();
        ArrayList GENER_COM=new ArrayList();
        //scanning the file to see how many blocks it consists of....
        double[][] tmp_values = new double[1][1];
        int n_var_gener = 3; 
        
        String[] GENER_name = new String[1];
        String[] GENER_MU = new String[1];
        Boolean header = false;
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();
            if (!linea.contains("GENER")) {
                String error = "The file is not a valid GENER file";
                JOptionPane.showMessageDialog(null, error);
                return false;
            }

            
            

            
            boolean endfile = true;

            int i_incon = 0;
            
            if (gener_type == 0)
            {
                while (dis.available() != 0 && endfile && i_incon < nxyz)
                {
                    
                    linea2 = (String) dis.readLine();
                    if (linea2.length() < 5 || linea2.contains("+++") || linea2 == null || linea2.startsWith("     "))
                    {
                        endfile=false;
                        break;
                    }
                    
                    String com_name=linea2.substring(35, 40).replace(" ","");
                    GENER_file.add(linea2);
                    if(GENER_COM.contains(com_name))
                    {
                        //do nothing   
                    }
                    else
                    {
                        GENER_COM.add(com_name);
                    }
                    String blockname=linea2.substring(0,5);
                    String var1=linea2.substring(40, 50);
                    String var2=linea2.substring(50, 60);
                    String var3=linea2.substring(60, 70);
                    
                    
                    int block_index=0;
               

                }
                tmp_values = new double[nxyz][n_var_gener*GENER_COM.size()];
                for(int i=0;i<GENER_file.size();i++)
                {
                    linea2=(String)GENER_file.get(i);
                    String com_name=linea2.substring(35, 40).replace(" ","");
                    String blockname=linea2.substring(0,5);
                    String vars[]=new String[n_var_gener];
                    vars[0]=linea2.substring(40, 50);
                    vars[1]=linea2.substring(50, 60);
                    vars[2]=linea2.substring(60, 70);
                    String searchstring = blockname;
                    int i_b_found = -1;
                    for (int i_b = 0; i_b < nxyz; i_b++)
                    {
                        if (searchstring.equalsIgnoreCase(get_BlockName(i_b)))
                        {
                            i_b_found = i_b;
                            break;
                        }
                    }
                    if (i_b_found >-1)
                    {
                        int com_index=GENER_COM.indexOf(com_name);
                        if (com_index==1)
                        {
                            int pioone=1;
                        }
                        if(com_index>-1)
                        {
                            for(int j=0;j<n_var_gener;j++)
                            {
                                tmp_values[i_b_found][com_index*n_var_gener+j]=Double.parseDouble(vars[j]);
                            }
                        }
                    }
                    else
                    {
                        String error = "Block Name ["+com_name+"] not found!";
                        JOptionPane.showMessageDialog(null, error);
                    }
                    
                }
                
                
                
            } else if (gener_type == 1) {
                n_var_gener = 12;
                tmp_values = new double[nxyz][n_var_gener];
                INCON_STR = new String[nxyz][3];
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    INCON_STR[i_incon][0] = linea;
                    String v1 = linea.substring(5, 10);
                    String v2 = linea.substring(10, 15);
                    if (v1.contentEquals("     ")) {
                        v1 = "0.0";
                    }
                    if (v2.contentEquals("     ")) {
                        v2 = "0.0";
                    }
                    tmp_values[i_incon][0] = Double.parseDouble(v1);
                    tmp_values[i_incon][1] = Double.parseDouble(v2);
                    tmp_values[i_incon][2] = Double.parseDouble(linea.substring(15, 30));
                    tmp_values[i_incon][3] = Double.parseDouble(linea.substring(30, 45));
                    tmp_values[i_incon][4] = Double.parseDouble(linea.substring(45, 60));
                    tmp_values[i_incon][5] = Double.parseDouble(linea.substring(60, 75));
                    tmp_values[i_incon][6] = Double.parseDouble(linea.substring(75, 77));

                    linea2 = (String) dis.readLine();
                    INCON_STR[i_incon][1] = linea2;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    tmp_values[i_incon][7] = Double.parseDouble(linea2.substring(0, 20));
                    tmp_values[i_incon][8] = Double.parseDouble(linea2.substring(20, 40));
                    tmp_values[i_incon][9] = Double.parseDouble(linea2.substring(40, 60));
                    tmp_values[i_incon][10] = Double.parseDouble(linea2.substring(60, 80));

                    String linea3 = (String) dis.readLine();
                    INCON_STR[i_incon][2] = linea3;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    tmp_values[i_incon][11] = Double.parseDouble(linea3.substring(0, 20));

                    i_incon++;
                }
            } else if (gener_type == 2) {
                n_var_gener = 10;
                tmp_values = new double[nxyz][n_var_gener];
                INCON_STR = new String[nxyz][3];
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    INCON_STR[i_incon][0] = linea;
                    String v1 = linea.substring(5, 10);
                    String v2 = linea.substring(10, 15);
                    if (v1.contentEquals("     ")) {
                        v1 = "0.0";
                    }
                    if (v2.contentEquals("     ")) {
                        v2 = "0.0";
                    }
                    tmp_values[i_incon][0] = Double.parseDouble(v1);
                    tmp_values[i_incon][1] = Double.parseDouble(v2);
                    tmp_values[i_incon][2] = Double.parseDouble(linea.substring(15, 30));
                    tmp_values[i_incon][3] = Double.parseDouble(linea.substring(30, 32));
                    linea2 = (String) dis.readLine();
                    INCON_STR[i_incon][1] = linea2;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }

                    tmp_values[i_incon][4] = Double.parseDouble(linea2.substring(0, 20));
                    tmp_values[i_incon][5] = Double.parseDouble(linea2.substring(20, 40));
                    tmp_values[i_incon][6] = Double.parseDouble(linea2.substring(40, 60));
                    tmp_values[i_incon][7] = Double.parseDouble(linea2.substring(60, 80));

                    String linea3 = (String) dis.readLine();
                    INCON_STR[i_incon][2] = linea3;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    tmp_values[i_incon][8] = Double.parseDouble(linea3.substring(0, 20));
                    tmp_values[i_incon][9] = Double.parseDouble(linea3.substring(20, 40));
                    i_incon++;
                }
            } else if (gener_type == 3) {
                n_var_gener = 6;
                tmp_values = new double[nxyz][n_var_gener];
                INCON_STR = new String[nxyz][3];
                while (dis.available() != 0 || endfile || i_incon == nxyz) {
                    if (i_incon > nxyz) {
                        String error = "Number of INCON is greather then number of MESH elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();

                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }
                    INCON_STR[i_incon][0] = linea;
                    String v1 = linea.substring(15, 30);
                    String v2 = linea.substring(30, 32);
                    if (v1.contentEquals("     ")) {
                        v1 = "0.0";
                    }
                    if (v2.contentEquals("     ")) {
                        v2 = "0.0";
                    }
                    tmp_values[i_incon][0] = Double.parseDouble(v1);
                    tmp_values[i_incon][1] = Double.parseDouble(v2);
                    //tmp_values[i_incon][2]=Double.parseDouble(linea.substring(15, 30));
                    //tmp_values[i_incon][3]=Double.parseDouble(linea.substring(30, 32));
                    linea2 = (String) dis.readLine();
                    INCON_STR[i_incon][1] = linea2;
                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
                        break;
                    }

                    tmp_values[i_incon][2] = Double.parseDouble(linea2.substring(0, 20));
                    tmp_values[i_incon][3] = Double.parseDouble(linea2.substring(20, 40));
                    tmp_values[i_incon][4] = Double.parseDouble(linea2.substring(40, 60));
                    tmp_values[i_incon][5] = Double.parseDouble(linea2.substring(60, 80));

//                    String linea3 = (String) dis.readLine();
//                    INCON_STR[i_incon][2]=linea3;
//                    if (linea.length() < 5 || linea.contains("+++") || linea == null || linea.startsWith("     ")) {
//                        break;
//                    }
//                    tmp_values[i_incon][8]=Double.parseDouble(linea3.substring(0, 20));
//                    tmp_values[i_incon][9]=Double.parseDouble(linea3.substring(20, 40));
                    i_incon++;
                }
            }
            
            
            String var_name[] = new String[n_var_gener*GENER_COM.size()];
            for (int j = 0; j < GENER_COM.size(); j++) {
                for (int i = 0; i < n_var_gener; i++) {
                    String com=(String)GENER_COM.get(j);
                    var_name[j*n_var_gener+i] = "GENER" + "_"+ com+"_var" + Integer.toString(i);
                }
            }
            
            
            int offset = var_name.length;

            int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
            double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i] = dataArray[i_b][i_t][i];
                    }

                }
            }
            if (header && n_var_gener == n_var_gener) {
                Tough2Viewer.dataobj.addVariableName(GENER_name);
                Tough2Viewer.dataobj.addVariableNameUM(GENER_MU);
            } else {
                Tough2Viewer.dataobj.addVariableName(var_name);
                Tough2Viewer.dataobj.addVariableNameUM(var_name);
            }
            float[] Times_tmp = new float[timesteps];
            for (int i_t = 0; i_t < timesteps; i_t++) {
                Times_tmp[i_t] = Times[i_t];
            }
            Tough2Viewer.dataobj.dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables - offset; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray[i_b][i_t][i] = dataArray_tmp[i_b][i_t][i];
                    }

                }
            }
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < n_var_gener*GENER_COM.size(); i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        Tough2Viewer.dataobj.set_dataArray(i_b, i_t, i + number_of_variables - offset, tmp_values[i_b][i]);
                    }
                }
            }
            for (int i_t = 0; i_t < timesteps; i_t++) {
                Times[i_t] = Times_tmp[i_t];
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }
public boolean read_TOUGHREACT_file(File file) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea="";
        String linea2 = "";
        String linea_tmp = "";
        //scanning the file to see how many blocks it consists of....
        double[][] tmp_values = new double[1][1];
        int n_var = 0;
        
        String[] TOUGHREACT_names = new String[1];
        String[] TOUGHREACT_names_MU = new String[1];
        Boolean header = false;
        ArrayList timesteps_array=new ArrayList();
        ArrayList toughreact_values=new ArrayList();
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            while (dis.available() != 0) {
                linea = (String) dis.readLine();
                int trovato;
                String chiave = "VARIABLES";
                
                trovato = linea.toUpperCase().lastIndexOf("VARIABLES");
                if (trovato >= 0) {
                    linea=linea.substring(11);
                    TOUGHREACT_names=JoeStringUtils1.parseString(linea, ",");
                    int n_variables=TOUGHREACT_names.length;
                    TOUGHREACT_names_MU=new String[n_variables];
                    for(int i=0;i<TOUGHREACT_names_MU.length;i++)TOUGHREACT_names_MU[i]="";
                    //ZONE T= "0.000000E+00 yr"  F=POINT
                    //STARTING CYCLE FOR VARIBALES READINGS
                    while (dis.available() != 0) {
                        linea = (String) dis.readLine();
                        if (!linea.toUpperCase().contains("ZONE"))
                        {
                            String error = "The file is not a valid TOUGHREACT file. I cannot find ZONE keyword after VARIBALE keyword";
                            JOptionPane.showMessageDialog(null, error);
                            return false;
                        }
                        int start_string_time=linea.indexOf("\"");
                        int end_string_time=linea.lastIndexOf("\"");
                        String time=linea.substring(start_string_time+1, end_string_time);
                        String[] time1= JoeStringUtils1.parseString(time, " ");
                        String current_timestep =time1[0];
                        String time_mu=time1[1];
                        double timestep=Double.valueOf(current_timestep);
                        if(time_mu.contains("yr") )
                        {
                            timestep=timestep*24*60*60*365;
                        }
                        timesteps_array.add(timestep);
                        double[][] values=new double[nxyz][n_variables];
                        for(int i=0;i<nxyz;i++)
                        {
                            linea = (String) dis.readLine();
                            String[] var_str=JoeStringUtils1.parseString(linea, " ");
                            for(int j=0;j<var_str.length;j++)
                            {
                                values[i][j]=Double.parseDouble(var_str[j]);
                            }
                        }
                        toughreact_values.add(values);
                    }
                }
            }

            int n_var_incon = 0;
            int pos_var_name = -1;

            if (linea.contains("TOUGH2ViewerHeader")) {
                header = true;
                pos_var_name = linea.lastIndexOf("TOUGH2ViewerHeader") + 18;
                String[] tmp = JoeStringUtils1.parseSpace(linea.substring(pos_var_name));
                n_var_incon = tmp.length / 2;
                TOUGHREACT_names = new String[n_var_incon];
                TOUGHREACT_names_MU = new String[n_var_incon];
                for (int i = 0; i < n_var_incon; i++) {
                    TOUGHREACT_names[i] = tmp[i * 2];
                    
                }
            }
           

            
            int offset = TOUGHREACT_names.length;

            int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
            int timesteps_toughreact=toughreact_values.size();
            
            
            double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i] = dataArray[i_b][i_t][i];
                    }

                }
            }
            
            Tough2Viewer.dataobj.addVariableName(TOUGHREACT_names);
            Tough2Viewer.dataobj.addVariableNameUM(TOUGHREACT_names_MU);
            
            float[] Times_tmp = new float[timesteps];
            for (int i_t = 0; i_t < timesteps; i_t++) {
                Times_tmp[i_t] = Times[i_t];
            }
            Tough2Viewer.dataobj.dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i = 0; i < number_of_variables - offset; i++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray[i_b][i_t][i] = dataArray_tmp[i_b][i_t][i];
                    }

                }
            }
            for (int i_b = 0; i_b < nxyz; i_b++)
            {
                for (int i_t = 0; i_t < timesteps; i_t++)
                {
                    double[][] values_tr=(double[][])toughreact_values.get(i_t+1);
                    for (int i = 0; i < offset; i++)
                    {
                        double val=values_tr[i_b][i];
                        Tough2Viewer.dataobj.set_dataArray(i_b, i_t, i + number_of_variables - offset, (float) val);
                    }
                }
            }
            for (int i_t = 0; i_t < timesteps; i_t++) {
                Times[i_t] = Times_tmp[i_t];
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }
    public boolean read_MODFLOW_TABLE_file(File file, String variable_name) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea;

        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();
            boolean data_start = false;
            double[] tmp_values = new double[nxyz];
            while (!data_start) {
                linea = dis.readLine().toUpperCase();
                if (linea.contains("STRT")) {
                    data_start = true;
                }
            }
            linea = dis.readLine().toUpperCase();
            int constant = linea.indexOf("CONSTANT");
            if (constant > 0) {

                String num_to_convert = linea.substring(constant + 9);
                int end_value = num_to_convert.indexOf("#");
                if (end_value > 0) {
                    num_to_convert = num_to_convert.substring(0, end_value);
                }
                double value = Double.parseDouble(num_to_convert);
                for (int i = 0; i < nxyz; i++) {
                    tmp_values[i] = value;
                }
            } else if (linea.toUpperCase().contains("INTERNAL  FACTOR")) {
                boolean endfile = true;

                int i_ic = 0;
                while (dis.available() != 0 || endfile || i_ic == nxyz) {
                    if (i_ic > nxyz) {
                        String error = "Number of IC is greather then number of elements";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    }
                    linea = (String) dis.readLine();
                    if (linea.startsWith("#")) {
                        continue;
                    }
                    if (linea.toUpperCase().startsWith("END")) {
                        break;
                    }
                    String[] lineaarray = JoeStringUtils1.parseSpace(linea);

                    for (int i = 0; i < lineaarray.length; i++) {
                        tmp_values[i_ic + i] = Double.valueOf(lineaarray[i]);
                    }
                    i_ic += lineaarray.length;
                }
                if (i_ic != nxyz) {
                    String error = "Number of IC differ from number of MESH file";
                    JOptionPane.showMessageDialog(null, error);
                    return false;
                }
            } else {
                //string not known...
                //give a message here
                return false;
            }
            //adding points..
            String var_name[] = {variable_name};
            int timesteps = get_TimeSteps();
            float[] timesteps_array = new float[timesteps];
            for (int i = 0; i < timesteps; i++) {
                timesteps_array[i] = Times[i];
            }
            double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i_var] = dataArray[i_b][i_t][i_var];
                    }

                }
            }
            Tough2Viewer.dataobj.addVariableName(var_name);
            Tough2Viewer.dataobj.addVariableNameUM(var_name);
            dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables - 1; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray[i_b][i_t][i_var] = dataArray_tmp[i_b][i_t][i_var];
                    }
                }
            }
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_t = 0; i_t < timesteps; i_t++) {
                    set_dataArray(i_b, i_t, number_of_variables - 1, (float) tmp_values[i_b]);
                }
            }
            for (int i = 0; i < timesteps; i++) {
                Times[i] = timesteps_array[i];
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }

    public int add_empty_variable(String new_variable, String UM) {
        String var_name[] = {new_variable};
        String um_array[] = {UM};

        int timesteps = get_TimeSteps();
        double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
        for (int i_b = 0; i_b < nxyz; i_b++) {
            for (int i_var = 0; i_var < number_of_variables; i_var++) {
                for (int i_t = 0; i_t < timesteps; i_t++) {
                    dataArray_tmp[i_b][i_t][i_var] = dataArray[i_b][i_t][i_var];
                }

            }
        }
        Tough2Viewer.dataobj.addVariableName(var_name);
        Tough2Viewer.dataobj.addVariableNameUM(um_array);
        dataArrayCreate(nxyz, timesteps);//this can be done better
        for (int i_b = 0; i_b < nxyz; i_b++) {
            for (int i_var = 0; i_var < number_of_variables - 1; i_var++) {
                for (int i_t = 0; i_t < timesteps; i_t++) {
                    dataArray[i_b][i_t][i_var] = dataArray_tmp[i_b][i_t][i_var];
                }
            }
        }
        for (int i_b = 0; i_b < nxyz; i_b++) {
            for (int i_t = 0; i_t < timesteps; i_t++) {
                set_dataArray(i_b, i_t, number_of_variables - 1, (float) -1.0E10);
            }
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return 0;
    }

    public boolean read_MODFLOW_CHD_file(File file, String variable_name) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea;
        double[][] values;

        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();
            boolean data_start = false;
            String[] aux_names = {""};
            int n_aux_names = 0;
            while (!data_start) {
                linea = dis.readLine();
                if (linea.toLowerCase().contains("begin period")) {
                    data_start = true;
                }
                int start = linea.toUpperCase().indexOf("AUXILIARY");
                if (start > 0) {
                    aux_names = JoeStringUtils1.parseSpace(linea.substring(start + 9));
                    n_aux_names = aux_names.length;

                }
            }
            values = new double[nxyz][1 + n_aux_names];

            for (int i = 0; i < nxyz; i++) {
                for (int j = 0; j < 1 + n_aux_names; j++) {
                    values[i][j] = -1e10;
                }
            }
            boolean endfile = true;

            int i_ic = 0;
            while (dis.available() != 0 || endfile || i_ic == nxyz) {
                linea = (String) dis.readLine();
                if (linea.startsWith("#") || linea.isEmpty()) {
                    continue;
                }
                if (linea.toLowerCase().startsWith("end")) {
                    break;
                }
                if (i_ic > nxyz) {
                    String error = "Number of IC is greather than the number of elements";
                    JOptionPane.showMessageDialog(null, error);
                    return false;
                }

                String[] lineaarray = JoeStringUtils1.parseSpace(linea);
                if (lineaarray.length == 2 + n_aux_names) {
                    int index = (int) Double.parseDouble(lineaarray[0]);
                    double tmp_val = Double.parseDouble(lineaarray[1]);
                    values[index - 1][0] = tmp_val;
                    for (int j = 0; j < n_aux_names; j++) {
                        double tmp_val2 = Double.parseDouble(lineaarray[2 + j]);
                        values[index - 1][1 + j] = tmp_val2;
                    }
                }
            }

            String var_name[] = new String[1 + n_aux_names];
            var_name[0] = variable_name;
            for (int i = 0; i < n_aux_names; i++) {
                var_name[1 + i] = var_name[0] + "_" + aux_names[i];
            }

            int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
            float[] timesteps_array = new float[timesteps];
            for (int i = 0; i < timesteps; i++) {
                timesteps_array[i] = Times[i];
            }
            double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i_var] = dataArray[i_b][i_t][i_var];
                    }
                }
            }
            Tough2Viewer.dataobj.addVariableName(var_name);
            Tough2Viewer.dataobj.addVariableNameUM(var_name);
            dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables - 1; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray[i_b][i_t][i_var] = dataArray_tmp[i_b][i_t][i_var];
                    }
                }
            }
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_t = 0; i_t < timesteps; i_t++) {
                    for (int j = 0; j < 1 + n_aux_names; j++) {
                        set_dataArray(i_b, i_t, number_of_variables - 1 - n_aux_names, (float) values[i_b][j]);
                    }
                }
            }
            for (int i = 0; i < timesteps; i++) {
                Times[i] = timesteps_array[i];
            }

            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }

    public boolean read_MODFLOW_WEL_file(File file, String variable_name) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea;
        double[] values = new double[nxyz];
        for (int i = 0; i < nxyz; i++) {
            values[i] = -1e10;
        }
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();
            boolean data_start = false;

            while (!data_start) {
                linea = dis.readLine();
                if (linea.toLowerCase().contains("begin period")) {
                    data_start = true;
                }
            }

            boolean endfile = true;

            int i_ic = 0;
            while (dis.available() != 0 || endfile || i_ic == nxyz) {
                linea = (String) dis.readLine();
                if (linea.startsWith("#") || linea.isEmpty()) {
                    continue;
                }
                if (linea.toLowerCase().startsWith("end")) {
                    break;
                }
                if (i_ic > nxyz) {
                    String error = "Number of WEL values is greather than the number of elements";
                    JOptionPane.showMessageDialog(null, error);
                    return false;
                }

                String[] lineaarray = JoeStringUtils1.parseSpace(linea);
                if (lineaarray.length >= 4) {
                    int index = (int) Double.parseDouble(lineaarray[0]);
                    double tmp_val = Double.parseDouble(lineaarray[1]);
                    values[index - 1] = tmp_val;

                }
            }
            String var_name[] = {variable_name};
            int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
            float[] timesteps_array = new float[timesteps];
            for (int i = 0; i < timesteps; i++) {
                timesteps_array[i] = Times[i];
            }
            double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i_var] = dataArray[i_b][i_t][i_var];
                    }
                }
            }
            Tough2Viewer.dataobj.addVariableName(var_name);
            Tough2Viewer.dataobj.addVariableNameUM(var_name);
            dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables - 1; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray[i_b][i_t][i_var] = dataArray_tmp[i_b][i_t][i_var];
                    }
                }
            }
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_t = 0; i_t < timesteps; i_t++) {
                    set_dataArray(i_b, i_t, number_of_variables - 1, (float) values[i_b]);
                }
            }
            for (int i = 0; i < timesteps; i++) {
                Times[i] = timesteps_array[i];
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }

    public boolean read_MODFLOW_NPF_file(File file, String variable_name) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea;
        String var_names[] = {"icelltype", "K", "K22", "K33", "angle1", "angle2", "angle3", "wetdry"};
        double[][] values = new double[var_names.length][nxyz];
        for (int j = 0; j < var_names.length; j++) {
            for (int i = 0; i < nxyz; i++) {
                values[j][i] = 0.0;
            }
        }
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();
            boolean data_start = false;

            while (!data_start) {
                linea = dis.readLine();
                linea = linea.toUpperCase();
                if (linea.contains("BEGIN GRIDDATA")) {
                    data_start = true;
                }
            }

            boolean endfile = true;

            while (dis.available() != 0 || endfile) {
                linea = (String) dis.readLine().toUpperCase();
                if (linea.startsWith("#") || linea.isEmpty()) {
                    continue;
                }
                if (linea.startsWith("END") || linea.startsWith("end")) {
                    break;
                }

                int var_number = -1;
                for (int j = 0; j < var_names.length; j++) {
                    if (linea.toUpperCase().contains(var_names[j].toUpperCase())) {
                        var_number = j;

                    }
                }
                if (var_number >= 0)
                {
                    int i_ic = 0;
                    linea = (String) dis.readLine().toUpperCase();
                    int constant_pos = linea.indexOf("CONSTANT");
                    if (constant_pos >= 0)
                    {
                        String num_to_convert = linea.substring(constant_pos + 9);
                        int end_value = num_to_convert.indexOf("#");
                        if (end_value > 0) {
                            num_to_convert = num_to_convert.substring(0, end_value);
                        }
                        double value = Double.parseDouble(num_to_convert);

                        for (int i = 0; i < nxyz; i++) {
                            values[var_number][i] = value;
                        }
                        continue;
                    }
                    int internal_factor_pos = linea.indexOf("FACTOR");
                    double internal_factor=1.0;
                    if (internal_factor_pos >= 0)
                    {
                        String num_to_convert = linea.substring(internal_factor_pos + 6);
                        int end_value = num_to_convert.indexOf("#");
                        if (end_value > 0) {
                            num_to_convert = num_to_convert.substring(0, end_value);
                        }
                        internal_factor= Double.parseDouble(num_to_convert);
                       
                    }
                    while (i_ic < nxyz) {
                        linea = (String) dis.readLine().toUpperCase();
                        String[] lineaarray = JoeStringUtils1.parseSpace(linea);

                        for (int i = 0; i < lineaarray.length; i++) {
                            values[var_number][i_ic + i] = internal_factor*Double.valueOf(lineaarray[i]);
                        }
                        i_ic += lineaarray.length;
                    }
                }

            }
            //from here we read everything....

            int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
            float[] timesteps_array = new float[timesteps];
            for (int i = 0; i < timesteps; i++) {
                timesteps_array[i] = Times[i];
            }
            double[][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i_var] = dataArray[i_b][i_t][i_var];
                    }
                }
            }
            Tough2Viewer.dataobj.addVariableName(var_names);
            Tough2Viewer.dataobj.addVariableNameUM(var_names);
            dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables - var_names.length; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray[i_b][i_t][i_var] = dataArray_tmp[i_b][i_t][i_var];
                    }
                }
            }
            for (int i_nvar = 0; i_nvar < var_names.length; i_nvar++) {
                for (int i_b = 0; i_b < nxyz; i_b++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        int index_var = number_of_variables - var_names.length + i_nvar;
                        set_dataArray(i_b, i_t, index_var, (float) values[i_nvar][i_b]);
                    }
                }
            }
            for (int i = 0; i < timesteps; i++) {
                Times[i] = timesteps_array[i];
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }

    public boolean read_MODFLOW_CSV_file(File file, String variable_name) {
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String filename = file.getName();
        String linea;
        String var_names[];
        double[][] values;
//        values=new double[var_names.length][nxyz];
//        for(int j=0;j<var_names.length;j++)
//        {
//            for(int i=0;i<nxyz;i++)
//            {
//                values[j][i]=0.0;
//            }
//        }
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();
            var_names = JoeStringUtils1.parseCSV(linea);
            values = new double[var_names.length][nxyz];
            for (int j = 0; j < var_names.length; j++) {
                for (int i = 0; i < nxyz; i++) {
                    values[j][i] = 0.0;
                }
            }

            boolean endfile = true;

            int i = 0;
            while (dis.available() != 0 || endfile) {
                linea = (String) dis.readLine();
                if (linea.startsWith("#") || linea.isEmpty()) {
                    continue;
                }
                //proceed with the reading here.....
                String[] var_values_str = JoeStringUtils1.parseCSV(linea);
                for (int j = 0; j < var_names.length; j++) {
                    values[j][i] = Double.parseDouble(var_values_str[j]);
                }
                i++;
                if (i == nxyz) {
                    break;
                }
            }
            //from here we read everything....

            int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
            double [][][] dataArray_tmp = new double[nxyz][timesteps][number_of_variables];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray_tmp[i_b][i_t][i_var] = dataArray[i_b][i_t][i_var];
                    }
                }
            }
            Tough2Viewer.dataobj.addVariableName(var_names);
            Tough2Viewer.dataobj.addVariableNameUM(var_names);
            dataArrayCreate(nxyz, timesteps);//this can be done better
            for (int i_b = 0; i_b < nxyz; i_b++) {
                for (int i_var = 0; i_var < number_of_variables - var_names.length; i_var++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        dataArray[i_b][i_t][i_var] = dataArray_tmp[i_b][i_t][i_var];
                    }
                }
            }
            for (int i_nvar = 0; i_nvar < var_names.length; i_nvar++) {
                for (int i_b = 0; i_b < nxyz; i_b++) {
                    for (int i_t = 0; i_t < timesteps; i_t++) {
                        int index_var = number_of_variables - var_names.length + i_nvar;
                        set_dataArray(i_b, i_t, index_var, (float) values[i_nvar][i_b]);
                    }
                }
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }

    public boolean read_tough2viewer_settings() {
        File file = new File(Tough2ViewerPRJ.AppFiles.path("tough2viewer.ini"));
        boolean exists = (new File(Tough2ViewerPRJ.AppFiles.path("tough2viewer.ini"))).exists();
        if (!exists) {
            write_tough2viewer_settings();
        }
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            String key;
            while (dis.available() != 0) {
                linea = dis.readLine();
                key = "Shrink_factor=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    contrazione = Double.parseDouble(value_str);
                }
                key = "Zfactor=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    Zfactor = Double.parseDouble(value_str);
                }
                key = "3DBackground=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    String[] str_tmp = JoeStringUtils1.parseSpace(value_str);
                    bgColor.x = (float) Double.parseDouble(str_tmp[0]);
                    bgColor.y = (float) Double.parseDouble(str_tmp[1]);
                    bgColor.z = (float) Double.parseDouble(str_tmp[2]);
                }
                key = "3D_Lights=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    String[] str_tmp = JoeStringUtils1.parseSpace(value_str);
                    for (int i = 0; i < 4; i++) {
                        if (Integer.parseInt(str_tmp[i]) == 1) {
                            light_3D[i] = true;
                        }
                    }
                }
                key = "3D_axis=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    if (Integer.parseInt(value_str) == 1) {
                        axis3dvisible = true;
                    } else {
                        axis3dvisible = false;
                    }
                }
                key = "3D_bound=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length()).trim();
                    boundVisible3D = !value_str.equals("0");
                }
                key = "3D_axis_coordinates=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length()).trim();
                    axisCoordVisible = !value_str.equals("0");
                }
                if (linea.startsWith("MultiSim_")) {
                    int eq_ms = linea.indexOf('=');
                    if (eq_ms > "MultiSim_".length()) {
                        String key_ms = linea.substring("MultiSim_".length(), eq_ms).trim();
                        String val_ms = linea.substring(eq_ms + 1);
                        StringBuilder dec = new StringBuilder();
                        for (int c_ms = 0; c_ms < val_ms.length(); c_ms++) {
                            char ch = val_ms.charAt(c_ms);
                            if (ch == '\\' && c_ms + 1 < val_ms.length()) {
                                char nx = val_ms.charAt(++c_ms);
                                dec.append(nx == 'n' ? '\n' : nx);
                            } else {
                                dec.append(ch);
                            }
                        }
                        multiSimSettings.put(key_ms, dec.toString());
                    }
                }
                if (linea.startsWith("GuiSnapshot_")) {
                    //developer options (Options, tab Developer): snapshots of the forms
                    int eq_gs = linea.indexOf('=');
                    if (eq_gs > 0) {
                        String k_gs = linea.substring("GuiSnapshot_".length(), eq_gs).trim();
                        boolean on_gs = linea.substring(eq_gs + 1).trim().equals("1");
                        if (k_gs.equals("Open")) {
                            GuiSnapshot.setEnabled(on_gs);
                        } else if (k_gs.equals("Close")) {
                            GuiSnapshot.setOnClose(on_gs);
                        } else if (k_gs.equals("Change")) {
                            GuiSnapshot.setOnChange(on_gs);
                        } else if (k_gs.equals("DoubleClick")) {
                            GuiSnapshot.setOnDoubleClick(on_gs);
                        }
                    }
                }
                if (linea.startsWith("LastFolder_")) {
                    int eq = linea.indexOf('=');
                    if (eq > "LastFolder_".length()) {
                        String kind = linea.substring("LastFolder_".length(), eq).trim();
                        String folder = linea.substring(eq + 1).trim();
                        if (!folder.isEmpty()) {
                            lastFolders.put(kind, folder);
                        }
                    }
                }
                key = "FormatDouble=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    Tough2Viewer.dataobj.FormatDouble = value_str;
                }
                key = "MonitoringFileLINEQFolder=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    Tough2Viewer.dataobj.MonitoringFileLINEQFolder = value_str;
                }
                key = "GeoStatToolSGSIMFolder=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    Tough2Viewer.dataobj.GeoStatToolSGSIMFolder = value_str;
                }
                key = "GeoStatToolTBSIMFolder=";
                if (linea.contains(key)) {
                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    Tough2Viewer.dataobj.GeoStatToolTBSIMFolder = value_str;
                }
            }

        } catch (IOException pippo) {

        }
        return true;
    }
    public boolean read_color_maps()
    {   
        
        
        File file = new File(Tough2ViewerPRJ.AppFiles.path("color_maps.xml"));
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            String key="<ColorMaps>";
            linea = dis.readLine();
            if(!linea.contains(key))
            {
                return false;
            }
            while (dis.available() != 0) {
                linea = dis.readLine();
                if(linea.contains("<ColorMap"))
                {
                    String[] information=JoeStringUtils1.parseSpace(linea);
                    ColorMapClass ColorMapTmp=new ColorMapClass();
                    for(int i=0;i<information.length;i++)
                    {
                        if(information[i].indexOf("name")>-1)
                        {
                            String name=information[i].substring(information[i].indexOf("name")+5);
                            
                            ColorMapTmp.ColorMap_name=name.replace("\"", "");
                        }
                        if(information[i].indexOf("space")>-1)
                        {
                            String space=information[i].substring(information[i].indexOf("space")+5);
                            ColorMapTmp.ColorMap_space=space.replace("\"", "");
                        }
                          
                    }
                    //NOW WE MUST READ ALL VALUES: 
                    //ArrayList color_values_tmp=new ArrayList();
                     while(true)
                     {
                         linea = dis.readLine();
                         if(linea.contains("</ColorMap>"))break;
                         //<Point x="0.000000"  o="0.000000" r="0.968627" g="0.984314" b="1.000000"/>
                         String[] values=JoeStringUtils1.parseSpace(linea);
                         float r=Float.parseFloat(values[3].replace("r=", "").replace("\"",""));
                         float g=Float.parseFloat(values[4].replace("g=", "").replace("\"",""));
                         float b=Float.parseFloat(values[5].replace("b=", "").replace("\"","").replace("/>",""));
                         Color3f value=new Color3f(r,g,b);
                         ColorMapTmp.Color3fValues.add(value);
                     }
                     //Ok, finished this colormap. we must add to the main variable...
                     ColorScaleGlobal.add(ColorMapTmp);
                }
                

            }

        } catch (IOException pippo) {
              return false;
        }
        return true;
    }
    public boolean read_tough2viewer_buildnumber() {
        File file = new File(Tough2ViewerPRJ.AppFiles.path("buildnumber.dat"));
        boolean exists = (new File(Tough2ViewerPRJ.AppFiles.path("tough2viewer.ini"))).exists();
        if (!exists) {
            write_tough2viewer_settings();
        }
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            String key;
            Tough2Viewer.dataobj.creationdate = dis.readLine();
            while (dis.available() != 0) {
                linea = dis.readLine();
                key = "Application.buildnumber=";
                if (linea.contains(key)) {

                    String value_str = linea.substring(linea.lastIndexOf(key) + key.length());
                    int value = (int) Double.parseDouble(value_str);

                    Tough2Viewer.dataobj.T2V_version_build = value;
                }
                key = "Application.version=";
                if (linea.contains(key)) {
                    Tough2Viewer.dataobj.T2V_version_tag = linea.substring(linea.lastIndexOf(key) + key.length()).trim();
                }

            }

        } catch (IOException pippo) {

        }
        return true;
    }
    public void readINIPathFile()
    {
        String FilePathString ="";
        boolean exists = (new File(Tough2ViewerPRJ.AppFiles.path("path.ini"))).exists();
        if (exists)
        {
            File file = new File(Tough2ViewerPRJ.AppFiles.path("path.ini"));
            FileInputStream fis = null;
            BufferedInputStream bis = null;
            DataInputStream dis = null;
            String linea;
            int num_url = 0;
            try {
                    fis = new FileInputStream(file);
                    bis = new BufferedInputStream(fis);
                    dis = new DataInputStream(bis);
                    while (dis.available() != 0) {
                        FilePathString = (String) dis.readLine();
                        //was line=...
                }
                fis.close();
                bis.close();
                dis.close();
                } catch (IOException e) {
                    //e.printStackTrace();
                    Tough2Viewer.toLogFile("Impossibile trovare il file path.ini");
                }
            }
        set_WorkingPath(FilePathString);
    }
    void Export2VTU(boolean[] to_print) {
        int time_steps = 1;
        ArrayList faceOffset = new ArrayList();
        ArrayList pointOffset = new ArrayList();
        int rangemax_faces = 0;
        if (get_dataLoaded()) {
            time_steps = get_TimeSteps();
        }

        //[let's try to fix it here]
        //File filename=new File(WorkingPath);
        String onlypath = WorkingPath;

        String fileVTU = "";

        for (int i_t = 0; i_t < time_steps; i_t++) {
            if (!to_print[i_t]) {
                continue;
            }
            if (get_dataLoaded()) {
                fileVTU = new java.io.File(onlypath, "out_" + Integer.toString(i_t) + ".vtu").getPath();
            } else {
                fileVTU = new java.io.File(onlypath, "out" + ".vtu").getPath();
            }
            int n_of_cells = VoroPPData.size();
            int total_vertex = 0;
            int total_faces = 0;
            int total_indexes = 0;
            String lineaOUT;
            int global_index = 0;
            int face_offset = 0;
            for (int i = 0; i < n_of_cells; i++) {
                ArrayList singleBox = (ArrayList) VoroPPData.get(i);
                int num_vertex = (Integer) singleBox.get(2);
                int number_of_faces = (Integer) singleBox.get(3 + num_vertex);
                face_offset++;
                for (int i1 = 0; i1 < number_of_faces; i1++) {
                    //COMPLETE HERE
                    face_offset++;
                    int[] indexs = (int[]) singleBox.get(4 + num_vertex + i1);
                    total_indexes = total_indexes + indexs.length;
                    int n_vertex_of_face = indexs.length;
                    face_offset = face_offset + n_vertex_of_face;
                    for (int j1 = 0; j1 < n_vertex_of_face; j1++) {
                        int tmp_faces = global_index + indexs[j1];
                        if (tmp_faces > rangemax_faces) {
                            rangemax_faces = tmp_faces;
                        }

                    }
                }
                total_vertex = total_vertex + num_vertex;
                pointOffset.add(total_vertex);
                total_faces = total_faces + number_of_faces;
                global_index = global_index + num_vertex;
                faceOffset.add(face_offset);
            }
            //writing header
            try {
                //Open an output stream
                FileOutputStream fos = new FileOutputStream(fileVTU, false);
                //DataOutputStream dos = new DataOutputStream(fos);
                PrintStream ps;
                // Print a line of text
                ps = new PrintStream(fos);

                lineaOUT = "<?xml version=\"1.0\"?>";
                ps.println(lineaOUT);
                lineaOUT = "<VTKFile type=\"UnstructuredGrid\" version=\"0.1\" byte_order=\"LittleEndian\" compressor=\"vtkZLibDataCompressor\">";
                ps.println(lineaOUT);
                lineaOUT = "  <UnstructuredGrid>";
                ps.println(lineaOUT);
                lineaOUT = "    <Piece NumberOfPoints=\"" + Integer.toString(total_vertex) + "\" NumberOfCells=\"" + Integer.toString(n_of_cells) + "\">";
                ps.println(lineaOUT);
                lineaOUT = "      <PointData>";
                ps.println(lineaOUT);
                lineaOUT = "      </PointData>";
                ps.println(lineaOUT);
                if (mesh_file_is_loaded)//this imply that we have no output data...
                {

                    lineaOUT = "      <CellData Scalars=\"TOUGH2\">";
                    ps.println(lineaOUT);
                    int n_rockstype = getRockTypesNumber();
                    lineaOUT = "        <DataArray type=\"Float32\" Name=\"RockTypes\" format=\"ascii\" RangeMin=\"0\" RangeMax=\"" + Integer.toString(n_rockstype - 1) + "\">";
                    ps.println(lineaOUT);
                    lineaOUT = "          ";
                    int i_tmp = 0;
                    for (int j = 0; j < n_of_cells; j++) {
                        int rocktype = Tough2Viewer.dataobj.get_RockType(j);
                        lineaOUT = lineaOUT + Integer.toString(rocktype) + " ";
                        i_tmp++;
                        if (i_tmp == 5) {
                            ps.println(lineaOUT);
                            lineaOUT = "          ";
                            i_tmp = 0;
                        }
                    }
                    ps.println(lineaOUT);
                    lineaOUT = "        </DataArray>";
                    ps.println(lineaOUT);
                    //
                    //
                    //Printing IDs of the tough2viewer.dat file. This allow to understand what block is clicked/selected in paraview
                    //
                    //
                    ArrayList singleBox_0 = (ArrayList) VoroPPData.get(0);
                    int IDs_min = (int) singleBox_0.get(0);
                    ArrayList singleBox_last = (ArrayList) VoroPPData.get(n_of_cells - 1);
                    int IDs_max = (int) singleBox_last.get(0);

                    lineaOUT = "        <DataArray type=\"Float32\" Name=\"ID_T2V_a\" format=\"ascii\" RangeMin=\"" + Integer.toString(IDs_min) + "\" RangeMax=\"" + Integer.toString(IDs_max) + "\">";
                    ps.println(lineaOUT);
                    lineaOUT = "          ";
                    i_tmp = 0;
                    for (int j = 0; j < n_of_cells; j++) {
                        ArrayList singleBox = (ArrayList) VoroPPData.get(j);
                        int Ids = (int) singleBox.get(0);
                        lineaOUT = lineaOUT + Integer.toString(Ids) + " ";
                        i_tmp++;
                        if (i_tmp == 5) {
                            ps.println(lineaOUT);
                            lineaOUT = "          ";
                            i_tmp = 0;
                        }
                    }
                    ps.println(lineaOUT);
                    lineaOUT = "        </DataArray>";
                    ps.println(lineaOUT);
                    /////////////////
                    ////////////////
                    //    lineaOUT="      </CellData>";
                    //    ps.println (lineaOUT);
                }
                if (get_dataLoaded()) {

                    String[] var = getVariableName();
                    for (int i_v = 0; i_v < number_of_variables; i_v++) {

                        double[] variableMinMax = new double[4];

                        variableMinMax[0] = get_GlobalScale(i_v, 0);
                        variableMinMax[1] = get_GlobalScale(i_v, 1);

                        lineaOUT = "        <DataArray type=\"Float32\" Name=\"" + var[i_v] + "\" format=\"ascii\" RangeMin=\"" + Double.toString(variableMinMax[0]) + "\" RangeMax=\"" + Double.toString(variableMinMax[1]) + "\">";
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        int i_tmp = 0;
                        for (int j = 0; j < n_of_cells; j++) {
                            double value = get_dataArray(j, i_t, i_v);

                            lineaOUT = lineaOUT + Double.toString(value) + " ";
                            i_tmp++;
                            if (i_tmp == 5) {
                                ps.println(lineaOUT);
                                lineaOUT = "          ";
                                i_tmp = 0;
                            }
                        }
                        ps.println(lineaOUT);
                        lineaOUT = "        </DataArray>";
                        ps.println(lineaOUT);
                    }

                    if (FluxFound) {
                        if (modflow_model == false) {
                            CreateVectorData3D();
                        }

                        String[] fluxname = getFLOWName();
                        for (int iv = 0; iv < get_number_of_flux_variables(); iv++) {
                            lineaOUT = "        <DataArray type=\"Float32\" Name=\"" + fluxname[iv] + "\" NumberOfComponents=\"3\" format=\"ascii\"> ";
                            ps.println(lineaOUT);
                            for (int j = 0; j < n_of_cells; j++) {
                                double x1 = get_VectorDataArray(j, i_t, iv * 3 + 0);
                                double y1 = get_VectorDataArray(j, i_t, iv * 3 + 1);
                                double z1 = get_VectorDataArray(j, i_t, iv * 3 + 2);
                                lineaOUT = "           " + Double.toString(x1) + " " + Double.toString(y1) + " " + Double.toString(z1);
                                ps.println(lineaOUT);
                            }
                            lineaOUT = "        </DataArray>";
                            ps.println(lineaOUT);
                        }
                    }

                }
                if (mesh_file_is_loaded)//this imply that we have no output data...
                {
                    lineaOUT = "      </CellData>";
                    ps.println(lineaOUT);
                }
                lineaOUT = "      <Points>";
                ps.println(lineaOUT);
                double rangemax = Math.sqrt((xmax - xmin) * (xmax - xmin) + (ymax - ymin) * (ymax - ymin) + (zmax - zmin) * (zmax - zmin));
                lineaOUT = "        <DataArray type=\"Float32\" Name=\"Points\" NumberOfComponents=\"3\" format=\"ascii\" RangeMin=\"0\" RangeMax=\"" + Double.toString(rangemax) + "\">";
                ps.println(lineaOUT);

                //starting write vertex
                //we write also duplicates...
                for (int j = 0; j < n_of_cells; j++) {
                    ArrayList singleBox = (ArrayList) VoroPPData.get(j);
                    int num_vertex = (Integer) singleBox.get(2);
                    double[] centerD = (double[]) singleBox.get(1);//POS=1
                    num_vertex = (Integer) singleBox.get(2);
                    Point3d[] vertex = new Point3d[num_vertex];
                    for (int i = 0; i < num_vertex; i++) {
                        double[] v = (double[]) singleBox.get(3 + i);
                        vertex[i] = new Point3d(v[0] + centerD[0], v[1] + centerD[1], v[2] + centerD[2]);
                        lineaOUT = "          " + Double.toString(vertex[i].x) + " " + Double.toString(vertex[i].y) + " " + Double.toString(vertex[i].z);
                        ps.println(lineaOUT);
                    }
                }
                //startin write faces
                //faces start from 0....
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                lineaOUT = "      </Points>";
                ps.println(lineaOUT);
                lineaOUT = "      <Cells>";
                ps.println(lineaOUT);
                lineaOUT = "        <DataArray type=\"Int32\" Name=\"connectivity\" format=\"ascii\" RangeMin=\"0\" RangeMax=\"" + Integer.toString(total_vertex - 1) + "\">";
                ps.println(lineaOUT);
                int i_tmp = 0;
                lineaOUT = "          ";
                for (int i = 0; i < total_vertex; i++) {
                    lineaOUT = lineaOUT + Integer.toString(i) + " ";
                    i_tmp++;
                    if (i_tmp == 5) {
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        i_tmp = 0;
                    }

                }
                ps.println(lineaOUT);
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                int min_pointOffset = (Integer) pointOffset.get(0);
                int max_pointOffset = (Integer) pointOffset.get(pointOffset.size() - 1);
                lineaOUT = "        <DataArray type=\"Int32\" Name=\"offsets\" format=\"ascii\" RangeMin=\"" + Integer.toString(min_pointOffset) + "\" RangeMax=\"" + Integer.toString(max_pointOffset) + "\">";
                ps.println(lineaOUT);
                i_tmp = 0;
                lineaOUT = "          ";
                for (int i = 0; i < pointOffset.size(); i++) {
                    int pointoffset = (Integer) pointOffset.get(i);
                    lineaOUT = lineaOUT + Integer.toString(pointoffset) + " ";
                    i_tmp++;
                    if (i_tmp == 5) {
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        i_tmp = 0;
                    }
                }
                ps.println(lineaOUT);
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                lineaOUT = "        <DataArray type=\"UInt8\" Name=\"types\" format=\"ascii\" RangeMin=\"42\" RangeMax=\"42\">";
                ps.println(lineaOUT);
                i_tmp = 0;
                lineaOUT = "          ";
                for (int i = 0; i < n_of_cells; i++) {
                    lineaOUT = lineaOUT + "42 ";
                    i_tmp++;
                    if (i_tmp == 5) {
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        i_tmp = 0;
                    }
                }
                ps.println(lineaOUT);

                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);

                lineaOUT = "        <DataArray type=\"Int32\" Name=\"faces\" format=\"ascii\" RangeMin=\"0\" RangeMax=\"" + Integer.toString(rangemax_faces) + "\">";
                ps.println(lineaOUT);

                /////////////////////////////////////////
                global_index = 0;
                for (int j = 0; j < n_of_cells; j++) {
                    ArrayList singleBox = (ArrayList) VoroPPData.get(j);
                    int num_vertex = (Integer) singleBox.get(2);
                    int number_of_faces = (Integer) singleBox.get(3 + num_vertex);
                    lineaOUT = "      " + Integer.toString(number_of_faces);
                    for (int i = 0; i < number_of_faces; i++) {
                        //COMPLETE HERE
                        int[] indexs = (int[]) singleBox.get(4 + num_vertex + i);
                        //now I know how many vertices this face has:
                        int n_vertex_of_face = indexs.length;
                        lineaOUT = lineaOUT + " " + Integer.toString(n_vertex_of_face) + " ";
                        for (int j1 = 0; j1 < n_vertex_of_face; j1++) {
                            int tmp_faces = global_index + indexs[j1];
                            lineaOUT = lineaOUT + Integer.toString(tmp_faces) + " ";

                        }
                        ps.println(lineaOUT);
                        lineaOUT = "      ";
                    }
                    global_index = global_index + num_vertex;

                }
                //////////////////////////////////////////////
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                int min_faceOffset = (Integer) faceOffset.get(0);
                int max_faceOffset = (Integer) faceOffset.get(faceOffset.size() - 1);

                lineaOUT = "        <DataArray type=\"Int32\" Name=\"faceoffsets\" format=\"ascii\" RangeMin=\"" + Integer.toString(min_faceOffset) + "\" RangeMax=\"" + Integer.toString(max_faceOffset) + "\">";
                ps.println(lineaOUT);
                i_tmp = 0;
                lineaOUT = "          ";
                for (int i = 0; i < faceOffset.size(); i++) {
                    int facetoffset = (Integer) faceOffset.get(i);
                    lineaOUT = lineaOUT + Integer.toString(facetoffset) + " ";
                    i_tmp++;
                    if (i_tmp == 5) {
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        i_tmp = 0;
                    }
                }
                ps.println(lineaOUT);
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                lineaOUT = "      </Cells>";
                ps.println(lineaOUT);
                lineaOUT = "    </Piece>";
                ps.println(lineaOUT);
                lineaOUT = "  </UnstructuredGrid>";
                ps.println(lineaOUT);
                lineaOUT = "</VTKFile>";
                ps.println(lineaOUT);

                fos.close();
            } // Catches any error conditions
            catch (IOException e) {
                String output = "Unable to write out.vtu file";
                Tough2Viewer.toLogFile(output);
                JOptionPane.showMessageDialog(null, output);
            }
        }
        String message = "Writing files " + fileVTU + " OK!!";
        JOptionPane.showMessageDialog(null, message);
        //Open an output stream
        try {
            String filePVD = onlypath + "/out.pvd";
            FileOutputStream fos = new FileOutputStream(filePVD, false);
            //DataOutputStream dos = new DataOutputStream(fos);
            PrintStream ps;
            // Print a line of text
            ps = new PrintStream(fos);
            String lineaOUT = "<VTKFile type=\"Collection\" version=\"0.1\" byte_order=\"LittleEndian\">";
            ps.println(lineaOUT);
            lineaOUT = "     <Collection>";
            ps.println(lineaOUT);
            for (int i = 0; i < time_steps; i++) {
                String time_i = Float.toString(get_Times(i));
                lineaOUT = "          <DataSet timestep=\"" + time_i + "\" file=\'out_" + Integer.toString(i) + ".vtu\'/>";
                ps.println(lineaOUT);
            }
            lineaOUT = "     </Collection>";
            ps.println(lineaOUT);
            lineaOUT = "</VTKFile>";
            ps.println(lineaOUT);
            fos.close();

        } catch (IOException e) {
            String output = "Unable to write out.vtu file";
            Tough2Viewer.toLogFile(output);
            JOptionPane.showMessageDialog(null, output);
        }

    }

    void Export2VTU_new(boolean[] to_print)//remove duplicate vertex and export the vertex values.....this one is tough!
    {
        int time_steps = 1;
        ArrayList faceOffset = new ArrayList();
        ArrayList pointOffset = new ArrayList();
        int rangemax_faces = 0;
        if (get_dataLoaded()) {
            time_steps = get_TimeSteps();
        }

        //[let's try to fix it here]
        //File filename=new File(WorkingPath);
        String onlypath = WorkingPath;

        String fileVTU = "";

        for (int i_t = 0; i_t < time_steps; i_t++) {
            if (!to_print[i_t]) {
                continue;
            }
            if (get_dataLoaded()) {
                fileVTU = new java.io.File(onlypath, "out_" + Integer.toString(i_t) + ".vtu").getPath();
            } else {
                fileVTU = new java.io.File(onlypath, "out" + ".vtu").getPath();
            }
            int n_of_cells = VoroPPData.size();
            int total_vertex = 0;
            int total_faces = 0;
            int total_indexes = 0;
            String lineaOUT;
            int global_index = 0;
            int face_offset = 0;
            //Here a preliminary loop was done, counting how many vertices each cell has.
            //Then I had thrown them all in.
            //This is not good because many vertices get duplicated, since usually at least 3 cells share the same vertex
            //
            for (int i = 0; i < n_of_cells; i++) {
                ArrayList singleBox = (ArrayList) VoroPPData.get(i);
                int num_vertex = (Integer) singleBox.get(2);
                int number_of_faces = (Integer) singleBox.get(3 + num_vertex);
                face_offset++;
                for (int i1 = 0; i1 < number_of_faces; i1++) {
                    //COMPLETE HERE
                    face_offset++;
                    int[] indexs = (int[]) singleBox.get(4 + num_vertex + i1);
                    total_indexes = total_indexes + indexs.length;
                    int n_vertex_of_face = indexs.length;
                    face_offset = face_offset + n_vertex_of_face;
                    for (int j1 = 0; j1 < n_vertex_of_face; j1++) {
                        int tmp_faces = global_index + indexs[j1];
                        if (tmp_faces > rangemax_faces) {
                            rangemax_faces = tmp_faces;
                        }

                    }
                }
                total_vertex = total_vertex + num_vertex;
                pointOffset.add(total_vertex);
                total_faces = total_faces + number_of_faces;
                global_index = global_index + num_vertex;
                faceOffset.add(face_offset);
            }
            //
            //I store all the vertices in one huge vector, and all the indices in another one.
            //then I run a check and when I find a duplicate, I put the right index in the connectivity array;
            //then the variable of that point is computed as the average of the cells that share it.
            //a bit complicated but doable...
            int i_vertex = 0;
            Point3d[] vertex_global = new Point3d[total_vertex];
            int[] cell_index = new int[total_vertex];
            for (int j = 0; j < n_of_cells; j++) {
                ArrayList singleBox = (ArrayList) VoroPPData.get(j);
                double[] centerD = (double[]) singleBox.get(1);//POS=1
                int num_vertex = (Integer) singleBox.get(2);
                Point3d[] vertex = new Point3d[num_vertex];
                for (int i = 0; i < num_vertex; i++) {
                    double[] v = (double[]) singleBox.get(3 + i);
                    vertex[i] = new Point3d(v[0] + centerD[0], v[1] + centerD[1], v[2] + centerD[2]);
                    vertex_global[i_vertex] = vertex[i];
                    cell_index[i_vertex] = j;
                    i_vertex++;
                }
            }
            //now I check the whole vector and either keep the point and the index, or only the index.
            //the total number of indices must obviously be the number of vertices!
            //the first one is added, the others we'll see...
            ArrayList vertex_clean = new ArrayList(); //I use an ArrayList because I don't know how many there are...
            int[] vertex_connectivity = new int[total_vertex];//I know how many there are. If there were no duplicates it would be 1,2,3,4, etc...
            ArrayList<ArrayList> cells_of_vertex = new ArrayList();

//            vertex_clean.add(vertex_global[0]);
//            vertex_connectivity[0]=0;
            for (int i_v = 0; i_v < total_vertex; i_v++) {
                int test = checkVertexDuplicated(vertex_clean, vertex_global[i_v]);
                if (test < 0)//not present, add it
                {
                    vertex_clean.add(vertex_global[i_v]);
                    ArrayList temp = new ArrayList();
                    temp.add(cell_index[i_v]);
                    cells_of_vertex.add(temp);
                    vertex_connectivity[i_v] = vertex_clean.size() - 1;
                } else//present, I take note of the index
                {
                    vertex_connectivity[i_v] = test;
                    cells_of_vertex.get(test).add(cell_index[i_v]);
                }
            }

            //////////////////////////////////////////////////////////////////////////
            /////////////////////////////////////////////////////////////////////////
            /////////
            /////////  INTERPOLATING VERTEX DATA
            /////////
            ////////////////////////////////////////////////////////////////////////
            ////////////////////////////////////////////////////////////////////////
            double[][] VertexData = new double[vertex_clean.size()][number_of_variables];
            if (get_dataLoaded()) {
                for (int i_v = 0; i_v < number_of_variables; i_v++) {
                    for (int j = 0; j < vertex_clean.size(); j++) {
                        ArrayList CellsPerVertex = cells_of_vertex.get(j);
                        double var_weighted = 0.0;
                        for (int k = 0; k < CellsPerVertex.size(); k++) {
                            var_weighted += get_dataArray((int) CellsPerVertex.get(k), i_t, i_v);
                        }
                        VertexData[j][i_v] = var_weighted / CellsPerVertex.size();
                    }
                }
            }

            //writing header
            try {
                //Open an output stream
                FileOutputStream fos = new FileOutputStream(fileVTU, false);
                //DataOutputStream dos = new DataOutputStream(fos);
                PrintStream ps;
                // Print a line of text
                ps = new PrintStream(fos);
                lineaOUT = "<?xml version=\"1.0\"?>";
                ps.println(lineaOUT);
                lineaOUT = "<VTKFile type=\"UnstructuredGrid\" version=\"0.1\" byte_order=\"LittleEndian\" compressor=\"vtkZLibDataCompressor\">";
                ps.println(lineaOUT);
                lineaOUT = "  <UnstructuredGrid>";
                ps.println(lineaOUT);
                //OLD LINE OUT
                //lineaOUT = "    <Piece NumberOfPoints=\"" + Integer.toString(total_vertex) + "\" NumberOfCells=\"" + Integer.toString(n_of_cells) + "\">";
                //New Header withou duplicates
                lineaOUT = "    <Piece NumberOfPoints=\"" + Integer.toString(vertex_clean.size()) + "\" NumberOfCells=\"" + Integer.toString(n_of_cells) + "\">";
                ps.println(lineaOUT);
//                lineaOUT = "      <PointData>";
//                ps.println(lineaOUT);
//                lineaOUT = "      </PointData>";
//                ps.println(lineaOUT);
                if (mesh_file_is_loaded)//this imply that we have no output data...
                {

                    lineaOUT = "      <CellData Scalars=\"TOUGH2\">";
                    ps.println(lineaOUT);
                    int n_rockstype = getRockTypesNumber();
                    lineaOUT = "        <DataArray type=\"Float32\" Name=\"RockTypes\" format=\"ascii\" RangeMin=\"0\" RangeMax=\"" + Integer.toString(n_rockstype - 1) + "\">";
                    ps.println(lineaOUT);
                    lineaOUT = "          ";
                    int i_tmp = 0;
                    for (int j = 0; j < n_of_cells; j++) {
                        int rocktype = Tough2Viewer.dataobj.get_RockType(j);
                        lineaOUT = lineaOUT + Integer.toString(rocktype) + " ";
                        i_tmp++;
                        if (i_tmp == 5) {
                            ps.println(lineaOUT);
                            lineaOUT = "          ";
                            i_tmp = 0;
                        }
                    }
                    ps.println(lineaOUT);
                    lineaOUT = "        </DataArray>";
                    ps.println(lineaOUT);
                    //
                    //
                    //Printing IDs of the tough2viewer.dat file. This allow to understand what block is clicked/selected in paraview
                    //
                    //
                    ArrayList singleBox_0 = (ArrayList) VoroPPData.get(0);
                    int IDs_min = (int) singleBox_0.get(0);
                    ArrayList singleBox_last = (ArrayList) VoroPPData.get(n_of_cells - 1);
                    int IDs_max = (int) singleBox_last.get(0);

                    lineaOUT = "        <DataArray type=\"Float32\" Name=\"ID_T2V_a\" format=\"ascii\" RangeMin=\"" + Integer.toString(IDs_min) + "\" RangeMax=\"" + Integer.toString(IDs_max) + "\">";
                    ps.println(lineaOUT);
                    lineaOUT = "          ";
                    i_tmp = 0;
                    for (int j = 0; j < n_of_cells; j++) {
                        ArrayList singleBox = (ArrayList) VoroPPData.get(j);
                        int Ids = (int) singleBox.get(0);
                        lineaOUT = lineaOUT + Integer.toString(Ids) + " ";
                        i_tmp++;
                        if (i_tmp == 5) {
                            ps.println(lineaOUT);
                            lineaOUT = "          ";
                            i_tmp = 0;
                        }
                    }
                    ps.println(lineaOUT);
                    lineaOUT = "        </DataArray>";
                    ps.println(lineaOUT);
                    /////////////////
                    ////////////////
                    //    lineaOUT="      </CellData>";
                    //    ps.println (lineaOUT);
                }
                if (get_dataLoaded()) {
                    String[] var = getVariableName();
                    for (int i_v = 0; i_v < number_of_variables; i_v++) {
                        double[] variableMinMax = new double[4];
                        variableMinMax[0] = get_GlobalScale(i_v, 0);
                        variableMinMax[1] = get_GlobalScale(i_v, 1);
                        lineaOUT = "        <DataArray type=\"Float32\" Name=\"" + var[i_v] + "\" format=\"ascii\" RangeMin=\"" + Double.toString(variableMinMax[0]) + "\" RangeMax=\"" + Double.toString(variableMinMax[1]) + "\">";
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        int i_tmp = 0;
                        for (int j = 0; j < n_of_cells; j++) {
                            double value = get_dataArray(j, i_t, i_v);
                            lineaOUT = lineaOUT + Double.toString(value) + " ";
                            if(lineaOUT.contains("Infinity"))
                            {
                                lineaOUT.replace("Infinity","1.0E+25");
                            }
                            i_tmp++;
                            if (i_tmp == 5) {
                                ps.println(lineaOUT);
                                lineaOUT = "          ";
                                i_tmp = 0;
                            }
                        }
                        ps.println(lineaOUT);
                        lineaOUT = "        </DataArray>";
                        ps.println(lineaOUT);
                    }

                    if (FluxFound) {
                        if (modflow_model == false) {
                            CreateVectorData3D();
                        }
                        String[] fluxname = getFLOWName();
                        for (int iv = 0; iv < get_number_of_flux_variables(); iv++) {
                            lineaOUT = "        <DataArray type=\"Float32\" Name=\"" + fluxname[iv] + "\" NumberOfComponents=\"3\" format=\"ascii\"> ";
                            ps.println(lineaOUT);
                            for (int j = 0; j < n_of_cells; j++) {
                                double x1 = get_VectorDataArray(j, i_t, iv * 3 + 0);
                                double y1 = get_VectorDataArray(j, i_t, iv * 3 + 1);
                                double z1 = get_VectorDataArray(j, i_t, iv * 3 + 2);
                                lineaOUT = "           " + Double.toString(x1) + " " + Double.toString(y1) + " " + Double.toString(z1);
                                ps.println(lineaOUT);
                            }
                            lineaOUT = "        </DataArray>";
                            ps.println(lineaOUT);
                        }
                    }
                }
                if (mesh_file_is_loaded)//this imply that we have no output data...
                {
                    lineaOUT = "      </CellData>";
                    ps.println(lineaOUT);
                }
// FROM HERE WE START WRITING POINT DATA VALUES

                lineaOUT = "      <PointData Scalars=\"Model\">";
                ps.println(lineaOUT);
                if (get_dataLoaded()) {
                    String[] var = getVariableName();
                    for (int i_v = 0; i_v < number_of_variables; i_v++) {

                        lineaOUT = "        <DataArray type=\"Float64\" Name=\"Vertex" + var[i_v] + "\" format=\"ascii\">";
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        int i_tmp = 0;
                        for (int j = 0; j < vertex_clean.size(); j++) {
                            double value = VertexData[j][i_v];
                            lineaOUT = lineaOUT + Double.toString(value) + " ";
                            i_tmp++;
                            if (i_tmp == 5) {
                                ps.println(lineaOUT);
                                lineaOUT = "          ";
                                i_tmp = 0;
                            }
                        }
                        ps.println(lineaOUT);
                        lineaOUT = "        </DataArray>";
                        ps.println(lineaOUT);
                    }
                }
                lineaOUT = "      </PointData>";
                ps.println(lineaOUT);

                lineaOUT = "      <Points>";
                ps.println(lineaOUT);
                double rangemax = Math.sqrt((xmax - xmin) * (xmax - xmin) + (ymax - ymin) * (ymax - ymin) + (zmax - zmin) * (zmax - zmin));
                lineaOUT = "        <DataArray type=\"Float64\" Name=\"Points\" NumberOfComponents=\"3\" format=\"ascii\" RangeMin=\"0\" RangeMax=\"" + Double.toString(rangemax) + "\">";
                ps.println(lineaOUT);

                //starting write vertex
                //we write also duplicates...
                //OLD writing with duplicates...[20222-10-01]
//                for (int j = 0; j < n_of_cells; j++) {
//                    ArrayList singleBox = (ArrayList) VoroPPData.get(j);
//                    int num_vertex = (Integer) singleBox.get(2);
//                    double[] centerD = (double[]) singleBox.get(1);//POS=1
//                    num_vertex = (Integer) singleBox.get(2);
//                    Point3d[] vertex = new Point3d[num_vertex];
//                    for (int i = 0; i < num_vertex; i++) {
//                        double[] v = (double[]) singleBox.get(3 + i);
//                        vertex[i] = new Point3d(v[0] + centerD[0], v[1] + centerD[1], v[2] + centerD[2]);
//                        lineaOUT = "          " + Double.toString(vertex[i].x) + " " + Double.toString(vertex[i].y) + " " + Double.toString(vertex[i].z);
//                        ps.println(lineaOUT);
//                    }
//                }
                for (int j = 0; j < vertex_clean.size(); j++) {
                    Point3d vertex_j = (Point3d) vertex_clean.get(j);
                    lineaOUT = "          " + Double.toString(vertex_j.x) + " " + Double.toString(vertex_j.y) + " " + Double.toString(vertex_j.z);
                    ps.println(lineaOUT);
                }
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                lineaOUT = "      </Points>";
                ps.println(lineaOUT);
                //starting writing faces
                //faces start from 0....
                lineaOUT = "      <Cells>";
                ps.println(lineaOUT);
                lineaOUT = "        <DataArray type=\"Int32\" Name=\"connectivity\" format=\"ascii\" RangeMin=\"0\" RangeMax=\"" + Integer.toString(total_vertex - 1) + "\">";
                ps.println(lineaOUT);
                int i_tmp = 0;
                lineaOUT = "          ";
                for (int i = 0; i < total_vertex; i++) {
                    lineaOUT = lineaOUT + Integer.toString(vertex_connectivity[i]) + " ";
                    i_tmp++;
                    if (i_tmp == 5) {
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        i_tmp = 0;
                    }

                }
                ps.println(lineaOUT);
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                int min_pointOffset = (Integer) pointOffset.get(0);
                int max_pointOffset = (Integer) pointOffset.get(pointOffset.size() - 1);
                lineaOUT = "        <DataArray type=\"Int32\" Name=\"offsets\" format=\"ascii\" RangeMin=\"" + Integer.toString(min_pointOffset) + "\" RangeMax=\"" + Integer.toString(max_pointOffset) + "\">";
                ps.println(lineaOUT);
                i_tmp = 0;
                lineaOUT = "          ";
                for (int i = 0; i < pointOffset.size(); i++) {
                    int pointoffset = (Integer) pointOffset.get(i);
                    lineaOUT = lineaOUT + Integer.toString(pointoffset) + " ";
                    i_tmp++;
                    if (i_tmp == 5) {
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        i_tmp = 0;
                    }
                }
                ps.println(lineaOUT);
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                lineaOUT = "        <DataArray type=\"UInt8\" Name=\"types\" format=\"ascii\" RangeMin=\"42\" RangeMax=\"42\">";
                ps.println(lineaOUT);
                i_tmp = 0;
                lineaOUT = "          ";
                for (int i = 0; i < n_of_cells; i++) {
                    lineaOUT = lineaOUT + "42 ";
                    i_tmp++;
                    if (i_tmp == 5) {
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        i_tmp = 0;
                    }
                }
                ps.println(lineaOUT);

                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);

                lineaOUT = "        <DataArray type=\"Int32\" Name=\"faces\" format=\"ascii\" RangeMin=\"0\" RangeMax=\"" + Integer.toString(rangemax_faces) + "\">";
                ps.println(lineaOUT);

                /////////////////////////////////////////
                global_index = 0;
                for (int j = 0; j < n_of_cells; j++) {
                    ArrayList singleBox = (ArrayList) VoroPPData.get(j);
                    int num_vertex = (Integer) singleBox.get(2);
                    int number_of_faces = (Integer) singleBox.get(3 + num_vertex);
                    lineaOUT = "      " + Integer.toString(number_of_faces);
                    for (int i = 0; i < number_of_faces; i++) {
                        //COMPLETE HERE
                        int[] indexs = (int[]) singleBox.get(4 + num_vertex + i);
                        //now I know how many vertices this face has:
                        int n_vertex_of_face = indexs.length;
                        lineaOUT = lineaOUT + " " + Integer.toString(n_vertex_of_face) + " ";
                        for (int j1 = 0; j1 < n_vertex_of_face; j1++) {
                            int tmp_faces = global_index + indexs[j1];
                            //convert to the new index

                            lineaOUT = lineaOUT + Integer.toString(vertex_connectivity[tmp_faces]) + " ";

                        }
                        ps.println(lineaOUT);
                        lineaOUT = "      ";
                    }
                    global_index = global_index + num_vertex;

                }
                //////////////////////////////////////////////
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                int min_faceOffset = (Integer) faceOffset.get(0);
                int max_faceOffset = (Integer) faceOffset.get(faceOffset.size() - 1);

                lineaOUT = "        <DataArray type=\"Int32\" Name=\"faceoffsets\" format=\"ascii\" RangeMin=\"" + Integer.toString(min_faceOffset) + "\" RangeMax=\"" + Integer.toString(max_faceOffset) + "\">";
                ps.println(lineaOUT);
                i_tmp = 0;
                lineaOUT = "          ";
                for (int i = 0; i < faceOffset.size(); i++) {
                    int facetoffset = (Integer) faceOffset.get(i);
                    lineaOUT = lineaOUT + Integer.toString(facetoffset) + " ";
                    i_tmp++;
                    if (i_tmp == 5) {
                        ps.println(lineaOUT);
                        lineaOUT = "          ";
                        i_tmp = 0;
                    }
                }
                ps.println(lineaOUT);
                lineaOUT = "        </DataArray>";
                ps.println(lineaOUT);
                lineaOUT = "      </Cells>";
                ps.println(lineaOUT);
                lineaOUT = "    </Piece>";
                ps.println(lineaOUT);
                lineaOUT = "  </UnstructuredGrid>";
                ps.println(lineaOUT);
                lineaOUT = "</VTKFile>";
                ps.println(lineaOUT);

                fos.close();
            } // Catches any error conditions
            catch (IOException e) {
                String output = "Unable to write out.vtu file";
                Tough2Viewer.toLogFile(output);
                JOptionPane.showMessageDialog(null, output);
            }
        }
        String message = "Writing files " + fileVTU + " OK!!";
        JOptionPane.showMessageDialog(null, message);
        //Open an output stream
        try {
            String filePVD = onlypath + "/out.pvd";
            FileOutputStream fos = new FileOutputStream(filePVD, false);
            //DataOutputStream dos = new DataOutputStream(fos);
            PrintStream ps;
            // Print a line of text
            ps = new PrintStream(fos);
            String lineaOUT = "<VTKFile type=\"Collection\" version=\"0.1\" byte_order=\"LittleEndian\">";
            ps.println(lineaOUT);
            lineaOUT = "     <Collection>";
            ps.println(lineaOUT);
            for (int i = 0; i < time_steps; i++) {
                String time_i = Float.toString(get_Times(i));
                lineaOUT = "          <DataSet timestep=\"" + time_i + "\" file=\'out_" + Integer.toString(i) + ".vtu\'/>";
                ps.println(lineaOUT);
            }
            lineaOUT = "     </Collection>";
            ps.println(lineaOUT);
            lineaOUT = "</VTKFile>";
            ps.println(lineaOUT);
            fos.close();

        } catch (IOException e) {
            String output = "Unable to write out.vtu file";
            Tough2Viewer.toLogFile(output);
            JOptionPane.showMessageDialog(null, output);
        }

    }

    int checkVertexDuplicated(ArrayList points, Point3d point) {
        for (int i = 0; i < points.size(); i++) {
            Point3d point_i = (Point3d) points.get(i);
            double dist = point_i.distance(point);
            if (dist < 1.0e-3) {
                return i;
            }
        }
        return -1;
    }

    public void variable_name_check() {
        String variables_name_tmp[] = getVariableName();
        int n_var = variables_name_tmp.length;
        for (int i = 0; i < n_var; i++) {
            for (int j = i + 1; j < n_var; j++) {
                int index = 0;
                if (variables_name_tmp[i].contentEquals(variables_name_tmp[j])) {
                    variables_name_tmp[j] += "_" + Integer.toString(index);
                }
            }
        }
        for (int i = 0; i < n_var; i++) {
            variables_name_eos[i] = variables_name_tmp[i];
        }

    }

    public boolean write_tough2viewer_settings() {
        String strFilePath = Tough2ViewerPRJ.AppFiles.path("tough2viewer.ini");
        try {
            // Open an output stream
            FileOutputStream fos = new FileOutputStream(strFilePath, false);
            PrintStream ps;
            // Print a line of text
            ps = new PrintStream(fos);
            String linea_out;
            linea_out = "Shrink_factor=" + Double.toString(contrazione) + "\n";
            ps.println(linea_out);
            linea_out = "Zfactor=" + Double.toString(Zfactor) + "\n";
            ps.println(linea_out);

            linea_out = "3DBackground=" + Double.toString(bgColor.x) + " " + Double.toString(bgColor.y) + " " + Double.toString(bgColor.z) + "\n";
            ps.println(linea_out);
            linea_out = "3D_Lights=";
            for (int i = 0; i < 4; i++) {
                int value = 0;
                if (light_3D[i]) {
                    value = 1;
                }
                linea_out = linea_out + " " + Integer.toString(value);
            }
            linea_out = linea_out + "\n";
            ps.println(linea_out);
            int value = 0;
            if (axis3dvisible) {
                value = 1;
            }
            linea_out = "3D_axis=" + Integer.toString(value) + "\n";
            ps.println(linea_out);
            linea_out = "3D_bound=" + (boundVisible3D ? "1" : "0") + "\n";
            ps.println(linea_out);
            linea_out = "3D_axis_coordinates=" + (axisCoordVisible ? "1" : "0") + "\n";
            ps.println(linea_out);
            linea_out = "FormatDouble=" + Tough2Viewer.dataobj.FormatDouble + "\n";
            ps.println(linea_out);
            ps.println("GuiSnapshot_Open=" + (GuiSnapshot.isEnabled() ? "1" : "0"));
            ps.println("GuiSnapshot_Close=" + (GuiSnapshot.isOnClose() ? "1" : "0"));
            ps.println("GuiSnapshot_Change=" + (GuiSnapshot.isOnChange() ? "1" : "0"));
            ps.println("GuiSnapshot_DoubleClick=" + (GuiSnapshot.isOnDoubleClick() ? "1" : "0"));
            for (java.util.Map.Entry<String, String> lf : lastFolders.entrySet()) {
                ps.println("LastFolder_" + lf.getKey() + "=" + lf.getValue());
            }
            for (java.util.Map.Entry<String, String> ms : multiSimSettings.entrySet()) {
                String enc = ms.getValue().replace("\\", "\\\\").replace("\r", "").replace("\n", "\\n");
                ps.println("MultiSim_" + ms.getKey() + "=" + enc);
            }
            linea_out="MonitoringFileLINEQFolder="+MonitoringFileLINEQFolder;
            ps.println(linea_out);
            linea_out="GeoStatToolSGSIMFolder="+GeoStatToolSGSIMFolder;
            ps.println(linea_out);
            linea_out="GeoStatToolTBSIMFolder="+GeoStatToolTBSIMFolder;
            ps.println(linea_out);
            fos.close();
        } // Catches any error conditions
        catch (IOException e) {
            String output = "Unable to write file tough2viewer.ini";
            Tough2Viewer.toLogFile(output);
            System.exit(-1);
        }

        return true;
    }

    public boolean read_MESH_file_old(File file, int gridtype)//structured:gridtype=0;unstructured:gridtype=1;voro++=2
    {
        boolean read_index = false;
        String FilePath = file.getAbsolutePath();
        String FilePathString = file.getPath();

        set_WorkingPath(FilePath);
        float xmin_l = 1.0e20f;
        float xmax_l = -1.0e20f;
        float ymin_l = 1.0e20f;
        float ymax_l = -1.0e20f;
        float zmin_l = 1.0e20f;
        float zmax_l = -1.0e20f;
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
        //scanning the file to see how many blocks it consists of....
        ArrayList TotalLine = new ArrayList();
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();
            boolean end_elem = true;
            int nxyz_temp = 0;
            boolean end_conne = true;
            while (dis.available() != 0 || end_conne) {
                while (end_elem) {
                    linea = (String) dis.readLine();
                    String sottostringa;
                    ArrayList SingolLine = new ArrayList();
                    if (linea.length() < 10) {
                        nxyz_temp = TotalLine.size();
                        set_nxyz(nxyz_temp);
                        XoYoZoArrayCreate(nxyz_temp);
                        dimXArrayCreate(nxyz_temp);
                        dimYArrayCreate(nxyz_temp);
                        dimZArrayCreate(nxyz_temp);
                        BlockNamesArrayCreate(nxyz_temp);
                        RockTypeArrayCreate(nxyz_temp);
                        BlockVolume = new double[nxyz_temp];
                        Block_n_conne = new float[nxyz_temp];
                        AHTX = new double[nxyz_temp];
                        if (gridtype == 1) {
                            //initializations as in read_IN_file
                            XoYoZoArrayCreate(nxyz);
                            dimZArrayCreate(nxyz);
                            BlockNamesArrayCreate(nxyz);
                            RockTypeArrayCreate(nxyz);
                            voronoiGeometryBox = new ArrayList[nxyz];
                        }
                        for (int i = 0; i < nxyz_temp; i++) {
                            ArrayList subline = (ArrayList) TotalLine.get(i);
                            String blockName = (String) subline.get(0);
                            String blockMaterialType = (String) subline.get(1);
                            String xos = (String) subline.get(2);
                            String yos = (String) subline.get(3);
                            String zos = (String) subline.get(4);
                            String volume_s = (String) subline.get(5);
                            String area_s = (String) subline.get(6);
                            if (xos.contains("          ")) {
                                xos = "0.0";
                            }
                            if (yos.contains("          ")) {
                                yos = "0.0";
                            }
                            if (zos.contains("          ")) {
                                zos = "0.0";
                            }
                            if (area_s.contains("          ")) {
                                area_s = "0.0";
                            }
                            Float xo;
                            Float yo;
                            Float zo;
                            Double volume_f;
                            Double area_f;
                            try {
                                xo = Float.parseFloat(xos);
                                yo = Float.parseFloat(yos);
                                zo = Float.parseFloat(zos);
                                volume_f = Double.parseDouble(volume_s);
                                area_f = Double.parseDouble(area_s);
                            } catch (Exception es) {
                                String a = es.toString();
                                String error = "String Conversion error of" + xos + ", " + yos + ", " + zos + ", " + volume_s;
                                JOptionPane.showMessageDialog(null, error);
                                JOptionPane.showMessageDialog(null, a);
                                return false;
                            }
                            xmin_l = min(xo, xmin_l);
                            xmax_l = max(xo, xmax_l);
                            ymin_l = min(yo, ymin_l);
                            ymax_l = max(yo, ymax_l);
                            zmin_l = min(zo, zmin_l);
                            zmax_l = max(zo, zmax_l);

                            set_BlockName(blockName, i);
                            set_rock_type(blockMaterialType, i);
                            BlockVolume[i] = volume_f;
                            AHTX[i] = area_f;
//                        if(volume_f>=big_float){BlockVolume[i]=big_float;
//                        }else{BlockVolume[i]=volume_f;}

                            if (gridtype != 2) {
                                set_Xo(xo, i);
                                set_Yo(yo, i);
                                set_Zo(zo, i);
                            } else {
                                ArrayList singleBox = (ArrayList) Tough2Viewer.dataobj.VoroPPData.get(i);
                                double[] centerD = (double[]) singleBox.get(1);
                                set_Xo((float) centerD[0], i);
                                set_Yo((float) centerD[1], i);
                                set_Zo((float) centerD[2], i);
                            }
                            if (gridtype == 1) {
                                voronoiGeometryBox[i] = new ArrayList();
                                Point2d punto = new Point2d(xo, yo);
                                voronoiGeometryBox[i].add(punto);
                            }

                        }
                        end_elem = false;
                    } else {
                        sottostringa = linea.substring(0, eleme_lenght);
                        SingolLine.add(sottostringa);
                        sottostringa = linea.substring(15, 20);
                        SingolLine.add(sottostringa);
                        if (linea.length() < 60) {
                            String error = "Check MESH file. Line length<60 (" + Integer.toString(linea.length()) + ")";
                            JOptionPane.showMessageDialog(null, error);
                            return false;
                        } else {
                            sottostringa = linea.substring(50, 60);
                            SingolLine.add(sottostringa);
                        }
                        if (linea.length() < 70) {
                            sottostringa = "0.0";
                            SingolLine.add(sottostringa);
                        } else {
                            sottostringa = linea.substring(60, 70);
                            SingolLine.add(sottostringa);
                        }
                        if (linea.length() < 80) {
                            sottostringa = "0.0";
                            SingolLine.add(sottostringa);
                        } else {
                            sottostringa = linea.substring(70, 80);
                            SingolLine.add(sottostringa);
                        }
                        //Volume
                        sottostringa = linea.substring(20, 30);
                        SingolLine.add(sottostringa);
                        //AREA (TOP or BOTTOM)
                        sottostringa = linea.substring(30, 40);
                        SingolLine.add(sottostringa);

                        TotalLine.add(SingolLine);
                    }
                }//end while2

                // FROM here I read CONNE:
                ////reading CONNE....
                //conneArrayList.clear();
                conneArrayList = new ArrayList();
                linea = (String) dis.readLine();
                if (linea.contains("CONNE") || linea.contains("conne")) {
                    int i = 0;
                } else {
                    String error = "Check MESH file. CONNE or conne keyword not found";
                    JOptionPane.showMessageDialog(null, error);
                }
                //

                while (end_conne) {
                    linea = (String) dis.readLine();
                    //System.out.print(linea);
                    if (linea == null) {
                        end_conne = false;
                    } else if (linea.contains("+++")) {
                        end_conne = false;
                        read_index = true;
                        ///if this is present there also seem to be the connection indices
                    } else if (linea.contains("Connection information after")) {
                        end_conne = false;
                        read_index = false;
                        ///if this is present there also seem to be the connection indices
                    } else if (linea.length() < 10) {
                        end_conne = false;
                    } else {

                        //here the code that reads the rows should be added
                        //then the check on who they are is done....
                        conneArrayList.add(linea);
                    }
                }
                //here I have finished reading the conne!!!
                //from here on I have to read many integers (n connections times two) to know the indices
                int n_con = conneArrayList.size();
                ConnectionTable = new int[n_con][2];
                ConnectionTableToBeCreate = false;
                InterfaceArea = new float[n_con];
                int i1 = 0;
                if (read_index)//I found +++. Reading the indices
                {
                    boolean read_test = true;
                    int number_of_ints = 0;
                    int len_int = 0;
                    while (dis.available() != 0) {
                        linea = dis.readLine();
                        if (linea.contains("Connection information after")) {
                            read_test = false;
                            read_index = false;
                            ///if this is present there also seem to be the connection indices
                        }
                        if (read_test) {
                            String[] test = JoeStringUtils1.parseSpace(linea);
                            number_of_ints = test.length;
                            read_test = false;
                            if (number_of_ints == 0) {
                                read_index = false;
                                break;
                            }
                            len_int = (int) linea.length() / number_of_ints;
                        }
                        for (int i = 0; i < linea.length(); i = i + len_int * 2) {
                            int i_first;
                            int i_second;
                            try {
                                i_first = (int) Float.parseFloat(linea.substring(i, i + len_int));
                                i_second = (int) Float.parseFloat(linea.substring(i + len_int, i + len_int * 2));
                            } catch (Exception e) {
                                read_index = false;
                                break;
                            }
                            if (i1 >= n_con) {
                                read_index = false;
                                break;
                            }
                            ConnectionTable[i1][0] = i_first - 1;
                            ConnectionTable[i1][1] = i_second - 1;
                            Block_n_conne[i_first - 1]++;
                            Block_n_conne[i_second - 1]++;
                            i1++;
                        }
                        if (linea.length() < 80) {
                            end_conne = false;
                        }
                    }
                    if (i1 == n_con) {
                        //ok, we have read all the n_con indices 
                    } else {
                        //damn, some n_con indices are missing
                        read_index = false;
                    }
                }
                if (read_index == false) {
                    //here I have to find all the block indices
                    //for the connections. I will do it either with brute force
                    //or with binary search
                    for (int i = 0; i < n_con; i++) {
                        int[] n = new int[2];
                        String temp = (String) conneArrayList.get(i);
                        String block1 = temp.substring(0, eleme_lenght);
                        String block2 = temp.substring(eleme_lenght, 2 * eleme_lenght);
                        if (TwoBlockSearch(block1, block2, n) == false) {

                        } else {
                            ConnectionTable[i][0] = n[0];
                            ConnectionTable[i][1] = n[1];
                            Block_n_conne[n[0]]++;
                            Block_n_conne[n[1]]++;
                        }
                    }
                }
                //gridtype==0   >>> griglia strutturata
                if (gridtype == 0) {

                    //from here I now have to loop to find the distances (dimensions)
                    //we also need to see how many times a block is considered
                    //to double the dimension only for those with a single dim
                    //
                    int[][] dimxyz = new int[nxyz_temp][3];
                    for (int i = 0; i < n_con; i++) {
                        linea = (String) conneArrayList.get(i);
                        String sottostringa = linea.substring(30, 40);
                        float d1 = Float.parseFloat(sottostringa);
                        sottostringa = linea.substring(40, 50);
                        float d2 = Float.parseFloat(sottostringa);
                        sottostringa = linea.substring(50, 60);
                        InterfaceArea[i] = Float.parseFloat(sottostringa);
                        //find out which is the direction!!!!!
                        int index_block1 = ConnectionTable[i][0];
                        int index_block2 = ConnectionTable[i][1];
                        int griglia_cartesiana = 0;
                        // CHANGE DimBlockX_Left to DimBlockX_Right and DimBlockX_Left
                        // CHANGE DimBlockY_Front to DimBlockY_Right and DimBlockY_Front
                        // CHANGE DimBlockZ_Bottom to DimBlockZ_Top and DimBlockZ_Bottom
                        //if (get_Xo(index_block1) != get_Xo(index_block2) //old version
                        if (get_Xo(index_block1) < get_Xo(index_block2)) {

                            DimBlockX_Right[index_block1] = d1;
                            DimBlockX_Left[index_block2] = d2;
                            dimxyz[index_block1][0]++;
                            dimxyz[index_block2][0]++;
                            griglia_cartesiana++;
                        } else if (get_Xo(index_block1) > get_Xo(index_block2)) {
                            DimBlockX_Left[index_block1] = d1;
                            DimBlockX_Right[index_block2] = d2;
                            dimxyz[index_block1][0]++;
                            dimxyz[index_block2][0]++;
                            griglia_cartesiana++;
                        }

                        if (get_Yo(index_block1) < get_Yo(index_block2)) {
                            DimBlockY_Back[index_block1] = d1;
                            DimBlockY_Front[index_block2] = d2;
                            dimxyz[index_block1][1]++;
                            dimxyz[index_block2][1]++;
                            griglia_cartesiana++;
                        } else if (get_Yo(index_block1) > get_Yo(index_block2)) {
                            DimBlockY_Front[index_block1] = d1;
                            DimBlockY_Back[index_block2] = d2;
                            dimxyz[index_block1][1]++;
                            dimxyz[index_block2][1]++;
                            griglia_cartesiana++;
                        }

                        if (get_Zo(index_block1) > get_Zo(index_block2)) {
                            DimBlockZ_Bottom[index_block1] = d1;
                            DimBlockZ_Top[index_block2] = d2;
                            dimxyz[index_block1][2]++;
                            dimxyz[index_block2][2]++;
                            griglia_cartesiana++;
                        } else if (get_Zo(index_block1) < get_Zo(index_block2)) {
                            DimBlockZ_Top[index_block1] = d1;
                            DimBlockZ_Bottom[index_block2] = d2;
                            dimxyz[index_block1][2]++;
                            dimxyz[index_block2][2]++;
                            griglia_cartesiana++;
                        }

                        if (griglia_cartesiana > 1) {
                            String error = "Check MESH file. Not cartesian grid?";
                            JOptionPane.showMessageDialog(null, error);
                            String Block1 = get_BlockName(index_block1);
                            String Block2 = get_BlockName(index_block2);
                            String xyz1 = "[" + Double.toString(get_Xo(index_block1)) + "," + Double.toString(get_Yo(index_block1)) + "," + Double.toString(get_Zo(index_block1)) + "]";
                            String xyz2 = "[" + Double.toString(get_Xo(index_block2)) + "," + Double.toString(get_Yo(index_block2)) + "," + Double.toString(get_Zo(index_block2)) + "]";
                            error = "The 2 blocks are:" + Block1 + xyz1 + Block2 + xyz2;
                            JOptionPane.showMessageDialog(null, error);
                            return false;
                        }
                        if (griglia_cartesiana == 0) {
                            String error = "BlockName not found in CONNE table";
                            JOptionPane.showMessageDialog(null, error);
                            error = linea;
                            JOptionPane.showMessageDialog(null, error);
                            return false;
                        }
                    }
                    //This loop now checks whether a block was considered 2 times.
                    // if a block was taken only once (boundary blocks) then 
                    //the dimension is doubled. Debatable but nothing better for now
                    for (int i = 0; i < nxyz_temp; i++) {
                        if (dimxyz[i][0] == 1) {
                            DimBlockX_Left[i] = DimBlockX_Left[i] * 2;
                        }
                        if (dimxyz[i][1] == 1) {
                            DimBlockY_Front[i] = DimBlockY_Front[i] * 2;
                        }
                        if (dimxyz[i][2] == 1) {
                            DimBlockZ_Bottom[i] = DimBlockZ_Bottom[i] * 2;
                        }
                    }
                    //now we search for zero thickness blocks..
                    for (int i = 0; i < nxyz_temp; i++) {
                        if (dimxyz[i][2] == 0) {
                            for (int j = 0; j < nxyz_temp; j++) {
                                if (j == i || dimxyz[j][2] < 1) {
                                    continue;
                                }
                                if (Zo[i] == Zo[j]) {
                                    DimBlockZ_Bottom[i] = DimBlockZ_Bottom[j];
                                    DimBlockZ_Top[i] = DimBlockZ_Top[j];
                                }

                            }

                        }
                    }

                } else if (gridtype == 1) {
                    //unstructured grid
                    int[][] dimxyz = new int[nxyz_temp][3];
                    for (int i = 0; i < n_con; i++) {
                        linea = (String) conneArrayList.get(i);
                        String sottostringa = linea.substring(30, 40);
                        float dimBlock1 = Float.parseFloat(sottostringa);
                        sottostringa = linea.substring(40, 50);
                        float dimBlock2 = Float.parseFloat(sottostringa);
                        //find out which is the direction!!!!!
                        int index_block1 = ConnectionTable[i][0];
                        int index_block2 = ConnectionTable[i][1];
                        int griglia_cartesiana = 0;
                        if (get_Zo(index_block1) != get_Zo(index_block2)) {
                            DimBlockZ_Bottom[index_block1] = DimBlockZ_Bottom[index_block1] + dimBlock1;
                            DimBlockZ_Bottom[index_block2] = DimBlockZ_Bottom[index_block2] + dimBlock2;
                            dimxyz[index_block1][2]++;
                            dimxyz[index_block2][2]++;
                            griglia_cartesiana++;
                        }
                    }
                    //This loop now checks whether a block was considered 2 times.
                    // if a block was taken only once (boundary blocks) then 
                    //the dimension is doubled. Debatable but nothing better for now
                    for (int i = 0; i < nxyz_temp; i++) {
                        if (dimxyz[i][2] == 1) {
                            DimBlockZ_Bottom[i] = DimBlockZ_Bottom[i] * 2;
                        }
                    }
                }
                set_n_connections(n_con);
                break;
            }
            if (gridtype != 2) {
                set_xmin(xmin_l);
                set_xmax(xmax_l);
                set_ymin(ymin_l);
                set_ymax(ymax_l);
                set_zmin(zmin_l);
                set_zmax(zmax_l);
                Tough2Viewer.dataobj.xmin_node = xmin;
                Tough2Viewer.dataobj.ymin_node = ymin;
                Tough2Viewer.dataobj.zmin_node = zmin;
                Tough2Viewer.dataobj.xmax_node = xmax;
                Tough2Viewer.dataobj.ymax_node = ymax;
                Tough2Viewer.dataobj.zmax_node = zmax;
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        } catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }
        initializeRockType();
        mesh_file_is_loaded = true;
        return true;
    }

    /**
     * Integers of a line of the list of the connection indices of a MESH file: fixed fields (width 5, 6, 8 or 10) when the line is made
     * of whole fields (also if the numbers touch each other), otherwise numbers separated by blanks. null if the line is not made of
     * integers.
     */
    private static int[] parseIndexLine(String t) {
        try {
            int[] widths = {5, 6, 8, 10};
            String[] tok = t.trim().split("\\s+");
            int maxLen = 0;
            for (String x : tok) {
                maxLen = Math.max(maxLen, x.length());
                for (int i = 0; i < x.length(); i++) {
                    if (!Character.isDigit(x.charAt(i))) {
                        return null;
                    }
                }
            }
            for (int width : widths) {
                if (t.length() % width == 0 && maxLen <= width) {
                    int n = t.length() / width;
                    int[] r = new int[n];
                    boolean good = n % 2 == 0;
                    for (int k = 0; k < n && good; k++) {
                        String f = t.substring(k * width, (k + 1) * width).trim();
                        if (f.length() == 0) {
                            good = false;
                        } else {
                            r[k] = Integer.parseInt(f);
                        }
                    }
                    if (good) {
                        return r;
                    }
                }
            }
            int[] r = new int[tok.length];
            for (int k = 0; k < tok.length; k++) {
                r[k] = Integer.parseInt(tok[k]);
            }
            return r;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public boolean read_MESH_file(File file, int gridtype, int formatype)//structured:gridtype=0;unstructured:gridtype=1;voro++=2
    {
        loadedMeshFile = file;
        boolean read_index = false;
        String FilePath = file.getAbsolutePath();
        String FilePathString = file.getPath();
        set_WorkingPath(FilePath);
        double xmin_l = 1.0e20f;
        double xmax_l = -1.0e20f;
        double ymin_l = 1.0e20f;
        double ymax_l = -1.0e20f;
        double zmin_l = 1.0e20f;
        double zmax_l = -1.0e20f;
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
        //scanning the file to see how many blocks it consists of....
        ArrayList TotalLine = new ArrayList();
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            //A complete TOUGH2 input file (title, ROCKS, ... ELEME, CONNE) can be given instead of a MESH file:
            //in this case the lines before the ELEME block (with the ruler lines like "----*----1") are skipped.
            int linesBeforeEleme = 0;
            int firstBlockLineLength = 0;
            try (java.io.BufferedReader scan = new java.io.BufferedReader(new java.io.FileReader(file))) {
                String first = scan.readLine();
                if (first != null && !first.startsWith("ELEME")) {
                    int k = 1;
                    String l2;
                    while ((l2 = scan.readLine()) != null) {
                        if (l2.startsWith("ELEME")) {
                            linesBeforeEleme = k;
                            break;
                        }
                        k++;
                    }
                    if (l2 == null) {
                        linesBeforeEleme = 0;
                    }
                }
                if (first != null) {
                    String firstBlock = scan.readLine();//first block of ELEME
                    if (firstBlock != null) {
                        firstBlockLineLength = firstBlock.length();
                    }
                }
            } catch (IOException ex) {
                linesBeforeEleme = 0;
            }
            for (int skipLine = 0; skipLine < linesBeforeEleme; skipLine++) {
                dis.readLine();
            }
            linea = (String) dis.readLine();
            boolean end_elem = true;
            int nxyz_temp = 0;
            boolean end_conne = true;
            int[][] eleme_field = new int[2][17];
            eleme_field[0][0] = 15;
            eleme_field[0][1] = 20;
            eleme_field[0][2] = 60;
            eleme_field[0][3] = 50;
            eleme_field[0][4] = 60;
            eleme_field[0][5] = 70;
            eleme_field[0][6] = 60;
            eleme_field[0][7] = 70;
            eleme_field[0][8] = 80;
            eleme_field[0][9] = 70;
            eleme_field[0][10] = 80;
            eleme_field[0][11] = 20;
            eleme_field[0][12] = 30;
            eleme_field[0][13] = 30;
            eleme_field[0][14] = 40;
            eleme_field[0][15] = 40;
            eleme_field[0][16] = 50;
            
            eleme_field[1][0] = 15;
            eleme_field[1][1] = 20;
            eleme_field[1][2] = 100;
            eleme_field[1][3] = 80;
            eleme_field[1][4] = 100;
            eleme_field[1][5] = 120;
            eleme_field[1][6] = 100;
            eleme_field[1][7] = 120;
            eleme_field[1][8] = 140;
            eleme_field[1][9] = 120;
            eleme_field[1][10] = 140;
            eleme_field[1][11] = 20;
            eleme_field[1][12] = 40;
            eleme_field[1][13] = 40;
            eleme_field[1][14] = 60;
            eleme_field[1][15] = 40;
            eleme_field[1][16] = 50;
            int selected_index = formatype;//get the option selected in the GUI
            //the wide format (option of the GUI) cannot be used for a file with short lines (standard format, 80 characters): the file wins.
            //The opposite is not checked: standard blocks can have long lines (extra data of Voro++ files after the column 80).
            if (selected_index == 1 && firstBlockLineLength > 0 && firstBlockLineLength < 100) {
                selected_index = 0;
            }
            while (dis.available() != 0 || end_conne) {
                while (end_elem) {
                    linea = (String) dis.readLine();
                    String sottostringa;
                    ArrayList SingolLine = new ArrayList();
                    if (linea.length() < 10) {
                        break;
                    }
                    sottostringa = linea.substring(0, eleme_lenght);
                    SingolLine.add(sottostringa);
                    sottostringa = linea.substring(eleme_field[selected_index][0], eleme_field[selected_index][1]);//rocktype
                    SingolLine.add(sottostringa);
                    if (linea.length() < eleme_field[selected_index][3])
                    {//X
                        String error = "Check MESH file. Line length<50 (" + Integer.toString(linea.length()) + ")";
                        JOptionPane.showMessageDialog(null, error);
                        return false;
                    } else {
                        sottostringa = linea.substring(eleme_field[selected_index][3], min(eleme_field[selected_index][4], linea.length()));
                        SingolLine.add(sottostringa);
                    }
                    if (linea.length() < eleme_field[selected_index][6]) {//Y
                        sottostringa = "0.0";
                        SingolLine.add(sottostringa);
                    } else {
                        sottostringa = linea.substring(eleme_field[selected_index][6], min(eleme_field[selected_index][7], linea.length()));
                        SingolLine.add(sottostringa);
                    }
                    if (linea.length() < eleme_field[selected_index][9]) {//Z
                        sottostringa = "0.0";
                        SingolLine.add(sottostringa);
                    } else {
                        sottostringa = linea.substring(eleme_field[selected_index][9], min(eleme_field[selected_index][10], linea.length()));
                        SingolLine.add(sottostringa);
                    }
                    //Volume
                    sottostringa = linea.substring(eleme_field[selected_index][11], eleme_field[selected_index][12]);
                    SingolLine.add(sottostringa);
                    //AREA (TOP or BOTTOM)
                    sottostringa = linea.substring(eleme_field[selected_index][13], eleme_field[selected_index][14]);
                    SingolLine.add(sottostringa);
                    //PermModifiers
                    sottostringa = linea.substring(eleme_field[selected_index][15], eleme_field[selected_index][16]);
                    SingolLine.add(sottostringa);
                    
                    TotalLine.add(SingolLine);

                }//end while on ELEME elements
                //ELEME block data elaboration
                nxyz_temp = TotalLine.size();
                set_nxyz(nxyz_temp);
                XoYoZoArrayCreate(nxyz_temp);
                dimXArrayCreate(nxyz_temp);
                dimYArrayCreate(nxyz_temp);
                dimZArrayCreate(nxyz_temp);
                BlockNamesArrayCreate(nxyz_temp);
                RockTypeArrayCreate(nxyz_temp);
                BlockVolume = new double[nxyz_temp];
                Block_n_conne = new float[nxyz_temp];
                AHTX = new double[nxyz_temp];
                PermModifiers=new double[nxyz_temp];
                if (gridtype == 1) {
                    //initializations as in read_IN_file
                    XoYoZoArrayCreate(nxyz);
                    dimZArrayCreate(nxyz);
                    BlockNamesArrayCreate(nxyz);
                    RockTypeArrayCreate(nxyz);
                    voronoiGeometryBox = new ArrayList[nxyz];
                }
                for (int i = 0; i < nxyz_temp; i++) {
                    ArrayList subline = (ArrayList) TotalLine.get(i);
                    String blockName = (String) subline.get(0);
                    String blockMaterialType = (String) subline.get(1);
                    String xos = (String) subline.get(2);
                    String yos = (String) subline.get(3);
                    String zos = (String) subline.get(4);
                    String volume_s = (String) subline.get(5);
                    String area_s = (String) subline.get(6);
                    String PMX_s = (String) subline.get(7);
                    if (xos.contains("          ")) {
                        xos = "0.0";
                    }
                    if (yos.contains("          ")) {
                        yos = "0.0";
                    }
                    if (zos.contains("          ")) {
                        zos = "0.0";
                    }
                    if (area_s.contains("          ")) {
                        area_s = "0.0";
                    }
                    if (PMX_s.contains("          ")) {
                        PMX_s = "1.0";
                    }
                    double xo;
                    double yo;
                    double zo;
                    double volume_f;
                    double area_f;
                    double PMX_f;
                    try {
                        xo = Double.parseDouble(xos);
                        yo = Double.parseDouble(yos);
                        zo = Double.parseDouble(zos);
                        volume_f = Double.parseDouble(volume_s);
                        area_f = Double.parseDouble(area_s);
                        PMX_f = Double.parseDouble(PMX_s);
                    } catch (Exception es) {
                        String a = es.toString();
                        String error = "String Conversion error of" + xos + ", " + yos + ", " + zos + ", " + volume_s;
                        JOptionPane.showMessageDialog(null, error);
                        JOptionPane.showMessageDialog(null, a);
                        return false;
                    }
                    xmin_l = min(xo, xmin_l);
                    xmax_l = max(xo, xmax_l);
                    ymin_l = min(yo, ymin_l);
                    ymax_l = max(yo, ymax_l);
                    zmin_l = min(zo, zmin_l);
                    zmax_l = max(zo, zmax_l);

                    set_BlockName(blockName, i);
                    set_rock_type(blockMaterialType, i);
                    BlockVolume[i] = volume_f;
                    AHTX[i] = area_f;
                    PermModifiers[i]=PMX_f;

                    if (gridtype != 2) {
                        set_Xo(xo, i);
                        set_Yo(yo, i);
                        set_Zo(zo, i);
                    } else {
                        ArrayList singleBox = (ArrayList) Tough2Viewer.dataobj.VoroPPData.get(i);
                        double[] centerD = (double[]) singleBox.get(1);
                        set_Xo((float) centerD[0], i);
                        set_Yo((float) centerD[1], i);
                        set_Zo((float) centerD[2], i);
                    }
                    if (gridtype == 1) {
                        voronoiGeometryBox[i] = new ArrayList();
                        Point2d punto = new Point2d(xo, yo);
                        voronoiGeometryBox[i].add(punto);
                    }
                }

                // FROM here I read CONNE:
                ////reading CONNE....
                //conneArrayList.clear();
                conneArrayList = new ArrayList();
                linea = (String) dis.readLine();
                if (linea.contains("CONNE") || linea.contains("conne")) {
                    int i = 0;
                } else {
                    String error = "Check MESH file. CONNE or conne keyword not found";
                    JOptionPane.showMessageDialog(null, error);
                }
                //

                while (end_conne) {
                    linea = (String) dis.readLine();
                    //System.out.print(linea);
                    if (linea == null) {
                        end_conne = false;
                    } else if (linea.contains("+++")) {
                        end_conne = false;
                        read_index = true;
                        ///if this is present there also seem to be the connection indices
                    } else if (linea.contains("Connection information after")) {
                        end_conne = false;
                        read_index = false;
                        ///if this is present there also seem to be the connection indices
                    } else if (linea.length() < 10) {
                        end_conne = false;
                    } else {
                        //here the code that reads the rows should be added
                        //then the check on who they are is done....
                        conneArrayList.add(linea);
                    }
                }
                //here I have finished reading the conne!!!
                //from here on I have to read many integers (n connections times two) to know the indices
                int n_con = conneArrayList.size();
                ConnectionTable = new int[n_con][2];
                ConnectionTableToBeCreate = false;
                InterfaceArea = new float[n_con];
                int i1 = 0;
                if (read_index)//I found +++. Reading the indices
                {
                    //After "+++" there are the indices (1 based) of the two blocks of every connection, one pair per connection, in
                    //lines of 16 integers (format 16I5); the lines can have a different layout (other widths, free format), so every
                    //line is split into integers in the most suitable way. If anything is wrong, the indices are found by the
                    //names of the blocks of the connections (see below).
                    int[] idx = new int[2 * n_con];
                    int nIdx = 0;
                    boolean idxOk = true;
                    while (nIdx < idx.length) {
                        linea = dis.readLine();
                        if (linea == null) {
                            break;
                        }
                        String t = linea;
                        int end = t.length();
                        while (end > 0 && (t.charAt(end - 1) == ' ' || t.charAt(end - 1) == '\t' || t.charAt(end - 1) == '\r')) {
                            end--;
                        }
                        t = t.substring(0, end);
                        if (t.length() == 0) {
                            continue;//empty line
                        }
                        int[] vals = parseIndexLine(t);
                        if (vals == null) {
                            idxOk = false;//not numbers (for instance "Connection information after...")
                            break;
                        }
                        for (int v : vals) {
                            if (nIdx < idx.length) {
                                idx[nIdx++] = v;
                            }
                        }
                    }
                    if (idxOk && nIdx == idx.length) {
                        for (int k = 0; k < n_con && idxOk; k++) {
                            if (idx[2 * k] < 1 || idx[2 * k] > nxyz_temp || idx[2 * k + 1] < 1 || idx[2 * k + 1] > nxyz_temp) {
                                idxOk = false;
                            }
                        }
                    } else {
                        idxOk = false;
                    }
                    if (idxOk) {
                        for (int k = 0; k < n_con; k++) {
                            ConnectionTable[k][0] = idx[2 * k] - 1;
                            ConnectionTable[k][1] = idx[2 * k + 1] - 1;
                            Block_n_conne[idx[2 * k] - 1]++;
                            Block_n_conne[idx[2 * k + 1] - 1]++;
                        }
                        i1 = n_con;
                    } else {
                        read_index = false;
                        Tough2Viewer.toLogFile("MESH: the connection indices after +++ cannot be used (" + nIdx + " of " + idx.length
                                + " integers read): the connections are found by the names of the blocks.");
                    }
                }
                if (read_index == false) {
                    //here I have to find all the block indices
                    //for the connections. I will do it either with brute force
                    //or with binary search
                    for (int i = 0; i < n_con; i++) {
                        int[] n = new int[2];
                        String temp = (String) conneArrayList.get(i);
                        String block1 = temp.substring(0, eleme_lenght);
                        String block2 = temp.substring(eleme_lenght, 2 * eleme_lenght);
                        if (TwoBlockSearch(block1, block2, n) == false) {

                        } else {
                            ConnectionTable[i][0] = n[0];
                            ConnectionTable[i][1] = n[1];
                            Block_n_conne[n[0]]++;
                            Block_n_conne[n[1]]++;
                        }
                    }
                }
                //gridtype==0   >>> griglia strutturata
                if (gridtype == 0) {

                    //from here I now have to loop to find the distances (dimensions)
                    //we also need to see how many times a block is considered
                    //to double the dimension only for those with a single dim
                    //
                    int[][] dimxyz = new int[nxyz_temp][3];
                    MINC=new int[nxyz_temp][2];
                    //first index: block index of the parent;
                    //second index: MINC level
                    int[][] conne_field = new int[2][15];
                    conne_field[0][0] = 30;
                    conne_field[0][1] = 40;
                    conne_field[0][2] = 50;
                    conne_field[0][3] = 60;

                    conne_field[1][0] = 30;
                    conne_field[1][1] = 50;
                    conne_field[1][2] = 70;
                    conne_field[1][3] = 90;

                    for (int i = 0; i < n_con; i++) {
                        linea = (String) conneArrayList.get(i);
                        String sottostringa = linea.substring(conne_field[selected_index][0], conne_field[selected_index][1]);
                        float d1 = Float.parseFloat(sottostringa);
                        sottostringa = linea.substring(conne_field[selected_index][1], conne_field[selected_index][2]);
                        float d2 = Float.parseFloat(sottostringa);
                        sottostringa = linea.substring(conne_field[selected_index][2], conne_field[selected_index][3]);
                        InterfaceArea[i] = Float.parseFloat(sottostringa);
                        //find out which is the direction!!!!!
                        int index_block1 = ConnectionTable[i][0];
                        int index_block2 = ConnectionTable[i][1];
                        int griglia_cartesiana = 0;
                        // CHANGE DimBlockX_Left to DimBlockX_Right and DimBlockX_Left
                        // CHANGE DimBlockY_Front to DimBlockY_Right and DimBlockY_Front
                        // CHANGE DimBlockZ_Bottom to DimBlockZ_Top and DimBlockZ_Bottom
                        //if (get_Xo(index_block1) != get_Xo(index_block2) //old version
                        if (get_Xo(index_block1) < get_Xo(index_block2)) {
                            DimBlockX_Right[index_block1] = d1;
                            DimBlockX_Left[index_block2] = d2;
                            dimxyz[index_block1][0]++;
                            dimxyz[index_block2][0]++;
                            griglia_cartesiana++;
                        } else if (get_Xo(index_block1) > get_Xo(index_block2)) {
                            DimBlockX_Left[index_block1] = d1;
                            DimBlockX_Right[index_block2] = d2;
                            dimxyz[index_block1][0]++;
                            dimxyz[index_block2][0]++;
                            griglia_cartesiana++;
                        }
                        if (get_Yo(index_block1) < get_Yo(index_block2)) {
                            DimBlockY_Back[index_block1] = d1;
                            DimBlockY_Front[index_block2] = d2;
                            dimxyz[index_block1][1]++;
                            dimxyz[index_block2][1]++;
                            griglia_cartesiana++;
                        } else if (get_Yo(index_block1) > get_Yo(index_block2)) {
                            DimBlockY_Front[index_block1] = d1;
                            DimBlockY_Back[index_block2] = d2;
                            dimxyz[index_block1][1]++;
                            dimxyz[index_block2][1]++;
                            griglia_cartesiana++;
                        }
                        if (get_Zo(index_block1) > get_Zo(index_block2)) {
                            DimBlockZ_Bottom[index_block1] = d1;
                            DimBlockZ_Top[index_block2] = d2;
                            dimxyz[index_block1][2]++;
                            dimxyz[index_block2][2]++;
                            griglia_cartesiana++;
                        } else if (get_Zo(index_block1) < get_Zo(index_block2)) {
                            DimBlockZ_Top[index_block1] = d1;
                            DimBlockZ_Bottom[index_block2] = d2;
                            dimxyz[index_block1][2]++;
                            dimxyz[index_block2][2]++;
                            griglia_cartesiana++;
                        }

                        //MINC GRID????
                        if(get_Xo(index_block1) == get_Xo(index_block2)&&get_Yo(index_block1) == get_Yo(index_block2)&&get_Zo(index_block1) == get_Zo(index_block2))
                        {
                            //ok, the two blocks have the same center. Here we don't know how is the level of MINC...
                            //we can just suppose that the lower ID is the parent and the higher is the child?
                            int id_parent;
                            if(index_block1<index_block2)
                            {
                                id_parent=index_block1;
                                MINC[index_block2][0]=index_block1;
                                MINC[index_block2][1]=MINC[index_block1][1]+1;
                                griglia_cartesiana++;
                            }
                            else
                            {
                                id_parent=index_block2;
                                MINC[index_block1][0]=index_block2;
                                MINC[index_block1][1]=MINC[index_block2][1]+1;
                                griglia_cartesiana++;
                            }
                        }
                        if (griglia_cartesiana > 1) {
                            String error = "Check MESH file. Not cartesian grid?";
                            JOptionPane.showMessageDialog(null, error);
                            String Block1 = get_BlockName(index_block1);
                            String Block2 = get_BlockName(index_block2);
                            String xyz1 = "[" + Double.toString(get_Xo(index_block1)) + "," + Double.toString(get_Yo(index_block1)) + "," + Double.toString(get_Zo(index_block1)) + "]";
                            String xyz2 = "[" + Double.toString(get_Xo(index_block2)) + "," + Double.toString(get_Yo(index_block2)) + "," + Double.toString(get_Zo(index_block2)) + "]";
                            error = "The 2 blocks are:" + Block1 + xyz1 + Block2 + xyz2;
                            JOptionPane.showMessageDialog(null, error);
                            return false;
                        }
                        if (griglia_cartesiana == 0) {
                            String error = "BlockName not found in CONNE table";
                            JOptionPane.showMessageDialog(null, error);
                            error = linea;
                            JOptionPane.showMessageDialog(null, error);
                            return false;
                        }
                    }
                    //This loop now checks whether a block was considered 2 times.
                    // if a block was taken only once (boundary blocks) then 
                    //the zero dimension is assumed to be the one of the other connection
                    //. Debatable but nothing better for now
                    for (int i = 0; i < nxyz_temp; i++)
                    {
                        if (dimxyz[i][0] == 1) {
                            if(DimBlockX_Left[i]==0)DimBlockX_Left[i] = DimBlockX_Right[i];
                            if(DimBlockX_Right[i]==0)DimBlockX_Right[i] = DimBlockX_Left[i];
                        }
                        if (dimxyz[i][1] == 1) {
                            if(DimBlockY_Front[i]==0)DimBlockY_Front[i] = DimBlockY_Back[i];
                            if(DimBlockY_Back[i]==0) DimBlockY_Back[i] = DimBlockY_Front[i];
                            //DimBlockY_Front[i] = DimBlockY_Front[i] * 2;
                        }
                        if (dimxyz[i][2] == 1) {
                            if(DimBlockZ_Bottom[i]==0)DimBlockZ_Bottom[i] = DimBlockZ_Top[i];
                            if(DimBlockZ_Top[i]==0)DimBlockZ_Top[i] = DimBlockZ_Bottom[i];
                            //DimBlockZ_Bottom[i] = DimBlockZ_Bottom[i] * 2;
                        }
                    }
                    //now we search for zero dimension blocks...
                    for (int i = 0; i < nxyz_temp; i++) {
                        //BLOCKS with NO dimx
                        if (dimxyz[i][0] == 0) {
                            for (int j = 0; j < nxyz_temp; j++) {
                                if (j == i || dimxyz[j][0] < 1) {
                                    continue;
                                }
                                if (Xo[i] == Xo[j]) {
                                    DimBlockX_Left[i] = DimBlockX_Left[j];
                                    DimBlockX_Right[i] = DimBlockX_Right[j];
                                }
                            }
                        }
                        if (dimxyz[i][1] == 0) {
                            for (int j = 0; j < nxyz_temp; j++) {
                                if (j == i || dimxyz[j][1] < 1) {
                                    continue;
                                }
                                if (Yo[i] == Yo[j]) {
                                    DimBlockY_Front[i] = DimBlockY_Front[j];
                                    DimBlockY_Back[i] = DimBlockY_Back[j];
                                }
                            }
                        }
                        if (dimxyz[i][2] == 0) {
                            for (int j = 0; j < nxyz_temp; j++) {
                                if (j == i || dimxyz[j][2] < 1) {
                                    continue;
                                }
                                if (Zo[i] == Zo[j]) {
                                    DimBlockZ_Bottom[i] = DimBlockZ_Bottom[j];
                                    DimBlockZ_Top[i] = DimBlockZ_Top[j];
                                }
                            }
                        }
                    }
                    //MINC RESIZE OF BLOCKS....
                    for (int i = 0; i < nxyz_temp; i++) 
                    {
                        if (MINC[i][1] > 0)
                        {
                            int parent=MINC[i][0];
                            DimBlockZ_Bottom[i] = DimBlockZ_Bottom[parent]/(MINC[i][1]+1);
                            DimBlockZ_Top[i] = DimBlockZ_Top[parent]/(MINC[i][1]+1);
                            DimBlockX_Left[i] = DimBlockX_Left[parent]/(MINC[i][1]+1);
                            DimBlockX_Right[i] = DimBlockX_Right[parent]/(MINC[i][1]+1);
                            DimBlockY_Front[i] = DimBlockY_Front[parent]/(MINC[i][1]+1);
                            DimBlockY_Back[i] = DimBlockY_Back[parent]/(MINC[i][1]+1);
                        }
                    }
                } else if (gridtype == 1) {
                    //unstructured grid
                    int[][] dimxyz = new int[nxyz_temp][3];
                    for (int i = 0; i < n_con; i++) {
                        linea = (String) conneArrayList.get(i);
                        String sottostringa = linea.substring(30, 40);
                        float dimBlock1 = Float.parseFloat(sottostringa);
                        sottostringa = linea.substring(40, 50);
                        float dimBlock2 = Float.parseFloat(sottostringa);
                        //find out which is the direction!!!!!
                        int index_block1 = ConnectionTable[i][0];
                        int index_block2 = ConnectionTable[i][1];
                        int griglia_cartesiana = 0;
                        if (get_Zo(index_block1) != get_Zo(index_block2)) {
                            DimBlockZ_Bottom[index_block1] = DimBlockZ_Bottom[index_block1] + dimBlock1;
                            DimBlockZ_Bottom[index_block2] = DimBlockZ_Bottom[index_block2] + dimBlock2;
                            dimxyz[index_block1][2]++;
                            dimxyz[index_block2][2]++;
                            griglia_cartesiana++;
                        }
                    }
                    //This loop now checks whether a block was considered 2 times.
                    // if a block was taken only once (boundary blocks) then 
                    //the dimension is doubled. Debatable but nothing better for now
                    for (int i = 0; i < nxyz_temp; i++) {
                        if (dimxyz[i][2] == 1) {
                            DimBlockZ_Bottom[i] = DimBlockZ_Bottom[i] * 2;
                        }
                    }
                }
                set_n_connections(n_con);
                break;
            }
            if (gridtype != 2) {
                set_xmin(xmin_l);
                set_xmax(xmax_l);
                set_ymin(ymin_l);
                set_ymax(ymax_l);
                set_zmin(zmin_l);
                set_zmax(zmax_l);
                Tough2Viewer.dataobj.xmin_node = xmin;
                Tough2Viewer.dataobj.ymin_node = ymin;
                Tough2Viewer.dataobj.zmin_node = zmin;
                Tough2Viewer.dataobj.xmax_node = xmax;
                Tough2Viewer.dataobj.ymax_node = ymax;
                Tough2Viewer.dataobj.zmax_node = zmax;
            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        } catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }
        initializeRockType();
        mesh_file_is_loaded = true;
        return true;
    }
    /** TOUGH4 input file (INFILE) that has been read to get the grid; null if none. It is edited by the EditT4 menu. */
    /** Lines of the ELEME and CONNE blocks of the mesh read from the TOUGH4 input (null if none), and the file they come from. */
    ArrayList t4MeshLines = null;
    String t4MeshSource = "";
    File t4InputFile = null;

    void setT4InputFile(File f) {
        t4InputFile = f;
        if (Tough2Viewer.tough2viewerGUI != null) {
            Tough2Viewer.tough2viewerGUI.updateEditT4Menu();
        }
    }

    public boolean read_MESH_file_T4(ArrayList MESH_Array, int gridtype, int formatype)//structured:gridtype=0;unstructured:gridtype=1;voro++=2
    {
        boolean read_index = false;
        double xmin_l = 1.0e20f;
        double xmax_l = -1.0e20f;
        double ymin_l = 1.0e20f;
        double ymax_l = -1.0e20f;
        double zmin_l = 1.0e20f;
        double zmax_l = -1.0e20f;
        String linea;
        //scanning the file to see how many blocks it consists of....
        int mesh_size=MESH_Array.size();
        int i_line=1;//current line of the mesh section (used also in the error messages)
        String section="ELEME";//section that is being read (used in the error messages)
        if (mesh_size < 3) {
            JOptionPane.showMessageDialog(null, "The ELEME/CONNE section is empty or too short (" + mesh_size + " lines).\nThe grid cannot be read.", "Mesh reading error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        ArrayList ElementsParsedArray = new ArrayList();
        try {
            //Skipping first line
            boolean end_elem = true;
            int nxyz_temp = 0;
            boolean end_conne = true;
            int[][] eleme_field = new int[2][17];
            eleme_field[0][0] = 15;
            eleme_field[0][1] = 20;
            eleme_field[0][2] = 60;
            eleme_field[0][3] = 50;
            eleme_field[0][4] = 60;
            eleme_field[0][5] = 70;
            eleme_field[0][6] = 60;
            eleme_field[0][7] = 70;
            eleme_field[0][8] = 80;
            eleme_field[0][9] = 70;
            eleme_field[0][10] = 80;
            eleme_field[0][11] = 20;
            eleme_field[0][12] = 30;
            eleme_field[0][13] = 30;
            eleme_field[0][14] = 40;
            eleme_field[0][15] = 40;
            eleme_field[0][16] = 50;
            
            eleme_field[1][0] = 15;
            eleme_field[1][1] = 20;
            eleme_field[1][2] = 100;
            eleme_field[1][3] = 80;
            eleme_field[1][4] = 100;
            eleme_field[1][5] = 120;
            eleme_field[1][6] = 100;
            eleme_field[1][7] = 120;
            eleme_field[1][8] = 140;
            eleme_field[1][9] = 120;
            eleme_field[1][10] = 140;
            eleme_field[1][11] = 20;
            eleme_field[1][12] = 40;
            eleme_field[1][13] = 40;
            eleme_field[1][14] = 60;
            eleme_field[1][15] = 40;
            eleme_field[1][16] = 50;
            
            int selected_index = formatype;//get the option selected in the GUI
            while (i_line<mesh_size|| end_conne) {
                while (end_elem) {
                    String sottostringa;
                    ArrayList OneElementParsed = new ArrayList();
                    if (i_line >= mesh_size) {
                        JOptionPane.showMessageDialog(null, "The CONNE keyword was not found after the ELEME block.\nThe grid cannot be read.", "Mesh reading error", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                    linea =(String) MESH_Array.get(i_line);
                    i_line++;
                    if (linea.length() < 10) {
                        break;
                    }
                    if(linea.contains(","))
                    {
                        //TOUGH4 comma separated (free) format: not supported yet
                        JOptionPane.showMessageDialog(null, "The ELEME block (line " + i_line + " of the mesh section) uses the comma-separated format,\nwhich is not supported yet. Use the fixed-format ELEME/CONNE.\n\n" + linea, "Mesh reading error", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                    else
                    {
                        //Using the TOUGH2 FIXED LENGHT FIELDS
                        sottostringa = linea.substring(0, eleme_lenght);
                        OneElementParsed.add(sottostringa);
                        sottostringa = linea.substring(eleme_field[selected_index][0], eleme_field[selected_index][1]);//rocktype
                        OneElementParsed.add(sottostringa);
                        if (linea.length() < eleme_field[selected_index][3])
                        {//X
                            String error = "Check MESH file. Line length<50 (" + Integer.toString(linea.length()) + ")";
                            JOptionPane.showMessageDialog(null, error);
                            return false;
                        } else {
                            sottostringa = linea.substring(eleme_field[selected_index][3], min(eleme_field[selected_index][4], linea.length()));
                            OneElementParsed.add(sottostringa);
                        }
                        if (linea.length() < eleme_field[selected_index][6]) {//Y
                            sottostringa = "0.0";
                            OneElementParsed.add(sottostringa);
                        } else {
                            sottostringa = linea.substring(eleme_field[selected_index][6], min(eleme_field[selected_index][7], linea.length()));
                            OneElementParsed.add(sottostringa);
                        }
                        if (linea.length() < eleme_field[selected_index][9]) {//Z
                            sottostringa = "0.0";
                            OneElementParsed.add(sottostringa);
                        } else {
                            sottostringa = linea.substring(eleme_field[selected_index][9], min(eleme_field[selected_index][10], linea.length()));
                            OneElementParsed.add(sottostringa);
                        }
                        //Volume
                        sottostringa = linea.substring(eleme_field[selected_index][11], eleme_field[selected_index][12]);
                        OneElementParsed.add(sottostringa);
                        //AREA (TOP or BOTTOM)
                        sottostringa = linea.substring(eleme_field[selected_index][13], eleme_field[selected_index][14]);
                        OneElementParsed.add(sottostringa);
                        //PermModifiers
                        sottostringa = linea.substring(eleme_field[selected_index][15], eleme_field[selected_index][16]);
                        OneElementParsed.add(sottostringa);

                        ElementsParsedArray.add(OneElementParsed);
                    }
                    

                }//end while on ELEME elements
                //ELEME block data elaboration
                nxyz_temp = ElementsParsedArray.size();
                if (nxyz_temp == 0) {
                    JOptionPane.showMessageDialog(null, "No block was found in the ELEME block.\nThe grid cannot be read.", "Mesh reading error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                section = "CONNE";
                set_nxyz(nxyz_temp);
                XoYoZoArrayCreate(nxyz_temp);
                dimXArrayCreate(nxyz_temp);
                dimYArrayCreate(nxyz_temp);
                dimZArrayCreate(nxyz_temp);
                BlockNamesArrayCreate(nxyz_temp);
                RockTypeArrayCreate(nxyz_temp);
                BlockVolume = new double[nxyz_temp];
                Block_n_conne = new float[nxyz_temp];
                AHTX = new double[nxyz_temp];
                PermModifiers=new double[nxyz_temp];
                if (gridtype == 1) {
                    //initializations as in read_IN_file
                    XoYoZoArrayCreate(nxyz);
                    dimZArrayCreate(nxyz);
                    BlockNamesArrayCreate(nxyz);
                    RockTypeArrayCreate(nxyz);
                    voronoiGeometryBox = new ArrayList[nxyz];
                }
                for (int i = 0; i < nxyz_temp; i++) {
                    ArrayList subline = (ArrayList) ElementsParsedArray.get(i);
                    String blockName = (String) subline.get(0);
                    String blockMaterialType = (String) subline.get(1);
                    String xos = (String) subline.get(2);
                    String yos = (String) subline.get(3);
                    String zos = (String) subline.get(4);
                    String volume_s = (String) subline.get(5);
                    String area_s = (String) subline.get(6);
                    String PMX_s = (String) subline.get(7);
                    if (xos.contains("          ")) {
                        xos = "0.0";
                    }
                    if (yos.contains("          ")) {
                        yos = "0.0";
                    }
                    if (zos.contains("          ")) {
                        zos = "0.0";
                    }
                    if (area_s.contains("          ")) {
                        area_s = "0.0";
                    }
                    if (PMX_s.contains("          ")) {
                        PMX_s = "1.0";
                    }
                    double xo;
                    double yo;
                    double zo;
                    double volume_f;
                    double area_f;
                    double PMX_f;
                    try {
                        xo = Double.parseDouble(xos);
                        yo = Double.parseDouble(yos);
                        zo = Double.parseDouble(zos);
                        volume_f = Double.parseDouble(volume_s);
                        area_f = Double.parseDouble(area_s);
                        PMX_f = Double.parseDouble(PMX_s);
                    } catch (Exception es) {
                        String a = es.toString();
                        String error = "String Conversion error of" + xos + ", " + yos + ", " + zos + ", " + volume_s;
                        JOptionPane.showMessageDialog(null, error);
                        JOptionPane.showMessageDialog(null, a);
                        return false;
                    }
                    xmin_l = min(xo, xmin_l);
                    xmax_l = max(xo, xmax_l);
                    ymin_l = min(yo, ymin_l);
                    ymax_l = max(yo, ymax_l);
                    zmin_l = min(zo, zmin_l);
                    zmax_l = max(zo, zmax_l);

                    set_BlockName(blockName, i);
                    set_rock_type(blockMaterialType, i);
                    BlockVolume[i] = volume_f;
                    AHTX[i] = area_f;
                    PermModifiers[i]=PMX_f;

                    if (gridtype != 2) {
                        set_Xo(xo, i);
                        set_Yo(yo, i);
                        set_Zo(zo, i);
                    } else {
                        ArrayList singleBox = (ArrayList) Tough2Viewer.dataobj.VoroPPData.get(i);
                        double[] centerD = (double[]) singleBox.get(1);
                        set_Xo((float) centerD[0], i);
                        set_Yo((float) centerD[1], i);
                        set_Zo((float) centerD[2], i);
                    }
                    if (gridtype == 1) {
                        voronoiGeometryBox[i] = new ArrayList();
                        Point2d punto = new Point2d(xo, yo);
                        voronoiGeometryBox[i].add(punto);
                    }
                }

                // FROM here I read CONNE:
                ////reading CONNE....
                //conneArrayList.clear();
                conneArrayList = new ArrayList();
                if (i_line >= mesh_size) {
                    JOptionPane.showMessageDialog(null, "The CONNE keyword was not found after the ELEME block.\nThe grid cannot be read.", "Mesh reading error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                linea = (String)MESH_Array.get(i_line);
                i_line++;
                if (!(linea.contains("CONNE") || linea.contains("conne"))) {
                    JOptionPane.showMessageDialog(null, "CONNE keyword not found (line " + i_line + " of the mesh section).\nThe grid cannot be read.\n\n" + linea, "Mesh reading error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                //

                while (i_line<mesh_size||end_conne)
                {
                    if (i_line >= mesh_size) break;
                    linea = (String)MESH_Array.get(i_line);
                    
                    //System.out.print(linea);
                    if (linea == null) {
                        end_conne = false;
                    } else if (linea.contains("+++")) {
                        end_conne = false;
                        read_index = true;
                        ///if this is present there also seem to be the connection indices
                    } else if (linea.contains("Connection information after")) {
                        end_conne = false;
                        read_index = false;
                        ///if this is present there also seem to be the connection indices
                    } else if (linea.length() < 10) {
                        end_conne = false;
                    } else {
                        //here the code that reads the rows should be added
                        //then the check on who they are is done....
                        conneArrayList.add(linea);
                    }
                    i_line++;
                    if(i_line==mesh_size)break;
                }
                //here I have finished reading the conne!!!
                //from here on I have to read many integers (n connections times two) to know the indices
                int n_con = conneArrayList.size();
                if (n_con == 0) {
                    JOptionPane.showMessageDialog(null, "No connection was found in the CONNE block.\nThe grid cannot be read.", "Mesh reading error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                ConnectionTable = new int[n_con][2];
                ConnectionTableToBeCreate = false;
                InterfaceArea = new float[n_con];
                int i1 = 0;
                if (read_index)//I found +++. Reading the indices
                {
                    boolean read_test = true;
                    int number_of_ints = 0;
                    int len_int = 0;
                    while (i_line<mesh_size) {
                        linea = (String)MESH_Array.get(i_line);
                        i_line++;
                        if (linea.contains("Connection information after")) {
                            read_test = false;
                            read_index = false;
                            ///if this is present there also seem to be the connection indices
                        }
                        if (read_test) {
                            String[] test = JoeStringUtils1.parseSpace(linea);
                            number_of_ints = test.length;
                            read_test = false;
                            if (number_of_ints == 0) {
                                read_index = false;
                                break;
                            }
                            len_int = (int) linea.length() / number_of_ints;
                        }
                        for (int i = 0; i < linea.length(); i = i + len_int * 2) {
                            int i_first;
                            int i_second;
                            try {
                                i_first = (int) Float.parseFloat(linea.substring(i, i + len_int));
                                i_second = (int) Float.parseFloat(linea.substring(i + len_int, i + len_int * 2));
                            } catch (Exception e) {
                                read_index = false;
                                break;
                            }
                            if (i1 >= n_con) {
                                read_index = false;
                                break;
                            }
                            ConnectionTable[i1][0] = i_first - 1;
                            ConnectionTable[i1][1] = i_second - 1;
                            Block_n_conne[i_first - 1]++;
                            Block_n_conne[i_second - 1]++;
                            i1++;
                        }
                        if (linea.length() < 80) {
                            end_conne = false;
                        }
                    }
                    if (i1 == n_con) {
                        //ok, we have read all the n_con indices 
                    } else {
                        //damn, some n_con indices are missing
                        read_index = false;
                    }
                }
                if (read_index == false) {
                    //here I have to find all the block indices
                    //for the connections. I will do it either with brute force
                    //or with binary search
                    for (int i = 0; i < n_con; i++) {
                        int[] n = new int[2];
                        String temp = (String) conneArrayList.get(i);
                        String block1 = temp.substring(0, eleme_lenght);
                        String block2 = temp.substring(eleme_lenght, 2 * eleme_lenght);
                        if (TwoBlockSearch(block1, block2, n) == false) {
                            JOptionPane.showMessageDialog(null, "CONNE: connection " + (i + 1) + " refers to a block that is not in the ELEME block\n(\"" + block1 + "\" - \"" + block2 + "\").\nThe grid cannot be read.", "Mesh reading error", JOptionPane.ERROR_MESSAGE);
                            return false;
                        } else {
                            ConnectionTable[i][0] = n[0];
                            ConnectionTable[i][1] = n[1];
                            Block_n_conne[n[0]]++;
                            Block_n_conne[n[1]]++;
                        }
                    }
                }
                //gridtype==0   >>> griglia strutturata
                if (gridtype == 0) {

                    //from here I now have to loop to find the distances (dimensions)
                    //we also need to see how many times a block is considered
                    //to double the dimension only for those with a single dim
                    //
                    int[][] dimxyz = new int[nxyz_temp][3];
                    MINC=new int[nxyz_temp][2];
                    //first index: block index of the parent;
                    //second index: MINC level
                    int[][] conne_field = new int[2][15];
                    conne_field[0][0] = 30;
                    conne_field[0][1] = 40;
                    conne_field[0][2] = 50;
                    conne_field[0][3] = 60;

                    conne_field[1][0] = 30;
                    conne_field[1][1] = 50;
                    conne_field[1][2] = 70;
                    conne_field[1][3] = 90;

                    for (int i = 0; i < n_con; i++) {
                        linea = (String) conneArrayList.get(i);
                        String sottostringa = linea.substring(conne_field[selected_index][0], conne_field[selected_index][1]);
                        float d1 = Float.parseFloat(sottostringa);
                        sottostringa = linea.substring(conne_field[selected_index][1], conne_field[selected_index][2]);
                        float d2 = Float.parseFloat(sottostringa);
                        sottostringa = linea.substring(conne_field[selected_index][2], conne_field[selected_index][3]);
                        InterfaceArea[i] = Float.parseFloat(sottostringa);
                        //find out which is the direction!!!!!
                        int index_block1 = ConnectionTable[i][0];
                        int index_block2 = ConnectionTable[i][1];
                        int griglia_cartesiana = 0;
                        // CHANGE DimBlockX_Left to DimBlockX_Right and DimBlockX_Left
                        // CHANGE DimBlockY_Front to DimBlockY_Right and DimBlockY_Front
                        // CHANGE DimBlockZ_Bottom to DimBlockZ_Top and DimBlockZ_Bottom
                        //if (get_Xo(index_block1) != get_Xo(index_block2) //old version
                        if (get_Xo(index_block1) < get_Xo(index_block2)) {
                            DimBlockX_Right[index_block1] = d1;
                            DimBlockX_Left[index_block2] = d2;
                            dimxyz[index_block1][0]++;
                            dimxyz[index_block2][0]++;
                            griglia_cartesiana++;
                        } else if (get_Xo(index_block1) > get_Xo(index_block2)) {
                            DimBlockX_Left[index_block1] = d1;
                            DimBlockX_Right[index_block2] = d2;
                            dimxyz[index_block1][0]++;
                            dimxyz[index_block2][0]++;
                            griglia_cartesiana++;
                        }
                        if (get_Yo(index_block1) < get_Yo(index_block2)) {
                            DimBlockY_Back[index_block1] = d1;
                            DimBlockY_Front[index_block2] = d2;
                            dimxyz[index_block1][1]++;
                            dimxyz[index_block2][1]++;
                            griglia_cartesiana++;
                        } else if (get_Yo(index_block1) > get_Yo(index_block2)) {
                            DimBlockY_Front[index_block1] = d1;
                            DimBlockY_Back[index_block2] = d2;
                            dimxyz[index_block1][1]++;
                            dimxyz[index_block2][1]++;
                            griglia_cartesiana++;
                        }
                        if (get_Zo(index_block1) > get_Zo(index_block2)) {
                            DimBlockZ_Bottom[index_block1] = d1;
                            DimBlockZ_Top[index_block2] = d2;
                            dimxyz[index_block1][2]++;
                            dimxyz[index_block2][2]++;
                            griglia_cartesiana++;
                        } else if (get_Zo(index_block1) < get_Zo(index_block2)) {
                            DimBlockZ_Top[index_block1] = d1;
                            DimBlockZ_Bottom[index_block2] = d2;
                            dimxyz[index_block1][2]++;
                            dimxyz[index_block2][2]++;
                            griglia_cartesiana++;
                        }

                        //MINC GRID????
                        if(get_Xo(index_block1) == get_Xo(index_block2)&&get_Yo(index_block1) == get_Yo(index_block2)&&get_Zo(index_block1) == get_Zo(index_block2))
                        {
                            //ok, the two blocks have the same center. Here we don't know how is the level of MINC...
                            //we can just suppose that the lower ID is the parent and the higher is the child?
                            int id_parent;
                            if(index_block1<index_block2)
                            {
                                id_parent=index_block1;
                                MINC[index_block2][0]=index_block1;
                                MINC[index_block2][1]=MINC[index_block1][1]+1;
                                griglia_cartesiana++;
                            }
                            else
                            {
                                id_parent=index_block2;
                                MINC[index_block1][0]=index_block2;
                                MINC[index_block1][1]=MINC[index_block2][1]+1;
                                griglia_cartesiana++;
                            }
                        }
                        if (griglia_cartesiana > 1) {
                            String error = "Check MESH file. Not cartesian grid?";
                            JOptionPane.showMessageDialog(null, error);
                            String Block1 = get_BlockName(index_block1);
                            String Block2 = get_BlockName(index_block2);
                            String xyz1 = "[" + Double.toString(get_Xo(index_block1)) + "," + Double.toString(get_Yo(index_block1)) + "," + Double.toString(get_Zo(index_block1)) + "]";
                            String xyz2 = "[" + Double.toString(get_Xo(index_block2)) + "," + Double.toString(get_Yo(index_block2)) + "," + Double.toString(get_Zo(index_block2)) + "]";
                            error = "The 2 blocks are:" + Block1 + xyz1 + Block2 + xyz2;
                            JOptionPane.showMessageDialog(null, error);
                            return false;
                        }
                        if (griglia_cartesiana == 0) {
                            String error = "BlockName not found in CONNE table";
                            JOptionPane.showMessageDialog(null, error);
                            error = linea;
                            JOptionPane.showMessageDialog(null, error);
                            return false;
                        }
                    }
                    //This loop now checks whether a block was considered 2 times.
                    // if a block was taken only once (boundary blocks) then 
                    //the zero dimension is assumed to be the one of the other connection
                    //. Debatable but nothing better for now
                    for (int i = 0; i < nxyz_temp; i++)
                    {
                        if (dimxyz[i][0] == 1) {
                            if(DimBlockX_Left[i]==0)DimBlockX_Left[i] = DimBlockX_Right[i];
                            if(DimBlockX_Right[i]==0)DimBlockX_Right[i] = DimBlockX_Left[i];
                        }
                        if (dimxyz[i][1] == 1) {
                            if(DimBlockY_Front[i]==0)DimBlockY_Front[i] = DimBlockY_Back[i];
                            if(DimBlockY_Back[i]==0) DimBlockY_Back[i] = DimBlockY_Front[i];
                            //DimBlockY_Front[i] = DimBlockY_Front[i] * 2;
                        }
                        if (dimxyz[i][2] == 1) {
                            if(DimBlockZ_Bottom[i]==0)DimBlockZ_Bottom[i] = DimBlockZ_Top[i];
                            if(DimBlockZ_Top[i]==0)DimBlockZ_Top[i] = DimBlockZ_Bottom[i];
                            //DimBlockZ_Bottom[i] = DimBlockZ_Bottom[i] * 2;
                        }
                    }
                    //now we search for zero dimension blocks...
                    for (int i = 0; i < nxyz_temp; i++) {
                        //BLOCKS with NO dimx
                        if (dimxyz[i][0] == 0) {
                            for (int j = 0; j < nxyz_temp; j++) {
                                if (j == i || dimxyz[j][0] < 1) {
                                    continue;
                                }
                                if (Xo[i] == Xo[j]) {
                                    DimBlockX_Left[i] = DimBlockX_Left[j];
                                    DimBlockX_Right[i] = DimBlockX_Right[j];
                                }
                            }
                        }
                        if (dimxyz[i][1] == 0) {
                            for (int j = 0; j < nxyz_temp; j++) {
                                if (j == i || dimxyz[j][1] < 1) {
                                    continue;
                                }
                                if (Yo[i] == Yo[j]) {
                                    DimBlockY_Front[i] = DimBlockY_Front[j];
                                    DimBlockY_Back[i] = DimBlockY_Back[j];
                                }
                            }
                        }
                        if (dimxyz[i][2] == 0) {
                            for (int j = 0; j < nxyz_temp; j++) {
                                if (j == i || dimxyz[j][2] < 1) {
                                    continue;
                                }
                                if (Zo[i] == Zo[j]) {
                                    DimBlockZ_Bottom[i] = DimBlockZ_Bottom[j];
                                    DimBlockZ_Top[i] = DimBlockZ_Top[j];
                                }
                            }
                        }
                    }
                    //MINC RESIZE OF BLOCKS....
                    for (int i = 0; i < nxyz_temp; i++) 
                    {
                        if (MINC[i][1] > 0)
                        {
                            int parent=MINC[i][0];
                            DimBlockZ_Bottom[i] = DimBlockZ_Bottom[parent]/(MINC[i][1]+1);
                            DimBlockZ_Top[i] = DimBlockZ_Top[parent]/(MINC[i][1]+1);
                            DimBlockX_Left[i] = DimBlockX_Left[parent]/(MINC[i][1]+1);
                            DimBlockX_Right[i] = DimBlockX_Right[parent]/(MINC[i][1]+1);
                            DimBlockY_Front[i] = DimBlockY_Front[parent]/(MINC[i][1]+1);
                            DimBlockY_Back[i] = DimBlockY_Back[parent]/(MINC[i][1]+1);
                        }
                    }
                } else if (gridtype == 1) {
                    //unstructured grid
                    int[][] dimxyz = new int[nxyz_temp][3];
                    for (int i = 0; i < n_con; i++) {
                        linea = (String) conneArrayList.get(i);
                        String sottostringa = linea.substring(30, 40);
                        float dimBlock1 = Float.parseFloat(sottostringa);
                        sottostringa = linea.substring(40, 50);
                        float dimBlock2 = Float.parseFloat(sottostringa);
                        //find out which is the direction!!!!!
                        int index_block1 = ConnectionTable[i][0];
                        int index_block2 = ConnectionTable[i][1];
                        int griglia_cartesiana = 0;
                        if (get_Zo(index_block1) != get_Zo(index_block2)) {
                            DimBlockZ_Bottom[index_block1] = DimBlockZ_Bottom[index_block1] + dimBlock1;
                            DimBlockZ_Bottom[index_block2] = DimBlockZ_Bottom[index_block2] + dimBlock2;
                            dimxyz[index_block1][2]++;
                            dimxyz[index_block2][2]++;
                            griglia_cartesiana++;
                        }
                    }
                    //This loop now checks whether a block was considered 2 times.
                    // if a block was taken only once (boundary blocks) then 
                    //the dimension is doubled. Debatable but nothing better for now
                    for (int i = 0; i < nxyz_temp; i++) {
                        if (dimxyz[i][2] == 1) {
                            DimBlockZ_Bottom[i] = DimBlockZ_Bottom[i] * 2;
                        }
                    }
                }
                set_n_connections(n_con);
                break;
            }
            if (gridtype != 2) {
                set_xmin(xmin_l);
                set_xmax(xmax_l);
                set_ymin(ymin_l);
                set_ymax(ymax_l);
                set_zmin(zmin_l);
                set_zmax(zmax_l);
                Tough2Viewer.dataobj.xmin_node = xmin;
                Tough2Viewer.dataobj.ymin_node = ymin;
                Tough2Viewer.dataobj.zmin_node = zmin;
                Tough2Viewer.dataobj.xmax_node = xmax;
                Tough2Viewer.dataobj.ymax_node = ymax;
                Tough2Viewer.dataobj.zmax_node = zmax;
            }
            
        } 
        catch (Exception e)
        {
            //Something wrong: the grid is not complete, so the loading is stopped
            Tough2ViewerPRJ.ErrorReporter.report(e);
            JOptionPane.showMessageDialog(null, "The " + section + " block could not be read (near line " + i_line + " of the mesh section).\nReason: " + e + "\nCheck that the input file uses the fixed-format ELEME/CONNE and that the format option is correct.\nThe grid has not been loaded.", "Mesh reading error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        initializeRockType();
        mesh_file_is_loaded = true;
        return true;
    }
    public void find_MESH_intervals(ArrayList INPUT_array_file,int[] StartMesh1,int[]EndMesh1)
    {
        //Returns StartMesh=-1 if ELEME is not found, EndMesh=-1 if the CONNE block is not found
        int StartMesh=-1;
        int EndMesh=-1;
        int n=INPUT_array_file.size();
        for (int i=0;i<n;i++)
        {
            String line=(String)INPUT_array_file.get(i);
            if(line.toUpperCase().startsWith("ELEME"))
            {
                StartMesh=i;
                for(int j=i+1;j<n;j++)
                {
                    String line2=(String)INPUT_array_file.get(j);
                    if(line2.toUpperCase().startsWith("CONNE"))
                    {
                        EndMesh=n;//if there is no blank line after CONNE the block ends with the file
                        for(int k=j+1;k<n;k++)
                        {
                            String line3=(String)INPUT_array_file.get(k);
                            if(line3.startsWith("     ")||line3.length()<5)
                            {
                                EndMesh=k;
                                break;
                            }
                        }
                        break;
                    }
                }
                break;
            }
        }
        StartMesh1[0]=StartMesh;
        EndMesh1[0]=EndMesh;
    }
    public ArrayList ReadFile2ArrayList(File file) {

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
        } catch (Exception ex) {
            return null;
        }
        return file_array;
    }
    /** Static BOAST properties added to the viewer as variables (from the input file). */
    static final String[] BOAST_STATIC_NAMES = {"Porosity (input)", "Kx", "Ky", "Kz", "Rock region", "PVT region", "Depth of block center"};
    static final String[] BOAST_STATIC_UM = {"-", "md", "md", "md", "-", "-", "ft"};

    /** Input data of the BOAST model that is loaded (null if none). */
    BoastInput boastInput = null;
    /** Last BOAST output file read (null if none). */
    File boastOutputFile = null;
    /** BOAST input file (.SIM) that is loaded (null if none). */
    File boastInputFile = null;

    /** Value of the static BOAST variable "var" for the block with index i_b (i-major, k fastest). */
    float boastStaticValue(int var, int i_b) {
        BoastInput in = boastInput;
        int k = i_b % in.nz;
        int j = (i_b / in.nz) % in.ny;
        int i = i_b / (in.nz * in.ny);
        switch (var) {
            case 0:
                return in.phi[i][j][k];
            case 1:
                return in.kx[i][j][k];
            case 2:
                return in.ky[i][j][k];
            case 3:
                return in.kz[i][j][k];
            case 4:
                return in.irock[i][j][k];
            case 5:
                return in.ipvt[i][j][k];
            default:
                return in.mid[i][j][k];
        }
    }

    /**
     * Reads the BOAST input file (.SIM): grid, depths, porosity, permeability and
     * rock regions. All the input options of BOAST 3 are supported.
     */
    public boolean read_BOAST_file(File file, int gridtype, int formatype)//structured:gridtype=0;unstructured:gridtype=1;voro++=2
    {
        BoastInput in;
        try {
            in = BoastInput.read(file);
        } catch (IOException e) {
            final String msg = "The BOAST input file could not be read.\n" + e.getMessage();
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    JOptionPane.showMessageDialog(null, msg, "TOUGH2Viewer - BOAST input file", JOptionPane.ERROR_MESSAGE);
                }
            });
            Tough2ViewerPRJ.ErrorReporter.report(e);
            return false;
        }
        boastInput = in;
        boastInputFile = file;
        boastOutputFile = null;
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (Tough2Viewer.tough2viewerGUI != null) {
                    Tough2Viewer.tough2viewerGUI.updateBoastPlotsMenu();
                }
            }
        });
        String dir = file.getAbsoluteFile().getParent();
        set_WorkingPath(dir == null ? "" : dir + File.separator);

        nx = in.nx;
        ny = in.ny;
        nz = in.nz;
        int nxyz_temp = nx * ny * nz;
        set_nxyz(nxyz_temp);
        XoYoZoArrayCreate(nxyz_temp);
        dimXArrayCreate(nxyz_temp);
        dimYArrayCreate(nxyz_temp);
        dimZArrayCreate(nxyz_temp);
        BlockNamesArrayCreate(nxyz_temp);
        RockTypeArrayCreate(nxyz_temp);
        rocksnames.clear();
        BlockVolume = new double[nxyz_temp];
        Block_n_conne = new float[nxyz_temp];
        AHTX = new double[nxyz_temp];

        float xmin_l = 1.0e20f, xmax_l = -1.0e20f;
        float ymin_l = 1.0e20f, ymax_l = -1.0e20f;
        float zmin_l = 1.0e20f, zmax_l = -1.0e20f;
        // the block centers follow the sizes of the blocks of the same row (x), column (y)
        for (int j = 0; j < ny; j++) {
            for (int k = 0; k < nz; k++) {
                double acc = 0.0;
                for (int i = 0; i < nx; i++) {
                    double d = in.dx[i][j][k];
                    set_Xo((float) (acc + d / 2.0), (i * ny + j) * nz + k);
                    acc += d;
                }
            }
        }
        for (int i = 0; i < nx; i++) {
            for (int k = 0; k < nz; k++) {
                double acc = 0.0;
                for (int j = 0; j < ny; j++) {
                    double d = in.dy[i][j][k];
                    set_Yo((float) (acc + d / 2.0), (i * ny + j) * nz + k);
                    acc += d;
                }
            }
        }
        int i_b = 0;
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < ny; j++) {
                for (int k = 0; k < nz; k++) {
                    float xo = (float) get_Xo(i_b);
                    float yo = (float) get_Yo(i_b);
                    float zo = -in.mid[i][j][k];
                    set_Zo(zo, i_b);
                    xmin_l = min(xo, xmin_l);
                    xmax_l = max(xo, xmax_l);
                    ymin_l = min(yo, ymin_l);
                    ymax_l = max(yo, ymax_l);
                    zmin_l = min(zo, zmin_l);
                    zmax_l = max(zo, zmax_l);
                    set_BlockName("I" + (i + 1) + "J" + (j + 1) + "K" + (k + 1), i_b);
                    // blocks with zero porosity are inactive in BOAST
                    boolean inactive = in.phi[i][j][k] <= 0.0f;
                    set_rock_type(inactive ? "INACTIVE" : "ROCK" + in.irock[i][j][k], i_b);
                    double dxv = in.dx[i][j][k], dyv = in.dy[i][j][k], dzv = in.dz[i][j][k];
                    BlockVolume[i_b] = dxv * dyv * dzv;
                    AHTX[i_b] = dxv * dyv;
                    DimBlockX_Right[i_b] = (float) (dxv / 2.0);
                    DimBlockX_Left[i_b] = (float) (dxv / 2.0);
                    DimBlockY_Front[i_b] = (float) (dyv / 2.0);
                    DimBlockY_Back[i_b] = (float) (dyv / 2.0);
                    DimBlockZ_Bottom[i_b] = (float) (dzv / 2.0);
                    DimBlockZ_Top[i_b] = (float) (dzv / 2.0);
                    i_b++;
                }
            }
        }
        set_xmin(xmin_l);
        set_xmax(xmax_l);
        set_ymin(ymin_l);
        set_ymax(ymax_l);
        set_zmin(zmin_l);
        set_zmax(zmax_l);
        Tough2Viewer.dataobj.xmin_node = xmin;
        Tough2Viewer.dataobj.ymin_node = ymin;
        Tough2Viewer.dataobj.zmin_node = zmin;
        Tough2Viewer.dataobj.xmax_node = xmax;
        Tough2Viewer.dataobj.ymax_node = ymax;
        Tough2Viewer.dataobj.zmax_node = zmax;
        initializeRockType();
        // inactive blocks are hidden at the beginning (the rock type can be shown again)
        int inactiveIndex = rocksnames.indexOf("INACTIVE");
        if (inactiveIndex >= 0 && rocktype_visible != null && inactiveIndex < rocktype_visible.length) {
            rocktype_visible[inactiveIndex] = false;
        }
        mesh_file_is_loaded = true;
        return true;
    }

    public boolean read_SEGMT_file() {
        File fileSegmt = new File(SegmtFileName);
        FileInputStream fisSegmt;
        BufferedInputStream bisSegmt;
        DataInputStream disSegmt;
        String linea;
        int[] n;
        n = new int[12];
        n[1] = 0;
        n[2] = 15;
        n[3] = 30;
        n[4] = 45;
        n[5] = 60;
        n[6] = 63;
        n[7] = 65;
        n[8] = 70;
        n[9] = 73;
        n[10] = 75;
        n[11] = 89;
        try {
            fisSegmt = new FileInputStream(fileSegmt);
            bisSegmt = new BufferedInputStream(fisSegmt);
            disSegmt = new DataInputStream(bisSegmt);
            int box_index = 0;
            //here, instead of the while, I have to read nxy blocks....for sure..with block names check...
            //better to read only the second copy of the pairs, since it is the same anyway. Then check the counterclockwise order???
            String currentBlockName = "";
            int start = 0;
            while (disSegmt.available() != 0) {

                int inizio = 0;
                int fine = 0;
                String sottostringa;
                linea = (String) disSegmt.readLine();

                inizio = n[7];
                fine = n[8];
                sottostringa = linea.substring(inizio, fine);
                if (start == 0) {
                    currentBlockName = sottostringa;
                    start++;
                } else if (sottostringa.equals(currentBlockName)) {
                    if (currentBlockName.equals(Tough2Viewer.dataobj.get_BlockName(box_index))) {
                        int WeAreOk = 1;
                    }
                } else {
                    box_index++;
                    currentBlockName = sottostringa;
                    if (currentBlockName.equals(Tough2Viewer.dataobj.get_BlockName(box_index))) {
                        int WeAreOk = 2;
                    }
                }

                /**
                 * **************************************
                 */
                inizio = n[3];
                fine = n[4];
                double value1 = 0.0f;
                double value2 = 0.0f;
                sottostringa = linea.substring(inizio, fine);
                try {
                    value1 = Double.parseDouble(sottostringa);
                    inizio = n[4];
                    fine = n[5];
                    sottostringa = linea.substring(inizio, fine);
                    value2 = Double.parseDouble(sottostringa);

                } catch (Exception e) {
                    String error = "Check SEGMT file. Double.parseDouble error";
                    JOptionPane.showMessageDialog(null, error);
                    JOptionPane.showMessageDialog(null, sottostringa);
                    return false;
                }
                Point2d punto = new Point2d(value1, value2);
                if (box_index < nxyz) {
                    voronoiGeometryBox[box_index].add(punto);
                }

            }
        } catch (IOException e) {
            String error = "Warning: File IOException";
            JOptionPane.showMessageDialog(null, error);
            error = e.toString();
            JOptionPane.showMessageDialog(null, error);
            return false;

        }

        return true;
    }

    /** TOUGH2 output file loaded in the model (null if none): proposed by the windows that need it, e.g. the pathline computation. */
    File loadedOutputFile = null;
    /** MESH file and tough2viewer.dat of the model in memory (null if none): proposed by the pathline computation. */
    File loadedMeshFile = null;
    File loadedDatFile = null;

    boolean readDataFile3(File file, boolean readKper, JProgressBar myProgressBar) {
        loadedOutputFile = file;
        boolean readOK = false;
        int timestep = 0;
        int endblock = 6;
        //start to read file
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
        String UMString;
        String UMStringX1X2;
        String UMStringFLUX;
        String PT_line = "";
        String X1X2_line = "";
        int[] n_array = new int[0];
        int[] n_arrayX1X2 = new int[0];
        int[] n_arrayFLUX = new int[0];
        FluxFound = false;
        boolean X1X2Found = false;
        boolean continueread = false;
        myProgressBar.setValue(10);
        boolean Balla_reading_ok = true;
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            //String PathTemp=file.getCanonicalPath();
            int riga;
            riga = 0;
            //first loop to see how many timesteps we have
            int timesteptotal = 0;
            int fine_elem2 = -1;
            linea = (String) dis.readLine();
            while (dis.available() != 0) {
                linea = (String) dis.readLine();
                int trovato;
                String chiave = "TOTAL TIME";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    linea = (String) dis.readLine();
                    timesteptotal = timesteptotal + 1;
                    chiave = "IND";
                    trovato = -1;
                    while (trovato < 0) {
                        linea = (String) dis.readLine();
                        trovato = linea.lastIndexOf(chiave);
                        if (linea.contains("@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@")) {
                            if (linea.startsWith(" @@@@@@@")) {
                                endblock = 6;
                            } else if (linea.startsWith("@@@@@@@")) {
                                endblock = 5;
                            }
                        }
                    }
                    if (timesteptotal == 1) {
                        //Reading variables...
                        PT_line = linea;
                        int startvariabili = -1;
                        for (int i = trovato; i < linea.length(); i++) {
                            if (linea.regionMatches(i, " ", 0, 1)) {
                                startvariabili = i;
                                break;
                            }
                        }
                        String variabili = linea.substring(startvariabili);
                        String[] VariableNames = JoeStringUtils1.parseSpace(variabili);
                        Tough2Viewer.dataobj.set_VariableNames(VariableNames);
                        UMString = (String) dis.readLine();
                        UMString = UMString.substring(startvariabili);
                        String[] UM = JoeStringUtils1.subDivision2Lines(variabili, UMString);
                        Tough2Viewer.dataobj.set_variables_UM(UM);
                        if (UM.length != VariableNames.length) {
                            String error = "Number of Var Name don't match number of Mes.Unit";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                        boolean emptyline = true;
                        while (emptyline) {
                            linea = (String) dis.readLine();
                            if (linea.length() > 5) {
                                emptyline = false;
                            }
                        }
                        String sottostringa = linea.substring(endblock);
                        n_array = JoeStringUtils1.subDivision(sottostringa);
                        if (n_array.length - 2 != VariableNames.length) {
                            String error = "Number of Var don't match number of Var Name";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                        Tough2Viewer.dataobj.set_number_of_variables(n_array.length - 2);
                        //CHECKING BLOCK NAMES:::::
                        String nomeprimoblocco = linea.substring(endblock - 5, endblock);
                        String temp = Tough2Viewer.dataobj.get_BlockName(0);
                        if (nomeprimoblocco.contentEquals(temp)) {
                        } else if (continueread == false) {
                            String error = "Block name don't match";
                            JOptionPane.showMessageDialog(null, error);
                            error = "First:" + nomeprimoblocco + " Second:" + temp;
                            JOptionPane.showMessageDialog(null, error);
                            error = "Continue?";
                            int i = JOptionPane.showConfirmDialog(null, error);
                            if (i == JOptionPane.YES_OPTION) {
                                continueread = true;
                            }
                            if (i == JOptionPane.NO_OPTION) {
                                continueread = false;
                                return readOK;
                            }
                            if (i == JOptionPane.CANCEL_OPTION) {
                                return readOK;
                            }
                        }
                        for (int i = 1; i < nxyz; i++) {
                            linea = dis.readLine();
                            if (linea.length() < 3) {
                                while (linea.length() < 3) {
                                    linea = (String) dis.readLine();
                                }
                            }
                            chiave = "IND";
                            trovato = linea.lastIndexOf(chiave);
                            if (trovato >= 0) {
                                linea = (String) dis.readLine();
                                linea = (String) dis.readLine();
                                linea = (String) dis.readLine();
                            }
                            if (linea.contains("@@@@@@@@@@@")) {
                                String error = "Rows don't match number of Blocks A";
                                JOptionPane.showMessageDialog(null, error);
                                return readOK;
                            }
                            nomeprimoblocco = linea.substring(endblock - 5, endblock);
                            if (nomeprimoblocco.contentEquals(Tough2Viewer.dataobj.get_BlockName(i))) {
                            } else if (continueread == false) {
                                String error = "Block name don't match with MESH or IN file";
                                JOptionPane.showMessageDialog(null, error);
                                return readOK;
                            }
                        }
                    }
                }
                chiave = "+++++++++ CONVERGENCE FAILURE";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    Tough2Viewer.tough2viewerGUI.UpdateInfoLabel(linea);
                }
                chiave = "+++++++++ FOR  10 CONSECUTIVE TIME STEPS HAVE CONVERGENCE ON ITER = 1";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    Tough2Viewer.tough2viewerGUI.UpdateInfoLabel(linea);
                }
                trovato = -1;
                chiave = "ELEM2";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0 && timesteptotal == 1 && FlowError == false) {
                    if (FluxFound == true) {
                        //FlowError=true;//this instruction has been inserted TEMPORARILY
                        //because in the case of multiple flow blocks
                        //they are not read.
                        //Instead it would be good to read them
                        //FluxFound=false;
                    } else {
                        //linea=(String) dis.readLine();//reads the usual X empty rows
                        //FROM HERE I HAVE TO REDO THE REASONING FOR READING FLOWS AND VARIABLES....
                        //since it is not certain that the flows are aligned with ELEM2,
                        //then the second element of the first connection must be found....
                        //and what if by chance I find another one???
                        //I do it this way: I look at where the block names fall.
                        //when I find both for the first connection then I consider them valid for all
                        FluxFound = true;
                        chiave = "INDEX";
                        trovato = linea.lastIndexOf(chiave);
                        String variabiliFLUX = linea.substring(trovato + chiave.length());
                        String[] VariableNamesFLUX = JoeStringUtils1.parseSpace(variabiliFLUX);
                        int n_temp = VariableNamesFLUX.length;
                        if (number_of_flow_variables > 0) {

                        }
                        set_variables_FLOW(VariableNamesFLUX);
                        //here I check whether the variable name contains
                        //Flow or vel. If there is vel I set it to 0, otherwise 1.
                        FlowOrVel = new int[VariableNamesFLUX.length];
                        for (int i = 0; i < VariableNamesFLUX.length; i++) {
                            String temp = VariableNamesFLUX[i].toLowerCase();
                            if (temp.lastIndexOf("vel") >= 0) {
                                FlowOrVel[i] = 0;
                            } else {
                                FlowOrVel[i] = 1;
                            }
                        }
                        linea = (String) dis.readLine();
                        UMStringFLUX = linea.substring(trovato + chiave.length());
                        String[] UMFLUX = JoeStringUtils1.subDivision2Lines(variabiliFLUX, UMStringFLUX);
                        Tough2Viewer.dataobj.set_variables_UMFLOW(UMFLUX);
                        if (UMFLUX.length != VariableNamesFLUX.length) {
                            String error = "Number of Var Name FLUX don't match number of Mes.Unit FLUX";
                            JOptionPane.showMessageDialog(null, error);
                            FlowError = true;
                            return readOK;
                        }
                        linea = (String) dis.readLine();
                        if (linea.length() < 3) {
                            while (linea.length() < 3) {
                                linea = (String) dis.readLine();
                            }
                        }
                        int[] temp_Array = new int[4];
                        temp_Array[0] = 0;
                        temp_Array[1] = 0;
                        temp_Array[2] = 0;
                        temp_Array[3] = 0;
                        ///////////////////////////////////////
                        boolean elem1elem2 = true;
                        int first = -1;
                        for (int j = 0; j < 2; j++) {
                            for (int i = 0; i < nxyz; i++) {
                                if (first != i) {
                                    String blockname1 = BlockNames[i];
                                    trovato = linea.indexOf(blockname1, 0);
                                    if (trovato >= 0) {
                                        if (linea.substring(trovato - 1, trovato).contentEquals(" ")) //this further check verifies whether by chance the previous character is not a space
                                        //in fact if the names are "2 " and "30 " it may happen that I find the string in
                                        //a similar name, such as "130 ", and therefore get everything wrong.
                                        //then there is also the case of right-aligned ones but we do not look at it for now..'
                                        {
                                            temp_Array[j * 2] = trovato;
                                            temp_Array[j * 2 + 1] = trovato + blockname1.length();
                                            first = i;
                                            if (j == 1) {
                                                elem1elem2 = false;
                                            }
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                        if (elem1elem2) {
                            String error = "can't find two valid block name in first line of flow";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            FluxFound = false;
                            FlowError = true;
                        }
                        fine_elem2 = max(temp_Array[1], temp_Array[3]);
                        sort(temp_Array);
                        /////////////////////////////////////////////////////////////////////////////////
                        String sottostringa = linea.substring(fine_elem2);
                        n_arrayFLUX = JoeStringUtils1.subDivision(sottostringa);
                        if (n_arrayFLUX.length - 2 != VariableNamesFLUX.length) {

                            String error = "Number of Var FLUX don't match number of Var Name FLUX";
                            JOptionPane.showMessageDialog(null, error);
                            FlowError = true;
                            FluxFound = false;
                            return readOK;
                        }

                        //now I have to consider taking the whole line because I need the connections...
                        int[] temp_Array2 = new int[n_arrayFLUX.length + 4];
                        for (int i = 0; i < 4; i++) {
                            temp_Array2[i] = temp_Array[i];
                        }
                        for (int i = 0; i < n_arrayFLUX.length; i++) {
                            temp_Array2[i + 4] = n_arrayFLUX[i] + temp_Array[3];
                        }
                        n_arrayFLUX = new int[temp_Array2.length];
                        System.arraycopy(temp_Array2, 0, n_arrayFLUX, 0, n_arrayFLUX.length);
                        ///let's build the connection table here, one at a time for all!!!
                        int nc = get_n_connections();
                        String bl1;
                        String bl2;
                        int n[] = new int[2];
                        if (ConnectionTableToBeCreate) {
                            ConnectionTable = new int[nc][2];
                            bl1 = linea.substring(n_arrayFLUX[0], n_arrayFLUX[1]);
                            bl2 = linea.substring(n_arrayFLUX[2], n_arrayFLUX[3]);
                            if (TwoBlockSearch(bl1, bl2, n) == false) {
                                String error = "Connection Table problem for " + bl1 + " and " + bl2;
                                JOptionPane.showMessageDialog(null, error);
                                FlowError = true;
                                //return readOK;
                            }
                            ConnectionTable[0][0] = n[0];
                            ConnectionTable[0][1] = n[1];
                        }
                        //Start from one because we are already on the data
                        for (int i = 1; i < nc; i++) {
                            linea = (String) dis.readLine();
                            if (linea.length() < 3) {
                                while (linea.length() < 3) {
                                    linea = (String) dis.readLine();
                                }
                            }
                            chiave = "ELEM2";
                            trovato = linea.lastIndexOf(chiave);
                            if (trovato >= 0) {
                                linea = (String) dis.readLine();
                                boolean emptyline = true;
                                while (emptyline) {
                                    linea = (String) dis.readLine();
                                    if (linea.length() > 5) {
                                        emptyline = false;
                                    }
                                }

                                //linea=(String) dis.readLine();
                            }
                            if (linea.contains("@@@@@@@@@@@")) {
                                String error = "Flow rows don't match number of connections";
                                JOptionPane.showMessageDialog(null, error);
                                return readOK;
                            }
                            if (ConnectionTableToBeCreate) {
                                bl1 = linea.substring(n_arrayFLUX[0], n_arrayFLUX[1]);
                                bl2 = linea.substring(n_arrayFLUX[2], n_arrayFLUX[3]);
                                if (TwoBlockSearch(bl1, bl2, n) == false) {
                                    String error = "Connection Table problem for " + bl1 + " and " + bl2;
                                    JOptionPane.showMessageDialog(null, error);
                                    FlowError = true;
                                    //return readOK;
                                }
                                ConnectionTable[i][0] = n[0];
                                ConnectionTable[i][1] = n[1];
                            }
                        }
                        linea = (String) dis.readLine();
                        if (linea.length() < 3) {
                            while (linea.length() < 3) {
                                linea = (String) dis.readLine();
                            }
                        }
                        if (linea.contains("@@@@@@@@@@@")) {

                        } else {
                            String error = "Flow rows don't match number of connections";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                    }
                }
                if (readKper) {
                    if (X1X2Found == false) {
                        if (linea.lastIndexOf("ELEM") >= 0 & linea.lastIndexOf("INDEX") >= 0 & linea.lastIndexOf("GENER") < 0 & linea.lastIndexOf("ELEM2") < 0 & linea.lastIndexOf("GEN. RATE") < 0) {
                            if (linea.contentEquals(PT_line) || linea.lastIndexOf("GETINDEX") > 0) {
                            } else {
                                //we also have X1,DX1,...
                                //then let's repeat what was done for P,T,..
                                X1X2Found = true;
                                trovato = linea.lastIndexOf("INDEX");
                                String variabiliX1X2 = linea.substring(trovato + chiave.length());
                                X1X2_line = linea;
                                String[] VariableNamesX1X2 = JoeStringUtils1.parseSpace(variabiliX1X2);
                                Tough2Viewer.dataobj.addVariableName(VariableNamesX1X2);
                                linea = (String) dis.readLine();
                                String[] UMX1X2;
                                //added check: that it is not already present
                                // the name of the first block...this is for the well test sample, eos 9
                                int controllo = linea.lastIndexOf(BlockNames[0]);
                                if (linea.length() < 3 || controllo > 0) {
                                    UMX1X2 = new String[VariableNamesX1X2.length];
                                    for (int i = 0; i < VariableNamesX1X2.length; i++) {
                                        UMX1X2[i] = "number";
                                    }
                                } else {
                                    UMStringX1X2 = linea;
                                    UMStringX1X2 = UMStringX1X2.substring(trovato + chiave.length());
                                    UMX1X2 = JoeStringUtils1.subDivision2Lines(variabiliX1X2, UMStringX1X2);
                                }
                                Tough2Viewer.dataobj.addVariableNameUM(UMX1X2);
                                if (UMX1X2.length != VariableNamesX1X2.length) {
                                    String error = "Number of VarX1X2 Name don't match number of Mes.UniX1X2t";
                                    JOptionPane.showMessageDialog(null, error);
                                    return readOK;
                                }
                                if (controllo < 0) {
                                    linea = (String) dis.readLine();
                                    linea = (String) dis.readLine();
                                }
                                String sottostringa = linea.substring(endblock);
                                n_arrayX1X2 = JoeStringUtils1.subDivision(sottostringa);
                                if (n_arrayX1X2.length - 2 != VariableNamesX1X2.length) {
                                    String error = "Number of VarX1X2 don't match number of Var NameX1X2";

                                    JOptionPane.showMessageDialog(null, error);
                                    error = "Continue?";
                                    int i = JOptionPane.showConfirmDialog(null, error);
                                    if (i == JOptionPane.YES_OPTION) {

                                    }
                                    if (i == JOptionPane.NO_OPTION) {
                                        continueread = false;
                                        return readOK;
                                    }
                                    if (i == JOptionPane.CANCEL_OPTION) {
                                        return readOK;
                                    }

                                }
                                Tough2Viewer.dataobj.set_number_of_variables(n_array.length - 2 + n_arrayX1X2.length - 2);
                            }//
                        }
                    }
                }
                chiave = "NCON =";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    String sottostringa;
                    sottostringa = linea.substring(trovato + 6, trovato + 7 + 6);
                    int n_c_D = (int) Float.parseFloat(sottostringa);
                    Tough2Viewer.dataobj.set_n_connections(n_c_D);
                }
            }
            fis.close();
            bis.close();
            dis.close();
            if (readKper) {
                if (X1X2Found) {
                    Tough2Viewer.dataobj.set_Kper(true);
                } else {

//                String error="Warning: Kr not found.";
//                JOptionPane.showMessageDialog(null, error);
                }
            }
            Tough2Viewer.dataobj.dataArrayCreate(nxyz, timesteptotal);
            ///////added for flows...
            if (FluxFound) {
                connectionsArrayCreate(get_n_connections());
            } else {

//            String error="Warning: Flow information not found.";
//            JOptionPane.showMessageDialog(null, error);
            }
            try {
                myProgressBar.setValue(50);
                Thread.sleep(100);
                myProgressBar.setValue(50);

            } catch (InterruptedException e) {
                //e.printStackTrace();
            }
            myProgressBar.setValue(50);

            //
            //start of the real reading
            //
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            while (dis.available() != 0) {
                linea = (String) dis.readLine();
                int trovato;
                String chiave = "OUTPUT DATA AFTER";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    String sottostringa;
                    String inizioLetturaTempoString = "THE TIME IS";
                    String fineLetturaTempoString = "DAY";
                    int inizio = linea.lastIndexOf(inizioLetturaTempoString) + inizioLetturaTempoString.length();
                    int fine = linea.lastIndexOf(fineLetturaTempoString);
                    sottostringa = linea.substring(inizio, fine);
                    Tough2Viewer.dataobj.set_Times(timestep, Float.parseFloat(sottostringa));
                    timestep = timestep + 1;
                    int progressbar = (int) (((float) timestep) / ((float) timesteptotal) * 50.0f) + 50;
                    myProgressBar.setValue(progressbar);
                    try {
                        myProgressBar.setValue(progressbar);
                        Thread.sleep(100);
                        myProgressBar.setValue(progressbar);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    chiave = "ELEM";
                    trovato = -1;
                    while (trovato < 0) {
                        linea = (String) dis.readLine();
                        trovato = linea.lastIndexOf(chiave);
                    }
                    linea = (String) dis.readLine();//the variables
                    //linea=(String) dis.readLine();//the units of measure
                    for (int i_b = 0; i_b < nxyz; i_b = i_b + 1) {
                        linea = (String) dis.readLine();

                        //Let's do a check on repeated rows? YES!!!
                        if (linea.length() < 3) {
                            while (linea.length() < 3) {
                                linea = (String) dis.readLine();
                            }
                        }
                        chiave = "ELEM";
                        trovato = linea.lastIndexOf(chiave);
                        if (trovato >= 0) {
                            linea = (String) dis.readLine();
                            linea = (String) dis.readLine();
                            linea = (String) dis.readLine();
                        }
                        if (linea.contains("@@@@@@@@@@@")) {
                            String error = "Rows don't match number of Blocks";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                        linea = linea.substring(endblock);
                        if (traduci(i_b, timestep, linea, n_array, 0) > 0) {
                            String error = "Variable. String.ToFloat conversion error of:";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            return readOK;
                        }
                        riga = riga + 1;
                    }
                    /////let's search for ELEM2 as in the EXT example downloaded from the TOUGH2 site
                    if (FluxFound && FlowError == false) {
                        trovato = -1;
                        chiave = "ELEM2";
                        trovato = linea.lastIndexOf(chiave);
                        while (trovato < 0) {
                            linea = (String) dis.readLine();
                            trovato = linea.lastIndexOf(chiave);
                            //reads the usual X empty rows
                        }
                        linea = (String) dis.readLine();
//                        linea=(String) dis.readLine();
///////////////////////////////here I read the flows...
                        for (int ic = 0; ic < Tough2Viewer.dataobj.get_n_connections(); ic++) {
                            linea = (String) dis.readLine();
                            if (linea.length() < 3) {
                                while (linea.length() < 3) {
                                    linea = (String) dis.readLine();
                                }
                            }
                            if (linea.contains("ELEM2")) {
                                linea = (String) dis.readLine();
                                linea = (String) dis.readLine();
                                linea = (String) dis.readLine();
                            }
                            if (traduciFLUX(ic, timestep, linea, n_arrayFLUX, ConnectionTable, 0, 0) > 0) {
                                String error = "Flow. String.ToFloat conversion error of:";
                                JOptionPane.showMessageDialog(null, error);
                                JOptionPane.showMessageDialog(null, linea);
                                return readOK;
                            }

                            riga++;
                        }
                    }
                    //from here I try to read the permeabilities...if I had found them...
                    if (readKper) {
                        if (X1X2Found) {
                            linea = dis.readLine();
                            while (linea.contentEquals(X1X2_line) == false) {
                                linea = dis.readLine();
                            }
                            for (int i_b = 0; i_b < nxyz; i_b = i_b + 1) {
                                linea = dis.readLine();
                                while (linea.lastIndexOf(BlockNames[i_b]) < 0) {
                                    linea = dis.readLine();
                                }
                                linea = linea.substring(endblock);
                                int offset = n_array.length - 2;
                                if (traduciKper(i_b, timestep, linea, n_arrayX1X2, offset) > 0) {
                                    String error = "Kper. String.ToFloat conversion error of:";
                                    JOptionPane.showMessageDialog(null, error);
                                    JOptionPane.showMessageDialog(null, linea);
                                    return readOK;
                                }
                                riga = riga + 1;
                            }
                        }
                    }
                    chiave = "";
                }//end of the OUTPUT DATA AFTER=true instructions
                if (Balla_reading_ok) {
                    chiave = "********** VOLUME- AND MASS-BALANCES";
                    trovato = linea.lastIndexOf(chiave);
                    if (trovato >= 0) {
                        ArrayList Balla_name = new ArrayList();
                        ArrayList Balla_Value = new ArrayList();
                        ArrayList Balla_UM = new ArrayList();
                        Double time = -1.0;
                        boolean reading_balla = true;
                        while (reading_balla) {
                            boolean todo = true;
                            linea = dis.readLine();
                            if (linea.length() > 1) {
                                int begin = linea.lastIndexOf("THE TIME IS");
                                int end = linea.lastIndexOf("SECONDS");
                                if (begin > 0 & end > 0) {
                                    String temptime = linea.substring(begin + "THE TIME IS".length(), end);
                                    try {
                                        time = Double.parseDouble(temptime);
                                    } catch (Exception e) {
                                        String error = "BALLA problem. Double.parseDouble error";
                                        JOptionPane.showMessageDialog(null, error);
                                        JOptionPane.showMessageDialog(null, temptime);
                                        Balla_reading_ok = false;
                                    }
                                    todo = false;
                                }
                                if (linea.contains(";") & todo) {
                                    String[] test = JoeStringUtils1.parseString(linea, ";");
                                    int number_of_numbers = test.length;
                                    for (int i = 0; i < number_of_numbers; i++) {
                                        //split the string again using the spaces
                                        //find the number
                                        //find the unit of measure
                                        String[] test1 = JoeStringUtils1.parseSpace(test[i]);
                                        Double value = -1.0;
                                        if (test1.length >= 2) {
                                            try {
                                                value = Double.parseDouble(test1[test1.length - 2]);
                                            } catch (Exception e) {
                                                String error = "BALLA problem. Double.parseDouble error";
                                                JOptionPane.showMessageDialog(null, error);
                                                JOptionPane.showMessageDialog(null, test1[test1.length - 2]);
                                                Balla_reading_ok = false;
                                            }
                                            String name = "";
                                            for (int k = 0; k < test1.length - 2; k++) {
                                                name = name + test1[k];
                                            }
                                            Balla_name.add(name);
                                            int trim = test1[test1.length - 1].lastIndexOf(";");
                                            if (trim > 0) {
                                                test1[test1.length - 1] = test1[test1.length - 1].substring(0, trim);
                                            }
                                            Balla_UM.add(test1[test1.length - 1]);
                                            Balla_Value.add(value);
                                            todo = false;
                                        }
                                    }
                                }
                                //check that there is no number even in lines without ";"
                                String[] test = JoeStringUtils1.parseString(linea, " ");
                                if (test.length > 3 & todo) {
                                    if (isDouble(test[test.length - 2])) {
                                        double value = Double.parseDouble(test[test.length - 2]);
                                        String name = "";
                                        for (int k = 0; k < test.length - 2; k++) {
                                            name = name + test[k];
                                        }
                                        Balla_name.add(name);
                                        Balla_UM.add(test[test.length - 1]);
                                        Balla_Value.add(value);
                                    }
                                }
                                if (linea.lastIndexOf("*****************************************************") > 0) {
                                    balla.add(time);
                                    balla.add(Balla_name);
                                    balla.add(Balla_Value);
                                    balla.add(Balla_UM);
                                    reading_balla = false;
                                }
                            }
                        }
                    }
                }
                chiave = "ELEMENT SOURCE INDEX";
                trovato = linea.lastIndexOf(chiave);
//                    if (trovato>=0){
//                        for (int i= 0; i < 2; i = i + 1){
//                                linea=(String) dis.readLine();//reads the usual 3 empty rows
//                        }
//                        boolean finegener=false;
//                        while(finegener==false){
//                            linea=(String) dis.readLine();
//                            String sottostringa;
//                            if(linea.length()<6){
//                                linea=(String) dis.readLine();
//                                linea=(String) dis.readLine();
//                                linea=(String) dis.readLine();
//                                linea=(String) dis.readLine();
//                            }
//                            sottostringa=linea.substring(1, 6);
//                            if(sottostringa.lastIndexOf("@")<0){
//                                 sottostringa=linea.substring(1, 6);
//                                 Tough2Viewer.dataobj.addGener(sottostringa);
//                            }else{
//                                finegener=true;
//                            }
//                        }
//
//                    }
            }
            fis.close();
            bis.close();
            dis.close();
            Tough2Viewer.dataobj.set_dataLoaded(true);

            Tough2Viewer.dataobj.set_voronoi(true);
            Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
            Tough2Viewer.dataobj.set_INIT_ROI();
            readOK = true;
        } catch (FileNotFoundException e) {
            //e.printStackTrace();
            String error = "File not found";
            JOptionPane.showMessageDialog(null, error);
        } catch (IOException e) {
            String error = "IOException";
            JOptionPane.showMessageDialog(null, error);
        }
        return readOK;
    }

    boolean readDataFile4(File file, JProgressBar myProgressBar) {
        loadedOutputFile = file;
        boolean readOK = false;
        int timestep = 0;
        int endblock = 6;
        ArrayList skip_index_flowArrayList = new ArrayList();
        //start to read file
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
        String UMString;
        String UMStringFLOW;
        String PT_line;
        ArrayList PT_linesArrayList = new ArrayList();
        ArrayList Cumulative_variable_count = new ArrayList();
        ArrayList Cumulative_Flow_count = new ArrayList();
        ArrayList UMStringArrayList = new ArrayList();
        ArrayList timestep_info_arr_list = new ArrayList();
        int[] n_arrayFLUX = new int[0];
        ArrayList n_arrayArrayList = new ArrayList();
        ArrayList n_arrayFLOWArrayList = new ArrayList();;
        ArrayList FLOW_linesArrayList = new ArrayList();
        ArrayList UMStringFLOWArrayList = new ArrayList();
        FluxFound = false;
        boolean continueread = false;
        myProgressBar.setValue(10);
        boolean Balla_reading_ok = true;
        String TMVOCBIO_str="";
        ArrayList TMVOCBIO_str_array=new ArrayList();
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            int riga = 0;
            riga = 0;
            //first loop to see how many timesteps we have
            int timesteptotal = 0;
            int fine_elem2 = -1;
            linea = (String) dis.readLine();
            while (dis.available() != 0) {
                linea = (String) dis.readLine();
                System.out.println(linea);
                int trovato;
                String chiave = "OUTPUT DATA AFTER";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    timesteptotal = timesteptotal + 1;
                }
                chiave = "INDEX";
                trovato = linea.lastIndexOf(chiave);
                if ((linea.lastIndexOf("INDEX") > 0 || linea.lastIndexOf("IND.") > 0)) {
                    int dbg = 1;
                }
                if ((linea.lastIndexOf("  PARAMETERS AT FIRST CALL TO QLOSS") > 0)) {
                    int number_of_sep_rows = 0;
                    while (number_of_sep_rows < 3) {
                        linea = (String) dis.readLine();
                        if ((linea.lastIndexOf("@@@@@@@@@") > 0)) {
                            number_of_sep_rows++;
                        }

                    }
                }
                //TMVOCBIO->skipping flow rate from diffusion
                if ((linea.lastIndexOf("MASS FLOW RATES (moles/s) FROM DIFFUSION") > 0)) {
                    
                    while (true)
                    {
                        linea = (String) dis.readLine();
                        if ((linea.lastIndexOf("@@@@@@@@@") > 0)) {
                            break;
                        }

                    }
                }
                if ((linea.lastIndexOf(">>>>>>>>>> MOLE") > 0) && (linea.lastIndexOf(" <<<<<<<<") > 0))
                {
                    int start_str=linea.lastIndexOf(">>>>>>>>>> MOLE");
                    int emd_str=linea.lastIndexOf(" <<<<<<<<");
                    TMVOCBIO_str=linea.substring(start_str+11, emd_str);
                    
                }
                if ((linea.lastIndexOf("INDEX") > 0 || linea.lastIndexOf("IND.") > 0) && linea.lastIndexOf("ELEM2") < 0 && timesteptotal == 1 && linea.lastIndexOf("GENER") < 0 && linea.lastIndexOf("GEN. RATE") < 0) {
                    //Reading variables of some section

                    //maybe we should check whether we have already found it?
                    if (linea.lastIndexOf("IND.") > 0) {
                        trovato = linea.lastIndexOf("IND.");
                    }
                    PT_linesArrayList.add(linea);
                    TMVOCBIO_str_array.add(TMVOCBIO_str);
                    
                    
                    int startvariabili = -1;
                    for (int i = trovato; i < linea.length(); i++) {
                        if (linea.regionMatches(i, " ", 0, 1)) {
                            startvariabili = i;
                            break;
                        }
                    }
                    String variabili = linea.substring(startvariabili);
                    String[] VariableNames;
                    if (linea.contentEquals(" ELEM.  INDEX     P           T          SNA        SAq        SS          PCwg        Kred      Z-factor       Dgas        Dbrine")) {
                        variabili = variabili + " unknown";
                    }

                    VariableNames = JoeStringUtils1.parseSpace(variabili);
                    for(int j=0;j<VariableNames.length;j++)
                    {
                        VariableNames[j]=TMVOCBIO_str.replace(" ", "")+VariableNames[j];
                    }
                    
                    TMVOCBIO_str="";
                    Cumulative_variable_count.add(VariableNames.length);
                    if (PT_linesArrayList.size() == 1) {
                        set_VariableNames(VariableNames);
                    } else {
                        addVariableName(VariableNames);
                    }
                    linea = (String) dis.readLine();
                    if (linea.lastIndexOf(Tough2Viewer.dataobj.get_BlockName(0)) < 0) {
                        UMString = linea;
                        if (UMString.length() < 3) {
                            //this is very strange=we haven't the umstring?
                            //then built it
                            UMString = "";
                            for (int i = 0; i < VariableNames.length; i++) {
                                UMString = UMString + "n/a ";
                            }

                        } else {
                            UMString = UMString.substring(startvariabili);
                        }
                        //UMString=UMString.substring(startvariabili);
                        UMStringArrayList.add(UMString);
                        String[] UM = JoeStringUtils1.subDivision2Lines(variabili, UMString);
                        if (UMStringArrayList.size() == 1) {
                            set_variables_UM(UM);
                        } else {
                            Tough2Viewer.dataobj.addVariableNameUM(UM);
                        }
                        if (UM.length != VariableNames.length) {
                            String error = "Number of Var Name don't match number of Mes.Unit";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                        boolean emptyline = true;
                        while (emptyline) {
                            linea = (String) dis.readLine();
                            if (linea.length() > 5) {
                                emptyline = false;
                            }
                        }
                    } else {
                        String[] UM = new String[VariableNames.length];
                        String tmp = new String();
                        for (int i = 0; i < VariableNames.length; i++) {
                            UM[i] = "number";
                            tmp = tmp + UM[i] + " ";
                        }
                        UMStringArrayList.add(tmp);
                        if (UMStringArrayList.size() == 1) {
                            Tough2Viewer.dataobj.set_variables_UM(UM);

                        } else {
                            Tough2Viewer.dataobj.addVariableNameUM(UM);
                        }
                    }
                    String firstblockname_str = Tough2Viewer.dataobj.get_BlockName(0);
                    int startblock = linea.indexOf(firstblockname_str);
                    if (startblock > -1) {
                        endblock = startblock + 5;
                    }
                    String sottostringa = linea.substring(endblock);

                    int[] n_array;
                    int n_PT_lines = PT_linesArrayList.size();
                    String PT_linesArrayList_tmp = (String) PT_linesArrayList.get(n_PT_lines - 1);
                    if (PT_linesArrayList_tmp.contentEquals(" ELEM  INDEX I     P           T       SAQ          SLIQ         SGAS         XCO2AQ      DLIQ    VISLIQ      DGAS    VISGAS")) //                                     "ELEM   INDEX I     P           T       SAQ          SLIQ         SGAS         XCO2AQ      DLIQ    VISLIQ      DGAS    VISGAS"
                    //"ELEM   INDEX I     P           T       SAQ          SLIQ         SGAS         XCO2AQ      DLIQ    VISLIQ      DGAS    VISGAS"
                    {
                        n_array = new int[]{0, 6, 8, 21, 30, 43, 56, 69, 82, 89, 102, 109, 122};
                    } else if (PT_linesArrayList_tmp.contentEquals(" ELEM.  INDEX     P           T          SNA        SAq        SS          PCwg        Kred      Z-factor       Dgas        Dbrine")) {
                        n_array = new int[]{0, 5, 17, 29, 41, 53, 65, 77, 89, 101, 113, 125, 137};
                    } else {
                        n_array = JoeStringUtils1.subDivision(sottostringa);
                    }

                    n_arrayArrayList.add(n_array);
                    if (n_array.length - 2 != VariableNames.length) {
                        String error = "Number of Var don't match number of Var Name";

                        JOptionPane.showMessageDialog(null, error);
                        error = "sottostringa=" + sottostringa;
                        JOptionPane.showMessageDialog(null, error);
                        return readOK;
                    }

                    //iTough2Viewer.dataobj.set_number_of_variables(n_array.length-2);
                    //CHECKING BLOCK NAMES:::::
                    String nomeprimoblocco = linea.substring(endblock - 5, endblock);
                    String temp = Tough2Viewer.dataobj.get_BlockName(0);
                    if (nomeprimoblocco.contentEquals(temp)) {
                    } else if (continueread == false) {
                        String error = "Block name don't match";
                        JOptionPane.showMessageDialog(null, error);
                        error = "First:" + nomeprimoblocco + " Second:" + temp;
                        JOptionPane.showMessageDialog(null, error);
                        error = "Continue?";
                        int i = JOptionPane.showConfirmDialog(null, error);
                        if (i == JOptionPane.YES_OPTION) {
                            continueread = true;
                        }
                        if (i == JOptionPane.NO_OPTION) {
                            continueread = false;
                            return readOK;
                        }
                        if (i == JOptionPane.CANCEL_OPTION) {
                            return readOK;
                        }
                    }
                    for (int i = 1; i < nxyz; i++) {
                        linea = dis.readLine();
                        if (linea.length() < 3) {
                            while (linea.length() < 3) {
                                linea = (String) dis.readLine();
                            }
                        }
//[15-05-29]this was the old check on repeated rows!!!
//But careful, we could have block names starting with IND
                        chiave = variabili;
                        trovato = linea.lastIndexOf(chiave);
                        if (trovato >= 0) {
                            linea = (String) dis.readLine();
                            linea = (String) dis.readLine();
                            if (linea.length() < 3) {
                                while (linea.length() < 3) {
                                    linea = (String) dis.readLine();
                                }
                            }
                            // linea=(String) dis.readLine();
                        }
                        if (linea.contains("@@@@@@@@@@@")) {
                            String error = "Rows don't match number of Blocks B";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                        nomeprimoblocco = linea.substring(endblock - 5, endblock);
                        if (nomeprimoblocco.contentEquals(Tough2Viewer.dataobj.get_BlockName(i))) {
                        } else if (continueread == false) {
                            String error = "Block name don't match with MESH or IN file";
                            JOptionPane.showMessageDialog(null, error);
                            error = "line=" + linea;
                            JOptionPane.showMessageDialog(null, error);
                            error = "NameFirstBlock=" + nomeprimoblocco;
                            JOptionPane.showMessageDialog(null, error);
                            error = "NameBlockMESHfile=" + Tough2Viewer.dataobj.get_BlockName(i);
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                    }
                }

                chiave = "+++++++++ CONVERGENCE FAILURE";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    Tough2Viewer.tough2viewerGUI.UpdateInfoLabel(linea);
                }
                chiave = "+++++++++ FOR  10 CONSECUTIVE TIME STEPS HAVE CONVERGENCE ON ITER = 1";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    Tough2Viewer.tough2viewerGUI.UpdateInfoLabel(linea);
                }
                trovato = -1;
                chiave = "ELEM2";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    int dbg = 0;

                }

                if (trovato >= 0 && timesteptotal == 1 && FlowError == false) {
                    int skip_index_flow = 0;
//                 if(FluxFound==true)
//                {
//                    FlowError=true;//this instruction has been inserted TEMPORARILY
//                                    because in the case of multiple flow blocks
//                                    they are not read.
//                                    Instead it would be good to read them
//                    //FluxFound=false;
//                }
//                else
                    {
                        //linea=(String) dis.readLine();//reads the usual X empty rows
                        //FROM HERE I HAVE TO REDO THE REASONING FOR READING FLOWS AND VARIABLES....
                        //since it is not certain that the flows are aligned with ELEM2,
                        //then the second element of the first connection must be found....
                        //and what if by chance I find another one???
                        //I do it this way: I look at where the block names fall.
                        //when I find both for the first connection then I consider them valid for all
                        FluxFound = true;
                        chiave = "INDEX";
                        int standard_reading = 0;
                        if (linea.contentEquals("   ELEM1 ELEM2  INDEX    FLOH      FLOH/FLOF       FLOF       FLO(GAS)     VAPDIF       FLO(LIQ.)    VEL(GAS)     VEL(LIQ.)")) {
                            standard_reading = 1;
                        }
                        trovato = linea.lastIndexOf(chiave);
                        if (trovato < 0)//[20-01-2016]There is some cases where in the second flow table, there is not "INDEX" keyword.
                        //in this case we consider that the flow variables starts from elem2
                        {
                            trovato = linea.lastIndexOf("ELEM2");
                            skip_index_flow = 1;
                        }

                        String variabiliFLOW = linea.substring(trovato + chiave.length());

                        FLOW_linesArrayList.add(linea);
                        skip_index_flowArrayList.add(skip_index_flow);
                        String[] VariableNamesFLUX = JoeStringUtils1.parseSpace(variabiliFLOW);

                        if (FLOW_linesArrayList.size() == 1) {
                            set_variables_FLOW(VariableNamesFLUX);
                        } else {
                            addVariablesFLOW(VariableNamesFLUX);
                        }
                        Cumulative_Flow_count.add(VariableNamesFLUX.length);
                        //here I check whether the variable name contains
                        //Flow or vel. If there is vel I set it to 0, otherwise 1.
//                    FlowOrVel=new int[number_of_flow_variables];
//                    
//                    for(int i=0;i<number_of_flow_variables;i++)
//                    {
//                        String temp=VariableNamesFLUX[i].toLowerCase();
//                        if(temp.lastIndexOf("vel")>=0)
//                        {
//                            FlowOrVel[i]=0;
//                        }
//                        else
//                        {
//                            FlowOrVel[i]=1;
//                        }
//                    }
                        linea = (String) dis.readLine();
                        if (linea.length() < 5) {
                            while (true) {
                                linea = (String) dis.readLine();
                                if (linea.length() > trovato) {
                                    break;
                                }
                            }
                        }
                        UMStringFLOW = linea.substring(trovato + chiave.length());
                        UMStringFLOWArrayList.add(UMStringFLOW);

                        String[] UMFLUX = JoeStringUtils1.subDivision2Lines(variabiliFLOW, UMStringFLOW);
                        if (FLOW_linesArrayList.size() == 1) {
                            set_variables_UMFLOW(UMFLUX);
                        } else {
                            addFLOWNameUM(UMFLUX);
                        }

                        if (UMFLUX.length != VariableNamesFLUX.length) {
                            String error = "Number of Var Name FLUX don't match number of Mes.Unit FLUX";
                            JOptionPane.showMessageDialog(null, error);
                            FlowError = true;
                            return readOK;
                        }
                        linea = (String) dis.readLine();
                        if (linea.length() < 3) {
                            while (linea.length() < 3) {
                                linea = (String) dis.readLine();
                            }
                        }
                        int[] temp_Array = new int[4];
                        temp_Array[0] = 0;
                        temp_Array[1] = 0;
                        temp_Array[2] = 0;
                        temp_Array[3] = 0;
                        ///////////////////////////////////////
                        boolean elem1elem2 = true;
                        int first = -1;
                        for (int j = 0; j < 2; j++) {
                            for (int i = 0; i < nxyz; i++) {
                                if (first != i) {
                                    String blockname1 = BlockNames[i];
                                    trovato = linea.indexOf(blockname1, 0);
                                    if (trovato >= 0) {
                                        //if(linea.substring(trovato-1, trovato).contentEquals(" "))//removed: not all of them have a space..
                                        //this further check verifies whether by chance the previous character is not a space
                                        //in fact if the names are "2 " and "30 " it may happen that I find the string in
                                        //a similar name, such as "130 ", and therefore get everything wrong.
                                        //then there is also the case of right-aligned ones but we do not look at it for now..'
                                        {
                                            temp_Array[j * 2] = trovato;
                                            temp_Array[j * 2 + 1] = trovato + blockname1.length();
                                            first = i;
                                            if (j == 1) {
                                                elem1elem2 = false;
                                            }
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                        if (elem1elem2) {
                            String error = "can't find two valid block name in first line of flow";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            FluxFound = false;
                            FlowError = true;
                        }
                        fine_elem2 = max(temp_Array[1], temp_Array[3]);
                        sort(temp_Array);
                        /////////////////////////////////////////////////////////////////////////////////
                        String sottostringa = linea.substring(fine_elem2);
                        //if I want to add something, I have to put it here TOUGHREACT 2022!!!!!!!!!!
                        if (standard_reading == 1) {
                            n_arrayFLUX = new int[10];
                            n_arrayFLUX[0] = 0;
                            n_arrayFLUX[1] = 7;
                            n_arrayFLUX[2] = 20;
                            n_arrayFLUX[3] = 33;
                            n_arrayFLUX[4] = 46;
                            n_arrayFLUX[5] = 59;
                            n_arrayFLUX[6] = 72;
                            n_arrayFLUX[7] = 85;
                            n_arrayFLUX[8] = 98;
                            n_arrayFLUX[9] = 111;
                        } else {
                            n_arrayFLUX = JoeStringUtils1.subDivision(sottostringa);
                        }

                        if (n_arrayFLUX.length - 2 + skip_index_flow != VariableNamesFLUX.length) {

                            String error = "Number of Var FLUX don't match number of Var Name FLUX";
                            JOptionPane.showMessageDialog(null, error);
                            FlowError = true;
                            FluxFound = false;
                            return readOK;
                        }

                        //now I have to consider taking the whole line because I need the connections...
                        int[] temp_Array2 = new int[n_arrayFLUX.length + 4];
                        for(int i = 0; i < 4; i++) {
                            temp_Array2[i] = temp_Array[i];
                        }
                        for (int i = 0; i < n_arrayFLUX.length; i++) {
                            temp_Array2[i + 4] = n_arrayFLUX[i] + temp_Array[3];
                        }
                        n_arrayFLUX = new int[temp_Array2.length];
                        System.arraycopy(temp_Array2, 0, n_arrayFLUX, 0, n_arrayFLUX.length);
                        ///let's build the connection table here, one at a time for all!!!
                        n_arrayFLOWArrayList.add(n_arrayFLUX);
                        int nc = get_n_connections();
                        String bl1;
                        String bl2;
                        int n[] = new int[2];
                        if (ConnectionTableToBeCreate) {
                            ConnectionTable = new int[nc][2];
                            Block_n_conne = new float[nxyz];
                            bl1 = linea.substring(n_arrayFLUX[0], n_arrayFLUX[1]);
                            bl2 = linea.substring(n_arrayFLUX[2], n_arrayFLUX[3]);
                            if (TwoBlockSearch(bl1, bl2, n) == false) {
                                String error = "Connection Table problem for " + bl1 + " and " + bl2;
                                JOptionPane.showMessageDialog(null, error);
                                FlowError = true;
                                //return readOK;
                            }
                            ConnectionTable[0][0] = n[0];
                            ConnectionTable[0][1] = n[1];
                            Block_n_conne[n[0]]++;
                            Block_n_conne[n[1]]++;
                        }
                        //Start from one because we are already on the data

                        for (int i = 1; i < nc; i++) {
                            linea = (String) dis.readLine();
                            if (linea.length() < 3) {
                                while (linea.length() < 3) {
                                    linea = (String) dis.readLine();
                                }
                            }
//                            chiave = "ELEM2"; //2022-08-29
//                            trovato = linea.lastIndexOf(chiave);
//                            if (trovato >= 0) {
//                                linea = (String) dis.readLine();
//                                boolean emptyline = true;
//                                while (emptyline) {
//                                    linea = (String) dis.readLine();
//                                    if (linea.length() > 5) {
//                                        emptyline = false;
//                                    }
//                                }
//                            }

                            if (linea.contains("ELEM2")) {
                                //we must find the measurement units and skip blank lines
                                //2022-08-26
                                int line_good = 0;
                                while (line_good < 2) {
                                    linea = (String) dis.readLine();
                                    if (linea.length() > 3) {
                                        line_good++;
                                    }
                                }
                            }
                            if (linea.contains("@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@")) {
                                break;
                            }
                            if (ConnectionTableToBeCreate) {
                                bl1 = linea.substring(n_arrayFLUX[0], n_arrayFLUX[1]);
                                bl2 = linea.substring(n_arrayFLUX[2], n_arrayFLUX[3]);
                                if (TwoBlockSearch(bl1, bl2, n) == false) {
                                    String error = "Connection Table problem for " + bl1 + " and " + bl2;
                                    JOptionPane.showMessageDialog(null, error);
                                    FlowError = true;
                                }
                                ConnectionTable[i][0] = n[0];
                                ConnectionTable[i][1] = n[1];
                                Block_n_conne[n[0]]++;
                                Block_n_conne[n[1]]++;
                            }
                        }
                    }
                }
                chiave = "NCON =";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    String sottostringa;
                    sottostringa = linea.substring(trovato + 6, trovato + 7 + 6);
                    int n_c_D = (int) Float.parseFloat(sottostringa);
                    set_n_connections(n_c_D);
                }
                //TIME STEP READING

                if (linea.contains("(") && linea.contains(")") && linea.contains("ST =") && linea.contains("DT =")) {
                    timestep_info_arr_list.add(linea);
                }
            }

            fis.close();
            bis.close();
            dis.close();
            time_step_info_array = new double[timestep_info_arr_list.size()][3];
            for (int i = 0; i < timestep_info_arr_list.size(); i++) {
                String line_info = (String) timestep_info_arr_list.get(i);
                int start = line_info.indexOf(",") + 1;
                int end = line_info.indexOf(")");
                String value_str = line_info.substring(start, end);
                double n_iter = Double.parseDouble(value_str);
                time_step_info_array[i][0] = n_iter;

                start = line_info.indexOf("ST =") + 4;
                end = line_info.indexOf("DT =") - 1;
                value_str = line_info.substring(start, end);
                double ST = Double.parseDouble(value_str);
                time_step_info_array[i][1] = ST;

                start = line_info.indexOf("DT =") + 4;
                end = line_info.indexOf("DX1") - 1;
                value_str = line_info.substring(start, end);
                double DT = Double.parseDouble(value_str);
                time_step_info_array[i][2] = DT;
            }

            //
            //[2015:02:17]reading blocks with convergence problems....
//        String[] convergenceProblems={"volume","conne","noConv","evolves","disap."};
//        addVariableName(convergenceProblems);
//        String[] convergenceProblemsUM={"M^3","number","number","number","number"};
//        addVariableNameUM(convergenceProblemsUM);
            //2019: adding number of vertex and face number...
            String[] convergenceProblems = {"volume", "conne", "num_vertex", "num_faces", "noConv", "evolves", "disap."};
            addVariableName(convergenceProblems);
            String[] convergenceProblemsUM = {"M^3", "number", "number", "number", "number", "number", "number"};
            addVariableNameUM(convergenceProblemsUM);

            dataArrayCreate(nxyz, timesteptotal);

            if (BlockVolume != null) {
                for (int i = 0; i < nxyz; i++) {
                    for (int i_t = 0; i_t < timesteptotal; i_t++) {
                        //VOLUME
                        if (BlockVolume[i] < big_float) {
                            dataArray[i][i_t][number_of_variables - 7] = (float) BlockVolume[i];
                        } else {
                            dataArray[i][i_t][number_of_variables - 7] = big_float;
                        }
                        //CONNE
                        dataArray[i][i_t][number_of_variables - 6] = Block_n_conne[i];
                        //
                        if (ID_grid_type == 2) {
                            ArrayList singleBox = (ArrayList) VoroPPData.get(i);
                            int num_vertex = (Integer) singleBox.get(2);
                            int number_of_faces = (Integer) singleBox.get(3 + num_vertex);
//                    Tough2Viewer.dataobj.set_dataArray(i,i_t,4, (float) num_vertex );
//                    Tough2Viewer.dataobj.set_dataArray(i,i_t,5, (float) number_of_faces );
                            //NUM_VERTEX
                            dataArray[i][i_t][number_of_variables - 5] = num_vertex;
                            //NUM_FACES
                            dataArray[i][i_t][number_of_variables - 4] = number_of_faces;
                        } else {
                            //NUM_VERTEX
                            dataArray[i][i_t][number_of_variables - 5] = 8;
                            //NUM_FACES
                            dataArray[i][i_t][number_of_variables - 4] = 6;
                        }
                    }
                }
            }

            if (FluxFound) {
                connectionsArrayCreate(get_n_connections());
                FlowOrVel = new int[number_of_flow_variables];
                String[] VariableNamesFLUX = getFLOWName();
                for (int i = 0; i < number_of_flow_variables; i++) {
                    String temp = VariableNamesFLUX[i].toLowerCase();
                    if (temp.lastIndexOf("vel") >= 0) {
                        FlowOrVel[i] = 0;
                    } else {
                        FlowOrVel[i] = 1;
                    }
                }
            } else {

//            String error="Warning: Flow information not found.";
//            JOptionPane.showMessageDialog(null, error);
            }
            try {
                myProgressBar.setValue(50);
                Thread.sleep(100);
                myProgressBar.setValue(50);

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            myProgressBar.setValue(50);

            //
            //
            //start of the real reading
            //
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            boolean firsttotaltimefound = false;
            TMVOCBIO_str="";
            while (dis.available() != 0) {
                linea = (String) dis.readLine();
                System.out.println(linea);
                int trovato;
                if (linea.lastIndexOf("Summary of available permeability modification options") > 0) {
                    int i = 0;
                }
                if ((linea.lastIndexOf("  PARAMETERS AT FIRST CALL TO QLOSS") > 0)) {
                    int number_of_sep_rows = 0;
                    while (number_of_sep_rows < 3) {
                        linea = (String) dis.readLine();
                        if ((linea.lastIndexOf("@@@@@@@@@") > 0)) {
                            number_of_sep_rows++;
                        }
                    }
                }
                String chiave = "TOTAL TIME";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0)
                {

                    firsttotaltimefound = true;
                    linea = (String) dis.readLine();
                    String sottostringa = linea.substring(0, 14);
                    Tough2Viewer.dataobj.set_Times(timestep, Float.parseFloat(sottostringa));
                    timestep = timestep + 1;
                    int progressbar = (int) (((float) timestep) / ((float) timesteptotal) * 50.0f) + 50;
                    myProgressBar.setValue(progressbar);
                    try {
                        myProgressBar.setValue(progressbar);
                        Thread.sleep(100);
                        myProgressBar.setValue(progressbar);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                //TMVOCBIO->skipping flow rate from diffusion
                if ((linea.lastIndexOf("MASS FLOW RATES (moles/s) FROM DIFFUSION") > 0)) {
                    
                    while (true)
                    {
                        linea = (String) dis.readLine();
                        if ((linea.lastIndexOf("@@@@@@@@@") > 0)) {
                            break;
                        }

                    }
                }
                String tmp_ptline;
                if ((linea.lastIndexOf("INDEX") > 0 || linea.lastIndexOf("IND.") > 0)) {
                    int dbg = 1;
                }

                if ((linea.lastIndexOf(">>>>>>>>>> MOLE") > 0) && (linea.lastIndexOf(" <<<<<<<<") > 0))
                {
                    int start_str=linea.lastIndexOf(">>>>>>>>>> MOLE");
                    int emd_str=linea.lastIndexOf(" <<<<<<<<");
                    TMVOCBIO_str=linea.substring(start_str+11, emd_str);
                    
                }
                if ((linea.lastIndexOf("INDEX") > 0 || linea.lastIndexOf("IND.") > 0) && linea.lastIndexOf("ELEM2") < 0 && linea.lastIndexOf("GENER") < 0 && linea.lastIndexOf("GEN. RATE") < 0) {
                    tmp_ptline = linea;
                    linea = (String) dis.readLine();
                    if (linea.lastIndexOf(Tough2Viewer.dataobj.get_BlockName(0)) < 0) {
                        linea = (String) dis.readLine();
                    }

                    int ptline_index = -1;
                    
                    if(TMVOCBIO_str.length()>5)
                    {
                        ptline_index=TMVOCBIO_str_array.indexOf(TMVOCBIO_str);
                    }
                    else
                    {
                        for (int i = 0; i < PT_linesArrayList.size(); i++)
                        {
                            String tmp = (String) PT_linesArrayList.get(i);
                            if (tmp.lastIndexOf(tmp_ptline) >= 0)
                            {
                                ptline_index = i;
                                break;
                            }
                        }
                    }
                    if (ptline_index < 0) {
                        int houston_we_get_a_problem = 1;
                        break;
                    }
                    TMVOCBIO_str="";
                    int offset = 0;
                    for (int i = 0; i < ptline_index; i++) {

                        int tmp = (int) Cumulative_variable_count.get(i);
                        offset = offset + tmp;
                    }
                    int[] n_array = (int[]) n_arrayArrayList.get(ptline_index);
                    for (int i_b = 0; i_b < nxyz; i_b = i_b + 1) {
                        if (i_b == 0 && linea.lastIndexOf(Tough2Viewer.dataobj.get_BlockName(0)) > -1) {
                            //we do not read, we are already there
                        } else {
                            linea = (String) dis.readLine();
                        }

                        //Let's do a check on repeated rows? YES!!!
                        if (linea.length() < 3) {
                            while (linea.length() < 3) {
                                linea = (String) dis.readLine();
                            }
                        }
                        chiave = "ELEM";
                        trovato = linea.lastIndexOf(chiave);
                        if (trovato >= 0) {
                            linea = (String) dis.readLine();
                            linea = (String) dis.readLine();
                            if (linea.length() < 3) {
                                while (linea.length() < 3) {
                                    linea = (String) dis.readLine();
                                }
                            }
                        }
                        if (linea.contains("@@@@@@@@@@@")) {
                            String error = "Rows don't match number of Blocks C";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                        linea = linea.substring(endblock);

                        if (traduci(i_b, timestep, linea, n_array, offset) > 0) {
                            String error = "Variable. String.ToFloat conversion error of:";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            return readOK;
                        }
                        riga = riga + 1;
                    }
                    /////Now let's do a new search.
                    /////we do not know whether we will find Flow or Krel or DX1 etc.
                    /////in the CO2 version we may also have several flows....
                    /////anyway we are inside timestep=1.
                }

                chiave = "ELEM2";
                trovato = linea.lastIndexOf(chiave);

                if (trovato > 0 && firsttotaltimefound) {
                    String tmp_flow_line = linea;
                    linea = (String) dis.readLine();//2022-08-23
                    while (linea.length() < 3) {
                        linea = (String) dis.readLine();
                    }
                    int Flow_line_index = -1;
                    for (int i = 0; i < FLOW_linesArrayList.size(); i++) {
                        String tmp = (String) FLOW_linesArrayList.get(i);
                        if (tmp.lastIndexOf(tmp_flow_line) >= 0) {
                            Flow_line_index = i;
                            break;
                        }
                    }
                    if (Flow_line_index < 0) {
                        int houston_we_get_a_problem = 1;
                        break;
                    }
                    int offset = 0;
                    for (int i = 0; i < Flow_line_index; i++) {

                        int tmp = (int) Cumulative_Flow_count.get(i);
                        offset = offset + tmp;
                    }
                    int[] n_arrayFLOW = (int[]) n_arrayFLOWArrayList.get(Flow_line_index);
////////////////////////here I read the flows...
                    int skip_index = (int) skip_index_flowArrayList.get(Flow_line_index);
                    for (int ic = 0; ic < n_connections; ic++) {
                        linea = (String) dis.readLine();
                        while (linea.length() < 3) {
                            linea = (String) dis.readLine();
                        }
                        if (linea.contains("ELEM2")) {
                            //we must find the measurement units and skip blank lines
                            //2022-08-26
                            int line_good = 0;
                            while (line_good < 2) {
                                linea = (String) dis.readLine();
                                if (linea.length() > 3) {
                                    line_good++;
                                }
                            }

                        }
                        if (linea.contains("@@@@@@@@@@@")) {
                            //this is because there may be tables 
                            //with a number of connections lower than the number of connections,
                            //as in the case of T2Well-ewasg
                            break;
                        }

                        //if(traduciFLUX(ic,timestep,linea,n_arrayFLUX,ConnectionTable)>0)
                        if (traduciFLUX(ic, timestep, linea, n_arrayFLOW, ConnectionTable, offset, skip_index) > 0) {
                            String error = "Flow. String.ToFloat conversion error of:";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            return readOK;
                        }

                    }

                }

                if (Balla_reading_ok) {
                    chiave = "********** VOLUME- AND MASS-BALANCES";
                    trovato = linea.lastIndexOf(chiave);
                    if (trovato >= 0) {
                        ArrayList Balla_name = new ArrayList();
                        ArrayList Balla_Value = new ArrayList();
                        ArrayList Balla_UM = new ArrayList();
                        Double time = -1.0;
                        boolean reading_balla = true;
                        while (reading_balla) {
                            boolean todo = true;
                            linea = dis.readLine();
                            if (linea.length() > 1) {
                                int begin = linea.lastIndexOf("THE TIME IS");
                                int end = linea.lastIndexOf("SECONDS");
                                if (begin > 0 & end > 0) {
                                    String temptime = linea.substring(begin + "THE TIME IS".length(), end);
                                    try {
                                        time = Double.parseDouble(temptime);
                                    } catch (Exception e) {
                                        String error = "BALLA problem. Double.parseDouble error";
                                        JOptionPane.showMessageDialog(null, error);
                                        JOptionPane.showMessageDialog(null, temptime);
                                        Balla_reading_ok = false;
                                    }
                                    todo = false;
                                }
                                if (linea.contains(";") & todo) {
                                    String[] test = JoeStringUtils1.parseString(linea, ";");
                                    int number_of_numbers = test.length;
                                    for (int i = 0; i < number_of_numbers; i++) {
                                        //split the string again using the spaces
                                        //find the number
                                        //find the unit of measure
                                        String[] test1 = JoeStringUtils1.parseSpace(test[i]);
                                        Double value = -1.0;
                                        if (test1.length >= 2) {
                                            try {
                                                value = Double.parseDouble(test1[test1.length - 2]);
                                            } catch (Exception e) {
                                                String error = "BALLA problem. Double.parseDouble error";
                                                JOptionPane.showMessageDialog(null, error);
                                                JOptionPane.showMessageDialog(null, test1[test1.length - 2]);
                                                Balla_reading_ok = false;
                                            }
                                            String name = "";
                                            for (int k = 0; k < test1.length - 2; k++) {
                                                name = name + test1[k];
                                            }
                                            Balla_name.add(name);
                                            int trim = test1[test1.length - 1].lastIndexOf(";");
                                            if (trim > 0) {
                                                test1[test1.length - 1] = test1[test1.length - 1].substring(0, trim);
                                            }
                                            Balla_UM.add(test1[test1.length - 1]);
                                            Balla_Value.add(value);
                                            todo = false;
                                        }
                                    }
                                }
                                //check that there is no number even in lines without ";"
                                String[] test = JoeStringUtils1.parseString(linea, " ");
                                if (test.length > 3 & todo) {
                                    if (isDouble(test[test.length - 2])) {
                                        double value = Double.parseDouble(test[test.length - 2]);
                                        String name = "";
                                        for (int k = 0; k < test.length - 2; k++) {
                                            name = name + test[k];
                                        }
                                        Balla_name.add(name);
                                        Balla_UM.add(test[test.length - 1]);
                                        Balla_Value.add(value);
                                    }
                                }
                                if (linea.lastIndexOf("*****************************************************") > 0) {
                                    balla.add(time);
                                    balla.add(Balla_name);
                                    balla.add(Balla_Value);
                                    balla.add(Balla_UM);
                                    reading_balla = false;
                                }
                            }
                        }
                    }
                }
                //reading block with MAX. RES.
                //TO BE FIXED!!!!!!!!!!!!!!!1
//                if (linea.regionMatches(eleme_lenght + 1, "(", 0, 1)&&linea.regionMatches(eleme_lenght + 1+9, ")", 0, 1)) {
//                    int n1 = OneBlockSearch(linea.substring(1, eleme_lenght + 1));
//                    if (n1 >= 0) {
//                        dataArray[n1][timestep][number_of_variables - 3]++;
//                    }
//                }
                if (linea.lastIndexOf("EVOLVES") > 0) {
                    int start = linea.indexOf("*") + 1;
                    int n1 = OneBlockSearch(linea.substring(start, start + eleme_lenght));
                    if (n1 >= 0) {
                        dataArray[n1][timestep][number_of_variables - 2]++;
                    }
                }
                if (linea.lastIndexOf("DISAPP") > 0) {
                    int start = linea.indexOf("*") + 1;
                    int n1 = OneBlockSearch(linea.substring(start, start + eleme_lenght));
                    if (n1 >= 0) {
                        dataArray[n1][timestep][number_of_variables - 1]++;
                    }
                }
            }
            fis.close();
            bis.close();
            dis.close();
            variable_name_check();
            set_dataLoaded(true);
            set_voronoi(true);
            if (Tough2Viewer.tough2viewerGUI != null) { //null only without window (read regression test)
                Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
            }
            set_INIT_ROI();
            readOK = true;
        } catch (FileNotFoundException e) {
            //e.printStackTrace();
            String error = "File not found";
            JOptionPane.showMessageDialog(null, error);
        } catch (IOException e) {
            String error = "IOException";
            JOptionPane.showMessageDialog(null, error);
        }
        return readOK;
    }
    boolean readDataFile5(File file, JProgressBar myProgressBar) {
        loadedOutputFile = file;
        boolean readOK = false;
        int timestep = 0;
        int endblock = 6;
        ArrayList skip_index_flowArrayList = new ArrayList();
        //start to read file
        FileInputStream fis;
        InputStreamReader bis;
        BufferedReader dis;
        String linea;
        String UMString;
        String UMStringFLOW;
        String PT_line;
        ArrayList PT_linesArrayList = new ArrayList();
        ArrayList Cumulative_variable_count = new ArrayList();
        ArrayList Cumulative_Flow_count = new ArrayList();
        ArrayList UMStringArrayList = new ArrayList();
        ArrayList timestep_info_arr_list = new ArrayList();
        int[] n_arrayFLUX = new int[0];
        ArrayList n_arrayArrayList = new ArrayList();
        ArrayList n_arrayFLOWArrayList = new ArrayList();;
        ArrayList FLOW_linesArrayList = new ArrayList();
        ArrayList UMStringFLOWArrayList = new ArrayList();
        FluxFound = false;
        boolean continueread = false;
        myProgressBar.setValue(10);
        boolean Balla_reading_ok = true;
        String TMVOCBIO_str="";
        ArrayList TMVOCBIO_str_array=new ArrayList();
        try {
            fis = new FileInputStream(file);
            bis = new InputStreamReader(fis);
            dis = new BufferedReader(bis);
            int riga = 0;
            riga = 0;
            //first loop to see how many timesteps we have
            int timesteptotal = 0;
            int fine_elem2 = -1;
            linea = (String) dis.readLine();
            while ((linea = dis.readLine()) != null) {
                //linea = (String) dis.readLine();
                System.out.println(linea);
                int trovato;
                String chiave = "OUTPUT DATA AFTER";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    timesteptotal = timesteptotal + 1;
                }
                chiave = "INDEX";
                trovato = linea.lastIndexOf(chiave);
                if ((linea.lastIndexOf("INDEX") > 0 || linea.lastIndexOf("IND.") > 0)) {
                    int dbg = 1;
                }
                if ((linea.lastIndexOf("  PARAMETERS AT FIRST CALL TO QLOSS") > 0)) {
                    int number_of_sep_rows = 0;
                    while (number_of_sep_rows < 3) {
                        linea = (String) dis.readLine();
                        if ((linea.lastIndexOf("@@@@@@@@@") > 0)) {
                            number_of_sep_rows++;
                        }

                    }
                }
                //TMVOCBIO->skipping flow rate from diffusion
                if ((linea.lastIndexOf("MASS FLOW RATES (moles/s) FROM DIFFUSION") > 0)) {
                    
                    while (true)
                    {
                        linea = (String) dis.readLine();
                        if ((linea.lastIndexOf("@@@@@@@@@") > 0)) {
                            break;
                        }

                    }
                }
                if ((linea.lastIndexOf(">>>>>>>>>> MOLE") > 0) && (linea.lastIndexOf(" <<<<<<<<") > 0))
                {
                    int start_str=linea.lastIndexOf(">>>>>>>>>> MOLE");
                    int emd_str=linea.lastIndexOf(" <<<<<<<<");
                    TMVOCBIO_str=linea.substring(start_str+11, emd_str);
                    
                }
                if ((linea.lastIndexOf("INDEX") > 0 || linea.lastIndexOf("IND.") > 0) && linea.lastIndexOf("ELEM2") < 0 && timesteptotal == 1 && linea.lastIndexOf("GENER") < 0 && linea.lastIndexOf("GEN. RATE") < 0 && linea.lastIndexOf("SOURCE") < 0) {
                    //Reading variables of some section

                    //maybe we should check whether we have already found it?
                    if (linea.lastIndexOf("IND.") > 0) {
                        trovato = linea.lastIndexOf("IND.");
                    }
                    PT_linesArrayList.add(linea);
                    TMVOCBIO_str_array.add(TMVOCBIO_str);
                    
                    
                    int startvariabili = -1;
                    for (int i = trovato; i < linea.length(); i++) {
                        if (linea.regionMatches(i, " ", 0, 1)) {
                            startvariabili = i;
                            break;
                        }
                    }
                    String variabili = linea.substring(startvariabili);
                    String[] VariableNames;
                    if (linea.contentEquals(" ELEM.  INDEX     P           T          SNA        SAq        SS          PCwg        Kred      Z-factor       Dgas        Dbrine")) {
                        variabili = variabili + " unknown";
                    }

                    VariableNames = JoeStringUtils1.parseSpace(variabili);
                    String[] words=JoeStringUtils1.parseSpace(TMVOCBIO_str);
                    String initials="";
                    if(words!=null)
                    {
                        for(int i=0;i<words.length;i++)
                        {
                            initials+=words[i].substring(0,1);
                        }
                    }
                    for(int j=0;j<VariableNames.length;j++)
                    {
                        if(TMVOCBIO_str.length()>1)
                        {
                            VariableNames[j]=TMVOCBIO_str.replace(" ", "")+"_"+VariableNames[j];
                        }
                        else
                        {
                            VariableNames[j]=TMVOCBIO_str.replace(" ", "")+VariableNames[j];
                        }
                        
                    }
                    
                    TMVOCBIO_str="";
                    Cumulative_variable_count.add(VariableNames.length);
                    if (PT_linesArrayList.size() == 1) {
                        set_VariableNames(VariableNames);
                    } else {
                        addVariableName(VariableNames);
                    }
                    linea = (String) dis.readLine();
                    if (linea.lastIndexOf(Tough2Viewer.dataobj.get_BlockName(0)) < 0) {
                        UMString = linea;
                        if (UMString.length() < 3) {
                            //this is very strange=we haven't the umstring?
                            //then built it
                            UMString = "";
                            for (int i = 0; i < VariableNames.length; i++) {
                                UMString = UMString + "n/a ";
                            }

                        } else {
                            UMString = UMString.substring(startvariabili);
                        }
                        //UMString=UMString.substring(startvariabili);
                        UMStringArrayList.add(UMString);
                        String[] UM = JoeStringUtils1.subDivision2Lines(variabili, UMString);
                        if (UMStringArrayList.size() == 1) {
                            set_variables_UM(UM);
                        } else {
                            Tough2Viewer.dataobj.addVariableNameUM(UM);
                        }
                        if (UM.length != VariableNames.length) {
                            String error = "Number of Var Name don't match number of Mes.Unit";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                        boolean emptyline = true;
                        while (emptyline) {
                            linea = (String) dis.readLine();
                            if (linea.length() > 5) {
                                emptyline = false;
                            }
                        }
                    } else {
                        String[] UM = new String[VariableNames.length];
                        String tmp = new String();
                        for (int i = 0; i < VariableNames.length; i++) {
                            UM[i] = "number";
                            tmp = tmp + UM[i] + " ";
                        }
                        UMStringArrayList.add(tmp);
                        if (UMStringArrayList.size() == 1) {
                            Tough2Viewer.dataobj.set_variables_UM(UM);

                        } else {
                            Tough2Viewer.dataobj.addVariableNameUM(UM);
                        }
                    }
                    String firstblockname_str = Tough2Viewer.dataobj.get_BlockName(0);
                    int startblock = linea.indexOf(firstblockname_str);
                    if (startblock > -1) {
                        endblock = startblock + 5;
                    }
                    String sottostringa = linea.substring(endblock);
                    int sottostringalenght=sottostringa.length();
                    int[] n_array;
                    int n_PT_lines = PT_linesArrayList.size();
                    String PT_linesArrayList_tmp = (String) PT_linesArrayList.get(n_PT_lines - 1);
                    if (PT_linesArrayList_tmp.contentEquals(" ELEM  INDEX I     P           T       SAQ          SLIQ         SGAS         XCO2AQ      DLIQ    VISLIQ      DGAS    VISGAS")) //                                     "ELEM   INDEX I     P           T       SAQ          SLIQ         SGAS         XCO2AQ      DLIQ    VISLIQ      DGAS    VISGAS"
                    //"ELEM   INDEX I     P           T       SAQ          SLIQ         SGAS         XCO2AQ      DLIQ    VISLIQ      DGAS    VISGAS"
                    {
                        n_array = new int[]{0, 6, 8, 21, 30, 43, 56, 69, 82, 89, 102, 109, 122};
                    } else if (PT_linesArrayList_tmp.contentEquals(" ELEM.  INDEX     P           T          SNA        SAq        SS          PCwg        Kred      Z-factor       Dgas        Dbrine")) {
                        n_array = new int[]{0, 5, 17, 29, 41, 53, 65, 77, 89, 101, 113, 125, 137};
                    } else {
                        n_array = JoeStringUtils1.subDivision(sottostringa);
                    }

                    n_arrayArrayList.add(n_array);
                    if (n_array.length - 2 != VariableNames.length) {
                        String error = "Number of Var don't match number of Var Name";

                        JOptionPane.showMessageDialog(null, error);
                        error = "sottostringa=" + sottostringa;
                        JOptionPane.showMessageDialog(null, error);
                        return readOK;
                    }

                    //iTough2Viewer.dataobj.set_number_of_variables(n_array.length-2);
                    //CHECKING BLOCK NAMES:::::
                    String nomeprimoblocco = linea.substring(endblock - 5, endblock);
                    String temp = Tough2Viewer.dataobj.get_BlockName(0);
                    if (nomeprimoblocco.contentEquals(temp)) {
                    } else if (continueread == false) {
                        String error = "Block name don't match";
                        JOptionPane.showMessageDialog(null, error);
                        error = "First:" + nomeprimoblocco + " Second:" + temp;
                        JOptionPane.showMessageDialog(null, error);
                        error = "Continue?";
                        int i = JOptionPane.showConfirmDialog(null, error);
                        if (i == JOptionPane.YES_OPTION) {
                            continueread = true;
                        }
                        if (i == JOptionPane.NO_OPTION) {
                            continueread = false;
                            return readOK;
                        }
                        if (i == JOptionPane.CANCEL_OPTION) {
                            return readOK;
                        }
                    }
                    for (int i = 1; i < nxyz; i++) {
                        linea = dis.readLine();
                        if (linea.length() < 3) {
                            while (linea.length() < 3) {
                                linea = (String) dis.readLine();
                            }
                        }
//[15-05-29]this was the old check on repeated rows!!!
//But careful, we could have block names starting with IND
                        chiave = variabili;
                        trovato = linea.lastIndexOf(chiave);
                        if (trovato >= 0) {
                            linea = (String) dis.readLine();
                            linea = (String) dis.readLine();
                            if (linea.length() < 3) {
                                while (linea.length() < 3) {
                                    linea = (String) dis.readLine();
                                }
                            }
                            // linea=(String) dis.readLine();
                        }
                        if (linea.contains("@@@@@@@@@@@")) {
                            String error = "Rows don't match number of Blocks B";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                        nomeprimoblocco = linea.substring(endblock - 5, endblock);
                        if (nomeprimoblocco.contentEquals(Tough2Viewer.dataobj.get_BlockName(i))) {
                        } else if (continueread == false) {
                            String error = "Block name don't match with MESH or IN file";
                            JOptionPane.showMessageDialog(null, error);
                            error = "line=" + linea;
                            JOptionPane.showMessageDialog(null, error);
                            error = "NameFirstBlock=" + nomeprimoblocco;
                            JOptionPane.showMessageDialog(null, error);
                            error = "NameBlockMESHfile=" + Tough2Viewer.dataobj.get_BlockName(i);
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                    }
                }

                chiave = "+++++++++ CONVERGENCE FAILURE";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    Tough2Viewer.tough2viewerGUI.UpdateInfoLabel(linea);
                }
                chiave = "+++++++++ FOR  10 CONSECUTIVE TIME STEPS HAVE CONVERGENCE ON ITER = 1";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    Tough2Viewer.tough2viewerGUI.UpdateInfoLabel(linea);
                }
                trovato = -1;
                chiave = "ELEM2";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    int dbg = 0;

                }

                if (trovato >= 0 && timesteptotal == 1 && FlowError == false) {
                    int skip_index_flow = 0;
//                 if(FluxFound==true)
//                {
//                    FlowError=true;//this instruction has been inserted TEMPORARILY
//                                    because in the case of multiple flow blocks
//                                    they are not read.
//                                    Instead it would be good to read them
//                    //FluxFound=false;
//                }
//                else
                    {
                        //linea=(String) dis.readLine();//reads the usual X empty rows
                        //FROM HERE I HAVE TO REDO THE REASONING FOR READING FLOWS AND VARIABLES....
                        //since it is not certain that the flows are aligned with ELEM2,
                        //then the second element of the first connection must be found....
                        //and what if by chance I find another one???
                        //I do it this way: I look at where the block names fall.
                        //when I find both for the first connection then I consider them valid for all
                        FluxFound = true;
                        chiave = "INDEX";
                        int standard_reading = 0;
                        if (linea.contentEquals("   ELEM1 ELEM2  INDEX    FLOH      FLOH/FLOF       FLOF       FLO(GAS)     VAPDIF       FLO(LIQ.)    VEL(GAS)     VEL(LIQ.)")) {
                            standard_reading = 1;
                        }
                        if (linea.contentEquals("   ELEM1  ELEM2  INDEX  FLOH      FLOH/FLOF       FLOF       FLO(NaCl)    FLO(CO2)     FLO(GAS)     FLO(LIQ.)    VEL(GAS)    VEL(LIQ.)")) {
                          standard_reading = 2;
                        }
//       1     71   1 -.441085E+07 0.124411E+07 -.354538E+01 -.137617E+00 -.151989E-02 0.000000E+00 -.354538E+01 0.00000E+00 -.60700E-04
//   3    8    15                    

                        if (linea.contentEquals("   ELEM1  ELEM2  INDEX   FLOH      FLOH/FLOF       FLOF       FLO(NaCl)    FLO(CO2)     FLO(GAS)     FLO(LIQ.)    VEL(GAS)    VEL(LIQ.)")) {
                          standard_reading = 3;
                        }
                        trovato = linea.lastIndexOf(chiave);
                        if (trovato < 0)//[20-01-2016]There is some cases where in the second flow table, there is not "INDEX" keyword.
                        //in this case we consider that the flow variables starts from elem2
                        {
                            trovato = linea.lastIndexOf("ELEM2");
                            skip_index_flow = 1;
                        }

                        String variabiliFLOW = linea.substring(trovato + chiave.length());

                        FLOW_linesArrayList.add(linea);
                        skip_index_flowArrayList.add(skip_index_flow);
                        String[] VariableNamesFLUX = JoeStringUtils1.parseSpace(variabiliFLOW);

                        if (FLOW_linesArrayList.size() == 1) {
                            set_variables_FLOW(VariableNamesFLUX);
                        } else {
                            addVariablesFLOW(VariableNamesFLUX);
                        }
                        Cumulative_Flow_count.add(VariableNamesFLUX.length);
                        //here I check whether the variable name contains
                        //Flow or vel. If there is vel I set it to 0, otherwise 1.
//                    FlowOrVel=new int[number_of_flow_variables];
//                    
//                    for(int i=0;i<number_of_flow_variables;i++)
//                    {
//                        String temp=VariableNamesFLUX[i].toLowerCase();
//                        if(temp.lastIndexOf("vel")>=0)
//                        {
//                            FlowOrVel[i]=0;
//                        }
//                        else
//                        {
//                            FlowOrVel[i]=1;
//                        }
//                    }
                        linea = (String) dis.readLine();
                        if (linea.length() < 5) {
                            while (true) {
                                linea = (String) dis.readLine();
                                if (linea.length() > trovato) {
                                    break;
                                }
                            }
                        }
                        UMStringFLOW = linea.substring(trovato + chiave.length());
                        UMStringFLOWArrayList.add(UMStringFLOW);

                        String[] UMFLUX = JoeStringUtils1.subDivision2Lines(variabiliFLOW, UMStringFLOW);
                        if (FLOW_linesArrayList.size() == 1) {
                            set_variables_UMFLOW(UMFLUX);
                        } else {
                            addFLOWNameUM(UMFLUX);
                        }

                        if (UMFLUX.length != VariableNamesFLUX.length) {
                            String error = "Number of Var Name FLUX don't match number of Mes.Unit FLUX";
                            JOptionPane.showMessageDialog(null, error);
                            FlowError = true;
                            return readOK;
                        }
                        linea = (String) dis.readLine();
                        if (linea.length() < 3) {
                            while (linea.length() < 3) {
                                linea = (String) dis.readLine();
                            }
                        }
                        int[] temp_Array = new int[4];
                        temp_Array[0] = 0;
                        temp_Array[1] = 0;
                        temp_Array[2] = 0;
                        temp_Array[3] = 0;
                        ///////////////////////////////////////
                        boolean elem1elem2 = true;
                        int first = -1;
                        for (int j = 0; j < 2; j++) {
                            for (int i = 0; i < nxyz; i++) {
                                if (first != i) {
                                    String blockname1 = BlockNames[i];
                                    trovato = linea.indexOf(blockname1, 0);
                                    if (trovato >= 0) {
                                        //if(linea.substring(trovato-1, trovato).contentEquals(" "))//removed: not all of them have a space..
                                        //this further check verifies whether by chance the previous character is not a space
                                        //in fact if the names are "2 " and "30 " it may happen that I find the string in
                                        //a similar name, such as "130 ", and therefore get everything wrong.
                                        //then there is also the case of right-aligned ones but we do not look at it for now..'
                                        {
                                            temp_Array[j * 2] = trovato;
                                            temp_Array[j * 2 + 1] = trovato + blockname1.length();
                                            first = i;
                                            if (j == 1) {
                                                elem1elem2 = false;
                                            }
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                        if (elem1elem2) {
                            String error = "can't find two valid block name in first line of flow";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            FluxFound = false;
                            FlowError = true;
                        }
                        fine_elem2 = max(temp_Array[1], temp_Array[3]);
                        sort(temp_Array);
                        if(standard_reading==2)fine_elem2=15;
                        /////////////////////////////////////////////////////////////////////////////////
                        String sottostringa = linea.substring(fine_elem2);
                        //if I want to add something, I have to put it here TOUGHREACT 2022!!!!!!!!!!
                        if (standard_reading == 1) {
                            n_arrayFLUX = new int[10];
                            n_arrayFLUX[0] = 0;
                            n_arrayFLUX[1] = 7;
                            n_arrayFLUX[2] = 20;
                            n_arrayFLUX[3] = 33;
                            n_arrayFLUX[4] = 46;
                            n_arrayFLUX[5] = 59;
                            n_arrayFLUX[6] = 72;
                            n_arrayFLUX[7] = 85;
                            n_arrayFLUX[8] = 98;
                            n_arrayFLUX[9] = 111;
                        } else if(standard_reading == 2)
                        {
                            n_arrayFLUX = new int[11];
                            n_arrayFLUX[0] = 0;
                            n_arrayFLUX[1] = 8;
                            n_arrayFLUX[2] = 19;
                            n_arrayFLUX[3] = 32;
                            n_arrayFLUX[4] = 45;
                            n_arrayFLUX[5] = 58;
                            n_arrayFLUX[6] = 71;
                            n_arrayFLUX[7] = 84;
                            n_arrayFLUX[8] = 97;
                            n_arrayFLUX[9] = 110;
                            n_arrayFLUX[10] = 122;
                            
                        }
                        else if(standard_reading == 3)
                        {
                            n_arrayFLUX = new int[11];
                            n_arrayFLUX[0] = 0;
                            n_arrayFLUX[1] = 8;
                            n_arrayFLUX[2] = 22;
                            n_arrayFLUX[3] = 35;
                            n_arrayFLUX[4] = 48;
                            n_arrayFLUX[5] = 61;
                            n_arrayFLUX[6] = 74;
                            n_arrayFLUX[7] = 87;
                            n_arrayFLUX[8] = 100;
                            n_arrayFLUX[9] = 113;
                            n_arrayFLUX[10] = 125;
                            
                        }
                        else{
                            n_arrayFLUX = JoeStringUtils1.subDivision(sottostringa);
                        }

                        if (n_arrayFLUX.length - 2 + skip_index_flow != VariableNamesFLUX.length) {

                            String error = "Number of Var FLUX don't match number of Var Name FLUX";
                            JOptionPane.showMessageDialog(null, error);
                            FlowError = true;
                            FluxFound = false;
                            return readOK;
                        }
                        if(standard_reading==0||standard_reading==1)//the other two cases were done by hand!!
                        {
                            //now I have to consider taking the whole line because I need the connections...
                            int[] temp_Array2 = new int[n_arrayFLUX.length + 4];
                            for(int i = 0; i < 4; i++) {
                                temp_Array2[i] = temp_Array[i];
                            }
                            for (int i = 0; i < n_arrayFLUX.length; i++) {
                                temp_Array2[i + 4] = n_arrayFLUX[i] + temp_Array[3];
                            }
                            n_arrayFLUX = new int[temp_Array2.length];
                            System.arraycopy(temp_Array2, 0, n_arrayFLUX, 0, n_arrayFLUX.length);
                        }else if(standard_reading==2)//here we missed case 1.......
                        {
                            n_arrayFLUX = new int[15];
                            n_arrayFLUX[0] = 3;
                            n_arrayFLUX[1] = 8;
                            n_arrayFLUX[2] = 10;
                            n_arrayFLUX[3] = 15;
                            n_arrayFLUX[5] = 19;
                            n_arrayFLUX[6] = 32;
                            n_arrayFLUX[7] = 45;
                            n_arrayFLUX[8] = 58;
                            n_arrayFLUX[9] = 71;
                            n_arrayFLUX[10] = 84;
                            n_arrayFLUX[11] = 97;
                            n_arrayFLUX[12] = 110;
                            n_arrayFLUX[13] = 122;
                            n_arrayFLUX[14] = 134;
                            
                        }else if(standard_reading==3)
                        {
                            //header "ELEM1  ELEM2  INDEX   FLOH ...": same layout of the case 2 (positions of the elements, then
                            //the columns of the variables), with the columns of the data 3 characters further to the right.
                            //(before this the 11 numbers of the case 3 were used as they were: the first three variables were lost,
                            //the others were shifted and VEL(LIQ.) was never read)
                            n_arrayFLUX = new int[15];
                            n_arrayFLUX[0] = 3;
                            n_arrayFLUX[1] = 8;
                            n_arrayFLUX[2] = 10;
                            n_arrayFLUX[3] = 15;
                            n_arrayFLUX[5] = 22;
                            n_arrayFLUX[6] = 35;
                            n_arrayFLUX[7] = 48;
                            n_arrayFLUX[8] = 61;
                            n_arrayFLUX[9] = 74;
                            n_arrayFLUX[10] = 87;
                            n_arrayFLUX[11] = 100;
                            n_arrayFLUX[12] = 113;
                            n_arrayFLUX[13] = 125;
                            n_arrayFLUX[14] = 137;
                        }
                        ///let's build the connection table here, one at a time for all!!!
                        n_arrayFLOWArrayList.add(n_arrayFLUX);
                        int nc = get_n_connections();
                        String bl1;
                        String bl2;
                        int n[] = new int[2];
                        if (ConnectionTableToBeCreate) {
                            ConnectionTable = new int[nc][2];
                            Block_n_conne = new float[nxyz];
                            bl1 = linea.substring(n_arrayFLUX[0], n_arrayFLUX[1]);
                            bl2 = linea.substring(n_arrayFLUX[2], n_arrayFLUX[3]);
                            if (TwoBlockSearch(bl1, bl2, n) == false) {
                                String error = "Connection Table problem for " + bl1 + " and " + bl2;
                                JOptionPane.showMessageDialog(null, error);
                                FlowError = true;
                                //return readOK;
                            }
                            ConnectionTable[0][0] = n[0];
                            ConnectionTable[0][1] = n[1];
                            Block_n_conne[n[0]]++;
                            Block_n_conne[n[1]]++;
                        }
                        //Start from one because we are already on the data

                        for (int i = 1; i < nc; i++) {
                            linea = (String) dis.readLine();
                            if (linea.length() < 3) {
                                while (linea.length() < 3) {
                                    linea = (String) dis.readLine();
                                }
                            }
//                            chiave = "ELEM2"; //2022-08-29
//                            trovato = linea.lastIndexOf(chiave);
//                            if (trovato >= 0) {
//                                linea = (String) dis.readLine();
//                                boolean emptyline = true;
//                                while (emptyline) {
//                                    linea = (String) dis.readLine();
//                                    if (linea.length() > 5) {
//                                        emptyline = false;
//                                    }
//                                }
//                            }

                            if (linea.contains("ELEM2")) {
                                //we must find the measurement units and skip blank lines
                                //2022-08-26
                                int line_good = 0;
                                while (line_good < 2) {
                                    linea = (String) dis.readLine();
                                    if (linea.length() > 3) {
                                        line_good++;
                                    }
                                }
                            }
                            if (linea.contains("@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@")) {
                                break;
                            }
                            if (ConnectionTableToBeCreate) {
                                bl1 = linea.substring(n_arrayFLUX[0], n_arrayFLUX[1]);
                                bl2 = linea.substring(n_arrayFLUX[2], n_arrayFLUX[3]);
                                if (TwoBlockSearch(bl1, bl2, n) == false) {
                                    String error = "Connection Table problem for " + bl1 + " and " + bl2;
                                    JOptionPane.showMessageDialog(null, error);
                                    FlowError = true;
                                }
                                ConnectionTable[i][0] = n[0];
                                ConnectionTable[i][1] = n[1];
                                Block_n_conne[n[0]]++;
                                Block_n_conne[n[1]]++;
                            }
                        }
                    }
                }
                chiave = "NCON =";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0) {
                    String sottostringa;
                    sottostringa = linea.substring(trovato + 6, trovato + 7 + 6);
                    int n_c_D = (int) Float.parseFloat(sottostringa);
                    set_n_connections(n_c_D);
                }
                //TIME STEP READING

                if (linea.contains("(") && linea.contains(")") && linea.contains("ST =") && linea.contains("DT =")) {
                    timestep_info_arr_list.add(linea);
                }
            }

            fis.close();
            bis.close();
            dis.close();
            time_step_info_array = new double[timestep_info_arr_list.size()][3];
            for (int i = 0; i < timestep_info_arr_list.size(); i++) {
                String line_info = (String) timestep_info_arr_list.get(i);
                int start = line_info.indexOf(",") + 1;
                int end = line_info.indexOf(")");
                String value_str = line_info.substring(start, end);
                double n_iter = Double.parseDouble(value_str);
                time_step_info_array[i][0] = n_iter;

                start = line_info.indexOf("ST =") + 4;
                end = line_info.indexOf("DT =") - 1;
                value_str = line_info.substring(start, end);
                double ST = Double.parseDouble(value_str);
                time_step_info_array[i][1] = ST;

                start = line_info.indexOf("DT =") + 4;
                end = line_info.indexOf("DX1") - 1;
                value_str = line_info.substring(start, end);
                double DT = Double.parseDouble(value_str);
                time_step_info_array[i][2] = DT;
            }

            //
            //[2015:02:17]reading blocks with convergence problems....
//        String[] convergenceProblems={"volume","conne","noConv","evolves","disap."};
//        addVariableName(convergenceProblems);
//        String[] convergenceProblemsUM={"M^3","number","number","number","number"};
//        addVariableNameUM(convergenceProblemsUM);
            //2019: adding number of vertex and face number...
            String[] AdditionalVariables = {"volume", "conne", "num_vertex", "num_faces", "noConv", "evolves", "disap."};
            addVariableName(AdditionalVariables);
            String[] AdditionalVariablesUM = {"M^3", "number", "number", "number", "number", "number", "number"};
            addVariableNameUM(AdditionalVariablesUM);

            dataArrayCreate(nxyz, timesteptotal);

            if (BlockVolume != null)
            {
                for (int i = 0; i < nxyz; i++)
                {
                    for (int i_t = 0; i_t < timesteptotal; i_t++)
                    {
                        //VOLUME
                        if (BlockVolume[i] < big_float) {
                            dataArray[i][i_t][number_of_variables - 7] = (float) BlockVolume[i];
                        } else {
                            dataArray[i][i_t][number_of_variables - 7] = big_float;
                        }
                        //CONNE
                        dataArray[i][i_t][number_of_variables - 6] = Block_n_conne[i];
                        //
                        if (ID_grid_type == 2) {
                            ArrayList singleBox = (ArrayList) VoroPPData.get(i);
                            int num_vertex = (Integer) singleBox.get(2);
                            int number_of_faces = (Integer) singleBox.get(3 + num_vertex);
//                    Tough2Viewer.dataobj.set_dataArray(i,i_t,4, (float) num_vertex );
//                    Tough2Viewer.dataobj.set_dataArray(i,i_t,5, (float) number_of_faces );
                            //NUM_VERTEX
                            dataArray[i][i_t][number_of_variables - 5] = num_vertex;
                            //NUM_FACES
                            dataArray[i][i_t][number_of_variables - 4] = number_of_faces;
                        } else {
                            //NUM_VERTEX
                            dataArray[i][i_t][number_of_variables - 5] = 8;
                            //NUM_FACES
                            dataArray[i][i_t][number_of_variables - 4] = 6;
                        }
                    }
                }
            }

            if (FluxFound) {
                connectionsArrayCreate(get_n_connections());
                FlowOrVel = new int[number_of_flow_variables];
                String[] VariableNamesFLUX = getFLOWName();
                for (int i = 0; i < number_of_flow_variables; i++) {
                    String temp = VariableNamesFLUX[i].toLowerCase();
                    if (temp.lastIndexOf("vel") >= 0) {
                        FlowOrVel[i] = 0;
                    } else {
                        FlowOrVel[i] = 1;
                    }
                }
            } else {

//            String error="Warning: Flow information not found.";
//            JOptionPane.showMessageDialog(null, error);
            }
            try {
                myProgressBar.setValue(50);
                Thread.sleep(100);
                myProgressBar.setValue(50);

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            myProgressBar.setValue(50);

            //
            //
            //start of the real reading
            //
            fis = new FileInputStream(file);
            bis = new InputStreamReader(fis);
            dis = new BufferedReader(bis);
            boolean firsttotaltimefound = false;
            TMVOCBIO_str="";
            while ((linea = dis.readLine()) != null) {
                //linea = (String) dis.readLine();
                System.out.println(linea);
                int trovato;
                if (linea.lastIndexOf("Summary of available permeability modification options") > 0) {
                    int i = 0;
                }
                if ((linea.lastIndexOf("  PARAMETERS AT FIRST CALL TO QLOSS") > 0)) {
                    int number_of_sep_rows = 0;
                    while (number_of_sep_rows < 3) {
                        linea = (String) dis.readLine();
                        if ((linea.lastIndexOf("@@@@@@@@@") > 0)) {
                            number_of_sep_rows++;
                        }
                    }
                }
                String chiave = "TOTAL TIME";
                trovato = linea.lastIndexOf(chiave);
                if (trovato >= 0)
                {

                    firsttotaltimefound = true;
                    linea = (String) dis.readLine();
                    String sottostringa = linea.substring(0, 14);
                    Tough2Viewer.dataobj.set_Times(timestep, Float.parseFloat(sottostringa));
                    timestep = timestep + 1;
                    int progressbar = (int) (((float) timestep) / ((float) timesteptotal) * 50.0f) + 50;
                    myProgressBar.setValue(progressbar);
                    try {
                        myProgressBar.setValue(progressbar);
                        Thread.sleep(100);
                        myProgressBar.setValue(progressbar);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                //TMVOCBIO->skipping flow rate from diffusion
                if ((linea.lastIndexOf("MASS FLOW RATES (moles/s) FROM DIFFUSION") > 0)) {
                    
                    while (true)
                    {
                        linea = (String) dis.readLine();
                        if ((linea.lastIndexOf("@@@@@@@@@") > 0)) {
                            break;
                        }

                    }
                }
                String tmp_ptline;
                if ((linea.lastIndexOf("INDEX") > 0 || linea.lastIndexOf("IND.") > 0)) {
                    int dbg = 1;
                }

                if ((linea.lastIndexOf(">>>>>>>>>> MOLE") > 0) && (linea.lastIndexOf(" <<<<<<<<") > 0))
                {
                    int start_str=linea.lastIndexOf(">>>>>>>>>> MOLE");
                    int emd_str=linea.lastIndexOf(" <<<<<<<<");
                    TMVOCBIO_str=linea.substring(start_str+11, emd_str);
                    
                }
                if ((linea.lastIndexOf("INDEX") > 0 || linea.lastIndexOf("IND.") > 0) && linea.lastIndexOf("ELEM2") < 0 && linea.lastIndexOf("GENER") < 0 && linea.lastIndexOf("GEN. RATE") < 0 && linea.lastIndexOf("SOURCE") < 0) {
                    tmp_ptline = linea;
                    linea = (String) dis.readLine();
                    if (linea.lastIndexOf(Tough2Viewer.dataobj.get_BlockName(0)) < 0) {
                        linea = (String) dis.readLine();
                    }

                    int ptline_index = -1;
                    
                    if(TMVOCBIO_str.length()>5)
                    {
                        ptline_index=TMVOCBIO_str_array.indexOf(TMVOCBIO_str);
                    }
                    else
                    {
                        for (int i = 0; i < PT_linesArrayList.size(); i++)
                        {
                            String tmp = (String) PT_linesArrayList.get(i);
                            if (tmp.lastIndexOf(tmp_ptline) >= 0)
                            {
                                ptline_index = i;
                                break;
                            }
                        }
                    }
                    if (ptline_index < 0) {
                        int houston_we_get_a_problem = 1;
                        break;
                    }
                    TMVOCBIO_str="";
                    int offset = 0;
                    for (int i = 0; i < ptline_index; i++) {

                        int tmp = (int) Cumulative_variable_count.get(i);
                        offset = offset + tmp;
                    }
                    int[] n_array = (int[]) n_arrayArrayList.get(ptline_index);
                    for (int i_b = 0; i_b < nxyz; i_b = i_b + 1) {
                        if (i_b == 0 && linea.lastIndexOf(Tough2Viewer.dataobj.get_BlockName(0)) > -1) {
                            //we do not read, we are already there
                        } else {
                            linea = (String) dis.readLine();
                        }

                        //Let's do a check on repeated rows? YES!!!
                        if (linea.length() < 3) {
                            while (linea.length() < 3) {
                                linea = (String) dis.readLine();
                            }
                        }
                        chiave = "ELEM";
                        trovato = linea.lastIndexOf(chiave);
                        if (trovato >= 0) {
                            linea = (String) dis.readLine();
                            linea = (String) dis.readLine();
                            if (linea.length() < 3) {
                                while (linea.length() < 3) {
                                    linea = (String) dis.readLine();
                                }
                            }
                        }
                        if (linea.contains("@@@@@@@@@@@")) {
                            String error = "Rows don't match number of Blocks C";
                            JOptionPane.showMessageDialog(null, error);
                            return readOK;
                        }
                        linea = linea.substring(endblock);

                        if (traduci(i_b, timestep, linea, n_array, offset) > 0) {
                            String error = "Variable. String.ToFloat conversion error of:";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            return readOK;
                        }
                        riga = riga + 1;
                    }
                    /////Now let's do a new search.
                    /////we do not know whether we will find Flow or Krel or DX1 etc.
                    /////in the CO2 version we may also have several flows....
                    /////anyway we are inside timestep=1.
                }

                chiave = "ELEM2";
                trovato = linea.lastIndexOf(chiave);

                if (trovato > 0 && firsttotaltimefound) {
                    String tmp_flow_line = linea;
                    linea = (String) dis.readLine();//2022-08-23
                    while (linea.length() < 3) {
                        linea = (String) dis.readLine();
                    }
                    int Flow_line_index = -1;
                    for (int i = 0; i < FLOW_linesArrayList.size(); i++) {
                        String tmp = (String) FLOW_linesArrayList.get(i);
                        if (tmp.lastIndexOf(tmp_flow_line) >= 0) {
                            Flow_line_index = i;
                            break;
                        }
                    }
                    if (Flow_line_index < 0) {
                        int houston_we_get_a_problem = 1;
                        break;
                    }
                    int offset = 0;
                    for (int i = 0; i < Flow_line_index; i++) {

                        int tmp = (int) Cumulative_Flow_count.get(i);
                        offset = offset + tmp;
                    }
                    int[] n_arrayFLOW = (int[]) n_arrayFLOWArrayList.get(Flow_line_index);
////////////////////////here I read the flows...
                    int skip_index = (int) skip_index_flowArrayList.get(Flow_line_index);
                    for (int ic = 0; ic < n_connections; ic++) {
                        linea = (String) dis.readLine();
                        while (linea.length() < 3) {
                            linea = (String) dis.readLine();
                        }
                        if (linea.contains("ELEM2")) {
                            //we must find the measurement units and skip blank lines
                            //2022-08-26
                            int line_good = 0;
                            while (line_good < 2) {
                                linea = (String) dis.readLine();
                                if (linea.length() > 3) {
                                    line_good++;
                                }
                            }

                        }
                        if (linea.contains("@@@@@@@@@@@")) {
                            //this is because there may be tables 
                            //with a number of connections lower than the number of connections,
                            //as in the case of T2Well-ewasg
                            break;
                        }

                        //if(traduciFLUX(ic,timestep,linea,n_arrayFLUX,ConnectionTable)>0)
                        if (traduciFLUX(ic, timestep, linea, n_arrayFLOW, ConnectionTable, offset, skip_index) > 0) {
                            String error = "Flow. String.ToFloat conversion error of:";
                            JOptionPane.showMessageDialog(null, error);
                            JOptionPane.showMessageDialog(null, linea);
                            return readOK;
                        }

                    }

                }

                if (Balla_reading_ok) {
                    chiave = "********** VOLUME- AND MASS-BALANCES";
                    trovato = linea.lastIndexOf(chiave);
                    if (trovato >= 0) {
                        ArrayList Balla_name = new ArrayList();
                        ArrayList Balla_Value = new ArrayList();
                        ArrayList Balla_UM = new ArrayList();
                        Double time = -1.0;
                        boolean reading_balla = true;
                        while (reading_balla) {
                            boolean todo = true;
                            linea = dis.readLine();
                            if (linea.length() > 1) {
                                int begin = linea.lastIndexOf("THE TIME IS");
                                int end = linea.lastIndexOf("SECONDS");
                                if (begin > 0 & end > 0) {
                                    String temptime = linea.substring(begin + "THE TIME IS".length(), end);
                                    try {
                                        time = Double.parseDouble(temptime);
                                    } catch (Exception e) {
                                        String error = "BALLA problem. Double.parseDouble error";
                                        JOptionPane.showMessageDialog(null, error);
                                        JOptionPane.showMessageDialog(null, temptime);
                                        Balla_reading_ok = false;
                                    }
                                    todo = false;
                                }
                                if (linea.contains(";") & todo) {
                                    String[] test = JoeStringUtils1.parseString(linea, ";");
                                    int number_of_numbers = test.length;
                                    for (int i = 0; i < number_of_numbers; i++) {
                                        //split the string again using the spaces
                                        //find the number
                                        //find the unit of measure
                                        String[] test1 = JoeStringUtils1.parseSpace(test[i]);
                                        Double value = -1.0;
                                        if (test1.length >= 2) {
                                            try {
                                                value = Double.parseDouble(test1[test1.length - 2]);
                                            } catch (Exception e) {
                                                String error = "BALLA problem. Double.parseDouble error";
                                                JOptionPane.showMessageDialog(null, error);
                                                JOptionPane.showMessageDialog(null, test1[test1.length - 2]);
                                                Balla_reading_ok = false;
                                            }
                                            String name = "";
                                            for (int k = 0; k < test1.length - 2; k++) {
                                                name = name + test1[k];
                                            }
                                            Balla_name.add(name);
                                            int trim = test1[test1.length - 1].lastIndexOf(";");
                                            if (trim > 0) {
                                                test1[test1.length - 1] = test1[test1.length - 1].substring(0, trim);
                                            }
                                            Balla_UM.add(test1[test1.length - 1]);
                                            Balla_Value.add(value);
                                            todo = false;
                                        }
                                    }
                                }
                                //check that there is no number even in lines without ";"
                                String[] test = JoeStringUtils1.parseString(linea, " ");
                                if (test.length > 3 & todo) {
                                    if (isDouble(test[test.length - 2])) {
                                        double value = Double.parseDouble(test[test.length - 2]);
                                        String name = "";
                                        for (int k = 0; k < test.length - 2; k++) {
                                            name = name + test[k];
                                        }
                                        Balla_name.add(name);
                                        Balla_UM.add(test[test.length - 1]);
                                        Balla_Value.add(value);
                                    }
                                }
                                if (linea.lastIndexOf("*****************************************************") > 0) {
                                    balla.add(time);
                                    balla.add(Balla_name);
                                    balla.add(Balla_Value);
                                    balla.add(Balla_UM);
                                    reading_balla = false;
                                }
                            }
                        }
                    }
                }
                //reading block with MAX. RES.
                //TO BE FIXED!!!!!!!!!!!!!!!1
//                if (linea.regionMatches(eleme_lenght + 1, "(", 0, 1)&&linea.regionMatches(eleme_lenght + 1+9, ")", 0, 1)) {
//                    int n1 = OneBlockSearch(linea.substring(1, eleme_lenght + 1));
//                    if (n1 >= 0) {
//                        dataArray[n1][timestep][number_of_variables - 3]++;
//                    }
//                }
                if (linea.lastIndexOf("EVOLVES") > 0) {
                    int start = linea.indexOf("*") + 1;
                    int n1 = OneBlockSearch(linea.substring(start, start + eleme_lenght));
                    if (n1 >= 0) {
                        dataArray[n1][timestep][number_of_variables - 2]++;
                    }
                }
                if (linea.lastIndexOf("DISAPP") > 0) {
                    int start = linea.indexOf("*") + 1;
                    int n1 = OneBlockSearch(linea.substring(start, start + eleme_lenght));
                    if (n1 >= 0) {
                        dataArray[n1][timestep][number_of_variables - 1]++;
                    }
                }
            }
            fis.close();
            bis.close();
            dis.close();
            variable_name_check();
            set_dataLoaded(true);
            set_voronoi(true);
            if (Tough2Viewer.tough2viewerGUI != null) { //null only without window (read regression test)
                Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
            }
            set_INIT_ROI();
            readOK = true;
        } catch (FileNotFoundException e) {
            //e.printStackTrace();
            String error = "File not found";
            JOptionPane.showMessageDialog(null, error);
        } catch (IOException e) {
            String error = "IOException";
            JOptionPane.showMessageDialog(null, error);
        }
        return readOK;
    }
    
   boolean readDataFileTec(File file, JProgressBar myProgressBar)
   {
        FileInputStream fis;
        InputStreamReader bis;
        BufferedReader dis;
        String linea;
        
        int n_var = 0;
        String Title;
        int previous_n_var=max(number_of_variables,0);
        if(previous_n_var>0)
        {
            TecDataLoaded=true;
        }
        ArrayList Tables=new ArrayList();
        ArrayList timesteps=new ArrayList();
        int timesteptotal = 0;
      
        try {
            fis = new FileInputStream(file);
            bis = new InputStreamReader(fis);
            dis = new BufferedReader(bis);
            linea = (String) dis.readLine();
            if (!linea.contains("Title")) {
                String error = "The file is not a valid TEC file";
                JOptionPane.showMessageDialog(null, error);
                return false;
            }
            myProgressBar.setValue(10);
            Title=linea.substring(linea.indexOf("\""),linea.lastIndexOf("\""));
            String[]variables=new String[1];
            while((linea = (String) dis.readLine())!=null)
            {
                if (linea.toUpperCase().contains("VARIABLES"))
                {
                    linea=linea.replace("\"", ";");
                    String[] variables_tmp=JoeStringUtils1.parseString(linea, ";");
                    n_var=variables_tmp.length/2;
                    variables=new String[n_var];
                    for(int i=0;i<n_var;i++)
                    {
                        variables[i]=variables_tmp[1+i*2];
                    }
                    if(TecDataLoaded)
                    {
                        
                        addVariableName(variables);
                        addVariableNameUM(variables);
                    }else
                    {
                        set_VariableNames(variables);
                        set_variables_UM(variables);
                    }
                    
                     
                }else
                {
                    //error
                }
                //Zone T= "0.00000000E+00 sec" I=     313 J=       1 K=       1 F=Point
                //linea = (String) dis.readLine();
                if(linea.contains("Zone"))
                {
                    String time_str=linea.substring(9,linea.indexOf("sec"));
                    double time=Double.parseDouble(time_str);
                    timesteps.add(time);
                    ArrayList table=new ArrayList();
                    for(int i=0;i<nxyz;i++)
                    {
                        linea=(String)dis.readLine();
                        table.add(linea);
                    }
                    Tables.add(table);
                }
                
            }
             myProgressBar.setValue(50);
            //ok all tables are stored.
            //now creeate arrays..
            timesteptotal=timesteps.size();
            double[][][] dataArray_tmp = new double[nxyz][timesteptotal][number_of_variables];
            if(TecDataLoaded)
            {
                //Storing previpus values...
                for (int i_b = 0; i_b < nxyz; i_b++) {
                    for (int i = 0; i < previous_n_var; i++)
                    {
                        for (int i_t = 0; i_t < timesteptotal; i_t++)
                        {
                            dataArray_tmp[i_b][i_t][i] = dataArray[i_b][i_t][i];
                        }
                    }
                }
            }
            else
            {
            
            }
            
            String[] AdditionalVariables = {"volume", "conne", "num_vertex", "num_faces", "noConv", "evolves", "disap."};
            
            String[] AdditionalVariablesUM = {"M^3", "number", "number", "number", "number", "number", "number"};
            if(!TecDataLoaded)        
            {
                addVariableName(AdditionalVariables);
                addVariableNameUM(AdditionalVariablesUM);
                dataArrayCreate(nxyz, timesteptotal);
                if (BlockVolume != null)
                {
                    for (int i = 0; i < nxyz; i++)
                    {
                        for (int i_t = 0; i_t < timesteptotal; i_t++)
                        {
                            //VOLUME
                            if (BlockVolume[i] < big_float) {
                                dataArray[i][i_t][number_of_variables - 7] = (float) BlockVolume[i];
                            } else {
                                dataArray[i][i_t][number_of_variables - 7] = big_float;
                            }
                            //CONNE
                            dataArray[i][i_t][number_of_variables - 6] = Block_n_conne[i];
                            //
                            if (ID_grid_type == 2) {
                                ArrayList singleBox = (ArrayList) VoroPPData.get(i);
                                int num_vertex = (Integer) singleBox.get(2);
                                int number_of_faces = (Integer) singleBox.get(3 + num_vertex);
    //                    Tough2Viewer.dataobj.set_dataArray(i,i_t,4, (float) num_vertex );
    //                    Tough2Viewer.dataobj.set_dataArray(i,i_t,5, (float) number_of_faces );
                                //NUM_VERTEX
                                dataArray[i][i_t][number_of_variables - 5] = num_vertex;
                                //NUM_FACES
                                dataArray[i][i_t][number_of_variables - 4] = number_of_faces;
                            } else {
                                //NUM_VERTEX
                                dataArray[i][i_t][number_of_variables - 5] = 8;
                                //NUM_FACES
                                dataArray[i][i_t][number_of_variables - 4] = 6;
                            }
                        }
                    }
                }
            }else
            {
                dataArrayCreate(nxyz, timesteptotal);
            }
            //now we get back the previous values...
            if(TecDataLoaded)
            {
                //Storing previpus values...
                for (int i_b = 0; i_b < nxyz; i_b++) {
                    for (int i = 0; i < previous_n_var; i++)
                    {
                        for (int i_t = 0; i_t < timesteptotal; i_t++)
                        {
                            dataArray[i_b][i_t][i]=dataArray_tmp[i_b][i_t][i];
                        }
                    }
                }
            }
            
            for(int i=0;i<Tables.size();i++)
            {
                double time_tmp=(double)timesteps.get(i);
                set_Times(i,(float)time_tmp );
                ArrayList i_table=(ArrayList)Tables.get(i);
                for(int j=0;j<nxyz;j++)
                {
                    String line=(String)i_table.get(j);
                    String[] variables_str=JoeStringUtils1.parseSpace(line);
                    for(int k=0;k<n_var;k++)
                    {
                        double val=Double.parseDouble(variables_str[k]);
                        //set_dataArray(j, i, k, val);
                        dataArray[j][i][k+previous_n_var]=val;
                    }
                }
            }
            
//            for (int i_b = 0; i_b < nxyz; i_b++) {
//                for (int i = 0; i < number_of_variables; i++) {
//                    for (int i_t = 0; i_t < timesteptotal; i_t++) {
//                        dataArray[i_b][i_t][i] = dataArray_tmp[i_b][i_t][i];
//                    }
//                }
//            }
            
            
            int debughere=1;
        } catch (FileNotFoundException e) {
            String error = "FileNotFoundException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        } catch (IOException e) {
            String error = "IOException...";
            JOptionPane.showMessageDialog(null, error);
            return false;
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        TecDataLoaded=true;
        if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D != null)
        {
            String[] var_name = Tough2Viewer.dataobj.getVariableName();
            Tough2Viewer.tough2viewerGUI.VoronoiModel3D.chooseVariable.setModel(new javax.swing.DefaultComboBoxModel(var_name));
        }
        if (Tough2Viewer.tough2viewerGUI.INCON_Generator_frm != null)
        {
            Tough2Viewer.tough2viewerGUI.INCON_Generator_frm.update_variable_combobox();
        }
        myProgressBar.setValue(100);
       
       
       return true;
   }
    
    
    
    /**
     * BOAST: flow vectors at the centre of the blocks (mean of the velocities of the faces, see BoastFlow) from the .FLO file with the
     * same name as the output file (CASE_UNIBO.OUT: CASE_UNIBO.FLO), written by BOAST3_UNIBO.EXE. Six variables: pore velocity and Darcy
     * velocity of oil, water and free gas, in ft/D. Every time of the output file takes the closest time of the .FLO file.
     * Without the file (or with the old format) the flow vectors are not available.
     */
    void loadBoastFlow(File out) {
        FluxFound = false;
        try {
            String n = out.getName();
            int dot = n.lastIndexOf('.');
            String base = dot > 0 ? n.substring(0, dot) : n;
            File flo = null;
            for (String ext : new String[]{".FLO", ".flo", ".Flo"}) {
                File c = new File(out.getAbsoluteFile().getParentFile(), base + ext);
                if (c.isFile()) {
                    flo = c;
                    break;
                }
            }
            if (flo == null) {
                Tough2Viewer.toLogFile("BOAST flow vectors: no " + base + ".FLO next to the output file.");
                return;
            }
            BoastFlow bf = BoastFlow.read(flo, nx, ny, nz);
            int nv = BoastFlow.NAMES.length;
            VectorDataArray = new float[nxyz][TimeSteps][nv * 3];
            VectorModuleStatistics = new float[nv];
            for (int t = 0; t < TimeSteps; t++) {
                float[] vec = bf.vectors.get(bf.closestTime(get_Times(t)));
                for (int b = 0; b < nxyz; b++) {
                    for (int k = 0; k < nv * 3; k++) {
                        VectorDataArray[b][t][k] = vec[b * nv * 3 + k];
                    }
                    for (int v = 0; v < nv; v++) {
                        double x = VectorDataArray[b][t][v * 3], y = VectorDataArray[b][t][v * 3 + 1], z = VectorDataArray[b][t][v * 3 + 2];
                        VectorModuleStatistics[v] = (float) Math.max(Math.sqrt(x * x + y * y + z * z), (double) VectorModuleStatistics[v]);
                    }
                }
            }
            String[] um = new String[nv];
            java.util.Arrays.fill(um, "ft/D");
            set_variables_FLOW(BoastFlow.NAMES);
            set_variables_UMFLOW(um);
            FlowOrVel = new int[nv];//all velocities
            FluxFound = true;
            Tough2Viewer.toLogFile("BOAST flow vectors from " + flo.getName() + ": " + bf.times.size() + " times, " + nv + " variables.");
        } catch (IOException | RuntimeException ex) {
            FluxFound = false;
            Tough2Viewer.toLogFile("BOAST flow vectors not available: " + ex.getMessage());
        }
    }

    boolean readDataFile_boast(File file, final JProgressBar myProgressBar) {
        if (boastInput == null || nxyz == 0) {
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    JOptionPane.showMessageDialog(null, "Open the BOAST input file (.SIM) first, then the output file (.OUT).",
                            "TOUGH2Viewer - BOAST output file", JOptionPane.WARNING_MESSAGE);
                }
            });
            return false;
        }
        BoastOutput.Result res;
        try {
            res = BoastOutput.read(file, nx, ny, nz, new BoastOutput.Progress() {
                public void update(final int percent) {
                    javax.swing.SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            myProgressBar.setValue(Math.min(80, percent * 8 / 10));
                        }
                    });
                }
            });
        } catch (IOException e) {
            final String msg = "The BOAST output file could not be read.\n" + e.getMessage();
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    JOptionPane.showMessageDialog(null, msg, "TOUGH2Viewer - BOAST output file", JOptionPane.ERROR_MESSAGE);
                }
            });
            Tough2ViewerPRJ.ErrorReporter.report(e);
            return false;
        }
        if (res.times.length == 0) {
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    JOptionPane.showMessageDialog(null,
                            "No maps (pressure, saturations, ...) were found in this file.\n"
                            + "Check that it is the BOAST output file (.OUT) of the model that is loaded,\n"
                            + "and that the maps were requested in the input file (IPmap, ISOmap, ...).",
                            "TOUGH2Viewer - BOAST output file", JOptionPane.WARNING_MESSAGE);
                }
            });
            return false;
        }
        int nOut = res.names.length;
        int nStatic = BOAST_STATIC_NAMES.length;
        int n_var = nOut + nStatic;
        String[] VariableNames = new String[n_var];
        String[] UMString = new String[n_var];
        for (int v = 0; v < nOut; v++) {
            VariableNames[v] = res.names[v];
            UMString[v] = res.units[v];
        }
        for (int v = 0; v < nStatic; v++) {
            VariableNames[nOut + v] = BOAST_STATIC_NAMES[v];
            UMString[nOut + v] = BOAST_STATIC_UM[v];
        }
        myProgressBar.setValue(85);
        set_number_of_variables(n_var);
        int nt = res.times.length;
        dataArrayCreate(nxyz, nt);
        for (int t = 0; t < nt; t++) {
            Tough2Viewer.dataobj.set_Times(t, res.times[t]);
        }
        for (int t = 0; t < nt; t++) {
            for (int v = 0; v < nOut; v++) {
                float[] a = res.values[t][v];
                for (int b = 0; b < nxyz; b++) {
                    set_dataArray(b, t, v, a[b]);
                }
            }
            for (int v = 0; v < nStatic; v++) {
                for (int b = 0; b < nxyz; b++) {
                    set_dataArray(b, t, nOut + v, boastStaticValue(v, b));
                }
            }
        }
        set_VariableNames(VariableNames);
        set_variables_UM(UMString);
        Tough2Viewer.dataobj.time_UM = " days";
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.set_voronoi(true);
        loadBoastFlow(file);//flow vectors from the .FLO file next to the output file, if there is one (enables the 3D flow vectors)
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        boastOutputFile = file;
        myProgressBar.setValue(100);
        if (res.skippedMaps > 0) {
            final String msg = res.skippedMaps + " map(s) of the output file could not be read completely and were skipped.";
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    JOptionPane.showMessageDialog(null, msg, "TOUGH2Viewer - BOAST output file", JOptionPane.WARNING_MESSAGE);
                }
            });
        }
        return true;
    }

    private boolean isDouble(String input) {
        try {
            Double.parseDouble(input);
            return true;
        } catch (Exception e) {
            return false;
        }

    }
    boolean detect_intersection(int i_block, int i_surface)
    {
        ArrayList triangles=new ArrayList();
        PLYParser mySurface_PLY=null;
        GraphData mySurface_GRD=null;
        SurfaceData S = (SurfaceData) Surfaces_Data.get(i_surface);
        
        if (S.get_type() == 0) {
            mySurface_GRD=S.get_GraphData();
            double[][] data = mySurface_GRD.getData();
            int nyy = mySurface_GRD.getRows();
            int nxx = mySurface_GRD.getCols();
            double dx = (float) ((mySurface_GRD.get_X_Max() - mySurface_GRD.get_X_Min()) / (double) (nxx - 1));
            double dy = (float) ((mySurface_GRD.get_Y_Max() - mySurface_GRD.get_Y_Min()) / (double) (nyy - 1));
            int ii,jj;
            double Xi,Yj,Z;
            for (int j = 0; j < nyy - 1; j++)
            {
                for (int i = 0; i < nxx - 1; i++)
                {

                    ii = i + 1;
                    jj = j + 1;
       
                if (data[j][i] > -1.0e20 && data[j][ii] > -1.0e20 && data[jj][ii] > -1.0e20 && data[jj][i] > -1.0e20)
                {

                    Xi = (double) i * dx;
                    Yj =  (double) j * dy;
                    Z =  (double) data[j][i];
                    Vector3d P1 = new Vector3d(Xi, Yj, Z);

                    Xi = (double) ii * dx;
                    Yj =  + (double) j * dy;
                    Z =  + (double) data[j][ii] ;

                    Vector3d P2 = new Vector3d(Xi, Yj, Z);
                    Xi =  (double) ii * dx;
                    Yj =  (double) jj * dy;
                    Z =  (double) data[jj][ii] ;
                    Vector3d P3 = new Vector3d(Xi, Yj, Z);

                    Xi = (double) i * dx;
                    Yj =  (double) jj * dy;
                    Z =  (double) data[jj][i] ;
                    Vector3d P4 = new Vector3d(Xi, Yj, Z);
                    Vector3d[] verts = new Vector3d[3];
                    verts[0]=P1;
                    verts[1]=P2;
                    verts[2]=P3;
                    triangles.add(verts);
                    verts[0]=P1;
                    verts[1]=P3;
                    verts[2]=P4;
                    triangles.add(verts);
                    }

                }
            }        
    
            
        } else if (S.get_type() == 1) {
            mySurface_PLY=S.get_PLYParser();
            List ply_coord_vector3D = mySurface_PLY.getVertices();
            int n_vertex_of_ply = ply_coord_vector3D.size();
            Vector3d[] vertex3d = new Vector3d[n_vertex_of_ply];
            for (int i = 0; i < n_vertex_of_ply; i++) {
                Vector3D tmp = (Vector3D) ply_coord_vector3D.get(i);
                vertex3d[i] = new Vector3d(tmp.getX(), tmp.getY(), tmp.getZ());
            }
            List ply_face_indices = mySurface_PLY.getFaces();
            int n_of_faces = ply_face_indices.size();
            for (int i = 0; i < n_of_faces; i++) {
                int[] tmp = (int[]) ply_face_indices.get(i);
                if (tmp.length != 3) {
                    //warning, we handle just triangulate faces
                }
                Vector3d[] verts = new Vector3d[3];
                for (int j = 0; j < tmp.length; j++) {
                    verts[j] = vertex3d[tmp[j]];
                }
                triangles.add(verts);
            }
        }
        
        
        ArrayList singleBox = (ArrayList) Tough2Viewer.dataobj.VoroPPData.get(i_block);
        int id_label = (int) singleBox.get(0);
        double[] centerD = (double[]) singleBox.get(1);//POS=1
        
        int num_vertex = (Integer) singleBox.get(2);
        Vector3d[] vertex = new Vector3d[num_vertex];
        for (int i = 0; i < num_vertex; i++) {
            double[] v = (double[]) singleBox.get(3 + i);
            vertex[i] = new Vector3d(v[0], v[1], v[2]);
        }
        int number_of_faces = (Integer) singleBox.get(3 + num_vertex);
        for (int i = 0; i < number_of_faces; i++) {
            int[] indexs = (int[]) singleBox.get(4 + num_vertex + i);
            //now I know how many vertices this face has:
            int n_vertex_of_face = indexs.length;
            for(int k=0;k<n_vertex_of_face-1;k++)
            {
                Point3d P0=new Point3d(vertex[indexs[k]].x+centerD[0],vertex[indexs[k]].y+centerD[1],vertex[indexs[k]].z+centerD[2]);
                Point3d P1=new Point3d(vertex[indexs[k+1]].x+centerD[0],vertex[indexs[k+1]].y+centerD[1],vertex[indexs[k+1]].z+centerD[2]);
                //ok. Now we will try to intersect this segment with all triangles...
                //it is not an efficient method because every time I reload the surface... it should be put somewhere else...
                for (int i_t=0;i_t<triangles.size();i_t++)
                {
                    Point3d I=new Point3d(0.0,0.0,0.0);
                    Vector3d N=new Vector3d(0.0,0.0,0.0);
                    Vector3d T[]=(Vector3d[])triangles.get(i_t);
                    if(i_t==0&&k==2&&i==2)
                    {
                        int bbb=0;
                    }
                    if(intersect3D_RayTriangle(P1,P0, T, I, N)>0)
                    {
                        return true;
                    }
                }
                
            }
        }
        return false;
    }
int intersect3D_RayTriangle(Point3d P1, Point3d P0, Vector3d T[], Point3d I, Vector3d N)
{
    Vector3d    u, v, n;              // triangle vectors
    Vector3d    dir, w0, w, d1;           // ray vectors
    double     r, a, b;              // params to calc ray-plane intersect

                                     // get triangle edge vectors and plane normal
                                     /*u = T.V1 - T.V0;
                                     v = T.V2 - T.V0;*/
    u=new Vector3d(T[1].x-T[0].x,T[1].y-T[0].y,T[1].z-T[0].z);
    v=new Vector3d(T[2].x-T[0].x,T[2].y-T[0].y,T[2].z-T[0].z);
    n=new Vector3d(0.0,0.0,0.0);
     
//    u = Difference(T.V1, T.V0);    ->>>>>>>>C++ code
//    v = Difference(T.V2, T.V0);
    // n = u * v;              // cross product
    //n = crossP(u, v);
    Vector3d i_v=new Vector3d(1.0,0.0,0.0);
    Vector3d j_v=new Vector3d(0.0,1.0,0.0);
    Vector3d k_v=new Vector3d(0.0,0.0,0.0);
    k_v.cross(i_v,j_v);
    
    n.cross( u,v);
    if (n.x == 0.0&& n.y == 0.0&&n.z == 0.0)             // triangle is degenerate
        return -1;                  // do not deal with this case
    
    //(*N) = NormalizeV(n);
    //n.normalize();
    N=n;
    //N.normalize();
    //N->x=n.x;
    //N->y=n.y;
    //N->z=n.z;

    //dir = R.P1 - R.P0;              // ray direction vector
    dir = new Vector3d(P1.x-P0.x,P1.y-P0.y,P1.z-P0.z);
    //w0 = R.P0 - T.V0;
    //w0 = Difference(R.P0, T.V0);
    w0= new Vector3d(P0.x-T[0].x,P0.y-T[0].y,P0.z-T[0].z);
    
    //a = -dot(n, w0);
    //b = dot(n, dir);
    
    a = -n.dot(w0);
    b = n.dot(dir);
    
    if (Math.abs(b) < 1.0e-8)
    {     // ray is  parallel to triangle plane
        if (a == 0)
        {
            if(isPointInTriangle(T,P0)||isPointInTriangle(T,P1))
            {
                return 2;// ray lies in triangle plane and one of the 2 points is inside the triangle
            }
            else
            {
                return 0;
            }
        }    
        else
        {
            return 0; // ray disjoint from plane
        }              
    }

    // get intersect point of ray with triangle plane
    r = a / b;
    if (r < 0.0)                    // ray goes away from triangle
        return 0;                   // => no intersect
                                    // for a segment, also test if (r > 1.0) => no intersect

                                    //*I = R.P0 + r * dir;            // intersect point of ray and plane
//    Point temp = SumPoint(R.P0, ScalarVector(r, dir));
//    I->x = temp.x;
//    I->y = temp.y;
//    I->z = temp.z;
//  
    I=new Point3d(P0.x+r*dir.x,P0.y+r*dir.y,P0.z+r*dir.z);
    
    // is I inside T?
    double    uu, uv, vv, wu, wv, D;
//    uu = dot(u, u);
//    uv = dot(u, v);
//    vv = dot(v, v);
    uu=u.dot(u);
    uv=u.dot(v);
    vv=v.dot(v);
    //w = *I - T.V0;
    //w = Difference(*I, T.V0);
    w=new Vector3d(I.x-T[0].x,I.y-T[0].y,I.z-T[0].z);
   
    
    //wu = dot(w, u);
    wu=w.dot(u);
    
    //wv = dot(w, v);
    wv=w.dot(v);
    D = uv * uv - uu * vv;

    // get and test parametric coords
    double s, t;
    s = (uv * wv - vv * wu) / D;
    if (s < 0.0 || s > 1.0)         // I is outside T
        return 0;
    t = (uv * wu - uu * wv) / D;
    if (t < 0.0 || (s + t) > 1.0)  // I is outside T
        return 0;
    //warning: the ray is in the triangle, but is in the segme?
    //d1 = Difference(*I, R.P0);
    d1=new Vector3d(I.x-P0.x,I.y-P0.y,I.z-P0.z);
    
    double s1;
    double testx = dir.x;
    double testy = dir.y;
    double testz = dir.z;
    
    if (Math.abs(testx)>1.0e-08) {
        s1 = d1.x / testx;
    }
    else if (Math.abs(testy)>1.0e-08)
    {
        s1 = d1.y / testy;
    }
    else
    {
        s1 = d1.z / testz;
    }
    if (s1 < 0.0 || s1 > 1.0)         // I is outside R
        return 0;
    return 1;                       // I is in T
}
boolean isPointInTriangle(Vector3d T[],Point3d P)
{
    Vector3d v0 = new Vector3d();
    Vector3d v1 = new Vector3d();
    Vector3d v2 = new Vector3d();
    v0.sub(T[2],T[0]);
    v1.sub(T[1],T[0]);
    v2.sub(P,T[0]);
    double dot00 = v0.dot(v0);
    double dot01 = v0.dot(v1);
    double dot02 = v0.dot(v2);
    double dot11 = v1.dot(v1);
    double dot12 = v1.dot(v2);
    double denom = dot00 * dot11 - dot01 * dot01;
    if (denom == 0) return false; // Avoid division by zero

    double u = (dot11 * dot02 - dot01 * dot12) / denom;
    double v = (dot00 * dot12 - dot01 * dot02) / denom;

        // Check whether the point is inside the triangle (0 <= u, v <= 1 and u + v <= 1)
    return (u >= 0) && (v >= 0) && (u + v <= 1);
}   
int intersect3D_RayTriangle2(Point3d P1, Point3d P0, Vector3d T[], Point3d I, Vector3d N)
{
    //https://en.wikipedia.org/wiki/M%C3%B6ller%E2%80%93Trumbore_intersection_algorithm
    double EPSILON = 0.0000001;
    Vector3d    edge1=new Vector3d();
    Vector3d    edge2=new Vector3d();
    Vector3d    h=new Vector3d();
    Vector3d    s=new Vector3d();
    Vector3d    q=new Vector3d();
    Vector3d rayVector=new Vector3d();
    rayVector.sub(P1,P0);
    double     a, f, u,v; 
    // params to calc ray-plane intersect
    edge1.sub(T[1], T[0]);
    edge2.sub(T[2], T[0]);
    h.cross(rayVector, edge2);
        a = edge1.dot(h);
        if (a > -EPSILON && a < EPSILON) {
            return 0;    // This ray is parallel to this triangle.
        }
                                     // get triangle edge vectors and plane normal
                                     /*u = T.V1 - T.V0;
                                     v = T.V2 - T.V0;*/
        f = 1.0 / a;
        s.sub(P0, T[0]);
        u = f * (s.dot(h));

        if (u < 0.0 || u > 1.0) {
            return 0;
        }

        q.cross(s, edge1);
        v = f * rayVector.dot(q);

        if (v < 0.0 || u + v > 1.0) {
            return 0;
        }

        // At this stage we can compute t to find out where the intersection point is on the line.
        double t = f * edge2.dot(q);
        if (t > EPSILON) // ray intersection
        {
            I.set(0.0, 0.0, 0.0);
            I.scaleAdd(t, rayVector, P0);
            return 1;
        } else // This means that there is a line intersection but not a ray intersection.
        {
            return 0;
        }         
}
        
    
    
    
    
    
    
    
    
    private int OneBlockSearch(String blockname) {
        if (blockname_ordered == false) {
            create_BlockNames_ordered();
        }
        int n = -1;
        int start = 0;
        int end = nxyz;
        int midle;
        boolean continue_search = true;
        while (continue_search) {
            midle = (int) ((start + end) / 2);
            if (BlockNames_ordered[midle].compareTo(blockname) == 0) {
                return Indexs[midle];
            }
            if (midle == start || midle == end) {
                continue_search = false;
            }
            if (BlockNames_ordered[midle].compareTo(blockname) > 0) {
                end = midle;
            } else {
                start = midle;
            }

        }

        return n;
    }

    private boolean TwoBlockSearch_bisect(String blockname1, String blockname2, int[] n) {
        boolean ok = false;
        n[0] = OneBlockSearch(blockname1);
        n[1] = OneBlockSearch(blockname2);
        if (n[0] >= 0 & n[1] >= 0) {
            ok = true;
        }
        return ok;
    }

    private void create_BlockNames_ordered() {
        if (blockname_ordered == false) {
            //for the moment it does this.
            //ok=TwoBlockSearch_BruteForce(blockname1,blockname2,n);
            //now instead I make it copy the vector, sort it and then do
            //the search on this
            BlockNames_ordered = new String[nxyz];
            System.arraycopy(BlockNames, 0, BlockNames_ordered, 0, java.lang.reflect.Array.getLength(BlockNames));
            Indexs = new int[nxyz];
            for (int i = 0; i < nxyz; i++) {
                Indexs[i] = i;
            }
            //12-06-18-sorting
            Date x = new Date();
            long start = x.getTime();
            //Quicksort.myquicksort(BlockNames_ordered,Indexs);
            //Quicksort.quicksort(BlockNames_ordered, Indexs);//[14-07-01 stebond to avoid stack overflow]
            //QuickSortNonRec.Quick(BlockNames_ordered,0, nxyz-1,Indexs);
            optimizedBubbleSort(BlockNames_ordered,Indexs);
            Date x2 = new Date();
            long stop = x2.getTime();
            long duration = stop - start;
            System.out.println("Elapsed quicksort time:");
            System.out.println(duration);
            blockname_ordered = true;
        }
    }
       void optimizedBubbleSort(String myArray[],int index_i[]) {
       String temp;
       boolean swapped;
       int temp_int; 
       for (int i = 0; i < myArray.length - 1; i++) {
           
           swapped = false;
           for (int j = 0; j < myArray.length - i - 1; j++) {
               
               if(myArray[j].compareTo(myArray[j + 1])>0)
               {
                   
                   temp = myArray[j];
                   myArray[j] = myArray[j + 1];
                   myArray[j + 1] = temp;
                   temp_int=index_i[j];
                   index_i[j] = index_i[j + 1];
                   index_i[j + 1] = temp_int;
                   swapped = true;

               }
           }  
           
           if (swapped == false) {

               break;

           }
       }
       //System.out.println("steps quantity, optimized = " + counter);
       
   }

    private boolean TwoBlockSearch(String blockname1, String blockname2, int[] n) {
        boolean ok;
        if (blockname_ordered) {
            ok = TwoBlockSearch_bisect(blockname1, blockname2, n);

        } else {
            //for the moment it does this.
            //ok=TwoBlockSearch_BruteForce(blockname1,blockname2,n);
            //now instead I make it copy the vector, sort it and then do
            //the search on this
            BlockNames_ordered = new String[nxyz];
            System.arraycopy(BlockNames, 0, BlockNames_ordered, 0, java.lang.reflect.Array.getLength(BlockNames));
            Indexs = new int[nxyz];
            for (int i = 0; i < nxyz; i++) {
                Indexs[i] = i;
            }
            //12-06-18-sorting
            Date x = new Date();
            long start = x.getTime();
            //Quicksort.myquicksort(BlockNames_ordered,Indexs);
            //Quicksort.quicksort(BlockNames_ordered, Indexs);//[14-07-01 stebond to avoid stack overflow]
            //QuickSortNonRec.Quick(BlockNames_ordered,0, nxyz-1,Indexs);
            optimizedBubbleSort(BlockNames_ordered,Indexs);
            Date x2 = new Date();
            long stop = x2.getTime();
            long duration = stop - start;
            System.out.println("Elapsed quicksort time:");
            System.out.println(duration);

            ok = TwoBlockSearch_bisect(blockname1, blockname2, n);
            blockname_ordered = true;
        }
        return ok;

    }

    private boolean TwoBlockSearch_BruteForce(String blockname1, String blockname2, int[] n) {
        boolean ok = false;
        int controllo = 0;
        for (int i = 0; i < nxyz; i++) {

            if (BlockNames[i].equals(blockname1)) {
                n[0] = i;
                controllo++;
                if (controllo > 1) {
                    ok = true;
                    break;
                }
            }
            if (BlockNames[i].equals(blockname2)) {
                n[1] = i;
                controllo++;
                if (controllo > 1) {
                    ok = true;
                    break;
                }
            }
        }
        return ok;
    }

    private int traduciFLUX(int blockIndex, int timestep, String linea1, int[] n, int[][] conne, int offset, int skip_index) {
        String sottostringa;
        set_ConnectionBlocks(blockIndex, conne[blockIndex][0], conne[blockIndex][1]);
        for (int i = 5 - skip_index; i < n.length - 1; i++) {
            if (n[i] >= linea1.length()) {
                continue;//line shorter than the columns of the table: the value stays 0
            }
            sottostringa = linea1.substring(n[i], Math.min(n[i + 1], linea1.length()));
            float value = -1;
            try {
                value = Float.parseFloat(sottostringa);
            } catch (Exception es) {
                if (sottostringa.contains("-")) {
                    value = -1;
                } else {
                    String a = es.toString();
                    return i;
                }
            }
            set_dataFluxArray(blockIndex, timestep - 1, i - (5 - skip_index) + offset, value);
        }
        return -1;
    }

    private int traduci(int blockIndex, int timestep, String linea1, int[] n, int offset) {
        int ok = -1;
        String sottostringa;
        int linea1lenght=linea1.length();
        for (int i = 1; i < n.length - 1; i++) {
            sottostringa = linea1.substring(n[i], min(linea1lenght,n[i + 1]));
            float value = -1;
            if (sottostringa.contains("***")) {
                value = -1;
            } else {
                try {
                    value = Float.parseFloat(sottostringa);
                } catch (Exception es) {
                    if (sottostringa.contains("-")) {
                        value = -1;
                    } else {
                        String a = es.toString();
                        return i;
                    }

                }
            }

            Tough2Viewer.dataobj.set_dataArray(blockIndex, timestep - 1, i - 1 + offset, value);
        }
        return ok;
    }

    private int traduciKper(int blockIndex, int timestep, String linea1, int[] n, int offset) {
        String sottostringa;
        for (int i = 1; i < n.length - 1; i++) {

            sottostringa = linea1.substring(n[i], n[i + 1]);
            int len = sottostringa.length();
            if (sottostringa.substring(len - 4, len - 3).contains("-")) {
                String temp = sottostringa.substring(0, len - 4) + "E" + sottostringa.substring(len - 4);
                sottostringa = temp;
            }
            float value = -1;;
            try {
                value = Float.parseFloat(sottostringa);
            } catch (Exception es) {

                if (sottostringa.contains("-")) {
                    value = -1;
                } else {
                    String a = es.toString();
                    return i;
                }

            }
            Tough2Viewer.dataobj.set_dataArray(blockIndex, timestep - 1, offset + i - 1, Float.parseFloat(sottostringa));
        }
        return -1;
    }

    boolean read_IN_file() {
        if (xoyoloaded == false) {
            String linea;
            File fileIn = new File(InFileName);
            FileInputStream fisIn;
            BufferedInputStream bisIn;
            DataInputStream disIn;
            try {

                fisIn = new FileInputStream(fileIn);
                bisIn = new BufferedInputStream(fisIn);
                disIn = new DataInputStream(bisIn);
                int inizio = 0;
                int fine = 0;
                String chiave;
                int start = 1;
                boolean locat = false;
                while (locat == false) {
                    linea = (String) disIn.readLine();//this is the first line
                    linea = linea.toUpperCase();
                    String chiave1 = "LOCAT";
                    int trovato = linea.lastIndexOf(chiave1);
                    if (trovato >= 0) {
                        locat = true;
                    }
                    chiave1 = "ELEME";
                    if (linea.lastIndexOf(chiave1) >= 0) {
                        return read_MESH_file(fileIn, 1, 0);
                    }

                }
                int[] rxyzbs = new int[6];

                boolean end_IN_file = true;
                ArrayList totalLines = new ArrayList();
                while (end_IN_file) {
                    linea = (String) disIn.readLine();
                    if (linea.length() < 5) {
                        end_IN_file = false;
                    } else {
                        totalLines.add(linea);
                    }
                }
                //
                nxyz = totalLines.size();
                XoYoZoArrayCreate(nxyz);
                dimZArrayCreate(nxyz);
                BlockNamesArrayCreate(nxyz);
                RockTypeArrayCreate(nxyz);
                voronoiGeometryBox = new ArrayList[nxyz];
                //here we check whether the IN file version is the old or the new one
                ArrayList lineaALTEMP = mylineAL((String) totalLines.get(0));
                if (lineaALTEMP.size() <= 7) {
                    //oldformat
                    rxyzbs[0] = 2;//rcktype
                    rxyzbs[1] = 3;//x
                    rxyzbs[2] = 4;//y
                    rxyzbs[3] = 5;//z
                    rxyzbs[4] = 6;//Thickness
                    rxyzbs[5] = 0;//blockname
                } else {
                    rxyzbs[0] = 3;//rcktype
                    rxyzbs[1] = 4;//x
                    rxyzbs[2] = 5;//y
                    rxyzbs[3] = 6;//z
                    rxyzbs[4] = 7;//Thickness
                    rxyzbs[5] = 1;//blockname
                }
                String sottostringaTEMP = lineaALTEMP.get(rxyzbs[3]).toString();
                float value1TEMP = Float.parseFloat(sottostringaTEMP);
                zmin = (float) value1TEMP;
                zmax = (float) value1TEMP;
                for (int i1 = 0; i1 < totalLines.size(); i1++) {
                    voronoiGeometryBox[i1] = new ArrayList();
                    ArrayList lineaAL = mylineAL((String) totalLines.get(i1));
                    String sottostringa;
                    //rocktype??
                    sottostringa = lineaAL.get(rxyzbs[0]).toString();
                    set_rock_type(sottostringa, i1);
                    //Fourth value
                    sottostringa = lineaAL.get(rxyzbs[1]).toString();
                    Float value1 = Float.parseFloat(sottostringa);
                    //Fifth value
                    sottostringa = lineaAL.get(rxyzbs[2]).toString();
                    Float value2 = Float.parseFloat(sottostringa);
                    Point2d punto = new Point2d(value1, value2);
                    voronoiGeometryBox[i1].add(punto);
                    sottostringa = lineaAL.get(rxyzbs[3]).toString();
                    value1 = Float.parseFloat(sottostringa);
                    zmin = min(zmin, (float) value1);
                    zmax = max(zmax, (float) value1);
                    Zo[i1] = value1;
                    sottostringa = lineaAL.get(rxyzbs[4]).toString();
                    value1 = Float.parseFloat(sottostringa);
                    DimBlockZ_Bottom[i1] = value1;
                    sottostringa = lineaAL.get(rxyzbs[5]).toString();
                    if (sottostringa.length() < 5) {
                        for (int i = sottostringa.length(); i < 5; i++) {
                            sottostringa = sottostringa + " ";
                        }
                    }
                    BlockNames[i1] = sottostringa;
//                if(i1>0)
//                {
//                    if(BlockNames[i1].compareTo(BlockNames[i1-1])<0)
//                        {
//                            blocknameIsAlphabeticalOrdered=false;
//                        }
//                }
                }
                //bound
                boolean mybound = false;
                while (mybound == false) {
                    linea = (String) disIn.readLine();
                    if (linea.contains("bound")) {
                        mybound = true;
                    }
                }
                float v1, v2;
                linea = (String) disIn.readLine();//first edge
                ArrayList lineaAL = mylineAL(linea);
                String sottostringa = lineaAL.get(0).toString();
                xmin = Float.parseFloat(sottostringa);
                sottostringa = lineaAL.get(1).toString();
                ymin = Float.parseFloat(sottostringa);
                xmax = xmin;
                ymax = ymin;
                linea = (String) disIn.readLine();//second edge
                lineaAL = mylineAL(linea);
                sottostringa = lineaAL.get(0).toString();
                v1 = Float.parseFloat(sottostringa);
                sottostringa = lineaAL.get(1).toString();
                v2 = Float.parseFloat(sottostringa);
                xmin = min(xmin, v1);
                ymin = min(ymin, v2);
                xmax = max(xmax, v1);
                ymax = max(ymax, v2);
                linea = (String) disIn.readLine();//third edge
                lineaAL = mylineAL(linea);
                sottostringa = lineaAL.get(0).toString();
                v1 = Float.parseFloat(sottostringa);
                sottostringa = lineaAL.get(1).toString();
                v2 = Float.parseFloat(sottostringa);
                xmin = min(xmin, v1);
                ymin = min(ymin, v2);
                xmax = max(xmax, v1);
                ymax = max(ymax, v2);
                linea = (String) disIn.readLine();//third edge
                lineaAL = mylineAL(linea);
                sottostringa = lineaAL.get(0).toString();
                v1 = Float.parseFloat(sottostringa);
                sottostringa = lineaAL.get(1).toString();
                v2 = Float.parseFloat(sottostringa);
                xmin = min(xmin, v1);
                ymin = min(ymin, v2);
                xmax = max(xmax, v1);
                ymax = max(ymax, v2);
                Tough2Viewer.tough2viewerGUI.UpdateFileInformation();

                set_INIT_ROI();
            } catch (IOException e) {
                String error = "Warning: File IOException";
                JOptionPane.showMessageDialog(null, error);
                error = e.toString();
                JOptionPane.showMessageDialog(null, error);
                return false;
            }

            for (int i1 = 0; i1 < nxyz; i1++) {

                Point2d temp = (Point2d) voronoiGeometryBox[i1].get(0);
                set_Xo((float) temp.x, i1);
                set_Yo((float) temp.y, i1);

            }

            xoyoloaded = true;
            initializeRockType();

        }//end of the end if'

        return true;
    }

    void initializeRockType() {
        ArrayList temp = new ArrayList();
        int nr = rocksnames.size();
        for (int i = 0; i < nr; i++) {
            temp.add(rocksnames.get(i));
        }
        Collections.sort(temp);
        int[] conversione = new int[nr];
        for (int i = 0; i < nr; i++) {
            for (int j = 0; j < nr; j++) {
                if (rocksnames.get(i).equals(temp.get(j))) {
                    conversione[i] = j;
                }
            }
        }
        for (int i = 0; i < nxyz; i++) {
            RockType[i] = conversione[RockType[i]];
        }

        boolean[] rocktype_visible_tmp = null;
        if (rocktype_visible != null) {
            rocktype_visible_tmp = new boolean[rocktype_visible.length];
            System.arraycopy(rocktype_visible, 0, rocktype_visible_tmp, 0, rocktype_visible.length);
        }

        rocktype_visible = new boolean[rocksnames.size()];
        for (int i = 0; i < rocksnames.size(); i++) {
            rocktype_visible[i] = true;
        }
        if (rocktype_visible_tmp != null) {
            for (int i = 0; i < rocktype_visible_tmp.length; i++) {
                rocktype_visible[conversione[i]] = rocktype_visible_tmp[i];
            }
        }
        Collections.sort(rocksnames);
    }

    void setColorRockTypes(int index, float r, float g, float b) {
        colore1[index] = new Color3f(r, g, b);
    }

    void createcolorRockTypes() {
        colore1[0] = new Color3f(1.00000f, 0.74902f, 0.50196f);
        colore1[1] = new Color3f(1.00000f, 0.50196f, 0.00000f);
        colore1[2] = new Color3f(1.00000f, 1.00000f, 0.60000f);
        colore1[3] = new Color3f(1.00000f, 1.00000f, 0.20000f);
        colore1[4] = new Color3f(0.70196f, 1.00000f, 0.54902f);
        colore1[5] = new Color3f(0.20000f, 1.00000f, 0.00000f);
        colore1[6] = new Color3f(0.65098f, 0.92941f, 1.00000f);
        colore1[7] = new Color3f(0.10196f, 0.70196f, 1.00000f);
        colore1[8] = new Color3f(0.40000f, 0.30196f, 1.00000f);
        colore1[9] = new Color3f(0.80000f, 0.74902f, 1.00000f);
        colore1[10] = new Color3f(1.00000f, 0.60000f, 0.74902f);
        colore1[11] = new Color3f(0.90196f, 0.10196f, 0.20000f);
        colore1[12] = new Color3f(0.60000f, 0.20000f, 0.00000f);
        colore1[13] = new Color3f(0.20000f, 0.20000f, 0.00000f);
        colore1[14] = new Color3f(0.00000f, 0.20000f, 0.20000f);
        colore1[15] = new Color3f(1.00000f, 0.60000f, 0.80000f);
        colore1[16] = new Color3f(1.00000f, 0.00000f, 1.00000f);
        colore1[17] = new Color3f(1.00000f, 0.50196f, 0.50196f);
        colore1[18] = new Color3f(0.75294f, 0.75294f, 0.75294f);
        colore1[19] = new Color3f(0.80000f, 0.60000f, 1.00000f);
        colore1[20] = new Color3f(0.20000f, 0.80000f, 0.80000f);
        colore1[21] = new Color3f(0.00000f, 0.20000f, 0.40000f);
        colore1[22] = new Color3f(0.00000f, 0.20000f, 0.80000f);
        colore1[23] = new Color3f(0.10196f, 0.20000f, 1.00000f);
        colore1[24] = new Color3f(0.20000f, 0.40000f, 0.00000f);
        colore1[25] = new Color3f(1.00000f, 1.00000f, 0.80000f);
        colore1[26] = new Color3f(0.43445f, 0.08608f, 0.22735f);
        colore1[27] = new Color3f(0.63024f, 0.95289f, 0.64855f);
        colore1[28] = new Color3f(0.60882f, 0.08869f, 0.03344f);
        colore1[29] = new Color3f(0.61914f, 0.93719f, 0.86545f);
        colore1[30] = new Color3f(0.51696f, 0.21286f, 0.23129f);
        colore1[31] = new Color3f(0.70248f, 0.56254f, 0.35990f);
        colore1[32] = new Color3f(0.42927f, 0.38545f, 0.90398f);
        colore1[33] = new Color3f(0.37334f, 0.61547f, 0.13429f);
        colore1[34] = new Color3f(0.28684f, 0.38464f, 0.52471f);
        colore1[35] = new Color3f(0.03407f, 0.74311f, 0.58253f);
        colore1[36] = new Color3f(0.41615f, 0.95919f, 0.35997f);
        colore1[37] = new Color3f(0.10324f, 0.77909f, 0.34997f);
        colore1[38] = new Color3f(0.19003f, 0.62955f, 0.42763f);
        colore1[39] = new Color3f(0.79653f, 0.44369f, 0.74210f);
        colore1[40] = new Color3f(0.18791f, 0.68422f, 0.35165f);
        colore1[41] = new Color3f(0.83874f, 0.40539f, 0.38885f);
        colore1[42] = new Color3f(0.32574f, 0.92852f, 0.33984f);
        colore1[43] = new Color3f(0.45021f, 0.41641f, 0.83488f);
        colore1[44] = new Color3f(0.01469f, 0.74427f, 0.14698f);
        colore1[45] = new Color3f(0.27969f, 0.40558f, 0.08684f);
        colore1[46] = new Color3f(0.23909f, 0.29448f, 0.82467f);
        colore1[47] = new Color3f(0.63787f, 0.04933f, 0.11586f);
        colore1[48] = new Color3f(0.64071f, 0.98457f, 0.21055f);
        colore1[49] = new Color3f(0.66659f, 0.66306f, 0.00022f);
        colore1[50] = new Color3f(0.28876f, 0.19947f, 0.42732f);
        colore1[51] = new Color3f(0.14060f, 0.96325f, 0.71375f);
        colore1[52] = new Color3f(0.23972f, 0.98886f, 0.83557f);
        colore1[53] = new Color3f(0.03333f, 0.91825f, 0.57241f);
        colore1[54] = new Color3f(0.62008f, 0.27886f, 0.22163f);
        colore1[55] = new Color3f(0.42428f, 0.36180f, 0.02599f);
        colore1[56] = new Color3f(0.63181f, 0.57760f, 0.08265f);
        colore1[57] = new Color3f(0.57869f, 0.84134f, 0.68761f);
        colore1[58] = new Color3f(0.33176f, 0.43882f, 0.44136f);
        colore1[59] = new Color3f(0.07424f, 0.68425f, 0.70684f);
        colore1[60] = new Color3f(0.65626f, 0.80904f, 0.83737f);
        colore1[61] = new Color3f(0.93282f, 0.36673f, 0.31575f);
        colore1[62] = new Color3f(0.46427f, 0.81205f, 0.54973f);
        colore1[63] = new Color3f(0.18074f, 0.74101f, 0.26380f);
        colore1[64] = new Color3f(0.92609f, 0.19754f, 0.93292f);
        colore1[65] = new Color3f(0.12621f, 0.27623f, 0.62557f);
        colore1[66] = new Color3f(0.46163f, 0.16781f, 0.41707f);
        colore1[67] = new Color3f(0.70818f, 0.15488f, 0.71168f);
        colore1[68] = new Color3f(0.76835f, 0.07718f, 0.09175f);
        colore1[69] = new Color3f(0.31705f, 0.86949f, 0.01125f);
        colore1[70] = new Color3f(0.88514f, 0.28202f, 0.33776f);
        colore1[71] = new Color3f(0.24061f, 0.35583f, 0.90108f);
        colore1[72] = new Color3f(0.09351f, 0.88404f, 0.82083f);
        colore1[73] = new Color3f(0.27237f, 0.78283f, 0.12797f);
        colore1[74] = new Color3f(0.65478f, 0.61283f, 0.99890f);
        colore1[75] = new Color3f(0.67399f, 0.19232f, 0.18721f);
        colore1[76] = new Color3f(0.23979f, 0.77399f, 0.80450f);
        colore1[77] = new Color3f(0.71059f, 0.50535f, 0.78251f);
        colore1[78] = new Color3f(0.26026f, 0.45666f, 0.52163f);
        colore1[79] = new Color3f(0.15745f, 0.97340f, 0.81000f);
        colore1[80] = new Color3f(0.16009f, 0.24551f, 0.42671f);
        colore1[81] = new Color3f(0.98991f, 0.69083f, 0.66694f);
        colore1[82] = new Color3f(0.32376f, 0.41104f, 0.95334f);
        colore1[83] = new Color3f(0.90738f, 0.10118f, 0.66467f);
        colore1[84] = new Color3f(0.38119f, 0.13664f, 0.38443f);
        colore1[85] = new Color3f(0.84125f, 0.83225f, 0.80647f);
        colore1[86] = new Color3f(0.15678f, 0.04043f, 0.83376f);
        colore1[87] = new Color3f(0.44710f, 0.21846f, 0.81037f);
        colore1[88] = new Color3f(0.69502f, 0.88235f, 0.25650f);
        colore1[89] = new Color3f(0.33298f, 0.87411f, 0.59181f);
        colore1[90] = new Color3f(0.72983f, 0.12502f, 0.19209f);
        colore1[91] = new Color3f(0.98244f, 0.83308f, 0.12097f);
        colore1[92] = new Color3f(0.75405f, 0.30945f, 0.53906f);
        colore1[93] = new Color3f(0.79267f, 0.71037f, 0.37122f);
        colore1[94] = new Color3f(0.17466f, 0.31069f, 0.37385f);
        colore1[95] = new Color3f(0.58167f, 0.88441f, 0.81037f);
        colore1[96] = new Color3f(0.16196f, 0.01133f, 0.61180f);
        colore1[97] = new Color3f(0.03901f, 0.33545f, 0.38067f);
        colore1[98] = new Color3f(0.94809f, 0.56262f, 0.40480f);
        colore1[99] = new Color3f(0.70882f, 0.81764f, 0.01607f);
        colore1[100] = new Color3f(0.11945f, 0.74162f, 0.28593f);

    }

    Color3f[] getColo3fRocksTypes() {

        return colore1;
    }

    Color3f[] getColo3fscale() {
        return colore;
    }

    Color[] getColorScale() {
        Color[] mycolor = new Color[colore.length];
        for (int i = 0; i < colore.length; i = i + 1) {
            mycolor[i] = new Color(colore[i].x, colore[i].y, colore[i].z);
        }
        return mycolor;
    }

    void hsv2rgb(float h, float ss, float v, float rgb[]) {
        float r_color = 0;
        float g_color = 0;
        float b_color = 0;
        float hue;
        float sat;
        float val_1;
        float base_1;
        int decisione;
        hue = h / 100.0f;
        sat = ss / 100.0f;
        val_1 = v / 100.0f;
        if (h > 360) {
            h = h - 360;
        }
        /*Acromatic color (gray). Hue doesn't mind.*/
        if (ss == 0) {
            float conv;
            conv = val_1;
            r_color = conv;
            b_color = conv;
            g_color = conv;
            return;
        }

        base_1 = (1.0f - sat) * val_1;
        decisione = (int) (h / 60.0f);
        switch (decisione) {
            case 0:
                r_color = (1.0f * val_1);
                g_color = (1.0f * val_1 - base_1) * (h / 60.0f) + base_1;
                b_color = base_1;
                break;
            case 1:
                r_color = ((1.0f * val_1 - base_1) * (1.0f - (modolus(h, 60.0f) / 60.0f)) + base_1);
                g_color = (1.0f * val_1);
                b_color = base_1;
                break;
            case 2:
                r_color = base_1;
                g_color = (1.0f * val_1);
                b_color = ((1.0f * val_1 - base_1) * (modolus(h, 60.0f) / 60.0f) + base_1);
                break;
            case 3:
                r_color = base_1;
                g_color = ((1.0f * val_1 - base_1) * (1.0f - (modolus(h, 60.0f) / 60.0f)) + base_1);
                b_color = (1.0f * val_1);
                break;
            case 4:
                r_color = ((1.0f * val_1 - base_1) * (modolus(h, 60.0f) / 60.0f) + base_1);
                g_color = base_1;
                b_color = (1.0f * val_1);
                break;
            case 5:
                r_color = (1.0f * val_1);
                g_color = base_1;
                b_color = ((1.0f * val_1 - base_1) * (1.0f - (modolus(h, 60.0f) / 60.0f)) + base_1);
            default:
                break;
        }
        rgb[0] = r_color;
        rgb[1] = g_color;
        rgb[2] = b_color;

    }

    int modolus(float e_1, float e_2) {
        float e_3 = (int) (e_1 / e_2);
        int modolus = (int) (e_1 - e_3 * e_2);
        return modolus;
    }

    void CreateVectorData2D() {

        VectorDataArray = new float[nxyz][TimeSteps][number_of_flow_variables * 2];
        for (int ic = 0; ic < nxyz; ic++) {
            for (int iv = 0; iv < number_of_flow_variables; iv++) {
                for (int it = 0; it < TimeSteps; it++) {
                    VectorDataArray[ic][it][iv * 2] = 0;
                    VectorDataArray[ic][it][iv * 2 + 1] = 0;
                }
            }
        }

        for (int ic = 0; ic < n_connections; ic++) {
            for (int iv = 0; iv < number_of_flow_variables; iv++) {
                for (int it = 0; it < TimeSteps; it++) {

                    int destinazione = -1;
                    int partenza = -1;
                    if (FluxDataArray[ic][it][iv] > 0) {
                        destinazione = 1;
                        partenza = 0;
                    } else {
                        partenza = 1;
                        destinazione = 0;
                    }

                    float compx = 0;
                    float compy = 0;
                    double x1 = Xo[ConnectionBlocks[ic][partenza]];
                    double y1 = Yo[ConnectionBlocks[ic][partenza]];
                    double x2 = Xo[ConnectionBlocks[ic][destinazione]];
                    double y2 = Yo[ConnectionBlocks[ic][destinazione]];
                    //debug
                    if (it == 5) {
                        if (iv == 0) {
                            if (ConnectionBlocks[ic][partenza] == 16 || ConnectionBlocks[ic][destinazione] == 16) {
                                int startdebug = 0;
                            }
                        }
                    }
                    double teta = Math.atan2((float) (y1 - y2), (float) (x1 - x2));
                    ////////
                    compx = (float) (Math.abs(FluxDataArray[ic][it][iv]) * Math.cos(teta));
                    compy = (float) (Math.abs(FluxDataArray[ic][it][iv]) * Math.sin(teta));
                    VectorDataArray[ConnectionBlocks[ic][destinazione]][it][iv * 2] = VectorDataArray[ConnectionBlocks[ic][destinazione]][it][iv * 2] + compx;
                    VectorDataArray[ConnectionBlocks[ic][destinazione]][it][iv * 2 + 1] = VectorDataArray[ConnectionBlocks[ic][destinazione]][it][iv * 2 + 1] + compy;
                }
            }
        }
        for (int iv = 0; iv < number_of_flow_variables; iv++) {
            for (int it = 0; it < TimeSteps; it++) {
                VectorModuleStatistics[iv] = 0;
            }
        }
        for (int iv = 0; iv < number_of_flow_variables; iv++) {
            for (int it = 0; it < TimeSteps; it++) {
                for (int ib = 0; ib < nxyz; ib++) {
                    double x = (double) VectorDataArray[ib][it][iv * 2];
                    double y = (double) VectorDataArray[ib][it][iv * 2 + 1];
                    double module = Math.sqrt(x * x + y * y);
                    VectorModuleStatistics[iv] = (float) Math.max(module, (double) VectorModuleStatistics[iv]);
                }
            }
        }
    }

    /** True when the vectors in VectorDataArray are the BOAST ones at the centre of the blocks (loadBoastFlow). */
    boolean isBoastFlowLoaded() {
        return FLOW_name_eos == BoastFlow.NAMES && VectorDataArray != null;
    }

    void CreateVectorData3D() {
        if (isBoastFlowLoaded()) {
            return;//BOAST has no connection table: the vectors are already computed from the .FLO file, do not overwrite them
        }

        VectorDataArray = new float[nxyz][TimeSteps][number_of_flow_variables * 3];
        for (int ic = 0; ic < nxyz; ic++) {
            for (int iv = 0; iv < number_of_flow_variables; iv++) {
                for (int it = 0; it < TimeSteps; it++) {
                    VectorDataArray[ic][it][iv * 3] = 0;
                    VectorDataArray[ic][it][iv * 3 + 1] = 0;
                    VectorDataArray[ic][it][iv * 3 + 2] = 0;
                }
            }
        }

        for (int ic = 0; ic < n_connections; ic++) {
            for (int iv = 0; iv < number_of_flow_variables; iv++) {
                for (int it = 0; it < TimeSteps; it++) {

                    float compx = 0.0f;
                    float compy = 0.0f;
                    float compz = 0.0f;
                    int i1 = ConnectionBlocks[ic][0];
                    int i2 = ConnectionBlocks[ic][1];
                    double x1 = Xo[i1];
                    double y1 = Yo[i1];
                    double z1 = Zo[i1];
                    double x2 = Xo[i2];
                    double y2 = Yo[i2];
                    double z2 = Zo[i2];
                    double dx = x1 - x2;
                    double dy = y1 - y2;
                    double dz = z1 - z2;
                    double d = dist(x1, y1, z1, x2, y2, z2);
                    float flow = FluxDataArray[ic][it][iv];

                    ////////
                    if (d > 0) {
                        compx = flow * (float)(dx) / (2 * (float)d);
                        compy = flow * (float)(dy) / (2 * (float)d);
                        compz = flow * (float)(dz) / (2 *(float) d);
                    }
                    if (FlowOrVel[iv] == 1 && Normalize_FLOW_by_connection_surface==1) {
                        if (InterfaceArea != null) {
                            if (InterfaceArea[ic] != 0) {
                                compx = compx / InterfaceArea[ic];
                                compy = compy / InterfaceArea[ic];
                                compz = compz / InterfaceArea[ic];
                            }
                        }

                    }

                    VectorDataArray[i1][it][iv * 3] = VectorDataArray[i1][it][iv * 3] + compx;
                    VectorDataArray[i1][it][iv * 3 + 1] = VectorDataArray[i1][it][iv * 3 + 1] + compy;
                    VectorDataArray[i1][it][iv * 3 + 2] = VectorDataArray[i1][it][iv * 3 + 2] + compz;
                    VectorDataArray[i2][it][iv * 3] = VectorDataArray[i2][it][iv * 3] + compx;
                    VectorDataArray[i2][it][iv * 3 + 1] = VectorDataArray[i2][it][iv * 3 + 1] + compy;
                    VectorDataArray[i2][it][iv * 3 + 2] = VectorDataArray[i2][it][iv * 3 + 2] + compz;
                }
            }
        }
        for (int iv = 0; iv < number_of_flow_variables; iv++) {
            for (int it = 0; it < TimeSteps; it++) {
                VectorModuleStatistics[iv] = 0;
            }
        }
        for (int iv = 0; iv < number_of_flow_variables; iv++) {
            for (int it = 0; it < TimeSteps; it++) {
                for (int ib = 0; ib < nxyz; ib++) {
                    double x = (double) VectorDataArray[ib][it][iv * 3];
                    double y = (double) VectorDataArray[ib][it][iv * 3 + 1];
                    double z = (double) VectorDataArray[ib][it][iv * 3 + 2];
                    double module = Math.sqrt(x * x + y * y + z * z);
                    VectorModuleStatistics[iv] = (float) Math.max(module, (double) VectorModuleStatistics[iv]);
                }
            }
        }
    }

    /**
     * Builds modflow_grid.IA and modflow_grid.JA from the DISU input file (IAC and JA arrays)
     * when the binary grid (.grb) file is not available. The DISU file name is taken from the
     * DISU6 line of the *.nam files of the model folder, otherwise "grid_gwf.disu" is tried.
     */
    boolean readConnectivityFromDisu() {
        if (WorkingPath == null) {
            return false;
        }
        File dir = new File(WorkingPath);
        if (dir.isFile()) {
            dir = dir.getParentFile();
        }
        if (dir == null || !dir.isDirectory()) {
            return false;
        }
        File disu = null;
        File[] nams = dir.listFiles();
        if (nams != null) {
            for (File nf : nams) {
                if (disu != null) {
                    break;
                }
                if (!nf.isFile() || !nf.getName().toLowerCase().endsWith(".nam") || nf.getName().equalsIgnoreCase("mfsim.nam")) {
                    continue;
                }
                try (BufferedReader br = new BufferedReader(new FileReader(nf))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] t = line.trim().split("\\s+");
                        if (t.length >= 2 && t[0].equalsIgnoreCase("DISU6")) {
                            File c = new File(dir, t[1]);
                            if (c.isFile()) {
                                disu = c;
                            }
                            break;
                        }
                    }
                } catch (IOException e) {
                    // try next file
                }
            }
        }
        if (disu == null) {
            File c = new File(dir, "grid_gwf.disu");
            if (c.isFile()) {
                disu = c;
            }
        }
        if (disu == null) {
            return false;
        }
        int[] iac = null;
        int[] ja = null;
        try (BufferedReader br = new BufferedReader(new FileReader(disu))) {
            String line;
            String block = "";
            String array = "";
            int nodes = 0;
            int nja = 0;
            int filled = 0;
            int[] target = null;
            while ((line = br.readLine()) != null) {
                String tl = line.trim();
                if (tl.isEmpty() || tl.startsWith("#")) {
                    continue;
                }
                String[] t = tl.split("\\s+");
                String key = t[0].toUpperCase();
                if (key.equals("BEGIN")) {
                    block = t.length > 1 ? t[1].toUpperCase() : "";
                    array = "";
                    target = null;
                    continue;
                }
                if (key.equals("END")) {
                    block = "";
                    target = null;
                    continue;
                }
                if (block.equals("DIMENSIONS")) {
                    if (key.equals("NODES")) {
                        nodes = Integer.parseInt(t[1]);
                    } else if (key.equals("NJA")) {
                        nja = Integer.parseInt(t[1]);
                    }
                    continue;
                }
                if (!block.equals("CONNECTIONDATA")) {
                    continue;
                }
                if (key.equals("IAC") || key.equals("JA") || key.equals("IHC") || key.equals("CL12") || key.equals("HWVA") || key.equals("ANGLDEGX")) {
                    array = key;
                    filled = 0;
                    if (key.equals("IAC") && nodes > 0) {
                        iac = new int[nodes];
                        target = iac;
                    } else if (key.equals("JA") && nja > 0) {
                        ja = new int[nja];
                        target = ja;
                    } else {
                        target = null;
                    }
                    continue;
                }
                if (key.equals("INTERNAL")) {
                    continue;
                }
                if (target != null) {
                    for (String v : t) {
                        if (filled < target.length) {
                            target[filled++] = Math.abs(Integer.parseInt(v));
                        }
                    }
                }
            }
            if (iac == null || ja == null) {
                return false;
            }
            int[] ia = new int[iac.length + 1];
            ia[0] = 1;
            for (int i = 0; i < iac.length; i++) {
                ia[i + 1] = ia[i] + iac[i];
            }
            if (ia[iac.length] - 1 != ja.length) {
                return false;
            }
            modflow_grid.IA = ia;
            modflow_grid.JA = ja;
            Tough2Viewer.toLogFile("Cell connectivity rebuilt from " + disu.getName() + " (no .grb file found)");
            return true;
        } catch (Exception e) {
            Tough2Viewer.toLogFile("Unable to read the connectivity from " + disu + ": " + e);
            return false;
        }
    }

    void Create_Modflow_VectorData3D() {

        if (disv_grid) {
            //DISV arraycopy to modflow_grid
            modflow_grid.IA = new int[Tough2Viewer.dataobj.myDISV_GRB.IA.length];
            for (int i = 0; i < Tough2Viewer.dataobj.myDISV_GRB.IA.length; i++) {
                modflow_grid.IA[i] = Tough2Viewer.dataobj.myDISV_GRB.IA[i];
            }
            modflow_grid.JA = new int[Tough2Viewer.dataobj.myDISV_GRB.JA.length];
            for (int i = 0; i < Tough2Viewer.dataobj.myDISV_GRB.JA.length; i++) {
                modflow_grid.JA[i] = Tough2Viewer.dataobj.myDISV_GRB.JA[i];
            }

        } else if (dis_grid) {
            modflow_grid.IA = new int[Tough2Viewer.dataobj.myDIS_GRB.IA.length];
            for (int i = 0; i < Tough2Viewer.dataobj.myDIS_GRB.IA.length; i++) {
                modflow_grid.IA[i] = Tough2Viewer.dataobj.myDIS_GRB.IA[i];
            }
            modflow_grid.JA = new int[Tough2Viewer.dataobj.myDIS_GRB.JA.length];
            for (int i = 0; i < Tough2Viewer.dataobj.myDIS_GRB.JA.length; i++) {
                modflow_grid.JA[i] = Tough2Viewer.dataobj.myDIS_GRB.JA[i];
            }
        } else if (voro2mesh_grid) {

        }
        if (modflow_grid.IA == null || modflow_grid.JA == null) {
            // No .grb file: rebuild the connectivity (IA, JA) from the DISU input file
            if (!readConnectivityFromDisu()) {
                Tough2Viewer.toLogFile("Cell connectivity (IA, JA) not available: neither a .grb file nor a readable DISU file was found in " + WorkingPath);
                JOptionPane.showMessageDialog(null, "The cell connectivity is not available.\n"
                        + "Please load the binary grid file (.grb) written by MODFLOW 6 (e.g. grid_gwf.disu.grb),\n"
                        + "or put the DISU file (e.g. grid_gwf.disu) in the model folder.");
                return;
            }
        }
        //first check

        int number_of_modflow_data = modflow_data_flows_array.size();
        int num_of_flow_data = 0;
        java.util.List<Integer> flow_records = new ArrayList<Integer>();
        for (int i = 0; i < number_of_modflow_data; i++) {
            modflow_data_flows tmp_mff = (modflow_data_flows) modflow_data_flows_array.get(i);
            if (tmp_mff.desccription.contains("FLOW-JA-FACE")) {
                flow_records.add(i);
                num_of_flow_data++;
            }
        }
        if (num_of_flow_data == 0) {
            Tough2Viewer.toLogFile("No FLOW-JA-FACE record in the budget file");
            return;
        }
        // One flow record for every time step; if the budget has fewer records than the time steps
        // (e.g. a steady flow model and a transport model with several output times) the last record is used.
        int[] flow_ja_face_index = new int[TimeSteps];
        for (int i = 0; i < TimeSteps; i++) {
            flow_ja_face_index[i] = flow_records.get(Math.min(i, num_of_flow_data - 1));
        }
        number_of_flow_variables = 1;
        VectorDataArray = new float[nxyz][TimeSteps][number_of_flow_variables * 3];
        for (int ic = 0; ic < nxyz; ic++) {
            for (int iv = 0; iv < number_of_flow_variables; iv++) {
                for (int it = 0; it < TimeSteps; it++) {
                    VectorDataArray[ic][it][iv * 3] = 0.0f;
                    VectorDataArray[ic][it][iv * 3 + 1] = 0.0f;
                    VectorDataArray[ic][it][iv * 3 + 2] = 0.0f;
                }
            }
        }

        for (int ic = 0; ic < nxyz; ic++) {
            for (int it = 0; it < TimeSteps; it++) {
                modflow_data_flows tmp_mff = (modflow_data_flows) modflow_data_flows_array.get(flow_ja_face_index[it]);
                float compx = 0.0f;
                float compy = 0.0f;
                float compz = 0.0f;
                int n_of_conne = modflow_grid.IA[ic + 1] - modflow_grid.IA[ic];
                //now we now that the first element is ic
                int i1 = ic;
                double x1 = Xo[i1];
                double y1 = Yo[i1];
                double z1 = Zo[i1];
                for (int jc = 1; jc < n_of_conne; jc++)//remember, we don't get the fake connection between the element and itself
                {
                    int i_start = modflow_grid.IA[ic] - 1;
                    int i2 = modflow_grid.JA[i_start + jc] - 1;
                    double x2 = Xo[i2];
                    double y2 = Yo[i2];
                    double z2 = Zo[i2];
                    double dx = x1 - x2;
                    double dy = y1 - y2;
                    double dz = z1 - z2;
                    double d = dist(x1, y1, z1, x2, y2, z2);
                    int test = modflow_grid.IA[ic] - 1 + jc;
                    if (test >= tmp_mff.flow_values.length) {
                        int stop_here = 0;
                    }

                    float flow = (float) tmp_mff.flow_values[modflow_grid.IA[ic] - 1 + jc];
                    if (d > 0) {
                        compx = flow * (float)(dx) / (2 * (float)d);
                        compy = flow * (float)(dy) / (2 * (float)d);
                        compz = flow * (float)(dz) / (2 * (float)d);
                    }
                    VectorDataArray[i1][it][0] += compx;
                    VectorDataArray[i1][it][1] += compy;
                    VectorDataArray[i1][it][2] += compz;
                }
            }
        }
        String[] flownames = {"vel"};
        set_variables_FLOW(flownames);
        VectorModuleStatistics = new float[number_of_flow_variables];
        for (int iv = 0; iv < number_of_flow_variables; iv++) {
            for (int it = 0; it < TimeSteps; it++) {
                VectorModuleStatistics[iv] = 0;
            }
        }
        for (int iv = 0; iv < number_of_flow_variables; iv++) {
            for (int it = 0; it < TimeSteps; it++) {
                for (int ib = 0; ib < nxyz; ib++) {
                    double x = (double) VectorDataArray[ib][it][iv * 3];
                    double y = (double) VectorDataArray[ib][it][iv * 3 + 1];
                    double z = (double) VectorDataArray[ib][it][iv * 3 + 2];
                    double module = Math.sqrt(x * x + y * y + z * z);
                    VectorModuleStatistics[iv] = (float) Math.max(module, (double) VectorModuleStatistics[iv]);
                }
            }
        }
    }

    void CreateGlobalStatistics() {
        double variableMinMax[];
        variableMinMax = new double[4];
        for (int i = 0; i < number_of_variables; i++) {
            minmaxDataArray(i, variableMinMax);
            for (int j = 0; j < 4; j++) {
                globalStatistics[i][j] = variableMinMax[j];
            }
        }
        CreateGlobalScale();
    }

    void CreateGlobalScale() {
        for (int i = 0; i < number_of_variables; i++) {
            for (int j = 0; j < 2; j++) {
                GlobalScale[i][j] = globalStatistics[i][j];
            }
        }
    }

    void minmaxDataArray(int variable, double stat[]) {

        double mean = 0;
        double std = 0;
        stat[0] = 1.0E35f;//dataArray[0][0][variable];
        stat[1] = -1.0E35f;//dataArray[0][0][variable];
        int n_p = 0;
        for (int timestep = 0; timestep < TimeSteps; timestep++) {
            for (int i_b = 0; i_b < nxyz; i_b = i_b + 1) {
                if (dataArray[i_b][timestep][variable] >= big_float || dataArray[i_b][timestep][variable] <= -1.0E10) {
                    continue;//undefined value (e.g. block without data in an imported file)
                }
                n_p++;
                mean = mean + dataArray[i_b][timestep][variable];
                std = std + dataArray[i_b][timestep][variable] * dataArray[i_b][timestep][variable];
                if (stat[0] >= dataArray[i_b][timestep][variable]) {
                    stat[0] = dataArray[i_b][timestep][variable];
                }
                if (stat[1] <= dataArray[i_b][timestep][variable]) {
                    stat[1] = dataArray[i_b][timestep][variable];
                }
            }
        }
        mean = mean / (n_p);
        std = std / (n_p);
        std = std - mean * mean;
        std = Math.sqrt(std);
        stat[2] = (float) mean;
        stat[3] = (float) std;
    }

    public HistTestData[] makeHTD(int numisosurfaces, int numvicini, int n_x, int n_y, int n_z, float isovalue) {
        //I create the estimate of all...
        double[] stat = new double[2];
//         n_x=20;
//         n_y=20;
//         n_z=35;
        double[][][] hist3D = makeTough2Data3D(numvicini, n_x, n_y, n_z, stat);
        // now I decide the isolines...
        double range = stat[1] - stat[0];
        double deltaiso = range / (double) (numisosurfaces + 2);

        HistTestData[] htd = new HistTestData[numisosurfaces];
        if (isovalue > 0) {
            numisosurfaces = 1;
        }
        for (int i = 0; i < numisosurfaces; i++) {
            float isolinea;
            if (isovalue > 0) {
                isolinea = isovalue;
            } else {
                isolinea = (float) (stat[0] + deltaiso * (double) (i + 1));
            }

            double[][] ht2d = makeIsoSurface(isolinea, hist3D, n_x, n_y, n_z);
            htd[i] = new HistTestData();
            htd[i].set_nxny(n_x, n_y, n_z);
            htd[i].setlowLeftupRight((float)xmin, (float)ymin, (float)xmax, (float)ymax);
            htd[i].setData(ht2d);

        }

        return htd;
    }

    public double[][][] makeTough2Data3D(int numvicini, int n_x, int n_y, int n_z, double stat[]) {
        double[][][] hist3D;
        hist3D = new double[n_y][n_x][n_z];
        Point3f[][][] grid = new Point3f[n_y][n_x][n_z];
        Point3f lowLeft3D = new Point3f((float)xmin, (float)ymin, (float)zmin);
        Point3f upRight3D = new Point3f((float)xmax, (float)ymax, (float)zmax);
        float dx = (upRight3D.x - lowLeft3D.x) / (n_x - 1);
        float dy = (upRight3D.y - lowLeft3D.y) / (n_y - 1);
        float dz = (upRight3D.z - lowLeft3D.z) / (n_z - 1);
        stat[0] = 1e45;
        stat[1] = -1e45;

        for (int x = 0; x < n_x; x++) {
            for (int y = 0; y < n_y; y++) {
                for (int z = 0; z < n_z; z++) {
                    float xo = lowLeft3D.x + x * dx;
                    float yo = lowLeft3D.y + y * dy;
                    float zo = lowLeft3D.z + z * dz;
//                    String out="y="+Float.toString(y)+"x="+Float.toString(x)+"z="+Float.toString(z);
//                    System.out.print(out);

                    grid[y][x][z] = new Point3f(xo, yo, zo);
                    hist3D[y][x][z] = makeinterpolation3D(xo, yo, zo, numvicini);
                    stat[0] = Math.min(stat[0], hist3D[y][x][z]);
                    stat[1] = Math.max(stat[1], hist3D[y][x][z]);

                }
            }

        }

        return hist3D;
    }

    public double[][][][] makeTough2Data4D(int numvicini, int n_x, int n_y, int n_z, double stat[]) {
        double[][][][] hist3D;
        hist3D = new double[n_y][n_x][n_z][TimeSteps];
        Point3f[][][] grid = new Point3f[n_y][n_x][n_z];
        Point3f lowLeft3D = new Point3f((float)xmin, (float)ymin, (float)zmin);
        Point3f upRight3D = new Point3f((float)xmax, (float)ymax, (float)zmax);
        float dx = (upRight3D.x - lowLeft3D.x) / (n_x - 1);
        float dy = (upRight3D.y - lowLeft3D.y) / (n_y - 1);
        float dz = (upRight3D.z - lowLeft3D.z) / (n_z - 1);
        stat[0] = 1e45;
        stat[1] = -1e45;

        for (int x = 0; x < n_x; x++) {
            for (int y = 0; y < n_y; y++) {
                for (int z = 0; z < n_z; z++) {

                    float xo = lowLeft3D.x + x * dx;
                    float yo = lowLeft3D.y + y * dy;
                    float zo = lowLeft3D.z + z * dz;
//                    String out="y="+Float.toString(y)+"x="+Float.toString(x)+"z="+Float.toString(z);
//                    System.out.print(out);
                    grid[y][x][z] = new Point3f(xo, yo, zo);
                    double[] temp = makeinterpolation4D(xo, yo, zo, numvicini);
                    for (int t = 0; t < TimeSteps; t++) {

                        hist3D[y][x][z][t] = temp[t];
                        stat[0] = Math.min(stat[0], hist3D[y][x][z][t]);
                        stat[1] = Math.max(stat[1], hist3D[y][x][z][t]);
                    }
                }
            }

        }

        return hist3D;
    }

    // ---- regular (structured) grids: columns of blocks on a rectangular net of (x, y), with no local refinement ----
    private boolean structureChecked = false;
    private boolean structureRegular = false;
    private double[] strGx = new double[0];//different x of the centers of the blocks, sorted
    private double[] strGy = new double[0];
    private int[][][] strCols = null;//[ix][iy] = blocks of the column, from the top downwards
    private int strNzTensor = -1;//number of different z of the centers, when all the columns have the same ones (else -1)
    private double[] strGz = new double[0];//different z of the centers, sorted (only when strNzTensor > 0)
    private double[][] sectionAxes = null;//axes (coordinates of the points) of the last section of a regular grid

    private int[] regOrder = null;//block of each sample of the regular grid (x fastest, then y, then z from the bottom up)

    /** Sizes {nx, ny, nz} of the regular grid of the blocks, or null if the grid is not regular (see regularStructure). */
    public int[] regularGridSize() {
        if (!regularStructure() || strCols == null || strGx.length == 0 || strGy.length == 0) {
            return null;
        }
        return new int[]{strGx.length, strGy.length, strCols[0][0].length};
    }

    private void buildRegularOrder() {
        int nbx = strGx.length;
        int nby = strGy.length;
        int nbz = strCols[0][0].length;
        regOrder = new int[nbx * nby * nbz];
        for (int iy = 0; iy < nby; iy++) {
            for (int ix = 0; ix < nbx; ix++) {
                Integer[] col = new Integer[nbz];
                for (int k = 0; k < nbz; k++) {
                    col[k] = strCols[ix][iy][k];
                }
                final double[] z = Zo;
                java.util.Arrays.sort(col, new java.util.Comparator<Integer>() {
                    public int compare(Integer a, Integer b) {
                        return Double.compare(z[a], z[b]);
                    }
                });
                for (int k = 0; k < nbz; k++) {
                    regOrder[ix + nbx * (iy + nby * k)] = col[k];
                }
            }
        }
    }

    /** Block of each sample of the regular grid, in the order of regularGridSamples (null if the grid is not regular). */
    public int[] regularGridBlockOrder() {
        int[] d = regularGridSize();
        if (d == null) {
            return null;
        }
        if (regOrder == null || regOrder.length != d[0] * d[1] * d[2]) {
            buildRegularOrder();
        }
        return regOrder.clone();
    }

    /**
     * Number of flow variables that can be shown as a vector in every block: TOUGH2 models with the flows of the connections,
     * and MODFLOW models with the flows between cells. 0 if the model has no flows (BOAST has them only with a .FLO file next to the output).
     */
    int vectorFlowCount() {
        if (nxyz <= 0 || number_of_flow_variables <= 0) {
            return 0;
        }
        if (modflow_model || isBoastFlowLoaded()) {//MODFLOW and BOAST have the vectors of the blocks, no connection table
            boolean ok = VectorDataArray != null && VectorDataArray.length == nxyz && VectorDataArray[0].length > 0
                    && VectorDataArray[0][0].length >= 3 * number_of_flow_variables && VectorModuleStatistics != null
                    && VectorModuleStatistics.length >= number_of_flow_variables;
            return ok ? number_of_flow_variables : 0;
        }
        return (FluxDataArray != null && ConnectionBlocks != null && n_connections > 0) ? number_of_flow_variables : 0;
    }

    /** Builds, if needed, the vector (x, y, z) of each block, for every flow variable and time step. */
    boolean prepareVectorData() {
        int n = vectorFlowCount();
        if (n == 0) {
            return false;
        }
        if (!modflow_model && !isBoastFlowLoaded()) {
            boolean ready = VectorDataArray != null && VectorDataArray.length == nxyz && VectorDataArray[0].length == TimeSteps
                    && VectorDataArray[0][0].length == 3 * n;
            if (!ready) {
                CreateVectorData3D();
            }
        }
        return true;
    }

    /** Coordinates [3][n] of the centers of the blocks of the regular grid (null if the grid is not regular). */
    public float[][] regularGridSamples() {
        int[] d = regularGridSize();
        if (d == null) {
            return null;
        }
        if (regOrder == null || regOrder.length != d[0] * d[1] * d[2]) {
            buildRegularOrder();
        }
        float[][] c = new float[3][regOrder.length];
        for (int i = 0; i < regOrder.length; i++) {
            int ix = i % d[0];
            int iy = (i / d[0]) % d[1];
            c[0][i] = (float) strGx[ix];
            c[1][i] = (float) strGy[iy];
            c[2][i] = (float) Zo[regOrder[i]];
        }
        return c;
    }

    /** Values of the actual variable at the time t in the order of regularGridSamples. */
    public float[] regularGridValues(int t) {
        return regularGridValues(t, actualVariableToPlot);
    }

    /** Values of the variable var at the time t in the order of regularGridSamples. */
    public float[] regularGridValues(int t, int var) {
        int[] d = regularGridSize();
        if (d == null) {
            return null;
        }
        if (regOrder == null || regOrder.length != d[0] * d[1] * d[2]) {
            buildRegularOrder();
        }
        float[] v = new float[regOrder.length];
        for (int i = 0; i < v.length; i++) {
            v[i] = (float) dataArray[regOrder[i]][t][var];
        }
        return v;
    }

    /** Different values of a coordinate, sorted; values closer than a small tolerance are the same one. */
    private double[] uniqueSorted(double[] a, int n) {
        double[] c = java.util.Arrays.copyOf(a, n);
        java.util.Arrays.sort(c);
        if (n == 0) {
            return c;
        }
        double tol = 1.0e-6 * (c[n - 1] - c[0]) + 1.0e-12;
        double[] u = new double[n];
        int m = 0;
        u[m++] = c[0];
        for (int i = 1; i < n; i++) {
            if (c[i] - u[m - 1] > tol) {
                u[m++] = c[i];
            }
        }
        return java.util.Arrays.copyOf(u, m);
    }

    /** Index of the value of the sorted array that is the nearest to v. */
    private int nearestIndex(double[] sorted, double v) {
        int lo = 0;
        int hi = sorted.length - 1;
        while (hi - lo > 1) {
            int mid = (lo + hi) >>> 1;
            if (sorted[mid] <= v) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return Math.abs(sorted[lo] - v) <= Math.abs(sorted[hi] - v) ? lo : hi;
    }

    /**
     * True when the grid is structured and regular: the centers of the blocks make columns on a complete rectangular net
     * of (x, y), and all the columns have the same number of blocks. A grid with local refinements (or Voronoi) is not.
     */
    public boolean regularStructure() {
        if (!structureChecked) {
            computeRegularStructure();
        }
        return structureRegular;
    }

    public int structNx() {
        regularStructure();
        return strGx.length;
    }

    public int structNy() {
        regularStructure();
        return strGy.length;
    }

    /** Number of layers when all the columns have the same z of the centers, else -1. */
    public int structNzTensor() {
        regularStructure();
        return structureRegular ? strNzTensor : -1;
    }

    private void computeRegularStructure() {
        structureChecked = true;
        structureRegular = false;
        strCols = null;
        strNzTensor = -1;
        if (nxyz <= 0 || Xo == null || Yo == null || Zo == null || Xo.length < nxyz || Yo.length < nxyz || Zo.length < nxyz) {
            return;
        }
        double[] gx = uniqueSorted(Xo, nxyz);
        double[] gy = uniqueSorted(Yo, nxyz);
        long cols = (long) gx.length * (long) gy.length;
        if (cols > nxyz) {
            return;//every column needs a block: Voronoi or refined grid
        }
        int nCols = (int) cols;
        int[] count = new int[nCols];
        int[] colOf = new int[nxyz];
        for (int ib = 0; ib < nxyz; ib++) {
            int c = nearestIndex(gx, Xo[ib]) * gy.length + nearestIndex(gy, Yo[ib]);
            colOf[ib] = c;
            count[c]++;
        }
        int nzc = count[0];
        if (nzc == 0) {
            return;
        }
        for (int c = 1; c < nCols; c++) {
            if (count[c] != nzc) {
                return;//a column with more or fewer blocks: refinement
            }
        }
        int[][] lists = new int[nCols][nzc];
        int[] fill = new int[nCols];
        for (int ib = 0; ib < nxyz; ib++) {
            lists[colOf[ib]][fill[colOf[ib]]++] = ib;
        }
        int[][][] cc = new int[gx.length][gy.length][];
        for (int c = 0; c < nCols; c++) {
            Integer[] tmp = new Integer[nzc];
            for (int q = 0; q < nzc; q++) {
                tmp[q] = lists[c][q];
            }
            java.util.Arrays.sort(tmp, new java.util.Comparator<Integer>() {
                public int compare(Integer a, Integer b) {
                    return Double.compare(Zo[b], Zo[a]);//the highest z first
                }
            });
            int[] sorted = new int[nzc];
            for (int q = 0; q < nzc; q++) {
                sorted[q] = tmp[q];
            }
            cc[c / gy.length][c % gy.length] = sorted;
        }
        strGx = gx;
        strGy = gy;
        strCols = cc;
        double[] gz = uniqueSorted(Zo, nxyz);
        strNzTensor = gz.length == nzc ? gz.length : -1;
        strGz = strNzTensor > 0 ? gz : new double[0];
        structureRegular = true;
    }

    /** Coordinates of the n points of an axis of a section: the centers of the blocks when n is their number, else equally spaced. */
    private double[] sectionPositions(double[] centers, int n, double lo, double hi) {
        if (centers.length > 1 && n == centers.length) {
            return centers.clone();
        }
        double[] p = new double[n];
        double d = n > 1 ? (hi - lo) / (n - 1) : 0.0;
        for (int i = 0; i < n; i++) {
            p[i] = lo + i * d;
        }
        return p;
    }

    /** Axes of the last section made by makeStructuredSection (null if they are equally spaced like the ranges); read once. */
    double[][] takeSectionAxes() {
        double[][] a = sectionAxes;
        sectionAxes = null;
        return a;
    }

    /** Block of the column that has the center nearest to z. */
    private int blockInColumn(int[] column, double z) {
        int best = column[0];
        double bestD = Math.abs(Zo[best] - z);
        for (int q = 1; q < column.length; q++) {
            double d = Math.abs(Zo[column[q]] - z);
            if (d < bestD) {
                bestD = d;
                best = column[q];
            }
        }
        return best;
    }

    /**
     * Section of a regular grid with the values of the blocks, without interpolation (same layout as makeBlockSection).
     * type 0 = XY at z=pos, type 1 = XZ at y=pos, type 2 = YZ at x=pos. n1 and n2 are the numbers of points of the section.
     */
    public double[][] makeStructuredSection(int type, double pos, int n1, int n2, double stat[]) {
        int var = actualVariableToPlot;
        int t = actualTimeToPlot;
        double[][] h = new double[n2][n1];
        double[] p1;
        double[] p2;
        if (type == 0) {
            p1 = sectionPositions(strGx, n1, xmin, xmax);
            p2 = sectionPositions(strGy, n2, ymin, ymax);
            int[] cx = new int[n1];
            for (int i = 0; i < n1; i++) {
                cx[i] = nearestIndex(strGx, p1[i]);
            }
            for (int iy = 0; iy < n2; iy++) {
                int cy = nearestIndex(strGy, p2[iy]);
                for (int ix = 0; ix < n1; ix++) {
                    h[iy][ix] = dataArray[blockInColumn(strCols[cx[ix]][cy], pos)][t][var];
                }
            }
        } else {
            boolean xz = type == 1;
            p1 = xz ? sectionPositions(strGx, n1, xmin, xmax) : sectionPositions(strGy, n1, ymin, ymax);
            p2 = sectionPositions(strGz, n2, zmin, zmax);
            int fixedIdx = xz ? nearestIndex(strGy, pos) : nearestIndex(strGx, pos);
            for (int i1 = 0; i1 < n1; i1++) {
                int alongIdx = xz ? nearestIndex(strGx, p1[i1]) : nearestIndex(strGy, p1[i1]);
                int[] column = xz ? strCols[alongIdx][fixedIdx] : strCols[fixedIdx][alongIdx];
                for (int i2 = 0; i2 < n2; i2++) {
                    h[n2 - 1 - i2][i1] = dataArray[blockInColumn(column, p2[i2])][t][var];
                }
            }
        }
        sectionAxes = new double[][]{p1, p2};
        sectionStat(h, stat);
        return h;
    }

    /** Section with the values of the blocks (BOAST layers or regular grid), or null when the grid needs an interpolation. */
    public double[][] makeContourSection(int type, double pos, int n1, int n2, double stat[]) {
        sectionAxes = null;
        if (contourBlockMode()) {
            return makeBlockSection(type, pos, n1, n2, stat);
        }
        if (regularStructure()) {
            return makeStructuredSection(type, pos, n1, n2, stat);
        }
        return null;
    }

    /**
     * Axes of a user defined plane: u = direction of the strike (horizontal, azimuth from the Y axis, clockwise), v = direction up the
     * dip (dip 0 = horizontal plane, 90 = vertical plane). Returns {ux,uy,uz,vx,vy,vz}.
     */
    private double[] userPlaneAxes(double strikeDeg, double dipDeg) {
        double az = Math.toRadians(strikeDeg);
        double dip = Math.toRadians(dipDeg);
        double ux = Math.sin(az);
        double uy = Math.cos(az);
        double dx = Math.cos(az);//horizontal direction of the dip
        double dy = -Math.sin(az);
        return new double[]{ux, uy, 0.0, -dx * Math.cos(dip), -dy * Math.cos(dip), Math.sin(dip)};
    }

    /** {smin, smax, tmin, tmax}: rectangle of the coordinates (u, v) of the plane that contains the model. */
    public double[] userPlaneRange(double x0, double y0, double z0, double strikeDeg, double dipDeg) {
        double[] a = userPlaneAxes(strikeDeg, dipDeg);
        double smin = Double.MAX_VALUE, smax = -Double.MAX_VALUE, tmin = Double.MAX_VALUE, tmax = -Double.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            double px = ((i & 1) == 0 ? xmin : xmax) - x0;
            double py = ((i & 2) == 0 ? ymin : ymax) - y0;
            double pz = ((i & 4) == 0 ? zmin : zmax) - z0;
            double s = px * a[0] + py * a[1] + pz * a[2];
            double t = px * a[3] + py * a[4] + pz * a[5];
            smin = Math.min(smin, s);
            smax = Math.max(smax, s);
            tmin = Math.min(tmin, t);
            tmax = Math.max(tmax, t);
        }
        return new double[]{smin, smax, tmin, tmax};
    }

    /**
     * Section of the model along a plane given by a point (x0, y0, z0), the strike and the dip. The result has n2 rows (v) and n1
     * columns (u) over userPlaneRange; the points of the plane that are outside of the model are NaN (not drawn).
     */
    public double[][] makeUserPlaneSection(int numvicini, int n1, int n2, double stat[], double x0, double y0, double z0,
            double strikeDeg, double dipDeg) {
        double[] a = userPlaneAxes(strikeDeg, dipDeg);
        double[] r = userPlaneRange(x0, y0, z0, strikeDeg, dipDeg);
        double ds = n1 > 1 ? (r[1] - r[0]) / (n1 - 1) : 0.0;
        double dt = n2 > 1 ? (r[3] - r[2]) / (n2 - 1) : 0.0;
        double tx = 1e-6 * (xmax - xmin) + 1e-9;
        double ty = 1e-6 * (ymax - ymin) + 1e-9;
        double tz = 1e-6 * (zmax - zmin) + 1e-9;
        double[][] h = new double[n2][n1];
        double lo = Double.MAX_VALUE;
        double hi = -Double.MAX_VALUE;
        for (int j = 0; j < n2; j++) {
            for (int i = 0; i < n1; i++) {
                double s = r[0] + i * ds;
                double t = r[2] + j * dt;
                double x = x0 + s * a[0] + t * a[3];
                double y = y0 + s * a[1] + t * a[4];
                double z = z0 + s * a[2] + t * a[5];
                if (x < xmin - tx || x > xmax + tx || y < ymin - ty || y > ymax + ty || z < zmin - tz || z > zmax + tz) {
                    h[j][i] = Double.NaN;
                    continue;
                }
                double v = makeinterpolation3D((float) x, (float) y, (float) z, numvicini);
                h[j][i] = v;
                lo = Math.min(lo, v);
                hi = Math.max(hi, v);
            }
        }
        stat[0] = lo <= hi ? lo : 0.0;
        stat[1] = lo <= hi ? hi : 0.0;
        return h;
    }

    private volatile float[] blockReach;//for each block, the distance to the farthest of its 6 nearest blocks

    /** Builds the search structure used by {@link #sampleBlocks}: call it in the event thread before sampleBlocks runs in another thread. */
    void prepareSampling() {
        if (searchmethod == 0 && nxyz > 0 && Xo != null) {
            create_cubes();
        }
    }

    private float[] reachOfBlocks() {
        float[] r = blockReach;
        if (r == null && searchmethod == 0 && nxyz > 1) {
            int k = Math.min(7, nxyz);
            r = new float[nxyz];
            for (int ib = 0; ib < nxyz; ib++) {
                float[][] d = neighbord_Hipercube((float) Xo[ib], (float) Yo[ib], (float) Zo[ib], k);
                r[ib] = d[k - 1][0];
            }
            blockReach = r;
        }
        return r;
    }

    /**
     * Values of a variable at a time step in points of the model (x, y, z real coordinates, three numbers per point).
     * neighbours = 1: value of the nearest block (the exact value of the cell of a Voronoi grid, like the cell data of ParaView);
     * more: inverse distance weighted average of the nearest blocks (smooth). With clip the points that are far from every block
     * (outside of a model that is not a box) give NaN. It does not change the state of the window, so it can run in a thread
     * once prepareSampling() has been called.
     */
    float[] sampleBlocks(float[] xyz, int n, int t, int v, int neighbours, boolean clip) {
        float[] out = new float[n];
        if (nxyz < 1 || dataArray == null) {
            java.util.Arrays.fill(out, Float.NaN);
            return out;
        }
        int k = Math.max(1, Math.min(neighbours, nxyz));
        float[] reach = clip ? reachOfBlocks() : null;
        for (int p = 0; p < n; p++) {
            float x = xyz[3 * p], y = xyz[3 * p + 1], z = xyz[3 * p + 2];
            float[][] d = searchmethod == 0 ? neighbord_Hipercube(x, y, z, k) : neighbord_brute_force(x, y, z, k);
            int nb = (int) d[0][1];
            if (reach != null && d[0][0] > reach[nb]) {
                out[p] = Float.NaN;
                continue;
            }
            double val;
            if (k == 1 || d[0][0] == 0) {
                val = dataArray[nb][t][v];
            } else {
                double sum = 0, weight = 0;
                for (int ib = 0; ib < k; ib++) {
                    double w = 1.0 / Math.pow(d[ib][0], exp_factor_estimation);
                    sum += dataArray[(int) d[ib][1]][t][v] * w;
                    weight += w;
                }
                val = sum / weight;
            }
            out[p] = (float) val;
        }
        return out;
    }

    /** True when the 2D contour plot uses the values of the blocks (BOAST: regular grid of layers) and not an interpolation. */
    boolean contourBlockMode() {
        return boastInput != null && nx > 0 && ny > 0 && nz > 0 && nxyz == nx * ny * nz;
    }

    /** Fills stat[0] (minimum) and stat[1] (maximum) of a section. */
    private void sectionStat(double[][] h, double[] stat) {
        stat[0] = h[0][0];
        stat[1] = h[0][0];
        for (double[] row : h) {
            for (double v : row) {
                stat[0] = Math.min(stat[0], v);
                stat[1] = Math.max(stat[1], v);
            }
        }
    }

    /**
     * Section of a regular grid (BOAST) with the values of the blocks, without interpolation. Same layout as
     * makeTough2Data3DXY / XZ / YZ.
     * type 0 = XY of the layer k (1..nz, "pos"), the value of the nearest block of the layer in each point;
     * type 1 = XZ of the row of blocks nearest to y=pos; type 2 = YZ of the column of blocks nearest to x=pos.
     * n1 and n2 are the numbers of points along the two axes of the section.
     */
    public double[][] makeBlockSection(int type, double pos, int n1, int n2, double stat[]) {
        int var = actualVariableToPlot;
        int t = actualTimeToPlot;
        double[][] h;
        if (type == 0) {
            int k = (int) Math.round(pos) - 1;
            k = Math.max(0, Math.min(nz - 1, k));
            h = new double[n2][n1];
            double dx = n1 > 1 ? (xmax - xmin) / (n1 - 1) : 0.0;
            double dy = n2 > 1 ? (ymax - ymin) / (n2 - 1) : 0.0;
            for (int ix = 0; ix < n1; ix++) {
                for (int iy = 0; iy < n2; iy++) {
                    double x = xmin + ix * dx;
                    double y = ymin + iy * dy;
                    double best = Double.MAX_VALUE;
                    int ibBest = k;
                    for (int i = 0; i < nx; i++) {
                        for (int j = 0; j < ny; j++) {
                            int ib = (i * ny + j) * nz + k;
                            double d = (Xo[ib] - x) * (Xo[ib] - x) + (Yo[ib] - y) * (Yo[ib] - y);
                            if (d < best) {
                                best = d;
                                ibBest = ib;
                            }
                        }
                    }
                    h[iy][ix] = dataArray[ibBest][t][var];
                }
            }
        } else {
            // row (XZ) or column (YZ) of blocks that is nearest to the position of the section
            boolean xz = type == 1;
            int nFixed = xz ? ny : nx;//number of rows / columns
            int nAlong = xz ? nx : ny;
            int bestLine = 0;
            double bestD = Double.MAX_VALUE;
            for (int line = 0; line < nFixed; line++) {
                double sum = 0.0;
                for (int a = 0; a < nAlong; a++) {
                    int ib = xz ? (a * ny + line) * nz : (line * ny + a) * nz;
                    sum += xz ? Yo[ib] : Xo[ib];
                }
                double d = Math.abs(sum / nAlong - pos);
                if (d < bestD) {
                    bestD = d;
                    bestLine = line;
                }
            }
            double h0min = xz ? xmin : ymin;
            double h0max = xz ? xmax : ymax;
            double d1 = n1 > 1 ? (h0max - h0min) / (n1 - 1) : 0.0;
            double d2 = n2 > 1 ? (zmax - zmin) / (n2 - 1) : 0.0;
            h = new double[n2][n1];
            for (int i1 = 0; i1 < n1; i1++) {
                for (int i2 = 0; i2 < n2; i2++) {
                    double u = h0min + i1 * d1;
                    double z = zmin + i2 * d2;
                    double best = Double.MAX_VALUE;
                    int ibBest = 0;
                    for (int a = 0; a < nAlong; a++) {
                        for (int k = 0; k < nz; k++) {
                            int ib = xz ? (a * ny + bestLine) * nz + k : (bestLine * ny + a) * nz + k;
                            double uo = xz ? Xo[ib] : Yo[ib];
                            double d = (uo - u) * (uo - u) + (Zo[ib] - z) * (Zo[ib] - z);
                            if (d < best) {
                                best = d;
                                ibBest = ib;
                            }
                        }
                    }
                    h[n2 - 1 - i2][i1] = dataArray[ibBest][t][var];//same orientation as makeTough2Data3DXZ / YZ
                }
            }
        }
        sectionStat(h, stat);
        return h;
    }

    public double[][] makeTough2Data3DXY(int numvicini, int n_x, int n_y, double stat[], float z) {
        double[][] hist3D;
        hist3D = new double[n_y][n_x];

        Point3f lowLeft3D = new Point3f((float)xmin, (float)ymin, (float)zmin);
        Point3f upRight3D = new Point3f((float)xmax, (float)ymax, (float)zmax);
        float dx = (upRight3D.x - lowLeft3D.x) / (n_x - 1);
        float dy = (upRight3D.y - lowLeft3D.y) / (n_y - 1);

        for (int x = 0; x < n_x; x++) {
            for (int y = 0; y < n_y; y++) {

                float xo = lowLeft3D.x + x * dx;
                float yo = lowLeft3D.y + y * dy;
                float zo = z;
                hist3D[y][x] = makeinterpolation3D(xo, yo, zo, numvicini);

            }

        }
        stat[0] = hist3D[0][0];
        stat[1] = hist3D[0][0];
        for (int x = 0; x < n_x; x++) {
            for (int y = 0; y < n_y; y++) {
                if (stat[0] >= hist3D[y][x]) {
                    stat[0] = hist3D[y][x];
                }
                if (stat[1] <= hist3D[y][x]) {
                    stat[1] = hist3D[y][x];
                }
            }

        }

        return hist3D;
    }

    public double[][] makeTough2Data3DXZ(int numvicini, int n_x, int n_z, double stat[], float y) {
        double[][] hist3D;
        hist3D = new double[n_z][n_x];

        Point3f lowLeft3D = new Point3f((float)xmin, (float)ymin, (float)zmin);
        Point3f upRight3D = new Point3f((float)xmax, (float)ymax, (float)zmax);
        float dx = (upRight3D.x - lowLeft3D.x) / (n_x - 1);
        float dz = (upRight3D.z - lowLeft3D.z) / (n_z - 1);

        for (int x = 0; x < n_x; x++) {
            for (int z = 0; z < n_z; z++) {

                float xo = lowLeft3D.x + x * dx;
                float zo = lowLeft3D.z + z * dz;
                float yo = y;
                hist3D[n_z - 1 - z][x] = makeinterpolation3D(xo, yo, zo, numvicini);
            }

        }
        stat[0] = hist3D[0][0];
        stat[1] = hist3D[0][0];
        for (int x = 0; x < n_x; x++) {
            for (int z = 0; z < n_z; z++) {
                if (stat[0] >= hist3D[z][x]) {
                    stat[0] = hist3D[z][x];
                }
                if (stat[1] <= hist3D[z][x]) {
                    stat[1] = hist3D[z][x];
                }
            }

        }

        return hist3D;
    }

    public double[][] makeTough2Data3DYZ(int numvicini, int n_y, int n_z, double stat[], float x) {
        double[][] hist3D;
        hist3D = new double[n_z][n_y];

        Point3f lowLeft3D = new Point3f((float)xmin, (float)ymin,(float) zmin);
        Point3f upRight3D = new Point3f((float)xmax, (float)ymax,(float) zmax);
        float dy = (upRight3D.y - lowLeft3D.y) / (n_y - 1);
        float dz = (upRight3D.z - lowLeft3D.z) / (n_z - 1);

        for (int y = 0; y < n_y; y++) {
            for (int z = 0; z < n_z; z++) {

                float yo = lowLeft3D.y + y * dy;
                float zo = lowLeft3D.z + z * dz;
                float xo = x;
//                    int layervicino=0;
//                    float mindist=Math.abs(Zo[0]-zo);
//                    for(int iz=0;iz<nz;iz++)
//                    {
//                        float distz=Math.abs(Zo[iz]-zo);
//                        if(mindist>distz){
//                            mindist=distz;
//                            layervicino=iz;
//                        }
//                    }
                hist3D[n_z - 1 - z][y] = makeinterpolation3D(xo, yo, zo, numvicini);

            }

        }
        stat[0] = hist3D[0][0];
        stat[1] = hist3D[0][0];
        for (int y = 0; y < n_y; y++) {
            for (int z = 0; z < n_z; z++) {
                if (stat[0] >= hist3D[z][y]) {
                    stat[0] = hist3D[z][y];
                }
                if (stat[1] <= hist3D[z][y]) {
                    stat[1] = hist3D[z][y];
                }
            }

        }

        return hist3D;
    }

    public double[][][] makeTough2Data2D(int numvicini, int n_x, int n_y, int n_z, float xyz, double stat[]) {
        double[][][] hist3D;
        hist3D = new double[n_y][n_x][n_z];

        Point3f lowLeft3D = new Point3f((float)xmin, (float)ymin, (float)zmin);
        Point3f upRight3D = new Point3f((float)xmax, (float)ymax, (float)zmax);
        float dx, dy, dz;
        dx = 0;
        dy = 0;
        dz = 0;
        float xo = 0;
        float yo = 0;
        float zo = 0;
        if (n_x == 1) {
            xo = xyz;

        } else {
            dx = (upRight3D.x - lowLeft3D.x) / (n_x - 1);
        }
        if (n_y == 1) {
            yo = xyz;
        } else {
            dy = (upRight3D.y - lowLeft3D.y) / (n_y - 1);
        }
        if (n_z == 1) {
            zo = xyz;
        } else {
            dz = (upRight3D.z - lowLeft3D.z) / (n_z - 1);
        }

        for (int x = 0; x < n_x; x++) {
            for (int y = 0; y < n_y; y++) {
                for (int z = 0; z < n_z; z++) {

                    if (n_x == 1) {
                        xo = xyz;
                    } else {
                        xo = lowLeft3D.x + x * dx;
                    }
                    if (n_y == 1) {
                        yo = xyz;
                    } else {
                        yo = lowLeft3D.y + y * dy;
                    }
                    if (n_z == 1) {
                        zo = xyz;
                    } else {
                        zo = lowLeft3D.z + z * dz;
                    }

                    hist3D[y][x][z] = makeinterpolation3D(xo, yo, zo, numvicini);

                }
            }

        }
        stat[0] = hist3D[0][0][0];
        stat[1] = hist3D[0][0][0];
        for (int x = 0; x < n_x; x++) {
            for (int y = 0; y < n_y; y++) {
                for (int z = 0; z < n_z; z++) {
                    if (stat[0] >= hist3D[y][x][z]) {
                        stat[0] = hist3D[y][x][z];
                    }
                    if (stat[1] <= hist3D[y][x][z]) {
                        stat[1] = hist3D[y][x][z];
                    }
                }
            }

        }

        return hist3D;
    }

    private double makeinterpolation2D(float xo, float yo, int layer, int n_neighbord) {
        double z = 0;

        float[][] distance = new float[nxy][2];

        for (int ib = 0; ib < nxy; ib++) {
            float x1 = (float)Xo[ib];
            float y1 = (float)Yo[ib];
            distance[ib][0] = dist(xo, yo, x1, y1);
            distance[ib][1] = ib;
        }
        sort(distance, nxy);
        if (distance[0][0] == 0) {
            z = dataArray[(int) (distance[0][1] + nxy * layer)][actualTimeToPlot][actualVariableToPlot];
        } else {
            z = 0.0f;
            float weight = 0;
            for (int ib = 0; ib < n_neighbord; ib++) {
                z = z + dataArray[(int) (distance[ib][1] + nxy * layer)][actualTimeToPlot][actualVariableToPlot] / distance[ib][0];
                weight = weight + 1.0f / distance[ib][0];
            }
            z = z / weight;
        }

        return z;
    }

    public boolean read_tough2viewer_file(File file) {
        loadedDatFile = file;

        FileInputStream fis;
        InputStreamReader InStrReader;
        BufferedReader dis;
        String linea;
        try {
            fis = new FileInputStream(file);
            InStrReader = new InputStreamReader(fis);
            dis = new BufferedReader(InStrReader);
            while ((linea = dis.readLine()) != null) {
                Tough2Viewer.dataobj.tough2viewerdatfile.add(linea);
                ParseLine(linea);
            }
            dis.close();
            int ok = 1;
        } catch (Exception ex) {
            return false;
        }
        //
        //
        //
        //
        Tough2Viewer.dataobj.set_xmin((float) xmin);
        Tough2Viewer.dataobj.set_xmax((float) xmax);
        Tough2Viewer.dataobj.set_ymin((float) ymin);
        Tough2Viewer.dataobj.set_ymax((float) ymax);
        Tough2Viewer.dataobj.set_zmin((float) zmin);
        Tough2Viewer.dataobj.set_zmax((float) zmax);
        Tough2Viewer.dataobj.set_INIT_ROI();
        return true;
    }

    public void ParseLine(String linea) {
        String[] parsedLine = JoeStringUtils1.parseSpace(linea);
        ////////////////////////////////////////
        //
        // Coded added by: 
        // Author   : Stefano Bondua' (DICAM / University of Bologna (Italy)
        // Email    : stefano.bondua@unibo.it
        // Date     : June 28th 2012
        //
        ////////////////////////////////////////
        //TOUGH2VIEWER CUSTOMIZED OUTPUT
        ////////////////////////////////////////
        //i=ID
        //q=x,y,z
        //w=number of vertex
        //p=A list of the vertices of the Voronoi cell in the format (x,y,z), relative to the particle center.
        //s=n faces
        //t=A list of bracketed sequences of vertices that make up each face
        //l=A list of normal vectors for each face.
        ///////////////////////////////////////
        ArrayList BoxData = new ArrayList();
        BoxData.add(Integer.parseInt(parsedLine[0]));//ID//POS=0
        double[] x = new double[3];
        x[0] = Double.parseDouble(parsedLine[1]);//x
        x[1] = Double.parseDouble(parsedLine[2]);//y
        x[2] = Double.parseDouble(parsedLine[3]);//z

        xmin_node = Math.min(xmin_node, x[0]);
        ymin_node = Math.min(ymin_node, x[1]);
        zmin_node = Math.min(zmin_node, x[2]);
        xmax_node = Math.max(xmax_node, x[0]);
        ymax_node = Math.max(ymax_node, x[1]);
        zmax_node = Math.max(zmax_node, x[2]);

        BoxData.add(x);//POS=1
        //parse vertex
        //TEST
        //    x=(double[])BoxData.get(1);
        //END TEST
        int number_of_vertex = Integer.parseInt(parsedLine[4]);
        BoxData.add(number_of_vertex);//POS=2
        for (int i = 0; i < number_of_vertex; i++) {
            double[] xv = new double[3];
            String trimmed = parsedLine[5 + i].substring(1, parsedLine[5 + i].length() - 1);
            String[] xx = JoeStringUtils1.parseString(trimmed, ",");
            xv[0] = Double.parseDouble(xx[0]);//x
            xv[1] = Double.parseDouble(xx[1]);//y
            xv[2] = Double.parseDouble(xx[2]);//z
            xmin = (float) Math.min(xmin, xv[0] + x[0]);
            ymin = (float) Math.min(ymin, xv[1] + x[1]);
            zmin = (float) Math.min(zmin, xv[2] + x[2]);
            xmax = (float) Math.max(xmax, xv[0] + x[0]);
            ymax = (float) Math.max(ymax, xv[1] + x[1]);
            zmax = (float) Math.max(zmax, xv[2] + x[2]);
            BoxData.add(xv);//pos=3+i
        }
        //parse FACE
        int number_of_faces = Integer.parseInt(parsedLine[5 + number_of_vertex]);
        BoxData.add(number_of_faces);//POS=4+number_of_vertex
        for (int i = 0; i < number_of_faces; i++) {
            String trimmed = parsedLine[6 + number_of_vertex + i].substring(1, parsedLine[6 + number_of_vertex + i].length() - 1);
            String[] ii = JoeStringUtils1.parseString(trimmed, ",");
            int n_of_v_for_face = ii.length;
            int[] ii_index = new int[n_of_v_for_face];
            for (int j = 0; j < n_of_v_for_face; j++) {
                ii_index[j] = Integer.parseInt(ii[j]);
            }
            BoxData.add(ii_index);//POS=5+number_of_vertex+i
        }
        //Parse normals
        for (int i = 0; i < number_of_faces; i++) {
            double[] xn = new double[3];
            String trimmed = parsedLine[6 + i + number_of_vertex + number_of_faces].substring(1, parsedLine[6 + i + number_of_vertex + number_of_faces].length() - 1);
            String[] xx = JoeStringUtils1.parseString(trimmed, ",");
            xn[0] = Double.parseDouble(xx[0]);//x
            xn[1] = Double.parseDouble(xx[1]);//y
            xn[2] = Double.parseDouble(xx[2]);//z
            BoxData.add(xn);//POS=6+number_of_vertex+number_of_faces
        }
        //it is ok?
        VoroPPData.add(BoxData);

    }

    private float[][] neighbord_brute_force(float xo, float yo, float zo, int n_neighbord) {
        float[][] vicinaggio = new float[n_neighbord + 1][2];
        for (int ib = 0; ib < n_neighbord; ib++) {

            float x1 = (float)Xo[ib];
            float y1 = (float)Yo[ib];
            float z1 = (float)Zo[ib];
            vicinaggio[ib][0] = dist(xo, yo, zo, x1, y1, z1);
            vicinaggio[ib][1] = ib;
        }
        sort(vicinaggio, n_neighbord);
        for (int ib = n_neighbord; ib < nxyz; ib++) {
            float x1 =(float) Xo[ib];
            float y1 = (float)Yo[ib];
            float z1 = (float)Zo[ib];
            float distancetemp = dist(xo, yo, zo, x1, y1, z1);
            if (distancetemp < vicinaggio[n_neighbord - 1][0]) {//this in case it is smaller than the first one: WRONG!!!!!I have to see
                //if it falls within the first n_neighbors, not only THE FIRST..!!!!

                vicinaggio[n_neighbord][0] = distancetemp;
                vicinaggio[n_neighbord][1] = ib;
                sort(vicinaggio, n_neighbord + 1);
            }

        }
        return vicinaggio;
    }

    /**
     * Index of the cube of the search structure along one axis. The value is clamped, so that a point outside the model
     * (or an axis with no extent, as in 2D models) always gives a valid cube.
     */
    private int cubeIndex(double v, double vmin, double vmax, int n) {
        double ext = vmax - vmin;
        if (!(ext > 0.0) || n <= 1) {
            return 0;
        }
        int idx = (int) Math.floor((v - vmin) / ext * n);
        if (idx < 0) {
            return 0;
        }
        return idx > n - 1 ? n - 1 : idx;
    }

    /**
     * Number of cubes along an axis, so that the cubes are about as large in all the directions that have an extent.
     * Thin models (as the reservoirs of BOAST, some tens of feet thick and thousands of feet wide) get few cubes in the
     * thin direction and many in the others, instead of a huge number of cubes.
     */
    private int cubesAlongAxis(double ext, double cubeSize) {
        if (!(ext > 0.0) || !(cubeSize > 0.0)) {
            return 1;
        }
        long n = Math.round(ext / cubeSize);
        if (n < 1) {
            return 1;
        }
        return (int) Math.min(n, 100L);
    }

    private void create_cubes() {
        if (cubecontainerdone == false) {
            double ex = xmax - xmin;
            double ey = ymax - ymin;
            double ez = zmax - zmin;
            //about 4 blocks for each cube (at most 1000 cubes)
            double target = Math.max(1.0, Math.min(1000.0, nxyz / 4.0));
            double prod = 1.0;
            int k = 0;
            if (ex > 0.0) {
                prod *= ex;
                k++;
            }
            if (ey > 0.0) {
                prod *= ey;
                k++;
            }
            if (ez > 0.0) {
                prod *= ez;
                k++;
            }
            double cubeSize = k == 0 ? 1.0 : Math.pow(prod / target, 1.0 / k);
            ni = cubesAlongAxis(ex, cubeSize);
            nj = cubesAlongAxis(ey, cubeSize);
            nk = cubesAlongAxis(ez, cubeSize);

            cubecontainer = new ArrayList[ni][nj][nk];
            for (int i_1 = 0; i_1 < ni; i_1++) {
                for (int j_1 = 0; j_1 < nj; j_1++) {
                    for (int k_1 = 0; k_1 < nk; k_1++) {
                        cubecontainer[i_1][j_1][k_1] = new ArrayList();
                    }
                }
            }
            for (int ib = 0; ib < nxyz; ib++) {
                int i = cubeIndex(Xo[ib], xmin, xmax, ni);
                int j = cubeIndex(Yo[ib], ymin, ymax, nj);
                int k_b = cubeIndex(Zo[ib], zmin, zmax, nk);
                cubecontainer[i][j][k_b].add(ib);
            }
        }
        cubecontainerdone = true;
    }

    private float[][] neighbord_Hipercube(float xo, float yo, float zo, int n_neighbord) {
        float[][] vicinaggio = new float[n_neighbord + 1][2];
        //determine which cube it is (a point outside the model falls in the nearest cube on the border)
        int i = cubeIndex(xo, xmin, xmax, ni);
        int j = cubeIndex(yo, ymin, ymax, nj);
        int k = cubeIndex(zo, zmin, zmax, nk);
        double sx = (xmax - xmin) / ni;
        double sy = (ymax - ymin) / nj;
        double sz = (zmax - zmin) / nk;

        int distance_ring = 1;
        int n_iniz = 0;
        while (true) {
            int start_i = max(0, i - distance_ring);
            int stop_i = min(i + distance_ring, ni - 1);
            int start_j = max(0, j - distance_ring);
            int stop_j = min(j + distance_ring, nj - 1);
            int start_k = max(0, k - distance_ring);
            int stop_k = min(k + distance_ring, nk - 1);
            //the nearest blocks in the box of cubes
            n_iniz = 0;
            for (int i_1 = start_i; i_1 <= stop_i; i_1++) {
                for (int j_1 = start_j; j_1 <= stop_j; j_1++) {
                    for (int k_1 = start_k; k_1 <= stop_k; k_1++) {
                        for (int i_cube = 0; i_cube < cubecontainer[i_1][j_1][k_1].size(); i_cube++) {
                            int ib = (Integer) cubecontainer[i_1][j_1][k_1].get(i_cube);
                            double distancetemp = dist((double) xo, (double) yo, (double) zo, Xo[ib], Yo[ib], Zo[ib]);
                            if (n_iniz < n_neighbord) {
                                vicinaggio[n_iniz][0] = (float) distancetemp;
                                vicinaggio[n_iniz][1] = ib;
                                n_iniz++;
                                if (n_iniz >= n_neighbord) {
                                    sort(vicinaggio, n_neighbord);
                                }
                            } else if (distancetemp < vicinaggio[n_neighbord - 1][0]) {
                                vicinaggio[n_neighbord][0] = (float) distancetemp;
                                vicinaggio[n_neighbord][1] = ib;
                                sort(vicinaggio, n_neighbord + 1);
                            }
                        }
                    }
                }
            }
            boolean everything = start_i == 0 && start_j == 0 && start_k == 0
                    && stop_i == ni - 1 && stop_j == nj - 1 && stop_k == nk - 1;
            if (everything) {
                break;
            }
            if (n_iniz >= n_neighbord) {
                //the result is exact when the farthest of the neighbors is closer than any face of the box that is not
                //the border of the model (a block outside the box cannot be nearer)
                double covered = Double.MAX_VALUE;
                if (start_i > 0) {
                    covered = Math.min(covered, xo - (xmin + start_i * sx));
                }
                if (stop_i < ni - 1) {
                    covered = Math.min(covered, (xmin + (stop_i + 1) * sx) - xo);
                }
                if (start_j > 0) {
                    covered = Math.min(covered, yo - (ymin + start_j * sy));
                }
                if (stop_j < nj - 1) {
                    covered = Math.min(covered, (ymin + (stop_j + 1) * sy) - yo);
                }
                if (start_k > 0) {
                    covered = Math.min(covered, zo - (zmin + start_k * sz));
                }
                if (stop_k < nk - 1) {
                    covered = Math.min(covered, (zmin + (stop_k + 1) * sz) - zo);
                }
                if (vicinaggio[n_neighbord - 1][0] <= covered) {
                    break;
                }
            }
            distance_ring++;
        }
        if (n_iniz < n_neighbord) {
            //fewer blocks than neighbors: the callers never ask for more than the number of blocks (see makeinterpolation3D)
            sort(vicinaggio, n_iniz);
        }
        return vicinaggio;
    }

    private void getRing() {

    }

    private double makeinterpolation3D(float xo, float yo, float zo, int n_neighbord) {
        double z = 0;
        float[][] distance;
        n_neighbord = Math.min(n_neighbord, nxyz);//never more neighbors than blocks
        if (n_neighbord < 1) {
            return 0.0;
        }
        if (searchmethod == 0) {
            create_cubes();
            distance = neighbord_Hipercube(xo, yo, zo, n_neighbord);

        } else {
            distance = neighbord_brute_force(xo, yo, zo, n_neighbord);
        }
        //comparison

//        for (int ii=0;ii<n_neighbord;ii++){
//            if(distance[ii][1]!=distance1[ii][1])
//                {
//                    String out="hiper="+Float.toString(distance[ii][1])+"brute="+Float.toString(distance1[ii][1]);
//                    System.out.print(out);
//                    System.out.print("");
//                    String out2=Float.toString(xo)+Float.toString(yo)+Float.toString(zo);
//                    System.out.println(out2);
//                    float[][] temp=neighbord_Hipercube(xo,yo,zo,n_neighbord);
//                }
//            
//        }
        /////////////////
        if (distance[0][0] == 0) {
            z = dataArray[(int) (distance[0][1])][actualTimeToPlot][actualVariableToPlot];
        } else {
            z = 0.0f;
            double weight = 0;
            for (int ib = 0; ib < n_neighbord; ib++) {
                z = z + dataArray[(int) (distance[ib][1])][actualTimeToPlot][actualVariableToPlot] / Math.pow(distance[ib][0], exp_factor_estimation);
                weight = weight + 1.0f / Math.pow((double) distance[ib][0], exp_factor_estimation);
            }
            z = z / weight;
        }
        return z;
    }

    private double[] makeinterpolation4D(float xo, float yo, float zo, int n_neighbord) {
        double[] z = new double[TimeSteps];
        float[][] distance;
        n_neighbord = Math.min(n_neighbord, nxyz);//never more neighbors than blocks
        if (n_neighbord < 1) {
            return z;
        }
        if (searchmethod == 0) {
            create_cubes();
            distance = neighbord_Hipercube(xo, yo, zo, n_neighbord);

        } else {
            distance = neighbord_brute_force(xo, yo, zo, n_neighbord);
        }
        //comparison

//        for (int ii=0;ii<n_neighbord;ii++){
//            if(distance[ii][1]!=distance1[ii][1])
//                {
//                    String out="hiper="+Float.toString(distance[ii][1])+"brute="+Float.toString(distance1[ii][1]);
//                    System.out.print(out);
//                    System.out.print("");
//                    String out2=Float.toString(xo)+Float.toString(yo)+Float.toString(zo);
//                    System.out.println(out2);
//                    float[][] temp=neighbord_Hipercube(xo,yo,zo,n_neighbord);
//                }
//            
//        }
        /////////////////
        for (int t = 0; t < TimeSteps; t++) {
            if (distance[0][0] == 0) {
                z[t] = dataArray[(int) (distance[0][1])][t][actualVariableToPlot];
            } else {
                z[t] = 0.0f;
                double weight = 0;
                for (int ib = 0; ib < n_neighbord; ib++) {
                    z[t] = z[t] + dataArray[(int) (distance[ib][1])][t][actualVariableToPlot] / Math.pow(distance[ib][0], exp_factor_estimation);
                    weight = weight + 1.0f / Math.pow((double) distance[ib][0], exp_factor_estimation);
                }
                if (weight == 0) {
                    z[t] = -1234.1234;
                } else {
                    z[t] = z[t] / weight;
                }

            }
        }
        return z;

    }

    private float dist(float xo, float yo, float x1, float y1) {
        return (float) Math.sqrt((x1 - xo) * (x1 - xo) + (y1 - yo) * (y1 - yo));
    }
    private double dist(double xo, double yo, double x1, double y1) {
        return Math.sqrt((x1 - xo) * (x1 - xo) + (y1 - yo) * (y1 - yo));
    }
    private float dist(float xo, float yo, float zo, float x1, float y1, float z1) {
        return (float) Math.sqrt((x1 - xo) * (x1 - xo) + (y1 - yo) * (y1 - yo) + (z1 - zo) * (z1 - zo));
    }
private double dist(double xo, double yo, double zo, double x1, double y1, double z1) {
        return Math.sqrt((x1 - xo) * (x1 - xo) + (y1 - yo) * (y1 - yo) + (z1 - zo) * (z1 - zo));
    }
    void sort(int a[]) {
        int lenght = a.length;

        for (int i1 = 0; i1 < lenght; i1++) {
            for (int i2 = i1 + 1; i2 < lenght; i2++) {
                if (a[i2] < a[i1]) {

                    int temp = a[i1];
                    a[i1] = a[i2];
                    a[i2] = temp;

                }
            }
        }
    }

    void sort(float a[][], int lenght) {
        for (int i1 = 0; i1 < lenght; i1++) {
            for (int i2 = i1 + 1; i2 < lenght; i2++) {
                if (a[i2][0] < a[i1][0]) {
                    for (int i3 = 0; i3 < 2; i3++) {
                        float temp = a[i1][i3];
                        a[i1][i3] = a[i2][i3];
                        a[i2][i3] = temp;
                    }
                }
            }
        }
    }

    void sort(double a[][], int lenght) {
        for (int i1 = 0; i1 < lenght; i1++) {
            for (int i2 = i1 + 1; i2 < lenght; i2++) {
                if (a[i2][0] < a[i1][0]) {
                    for (int i3 = 0; i3 < 2; i3++) {
                        double temp = a[i1][i3];
                        a[i1][i3] = a[i2][i3];
                        a[i2][i3] = temp;
                    }
                }
            }
        }
    }

    void sort_array(double a[][]) {
        int n_row = a.length;
        int n_col = a[0].length;
        for (int i1 = 0; i1 < n_row; i1++) {
            for (int i2 = i1 + 1; i2 < n_row; i2++) {
                if (a[i2][0] < a[i1][0]) {
                    for (int i3 = 0; i3 < n_col; i3++) {
                        double temp = a[i1][i3];
                        a[i1][i3] = a[i2][i3];
                        a[i2][i3] = temp;
                    }
                }
            }
        }
    }

    private double[][] makeIsoSurface(float isoquota, double[][][] hist3D, int n_x, int n_y, int n_z) {
        double[][] ht2d = new double[n_y][n_x];
        ArrayList famiglietutte = new ArrayList();
        Point3f lowLeft3D = new Point3f((float)xmin, (float)ymin,(float) zmin);
        Point3f upRight3D = new Point3f((float)xmax, (float)ymax, (float)zmax);
        float dx = (upRight3D.x - lowLeft3D.x) / (n_x - 1);
        float dy = (upRight3D.y - lowLeft3D.y) / (n_y - 1);
        float dz = (upRight3D.z - lowLeft3D.z) / (n_z - 1);
        for (int x = 0; x < n_x; x++) {
            for (int y = 0; y < n_y; y++) {
                ht2d[y][x] = zmin;
                for (int z = 0; z < n_z - 1; z++) {
                    float zo = (float)zmin + dz * z;

                    if (hist3D[y][x][z] >= isoquota && hist3D[y][x][z + 1] < isoquota) {
                        double delta = Math.abs(hist3D[y][x][z] - hist3D[y][x][z + 1]);
                        double start = hist3D[y][x][z + 1];
                        double percent = (isoquota - start) / delta;
                        if (percent < 0 || percent > 1.0f) {
                            int houstonwegetaproblem = 1;
                        }
                        double deltaz = dz * percent;

                        double zz = zo + deltaz;
                        ht2d[y][x] = zz;
                        int[] pointsindex = {y, x, z, y, x, z + 1};
                        famiglietutte.add(pointsindex);
                        famiglietutte.add(zz);

                    }
                    if (hist3D[y][x][z + 1] >= isoquota && hist3D[y][x][z] < isoquota) {
                        double delta = Math.abs(hist3D[y][x][z] - hist3D[y][x][z + 1]);
                        double start = hist3D[y][x][z];
                        double deltaz = dz * (isoquota - start) / delta;

                        double zz = zo - deltaz;
                        ht2d[y][x] = zz;
                        int[] pointsindex = {y, x, z, y, x, z + 1};
                        famiglietutte.add(pointsindex);
                        famiglietutte.add(zz);
                    }

                }
            }

        }
        int n_fami = famiglietutte.size();
        return ht2d;
    }

    void minmaxDataArray(int timestep, int variable, double stat[]) {
        //minmax=new float[2];
        //index1: n_block
        //index2: timestep
        //index3: variable
        //stat[0]=min
        //stat[1]=max
        //stat[2]=mean
        //stat[3]=std
        double mean = 0;
        double std = 0;
        stat[0] = dataArray[0][0][variable];
        stat[1] = dataArray[0][0][variable];

        for (int i_b = 1; i_b < nxyz; i_b = i_b + 1) {
            mean = mean + dataArray[i_b][timestep][variable];
            std = std + dataArray[i_b][timestep][variable] * dataArray[i_b][timestep][variable];
            if (stat[0] >= dataArray[i_b][timestep][variable]) {
                stat[0] = dataArray[i_b][timestep][variable];
            }
            if (stat[1] <= dataArray[i_b][timestep][variable]) {
                stat[1] = dataArray[i_b][timestep][variable];
            }
        }

        mean = mean / (nxyz);
        std = std / (nxyz);
        std = std - mean * mean;
        std = Math.sqrt(std);
        stat[2] = (float) mean;
        stat[3] = (float) std;
    }

    private static Object resizeArray(Object oldArray, int newSize) {
        int oldSize = java.lang.reflect.Array.getLength(oldArray);
        Class elementType = oldArray.getClass().getComponentType();
        Object newArray = java.lang.reflect.Array.newInstance(
                elementType, newSize);
        int preserveLength = Math.min(oldSize, newSize);
        if (preserveLength > 0) {
            System.arraycopy(oldArray, 0, newArray, 0, preserveLength);
        }
        // USE//
//   int[] a = {1,2,3};
//   a = (int[])resizeArray(a,5);
//   a[3] = 4;
//   a[4] = 5;
//   for (int i=0; i<a.length; i++)
//      System.out.println (a[i]);
        return newArray;

    }

    void minmaxXYPlaneDataArray(int timestep, int variable, double minZ[], double maxZ[]) {
        //minmax=new float[2];
        int i_b = 0;

        for (int iz = 0; iz < nz; iz = iz + 1) {
            minZ[iz] = dataArray[iz][timestep][variable];
            maxZ[iz] = dataArray[iz][timestep][variable];

            for (int ix = 0; ix < nx; ix = ix + 1) {

                for (int iy = 0; iy < ny; iy = iy + 1) {

                    i_b = (iz) + (iy) * nz + ix * ny * nz;
                    if (minZ[iz] >= dataArray[i_b][timestep][variable]) {
                        minZ[iz] = dataArray[i_b][timestep][variable];
                    }
                    if (maxZ[iz] <= dataArray[i_b][timestep][variable]) {
                        maxZ[iz] = dataArray[i_b][timestep][variable];
                    }
                }
            }
        }
    }
}
