/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws;

import com.sun.tools.internal.ws.Invoker;
import com.sun.tools.internal.ws.wscompile.WsimportTool;

public class WsImport {
    public static void main(String[] args2) throws Throwable {
        System.exit(Invoker.invoke("com.sun.tools.internal.ws.wscompile.WsimportTool", args2));
    }

    public static int doMain(String[] args2) throws Throwable {
        return new WsimportTool(System.out).run(args2) ? 0 : 1;
    }
}

