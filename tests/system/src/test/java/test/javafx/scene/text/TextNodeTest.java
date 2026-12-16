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

package test.javafx.scene.text;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.geometry.Bounds;
import javafx.geometry.NodeOrientation;
import javafx.geometry.Rectangle2D;
import javafx.geometry.VPos;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.PathElement;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import com.sun.javafx.application.PlatformImpl;

public class TextNodeTest {
    private static final double EPSILON = 0.00001;

    @BeforeAll
    public static void initFX() {
        final CountDownLatch startupLatch = new CountDownLatch(1);
        PlatformImpl.startup(() -> {
            startupLatch.countDown();
        });
        try {
            if (!startupLatch.await(5, TimeUnit.SECONDS)) {
                fail("Timeout waiting for FX runtime to start");
            }
        } catch (InterruptedException ex) {
            fail("Unexpected exception: " + ex);
        }
    }

    @Test public void testBounds() {
        Text text = new Text("a");
        Bounds bounds = text.getLayoutBounds();
        text.setText("");
        Bounds bounds2 = text.getLayoutBounds();

        //empty text should still have the same height
        assertEquals(bounds.getHeight(), bounds2.getHeight(), EPSILON);
    }

    @Test
    public void testRTLCaretAndRangeShapes() {
        Text text = new Text("אבג");
        text.setFont(Font.font(16));
        text.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        text.setTextOrigin(VPos.TOP);
        text.setX(17);
        text.setY(29);
        text.setWrappingWidth(120);

        // The RTL line is right-aligned within the wrapping width.
        Rectangle2D lineBounds = text.getLayoutInfo().getTextLine(0, false).bounds();
        double right = text.getX() + text.getWrappingWidth();
        double width = lineBounds.getWidth();
        double left = right - width;
        double top = text.getY();
        double height = lineBounds.getHeight();
        int length = text.getText().length();

        assertCaretEquals(text.caretShape(0, true), right, top, right, top + height);
        assertCaretEquals(text.caretShape(length - 1, false), left, top, left, top + height);
        assertBoundsEquals(text.getRangeShape(0, length, false), left, top, width, height);
    }

