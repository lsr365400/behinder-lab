/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary.visitor;

import com.sun.xml.internal.rngom.binary.Pattern;
import com.sun.xml.internal.rngom.nc.NameClass;
import org.relaxng.datatype.Datatype;

public interface PatternVisitor {
    public void visitEmpty();

    public void visitNotAllowed();

    public void visitError();

    public void visitAfter(Pattern var1, Pattern var2);

    public void visitGroup(Pattern var1, Pattern var2);

    public void visitInterleave(Pattern var1, Pattern var2);

    public void visitChoice(Pattern var1, Pattern var2);

    public void visitOneOrMore(Pattern var1);

    public void visitElement(NameClass var1, Pattern var2);

    public void visitAttribute(NameClass var1, Pattern var2);

    public void visitData(Datatype var1);

    public void visitDataExcept(Datatype var1, Pattern var2);

    public void visitValue(Datatype var1, Object var2);

    public void visitText();

    public void visitList(Pattern var1);
}

