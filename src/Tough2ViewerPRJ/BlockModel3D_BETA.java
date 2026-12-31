/*
 * $RCSfile: SwingInteraction.java,v $
 *
 * Copyright (c) 2007 Sun Microsystems, Inc. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * - Redistribution of source code must retain the above copyright
 *   notice, this list of conditions and the following disclaimer.
 *
 * - Redistribution in binary form must reproduce the above copyright
 *   notice, this list of conditions and the following disclaimer in
 *   the documentation and/or other materials provided with the
 *   distribution.
 *
 * Neither the name of Sun Microsystems, Inc. or the names of
 * contributors may be used to endorse or promote products derived
 * from this software without specific prior written permission.
 *
 * This software is provided "AS IS," without a warranty of any
 * kind. ALL EXPRESS OR IMPLIED CONDITIONS, REPRESENTATIONS AND
 * WARRANTIES, INCLUDING ANY IMPLIED WARRANTY OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE OR NON-INFRINGEMENT, ARE HEREBY
 * EXCLUDED. SUN MICROSYSTEMS, INC. ("SUN") AND ITS LICENSORS SHALL
 * NOT BE LIABLE FOR ANY DAMAGES SUFFERED BY LICENSEE AS A RESULT OF
 * USING, MODIFYING OR DISTRIBUTING THIS SOFTWARE OR ITS
 * DERIVATIVES. IN NO EVENT WILL SUN OR ITS LICENSORS BE LIABLE FOR
 * ANY LOST REVENUE, PROFIT OR DATA, OR FOR DIRECT, INDIRECT, SPECIAL,
 * CONSEQUENTIAL, INCIDENTAL OR PUNITIVE DAMAGES, HOWEVER CAUSED AND
 * REGARDLESS OF THE THEORY OF LIABILITY, ARISING OUT OF THE USE OF OR
 * INABILITY TO USE THIS SOFTWARE, EVEN IF SUN HAS BEEN ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGES.
 *
 * You acknowledge that this software is not designed, licensed or
 * intended for use in the design, construction, operation or
 * maintenance of any nuclear facility.
 *
 * $Revision: 1.2 $
 * $Date: 2007/02/09 17:21:53 $
 * $State: Exp $
 */

package Tough2ViewerPRJ;

import com.sun.j3d.utils.behaviors.vp.OrbitBehavior;
import com.sun.j3d.utils.geometry.ColorCube;
import com.sun.j3d.utils.universe.*;
import Tough2ViewerPRJ.MeshGen.SetBounds;
import static Tough2ViewerPRJ.NewOkCancelDialog.RET_OK;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import javax.media.j3d.*;
import javax.vecmath.*;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Date;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.concurrent.ForkJoinPool;
import javax.imageio.ImageIO;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;

/**
 * Simple Java 3D test program created in NetBeans to illustrate interacting
 with a Java 3D ModelScene graph from an Swing-based program.
 */
public class BlockModel3D_BETA extends javax.swing.JFrame {
    public float xmin,xmax,ymin,ymax,zmin,zmax,xmin_v,ymin_v,zmin_v;
    private SimpleUniverse ModelUniverse = null;
    private BranchGroup ModelScene = null;
    private BranchGroup ModelobjRoot;
    private String fontName = "TestFont";
    private String textString = " ";//OrientedShape3D by stebond
    private String textString1 = " ";
    float sl = textString.length();
    float riduzione;
    float campo = 1.0f;
    private int num_vertex = 0;
    VoronoiBox shapeBox[];
    VoronoiPlusPlusBox1 myVorPlusPlusBox[];
    Switch posSwitchBox;
    BitSet posMaskBox;
    Switch posSwitchPolyShapes;
    BitSet posMaskPolyShapes;
    Switch posSwitchSurfaceShapes;
    BitSet posMaskSurfaceShapes;
     private OffScreenCanvas3D offScreenCanvas3D;
    private static final int OFF_SCREEN_SCALE = 2;
    PickHighlightBehaviorVoronoi_BETA pickBeh;
     PickHighlightBehaviorVoronoi_BETA pickBeh1;
    private boolean initcompleted = false;
    Switch posSwitchLigthModel;
    BitSet posMaskLigthModel;
    Switch posSwitchLigthScale;
    BitSet posMaskLigthScale;
    BitSet posMaskAxis;
    Switch posSwitchAxis;
    Switch posSwitchCoordAxes;
    BitSet posMaskCoordAxes;
    public XYScatterPlotVoronoi Model2D;
    private DirectionalLight lgt1;
    private DirectionalLight lgt2;
    private DirectionalLight lgt3;
    private DirectionalLight lgt1Scale;
    private DirectionalLight lgt2Scale;
    private DirectionalLight lgt3Scale;
    private AmbientLight aLgt;
    private AmbientLight aLgtScale;
    private float[][] myIndexArrayZ;
    private float[][] myIndexArrayX;
    Color3f colore[];
    Background bgNode;
    private SetVoi SET_VOIWindow;
    public AdvancedBlockSelection3D AdvancedBlockSelection3D_window;
    private SurfaceControlBM3DB mySrfCtrl;
    private RotateBehaviorZ awtBehaviorZ;
    public ArrayList selected_blocks;
    private int[] surface_index;
    private MultiplePolyLine3D PolyShape3D[];
    private Surface_Generic_Shape3D[] Surfaces_Generic_Shape3D;
    private Surface_Raster_Shape3D[] SurfaceShape3D;
    private Surface_PLY_Shape3D[] SurfaceShape3DPLY;
    private TransformGroup objTrans;
    private RotateBehavior awtBehavior;
    private Group group;
    private int totalshape=0;
    private TransformGroup BoxTrans[];
    private BoundingBox3D BoundingBox;
    // Scene tree (eye icons) and visibility of the objects it controls
    private SceneTreeSupport sceneTree;
    private Switch posSwitchBound;
    private BitSet posMaskBound;
    private boolean boundVisible = true;
    private Switch posSwitchBlocks;
    private BitSet posMaskBlocks;
    private boolean blocksVisible = true;
    private PathLines3D pathNode;//pathlines of the scene (null if none)
    private IsoSurfaceLayer isoLayer;//isosurfaces of the variable shown (settings: toolbar button)
    private javax.swing.JButton jBtnIsoSurface;
    private SlicePlaneLayer sliceLayer;//slice planes colored with the variable shown (toolbar button)
    private javax.swing.JButton jBtnSlicePlane;
    private final javax.swing.JLabel blockInfoLabel = new javax.swing.JLabel();//information of the selected block
    //ArrayList myLocalData;
    KeyboardInput keyboard;
    MouseInput1BM3DB mouse;
    public float scalefactor;
    private BranchGroup BoundingBoxBranchGroup;
    
    Canvas3D ModelCanvas3D;
    ViewingPlatform ModelViewingPlatform;
   
    private ArrayList surfacearray;
    String FilePathString;
    int[] rocktype;
    ArrayList TotalLinePoints=new ArrayList();
    public BlockModel3D_BETA() {
        // Initialize the GUI components
        JPopupMenu.setDefaultLightWeightPopupEnabled(false);
        initComponents();
        customizeFrame();
        this.setTitle("3D Block Model (beta)");
        
        // Create Canvas3D and SimpleUniverse; add canvas to drawing panel
        //Default values:
        xmin=0.0f;
        xmax=1000.0f;
        ymin=0.0f;
        ymax=1000.0f;
        zmin=0.0f;
        zmax=1000.0f;
        xmin_v=-0.5f;
        ymin_v=-0.5f;
        zmin_v=-0.5f;
        scalefactor=1.0f/xmax;
        //myLocalData=AllData;
        surfacearray=new ArrayList();
        ModelCanvas3D = createUniverse();
        drawingPanel.add(ModelCanvas3D, java.awt.BorderLayout.CENTER);

        // Create the content branch and add it to the universe
        //scene = createSceneGraph_originale();
        ModelScene = createSceneGraphModel();
        //ModelUniverse = new SimpleUniverse(ModelCanvas3D);
        // add mouse behaviors to the ViewingPlatform
        ModelViewingPlatform = ModelUniverse.getViewingPlatform();
        // This will move the ViewPlatform back a bit so the
        // objects in the ModelScene can be viewed.
        ModelUniverse.getViewingPlatform().setNominalViewingTransform();
        // add ModelOrbit behavior to the viewing platform
        OrbitBehavior ModelOrbit = new OrbitBehavior(ModelCanvas3D, OrbitBehavior.REVERSE_ALL);
        //ModelOrbit.setZoomFactor(.001f);
        campo = Tough2Viewer.dataobj.get_Campo();
        BoundingSphere ModelBounds = new BoundingSphere(new Point3d(0.0, 0.0, 0.0), 100.0 * campo * 2.0);
        ModelOrbit.setSchedulingBounds(ModelBounds);
        ModelViewingPlatform.setViewPlatformBehavior(ModelOrbit);
//        createOffScreenCanvas(ModelCanvas3D);
        ModelUniverse.addBranchGraph(ModelScene);
        
        //slider
        jSlider1.setPaintTicks(true);
        jSlider1.setMinimum(0);
        int MajorTickSpacing=Tough2Viewer.dataobj.max((int)Tough2Viewer.dataobj.get_TimeSteps()/10,1);
        if(Tough2Viewer.dataobj.get_TimeSteps()>1)
        { 
                jSlider1.setMaximum(Math.max(Tough2Viewer.dataobj.get_TimeSteps() - 1,0));
                
                jSlider1.setMajorTickSpacing(MajorTickSpacing);
                jSlider1.setMinorTickSpacing(1);
        }
        else
        {
            // no results (e.g. an empty grid): only the time step 0 exists
            jSlider1.setMaximum(0);
            jSlider1.setEnabled(false);
        }
       
        jSlider1.setValue(0);
        Font font = new Font("Serif", Font.ITALIC, 15);
        jSlider1.setFont(font);
        jSlider1.setSnapToTicks(true);
        SliderLabels.applyTime(jSlider1);//limited number of labels, first and last always shown
        String Tooltip = Float.toString(Tough2Viewer.dataobj.get_Times(0)) + Tough2Viewer.dataobj.time_UM;
        jSlider1.setToolTipText(SliderLabels.timeText(jSlider1.getValue()));
        jSlider1.setPaintLabels(true);
      
//        slider.setUnitIncrement(1);

        String values[] = Tough2Viewer.dataobj.getVariableNamesOfGroup(0);
        //chooseVariable = new JComboBox(values);
        chooseVariable.setModel(new javax.swing.DefaultComboBoxModel<>(values));
        chooseVariable.setSelectedIndex(0);
        VariableGroupSupport.refreshAppearance(appMaterialColor, "Rocktype");//Variable, Rocktype and, if the model has them, GENER and GOFT
        keyboard = new KeyboardInput();
        ModelCanvas3D.addKeyListener(keyboard);
        mouse = new MouseInput1BM3DB();
        ModelCanvas3D.addMouseMotionListener(mouse);
        ModelCanvas3D.addMouseListener(mouse);
        addKeyListener(keyboard);
        jPanel1.addKeyListener(keyboard);
        selected_blocks = new ArrayList();
        initcompleted = true;
        sceneTree = new SceneTreeSupport(jTree1, createSceneTreeHost());
        
    }

  public BranchGroup createSceneGraphModel() {

        // Create the root of the branch graph
        ModelobjRoot = new BranchGroup();
        ModelobjRoot.setCapability(BranchGroup.ALLOW_CHILDREN_WRITE);
        ModelobjRoot.setCapability(BranchGroup.ALLOW_DETACH);
        ModelobjRoot.setCapability(Group.ALLOW_CHILDREN_EXTEND);
        ModelobjRoot.setCapability(Group.ALLOW_CHILDREN_READ);
        ModelobjRoot.setCapability(Group.ALLOW_CHILDREN_WRITE);

        TransformGroup textTransformGroup = new TransformGroup();
        Transform3D textTransform = new Transform3D();
        // Assuming uniform size chars, set scale to fit string in view
        float f_test;
        f_test = 1.20f / sl;
        textTransform.setScale(f_test);
        textTransformGroup.setTransform(textTransform);

        // Create the transform group node and initialize it to the
        // identity.  Enable the TRANSFORM_WRITE capability so that
        // our behavior code can modify it at runtime.  Add it to the
        // root of the subgraph.
        TransformGroup objTrans = new TransformGroup();
        objTrans.setCapability(TransformGroup.ALLOW_TRANSFORM_WRITE);
        objTrans.setCapability(TransformGroup.ALLOW_TRANSFORM_READ);
        objTrans.setCapability(TransformGroup.ENABLE_PICK_REPORTING);
        ModelobjRoot.addChild(objTrans);
        campo = Tough2Viewer.dataobj.get_Campo();
        awtBehaviorZ = new RotateBehaviorZ(objTrans);
        BoundingSphere bounds
                = new BoundingSphere(new Point3d(0.0, 0.0, 0.0), 100.0 * campo * 2);
        awtBehaviorZ.setSchedulingBounds(bounds);
        ModelobjRoot.addChild(awtBehaviorZ);
        Appearance apText = new Appearance();
        Material m = new Material();
        m.setLightingEnable(true);
        apText.setMaterial(m);
// create 3D text
        Font3D f3d = new Font3D(new Font(fontName, Font.PLAIN, 2), new FontExtrusion());

        Point3f textPt = new Point3f(-1.0f, -1.0f, -1.0f);
        Text3D textText3D = new Text3D(f3d, textString, textPt);
        OrientedShape3D textShape = new OrientedShape3D();
        textShape.setGeometry(textText3D);
        textShape.setAppearance(apText);

        textShape.setAlignmentMode(OrientedShape3D.ROTATE_ABOUT_POINT);
        // text is centered around 0, 3, 0.  Make it rotate around 0,5,0
        Point3f rotationPt = new Point3f(0.0f, 5.0f, 0.0f);
        textShape.setRotationPoint(rotationPt);
        textTransformGroup.addChild(textShape);

        colore = Tough2Viewer.dataobj.getColo3fscale();
        Tough2Viewer.dataobj.set_INIT_ROI();
        posSwitchBox = new Switch(Switch.CHILD_MASK);  //
        posSwitchBox.setCapability(Switch.ALLOW_SWITCH_READ);
        posSwitchBox.setCapability(Switch.ALLOW_SWITCH_WRITE);
        // Create the bit masks
        posMaskBox = new BitSet();

        double contrazione = Tough2Viewer.dataobj.get_ShrinkFactor();
        double Zfactor = Tough2Viewer.dataobj.get_Zfactor();
        campo = Tough2Viewer.dataobj.get_Campo();
        float lx, ly, lz, lmax;
        lx =(float)( Tough2Viewer.dataobj.get_xmax() - Tough2Viewer.dataobj.get_xmin());
        ly =(float)( Tough2Viewer.dataobj.get_ymax() - Tough2Viewer.dataobj.get_ymin());
        lz = (float)(Tough2Viewer.dataobj.get_zmax() - Tough2Viewer.dataobj.get_zmin());
        double xminR = Tough2Viewer.dataobj.get_xmin();
        double yminR = Tough2Viewer.dataobj.get_ymin();
        double zminR = Tough2Viewer.dataobj.get_zmin();
        lmax = lx;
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
        riduzione = campo / lmax;
        xmin = -0.5f * campo * lx / lmax;
        xmax = 0.5f * campo * lx / lmax;
        ymin = -0.5f * campo * ly / lmax;
        ymax = 0.5f * campo * ly / lmax;
        zmin = -0.5f * campo * lz / lmax * (float) Zfactor;
        zmax = 0.5f * campo * lz / lmax * (float) Zfactor;

        int nxyz = Tough2Viewer.dataobj.get_nxyz();

        // nz=1;
        if (Tough2Viewer.dataobj.ID_grid_type < 2) {
            shapeBox = new VoronoiBox[nxyz];
        } else {
            myVorPlusPlusBox = new VoronoiPlusPlusBox1[nxyz];
        }

        BoxTrans = new TransformGroup[nxyz];

        double variableMinMax[];
        variableMinMax = new double[4];
        double rangeVariable;
        variableMinMax[0] = Tough2Viewer.dataobj.get_GlobalScale(0, 0);
        variableMinMax[1] = Tough2Viewer.dataobj.get_GlobalScale(0, 1);

        rangeVariable = variableMinMax[1] - variableMinMax[0];
        if (rangeVariable <= 0) {
            rangeVariable = 1.0f;
        }
        ArrayList[] voronoiGeometryBox = new ArrayList[0];
        if (Tough2Viewer.dataobj.ID_grid_type == 0) {
            voronoiGeometryBox = Tough2Viewer.dataobj.GetRegularGeometryBox();

        } else if (Tough2Viewer.dataobj.ID_grid_type == 1) {
            voronoiGeometryBox = Tough2Viewer.dataobj.GetvoronoiGeometryBox();
        }

        int timestep = Tough2Viewer.dataobj.get_actualTimeToPlot();
        int variablename = Tough2Viewer.dataobj.get_actualVariableToPlot();
        int num_block = 0;
//   if(Tough2Viewer.dataobj.ID_grid_type==2){
//       int t2vdat=Tough2Viewer.dataobj.VoroPPData.size();
//       nxyz=Math.min(t2vdat,nxyz);
//   }

        for (int i_b = 0; i_b < nxyz; i_b = i_b + 1) {
            if(i_b==7574)
            {
                int vediamo_che_succede_qui=0;
                
            }
            float scalecolor = (float) (colore.length - 1);
            int color_index = (int) ((Tough2Viewer.dataobj.get_dataArray(num_block, timestep, variablename) - variableMinMax[0]) / (rangeVariable) * scalecolor);
            if (color_index > scalecolor) {
                
                color_index = colore.length - 1;
            }
            if (color_index < 0) {
               
                color_index = 0;
            }

            double xo = (double) ((Tough2Viewer.dataobj.get_Xo(i_b) - Tough2Viewer.dataobj.get_xmin()) * riduzione + xmin);
            double yo = (double) ((Tough2Viewer.dataobj.get_Yo(i_b) - Tough2Viewer.dataobj.get_ymin()) * riduzione + ymin);
            double zo = (Tough2Viewer.dataobj.get_Zo(i_b) - Tough2Viewer.dataobj.get_zmin()) * riduzione * (float) Zfactor + zmin;
            Transform3D BoxMat = new Transform3D();
            BoxTrans[num_block] = new TransformGroup(BoxMat);
            BoxMat.set(new Vector3d(xo, yo, zo));
            BoxTrans[num_block].setTransform(BoxMat);
            BoxTrans[num_block].setCapability(TransformGroup.ALLOW_TRANSFORM_READ);// this raises an error
            BoxTrans[num_block].setCapability(TransformGroup.ALLOW_TRANSFORM_WRITE);

            //
            // This code avoids the problem of creating a traditional Box shape, which is very limiting
            //
            //
            //number of vertices=numvertex
            // vertex coordinates vertices[]
            //From here I read the geometry.....
            if (Tough2Viewer.dataobj.ID_grid_type < 2) 
            {
                int numvertex = voronoiGeometryBox[i_b].size() - 1;
                num_vertex = num_vertex + numvertex;
                double[][] vertices = new double[numvertex][2];
                double[] theta = new double[numvertex];
                for (int i = 0; i < numvertex; i++) {
                    Point2d temp = (Point2d) voronoiGeometryBox[i_b].get(i + 1);
                    vertices[i][0] = (temp.x - Tough2Viewer.dataobj.get_xmin()) * riduzione + xmin;
                    vertices[i][1] = (temp.y - Tough2Viewer.dataobj.get_ymin()) * riduzione + ymin;
                    double deltax = vertices[i][0] - xo;
                    double deltay = vertices[i][1] - yo;
                    double r = Math.sqrt(deltax * deltax + deltay * deltay);
                    theta[i] = Math.atan2(deltay, deltax);
                    if (theta[i] < 0) {
                        theta[i] = theta[i] + 2 * Math.PI;
                    }
                    vertices[i][0] = r * Math.cos(theta[i]) * contrazione;
                    vertices[i][1] = r * Math.sin(theta[i]) * contrazione;
                }
                //////////////////////////////////////////////////////////////////
                //check and sort the vertices counterclockwise........
                ////////////////////////////////////////////////////
                for (int jj = 0; jj < numvertex; jj++) {
                    for (int ii = jj; ii < numvertex; ii++) {
                        if (theta[jj] > theta[ii]) {
                            double temptheta = theta[jj];
                            theta[jj] = theta[ii];
                            theta[ii] = temptheta;
                            double tempX = vertices[jj][0];
                            vertices[jj][0] = vertices[ii][0];
                            vertices[ii][0] = tempX;
                            double tempY = vertices[jj][1];
                            vertices[jj][1] = vertices[ii][1];
                            vertices[ii][1] = tempY;
                        }//end if
                    }//end for
                }//end for
                float dimz_bottom = Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i_b) * riduzione * (float) contrazione * (float) Zfactor;
                float dimz_top = Tough2Viewer.dataobj.get_DimBlockZ_Top(i_b) * riduzione * (float) contrazione * (float) Zfactor;
                if (dimz_bottom < 0.001) {//correction for thicknesses that are too small
                    dimz_bottom = 0.001f;
                }

                shapeBox[num_block] = new VoronoiBox(numvertex, vertices, dimz_bottom,dimz_top);
                shapeBox[num_block].setCapability(Shape3D.ALLOW_APPEARANCE_READ);
                shapeBox[num_block].setCapability(Shape3D.ALLOW_APPEARANCE_WRITE);
                shapeBox[num_block].setCapability(Shape3D.ALLOW_GEOMETRY_READ);
                shapeBox[num_block].setCapability(Shape3D.ALLOW_GEOMETRY_WRITE);
                ID id = new ID(num_block);
                shapeBox[num_block].setUserData(id);
            } else if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                ArrayList singleBox = (ArrayList) Tough2Viewer.dataobj.VoroPPData.get(i_b);
                Color3f objColor = colore[color_index];
                myVorPlusPlusBox[num_block] = new VoronoiPlusPlusBox1(singleBox, contrazione, riduzione, xmin, ymin, zmin, xminR, yminR, zminR, objColor, 1, Zfactor);  //was 0      
                myVorPlusPlusBox[num_block].setCapability(Shape3D.ALLOW_APPEARANCE_READ);
                myVorPlusPlusBox[num_block].setCapability(Shape3D.ALLOW_APPEARANCE_WRITE);
                myVorPlusPlusBox[num_block].setCapability(Shape3D.ALLOW_GEOMETRY_READ);
                myVorPlusPlusBox[num_block].setCapability(Shape3D.ALLOW_GEOMETRY_WRITE);
                ID id = new ID(num_block);
                myVorPlusPlusBox[num_block].setUserData(id);                                                                                                                       // ^:make box centered in 0,0,0                                                          
            }

