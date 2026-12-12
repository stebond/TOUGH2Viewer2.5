/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Tough2ViewerPRJ;

import java.io.File;
import java.util.List;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;

/**
 *
 * @author stebond
 */
class ReadDataFileActivity1 extends SwingWorker<Void, Integer> {

    /**
     * Constructs the simulated activity that increments a counter from 0 to a
     * given target.
     *
     * @param t the target value of the counter.
     */
    public ReadDataFileActivity1(int t, String filename, JProgressBar progressBar) {
        myfilename = filename.substring(0);
        myprogressBar = progressBar;
        myprogressBar.setMaximum(100);
        myprogressBar.setMinimum(0);
        myprogressBar.setStringPainted(true);

    }

    protected Void doInBackground() throws Exception {
        try {

            Thread.sleep(100);
            File mydata = new File(myfilename);
            Tough2Viewer.dataobj.readDataFile5(mydata, myprogressBar);

        } catch (InterruptedException e) {
        }
        return null;
    }

    protected void process(List<Integer> chunks) {
        for (Integer chunk : chunks) {
            //textArea.append(chunk + "\n");
            myprogressBar.setValue(chunk);
        }
    }

    protected void done() {
        try {
            get(); // re-throws any exception that happened in doInBackground
        } catch (java.util.concurrent.ExecutionException ex) {
            Tough2ViewerPRJ.ErrorReporter.report(ex.getCause(), "The operation could not be completed.");
        } catch (InterruptedException | java.util.concurrent.CancellationException ex) {
            // cancelled: nothing to report
        }


        if (withT4Data) {
            T4Sections.afterResults(Tough2Viewer.dataobj);//grid data, INCON, GENER and GOFT of the input file
        }
        FixedState.append(Tough2Viewer.dataobj);//variable Fixed state if there are elements with volume 0 or > 1E20
        myprogressBar.setValue(100);
    }

    /** The data of the grid and of the TOUGH input file (INCON, GENER, GOFT) are added to the results that have been read. */
    ReadDataFileActivity1 withT4Data() {
        withT4Data = true;
        return this;
    }
    private boolean withT4Data = false;
    private String myfilename;
    private JProgressBar myprogressBar;
}
