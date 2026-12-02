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
import java.util.List;
import javafx.beans.property.ObjectProperty;
import javafx.css.PseudoClass;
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

/// Manages code folding logic and the visual representation: the folding gutter
/// and a number of toggles.  The folding only applies to the `CodeArea`,
/// even though this controller is technically a part of the common `VFlow`.
///
/// This controller implements the following behavior:
/// - a left mouse click on a toggle collapses or expands the range
/// - collapsed range displays the first line followed by a `…` decoration
/// - existing selection that intersects the folding range is replaced by moving the caret at the end of range,
///   unless the selection is limited to the first line
///
public class FoldController implements StyledTextModel.Listener {

    /// Pseudostyle indicates the "folded" state.
    public static final PseudoClass COLLAPSED = PseudoClass.getPseudoClass("collapsed");

    private final VFlow vflow;
    private final Pane gutter;
    private CodeTextModel model;
    private Subscription sub;
    private ArrayList<FoldRange> collapsed; // not sorted

    public FoldController(VFlow vflow) {
        this.vflow = vflow;
        gutter = new ClippedPane("fold-gutter");
        gutter.setManaged(false);

        // listen to the model changes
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
                if (f.contains(modelIndex)) {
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

            RichUtils.layoutInArea(t, 0, c.getY(), getWidth(), c.getHeight());
            n++;
        }

        // remove overflow
        for (int i = children.size() - 1; i >= n; --i) {
            children.remove(i);
        }
    }

    @Override
    public void onContentChange(ContentChange ch) {
        if (!ch.isEdit()) {
            return;
        }
        if (collapsed == null) {
            return;
        }
        int min = ch.getStart().index();
        int max = ch.getEnd().index();
        // expand if the edit is within any collapsed range
        for (int i = collapsed.size() - 1; i >= 0; i--) {
            FoldRange f = collapsed.get(i);
            if (f.intersects(min, max)) {
                collapsed.remove(i);
            }
        }
        int delta = ch.getLinesAdded() - (ch.getEnd().index() - ch.getStart().index());
        if (delta == 0) {
            return;
        }
        // update affected ranges
        for (int i = collapsed.size() - 1; i >= 0; i--) {
            FoldRange f = collapsed.get(i);
            if (f.start() >= min) {
                f = new FoldRange(f.start() + delta, f.end() + delta);
                collapsed.set(i, f);
            }
        }
    }

    private void handleToggle(FoldToggle t) {
        FoldRange f = t.getFoldRange();
        // deselect if selection intersects the range
        vflow.checkSelection(f);
        boolean folded = (getCollapsedRange(f.start()) != null);
        if (folded) {
            // expand
            collapsed.remove(f);
        } else {
            // collapse
            if (collapsed == null) {
                collapsed = new ArrayList<>();
            }
            collapsed.add(f);
        }
        t.setFolded(!folded);
        vflow.invalidateLayout();
    }
}
