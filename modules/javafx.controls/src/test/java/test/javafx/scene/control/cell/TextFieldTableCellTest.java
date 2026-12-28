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
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldTableCell;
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

public class TextFieldTableCellTest {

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
     * Test for public static Callback<TableColumn<String>, TableCell<String>> forTableColumn()
     *
     **************************************************************************/


    @Test public void testStatic_forTableColumn_noArgs_ensureCellFactoryIsNotNull() {
        Callback<TableColumn<Object,String>, TableCell<Object,String>> cellFactory = TextFieldTableCell.forTableColumn();
        assertNotNull(cellFactory);
    }

    @Test public void testStatic_forTableColumn_noArgs_ensureCellFactoryCreatesCells() {
        Callback<TableColumn<Object,String>, TableCell<Object,String>> cellFactory = TextFieldTableCell.forTableColumn();

        TableColumn<Object,String> tableColumn = new TableColumn<>();
        TextFieldTableCell<Object,String> cell = (TextFieldTableCell<Object,String>)cellFactory.call(tableColumn);
        assertNotNull(cell);
    }

    @Test public void testStatic_forTableColumn_callback_ensureCellHasNonNullStringConverter() {
        Callback<TableColumn<Object,String>, TableCell<Object,String>> cellFactory = TextFieldTableCell.forTableColumn();

        TableColumn<Object,String> tableColumn = new TableColumn<>();
        TextFieldTableCell<Object,String> cell = (TextFieldTableCell<Object,String>)cellFactory.call(tableColumn);
        assertNotNull(cell.getConverter());
    }



    /**************************************************************************
     *
     * Test for public static <T> Callback<TableColumn<T>, TableCell<T>> forTableColumn(
     *       final StringConverter<T> converter)
     *
     **************************************************************************/


    @Test public void testStatic_forTableColumn_converter_ensureCellFactoryIsNotNull() {
        Callback<TableColumn<Object,Object>, TableCell<Object,Object>> cellFactory = TextFieldTableCell.forTableColumn(converter);
        assertNotNull(cellFactory);
    }

    @Test public void testStatic_forTableColumn_converter_ensureCellFactoryCreatesCells() {
        Callback<TableColumn<Object,Object>, TableCell<Object,Object>> cellFactory = TextFieldTableCell.forTableColumn(converter);

        TableColumn<Object,Object> tableColumn = new TableColumn<>();
        TextFieldTableCell<Object,Object> cell = (TextFieldTableCell<Object,Object>)cellFactory.call(tableColumn);
        assertNotNull(cell);
    }

    @Test public void testStatic_forTableColumn_converter_ensureCellHasSetStringConverter() {
        Callback<TableColumn<Object,Object>, TableCell<Object,Object>> cellFactory = TextFieldTableCell.forTableColumn(converter);

        TableColumn<Object,Object> tableColumn = new TableColumn<>();
        TextFieldTableCell<Object,Object> cell = (TextFieldTableCell<Object,Object>)cellFactory.call(tableColumn);
        assertNotNull(cell.getConverter());
        assertEquals(converter, cell.getConverter());
    }



    /**************************************************************************
     *
     * Constructor tests for default constructor
     *
     **************************************************************************/

