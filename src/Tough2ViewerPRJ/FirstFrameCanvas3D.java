package Tough2ViewerPRJ;

import java.awt.GraphicsConfiguration;
import javax.media.j3d.Canvas3D;

/** Canvas3D that closes the {@link LoadingIndicator} when it has drawn its first image. */
public class FirstFrameCanvas3D extends Canvas3D {

    private volatile boolean drawn = false;

    public FirstFrameCanvas3D(GraphicsConfiguration config) {
        super(config);
    }

    @Override
    public void postSwap() {
        super.postSwap();
        if (!drawn) {
            drawn = true;
            LoadingIndicator.closeCurrent();
        }
    }
}
