/*
 * Copyright (c) 2011, 2024, Oracle and/or its affiliates. All rights reserved.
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

package test.javafx.scene.control.skin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.sun.javafx.PlatformUtil;
import com.sun.javafx.scene.control.behavior.MnemonicInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.SkinBaseShim;
import javafx.scene.control.skin.LabelSkin;
import javafx.scene.control.skin.LabelSkinBaseShim;
import javafx.scene.control.skin.LabeledSkinBaseShim;
import javafx.scene.effect.BlendMode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.Mnemonic;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.sun.javafx.scene.control.skin.Utils;
import com.sun.javafx.tk.Toolkit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import test.com.sun.javafx.scene.control.infrastructure.StageLoader;

/**
 * Need to test:
 *  - String truncation works correctly
 *  - min/max/pref width/height when multiline text is turned on
 */
public class LabelSkinTest {
    private Label label;
    private LabelSkinMock skin;
    private Text text;
    private StageLoader stageLoader;

    @BeforeEach
    public void setup() {
        label = new Label();
        skin = new LabelSkinMock(label);
        // Set some padding so that any places where padding was being
        // computed but wasn't expected will be caught.
        label.setPadding(new Insets(10, 10, 10, 10));
        label.setSkin(skin);
        // It so happens that a brand new LabelSkin on a plain Label
        // will have as its only child the Text node
        text = (Text) SkinBaseShim.getChildren(skin).get(0);
    }

    @AfterEach
    public void teardown() {
        if (stageLoader != null) {
            stageLoader.dispose();
            stageLoader = null;
        }
    }

    /****************************************************************************
     *                                                                          *
     * Tests for change notification                                            *
     *                                                                          *
     ***************************************************************************/

    @Test public void sizeChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.widthProperty());
        skin.addWatchedProperty(label.heightProperty());
        assertFalse(skin.propertyChanged); // sanity check
        label.resize(500, label.getHeight());
        assertTrue(skin.propertyChanged);
        assertEquals(1, skin.propertyChangeCount); // sanity check
        label.resize(label.getWidth(), label.prefHeight(label.getWidth()));
        assertEquals(2, skin.propertyChangeCount); // sanity check
    }

    @Test public void textFillChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.textFillProperty());
        label.setTextFill(Color.PURPLE);
        assertTrue(skin.propertyChanged);
    }

    @Test public void fontChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.fontProperty());
        final Font f = Font.font("Arial", 64);
        label.setFont(f);
        assertTrue(skin.propertyChanged);
    }

    @Test public void graphicChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.graphicProperty());
        label.setGraphic(new Rectangle());
        assertTrue(skin.propertyChanged);
    }

    @Test public void contentDisplayChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.contentDisplayProperty());
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        assertTrue(skin.propertyChanged);
    }

    @Test public void graphicTextGapChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.graphicTextGapProperty());
        label.setGraphicTextGap(60.34);
        assertTrue(skin.propertyChanged);
    }

    @Test public void hposChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.alignmentProperty());
        label.setAlignment(Pos.CENTER_RIGHT);
        label.setAlignment(Pos.CENTER_RIGHT);
        assertTrue(skin.propertyChanged);
    }

    @Test public void vposChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.alignmentProperty());
        label.setAlignment(Pos.TOP_CENTER);
        assertTrue(skin.propertyChanged);
    }

    @Test public void lineSpacingChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.lineSpacingProperty());
        label.setLineSpacing(1.0);
        assertTrue(skin.propertyChanged);
    }

    @Test public void textChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.textProperty());
        label.setText("Bust my buffers!");
        assertTrue(skin.propertyChanged);
    }

    @Test public void textAlignmentChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.textAlignmentProperty());
        label.setTextAlignment(TextAlignment.JUSTIFY);
        assertTrue(skin.propertyChanged);
    }

    @Test public void textOverrunChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.textOverrunProperty());
        label.setTextOverrun(OverrunStyle.CENTER_WORD_ELLIPSIS);
        assertTrue(skin.propertyChanged);
    }

    @Test public void wrapTextChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.wrapTextProperty());
        label.setWrapText(true);
        assertTrue(skin.propertyChanged);
    }

    @Test public void underlineChangesOnLabelShouldInvoke_handleControlPropertyChanged() {
        skin.addWatchedProperty(label.underlineProperty());
        label.setUnderline(true);
        assertTrue(skin.propertyChanged);
    }

    @Test public void uninterestingChangesOnLabelShouldNotInvoke_handleControlPropertyChanged() {
        label.setBlendMode(BlendMode.BLUE);
        assertFalse(skin.propertyChanged);
    }

    /****************************************************************************
     *                                                                          *
     * Tests for invalidation. When each of various properties change, we need  *
     * to invalidate some state, such as via requestLayout().                   *
     *                                                                          *
     ***************************************************************************/

    @Test public void graphicLayoutBoundsChangeShouldInvalidateLayoutAndDisplayText() {
        final Rectangle r = new Rectangle(20, 20);
        label.setGraphic(r);
        label.layout();
        skin.updateDisplayedText();

        r.setWidth(30);
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
    }

    @Test public void widthChangesOnLabelShouldInvalidateLayoutAndDisplayText() {
        label.layout();
        skin.updateDisplayedText();

        label.resize(500, label.getHeight());
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
    }

    @Test public void widthChangesWhenWrapTextIsTrueUpdatesTheWrappingWidth() {
        // Assert that the wrapping width changes with the label width if wrapText is true.
        // However, this will only be required if the longest line in the text is itself
        // wider than the label's available width.
        label.setText("A long line which is wider than 100 pixels.");
        label.setWrapText(true);
        label.autosize();
        //label.layout();
        skin.updateDisplayedText();

        final double oldWrappingWidth = text.getWrappingWidth();
        label.resize(100, label.getHeight());
        skin.updateDisplayedText();
        assertFalse(oldWrappingWidth == text.getWrappingWidth());
        assertTrue(text.getWrappingWidth() > 0);
    }

    @Test public void widthChangesWhenWrapTextIsFalseKeepsWrappingWidthAtZero() {
        label.layout();
        skin.updateDisplayedText();

        label.resize(500, label.getHeight());
        assertEquals(0, text.getWrappingWidth(), 0);
    }

    @Test public void fontChangesOnLabelShouldInvalidateLayoutAndDisplayTextAndEllipsesWidthAndTextWidth() {
        label.layout();
        skin.updateDisplayedText();

        label.setFont(Font.font("Arial", 37));
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
        assertEquals(Double.NEGATIVE_INFINITY, skin.get_textWidth(), 0);
        assertEquals(Double.NEGATIVE_INFINITY, skin.get_ellipsisWidth(), 0);
    }

    @Test public void graphicChangesOnLabelShouldInvalidateLayoutAndDisplayText() {
        label.layout();
        skin.updateDisplayedText();

        label.setGraphic(new Rectangle(20, 20));
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
    }

    @Test public void contentDisplayChangesOnLabelShouldInvalidateLayoutAndDisplayText() {
        label.layout();
        skin.updateDisplayedText();

        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
    }

    @Test public void graphicTextGapChangesOnLabelShouldInvalidateLayoutAndDisplayText() {
        label.layout();
        skin.updateDisplayedText();

        label.setGraphicTextGap(8.37);
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
    }

    @Test public void hposChangesOnLabelShouldInvalidateLayout() {
        label.layout();
        skin.updateDisplayedText();

        label.setAlignment(Pos.CENTER_RIGHT);
        assertTrue(label.isNeedsLayout());
        assertFalse(skin.get_invalidText());
    }

    @Test public void vposChangesOnLabelShouldInvalidateLayout() {
        label.layout();
        skin.updateDisplayedText();

        label.setAlignment(Pos.TOP_CENTER);
        assertTrue(label.isNeedsLayout());
        assertFalse(skin.get_invalidText());
    }

    @Test public void lineSpacingChangesOnLabelShouldInvalidateLayoutAndDisplayText() {
        label.layout();
        skin.updateDisplayedText();

        label.setLineSpacing(1.0);
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
    }

    @Test public void textChangesOnLabelShouldInvalidateLayoutAndDisplayTextAndTextWidth() {
        label.layout();
        skin.updateDisplayedText();

        label.setText("Apples and Oranges");
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
        assertEquals(Double.NEGATIVE_INFINITY, skin.get_textWidth(), 0);
    }