            Appearance appMyBox = new Appearance();
            appMyBox.setCapability(Appearance.ALLOW_COLORING_ATTRIBUTES_READ);
            appMyBox.setCapability(Appearance.ALLOW_COLORING_ATTRIBUTES_WRITE);
            appMyBox.setCapability(Appearance.ALLOW_MATERIAL_READ);
            appMyBox.setCapability(Appearance.ALLOW_MATERIAL_WRITE);
            ColoringAttributes ca = new ColoringAttributes();
            if (Tough2Viewer.dataobj.get_useMoreRealisticColor()) {
                // Globally used colors
                Color3f black = new Color3f(0.0f, 0.0f, 0.0f);
                Color3f white = new Color3f(1.0f, 1.0f, 1.0f);
                Color3f objColor = colore[color_index];
                Material matMybox = new Material(objColor, black, objColor, white, 100.f);
                //Material matMybox=new Material(objColor,black,objColor,white,100.f);
                matMybox.setLightingEnable(true);
                appMyBox.setMaterial(matMybox);
                if (Tough2Viewer.dataobj.ID_grid_type < 2) {
                    shapeBox[num_block].setAppearance(appMyBox);
                } else {
                    myVorPlusPlusBox[num_block].setAppearance(appMyBox);
                }

            } else {
                appMyBox = shapeBox[num_block].getAppearance();
                ca.setColor(colore[color_index]);
                appMyBox.setColoringAttributes(ca);
            }

            if (Tough2Viewer.dataobj.ID_grid_type < 2) {
                BoxTrans[num_block].addChild(shapeBox[num_block]);
            } else {
                BoxTrans[num_block].addChild(myVorPlusPlusBox[num_block]);
            }
            //BoxTrans[num_block].addChild(shapeBox[num_block]);
            posSwitchBox.addChild(BoxTrans[num_block]);
            boolean visible_i_b = Tough2Viewer.dataobj.is_rocktype_visible(Tough2Viewer.dataobj.get_RockType(num_block));
            if (visible_i_b) {
                posMaskBox.set(num_block);
            } else {
                posMaskBox.clear(num_block);
            }
            num_block = num_block + 1;
        }

        /////////////////////////////////////////////////
        // END OF VECTORS INSERTION LOOP ///////////////
        /////////////////////////////////////////////////
        // Set the positions mask
        posSwitchBox.setChildMask(posMaskBox);
        // Throw everything into a single group
        group = new Group();
        // The blocks are wrapped in a switch so that the whole model can be hidden from the scene tree
        posSwitchBlocks = new Switch(Switch.CHILD_MASK);
        posSwitchBlocks.setCapability(Switch.ALLOW_SWITCH_READ);
        posSwitchBlocks.setCapability(Switch.ALLOW_SWITCH_WRITE);
        posSwitchBlocks.addChild(posSwitchBox);
        posMaskBlocks = new BitSet();
        posMaskBlocks.set(0, blocksVisible);
        posSwitchBlocks.setChildMask(posMaskBlocks);
        group.addChild(posSwitchBlocks);
        // Outline of the model (the "Bound" of the scene tree)
        posSwitchBound = new Switch(Switch.CHILD_MASK);
        posSwitchBound.setCapability(Switch.ALLOW_SWITCH_READ);
        posSwitchBound.setCapability(Switch.ALLOW_SWITCH_WRITE);
        // The bound follows the faces of the blocks (first centre - dx/2 ... last centre + dx/2)
        double[] boundReal = CoordinateAxes3D.realBox();
        float[] boundScene = CoordinateAxes3D.sceneBox(boundReal, xmin, ymin, zmin, riduzione, Zfactor);
        BoundingBox = new BoundingBox3D(boundScene[0], boundScene[2], boundScene[4], boundScene[1], boundScene[3], boundScene[5], 1.0f);
        // BoundingBox3D is centred on the origin: move it where the blocks are
        Transform3D boundShift = new Transform3D();
        boundShift.setTranslation(new Vector3f((boundScene[0] + boundScene[1]) / 2.0f, (boundScene[2] + boundScene[3]) / 2.0f, (boundScene[4] + boundScene[5]) / 2.0f));
        TransformGroup boundTrans = new TransformGroup(boundShift);
        boundTrans.addChild(BoundingBox);
        posSwitchBound.addChild(boundTrans);
        posMaskBound = new BitSet();
        boundVisible = Tough2Viewer.dataobj.boundVisible3D;
        posMaskBound.set(0, boundVisible);
        posSwitchBound.setChildMask(posMaskBound);
        group.addChild(posSwitchBound);
        Point3f center = new Point3f(xmin - .02f, ymin - 0.02f, 0.0f);

        posSwitchAxis = new Switch(Switch.CHILD_MASK);  //
        posSwitchAxis.setCapability(Switch.ALLOW_SWITCH_READ);
        posSwitchAxis.setCapability(Switch.ALLOW_SWITCH_WRITE);
        Axis3D axis3d = new Axis3D(center, campo * 1.2f);
        posMaskAxis = new BitSet();

        posMaskAxis.set(0);
        posSwitchAxis.setChildMask(posMaskAxis);
        posSwitchAxis.addChild(axis3d);
        group.addChild(posSwitchAxis);
        // Axes with real coordinates (ticks and numbers), shared setting saved in the .ini file
        posSwitchCoordAxes = new Switch(Switch.CHILD_MASK);
        posSwitchCoordAxes.setCapability(Switch.ALLOW_SWITCH_READ);
        posSwitchCoordAxes.setCapability(Switch.ALLOW_SWITCH_WRITE);
        posMaskCoordAxes = new BitSet();
        try {
            double[] extReal = CoordinateAxes3D.realBox();
            float[] extScene = CoordinateAxes3D.sceneBox(extReal, xmin, ymin, zmin, riduzione, Zfactor);
            posSwitchCoordAxes.addChild(new CoordinateAxes3D(extScene, extReal));
            if (Tough2Viewer.dataobj.axisCoordVisible) {
                posMaskCoordAxes.set(0);
            }
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("Axes with coordinates not created: " + ex);
        }
        posSwitchCoordAxes.setChildMask(posMaskCoordAxes);
        group.addChild(posSwitchCoordAxes);

        //objTrans.addChild(axis3d); //2013-11-25
        //////////////////SHAPES INSERTION
        //////////////////
        ArrayList myShapes = Tough2Viewer.dataobj.get_shapes();
        int numShapes = myShapes.size();

        ArrayList myShapes2 = Tough2Viewer.dataobj.Surfaces_Data;
        int numShapes2 = myShapes2.size();
        PolyShape3D = new MultiplePolyLine3D[numShapes2];
        posSwitchPolyShapes = new Switch(Switch.CHILD_MASK);  //
        posSwitchPolyShapes.setCapability(Switch.ALLOW_SWITCH_READ);
        posSwitchPolyShapes.setCapability(Switch.ALLOW_SWITCH_WRITE);

        // Create the bit masks
        posMaskPolyShapes = new BitSet();
        /////////////////////////////////////
        posSwitchSurfaceShapes = new Switch(Switch.CHILD_MASK);  //
        posSwitchSurfaceShapes.setCapability(Switch.ALLOW_SWITCH_READ);
        posSwitchSurfaceShapes.setCapability(Switch.ALLOW_SWITCH_WRITE);
        // Create the bit masks
        posMaskSurfaceShapes = new BitSet();
        //////////////////////////////////////

        //adding shape surfaces and polylines using the new method
        Surfaces_Generic_Shape3D = new Surface_Generic_Shape3D[numShapes2];
        for (int i1 = 0; i1 < numShapes2; i1++) {
            //adding polyline
            SurfaceData mySurfaceData = (SurfaceData) myShapes2.get(i1);
            ArrayList myAllPointAL = (ArrayList) mySurfaceData.get_PolyShape();
            Color3f myColorPoly = mySurfaceData.get_shape_color3f();
            float x_min =(float) Tough2Viewer.dataobj.get_xmin();
            float y_min =(float) Tough2Viewer.dataobj.get_ymin();
            float z_min =(float) Tough2Viewer.dataobj.get_zmin();
            PolyShape3D[i1] = new MultiplePolyLine3D(myAllPointAL, x_min, y_min, z_min, riduzione, xmin, ymin, zmin, myColorPoly, Zfactor);
            PolyShape3D[i1].setCapability(Shape3D.ALLOW_APPEARANCE_READ);
            PolyShape3D[i1].setCapability(Shape3D.ALLOW_APPEARANCE_WRITE);
            Appearance appMyBox = new Appearance();
            ColoringAttributes ca = new ColoringAttributes();
            if (Tough2Viewer.dataobj.ID_grid_type < 2) {
                appMyBox = shapeBox[i1].getAppearance();

            } else {
                appMyBox = myVorPlusPlusBox[i1].getAppearance();
            }
            ca.setColor(myColorPoly);
            appMyBox.setCapability(Appearance.ALLOW_COLORING_ATTRIBUTES_WRITE);
            appMyBox.setColoringAttributes(ca);
            posSwitchPolyShapes.addChild(PolyShape3D[i1]);
            if (mySurfaceData.isPolyVisible()) {
                posMaskPolyShapes.set(i1);
            } else {
                posMaskPolyShapes.clear(i1);
            }
            //
            //Adding Surface Shapes
            //
            if (mySurfaceData.get_type() == 0) {
                GraphData temp = (GraphData) mySurfaceData.get_GraphData();
                double x_offset = (temp.get_X_Min() - Tough2Viewer.dataobj.get_xmin()) * riduzione;
                double y_offset = (temp.get_Y_Min() - Tough2Viewer.dataobj.get_ymin()) * riduzione;
                Surfaces_Generic_Shape3D[i1] = new Surface_Generic_Shape3D(temp, riduzione, xmin + (float) x_offset, ymin + (float) y_offset, zmin, Zfactor);
            } else {
                PLYParser myPlyData = mySurfaceData.get_PLYParser();
                Surfaces_Generic_Shape3D[i1] = new Surface_Generic_Shape3D(myPlyData, xmin, ymin, zmin, xminR, yminR, zminR, riduzione, Zfactor);
            }
            posSwitchSurfaceShapes.addChild(Surfaces_Generic_Shape3D[i1]);
            if (mySurfaceData.isSurfaceVisible()) {
                posMaskSurfaceShapes.set(i1);
            } else {
                posMaskSurfaceShapes.clear(i1);
            }

            if (mySurfaceData.isSurfaceVisible()) {
                posMaskSurfaceShapes.set(i1);
            } else {
                posMaskSurfaceShapes.clear(i1);
            }

        }

        posSwitchPolyShapes.setChildMask(posMaskPolyShapes);
        group.addChild(posSwitchPolyShapes);

        posSwitchSurfaceShapes.setChildMask(posMaskSurfaceShapes);
        group.addChild(posSwitchSurfaceShapes);
        pathNode = null;
        if (!Tough2Viewer.dataobj.pathLines.isEmpty()) {
            try {//pathlines imported from TOUGH2Path (VTP files)
                GlobalVariables gv = Tough2Viewer.dataobj;
                pathNode = new PathLines3D(gv.pathLines, gv.pathColorKey, gv.pathRange, new double[]{gv.get_xmin(), gv.get_ymin(), gv.get_zmin()},
                        new float[]{xmin, ymin, zmin}, riduzione, Zfactor, gv.pathLineWidth);
                group.addChild(pathNode);
            } catch (RuntimeException ex) {
                Tough2Viewer.toLogFile("Pathlines not created: " + ex);
            }
        }
        if (isoLayer == null) {
            isoLayer = new IsoSurfaceLayer();
            isoLayer.addListener(new Runnable() {//the levels depend on the variable: the tree of the scene follows them
                public void run() {
                    rebuildSceneTree();
                }
            });
        }
        group.addChild(isoLayer.createNode(new double[]{Tough2Viewer.dataobj.get_xmin(), Tough2Viewer.dataobj.get_ymin(), Tough2Viewer.dataobj.get_zmin()},
                new float[]{xmin, ymin, zmin}, riduzione, Zfactor));
        if (sliceLayer == null) {
            sliceLayer = new SlicePlaneLayer();
            sliceLayer.addListener(new Runnable() {//the list of planes changes: the tree of the scene follows it
                public void run() {
                    rebuildSceneTree();
                }
            });
        }
        group.addChild(sliceLayer.createNode(new double[]{Tough2Viewer.dataobj.get_xmin(), Tough2Viewer.dataobj.get_ymin(), Tough2Viewer.dataobj.get_zmin()},
                new float[]{xmin, ymin, zmin}, riduzione, Zfactor));

        //ending adding surface new method
        //Adding polylines ... old method
        if (false) {
            Color3f[] mycolor = Tough2Viewer.dataobj.get_ShapesColor();
            boolean[] visiblePolyShapes = Tough2Viewer.dataobj.get_PolyShapesVisible();
            boolean[] visibleSurfaceShapes = Tough2Viewer.dataobj.get_SurfaceShapesVisible();
            for (int i = 0; i < numShapes2; i++) {
                ArrayList myAllPointAL = (ArrayList) myShapes.get(i);
                float x_min = (float)Tough2Viewer.dataobj.get_xmin();
                float y_min =(float) Tough2Viewer.dataobj.get_ymin();
                float z_min =(float) Tough2Viewer.dataobj.get_zmin();
                PolyShape3D[i] = new MultiplePolyLine3D(myAllPointAL, x_min, y_min, z_min, riduzione, xmin, ymin, zmin, mycolor[i], Zfactor);
                PolyShape3D[i].setCapability(Shape3D.ALLOW_APPEARANCE_READ);
                PolyShape3D[i].setCapability(Shape3D.ALLOW_APPEARANCE_WRITE);
                Appearance appMyBox = new Appearance();
                ColoringAttributes ca = new ColoringAttributes();
                if (Tough2Viewer.dataobj.ID_grid_type < 2) {
                    appMyBox = shapeBox[i].getAppearance();

                } else {
                    appMyBox = myVorPlusPlusBox[i].getAppearance();
                }

                ca.setColor(mycolor[i]);
                appMyBox.setCapability(Appearance.ALLOW_COLORING_ATTRIBUTES_WRITE);
                appMyBox.setColoringAttributes(ca);
                posSwitchPolyShapes.addChild(PolyShape3D[i]);
                if (visiblePolyShapes[i]) {
                    posMaskPolyShapes.set(i);
                } else {
                    posMaskPolyShapes.clear(i);
                }

            }
            posSwitchPolyShapes.setChildMask(posMaskPolyShapes);
            group.addChild(posSwitchPolyShapes);

            //END ADDING POLYLINES
            //ADDING THE SURFACES
            ArrayList ShapeSurfaces = Tough2Viewer.dataobj.get_ShapesSurface();
            SurfaceShape3D = new Surface_Raster_Shape3D[ShapeSurfaces.size()];
            for (int i = 0; i < ShapeSurfaces.size(); i++) {
                GraphData temp = (GraphData) ShapeSurfaces.get(i);
                double x_offset = (temp.get_X_Min() - Tough2Viewer.dataobj.get_xmin()) * riduzione;
                double y_offset = (temp.get_Y_Min() - Tough2Viewer.dataobj.get_ymin()) * riduzione;
                SurfaceShape3D[i] = new Surface_Raster_Shape3D(temp, riduzione, xmin + (float) x_offset, ymin + (float) y_offset, zmin, Zfactor);
                posSwitchSurfaceShapes.addChild(SurfaceShape3D[i]);
                if (visibleSurfaceShapes[i]) {
                    posMaskSurfaceShapes.set(i);
                } else {
                    posMaskSurfaceShapes.clear(i);
                }

            }
            //    posSwitchSurfaceShapes.setChildMask(posMaskSurfaceShapes);
            //    group.addChild(posSwitchSurfaceShapes);
            //    //////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////
            ///////////END ADDING RASTER SURFACES/////////////////////////////
            //////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////

            ///////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////
            ///////////ADDING PLY SURFACES/////////////////////////////
            //////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////
            //    Switch posSwitchSurfaceShapesPLY;
            //    BitSet posMaskSurfaceShapesPLY;
            //   
            SurfaceShape3DPLY = new Surface_PLY_Shape3D[Tough2Viewer.dataobj.myPlyFiles.size()];
            boolean[] visibleSurfaceShapesPLY = Tough2Viewer.dataobj.get_SurfaceShapesVisiblePLY();
            for (int i = 0; i < Tough2Viewer.dataobj.myPlyFiles.size(); i++) {
                PLYParser myPlyFile = (PLYParser) Tough2Viewer.dataobj.myPlyFiles.get(i);
                //double x_offset=(temp.get_X_Min()-Tough2Viewer.dataobj.get_xmin())*riduzione;
                //double y_offset=(temp.get_Y_Min()-Tough2Viewer.dataobj.get_ymin())*riduzione;
                //public Surface_PLY_Shape3D(PLYParser ply_data,float xmin,float ymin,float zmin,float scala,double Zfactor ){
                SurfaceShape3DPLY[i] = new Surface_PLY_Shape3D(myPlyFile, xmin, ymin, zmin, xminR, yminR, zminR, riduzione, Zfactor);

                posSwitchSurfaceShapes.addChild(SurfaceShape3DPLY[i]);
                if (visibleSurfaceShapesPLY[i]) {
                    posMaskSurfaceShapes.set(i + ShapeSurfaces.size());
                } else {
                    posMaskSurfaceShapes.clear(i + ShapeSurfaces.size());
                }
            }

            //////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////
            ///////////END ADDING PLY SURFACES/////////////////////////////
            //////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////
            posSwitchSurfaceShapes.setChildMask(posMaskSurfaceShapes);
            group.addChild(posSwitchSurfaceShapes);
        }
