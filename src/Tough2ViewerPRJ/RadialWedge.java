package Tough2ViewerPRJ;

import java.awt.Component;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;

/**
 * Wedge view of a 2D radial (R-Z) grid: every ring is drawn as a slice of a cylinder (30 degrees)
 * instead of a rectangle. The conversion is the one of the Export_radial button of the structured
 * grid window; it produces the lines of the tough2viewer.dat file (vertices and faces of every
 * block) and the grid is then handled as a Voronoi++ grid.
 */
final class RadialWedge {

    private RadialWedge() {
    }

    /**
     * Lines of the tough2viewer.dat file for the grid that is loaded (one line per block).
     * With cylinderFirst the first ring is a full cylinder (well), otherwise it is a wedge like the others.
     */
    static ArrayList build(boolean cylinderFirst, boolean wellNotToScale, boolean forceR, String forcedRText) {
        ArrayList string_data = new ArrayList();
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        float dxmax = 0;
        float dymax = 0;
        float dzmax = 0;

        for (int i = 0; i < nxyz; i++) {
            dxmax = Tough2Viewer.dataobj.max(dxmax, Tough2Viewer.dataobj.get_DimBlockX_Left(i)+Tough2Viewer.dataobj.get_DimBlockX_Right(i));
            dymax = Tough2Viewer.dataobj.max(dymax, Tough2Viewer.dataobj.get_DimBlockY_Front(i)+Tough2Viewer.dataobj.get_DimBlockY_Back(i));
            dzmax = Tough2Viewer.dataobj.max(dzmax, Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i)+Tough2Viewer.dataobj.get_DimBlockZ_Top(i));
        }
        float xmax =(float) Tough2Viewer.dataobj.get_xmax();
        float ymax =(float) Tough2Viewer.dataobj.get_ymax();
        float zmax = (float)Tough2Viewer.dataobj.get_zmax();
        float xmin =(float) Tough2Viewer.dataobj.get_xmin();
        float ymin = (float)Tough2Viewer.dataobj.get_ymin();
        float zmin =(float) Tough2Viewer.dataobj.get_zmin();
        float dmax = Tough2Viewer.dataobj.max(xmax - xmin, ymax - ymin);
        dmax = Tough2Viewer.dataobj.max(dmax, zmax - zmin);

        
        
        for (int i = 0; i < nxyz; i++) {
            String line_tmp = Integer.toString(i);
            
           
            double[] x = new double[3];
            x[0] = Tough2Viewer.dataobj.get_Xo(i);
            x[1] = Tough2Viewer.dataobj.get_Yo(i);
            x[2] = Tough2Viewer.dataobj.get_Zo(i);
            if(cylinderFirst && (float)x[0]==xmin)
            {
                line_tmp=cylinder_str(i,dmax,wellNotToScale,forceR,forcedRText);
                string_data.add(line_tmp);
                continue;
            }
            line_tmp = line_tmp + " " + Double.toString(x[0]) + " " + Double.toString(x[1]) + " " + Double.toString(x[2]);
        //    BoxData.add(x);//POS=1
            int number_of_vertex = 24;//
            line_tmp = line_tmp + " "+Integer.toString(number_of_vertex);
        //    BoxData.add(number_of_vertex);//POS=2
            //we define the 8 vertex as follow
            double[][] xv = new double[number_of_vertex][3];
//0 50 250 500 8 (-50,-250,-25) (50,-250,-25) (-50,250,-25) (50,250,-25) (-50,-250,50) (50,-250,50) (-50,250,50) (50,250,50) 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5) (-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
//                      0             1             2            3             4             5            6           7          
            double dimBlock_X_L = Tough2Viewer.dataobj.get_DimBlockX_Left(i)  ;//x
            double dimBlock_Y_F = Tough2Viewer.dataobj.get_DimBlockY_Front(i);//y
            double dimBlock_Z_B = Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i);//z
            double dimBlock_X_R = Tough2Viewer.dataobj.get_DimBlockX_Right(i) ;//x
            double dimBlock_Y_B = Tough2Viewer.dataobj.get_DimBlockY_Back(i);//y
            double dimBlock_Z_T = Tough2Viewer.dataobj.get_DimBlockZ_Top(i);//z
            double R1=x[0]-dimBlock_X_L;
            double R2=x[0]+dimBlock_X_R;
            double tetha=30.0/180.0*Math.PI;
            double tetha_step=tetha/(double)(number_of_vertex/4-1);
            int v_ind=0;
            //bottom, R1
            