    @Test
    public void testRTLSplitCaret() {
        String prefix = "Arabic";
        String rtlRun = "اَلْعَرَبِيَّةُ";
        String suffix = "xx";
        Font font = Font.font(16);
        Text text = new Text(prefix + rtlRun + suffix);
        text.setFont(font);
        text.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        text.setTextOrigin(VPos.TOP);
        text.setX(17);
        text.setY(29);
        text.setWrappingWidth(300);

        Text prefixText = new Text(prefix);
        prefixText.setFont(font);
        Text suffixText = new Text(suffix);
        suffixText.setFont(font);

        Rectangle2D lineBounds = text.getLayoutInfo().getTextLine(0, false).bounds();
        double right = text.getX() + text.getWrappingWidth();
        double left = right - lineBounds.getWidth();
        double top = text.getY();
        double bottom = top + lineBounds.getHeight();

        int firstRTL = prefix.length();
        int lastRTL = firstRTL + rtlRun.length() - 1;
        double rtlRight = right - prefixText.getLayoutBounds().getWidth();
        double rtlLeft = left + suffixText.getLayoutBounds().getWidth();

        assertSplitCaret(text.caretShape(firstRTL, true), rtlRight, right, top, bottom);
        assertSplitCaret(text.caretShape(lastRTL, false), rtlLeft, left, top, bottom);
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

    public void assertBoundsEquals(PathElement[] boundsShape,
                                   double x, double y,
                                   double w, double h) {
        assertNotNull(boundsShape);
        assertEquals(5, boundsShape.length);
        assertNotNull(boundsShape[0]);
        assertNotNull(boundsShape[1]);
        assertNotNull(boundsShape[2]);
        assertNotNull(boundsShape[3]);
        assertNotNull(boundsShape[4]);
        assertEquals(MoveTo.class, boundsShape[0].getClass());
        assertEquals(LineTo.class, boundsShape[1].getClass());
        assertEquals(LineTo.class, boundsShape[2].getClass());
        assertEquals(LineTo.class, boundsShape[3].getClass());
        assertEquals(LineTo.class, boundsShape[4].getClass());
        MoveTo m = (MoveTo)boundsShape[0];
        LineTo l0 = (LineTo)boundsShape[1];
        LineTo l1 = (LineTo)boundsShape[2];
        LineTo l2 = (LineTo)boundsShape[3];
        LineTo l3 = (LineTo)boundsShape[4];
        assertEquals(x, m.getX(), EPSILON, "Range top-left X");
        assertEquals(y, m.getY(), EPSILON, "Range top-left Y");
        assertEquals(x + w, l0.getX(), EPSILON, "Range top-right X");
        assertEquals(y, l0.getY(), EPSILON, "Range top-right Y");
        assertEquals(x + w, l1.getX(), EPSILON, "Range bottom-right X");
        assertEquals(y + h, l1.getY(), EPSILON, "Range bottom-right Y");
        assertEquals(x, l2.getX(), EPSILON, "Range bottom-left X");
        assertEquals(y + h, l2.getY(), EPSILON, "Range bottom-left Y");
        assertEquals(x, l3.getX(), EPSILON, "Range closing X");
        assertEquals(y, l3.getY(), EPSILON, "Range closing Y");
    }

    public void assertCaretEquals(PathElement[] caretShape,
                                  double x0, double y0,
                                  double x1, double y1) {
        assertNotNull(caretShape);
        assertEquals(2, caretShape.length);
        assertNotNull(caretShape[0]);
        assertNotNull(caretShape[1]);
        assertEquals(MoveTo.class, caretShape[0].getClass());
        assertEquals(LineTo.class, caretShape[1].getClass());
        MoveTo m = (MoveTo)caretShape[0];
        LineTo l = (LineTo)caretShape[1];
        assertEquals(x0, m.getX(), EPSILON, "Caret top X");
        assertEquals(y0, m.getY(), EPSILON, "Caret top Y");
        assertEquals(x1, l.getX(), EPSILON, "Caret bottom X");
        assertEquals(y1, l.getY(), EPSILON, "Caret bottom Y");
    }

    @SuppressWarnings("deprecation")
    @Test public void testCaretShape() {
        Font font = new Font("Monospaced Regular", 16);
        Text text = new Text("a");
        text.setFont(font);
        text.setTextOrigin(VPos.TOP);
        //based on current implementation, caret just vertical line
        Bounds bounds = text.getLayoutBounds();
        float lineHeight = (float)bounds.getHeight();
        float avgChar = (float)bounds.getWidth();
        PathElement[] empty = {};

        assertArrayEquals(empty, text.getCaretShape()); //initially empty

        text.setCaretPosition(0);
        assertCaretEquals(text.getCaretShape(), 0, 0, 0, lineHeight);

        text.setCaretPosition(-1);
        assertArrayEquals(empty, text.getCaretShape()); //empty after -1

        //set back
        text.setCaretPosition(0);
        assertCaretEquals(text.getCaretShape(), 0, 0, 0, lineHeight);

        text.setCaretBias(false);
        text.setText("abc");
        assertArrayEquals(empty, text.getCaretShape()); //empty after setText
        assertEquals(-1, text.getCaretPosition());
        assertEquals(true, text.caretBiasProperty().get());


        // trailing edges
        text.setCaretPosition(0);
        text.setCaretBias(true);
        assertCaretEquals(text.getCaretShape(), 0, 0, 0, lineHeight);
        text.setCaretPosition(0);
        text.setCaretBias(false);
        assertCaretEquals(text.getCaretShape(), avgChar, 0, avgChar, lineHeight);
        text.setCaretPosition(1);
        text.setCaretBias(true);
        assertCaretEquals(text.getCaretShape(), avgChar, 0, avgChar, lineHeight);
        text.setCaretPosition(1);
        text.setCaretBias(false);
        assertCaretEquals(text.getCaretShape(), avgChar*2, 0, avgChar*2, lineHeight);
        text.setCaretPosition(2);
        text.setCaretBias(true);
        assertCaretEquals(text.getCaretShape(), avgChar*2, 0, avgChar*2, lineHeight);
        text.setCaretPosition(2);
        text.setCaretBias(false);
        assertCaretEquals(text.getCaretShape(), avgChar*3, 0, avgChar*3, lineHeight);

        //test length
        text.setCaretPosition(3);
        text.setCaretBias(true);
        assertCaretEquals(text.getCaretShape(), avgChar*3, 0, avgChar*3, lineHeight);
        text.setCaretPosition(3);
        text.setCaretBias(false);
        assertCaretEquals(text.getCaretShape(), avgChar*3, 0, avgChar*3, lineHeight);

        //test out of bounds
        text.setCaretPosition(4);
        text.setCaretBias(true);
        assertArrayEquals(empty, text.getCaretShape());
        text.setCaretPosition(4);
        text.setCaretBias(false);
        assertArrayEquals(empty, text.getCaretShape());

        //test empty text
        text.setText("");
        text.setCaretPosition(0);
        text.setCaretBias(true);
        assertCaretEquals(text.getCaretShape(), 0, 0, 0, lineHeight);
    }


    @SuppressWarnings("deprecation")
    @Test public void testSelectionShape() {
        Font font = new Font("Monospaced Regular", 16);
        Text text = new Text("a");
        text.setFont(font);
        text.setTextOrigin(VPos.TOP);
        //based on current implementation, caret just vertical line
        Bounds bounds = text.getLayoutBounds();
        float lineHeight = (float)bounds.getHeight();
        float avgChar = (float)bounds.getWidth();
        PathElement[] empty = {};

        assertArrayEquals(empty, text.getSelectionShape()); //initially null

        text.setSelectionStart(0);
        assertArrayEquals(empty, text.getSelectionShape()); //set start, but not end

        text.setSelectionStart(0);
        text.setSelectionEnd(1);
        assertBoundsEquals(text.getSelectionShape(), 0, 0, avgChar, lineHeight);

        text.setSelectionStart(-1);
        assertArrayEquals(empty, text.getSelectionShape());; //no start

        text.setSelectionStart(0);
        text.setSelectionEnd(1);
        assertBoundsEquals(text.getSelectionShape(), 0, 0, avgChar, lineHeight);

        text.setSelectionEnd(-1);
        assertArrayEquals(empty, text.getSelectionShape()); //no end

        text.setSelectionStart(0);
        text.setSelectionEnd(1);
        assertBoundsEquals(text.getSelectionShape(), 0, 0, avgChar, lineHeight);

        text.setSelectionStart(1);
        text.setSelectionEnd(0);
        assertArrayEquals(empty, text.getSelectionShape()); //end > start

        text.setSelectionStart(0);
        text.setSelectionEnd(1);
        assertBoundsEquals(text.getSelectionShape(), 0, 0, avgChar, lineHeight);

        text.setSelectionStart(0);
        text.setSelectionEnd(0);
        assertArrayEquals(empty, text.getSelectionShape()); //end == start

        text.setSelectionStart(0);
        text.setSelectionEnd(1);
        assertBoundsEquals(text.getSelectionShape(), 0, 0, avgChar, lineHeight);

        text.setSelectionStart(0);
        text.setSelectionEnd(3);
        assertArrayEquals(empty, text.getSelectionShape()); //end > length

        text.setSelectionStart(0);
        text.setSelectionEnd(1);
        assertBoundsEquals(text.getSelectionShape(), 0, 0, avgChar, lineHeight);

        text.setSelectionStart(3);
        text.setSelectionEnd(5);
        assertArrayEquals(empty, text.getSelectionShape()); //start > length

        text.setText("abc");
        assertArrayEquals(empty, text.getSelectionShape()); //setText resets
        assertEquals(-1, text.getSelectionStart());
        assertEquals(-1, text.getSelectionEnd());

        text.setSelectionStart(0);
        text.setSelectionEnd(0);
        assertArrayEquals(empty, text.getSelectionShape());
        text.setSelectionStart(0);
        text.setSelectionEnd(1);
        assertBoundsEquals(text.getSelectionShape(), 0, 0, avgChar, lineHeight);
        text.setSelectionStart(0);
        text.setSelectionEnd(2);
        assertBoundsEquals(text.getSelectionShape(), 0, 0, 2*avgChar, lineHeight);
        text.setSelectionStart(0);
        text.setSelectionEnd(3);
        assertBoundsEquals(text.getSelectionShape(), 0, 0, 3*avgChar, lineHeight);
        text.setSelectionStart(0);
        text.setSelectionEnd(4);
        assertArrayEquals(empty, text.getSelectionShape());
        text.setSelectionStart(1);
        text.setSelectionEnd(2);
        assertBoundsEquals(text.getSelectionShape(), avgChar, 0, avgChar, lineHeight);
        text.setSelectionStart(1);
        text.setSelectionEnd(3);
        assertBoundsEquals(text.getSelectionShape(), avgChar, 0, 2*avgChar, lineHeight);
        text.setSelectionStart(2);
        text.setSelectionEnd(3);
        assertBoundsEquals(text.getSelectionShape(), 2*avgChar, 0, avgChar, lineHeight);
        text.setSelectionStart(3);
        text.setSelectionEnd(3);
        assertArrayEquals(empty, text.getSelectionShape());
    }

}
