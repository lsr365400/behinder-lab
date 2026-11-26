/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.ast.builder;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.CommentList;
import com.sun.xml.internal.rngom.ast.builder.DataPatternBuilder;
import com.sun.xml.internal.rngom.ast.builder.ElementAnnotationBuilder;
import com.sun.xml.internal.rngom.ast.builder.Grammar;
import com.sun.xml.internal.rngom.ast.builder.NameClassBuilder;
import com.sun.xml.internal.rngom.ast.builder.Scope;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedElementAnnotation;
import com.sun.xml.internal.rngom.ast.om.ParsedNameClass;
import com.sun.xml.internal.rngom.ast.om.ParsedPattern;
import com.sun.xml.internal.rngom.parse.Context;
import com.sun.xml.internal.rngom.parse.IllegalSchemaException;
import com.sun.xml.internal.rngom.parse.Parseable;
import java.util.List;

public interface SchemaBuilder<N extends ParsedNameClass, P extends ParsedPattern, E extends ParsedElementAnnotation, L extends Location, A extends Annotations<E, L, CL>, CL extends CommentList<L>> {
    public NameClassBuilder<N, E, L, A, CL> getNameClassBuilder() throws BuildException;

    public P makeChoice(List<P> var1, L var2, A var3) throws BuildException;

    public P makeInterleave(List<P> var1, L var2, A var3) throws BuildException;

    public P makeGroup(List<P> var1, L var2, A var3) throws BuildException;

    public P makeOneOrMore(P var1, L var2, A var3) throws BuildException;

    public P makeZeroOrMore(P var1, L var2, A var3) throws BuildException;

    public P makeOptional(P var1, L var2, A var3) throws BuildException;

    public P makeList(P var1, L var2, A var3) throws BuildException;

    public P makeMixed(P var1, L var2, A var3) throws BuildException;

    public P makeEmpty(L var1, A var2);

    public P makeNotAllowed(L var1, A var2);

    public P makeText(L var1, A var2);

    public P makeAttribute(N var1, P var2, L var3, A var4) throws BuildException;

    public P makeElement(N var1, P var2, L var3, A var4) throws BuildException;

    public DataPatternBuilder makeDataPatternBuilder(String var1, String var2, L var3) throws BuildException;

    public P makeValue(String var1, String var2, String var3, Context var4, String var5, L var6, A var7) throws BuildException;

    public Grammar<P, E, L, A, CL> makeGrammar(Scope<P, E, L, A, CL> var1);

    public P annotate(P var1, A var2) throws BuildException;

    public P annotateAfter(P var1, E var2) throws BuildException;

    public P commentAfter(P var1, CL var2) throws BuildException;

    public P makeExternalRef(Parseable var1, String var2, String var3, Scope<P, E, L, A, CL> var4, L var5, A var6) throws BuildException, IllegalSchemaException;

    public L makeLocation(String var1, int var2, int var3);

    public A makeAnnotations(CL var1, Context var2);

    public ElementAnnotationBuilder<P, E, L, A, CL> makeElementAnnotationBuilder(String var1, String var2, String var3, L var4, CL var5, Context var6);

    public CL makeCommentList();

    public P makeErrorPattern();

    public boolean usesComments();

    public P expandPattern(P var1) throws BuildException, IllegalSchemaException;
}

