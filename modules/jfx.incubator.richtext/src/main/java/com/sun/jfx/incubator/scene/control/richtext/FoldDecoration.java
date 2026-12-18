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
import javafx.geometry.Point2D;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.PathElement;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;
import javafx.scene.text.TextFlow;
import com.sun.jfx.incubator.scene.control.richtext.util.RichUtils;

public class FoldDecoration extends Text {

    public FoldDecoration(TextFlow owner, Font f, String symbol) {
        super(symbol);
        getStyleClass().add("fold-decoration");
        setFont(f);
        setManaged(false);
        setBoundsType(TextBoundsType.VISUAL);

        owner.widthProperty().subscribe((_) -> {
            updateLocation(owner);
        });
    }

    // TODO RTL
    private void updateLocation(TextFlow flow) {
        double h = getFont().getSize() / 2.0;
        int len = RichUtils.getTextLength(flow);
        double xmax = Double.NEGATIVE_INFINITY;
        double ymin = Double.POSITIVE_INFINITY;
        double ymax = Double.NEGATIVE_INFINITY;
        if (len == 0) {
            Bounds b = flow.getLayoutBounds();
            xmax = b.getMinX();
            ymin = b.getMinY();
            ymax = b.getMaxY();
        } else {
            PathElement[] es = flow.getRangeShape(len - 1, len, false);
            for (PathElement em : es) {
                double x;
                double y;
                if (em instanceof MoveTo t) {
                    x = t.getX();
                    y = t.getY();
                 } else if (em instanceof LineTo t) {
                    x = t.getX();
                    y = t.getY();
                } else {
                    continue;
                }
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

            Point2D p = flow.localToParent(xmax, (ymin + ymax) / 2.0);
            Bounds b = getLayoutBounds();
            setLayoutX(p.getX() - b.getMinX());
            setLayoutY(p.getY() - (b.getMinY() + b.getMaxY()) / 2.0);
        }
    }
}