////////////////////////////////////////////////////////////////////////////////    
////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////
        objTrans.addChild(group);
        objTrans.addChild(textTransformGroup);
        textTransform.setScale(f_test);
        textTransformGroup.setTransform(textTransform);
        // Set up the background

        bgNode = new Background(Tough2Viewer.dataobj.bgColor);
        bgNode.setApplicationBounds(bounds);
        bgNode.setCapability(Background.ALLOW_COLOR_READ);
        bgNode.setCapability(Background.ALLOW_COLOR_WRITE);
        ModelobjRoot.addChild(bgNode);

        Tough2Viewer.toLogFile("number of vertex= " + Integer.toString(num_vertex));
        if (Tough2Viewer.dataobj.get_useMoreRealisticColor()) {
            // Shine it with two lights.
            Color3f lColor1 = new Color3f(0.9f, 0.9f, 0.9f);
            Color3f lColor2 = new Color3f(0.7f, 0.7f, 0.7f);
            Color3f lColor3 = new Color3f(0.7f, 0.7f, 0.7f);
//            Vector3f lDir1 = new Vector3f(-2.0f, -1.0f, -1.0f);
//            Vector3f lDir2 = new Vector3f(0.0f, 0.0f, -1.0f);
//            Vector3f lDir3 = new Vector3f(2.0f, 1.0f, +1.0f);
            
            
            
            lgt1 = new DirectionalLight(lColor1, Tough2Viewer.dataobj.lDir1);
            lgt2 = new DirectionalLight(lColor2, Tough2Viewer.dataobj.lDir2);
            lgt3 = new DirectionalLight(lColor3, Tough2Viewer.dataobj.lDir3);

            lgt1.setEnable(true);
            lgt2.setEnable(true);
            lgt3.setEnable(true);

            lgt1.setInfluencingBounds(bounds);
            lgt2.setInfluencingBounds(bounds);
            lgt3.setInfluencingBounds(bounds);

            lgt1.setCapability(DirectionalLight.ALLOW_STATE_READ);
            lgt2.setCapability(DirectionalLight.ALLOW_STATE_READ);
            lgt3.setCapability(DirectionalLight.ALLOW_STATE_READ);

            lgt1.setCapability(DirectionalLight.ALLOW_STATE_WRITE);
            lgt2.setCapability(DirectionalLight.ALLOW_STATE_WRITE);
            lgt3.setCapability(DirectionalLight.ALLOW_STATE_WRITE);

            lgt1.setCapability(DirectionalLight.ALLOW_DIRECTION_READ);
            lgt2.setCapability(DirectionalLight.ALLOW_DIRECTION_READ);
            lgt3.setCapability(DirectionalLight.ALLOW_DIRECTION_READ);
            
            lgt1.setCapability(DirectionalLight.ALLOW_DIRECTION_WRITE);
            lgt2.setCapability(DirectionalLight.ALLOW_DIRECTION_WRITE);
            lgt3.setCapability(DirectionalLight.ALLOW_DIRECTION_WRITE);
            
            
            lgt1.setCapability(DirectionalLight.ALLOW_INFLUENCING_BOUNDS_WRITE);
            lgt1.setCapability(DirectionalLight.ALLOW_BOUNDS_WRITE);
            lgt2.setCapability(DirectionalLight.ALLOW_INFLUENCING_BOUNDS_WRITE);
            lgt2.setCapability(DirectionalLight.ALLOW_BOUNDS_WRITE);
            lgt3.setCapability(DirectionalLight.ALLOW_INFLUENCING_BOUNDS_WRITE);
            lgt3.setCapability(DirectionalLight.ALLOW_BOUNDS_WRITE);

            Color3f alColor = new Color3f(0.9f, 0.9f, 0.9f);
            aLgt = new AmbientLight(alColor);
            aLgt.setInfluencingBounds(bounds);
            posSwitchLigthModel = new Switch(Switch.CHILD_MASK);  //
            posSwitchLigthModel.setCapability(Switch.ALLOW_SWITCH_READ);
            posSwitchLigthModel.setCapability(Switch.ALLOW_SWITCH_WRITE);
            posMaskLigthModel = new BitSet();
            posSwitchLigthModel.addChild(lgt1);
            posSwitchLigthModel.addChild(lgt2);
            posSwitchLigthModel.addChild(lgt3);
            posSwitchLigthModel.addChild(aLgt);
            for (int i_light = 0; i_light < 4; i_light++) {
                if (Tough2Viewer.dataobj.light_3D[i_light]) {
                    posMaskLigthModel.set(i_light);
                } else {
                    posMaskLigthModel.clear(i_light);
                }
            }
            posSwitchLigthModel.setChildMask(posMaskLigthModel);
            ModelobjRoot.addChild(posSwitchLigthModel);
        } else {
            Color3f lColor1 = new Color3f(0.7f, 0.7f, 0.7f);
            Vector3f lDir1 = new Vector3f(-1.0f, -1.0f, -1.0f);
            Color3f alColor = new Color3f(0.2f, 0.2f, 0.2f);
            AmbientLight aLgt = new AmbientLight(alColor);
            aLgt.setInfluencingBounds(bounds);
            lgt1 = new DirectionalLight(lColor1, lDir1);
            lgt1.setInfluencingBounds(bounds);
            ModelobjRoot.addChild(aLgt);
            ModelobjRoot.addChild(lgt1);
        }
        ///////////////////////////////////////////////////////
        ///////////////////////////////////////////////////////
        //////////////////////////////////////////////////////

        pickBeh1 = new PickHighlightBehaviorVoronoi_BETA(ModelCanvas3D, ModelobjRoot, bounds);

        //Search Z array
        double xo = Tough2Viewer.dataobj.get_Xo(0);
        double yo = Tough2Viewer.dataobj.get_Yo(0);
        ArrayList myindexZ = new ArrayList();
        myindexZ.add(0);
        for (int i_b = 1; i_b < nxyz; i_b++) {
            double xi = Tough2Viewer.dataobj.get_Xo(i_b);
            double yi = Tough2Viewer.dataobj.get_Yo(i_b);
            if (xi == xo) {
                if (yi == yo) {
                    myindexZ.add(i_b);
                }

            }
        }
        myIndexArrayZ = new float[myindexZ.size()][2];
        for (int i = 0; i < myindexZ.size(); i++) {
            myIndexArrayZ[i][0] = (float)Tough2Viewer.dataobj.get_Zo((Integer) myindexZ.get(i));
            myIndexArrayZ[i][1] = (float) ((Integer) myindexZ.get(i));
        }
        Tough2Viewer.dataobj.sort(myIndexArrayZ, myIndexArrayZ.length);
        //Search X array
        yo = Tough2Viewer.dataobj.get_Yo(0);
        float zo =(float) Tough2Viewer.dataobj.get_Zo(0);
        ArrayList myindexX = new ArrayList();
        myindexX.add(0);
        for (int i_b = 1; i_b < nxyz; i_b++) {
            float yi = (float)Tough2Viewer.dataobj.get_Yo(i_b);
            float zi = (float)Tough2Viewer.dataobj.get_Zo(i_b);
            if (yi == yo) {
                if (zi == zo) {
                    myindexX.add(i_b);
                }

            }
        }
        myIndexArrayX = new float[myindexX.size()][2];
        for (int i = 0; i < myindexX.size(); i++) {
            myIndexArrayX[i][0] =(float) Tough2Viewer.dataobj.get_Xo((Integer) myindexX.get(i));
            myIndexArrayX[i][1] = (float) ((Integer) myindexX.get(i));
        }
        Tough2Viewer.dataobj.sort(myIndexArrayX, myIndexArrayX.length);
        
        
        
        setAxisVisibility(Tough2Viewer.dataobj.axis3dvisible);
        ModelobjRoot.compile();
        return ModelobjRoot;
    } 
    public BranchGroup createSceneGraph_originale() {
	// Create the root of the branch graph
	BranchGroup objRoot = new BranchGroup();

	// Create the transform group node and initialize it to the
	// identity.  Enable the TRANSFORM_WRITE capability so that
	// our behavior code can modify it at runtime.  Add it to the
	// root of the subgraph.
	objTrans = new TransformGroup();
        objTrans.setCapability(TransformGroup.ALLOW_TRANSFORM_READ);
	objTrans.setCapability(TransformGroup.ALLOW_TRANSFORM_WRITE);
        objTrans.setCapability(TransformGroup.ENABLE_PICK_REPORTING);
        objTrans.setCapability(TransformGroup.ALLOW_CHILDREN_EXTEND);
        objTrans.setCapability(TransformGroup.ALLOW_CHILDREN_READ);
        objTrans.setCapability(TransformGroup.ALLOW_CHILDREN_WRITE);
	
        objRoot.addChild(objTrans);

	// Create a simple shape leaf node, add it to the ModelScene graph.
	Transform3D BoxMat = new Transform3D();
        BoxMat.set(new Vector3d(0.0f,0.0f,0.0f));
        TransformGroup BoxTrans = new TransformGroup(BoxMat);
        BoundingBox=new BoundingBox3D(xmin,ymin,zmin,xmax,ymax,zmax,scalefactor);
        BoundingBoxBranchGroup = new BranchGroup();
        BoundingBoxBranchGroup.setCapability(BranchGroup.ALLOW_DETACH);
        BoundingBoxBranchGroup.setCapability(BranchGroup.ALLOW_CHILDREN_EXTEND);
        BoundingBoxBranchGroup.setCapability(BranchGroup.ALLOW_CHILDREN_EXTEND);
        
        BoxTrans.addChild(BoundingBox);
        BoundingBoxBranchGroup.addChild(BoxTrans);
        objTrans.addChild(BoundingBoxBranchGroup);
        //objTrans.addChild(new ColorCube(0.1));
        //here I add my shape.........
        posSwitchBox = new Switch(Switch.CHILD_MASK);  //
        posSwitchBox.setCapability(Switch.ALLOW_SWITCH_READ);
        posSwitchBox.setCapability(Switch.ALLOW_SWITCH_WRITE);
       // Create the bit masks
        posMaskBox = new BitSet();

        double lx,ly,lz,lmax,riduzione;
        lx=xmax-xmin;
        ly=ymax-ymin;
        lz=zmax-zmin;
        lmax=lx;
        if(lmax<=ly)
        {
            lmax=ly;
        }
        if(lmax<=lz)
        {
            lmax=lz;
        }
        if(lmax==0)
        {
            String error="L max=0. Check IN file or MESH file";
            JOptionPane.showMessageDialog(null, error);
      
        }
        double contrazione=0.9f;
        riduzione=1.0f/lmax;
        double xminV,xmaxV,yminV,ymaxV,zminV,zmaxV;
        float campo=1.0f;
        xminV=-0.5f*lx/lmax;
        xmaxV=0.5f*lx/lmax;
        yminV=-0.5f*ly/lmax;
        ymaxV=0.5f*ly/lmax;
        zminV=-0.5f*lz/lmax;
        zmaxV=0.5f*lz/lmax;
   
             
	// Set the positions mask
        posSwitchBox.setChildMask(posMaskBox);
    // Throw everything into a single group
        group = new Group();
        group.addChild(posSwitchBox);
        objTrans.addChild(group);
        OrbitBehavior ModelOrbit = new OrbitBehavior(ModelCanvas3D, OrbitBehavior.REVERSE_ALL);
        BoundingSphere ModelBounds = new BoundingSphere(new Point3d(0.0, 0.0, 0.0), 100.0);
        ModelOrbit.setSchedulingBounds(ModelBounds);
	ModelViewingPlatform.setViewPlatformBehavior(ModelOrbit);
        // create the RotateBehavior	
        
        
        awtBehavior = new RotateBehavior(objTrans);
	BoundingSphere bounds = new BoundingSphere(new Point3d(0.0, 0.0, 0.0),
						   100.0);
	awtBehavior.setSchedulingBounds(bounds);
	objRoot.addChild(awtBehavior);

        
        //ADD LIGHTS
        Color3f lColor1 = new Color3f(0.9f, 0.9f, 0.9f);
        Color3f lColor2 = new Color3f(0.7f, 0.7f, 0.7f);
        
        Vector3f lDir1  = new Vector3f(-2.0f, -1.0f, -1.0f);//was -1,-1,-1
        Vector3f lDir2  = new Vector3f(0.0f, 0.0f, -1.0f);
        
        
        lgt1 = new DirectionalLight(lColor1, lDir1);
        lgt2 = new DirectionalLight(lColor2, lDir2);
        
        lgt1.setEnable(true);
        lgt2.setEnable(true);
        
        lgt1.setInfluencingBounds(bounds);
        lgt2.setInfluencingBounds(bounds);
        
        lgt1.setCapability(DirectionalLight.ALLOW_STATE_READ);
        lgt1.setCapability(DirectionalLight.ALLOW_STATE_WRITE);
        lgt2.setCapability(DirectionalLight.ALLOW_STATE_READ);
        lgt2.setCapability(DirectionalLight.ALLOW_STATE_WRITE);
        
        
        lgt1.setCapability(DirectionalLight.ALLOW_INFLUENCING_BOUNDS_WRITE );
	lgt1.setCapability(DirectionalLight.ALLOW_BOUNDS_WRITE );
        lgt2.setCapability(DirectionalLight.ALLOW_INFLUENCING_BOUNDS_WRITE );
	lgt2.setCapability(DirectionalLight.ALLOW_BOUNDS_WRITE );
        
        //lgt1.setCapability(DirectionalLight.)
      //  textTransformGroup.addChild(lgt1);
      //  textTransformGroup.addChild(lgt2);
        Color3f alColor = new Color3f(0.9f, 0.9f, 0.9f);
        aLgt = new AmbientLight(alColor);
        aLgt.setInfluencingBounds(bounds);
        objRoot.addChild(lgt1);
        objRoot.addChild(lgt2);
        
        objRoot.addChild(aLgt); 
        pickBeh1= new PickHighlightBehaviorVoronoi_BETA(ModelCanvas3D, objRoot, bounds);
	return objRoot;
        
    }
    public void reactToPick(int position)
    {
        int ok_imhere=0;
        ok_imhere++;
        if(jTBtn_XY.isSelected())
        {
             shiftLayerXYBlock(position, 0.5f);
        }
        if(jTBtn_YZ.isSelected())
        {
             shiftLayerYZBlock(position, 0.5f);
        }
        if(jTBtn_XZ.isSelected())
        {
             shiftLayerXZBlock(position, 0.5f);
        }
        if(jTBtn_Get2DPlot.isSelected())
        {
            Model2D = new XYScatterPlotVoronoi(position);

            Model2D.setVisible(true);
        }
        if(jTBtnSetVOI.isSelected())
        {
            pick_VOI(position);
        }
        if(jTBtnInfo.isSelected())
        {
            update_block_Info(position);
        }
       
        if(jTBtnSelectNeighbours.isSelected())
        {
            int nxyz= Tough2Viewer.dataobj.get_nxyz();
                for (int i_b=0;i_b<nxyz;i_b++)
                {
                    Tough2Viewer.dataobj.Block_is_selected[i_b]=false;
                }
            select_neighbord(position);
        }
        if(jTglBtnMultipleSelection.isSelected())
        {
            add_or_remove_multiple_selection( position);
        }
        if(jTglBtnAdvanceSelection.isSelected())
        {
            add_or_remove_multiple_selection_advanced( position);
        }
        
        
    }
     public void add_or_remove_multiple_selection_advanced(int actualposition) {
        float xo = (float)Tough2Viewer.dataobj.get_Xo(actualposition);
        float yo = (float)Tough2Viewer.dataobj.get_Yo(actualposition);
        float zo =(float) Tough2Viewer.dataobj.get_Zo(actualposition);

        if (Tough2Viewer.dataobj.ID_grid_type == 2) {
            float xmin_tmp = xo;
            float xmax_tmp = xo;
            float ymin_tmp = yo;
            float ymax_tmp = yo;
            float zmin_tmp = zo;
            float zmax_tmp = zo;

            int nxyz = Tough2Viewer.dataobj.get_nxyz();

            ArrayList singleBox = (ArrayList) Tough2Viewer.dataobj.VoroPPData.get(actualposition);
            double[] centerD = (double[]) singleBox.get(1);//POS=1
            Point3d center = new Point3d(centerD[0], centerD[1], centerD[2]);
            int num_vertex_box = (Integer) singleBox.get(2);
            Point3d[] vertex = new Point3d[num_vertex_box];
            for (int i = 0; i < num_vertex_box; i++) {
                double[] v = (double[]) singleBox.get(3 + i);
                vertex[i] = new Point3d(v[0] + center.x, v[1] + center.y, v[2] + center.z);
                if (vertex[i].x < xmin_tmp) {
                    xmin_tmp = (float) vertex[i].x;
                }
                if (vertex[i].y < ymin_tmp) {
                    ymin_tmp = (float) vertex[i].y;
                }
                if (vertex[i].z < zmin_tmp) {
                    zmin_tmp = (float) vertex[i].z;
                }
                if (vertex[i].x > xmax_tmp) {
                    xmax_tmp = (float) vertex[i].x;
                }
                if (vertex[i].y > ymax_tmp) {
                    ymax_tmp = (float) vertex[i].y;
                }
                if (vertex[i].z > zmax_tmp) {
                    zmax_tmp = (float) vertex[i].z;
                }
            }
            for (int i_b = 0; i_b < nxyz; i_b++) {
                float xi =(float) Tough2Viewer.dataobj.get_Xo(i_b);
                float yi = (float)Tough2Viewer.dataobj.get_Yo(i_b);
                float zi = (float)Tough2Viewer.dataobj.get_Zo(i_b);
                if (AdvancedBlockSelection3D_window.jCheckBoxSameX.isSelected()) {
                    if (xi >= xmin_tmp && xi <= xmax_tmp) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                            highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }

                    }
                }

                if (AdvancedBlockSelection3D_window.jCheckBoxSameY.isSelected()) {
                    if (yi >= ymin_tmp && yi <= ymax_tmp) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                            highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }
                    }
                }
                if (AdvancedBlockSelection3D_window.jCheckBoxSameZ.isSelected()) {
                    if (zi >= zmin_tmp && zi <= zmax_tmp) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                           highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                           repaint_model(i_b);
                        }
                    }
                }

                if (AdvancedBlockSelection3D_window.jCheckBoxPickSameXY.isSelected()) {
                    if (xi >= xmin_tmp && xi <= xmax_tmp && yi >= ymin_tmp && yi <= ymax_tmp) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                           highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }
                    }
                }
                if (AdvancedBlockSelection3D_window.jCheckBoxPickSameXZ.isSelected()) {
                    if (zi >= zmin_tmp && zi <= zmax_tmp && xi >= xmin_tmp && xi <= xmax_tmp) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                            highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }
                    }
                }
                if (AdvancedBlockSelection3D_window.jCheckBoxSameYZ.isSelected()) {
                    if (yi >= ymin_tmp && yi <= ymax_tmp && zi >= zmin_tmp && zi <= zmax_tmp) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                            highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }
                    }
                }

                AdvancedBlockSelection3D_window.update_selected_blocks();
