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

package com.sun.glass.ui;

import java.util.Arrays;
import java.util.List;

/**
 * The shadow that the renderer draws around a window, as a nine-slice image.
 */
public record WindowShadow(int top, int right, int bottom, int left, int slice,
                           int width, int height, int[] pixels) {

    public record Layer(float blur, float spread, float offsetY, float opacity) {}

    public static WindowShadow create(float cornerRadius, float scale, List<Layer> layers) {
        float top = 0, bottom = 0, sides = 0, maxBlur = 0, maxOffset = 0;

        for (Layer layer : layers) {
            float extent = layer.blur() + layer.spread();
            top = Math.max(top, extent - layer.offsetY());
            bottom = Math.max(bottom, extent + layer.offsetY());
            sides = Math.max(sides, extent);
            maxBlur = Math.max(maxBlur, layer.blur());
            maxOffset = Math.max(maxOffset, Math.abs(layer.offsetY()));
        }

        int insetTop = (int)Math.ceil(top * scale);
        int insetBottom = (int)Math.ceil(bottom * scale);
        int insetSides = (int)Math.ceil(sides * scale);

        int slice = (int)Math.ceil((cornerRadius + 1.5f * maxBlur + maxOffset) * scale);
        int boxSize = 2 * slice + 1;
        int width = insetSides + boxSize + insetSides;
        int height = insetTop + boxSize + insetBottom;

        double[] transparency = new double[width * height];
        Arrays.fill(transparency, 1);

        for (Layer layer : layers) {
            double spread = layer.spread() * scale;
            double radius = Math.min((cornerRadius + layer.spread()) * scale, boxSize / 2.0 + spread);
            double[] coverage = fillRoundedBox(width, height,
                                               insetSides + boxSize / 2.0,
                                               insetTop + boxSize / 2.0 + layer.offsetY() * scale,
                                               boxSize / 2.0 + spread, radius);
            blur(coverage, width, height, layer.blur() * scale / 2);

            for (int i = 0; i < transparency.length; ++i) {
                transparency[i] *= 1 - layer.opacity() * coverage[i];
            }
        }

        int[] pixels = new int[width * height];
        for (int i = 0; i < pixels.length; ++i) {
            pixels[i] = (int)Math.round((1 - transparency[i]) * 255) << 24;
        }

        return new WindowShadow(insetTop, insetSides, insetBottom, insetSides, slice, width, height, pixels);
    }

    private static double[] fillRoundedBox(int width, int height, double centerX, double centerY,
                                           double halfSize, double radius) {
        double[] coverage = new double[width * height];
        double inner = halfSize - radius;

        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                double qx = Math.abs(x + 0.5 - centerX) - inner;
                double qy = Math.abs(y + 0.5 - centerY) - inner;
                double distance = Math.hypot(Math.max(qx, 0), Math.max(qy, 0))
                                  + Math.min(Math.max(qx, qy), 0) - radius;
                coverage[y * width + x] = Math.clamp(0.5 - distance, 0, 1);
            }
        }

        return coverage;
    }

    private static void blur(double[] data, int width, int height, double sigma) {
        if (sigma <= 0) {
            return;
        }

        int radius = (int)Math.ceil(3 * sigma);
        double[] kernel = new double[2 * radius + 1];
        double sum = 0;

        for (int i = -radius; i <= radius; ++i) {
            kernel[i + radius] = Math.exp(-(i * i) / (2 * sigma * sigma));
            sum += kernel[i + radius];
        }

        for (int i = 0; i < kernel.length; ++i) {
            kernel[i] /= sum;
        }

        double[] temp = new double[data.length];

        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                double value = 0;
                for (int k = -radius; k <= radius; ++k) {
                    int sx = x + k;
                    if (sx >= 0 && sx < width) {
                        value += kernel[k + radius] * data[y * width + sx];
                    }
                }
                temp[y * width + x] = value;
            }
        }

        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                double value = 0;
                for (int k = -radius; k <= radius; ++k) {
                    int sy = y + k;
                    if (sy >= 0 && sy < height) {
                        value += kernel[k + radius] * temp[sy * width + x];
                    }
                }
                data[y * width + x] = value;
            }
        }
    }
}
