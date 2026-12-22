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

package com.sun.jfx.incubator.scene.control.richtext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.transformation.SortedList;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.util.Subscription;
import com.sun.jfx.incubator.scene.control.richtext.util.RichUtils;
import jfx.incubator.scene.control.richtext.model.CodeTextModel;
import jfx.incubator.scene.control.richtext.model.ContentChange;
import jfx.incubator.scene.control.richtext.model.FoldRange;
import jfx.incubator.scene.control.richtext.model.StyledTextModel;

/// Manages code folding and its visual representation -
/// a gutter with zero or more fold toggles.
/// Folding applies only to `CodeArea`, although this controller is a part of common `VFlow`.
///
/// This controller implements the following behavior:
/// - a left-click on a toggle collapses or expands the corresponding range
/// - a collapsed range displays its first paragraph followed by an ellipsis
/// - a selection that intersects the range is cleared, and the caret moves immediately after the range,
///   unless the selection is confined to the first paragraph
/// - nested ranges are allowed
/// - handles background updates in the presence of folding
///
public class FoldController implements StyledTextModel.Listener {

    private final VFlow vflow;
    private final Pane gutter;
    private CodeTextModel model;
    private Subscription sub;
    private ArrayList<FoldRange> collapsed;

    public FoldController(VFlow vflow) {
        this.vflow = vflow;
        gutter = new ClippedPane("fold-gutter");
        gutter.setManaged(false);

        sub = vflow.control.modelProperty().subscribe((m) -> {
            if (model != null) {
                model.removeListener(this);
                model = null;
            }
            if (m instanceof CodeTextModel cm) {
                m.addListener(this);
                model = cm;
            }
        });
    }

    public void dispose() {
        if (model != null) {
            model.removeListener(this);
        }
        if (sub != null) {
            sub.unsubscribe();
        }
    }

    public Pane getGutter() {
        return gutter;
    }

    public double getWidth() {
        return gutter.prefWidth(-1);
    }

    public FoldRange getCollapsedRange(int modelIndex) {
        if (collapsed != null) {
            // expecting a small number of folded ranges, so linear search should be ok
            for (FoldRange f : collapsed) {
                if (f.start() > modelIndex) {
                    break;
                } else if (f.contains(modelIndex)) {
                    return f;
                }
            }
        }
        return null;
    }

    public void updateToggles(CellArrangement arrangement) {
        List<FoldRange> fs;
        if (model != null) {
            int start = arrangement.topIndex();
            int end = arrangement.bottomIndex();
            fs = model.getFoldRanges(start, end);
        } else {
            fs = null;
        }

        List<Node> children = gutter.getChildren();
        if ((fs == null) || fs.isEmpty()) {
            children.clear();
            return;
        }

        // update visible toggles
        int n = 0;
        for (FoldRange f : fs) {
            TextCell c = arrangement.getCell(f.start());
            if (c == null) {
                // can be inside a folded range already
                continue;
            }

            FoldToggle t;
            if (n < children.size()) {
                t = (FoldToggle)children.get(n);
            } else {
                t = new FoldToggle();
                t.addEventHandler(MouseEvent.MOUSE_CLICKED, (ev) -> {
                    if (ev.getButton() == MouseButton.PRIMARY) {
                        handleToggle(t);
                    }
                });
                children.add(t);
            }
            boolean folded = (getCollapsedRange(f.start()) != null);
            t.setFolded(folded);
            t.setRange(f);

            RichUtils.layoutInArea(t, 0, c.getY(), getWidth(), c.getCellHeight());
            n++;
        }

        // remove overflow
        for (int i = children.size() - 1; i >= n; --i) {
            children.remove(i);
        }
    }

    @Override
    public void onContentChange(ContentChange ch) {
        if ((collapsed == null) || !ch.isEdit()) {
            return;
        }

        // FIX an edit might have changed the ranges
        // tricky scenarios:
        // - previously existing fold before the viewport is removed
        // - we have to query the model on each edit, instead of the model telling us the folds have changed (async)

        int min = ch.getStart().index();
        int max = ch.getEnd().index();
        // expand if the edit is within any collapsed range
        for (int i = collapsed.size() - 1; i >= 0; i--) {
            FoldRange f = collapsed.get(i);
            if (f.intersects(min, max)) {
                collapsed.remove(i);
            }
        }

        // need to re-query, and determine whether fold ranges changed

        int delta = ch.getLinesAdded() - (ch.getEnd().index() - ch.getStart().index());
        if (delta == 0) {
            // TODO fold range might have changed regardless...  need to re-query
            return;
        }
        // update affected ranges
        for (int i = collapsed.size() - 1; i >= 0; i--) {
            FoldRange f = collapsed.get(i);
            if (f.start() >= min) {
                f = new FoldRange(f.start() + delta, f.end() + delta, f.symbol());
                collapsed.set(i, f);
            }
        }
    }

    private void handleToggle(FoldToggle t) {
        FoldRange f = t.getFoldRange();
        boolean folded = (getCollapsedRange(f.start()) != null);
        // move caret if selection intersects the range
        vflow.checkSelection_CodeArea(f, folded);
        if (folded) {
            // expand
            collapsed.remove(f);
        } else {
            // collapse
            insert(f);
        }
        t.setFolded(!folded);
        vflow.invalidateLayout();
    }

    private void insert(FoldRange fold) {
        int ix = fold.start();
        if (collapsed == null) {
            collapsed = new ArrayList<>();
        }
        int sz = collapsed.size();
        // TODO optimize: use binary search
        for (int i = 0; i < sz; i++) {
            FoldRange f = collapsed.get(i);
            if (f.start() > ix) {
                collapsed.add(i, fold);
                return;
            }
        }
        collapsed.add(fold);
    }

    /// Expands all collapsed ranges that include the specified model index.
    /// Returns true if the layout needs to be updated.
    public boolean expand(int modelIndex) {
        boolean rv = false;
        if (collapsed != null) {
            for (int i = collapsed.size() - 1; i >= 0; i--) {
                FoldRange f = collapsed.get(i);
                if (f.contains(modelIndex) && (f.start() != modelIndex)) {
                    collapsed.remove(i);
                    rv = true;
                }
            }
        }
        return rv;
    }
}
