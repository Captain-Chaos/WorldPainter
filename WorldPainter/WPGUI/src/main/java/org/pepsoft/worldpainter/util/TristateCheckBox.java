package org.pepsoft.worldpainter.util;

import javax.swing.ButtonModel;
import javax.swing.Icon;

/**
 * A {@link javax.swing.JCheckBox} that supports a third, <em>mixed</em> state in
 * addition to the usual selected and unselected states.
 *
 * <p>The mixed state is typically used to represent a group of options of which only
 * some are selected (for example a parent node whose children are partially checked).
 * The state is one of {@link #STATE_UNSELECTED}, {@link #STATE_SELECTED} or
 * {@link #STATE_MIXED}.
 *
 * <p>All state handling is delegated to a {@link TristateButtonModel}. This class
 * therefore requires that the button's model is a {@code TristateButtonModel}; if
 * it is not (for example because the model was replaced or the UI delegate did not
 * install one), the accessor methods throw a {@link ClassCastException}.
 *
 * <p>Like any Swing component, instances must only be accessed from the Event Dispatch
 * Thread.
 */
public final class TristateCheckBox extends javax.swing.JCheckBox {

    /**
     * Creates a new tri-state check box with no text and no icon.
     */
    public TristateCheckBox() {
        // Do nothing
    }

    /**
     * Creates a new tri-state check box with the specified text.
     *
     * @param text The text of the check box.
     */
    public TristateCheckBox(String text) {
        super(text);
    }

    /**
     * Creates a new tri-state check box with the specified text and icon.
     *
     * @param text The text of the check box.
     * @param icon The icon of the check box.
     */
    public TristateCheckBox(String text, Icon icon) {
        super(text, icon);
    }

    /**
     * Returns the button model of this check box, which is expected to be a
     * {@link TristateButtonModel}.
     *
     * @return The button model.
     */
    @Override
    public ButtonModel getModel() {
        return super.getModel();
    }

    /**
     * Enables or disables tri-state mode on the underlying model. The exact effect
     * (for example whether clicking cycles through the mixed state) is defined by
     * {@link TristateButtonModel}.
     *
     * @param tristateMode {@code true} to enable tri-state mode, {@code false} to
     *                     disable it.
     */
    public void setTristateMode(boolean tristateMode) {
        ((TristateButtonModel) getModel()).setTristateMode(tristateMode);
    }

    /**
     * Returns whether tri-state mode is enabled on the underlying model.
     *
     * @return {@code true} if tri-state mode is enabled.
     */
    public boolean isTristateMode() {
        return ((TristateButtonModel) getModel()).isTristateMode();
    }

    /**
     * Sets the state of the check box.
     *
     * @param state One of {@link #STATE_UNSELECTED}, {@link #STATE_SELECTED} or
     *              {@link #STATE_MIXED}.
     */
    public void setState(int state) {
        ((TristateButtonModel) getModel()).setState(state);
    }

    /**
     * Returns the current state of the check box.
     *
     * @return One of {@link #STATE_UNSELECTED}, {@link #STATE_SELECTED} or
     *         {@link #STATE_MIXED}.
     */
    public int getState() {
        return ((TristateButtonModel) getModel()).getState();
    }

    /**
     * Returns whether the check box is currently in the mixed state.
     *
     * @return {@code true} if the state is {@link #STATE_MIXED}.
     */
    public boolean isMixed() {
        return ((TristateButtonModel) getModel()).isMixed();
    }

    /**
     * Sets or clears the mixed state. Clearing it sets the state to
     * {@link #STATE_UNSELECTED}, not to the state the check box had before it became
     * mixed.
     *
     * @param mixed {@code true} to set the state to {@link #STATE_MIXED},
     *              {@code false} to set it to {@link #STATE_UNSELECTED}.
     */
    public void setMixed(boolean mixed) {
        if (mixed) {
            setState(STATE_MIXED);
        } else {
            setState(STATE_UNSELECTED);
        }
    }

    /** The state of a check box that is not selected. */
    public static final int STATE_UNSELECTED = 0;

    /** The state of a check box that is selected. */
    public static final int STATE_SELECTED = 1;

    /** The state of a check box that is partially selected. */
    public static final int STATE_MIXED = 2;
}