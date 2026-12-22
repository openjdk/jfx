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

package jfx.incubator.scene.control.richtext.model;

import com.sun.jfx.incubator.scene.control.richtext.Params;

/**
 * Describes the range of paragraphs in the model which can be collapsed (folded) in the view.
 *
 * @param start the start paragraph index
 * @param end the end paragraph index, inclusive
 * @param symbol the symbol to be displayed when the range is collapsed (can be null)
 * @since 29
 */
public record FoldRange(int start, int end, String symbol) {

    /**
     * Constructs the fold range with the default symbol {@code "…"}.
     *
     * @param start the start paragraph index
     * @param end the end paragraph index, inclusive
     * @return the new instance
     */
    public static FoldRange of(int start, int end) {
        return new FoldRange(start, end, Params.FOLD_SYMBOL);
    }

    /**
     * Returns true if the specified paragraph index is within this range.
     * @param index the paragraph index
     * @return true if the index is within this range
     */
    public final boolean contains(int index) {
        return (index >= start) && (index <= end);
    }

    /**
     * Determines whether the two ranges intersect.
     * @param minIndex the smallest index
     * @param maxIndex the largest index
     * @return true if the two ranges intersect
     */
    public boolean intersects(int minIndex, int maxIndex) {
        if ((start > maxIndex) || (end < minIndex)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "FoldRange(" + start + "," + end + ")";
    }
}
