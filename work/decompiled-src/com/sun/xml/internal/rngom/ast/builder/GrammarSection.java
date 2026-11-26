/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.ast.builder;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.CommentList;
import com.sun.xml.internal.rngom.ast.builder.Div;
import com.sun.xml.internal.rngom.ast.builder.Include;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedElementAnnotation;
import com.sun.xml.internal.rngom.ast.om.ParsedPattern;

public interface GrammarSection<P extends ParsedPattern, E extends ParsedElementAnnotation, L extends Location, A extends Annotations<E, L, CL>, CL extends CommentList<L>> {
    public static final Combine COMBINE_CHOICE = new Combine("choice");
    public static final Combine COMBINE_INTERLEAVE = new Combine("interleave");
    public static final String START = "\u0000#start\u0000";

    public void define(String var1, Combine var2, P var3, L var4, A var5) throws BuildException;

    public void topLevelAnnotation(E var1) throws BuildException;

    public void topLevelComment(CL var1) throws BuildException;

    public Div<P, E, L, A, CL> makeDiv();

    public Include<P, E, L, A, CL> makeInclude();

    public static final class Combine {
        private final String name;

        private Combine(String name) {
            this.name = name;
        }

        public final String toString() {
            return this.name;
        }
    }
}