//                if(xi>=xmin_tmp&&xi<=xmax_tmp&&yi>=ymin_tmp&&yi<=ymax_tmp)myindexZ[2].add(i_b);//THE "VERTICAL PROFILE"
//                if(zi>=zmin_tmp&&zi<=zmax_tmp&&xi>=xmin_tmp&&xi<=xmax_tmp)myindexZ[1].add(i_b);//ALONG Y
//                if(yi>=ymin_tmp&&yi<=ymax_tmp&&zi>=zmin_tmp&&zi<=zmax_tmp)myindexZ[0].add(i_b);//Along X
            }
        } else {
            int nxyz = Tough2Viewer.dataobj.get_nxyz();
            //index=new int[nxyz];
            for (int i_b = 0; i_b < nxyz; i_b++) {
                float xi =(float) Tough2Viewer.dataobj.get_Xo(i_b);
                float yi =(float) Tough2Viewer.dataobj.get_Yo(i_b);
                float zi = (float)Tough2Viewer.dataobj.get_Zo(i_b);
                if (AdvancedBlockSelection3D_window.jCheckBoxSameX.isSelected()) {
                    if (xi == xo) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                            highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }

                    }
                }

                if (AdvancedBlockSelection3D_window.jCheckBoxSameY.isSelected()) {
                    if (yi == yo) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                            highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }
                    }
                }
                if (AdvancedBlockSelection3D_window.jCheckBoxSameZ.isSelected()) {
                    if (zi == zo) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                            highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }
                    }
                }

                if (AdvancedBlockSelection3D_window.jCheckBoxPickSameXY.isSelected()) {
                    if (yi == yo && xi == xo) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                            highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }
                    }
                }
                if (AdvancedBlockSelection3D_window.jCheckBoxPickSameXZ.isSelected()) {
                    if (zi == zo && xi == xo) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                            highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }
                    }
                }
                if (AdvancedBlockSelection3D_window.jCheckBoxSameYZ.isSelected()) {
                    if (yi == yo && zi == zo) {
                        if (AdvancedBlockSelection3D_window.jRadioButtonPickAdd.isSelected()) {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = true;
                           highLightBlock(i_b, false);
                        } else {
                            Tough2Viewer.dataobj.Block_is_selected[i_b] = false;
                            repaint_model(i_b);
                        }
                    }
                }

                AdvancedBlockSelection3D_window.update_selected_blocks();

            }
        }
        //
    }
      public void export_modified_MESH(int format_type_xyz,String FileNameMesh) {
        //writing MESH file related to this selection:
        {
            
            String File_out_mesh = FileNameMesh + ".dat";
            String File_out_tough2viewerdat = FileNameMesh + "_tough2viewer.dat";
            try {
                FileOutputStream fos = new FileOutputStream(File_out_mesh, false);
                FileOutputStream fos2=null;
                if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                    fos2= new FileOutputStream(File_out_tough2viewerdat, false);
                }
                PrintStream ps;
                PrintStream ps2=null;
                ps = new PrintStream(fos);
                if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                    ps2 = new PrintStream(fos2);
                }
                String lineaOUT;
                lineaOUT = "ELEME - MESH File for " + FileNameMesh + " generated with Tough2Viewer - by Stebond. Note: boundary block rocktype=*ocktype";
                ps.println(lineaOUT);
                String str_format_type="%10.4e"; 
                String str_format_type_coord="%10.3e";
                String str_format_type_coord_numerical="%10.4f";
                String empty_spaces="          ";
                if(Tough2Viewer.dataobj.tmgas_mesh_type==1)
                {
                    str_format_type="%20.14e";
                    str_format_type_coord="%20.13e";
                    str_format_type_coord_numerical="%20.13f";
                    empty_spaces="                    ";
                }
               
                
                for (int k = 0; k < Tough2Viewer.dataobj.get_nxyz(); k++) {

                    lineaOUT = Tough2Viewer.dataobj.get_BlockName(k);
                    //now we search if this eleme has conne with the other eleme out of this selection
                    int rocktype_num = Tough2Viewer.dataobj.get_RockType(k);
                    String rocktype = Tough2Viewer.dataobj.get_RockType_name(rocktype_num);
                    if(rocktype.length()<5)
                    {
                        for(int ii=0;ii<6-rocktype.length();ii++)
                        {
                            rocktype=" "+rocktype;
                        }
                    }
                    lineaOUT = lineaOUT + "          " + rocktype;
                    double vol = Tough2Viewer.dataobj.get_BlockVolume(k);
                    String strvol1 = MeshNumberFormat.fmt(str_format_type, vol);
                    strvol1 = strvol1.replace(",", ".");
                    lineaOUT = lineaOUT + strvol1;
                    //String Surface = "                    ";
                    
                    String AHTX_str=MeshNumberFormat.fmt(str_format_type, Tough2Viewer.dataobj.AHTX[k]).replace(",", ".");
                    String Surface = AHTX_str+empty_spaces;
                    
                    lineaOUT += Surface;
                    
                    String CoordX = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Xo(k)).replace(",", ".");
                    String CoordY = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Yo(k)).replace(",", ".");
                    String CoordZ = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Zo(k)).replace(",", ".");
                    
                    
                    if(format_type_xyz==1)
                    {
                        CoordX = MeshNumberFormat.fmt(str_format_type_coord_numerical, Tough2Viewer.dataobj.get_Xo(k)).replace(",", ".");
                        CoordY = MeshNumberFormat.fmt(str_format_type_coord_numerical, Tough2Viewer.dataobj.get_Yo(k)).replace(",", ".");
                        CoordZ = MeshNumberFormat.fmt(str_format_type_coord_numerical, Tough2Viewer.dataobj.get_Zo(k)).replace(",", ".");
                    }
                    lineaOUT += CoordX + CoordY + CoordZ;
                    ps.println(lineaOUT);
                    if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                        lineaOUT = (String) Tough2Viewer.dataobj.tough2viewerdatfile.get(k);
                        ps2.println(lineaOUT);
                    }
                }
                ps.println("");
                ps.println("CONNE");
                for (int i_c = 0; i_c < Tough2Viewer.dataobj.conneArrayList.size(); i_c++) {
                    String conne_str = (String) Tough2Viewer.dataobj.conneArrayList.get(i_c);
                    ps.println(conne_str);
                }
                ps.println("");
                fos.close();
                if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                    fos2.close();
                }
            } catch (IOException e) {
                String error = "ExportModifiedMesh -> Unable to write file";
                Tough2Viewer.toLogFile(error);
                JOptionPane.showMessageDialog(null, error);
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
    }
      public void export_modified_MESH_recursive(int format_type_xyz,String FileNameMesh,int[] selected_vars) {
        //writing MESH file related to this selection:
        for(int i_file=0;i_file<selected_vars.length;i_file++){
            
            String File_out_mesh = FileNameMesh+"_"+ Integer.toString(i_file)+ ".dat";
            String File_out_tough2viewerdat = FileNameMesh+"_"+ Integer.toString(i_file) + "_tough2viewer.dat";
            try {
                FileOutputStream fos = new FileOutputStream(File_out_mesh, false);
                FileOutputStream fos2=null;
                if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                    fos2= new FileOutputStream(File_out_tough2viewerdat, false);
                }
                PrintStream ps;
                PrintStream ps2=null;
                ps = new PrintStream(fos);
                if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                    ps2 = new PrintStream(fos2);
                }
                String lineaOUT;
                lineaOUT = "ELEME - MESH File for " + FileNameMesh + " generated with Tough2Viewer - by Stebond. Note: boundary block rocktype=*ocktype";
                ps.println(lineaOUT);
                String str_format_type="%10.4e"; 
                String str_format_type_coord="%10.3e";
                String str_format_type_coord_numerical="%10.4f";
                String empty_spaces="          ";
                if(Tough2Viewer.dataobj.tmgas_mesh_type==1)
                {
                    str_format_type="%20.14e";
                    str_format_type_coord="%20.13e";
                    str_format_type_coord_numerical="%20.13f";
                    empty_spaces="                    ";
                }
               
                
                for (int k = 0; k < Tough2Viewer.dataobj.get_nxyz(); k++) {

                    lineaOUT = Tough2Viewer.dataobj.get_BlockName(k);
                    //now we search if this eleme has conne with the other eleme out of this selection
                    int rocktype_num = Tough2Viewer.dataobj.get_RockType(k);
                    String rocktype = Tough2Viewer.dataobj.get_RockType_name(rocktype_num);
                    if(rocktype.length()<5)
                    {
                        for(int ii=0;ii<6-rocktype.length();ii++)
                        {
                            rocktype=" "+rocktype;
                        }
                    }
                    lineaOUT = lineaOUT + "          " + rocktype;
                    double vol = Tough2Viewer.dataobj.get_BlockVolume(k);
                    String strvol1 = MeshNumberFormat.fmt(str_format_type, vol);
                    strvol1 = strvol1.replace(",", ".");
                    lineaOUT = lineaOUT + strvol1;
                    //String Surface = "                    ";
                    
                    String AHTX_str=MeshNumberFormat.fmt(str_format_type, Tough2Viewer.dataobj.AHTX[k]).replace(",", ".");
                    String Surface = AHTX_str+empty_spaces;
                    
                    lineaOUT += Surface;
                    
                    String CoordX = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Xo(k)).replace(",", ".");
                    String CoordY = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Yo(k)).replace(",", ".");
                    String CoordZ = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Zo(k)).replace(",", ".");
                    
                    
                    if(format_type_xyz==1)
                    {
                        CoordX = MeshNumberFormat.fmt(str_format_type_coord_numerical, Tough2Viewer.dataobj.get_Xo(k)).replace(",", ".");
                        CoordY = MeshNumberFormat.fmt(str_format_type_coord_numerical, Tough2Viewer.dataobj.get_Yo(k)).replace(",", ".");
                        CoordZ = MeshNumberFormat.fmt(str_format_type_coord_numerical, Tough2Viewer.dataobj.get_Zo(k)).replace(",", ".");
                    }
                    lineaOUT += CoordX + CoordY + CoordZ;
                    ps.println(lineaOUT);
                    if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                        lineaOUT = (String) Tough2Viewer.dataobj.tough2viewerdatfile.get(k);
                        ps2.println(lineaOUT);
                    }
                }
                ps.println("");
                ps.println("CONNE");
                for (int i_c = 0; i_c < Tough2Viewer.dataobj.conneArrayList.size(); i_c++) {
                    String conne_str = (String) Tough2Viewer.dataobj.conneArrayList.get(i_c);
                    ps.println(conne_str);
                }
                ps.println("");
                fos.close();
                if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                    fos2.close();
                }
            } catch (IOException e) {
                String error = "ExportModifiedMesh -> Unable to write file";
                Tough2Viewer.toLogFile(error);
                JOptionPane.showMessageDialog(null, error);
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
    }
        public int export_selected() {
        ArrayList selected_blocks=new ArrayList();
        for (int i_b=0;i_b<Tough2Viewer.dataobj.get_nxyz();i_b++)
        {
            if(Tough2Viewer.dataobj.Block_is_selected[i_b])selected_blocks.add(i_b);
        }
        String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        String filenamemesh = "";
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            String FileNameMesh = fc.getSelectedFile().toString();
            filenamemesh = FileNameMesh;
        } else {
            return 0;
        }
        int[][] connectiontable = Tough2Viewer.dataobj.get_ConnectionTable();
        int n_conne = Tough2Viewer.dataobj.get_n_connections();

        String File_out_mesh = filenamemesh + ".dat";
        String File_out_tough2viewerdat = filenamemesh + "_Tough2Viewer" + ".dat";
        String File_out_INCON=filenamemesh + "INCON" + ".dat";
        try {
            FileOutputStream fos = new FileOutputStream(File_out_mesh, false);
            FileOutputStream fos2 = null;
            FileOutputStream fos3 = null;
            if (Tough2Viewer.dataobj.ID_grid_type == 2)
            {
                fos2= new FileOutputStream(File_out_tough2viewerdat, false);
            }
            if(Tough2Viewer.dataobj.tmgas_mesh_type == 1)
            {
                fos3= new FileOutputStream(File_out_INCON, false);
            }
            PrintStream ps;
            PrintStream ps2=null;
            PrintStream ps3=null;
            ps = new PrintStream(fos);
            if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                    ps2 = new PrintStream(fos2);
            }
            if(Tough2Viewer.dataobj.tmgas_mesh_type == 1)
            {
                 ps3 = new PrintStream(fos3);
            }
            
            
            String lineaOUT;
            lineaOUT = "ELEME - MESH File for " + File_out_mesh + " generated with Tough2Viewer - by Stebond. Note: boundary block rocktype=*ocktype";
            ps.println(lineaOUT);
            if (Tough2Viewer.dataobj.tmgas_mesh_type == 1) 
                {
                        lineaOUT="INCON - File for " + File_out_mesh + " generated with Tough2Viewer - by Stebond.";
                        
                        ps3.println(lineaOUT);

                    
                }
            ArrayList conne_to_keep = new ArrayList();
            for (int k = 0; k < Tough2Viewer.dataobj.get_nxyz(); k++)
            {
                if(!Tough2Viewer.dataobj.Block_is_selected[k])continue;

                lineaOUT = Tough2Viewer.dataobj.get_BlockName(k);
                //now we search if this eleme has conne with the other eleme out of this selection

                boolean isboundary = false;
                for (int i = 0; i < n_conne; i++) {
                    if (connectiontable[i][0] == k) {
                        int friend_block = connectiontable[i][1];
                        boolean friend_block_is_in_the_list = false;
                        for (int k1 = 0; k1 < selected_blocks.size(); k1++) {
                            if (friend_block == (int) selected_blocks.get(k1)) {
                                friend_block_is_in_the_list = true;
                                boolean to_take = true;
                                for (int i_k = 0; i_k < conne_to_keep.size(); i_k++) {
                                    int tmp_conne = (int) conne_to_keep.get(i_k);
                                    if (tmp_conne == i) {
                                        to_take = false;
                                        break;
                                    }
                                }
                                if (to_take) {
                                    conne_to_keep.add(i);
                                }

                            }
                        }
                        if (!friend_block_is_in_the_list) {
                            isboundary = true;
                        }
                    }
                }
                for (int i = 0; i < n_conne; i++) {
                    if (connectiontable[i][1] == k) {
                        int friend_block = connectiontable[i][0];
                        boolean friend_block_is_in_the_list = false;
                        for (int k1 = 0; k1 < selected_blocks.size(); k1++) {
                            if (friend_block == (int) selected_blocks.get(k1)) {
                                friend_block_is_in_the_list = true;
                                boolean to_take = true;
                                for (int i_k = 0; i_k < conne_to_keep.size(); i_k++) {
                                    int tmp_conne = (int) conne_to_keep.get(i_k);
                                    if (tmp_conne == i) {
                                        to_take = false;
                                        break;
                                    }
                                }
                                if (to_take) {
                                    conne_to_keep.add(i);
                                }
                            }
                        }
                        if (!friend_block_is_in_the_list) {
                            isboundary = true;
                        }
                    }
                }
                int rocktype_num = Tough2Viewer.dataobj.get_RockType(k);
                String rocktype = Tough2Viewer.dataobj.get_RockType_name(rocktype_num);

                if (isboundary) {
                    rocktype = "*" + rocktype.substring(1);
                }
                lineaOUT = lineaOUT + "          " + rocktype;
                double vol = Tough2Viewer.dataobj.get_BlockVolume(k);
                
                String str_format_type="%10.4e";
                if(Tough2Viewer.dataobj.tmgas_mesh_type==1)
                {
                    str_format_type="%20.14e";
                }
                String strvol1= MeshNumberFormat.fmt(str_format_type, vol);
                
                 
                NumberFormat formatter = new DecimalFormat("0.####E00");
                String test=formatter.format(vol);
                strvol1 = strvol1.replace(",", ".");
                lineaOUT = lineaOUT + strvol1;
                String AHTX_str=MeshNumberFormat.fmt(str_format_type, Tough2Viewer.dataobj.AHTX[k]).replace(",", ".");
                String str_empty_space="          ";
                if(Tough2Viewer.dataobj.tmgas_mesh_type==1)
                {
                    str_empty_space=str_empty_space+"          ";
                }
                String Surface = AHTX_str+str_empty_space;
                lineaOUT += Surface;
                String str_format_type_coord="%10.3e";
                if(Tough2Viewer.dataobj.tmgas_mesh_type==1)
                {
                    str_format_type_coord="%20.13e";
                }
                String CoordX = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Xo(k)).replace(",", ".");
                String CoordY = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Yo(k)).replace(",", ".");
                String CoordZ = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Zo(k)).replace(",", ".");
                String CoordZ_test=formatter.format(Tough2Viewer.dataobj.get_Zo(k));
                lineaOUT += CoordX + CoordY + CoordZ;
                ps.println(lineaOUT);
                if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                    lineaOUT = (String) Tough2Viewer.dataobj.tough2viewerdatfile.get(k);
                    ps2.println(lineaOUT);
                }
                if (Tough2Viewer.dataobj.tmgas_mesh_type == 1) 
                {
                    for(int i_l=0;i_l<3;i_l++)
                    {
                        lineaOUT = Tough2Viewer.dataobj.INCON_STR[k][i_l];
                        ps3.println(lineaOUT);

                    }
                }
            }
            ps.println("");
            ps.println("CONNE");
            for (int i_c = 0; i_c < conne_to_keep.size(); i_c++) {
                String conne_str = (String) Tough2Viewer.dataobj.conneArrayList.get((int) conne_to_keep.get(i_c));
                ps.println(conne_str);
            }
            ps.println("");
            fos.close();
            if (Tough2Viewer.dataobj.ID_grid_type == 2)
            {
                fos2.close();
            }
            if (Tough2Viewer.dataobj.tmgas_mesh_type == 1) 
                {
                    ps3.println(""); 
                    fos3.close();
                }
        } catch (IOException e) {
            String output = "Unable to write file";
            Tough2Viewer.toLogFile(output);
            //System.exit(-1);
        }
        return 0;
    }
      public int export_selected_elements(String stringtoadd) {
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        int n_elementstoadd = 0;
        for (int j = 0; j < nxyz; j++) {
            if (Tough2Viewer.dataobj.Block_is_selected[j]) {
                n_elementstoadd++;
            }
        }
        int numberof_cancelletti = stringtoadd.lastIndexOf("#") - stringtoadd.indexOf("#") + 1;
        int max_number_of_digit_of_the_string = (int) Math.pow((double) 10.0, (double) numberof_cancelletti);
        if (n_elementstoadd > max_number_of_digit_of_the_string) {
            String message = "Please add more # to the string";
            JOptionPane.showMessageDialog(null, message);
            return 1;
        }

        String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        String filenamemesh = "";
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            String FileNameMesh = fc.getSelectedFile().toString();
            filenamemesh = FileNameMesh;
        } else {
            return 0;
        }

        String File_out_mesh = filenamemesh + ".selection";
        try {
            FileOutputStream fos = new FileOutputStream(File_out_mesh, false);
            PrintStream ps;
            ps = new PrintStream(fos);
            String lineaOUT;
            lineaOUT = "ELEME - SELECTED ELEMENTS File for " + File_out_mesh + " generated with Tough2Viewer - by Stebond.";
            ps.println(lineaOUT);
            ArrayList conne_to_keep = new ArrayList();
            int progreesive_id = 0;
            for (int j = 0; j < nxyz; j++) {
                if (Tough2Viewer.dataobj.Block_is_selected[j]) {

                    String format = String.format("%%0%dd", numberof_cancelletti);
                    String result = String.format(format, progreesive_id);
                    String tail = stringtoadd.substring(stringtoadd.lastIndexOf("#") + 1);
                    String final_string = stringtoadd.substring(0, stringtoadd.indexOf("#")) + result + tail;
                    lineaOUT = Tough2Viewer.dataobj.get_BlockName(j) + final_string;
                    //now we search if this eleme has conne with the other eleme out of this selection
                    ps.println(lineaOUT);
                    progreesive_id++;
                }
            }
            ps.println("");
            fos.close();
        } catch (IOException e) {
            String output = "Unable to write file";
            Tough2Viewer.toLogFile(output);
            //System.exit(-1);
        }
        return 0;
    }   
    public boolean read_selection_file(String file) {

        String title = "Clear previous selection confirmation";
        String message = "Clear previous block selection and continue?";
        int reply = JOptionPane.showConfirmDialog(null, message, title, JOptionPane.YES_NO_OPTION);
        if (reply == JOptionPane.NO_OPTION) {
                return false;
        }
        for(int i=0;i<Tough2Viewer.dataobj.get_nxyz();i++)
        {
            Tough2Viewer.dataobj.Block_is_selected[i]=false;
        }

       
       
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);
            linea = (String) dis.readLine();//this is the header...value not used
            boolean end_conne = true;
            while (dis.available() != 0 || end_conne) {
                linea = (String) dis.readLine();
                if (linea.contains("CONNE") || linea.contains("conne")) {
                    break;
                }
                if (linea.length() < Tough2Viewer.dataobj.eleme_lenght) {
                    break;
                }
                String sottostringa;
                sottostringa = linea.substring(0, Tough2Viewer.dataobj.eleme_lenght);
                for (int i = 0; i < nxyz; i++) {
                    if (Tough2Viewer.dataobj.get_BlockName(i).equals(sottostringa)) {
                        add_or_remove_multiple_selection(i);

                    }

                }

            }
            fis.close();
            bis.close();
            dis.close();
        } catch (FileNotFoundException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        } catch (IOException e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }

        return true;
    }
     public void add_or_remove_multiple_selection(int position) {
        boolean to_add = true;
        for (int i = 0; i < selected_blocks.size(); i++) {
            if ((Integer) selected_blocks.get(i) == position) {
                to_add = false;
                selected_blocks.remove(i);
                Tough2Viewer.dataobj.Block_is_selected[position] = false;
                repaint_model(position);
                break;
            }

        }
        if (to_add) {
            selected_blocks.add(position);
            Tough2Viewer.dataobj.Block_is_selected[position] = true;
            highLightBlock(position, false);
        }

        update_block_Info(position);

    }
     public void shiftLayerXYBlock(int position, float Zshift) {
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        Transform3D BoxMat = new Transform3D();
        BoxTrans[position].getTransform(BoxMat);
        Vector3d posXYZ = new Vector3d();
        BoxMat.get(posXYZ);
        double z_location = posXYZ.z;
        for (int i = 0; i < nxyz; i++) {
            BoxTrans[i].getTransform(BoxMat);
            Vector3d posXYZ_i = new Vector3d();
            BoxMat.get(posXYZ_i);
            if (z_location <= posXYZ_i.z) {
                posXYZ_i.setZ(posXYZ_i.getZ() + Zshift);
                BoxMat.set(posXYZ_i);
                BoxTrans[i].setTransform(BoxMat);
            }
        }
    }

    public void shiftLayerXZBlock(int position, float Yshift) {
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        Transform3D BoxMat = new Transform3D();
        BoxTrans[position].getTransform(BoxMat);
        Vector3d posXYZ = new Vector3d();
        BoxMat.get(posXYZ);
        double y_location = posXYZ.y;
        for (int i = 0; i < nxyz; i++) {
            BoxTrans[i].getTransform(BoxMat);
            Vector3d posXYZ_i = new Vector3d();
            BoxMat.get(posXYZ_i);
            if (y_location < posXYZ_i.y) {
                posXYZ_i.setY(posXYZ_i.getY() + Yshift);
                BoxMat.set(posXYZ_i);
                BoxTrans[i].setTransform(BoxMat);
            }
        }
    }

    public void shiftLayerYZBlock(int position, float Xshift) {
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        Transform3D BoxMat = new Transform3D();
        BoxTrans[position].getTransform(BoxMat);
        Vector3d posXYZ = new Vector3d();

        BoxMat.get(posXYZ);
        double x_location = posXYZ.x;

        for (int i = 0; i < nxyz; i++) {
            BoxTrans[i].getTransform(BoxMat);
            Vector3d posXYZ_i = new Vector3d();
            BoxMat.get(posXYZ_i);
            if (x_location < posXYZ_i.x) {
                posXYZ_i.setX(posXYZ_i.getX() + Xshift);
                BoxMat.set(posXYZ_i);
                BoxTrans[i].setTransform(BoxMat);
            }
        }

    }
     public void repaint_model(int pos) {
        int timestep = Tough2Viewer.dataobj.get_actualTimeToPlot();
        int variablename = Tough2Viewer.dataobj.get_actualVariableToPlot();
        double variableMinMax[];
        variableMinMax = new double[4];
        variableMinMax[0] = Tough2Viewer.dataobj.get_GlobalScale(variablename, 0);
        variableMinMax[1] = Tough2Viewer.dataobj.get_GlobalScale(variablename, 1);
        double rangeVariable;
        rangeVariable = variableMinMax[1] - variableMinMax[0];
        if (rangeVariable <= 0) {
            rangeVariable = 1.0f;
        }
        boolean visible_i_b = Tough2Viewer.dataobj.is_rocktype_visible(Tough2Viewer.dataobj.get_RockType(pos));
        if (VariableGroupSupport.colorByVariable(appMaterialColor)) {
            colore = Tough2Viewer.dataobj.getColo3fscale();
        } else {
            colore = Tough2Viewer.dataobj.getColo3fRocksTypes();
        }
        double ROI_xmin = Tough2Viewer.dataobj.get_ROI_xmin();
        double ROI_ymin = Tough2Viewer.dataobj.get_ROI_ymin();
        double ROI_zmin = Tough2Viewer.dataobj.get_ROI_zmin();
        double ROI_xmax = Tough2Viewer.dataobj.get_ROI_xmax();
        double ROI_ymax = Tough2Viewer.dataobj.get_ROI_ymax();
        double ROI_zmax = Tough2Viewer.dataobj.get_ROI_zmax();
        double HideROI_xmin = Tough2Viewer.dataobj.get_HideROI_xmin();
        double HideROI_ymin = Tough2Viewer.dataobj.get_HideROI_ymin();
        double HideROI_zmin = Tough2Viewer.dataobj.get_HideROI_zmin();
        double HideROI_xmax = Tough2Viewer.dataobj.get_HideROI_xmax();
        double HideROI_ymax = Tough2Viewer.dataobj.get_HideROI_ymax();
        double HideROI_zmax = Tough2Viewer.dataobj.get_HideROI_zmax();
        float scalecolor = (float) (colore.length - 1.0f);

        //index1: n_block
        //index2: timestep
        //index3: variable
        int color_index = 0;
        Color3f finalColor = new Color3f();
        if (VariableGroupSupport.colorByVariable(appMaterialColor)) {
            if (Tough2Viewer.dataobj.get_dataArray(pos, timestep, variablename) < variableMinMax[0]) {
                finalColor = new Color3f(.1f, .1f, .1f);
            }
            if (Tough2Viewer.dataobj.get_dataArray(pos, timestep, variablename) > variableMinMax[1]) {
                finalColor = new Color3f(.9f, .9f, .9f);
            }
            if (Tough2Viewer.dataobj.get_dataArray(pos, timestep, variablename) <= variableMinMax[1] && Tough2Viewer.dataobj.get_dataArray(pos, timestep, variablename) >= variableMinMax[0]) {
                color_index = (int) ((Tough2Viewer.dataobj.get_dataArray(pos, timestep, variablename) - variableMinMax[0]) / (rangeVariable) * scalecolor);
                finalColor = new Color3f(colore[color_index].x, colore[color_index].y, colore[color_index].z);
            }
        } else {
            color_index = Tough2Viewer.dataobj.get_RockType(pos);
            finalColor = new Color3f(colore[color_index].x, colore[color_index].y, colore[color_index].z);
        }
        Appearance appMyBox = new Appearance();
        ColoringAttributes ca = new ColoringAttributes();
        if (Tough2Viewer.dataobj.get_useMoreRealisticColor()) {
            // Globally used colors
            Color3f black = new Color3f(0.0f, 0.0f, 0.0f);
            Color3f white = new Color3f(1.0f, 1.0f, 1.0f);
            Material matMybox = new Material(finalColor, black, finalColor, white, 100.f);
            matMybox.setLightingEnable(true);
            appMyBox.setMaterial(matMybox);
            if (Tough2Viewer.dataobj.ID_grid_type < 2) {
                shapeBox[pos].setAppearance(appMyBox);
            } else {
                myVorPlusPlusBox[pos].setAppearance(appMyBox);
            }
            //shapeBox[pos].setAppearance(appMyBox);
        } else {
            appMyBox = shapeBox[pos].getAppearance();
            ca.setColor(finalColor);
            appMyBox.setColoringAttributes(ca);
        }
        double Xo = Tough2Viewer.dataobj.get_Xo(pos);
        double Yo = Tough2Viewer.dataobj.get_Yo(pos);
        double Zo = Tough2Viewer.dataobj.get_Zo(pos);
        boolean isInROI = false;
        boolean isInHideROI = false;
        if (Xo >= ROI_xmin & Xo <= ROI_xmax) {
            if (Yo >= ROI_ymin & Yo <= ROI_ymax) {
                if (Zo >= ROI_zmin & Zo <= ROI_zmax) {
                    isInROI = true;
                }
            }
        }
        if (isInROI) {
            if (visible_i_b) {
                posMaskBox.set(pos);
            } else {
                posMaskBox.clear(pos);
            }
        } else {
            posMaskBox.clear(pos);
        }
        if (Tough2Viewer.dataobj.get_useHideROI()) {
            if (Xo >= HideROI_xmin & Xo <= HideROI_xmax) {
                if (Yo >= HideROI_ymin & Yo <= HideROI_ymax) {
                    if (Zo >= HideROI_zmin & Zo <= HideROI_zmax) {
                        isInHideROI = true;
                    }
                }
            }
            if (isInHideROI) {
                posMaskBox.clear(pos);
            }
        }
        posSwitchBox.setChildMask(posMaskBox);
        if (Tough2Viewer.dataobj.Block_is_selected[pos]) {
            highLightBlock(pos, false);
        }
    }
     
      private OffScreenCanvas3D createOffScreenCanvas(Canvas3D onScreenCanvas3D) {
        // Create the off-screen Canvas3D object
        // request an offscreen Canvas3D with a single buffer configuration
        GraphicsConfigTemplate3D template = new GraphicsConfigTemplate3D();
        template.setDoubleBuffer(GraphicsConfigTemplate3D.UNNECESSARY);
        GraphicsConfiguration gc
                = GraphicsEnvironment.getLocalGraphicsEnvironment().
                getDefaultScreenDevice().getBestConfiguration(template);

        offScreenCanvas3D = new OffScreenCanvas3D(gc, true);
        // Set the off-screen size based on a scale factor times the
        // on-screen size
        Screen3D sOn = onScreenCanvas3D.getScreen3D();
        Screen3D sOff = offScreenCanvas3D.getScreen3D();
        Dimension dim = sOn.getSize();
        dim.width *= OFF_SCREEN_SCALE;
        dim.height *= OFF_SCREEN_SCALE;
        sOff.setSize(dim);
        sOff.setPhysicalScreenWidth(sOn.getPhysicalScreenWidth()
                * OFF_SCREEN_SCALE);
        sOff.setPhysicalScreenHeight(sOn.getPhysicalScreenHeight()
                * OFF_SCREEN_SCALE);

        // attach the offscreen canvas to the view
        ModelUniverse.getViewer().getView().addCanvas3D(offScreenCanvas3D);

        return offScreenCanvas3D;

    }
