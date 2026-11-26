/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.server;

import com.sun.tools.hat.internal.server.QueryHandler;
import java.io.BufferedInputStream;
import java.io.InputStream;

class OQLHelp
extends QueryHandler {
    @Override
    public void run() {
        InputStream inputStream2 = this.getClass().getResourceAsStream("/com/sun/tools/hat/resources/oqlhelp.html");
        int n = -1;
        try {
            inputStream2 = new BufferedInputStream(inputStream2);
            while ((n = inputStream2.read()) != -1) {
                this.out.print((char)n);
            }
        } catch (Exception exception) {
            this.printException(exception);
        }
    }
}

