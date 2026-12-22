package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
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
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

/**
 * Turns a JTree into a ParaView-like "pipeline browser" of the 3D scene:
 * every object has an open eye when it is visible and a closed eye when it is
 * hidden. Clicking the eye (or pressing the space bar on the selected row)
 * toggles the visibility.
 */
class SceneTreeSupport {

    /** What the tree needs from the 3D window. */
    interface Host {

        boolean isBoundVisible();

        void setBoundVisible(boolean visible);

        boolean isAxisVisible();

        void setAxisVisible(boolean visible);

        boolean isCoordAxesVisible();

        void setCoordAxesVisible(boolean visible);

        boolean isBlocksVisible();

        void setBlocksVisible(boolean visible);

        int getSurfaceCount();

        String getSurfaceName(int index);

        boolean isSurfaceVisible(int index);

        void setSurfaceVisible(int index, boolean visible);

        int getRockTypeCount();

        String getRockTypeName(int index);

        boolean isRockTypeVisible(int index);

        void setRockTypeVisible(int index, boolean visible);

        int getPathFileCount();

        String getPathFileName(int index);

        boolean isPathFileVisible(int index);

        void setPathFileVisible(int index, boolean visible);

        boolean isPathLinesVisible();

        void setPathLinesVisible(boolean visible);

        boolean isPathVectorsVisible();

        void setPathVectorsVisible(boolean visible);

        int getIsoCount();

        String getIsoName(int index);

        boolean isIsoVisible(int index);

        void setIsoVisible(int index, boolean visible);

        boolean isIsoFolderVisible();

        /** Color and opacity of an isosurface (index) or of all of them (-1): the window to edit them. */
        void editIso(int index);

        void setIsoFolderVisible(boolean visible);

        int getSliceCount();

        String getSliceName(int index);

        boolean isSliceVisible(int index);

        void setSliceVisible(int index, boolean visible);

        boolean isSliceFolderVisible();

        void setSliceFolderVisible(boolean visible);

        /** Window to define a new plane (index -1) or to edit the plane index. */
        void editSlice(int index);

        void removeSlice(int index);

        double getSliceOpacity(int index);

        void setSliceOpacity(int index, double opacity);

        boolean isPolylineVisible(int index);

        void setPolylineVisible(int index, boolean visible);
    }