public void pickUpBlock(int x, int y) {
        pickBeh1.updateScene2(x, y);
    }
      public void highLightBlock(int pos, boolean clear_prev) {
        keyboard.poll();
        boolean shiftDown = keyboard.keyDown(KeyEvent.VK_SHIFT);
        if (shiftDown) {
            //do nothing
            int imhere = 1;
        } else {
            int old_selection = Tough2Viewer.dataobj.get_selectedIndex();
            if (pos != old_selection) {
                if (old_selection >= 0 && clear_prev) {
                    repaint_model(old_selection);
                }
                Appearance appMyBox = new Appearance();
                ColoringAttributes ca = new ColoringAttributes();
                if (Tough2Viewer.dataobj.get_useMoreRealisticColor()) {
                    // Globally used colors
                    Color3f black = new Color3f(0.0f, 0.0f, 0.0f);
                    Color3f white = new Color3f(1.0f, 1.0f, 1.0f);

                    Color3f objColor = Tough2Viewer.dataobj.selection_color;

                    Material matMybox = new Material(objColor, black, objColor, objColor, 100.f);
                    matMybox.setLightingEnable(true);
                    appMyBox.setMaterial(matMybox);
                    if (Tough2Viewer.dataobj.ID_grid_type < 2) {
                        shapeBox[pos].setAppearance(appMyBox);
                    } else {
                        myVorPlusPlusBox[pos].setAppearance(appMyBox);
                    }
                    //shapeBox[pos].setAppearance(appMyBox);
                } else {
                    Color3f black = new Color3f(0.0f, 0.0f, 0.0f);
                    appMyBox = shapeBox[pos].getAppearance();
                    ca.setColor(black);
                    appMyBox.setColoringAttributes(ca);
                }
                Tough2Viewer.dataobj.set_selectedindex(pos);
                update_block_Info(pos);
            }
        }
    }
      public void repaint_shapes2() {

        for (int j = 0; j < Tough2Viewer.dataobj.Surfaces_Data.size(); j++) {
            SurfaceData a = (SurfaceData) Tough2Viewer.dataobj.Surfaces_Data.get(j);
            PolyShape3D[j].setNewColor(a.get_shape_color3f());
            if (a.isPolyVisible()) {
                posMaskPolyShapes.set(j);
            } else {
                posMaskPolyShapes.clear(j);
            }
            if (a.isSurfaceVisible()) {
                posMaskSurfaceShapes.set(j);
            } else {
                posMaskSurfaceShapes.clear(j);
            }
        }
        posSwitchPolyShapes.setChildMask(posMaskPolyShapes);
        posSwitchSurfaceShapes.setChildMask(posMaskSurfaceShapes);
        refreshSceneTree();
    }
        public void repaint_shapes() {
        int num_shapes = PolyShape3D.length;
        boolean[] PolyShapesVisible = Tough2Viewer.dataobj.get_PolyShapesVisible();
        boolean[] SurfaceShapesVisible = Tough2Viewer.dataobj.get_SurfaceShapesVisible();
        Color3f[] ColorShapes = Tough2Viewer.dataobj.get_ShapesColor();
        for (int i = 0; i < num_shapes; i++) {
            PolyShape3D[i].setNewColor(ColorShapes[i]);
            if (PolyShapesVisible[i]) {
                posMaskPolyShapes.set(i);
            } else {
                posMaskPolyShapes.clear(i);
            }
            if (SurfaceShapesVisible[i]) {
                posMaskSurfaceShapes.set(i);
            } else {
                posMaskSurfaceShapes.clear(i);
            }
        }
        posSwitchPolyShapes.setChildMask(posMaskPolyShapes);
        posSwitchSurfaceShapes.setChildMask(posMaskSurfaceShapes);
    }
        public void update_model_scene() {

        ModelUniverse.getLocale().removeBranchGraph(ModelScene);
        ModelScene = null;
        ModelScene = createSceneGraphModel();
        ModelUniverse.addBranchGraph(ModelScene);//12-06-04 (line removed)
        repaint_model();
        rebuildSceneTree();

    }
       public void update_block_Info(int position) {

        int i_b = position;
        String output="n=" + Integer.toString(i_b);
        output+=" Bl.Name=" + Tough2Viewer.dataobj.get_BlockName(position);
        output+=" X=" + Double.toString((Tough2Viewer.dataobj.get_Xo(i_b)));
        output+=" Y=" + Double.toString((Tough2Viewer.dataobj.get_Yo(i_b)));
        output+=" Z=" + Double.toString((Tough2Viewer.dataobj.get_Zo(i_b)));
        int rocktype_n = Tough2Viewer.dataobj.get_RockType(position);
        String rocktype_str = Tough2Viewer.dataobj.get_RockType_name(rocktype_n);
        output+=" RockType=" + rocktype_str;
        
        
        highLightBlock(position, true);
        int timestep = Tough2Viewer.dataobj.get_actualTimeToPlot();
        int variable = Tough2Viewer.dataobj.get_actualVariableToPlot();
        double value = Tough2Viewer.dataobj.get_dataArray(position, timestep, variable);
        String variablename = Tough2Viewer.dataobj.get_variables_name(variable);
        String variableUM = Tough2Viewer.dataobj.get_variables_unit(variable);
        output+=variablename + "=" + Double.toString(value) + " " + variableUM;
        blockInfoLabel.setText(output);

    }
       
        public void select_neighbord(int sel) {

        if (sel >= 0) {

            int[][] connectiontable = Tough2Viewer.dataobj.get_ConnectionTable();
            int n_conne = Tough2Viewer.dataobj.get_n_connections();
            for (int i = 0; i < selected_blocks.size(); i++) {
                repaint_model((Integer) selected_blocks.get(i));
            }
            selected_blocks.clear();
            int nxyz = Tough2Viewer.dataobj.get_nxyz();
            for (int j = 0; j < nxyz; j++) {
                Tough2Viewer.dataobj.Block_is_selected[j] = false;
            }
            selected_blocks.add(sel);
            Tough2Viewer.dataobj.Block_is_selected[sel] = true;
            update_block_Info(sel);
            int multi_select_level = Tough2Viewer.dataobj.MultiSelectionLevel;
            ArrayList[] tmp = new ArrayList[multi_select_level];
            for (int j = 0; j < multi_select_level; j++) {
                tmp[j] = new ArrayList();
                for (int k = 0; k < selected_blocks.size(); k++) {
                    sel = (Integer) selected_blocks.get(k);
                    for (int i = 0; i < n_conne; i++) {
                        if (connectiontable[i][0] == sel) {
                            int candidate = connectiontable[i][1];
                            boolean ok = true;
                            for (int i1 = 0; i1 < selected_blocks.size(); i1++) {
                                if (candidate == (Integer) selected_blocks.get(i1)) {
                                    ok = false;
                                    break;
                                }
                            }
                            if (ok) {
                                tmp[j].add(connectiontable[i][1]);
                            }
                        }
                        if (connectiontable[i][1] == sel) {
                            int candidate = connectiontable[i][0];
                            boolean ok = true;
                            for (int i1 = 0; i1 < selected_blocks.size(); i1++) {
                                if (candidate == (Integer) selected_blocks.get(i1)) {
                                    ok = false;
                                    break;
                                }
                            }
                            if (ok) {
                                tmp[j].add(connectiontable[i][0]);
                            }

                        }

                    }
                }
                for (int i2 = 0; i2 < tmp[j].size(); i2++) {
                    int candidate = (Integer) tmp[j].get(i2);
                    boolean ok = true;
                    for (int i1 = 0; i1 < selected_blocks.size(); i1++) {
                        if (candidate == (Integer) selected_blocks.get(i1)) {
                            ok = false;
                            break;
                        }
                    }
                    if (ok) {
                        selected_blocks.add(candidate);
                    }
                    Tough2Viewer.dataobj.Block_is_selected[candidate] = true;
                }
            }
            for (int i = 0; i < selected_blocks.size(); i++) {
                highLightBlock((Integer) selected_blocks.get(i), false);
            }
            highLightBlock((Integer) selected_blocks.get(0), false);
            //writing MESH file related to this selection:
            int the_clicked_block = (int) selected_blocks.get(0);
            String FileNameMesh = "MESH_" + Tough2Viewer.dataobj.get_BlockName(the_clicked_block) + "_Conne_level_" + Integer.toString(multi_select_level) + ".dat";
            String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
            String File_out_mesh = FilePathString + java.io.File.separator + FileNameMesh;
            String File_out_tough2viewerdat = FilePathString + java.io.File.separator + "Tough2Viewer_" + Tough2Viewer.dataobj.get_BlockName(the_clicked_block) + "_Conne_level_" + Integer.toString(multi_select_level) + ".dat";
            try {
                FileOutputStream fos = new FileOutputStream(File_out_mesh, false);
                FileOutputStream fos2 = new FileOutputStream(File_out_tough2viewerdat, false);
                PrintStream ps;
                PrintStream ps2;

                ps = new PrintStream(fos);
                ps2 = new PrintStream(fos2);
                String lineaOUT;
                lineaOUT = "ELEME - MESH File for " + FileNameMesh + " generated with Tough2Viewer - by Stebond. Note: boundary block rocktype=*ocktype";
                ps.println(lineaOUT);
                ArrayList conne_to_keep = new ArrayList();
                for (int k = 0; k < selected_blocks.size(); k++) {
                    int i_block = (int) selected_blocks.get(k);

                    lineaOUT = Tough2Viewer.dataobj.get_BlockName(i_block);
                    //now we search if this eleme has conne with the other eleme out of this selection

                    boolean isboundary = false;
                    for (int i = 0; i < n_conne; i++) {
                        if (connectiontable[i][0] == i_block) {
                            int friend_block = connectiontable[i][1];
                            boolean friend_block_is_in_the_list = false;
                            for (int k1 = 0; k1 < selected_blocks.size(); k1++) {
                                if (friend_block == (int) selected_blocks.get(k1)) {
                                    friend_block_is_in_the_list = true;
                                    boolean to_take = true;
                                    for (int i_k = 0; i_k < conne_to_keep.size(); i_k++) {
                                        int tmp_conne = (int) conne_to_keep.get(i_k);
                                        if (tmp_conne == i) {
                                            to_take = false;
                                            break;
                                        }
                                    }
                                    if (to_take) {
                                        conne_to_keep.add(i);
                                    }

                                }
                            }
                            if (!friend_block_is_in_the_list) {
                                isboundary = true;
                            }
                        }
                    }
                    for (int i = 0; i < n_conne; i++) {
                        if (connectiontable[i][1] == i_block) {
                            int friend_block = connectiontable[i][0];
                            boolean friend_block_is_in_the_list = false;
                            for (int k1 = 0; k1 < selected_blocks.size(); k1++) {
                                if (friend_block == (int) selected_blocks.get(k1)) {
                                    friend_block_is_in_the_list = true;
                                    boolean to_take = true;
                                    for (int i_k = 0; i_k < conne_to_keep.size(); i_k++) {
                                        int tmp_conne = (int) conne_to_keep.get(i_k);
                                        if (tmp_conne == i) {
                                            to_take = false;
                                            break;
                                        }
                                    }
                                    if (to_take) {
                                        conne_to_keep.add(i);
                                    }
                                }
                            }
                            if (!friend_block_is_in_the_list) {
                                isboundary = true;
                            }
                        }
                    }
                    int rocktype_num = Tough2Viewer.dataobj.get_RockType(i_block);
                    String rocktype = Tough2Viewer.dataobj.get_RockType_name(rocktype_num);

                    if (isboundary) {
                        rocktype = "*" + rocktype.substring(1);
                    }
                    lineaOUT = lineaOUT + "          " + rocktype;
                    double vol = Tough2Viewer.dataobj.get_BlockVolume(i_block);
                    String strvol1 = MeshNumberFormat.fmt("%10.3e", vol);
                    strvol1 = strvol1.replace(",", ".");
                    lineaOUT = lineaOUT + strvol1;
                    String Surface = "                    ";
                    lineaOUT += Surface;
                    String CoordX = MeshNumberFormat.fmt("%10.3e", Tough2Viewer.dataobj.get_Xo(i_block)).replace(",", ".");
                    String CoordY = MeshNumberFormat.fmt("%10.3e", Tough2Viewer.dataobj.get_Yo(i_block)).replace(",", ".");
                    String CoordZ = MeshNumberFormat.fmt("%10.3e", Tough2Viewer.dataobj.get_Zo(i_block)).replace(",", ".");
                    lineaOUT += CoordX + CoordY + CoordZ;
                    ps.println(lineaOUT);
                    if (Tough2Viewer.dataobj.ID_grid_type == 2) {
                        lineaOUT = (String) Tough2Viewer.dataobj.tough2viewerdatfile.get(i_block);
                        ps2.println(lineaOUT);
                    }
                }
                ps.println("");
                ps.println("CONNE");
                for (int i_c = 0; i_c < conne_to_keep.size(); i_c++) {
                    String conne_str = (String) Tough2Viewer.dataobj.conneArrayList.get((int) conne_to_keep.get(i_c));
                    ps.println(conne_str);
                }
                ps.println("");
                fos.close();
                fos2.close();
            } catch (IOException e) {
                String output = "Unable to write file";
                Tough2Viewer.toLogFile(output);
                //System.exit(-1);
            }
        }

    }
    public void reset_block_positions() {

        int nxyz;
        nxyz = Tough2Viewer.dataobj.get_nxyz();
        int nxy = Tough2Viewer.dataobj.get_nxy();

        double Zfactor = Tough2Viewer.dataobj.get_Zfactor();
        for (int i_b = 0; i_b < nxyz; i_b = i_b + 1) {
            double xo = (double) ((Tough2Viewer.dataobj.get_Xo(i_b) - Tough2Viewer.dataobj.get_xmin()) * riduzione + xmin);
            double yo = (double) ((Tough2Viewer.dataobj.get_Yo(i_b) - Tough2Viewer.dataobj.get_ymin()) * riduzione + ymin);
            double zo = (Tough2Viewer.dataobj.get_Zo(i_b) - Tough2Viewer.dataobj.get_zmin()) * riduzione * Zfactor + zmin;
            Transform3D BoxMat = new Transform3D();
            BoxTrans[i_b].getTransform(BoxMat);
            Vector3d posXYZ = new Vector3d();
            BoxMat.get(posXYZ);
            posXYZ.setX(xo);
            posXYZ.setY(yo);
            posXYZ.setZ(zo);
            BoxMat.set(posXYZ);
            BoxTrans[i_b].setTransform(BoxMat);
            //ModelobjRoot.addChild(BoxTrans[i_b]);
            int yes = 0;
        }
    }
     public void repaint_shape_surface(int index, Color3f color1, Color3f color2, Color3f color3, Color3f color4, float value, float Transparency, PolygonAttributes pa) {

        Surfaces_Generic_Shape3D[index].setNewColor(color1, color2, color3, color4, value, Transparency, pa);
        Surfaces_Generic_Shape3D[index].setPolygonAttributes(pa.getBackFaceNormalFlip(), pa.getCullFace(), pa.getPolygonMode());
    }

    public Appearance get_color_surface(int index) {
        return Surfaces_Generic_Shape3D[index].getAppearance();
    }

    double get_crease_angle(int index) {
        return Surfaces_Generic_Shape3D[index].getCreaseAngle();
    }

    public void set_crease_angle(int index, double creaseangle) {
        Surfaces_Generic_Shape3D[index].setCreaseAngle(creaseangle);
    }
    /** Shows or hides the axes with coordinates (see CoordinateAxes3D). */
    public void setCoordAxesVisibility(boolean visible) {
        if (posMaskCoordAxes == null || posSwitchCoordAxes == null) {
            return;
        }
        if (visible && posSwitchCoordAxes.numChildren() > 0) {
            posMaskCoordAxes.set(0);
        } else {
            posMaskCoordAxes.clear(0);
        }
        posSwitchCoordAxes.setChildMask(posMaskCoordAxes);
        refreshSceneTree();
    }

    /** Switches on or off one of the lights of the model (0-2 directional, 3 ambient). */
    public void set_light(boolean value, int i) {
        if (posMaskLigthModel == null || posSwitchLigthModel == null) {
            return;
        }
        if (value) {
            posMaskLigthModel.set(i);
        } else {
            posMaskLigthModel.clear(i);
        }
        posSwitchLigthModel.setChildMask(posMaskLigthModel);
    }

    /** Applies the directions of the lights that are in the options. */
    public void set_light_direction() {
        if (lgt1 != null && lgt2 != null && lgt3 != null) {
            lgt1.setDirection(Tough2Viewer.dataobj.lDir1);
            lgt2.setDirection(Tough2Viewer.dataobj.lDir2);
            lgt3.setDirection(Tough2Viewer.dataobj.lDir3);
        }
    }

    /** Applies the background colour that is in the options. */
    public void setbackground() {
        if (bgNode != null) {
            bgNode.setColor(Tough2Viewer.dataobj.bgColor);
        }
    }

    public void setAxisVisibility(Boolean visible) {
        if (visible) {
            posMaskAxis.set(0);
        } else {
            posMaskAxis.clear(0);
        }
        posSwitchAxis.setChildMask(posMaskAxis);
        refreshSceneTree();
    }

    // ---------------------------------------------------------------------
    // Scene tree: visibility of the objects (eye icons)
    // ---------------------------------------------------------------------
    public void setBoundVisible(boolean visible) {
        boundVisible = visible;
        posMaskBound.set(0, visible);
        posSwitchBound.setChildMask(posMaskBound);
        refreshSceneTree();
    }

    public void setBlocksVisible(boolean visible) {
        blocksVisible = visible;
        posMaskBlocks.set(0, visible);
        posSwitchBlocks.setChildMask(posMaskBlocks);
    }

    private void refreshSceneTree() {
        if (sceneTree != null) {
            sceneTree.refresh();
        }
    }

    private void rebuildSceneTree() {
        if (sceneTree != null) {
            sceneTree.rebuild();
        }
    }

    private SceneTreeSupport.Host createSceneTreeHost() {
        return new SceneTreeSupport.Host() {
            public boolean isBoundVisible() {
                return boundVisible;
            }

            public void setBoundVisible(boolean visible) {
                CoordinateAxes3D.applyBoundVisibility(visible);
            }

            public boolean isAxisVisible() {
                return posMaskAxis != null && posMaskAxis.get(0);
            }

            public void setAxisVisible(boolean visible) {
                Tough2Viewer.dataobj.axis3dvisible = visible;
                setAxisVisibility(visible);
            }

            public boolean isCoordAxesVisible() {
                return posMaskCoordAxes != null && posMaskCoordAxes.get(0);
            }

            public void setCoordAxesVisible(boolean visible) {
                CoordinateAxes3D.applyVisibility(visible);
            }

            public boolean isBlocksVisible() {
                return blocksVisible;
            }

            public void setBlocksVisible(boolean visible) {
                BlockModel3D_BETA.this.setBlocksVisible(visible);
            }

            public int getSurfaceCount() {
                return Tough2Viewer.dataobj.Surfaces_Data.size();
            }

            public String getSurfaceName(int index) {
                return ((SurfaceData) Tough2Viewer.dataobj.Surfaces_Data.get(index)).get_file_name();
            }

            public boolean isSurfaceVisible(int index) {
                return ((SurfaceData) Tough2Viewer.dataobj.Surfaces_Data.get(index)).isSurfaceVisible();
            }

            public void setSurfaceVisible(int index, boolean visible) {
                ((SurfaceData) Tough2Viewer.dataobj.Surfaces_Data.get(index)).set_isSurfaceVisible(visible);
                repaint_shapes2();
            }

            public int getRockTypeCount() {
                return Tough2Viewer.dataobj.rocktype_visible == null ? 0 : Tough2Viewer.dataobj.rocktype_visible.length;
            }

            public String getRockTypeName(int index) {
                return Tough2Viewer.dataobj.get_RockType_name(index);
            }

            public boolean isRockTypeVisible(int index) {
                return Tough2Viewer.dataobj.is_rocktype_visible(index);
            }

            public void setRockTypeVisible(int index, boolean visible) {
                Tough2Viewer.dataobj.set_rocktype_visible(index, visible);
                repaint_model();
            }

            public int getPathFileCount() {
                return Tough2Viewer.dataobj.pathLines.size();
            }

            public String getPathFileName(int index) {
                return Tough2Viewer.dataobj.pathLines.get(index).name;
            }

            public boolean isPathFileVisible(int index) {
                return Tough2Viewer.dataobj.pathLines.get(index).visible;
            }

            public void setPathFileVisible(int index, boolean visible) {
                Tough2Viewer.dataobj.pathLines.get(index).visible = visible;
                if (pathNode != null) {
                    pathNode.applyVisibility();
                }
            }

            public boolean isPathLinesVisible() {
                return Tough2Viewer.dataobj.pathVisible;
            }

            public void setPathLinesVisible(boolean visible) {
                Tough2Viewer.dataobj.pathVisible = visible;
                if (pathNode != null) {
                    pathNode.applyVisibility();
                }
            }

            public boolean isPathVectorsVisible() {
                return Tough2Viewer.dataobj.pathVectorsVisible;
            }

            public void setPathVectorsVisible(boolean visible) {
                Tough2Viewer.dataobj.pathVectorsVisible = visible;
                if (pathNode != null) {
                    pathNode.applyVisibility();
                }
            }

            public int getIsoCount() {
                return isoLayer == null ? 0 : isoLayer.levelCount();
            }

            public String getIsoName(int index) {
                return isoLayer.levelLabel(index);
            }

            public boolean isIsoVisible(int index) {
                return Tough2Viewer.dataobj.isoVisible3D && isoLayer.isLevelVisible(index);
            }

            public void setIsoVisible(int index, boolean visible) {
                isoLayer.setLevelVisible(index, visible);
            }

            public void editIso(int index) {
                if (index < 0) {
                    IsoSurfaceListDialog.open(BlockModel3D_BETA.this, isoLayer);
                } else {
                    IsoSurfaceEditDialog.open(BlockModel3D_BETA.this, isoLayer, index);
                }
            }

            public boolean isIsoFolderVisible() {
                return Tough2Viewer.dataobj.isoVisible3D;
            }

            public int getSliceCount() {
                return sliceLayer == null ? 0 : sliceLayer.planeCount();
            }

            public String getSliceName(int index) {
                return sliceLayer.planeLabel(index);
            }

            public boolean isSliceVisible(int index) {
                return sliceLayer.isPlaneVisible(index);
            }

            public void setSliceVisible(int index, boolean visible) {
                sliceLayer.setPlaneVisible(index, visible);
            }

            public boolean isSliceFolderVisible() {
                return Tough2Viewer.dataobj.slicesVisible3D;
            }

            public void setSliceFolderVisible(boolean visible) {
                SlicePlaneLayer.applyVisibilityAll(visible);
            }

            public void editSlice(int index) {
                SlicePlaneDialog.open(BlockModel3D_BETA.this, sliceLayer, index);
            }

            public void removeSlice(int index) {
                sliceLayer.removePlane(index);
            }

            public double getSliceOpacity(int index) {
                return sliceLayer.getPlaneOpacity(index);
            }

            public void setSliceOpacity(int index, double opacity) {
                sliceLayer.setPlaneOpacity(index, opacity);
            }

            public void setIsoFolderVisible(boolean visible) {
                IsoSurfaceLayer.applyVisibilityAll(visible);
            }

            public boolean isPolylineVisible(int index) {
                return ((SurfaceData) Tough2Viewer.dataobj.Surfaces_Data.get(index)).isPolyVisible();
            }

            public void setPolylineVisible(int index, boolean visible) {
                ((SurfaceData) Tough2Viewer.dataobj.Surfaces_Data.get(index)).set_isPolyVisible(visible);
                repaint_shapes2();
            }
        };
    }

    /**
     * Layout of the window, set here (and not in the generated code of the form)
     * so that it survives a regeneration by the NetBeans form editor: the tool bar
     * on top, the slider at the bottom and the scene tree + 3D panel filling
     * the rest of the window.
     */
    private void customizeFrame() {
        java.awt.Container cp = getContentPane();
        cp.removeAll();
        cp.setLayout(new java.awt.BorderLayout());

        jToolBar3.setFloatable(false);
        jButtonOptions.setText("");
        jButtonOptions.setIcon(new javax.swing.ImageIcon(FormIcons.render("gear", new java.awt.Color(0x5C6670), 24)));
        jBtnIsoSurface = new javax.swing.JButton();
        jBtnIsoSurface.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_isosurface.png")));
        jBtnIsoSurface.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_isosurface_pressed.png")));
        jBtnIsoSurface.setToolTipText("Isosurfaces of the variable shown: settings");
        jBtnIsoSurface.setFocusable(false);
        jBtnIsoSurface.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnIsoSurface.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnIsoSurface.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                IsoSurfaceDialog.open(BlockModel3D_BETA.this, isoLayer);
            }
        });
        jToolBar3.add(jBtnIsoSurface);
        jBtnSlicePlane = new javax.swing.JButton();
        jBtnSlicePlane.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_slice.png")));
        jBtnSlicePlane.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_slice_pressed.png")));
        jBtnSlicePlane.setToolTipText("Slice planes colored with the variable shown: add and edit");
        jBtnSlicePlane.setFocusable(false);
        jBtnSlicePlane.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnSlicePlane.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnSlicePlane.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SlicePlaneDialog.open(BlockModel3D_BETA.this, sliceLayer);
            }
        });
        jToolBar3.add(jBtnSlicePlane);
        jToolBar3.add(jButtonOptions);
        javax.swing.JScrollPane toolScroll = new javax.swing.JScrollPane(jToolBar3,
                javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        toolScroll.setBorder(null);
        toolScroll.setPreferredSize(new Dimension(100, jToolBar3.getPreferredSize().height + 14));
        cp.add(toolScroll, java.awt.BorderLayout.NORTH);

        jSplitPane1.setDividerLocation(220);
        jSplitPane1.setResizeWeight(0.0);
        jSplitPane1.setContinuousLayout(true);
        jSplitPane1.setOneTouchExpandable(true);
        jScrollPane1.setMinimumSize(new Dimension(120, 100));
        drawingPanel.setPreferredSize(new Dimension(900, 650));
        drawingPanel.setMinimumSize(new Dimension(200, 200));
        cp.add(jSplitPane1, java.awt.BorderLayout.CENTER);
        jLabel1.setText("Time step:");
        jPanel1.add(blockInfoLabel);//the block information is shown after the slider
        cp.add(jPanel1, java.awt.BorderLayout.SOUTH);

        applyToolTips();

        pack();
        java.awt.Dimension screen = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1400, (int) (screen.width * 0.92)), Math.min(900, (int) (screen.height * 0.9)));
        setLocationRelativeTo(null);
    }

    /** Clear, descriptive tool tips for all the buttons of the tool bar. */
    private void applyToolTips() {
        jBtnTop.setToolTipText("Top view (looking down the Z axis)");
        jBtnBottom.setToolTipText("Bottom view (looking up the Z axis)");
        jBtnRight.setToolTipText("Right view");
        jBtnLeft.setToolTipText("Left view");
        jBtnFront.setToolTipText("Front view");
        jBtnBack.setToolTipText("Back view");
        jBtnParallelView.setToolTipText("Parallel (orthographic) projection");
        jBtnPerspectiveView.setToolTipText("Perspective projection");
        jTBtn_XY.setToolTipText("Shift the layers of blocks in the XY plane (click on a block of the layer)");
        jTBtn_YZ.setToolTipText("Shift the layers of blocks in the YZ plane (click on a block of the layer)");
        jTBtn_XZ.setToolTipText("Shift the layers of blocks in the XZ plane (click on a block of the layer)");
        jBtnExpandZ.setToolTipText("Explode the model: separate the layers along Z");
        jBtnExpandX.setToolTipText("Explode the model: separate the layers along X");
        jBtn_resetPosition.setToolTipText("Reset the position of all the blocks");
        jTBtn_Get2DPlot.setToolTipText("Get a 2D plot of the model");
        jTBtnSetVOI.setToolTipText("Set the volume of interest (blocks outside it are hidden)");
        appMaterialColor.setToolTipText("Color the blocks by variable value or by rock type");
        chooseVariable.setToolTipText("Variable used to color the blocks");
        jBtnFindBock.setToolTipText("Find a block by name or number");
        jBtnSnapShot.setToolTipText("Take a snapshot of the 3D view");
        jBtnMultipleSnapshot.setToolTipText("Take snapshots of many time steps automatically");
        jTBtnInfo.setToolTipText("Show the information of the selected block");
        jTBtnRealTiimeInfo.setToolTipText("Show the block information in real time while moving the mouse");
        jTglBtnMultipleSelection.setToolTipText("Select several blocks with the mouse");
        jTBtnSelectNeighbours.setToolTipText("Select the neighbours of the clicked block");
        jTglBtnAdvanceSelection.setToolTipText("Advanced block selection");
        jBtnEditSelection.setToolTipText("Modify the properties of the selected blocks");
        jBtnSurfaceControl.setToolTipText("Surface control: colors, transparency and visibility of surfaces and polylines");
        jButtonOptions.setToolTipText("Options");
        jSlider1.setToolTipText("Time step");
        jTree1.setToolTipText("Objects of the 3D scene. Click the eye to show or hide an object.");
    }

    /** Isosurfaces of this window (null before the scene is built). */
    IsoSurfaceLayer getIsoLayer() {
        return isoLayer;
    }

    /** Slice planes of this window (null before the scene is built). */
    SlicePlaneLayer getSliceLayer() {
        return sliceLayer;
    }

    public void repaint_model() {
        if (isoLayer != null) {
            isoLayer.refresh();//variable or time step changed
        }
        if (sliceLayer != null) {
            sliceLayer.refresh();
        }
        if (Tough2Viewer.dataobj.use_multiProcessors) {
            //use multple processor
            int nxyz = Tough2Viewer.dataobj.get_nxyz();
            ForkRepaint3DModelVoroBeta fb = new ForkRepaint3DModelVoroBeta(0, nxyz, this);

            ForkJoinPool pool = new ForkJoinPool();

            long startTime = System.currentTimeMillis();
            pool.invoke(fb);
            long endTime = System.currentTimeMillis();

            System.out.println("Repaint MP took " + (endTime - startTime)
                    + " milliseconds.");
            return;
        }

        long startTime = System.currentTimeMillis();

        int timestep = Tough2Viewer.dataobj.get_actualTimeToPlot();
        int variablename = Tough2Viewer.dataobj.get_actualVariableToPlot();
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        boolean logaritmic_scale = Tough2Viewer.dataobj.get_logaritmicscale();
        double variableMinMax[];
        variableMinMax = new double[4];
        if (logaritmic_scale == false) {
            variableMinMax[0] = Tough2Viewer.dataobj.get_GlobalScale(variablename, 0);
            variableMinMax[1] = Tough2Viewer.dataobj.get_GlobalScale(variablename, 1);
        } else {
            variableMinMax[0] = (float) Math.log10(Tough2Viewer.dataobj.get_GlobalScale(variablename, 0));
            variableMinMax[1] = (float) Math.log10(Tough2Viewer.dataobj.get_GlobalScale(variablename, 1));
        }
        String variable_name = Tough2Viewer.dataobj.get_variables_name(variablename);
       // myscale1.set_text(variable_name + " " + Float.toString(variableMinMax[0]), variable_name + " " + Float.toString(variableMinMax[1]));
        double rangeVariable;

        rangeVariable = variableMinMax[1] - variableMinMax[0];
        if (rangeVariable <= 0) {
            rangeVariable = 1.0f;
        }
        if (VariableGroupSupport.colorByVariable(appMaterialColor)) {
            colore = Tough2Viewer.dataobj.getColo3fscale();
        } else {
            colore = Tough2Viewer.dataobj.getColo3fRocksTypes();
        }
        double ROI_xmin = Tough2Viewer.dataobj.get_ROI_xmin();
        double ROI_ymin = Tough2Viewer.dataobj.get_ROI_ymin();
        double ROI_zmin = Tough2Viewer.dataobj.get_ROI_zmin();
        double ROI_xmax = Tough2Viewer.dataobj.get_ROI_xmax();
        double ROI_ymax = Tough2Viewer.dataobj.get_ROI_ymax();
        double ROI_zmax = Tough2Viewer.dataobj.get_ROI_zmax();
        double HideROI_xmin = Tough2Viewer.dataobj.get_HideROI_xmin();
        double HideROI_ymin = Tough2Viewer.dataobj.get_HideROI_ymin();
        double HideROI_zmin = Tough2Viewer.dataobj.get_HideROI_zmin();
        double HideROI_xmax = Tough2Viewer.dataobj.get_HideROI_xmax();
        double HideROI_ymax = Tough2Viewer.dataobj.get_HideROI_ymax();
        double HideROI_zmax = Tough2Viewer.dataobj.get_HideROI_zmax();
        float scalecolor = (float) (colore.length - 1.0f);
//        if(Tough2Viewer.dataobj.ID_grid_type==2){
//       int t2vdat=Tough2Viewer.dataobj.VoroPPData.size();
//       nxyz=Math.min(t2vdat,nxyz);
//   }
        for (int i_b = 0; i_b < nxyz; i_b++) {
            //index1: n_block
            //index2: timestep
            //index3: variable
            boolean visible_i_b = true;
            int color_index = 0;
            Color3f finalColor = new Color3f();
            boolean isOutOfRange = false;
            if (VariableGroupSupport.colorByVariable(appMaterialColor)) {
                if (Tough2Viewer.dataobj.get_dataArray(i_b, timestep, variablename) < variableMinMax[0]) {
                    finalColor = new Color3f(.1f, .1f, .1f);
                    isOutOfRange = true;
                }
                if (Tough2Viewer.dataobj.get_dataArray(i_b, timestep, variablename) > variableMinMax[1]) {
                    finalColor = new Color3f(.9f, .9f, .9f);
                    isOutOfRange = true;
                }
                double val1;
                if (logaritmic_scale == false) {
                    val1 = Tough2Viewer.dataobj.get_dataArray(i_b, timestep, variablename);

                } else {
                    val1 = Math.log10(Tough2Viewer.dataobj.get_dataArray(i_b, timestep, variablename));
                }
                if (val1 <= variableMinMax[1] && val1 >= variableMinMax[0]) {
                    color_index = (int) ((val1 - variableMinMax[0]) / (rangeVariable) * scalecolor);

                    //color_index=(int)((Tough2Viewer.dataobj.get_dataArray(i_b, timestep, variablename)-variableMinMax[0])/(rangeVariable)*scalecolor);
                    finalColor = new Color3f(colore[color_index].x, colore[color_index].y, colore[color_index].z);
                }
                visible_i_b = Tough2Viewer.dataobj.is_rocktype_visible(Tough2Viewer.dataobj.get_RockType(i_b));
            } else {
                color_index = Tough2Viewer.dataobj.get_RockType(i_b);
                finalColor = new Color3f(colore[color_index].x, colore[color_index].y, colore[color_index].z);
                visible_i_b = Tough2Viewer.dataobj.is_rocktype_visible(color_index);
            }
            Appearance appMyBox = new Appearance();
            ColoringAttributes ca = new ColoringAttributes();
            if (Tough2Viewer.dataobj.get_useMoreRealisticColor())
            {
                // Globally used colors
                Color3f black = new Color3f(0.0f, 0.0f, 0.0f);
                Color3f black1 =  new Color3f(finalColor.x*0.01f,finalColor.y*0.01f,finalColor.z*0.01f);
                Color3f white = new Color3f(1.0f, 1.0f, 1.0f);
                //Color3f objColor=colore[color_index];
                Material matMybox = new Material(finalColor, black1, finalColor, white, 100.f);
                matMybox.setLightingEnable(true);
                appMyBox.setMaterial(matMybox);
//            //only for test
//          TransparencyAttributes ta = new TransparencyAttributes(TransparencyAttributes.FASTEST,0.30f);
//            ta.setCapability(TransparencyAttributes.ALLOW_MODE_WRITE);
//            ta.setCapability(TransparencyAttributes.ALLOW_BLEND_FUNCTION_WRITE);
//            ta.setCapability(TransparencyAttributes.ALLOW_VALUE_WRITE);
//            appMyBox.setTransparencyAttributes(ta);
//            //end only for test
                if (Tough2Viewer.dataobj.ID_grid_type < 2) {
                    shapeBox[i_b].setAppearance(appMyBox);

                } else {
                    myVorPlusPlusBox[i_b].setAppearance(appMyBox);
                }

            } else {
                appMyBox = shapeBox[i_b].getAppearance();
                ca.setColor(finalColor);
                appMyBox.setColoringAttributes(ca);
            }
            double Xo = Tough2Viewer.dataobj.get_Xo(i_b);
            double Yo = Tough2Viewer.dataobj.get_Yo(i_b);
            double Zo = Tough2Viewer.dataobj.get_Zo(i_b);
            boolean isInROI = false;
            boolean isInHideROI = false;
            if (Xo >= ROI_xmin & Xo <= ROI_xmax) {
                if (Yo >= ROI_ymin & Yo <= ROI_ymax) {
                    if (Zo >= ROI_zmin & Zo <= ROI_zmax) {
                        isInROI = true;
                    }
                }
            }
            if (isInROI) {
                if (visible_i_b) {
                    posMaskBox.set(i_b);
                } else {
                    posMaskBox.clear(i_b);
                }
            } else {
                posMaskBox.clear(i_b);
            }
            if (Tough2Viewer.dataobj.get_useHideROI()) {
                if (Xo >= HideROI_xmin & Xo <= HideROI_xmax) {
                    if (Yo >= HideROI_ymin & Yo <= HideROI_ymax) {
                        if (Zo >= HideROI_zmin & Zo <= HideROI_zmax) {
                            isInHideROI = true;
                        }
                    }
                }
                if (isInHideROI) {
                    posMaskBox.clear(i_b);
                }
            }
            if (Tough2Viewer.dataobj.get_hideoutofrange()) {
                if (isOutOfRange) {
                    posMaskBox.clear(i_b);
                }
            }
            if (Tough2Viewer.dataobj.Block_is_selected[i_b]) {
                highLightBlock(i_b, false);
            }
        }
        posSwitchBox.setChildMask(posMaskBox);

        int sel = Tough2Viewer.dataobj.get_selectedIndex();
        if (sel >= 0) {
            update_block_Info(sel);
            Appearance appMyBox = new Appearance();
            ColoringAttributes ca = new ColoringAttributes();
            if (Tough2Viewer.dataobj.get_useMoreRealisticColor()) {
                // Globally used colors
                Color3f black = new Color3f(0.0f, 0.0f, 0.0f);
                Color3f white = new Color3f(1.0f, 1.0f, 1.0f);

                Material matMybox = new Material(white, black, white, white, 100.f);
                matMybox.setLightingEnable(true);
                appMyBox.setMaterial(matMybox);
                if (Tough2Viewer.dataobj.ID_grid_type < 2) {
                    shapeBox[sel].setAppearance(appMyBox);
                } else {
                    myVorPlusPlusBox[sel].setAppearance(appMyBox);
                }
                //shapeBox[sel].setAppearance(appMyBox);
            } else {
                Color3f black = new Color3f(0.0f, 0.0f, 0.0f);
                appMyBox = shapeBox[sel].getAppearance();
                ca.setColor(black);
                appMyBox.setColoringAttributes(ca);
            }
        }
        long endTime = System.currentTimeMillis();
        System.out.println("RepaintModel recursive took " + (endTime - startTime)
                + " milliseconds.");
    }
    public void pick(int pos)
   {
       String str_id=Integer.toString(pos);
       //ArrayList singleBox=(ArrayList)Tough2Viewer.dataobj.VoroPPData.get(pos);
       //double[] centerD=(double[])singleBox.get(1);
       //String str_xyz=Double.toString(centerD[0])+";"+Double.toString(centerD[1])+";"+Double.toString(centerD[2]);
       //jLabel1.setText("Block:"+str_id+";"+str_xyz);
   }
      public void pick_VOI(int pos) {
        float ROI_xmin, ROI_ymin, ROI_xmax, ROI_ymax, ROI_zmin, ROI_zmax;
        float xmin_tmp, ymin_tmp, zmin_tmp, xmax_tmp, ymax_tmp, zmax_tmp;
        if (SET_VOIWindow.bottom_left) {
            ROI_xmin = (float)Tough2Viewer.dataobj.get_Xo(pos);
            ROI_ymin =(float) Tough2Viewer.dataobj.get_Yo(pos);
            ROI_zmin = (float)Tough2Viewer.dataobj.get_zmin();
            xmin_tmp = ROI_xmin;
            ymin_tmp = ROI_ymin;
            if (SET_VOIWindow.use_xyz) {
                ROI_zmin = (float)Tough2Viewer.dataobj.get_Zo(pos);
            }
            zmin_tmp = ROI_zmin;
            if (Tough2Viewer.dataobj.ID_grid_type == 2) {

                ArrayList singleBox = (ArrayList) Tough2Viewer.dataobj.VoroPPData.get(pos);
                double[] centerD = (double[]) singleBox.get(1);//POS=1
                Point3d center = new Point3d(centerD[0], centerD[1], centerD[2]);
                int num_vertex_box = (Integer) singleBox.get(2);
                Point3d[] vertex = new Point3d[num_vertex_box];
                for (int i = 0; i < num_vertex_box; i++) {
                    double[] v = (double[]) singleBox.get(3 + i);
                    vertex[i] = new Point3d(v[0] + center.x, v[1] + center.y, v[2] + center.z);
                    if (vertex[i].x < xmin_tmp) {
                        xmin_tmp = (float) vertex[i].x;
                    }
                    if (vertex[i].y < ymin_tmp) {
                        ymin_tmp = (float) vertex[i].y;
                    }
                    if (vertex[i].z < zmin_tmp) {
                        zmin_tmp = (float) vertex[i].z;
                    }
                }
                ROI_xmin = xmin_tmp;
                ROI_ymin = ymin_tmp;
                if (SET_VOIWindow.use_xyz) {
                    ROI_zmin = zmin_tmp;
                }

            }

            Tough2Viewer.dataobj.set_ROI_xmin(ROI_xmin);
            Tough2Viewer.dataobj.set_ROI_ymin(ROI_ymin);
            Tough2Viewer.dataobj.set_ROI_zmin(ROI_zmin);
            repaint_model();
            SET_VOIWindow.setVisible(true);
        }
        if (SET_VOIWindow.top_right) {
            ROI_xmax = (float)Tough2Viewer.dataobj.get_Xo(pos);
            ROI_ymax = (float)Tough2Viewer.dataobj.get_Yo(pos);
            ROI_zmax = (float)Tough2Viewer.dataobj.get_zmax();
            xmax_tmp = ROI_xmax;
            ymax_tmp = ROI_ymax;
            if (SET_VOIWindow.use_xyz) {
                ROI_zmax = (float)Tough2Viewer.dataobj.get_Zo(pos);
            }
            zmax_tmp = ROI_zmax;
            if (SET_VOIWindow.use_xyz) {
                ROI_zmax = (float)Tough2Viewer.dataobj.get_Zo(pos);
            }
            if (Tough2Viewer.dataobj.ID_grid_type == 2) {

                ArrayList singleBox = (ArrayList) Tough2Viewer.dataobj.VoroPPData.get(pos);
                double[] centerD = (double[]) singleBox.get(1);//POS=1
                Point3d center = new Point3d(centerD[0], centerD[1], centerD[2]);
                int num_vertex_box = (Integer) singleBox.get(2);
                Point3d[] vertex = new Point3d[num_vertex_box];
                for (int i = 0; i < num_vertex_box; i++) {
                    double[] v = (double[]) singleBox.get(3 + i);
                    vertex[i] = new Point3d(v[0] + center.x, v[1] + center.y, v[2] + center.z);
                    if (vertex[i].x > xmax_tmp) {
                        xmax_tmp = (float) vertex[i].x;
                    }
                    if (vertex[i].y > ymax_tmp) {
                        ymax_tmp = (float) vertex[i].y;
                    }
                    if (vertex[i].z > zmax_tmp) {
                        zmax_tmp = (float) vertex[i].z;
                    }
                }
                ROI_xmax = xmax_tmp;
                ROI_ymax = ymax_tmp;
                if (SET_VOIWindow.use_xyz) {
                    ROI_zmax = zmax_tmp;
                }

            }
            Tough2Viewer.dataobj.set_ROI_xmax(ROI_xmax);
            Tough2Viewer.dataobj.set_ROI_ymax(ROI_ymax);
            Tough2Viewer.dataobj.set_ROI_zmax(ROI_zmax);
            repaint_model();
            SET_VOIWindow.setVisible(true);

        }

    }
           
    private Canvas3D createUniverse() {
	GraphicsConfiguration config =
	    SimpleUniverse.getPreferredConfiguration();

	Canvas3D c = new FirstFrameCanvas3D(config);

	ModelUniverse = new SimpleUniverse(c);

	// This will move the ViewPlatform back a bit so the
	// objects in the ModelScene can be viewed.
        ModelUniverse.getViewingPlatform().setNominalViewingTransform();

	// Ensure at least 5 msec per frame (i.e., < 200Hz)
	ModelUniverse.getViewer().getView().setMinimumFrameCycleTime(5);
        ModelViewingPlatform = ModelUniverse.getViewingPlatform();
	return c;
    }

    /**
     * Creates new form SwingInteraction
     */
    
    public void Repaint()
    {
        
    }
    public void autosnap(int n_snap4timestep, float total_anglez) {
        int timestep = Tough2Viewer.dataobj.get_actualTimeToPlot();
        int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
        int total_snap = timesteps * n_snap4timestep;
        double stepanglez = total_anglez / (float) total_snap;
        awtBehaviorZ.setStepAngle(stepanglez);
        for (int i = 0; i < timesteps; i++) {
            Tough2Viewer.dataobj.set_actualTimeToPlot(i);
            for (int i_s = 0; i_s < n_snap4timestep; i_s++) {
                repaint_model();
                createOffScreenCanvas(ModelCanvas3D);
                Point loc = ModelCanvas3D.getLocationOnScreen();
                offScreenCanvas3D.setOffScreenLocation(loc);
                Dimension dim = ModelCanvas3D.getSize();
                dim.width *= OFF_SCREEN_SCALE;
                dim.height *= OFF_SCREEN_SCALE;
                BufferedImage bImage = offScreenCanvas3D.doRender(dim.width, dim.height);

                int progressbarwidth = 200;
                int progressbarheight = 20;
                boolean printprogressbar = true;
                if (printprogressbar) {
                    Graphics g = bImage.getGraphics();

                    Color3f neg = new Color3f();
                    bgNode.getColor(neg);
                    float x = 1.0f - (float) neg.x;
                    float y = 1.0f - neg.y;
                    float z = 1.0f - neg.z;
                    g.setColor(new Color(x, y, z));
                    g.drawRect((int) 60, (int) 60, (int) progressbarwidth, (int) 20);
                    Font myfont = new Font("SansSerif", Font.PLAIN, 20);
                    g.setFont(myfont);
                    timesteps = Tough2Viewer.dataobj.get_TimeSteps();
                    double initial = Tough2Viewer.dataobj.get_Times(0);
                    double current = Tough2Viewer.dataobj.get_Times(i);
                    double finaltime = Tough2Viewer.dataobj.get_Times(timesteps - 1);
                    g.drawString(Double.toString(initial), 20, (int) 60);
                    g.drawString(Double.toString(finaltime), progressbarwidth + 20, (int) 60);
                    g.drawString(Double.toString(current), (progressbarwidth + 20) / 2, (int) 100);
                    double progress_1 = (current - initial) / (finaltime - initial) * progressbarwidth;
                    g.fillRect(60, 60, (int) progress_1, 20);

                }

                SimpleDateFormat formatter = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss_SSS");
                Date data = new Date();
                String stringa = formatter.format(data);
                String fileName = "SnapShot" + stringa + ".png";
                String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
                String SuggestedFileName = FilePathString + java.io.File.separator + fileName;
                try {
                    File file = new File(SuggestedFileName);
                    ImageIO.write(bImage, "png", file);
                } catch (IOException e) {
                    String error = "File I/O error";
                    JOptionPane.showMessageDialog(null, error);
                    JOptionPane.showMessageDialog(null, e.toString());
                }
                awtBehaviorZ.rotate();
            }
        }
        awtBehaviorZ.reset();
        Tough2Viewer.dataobj.set_actualTimeToPlot(timestep);
        repaint_model();
    }

    public void autosnap2(boolean all_timestep, boolean all_variable, String suffix) {
        int timestep = Tough2Viewer.dataobj.get_actualTimeToPlot();
        int var = Tough2Viewer.dataobj.get_actualVariableToPlot();
        int timesteps = Tough2Viewer.dataobj.get_TimeSteps();
        int start_t = 0;
        int end_t = timesteps;
        if (all_timestep) {
            start_t = 0;
            end_t = timesteps;
        } else {
            start_t = timestep;
            end_t = timestep + 1;
        }

        int start_v;
        int end_v;
        if (all_variable) {
            start_v = 0;
            end_v = Tough2Viewer.dataobj.get_number_of_variables();
        } else {
            start_v = var;
            end_v = var + 1;
        }
        for (int i = start_t; i < end_t; i++) {
            Tough2Viewer.dataobj.set_actualTimeToPlot(i);
            for (int i_v = start_v; i_v < end_v; i_v++) {
                Tough2Viewer.dataobj.set_actualVariableToPlot(i_v);
                repaint_model();
                createOffScreenCanvas(ModelCanvas3D);
                Point loc = ModelCanvas3D.getLocationOnScreen();
                offScreenCanvas3D.setOffScreenLocation(loc);
                Dimension dim = ModelCanvas3D.getSize();
                dim.width *= OFF_SCREEN_SCALE;
                dim.height *= OFF_SCREEN_SCALE;
                BufferedImage bImage = offScreenCanvas3D.doRender(dim.width, dim.height);

                int progressbarwidth = 200;
                int progressbarheight = 20;
                boolean printprogressbar = false;
                if (printprogressbar) {
                    Graphics g = bImage.getGraphics();

                    Color3f neg = new Color3f();
                    bgNode.getColor(neg);
                    float x = 1.0f - (float) neg.x;
                    float y = 1.0f - neg.y;
                    float z = 1.0f - neg.z;
                    g.setColor(new Color(x, y, z));
                    g.drawRect((int) 60, (int) 60, (int) progressbarwidth, (int) 20);
                    Font myfont = new Font("SansSerif", Font.PLAIN, 20);
                    g.setFont(myfont);
                    timesteps = Tough2Viewer.dataobj.get_TimeSteps();
                    double initial = Tough2Viewer.dataobj.get_Times(0);
                    double current = Tough2Viewer.dataobj.get_Times(i);
                    double finaltime = Tough2Viewer.dataobj.get_Times(timesteps - 1);
                    g.drawString(Double.toString(initial), 20, (int) 60);
                    g.drawString(Double.toString(finaltime), progressbarwidth + 20, (int) 60);
                    g.drawString(Double.toString(current), (progressbarwidth + 20) / 2, (int) 100);
                    double progress_1 = (current - initial) / (finaltime - initial) * progressbarwidth;
                    g.fillRect(60, 60, (int) progress_1, 20);

                }

                SimpleDateFormat formatter = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss_SSS");
                Date data = new Date();
                String stringadata = formatter.format(data);
                double current = Tough2Viewer.dataobj.get_Times(i);
                //String var_name=Tough2Viewer.dataobj.get_variables_name(i_v)+"_t"+Integer.toString(i);
                String var_name = Tough2Viewer.dataobj.get_variables_name(i_v) + "_t" + Double.toString(current);
                //var_name=var_name.replace('.', '_');
                String fileName = "SnapShot" + stringadata + "_" + suffix + "_" + var_name + ".png";
                String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
                String SuggestedFileName = FilePathString + java.io.File.separator + fileName;
                try {
                    File file = new File(SuggestedFileName);
                    ImageIO.write(bImage, "png", file);
                } catch (IOException e) {
                    String error = "File I/O error";
                    JOptionPane.showMessageDialog(null, error);
                    JOptionPane.showMessageDialog(null, e.toString());
                }

            }
        }
        Tough2Viewer.dataobj.set_actualTimeToPlot(timestep);
        Tough2Viewer.dataobj.set_actualVariableToPlot(var);
        repaint_model();
    }
    public void rotateZ() {
        awtBehaviorZ.rotate();
    }

 /**
     * Behavior class that waits for a behavior post from the AWT event handler
     */
    class RotateBehavior extends Behavior {

        private TransformGroup transformGroup;
        private Transform3D trans = new Transform3D();
        private WakeupCriterion criterion;
        private float angle = 0.0f;

        private final int ROTATE = 1;

        // create a new RotateBehavior
        RotateBehavior(TransformGroup tg) {
            transformGroup = tg;
        }

        // initialize behavior to wakeup on a behavior post with id = ROTATE
        public void initialize() {
            criterion = new WakeupOnBehaviorPost(this, ROTATE);
            wakeupOn(criterion);
        }

        // processStimulus to rotate the cube
        public void processStimulus(Enumeration criteria) {
            angle += Math.toRadians(10.0);
            trans.rotY(angle);
            transformGroup.setTransform(trans);
            wakeupOn(criterion);
        }

        // when the mouse is clicked, postId for the behavior
        void rotateY() {
            postId(ROTATE);
        }
    }
 public void change_view(int index) {

        awtBehaviorZ.reset();
        TransformGroup viewTransformGroup = ModelUniverse.getViewingPlatform().getViewPlatformTransform();

        Transform3D t3dInitial = new Transform3D();
        Transform3D t3dTranslation = new Transform3D();
        Transform3D t3dRotation = new Transform3D();

        viewTransformGroup.getTransform(t3dInitial);

        Vector3f InitialPointView = new Vector3f();

        Vector3f FinalPointView[] = new Vector3f[7];
        FinalPointView[0] = new Vector3f(0.0f, 0.0f, zmax + 2.47f);//topview
        FinalPointView[1] = new Vector3f(-2.47f + xmin, 0.0f, 0.0f);//left
        FinalPointView[2] = new Vector3f(0.0f, -2.47f + ymin, 0.0f);//front
        FinalPointView[3] = new Vector3f(2.47f + xmax, 0.0f, 0.0f);//rigt
        FinalPointView[4] = new Vector3f(0.0f, 2.47f + ymax, 0.0f);//back
        FinalPointView[5] = new Vector3f(0.0f, 0.0f, -2.47f + zmin);//Bottom
        FinalPointView[6] = new Vector3f(2.47f + xmax, -2.47f + ymin, 2.47f + zmax);//Bottom
        t3dInitial.get(InitialPointView);//initial
        Matrix3f m3d = new Matrix3f();
        t3dInitial.get(m3d);

        Matrix3f m3dtest[] = new Matrix3f[7];
        m3dtest[0] = new Matrix3f(1f, 0f, 0f,
                0f, 1f, 0f,
                0f, 0f, 1f);//topview
        m3dtest[1] = new Matrix3f(0f, 0f, -1f,
                -1f, 0f, 0f,
                0f, 1f, 0f);//left
        m3dtest[2] = new Matrix3f(1f, 0f, 0f,
                0f, 0f, -1f,
                0f, 1f, 0f);//front
        m3dtest[3] = new Matrix3f(0f, 0f, 1f,
                1f, 0f, 0f,
                0f, 1f, 0f);//rigt
        m3dtest[4] = new Matrix3f(-1f, 0f, 0f,
                0f, 0f, 1f,
                0f, 1f, 0f);//back
        m3dtest[5] = new Matrix3f(1f, 0f, 0f,
                0f, -1f, 0f,
                0f, 0f, -1f);//Bottom
//          m3dtest[6]=new Matrix3f(.71f,0f,-.71f,
//                                  .41f,.58f,.41f,
//                                  .58f,-.58f,.58f);//iso/don't work
        m3dtest[6] = new Matrix3f(1f, 0f, -.433f,
                0f, 0f, 1f,
                .25f, 0f, .0f);//Bottom
        t3dRotation.setRotation(m3dtest[index]);
        t3dTranslation.setTranslation(FinalPointView[index]);
        t3dTranslation.mul(t3dRotation);

        viewTransformGroup.setTransform(t3dTranslation);

    }
    // ----------------------------------------------------------------
    
    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jToolBar1 = new javax.swing.JToolBar();
        jToolBar3 = new javax.swing.JToolBar();
        jBtnTop = new javax.swing.JButton();
        jBtnBottom = new javax.swing.JButton();
        jBtnRight = new javax.swing.JButton();
        jBtnLeft = new javax.swing.JButton();
        jBtnFront = new javax.swing.JButton();
        jBtnBack = new javax.swing.JButton();
        jBtnParallelView = new javax.swing.JButton();
        jBtnPerspectiveView = new javax.swing.JButton();
        jTBtn_XY = new javax.swing.JToggleButton();
        jTBtn_YZ = new javax.swing.JToggleButton();
        jTBtn_XZ = new javax.swing.JToggleButton();
        jBtnExpandZ = new javax.swing.JButton();
        jBtnExpandX = new javax.swing.JButton();
        jBtn_resetPosition = new javax.swing.JButton();
        jTBtn_Get2DPlot = new javax.swing.JToggleButton();
        jTBtnSetVOI = new javax.swing.JToggleButton();
        appMaterialColor = new javax.swing.JComboBox<>();
        chooseVariable = new javax.swing.JComboBox<>();
        jBtnFindBock = new javax.swing.JButton();
        jBtnSnapShot = new javax.swing.JButton();
        jBtnMultipleSnapshot = new javax.swing.JButton();
        jTBtnInfo = new javax.swing.JToggleButton();
        jTBtnRealTiimeInfo = new javax.swing.JToggleButton();
        jTglBtnMultipleSelection = new javax.swing.JToggleButton();
        jTBtnSelectNeighbours = new javax.swing.JToggleButton();
        jTglBtnAdvanceSelection = new javax.swing.JToggleButton();
        jBtnEditSelection = new javax.swing.JButton();
        jBtnSurfaceControl = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        guiPanel = new javax.swing.JPanel();
        jPanelButton = new javax.swing.JPanel();
        jButtonOptions = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jSlider1 = new javax.swing.JSlider();
        jSplitPane1 = new javax.swing.JSplitPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTree1 = new javax.swing.JTree();
        drawingPanel = new javax.swing.JPanel();
        jMenuBar1 = new javax.swing.JMenuBar();
        fileMenu = new javax.swing.JMenu();
        exitMenuItem = new javax.swing.JMenuItem();

        jToolBar1.setRollover(true);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("MeshGenerator3D");

        jToolBar3.setRollover(true);

        jBtnTop.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_top.png"))); // NOI18N
        jBtnTop.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_top_pressed.png"))); // NOI18N
        jBtnTop.setToolTipText("TopView");
        jBtnTop.setFocusable(false);
        jBtnTop.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnTop.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnTop.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnTopActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnTop);

        jBtnBottom.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_bottom.png"))); // NOI18N
        jBtnBottom.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_bottom_pressed.png"))); // NOI18N
        jBtnBottom.setToolTipText("BottomView");
        jBtnBottom.setFocusable(false);
        jBtnBottom.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnBottom.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnBottom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnBottomActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnBottom);

        jBtnRight.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_right.png"))); // NOI18N
        jBtnRight.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_right_pressed.png"))); // NOI18N
        jBtnRight.setToolTipText("RightView");
        jBtnRight.setFocusable(false);
        jBtnRight.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnRight.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnRight.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnRightActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnRight);

        jBtnLeft.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_left.png"))); // NOI18N
        jBtnLeft.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_left_pressed.png"))); // NOI18N
        jBtnLeft.setToolTipText("LeftView");
        jBtnLeft.setFocusable(false);
        jBtnLeft.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnLeft.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnLeft.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnLeftActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnLeft);

        jBtnFront.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_front.png"))); // NOI18N
        jBtnFront.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_front_pressed.png"))); // NOI18N
        jBtnFront.setToolTipText("FrontView");
        jBtnFront.setFocusable(false);
        jBtnFront.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnFront.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnFront.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnFrontActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnFront);

        jBtnBack.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_back.png"))); // NOI18N
        jBtnBack.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_view_back_pressed.png"))); // NOI18N
        jBtnBack.setToolTipText("BackView");
        jBtnBack.setFocusable(false);
        jBtnBack.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnBack.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnBackActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnBack);

        jBtnParallelView.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_parallel.png"))); // NOI18N
        jBtnParallelView.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_parallel_pressed.png"))); // NOI18N
        jBtnParallelView.setToolTipText("ParallelView");
        jBtnParallelView.setFocusable(false);
        jBtnParallelView.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnParallelView.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnParallelView.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnParallelViewActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnParallelView);

        jBtnPerspectiveView.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_perspective.png"))); // NOI18N
        jBtnPerspectiveView.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_perspective_pressed.png"))); // NOI18N
        jBtnPerspectiveView.setToolTipText("PerspectiveView");
        jBtnPerspectiveView.setFocusable(false);
        jBtnPerspectiveView.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnPerspectiveView.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnPerspectiveView.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnPerspectiveViewActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnPerspectiveView);

        jTBtn_XY.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_shift_xy.png"))); // NOI18N
        jTBtn_XY.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_shift_xy_on.png"))); // NOI18N
        jTBtn_XY.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_shift_xy_on.png"))); // NOI18N
        jTBtn_XY.setToolTipText("ShiftXY");
        jTBtn_XY.setFocusable(false);
        jTBtn_XY.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTBtn_XY.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jTBtn_XY.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTBtn_XYActionPerformed(evt);
            }
        });
        jToolBar3.add(jTBtn_XY);

        jTBtn_YZ.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_shift_yz.png"))); // NOI18N
        jTBtn_YZ.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_shift_yz_on.png"))); // NOI18N
        jTBtn_YZ.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_shift_yz_on.png"))); // NOI18N
        jTBtn_YZ.setToolTipText("ShiftYZ");
        jTBtn_YZ.setFocusable(false);
        jTBtn_YZ.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTBtn_YZ.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jTBtn_YZ.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTBtn_YZActionPerformed(evt);
            }
        });
        jToolBar3.add(jTBtn_YZ);

        jTBtn_XZ.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_shift_xz.png"))); // NOI18N
        jTBtn_XZ.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_shift_xz_on.png"))); // NOI18N
        jTBtn_XZ.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_shift_xz_on.png"))); // NOI18N
        jTBtn_XZ.setToolTipText("ShiftXZ");
        jTBtn_XZ.setFocusable(false);
        jTBtn_XZ.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTBtn_XZ.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jTBtn_XZ.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTBtn_XZActionPerformed(evt);
            }
        });
        jToolBar3.add(jTBtn_XZ);

        jBtnExpandZ.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_expand_z.png"))); // NOI18N
        jBtnExpandZ.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_expand_z_pressed.png"))); // NOI18N
        jBtnExpandZ.setToolTipText("ExpandZ");
        jBtnExpandZ.setFocusable(false);
        jBtnExpandZ.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnExpandZ.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnExpandZ.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnExpandZActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnExpandZ);

        jBtnExpandX.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_expand_x.png"))); // NOI18N
        jBtnExpandX.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_expand_x_pressed.png"))); // NOI18N
        jBtnExpandX.setToolTipText("ExpandX");
        jBtnExpandX.setFocusable(false);
        jBtnExpandX.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnExpandX.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnExpandX.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnExpandXActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnExpandX);

        jBtn_resetPosition.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_reset.png"))); // NOI18N
        jBtn_resetPosition.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_reset_pressed.png"))); // NOI18N
        jBtn_resetPosition.setToolTipText("ResetPosition");
        jBtn_resetPosition.setFocusable(false);
        jBtn_resetPosition.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtn_resetPosition.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtn_resetPosition.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtn_resetPositionActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtn_resetPosition);

        jTBtn_Get2DPlot.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_plot2d.png"))); // NOI18N
        jTBtn_Get2DPlot.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_plot2d_on.png"))); // NOI18N
        jTBtn_Get2DPlot.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_plot2d_on.png"))); // NOI18N
        jTBtn_Get2DPlot.setToolTipText("Get2DPlot");
        jTBtn_Get2DPlot.setFocusable(false);
        jTBtn_Get2DPlot.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTBtn_Get2DPlot.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jTBtn_Get2DPlot.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTBtn_Get2DPlotActionPerformed(evt);
            }
        });
        jToolBar3.add(jTBtn_Get2DPlot);

        jTBtnSetVOI.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_voi.png"))); // NOI18N
        jTBtnSetVOI.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_voi_on.png"))); // NOI18N
        jTBtnSetVOI.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_voi_on.png"))); // NOI18N
        jTBtnSetVOI.setFocusable(false);
        jTBtnSetVOI.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTBtnSetVOI.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jTBtnSetVOI.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTBtnSetVOIActionPerformed(evt);
            }
        });
        jToolBar3.add(jTBtnSetVOI);

        appMaterialColor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Variable", "Rocktype", " " }));
        appMaterialColor.setMaximumSize(new java.awt.Dimension(100, 200));
        appMaterialColor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                appMaterialColorActionPerformed(evt);
            }
        });
        jToolBar3.add(appMaterialColor);

        chooseVariable.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        chooseVariable.setMaximumSize(new java.awt.Dimension(200, 32767));
        chooseVariable.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chooseVariableActionPerformed(evt);
            }
        });
        jToolBar3.add(chooseVariable);

        jBtnFindBock.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_find.png"))); // NOI18N
        jBtnFindBock.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_find_pressed.png"))); // NOI18N
        jBtnFindBock.setToolTipText("Find Block");
        jBtnFindBock.setFocusable(false);
        jBtnFindBock.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnFindBock.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnFindBock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnFindBockActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnFindBock);

        jBtnSnapShot.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_snapshot.png"))); // NOI18N
        jBtnSnapShot.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_snapshot_pressed.png"))); // NOI18N
        jBtnSnapShot.setToolTipText("SnapShot");
        jBtnSnapShot.setFocusable(false);
        jBtnSnapShot.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnSnapShot.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnSnapShot.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnSnapShotActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnSnapShot);

        jBtnMultipleSnapshot.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_snapshots.png"))); // NOI18N
        jBtnMultipleSnapshot.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_snapshots_pressed.png"))); // NOI18N
        jBtnMultipleSnapshot.setFocusable(false);
        jBtnMultipleSnapshot.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnMultipleSnapshot.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnMultipleSnapshot.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnMultipleSnapshotActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnMultipleSnapshot);

        jTBtnInfo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_info.png"))); // NOI18N
        jTBtnInfo.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_info_on.png"))); // NOI18N
        jTBtnInfo.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_info_on.png"))); // NOI18N
        jTBtnInfo.setToolTipText("Real Time Info");
        jTBtnInfo.setFocusable(false);
        jTBtnInfo.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTBtnInfo.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jToolBar3.add(jTBtnInfo);

        jTBtnRealTiimeInfo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_info_live.png"))); // NOI18N
        jTBtnRealTiimeInfo.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_info_live_on.png"))); // NOI18N
        jTBtnRealTiimeInfo.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_info_live_on.png"))); // NOI18N
        jTBtnRealTiimeInfo.setToolTipText("RealTimeInfo");
        jTBtnRealTiimeInfo.setFocusable(false);
        jTBtnRealTiimeInfo.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTBtnRealTiimeInfo.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jToolBar3.add(jTBtnRealTiimeInfo);

        jTglBtnMultipleSelection.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_select_multi.png"))); // NOI18N
        jTglBtnMultipleSelection.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_select_multi_on.png"))); // NOI18N
        jTglBtnMultipleSelection.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_select_multi_on.png"))); // NOI18N
        jTglBtnMultipleSelection.setToolTipText("MultipleSelection");
        jTglBtnMultipleSelection.setFocusable(false);
        jTglBtnMultipleSelection.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTglBtnMultipleSelection.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jTglBtnMultipleSelection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTglBtnMultipleSelectionActionPerformed(evt);
            }
        });
        jToolBar3.add(jTglBtnMultipleSelection);

        jTBtnSelectNeighbours.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_select_neighbours.png"))); // NOI18N
        jTBtnSelectNeighbours.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_select_neighbours_on.png"))); // NOI18N
        jTBtnSelectNeighbours.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_select_neighbours_on.png"))); // NOI18N
        jTBtnSelectNeighbours.setToolTipText("Select neighbours");
        jTBtnSelectNeighbours.setFocusable(false);
        jTBtnSelectNeighbours.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTBtnSelectNeighbours.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jTBtnSelectNeighbours.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTBtnSelectNeighboursActionPerformed(evt);
            }
        });
        jToolBar3.add(jTBtnSelectNeighbours);

        jTglBtnAdvanceSelection.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_select_advanced.png"))); // NOI18N
        jTglBtnAdvanceSelection.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_select_advanced_on.png"))); // NOI18N
        jTglBtnAdvanceSelection.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_select_advanced_on.png"))); // NOI18N
        jTglBtnAdvanceSelection.setToolTipText("AdvancedSelections");
        jTglBtnAdvanceSelection.setFocusable(false);
        jTglBtnAdvanceSelection.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jTglBtnAdvanceSelection.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jTglBtnAdvanceSelection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTglBtnAdvanceSelectionActionPerformed(evt);
            }
        });
        jToolBar3.add(jTglBtnAdvanceSelection);

        jBtnEditSelection.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_edit_selection.png"))); // NOI18N
        jBtnEditSelection.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_edit_selection_pressed.png"))); // NOI18N
        jBtnEditSelection.setToolTipText("Properties modifier");
        jBtnEditSelection.setFocusable(false);
        jBtnEditSelection.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnEditSelection.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnEditSelection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnEditSelectionActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnEditSelection);

        jBtnSurfaceControl.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_surface.png"))); // NOI18N
        jBtnSurfaceControl.setToolTipText("SurfaceControl");
        jBtnSurfaceControl.setFocusable(false);
        jBtnSurfaceControl.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnSurfaceControl.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_surface_pressed.png"))); // NOI18N
        jBtnSurfaceControl.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnSurfaceControl.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnSurfaceControlActionPerformed(evt);
            }
        });
        jToolBar3.add(jBtnSurfaceControl);

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_pathlines.png"))); // NOI18N
        jButton1.setToolTipText("Pathlines settings");
        jButton1.setFocusable(false);
        jButton1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton1.setPressedIcon(new javax.swing.ImageIcon(getClass().getResource("/Tough2ViewerPRJ/resources/tb_pathlines_pressed.png"))); // NOI18N
        jButton1.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jToolBar3.add(jButton1);

        guiPanel.setLayout(new java.awt.GridLayout(1, 0));

        jPanelButton.setLayout(new java.awt.GridLayout(8, 1, 0, 1));

        jButtonOptions.setText("Options");
        jButtonOptions.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonOptionsActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonOptions);

        jLabel1.setText("Time step:");
        jPanel1.add(jLabel1);

        jSlider1.setMaximumSize(new java.awt.Dimension(300, 16));
        jSlider1.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jSlider1StateChanged(evt);
            }
        });
        jPanel1.add(jSlider1);

        jSplitPane1.setDividerLocation(150);
        jSplitPane1.setToolTipText("");

        javax.swing.tree.DefaultMutableTreeNode treeNode1 = new javax.swing.tree.DefaultMutableTreeNode("3DRoot");
        javax.swing.tree.DefaultMutableTreeNode treeNode2 = new javax.swing.tree.DefaultMutableTreeNode("Bound");
        treeNode1.add(treeNode2);
        treeNode2 = new javax.swing.tree.DefaultMutableTreeNode("Points");
        javax.swing.tree.DefaultMutableTreeNode treeNode3 = new javax.swing.tree.DefaultMutableTreeNode("Set1");
        treeNode2.add(treeNode3);
        treeNode3 = new javax.swing.tree.DefaultMutableTreeNode("Set2");
        treeNode2.add(treeNode3);
        treeNode3 = new javax.swing.tree.DefaultMutableTreeNode("Set3l");
        treeNode2.add(treeNode3);
        treeNode1.add(treeNode2);
        treeNode2 = new javax.swing.tree.DefaultMutableTreeNode("Surfaces");
        treeNode3 = new javax.swing.tree.DefaultMutableTreeNode("Surf1");
        treeNode2.add(treeNode3);
        treeNode3 = new javax.swing.tree.DefaultMutableTreeNode("surf2i");
        treeNode2.add(treeNode3);
        treeNode3 = new javax.swing.tree.DefaultMutableTreeNode("Surf3");
        treeNode2.add(treeNode3);
        treeNode1.add(treeNode2);
        jTree1.setModel(new javax.swing.tree.DefaultTreeModel(treeNode1));
        jTree1.setMaximumSize(new java.awt.Dimension(74, 72));
        jTree1.setPreferredSize(new java.awt.Dimension(74, 72));
        jScrollPane1.setViewportView(jTree1);

        jSplitPane1.setLeftComponent(jScrollPane1);

        drawingPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        drawingPanel.setPreferredSize(new java.awt.Dimension(500, 500));
        drawingPanel.setLayout(new java.awt.BorderLayout());
        jSplitPane1.setRightComponent(drawingPanel);

        fileMenu.setText("File");

        exitMenuItem.setText("Exit");
        exitMenuItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exitMenuItemActionPerformed(evt);
            }
        });
        fileMenu.add(exitMenuItem);

        jMenuBar1.add(fileMenu);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(guiPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 479, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanelButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jSplitPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1466, Short.MAX_VALUE)))
                .addGap(19, 19, 19))
            .addGroup(layout.createSequentialGroup()
                .addComponent(jToolBar3, javax.swing.GroupLayout.PREFERRED_SIZE, 1529, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jToolBar3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(guiPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 184, Short.MAX_VALUE)
                        .addComponent(jPanelButton, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(65, 65, 65)
                        .addComponent(jSplitPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /** Opens the Pathlines settings window (shared with the Legacy 3D model); call it from jButton1. */
    private void openPathLinesSettings() {
        PathLinesDialog.open(this);
    }

    private void exitMenuItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitMenuItemActionPerformed
        //System.exit(0);
        this.setVisible(false);
    }//GEN-LAST:event_exitMenuItemActionPerformed

    private void jButtonOptionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonOptionsActionPerformed
        Tough2Viewer.tough2viewerGUI.showOptionBox();
    }//GEN-LAST:event_jButtonOptionsActionPerformed

    private void jBtnTopActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnTopActionPerformed
        change_view(0);
    }//GEN-LAST:event_jBtnTopActionPerformed

    private void jBtnBottomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnBottomActionPerformed
        change_view(5);
    }//GEN-LAST:event_jBtnBottomActionPerformed

    private void jBtnRightActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnRightActionPerformed
        change_view(3);
    }//GEN-LAST:event_jBtnRightActionPerformed

    private void jBtnLeftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnLeftActionPerformed
        change_view(1);
    }//GEN-LAST:event_jBtnLeftActionPerformed

    private void jBtnFrontActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnFrontActionPerformed
        change_view(2);
    }//GEN-LAST:event_jBtnFrontActionPerformed

    private void jBtnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnBackActionPerformed
        change_view(4);
    }//GEN-LAST:event_jBtnBackActionPerformed

    private void jBtn_resetPositionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtn_resetPositionActionPerformed
       reset_block_positions();
    }//GEN-LAST:event_jBtn_resetPositionActionPerformed

    private void jTBtn_YZActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTBtn_YZActionPerformed
         if( jTBtn_YZ.isSelected()){
        jTBtn_XY.setSelected(false);
        jTBtn_XZ.setSelected(false);
        }
    }//GEN-LAST:event_jTBtn_YZActionPerformed

    private void jTBtn_XYActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTBtn_XYActionPerformed
       if( jTBtn_XY.isSelected()){
        jTBtn_YZ.setSelected(false);
        jTBtn_XZ.setSelected(false);
        }
    }//GEN-LAST:event_jTBtn_XYActionPerformed

    private void jTBtn_XZActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTBtn_XZActionPerformed
        if( jTBtn_XZ.isSelected()){
        jTBtn_YZ.setSelected(false);
        jTBtn_XY.setSelected(false);
        }
    }//GEN-LAST:event_jTBtn_XZActionPerformed

    private void jBtnExpandZActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnExpandZActionPerformed
       int nz = myIndexArrayZ.length;
                for (int ii = 1; ii < nz; ii++) {
                    shiftLayerXYBlock((int) myIndexArrayZ[ii][1], 0.4f);
                }
    }//GEN-LAST:event_jBtnExpandZActionPerformed

    private void jBtnExpandXActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnExpandXActionPerformed
        int nx = myIndexArrayX.length;
                for (int ii = 0; ii < nx; ii++) {
                    shiftLayerYZBlock((int) myIndexArrayX[ii][1], 0.2f);
                }
    }//GEN-LAST:event_jBtnExpandXActionPerformed

    private void jTBtn_Get2DPlotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTBtn_Get2DPlotActionPerformed
        
        jTBtn_YZ.setSelected(false);
        jTBtn_XY.setSelected(false);
        jTBtn_YZ.setSelected(false);
    }//GEN-LAST:event_jTBtn_Get2DPlotActionPerformed

    private void jTBtnSetVOIActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTBtnSetVOIActionPerformed
        jTBtn_YZ.setSelected(false);
        jTBtn_XY.setSelected(false);
        jTBtn_YZ.setSelected(false);
        if(jTBtnSetVOI.isSelected())
        {
            if (SET_VOIWindow == null) 
            {
                SET_VOIWindow = new SetVoi();
            }
            SET_VOIWindow.setVisible(true);
        }
    }//GEN-LAST:event_jTBtnSetVOIActionPerformed

    private void appMaterialColorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_appMaterialColorActionPerformed
        if (initcompleted) {
            //GENER or GOFT: the combo box of the variables shows the variables of that group (Variable: the other ones)
            int g = VariableGroupSupport.groupOf(appMaterialColor.getSelectedItem());
            if (g >= 0 && g != shownGroup) {
                shownGroup = g;
                VariableGroupSupport.showGroup(chooseVariable, g);
            }
            Tough2Viewer.dataobj.set_actualVariableToPlot(VariableGroupSupport.variableIndex(chooseVariable));
        }
        repaint_model(); 
    }//GEN-LAST:event_appMaterialColorActionPerformed

    /** Group of the variables that the combo box of the variables shows (0 = Variable, 1 = GENER, 2 = GOFT). */
    private int shownGroup = 0;

    private void jSlider1StateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_jSlider1StateChanged
       int timestep = (int) jSlider1.getValue();
            // the slider can be left over from a model with more time steps
            timestep = Math.max(0, Math.min(timestep, Tough2Viewer.dataobj.get_TimeSteps() - 1));
            Tough2Viewer.dataobj.set_actualTimeToPlot(timestep);
            int variable = VariableGroupSupport.variableIndex(chooseVariable);
            Tough2Viewer.dataobj.set_actualVariableToPlot(variable);
            jSlider1.setToolTipText(SliderLabels.timeText(jSlider1.getValue()));
            repaint_model();
    }//GEN-LAST:event_jSlider1StateChanged

    private void chooseVariableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chooseVariableActionPerformed
       int variable = VariableGroupSupport.variableIndex(chooseVariable);
       Tough2Viewer.dataobj.set_actualVariableToPlot(variable);
       repaint_model();
    }//GEN-LAST:event_chooseVariableActionPerformed

    private void jBtnFindBockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnFindBockActionPerformed
       FindBlockVoronoi3D FindBlockVoronoi3DWindow = new FindBlockVoronoi3D();
       FindBlockVoronoi3DWindow.setVisible(true);
    }//GEN-LAST:event_jBtnFindBockActionPerformed

    private void jBtnParallelViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnParallelViewActionPerformed
        View view = ModelUniverse.getViewer().getView();
        view.setProjectionPolicy(View.PARALLEL_PROJECTION);
    }//GEN-LAST:event_jBtnParallelViewActionPerformed

    private void jBtnPerspectiveViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnPerspectiveViewActionPerformed
       View view = ModelUniverse.getViewer().getView();
        view.setProjectionPolicy(View.PERSPECTIVE_PROJECTION);
    }//GEN-LAST:event_jBtnPerspectiveViewActionPerformed

    private void jBtnSnapShotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnSnapShotActionPerformed
        createOffScreenCanvas(ModelCanvas3D);
                Point loc = ModelCanvas3D.getLocationOnScreen();
                offScreenCanvas3D.setOffScreenLocation(loc);
                Dimension dim = ModelCanvas3D.getSize();
                dim.width *= OFF_SCREEN_SCALE;
                dim.height *= OFF_SCREEN_SCALE;
                BufferedImage bImage = offScreenCanvas3D.doRender(dim.width, dim.height);

                new ImageDisplayer(bImage, false, 0);
    }//GEN-LAST:event_jBtnSnapShotActionPerformed

    private void jBtnMultipleSnapshotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnMultipleSnapshotActionPerformed
        AutoSnap AutoSnapFRM = new AutoSnap(this,1);
                AutoSnapFRM.setVisible(true);
    }//GEN-LAST:event_jBtnMultipleSnapshotActionPerformed

    private void jBtnSurfaceControlActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnSurfaceControlActionPerformed
        if(Tough2Viewer.dataobj.Surfaces_Data.size()>0)
                {
                    if (mySrfCtrl == null) 
                    {
                        mySrfCtrl = new SurfaceControlBM3DB();
                    }
                    mySrfCtrl.setVisible(true);
                } 
    }//GEN-LAST:event_jBtnSurfaceControlActionPerformed

    private void jTBtnSelectNeighboursActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTBtnSelectNeighboursActionPerformed
         Tough2Viewer.dataobj.set_selectedindex(-1);
         int nxyz= Tough2Viewer.dataobj.get_nxyz();
                for (int i_b=0;i_b<nxyz;i_b++)
                {
                    Tough2Viewer.dataobj.Block_is_selected[i_b]=false;
                }
         repaint_model();
    }//GEN-LAST:event_jTBtnSelectNeighboursActionPerformed

    private void jBtnEditSelectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnEditSelectionActionPerformed
        PropertyModifier_Jform prop = new PropertyModifier_Jform();
        
        prop.setVisible(true);
    }//GEN-LAST:event_jBtnEditSelectionActionPerformed

    private void jTglBtnMultipleSelectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTglBtnMultipleSelectionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTglBtnMultipleSelectionActionPerformed

    private void jTglBtnAdvanceSelectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTglBtnAdvanceSelectionActionPerformed
        if (AdvancedBlockSelection3D_window == null) {
                    AdvancedBlockSelection3D_window = new AdvancedBlockSelection3D();
                }

                AdvancedBlockSelection3D_window.setVisible(true);
    }//GEN-LAST:event_jTglBtnAdvanceSelectionActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        openPathLinesSettings();
    }//GEN-LAST:event_jButton1ActionPerformed
    private boolean read_in(String fileName)
    {
        
        TotalLinePoints=new ArrayList();
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
    
        try
        {
            fis= new FileInputStream(fileName);
            bis= new BufferedInputStream(fis);
            dis=new DataInputStream(bis);
            linea=(String) dis.readLine();
            boolean end_elem=true;
            int nxyz_temp=0;
            
            while (dis.available()!=0)
            {
                //skip first line
                //linea=(String) dis.readLine();
                //
                   
                    linea=(String) dis.readLine();
                    if(linea.contains("#"))continue;
                    TotalLinePoints.add(linea);
                   
                
            }
        }
        catch(FileNotFoundException e)
        {
            return false;
        }
        catch (IOException e)
        {
            return false;
        }
        return true;
    }
    private boolean add_points_to_virtual_scene()
    {
        BranchGroup boxBranch = new BranchGroup();  
        boxBranch.setCapability(BranchGroup.ALLOW_DETACH);  
     
        for(int i=0;i<TotalLinePoints.size();i++)
        {
            String singolLine=(String)TotalLinePoints.get(i);
            String[] singol_line_parsed=JoeStringUtils1.parseSpace(singolLine);
            Transform3D BoxMat = new Transform3D();
            double x=xmin_v+Double.parseDouble(singol_line_parsed[1])*scalefactor;
            double y=ymin_v+Double.parseDouble(singol_line_parsed[2])*scalefactor;
            double z=zmin_v+Double.parseDouble(singol_line_parsed[3])*scalefactor;
    
            BoxMat.set(new Vector3d(x,y,z));
            TransformGroup    BoxTrans = new TransformGroup(BoxMat);
            BoxTrans.addChild(new ColorCube(0.001f));
            boxBranch.addChild(BoxTrans);
        
        }
        surfacearray.add(boxBranch);
        objTrans.addChild(boxBranch); 
        
        return true;
    }
        /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                //new VoroPlusPlus3D(new ArrayList(),0.0f,0.0f,0.0f,0.0f,0.0f,new Color3f()).setVisible(true);
            }
        });
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    public javax.swing.JComboBox<String> appMaterialColor;
    private javax.swing.JComboBox<String> chooseVariable;
    private javax.swing.JPanel drawingPanel;
    private javax.swing.JMenuItem exitMenuItem;
    private javax.swing.JMenu fileMenu;
    private javax.swing.JPanel guiPanel;
    private javax.swing.JButton jBtnBack;
    private javax.swing.JButton jBtnBottom;
    private javax.swing.JButton jBtnEditSelection;
    private javax.swing.JButton jBtnExpandX;
    private javax.swing.JButton jBtnExpandZ;
    private javax.swing.JButton jBtnFindBock;
    private javax.swing.JButton jBtnFront;
    private javax.swing.JButton jBtnLeft;
    private javax.swing.JButton jBtnMultipleSnapshot;
    private javax.swing.JButton jBtnParallelView;
    private javax.swing.JButton jBtnPerspectiveView;
    private javax.swing.JButton jBtnRight;
    private javax.swing.JButton jBtnSnapShot;
    private javax.swing.JButton jBtnSurfaceControl;
    private javax.swing.JButton jBtnTop;
    private javax.swing.JButton jBtn_resetPosition;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButtonOptions;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanelButton;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSlider jSlider1;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JToggleButton jTBtnInfo;
    public javax.swing.JToggleButton jTBtnRealTiimeInfo;
    private javax.swing.JToggleButton jTBtnSelectNeighbours;
    private javax.swing.JToggleButton jTBtnSetVOI;
    private javax.swing.JToggleButton jTBtn_Get2DPlot;
    private javax.swing.JToggleButton jTBtn_XY;
    private javax.swing.JToggleButton jTBtn_XZ;
    private javax.swing.JToggleButton jTBtn_YZ;
    private javax.swing.JToggleButton jTglBtnAdvanceSelection;
    private javax.swing.JToggleButton jTglBtnMultipleSelection;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JToolBar jToolBar3;
    private javax.swing.JTree jTree1;
    // End of variables declaration//GEN-END:variables
    
}
