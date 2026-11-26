/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.ClassDefinition;
import sun.tools.java.IdentifierToken;
import sun.tools.java.Type;
import sun.tools.tree.Node;

public interface ParserActions {
    public void packageDeclaration(long var1, IdentifierToken var3);

    public void importClass(long var1, IdentifierToken var3);

    public void importPackage(long var1, IdentifierToken var3);

    public ClassDefinition beginClass(long var1, String var3, int var4, IdentifierToken var5, IdentifierToken var6, IdentifierToken[] var7);

    public void endClass(long var1, ClassDefinition var3);

    public void defineField(long var1, ClassDefinition var3, String var4, int var5, Type var6, IdentifierToken var7, IdentifierToken[] var8, IdentifierToken[] var9, Node var10);
}

