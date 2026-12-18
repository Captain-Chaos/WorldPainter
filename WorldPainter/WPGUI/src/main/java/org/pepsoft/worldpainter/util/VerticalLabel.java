package org.pepsoft.worldpainter.util;

import javax.swing.*;
import java.awt.*;

/**
 * A {@link JLabel} that displays its text rotated by 90 degrees, so that it reads
 * vertically instead of horizontally.
 *
 * <p>The text can be rotated counter-clockwise (reading from bottom to top, the
 * default) or clockwise (reading from top to bottom). This is useful in narrow
 * columns, such as headers above a column of check boxes or the tabs of a
 * side-placed tabbed pane.
 *
 * <p>The label overrides {@link #getPreferredSize()} so that its width and height are
 * swapped relative to those of a normal label, and it paints the text itself in the
 * rotated coordinate space. Consequently, only the text, the font and the foreground
 * colour are rendered: the icon, the horizontal and vertical alignment and the
 * text position properties of {@link JLabel} are ignored in vertical mode. The text is
 * always centred in both directions. HTML text is not supported in vertical mode,
 * since it is drawn as a plain string.
 *
 * <p>When the orientation is {@link SwingConstants#HORIZONTAL}, this class behaves
 * exactly like a regular {@link JLabel}.
 *
 * <p>Like any Swing component, instances must only be accessed from the Event Dispatch
 * Thread.
 */
public class VerticalLabel extends JLabel {

    /**
     * Creates a new vertical label with the specified text. The text is rotated
     * counter-clockwise by default.
     *
     * @param text The text to display.
     */
    public VerticalLabel(String text) {
        super(text);
    }

    /**
     * Returns the preferred size of the label. In vertical mode the width and height
     * of the size computed by {@link JLabel} are swapped, so the label is tall and
     * narrow.
     *
     * @return The preferred size of the label.
     */
    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();

        if (orientation == SwingConstants.VERTICAL) {
            return new Dimension(size.height, size.width);
        }

        return size;
    }

    /**
     * Sets the orientation of the text and triggers a revalidation and repaint.
     *
     * @param orientation {@link SwingConstants#VERTICAL} to draw the text rotated, or
     *                    {@link SwingConstants#HORIZONTAL} to draw it normally.
     */
    public void setOrientation(int orientation) {
        this.orientation = orientation;
        revalidate();
        repaint();
    }

    /**
     * Returns the current orientation of the text.
     *
     * @return {@link SwingConstants#VERTICAL} or {@link SwingConstants#HORIZONTAL}.
     */
    public int getOrientation() {
        return orientation;
    }

    /**
     * Sets the direction in which the text is rotated in vertical mode, and
     * triggers a revalidation and repaint.
     *
     * @param clockwise {@code true} to rotate the text clockwise (reading from top to
     *                  bottom), {@code false} to rotate it counter-clockwise (reading
     *                  from bottom to top).
     */
    public void setClockwise(boolean clockwise) {
        this.clockwise = clockwise;
        revalidate();
        repaint();
    }

    /**
     * Returns whether the text is rotated clockwise in vertical mode.
     *
     * @return {@code true} if clockwise, {@code false} if counter-clockwise.
     */
    public boolean isClockwise() {
        return clockwise;
    }

    /**
     * Paints the label. In horizontal mode, painting is delegated to {@link JLabel}.
     * In vertical mode, the text is drawn manually, centred, in a coordinate space
     * rotated by 90 degrees; the icon and the background are not painted.
     *
     * @param g The graphics context to paint on.
     */
    @Override
    protected void paintComponent(Graphics g) {
        if (orientation == SwingConstants.HORIZONTAL) {
            super.paintComponent(g);
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(getFont());
        g2.setColor(isEnabled() ? getForeground() : UIManager.getColor("Label.disabledForeground"));

        // Drawing area after rotation: width = component height, and vice versa
        int w = getHeight();
        int h = getWidth();

        if (clockwise) {
            g2.translate(getWidth(), 0);
            g2.rotate(Math.PI / 2);
        } else {
            g2.translate(0, getHeight());
            g2.rotate(-Math.PI / 2);
        }

        FontMetrics fm = g2.getFontMetrics();
        String text = getText();
        int x = (w - fm.stringWidth(text)) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, x, y);

        g2.dispose();
    }

    /** The current orientation: {@link SwingConstants#VERTICAL} or {@link SwingConstants#HORIZONTAL}. */
    private int orientation = SwingConstants.VERTICAL;

    /** Whether the text is rotated clockwise ({@code true}) or counter-clockwise ({@code false}). */
    private boolean clockwise = false;

}