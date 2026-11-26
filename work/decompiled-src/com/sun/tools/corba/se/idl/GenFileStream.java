/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Util;
import java.io.CharArrayWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class GenFileStream
extends PrintWriter {
    private CharArrayWriter charArrayWriter;
    private static CharArrayWriter tmpCharArrayWriter;
    private String name;

    public GenFileStream(String string) {
        tmpCharArrayWriter = new CharArrayWriter();
        super(tmpCharArrayWriter);
        this.charArrayWriter = tmpCharArrayWriter;
        this.name = string;
    }

    @Override
    public void close() {
        File file = new File(this.name);
        try {
            if (this.checkError()) {
                throw new IOException();
            }
            FileWriter fileWriter = new FileWriter(file);
            fileWriter.write(this.charArrayWriter.toCharArray());
            fileWriter.close();
        } catch (IOException iOException) {
            String[] stringArray = new String[]{this.name, iOException.toString()};
            System.err.println(Util.getMessage("GenFileStream.1", stringArray));
        }
        super.close();
    }

    public String name() {
        return this.name;
    }
}

