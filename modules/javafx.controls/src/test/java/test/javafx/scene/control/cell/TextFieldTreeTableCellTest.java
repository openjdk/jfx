/*
 * Copyright (c) 2013, 2026, Oracle and/or its affiliates. All rights reserved.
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

import com.sun.javafx.tk.Toolkit;
import java.util.List;
import java.util.stream.Stream;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.cell.TextFieldTreeTableCell;
import javafx.scene.input.MouseButton;
import javafx.util.Callback;
import javafx.util.StringConverter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import test.com.sun.javafx.scene.control.infrastructure.MouseEventFirer;
import test.com.sun.javafx.scene.control.infrastructure.StageLoader;
import test.com.sun.javafx.scene.control.infrastructure.VirtualFlowTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TextFieldTreeTableCellTest {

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
     * Test for public static Callback<TreeTableColumn<String>, TreeTableCell<String>> forTreeTableColumn()
     *
     **************************************************************************/


    @Test public void testStatic_forTreeTableColumn_noArgs_ensureCellFactoryIsNotNull() {
        Callback<TreeTableColumn<Object,String>, TreeTableCell<Object,String>> cellFactory = TextFieldTreeTableCell.forTreeTableColumn();
        assertNotNull(cellFactory);
    }

    @Test public void testStatic_forTreeTableColumn_noArgs_ensureCellFactoryCreatesCells() {
        Callback<TreeTableColumn<Object,String>, TreeTableCell<Object,String>> cellFactory = TextFieldTreeTableCell.forTreeTableColumn();

        TreeTableColumn<Object,String> tableColumn = new TreeTableColumn<>();
        TextFieldTreeTableCell<Object,String> cell = (TextFieldTreeTableCell<Object,String>)cellFactory.call(tableColumn);
        assertNotNull(cell);
    }

    @Test public void testStatic_forTreeTableColumn_callback_ensureCellHasNonNullStringConverter() {
        Callback<TreeTableColumn<Object,String>, TreeTableCell<Object,String>> cellFactory = TextFieldTreeTableCell.forTreeTableColumn();

        TreeTableColumn<Object,String> tableColumn = new TreeTableColumn<>();
        TextFieldTreeTableCell<Object,String> cell = (TextFieldTreeTableCell<Object,String>)cellFactory.call(tableColumn);
        assertNotNull(cell.getConverter());
    }



    /**************************************************************************
     *
     * Test for public static <T> Callback<TreeTableColumn<T>, TreeTableCell<T>> forTreeTableColumn(
     *       final StringConverter<T> converter)
     *
     **************************************************************************/


    @Test public void testStatic_forTreeTableColumn_converter_ensureCellFactoryIsNotNull() {
        Callback<TreeTableColumn<Object,Object>, TreeTableCell<Object,Object>> cellFactory = TextFieldTreeTableCell.forTreeTableColumn(converter);
        assertNotNull(cellFactory);
    }

    @Test public void testStatic_forTreeTableColumn_converter_ensureCellFactoryCreatesCells() {
        Callback<TreeTableColumn<Object,Object>, TreeTableCell<Object,Object>> cellFactory = TextFieldTreeTableCell.forTreeTableColumn(converter);

        TreeTableColumn<Object,Object> tableColumn = new TreeTableColumn<>();
        TextFieldTreeTableCell<Object,Object> cell = (TextFieldTreeTableCell<Object,Object>)cellFactory.call(tableColumn);
        assertNotNull(cell);
    }

    @Test public void testStatic_forTreeTableColumn_converter_ensureCellHasSetStringConverter() {
        Callback<TreeTableColumn<Object,Object>, TreeTableCell<Object,Object>> cellFactory = TextFieldTreeTableCell.forTreeTableColumn(converter);

        TreeTableColumn<Object,Object> tableColumn = new TreeTableColumn<>();
        TextFieldTreeTableCell<Object,Object> cell = (TextFieldTreeTableCell<Object,Object>)cellFactory.call(tableColumn);
        assertNotNull(cell.getConverter());
        assertEquals(converter, cell.getConverter());
    }



    /**************************************************************************
     *
     * Constructor tests for default constructor
     *
     **************************************************************************/

    @Test public void testConstructor_noArgs_defaultStringConverterIsNull() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>();
        assertNull(cell.getConverter());
    }

    @Test public void testConstructor_noArgs_defaultStyleClass() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>();
        assertTrue(cell.getStyleClass().contains("text-field-tree-table-cell"));
    }

    @Test public void testConstructor_noArgs_defaultGraphicIsNull() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>();
        assertNull(cell.getGraphic());
    }


    /**************************************************************************
     *
     * Constructor tests for one-arg constructor
     *
     **************************************************************************/

    @Test public void testConstructor_converter_defaultStringConverterIsNotNull() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>(converter);
        assertNotNull(cell.getConverter());
    }

    @Test public void testConstructor_converter_defaultStyleClass() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>(converter);
        assertTrue(cell.getStyleClass().contains("text-field-tree-table-cell"));
    }

    @Test public void testConstructor_converter_defaultGraphicIsACheckBox() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>(converter);
        assertNull(cell.getGraphic());
    }


    /**************************************************************************
     *
     * updateItem tests
     *
     **************************************************************************/

    @Test public void test_updateItem_isEmpty_graphicIsNull() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateItem("TEST", true);
        assertNull(cell.getGraphic());
    }

    @Test public void test_updateItem_isEmpty_textIsNull() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateItem("TEST", true);
        assertNull(cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateItem("TEST", false);
        assertNotNull(cell.getText());
        assertEquals("TEST", cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull_nullConverter() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>();
        cell.setConverter(null);
        cell.updateItem("TEST", false);
        assertNotNull(cell.getText());
        assertEquals("TEST", cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull_nonNullConverter() {
        TextFieldTreeTableCell<?,Object> cell = new TextFieldTreeTableCell<>();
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
        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
        cell.setEditable(false);
        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableViewEditableIsFalse_isEmpty() {
        TreeTableView tableView = new TreeTableView();
        tableView.setEditable(false);
        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateTreeTableView(tableView);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableViewEditableIsTrue_isEmpty() {
        TreeTableColumn tc = new TreeTableColumn();
        TreeTableView tableView = new TreeTableView();
        tableView.setEditable(true);
        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateTreeTableView(tableView);
        cell.updateTableColumn(tc);

        tableView.edit(0, tc);
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    //    @Test public void test_startEdit_tableColumnEditableIsTrue_cellEditableIsTrue_isEmpty() {
    //        TreeTableColumn tc = new TreeTableColumn();
    //        TreeTableView tableView = new TreeTableView(FXCollections.observableArrayList("TEST"));
    //        tableView.getColumns().add(tc);
    //        tableView.setEditable(true);
    //        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
    //        cell.updateTreeTableView(tableView);
    //        cell.updateIndex(0);
    //        cell.updateTableColumn(tc);
    //        cell.setEditable(true);
    //
    //        tableView.edit(0, tc);
    //        assertFalse(cell.isEditing());
    //        assertNull(cell.getGraphic());
    //    }

    // --- is Not Empty
    @Test public void test_startEdit_cellEditableIsFalse_isNotEmpty() {
        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateItem("TEST", false);
        cell.setEditable(false);
        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableColumnEditableIsFalse_isNotEmpty() {
        TreeTableColumn<Object,Object> tableColumn = new TreeTableColumn<>();
        tableColumn.setEditable(false);
        TreeTableView tableView = new TreeTableView(new TreeItem("TEST"));
        tableView.getColumns().add(tableColumn);
        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateTableColumn(tableColumn);
        cell.updateTreeTableView(tableView);
        cell.updateItem("TEST", false);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableViewEditableIsTrue_isNotEmpty() {
        TreeTableColumn tc = new TreeTableColumn();
        TreeTableView tableView = new TreeTableView(new TreeItem("TEST"));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);
        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateTreeTableView(tableView);
        cell.updateIndex(0);
        cell.updateTableColumn(tc);

        tableView.edit(0, tc);
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableColumnEditableIsTrue_cellEditableIsTrue_isNotEmpty() {
        TreeTableColumn tc = new TreeTableColumn();
        TreeTableView tableView = new TreeTableView(new TreeItem("TEST"));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);
        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateTreeTableView(tableView);
        cell.updateIndex(0);
        cell.updateTableColumn(tc);
        cell.setEditable(true);

        tableView.edit(0, tc);
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());
    }

    // --- cancel edit
    @Test public void test_cancelEdit_usingCellCancelEdit() {
        TreeTableColumn tc = new TreeTableColumn();
        TreeTableView tableView = new TreeTableView(new TreeItem("TEST"));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);
        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateTreeTableView(tableView);
        cell.updateIndex(0);
        cell.updateTableColumn(tc);
        cell.setEditable(true);

        tableView.edit(0, tc);
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());

        cell.cancelEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_cancelEdit_usingTableCancelEdit() {
        TreeTableColumn tc = new TreeTableColumn();
        TreeTableView tableView = new TreeTableView(new TreeItem("TEST"));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);
        TextFieldTreeTableCell<Object,Object> cell = new TextFieldTreeTableCell<>();
        cell.updateTreeTableView(tableView);
        cell.updateIndex(0);
        cell.updateTableColumn(tc);
        cell.setEditable(true);

        tableView.edit(0, tc);
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());

        tableView.edit(-1, null);
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    /**
     * A right-click on the TextField, usually to bring up the ContextMenu should not stop the editing
     * or interfere in any way with the cell.
     */
    @Test
    public void testRightClickInTextFieldDoesNotStopEditing() {
        String text = "Dummy Text";

        TreeTableColumn<String, String> tc = new TreeTableColumn<>();
        tc.setCellValueFactory(_ -> new ReadOnlyStringWrapper(text));
        tc.setCellFactory(TextFieldTreeTableCell.forTreeTableColumn());

        TreeTableView<String> treeTableView = new TreeTableView<>(new TreeItem<>(text));
        treeTableView.getColumns().add(tc);
        treeTableView.setEditable(true);

        stageLoader = new StageLoader(treeTableView);

        treeTableView.edit(0, tc);

        Toolkit.getToolkit().firePulse();

        IndexedCell<String> cell = VirtualFlowTestUtils.getCell(treeTableView, 0, 0);

        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());

        TextField textField = (TextField) cell.getGraphic();

        textField.requestFocus();
        textField.selectAll();
        assertEquals(text, textField.getSelectedText());

        MouseEventFirer mouse = new MouseEventFirer(textField);

        mouse.fireMousePressed(MouseButton.SECONDARY);
        assertNotNull(textField.getScene());
        assertEquals(text, textField.getSelectedText());

        mouse.fireMouseReleased(MouseButton.SECONDARY);
        assertNotNull(textField.getScene());
        assertEquals(text, textField.getSelectedText());
    }

    @Test
    public void testRemoveRowAboveCancelsEdit() {
        TreeTableView<String> treeTableView = showAndEditSecondRow();

        treeTableView.getRoot().getChildren().removeFirst();
        Toolkit.getToolkit().firePulse();

        assertEquals(List.of("B", "C", "D"), getValues(treeTableView));
    }

    @Test
    public void testAddRowAboveCancelsEdit() {
        TreeTableView<String> treeTableView = showAndEditSecondRow();

        treeTableView.getRoot().getChildren().addFirst(new TreeItem<>("New"));
        Toolkit.getToolkit().firePulse();

        assertEquals(List.of("New", "A", "B", "C", "D"), getValues(treeTableView));
    }

    @Test
    public void testEditOtherRowWritesIntoEditedItem() {
        TreeTableView<String> treeTableView = showAndEditSecondRow();

        treeTableView.edit(3, treeTableView.getColumns().getFirst());

        assertEquals(List.of("A", "X", "C", "D"), getValues(treeTableView));
    }

    @Test
    public void testEditNoneWritesIntoEditedItem() {
        TreeTableView<String> treeTableView = showAndEditSecondRow();

        treeTableView.edit(-1, null);

        assertEquals(List.of("A", "X", "C", "D"), getValues(treeTableView));
    }

    @Test
    public void testReusedCellWritesIntoEditedItem() {
        TreeTableView<String> treeTableView = showAndEditSecondRow();

        VirtualFlowTestUtils.getCell(treeTableView, 1, 0).updateIndex(3);

        assertEquals(List.of("A", "X", "C", "D"), getValues(treeTableView));
    }

    @Test
    public void testRemoveRowBelowCommitsEdit() {
        TreeTableView<String> treeTableView = showAndEditSecondRow();

        treeTableView.getRoot().getChildren().remove(3);

        assertEquals(List.of("A", "X", "C"), getValues(treeTableView));
    }

    /**
     * Shows the rows A, B, C and D.
     * Starts editing B and changes the text to X.
     */
    private TreeTableView<String> showAndEditSecondRow() {
        TreeTableColumn<String, String> tc = new TreeTableColumn<>();
        tc.setCellValueFactory(f -> f.getValue().valueProperty());
        tc.setCellFactory(TextFieldTreeTableCell.forTreeTableColumn());

        TreeTableView<String> treeTableView = new TreeTableView<>(new TreeItem<>("Root"));
        treeTableView.getColumns().add(tc);
        treeTableView.setEditable(true);
        treeTableView.setShowRoot(false);
        treeTableView.getRoot().setExpanded(true);
        Stream.of("A", "B", "C", "D").map(TreeItem::new).forEach(treeTableView.getRoot().getChildren()::add);

        stageLoader = new StageLoader(treeTableView);

        treeTableView.edit(1, treeTableView.getColumns().getFirst());
        IndexedCell<String> cell = VirtualFlowTestUtils.getCell(treeTableView, 1, 0);
        assertTrue(cell.isEditing());
        ((TextField) cell.getGraphic()).setText("X");
        return treeTableView;
    }

    private List<String> getValues(TreeTableView<String> treeTableView) {
        return treeTableView.getRoot().getChildren().stream().map(TreeItem::getValue).toList();
    }
}
