package org.pepsoft.worldpainter.palettes;

import io.github.andrewauclair.moderndocking.Dockable;
import io.github.andrewauclair.moderndocking.app.Docking;

import javax.swing.*;
import java.awt.*;

/**
 * A {@link JPanel} that wraps an arbitrary component and registers itself as a
 * ModernDocking {@link Dockable}, so that the component can be docked, tabbed and
 * floated like any other dockable panel.
 *
 * <p>The wrapped component fills the whole panel. The dockable is registered with
 * {@link Docking#registerDockable(Dockable)} at the end of construction, so the
 * persistent ID and the tab text must be known when the object is created. They can
 * be changed afterwards with {@link #setPersistentID(String)} and
 * {@link #setTitle(String)}, but note that ModernDocking identifies a dockable by
 * its persistent ID at registration time; changing the ID after construction may
 * therefore not be reflected in the docking framework, and layouts saved with the
 * old ID will no longer match.
 *
 * <p>This class replaces the frame abstraction previously used for palettes, and
 * keeps a frame icon for compatibility with the former API.
 *
 * <p>Like any Swing component, instances must only be accessed from the Event
 * Dispatch Thread.
 */
public class PaletteDockable extends JPanel implements Dockable {

    /**
     * Creates a new dockable wrapping the specified component and registers it with
     * the docking framework.
     *
     * @param persistentID The unique, stable identifier used by ModernDocking to
     *                     identify this dockable, in particular when saving and
     *                     restoring layouts.
     * @param tabText      The text displayed in the tab and title bar.
     * @param component    The component to display. It is added in the centre of
     *                     this panel.
     */
    PaletteDockable(String persistentID, String tabText, Component component) {
        super(new BorderLayout());

        this.persistentID = persistentID;
        this.tabText = tabText;

        add(component, BorderLayout.CENTER);
        Docking.registerDockable(this);
    }

    /**
     * Returns the persistent ID of this dockable.
     *
     * @return The persistent ID.
     */
    @Override
    public String getPersistentID() {
        return this.persistentID;
    }

    /**
     * Returns the text displayed in the tab of this dockable.
     *
     * @return The tab text.
     */
    @Override
    public String getTabText() {
        return this.tabText;
    }

    /**
     * Returns the icon displayed in the tab of this dockable.
     *
     * @return The frame icon, or {@code null} if none has been set.
     */
    @Override
    public Icon getIcon() {
        return this.frameIcon;
    }

    /**
     * Sets the title (tab text) of this dockable. The change is not propagated to
     * tabs that are already displayed.
     *
     * @param title The new title.
     */
    public void setTitle(String title) {
        this.tabText = title;
    }

    /**
     * Sets the persistent ID of this dockable. See the class description for the
     * caveats of changing the ID after registration.
     *
     * @param persistentID The new persistent ID.
     */
    public void setPersistentID(String persistentID) {
        this.persistentID = persistentID;
    }

    /**
     * Sets the frame icon of this dockable.
     *
     * @param icon The icon, or {@code null} for none.
     */
    public void setFrameIcon(Icon icon) {
        this.frameIcon = icon;
    }

    /** The unique identifier used by ModernDocking to identify this dockable. */
    private String persistentID;

    /** The text displayed in the tab of this dockable. */
    private String tabText;

    /** The icon associated with this dockable, or {@code null} if none. */
    private Icon frameIcon;
}
