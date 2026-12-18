/*
 * Copyright (c) 2023, 2026, Oracle and/or its affiliates.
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

import java.text.MessageFormat;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import com.oracle.demo.richtext.util.FX;
import jfx.incubator.scene.control.richtext.SelectionSegment;
import jfx.incubator.scene.control.richtext.TextPos;

/**
 * CodeArea Demo window
 *
 * @author Andy Goryachev
 */
public class CodeAreaWindow extends Stage {
    public final CodeAreaDemoPane demoPane;
    public final Label status;

    public CodeAreaWindow() {
        demoPane = new CodeAreaDemoPane();

        MenuBar mb = new MenuBar();
        // file
        FX.menu(mb, "File");
        FX.item(mb, "New Window", this::newWindow);
        FX.separator(mb);
        FX.item(mb, "Close Window", this::hide);
        FX.separator(mb);
        FX.item(mb, "Quit", () -> Platform.exit());
        // model
        FX.menu(mb, "Model");
        FX.item(mb, "Select Range", this::openSelectDialog);
        // theme
        FX.menu(mb, "Theme");
        FX.item(mb, "modena.css", this::useModena);
        FX.item(mb, "caspian.css", this::useCaspian);

        status = new Label();
        status.setPadding(new Insets(2, 10, 2, 10));

        BorderPane bp = new BorderPane();
        bp.setTop(mb);
        bp.setCenter(demoPane);
        bp.setBottom(status);

        Scene scene = new Scene(bp);
        setScene(scene);
        setTitle(
            "CodeArea Tester  JFX:" + System.getProperty("javafx.runtime.version") +
            "  JDK:" + System.getProperty("java.version")
        );
        setWidth(1200);
        setHeight(600);

        demoPane.control.selectionProperty().addListener((_,_,_) -> updateStatus());
    }

    private void updateStatus() {
        SelectionSegment sel = demoPane.control.getSelection();
        String s = formatStatus(sel);
        status.setText(s);
    }

    private String formatStatus(SelectionSegment sel) {
        if (sel == null) {
            return null;
        } else if (sel.isCollapsed()) {
            TextPos p = sel.getCaret();
            return MessageFormat.format(" line: {0} column: {1}", p.index() + 1, p.offset() + 1);
        } else {
            TextPos p0 = sel.getMin();
            TextPos p1 = sel.getMax();
            return MessageFormat.format(
                " selected: {0}:{1} - {2}:{3}",
                p0.index() + 1,
                p0.offset() + 1,
                p1.index() + 1,
                p1.offset() + 1
            );
        }
    }

    private void newWindow() {
        double offset = 20;

        CodeAreaWindow w = new CodeAreaWindow();
        w.setX(getX() + offset);
        w.setY(getY() + offset);
        w.setWidth(getWidth());
        w.setHeight(getHeight());
        w.show();
        w.demoPane.control.setFont(demoPane.control.getFont());
    }

    private void useCaspian() {
        Application.setUserAgentStylesheet(Application.STYLESHEET_CASPIAN);
    }

    private void useModena() {
        Application.setUserAgentStylesheet(Application.STYLESHEET_MODENA);
    }

    private void openSelectDialog() {
        new SelectDialog(this).show();
    }
}
