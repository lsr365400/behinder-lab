/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.parse;

import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.IncludedGrammar;
import com.sun.xml.internal.rngom.ast.builder.SchemaBuilder;
import com.sun.xml.internal.rngom.ast.builder.Scope;
import com.sun.xml.internal.rngom.ast.om.ParsedPattern;
import com.sun.xml.internal.rngom.parse.IllegalSchemaException;

public interface Parseable {
    public <P extends ParsedPattern> P parse(SchemaBuilder<?, P, ?, ?, ?, ?> var1) throws BuildException, IllegalSchemaException;

    public <P extends ParsedPattern> P parseInclude(String var1, SchemaBuilder<?, P, ?, ?, ?, ?> var2, IncludedGrammar<P, ?, ?, ?, ?> var3, String var4) throws BuildException, IllegalSchemaException;

    public <P extends ParsedPattern> P parseExternal(String var1, SchemaBuilder<?, P, ?, ?, ?, ?> var2, Scope var3, String var4) throws BuildException, IllegalSchemaException;
}

