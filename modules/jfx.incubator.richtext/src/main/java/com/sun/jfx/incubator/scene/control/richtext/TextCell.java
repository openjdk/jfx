/*
 * Copyright (c) 2022, 2026, Oracle and/or its affiliates. All rights reserved.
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
// This code borrows heavily from the following project, with permission from the author:
// https://github.com/andy-goryachev/FxEditor

package com.sun.jfx.incubator.scene.control.richtext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.PathElement;
import javafx.scene.text.Font;
import javafx.scene.text.HitInfo;
import javafx.scene.text.LayoutInfo;
import javafx.scene.text.TabStopPolicy;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import com.sun.jfx.incubator.scene.control.richtext.util.RichUtils;
import jfx.incubator.scene.control.richtext.TextPos;
import jfx.incubator.scene.control.richtext.model.FoldRange;
import jfx.incubator.scene.control.richtext.model.StyleAttribute;
import jfx.incubator.scene.control.richtext.model.StyleAttributeMap;
import jfx.incubator.scene.control.richtext.model.TabStops;
import jfx.incubator.scene.control.richtext.skin.CellContext;

/**
 * Provides a visual representation of a paragraph.
 * <p>
 * Typically, a TextCell contains a TextFlow with styled text (and possibly inline Nodes).
 * It is also possible to create a TextCell containing a single Region (which can be a Node of any complexity,
 * even including a different instance of RichTextArea).  These Regions will be presented as is, and,
 * for editable models, would not be editable via the RichTextArea mechanisms.
 * <p>
 * Each visible TextCell will be resized horizontally to fill the available width and then resized vertically
 * according to its preferred size for that width.
 */
public final class TextCell extends BorderPane {
    private final int index;
    private final Region content;
    private double width;
    private double height;
    private double y;
    private boolean embedsNode;
    private Decorator decorator;
    private List<RequiresComplexLayout> clients;
    private FoldRange fold;

    /**
     * Creates a text cell with the specified {@code Region} as its content.
     * @param index paragraph index
     * @param content non-null content
     * @param embedsNode whether the content is a paragraph
     * @param fold fold range, or null
     */
    public TextCell(int index, Region content, boolean embedsNode, FoldRange fold) {
        Objects.requireNonNull(content);
        this.index = index;
        this.content = content;
        this.embedsNode = embedsNode;
        this.fold = fold;
        setManaged(false);
        setCenter(content);
        checkClient(content);
    }

    /**
     * Creates a text cell with {@link TextFlow} as its content.
     * @param index paragraph index
     */
    public TextCell(int index, FoldRange fold) {
        this(index, textFlow(), false, fold);
    }

    private static TextFlow textFlow() {
        TextFlow t = new TextFlow();
        t.setMinHeight(0.0); // speeds up the layout
        return t;
    }

    /**
     * Returns the content of this cell.
     * @return the content Region
     */
    public final Region getContent() {
        return content;
    }

    /**
     * Adds a non-text node to the text flow.
     * @param node the node to add
     */
    public void add(Node node) {
        flow().getChildren().add(node);
        embedsNode = true;
        checkClient(node);
    }

    private void checkClient(Node n) {
        if (n instanceof RequiresComplexLayout r) {
            if (clients == null) {
                clients = new CopyOnWriteArrayList<>();
            }
            clients.add(r);
        }
    }

    /**
     * Adds a text segment to the text flow.
     * @param t the text segment
     */
    public void addTextSegment(Text t) {
        flow().getChildren().add(t);
    }

    /**
     * Returns the model index for this text cell.
     * @return model index (>=0)
     */
    public final int getIndex() {
        return index;
    }

    /**
     * Returns the fold range, if the cell corresponds to a collapsed range.
     * @return the fold range or null
     */
    public final FoldRange getFoldRange() {
        return fold;
    }

    /**
     * Returns the length of text in this cell.  A cell containing a non-text content will return 0.
     * @return the text length
     */
    public int getTextLength() {
        if (content instanceof TextFlow f) {
            return RichUtils.getTextLength(f);
        }
        return 0;
    }

    private TextFlow flow() {
        if (content instanceof TextFlow f) {
            return f;
        } else {
            throw new IllegalArgumentException("Not a TextFlow: " + content.getClass());
        }
    }

