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

import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.Optional
import org.gradle.process.ExecOperations

import javax.inject.Inject

class CompileHLSL6Task extends NativeCompileTask {
    private String shaderCompiler;
    private Map<String, String> projectEnv;
    private boolean isDebugNative;
    @Optional @InputDirectory File shaderIncludeDir;

    @Inject
    CompileHLSL6Task(ExecOperations execOperations) {
        super(execOperations);
    }

    protected File outputFile(File sourceFile) {
        new File("$output/${sourceFile.name.replace('.hlsl', '.cso')}");
    }

    @Override
    protected void prepareCompile() {
        super.prepareCompile();
        shaderCompiler = project.DXC.toString();
        projectEnv = fetchWinNativeCompileEnv();
        isDebugNative = project.getProperty("IS_DEBUG_NATIVE");
    }

    protected void doCompile(File sourceFile, File outputFile){
        final String _shaderCompiler = shaderCompiler;
        final Map<String, String> _projectEnv = projectEnv;
        final File _shaderIncludeDir = shaderIncludeDir;
        final boolean _isDebugNative = isDebugNative;

        def DEBUG_FLAGS = [ "/Zi", "/Qembed_debug", "/O0" ]
        def cmd = [_shaderCompiler, "/T", "ps_6_0", "/Fo", "$outputFile"];
        if (_shaderIncludeDir != null) {
            cmd.addAll(["/I", _shaderIncludeDir.toString()]);
        }
        if (_isDebugNative) {
            cmd.addAll(DEBUG_FLAGS);
        }
        cmd.add("$sourceFile");

        execCompile { spec ->
            spec.commandLine = cmd;
            spec.environment(_projectEnv);
        }
    }
}
