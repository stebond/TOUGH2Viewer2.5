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

package Tough2ViewerPRJ.MeshGen;

import com.sun.j3d.utils.behaviors.vp.OrbitBehavior;
import com.sun.j3d.utils.geometry.ColorCube;
import com.sun.j3d.utils.universe.*;
import Tough2ViewerPRJ.BoundingBox3D;
import Tough2ViewerPRJ.EyeTree;
import Tough2ViewerPRJ.PLYParser;
import Tough2ViewerPRJ.Surface_PLY_Shape3D;
import Tough2ViewerPRJ.JoeStringUtils1;
import Tough2ViewerPRJ.PickHighlightBehaviorVoroPlusPlus;
import Tough2ViewerPRJ.SetVoi;
import static Tough2ViewerPRJ.NewOkCancelDialog.RET_OK;
import Tough2ViewerPRJ.Tough2Viewer;
import com.sun.j3d.utils.geometry.Sphere;
import javax.media.j3d.*;
import javax.vecmath.*;
import java.awt.GraphicsConfiguration;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Enumeration;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

/**
 * Simple Java 3D test program created in NetBeans to illustrate interacting
 * with a Java 3D scene graph from an Swing-based program.
 */
public class MeshGenerator3D extends javax.swing.JFrame {
    public float xmin,xmax,ymin,ymax,zmin,zmax,xmin_v,ymin_v,zmin_v;
    private SimpleUniverse univ = null;
    private BranchGroup scene = null;
    private Switch posSwitchBox;
    private BitSet posMaskBox;
    private TransformGroup objTrans;
    private RotateBehavior awtBehavior;
    private Group group;
    private int totalshape=0;
    private SetVoi SET_VOIWindow;
    private BoundingBox3D BoundingBox;
    //ArrayList myLocalData;
    PickHighlightBehaviorVoroPlusPlus pickBeh;
    public float scalefactor;
    private BranchGroup BoundingBoxBranchGroup;
    
    Canvas3D ModelCanvas3D;
    ViewingPlatform ModelViewingPlatform;
    private DirectionalLight lgt1;
    private DirectionalLight lgt2;
    private AmbientLight aLgt;
    public ArrayList ObjectArraySeeds;
    public ArrayList ObjectArrayWells;
    public ArrayList ObjectArraySurfaces;
    String FilePathString;
    boolean useWallList=false;
    /** Set by the Well Path generator: voro.par is written with CVT=1 (Lloyd iterations). */
    boolean cvtLloyd=false;
    int cvtMaxIter=100;
    /** CVT_refine_ratio and CVT_refine_radius of voro2mesh (local refinement around the well seeds, rocktype 108). 1 = no refinement. */
    double cvtRefineRatio=1.0;
    double cvtRefineRadius=0.0;
    ArrayList TotalLinePoints=new ArrayList();
    
    ArrayList MeshPoints=new ArrayList();//the arraylist of double array...
    String OutputFolder="";
    public MeshGenerator3D() {
        // Initialize the GUI components
        JPopupMenu.setDefaultLightWeightPopupEnabled(false);
        initComponents();
        customizeButtons();
        this.setTitle("Mesh generator 3D");
        setup_scene_tree();
//        jTree1.addCheckChangeEventListener(new JCheckBoxTree.CheckChangeEventListener() {
//            public void checkStateChanged(JCheckBoxTree.CheckChangeEvent event) {
//                System.out.println("event");
//                TreePath[] paths = cbt.getCheckedPaths();
//                for (TreePath tp : paths) {
//                    for (Object pathPart : tp.getPath()) {
//                        System.out.print(pathPart + ",");
//                    }                   
//                    System.out.println();
//                }
//            }           
//        });       
        
        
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
        voi.setExtent(xmin, ymin, zmin, xmax, ymax, zmax);
        //myLocalData=AllData;
        ObjectArraySeeds=new ArrayList();
        ObjectArrayWells=new ArrayList();
        ModelCanvas3D = createUniverse();
        drawingPanel.add(ModelCanvas3D, java.awt.BorderLayout.CENTER);

        // Create the content branch and add it to the universe
        scene = createSceneGraph();
        
        univ.addBranchGraph(scene);
        
        
    }

   
    public BranchGroup createSceneGraph() {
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

	// Create a simple shape leaf node, add it to the scene graph.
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
        Color3f lColor1 = new Color3f(1.0f, 1.0f, 1.0f);
        Color3f lColor2 = new Color3f(0.7f, 0.7f, 0.7f);
        
        Vector3f lDir1  = new Vector3f(-1.0f, -1.0f, -1.0f);//was -1,-1,-1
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
        Color3f alColor = new Color3f(0.2f, 0.2f, 0.2f);
        aLgt = new AmbientLight(alColor);
        aLgt.setInfluencingBounds(bounds);
        objRoot.addChild(lgt1);
        objRoot.addChild(lgt2);
        objRoot.addChild(aLgt); 
        pickBeh= new PickHighlightBehaviorVoroPlusPlus(ModelCanvas3D, objRoot, bounds);
	return objRoot;
        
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

	univ = new SimpleUniverse(c);

	// This will move the ViewPlatform back a bit so the
	// objects in the scene can be viewed.
        univ.getViewingPlatform().setNominalViewingTransform();

	// Ensure at least 5 msec per frame (i.e., < 200Hz)
	univ.getViewer().getView().setMinimumFrameCycleTime(5);
        // The whole model fits in a cube of side 1, so the default front clip distance (0.1) cuts away
        // everything as soon as the user zooms in on the points: use a very small one, in scene units.
        View modelView = univ.getViewer().getView();
        modelView.setFrontClipPolicy(View.VIRTUAL_EYE);
        modelView.setBackClipPolicy(View.VIRTUAL_EYE);
        modelView.setFrontClipDistance(0.0005);
        modelView.setBackClipDistance(100.0);
        ModelViewingPlatform = univ.getViewingPlatform();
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
        private int axis = 1;//0: X, 1: Y, 2: Z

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
            //10 degrees around a fixed axis of the scene, added to the rotation done so far
            Transform3D step = new Transform3D();
            double a = Math.toRadians(10.0);
            if (axis == 0) {
                step.rotX(a);
            } else if (axis == 1) {
                step.rotY(a);
            } else {
                step.rotZ(a);
            }
            transformGroup.getTransform(trans);
            trans.mul(step, trans);
            transformGroup.setTransform(trans);
            wakeupOn(criterion);
        }