    /** sets cell position along the y axis of this cell in VFlow coordinates */
    void setPosition(double y, double height) {
        this.y = y;
        this.height = height;
    }

    /**
     * Valid only when cell is obtained from the arrangement.
     * @return y coordinate relative to origin
     */
    public double getY() {
        return y;
    }

    /**
     * Valid only when cell is obtained from the arrangement.
     * @return y the cell height
     */
    public double getCellHeight() {
        return height;
    }

    public void setCellWidth(double w) {
        width = w;
    }

    public double getCellWidth() {
        return width;
    }

    public void addBoxOutline(FxPathBuilder b, double x, double w, double h) {
        double y0 = getLayoutY();
        double y1 = y0 + h;

        b.moveto(x, y0);
        b.lineto(w, y0);
        b.lineto(w, y1);
        b.lineto(x, y1);
        b.lineto(x, y0);
    }

    /**
     * Returns the {@code PathElement} array for the caret at the given character index and bias,
     * translated to the {@code target} frame of reference.
     *
     * @param target the Region that provides the target frame of reference
     * @param charIndex the character index
     * @param leading the character bias
     * @return the array of path elements translated to the target coordinates
     */
    public PathElement[] getCaretShape(Region target, int charIndex, boolean leading) {
        PathElement[] p;
        if (content instanceof TextFlow f) {
            p = f.getCaretShape(charIndex, leading);
            if (p.length == 2) {
                PathElement p0 = p[0];
                PathElement p1 = p[1];
                if ((p0 instanceof MoveTo m0) && (p1 instanceof LineTo m1)) {
                    if (Math.abs(m0.getY() - m1.getY()) < 0.01) {
                        double x = m0.getX();
                        double y = m0.getY();
                        // empty line generates a single dot shape, not what we need
                        // using text flow height to get us a line caret shape
                        p[1] = new LineTo(x, y + f.getHeight());
                    }
                }
            }
        } else {
            p = new PathElement[] {
                new MoveTo(0.0, 0.0),
                new LineTo(0.0, content.getHeight())
            };
        }
        return RichUtils.translatePath(target, content, p);
    }

    /**
     * Returns the {@code PathElement} array for the underline shape,
     * translated to the {@code target} frame of reference.
     *
     * @param target the Region that provides the target frame of reference
     * @param start the start offset
     * @param end the end offset
     * @return the array of path elements translated to the target coordinates
     */
    public PathElement[] getUnderlineShape(Region target, int start, int end) {
        PathElement[] p;
        if (content instanceof TextFlow f) {
            p = f.getUnderlineShape(start, end);
        } else {
            double w = getWidth();
            double h = getHeight();

            p = new PathElement[] {
                new MoveTo(0.0, h),
                new LineTo(w, h)
            };
        }
        return RichUtils.translatePath(target, content, p);
    }

    /**
     * Returns the {@code PathElement} array for the range shape,
     * translated to the {@code target} frame of reference.
     *
     * @param target the Region that provides the target frame of reference
     * @param start the start offset
     * @param end the end offset
     * @return the array of path elements translated to the target coordinates
     */
    public PathElement[] getRangeShape(Region target, int start, int end) {
        PathElement[] p;
        if (content instanceof TextFlow f) {
            p = f.getRangeShape(start, end, true);
            if (p.length == 0) {
                p = new PathElement[] {
                    new MoveTo(0.0, 0.0),
                    new LineTo(0.0, f.getHeight())
                };
            }
        } else {
            double w = getWidth();
            double h = getHeight();

            p = new PathElement[] {
                new MoveTo(0.0, 0.0),
                new LineTo(w, 0.0),
                new LineTo(w, h),
                new LineTo(0.0, h),
                new LineTo(0.0, 0.0)
            };
        }
        return RichUtils.translatePath(target, content, p);
    }

    /**
     * Highlights the specified text range.
     *
     * @param start start offset for the range
     * @param end end offset for the range
     * @param color highlight color
     */
    public void addHighlight(int start, int end, Color color) {
        HighlightShape.addTo(content, HighlightShape.Type.HIGHLIGHT, start, end, color);
    }

    /**
     * Highlights the specified text range, using style names.
     *
     * @param start start offset for the range
     * @param end end offset for the range
     * @param styles CSS style names
     */
    public void addHighlight(int start, int end, String... styles) {
        HighlightShape.addTo(content, HighlightShape.Type.HIGHLIGHT, start, end, styles);
    }

