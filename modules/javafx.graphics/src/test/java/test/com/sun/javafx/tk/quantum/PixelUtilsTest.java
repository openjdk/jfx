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

package test.com.sun.javafx.tk.quantum;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import com.sun.glass.ui.Application;
import com.sun.glass.ui.Pixels;
import com.sun.javafx.tk.quantum.PixelUtils;
import com.sun.prism.Image;
import com.sun.prism.PixelFormat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PixelUtilsTest {
    private static Field eventThreadField;
    private static Thread previousEventThread;

    @BeforeAll
    public static void setEventThread() throws Exception {
        eventThreadField = Application.class.getDeclaredField("eventThread");
        eventThreadField.setAccessible(true);
        previousEventThread = (Thread) eventThreadField.get(null);
        eventThreadField.set(null, Thread.currentThread());
    }

    @AfterAll
    public static void restoreEventThread() throws Exception {
        eventThreadField.set(null, previousEventThread);
    }

    @Test
    public void shouldScaleIntArgbPreImage() {
        IntBuffer pixels = IntBuffer.allocate(4);

        pixels.put(0xffff0000);
        pixels.put(0xffff0000);
        pixels.put(0xffff0000);
        pixels.put(0xffff0000);
        pixels.rewind();

        Image image = Image.fromIntArgbPreData(pixels, 2, 2);
        Image scaled = PixelUtils.createScaledImage(image, 4, 4);

        assertEquals(4, scaled.getWidth());
        assertEquals(4, scaled.getHeight());
        assertEquals(PixelFormat.INT_ARGB_PRE, scaled.getPixelFormat());

        IntBuffer scaledPixels = (IntBuffer) scaled.getPixelBuffer();

        for (int i = 0; i < 16; i++) {
            assertEquals(0xffff0000, scaledPixels.get(i));
        }
    }

    @Test
    public void shouldScaleByteBgraPreImage() {
        ByteBuffer pixels = ByteBuffer.allocate(4 * 4);

        for (int i = 0; i < 4; i++) {
            pixels.put((byte) 0x00);  // B
            pixels.put((byte) 0x00);  // G
            pixels.put((byte) 0xff);  // R
            pixels.put((byte) 0xff);  // A
        }

        pixels.rewind();

        Image image = Image.fromByteBgraPreData(pixels, 2, 2);
        Image scaled = PixelUtils.createScaledImage(image, 4, 4);

        assertEquals(4, scaled.getWidth());
        assertEquals(4, scaled.getHeight());
        assertEquals(PixelFormat.INT_ARGB_PRE, scaled.getPixelFormat());

        IntBuffer scaledPixels = (IntBuffer) scaled.getPixelBuffer();

        for (int i = 0; i < 16; i++) {
            assertEquals(0xffff0000, scaledPixels.get(i));
        }
    }

    @Test
    public void shouldRejectUnsupportedImageFormat() {
        Image image = Image.fromByteAlphaData(ByteBuffer.allocate(1), 1, 1);

        assertThrows(IllegalArgumentException.class, () -> PixelUtils.createScaledImage(image, 2, 2));
    }

    @Test
    public void shouldConvertBytePixelsToImage() {
        ByteBuffer pixels = ByteBuffer.allocate(4 * 4);

        for (int i = 0; i < 4; i++) {
            pixels.put((byte) 0x00);
            pixels.put((byte) 0x3f);
            pixels.put((byte) 0x7f);
            pixels.put((byte) 0xff);
        }

        pixels.rewind();

        Image image = PixelUtils.pixelsToImage(new TestPixels(2, 2, pixels));

        assertEquals(2, image.getWidth());
        assertEquals(2, image.getHeight());
        assertEquals(PixelFormat.BYTE_BGRA_PRE, image.getPixelFormat());

        ByteBuffer imagePixels = (ByteBuffer) image.getPixelBuffer();

        for (int i = 0; i < 4; i++) {
            assertEquals(0x00, imagePixels.get(i * 4) & 0xff);
            assertEquals(0x3f, imagePixels.get(i * 4 + 1) & 0xff);
            assertEquals(0x7f, imagePixels.get(i * 4 + 2) & 0xff);
            assertEquals(0xff, imagePixels.get(i * 4 + 3) & 0xff);
        }
    }

    @Test
    public void shouldConvertIntPixelsToImage() {
        IntBuffer pixels = IntBuffer.allocate(4);

        pixels.put(0xff7f3f00);
        pixels.put(0xff7f3f00);
        pixels.put(0xff7f3f00);
        pixels.put(0xff7f3f00);
        pixels.rewind();

        Image image = PixelUtils.pixelsToImage(new TestPixels(2, 2, pixels));

        assertEquals(2, image.getWidth());
        assertEquals(2, image.getHeight());
        assertEquals(PixelFormat.INT_ARGB_PRE, image.getPixelFormat());

        IntBuffer imagePixels = (IntBuffer) image.getPixelBuffer();

        for (int i = 0; i < 4; i++) {
            assertEquals(0xff7f3f00, imagePixels.get(i));
        }
    }

    private static class TestPixels extends Pixels {
        TestPixels(int width, int height, ByteBuffer pixels) {
            super(width, height, pixels);
        }

        TestPixels(int width, int height, IntBuffer pixels) {
            super(width, height, pixels);
        }

        @Override
        protected void _fillDirectByteBuffer(ByteBuffer bb) {
        }

        @Override
        protected void _attachInt(long ptr, int w, int h, IntBuffer ints, int[] array, int offset) {
        }

        @Override
        protected void _attachByte(long ptr, int w, int h, ByteBuffer bytes, byte[] array, int offset) {
        }
    }
}
