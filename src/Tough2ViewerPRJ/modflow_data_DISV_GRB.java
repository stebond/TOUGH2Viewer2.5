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
public class modflow_data_DISV_GRB {
    
//Header 1: `GRID DISV' CHARACTER(LEN=50)
//Header 2: `VERSION 1' CHARACTER(LEN=50)
//Header 3: `NTXT 20' CHARACTER(LEN=50)
//Header 4: `LENTXT 100' CHARACTER(LEN=50)


   
    public String header_1;
    public String header_2;
    public String header_3;
    public String header_4;
//Definition 0: `#Comment ...' CHARACTER(LEN=LENTXT), comments not presently written
//Definition 1: `NCELLS INTEGER NDIM 0 # ncells' CHARACTER(LEN=LENTXT)
//Definition 2: `NLAY INTEGER NDIM 0 # nlay' CHARACTER(LEN=LENTXT)
//Definition 3: `NCPL INTEGER NDIM 0 # ncpl' CHARACTER(LEN=LENTXT)
//Definition 4: `NVERT INTEGER NDIM 0 # nvert' CHARACTER(LEN=LENTXT)
//Definition 5: `NJAVERT INTEGER NDIM 0 # njavert' CHARACTER(LEN=LENTXT)
//Definition 6: `NJA INTEGER NDIM 0 # nja' CHARACTER(LEN=LENTXT)
//Definition 7: `XORIGIN DOUBLE NDIM 0 # xorigin' CHARACTER(LEN=LENTXT)
//Definition 8: `YORIGIN DOUBLE NDIM 0 # yorigin' CHARACTER(LEN=LENTXT)
//Definition 9: `ANGROT DOUBLE NDIM 0 # angrot' CHARACTER(LEN=LENTXT)
//Definition 10: `TOP DOUBLE NDIM 1 ncpl' CHARACTER(LEN=LENTXT)
//Definition 11: `BOTM DOUBLE NDIM 1 ncells' CHARACTER(LEN=LENTXT)
//Definition 12: `VERTICES DOUBLE NDIM 2 2 nvert' CHARACTER(LEN=LENTXT)
//Definition 13: `CELLX DOUBLE NDIM 1 ncpl' CHARACTER(LEN=LENTXT)
//Definition 14: `CELLY DOUBLE NDIM 1 ncpl' CHARACTER(LEN=LENTXT)
//Definition 15: `IAVERT INTEGER NDIM 1 ncpl+1' CHARACTER(LEN=LENTXT)
//Definition 16: `JAVERT INTEGER NDIM 1 njavert' CHARACTER(LEN=LENTXT)
//Definition 17: `IA INTEGER NDIM 1 ncells+1' CHARACTER(LEN=LENTXT)
//Definition 18: `JA INTEGER NDIM 1 nja' CHARACTER(LEN=LENTXT)
//Definition 19: `IDOMAIN INTEGER NDIM 1 ncells' CHARACTER(LEN=LENTXT)
//Definition 20: `ICELLTYPE INTEGER NDIM 1 ncells' CHARACTER(LEN=LENTXT)
    
    public String[] definition;
    
//Record 1: NCELLS INTEGER
//Record 2: NLAY INTEGER
//Record 3: NCPL INTEGER
//Record 4: NVERT INTEGER
//Record 5: NJAVERT INTEGER
//Record 6: NJA INTEGER
//Record 7: XORIGIN DOUBLE
//Record 8: YORIGIN DOUBLE
//Record 9: ANGROT DOUBLE
//Record 10: (TOP(J),J=1,NCPL) DOUBLE PRECISION ARRAY SIZE(NCPL)
//Record 11: ((BOTM(J),J=1,NCELLS) DOUBLE PRECISION ARRAY SIZE(NCELLS)
//Record 12: ((VERTICES(J,K),J=1,2),K=1,NVERT) DOUBLE PRECISION ARRAY SIZE(2,NVERT)
//Record 13: (CELLX(J),J=1,NCPL) DOUBLE PRECISION ARRAY SIZE(NCPL)
//Record 14: (CELLY(J),J=1,NCPL) DOUBLE PRECISION ARRAY SIZE(NCPL)
//Record 15: (IAVERT(J),J=1,NCPL+1) INTEGER ARRAY SIZE(NCPL+1)
//Record 16: (JAVERT(J),J=1,NJAVERT) INTEGER ARRAY SIZE(NJAVERT)
//Record 17: (IA(J),J=1,NCELLS+1) INTEGER ARRAY SIZE(NCELLS+1)
//Record 18: (JA(J),J=1,NJA) INTEGER ARRAY SIZE(NJA)
//Record 19: (IDOMAIN(J),J=1,NCELLS) INTEGER ARRAY SIZE(NCELLS)
//Record 20: (ICELLTYPE(J),J=1,NCELLS) INTEGER ARRAY SIZE(NCELLS)    
    
public  int NCELLS;
public  int NLAY;
public  int NCPL;
public  int NVERT;
public  int NJAVERT;
public  int NJA;
public  double XORIGIN;
public  double YORIGIN;
public  double ANGROT;
public double[] TOP;
public  double[] BOTM;
public double[][] VERTICES;
public double[] CELLX;
public double[] CELLY;
public  int[] IAVERT;
public  int[] JAVERT;
public  int[] IA;
public  int[] JA;
public  int[] IDOMAIN;
public  int[] ICELLTYPE;

   
}
