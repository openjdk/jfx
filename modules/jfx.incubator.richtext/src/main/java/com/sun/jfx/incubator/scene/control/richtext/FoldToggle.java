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

import javafx.css.PseudoClass;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import jfx.incubator.scene.control.richtext.model.FoldRange;

/// Provides the outer mouse target and the collapsed/expanded decoration of the code folding toggle.
public class FoldToggle extends StackPane {

    /// Pseudo-class indicating the collapsed state.
    public static final PseudoClass COLLAPSED = PseudoClass.getPseudoClass("collapsed");

    private FoldRange range;

    public FoldToggle() {
        getStyleClass().add("fold-toggle-outer");
        setManaged(false);

        Pane t = new Pane();
        t.setMouseTransparent(true);
        t.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        t.getStyleClass().add("fold-toggle");
        getChildren().addAll(t);
    }

    public void setRange(FoldRange r) {
        this.range = r;
    }

    public FoldRange getFoldRange() {
        return range;
    }

    public void setFolded(boolean on) {
        getChildren().get(0).pseudoClassStateChanged(COLLAPSED, on);
    }
}
