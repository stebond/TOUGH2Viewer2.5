package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTree;
import javax.swing.KeyStroke;
import javax.swing.ToolTipManager;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreePath;

/**
 * Adds an eye (open = visible, closed = hidden) to the nodes of a JTree whose
 * user object is an {@link Item}. Clicking the eye, or pressing the space bar on
 * the selected row, shows or hides the object. The eye of a folder (an item
 * without a {@link Toggle}) shows or hides all the objects below it at once.
 * Nodes with any other user object are drawn as usual, without an eye.
 */
public final class EyeTree {

    /** The object behind a leaf of the tree. */
    public interface Toggle {

        boolean isVisible();

        void setVisible(boolean visible);
    }

    /** User object of the nodes that have an eye. */
    public static final class Item {

        private final String label;
        private final Toggle toggle;

        /** A leaf: the eye switches the given object. */
        public Item(String label, Toggle toggle) {
            this.label = label;
            this.toggle = toggle;
        }

        /** A folder: the eye switches all the items below it. */
        public Item(String label) {
            this(label, null);
        }

        boolean isFolder() {
            return toggle == null;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final String HINT = "Click the eye to show or hide an object (the eye of a folder acts on all its objects).";
    private static final int EYE_GAP = 4;

    private final JTree tree;

    public EyeTree(JTree tree) {
        this.tree = tree;
        tree.setRowHeight(22);
        tree.setPreferredSize(null);
        tree.setMaximumSize(null);
        tree.setCellRenderer(new Renderer());
        ToolTipManager.sharedInstance().registerComponent(tree);
        tree.setToolTipText(HINT);
        tree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }
                DefaultMutableTreeNode node = nodeAt(e);
                if (node != null && isOnEye(e)) {
                    toggle(node);
                }
            }
        });
        tree.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                DefaultMutableTreeNode node = nodeAt(e);
                if (node != null && isOnEye(e)) {
                    tree.setToolTipText((isVisible(node) ? "Hide " : "Show ") + node.getUserObject());
                } else {
                    tree.setToolTipText(HINT);
                }
            }
        });
        tree.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "toggleEye");
        tree.getActionMap().put("toggleEye", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                TreePath path = tree.getSelectionPath();
                if (path != null && path.getLastPathComponent() instanceof DefaultMutableTreeNode) {
                    toggle((DefaultMutableTreeNode) path.getLastPathComponent());
                }
            }
        });
    }

    /** Redraws the eyes (call it when a visibility changed elsewhere). */
    public void refresh() {
        tree.repaint();
    }

    private static Item itemOf(DefaultMutableTreeNode node) {
        Object o = node.getUserObject();
        return (o instanceof Item) ? (Item) o : null;
    }

    private DefaultMutableTreeNode nodeAt(MouseEvent e) {
        TreePath path = tree.getPathForLocation(e.getX(), e.getY());
        if (path == null || !(path.getLastPathComponent() instanceof DefaultMutableTreeNode)) {
            return null;
        }
        DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
        return itemOf(node) == null ? null : node;
    }

    private boolean isOnEye(MouseEvent e) {
        TreePath path = tree.getPathForLocation(e.getX(), e.getY());
        if (path == null) {
            return false;
        }
        Rectangle r = tree.getPathBounds(path);
        return r != null && e.getX() - r.x < SceneTreeSupport.EYE_WIDTH + EYE_GAP;
    }

    /** A leaf is visible when its object is; a folder when at least one of its objects is. */
    private static boolean isVisible(DefaultMutableTreeNode node) {
        Item item = itemOf(node);
        if (item == null) {
            return true;
        }
        if (!item.isFolder()) {
            return item.toggle.isVisible();
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            DefaultMutableTreeNode child = (DefaultMutableTreeNode) node.getChildAt(i);
            if (itemOf(child) != null && isVisible(child)) {
                return true;
            }
        }
        return false;
    }

    private static void setVisible(DefaultMutableTreeNode node, boolean visible) {
        Item item = itemOf(node);
        if (item == null) {
            return;
        }
        if (!item.isFolder()) {
            item.toggle.setVisible(visible);
            return;
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            setVisible((DefaultMutableTreeNode) node.getChildAt(i), visible);
        }
    }

    private void toggle(DefaultMutableTreeNode node) {
        if (itemOf(node) == null) {
            return;
        }
        setVisible(node, !isVisible(node));
        tree.repaint();
    }

    /** Cell renderer: eye icon followed by the usual label. */
    private final class Renderer extends DefaultTreeCellRenderer {

        private final JPanel panel = new JPanel(new BorderLayout(EYE_GAP, 0));
        private final JLabel eye = new JLabel();
        private final Icon eyeOpen = new SceneTreeSupport.EyeIcon(true);
        private final Icon eyeClosed = new SceneTreeSupport.EyeIcon(false);

        Renderer() {
            panel.setOpaque(false);
            eye.setOpaque(false);
            panel.add(eye, BorderLayout.WEST);
            setLeafIcon(null);//no icons before the names: the eye is enough
            setOpenIcon(null);
            setClosedIcon(null);
        }

        @Override
        public Component getTreeCellRendererComponent(JTree t, Object value, boolean sel,
                boolean expanded, boolean leaf, int row, boolean hasFocus) {
            Component label = super.getTreeCellRendererComponent(t, value, sel, expanded, leaf, row, hasFocus);
            if (!(value instanceof DefaultMutableTreeNode) || itemOf((DefaultMutableTreeNode) value) == null) {
                return label;
            }
            boolean visible = EyeTree.isVisible((DefaultMutableTreeNode) value);
            eye.setIcon(visible ? eyeOpen : eyeClosed);
            if (!sel) {
                setForeground(visible ? t.getForeground() : Color.GRAY);
            }
            panel.remove(label);
            panel.add(label, BorderLayout.CENTER);
            return panel;
        }
    }
}
