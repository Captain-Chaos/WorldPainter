package org.pepsoft.worldpainter.util;

import io.github.andrewauclair.moderndocking.Dockable;
import io.github.andrewauclair.moderndocking.DockableStyle;
import io.github.andrewauclair.moderndocking.app.Docking;
import org.pepsoft.util.IconUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.HierarchyEvent;


import static org.pepsoft.worldpainter.App.KEY_ICON;


public final class DockablePanel extends JPanel implements Dockable, Scrollable  {

    private static final Icon ICON_PIN = IconUtils.loadScaledIcon("org/pepsoft/worldpainter/icons/pin.png");
    private final String persistentID;
    private final String tabText;
    private Icon icon;

    private final boolean isClosable;
    private final boolean isFloatingAllowed;

    private DockablePanel(
            Window mainWindow,
            String persistentID,
            String tabText,
            Component component,
            Icon icon,
            int margin,
            boolean scrollable,
            boolean expand,
            boolean isClosable,
            boolean isFloatingAllowed,
            boolean showHeader) {

        super(new BorderLayout());
        setBorder(null);

        this.tabText = tabText;
        this.persistentID = persistentID;
        this.icon = icon;
        this.isClosable = isClosable;
        this.isFloatingAllowed = isFloatingAllowed;

        // Style

        if (this.icon == null) {
            Object value = ((JComponent) component).getClientProperty(KEY_ICON);
            if (value instanceof Icon) {
                this.icon = (Icon) value;
            }
        }

        // Pin button
        JComponent content = (JComponent) component;
        Icon pinIcon = ICON_PIN;

        JToggleButton pin = (pinIcon != null)
                ? new JToggleButton(pinIcon)
                : new JToggleButton("Pin");

        pin.setToolTipText("Pin");
        pin.setFocusable(false);
        pin.setMargin(new Insets(2, 4, 2, 4));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        header.add(pin);
        header.setVisible(false);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(null);
        wrapper.add(header, BorderLayout.NORTH);

        Runnable apply = () -> {
            Window w = SwingUtilities.getWindowAncestor(wrapper);
            boolean detached = w != null && w != mainWindow;

            header.setVisible(detached);

            if (detached) {
                w.setAlwaysOnTop(pin.isSelected());
            }

            wrapper.revalidate();
        };

        pin.addActionListener(e -> apply.run());

        wrapper.addHierarchyListener(e -> {
            long flags = HierarchyEvent.PARENT_CHANGED
                    | HierarchyEvent.DISPLAYABILITY_CHANGED;

            if ((e.getChangeFlags() & flags) != 0) {
                SwingUtilities.invokeLater(apply);
            }
        });

        // Content layout
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(null);

        if (margin > 0) {
            panel.setBorder(new EmptyBorder(margin, margin, margin, margin));
        }

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.gridwidth = GridBagConstraints.REMAINDER;
        constraints.weightx = 1.0;
        constraints.fill = expand
                ? GridBagConstraints.BOTH
                : GridBagConstraints.HORIZONTAL;

        if (expand) {
            constraints.weighty = 1.0;
            panel.add(content, constraints);
        } else {
            panel.add(content, constraints);

            constraints.gridy++;
            constraints.weighty = 1.0;
            constraints.fill = GridBagConstraints.BOTH;
            panel.add(Box.createGlue(), constraints);
        }

        if (scrollable) {
            JScrollPane scrollPane = new JScrollPane(
                    panel,
                    ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
            );
            scrollPane.setBorder(null);
            scrollPane.getVerticalScrollBar().setUnitIncrement(24);
            scrollPane.getVerticalScrollBar().setBlockIncrement(120);


            scrollPane.setBorder(null);
            scrollPane.setViewportBorder(null);
            wrapper.add(scrollPane, BorderLayout.CENTER);
        } else {
            wrapper.add(panel, BorderLayout.CENTER);
        }

        add(wrapper, BorderLayout.CENTER);

        setPreferredSize(content.getPreferredSize());

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.PARENT_CHANGED) != 0) {
                SwingUtilities.invokeLater(() -> stripDockingBorders(this));
            }
        });

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.PARENT_CHANGED) != 0) {
                SwingUtilities.invokeLater(() -> setHeaderVisible(showHeader));
            }
        });

        Docking.registerDockable(this);
    }

    @Override
    public String getPersistentID() {
        return persistentID;
    }

    @Override
    public String getTabText() {
        return this.tabText;
    }

    @Override
    public Icon getIcon() {
        return this.icon;
    }

    @Override
    public boolean isClosable() {
        return this.isClosable;
    }

    @Override
    public boolean isFloatingAllowed() {
        return this.isFloatingAllowed;
    }

    public void setHeaderVisible(boolean visible) {
        for (Component p = this.getParent(); p != null; p = p.getParent()) {
            if (p.getClass().getSimpleName().equals("DisplayPanel")) {
                for (Component child : ((Container) p).getComponents()) {
                    if (child.getClass().getSimpleName().endsWith("HeaderUI")) {
                        child.setVisible(visible);
                    }
                }
                ((Container) p).revalidate();
                return;
            }
        }
    }

    @Override
    public boolean isAutoHideAllowed() {
        return false;
    }

    @Override
    public DockableStyle getAutoHideStyle() {
        return DockableStyle.VERTICAL;
    }

    // Scrollable
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() {
        Container p = getParent();
        return p instanceof JViewport && p.getHeight() > getPreferredSize().height;
    }

    public static Builder builder(
            Window mainWindow,
            Component component,
            String id,
            String title) {
        return new Builder(mainWindow, component, id, title);
    }

    public static final class Builder {

        private final Window mainWindow;
        private final Component component;
        private final String title;
        private final String id;

        private Icon icon;
        private int margin = 0;
        private boolean scrollable = false;
        private boolean expand;
        private boolean isClosable = true;
        private boolean isFloatingAllowed = true;
        private boolean showHeader = true;

        public Builder(Window mainWindow, Component component,String id, String title) {
            this.mainWindow = mainWindow;
            this.component = component;
            this.id = id;
            this.title = title;
        }

        public Builder withIcon(Icon icon) {
            this.icon = icon;
            return this;
        }

        public Builder withMargin(int margin) {
            this.margin = margin;
            return this;
        }

        public Builder scrollable() {
            scrollable = true;
            return this;
        }

        public Builder expand() {
            expand = true;
            return this;
        }

        public Builder isClosable(boolean Closable) {
            isClosable = Closable;
            return this;
        }

        public Builder isFloatingAllowed(boolean FloatingAllowed) {
            isFloatingAllowed = FloatingAllowed;
            return this;
        }

        public Builder hideHeader() {
            showHeader = false;
            return this;
        }


        public DockablePanel build() {
            return new DockablePanel(
                    mainWindow,
                    id,
                    title,
                    component,
                    icon,
                    margin,
                    scrollable,
                    expand,
                    isClosable,
                    isFloatingAllowed,
                    showHeader
            );
        }
    }

    private static void stripDockingBorders(Component start) {
        for (Component p = start.getParent(); p != null; p = p.getParent()) {
            if (p instanceof JComponent
                    && p.getClass().getName().startsWith("io.github.andrewauclair.moderndocking")) {
                ((JComponent) p).setBorder(null);
            }
            if (p.getClass().getSimpleName().equals("DockedSimplePanel")) {
                stripHeaderBorder((Container) p);
            }
        }
    }

    private static void stripHeaderBorder(Container c) {
        for (Component child : c.getComponents()) {
            if (child.getClass().getName().endsWith("HeaderUI") && child instanceof JComponent) {
                ((JComponent) child).setBorder(BorderFactory.createEmptyBorder());
            } else if (child instanceof Container && !(child instanceof DockablePanel)) {
                stripHeaderBorder((Container) child);
            }
        }
    }
}



