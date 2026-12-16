/*
 * Copyright (c) 2013, 2024, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

package test.javafx.scene.control.cell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.sun.javafx.tk.Toolkit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.TextFieldTreeCell;
import javafx.util.Callback;
import javafx.util.StringConverter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import test.com.sun.javafx.scene.control.infrastructure.StageLoader;
import test.com.sun.javafx.scene.control.infrastructure.VirtualFlowTestUtils;

public class TextFieldTreeCellTest {

    private StringConverter<Object> converter;
    private StageLoader stageLoader;

    @BeforeEach
    public void setup() {
        converter = new StringConverter<>() {
            @Override public String toString(Object object) {
                return null;
            }

            @Override public Object fromString(String string) {
                return null;
            }
        };
    }

    @AfterEach
    public void afterEach() {
        if (stageLoader != null) {
            stageLoader.dispose();
        }
    }

    /**************************************************************************
     *
     * Test for public static Callback<TreeView<String>, TreeCell<String>> forTreeView()
     *
     **************************************************************************/


    @Test public void testStatic_forTreeView_noArgs_ensureCellFactoryIsNotNull() {
        Callback<TreeView<String>, TreeCell<String>> cellFactory = TextFieldTreeCell.forTreeView();
        assertNotNull(cellFactory);
    }

    @Test public void testStatic_forTreeView_noArgs_ensureCellFactoryCreatesCells() {
        Callback<TreeView<String>, TreeCell<String>> cellFactory = TextFieldTreeCell.forTreeView();

        TreeView<String> treeView = new TreeView<>();
        TextFieldTreeCell<String> cell = (TextFieldTreeCell<String>)cellFactory.call(treeView);
        assertNotNull(cell);
    }

    @Test public void testStatic_forTreeView_callback_ensureCellHasNonNullStringConverter() {
        Callback<TreeView<String>, TreeCell<String>> cellFactory = TextFieldTreeCell.forTreeView();

        TreeView<String> treeView = new TreeView<>();
        TextFieldTreeCell<String> cell = (TextFieldTreeCell<String>)cellFactory.call(treeView);
        assertNotNull(cell.getConverter());
    }



    /**************************************************************************
     *
     * Test for public static <T> Callback<TreeView<T>, TreeCell<T>> forTreeView(
     *       final StringConverter<T> converter)
     *
     **************************************************************************/


    @Test public void testStatic_forTreeView_converter_ensureCellFactoryIsNotNull() {
        Callback<TreeView<Object>, TreeCell<Object>> cellFactory = TextFieldTreeCell.forTreeView(converter);
        assertNotNull(cellFactory);
    }

    @Test public void testStatic_forTreeView_converter_ensureCellFactoryCreatesCells() {
        Callback<TreeView<Object>, TreeCell<Object>> cellFactory = TextFieldTreeCell.forTreeView(converter);

        TreeView<Object> treeView = new TreeView<>();
        TextFieldTreeCell<Object> cell = (TextFieldTreeCell<Object>)cellFactory.call(treeView);
        assertNotNull(cell);
    }

    @Test public void testStatic_forTreeView_converter_ensureCellHasSetStringConverter() {
        Callback<TreeView<Object>, TreeCell<Object>> cellFactory = TextFieldTreeCell.forTreeView(converter);

        TreeView<Object> treeView = new TreeView<>();
        TextFieldTreeCell<Object> cell = (TextFieldTreeCell<Object>)cellFactory.call(treeView);
        assertNotNull(cell.getConverter());
        assertEquals(converter, cell.getConverter());
    }



    /**************************************************************************
     *
     * Constructor tests for default constructor
     *
     **************************************************************************/

    @Test public void testConstructor_noArgs_defaultStringConverterIsNull() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        assertNull(cell.getConverter());
    }

    @Test public void testConstructor_noArgs_defaultStyleClass() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        assertTrue(cell.getStyleClass().contains("text-field-tree-cell"));
    }

    @Test public void testConstructor_noArgs_defaultGraphicIsNull() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        assertNull(cell.getGraphic());
    }


    /**************************************************************************
     *
     * Constructor tests for one-arg constructor
     *
     **************************************************************************/

    @Test public void testConstructor_converter_defaultStringConverterIsNotNull() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>(converter);
        assertNotNull(cell.getConverter());
    }

    @Test public void testConstructor_converter_defaultStyleClass() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>(converter);
        assertTrue(cell.getStyleClass().contains("text-field-tree-cell"));
    }

    @Test public void testConstructor_converter_defaultGraphicIsACheckBox() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>(converter);
        assertNull(cell.getGraphic());
    }


    /**************************************************************************
     *
     * updateItem tests
     *
     **************************************************************************/

    @Test public void test_updateItem_isEmpty_graphicIsNull() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.updateItem("TEST", true);
        assertNull(cell.getGraphic());
    }

    @Test public void test_updateItem_isEmpty_textIsNull() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.updateItem("TEST", true);
        assertNull(cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.updateItem("TEST", false);
        assertNotNull(cell.getText());
        assertEquals("TEST", cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull_nullConverter() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.setConverter(null);
        cell.updateItem("TEST", false);
        assertNotNull(cell.getText());
        assertEquals("TEST", cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull_nonNullConverter() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.setConverter(
                new StringConverter<>() {
                    @Override public Object fromString(String string) {
                        return null;
                    }

                    @Override public String toString(Object object) {
                        return "CONVERTED";
                    }
                });
        cell.updateItem("TEST", false);
        assertNotNull(cell.getText());
        assertEquals("CONVERTED", cell.getText());
    }


    /**************************************************************************
     *
     * editing tests
     *
     **************************************************************************/

    // --- is Empty
    @Test public void test_startEdit_cellEditableIsFalse_isEmpty() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.setEditable(false);
        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_treeViewEditableIsFalse_isEmpty() {
        TreeView treeView = new TreeView();
        treeView.setEditable(false);
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.updateTreeView(treeView);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_treeViewEditableIsTrue_isEmpty() {
        TreeView treeView = new TreeView();
        treeView.setEditable(true);
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.updateTreeView(treeView);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_treeViewEditableIsTrue_cellEditableIsTrue_isEmpty() {
        TreeView treeView = new TreeView();
        treeView.setEditable(true);
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.setEditable(true);
        cell.updateTreeView(treeView);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    // --- is Not Empty
    @Test public void test_startEdit_cellEditableIsFalse_isNotEmpty() {
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.updateItem("TEST", false);
        cell.setEditable(false);
        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_treeViewEditableIsFalse_isNotEmpty() {
        TreeView treeView = new TreeView();
        treeView.setEditable(false);
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.updateTreeView(treeView);
        cell.updateItem("TEST", false);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_treeViewEditableIsTrue_isNotEmpty() {
        TreeItem root = new TreeItem("Root");
        TreeView treeView = new TreeView(root);
        treeView.setEditable(true);
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.updateTreeView(treeView);
        cell.updateIndex(0);

        cell.startEdit();
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());
    }

    @Test public void test_startEdit_treeViewEditableIsTrue_cellEditableIsTrue_isNotEmpty() {
        TreeItem root = new TreeItem("Root");
        TreeView treeView = new TreeView(root);
        treeView.setEditable(true);
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.setEditable(true);
        cell.updateTreeView(treeView);
        cell.updateIndex(0);

        cell.startEdit();
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());
    }

    // --- cancel edit
    @Test public void test_cancelEdit() {
        TreeItem root = new TreeItem("Root");
        TreeView treeView = new TreeView(root);
        treeView.setEditable(true);
        TextFieldTreeCell<Object> cell = new TextFieldTreeCell<>();
        cell.updateTreeView(treeView);

        cell.updateIndex(0);

        cell.startEdit();
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());

        cell.cancelEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test
    public void testRemoveRowAboveCancelsEdit() {
        TreeView<String> treeView = showAndEditSecondRow();

        treeView.getRoot().getChildren().removeFirst();
        Toolkit.getToolkit().firePulse();

        assertEquals(List.of("B", "C", "D"), getValues(treeView));
    }

    @Test
    public void testAddRowAboveCancelsEdit() {
        TreeView<String> treeView = showAndEditSecondRow();

        treeView.getRoot().getChildren().addFirst(new TreeItem<>("New"));
        Toolkit.getToolkit().firePulse();

        assertEquals(List.of("New", "A", "B", "C", "D"), getValues(treeView));
    }

    @Test
    public void testEditOtherRowWritesIntoEditedItem() {
        TreeView<String> treeView = showAndEditSecondRow();

        treeView.edit(treeView.getTreeItem(3));

        assertEquals(List.of("A", "X", "C", "D"), getValues(treeView));
    }

    @Test
    public void testEditNoneWritesIntoEditedItem() {
        TreeView<String> treeView = showAndEditSecondRow();

        treeView.edit(null);

        assertEquals(List.of("A", "X", "C", "D"), getValues(treeView));
    }

    @Test
    public void testReusedCellWritesIntoEditedItem() {
        TreeView<String> treeView = showAndEditSecondRow();

        VirtualFlowTestUtils.getCell(treeView, 1).updateIndex(3);

        assertEquals(List.of("A", "X", "C", "D"), getValues(treeView));
    }

    @Test
    public void testRemoveRowBelowCommitsEdit() {
        TreeView<String> treeView = showAndEditSecondRow();

        treeView.getRoot().getChildren().remove(3);

        assertEquals(List.of("A", "X", "C"), getValues(treeView));
    }

    @Test
    public void testReusedCellCommitsEditedTreeItem() {
        TreeView<String> treeView = showAndEditSecondRow();
        TreeItem<String> editedItem = treeView.getTreeItem(1);
        List<TreeView.EditEvent<String>> events = new ArrayList<>();
        treeView.addEventHandler(TreeView.<String>editCommitEvent(), events::add);

        VirtualFlowTestUtils.getCell(treeView, 1).updateIndex(3);

        assertEquals(1, events.size());
        assertSame(editedItem, events.getFirst().getTreeItem());
        assertEquals("B", events.getFirst().getOldValue());
        assertEquals("X", events.getFirst().getNewValue());
    }

    @Test
    public void testRemoveEditedTreeItemCancelsEdit() {
        TreeView<String> treeView = showAndEditSecondRow();
        TreeItem<String> editedItem = treeView.getTreeItem(1);
        List<TreeView.EditEvent<String>> cancelEvents = new ArrayList<>();
        treeView.addEventHandler(TreeView.<String>editCancelEvent(), cancelEvents::add);

        treeView.getRoot().getChildren().remove(1);

        assertEquals(1, cancelEvents.size());
        assertSame(editedItem, cancelEvents.getFirst().getTreeItem());
        assertEquals("B", editedItem.getValue());
    }

    /**
     * Shows the rows A, B, C and D.
     * Starts editing B and changes the text to X.
     */
    private TreeView<String> showAndEditSecondRow() {
        TreeView<String> treeView = new TreeView<>(new TreeItem<>("Root"));
        treeView.setEditable(true);
        treeView.setShowRoot(false);
        treeView.getRoot().setExpanded(true);
        treeView.setCellFactory(TextFieldTreeCell.forTreeView());
        Stream.of("A", "B", "C", "D").map(TreeItem::new).forEach(treeView.getRoot().getChildren()::add);

        stageLoader = new StageLoader(treeView);

        treeView.edit(treeView.getTreeItem(1));
        IndexedCell<String> cell = VirtualFlowTestUtils.getCell(treeView, 1);
        assertTrue(cell.isEditing());
        ((TextField) cell.getGraphic()).setText("X");
        return treeView;
    }

    private List<String> getValues(TreeView<String> treeView) {
        return treeView.getRoot().getChildren().stream().map(TreeItem::getValue).toList();
    }
}
