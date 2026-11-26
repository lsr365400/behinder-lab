/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.ast.builder;

import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.CommentList;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedElementAnnotation;

public interface Annotations<E extends ParsedElementAnnotation, L extends Location, CL extends CommentList<L>> {
    public void addAttribute(String var1, String var2, String var3, String var4, L var5) throws BuildException;

    public void addElement(E var1) throws BuildException;

    public void addComment(CL var1) throws BuildException;

    public void addLeadingComment(CL var1) throws BuildException;
}

