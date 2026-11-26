/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

import com.sun.istack.internal.NotNull;
import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.api.ClassNameAllocator;
import com.sun.tools.internal.xjc.api.ErrorListener;
import com.sun.tools.internal.xjc.api.S2JJAXBModel;
import com.sun.tools.internal.xjc.api.SpecVersion;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.w3c.dom.Element;
import org.xml.sax.ContentHandler;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;

public interface SchemaCompiler {
    public ContentHandler getParserHandler(String var1);

    public void parseSchema(InputSource var1);

    public void setTargetVersion(SpecVersion var1);

    public void parseSchema(String var1, Element var2);

    public void parseSchema(String var1, XMLStreamReader var2) throws XMLStreamException;

    public void setErrorListener(ErrorListener var1);

    public void setEntityResolver(EntityResolver var1);

    public void setDefaultPackageName(String var1);

    public void forcePackageName(String var1);

    public void setClassNameAllocator(ClassNameAllocator var1);

    public void resetSchema();

    public S2JJAXBModel bind();

    @NotNull
    public Options getOptions();
}

