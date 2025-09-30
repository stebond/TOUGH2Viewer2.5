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
public class modflow_data_GRB {
    
    
    
    public String header1;     //Header 1: `GRID DISU' CHARACTER(LEN=50)
    public String header2;     //Header 2: `VERSION 1' CHARACTER(LEN=50)
    public String header3;     //Header 3: `NTXT 10' or `NTXT 15' CHARACTER(LEN=50)
    public String header4;     //Header 4: `LENTXT 100' CHARACTER(LEN=50)
    public String Definition0; //Definition 0: `#Comment ...' CHARACTER(LEN=LENTXT), comments not presently written
    public String Definition1; //public String Definition;//Definition 1: `NODES INTEGER NDIM 0 # nodes' CHARACTER(LEN=LENTXT)
    public String Definition2; //Definition 2: `NJA INTEGER NDIM 0 # nja' CHARACTER(LEN=LENTXT)
    public String Definition3; //Definition 3: `XORIGIN DOUBLE NDIM 0 # xorigin' CHARACTER(LEN=LENTXT)
    public String Definition4; //Definition 4: `YORIGIN DOUBLE NDIM 0 # yorigin' CHARACTER(LEN=LENTXT)
    public String Definition5; //Definition 5: `ANGROT DOUBLE NDIM 0 # angrot' CHARACTER(LEN=LENTXT)
    public String Definition6; //Definition 6: `TOP DOUBLE NDIM 1 nodes' CHARACTER(LEN=LENTXT)
    public String Definition7; //Definition 7: `BOT DOUBLE NDIM 1 nodes' CHARACTER(LEN=LENTXT)
    public String Definition8; //Definition 8: `IA INTEGER NDIM 1 ncells+1' CHARACTER(LEN=LENTXT)
    public String Definition9; //Definition 9: `JA INTEGER NDIM 1 nja' CHARACTER(LEN=LENTXT)
    public String Definition10;//Definition 10: `ICELLTYPE INTEGER NDIM 1 ncells' CHARACTER(LEN=LENTXT)
    public String Definition11;//Definition 11: `VERTICES DOUBLE NDIM 2 2 nvert' CHARACTER(LEN=LENTXT)
    public String Definition12;//Definition 12: `CELLX DOUBLE NDIM 1 nodes' CHARACTER(LEN=LENTXT)
    public String Definition13;//Definition 13: `CELLY DOUBLE NDIM 1 nodes' CHARACTER(LEN=LENTXT)
    public String Definition14;//Definition 14: `IAVERT INTEGER NDIM 1 nodes+1' CHARACTER(LEN=LENTXT)
    public String Definition15;//Definition 15: `JAVERT INTEGER NDIM 1 njavert' CHARACTER(LEN=LENTXT)
    public int NODES;          //Record 1: NODES INTEGER
    public int NJA;            //Record 2: NJA INTEGER
    public double XORIGIN;//Record 3: XORIGIN DOUBLE
    public double YORIGIN;//Record 4: YORIGIN DOUBLE
    public double ANGROT;//Record 5: ANGROT DOUBLE
    public double[] top;//Record 6: (TOP(J),J=1,NODES) DOUBLE PRECISION ARRAY SIZE(NODES)
    public double[] bottom;//Record 7: ((BOT(J),J=1,NODES) DOUBLE PRECISION ARRAY SIZE(NODES)
    public int[] IA;//Record 8: (IA(J),J=1,NODES+1) INTEGER ARRAY SIZE(NODES+1)
    public int[] JA;//Record 9: (JA(J),J=1,NJA) INTEGER ARRAY SIZE(NJA)
    public int[] ICELLTYPE;//Record 10: (ICELLTYPE(J),J=1,NCELLS) INTEGER ARRAY SIZE(NCELLS)
    public double[][] VERT;//Record 11: ((VERT(J,K),J=1,2),K=1,NVERT) DOUBLE PRECISION ARRAY SIZE(2,NVERT)
    public double[] CELLX;//Record 12: (CELLX(J),J=1,NODES) DOUBLE PRECISION ARRAY SIZE(NODES)
    public double[] CELLY;//Record 13: (CELLY(J),J=1,NODES) DOUBLE PRECISION ARRAY SIZE(NODES)
    public int[] IAVERT;//Record 14: (IAVERT(J),J=1,NODES+1) INTEGER ARRAY SIZE(NODES+1)
    public int NJAVERT;
    public int[] JAVERT;//Record 15: (JAVERT(J),J=1,NJAVERT) INTEGER ARRAY SIZE(NJAVERT)
    public int NTXT;
}
