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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.sun.javafx.tk.Toolkit;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.util.Callback;
import javafx.util.StringConverter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import test.com.sun.javafx.scene.control.infrastructure.StageLoader;
import test.com.sun.javafx.scene.control.infrastructure.VirtualFlowTestUtils;

public class TextFieldListCellTest {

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
     * Test for public static Callback<ListView<String>, ListCell<String>> forListView()
     *
     **************************************************************************/


    @Test public void testStatic_forListView_noArgs_ensureCellFactoryIsNotNull() {
        Callback<ListView<String>, ListCell<String>> cellFactory = TextFieldListCell.forListView();
        assertNotNull(cellFactory);
    }

    @Test public void testStatic_forListView_noArgs_ensureCellFactoryCreatesCells() {
        Callback<ListView<String>, ListCell<String>> cellFactory = TextFieldListCell.forListView();

        ListView<String> listView = new ListView<>();
        TextFieldListCell<String> cell = (TextFieldListCell<String>)cellFactory.call(listView);
        assertNotNull(cell);
    }

    @Test public void testStatic_forListView_callback_ensureCellHasNonNullStringConverter() {
        Callback<ListView<String>, ListCell<String>> cellFactory = TextFieldListCell.forListView();

        ListView<String> listView = new ListView<>();
        TextFieldListCell<String> cell = (TextFieldListCell<String>)cellFactory.call(listView);
        assertNotNull(cell.getConverter());
    }



    /**************************************************************************
     *
     * Test for public static <T> Callback<ListView<T>, ListCell<T>> forListView(
     *       final StringConverter<T> converter)
     *
     **************************************************************************/


    @Test public void testStatic_forListView_converter_ensureCellFactoryIsNotNull() {
        Callback<ListView<Object>, ListCell<Object>> cellFactory = TextFieldListCell.forListView(converter);
        assertNotNull(cellFactory);
    }

    @Test public void testStatic_forListView_converter_ensureCellFactoryCreatesCells() {
        Callback<ListView<Object>, ListCell<Object>> cellFactory = TextFieldListCell.forListView(converter);

        ListView<Object> listView = new ListView<>();
        TextFieldListCell<Object> cell = (TextFieldListCell<Object>)cellFactory.call(listView);
        assertNotNull(cell);
    }

    @Test public void testStatic_forListView_converter_ensureCellHasSetStringConverter() {
        Callback<ListView<Object>, ListCell<Object>> cellFactory = TextFieldListCell.forListView(converter);

        ListView<Object> listView = new ListView<>();
        TextFieldListCell<Object> cell = (TextFieldListCell<Object>)cellFactory.call(listView);
        assertNotNull(cell.getConverter());
        assertEquals(converter, cell.getConverter());
    }



    /**************************************************************************
     *
     * Constructor tests for default constructor
     *
     **************************************************************************/

