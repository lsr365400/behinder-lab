/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.ast.builder;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.CommentList;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedElementAnnotation;
import com.sun.xml.internal.rngom.ast.om.ParsedNameClass;
import java.util.List;

public interface NameClassBuilder<N extends ParsedNameClass, E extends ParsedElementAnnotation, L extends Location, A extends Annotations<E, L, CL>, CL extends CommentList<L>> {
    public N annotate(N var1, A var2) throws BuildException;

    public N annotateAfter(N var1, E var2) throws BuildException;

    public N commentAfter(N var1, CL var2) throws BuildException;

    public N makeChoice(List<N> var1, L var2, A var3);

    public N makeName(String var1, String var2, String var3, L var4, A var5);

    public N makeNsName(String var1, L var2, A var3);

    public N makeNsName(String var1, N var2, L var3, A var4);

    public N makeAnyName(L var1, A var2);

    public N makeAnyName(N var1, L var2, A var3);

    public N makeErrorNameClass();
}