// TODO(aim): changing textAlignment doesn't actually change Text layoutBounds
//
//    @Test public void textAlignmentChangesOnLabelShouldInvalidateLayout() {
//        label.layout();
//        skin.updateDisplayedText();
//
//        label.setTextAlignment(TextAlignment.JUSTIFY);
//        assertTrue(label.isNeedsLayout());
//        assertFalse(skin.invalidText());
//    }

    @Test public void textOverrunChangesOnLabelShouldInvalidateLayoutAndDisplayText() {
        label.layout();
        skin.updateDisplayedText();

        label.setTextOverrun(OverrunStyle.CENTER_WORD_ELLIPSIS);
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
    }

    @Test public void wrapTextChangesOnLabelShouldInvalidateLayoutAndDisplayTextAndWrappingWidth() {
        label.setText("A long line which is wider than 100 pixels.");
        label.resize(100, 30);
        label.layout();
        skin.updateDisplayedText();

        final double oldWrappingWidth = text.getWrappingWidth();
        label.setWrapText(true);
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
        assertFalse(oldWrappingWidth == text.getWrappingWidth());
        assertTrue(text.getWrappingWidth() > 0);
    }

    @Test public void underlineChangesOnLabelShouldInvalidateLayoutAndDisplayText() {
        label.layout();
        skin.updateDisplayedText();

        label.setUnderline(true);
        assertTrue(label.isNeedsLayout());
        assertTrue(skin.get_invalidText());
    }

    /****************************************************************************
     *                                                                          *
     * Tests for minWidth                                                       *
     *                                                                          *
     ***************************************************************************/

    @Test public void whenTextIsNullAndNoGraphic_computeMinWidth_ReturnsZero() {
        label.setPadding(new Insets(7, 7, 7, 7));
        label.setText(null);
        assertEquals(0.0 + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndNoGraphic_computeMinWidth_ReturnsZero() {
        label.setPadding(new Insets(7, 7, 7, 7));
        label.setText("");
        assertEquals(0.0 + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsShorterThanEllipsisAndNoGraphic_computeMinWidth_ReturnsTextWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        label.setText(".");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(skin.get_textWidth() + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsGreaterThanEllipsisAndNoGraphic_computeMinWidth_ReturnsEllipsisWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        label.setText("These are the times that try men's souls.");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(skin.get_ellipsisWidth() + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsUnmanaged_computeMinWidth_ReturnsZero() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        label.setText(null);
        assertEquals(0.0 + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsUnmanaged_computeMinWidth_ReturnsZero() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        label.setText("");
        assertEquals(0.0 + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsShorterThanEllipsisAndGraphicIsUnmanaged_computeMinWidth_ReturnsTextWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        label.setText(".");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(skin.get_textWidth() + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsGreaterThanEllipsisAndGraphicIsUnmanaged_computeMinWidth_ReturnsEllipsisWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        label.setText("These are the times that try men's souls.");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(skin.get_ellipsisWidth() + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSet_computeMinWidth_ReturnsGraphicWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setText(null);
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(23 + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSet_computeMinWidth_ReturnsGraphicWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setText("");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(23 + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsShorterThanEllipsisAndGraphicIsSetAndContentDisplayIsLEFT_computeMinWidth_ReturnsGraphicWidthPlusGraphicTextGapPlusTextWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        label.setText(".");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(23 + 2 + skin.get_textWidth() + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsLongThanEllipsisAndGraphicIsSetAndContentDisplayIsLEFT_computeMinWidth_ReturnsGraphicWidthPlusGraphicTextGapPlusEllipsisWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        label.setText("Wherefore art thou Romeo?");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(23 + 2 + skin.get_ellipsisWidth() + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsShorterThanEllipsisAndGraphicIsSetAndContentDisplayIsRIGHT_computeMinWidth_ReturnsGraphicWidthPlusGraphicTextGapPlusTextWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        label.setText(".");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(23 + 2 + skin.get_textWidth() + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsLongThanEllipsisAndGraphicIsSetAndContentDisplayIsRIGHT_computeMinWidth_ReturnsGraphicWidthPlusGraphicTextGapPlusEllipsisWidth() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        label.setText("Wherefore art thou Romeo?");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(23 + 2 + skin.get_ellipsisWidth() + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsShorterThanEllipsisAndGraphicIsSetAndContentDisplayIsCENTER_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setText(".");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(Math.max(23, skin.get_textWidth()) + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsLongThanEllipsisAndGraphicIsSetAndContentDisplayIsCENTER_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setText("Wherefore art thou Romeo?");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(Math.max(23, skin.get_ellipsisWidth()) + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsShorterThanEllipsisAndGraphicIsSetAndContentDisplayIsTOP_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setText(".");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(Math.max(23, skin.get_textWidth()) + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsLongThanEllipsisAndGraphicIsSetAndContentDisplayIsTOP_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setText("Wherefore art thou Romeo?");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(Math.max(23, skin.get_ellipsisWidth()) + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsShorterThanEllipsisAndGraphicIsSetAndContentDisplayIsBOTTOM_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setText(".");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(Math.max(23, skin.get_textWidth()) + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsLongThanEllipsisAndGraphicIsSetAndContentDisplayIsBOTTOM_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setText("Wherefore art thou Romeo?");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(Math.max(23, skin.get_ellipsisWidth()) + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsShorterThanEllipsisAndGraphicIsSetAndContentDisplayIsGRAPHIC_ONLY_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(3, 3);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setText(".");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(3 + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsLongThanEllipsisAndGraphicIsSetAndContentDisplayIsGRAPHIC_ONLY_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(3, 3);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setText("Wherefore art thou Romeo?");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(3 + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsShorterThanEllipsisAndGraphicIsSetAndContentDisplayIsTEXT_ONLY_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(230, 230);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        label.setText(".");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(skin.get_textWidth() + 14, label.minWidth(-1), 0);
    }

    @Test public void whenTextIsLongThanEllipsisAndGraphicIsSetAndContentDisplayIsTEXT_ONLY_computeMinWidth_ReturnsRightAnswer() {
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(230, 230);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        label.setText("Wherefore art thou Romeo?");
        assertTrue(label.minWidth(-1) >= 0);
        assertEquals(skin.get_ellipsisWidth() + 14, label.minWidth(-1), 0);
    }

    /****************************************************************************
     *                                                                          *
     * Tests for minHeight                                                      *
     *                                                                          *
     ***************************************************************************/

    @Test public void whenTextIsNullAndNoGraphic_computeMinHeight_ReturnsSingleLineStringHeight() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(lineHeight + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndNoGraphic_computeMinHeight_ReturnsSingleLineStringHeight() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(lineHeight + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndNoGraphic_computeMinHeight_ReturnsSingleLineStringHeight() {
        label.setText("Howdy Pardner");
        label.setPadding(new Insets(7, 7, 7, 7));
        assertTrue(label.minHeight(-1) >= 0);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(lineHeight + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndUnmanagedGraphic_computeMinHeight_ReturnsSingleLineStringHeight() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(lineHeight + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndUnmanagedGraphic_computeMinHeight_ReturnsSingleLineStringHeight() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(lineHeight + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndUnmanagedGraphic_computeMinHeight_ReturnsSingleLineStringHeight() {
        label.setText("Howdy Pardner");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertTrue(label.minHeight(-1) >= 0);
        assertEquals(lineHeight + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithTOPContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TOP);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(23 + lineHeight + 2 + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTOPContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TOP);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(23 + lineHeight + 2 + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTOPContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setGraphicTextGap(2);
        label.setContentDisplay(ContentDisplay.TOP);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(23 + lineHeight + 2 + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithRIGHTContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(Math.max(23, lineHeight) + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithRIGHTContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(Math.max(23, lineHeight) + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithRIGHTContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(Math.max(23, lineHeight) + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithBOTTOMContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(23 + lineHeight + 2 + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithBOTTOMContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(23 + lineHeight + 2 + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithBOTTOMContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setGraphicTextGap(2);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(23 + lineHeight + 2 + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithLEFTContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(Math.max(23, lineHeight) + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithLEFTContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(Math.max(23, lineHeight) + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithLEFTContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(Math.max(23, lineHeight) + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithCENTERContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(Math.max(23, lineHeight) + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithCENTERContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(Math.max(23, lineHeight) + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithCENTERContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(Math.max(23, lineHeight) + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertEquals(23 + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertEquals(23 + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertEquals(23 + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithTEXT_ONLYContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(lineHeight + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTEXT_ONLYContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(lineHeight + 14, label.minHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTEXT_ONLYContentDisplay_computeMinHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(lineHeight + 14, label.minHeight(-1), 0);
    }

    /****************************************************************************
     *                                                                          *
     * Tests for prefWidth                                                      *
     *                                                                          *
     ***************************************************************************/

    @Test public void whenTextIsNullAndNoGraphic_computePrefWidth_ReturnsPadding() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndNoGraphic_computePrefWidth_ReturnsPadding() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndNoGraphic_computePrefWidth_ReturnsTextWidthPlusPadding() {
        label.setText("Lollipop");
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Lollipop", 0);
        assertEquals(14 + textWidth, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndUnmanagedGraphic_computePrefWidth_ReturnsPadding() {
        label.setText(null);
        Rectangle r = new Rectangle(0, 0, 50, 50);
        r.setManaged(false);
        label.setGraphic(r);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndUnmanagedGraphic_computePrefWidth_ReturnsPadding() {
        label.setText("");
        Rectangle r = new Rectangle(0, 0, 50, 50);
        r.setManaged(false);
        label.setGraphic(r);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndUnmanagedGraphic_computePrefWidth_ReturnsTextWidthPlusPadding() {
        label.setText("Lollipop");
        Rectangle r = new Rectangle(0, 0, 50, 50);
        r.setManaged(false);
        label.setGraphic(r);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Lollipop", 0);
        assertEquals(14 + textWidth, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithTOPContentDisplay_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTOPContentDisplay_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTOPContentDisplayAndGraphicIsWider_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Lollipop");
        label.setGraphic(new Rectangle(0, 0, 200, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 200, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTOPContentDisplayAndTextIsWider_computePrefWidth_ReturnsTextWidthPlusPadding() {
        label.setText("This is the right place");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "This is the right place", 0);
        assertEquals(14 + textWidth, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithRIGHTContentDisplay_computePrefWidth_ReturnsGraphicPlusPaddingNotIncludingGap() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.RIGHT);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(20 + 14, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithRIGHTContentDisplay_computePrefWidth_ReturnsGraphicPlusPaddingNotIncludingGap() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.RIGHT);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(20 + 14, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithRIGHTContentDisplay_computePrefWidth_ReturnsTextWidthPlusGraphicWidthPlusGapPlusPadding() {
        label.setText("Howdy");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.RIGHT);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Howdy", 0);
        assertEquals(14 + textWidth + 6.5 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithBOTTOMContentDisplay_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithBOTTOMContentDisplay_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithBOTTOMContentDisplayAndGraphicIsWider_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Lollipop");
        label.setGraphic(new Rectangle(0, 0, 200, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 200, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithBOTTOMContentDisplayAndTextIsWider_computePrefWidth_ReturnsTextWidthPlusPadding() {
        label.setText("This is the right place");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "This is the right place", 0);
        assertEquals(14 + textWidth, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithLEFTContentDisplay_computePrefWidth_ReturnsGraphicPlusPaddingNotIncludingGap() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.LEFT);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(20 + 14, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithLEFTContentDisplay_computePrefWidth_ReturnsGraphicPlusPaddingNotIncludingGap() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.LEFT);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(20 + 14, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithLEFTContentDisplay_computePrefWidth_ReturnsTextWidthPlusGraphicWidthPlusGapPlusPadding() {
        label.setText("Howdy");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.LEFT);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Howdy", 0);
        assertEquals(14 + textWidth + 6.5 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithCENTERContentDisplay_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithCENTERContentDisplay_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithCENTERContentDisplayAndGraphicIsWider_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Lollipop");
        label.setGraphic(new Rectangle(0, 0, 200, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 200, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithCENTERContentDisplayAndTextIsWider_computePrefWidth_ReturnsTextWidthPlusPadding() {
        label.setText("This is the right place");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "This is the right place", 0);
        assertEquals(14 + textWidth, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithGRAPHIC_ONLYContentDisplayAndGraphicIsWider_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Howdy");
        label.setGraphic(new Rectangle(0, 0, 200, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 200, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithGRAPHIC_ONLYContentDisplayAndTextIsWider_computePrefWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Tally ho, off to the races");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.prefWidth(-1), 0);
    }

    // TODO should this include the gap??
    @Test public void whenTextIsNullAndGraphicIsSetWithTEXT_ONLYContentDisplay_computePrefWidth_ReturnsPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.prefWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTEXT_ONLYContentDisplay_computePrefWidth_ReturnsPadding() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.prefWidth(-1), 0);
    }

    // TODO should this include the gap? I guess not, otherwise our gap would have to default to 0
    @Test public void whenTextIsSetAndGraphicIsSetWithTEXT_ONLYContentDisplay_computePrefWidth_ReturnsTextWidthPlusPadding() {
        label.setText("Yippee Skippee");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Yippee Skippee", 0);
        assertEquals(14 + textWidth, label.prefWidth(-1), 0);
    }

    /****************************************************************************
     *                                                                          *
     * Tests for prefHeight                                                     *
     *                                                                          *
     ***************************************************************************/

    @Test public void whenTextHasNewlines_computePrefHeight_IncludesTheMultipleLinesInThePrefHeight() {
        label.setText("This\nis a test\nof the emergency\nbroadcast system.\nThis is only a test");
        label.setPadding(new Insets(0, 0, 0, 0));
        final double singleLineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        final double height = label.prefHeight(-1);
        assertTrue(height >= singleLineHeight * 5);
    }

    @Test public void whenTextHasNewlinesAndPositiveLineSpacing_computePrefHeight_IncludesTheMultipleLinesAndLineSpacingInThePrefHeight() {
        label.setLineSpacing(2);
        label.setText("This\nis a test\nof the emergency\nbroadcast system.\nThis is only a test");
        label.setPadding(new Insets(0, 0, 0, 0));
        final double singleLineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        final double expectedHeight = singleLineHeight * 5 + label.getLineSpacing() * 5 - label.getLineSpacing();
        final double height = label.prefHeight(-1);
        assertEquals(expectedHeight, height, 0);
    }

    @Test public void whenTextHasNewlinesAndNegativeLineSpacing_computePrefHeight_IncludesTheMultipleLinesAndLineSpacingInThePrefHeight() {
        label.setLineSpacing(-2);
        label.setText("This\nis a test\nof the emergency\nbroadcast system.\nThis is only a test");
        label.setPadding(new Insets(0, 0, 0, 0));
        final double singleLineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        final double expectedHeight = singleLineHeight * 5 + label.getLineSpacing() * 5 - label.getLineSpacing();
        final double height = label.prefHeight(-1);
        assertEquals(expectedHeight, height, 0);
    }

    @Test public void whenTextHasNewlinesAfterPreviousComputationOf_computePrefHeight_IncludesTheMultipleLinesInThePrefHeight() {
        label.setText("This is a test");
        final double oldPrefHeight = label.prefHeight(-1);
        label.setText("This\nis a test\nof the emergency\nbroadcast system.\nThis is only a test");
        final double newPrefHeight = label.prefHeight(-1);
        assertTrue(oldPrefHeight != newPrefHeight);
    }

    @Test public void whenTextIsNullAndNoGraphic_computePrefHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndNoGraphic_computePrefHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndNoGraphic_computePrefHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText("Howdy Pardner");
        label.setPadding(new Insets(7, 7, 7, 7));
        assertTrue(label.prefHeight(-1) >= 0);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndUnmanagedGraphic_computePrefHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndUnmanagedGraphic_computePrefHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndUnmanagedGraphic_computePrefHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText("Howdy Pardner");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertTrue(label.prefHeight(-1) >= 0);
        assertEquals(14 + lineHeight, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithTOPContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TOP);
        assertEquals(14 + 23, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTOPContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TOP);
        assertEquals(14 + 23, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTOPContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setGraphicTextGap(2);
        label.setContentDisplay(ContentDisplay.TOP);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + 23 + lineHeight + 2, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithRIGHTContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithRIGHTContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithRIGHTContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithBOTTOMContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        assertEquals(14 + 23, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithBOTTOMContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        assertEquals(14 + 23, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithBOTTOMContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setGraphicTextGap(2);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + 23 + lineHeight + 2, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithLEFTContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithLEFTContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithLEFTContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithCENTERContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithCENTERContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithCENTERContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertEquals(14 + 23, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertEquals(14 + 23, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertEquals(14 + 23, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithTEXT_ONLYContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTEXT_ONLYContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.prefHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTEXT_ONLYContentDisplay_computePrefHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.prefHeight(-1), 0);
    }

    /****************************************************************************
     *                                                                          *
     * Tests maxWidth                                                           *
     *                                                                          *
     ***************************************************************************/

    @Test public void whenTextIsNullAndNoGraphic_computeMaxWidth_ReturnsPadding() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndNoGraphic_computeMaxWidth_ReturnsPadding() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndNoGraphic_computeMaxWidth_ReturnsTextWidthPlusPadding() {
        label.setText("Lollipop");
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Lollipop", 0);
        assertEquals(14 + textWidth, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndUnmanagedGraphic_computeMaxWidth_ReturnsPadding() {
        label.setText(null);
        Rectangle r = new Rectangle(0, 0, 50, 50);
        r.setManaged(false);
        label.setGraphic(r);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndUnmanagedGraphic_computeMaxWidth_ReturnsPadding() {
        label.setText("");
        Rectangle r = new Rectangle(0, 0, 50, 50);
        r.setManaged(false);
        label.setGraphic(r);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndUnmanagedGraphic_computeMaxWidth_ReturnsTextWidthPlusPadding() {
        label.setText("Lollipop");
        Rectangle r = new Rectangle(0, 0, 50, 50);
        r.setManaged(false);
        label.setGraphic(r);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Lollipop", 0);
        assertEquals(14 + textWidth, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithTOPContentDisplay_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTOPContentDisplay_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTOPContentDisplayAndGraphicIsWider_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Lollipop");
        label.setGraphic(new Rectangle(0, 0, 200, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 200, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTOPContentDisplayAndTextIsWider_computeMaxWidth_ReturnsTextWidthPlusPadding() {
        label.setText("This is the right place");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TOP);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "This is the right place", 0);
        assertEquals(14 + textWidth, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithRIGHTContentDisplay_computeMaxWidth_ReturnsGraphicPlusPaddingNotIncludingGap() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.RIGHT);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(20 + 14, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithRIGHTContentDisplay_computeMaxWidth_ReturnsGraphicPlusPaddingNotIncludingGap() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.RIGHT);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(20 + 14, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithRIGHTContentDisplay_computeMaxWidth_ReturnsTextWidthPlusGraphicWidthPlusGapPlusPadding() {
        label.setText("Howdy");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.RIGHT);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Howdy", 0);
        assertEquals(14 + textWidth + 6.5 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithBOTTOMContentDisplay_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithBOTTOMContentDisplay_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithBOTTOMContentDisplayAndGraphicIsWider_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Lollipop");
        label.setGraphic(new Rectangle(0, 0, 200, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 200, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithBOTTOMContentDisplayAndTextIsWider_computeMaxWidth_ReturnsTextWidthPlusPadding() {
        label.setText("This is the right place");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "This is the right place", 0);
        assertEquals(14 + textWidth, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithLEFTContentDisplay_computeMaxWidth_ReturnsGraphicPlusPaddingNotIncludingGap() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.LEFT);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(20 + 14, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithLEFTContentDisplay_computeMaxWidth_ReturnsGraphicPlusPaddingNotIncludingGap() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.LEFT);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(20 + 14, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithLEFTContentDisplay_computeMaxWidth_ReturnsTextWidthPlusGraphicWidthPlusGapPlusPadding() {
        label.setText("Howdy");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.LEFT);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Howdy", 0);
        assertEquals(14 + textWidth + 6.5 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithCENTERContentDisplay_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithCENTERContentDisplay_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithCENTERContentDisplayAndGraphicIsWider_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Lollipop");
        label.setGraphic(new Rectangle(0, 0, 200, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 200, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithCENTERContentDisplayAndTextIsWider_computeMaxWidth_ReturnsTextWidthPlusPadding() {
        label.setText("This is the right place");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.CENTER);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "This is the right place", 0);
        assertEquals(14 + textWidth, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithGRAPHIC_ONLYContentDisplayAndGraphicIsWider_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Howdy");
        label.setGraphic(new Rectangle(0, 0, 200, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 200, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithGRAPHIC_ONLYContentDisplayAndTextIsWider_computeMaxWidth_ReturnsGraphicWidthPlusPadding() {
        label.setText("Tally ho, off to the races");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14 + 20, label.maxWidth(-1), 0);
    }

    // TODO should this include the gap??
    @Test public void whenTextIsNullAndGraphicIsSetWithTEXT_ONLYContentDisplay_computeMaxWidth_ReturnsPadding() {
        label.setText(null);
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.maxWidth(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTEXT_ONLYContentDisplay_computeMaxWidth_ReturnsPadding() {
        label.setText("");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        assertEquals(14, label.maxWidth(-1), 0);
    }

    // TODO should this include the gap? I guess not, otherwise our gap would have to default to 0
    @Test public void whenTextIsSetAndGraphicIsSetWithTEXT_ONLYContentDisplay_computeMaxWidth_ReturnsTextWidthPlusPadding() {
        label.setText("Yippee Skippee");
        label.setGraphic(new Rectangle(0, 0, 20, 20));
        label.setGraphicTextGap(6.5);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double textWidth = Utils.computeTextWidth(label.getFont(), "Yippee Skippee", 0);
        assertEquals(14 + textWidth, label.maxWidth(-1), 0);
    }

    /****************************************************************************
     *                                                                          *
     * Tests for maxHeight.                                                     *
     *                                                                          *
     ***************************************************************************/

    @Test public void whenTextIsNullAndNoGraphic_computeMaxHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndNoGraphic_computeMaxHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndNoGraphic_computeMaxHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText("Howdy Pardner");
        label.setPadding(new Insets(7, 7, 7, 7));
        assertTrue(label.maxHeight(-1) >= 0);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndUnmanagedGraphic_computeMaxHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndUnmanagedGraphic_computeMaxHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndUnmanagedGraphic_computeMaxHeight_ReturnsSingleLineStringHeightPlusPadding() {
        label.setText("Howdy Pardner");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 500);
        r.setManaged(false);
        label.setGraphic(r);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertTrue(label.maxHeight(-1) >= 0);
        assertEquals(14 + lineHeight, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithTOPContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TOP);
        assertEquals(14 + 23, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTOPContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TOP);
        assertEquals(14 + 23, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTOPContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setGraphicTextGap(2);
        label.setContentDisplay(ContentDisplay.TOP);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + 23 + lineHeight + 2, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithRIGHTContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithRIGHTContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithRIGHTContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.RIGHT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithBOTTOMContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        assertEquals(14 + 23, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithBOTTOMContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphicTextGap(2);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        assertEquals(14 + 23, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithBOTTOMContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setGraphicTextGap(2);
        label.setContentDisplay(ContentDisplay.BOTTOM);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + 23 + lineHeight + 2, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithLEFTContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithLEFTContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithLEFTContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.LEFT);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithCENTERContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithCENTERContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithCENTERContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.CENTER);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + Math.max(23, lineHeight), label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertEquals(14 + 23, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertEquals(14 + 23, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithGRAPHIC_ONLYContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        assertEquals(14 + 23, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsNullAndGraphicIsSetWithTEXT_ONLYContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText(null);
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsEmptyAndGraphicIsSetWithTEXT_ONLYContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.maxHeight(-1), 0);
    }

    @Test public void whenTextIsSetAndGraphicIsSetWithTEXT_ONLYContentDisplay_computeMaxHeight_ReturnsRightAnswer() {
        label.setText("For crying in the mud");
        label.setPadding(new Insets(7, 7, 7, 7));
        Rectangle r = new Rectangle(23, 23);
        label.setGraphic(r);
        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        final double lineHeight = Utils.computeTextHeight(label.getFont(), " ", 0, text.getBoundsType());
        assertEquals(14 + lineHeight, label.maxHeight(-1), 0);
    }

    @Test public void maxWidthTracksPreferred() {
        label.setPrefWidth(500);
        assertEquals(500, label.maxWidth(-1), 0);
    }

    @Test public void maxHeightTracksPreferred() {
        label.setPrefHeight(500);
        assertEquals(500, label.maxHeight(-1), 0);
    }

    /* Test for checking width of label with/without mnemonic */
    @Test public void labelMnemonicTest() {
        Label l1 = new Label("Hello");
        Label l2 = new Label("_Hello");
        Label l3 = new Label("He_llo");
        Label l4 = new Label("Hello_");
        Label l5 = new Label("_Hello");

        l1.setMnemonicParsing(true);
        l2.setMnemonicParsing(true);
        l3.setMnemonicParsing(true);
        l4.setMnemonicParsing(true);
        l5.setMnemonicParsing(false);

        Toolkit tk = Toolkit.getToolkit();

        Scene scene = new Scene(new Group(l1, l2, l3, l4, l5));
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
        tk.firePulse();

        assertEquals(l1.getWidth(), l2.getWidth(), 0);
        assertEquals(l2.getWidth(), l3.getWidth(), 0);

        // l4 label does not have a mnemonic ==> l4 width is greater than l1 width
        int x = Double.compare(l1.getWidth(), l4.getWidth());
        assertTrue(x < 0);

        // labels with no mnemonic
        assertEquals(l4.getWidth(), l5.getWidth(), 0);
    }


    /****************************************************************************
     *                                                                          *
     * Tests for updateDisplayedText                                            *
     *                                                                          *
     ***************************************************************************/

    @Test
    public void testMnemonicIsProcessedWhenParsingIsEnabled() {
        label.setMnemonicParsing(true);
        label.setText("foo _bar");
        label.autosize();
        skin.updateDisplayedText();
        assertEquals("foo bar", LabelSkinBaseShim.getText(label).getText());
    }

    @Test
    public void testExtendedMnemonicIsProcessedWhenParsingIsEnabled() {
        label.setMnemonicParsing(true);
        label.setText("foo _(x)bar");
        label.autosize();
        skin.updateDisplayedText();
        assertEquals("foo bar", LabelSkinBaseShim.getText(label).getText());
    }

    @Test
    public void testMnemonicsAreNotProcessedWhenParsingIsDisabled() {
        label.setMnemonicParsing(false);
        label.setText("foo _bar");
        label.autosize();
        skin.updateDisplayedText();
        assertEquals("foo _bar", LabelSkinBaseShim.getText(label).getText());
    }

    @Test
    public void testEscapedMnemonicSymbolIsNotProcessedWhenParsingIsDisabled() {
        label.setMnemonicParsing(false);
        label.setText("foo __bar");
        label.autosize();
        skin.updateDisplayedText();
        assertEquals("foo __bar", LabelSkinBaseShim.getText(label).getText());
    }

    @Test
    public void testMnemonics_setMnemonicParsing() {
        label.setMnemonicParsing(true);
        checkMnemonics();

        label.setMnemonicParsing(false);
        checkMnemonics();

        label.setMnemonicParsing(true);
        checkMnemonics();
    }

    @Test
    public void testMnemonics_setContentDisplay() {
        label.setMnemonicParsing(true);

        ContentDisplay originalContentDisplay = label.getContentDisplay();
        checkMnemonics();

        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        checkMnemonics();

        label.setContentDisplay(ContentDisplay.TEXT_ONLY);
        checkMnemonics();

        label.setContentDisplay(originalContentDisplay);
        checkMnemonics();
    }

    @Test
    public void withGraphic() {
        Assumptions.assumeFalse(PlatformUtil.isMac());
        label.setText("_test");
        label.setMnemonicParsing(true);
        label.setGraphic(new Label());
        label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        stageLoader = new StageLoader(label);
        Toolkit.getToolkit().firePulse(); // No NPE
    }

    @ParameterizedTest
    @MethodSource("provide_testMnemonics_parameters")
    void testMnemonics_with_new_Labeled_and_Scene_each_time(boolean mnemonicParsing, ContentDisplay contentDisplay, String text, Node graphic, Node labelFor) {
        label.setMnemonicParsing(mnemonicParsing);
        label.setContentDisplay(contentDisplay);
        label.setText(text);
        label.setGraphic(graphic);
        label.setLabelFor(labelFor);

        StackPane root = new StackPane(label);
        if (labelFor != null) {
            root.getChildren().add(labelFor);
        }
        stageLoader = new StageLoader(root);

        checkMnemonics();
    }

    @Test
    void testMnemonics_with_same_Labeled_and_Scene() {
        StackPane root = new StackPane();
        root.getChildren().add(label);
        stageLoader = new StageLoader(root);

        StringBuilder sb = new StringBuilder();

        provide_testMnemonics_parameters().forEach(a -> {
            boolean mnemonicParsing = (boolean) a.get()[0];
            ContentDisplay contentDisplay = (ContentDisplay) a.get()[1];
            String text = (String) a.get()[2];
            Node graphic = (Node) a.get()[3];
            Node labelFor = (Node) a.get()[4];

            if (labelFor != null) {
                if (!root.getChildren().contains(labelFor)) {
                    root.getChildren().add(labelFor);
                }
            } else {
                root.getChildren().removeIf(o -> o != label);
            }

            label.setMnemonicParsing(mnemonicParsing);
            label.setContentDisplay(contentDisplay);
            label.setText(text);
            label.setGraphic(graphic);
            label.setLabelFor(labelFor);

            sb.append(mnemonicParsing + ", " + contentDisplay + ", " + text + ", " + graphic + ", " + labelFor).append("\n");
            try {
                checkMnemonics();
            } catch (Throwable e) {
                // This makes it easier to identify the failed step
                System.out.println(sb.toString());
                throw e;
            }
        });
    }

    private static Stream<Arguments> provide_testMnemonics_parameters() {
        Label graphicNode = new Label() {
            @Override
            public String toString() {
                return "graphic";
            }
        };
        Label labelForNode = new Label() {
            @Override
            public String toString() {
                return "labelFor";
            }
        };

        List<Arguments> arguments = new ArrayList<>();

        for (Boolean mnemonicParsing : listOf(true, false)) {
            for (ContentDisplay contentDisplay : listOf(ContentDisplay.LEFT, ContentDisplay.TEXT_ONLY, ContentDisplay.GRAPHIC_ONLY)) {
                for (String text : listOf(null, "", "xxx", "foo_bar", "test_(t)")) {
                    for (Label graphic : listOf(null, graphicNode)) {
                        for (Label labelFor : listOf(null, labelForNode)) {
                            arguments.add(Arguments.of(listOf(mnemonicParsing, contentDisplay, text, graphic, labelFor).toArray()));
                        }
                    }
                }
            }
        }

        return arguments.stream();
    }

    private static <T> List<T> listOf(T... a) {
        List<T> result = new ArrayList<>();
        for (T o : a) {
            result.add(o);
        }
        return result;
    }

    private void checkMnemonics() {
        Toolkit tk = Toolkit.getToolkit();
        if (stageLoader == null) {
            stageLoader = new StageLoader(label);
        }
        tk.firePulse();

        Function<String, Boolean> mnemonicRegistrationChecker = character ->
                label.getScene().getMnemonics()
                        .getOrDefault(new MnemonicInfo.MnemonicKeyCombination(character), FXCollections.emptyObservableList())
                        .stream().filter(m -> m.getNode() == (label.getLabelFor() != null ? label.getLabelFor() : label))
                        .toList().size() == 1;

        Supplier<Boolean> mnemonicNodePresenceChecker = () -> label.getChildrenUnmodifiable().stream().anyMatch(p -> p instanceof Line);

        Function<Boolean, String> mnemonicErrorMessageSupplier = expected ->
                (expected
                        ? "Mnemonic registration expected but not found: "
                        : "No mnemonic expected but was: ")
                        + label.getScene().getMnemonics();

        // Mac does not support mnemonics
        boolean expectedMnemonics = PlatformUtil.isMac() ? false : label.isMnemonicParsing();
        boolean expectedMnemonicsNode = expectedMnemonics && label.getContentDisplay() != ContentDisplay.GRAPHIC_ONLY;

        // --------------------------------------------------------------------

        // no text
        label.setText(null);
        tk.firePulse();
        assertTrue(label.getScene().getMnemonics().values().stream().allMatch(List::isEmpty), mnemonicErrorMessageSupplier.apply(false));
        assertFalse(mnemonicNodePresenceChecker.get());

        // initial mnemonic
        label.setText("foo_bar");
        tk.firePulse();
        assertEquals(expectedMnemonics, mnemonicRegistrationChecker.apply("b"), mnemonicErrorMessageSupplier.apply(expectedMnemonics));
        assertEquals(expectedMnemonicsNode, mnemonicNodePresenceChecker.get());

        // mnemonic -> text
        label.setText("xxx");
        tk.firePulse();
        assertFalse(mnemonicRegistrationChecker.apply("b"), mnemonicErrorMessageSupplier.apply(false));
        assertFalse(mnemonicNodePresenceChecker.get());

        // text -> mnemonic
        label.setText("foo_bar");
        tk.firePulse();
        assertEquals(expectedMnemonics, mnemonicRegistrationChecker.apply("b"), mnemonicErrorMessageSupplier.apply(expectedMnemonics));
        assertEquals(expectedMnemonicsNode, mnemonicNodePresenceChecker.get());

        // mnemonic -> empty
        label.setText("");
        tk.firePulse();
        assertFalse(mnemonicRegistrationChecker.apply("b"), mnemonicErrorMessageSupplier.apply(false));
        assertFalse(mnemonicNodePresenceChecker.get());

        // empty -> mnemonic
        label.setText("foo_bar");
        tk.firePulse();
        assertEquals(expectedMnemonics, mnemonicRegistrationChecker.apply("b"), mnemonicErrorMessageSupplier.apply(expectedMnemonics));
        assertEquals(expectedMnemonicsNode, mnemonicNodePresenceChecker.get());

        // mnemonic -> null
        label.setText(null);
        tk.firePulse();
        assertFalse(mnemonicRegistrationChecker.apply("b"), mnemonicErrorMessageSupplier.apply(false));
        assertFalse(mnemonicNodePresenceChecker.get());

        // null -> mnemonic
        label.setText("foo_bar");
        tk.firePulse();
        assertEquals(expectedMnemonics, mnemonicRegistrationChecker.apply("b"), mnemonicErrorMessageSupplier.apply(expectedMnemonics));
        assertEquals(expectedMnemonicsNode, mnemonicNodePresenceChecker.get());

        // extended mnemonic
        label.setText("test_(t)");
        tk.firePulse();
        assertEquals(expectedMnemonics, mnemonicRegistrationChecker.apply("t"), mnemonicErrorMessageSupplier.apply(expectedMnemonics));
        assertEquals(expectedMnemonicsNode, mnemonicNodePresenceChecker.get());
    }

    /*********************************************************************
     *
     * Tests for bug reports                                             *
     *
     ********************************************************************/

    //Test for JDK-8172849
    @Test
    public void testBaselineAlignmentWhenTextIsSetAndGraphicIsSet() {
        Label label1 = new Label("Label1");
        LabelSkinMock label1Skin = new LabelSkinMock(label1);
        label1.setSkin(label1Skin);

        Label label2 = new Label("Label2");
        LabelSkinMock label2Skin = new LabelSkinMock(label2);
        label2.setSkin(label2Skin);

        Rectangle r = new Rectangle(15, 5);
        label2.setGraphic(r);

        Toolkit tk = Toolkit.getToolkit();
        HBox hBox = new HBox(label1, label2);
        hBox.setAlignment(Pos.BASELINE_LEFT);
        StageLoader sl = new StageLoader(hBox);
        tk.firePulse();

        double label2Height = label2.getHeight();
        assertEquals(label1.getBaselineOffset(), label2.getBaselineOffset(), 0);
        r.setHeight(50);
        tk.firePulse();
        assertEquals(label1.getBaselineOffset(), (label2.getBaselineOffset() - (r.getHeight()-label2Height)/2), 0);
        sl.dispose();
    }

    /********************************************************************************
     *                                                                              *
     * Custom skin class implemntation to fetch default skin field values and       *
     * monitor change in label properties.                                          *
     *                                                                              *
     *******************************************************************************/

    public static final class LabelSkinMock extends LabelSkin {
        boolean propertyChanged = false;
        int propertyChangeCount = 0;

        public LabelSkinMock(Label label) {
            super(label);
        }

        public void addWatchedProperty(ObservableValue<?> p) {
            p.addListener(o -> {
                propertyChanged = true;
                propertyChangeCount++;
            });
        }

        public boolean get_invalidText() {
            return LabeledSkinBaseShim.get_invalidText(this);

        }

        public void updateDisplayedText() {
            LabeledSkinBaseShim.updateDisplayedText(this);
        }

        public double get_textWidth() {
            return LabeledSkinBaseShim.get_textWidth(this);
        }

        public double get_ellipsisWidth() {
            return LabeledSkinBaseShim.get_ellipsisWidth(this);
        }
    }
}
