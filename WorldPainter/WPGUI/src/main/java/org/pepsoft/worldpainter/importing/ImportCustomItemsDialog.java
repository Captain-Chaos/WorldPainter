/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.pepsoft.worldpainter.importing;

import org.pepsoft.worldpainter.*;

import javax.swing.*;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 *
 * @author Pepijn Schmitz
 */
public class ImportCustomItemsDialog extends WorldPainterDialog implements TreeSelectionListener {
    /**
     * Creates new form ImportCustomItemsDialog
     */
    public ImportCustomItemsDialog(Window parent, World2 world, ColourScheme colourScheme, CustomItemsTreeModel.ItemType itemType) {
        super(parent);
        
        initComponents();

        treeModel = new CustomItemsTreeModel(world, itemType);
        treeCustomItems.setModel(treeModel);
        treeCustomItems.getSelectionModel().setSelectionMode(javax.swing.tree.TreeSelectionModel.DISCONTIGUOUS_TREE_SELECTION);
        treeCustomItems.setCellRenderer(new CheckBoxTreeCellRenderer(new CustomItemsTreeCellRenderer(colourScheme)));
        expandAll(treeCustomItems);
        treeCustomItems.addSelectionPath(new TreePath(treeModel.getRoot()));
        treeCustomItems.addTreeSelectionListener(this);
        treeCustomItems.addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                TreePath path = treeCustomItems.getPathForLocation(e.getX(), e.getY());

                if (path == null) {
                    return;
                }

                Rectangle bounds = treeCustomItems.getPathBounds(path);

                // Only react if the click occurs within the box area.
                if ((bounds == null) || (e.getX() > bounds.x + 22)) {
                    return;
                }

                toggleCheckBoxTreePath(path);
            }
        });

        labelWorld.setText(world.getName());

        getRootPane().setDefaultButton(buttonOK);
        scaleToUI();
        pack();
        scaleWindowToUI();
        setLocationRelativeTo(parent);
    }

    /**
     * Returns the items currently selected in the tree of custom items.
     *
     * <p>The selection paths of the tree are converted to the corresponding model
     * objects by the tree model, which also takes care of expanding a selected parent
     * node into the items it contains.
     *
     * @return The selected items. Empty if nothing is selected.
     */
    public List<Object> getSelectedItems() {
        return treeModel.getSelectedItems(treeCustomItems.getSelectionPaths());
    }

    // TreeSelectionListener

    /**
     * Called when the selection of the tree changes. Updates the enabled state of the
     * dialog's controls.
     *
     * @param e The selection event.
     */
    @Override
    public void valueChanged(TreeSelectionEvent e) {
        setControlStates();
    }

    /**
     * Expands all the rows of the specified tree.
     *
     * <p>The rows are expanded in order, and the row count is re-read at every iteration,
     * so nodes revealed by an expansion are expanded in turn until the whole tree is open.
     *
     * @param tree The tree to expand.
     */
    private void expandAll(JTree tree) {
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
    }

    /**
     * Updates the enabled state of the controls according to the current selection.
     * The OK button is only enabled when at least one node is selected.
     */
    private void setControlStates() {
        buttonOK.setEnabled(treeCustomItems.getSelectionCount() > 0);
    }

    /**
     * Toggles the check box of the specified node, keeping the tree selection
     * consistent with the parent/child hierarchy.
     *
     * <p>The tree selection is used to represent checked nodes, and a checked node implies
     * that all of its descendants are checked. The behaviour depends on the current
     * selection:
     * <ul>
     *   <li>If the path is already selected, it is deselected.</li>
     *   <li>If one of its ancestors is selected, that ancestor is replaced by all of its
     *       other branches, so that only the clicked path (and its descendants) ends up
     *       unchecked. When several ancestors are selected, the nearest one is used.</li>
     *   <li>Otherwise the path is selected, and any selected descendants are removed,
     *       since they are now covered by the path itself.</li>
     * </ul>
     *
     * @param path The path of the node whose check box was clicked.
     */
    private void toggleCheckBoxTreePath(TreePath path) {
        TreePath[] selectedPaths = treeCustomItems.getSelectionPaths();

        if (selectedPaths == null) {
            selectedPaths = new TreePath[0];
        }

        // If the path is already selected, deselect it.
        for (TreePath selectedPath : selectedPaths) {
            if (selectedPath.equals(path)) {
                treeCustomItems.removeSelectionPath(path);
                return;
            }
        }

        // Look for a parent that is already selected.
        TreePath selectedAncestor = null;

        for (TreePath selectedPath : selectedPaths) {
            if (selectedPath.isDescendant(path)
                    && ((selectedAncestor == null)
                    || (selectedPath.getPathCount() > selectedAncestor.getPathCount()))) {
                selectedAncestor = selectedPath;
            }
        }

        if (selectedAncestor != null) {
            // The parent was checked: replace it with its other branches,
            // excluding the path the user just clicked on.
            treeCustomItems.removeSelectionPath(selectedAncestor);

            TreeModel model = treeCustomItems.getModel();
            TreePath currentPath = selectedAncestor;

            for (int i = selectedAncestor.getPathCount(); i < path.getPathCount(); i++) {
                Object currentNode = currentPath.getLastPathComponent();
                Object nextNode = path.getPathComponent(i);

                for (int j = 0; j < model.getChildCount(currentNode); j++) {
                    Object sibling = model.getChild(currentNode, j);

                    if (!sibling.equals(nextNode)) {
                        treeCustomItems.addSelectionPath(
                                currentPath.pathByAddingChild(sibling));
                    }
                }

                currentPath = currentPath.pathByAddingChild(nextNode);
            }
        } else {
            // No parent selected: select this path and remove
            // any existing selections among its descendants.
            for (TreePath selectedPath : selectedPaths) {
                if (path.isDescendant(selectedPath)) {
                    treeCustomItems.removeSelectionPath(selectedPath);
                }
            }

            treeCustomItems.addSelectionPath(path);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        labelWorld = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        buttonCancel = new javax.swing.JButton();
        buttonOK = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        treeCustomItems = new javax.swing.JTree();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Import Custom Items");

        jLabel1.setText("Selected world:");

        labelWorld.setText("jLabel2");

        jLabel3.setText("Select which custom item(s) you want to import:");

        buttonCancel.setText("Cancel");
        buttonCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCancelActionPerformed(evt);
            }
        });

        buttonOK.setText("OK");
        buttonOK.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonOKActionPerformed(evt);
            }
        });

        jScrollPane1.setViewportView(treeCustomItems);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(labelWorld))
                            .addComponent(jLabel3))
                        .addGap(0, 91, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(buttonOK)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(buttonCancel)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(labelWorld))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 178, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(buttonCancel)
                    .addComponent(buttonOK))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void buttonCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCancelActionPerformed
        cancel();
    }//GEN-LAST:event_buttonCancelActionPerformed

    private void buttonOKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonOKActionPerformed
        ok();
    }//GEN-LAST:event_buttonOKActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton buttonCancel;
    private javax.swing.JButton buttonOK;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel labelWorld;
    private javax.swing.JTree treeCustomItems;
    // End of variables declaration//GEN-END:variables

    private final CustomItemsTreeModel treeModel;
}