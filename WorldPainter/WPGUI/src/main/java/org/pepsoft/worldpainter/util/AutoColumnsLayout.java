package org.pepsoft.worldpainter.util;

import javax.swing.*;
import java.awt.*;

/**
 * A {@link LayoutManager} that arranges its components in a grid whose number of
 * columns adapts automatically to the available width of the container.
 *
 * <p>All cells have the same size, which is the largest preferred width and the
 * largest preferred height among the container's components. The number of columns
 * is the maximum number of cells that fit in the container's current width
 * (taking the insets and the horizontal gap into account), and is never less than one.
 * Components are laid out row by row, from left to right and from top to bottom.
 *
 * <p>This layout is intended for panels of uniformly sized buttons (such as tool or
 * brush palettes) placed in a dockable panel that can be resized by the user.
 * To get the expected behaviour:
 * <ul>
 *   <li>The container must receive the full width of its parent, for example by
 *       placing it in {@link BorderLayout#NORTH} of a {@link BorderLayout} panel.</li>
 *   <li>If the container is shown in a {@link JScrollPane}, its view should track
 *       the viewport width (see {@link Scrollable#getScrollableTracksViewportWidth()}),
 *       otherwise it will never see the real visible width.</li>
 * </ul>
 *
 * <p>The preferred width is deliberately that of a single column, so that the
 * enclosing dock can be shrunk freely. The preferred height, however, is computed
 * from the number of columns that fit in the current width, so it grows as the
 * container becomes narrower. Whenever the number of columns changes, the layout
 * requests a revalidation of the container so that its parents re-query the
 * preferred height.
 *
 * <p>Instances of this class are not thread-safe and must only be used from the
 * Event Dispatch Thread, like any other Swing layout manager. A layout instance
 * keeps state and must not be shared between several containers.
 */
public class AutoColumnsLayout implements LayoutManager {

    /**
     * Creates a new layout with the specified gaps between cells.
     *
     * @param hgap The horizontal gap, in pixels, between two adjacent cells.
     * @param vgap The vertical gap, in pixels, between two adjacent rows.
     */
    public AutoColumnsLayout(int hgap, int vgap) {
        this.hgap = hgap;
        this.vgap = vgap;
    }

    /**
     * Returns the minimum size of the container, which is the same as its
     * {@linkplain #preferredLayoutSize(Container) preferred size}.
     *
     * @param parent The container to lay out.
     * @return The minimum size of the container.
     */
    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return preferredLayoutSize(parent);
    }

    /** Not used: this layout does not support per-component constraints. */
    @Override public void addLayoutComponent(String name, Component comp) {}

    /** Not used: this layout keeps no per-component state. */
    @Override public void removeLayoutComponent(Component comp) {}

    /**
     * Lays out the components of the container in a grid with uniform cells.
     *
     * <p>If the number of columns differs from the previous pass, the container is
     * revalidated afterwards (asynchronously), because its preferred height depends
     * on the number of columns.
     *
     * @param parent The container to lay out.
     */
    @Override
    public void layoutContainer(Container parent) {
        Insets in = parent.getInsets();
        Dimension cell = cellSize(parent);
        int cols = columns(parent, cell.width);

        int i = 0;
        for (Component c : parent.getComponents()) {
            int x = in.left + (i % cols) * (cell.width + hgap);
            int y = in.top + (i / cols) * (cell.height + vgap);
            c.setBounds(x, y, cell.width, cell.height);
            i++;
        }

        // The preferred height depends on the number of columns: if this has changed,
        // request the size from the parents again (after this layout pass)
        if (cols != lastCols) {
            lastCols = cols;
            SwingUtilities.invokeLater(parent::revalidate);
        }
    }

    /**
     * Returns the preferred size of the container.
     *
     * <p>The width is that of a single column, so that the enclosing component can
     * shrink. The height is computed for the number of columns that fit in the
     * container's current width.
     *
     * @param parent The container to lay out.
     * @return The preferred size of the container, including its insets.
     */
    @Override
    public Dimension preferredLayoutSize(Container parent) {
        Insets in = parent.getInsets();
        Dimension cell = cellSize(parent);
        int cols = columns(parent, cell.width);
        int n = parent.getComponentCount();
        int rows = Math.max(1, (n + cols - 1) / cols);
        return new Dimension(
                in.left + in.right + cell.width,   // width: a single column; the dock can shrink
                in.top + in.bottom + rows * cell.height + (rows - 1) * vgap);
    }

    /** The number of columns used by the previous layout pass, or {@code -1} if none yet. */
    private int lastCols = -1;
    private final int hgap, vgap;

    /**
     * Computes the size of a cell: the largest preferred width and the largest
     * preferred height among all the components of the container.
     *
     * @param parent The container being laid out.
     * @return The uniform cell size, or {@code 0x0} if the container is empty.
     */
    private Dimension cellSize(Container parent) {
        int w = 0, h = 0;
        for (Component c : parent.getComponents()) {
            Dimension d = c.getPreferredSize();
            w = Math.max(w, d.width);
            h = Math.max(h, d.height);
        }
        return new Dimension(w, h);
    }

    /**
     * Computes how many columns fit in the container's current width.
     *
     * @param parent The container being laid out.
     * @param cellW  The width of a single cell, in pixels.
     * @return The number of columns, at least {@code 1}. Returns {@code 1} when the
     *         container has no usable width yet (for example before its first layout)
     *         or when the cell width is not positive.
     */
    private int columns(Container parent, int cellW) {
        Insets in = parent.getInsets();
        int available = parent.getWidth() - in.left - in.right;
        if (available <= 0 || cellW <= 0) return 1;
        return Math.max(1, (available + hgap) / (cellW + hgap));
    }
}