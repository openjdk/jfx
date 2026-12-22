/*
 * Copyright (c) 2026, Oracle and/or its affiliates.
 * All rights reserved. Use is subject to license terms.
 *
 * This file is available and licensed under the following license:
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  - Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 *  - Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in
 *    the documentation and/or other materials provided with the distribution.
 *  - Neither the name of Oracle Corporation nor the names of its
 *    contributors may be used to endorse or promote products derived
 *    from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.oracle.demo.richtext.codearea;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import com.oracle.demo.richtext.util.FX;
import jfx.incubator.scene.control.richtext.SelectionSegment;
import jfx.incubator.scene.control.richtext.TextPos;

public class SelectDialog extends Stage {

    private final CodeAreaWindow owner;
    private final TextField rangeField;

    public SelectDialog(CodeAreaWindow owner) {
        this.owner = owner;
        initOwner(owner);
        FX.name(this, "SelectDialog");
        setTitle("Select Range");

        rangeField = new TextField();
        GridPane.setHgrow(rangeField, Priority.ALWAYS);

        GridPane p = new GridPane();
        p.setPadding(new Insets(10));
        p.setHgap(5);
        p.setVgap(5);
        int r = 0;
        p.add(new Label("""
            Provide selection range (index:char), 1-based.
            Examples:
            1:2
            1:2-3:100
            """), 1, r);
        r++;
        p.add(new Label("Selection Range:"), 0, r);
        p.add(rangeField, 1, r);

        Button cancelButton = new Button("Cancel");
        cancelButton.setOnAction((ev) -> hide());

        Button selectButton = new Button("Select Range");
        selectButton.setOnAction((ev) -> select());

        BorderPane bp = new BorderPane();
        bp.setCenter(p);
        bp.setBottom(FX.buttonBar(cancelButton, selectButton));
        setScene(new Scene(bp, 500, 300));
    }

    private void select() {
        SelectionSegment sel = parseSelection(rangeField.getText());
        if (sel != null) {
            owner.demoPane.control.select(sel.getAnchor(), sel.getCaret());
        }
    }

    private static SelectionSegment parseSelection(String text) {
        TextPos p0 = null;
        TextPos p1 = null;
        String[] ss = text.split("-");
        switch (ss.length) {
        case 1:
            p0 = parseTextPos(ss[0]);
            break;
        case 2:
            p0 = parseTextPos(ss[0]);
            p1 = parseTextPos(ss[1]);
            break;
        default:
            return null;
        }
        if (p0 != null) {
            if (p1 == null) {
                p1 = p0;
            }
            return new SelectionSegment(p0, p1);
        }
        return null;
    }

    private static TextPos parseTextPos(String text) {
        try {
            String[] ss = text.split(":");
            if (ss.length == 2) {
                int ix = Integer.parseInt(ss[0]) - 1;
                int cx = Integer.parseInt(ss[1]) - 1;
                return TextPos.ofLeading(ix, cx);
            }
        } catch (Exception e) {
        }
        return null;
    }
}