    /** Right button menu of the slice planes (the folder: new plane; a plane: edit, opacity, remove). */
    private void slicePopup(MouseEvent e, Item item) {
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        final int index = item.kind == SLICE ? item.index : -1;
        if (index < 0) {
            javax.swing.JMenuItem add = new javax.swing.JMenuItem("Add plane...");
            add.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(ActionEvent ev) {
                    host.editSlice(-1);
                }
            });
            menu.add(add);
        } else {
            javax.swing.JMenuItem edit = new javax.swing.JMenuItem("Edit plane...");
            edit.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(ActionEvent ev) {
                    host.editSlice(index);
                }
            });
            menu.add(edit);
            menu.addSeparator();
            String[] names = {"Opaque", "Semi-transparent (50 %)", "Transparent (20 %)"};
            final double[] values = {1.0, 0.5, 0.2};
            for (int k = 0; k < names.length; k++) {
                final double v = values[k];
                javax.swing.JCheckBoxMenuItem m = new javax.swing.JCheckBoxMenuItem(names[k], Math.abs(host.getSliceOpacity(index) - v) < 0.01);
                m.addActionListener(new java.awt.event.ActionListener() {
                    public void actionPerformed(ActionEvent ev) {
                        host.setSliceOpacity(index, v);
                    }
                });
                menu.add(m);
            }
            menu.addSeparator();
            javax.swing.JMenuItem remove = new javax.swing.JMenuItem("Remove plane");
            remove.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(ActionEvent ev) {
                    host.removeSlice(index);
                }
            });
            menu.add(remove);
        }
        menu.show(tree, e.getX(), e.getY());
    }

    private static final int ROOT = 0, BOUND = 1, AXES = 2, BLOCKS = 3,
            SURF_FOLDER = 4, SURF = 5, POLY_FOLDER = 6, POLY = 7, COORD_AXES = 8,
            PATH_FOLDER = 9, PATH = 10, ROCK = 11, PATH_VECTORS = 12, ISO_FOLDER = 13, ISO = 14, SLICE_FOLDER = 15, SLICE = 16;

    /** User object of every tree node. */
    private static final class Item {

        final int kind;
        final int index;
        final String label;

        Item(int kind, int index, String label) {
            this.kind = kind;
            this.index = index;
            this.label = label;
        }

        boolean isFolder() {
            return kind == SURF_FOLDER || kind == POLY_FOLDER;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final JTree tree;
    private final Host host;
    static final int EYE_WIDTH = 16;
    private static final int EYE_GAP = 4;

    SceneTreeSupport(JTree tree, Host host) {
        this.tree = tree;
        this.host = host;
        tree.setRootVisible(true);
        tree.setShowsRootHandles(true);
        tree.setToggleClickCount(2);
        tree.setRowHeight(22);
        tree.setPreferredSize(null);
        tree.setMaximumSize(null);
        tree.setCellRenderer(new Renderer());
        ToolTipManager.sharedInstance().registerComponent(tree);
        tree.setToolTipText("Objects of the 3D scene. Click the eye to show or hide an object.");
        tree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }
                Item item = itemAt(e);
                if (item != null && isOnEye(e, item)) {
                    toggle(item);
                }
            }
        });
        tree.addMouseListener(new MouseAdapter() {//right button: edit the isosurfaces
            @Override
            public void mousePressed(MouseEvent e) {
                popup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                popup(e);
            }

            private void popup(MouseEvent e) {
                if (!e.isPopupTrigger()) {
                    return;
                }
                TreePath path = tree.getPathForLocation(e.getX(), e.getY());
                Item item = itemAt(e);
                if (path == null || item == null || (item.kind != ISO && item.kind != ISO_FOLDER && item.kind != SLICE && item.kind != SLICE_FOLDER)) {
                    return;
                }
                tree.setSelectionPath(path);
                if (item.kind == SLICE || item.kind == SLICE_FOLDER) {
                    slicePopup(e, item);
                    return;
                }
                final int index = item.kind == ISO ? item.index : -1;
                javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
                javax.swing.JMenuItem edit = new javax.swing.JMenuItem(index < 0 ? "Edit all the isosurfaces..." : "Edit isosurface...");
                edit.addActionListener(new java.awt.event.ActionListener() {
                    public void actionPerformed(ActionEvent ev) {
                        host.editIso(index);
                    }
                });
                menu.add(edit);
                menu.show(tree, e.getX(), e.getY());
            }
        });
        tree.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Item item = itemAt(e);
                if (item == null) {
                    tree.setToolTipText("Objects of the 3D scene. Click the eye to show or hide an object.");
                } else if (isOnEye(e, item)) {
                    tree.setToolTipText((isItemVisible(item) ? "Hide " : "Show ") + item.label);
                } else if (item.kind == ROOT) {
                    tree.setToolTipText("The 3D scene");
                } else {
                    tree.setToolTipText(item.label + ": click the eye to " + (isItemVisible(item) ? "hide" : "show") + " it");
                }
            }
        });
        tree.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "toggleEye");
        tree.getActionMap().put("toggleEye", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                TreePath path = tree.getSelectionPath();
                if (path != null && path.getLastPathComponent() instanceof DefaultMutableTreeNode) {
                    Object o = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
                    if (o instanceof Item) {
                        toggle((Item) o);
                    }
                }
            }
        });
        rebuild();
    }

    /** Rebuilds the nodes (e.g. after surfaces have been added or removed). */
    final void rebuild() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(new Item(ROOT, 0, "3D Scene"));
        root.add(new DefaultMutableTreeNode(new Item(BOUND, 0, "Bound")));
        root.add(new DefaultMutableTreeNode(new Item(AXES, 0, "Axes")));
        root.add(new DefaultMutableTreeNode(new Item(COORD_AXES, 0, "Axes with coordinates")));
        DefaultMutableTreeNode blocks = new DefaultMutableTreeNode(new Item(BLOCKS, 0, "Blocks"));
        for (int i = 0; i < host.getRockTypeCount(); i++) {
            blocks.add(new DefaultMutableTreeNode(new Item(ROCK, i, rockName(i))));
        }
        root.add(blocks);
        int np = host.getPathFileCount();
        if (np > 0) {
            DefaultMutableTreeNode paths = new DefaultMutableTreeNode(new Item(PATH_FOLDER, 0, "Pathlines"));
            for (int i = 0; i < np; i++) {
                String pn = host.getPathFileName(i);
                paths.add(new DefaultMutableTreeNode(new Item(PATH, i, (pn == null || pn.trim().isEmpty()) ? "Pathlines " + (i + 1) : pn)));
            }
            paths.add(new DefaultMutableTreeNode(new Item(PATH_VECTORS, 0, "Vectors")));
            root.add(paths);
        }
        int ns = host.getSliceCount();
        if (ns > 0) {
            DefaultMutableTreeNode slices = new DefaultMutableTreeNode(new Item(SLICE_FOLDER, 0, "Slice planes"));
            for (int i = 0; i < ns; i++) {
                slices.add(new DefaultMutableTreeNode(new Item(SLICE, i, host.getSliceName(i))));
            }
            root.add(slices);
        }
        int ni = host.getIsoCount();
        if (ni > 0) {
            DefaultMutableTreeNode isos = new DefaultMutableTreeNode(new Item(ISO_FOLDER, 0, "Isosurfaces"));
            for (int i = 0; i < ni; i++) {
                isos.add(new DefaultMutableTreeNode(new Item(ISO, i, host.getIsoName(i))));
            }
            root.add(isos);
        }
        int n = host.getSurfaceCount();
        if (n > 0) {
            DefaultMutableTreeNode surfaces = new DefaultMutableTreeNode(new Item(SURF_FOLDER, 0, "Surfaces"));
            DefaultMutableTreeNode lines = new DefaultMutableTreeNode(new Item(POLY_FOLDER, 0, "Polylines"));
            for (int i = 0; i < n; i++) {
                String name = displayName(i);
                surfaces.add(new DefaultMutableTreeNode(new Item(SURF, i, name)));
                lines.add(new DefaultMutableTreeNode(new Item(POLY, i, name)));
            }
            root.add(surfaces);
            root.add(lines);
        }
        tree.setModel(new DefaultTreeModel(root));
        for (int row = 0; row < tree.getRowCount(); row++) {
            tree.expandRow(row);
        }
    }

    /** Redraws the eyes (call it when a visibility changed elsewhere). */
    void refresh() {
        tree.repaint();
    }

    private String rockName(int i) {
        String name = host.getRockTypeName(i);
        return (name == null || name.trim().isEmpty()) ? "Rock type " + (i + 1) : name;
    }

    private String displayName(int i) {
        String name = host.getSurfaceName(i);
        if (name != null) {
            name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1);
        }
        if (name == null || name.trim().isEmpty()) {
            name = "Surface " + (i + 1);
        }
        return name;
    }

    private Item itemAt(MouseEvent e) {
        TreePath path = tree.getPathForLocation(e.getX(), e.getY());
        if (path == null || !(path.getLastPathComponent() instanceof DefaultMutableTreeNode)) {
            return null;
        }
        Object o = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
        return (o instanceof Item) ? (Item) o : null;
    }

    private boolean isOnEye(MouseEvent e, Item item) {
        if (item.kind == ROOT) {
            return false;
        }
        TreePath path = tree.getPathForLocation(e.getX(), e.getY());
        if (path == null) {
            return false;
        }
        Rectangle r = tree.getPathBounds(path);
        return r != null && e.getX() - r.x < EYE_WIDTH + EYE_GAP;
    }

    private boolean isItemVisible(Item item) {
        switch (item.kind) {
            case BOUND:
                return host.isBoundVisible();
            case AXES:
                return host.isAxisVisible();
            case COORD_AXES:
                return host.isCoordAxesVisible();
            case BLOCKS:
                return host.isBlocksVisible();
            case ROCK:
                return host.isRockTypeVisible(item.index);
            case PATH_FOLDER:
                return host.isPathLinesVisible();
            case SLICE_FOLDER:
                return host.isSliceFolderVisible();
            case SLICE:
                return host.isSliceFolderVisible() && host.isSliceVisible(item.index);
            case ISO_FOLDER:
                return host.isIsoFolderVisible();
            case ISO:
                return host.isIsoFolderVisible() && host.isIsoVisible(item.index);
            case PATH:
                return host.isPathLinesVisible() && host.isPathFileVisible(item.index);
            case PATH_VECTORS:
                return host.isPathLinesVisible() && host.isPathVectorsVisible();
            case SURF:
                return host.isSurfaceVisible(item.index);
            case POLY:
                return host.isPolylineVisible(item.index);
            case SURF_FOLDER:
                for (int i = 0; i < host.getSurfaceCount(); i++) {
                    if (host.isSurfaceVisible(i)) {
                        return true;
                    }
                }
                return false;
            case POLY_FOLDER:
                for (int i = 0; i < host.getSurfaceCount(); i++) {
                    if (host.isPolylineVisible(i)) {
                        return true;
                    }
                }
                return false;
            default:
                return true;
        }
    }

    private void setVisible(Item item, boolean visible) {
        switch (item.kind) {
            case BOUND:
                host.setBoundVisible(visible);
                break;
            case AXES:
                host.setAxisVisible(visible);
                break;
            case COORD_AXES:
                host.setCoordAxesVisible(visible);
                break;
            case BLOCKS:
                host.setBlocksVisible(visible);
                break;
            case ROCK:
                host.setRockTypeVisible(item.index, visible);
                break;
            case SLICE_FOLDER:
                host.setSliceFolderVisible(visible);
                if (visible) {
                    for (int i = 0; i < host.getSliceCount(); i++) {
                        host.setSliceVisible(i, true);
                    }
                }
                break;
            case SLICE:
                if (visible && !host.isSliceFolderVisible()) {
                    host.setSliceFolderVisible(true);
                }
                host.setSliceVisible(item.index, visible);
                break;
            case ISO_FOLDER:
                host.setIsoFolderVisible(visible);
                if (visible) {
                    for (int i = 0; i < host.getIsoCount(); i++) {
                        host.setIsoVisible(i, true);
                    }
                }
                break;
            case ISO:
                if (visible && !host.isIsoFolderVisible()) {
                    host.setIsoFolderVisible(true);
                }
                host.setIsoVisible(item.index, visible);
                break;
            case PATH_FOLDER:
                host.setPathLinesVisible(visible);
                if (visible) {
                    for (int i = 0; i < host.getPathFileCount(); i++) {
                        host.setPathFileVisible(i, true);
                    }
                }
                break;
            case PATH_VECTORS:
                if (visible && !host.isPathLinesVisible()) {
                    host.setPathLinesVisible(true);
                }
                host.setPathVectorsVisible(visible);
                break;
            case PATH:
                if (visible && !host.isPathLinesVisible()) {
                    host.setPathLinesVisible(true);
                }
                host.setPathFileVisible(item.index, visible);
                break;
            case SURF:
                host.setSurfaceVisible(item.index, visible);
                break;
            case POLY:
                host.setPolylineVisible(item.index, visible);
                break;
            case SURF_FOLDER:
                for (int i = 0; i < host.getSurfaceCount(); i++) {
                    host.setSurfaceVisible(i, visible);
                }
                break;
            case POLY_FOLDER:
                for (int i = 0; i < host.getSurfaceCount(); i++) {
                    host.setPolylineVisible(i, visible);
                }
                break;
            default:
                break;
        }
    }

    private void toggle(Item item) {
        if (item.kind == ROOT) {
            return;
        }
        setVisible(item, !isItemVisible(item));
        tree.repaint();
    }

    /** Cell renderer: eye icon followed by the usual label. */
    private final class Renderer extends DefaultTreeCellRenderer {

        private final JPanel panel = new JPanel(new BorderLayout(EYE_GAP, 0));
        private final JLabel eye = new JLabel();
        private final Icon eyeOpen = new EyeIcon(true);
        private final Icon eyeClosed = new EyeIcon(false);

        Renderer() {
            panel.setOpaque(false);
            eye.setOpaque(false);
            panel.add(eye, BorderLayout.WEST);
            setLeafIcon(null);
            setOpenIcon(null);
            setClosedIcon(null);
        }

        @Override
        public Component getTreeCellRendererComponent(JTree t, Object value, boolean sel,
                boolean expanded, boolean leaf, int row, boolean hasFocus) {
            Component label = super.getTreeCellRendererComponent(t, value, sel, expanded, leaf, row, hasFocus);
            Object o = (value instanceof DefaultMutableTreeNode) ? ((DefaultMutableTreeNode) value).getUserObject() : null;
            if (!(o instanceof Item) || ((Item) o).kind == ROOT) {
                return label;
            }
            Item item = (Item) o;
            boolean visible = isItemVisible(item);
            eye.setIcon(visible ? eyeOpen : eyeClosed);
            if (!sel) {
                setForeground(visible ? t.getForeground() : Color.GRAY);
            }
            panel.remove(label);
            panel.add(label, BorderLayout.CENTER);
            return panel;
        }
    }

    /** Eye drawn with Java2D, so no image files are needed. */
    static final class EyeIcon implements Icon {

        private final boolean open;

        EyeIcon(boolean open) {
            this.open = open;
        }

        @Override
        public int getIconWidth() {
            return EYE_WIDTH;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setStroke(new java.awt.BasicStroke(1.4f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                if (open) {
                    g2.setColor(new Color(40, 90, 150));
                    Path2D eye = new Path2D.Float();
                    eye.moveTo(1, 8);
                    eye.quadTo(8, -1, 15, 8);
                    eye.quadTo(8, 17, 1, 8);
                    g2.draw(eye);
                    g2.fill(new Ellipse2D.Float(5.5f, 5.5f, 5f, 5f));
                } else {
                    g2.setColor(new Color(150, 150, 150));
                    Path2D lid = new Path2D.Float();
                    lid.moveTo(1, 5);
                    lid.quadTo(8, 13, 15, 5);
                    g2.draw(lid);
                    g2.drawLine(4, 9, 3, 12);
                    g2.drawLine(8, 10, 8, 14);
                    g2.drawLine(12, 9, 13, 12);
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
