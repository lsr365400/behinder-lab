/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.parser;

import com.sun.tools.hat.internal.model.Snapshot;
import com.sun.tools.hat.internal.parser.HprofReader;
import com.sun.tools.hat.internal.parser.PositionDataInputStream;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FilterInputStream;
import java.io.IOException;

public abstract class Reader {
    protected PositionDataInputStream in;

    protected Reader(PositionDataInputStream positionDataInputStream) {
        this.in = positionDataInputStream;
    }

    public abstract Snapshot read() throws IOException;

    public static Snapshot readFile(String string, boolean bl, int n) throws IOException {
        Object object;
        int n2 = 1;
        int n3 = string.lastIndexOf(35);
        if (n3 > -1) {
            object = string.substring(n3 + 1, string.length());
            try {
                n2 = Integer.parseInt((String)object, 10);
            } catch (NumberFormatException numberFormatException) {
                String string2 = "In file name \"" + string + "\", a dump number was expected after the :, but \"" + (String)object + "\" was found instead.";
                System.err.println(string2);
                throw new IOException(string2);
            }
            string = string.substring(0, n3);
        }
        object = new PositionDataInputStream(new BufferedInputStream(new FileInputStream(string)));
        try {
            int n4 = ((DataInputStream)object).readInt();
            if (n4 == 1245795905) {
                HprofReader hprofReader = new HprofReader(string, (PositionDataInputStream)object, n2, bl, n);
                Snapshot snapshot = ((Reader)hprofReader).read();
                return snapshot;
            }
            throw new IOException("Unrecognized magic number: " + n4);
        } finally {
            ((FilterInputStream)object).close();
        }
    }
}

