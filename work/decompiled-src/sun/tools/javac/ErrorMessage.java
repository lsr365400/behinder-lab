/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.javac;

@Deprecated
final class ErrorMessage {
    long where;
    String message;
    ErrorMessage next;

    ErrorMessage(long l, String string) {
        this.where = l;
        this.message = string;
    }
}