            for(int iv=0;iv<number_of_vertex/4;iv++)
            {
                xv[v_ind+iv][0] = R1*Math.cos(-tetha/2+tetha_step*iv)-x[0];
                xv[v_ind+iv][1] = R1*Math.sin(-tetha/2+tetha_step*iv)-x[1];
                xv[v_ind+iv][2] = -dimBlock_Z_B;//z
          //      BoxData.add(xv[v_ind+iv]);
            }
            v_ind+=number_of_vertex/4;
            //bottom, R
            for(int iv=0;iv<number_of_vertex/4;iv++)
            {
                xv[v_ind+iv][0] = R2*Math.cos(tetha/2-tetha_step*iv)-x[0];
                xv[v_ind+iv][1] = R2*Math.sin(tetha/2-tetha_step*iv)-x[1];
                xv[v_ind+iv][2] = -dimBlock_Z_B;//z
          //      BoxData.add(xv[v_ind+iv]);                
            }
            v_ind+=number_of_vertex/4;
            //top, R1
            for(int iv=0;iv<number_of_vertex/4;iv++)
            {
                xv[v_ind+iv][0] = R1*Math.cos(-tetha/2+tetha_step*iv)-x[0];
                xv[v_ind+iv][1] = R1*Math.sin(-tetha/2+tetha_step*iv)-x[1];
                xv[v_ind+iv][2] = +dimBlock_Z_T;//z
            //    BoxData.add(xv[v_ind+iv]);                
            }
            v_ind+=number_of_vertex/4;
            //top, R
            for(int iv=0;iv<number_of_vertex/4;iv++)
            {
                xv[v_ind+iv][0] = R2*Math.cos(tetha/2-tetha_step*iv)-x[0];
                xv[v_ind+iv][1] = R2*Math.sin(tetha/2-tetha_step*iv)-x[1];
                xv[v_ind+iv][2] = +dimBlock_Z_T;//z
              //  BoxData.add(xv[v_ind+iv]);                
            }
            
            
            for (int iv = 0; iv < number_of_vertex; iv++) {
                line_tmp = line_tmp + " (";
                for (int ic = 0; ic < 3; ic++) {
                    if (ic < 2) {
                        line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ",";
                    } else {
                        line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ")";
                    }
                }
            }
            
            
            int number_of_faces = number_of_vertex/2+2;
            //BoxData.add(number_of_faces);
            int[] face_index_top=new int[number_of_vertex/2];
            int[] face_index_bottom=new int[number_of_vertex/2];
            int[][] face_index_lateral=new int[number_of_vertex/2][4];
            