    /**
     * Underlines the specified text range with wavy underline (as typically used by a spell checker).
     *
     * @param start start offset for the range
     * @param end end offset for the range
     * @param color highlight color
     */
    public void addWavyUnderline(int start, int end, Color color) {
        HighlightShape.addTo(content, HighlightShape.Type.WAVY_UNDERLINE, start, end, color);
    }

    /**
     * Underlines the specified text range with wavy underline (as typically used by a spell checker),
     * using style names.
     *
     * @param start start offset for the range
     * @param end end offset for the range
     * @param styles CSS style names
     */
    public void addWavyUnderline(int start, int end, String... styles) {
        HighlightShape.addTo(content, HighlightShape.Type.WAVY_UNDERLINE, start, end, styles);
    }

    /**
     * Sets the bullet decoration by adding a Label with the specified character.
     *
     * @param bullet
     */
    public void setBullet(String bullet) {
        Label b = new Label(bullet);
        b.setAlignment(Pos.TOP_CENTER);
        // TODO get some attributes from the first text segment - font? color? or use default paragraph attrs?
        setLeft(b);
    }

    /**
     * Returns line spacing if the content is a {@code TextFlow}, 0.0 otherwise.
     *
     * @return the line spacing
     */
    public double getLineSpacing() {
        if (content instanceof TextFlow f) {
            return f.getLineSpacing();
        }
        return 0.0;
    }

    /**
     * Returns the line index of the given character offset.
     *
     * @param offset the character offset
     * @return the line index
     */
    public Integer lineForOffset(int offset) {
        if (content instanceof TextFlow f) {
            return RichUtils.lineForOffset(f, offset);
        }
        return null;
    }

    /**
     * Returns the line start offset of the given line index.
     *
     * @param line the line index
     * @return the line start offset
     */
    public Integer lineStart(int line) {
        if (content instanceof TextFlow f) {
            return RichUtils.lineStart(f, line);
        }
        return null;
    }

    /**
     * Returns the line end offset of the given line index.
     *
     * @param line the line index
     * @return the line offset
     */
    public Integer lineEnd(int line) {
        if (content instanceof TextFlow f) {
            return RichUtils.lineEnd(f, line);
        }
        return null;
    }

    private RangeInfo textRange() {
        if (content instanceof TextFlow f) {
            LayoutInfo la = f.getLayoutInfo();
            double sp = f.getLineSpacing();
            return RangeInfo.of(la, sp, height);
        }
        return RangeInfo.of(height);
    }

    public boolean isOutsideTextRangeY(double y) {
        if (getTextLength() == 0) {
            // there is no text
            return true;
        }
        RangeInfo ri = textRange();
        return ri.isOutsideTextRangeY(y - snappedTopInset());
    }

    public double getFirstLineMidY() {
        RangeInfo ri = textRange();
        return snappedTopInset() + ri.getFirstLineMidY();
    }

    public double getLastLineMidY() {
        RangeInfo ri = textRange();
        return snappedTopInset() + ri.getLastLineMidY();
    }

    public double findHitCandidate(double cellY) {
        double dy = snappedTopInset();
        RangeInfo ri = textRange();
        return ri.findHitMidpoint(cellY - dy) + dy;
    }

    public TextPos getTextPos(double cellX, double cellY) {
        double py = cellY - y;
        if (py < 0) {
            return TextPos.ofLeading(index, 0);
        } else if (py < height) {
            if (content instanceof TextFlow f) {
                Point2D p = new Point2D(cellX - content.getLayoutX(), py - content.getLayoutY());
                HitInfo h = f.getHitInfo(p);
                int ii = h.getInsertionIndex();
                int ci = h.getCharIndex();
                boolean leading = h.isLeading();
                return new TextPos(index, ii, ci, leading);
            } else {
                return TextPos.ofLeading(index, 0);
            }
        }

        int cix = 0;
        if (content instanceof TextFlow f) {
            cix = RichUtils.getTextLength(f);
        }
        return TextPos.ofLeading(index, cix);
    }

