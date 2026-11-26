/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.IncludeEntry;

class ScannerData {
    String indent = "";
    IncludeEntry fileEntry = null;
    String filename = "";
    char[] fileBytes = null;
    int fileIndex = 0;
    int oldIndex = 0;
    char ch;
    int line = 1;
    int oldLine = 1;
    boolean macrodata = false;
    boolean includeIsImport = false;

    public ScannerData() {
    }

    public ScannerData(ScannerData scannerData) {
        this.indent = scannerData.indent;
        this.fileEntry = scannerData.fileEntry;
        this.filename = scannerData.filename;
        this.fileBytes = scannerData.fileBytes;
        this.fileIndex = scannerData.fileIndex;
        this.oldIndex = scannerData.oldIndex;
        this.ch = scannerData.ch;
        this.line = scannerData.line;
        this.oldLine = scannerData.oldLine;
        this.macrodata = scannerData.macrodata;
        this.includeIsImport = scannerData.includeIsImport;
    }
}

