package org.pepsoft.worldpainter;

import javax.swing.*;
import javax.swing.tree.TreeCellRenderer;
import java.awt.*;

/**
 * A {@link TreeCellRenderer} that decorates the cells of another renderer with a
 * check box displayed to the left of the original cell content.
 *
 * <p>This class wraps an existing renderer (the <em>actual renderer</em>), which is
 * still responsible for rendering the icon, text and selection appearance of each
 * node. The wrapper adds a {@link JCheckBox} in front of it, so that the tree looks
 * like a checklist without having to replace the original rendering logic.
 *
 * <p>The check box is purely visual: its state is not stored anywhere but is derived
 * from the tree's selection each time a cell is rendered. A node's check box is
 * checked if and only if its path is currently selected in the tree. Clicking on the
 * check box does not toggle anything by itself, since the renderer component is only
 * used to paint the cell; selection changes must be made through the tree (for
 * example by clicking on the row, or by configuring a multiple selection mode on the
 * {@link JTree}).
 *
 * <p>Both the wrapper panel and the check box are non-opaque, so the tree's background
 * (and the background painted by the actual renderer) shows through.
 *
 * <p>A single instance is shared by all the cells of the tree, as is usual for Swing
 * renderers, and it is reconfigured on every call to
 * {@link #getTreeCellRendererComponent}. It must only be used from the Event Dispatch
 * Thread.
 */
public class CheckBoxTreeCellRenderer extends JPanel implements TreeCellRenderer {

    /**
     * Creates a new renderer that adds a check box to the cells rendered by the
     * specified renderer.
     *
     * @param actualRenderer The renderer to wrap, which paints the content of each
     *                       cell next to the check box. Typically the tree's current
     *                       renderer, such as a {@link javax.swing.tree.DefaultTreeCellRenderer}.
     *                       Must not be {@code null}.
     */
    public CheckBoxTreeCellRenderer(TreeCellRenderer actualRenderer) {
        super(new BorderLayout(4, 0));
        this.actualRenderer = actualRenderer;

        setOpaque(false);
        checkBox.setOpaque(false);

        add(checkBox, BorderLayout.WEST);
    }

    /**
     * Returns this renderer, configured for the specified cell.
     *
     * <p>The wrapped renderer is first asked to configure its own component for the
     * cell. That component is then placed in the centre of this panel, next to the
     * check box. The check box is checked if the path of the given row is currently
     * selected in the tree.
     *
     * @param tree     The tree being rendered.
     * @param value    The node value to render.
     * @param selected Whether the cell is selected.
     * @param expanded Whether the node is expanded.
     * @param leaf     Whether the node is a leaf.
     * @param row      The row index of the cell.
     * @param hasFocus Whether the cell has the focus.
     * @return This panel, containing the check box and the component of the wrapped
     *         renderer.
     */
    @Override
    public Component getTreeCellRendererComponent(
            JTree tree,
            Object value,
            boolean selected,
            boolean expanded,
            boolean leaf,
            int row,
            boolean hasFocus) {

        Component renderer = actualRenderer.getTreeCellRendererComponent(
                tree, value, selected, expanded, leaf, row, hasFocus);

        removeAll();

        checkBox.setSelected(tree.isPathSelected(tree.getPathForRow(row)));

        add(checkBox, BorderLayout.WEST);
        add(renderer, BorderLayout.CENTER);

        return this;
    }

    /** The check box displayed in front of each cell. */
    private final JCheckBox checkBox = new JCheckBox();

    /** The renderer that paints the actual content of the cell. */
    private final TreeCellRenderer actualRenderer;

}