    public Integer lineEdge(boolean start, int caretIndex, int caretOffset) {
        if (content instanceof TextFlow f) {
            int line = RichUtils.lineForOffset(f, caretOffset);
            if (start) {
                return RichUtils.lineStart(f, line);
            } else {
                return RichUtils.lineEnd(f, line);
            }
        }
        return null;
    }

    public void setParagraphAttributes(StyleAttributeMap a, double defaultInterval) {
        Double firstLineIndent = a.getFirstLineIndent();
        if (firstLineIndent != null) {
            add(new FirstLineIndentSpacer(firstLineIndent));
        }

        TabStops tabStops = a.getTabStops();
        if ((tabStops == null) && (defaultInterval == 0.0)) {
            return;
        }

        TabStopPolicy p = new TabStopPolicy();
        if (tabStops != null) {
            p.tabStops().setAll(tabStops);
        }
        p.setDefaultInterval(defaultInterval);
        flow().setTabStopPolicy(p);
    }

    @Override
    public void requestLayout() {
        super.requestLayout();

        if (embedsNode) {
            VFlow vf = RichUtils.getParentOfClass(VFlow.class, this);
            if (vf != null) {
                if (!vf.inReflow()) {
                    vf.requestLayout();
                }
            }
        }
    }

    public void updateVFlowContext(VFlow f) {
        if (clients != null) {
            for (RequiresComplexLayout r : clients) {
                r.updateVFlowContext(f);
            }
        }
    }

    // collects and coalesces decorations that run over more than one segment
    public void decorateRun(int length, StyleAttribute<?> a, CellContext.RunDecor type, String styleName) {
        if (decorator == null) {
            decorator = new Decorator(flow());
        }
        decorator.addRun(length, a, type, styleName);
    }

    /// Applies decorations in a consistent order (sorted by style name).
    public void applyDecorations() {
        if (decorator != null) {
            for (DecorationRun d : decorator.getSortedRuns()) {
                switch (d.type) {
                case HIGHLIGHT:
                    addHighlight(d.start, d.end, d.styleName);
                    break;
                case WAVY_UNDERLINE:
                    addWavyUnderline(d.start, d.end, d.styleName);
                    break;
                }
            }
            decorator = null;
        }
    }

    /// Adds an ellipsis node at the end of the text to indicate code folding
    public void addFoldingDecoration(Font f, String symbol) {
        FoldDecoration d = new FoldDecoration((TextFlow)content, f, symbol);
        getChildren().add(d);
    }

    /// Decoration run spans multiple segments.
    private static class DecorationRun {
        public final CellContext.RunDecor type;
        public final String styleName;
        public final int start;
        public int end;

        public DecorationRun(CellContext.RunDecor type, String styleName, int start, int length) {
            this.type = type;
            this.styleName = styleName;
            this.start = start;
            this.end = start + length;
        }

        public void extend(int length) {
            end += length;
        }
    }

    /// keeps track of coalesced decorated runs
    private static class Decorator {
        private final TextFlow flow;
        private int offset;
        private int lastCount;
        private final ArrayList<DecorationRun> runs = new ArrayList<>(4);
        private HashMap<StyleAttribute<?>, DecorationRun> byType = new HashMap<>();
        private static Comparator<DecorationRun> sorter;

        public Decorator(TextFlow flow) {
            this.flow = flow;
        }

        public void addRun(int length, StyleAttribute<?> a, CellContext.RunDecor type, String styleName) {
            // compute offset
            int count = flow.getChildren().size();
            for (int i = lastCount; i < count; i++) {
                Node n = flow.getChildren().get(i);
                if (n instanceof Text t) {
                    offset += t.getText().length();
                } else if (n.isManaged()) { // ignoring highlights added in VFlow:824
                    offset++;
                }
            }

            DecorationRun d = byType.get(a);
            if ((d != null) && (d.end == offset)) {
                // coalesce runs
                d.extend(length);
            } else {
                d = new DecorationRun(type, styleName, offset, length);
                runs.add(d);
                byType.put(a, d);
            }
            lastCount = count;
        }

        public ArrayList<DecorationRun> getSortedRuns() {
            if (sorter == null) {
                sorter = new Comparator<DecorationRun>() {
                    @Override
                    public int compare(DecorationRun a, DecorationRun b) {
                        return a.styleName.compareTo(b.styleName);
                    }
                };
            }
            Collections.sort(runs, sorter);
            return runs;
        }
    }
}
