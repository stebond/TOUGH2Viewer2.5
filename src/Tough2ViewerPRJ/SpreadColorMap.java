package Tough2ViewerPRJ;

import gov.noaa.pmel.sgt.ColorMap;
import gov.noaa.pmel.sgt.IndexedColorMap;
import java.awt.Color;

/**
 * Indexed color map that also works with the area fill styles of SGT. The raster styles take the color from the value (the
 * whole palette is used); the area fill styles ask the color of each class by its index (0, 1, 2 ... number of levels), which in a
 * plain IndexedColorMap are the first colors of the palette only. Here the indices are spread over the whole palette, so that both
 * styles show the same range of colors.
 */
public class SpreadColorMap extends IndexedColorMap {

    private int classes = 0;//number of the largest index used by the area fill (0 = plain behaviour)

    public SpreadColorMap(int[] red, int[] green, int[] blue) {
        super(red, green, blue);
    }

    /** Largest index that the area fill asks for (the number of contour levels). */
    public void setClasses(int maxIndex) {
        classes = Math.max(0, maxIndex);
    }

    @Override
    public Color getColorByIndex(int index) {
        int last = getMaximumIndex();
        if (classes <= 0 || last <= 0) {
            return super.getColorByIndex(index);
        }
        int i = Math.max(0, Math.min(classes, index));
        return super.getColorByIndex((int) Math.round(i * (double) last / classes));
    }

    @Override
    public ColorMap copy() {
        int n = getMaximumIndex() + 1;
        int[] r = new int[n];
        int[] g = new int[n];
        int[] b = new int[n];
        for (int i = 0; i < n; i++) {
            Color c = super.getColorByIndex(i);
            r[i] = c.getRed();
            g[i] = c.getGreen();
            b[i] = c.getBlue();
        }
        SpreadColorMap m = new SpreadColorMap(r, g, b);
        m.setTransform(getTransform());
        m.classes = classes;
        return m;
    }
}
