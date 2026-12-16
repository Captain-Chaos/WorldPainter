
package org.pepsoft.worldpainter.util;

import javax.swing.JToggleButton;

/**
 * A {@link JToggleButton.ToggleButtonModel} that supports a third, <em>mixed</em>
 * state in addition to selected and unselected.
 *
 * <p>The state is one of {@link TristateCheckBox#STATE_UNSELECTED},
 * {@link TristateCheckBox#STATE_SELECTED} or {@link TristateCheckBox#STATE_MIXED}.
 * The mixed state is stored in a separate flag: while it is set, the model reports
 * itself as not selected ({@link #isSelected()} returns {@code false}), and
 * {@link #getState()} returns {@code STATE_MIXED}.
 *
 * <p>When tri-state mode is enabled (the default), the cycle computed by
 * {@link #getNextState(int)} is unselected, selected, mixed, unselected. When it is
 * disabled, the model behaves like a normal two-state toggle model, and any mixed state
 * is cleared.
 *
 * <p>Like any Swing model, instances must only be accessed from the Event Dispatch
 * Thread.
 */
public class TristateButtonModel extends JToggleButton.ToggleButtonModel {

    /**
     * Enables or disables tri-state mode. Disabling it while the model is in the mixed
     * state resets the state to {@link TristateCheckBox#STATE_UNSELECTED}.
     *
     * @param tristateMode {@code true} to allow the mixed state in the state cycle,
     *                     {@code false} for a plain two-state toggle.
     */
    public void setTristateMode(boolean tristateMode) {
        this.tristateMode = tristateMode;

        if (!tristateMode && isMixed()) {
            setState(TristateCheckBox.STATE_UNSELECTED);
        }
    }

    /**
     * Returns whether tri-state mode is enabled.
     *
     * @return {@code true} if the mixed state takes part in the state cycle.
     */
    public boolean isTristateMode() {
        return tristateMode;
    }

    /**
     * Computes the state that follows the specified current state when the user
     * toggles the button.
     *
     * <p>In tri-state mode the cycle is unselected, selected, mixed, unselected. Without
     * tri-state mode, a selected model goes to unselected and an unselected one to
     * selected. Any unrecognised state goes to unselected.
     *
     * @param current The current state: one of the {@code STATE_*} constants of
     *                {@link TristateCheckBox}.
     * @return The next state, as one of the {@code STATE_*} constants.
     */
    protected int getNextState(int current) {
        if (!tristateMode && isSelected()) {
            return TristateCheckBox.STATE_UNSELECTED;
        }

        return switch (current) {
            case TristateCheckBox.STATE_UNSELECTED ->
                    TristateCheckBox.STATE_SELECTED;
            case TristateCheckBox.STATE_SELECTED ->
                    tristateMode
                            ? TristateCheckBox.STATE_MIXED
                            : TristateCheckBox.STATE_UNSELECTED;
            default -> TristateCheckBox.STATE_UNSELECTED;
        };
    }

    /**
     * Returns whether the model is currently in the mixed state.
     *
     * @return {@code true} if the state is {@link TristateCheckBox#STATE_MIXED}.
     */
    public boolean isMixed() {
        return mixed;
    }

    /**
     * Returns the current state of the model.
     *
     * @return {@link TristateCheckBox#STATE_MIXED} if mixed, otherwise
     *         {@link TristateCheckBox#STATE_SELECTED} or
     *         {@link TristateCheckBox#STATE_UNSELECTED} depending on the selection.
     */
    public int getState() {
        if (mixed) {
            return TristateCheckBox.STATE_MIXED;
        }

        return isSelected()
                ? TristateCheckBox.STATE_SELECTED
                : TristateCheckBox.STATE_UNSELECTED;
    }

    /**
     * Sets the state of the model. Selecting or unselecting clears the mixed state.
     * Setting the mixed state also unselects the model and fires a state change event
     * explicitly, since the underlying selection may not change.
     *
     * @param state One of the {@code STATE_*} constants of {@link TristateCheckBox}.
     * @throws IllegalArgumentException If {@code state} is not a valid state.
     */
    public void setState(int state) {
        switch (state) {
            case TristateCheckBox.STATE_UNSELECTED -> {
                mixed = false;
                setSelected(false);
            }
            case TristateCheckBox.STATE_SELECTED -> {
                mixed = false;
                setSelected(true);
            }
            case TristateCheckBox.STATE_MIXED -> {
                mixed = true;
                setSelected(false);
                fireStateChanged();
            }
            default -> throw new IllegalArgumentException(
                    "Invalid tristate state: " + state);
        }
    }

    /** Whether the mixed state is part of the state cycle. Enabled by default. */
    private boolean tristateMode = true;
    /** Whether the model is currently in the mixed state. */
    private boolean mixed;
}
