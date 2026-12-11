/*
 * Copyright (c) 2024, 2026, Oracle and/or its affiliates. All rights reserved.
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

package com.sun.prism.d3d12;

import com.sun.prism.PixelFormat;
import com.sun.prism.impl.Disposer;
import com.sun.prism.impl.PrismTrace;
import com.sun.prism.d3d12.ni.D3D12NativeRenderTarget;
import com.sun.prism.d3d12.ni.D3D12NativeTexture;

class D3D12TextureData implements Disposer.Record {

    private D3D12Context mContext;
    private D3D12NativeTexture mTexture;
    private D3D12NativeRenderTarget mRenderTarget;

    D3D12TextureData(D3D12Context ctx, D3D12NativeTexture tex, D3D12NativeRenderTarget rt, int width, int height, PixelFormat format) {
        mContext = ctx;
        mTexture = tex;
        mRenderTarget = rt;

        long size = isRTT()
            ? mRenderTarget.getSize()
            : mTexture.getSize();

        if (isRTT()) {
            PrismTrace.rttCreated(mRenderTarget.getPtr(), width, height, size);
        } else {
            PrismTrace.textureCreated(mTexture.getPtr(), width, height, size);
        }
    }

    @Override
    public void dispose() {
        if (mTexture != null) {
            int slot = mContext.getTextureBoundSlot(mTexture);
            if (slot >= 0) {
                // disposing a bound texture might be done before its been used and buffered vertices were consumed
                // see WebView's WebPage.copyArea for example
                // This guarantees the texture will be queued for consumption in the RenderThread
                mContext.flushVertexBuffer();
                // unbinds the texture from the D3D12 RenderingContext
                mContext.updateTexture(slot, null);
            }
        }

        if (isRTT()) {
            PrismTrace.rttDisposed(mRenderTarget.getPtr());
            mRenderTarget.dispose();
            mTexture.dispose();
        } else {
            PrismTrace.textureDisposed(mTexture.getPtr());
            mTexture.dispose();
        }
    }

    public boolean isValid() {
        if (isRTT()) {
            return mRenderTarget.isValid() && mTexture.isValid();
        } else {
            return mTexture.isValid();
        }
    }

    public final boolean isRTT() {
        return mRenderTarget != null;
    }

    public long getSize() {
        if (!isValid()) return 0;

        if (isRTT()) {
            return mRenderTarget.getSize();
        } else {
            return mTexture.getSize();
        }
    }

    D3D12NativeTexture getNativeTexture() {
        return mTexture;
    }

    D3D12NativeRenderTarget getRenderTarget() {
        return mRenderTarget;
    }
}