            for(int iv=0;iv<number_of_vertex/2;iv++)
            {
                int tmp=number_of_vertex/2+iv+9;
                if(tmp>number_of_vertex-1)
                {
                    tmp=tmp-number_of_vertex/2;
                }
                face_index_top[iv]=tmp;
            }           
            for(int iv=0;iv<number_of_vertex/2;iv++)
            {
                int tmp=number_of_vertex/2-1-iv-2;
                if(tmp<0)
                {
                    tmp=tmp+number_of_vertex/2;
                }
                face_index_bottom[iv]=tmp;
            }
            for(int iv=0;iv<number_of_vertex/2-1;iv++)
            {
                face_index_lateral[iv][0]=iv;
                face_index_lateral[iv][1]=iv+1;
                face_index_lateral[iv][2]=iv+1+number_of_vertex/2;
                face_index_lateral[iv][3]=iv+number_of_vertex/2;
            }
            //last lateral face...
            face_index_lateral[number_of_vertex/2-1][0]=number_of_vertex/2-1;
            face_index_lateral[number_of_vertex/2-1][1]=0;
            face_index_lateral[number_of_vertex/2-1][2]=number_of_vertex/2;
            face_index_lateral[number_of_vertex/2-1][3]=number_of_vertex-1;
                
            
            // 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)
            //line_tmp = line_tmp + " 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)";
            line_tmp = line_tmp +" "+Integer.toString(number_of_faces);
            //adding top
            line_tmp = line_tmp + " (";
            for (int iv = 0; iv < number_of_vertex/2; iv++) {
                if (iv < number_of_vertex/2-1) {
                    line_tmp = line_tmp + Integer.toString(face_index_top[iv]) + ",";
                } else {
                    line_tmp = line_tmp + Integer.toString(face_index_top[iv]) + ")";
                }
            }
            //adding bottom
            line_tmp = line_tmp + " (";
            for (int iv = 0; iv < number_of_vertex/2; iv++) {
                if (iv < number_of_vertex/2-1) {
                    line_tmp = line_tmp + Integer.toString(face_index_bottom[iv]) + ",";
                } else {
                    line_tmp = line_tmp + Integer.toString(face_index_bottom[iv]) + ")";
                }
            }
            //adding lateral faces
            for(int ifaces=0;ifaces<number_of_vertex/2;ifaces++)
            {
                line_tmp = line_tmp + " (";
                for (int iv = 0; iv < 4; iv++)
                {
                    if (iv < 4-1) {
                        line_tmp = line_tmp + Integer.toString(face_index_lateral[ifaces][iv]) + ",";
                    } else {
                        line_tmp = line_tmp + Integer.toString(face_index_lateral[ifaces][iv]) + ")";
                    }
                }
            }
            
//            BoxData.add(face_0_index);
//            BoxData.add(face_1_index);
//            BoxData.add(face_2_index);
//            BoxData.add(face_3_index);
//            BoxData.add(face_4_index);
//            BoxData.add(face_5_index);
            //
            //
            //(-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
            double[][] normals=new double[number_of_faces][3];
            //normal top
            normals[0][0]=0;
            normals[0][1]=0;
            normals[0][2]=1;
            //normal bottom
            normals[1][0]=0;
            normals[1][1]=0;
            normals[1][2]=-1;
            //normals to R1
            int ind_face=2;
            for(int iface=0;iface<number_of_vertex/4-1;iface++)
            {
                normals[ind_face+iface][0] = -Math.cos(-tetha/2.0+tetha_step/2.0+tetha_step*(double)(iface));
                normals[ind_face+iface][1] = -Math.sin(-tetha/2.0+tetha_step/2.0+tetha_step*(double)(iface));
                normals[ind_face+iface][2]=0;
            }
            ind_face+=number_of_vertex/4-1;
            //normal to the first planar lateral face
            normals[ind_face][0]=-Math.sin(tetha/2.0);
            normals[ind_face][1]=Math.cos(tetha/2.0);
            normals[ind_face][2]=0.0;
            ind_face++;
            //normals to R
            for(int iface=0;iface<number_of_vertex/4-1;iface++)
            {
                normals[ind_face+iface][0] = Math.cos(tetha/2.0-tetha_step/2.0-tetha_step*(double)(iface));
                normals[ind_face+iface][1] = Math.sin(tetha/2.0-tetha_step/2.0-tetha_step*(double)(iface));
                normals[ind_face+iface][2]=0.0;
            }
            //normal to the 2nd planar lateral face
            ind_face+=number_of_vertex/4-1;
            normals[ind_face][0]=-Math.sin(tetha/2.0);
            normals[ind_face][1]=-Math.cos(tetha/2.0);
            normals[ind_face][2]=0.0;
            
