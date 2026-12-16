package Tough2ViewerPRJ;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Supplier;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;

/**
 * A button with a small arrow at its right side. A click on the main part runs the action of the button as usual; a click on
 * the arrow (or Alt+Down) shows the pop-up menu made by the provider.
 */
public class SplitButton extends JButton {

    private static final int ARROW_ZONE = 22;
    private Supplier<JPopupMenu> popupProvider;
    private boolean arrowPressed = false;

    public SplitButton() {
        super();
        setMargin(new Insets(2, 14, 2, 14 + ARROW_ZONE));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                arrowPressed = isEnabled() && e.getX() >= getWidth() - ARROW_ZONE;
            }
        });
        getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, KeyEvent.ALT_DOWN_MASK), "showSplitPopup");
        getActionMap().put("showSplitPopup", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                showPopup();
            }
        });
    }

    /** The provider is called every time the arrow is pressed, so the menu is always up to date. */
    public void setPopupProvider(Supplier<JPopupMenu> provider) {
        this.popupProvider = provider;
    }

    private void showPopup() {
        if (popupProvider == null) {
            return;
        }
        JPopupMenu m = popupProvider.get();
        if (m != null) {
            m.show(this, 0, getHeight());
        }
    }

    @Override
    protected void fireActionPerformed(ActionEvent event) {
        if (arrowPressed) {
            arrowPressed = false;
            showPopup();
            return;
        }
        super.fireActionPerformed(event);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = isEnabled() ? getForeground() : Color.GRAY;
            int x0 = getWidth() - ARROW_ZONE;
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 90));
            g2.drawLine(x0, 5, x0, getHeight() - 6);
            g2.setColor(c);
            int cx = x0 + ARROW_ZONE / 2;
            int cy = getHeight() / 2;
            g2.fillPolygon(new int[]{cx - 4, cx + 4, cx}, new int[]{cy - 2, cy - 2, cy + 3}, 3);
        } finally {
            g2.dispose();
        }
    }
}
