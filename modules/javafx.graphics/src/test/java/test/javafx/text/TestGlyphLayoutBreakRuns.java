/*
 * Copyright (c) 2026, Oracle and/or its affiliates. All rights reserved.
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
package test.javafx.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import com.sun.javafx.geom.RectBounds;
import com.sun.javafx.scene.text.FontHelper;
import com.sun.javafx.scene.text.GlyphList;
import com.sun.javafx.scene.text.TextLayout;
import com.sun.javafx.scene.text.TextSpan;
import com.sun.javafx.text.TextRun;
import com.sun.javafx.tk.Toolkit;

/// Tests `GlyphLayout.breakRuns()`: surrogate pairs and span boundaries.
public class TestGlyphLayoutBreakRuns {

    record TestCase(String text, int ... runs) { }

    private static List<TestCase> breakRunsSource() {
        return List.of(
            new TestCase("good", 4),
            new TestCase("Adlam Pular: 𞤀𞤣𞤤𞤢𞤥 𞤆𞤵𞤤𞤢𞤪", 13, 21),
            new TestCase("Ancient South Arabian: 𐩣𐩯𐩬𐩵", 23, 8),
            new TestCase("Old Aramaic: 𐤀𐤓𐤌𐤉𐤀;", 13, 10, 1),
            new TestCase("Imperial Aramaic: 𐡀𐡓𐡌𐡉𐡀", 18, 10)
        );
    }

    @ParameterizedTest
    @MethodSource("breakRunsSource")
    public void testBreakRunsSurrogatePairs(TestCase tc) {
        // JDK-8394318
        String text = tc.text();
        TextLayout layout = Toolkit.getToolkit().getTextLayoutFactory().createLayout();
        Font font = Font.getDefault();
        layout.setContent(text, FontHelper.getNativeFont(font));
        layout.setWrapWidth(0);
        layout.setLineSpacing(0);
        GlyphList[] runs = layout.getRuns();
        assertEquals(tc.runs().length, runs.length);
        for (int i = 0; i < tc.runs().length; i++) {
            int ix = tc.runs()[i];
            assertEquals(ix, runs[i].getGlyphCount(), "index=" + i + " text=" + text);
        }
    }

    /// A text span with the default font. Runs are matched to spans by
    /// identity, so the tests use assertSame / assertNotSame.
    record Span(String name, String text) implements TextSpan {
        @Override public String getText() { return text; }
        @Override public Object getFont() { return FontHelper.getNativeFont(Font.getDefault()); }
        @Override public RectBounds getBounds() { return null; }
        @Override public Region getLayoutRootRegion() { return null; }
    }

    private static TextRun[] layoutRuns(TextSpan... spans) {
        TextLayout layout = Toolkit.getToolkit().getTextLayoutFactory().createLayout();
        layout.setContent(spans);
        layout.setWrapWidth(0);
        layout.setLineSpacing(0);
        GlyphList[] runs = layout.getRuns();
        TextRun[] result = new TextRun[runs.length];
        for (int i = 0; i < runs.length; i++) {
            result[i] = (TextRun)runs[i];
        }
        return result;
    }

    private static void checkRun(TextRun run, int start, int length, TextSpan span) {
        String id = "run [" + run.getStart() + "," + (run.getStart() + run.getLength()) + ")";
        assertSame(span, run.getTextSpan(), id + " belongs to the wrong span");
        assertEquals(start, run.getStart(), id + " start");
        assertEquals(length, run.getLength(), id + " length");
    }

    private static void checkNoRunsFor(TextRun[] runs, TextSpan span) {
        for (TextRun run : runs) {
            assertNotSame(span, run.getTextSpan(), "empty " + span + " owns run [" + run.getStart() + ","
                          + (run.getStart() + run.getLength()) + ")");
        }
    }

    @Test
    public void emptySpanInMiddle() {
        Span gray = new Span("gray", "gray");
        Span empty = new Span("empty", "");
        Span gray2 = new Span("GRAY", "GRAY");
        Span black = new Span("black", "black");
        TextRun[] runs = layoutRuns(gray, empty, gray2, black);
        checkNoRunsFor(runs, empty);
        assertEquals(3, runs.length);
        checkRun(runs[0], 0, 4, gray);
        checkRun(runs[1], 4, 4, gray2);
        checkRun(runs[2], 8, 5, black);
    }

    @Test
    public void twoEmptySpansInMiddle() {
        // JDK-8312483: each empty span took one character ("G" and "R")
        Span gray = new Span("gray", "gray");
        Span empty1 = new Span("empty1", "");
        Span empty2 = new Span("empty2", "");
        Span gray2 = new Span("GRAY", "GRAY");
        TextRun[] runs = layoutRuns(gray, empty1, empty2, gray2);
        checkNoRunsFor(runs, empty1);
        checkNoRunsFor(runs, empty2);
        assertEquals(2, runs.length);
        checkRun(runs[0], 0, 4, gray);
        checkRun(runs[1], 4, 4, gray2);
    }

    @Test
    public void twoEmptySpansAtStart() {
        // JDK-8312483: the second leading empty span took "g"
        Span empty1 = new Span("empty1", "");
        Span empty2 = new Span("empty2", "");
        Span gray = new Span("gray", "gray");
        Span gray2 = new Span("GRAY", "GRAY");
        TextRun[] runs = layoutRuns(empty1, empty2, gray, gray2);
        checkNoRunsFor(runs, empty1);
        checkNoRunsFor(runs, empty2);
        assertEquals(2, runs.length);
        checkRun(runs[0], 0, 4, gray);
        checkRun(runs[1], 4, 4, gray2);
    }

    @Test
    public void emptySpanBeforeNewline() {
        Span gray = new Span("gray", "gray");
        Span empty = new Span("empty", "");
        Span newline = new Span("newline", "\nGRAY");
        TextRun[] runs = layoutRuns(gray, empty, newline);
        checkNoRunsFor(runs, empty);
        assertEquals(3, runs.length);
        checkRun(runs[0], 0, 4, gray);
        checkRun(runs[1], 4, 1, newline);
        assertTrue(runs[1].isLinebreak(), "run [4,5) is a line break");
        checkRun(runs[2], 5, 4, newline);
    }

    @Test
    public void emptySpanBeforeLastChar() {
        // the boundary character is also the last character of the text
        Span gray = new Span("gray", "gray");
        Span empty = new Span("empty", "");
        Span x = new Span("X", "X");
        TextRun[] runs = layoutRuns(gray, empty, x);
        checkNoRunsFor(runs, empty);
        assertEquals(2, runs.length);
        checkRun(runs[0], 0, 4, gray);
        checkRun(runs[1], 4, 1, x);
    }

    @Test
    public void allSpansEmpty() {
        // with no text, breakRuns adds one zero-length run owned by the first span
        Span empty1 = new Span("empty1", "");
        Span empty2 = new Span("empty2", "");
        Span empty3 = new Span("empty3", "");
        TextRun[] runs = layoutRuns(empty1, empty2, empty3);
        assertEquals(1, runs.length);
        checkRun(runs[0], 0, 0, empty1);
    }

    @Test
    public void singleEmptySpanFirst() {
        Span empty = new Span("empty", "");
        Span gray = new Span("gray", "gray");
        Span gray2 = new Span("GRAY", "GRAY");
        TextRun[] runs = layoutRuns(empty, gray, gray2);
        checkNoRunsFor(runs, empty);
        assertEquals(2, runs.length);
        checkRun(runs[0], 0, 4, gray);
        checkRun(runs[1], 4, 4, gray2);
    }

    @Test
    public void singleEmptySpanLast() {
        Span gray = new Span("gray", "gray");
        Span gray2 = new Span("GRAY", "GRAY");
        Span empty = new Span("empty", "");
        TextRun[] runs = layoutRuns(gray, gray2, empty);
        checkNoRunsFor(runs, empty);
        assertEquals(2, runs.length);
        checkRun(runs[0], 0, 4, gray);
        checkRun(runs[1], 4, 4, gray2);
    }
}
