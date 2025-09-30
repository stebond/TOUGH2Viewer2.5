/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Tough2ViewerPRJ;

/**
 *
 * @author stefano.bondua
 */
public class modflow_data_DIS_GRB {
    
//Header 1: `GRID DISV' CHARACTER(LEN=50)
//Header 2: `VERSION 1' CHARACTER(LEN=50)
//Header 3: `NTXT 20' CHARACTER(LEN=50)
//Header 4: `LENTXT 100' CHARACTER(LEN=50)


   
    public String header_1;
    public String header_2;
    public String header_3;
    public String header_4;
//Header 1: `GRID DIS' CHARACTER(LEN=50)
//Header 2: `VERSION 1' CHARACTER(LEN=50)
//Header 3: `NTXT 16' CHARACTER(LEN=50)
//Header 4: `LENTXT 100' CHARACTER(LEN=50)
//Read NTXT strings of size LENTXT. Set the number of data records (NDAT) equal to number of lines that do not
//begin with #.
//Definition 0: `#Comment ...' CHARACTER(LEN=LENTXT), comments not presently written
//Definition 1: `NCELLS INTEGER NDIM 0 # ncells' CHARACTER(LEN=LENTXT)
//Definition 2: `NLAY INTEGER NDIM 0 # nlay' CHARACTER(LEN=LENTXT)
//Definition 3: `NROW INTEGER NDIM 0 # nrow' CHARACTER(LEN=LENTXT)
//Definition 4: `NCOL INTEGER NDIM 0 # ncol' CHARACTER(LEN=LENTXT)
//Definition 5: `NJA INTEGER NDIM 0 # nja' CHARACTER(LEN=LENTXT)
//Definition 6: `XORIGIN DOUBLE NDIM 0 # xorigin' CHARACTER(LEN=LENTXT)
//Definition 7: `YORIGIN DOUBLE NDIM 0 # yorigin' CHARACTER(LEN=LENTXT)
//Definition 8: `ANGROT DOUBLE NDIM 0 # angrot' CHARACTER(LEN=LENTXT)
//Definition 9: `DELR DOUBLE NDIM 1 ncol' CHARACTER(LEN=LENTXT)
//Definition 10: `DELC DOUBLE NDIM 1 nrow' CHARACTER(LEN=LENTXT)
//Definition 11: `TOP DOUBLE NDIM 1 nrow*ncol' CHARACTER(LEN=LENTXT)
//Definition 12: `BOTM DOUBLE NDIM 1 ncells' CHARACTER(LEN=LENTXT)
//Definition 13: `IA INTEGER NDIM 1 ncells+1' CHARACTER(LEN=LENTXT)
//Definition 14: `JA INTEGER NDIM 1 nja' CHARACTER(LEN=LENTXT)
//Definition 15: `IDOMAIN INTEGER NDIM 1 ncells' CHARACTER(LEN=LENTXT)
//Definition 16: `ICELLTYPE INTEGER NDIM 1 ncells' CHARACTER(LEN=LENTXT)
//Read NDAT data variables using the definitions defined above.
//Record 1: NCELLS INTEGER
//Record 2: NLAY INTEGER
//Record 3: NROW INTEGER
//Record 4: NCOL INTEGER
//Record 5: NJA INTEGER
//Record 6: XORIGIN DOUBLE
//Record 7: YORIGIN DOUBLE
//Record 8: ANGROT DOUBLE
//Record 9: DELR DOUBLE PRECISION ARRAY SIZE(NCOL)
//Record 10: DELC DOUBLE PRECISION ARRAY SIZE (NROW)
//Record 11: (TOP(J),J=1,NROW*NCOL) DOUBLE PRECISION ARRAY SIZE(NROW*NCOL)
//Record 12: (BOTM(J),J=1,NCELLS) DOUBLE PRECISION ARRAY SIZE(NCELLS)
//Record 13: (IA(J),J=1,NCELLS+1) INTEGER ARRAY SIZE(NCELLS+1)
//Record 14: (JA(J),J=1,NJA) INTEGER ARRAY SIZE(NJA)
//Record 15: (IDOMAIN(J),J=1,NCELLS) INTEGER ARRAY SIZE(NCELLS)
//Record 16: (ICELLTYPE(J),J=1,NCELLS) INTEGER ARRAY SIZE(NCELLS)
    
public String[] definition;
    
public  int NCELLS;
public  int NLAY;
public  int NROW;
public  int NCOL;
public  int NJA;
public  double XORIGIN;
public  double YORIGIN;
public  double ANGROT;
public int DELR_NDIM;
public int DELC_NDIM;
public double[] DELR;
public double[] DELC;
public double[] CELLX;
public double[] CELLY;
public double[] CELLZ;
public double[] TOP;
public  double[] BOTM;
public  int[] IA;
public  int[] JA;
public  int[] IDOMAIN;
public  int[] ICELLTYPE;
   
}