    @Test public void testConstructor_noArgs_defaultStringConverterIsNull() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        assertNull(cell.getConverter());
    }

    @Test public void testConstructor_noArgs_defaultStyleClass() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        assertTrue(cell.getStyleClass().contains("text-field-list-cell"));
    }

    @Test public void testConstructor_noArgs_defaultGraphicIsNull() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        assertNull(cell.getGraphic());
    }


    /**************************************************************************
     *
     * Constructor tests for one-arg constructor
     *
     **************************************************************************/

    @Test public void testConstructor_converter_defaultStringConverterIsNotNull() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>(converter);
        assertNotNull(cell.getConverter());
    }

    @Test public void testConstructor_converter_defaultStyleClass() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>(converter);
        assertTrue(cell.getStyleClass().contains("text-field-list-cell"));
    }

    @Test public void testConstructor_converter_defaultGraphicIsACheckBox() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>(converter);
        assertNull(cell.getGraphic());
    }


    /**************************************************************************
     *
     * updateItem tests
     *
     **************************************************************************/

    @Test public void test_updateItem_isEmpty_graphicIsNull() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.updateItem("TEST", true);
        assertNull(cell.getGraphic());
    }

    @Test public void test_updateItem_isEmpty_textIsNull() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.updateItem("TEST", true);
        assertNull(cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.updateItem("TEST", false);
        assertNotNull(cell.getText());
        assertEquals("TEST", cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull_nullConverter() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.setConverter(null);
        cell.updateItem("TEST", false);
        assertNotNull(cell.getText());
        assertEquals("TEST", cell.getText());
    }

    @Test public void test_updateItem_isNotEmpty_textIsNotNull_nonNullConverter() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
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
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.setEditable(false);
        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_listViewEditableIsFalse_isEmpty() {
        ListView listView = new ListView();
        listView.setEditable(false);
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.updateListView(listView);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_listViewEditableIsTrue_isEmpty() {
        ListView listView = new ListView();
        listView.setEditable(true);
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.updateListView(listView);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_listViewEditableIsTrue_cellEditableIsTrue_isEmpty() {
        ListView listView = new ListView();
        listView.setEditable(true);
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.setEditable(true);
        cell.updateListView(listView);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    // --- is Not Empty
    @Test public void test_startEdit_cellEditableIsFalse_isNotEmpty() {
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.updateItem("TEST", false);
        cell.setEditable(false);
        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_listViewEditableIsFalse_isNotEmpty() {
        ListView listView = new ListView();
        listView.setEditable(false);
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.updateListView(listView);
        cell.updateItem("TEST", false);

        cell.startEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test public void test_startEdit_listViewEditableIsTrue_isNotEmpty() {
        ListView listView = new ListView();
        listView.setEditable(true);
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.updateListView(listView);
        cell.updateItem("TEST", false);

        cell.startEdit();
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());
    }

    @Test public void test_startEdit_listViewEditableIsTrue_cellEditableIsTrue_isNotEmpty() {
        ListView listView = new ListView();
        listView.setEditable(true);
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.setEditable(true);
        cell.updateListView(listView);
        cell.updateItem("TEST", false);

        cell.startEdit();
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());
    }

    // --- cancel edit
    @Test public void test_cancelEdit() {
        ListView listView = new ListView();
        listView.setEditable(true);
        TextFieldListCell<Object> cell = new TextFieldListCell<>();
        cell.updateListView(listView);
        cell.updateItem("TEST", false);

        cell.startEdit();
        assertTrue(cell.isEditing());
        assertNotNull(cell.getGraphic());

        cell.cancelEdit();
        assertFalse(cell.isEditing());
        assertNull(cell.getGraphic());
    }

    @Test
    public void testRemoveRowAboveCancelsEdit() {
        ListView<String> listView = showAndEditSecondRow();

        listView.getItems().removeFirst();
        Toolkit.getToolkit().firePulse();

        assertEquals(List.of("B", "C", "D"), listView.getItems());
    }

    @Test
    public void testAddRowAboveCancelsEdit() {
        ListView<String> listView = showAndEditSecondRow();

        listView.getItems().addFirst("New");
        Toolkit.getToolkit().firePulse();

        assertEquals(List.of("New", "A", "B", "C", "D"), listView.getItems());
    }

    @Test
    public void testEditOtherRowWritesIntoEditedItem() {
        ListView<String> listView = showAndEditSecondRow();

        listView.edit(3);

        assertEquals(List.of("A", "X", "C", "D"), listView.getItems());
    }

    @Test
    public void testEditNoneWritesIntoEditedItem() {
        ListView<String> listView = showAndEditSecondRow();

        listView.edit(-1);

        assertEquals(List.of("A", "X", "C", "D"), listView.getItems());
    }

    @Test
    public void testReusedCellWritesIntoEditedItem() {
        ListView<String> listView = showAndEditSecondRow();

        VirtualFlowTestUtils.getCell(listView, 1).updateIndex(3);

        assertEquals(List.of("A", "X", "C", "D"), listView.getItems());
    }

    @Test
    public void testSetItemsCancelsEdit() {
        ListView<String> listView = showAndEditSecondRow();
        IndexedCell<String> cell = VirtualFlowTestUtils.getCell(listView, 1);

        listView.setItems(FXCollections.observableArrayList("E", "F", "G", "H"));

        assertFalse(cell.isEditing());
        assertEquals(List.of("E", "F", "G", "H"), listView.getItems());
    }

    @Test
    public void testRemoveRowBelowCommitsEdit() {
        ListView<String> listView = showAndEditSecondRow();

        listView.getItems().remove(3);

        assertEquals(List.of("A", "X", "C"), listView.getItems());
    }

    /**
     * Shows the rows A, B, C and D.
     * Starts editing B and changes the text to X.
     */
    private ListView<String> showAndEditSecondRow() {
        ListView<String> listView = new ListView<>(FXCollections.observableArrayList("A", "B", "C", "D"));
        listView.setEditable(true);
        listView.setCellFactory(TextFieldListCell.forListView());

        stageLoader = new StageLoader(listView);

        listView.edit(1);
        IndexedCell<String> cell = VirtualFlowTestUtils.getCell(listView, 1);
        assertTrue(cell.isEditing());
        ((TextField) cell.getGraphic()).setText("X");
        return listView;
    }
}