            for (int iface = 0; iface < number_of_faces; iface++) {
                line_tmp = line_tmp + " (";
                for (int ic = 0; ic < 3; ic++) {
                    if (ic < 2) {
                        line_tmp = line_tmp + Double.toString(normals[iface][ic]) + ",";
                    } else {
                        line_tmp = line_tmp + Double.toString(normals[iface][ic]) + ")";
                    }
                }
            }
            
            
//            BoxData.add(xn0);
//            BoxData.add(xn1);
//            BoxData.add(xn2);
//            BoxData.add(xn3);
//            BoxData.add(xn4);
//            BoxData.add(xn5);
//            data.add(BoxData);
            //line_tmp = line_tmp + " (0,0,-1) (1,0,0) (0,-1,0) (-1,0,0) (0,1,0) (0,0,1)";
            string_data.add(line_tmp);
        }
        return string_data;
    }

    static String cylinder_str(int i, float dmax, boolean wellNotToScale, boolean forceR, String forcedRText)
    {
        String line_tmp = Integer.toString(i);
        double[] x = new double[3];
        x[0] = Tough2Viewer.dataobj.get_Xo(i);
        x[1] = Tough2Viewer.dataobj.get_Yo(i);
        x[2] = Tough2Viewer.dataobj.get_Zo(i);
        line_tmp = line_tmp + " " + Double.toString(x[0]) + " " + Double.toString(x[1]) + " " + Double.toString(x[2]);
    //    BoxData.add(x);//POS=1
        int number_of_vertex = 24;//
        line_tmp = line_tmp + " "+Integer.toString(number_of_vertex);
    //    BoxData.add(number_of_vertex);//POS=2
        //we define the 8 vertex as follow
        double[][] xv = new double[number_of_vertex][3];
//0 50 250 500 8 (-50,-250,-25) (50,-250,-25) (-50,250,-25) (50,250,-25) (-50,-250,50) (50,-250,50) (-50,250,50) (50,250,50) 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5) (-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
//                      0             1             2            3             4             5            6           7          
        double dimBlock_X_L = Tough2Viewer.dataobj.get_DimBlockX_Left(i)  ;//x
        double dimBlock_Y_F = Tough2Viewer.dataobj.get_DimBlockY_Front(i);//y
        double dimBlock_Z_B = Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i);//z
        double dimBlock_X_R = Tough2Viewer.dataobj.get_DimBlockX_Right(i) ;//x
        double dimBlock_Y_B = Tough2Viewer.dataobj.get_DimBlockY_Back(i);//y
        double dimBlock_Z_T = Tough2Viewer.dataobj.get_DimBlockZ_Top(i);//z

        double R=x[0]+dimBlock_X_R;
        
        double tetha=360/180.0*Math.PI;
        double tetha_step=tetha/(double)(number_of_vertex/2);
        int v_ind=0;
        //bottom, R

        for(int iv=0;iv<number_of_vertex/2;iv++)
        {
            
            xv[v_ind+iv][0] = R*Math.cos(tetha_step*iv);
            xv[v_ind+iv][1] = R*Math.sin(tetha_step*iv)-x[1];
            xv[v_ind+iv][2] = -dimBlock_Z_B;//z
             if(wellNotToScale)
             {
                double r_not_in_scale=dmax/50.0;
                xv[v_ind+iv][0] = r_not_in_scale*Math.cos(tetha_step*iv)-r_not_in_scale+R;
                xv[v_ind+iv][1] = r_not_in_scale*Math.sin(tetha_step*iv)-x[1];
             }
             if(forceR)
             {
                double r_not_in_scale=Double.parseDouble(forcedRText);
                xv[v_ind+iv][0] = r_not_in_scale*Math.cos(tetha_step*iv);
                xv[v_ind+iv][1] = r_not_in_scale*Math.sin(tetha_step*iv);
             }
             
        }
        v_ind+=number_of_vertex/2;


        //top, R
        for(int iv=0;iv<number_of_vertex/2;iv++)
        {
            xv[v_ind+iv][0] = R*Math.cos(tetha_step*iv);
            xv[v_ind+iv][1] = R*Math.sin(tetha_step*iv)-x[1];
            xv[v_ind+iv][2] = +dimBlock_Z_T;//z
          //  BoxData.add(xv[v_ind+iv]);    
          if(wellNotToScale)
             {
                double r_not_in_scale=dmax/50.0;
                xv[v_ind+iv][0] = r_not_in_scale*Math.cos(tetha_step*iv)-r_not_in_scale+R;
                xv[v_ind+iv][1] = r_not_in_scale*Math.sin(tetha_step*iv)-x[1];
             }
          if(forceR)
             {
                double r_not_in_scale=Double.parseDouble(forcedRText);
                xv[v_ind+iv][0] = r_not_in_scale*Math.cos(tetha_step*iv);
                xv[v_ind+iv][1] = r_not_in_scale*Math.sin(tetha_step*iv);
             }
        }


        for (int iv = 0; iv < number_of_vertex; iv++) {
            line_tmp = line_tmp + " (";
            for (int ic = 0; ic < 3; ic++) {
                if (ic < 2) {
                    line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ",";
                } else {
                    line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ")";
                }
            }
        }


        int number_of_faces = number_of_vertex/2+2;
        //BoxData.add(number_of_faces);
        int[] face_index_top=new int[number_of_vertex/2];
        int[] face_index_bottom=new int[number_of_vertex/2];
        int[][] face_index_lateral=new int[number_of_vertex/2][4];

        for(int iv=0;iv<number_of_vertex/2;iv++)
        {
           face_index_top[iv]=number_of_vertex-1-iv;
          // face_index_top[iv]=number_of_vertex/2+iv;
        }           
        for(int iv=0;iv<number_of_vertex/2;iv++)
        {
            int tmp=number_of_vertex/2-1-iv;
            if(tmp<0)
            {
                tmp=tmp+number_of_vertex/2;
            }
            face_index_bottom[iv]=tmp;
        }
        for(int iv=0;iv<number_of_vertex/2-1;iv++)
        {
//            face_index_lateral[iv][0]=iv;
//            face_index_lateral[iv][1]=iv+1;
//            face_index_lateral[iv][2]=iv+1+number_of_vertex/2;
//            face_index_lateral[iv][3]=iv+number_of_vertex/2;
            face_index_lateral[iv][0]=iv+1;
            face_index_lateral[iv][1]=iv;
            face_index_lateral[iv][2]=iv+number_of_vertex/2;
            face_index_lateral[iv][3]=iv+1+number_of_vertex/2;
        }
        //last lateral face...
        face_index_lateral[number_of_vertex/2-1][0]=number_of_vertex/2-1;
        face_index_lateral[number_of_vertex/2-1][1]=0;
        face_index_lateral[number_of_vertex/2-1][2]=number_of_vertex/2;
        face_index_lateral[number_of_vertex/2-1][3]=number_of_vertex-1;


        // 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)
        //line_tmp = line_tmp + " 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)";
        line_tmp = line_tmp +" "+Integer.toString(number_of_faces);
        //adding top
        line_tmp = line_tmp + " (";
        for (int iv = 0; iv < number_of_vertex/2; iv++) {
            if (iv < number_of_vertex/2-1) {
                line_tmp = line_tmp + Integer.toString(face_index_top[iv]) + ",";
            } else {
                line_tmp = line_tmp + Integer.toString(face_index_top[iv]) + ")";
            }
        }
        //adding bottom
        line_tmp = line_tmp + " (";
        for (int iv = 0; iv < number_of_vertex/2; iv++) {
            if (iv < number_of_vertex/2-1) {
                line_tmp = line_tmp + Integer.toString(face_index_bottom[iv]) + ",";
            } else {
                line_tmp = line_tmp + Integer.toString(face_index_bottom[iv]) + ")";
            }
        }
        //adding lateral faces
        for(int ifaces=0;ifaces<number_of_vertex/2;ifaces++)
        {
            line_tmp = line_tmp + " (";
            for (int iv = 0; iv < 4; iv++)
            {
                if (iv < 4-1) {
                    line_tmp = line_tmp + Integer.toString(face_index_lateral[ifaces][iv]) + ",";
                } else {
                    line_tmp = line_tmp + Integer.toString(face_index_lateral[ifaces][iv]) + ")";
                }
            }
        }


        //(-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
        double[][] normals=new double[number_of_faces][3];
        //normal top
        normals[0][0]=0;
        normals[0][1]=0;
        normals[0][2]=1;
        //normal bottom
        normals[1][0]=0;
        normals[1][1]=0;
        normals[1][2]=-1;
        //normals to R1
        int ind_face=2;
        for(int iface=0;iface<number_of_vertex/2;iface++)
        {
            normals[ind_face+iface][0] = Math.cos(tetha_step/2.0+tetha_step*(double)(iface));
            normals[ind_face+iface][1] = Math.sin(tetha_step/2.0+tetha_step*(double)(iface));
            normals[ind_face+iface][2]=0;
        }


        for (int iface = 0; iface < number_of_faces; iface++) {
            line_tmp = line_tmp + " (";
            for (int ic = 0; ic < 3; ic++) {
                if (ic < 2) {
                    line_tmp = line_tmp + Double.toString(normals[iface][ic]) + ",";
                } else {
                    line_tmp = line_tmp + Double.toString(normals[iface][ic]) + ")";
                }
            }
        }
        return line_tmp;
    }

    static boolean write(ArrayList string_data, File file) {
        try {
            FileOutputStream fos = new FileOutputStream(file, false);
            PrintStream ps = new PrintStream(fos);
            for (int i = 0; i < string_data.size(); i++) {
                ps.println((String) string_data.get(i));
            }
            ps.close();
            return true;
        } catch (IOException e) {
            Tough2Viewer.toLogFile("RadialWedge -> unable to write " + file + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Shows the 2D radial grid that has just been loaded from meshFile as wedges. The steps are the ones
     * of the Voro++ window: tough2viewer.dat (written next to the mesh file), then the mesh, then the
     * variables of the grid. Returns false (and leaves the grid as it was loaded) if something fails.
     */
    static boolean show(Component parent, File meshFile, boolean show3D) {
        GlobalVariables d = Tough2Viewer.dataobj;
        try {
            if (d == null || !d.get_dataLoaded() || d.get_nxyz() <= 0) {
                return false;
            }
            File dir = meshFile.getAbsoluteFile().getParentFile();
            File dat = new File(dir, "tough2viewer.dat");
            ArrayList lines = build(false, false, false, "0");
            if (lines.size() != d.get_nxyz() || !write(lines, dat)) {
                throw new IOException("tough2viewer.dat cannot be created in " + dir);
            }
            return loadVoronoi(parent, meshFile, dat, show3D);
        } catch (Exception | Error ex) {
            Tough2Viewer.toLogFile("RadialWedge.show: " + ex);
            javax.swing.JOptionPane.showMessageDialog(parent, "The wedge view cannot be created:\n" + ex.getMessage()
                    + "\nThe grid stays loaded as a 2D radial grid.", "Radial grid", javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    /**
     * Shows the grid that has just been loaded from meshFile as a Voronoi++ grid, with the cells of tough2viewer.dat
     * (written by VORO2MESH or by build/write). Returns false (and leaves the grid as it was loaded) if something fails.
     */
    static boolean loadVoronoi(Component parent, File meshFile, File dat, boolean show3D) {
        GlobalVariables d = Tough2Viewer.dataobj;
        try {
            if (d == null) {
                return false;
            }
            ArrayList mesh = T4MeshLoader.load(parent, meshFile);
            if (mesh == null) {
                return false;
            }
            File input = d.t4InputFile;
            // the extent is computed again from the vertices of the wedges
            d.set_xmin(1.0E20);
            d.set_ymin(1.0E20);
            d.set_zmin(1.0E20);
            d.set_xmax(-1.0E20);
            d.set_ymax(-1.0E20);
            d.set_zmax(-1.0E20);
            d.VoroPPData = new ArrayList();
            d.tough2viewerdatfile = new ArrayList();
            d.tough2viewer_dat_file_name = dat.getName();
            if (!d.read_tough2viewer_file(dat)) {
                throw new IOException("tough2viewer.dat cannot be read");
            }
            d.ID_grid_type = 2;
            d.set_InFileName(meshFile.getAbsolutePath());
            d.set_DataFileName("none");
            if (!d.read_MESH_file_T4(mesh, 2, 0)) {
                throw new IOException("the mesh cannot be read as a Voronoi++ grid");
            }
            if (input != null) {
                d.setT4InputFile(input); // the grid does not replace the input file that is being edited
            }
            int nxyz = d.get_nxyz();
            java.util.List<MeshVariables.Var> vars = MeshVariables.leading(d);
            float[] idT2V = new float[nxyz], idProg = new float[nxyz], nVertex = new float[nxyz], nFaces = new float[nxyz];
            for (int i = 0; i < nxyz; i++) {
                ArrayList singleBox = (ArrayList) d.VoroPPData.get(i);
                idT2V[i] = (Integer) singleBox.get(0);
                idProg[i] = i;
                int num_vertex = (Integer) singleBox.get(2);
                nVertex[i] = num_vertex;
                nFaces[i] = (Integer) singleBox.get(3 + num_vertex);
            }
            vars.add(new MeshVariables.Var("ID_T2V", "number", idT2V));
            vars.add(new MeshVariables.Var("ID_prog", "number", idProg));
            vars.add(new MeshVariables.Var("num_vertex", "number", nVertex));
            vars.add(new MeshVariables.Var("number_of_faces", "number", nFaces));
            vars.addAll(MeshVariables.others(d, d.t4InputFile));
            MeshVariables.apply(d, vars);
            d.set_dataLoaded(true);
            File wdir = meshFile.getAbsoluteFile().getParentFile();
            if (wdir != null) {
                d.set_WorkingPath(wdir.getAbsolutePath() + File.separator);
            }
            d.set_voronoi(true);
            d.ID_grid_type = 2;
            if (Tough2Viewer.tough2viewerGUI != null) {
                Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
            }
            d.set_INIT_ROI();
            if (show3D && Tough2Viewer.tough2viewerGUI != null && Tough2Viewer.tough2viewerGUI.jMenuItem3DBlocModel.isEnabled()) {
                Tough2Viewer.tough2viewerGUI.jMenuItem3DBlocModel.doClick();
            }
            return true;
        } catch (Exception | Error ex) {
            Tough2Viewer.toLogFile("RadialWedge.loadVoronoi: " + ex);
            javax.swing.JOptionPane.showMessageDialog(parent, "The Voronoi cells of the grid cannot be shown:\n" + ex.getMessage()
                    + "\nThe grid stays loaded as it was read from the mesh file.", "Voronoi grid", javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
}
