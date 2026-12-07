package Tough2ViewerPRJ;

import java.io.File;
import java.io.IOException;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

/**
 * ChartPanel whose "Save as..." dialog (right-click menu) starts in the
 * working folder of the current model, i.e. the folder the model files were
 * read from, instead of the JVM default folder.
 */
public class T2VChartPanel extends ChartPanel {

    public T2VChartPanel(JFreeChart chart) {
        super(chart);
        applyWorkingFolder();
    }

    /** Sets the default folder of the "Save as" dialog to the working folder, if it exists. */
    private void applyWorkingFolder() {
        try {
            String path = (Tough2Viewer.dataobj == null) ? null : Tough2Viewer.dataobj.get_WorkingPath();
            if (path != null && !path.trim().isEmpty()) {
                File dir = new File(path);
                if (dir.isDirectory()) {
                    setDefaultDirectoryForSaveAs(dir);
                }
            }
        } catch (RuntimeException ex) {
            // keep the default folder
        }
    }

    @Override
    public void doSaveAs() throws IOException {
        // The working folder may have changed since the chart was created.
        applyWorkingFolder();
        super.doSaveAs();
    }
}
