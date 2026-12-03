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

import javafx.geometry.Bounds;
import javafx.scene.paint.Color;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.PathElement;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import com.sun.jfx.incubator.scene.control.richtext.util.RichUtils;

public class FoldDecoration extends Text {

    public FoldDecoration(TextFlow owner, Font f) {
        super("…");
        getStyleClass().add("fold-recoration");
        setFill(Color.gray(0.5, 0.7));
        setFont(f);
        setManaged(false);

        owner.widthProperty().subscribe((_) -> {
            updateLocation(owner);
        });
    }

    // TODO RTL
    private void updateLocation(TextFlow f) {
        int len = RichUtils.getTextLength(f);
        if (len == 0) {
            Bounds b = f.getBoundsInParent();
            setLayoutX(b.getMaxX());
            setLayoutY((b.getMaxY() - b.getMinY()) / 2.0);
        } else {
            double xmax = Double.NEGATIVE_INFINITY;
            double ymin = Double.POSITIVE_INFINITY;
            double ymax = Double.NEGATIVE_INFINITY;
            PathElement[] es = f.getRangeShape(len - 1, len, false);
            for (PathElement em : es) {
                if (em instanceof MoveTo t) {
                    double x = t.getX();
                    double y = t.getY();
                    if (xmax < x) {
                        xmax = x;
                    }
                    if (ymin > y) {
                        ymin = y;
                    }
                    if (ymax < y) {
                        ymax = y;
                    }
                } else if (em instanceof LineTo t) {
                    double x = t.getX();
                    double y = t.getY();
                    if (xmax < x) {
                        xmax = x;
                    }
                    if (ymin > y) {
                        ymin = y;
                    }
                    if (ymax < y) {
                        ymax = y;
                    }
                }
            }
            setLayoutX(xmax);
            setLayoutY((ymax - ymin) / 2.0);
        }
    }
}
