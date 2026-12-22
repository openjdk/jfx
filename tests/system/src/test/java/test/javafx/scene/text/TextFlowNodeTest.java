/*
 * Copyright (c) 2023, 2026, Oracle and/or its affiliates. All rights reserved.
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

package test.javafx.scene.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import java.util.concurrent.CountDownLatch;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.NodeOrientation;
import javafx.scene.paint.Color;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.PathElement;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import test.util.Util;

/**
 * Tests TextFlow Node
 */
public class TextFlowNodeTest {
    private static final double EPSILON = 0.001;

    @BeforeAll
    public static void initFX() {
        CountDownLatch startupLatch = new CountDownLatch(1);
        Util.startup(startupLatch, startupLatch::countDown);
    }

    @Test
    public void testUnderlineShape() {
        Text t1 = new Text("one ");
        t1.setFont(new Font("Monospaced Regular", 16));
        Text t2 = new Text("two.");
        TextFlow f = new TextFlow(t1, t2);

        // underline 0,0 must be empty
        PathElement[] p = f.underlineShape(0, 0);
        Assertions.assertNotNull(p);
        Assertions.assertEquals(0, p.length);

        // underline 1,0 .. 1,len must increase monotonically
        int len = t1.getText().length() + t2.getText().length();
        double w = 0.0;
        for (int i = 1; i < len; i++) {
            p = f.underlineShape(0, i);
            Assertions.assertNotNull(p);

            // width must increase
            Bounds b = new Path(p).getBoundsInLocal();
            Assertions.assertTrue(b.getWidth() > w);
            w = b.getWidth();

            // test height greater than zero
            Assertions.assertTrue(b.getHeight() > 0.0);
        }

        // 0,1000 same as 0,len
        Bounds b1 = new Path(f.underlineShape(0, len)).getBoundsInLocal();
        Bounds b2 = new Path(f.underlineShape(0, 1000)).getBoundsInLocal();
        Assertions.assertEquals(b1, b2);
        Assertions.assertTrue(b1.getHeight() > 0.0);
    }

    @Test
    public void testRTLCaretAndRangeShapes() {
        Text text = new Text("אבג");
        TextFlow flow = new TextFlow(text);
        flow.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        flow.setPadding(new Insets(11, 17, 19, 23));
        flow.resize(300, flow.prefHeight(300));
        flow.layout();

        Bounds textBounds = text.getBoundsInParent();
        int length = text.getText().length();
        assertShapesMatchText(flow.getCaretShape(0, true), flow.getRangeShape(0, length, false),
                textBounds, 0, 0);
    }

    @Test
    public void testRTLSplitCaret() {
        Text prefix = new Text("Arabic");
        Text rtlRun = new Text("اَلْعَرَبِيَّةُ");
        Text suffix = new Text("xx");
        Font font = Font.font(16);
        prefix.setFont(font);
        rtlRun.setFont(font);
        suffix.setFont(font);

        TextFlow flow = new TextFlow(prefix, rtlRun, suffix);
        flow.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        flow.setPadding(new Insets(11, 17, 19, 23));
        flow.resize(300, flow.prefHeight(300));
        flow.layout();

        Bounds rtlBounds = rtlRun.getBoundsInParent();
        int firstRTL = prefix.getText().length();
        int lastRTL = firstRTL + rtlRun.getText().length() - 1;

        assertSplitCaret(flow.getCaretShape(firstRTL, true), rtlBounds.getMaxX(),
                prefix.getBoundsInParent().getMaxX(), rtlBounds.getMinY(), rtlBounds.getMaxY());
        assertSplitCaret(flow.getCaretShape(lastRTL, false), rtlBounds.getMinX(),
                suffix.getBoundsInParent().getMinX(), rtlBounds.getMinY(), rtlBounds.getMaxY());
    }

    private static void assertSplitCaret(PathElement[] caret, double upperX, double lowerX,
                                         double top, double bottom) {
        assertEquals(4, caret.length, "Split caret must have two segments");
        double middle = (top + bottom) / 2;
        assertCaretSegment(caret[0], caret[1], upperX, top, middle);
        assertCaretSegment(caret[2], caret[3], lowerX, middle, bottom);
    }

    private static void assertCaretSegment(PathElement start, PathElement end,
                                           double x, double top, double bottom) {
        MoveTo move = assertInstanceOf(MoveTo.class, start);
        LineTo line = assertInstanceOf(LineTo.class, end);
        assertEquals(x, move.getX(), EPSILON, "Caret segment start X");
        assertEquals(x, line.getX(), EPSILON, "Caret segment end X");
        assertEquals(top, move.getY(), EPSILON, "Caret segment start Y");
        assertEquals(bottom, line.getY(), EPSILON, "Caret segment end Y");
    }

    private static void assertShapesMatchText(PathElement[] caret, PathElement[] range,
            Bounds textBounds, double insetX, double insetY) {

        //Caret shape
        MoveTo caretTop = assertInstanceOf(MoveTo.class, caret[0]);
        LineTo caretBottom = assertInstanceOf(LineTo.class, caret[1]);
        assertEquals(textBounds.getMaxX() - insetX, caretTop.getX(), EPSILON,"The top of the RTL caret should be at the right edge of the text");
        assertEquals(textBounds.getMinY() - insetY, caretTop.getY(), EPSILON,"The caret should start at the top of the text");
        assertEquals(textBounds.getMaxX() - insetX, caretBottom.getX(), EPSILON, "The bottom of the RTL caret should be at the right edge of the text");
        assertEquals(textBounds.getMaxY() - insetY, caretBottom.getY(), EPSILON, "The caret should end at the bottom of the text");

        //Range shape
        Path rangePath = new Path(range);
        rangePath.setFill(Color.BLACK);
        rangePath.setStroke(null);
        Bounds rangeBounds = rangePath.getBoundsInLocal();
        assertEquals(textBounds.getMinX() - insetX, rangeBounds.getMinX(), EPSILON, "The selection's left edge should match the text's left edge");
        assertEquals(textBounds.getMinY() - insetY, rangeBounds.getMinY(), EPSILON, "The selection's top edge should match the text's top edge");
        assertEquals(textBounds.getMaxX() - insetX, rangeBounds.getMaxX(), EPSILON, "The selection's right edge should match the text's right edge");
        assertEquals(textBounds.getMaxY() - insetY, rangeBounds.getMaxY(), EPSILON, "The selection's bottom edge should match the text's bottom edge");
    }

}