    @Test public void testConstructor_noArgs_defaultStringConverterIsNull() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>();
        assertNull(cell.getConverter());
    }

    @Test public void testConstructor_noArgs_defaultStyleClass() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>();
        assertTrue(cell.getStyleClass().contains("text-field-table-cell"));
    }

    @Test public void testConstructor_noArgs_defaultGraphicIsNull() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>();
        assertNull(cell.getGraphic());
    }


    /**************************************************************************
     *
     * Constructor tests for one-arg constructor
     *
     **************************************************************************/

    @Test public void testConstructor_converter_defaultStringConverterIsNotNull() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>(converter);
        assertNotNull(cell.getConverter());
    }

    @Test public void testConstructor_converter_defaultStyleClass() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>(converter);
        assertTrue(cell.getStyleClass().contains("text-field-table-cell"));
    }

    @Test public void testConstructor_converter_defaultGraphicIsACheckBox() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>(converter);
        assertNull(cell.getGraphic());
    }


    /**************************************************************************
     *
     * updateItem tests
     *
     **************************************************************************/

    @Test public void test_updateItem_isEmpty_graphicIsNull() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>();
        cell.updateItem("TEST", true);
        assertNull(cell.getGraphic());
    }

    @Test public void test_updateItem_isEmpty_textIsNull() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>();
        cell.updateItem("TEST", true);
        assertNull(cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>();
        cell.updateItem("TEST", false);
        assertNotNull(cell.getText());
        assertEquals("TEST", cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull_nullConverter() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>();
        cell.setConverter(null);
        cell.updateItem("TEST", false);
        assertNotNull(cell.getText());
        assertEquals("TEST", cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull_nonNullConverter() {
        TextFieldTableCell<?,Object> cell = new TextFieldTableCell<>();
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
        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
        cell.setEditable(false);
        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableViewEditableIsFalse_isEmpty() {
        TableView tableView = new TableView();
        tableView.setEditable(false);
        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
        cell.updateTableView(tableView);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableViewEditableIsTrue_isEmpty() {
        TableColumn tc = new TableColumn();
        TableView tableView = new TableView();
        tableView.setEditable(true);
        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
        cell.updateTableView(tableView);
        cell.updateTableColumn(tc);

        tableView.edit(0, tc);
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

//    @Test public void test_startEdit_tableColumnEditableIsTrue_cellEditableIsTrue_isEmpty() {
//        TableColumn tc = new TableColumn();
//        TableView tableView = new TableView(FXCollections.observableArrayList("TEST"));
//        tableView.getColumns().add(tc);
//        tableView.setEditable(true);
//        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
//        cell.updateTableView(tableView);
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
        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
        cell.updateItem("TEST", false);
        cell.setEditable(false);
        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableColumnEditableIsFalse_isNotEmpty() {
        TableColumn<Object,Object> tableColumn = new TableColumn<>();
        tableColumn.setEditable(false);
        TableView tableView = new TableView(FXCollections.observableArrayList("TEST"));
        tableView.getColumns().add(tableColumn);
        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
        cell.updateTableColumn(tableColumn);
        cell.updateTableView(tableView);
        cell.updateItem("TEST", false);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableViewEditableIsTrue_isNotEmpty() {
        TableColumn tc = new TableColumn();
        TableView tableView = new TableView(FXCollections.observableArrayList("TEST"));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);
        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
        cell.updateTableView(tableView);
        cell.updateIndex(0);
        cell.updateTableColumn(tc);

        tableView.edit(0, tc);
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());
    }

    @Test public void test_startEdit_tableColumnEditableIsTrue_cellEditableIsTrue_isNotEmpty() {
        TableColumn tc = new TableColumn();
        TableView tableView = new TableView(FXCollections.observableArrayList("TEST"));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);
        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
        cell.updateTableView(tableView);
        cell.updateIndex(0);
        cell.updateTableColumn(tc);
        cell.setEditable(true);

        tableView.edit(0, tc);
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());
    }

    // --- cancel edit
    @Test public void test_cancelEdit_usingCellCancelEdit() {
        TableColumn tc = new TableColumn();
        TableView tableView = new TableView(FXCollections.observableArrayList("TEST"));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);
        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
        cell.updateTableView(tableView);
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
        TableColumn tc = new TableColumn();
        TableView tableView = new TableView(FXCollections.observableArrayList("TEST"));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);
        TextFieldTableCell<Object,Object> cell = new TextFieldTableCell<>();
        cell.updateTableView(tableView);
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

        TableColumn<String, String> tc = new TableColumn<>();
        tc.setCellValueFactory(_ -> new ReadOnlyStringWrapper(text));
        tc.setCellFactory(TextFieldTableCell.forTableColumn());

        TableView<String> tableView = new TableView<>(FXCollections.observableArrayList("TEST"));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);

        stageLoader = new StageLoader(tableView);

        tableView.edit(0, tc);

        Toolkit.getToolkit().firePulse();

        IndexedCell<String> cell = VirtualFlowTestUtils.getCell(tableView, 0, 0);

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
        TableView<String> tableView = showAndEditSecondRow();

        tableView.getItems().removeFirst();
        Toolkit.getToolkit().firePulse();

        assertEquals(List.of("B", "C", "D"), tableView.getItems());
    }

    @Test
    public void testAddRowAboveCancelsEdit() {
        TableView<String> tableView = showAndEditSecondRow();

        tableView.getItems().addFirst("New");
        Toolkit.getToolkit().firePulse();

        assertEquals(List.of("New", "A", "B", "C", "D"), tableView.getItems());
    }

    @Test
    public void testEditOtherRowWritesIntoEditedItem() {
        TableView<String> tableView = showAndEditSecondRow();

        tableView.edit(3, tableView.getColumns().getFirst());

        assertEquals(List.of("A", "X", "C", "D"), tableView.getItems());
    }

    @Test
    public void testEditNoneWritesIntoEditedItem() {
        TableView<String> tableView = showAndEditSecondRow();

        tableView.edit(-1, null);

        assertEquals(List.of("A", "X", "C", "D"), tableView.getItems());
    }

    @Test
    public void testReusedCellWritesIntoEditedItem() {
        TableView<String> tableView = showAndEditSecondRow();

        VirtualFlowTestUtils.getCell(tableView, 1, 0).updateIndex(3);

        assertEquals(List.of("A", "X", "C", "D"), tableView.getItems());
    }

    @Test
    public void testSetItemsCancelsEdit() {
        TableView<String> tableView = showAndEditSecondRow();
        IndexedCell<String> cell = VirtualFlowTestUtils.getCell(tableView, 1, 0);

        tableView.setItems(FXCollections.observableArrayList("E", "F", "G", "H"));

        assertFalse(cell.isEditing());
        assertEquals(List.of("E", "F", "G", "H"), tableView.getItems());
    }

    @Test
    public void testRemoveRowBelowCommitsEdit() {
        TableView<String> tableView = showAndEditSecondRow();

        tableView.getItems().remove(3);

        assertEquals(List.of("A", "X", "C"), tableView.getItems());
    }

    @Test
    public void testSameIndexKeepsEditorText() {
        TableView<String> tableView = showAndEditSecondRow();
        IndexedCell<String> cell = VirtualFlowTestUtils.getCell(tableView, 1, 0);

        TableColumn<String, String> tc = (TableColumn<String, String>) tableView.getColumns().getFirst();
        tc.setCellValueFactory(_ -> new ReadOnlyStringWrapper("Other"));
        cell.updateIndex(1);

        assertTrue(cell.isEditing());
        assertEquals("X", ((TextField) cell.getGraphic()).getText());
    }

    /**
     * Shows the rows A, B, C and D.
     * Starts editing B and changes the text to X.
     */
    private TableView<String> showAndEditSecondRow() {
        TableColumn<String, String> tc = new TableColumn<>();
        tc.setCellValueFactory(f -> new ReadOnlyStringWrapper(f.getValue()));
        tc.setCellFactory(TextFieldTableCell.forTableColumn());

        TableView<String> tableView = new TableView<>(FXCollections.observableArrayList("A", "B", "C", "D"));
        tc.setOnEditCommit(event -> tableView.getItems().set(event.getTablePosition().getRow(), event.getNewValue()));
        tableView.getColumns().add(tc);
        tableView.setEditable(true);

        stageLoader = new StageLoader(tableView);

        tableView.edit(1, tableView.getColumns().getFirst());
        IndexedCell<String> cell = VirtualFlowTestUtils.getCell(tableView, 1, 0);
        assertTrue(cell.isEditing());
        ((TextField) cell.getGraphic()).setText("X");
        return tableView;
    }
}
