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
import java.awt.Font;
import javax.media.j3d.*;
import javax.vecmath.*;
import java.awt.GraphicsConfiguration;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Enumeration;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;

/**
 * Simple Java 3D test program created in NetBeans to illustrate interacting
 with a Java 3D ModelScene graph from an Swing-based program.
 */
public class BlockModel3D_BETA_TESTING extends javax.swing.JFrame {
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
    PickHighlightBehaviorVoronoi pickBeh;
    PickHighlightBehaviorVoroPlusPlus pickBeh1;
    private boolean initcompleted = false;
    Switch posSwitchLigthModel;
    BitSet posMaskLigthModel;
    Switch posSwitchLigthScale;
    BitSet posMaskLigthScale;
    BitSet posMaskAxis;
    Switch posSwitchAxis;
    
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
    private SurfaceControl mySrfCtrl;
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
    //ArrayList myLocalData;
    
    public float scalefactor;
    private BranchGroup BoundingBoxBranchGroup;
    
    Canvas3D ModelCanvas3D;
    ViewingPlatform ModelViewingPlatform;
   
    private ArrayList surfacearray;
    String FilePathString;
    int[] rocktype;
    ArrayList TotalLinePoints=new ArrayList();
    public BlockModel3D_BETA_TESTING() {
        // Initialize the GUI components
        JPopupMenu.setDefaultLightWeightPopupEnabled(false);
        initComponents();
        this.setTitle("VoronoiModelBlock3D_BETA");
        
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
        
        
        selected_blocks = new ArrayList();
        initcompleted = true;
        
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
        lx =(float)(Tough2Viewer.dataobj.get_xmax() - Tough2Viewer.dataobj.get_xmin());
        ly =(float) (Tough2Viewer.dataobj.get_ymax() - Tough2Viewer.dataobj.get_ymin());
        lz =(float) (Tough2Viewer.dataobj.get_zmax() - Tough2Viewer.dataobj.get_zmin());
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
            BoxTrans[num_block].setCapability(TransformGroup.ALLOW_TRANSFORM_READ);// qui da errore
            BoxTrans[num_block].setCapability(TransformGroup.ALLOW_TRANSFORM_WRITE);

            //
            // Questo codice evita il problema di creare un shape Box tradizionale che � fortemente limitativo
            //
            //
            //numero vertici=numvertex
            // coordinate vertici vertices[]
            //Da qui leggo la geometria.....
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
                //effettuare controllo e ordinamento antiorario vertici........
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
                        }//fine if
                    }//fine for
                }//fine for
                float dimz_bottom = Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i_b) * riduzione * (float) contrazione * (float) Zfactor;
                float dimz_top = Tough2Viewer.dataobj.get_DimBlockZ_Top(i_b) * riduzione * (float) contrazione * (float) Zfactor;
                if (dimz_bottom < 0.001) {//correzione per spessori troppo piccoli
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
                myVorPlusPlusBox[num_block] = new VoronoiPlusPlusBox1(singleBox, contrazione, riduzione, xmin, ymin, zmin, xminR, yminR, zminR, objColor, 1, Zfactor);  //era 0      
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
        // FINE CICLO INSERIMENTO Vettori ///////////////
        /////////////////////////////////////////////////
        // Set the positions mask
        posSwitchBox.setChildMask(posMaskBox);
        // Throw everything into a single group
        group = new Group();
        group.addChild(posSwitchBox);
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

        //objTrans.addChild(axis3d); //2013-11-25
        //////////////////INSERIMENTO SHAPES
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

        //ending adding surface new method
        //Adding polylines ... old method
        if (false) {
            Color3f[] mycolor = Tough2Viewer.dataobj.get_ShapesColor();
            boolean[] visiblePolyShapes = Tough2Viewer.dataobj.get_PolyShapesVisible();
            boolean[] visibleSurfaceShapes = Tough2Viewer.dataobj.get_SurfaceShapesVisible();
            for (int i = 0; i < numShapes2; i++) {
                ArrayList myAllPointAL = (ArrayList) myShapes.get(i);
                float x_min = (float)Tough2Viewer.dataobj.get_xmin();
                float y_min = (float)Tough2Viewer.dataobj.get_ymin();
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

        pickBeh = new PickHighlightBehaviorVoronoi(ModelCanvas3D, ModelobjRoot, bounds);

        //Ricerca array Z
        float xo = (float)Tough2Viewer.dataobj.get_Xo(0);
        float yo =(float) Tough2Viewer.dataobj.get_Yo(0);
        ArrayList myindexZ = new ArrayList();
        myindexZ.add(0);
        for (int i_b = 1; i_b < nxyz; i_b++) {
            float xi =(float) Tough2Viewer.dataobj.get_Xo(i_b);
            float yi =(float) Tough2Viewer.dataobj.get_Yo(i_b);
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
        //Ricerca array X
        yo =(float) Tough2Viewer.dataobj.get_Yo(0);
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
            myIndexArrayX[i][0] = (float)Tough2Viewer.dataobj.get_Xo((Integer) myindexX.get(i));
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
        //qui aggiungo la mia shape.........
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
        
        Vector3f lDir1  = new Vector3f(-2.0f, -1.0f, -1.0f);//era -1,-1,-1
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
        pickBeh1= new PickHighlightBehaviorVoroPlusPlus(ModelCanvas3D, objRoot, bounds);
	return objRoot;
        
    }
    public void setAxisVisibility(Boolean visible) {
        if (visible) {
            posMaskAxis.set(0);
        } else {
            posMaskAxis.clear(0);
        }
        posSwitchAxis.setChildMask(posMaskAxis);
    }
   public void pick(int pos)
   {
       String str_id=Integer.toString(pos);
       //ArrayList singleBox=(ArrayList)Tough2Viewer.dataobj.VoroPPData.get(pos);
       //double[] centerD=(double[])singleBox.get(1);
       //String str_xyz=Double.toString(centerD[0])+";"+Double.toString(centerD[1])+";"+Double.toString(centerD[2]);
       //jLabel1.setText("Block:"+str_id+";"+str_xyz);
   }
           
    private Canvas3D createUniverse() {
	GraphicsConfiguration config =
	    SimpleUniverse.getPreferredConfiguration();

	Canvas3D c = new Canvas3D(config);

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

    // ----------------------------------------------------------------
    
    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jToolBar1 = new javax.swing.JToolBar();
        guiPanel = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        rotateButton = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jComboAction = new javax.swing.JComboBox();
        jPanelButton = new javax.swing.JPanel();
        jButtonSetBound = new javax.swing.JButton();
        jButtonAddPoints = new javax.swing.JButton();
        jButtonAddSurfaces = new javax.swing.JButton();
        jButtonReset = new javax.swing.JButton();
        jButtonOptions = new javax.swing.JButton();
        jButtonGenerateMesh3D = new javax.swing.JButton();
        jButtonTestAddSphere = new javax.swing.JButton();
        jButtonTestRemove = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jSplitPane1 = new javax.swing.JSplitPane();
        drawingPanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTree1 = new javax.swing.JTree();
        jMenuBar1 = new javax.swing.JMenuBar();
        fileMenu = new javax.swing.JMenu();
        exitMenuItem = new javax.swing.JMenuItem();

        jToolBar1.setRollover(true);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("MeshGenerator3D");

        guiPanel.setLayout(new java.awt.GridLayout(1, 0));

        jButton1.setText("RotateX");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        guiPanel.add(jButton1);

        rotateButton.setText("RotateY");
        rotateButton.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        rotateButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rotateButtonActionPerformed(evt);
            }
        });
        guiPanel.add(rotateButton);

        jButton2.setText("RotateZ");
        guiPanel.add(jButton2);

        jComboAction.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "SetROI", "Item 3", "Item 4" }));
        jComboAction.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboActionActionPerformed(evt);
            }
        });
        guiPanel.add(jComboAction);

        jPanelButton.setLayout(new java.awt.GridLayout(8, 1, 0, 1));

        jButtonSetBound.setText("Set Bound");
        jButtonSetBound.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonSetBoundActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonSetBound);

        jButtonAddPoints.setText("Add points");
        jButtonAddPoints.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonAddPointsActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonAddPoints);

        jButtonAddSurfaces.setText("Add Surfaces");
        jButtonAddSurfaces.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonAddSurfacesActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonAddSurfaces);

        jButtonReset.setText("Reset");
        jPanelButton.add(jButtonReset);

        jButtonOptions.setText("Options");
        jButtonOptions.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonOptionsActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonOptions);

        jButtonGenerateMesh3D.setText("GenerateMesh3D");
        jButtonGenerateMesh3D.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonGenerateMesh3DActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonGenerateMesh3D);

        jButtonTestAddSphere.setText("Test(add something)");
        jButtonTestAddSphere.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonTestAddSphereActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonTestAddSphere);

        jButtonTestRemove.setText("RemoveSomething");
        jButtonTestRemove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonTestRemoveActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonTestRemove);

        jLabel1.setText("Block:");
        jPanel1.add(jLabel1);

        drawingPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        drawingPanel.setPreferredSize(new java.awt.Dimension(500, 500));
        drawingPanel.setLayout(new java.awt.BorderLayout());
        jSplitPane1.setLeftComponent(drawingPanel);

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
        jScrollPane1.setViewportView(jTree1);

        jSplitPane1.setRightComponent(jScrollPane1);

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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSplitPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(1, 1, 1)
                .addComponent(guiPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanelButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 187, Short.MAX_VALUE))
                    .addComponent(jSplitPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 394, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void rotateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rotateButtonActionPerformed
        awtBehavior.rotateY();
    }//GEN-LAST:event_rotateButtonActionPerformed

    private void exitMenuItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitMenuItemActionPerformed
        //System.exit(0);
        this.setVisible(false);
    }//GEN-LAST:event_exitMenuItemActionPerformed

    private void jComboActionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboActionActionPerformed
        //if(jComboAction)
        if(SET_VOIWindow==null)
                    {
                        SET_VOIWindow = new SetVoi(); 
                    }
                
        SET_VOIWindow.setVisible(true);
        Repaint();
    }//GEN-LAST:event_jComboActionActionPerformed

    private void jButtonAddSurfacesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonAddSurfacesActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_jButtonAddSurfacesActionPerformed

    private void jButtonSetBoundActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonSetBoundActionPerformed
       //set the bounds..
        SetBounds SetBoundsDialog=new SetBounds(this,true);
        SetBoundsDialog.setVisible(true);
        if(SetBoundsDialog.returnStatus==RET_OK)
        {
            float lx=xmax-xmin;
            float ly=ymax-ymin;
            float lz=zmax-zmin;
            float lmax=lx;
            if(lmax<=ly)
            {
                lmax=ly;
            }
            if(lmax<=lz)
            {
                lmax=lz;
            }
            scalefactor=1.0f/lmax;
            objTrans.removeChild(BoundingBoxBranchGroup);
            BoundingBoxBranchGroup=new BranchGroup();
            BoundingBoxBranchGroup.setCapability(BranchGroup.ALLOW_DETACH);
            BoundingBoxBranchGroup.setCapability(BranchGroup.ALLOW_CHILDREN_EXTEND);
            BoundingBoxBranchGroup.setCapability(BranchGroup.ALLOW_CHILDREN_EXTEND);
            Transform3D BoxMat = new Transform3D();
            BoxMat.set(new Vector3d(0.0f,0.0f,0.0f));
            TransformGroup BoxTrans = new TransformGroup(BoxMat);
            BoundingBox=new BoundingBox3D(xmin,ymin,zmin,xmax,ymax,zmax,scalefactor);
            BoxTrans.addChild(BoundingBox);
            BoundingBoxBranchGroup.addChild(BoxTrans);
            objTrans.addChild(BoundingBoxBranchGroup);
        
        }
    }//GEN-LAST:event_jButtonSetBoundActionPerformed

    private void jButtonOptionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonOptionsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButtonOptionsActionPerformed

    private void jButtonGenerateMesh3DActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonGenerateMesh3DActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButtonGenerateMesh3DActionPerformed

    private void jButtonTestAddSphereActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonTestAddSphereActionPerformed
    BranchGroup boxBranch = new BranchGroup();  
    boxBranch.setCapability(BranchGroup.ALLOW_DETACH);  
     
    //live ModelScene ...  
       
    Transform3D BoxMat = new Transform3D();
    double x=Math.random();
    double y=Math.random();
    double z=Math.random();
    
    BoxMat.set(new Vector3d(x,y,z));
    TransformGroup    BoxTrans = new TransformGroup(BoxMat);
    BoxTrans.addChild(new ColorCube(0.1f));
    boxBranch.addChild(BoxTrans);
    surfacearray.add(boxBranch);
    objTrans.addChild(boxBranch); 
    }//GEN-LAST:event_jButtonTestAddSphereActionPerformed

    private void jButtonTestRemoveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonTestRemoveActionPerformed
        int i=surfacearray.size();
        Enumeration pippo=objTrans.getAllChildren();
        
        if(i>0){
            BranchGroup tmp=(BranchGroup)surfacearray.get(10);
            BranchGroup tmp1=new BranchGroup();
            objTrans.removeChild(tmp);
            surfacearray.remove(10);
        }
        
    }//GEN-LAST:event_jButtonTestRemoveActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButtonAddPointsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonAddPointsActionPerformed
       final JFileChooser fc =new JFileChooser(FilePathString);
        fc.setDialogTitle("Open points file");
        int returnVal =fc.showOpenDialog(BlockModel3D_BETA_TESTING.this);

        if (returnVal==JFileChooser.APPROVE_OPTION)
        {//start IF
            File file=fc.getSelectedFile();
            String fileName=file.getName();
            //iTough2Viewer.dataobj.set_DataFileName(fileName);
            String FilePath=file.getAbsolutePath();
            
            FilePathString=FilePath;
           
            if(read_in(FilePath))
            {
                add_points_to_virtual_scene();
            }
           
           
        }//END IF

    }//GEN-LAST:event_jButtonAddPointsActionPerformed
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
    private javax.swing.JPanel drawingPanel;
    private javax.swing.JMenuItem exitMenuItem;
    private javax.swing.JMenu fileMenu;
    private javax.swing.JPanel guiPanel;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButtonAddPoints;
    private javax.swing.JButton jButtonAddSurfaces;
    private javax.swing.JButton jButtonGenerateMesh3D;
    private javax.swing.JButton jButtonOptions;
    private javax.swing.JButton jButtonReset;
    private javax.swing.JButton jButtonSetBound;
    private javax.swing.JButton jButtonTestAddSphere;
    private javax.swing.JButton jButtonTestRemove;
    private javax.swing.JComboBox jComboAction;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanelButton;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JTree jTree1;
    private javax.swing.JButton rotateButton;
    // End of variables declaration//GEN-END:variables
    
}