        // when the mouse is clicked, postId for the behavior
        void rotateX() {
            axis = 0;
            postId(ROTATE);
        }

        void rotateY() {
            axis = 1;
            postId(ROTATE);
        }

        void rotateZ() {
            axis = 2;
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
        drawingPanel = new javax.swing.JPanel();
        jPanelButton = new javax.swing.JPanel();
        jButtonSetBound = new javax.swing.JButton();
        jButtonAddPoints = new javax.swing.JButton();
        jButtonAddSurfaces = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButtonGenerateMesh3D = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButtonOptions = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTree1 = new javax.swing.JTree();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        fileMenu = new javax.swing.JMenu();
        exitMenuItem = new javax.swing.JMenuItem();

        jToolBar1.setRollover(true);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Mesh generator 3D");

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
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        guiPanel.add(jButton2);

        drawingPanel.setPreferredSize(new java.awt.Dimension(500, 500));
        drawingPanel.setLayout(new java.awt.BorderLayout());

        jPanelButton.setLayout(new java.awt.GridLayout(12, 1, 0, 1));

        jButtonSetBound.setText("Set Bound");
        jButtonSetBound.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonSetBoundActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonSetBound);

        jButtonAddPoints.setText("Add well points");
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

        jButton4.setText("Select Working Folder");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanelButton.add(jButton4);

        jButtonGenerateMesh3D.setText("Generate in.dat");
        jButtonGenerateMesh3D.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonGenerateMesh3DActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonGenerateMesh3D);

        jButton6.setText("Generate wallsList.dat");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jPanelButton.add(jButton6);

        jButton3.setText("Generate VORO.PAR");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanelButton.add(jButton3);

        jButtonOptions.setText("RUN VORO2MESH");
        jButtonOptions.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonOptionsActionPerformed(evt);
            }
        });
        jPanelButton.add(jButtonOptions);

        javax.swing.tree.DefaultMutableTreeNode treeNode1 = new javax.swing.tree.DefaultMutableTreeNode("3DRoot");
        javax.swing.tree.DefaultMutableTreeNode treeNode2 = new javax.swing.tree.DefaultMutableTreeNode("Bounds");
        treeNode1.add(treeNode2);
        treeNode2 = new javax.swing.tree.DefaultMutableTreeNode("Wells");
        treeNode1.add(treeNode2);
        treeNode2 = new javax.swing.tree.DefaultMutableTreeNode("Seeds");
        treeNode1.add(treeNode2);
        treeNode2 = new javax.swing.tree.DefaultMutableTreeNode("Surfaces");
        treeNode1.add(treeNode2);
        jTree1.setModel(new javax.swing.tree.DefaultTreeModel(treeNode1));
        jScrollPane1.setViewportView(jTree1);

        jLabel1.setText("Block:");
        jPanel1.add(jLabel1);

        jButton5.setText("SetVOI");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(jPanelButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(drawingPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 389, Short.MAX_VALUE))
                    .addComponent(guiPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 479, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton5))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(guiPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 357, Short.MAX_VALUE)
                    .addComponent(drawingPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jPanelButton, javax.swing.GroupLayout.PREFERRED_SIZE, 306, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void rotateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rotateButtonActionPerformed
        awtBehavior.rotateY();
    }//GEN-LAST:event_rotateButtonActionPerformed

    private void exitMenuItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitMenuItemActionPerformed
       dispose();
    }//GEN-LAST:event_exitMenuItemActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        showSetVoi();
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButtonAddSurfacesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonAddSurfacesActionPerformed
        addSurfaces();
    }//GEN-LAST:event_jButtonAddSurfacesActionPerformed
public void recompute_bounds()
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
            if (BoundingBoxBranchGroup.getParent() != null)
            {
                BoundingBoxBranchGroup.detach();//it is not attached while the eye of the bounds is closed
            }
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
            if (boundsVisible)
            {
                objTrans.addChild(BoundingBoxBranchGroup);
            }
            voi.setExtent(xmin, ymin, zmin, xmax, ymax, zmax);
            rebuildSurfaceShapes();//the surfaces depend on the bounds and on the scale factor
        
}
    private void jButtonSetBoundActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonSetBoundActionPerformed
       //set the bounds..
        SetBounds SetBoundsDialog=new SetBounds(this,true);
        SetBoundsDialog.setVisible(true);
        if(SetBoundsDialog.returnStatus==RET_OK)
        {
            recompute_bounds();
        }
    }//GEN-LAST:event_jButtonSetBoundActionPerformed
