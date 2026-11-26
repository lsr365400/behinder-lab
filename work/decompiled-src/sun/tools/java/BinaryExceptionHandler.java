/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.ClassDeclaration;

public class BinaryExceptionHandler {
    public int startPC;
    public int endPC;
    public int handlerPC;
    public ClassDeclaration exceptionClass;

    BinaryExceptionHandler(int n, int n2, int n3, ClassDeclaration classDeclaration) {
        this.startPC = n;
        this.endPC = n2;
        this.handlerPC = n3;
        this.exceptionClass = classDeclaration;
    }
}

