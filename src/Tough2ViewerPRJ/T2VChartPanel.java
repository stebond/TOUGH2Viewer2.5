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
        //ChartPanel draws the chart at a size between these limits and then stretches the image to the panel: with the default
        //limits (300x200 - 800x600) the text is deformed when the window is enlarged. Here the chart is always drawn at the real size.
        setMinimumDrawWidth(10);
        setMinimumDrawHeight(10);
        setMaximumDrawWidth(20000);
        setMaximumDrawHeight(20000);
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