private void runvoro2mesh()throws IOException, InterruptedException {
            String executablePath = OutputFolder;
            
            ProcessBuilder processBuilder = new ProcessBuilder(Tough2ViewerPRJ.OsUtil.resolveExecutable(executablePath, "voro2mesh"), "", "");
            File myPath=new File(executablePath);
            processBuilder.directory(myPath);
            Process process = processBuilder.start();
            int exitCode = process.waitFor();      
            String error = "voro2mesh Exit code:"+Integer.toString(exitCode);
            JOptionPane.showMessageDialog(null, error);
            
        
        }



    private void jButtonOptionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonOptionsActionPerformed
   try {
    runvoro2mesh();
} catch (Exception e) {
    Tough2ViewerPRJ.ErrorReporter.report(e);
}
    }//GEN-LAST:event_jButtonOptionsActionPerformed

    private void jButtonGenerateMesh3DActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonGenerateMesh3DActionPerformed
        if (!ensureOutputFolder()) {
            return;
        }
        try {
            writeInDat();
            JOptionPane.showMessageDialog(null, "File: "+new File(OutputFolder,"in.dat").getPath()+" created!");
        } catch (IOException e) {
            String error = "Export_INCON-> Unable to write file";
            Tough2Viewer.toLogFile(error);
            JOptionPane.showMessageDialog(null, error);
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }//GEN-LAST:event_jButtonGenerateMesh3DActionPerformed

    /** Writes in.dat (the seeds of voro2mesh) in the working folder. */
    private void writeInDat() throws IOException
    {
        String filename=new File(OutputFolder,"in.dat").getPath();
        FileOutputStream fos = new FileOutputStream(filename, false);
        PrintStream ps = new PrintStream(fos);
        ps.println("ID X Y Z ROCKTYPE");
        int id=0;
        for(int i=0;i<MeshPoints.size();i++)
        {
            Double[][] array=(Double[][])MeshPoints.get(i);
            for(int j=0;j<array.length;j++)
            {
                double rock=array[j][3];
                ps.println(Integer.toString(id)+" "+Double.toString(array[j][0])+" "+Double.toString(array[j][1])+" "+Double.toString(array[j][2])+" "+Double.toString(rock));
                id++;
            }
        }
        ps.close();
        fos.close();
    }

    /** One click: writes in.dat and voro.par in the working folder, runs voro2mesh and shows its progress in a window. */
    private void generateGrid()
    {
        int npoints=0;
        for(int i=0;i<MeshPoints.size();i++)
        {
            npoints+=((Double[][])MeshPoints.get(i)).length;
        }
        if(npoints==0)
        {
            JOptionPane.showMessageDialog(this,"There are no seed points: add them with 'Add well points' first.");
            return;
        }
        if (!ensureOutputFolder()) {
            return;
        }
        try {
            writeInDat();
            writeVoroPar();
        } catch (IOException e) {
            Tough2Viewer.toLogFile("Generate grid-> Unable to write the input files: "+e);
            JOptionPane.showMessageDialog(this,"Unable to write the input files of voro2mesh:\n"+e.getMessage());
            return;
        }
        logGridRecipe(npoints);
        Tough2ViewerPRJ.Voro2MeshRunWindow.run(this,new File(OutputFolder),wellRocktypes());
    }

    /** Rocktypes of the well points added with the Well Path generator (the sets named *_Sds), to check the well in the grid. */
    private int[] wellRocktypes()
    {
        java.util.TreeSet<Integer> rocks=new java.util.TreeSet<Integer>();
        for(PointSet ps:pointSets)
        {
            if(!ps.seeds||!ps.name.endsWith("_Sds")) continue;
            for(int k=0;k<ps.array.length;k++)
            {
                if(ps.array[k].length>3&&ps.array[k][3]!=null) rocks.add((int)Math.round(ps.array[k][3]));
            }
        }
        int[] out=new int[rocks.size()];
        int i=0;
        for(Integer r:rocks) out[i++]=r;
        return out;
    }

    /** Writes in LogFile.txt how the grid sent to voro2mesh was obtained, so that it can be repeated. */
    private void logGridRecipe(int npoints)
    {
        java.util.TreeMap<Integer,Integer> byRock=new java.util.TreeMap<Integer,Integer>();
        for(int i=0;i<MeshPoints.size();i++)
        {
            Double[][] set=(Double[][])MeshPoints.get(i);
            for(int k=0;k<set.length;k++)
            {
                int rt=(set[k].length>3&&set[k][3]!=null)?(int)Math.round(set[k][3]):-1;
                Integer c=byRock.get(rt);
                byRock.put(rt,c==null?1:c+1);
            }
        }
        StringBuilder sb=new StringBuilder();
        sb.append("[Mesh generator 3D] Generate grid\n");
        sb.append("  output folder: ").append(OutputFolder).append("\n");
        sb.append(String.format(java.util.Locale.US,"  domain: x %g ... %g, y %g ... %g, z %g ... %g\n",xmin,xmax,ymin,ymax,zmin,zmax));
        sb.append("  seeds written to in.dat: ").append(npoints).append(" (by rocktype:");
        for(java.util.Map.Entry<Integer,Integer> e:byRock.entrySet())
        {
            sb.append(" ").append(e.getKey()).append("=").append(e.getValue());
        }
        sb.append(")\n");
        sb.append("  point sets: ").append(pointSets.size()).append("\n");
        sb.append("  voro.par: CVT=").append(cvtLloyd?1:0).append(", CVT_max_iter=").append(cvtLloyd?cvtMaxIter:5000).append("\n");
        Tough2Viewer.toLogFile(sb.toString());
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        awtBehavior.rotateX();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        awtBehavior.rotateZ();
    }//GEN-LAST:event_jButton2ActionPerformed

    /** The Well Path generator window (a window of its own, with its button in the taskbar): there is only one at a time. */
    private ImportWellPath wellPathWindow=null;

    @Override
    public void dispose()
    {
        if(wellPathWindow!=null)
        {
            wellPathWindow.dispose();//it works on the points of this window: it does not stay open alone
            wellPathWindow=null;
        }
        super.dispose();
    }

    private void jButtonAddPointsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonAddPointsActionPerformed
    if(wellPathWindow!=null&&wellPathWindow.isDisplayable())
    {
        //already open: bring it back (it may be behind other windows or minimized)
        wellPathWindow.setExtendedState(java.awt.Frame.NORMAL);
        wellPathWindow.setVisible(true);
        wellPathWindow.toFront();
        wellPathWindow.requestFocus();
        return;
    }
    wellPathWindow=new ImportWellPath(this,true);
    int x=this.getLocationOnScreen().x+this.getWidth();
    int y=this.getLocationOnScreen().y;
    wellPathWindow.setLocation(x, y);
    wellPathWindow.setVisible(true);
    

    }//GEN-LAST:event_jButtonAddPointsActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
         if (!ensureOutputFolder()) {
            return;
        }
        try {
            writeVoroPar();
            JOptionPane.showMessageDialog(null, "File: "+new File(OutputFolder,"voro.par").getPath()+" created!");
        } catch (IOException e) {
            String error = "VORO.PAR-> Unable to write file";
            Tough2Viewer.toLogFile(error);
            JOptionPane.showMessageDialog(null, error);
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }//GEN-LAST:event_jButton3ActionPerformed

    /** Writes voro.par in the working folder. */
    private void writeVoroPar() throws IOException
    {
        String filename=new File(OutputFolder,"voro.par").getPath();
        ArrayList voropar=new ArrayList();
        voropar.add("!VORO:PAR Created by TOUGH2Viewer");
        voropar.add("x_max="+Double.toString(xmax));
        voropar.add( "x_min="+Double.toString(xmin));
        voropar.add("y_max="+Double.toString(ymax));
        voropar.add("y_min="+Double.toString(ymin));
        voropar.add("z_max="+Double.toString(zmax));
        voropar.add("z_min="+Double.toString(zmin));
        voropar.add("n_x=7");    
        voropar.add("n_y=7");    
        voropar.add("n_z=14       !comment");
        voropar.add("print_vtkXML_file=1 !0:no; 1:yes");
        voropar.add("write_boundary_surface=1 !");
        voropar.add("create_incon=0 !:0:no; 1:yes");
        voropar.add("write_tough2viewer_dat=2 !=2:high precisions numbers");
        voropar.add("check_4_duplicates=0");
        voropar.add("min_distance_from_walls=0.000000");
        voropar.add("read_rocktype=1");
        voropar.add("CVT="+(cvtLloyd?"1":"0")+" ! CVT=1: Lloyd method;CVT=2 HBLSG method;CVT=3:mixed mode with fit triangular surface; CVT=4: alfa fixed; CVT=5: Arminjio rule; CVT=6: Metodo 3");
        voropar.add("CVT_max_iter="+(cvtLloyd?Integer.toString(cvtMaxIter):"5000")+" !maximum number of iterations");
        voropar.add("i_CVT_example=20 !");
        voropar.add("cvtw_alfa=4.0 !");

        if(useWallList)voropar.add("add_walls=1 !");
        voropar.add("end=end");
        FileOutputStream fos = new FileOutputStream(filename, false);
        PrintStream ps = new PrintStream(fos);
        for(int i=0;i<voropar.size();i++)
        {
            ps.println((String)voropar.get(i));
        }
        ps.close();
        fos.close();
    }
    /** The three steps in.dat, voro.par and run voro2mesh are made by the single button 'Generate grid'. */
    private void customizeButtons()
    {
        jPanelButton.remove(jButtonGenerateMesh3D);
        jPanelButton.remove(jButton3);
        jPanelButton.remove(jButtonOptions);
        jButton6.setText("Define walls (optional)");
        javax.swing.JButton generate=new javax.swing.JButton("Generate grid");
        generate.setToolTipText("Writes in.dat and voro.par in the working folder, runs voro2mesh and shows its progress");
        generate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                generateGrid();
            }
        });
        jPanelButton.add(generate);
        jPanelButton.revalidate();
        jPanelButton.repaint();
    }
    private void SelectOutputFolder()
    {
        SelectProjectFolder SelProjFolderDialog=new SelectProjectFolder(this,true);
        
        SelProjFolderDialog.setVisible(true);
        if(SelProjFolderDialog.returnStatus==RET_OK && SelProjFolderDialog.WorkingFolder != null)
        {
            OutputFolder=SelProjFolderDialog.WorkingFolder;
            copyInputFilesToProject();
        }
    }

    /** Asks for the project folder if it has not been chosen yet. Returns false if the user did not choose one. */
    private boolean ensureOutputFolder()
    {
        if (OutputFolder == null || OutputFolder.isEmpty())
        {
            SelectOutputFolder();
        }
        return OutputFolder != null && !OutputFolder.isEmpty();
    }

    /** Input files (e.g. the points of a well) read from other folders: a copy is kept in the project folder, so that the example can be reproduced. */
    private final ArrayList<File> inputFilesOfProject = new ArrayList<File>();

    void registerInputFile(File f)
    {
        if (f == null || !f.isFile())
        {
            return;
        }
        for (File g : inputFilesOfProject)
        {
            if (g.getAbsoluteFile().equals(f.getAbsoluteFile()))
            {
                return;
            }
        }
        inputFilesOfProject.add(f);
        if (OutputFolder != null && !OutputFolder.isEmpty())
        {
            copyInputFilesToProject();
        }
    }

    private void copyInputFilesToProject()
    {
        File dir = new File(OutputFolder);
        if (!dir.isDirectory())
        {
            return;
        }
        for (File f : inputFilesOfProject)
        {
            try
            {
                File target = new File(dir, f.getName());
                if (target.getCanonicalFile().equals(f.getCanonicalFile()))
                {
                    continue; // the file is already in the project folder
                }
                if (target.exists() && java.util.Arrays.equals(java.nio.file.Files.readAllBytes(target.toPath()), java.nio.file.Files.readAllBytes(f.toPath())))
                {
                    continue; // same file already copied
                }
                int n = 1;
                String name = f.getName();
                int dot = name.lastIndexOf('.');
                String base = dot > 0 ? name.substring(0, dot) : name;
                String ext = dot > 0 ? name.substring(dot) : "";
                while (target.exists())
                {
                    target = new File(dir, base + "_" + n + ext);
                    n++;
                }
                java.nio.file.Files.copy(f.toPath(), target.toPath());
            }
            catch (IOException | RuntimeException e)
            {
                Tough2Viewer.toLogFile("Unable to copy " + f + " into the project folder: " + e.getMessage());
            }
        }
    }
    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        SelectOutputFolder();
        

    }//GEN-LAST:event_jButton4ActionPerformed
    private DefaultMutableTreeNode add_tree_name(String Nodename,Object name2add)
    {
        DefaultTreeModel model = (DefaultTreeModel) jTree1.getModel();
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) model.getRoot();
        for (int i = 0; i < root.getChildCount(); i++)
        {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) root.getChildAt(i);
            if (node.toString().equals(Nodename))
            {
                DefaultMutableTreeNode child = new DefaultMutableTreeNode(name2add);
                model.insertNodeInto(child, node, node.getChildCount());
                jTree1.scrollPathToVisible(new TreePath(child.getPath()));
                return child;
            }
        }
        return null;
    }
    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        Wall_List_Generator_frame myWall_List_Generator_dialog=new Wall_List_Generator_frame(this,true);
       
        myWall_List_Generator_dialog.setVisible(true);
        if(myWall_List_Generator_dialog.returnStatus==RET_OK)
        {
             useWallList=true;
        }
        
    }//GEN-LAST:event_jButton6ActionPerformed
    private boolean checkduplicatenames(String name)
            
    {
        DefaultTreeModel model = (DefaultTreeModel) jTree1.getModel();
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) model.getRoot();
        return CheckNode(root,name);
    }
    public boolean CheckNode(DefaultMutableTreeNode node,String name) {
    int childCount = node.getChildCount();
    for (int i = 0; i < childCount; i++)
    {
        DefaultMutableTreeNode childNode = (DefaultMutableTreeNode) node.getChildAt(i);
        if (childNode.getChildCount() > 0) {
            if(CheckNode(childNode,name)==false)return false;
        }
        else
        {
            if(childNode.toString().contentEquals(name))
            {
                return false;
            }
        }

    }
    return true;
}
    
    // ---------------------------------------------------------------------
    // PLY surfaces (e.g. geological surfaces): 3D view + scene tree with eyes
    // ---------------------------------------------------------------------
    private static final float[][] SURFACE_COLORS = {
        {0.20f, 0.60f, 0.85f}, {0.90f, 0.55f, 0.15f}, {0.35f, 0.70f, 0.35f}, {0.80f, 0.25f, 0.30f},
        {0.60f, 0.40f, 0.75f}, {0.85f, 0.80f, 0.20f}, {0.30f, 0.75f, 0.75f}, {0.65f, 0.45f, 0.30f}
    };
    private final ArrayList<SurfaceEntry> surfaceEntries = new ArrayList<SurfaceEntry>();
    private EyeTree eyeTree;
    private boolean boundsVisible = true;
    private final SetVoi.Volume voi = new SetVoi.Volume();
    private final ArrayList<PointGroup> pointGroups = new ArrayList<PointGroup>();
    private DefaultMutableTreeNode surfacesFolderNode;
    private File lastSurfaceFolder;

    /** A set of seeds or well points: one 3D object per point, shown when the eye is open and the point is inside the volume of interest. */
    private final class PointGroup implements EyeTree.Toggle {

        final double[][] xyz;
        final Switch pointsSwitch;
        boolean eye = true;

        PointGroup(Double[][] array, int n, Switch pointsSwitch) {
            this.pointsSwitch = pointsSwitch;
            xyz = new double[n][3];
            for (int i = 0; i < n; i++) {
                for (int k = 0; k < 3; k++) {
                    xyz[i][k] = array[i][k];
                }
            }
        }

        public boolean isVisible() {
            return eye;
        }

        public void setVisible(boolean visible) {
            eye = visible;
            update();
        }

        void update() {
            BitSet mask = new BitSet(xyz.length);
            for (int i = 0; i < xyz.length; i++) {
                mask.set(i, eye && voi.contains(xyz[i][0], xyz[i][1], xyz[i][2]));
            }
            pointsSwitch.setChildMask(mask);
        }
    }

    /** One PLY surface: the data, its colour, its 3D shape and its eye. */
    private final class SurfaceEntry implements EyeTree.Toggle {

        final String name;
        final PLYParser ply;
        final Color3f color;
        boolean visible = true;
        BranchGroup branch;
        Switch visibilitySwitch;
        DefaultMutableTreeNode node;

        SurfaceEntry(String name, PLYParser ply, Color3f color) {
            this.name = name;
            this.ply = ply;
            this.color = color;
        }

        public boolean isVisible() {
            return visible;
        }

        public void setVisible(boolean visible) {
            this.visible = visible;
            applyVisibility();
        }

        void applyVisibility() {
            if (visibilitySwitch != null) {
                visibilitySwitch.setWhichChild(visible ? Switch.CHILD_ALL : Switch.CHILD_NONE);
            }
        }

        /** Extent of the surface: xmin, xmax, ymin, ymax, zmin, zmax. */
        double[] extent() {
            double[] e = {Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE};
            for (org.apache.commons.math3.geometry.euclidean.threed.Vector3D v : ply.getVertices()) {
                e[0] = Math.min(e[0], v.getX());
                e[1] = Math.max(e[1], v.getX());
                e[2] = Math.min(e[2], v.getY());
                e[3] = Math.max(e[3], v.getY());
                e[4] = Math.min(e[4], v.getZ());
                e[5] = Math.max(e[5], v.getZ());
            }
            return e;
        }
    }

    /** Eyes in the scene tree; the "Surfaces" node becomes the folder that switches all the surfaces. */
    private void setup_scene_tree()
    {
        eyeTree = new EyeTree(jTree1);
        DefaultTreeModel model = (DefaultTreeModel) jTree1.getModel();
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) model.getRoot();
        for (int i = 0; i < root.getChildCount(); i++)
        {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) root.getChildAt(i);
            if (node.toString().equals("Surfaces"))
            {
                node.setUserObject(new EyeTree.Item("Surfaces"));
                surfacesFolderNode = node;
            }
            else if (node.toString().equals("Bounds"))
            {
                node.setUserObject(new EyeTree.Item("Bounds", new EyeTree.Toggle() {
                    public boolean isVisible() {
                        return boundsVisible;
                    }
                    public void setVisible(boolean visible) {
                        boundsVisible = visible;
                        if (visible && BoundingBoxBranchGroup.getParent() == null)
                        {
                            objTrans.addChild(BoundingBoxBranchGroup);
                        }
                        else if (!visible && BoundingBoxBranchGroup.getParent() != null)
                        {
                            BoundingBoxBranchGroup.detach();
                        }
                    }
                }));
            }
            else if (node.toString().equals("Seeds") || node.toString().equals("Wells"))
            {
                node.setUserObject(new EyeTree.Item(node.toString()));
            }
        }
        jTree1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                showTreePopup(e);
            }
            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                showTreePopup(e);
            }
        });
        jButton5.setToolTipText("Volume of interest: seeds, wells and surfaces outside it (or inside the hidden volume) are not shown");
        jButtonAddSurfaces.setToolTipText("Add one or more surfaces from PLY files (ASCII, triangulated). Right click a surface in the tree to remove it.");
    }

    private String uniqueSurfaceName(String name)
    {
        String candidate = name;
        int n = 2;
        boolean again = true;
        while (again)
        {
            again = false;
            for (SurfaceEntry e : surfaceEntries)
            {
                if (e.name.equals(candidate))
                {
                    candidate = name + " (" + n + ")";
                    n++;
                    again = true;
                    break;
                }
            }
        }
        return candidate;
    }

    /** Asks for one or more PLY files and shows them in the 3D view and in the tree. */
    private void addSurfaces()
    {
        File start = lastSurfaceFolder;
        if (start == null && OutputFolder != null && !OutputFolder.isEmpty())
        {
            start = new File(OutputFolder);
        }
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser(start);
        fc.setDialogTitle("Add surfaces (several PLY files can be selected)");
        fc.setMultiSelectionEnabled(true);
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PLY surfaces (*.ply)", "ply"));
        if (fc.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION)
        {
            return;
        }
        File[] files = fc.getSelectedFiles();
        if (files == null || files.length == 0)
        {
            return;
        }
        java.util.Arrays.sort(files);
        lastSurfaceFolder = files[0].getParentFile();

        ArrayList<SurfaceEntry> added = new ArrayList<SurfaceEntry>();
        StringBuilder failed = new StringBuilder();
        for (File f : files)
        {
            java.io.InputStream stream = null;
            try
            {
                stream = new java.io.BufferedInputStream(new java.io.FileInputStream(f));
                PLYParser ply = new PLYParser(stream);
                if (ply.getVertices().isEmpty() || ply.getFaces().isEmpty())
                {
                    throw new IOException("the file has no vertices or no faces");
                }
                for (int[] face : ply.getFaces())
                {
                    if (face.length != 3)
                    {
                        throw new IOException("only triangulated surfaces are supported (found a face with " + face.length + " vertices)");
                    }
                }
                float[] c = SURFACE_COLORS[(surfaceEntries.size() + added.size()) % SURFACE_COLORS.length];
                added.add(new SurfaceEntry(uniqueSurfaceName(f.getName()), ply, new Color3f(c[0], c[1], c[2])));
            }
            catch (Exception e)
            {
                Tough2Viewer.toLogFile("PLY import " + f.getName() + ": " + e);
                failed.append("  ").append(f.getName()).append(": ").append(e.getMessage()).append("\n");
            }
            finally
            {
                if (stream != null)
                {
                    try
                    {
                        stream.close();
                    }
                    catch (IOException ignored)
                    {
                        // nothing to do: the file has been read already
                    }
                }
            }
        }
        if (failed.length() > 0)
        {
            JOptionPane.showMessageDialog(this, "These files could not be read:\n" + failed, "Add surfaces", JOptionPane.WARNING_MESSAGE);
        }
        if (added.isEmpty())
        {
            return;
        }

        // the surfaces are drawn inside the bounds of the model: offer to fit them if they do not fit
        double[] all = {Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE};
        ArrayList<SurfaceEntry> everything = new ArrayList<SurfaceEntry>(surfaceEntries);
        everything.addAll(added);
        for (SurfaceEntry e : everything)
        {
            double[] x = e.extent();
            for (int k = 0; k < 6; k += 2)
            {
                all[k] = Math.min(all[k], x[k]);
                all[k + 1] = Math.max(all[k + 1], x[k + 1]);
            }
        }
        boolean outside = false;
        for (SurfaceEntry e : added)
        {
            double[] x = e.extent();
            outside = outside || x[0] < xmin || x[1] > xmax || x[2] < ymin || x[3] > ymax || x[4] < zmin || x[5] > zmax;
        }
        boolean boundsChanged = false;
        if (outside)
        {
            String msg = "The surfaces extend outside the current bounds of the model.\n"
                    + "Surfaces: X " + all[0] + " to " + all[1] + ", Y " + all[2] + " to " + all[3] + ", Z " + all[4] + " to " + all[5] + "\n"
                    + "Model:    X " + xmin + " to " + xmax + ", Y " + ymin + " to " + ymax + ", Z " + zmin + " to " + zmax + "\n\n"
                    + "Set the bounds of the model to the extent of the surfaces?\n"
                    + "(Seeds and wells that are already shown keep their position: add them again if the bounds change.)";
            if (JOptionPane.showConfirmDialog(this, msg, "Add surfaces", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
            {
                xmin = (float) all[0];
                xmax = (float) all[1];
                ymin = (float) all[2];
                ymax = (float) all[3];
                zmin = (float) all[4];
                zmax = (float) all[5];
                boundsChanged = true;
            }
        }

        DefaultTreeModel model = (DefaultTreeModel) jTree1.getModel();
        for (SurfaceEntry e : added)
        {
            surfaceEntries.add(e);
            if (surfacesFolderNode != null)
            {
                DefaultMutableTreeNode child = new DefaultMutableTreeNode(new EyeTree.Item(e.name, e));
                e.node = child;
                model.insertNodeInto(child, surfacesFolderNode, surfacesFolderNode.getChildCount());
                jTree1.scrollPathToVisible(new TreePath(child.getPath()));
            }
        }
        if (boundsChanged)
        {
            recompute_bounds();//also rebuilds the shapes of all the surfaces
        }
        else
        {
            for (SurfaceEntry e : added)
            {
                buildSurfaceShape(e);
            }
        }
        eyeTree.refresh();
    }

    /** Right click on a surface (or on the Surfaces folder): remove it from the scene. */
    private void showTreePopup(java.awt.event.MouseEvent e)
    {
        if (!e.isPopupTrigger())
        {
            return;
        }
        TreePath path = jTree1.getPathForLocation(e.getX(), e.getY());
        if (path == null)
        {
            return;
        }
        final DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
        for (final PointSet ps : pointSets)
        {
            if (ps.node == node)
            {
                jTree1.setSelectionPath(path);
                JPopupMenu pmenu = new JPopupMenu();
                javax.swing.JMenuItem pitem = new javax.swing.JMenuItem("Remove " + ps.name);
                pitem.addActionListener(new java.awt.event.ActionListener() {
                    public void actionPerformed(java.awt.event.ActionEvent ev) {
                        removePointSet(ps);
                    }
                });
                pmenu.add(pitem);
                pmenu.show(jTree1, e.getX(), e.getY());
                return;
            }
        }
        SurfaceEntry found = null;
        for (SurfaceEntry s : surfaceEntries)
        {
            if (s.node == node)
            {
                found = s;
            }
        }
        final SurfaceEntry entry = found;
        if (entry == null && !(node == surfacesFolderNode && !surfaceEntries.isEmpty()))
        {
            return;
        }
        jTree1.setSelectionPath(path);
        JPopupMenu menu = new JPopupMenu();
        javax.swing.JMenuItem item = new javax.swing.JMenuItem(entry != null ? "Remove " + entry.name : "Remove all surfaces");
        item.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                if (entry != null)
                {
                    removeSurface(entry);
                }
                else
                {
                    for (SurfaceEntry s : new ArrayList<SurfaceEntry>(surfaceEntries))
                    {
                        removeSurface(s);
                    }
                }
                eyeTree.refresh();
            }
        });
        menu.add(item);
        menu.show(jTree1, e.getX(), e.getY());
    }

    private void removeSurface(SurfaceEntry e)
    {
        if (e.branch != null)
        {
            e.branch.detach();
            e.branch = null;
            e.visibilitySwitch = null;
        }
        if (e.node != null && e.node.getParent() != null)
        {
            ((DefaultTreeModel) jTree1.getModel()).removeNodeFromParent(e.node);
        }
        surfaceEntries.remove(e);
    }

    /** Opens the window of the volume of interest: what is outside it (or inside the hidden volume) is not shown. */
    private void showSetVoi()
    {
        if (SET_VOIWindow == null)
        {
            SET_VOIWindow = new SetVoi(voi, new Runnable() {
                public void run() {
                    applyVoi();
                }
            });
        }
        else
        {
            SET_VOIWindow.refreshFromVolume();
        }
        SET_VOIWindow.setVisible(true);
    }

    /** Seeds, wells and surfaces follow the volume of interest. */
    private void applyVoi()
    {
        for (PointGroup g : pointGroups)
        {
            g.update();
        }
        rebuildSurfaceShapes();
    }

    /** (Re)builds the 3D shape of a surface with the current bounds and scale factor. */
    private void buildSurfaceShape(SurfaceEntry e)
    {
        if (e.branch != null)
        {
            e.branch.detach();
            e.branch = null;
            e.visibilitySwitch = null;
        }
        double cx = (xmin + xmax) / 2.0;
        double cy = (ymin + ymax) / 2.0;
        double cz = (zmin + zmax) / 2.0;
        //same placement as the seeds and the wells: (coordinate - centre of the bounds) * scale factor
        java.util.function.Predicate<double[]> keep = null;
        if (voi.active)
        {
            keep = new java.util.function.Predicate<double[]>() {
                public boolean test(double[] c) {
                    return voi.contains(c[0], c[1], c[2]);
                }
            };
        }
        Surface_PLY_Shape3D shape = new Surface_PLY_Shape3D(e.ply, 0f, 0f, 0f, cx, cy, cz, scalefactor, 1.0, keep);
        shape.setNewColor(e.color, new Color3f(0f, 0f, 0f), e.color, new Color3f(0.5f, 0.5f, 0.5f), 60.0f, 0.2f, null);
        Switch sw = new Switch();
        sw.setCapability(Switch.ALLOW_SWITCH_READ);
        sw.setCapability(Switch.ALLOW_SWITCH_WRITE);
        sw.addChild(shape);
        BranchGroup bg = new BranchGroup();
        bg.setCapability(BranchGroup.ALLOW_DETACH);
        bg.addChild(sw);
        e.visibilitySwitch = sw;
        e.branch = bg;
        e.applyVisibility();
        objTrans.addChild(bg);
    }

    private void rebuildSurfaceShapes()
    {
        for (SurfaceEntry e : surfaceEntries)
        {
            buildSurfaceShape(e);
        }
    }

    public boolean add_points_to_virtual_scene(String name,Double[][] array,int n,int type,float size,int add_to_seeds,Color3f SphereColor,boolean gray)
    {
        
        if(checkduplicatenames(name)==false)
        {
            String error="Please Select a different name for the seed point you are trying to insert!";
            JOptionPane.showMessageDialog(null, error);
            return false;
        };
        
        final Switch pointsSwitch = new Switch(Switch.CHILD_MASK);
        pointsSwitch.setCapability(Switch.ALLOW_SWITCH_READ);
        pointsSwitch.setCapability(Switch.ALLOW_SWITCH_WRITE);
        final PointGroup pointsToggle = new PointGroup(array, n, pointsSwitch);
        pointGroups.add(pointsToggle);
        DefaultMutableTreeNode setNode;
        if(add_to_seeds>0)
        {
            MeshPoints.add(array);
            setNode=add_tree_name("Seeds",new EyeTree.Item(name,pointsToggle));//hiding the seeds does not remove them from the exported mesh points
        }
        else
        {
            setNode=add_tree_name("Wells",new EyeTree.Item(name,pointsToggle));
        }
        BranchGroup boxBranch = new BranchGroup();  
        boxBranch.setCapability(BranchGroup.ALLOW_DETACH);  
        boxBranch.addChild(pointsSwitch);
        for(int i=0;i<n;i++)
        {
            
            Transform3D BoxMat = new Transform3D();
            double x=+(array[i][0]-(xmin+xmax)/2.0)*scalefactor;
            double y=+(array[i][1]-(ymin+ymax)/2.0)*scalefactor;
            double z=+(array[i][2]-(zmin+zmax)/2.0)*scalefactor;
            
            BoxMat.set(new Vector3d(x,y,z));
            TransformGroup    BoxTrans = new TransformGroup(BoxMat);
            if(type==0)
            {
                BoxTrans.addChild(new ColorCube(size));
            }else
            {
                if(gray)
                {
                    BoxTrans.addChild(new Sphere(size));
                }else
                {
                    Appearance app = new Appearance();
                    Color3f ambientColour = new Color3f(SphereColor);
                    Color3f diffuseColour = new Color3f(SphereColor);
                    Color3f specularColour = new Color3f(1.0f, 1.0f, 1.0f);
                    Color3f emissiveColour = new Color3f(0.0f, 0.0f, 0.0f);
                    float shininess = 20.0f;
                    app.setMaterial(new Material(ambientColour, emissiveColour,
                        diffuseColour, specularColour, shininess));
                    Sphere sphere = new Sphere(size, Sphere.GENERATE_NORMALS, 120,
                        app);
                   // BoxTrans.addChild(new Sphere(2.0f, Sphere.GENERATE_NORMALS, 120, app));
                     BoxTrans.addChild(sphere);
                }
            }
            pointsSwitch.addChild(BoxTrans);
        }
        if(add_to_seeds>0)
        {ObjectArraySeeds.add(boxBranch);}
        else
        {ObjectArrayWells.add(boxBranch);}
        
        pointsToggle.update();//eye and volume of interest
        objTrans.addChild(boxBranch);
        pointSets.add(new PointSet(name,array,pointsToggle,boxBranch,setNode,add_to_seeds>0));
        return true;
    }

    /** A set of points (seeds or wells) added to the scene: what is needed to remove it. */
    private static final class PointSet
    {
        final String name;
        final Double[][] array;
        final Object group;
        final BranchGroup branch;
        final DefaultMutableTreeNode node;
        final boolean seeds;
        PointSet(String name,Double[][] array,Object group,BranchGroup branch,DefaultMutableTreeNode node,boolean seeds)
        {
            this.name=name;
            this.array=array;
            this.group=group;
            this.branch=branch;
            this.node=node;
            this.seeds=seeds;
        }
    }
    private final ArrayList<PointSet> pointSets=new ArrayList<PointSet>();

    /** Removes the set of points with this name (from the scene, the tree and the points of the mesh). Returns false if there is none. */
    public boolean remove_points_set(String name)
    {
        PointSet found=null;
        for(PointSet ps:pointSets)
        {
            if(ps.name.equals(name))
            {
                found=ps;
            }
        }
        if(found==null)
        {
            return false;
        }
        removePointSet(found);
        return true;
    }

    private void removePointSet(PointSet ps)
    {
        if(ps.branch!=null)
        {
            ps.branch.detach();
        }
        pointGroups.remove(ps.group);
        if(ps.seeds)
        {
            MeshPoints.remove(ps.array);
            ObjectArraySeeds.remove(ps.branch);
        }
        else
        {
            ObjectArrayWells.remove(ps.branch);
        }
        if(ps.node!=null&&ps.node.getParent()!=null)
        {
            ((DefaultTreeModel)jTree1.getModel()).removeNodeFromParent(ps.node);
        }
        pointSets.remove(ps);
        eyeTree.refresh();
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
       
        ObjectArraySeeds.add(boxBranch);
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
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButtonAddPoints;
    private javax.swing.JButton jButtonAddSurfaces;
    private javax.swing.JButton jButtonGenerateMesh3D;
    private javax.swing.JButton jButtonOptions;
    private javax.swing.JButton jButtonSetBound;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanelButton;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JTree jTree1;
    private javax.swing.JButton rotateButton;
    // End of variables declaration//GEN-END:variables
    
}
