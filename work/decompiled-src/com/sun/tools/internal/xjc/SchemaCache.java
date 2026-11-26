/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc;

import com.sun.xml.internal.bind.v2.util.XmlFactory;
import java.net.URL;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.ValidatorHandler;
import org.xml.sax.SAXException;

public final class SchemaCache {
    private Schema schema;
    private final URL source;

    public SchemaCache(URL source2) {
        this.source = source2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public ValidatorHandler newValidator() {
        SchemaCache schemaCache = this;
        synchronized (schemaCache) {
            if (this.schema == null) {
                try {
                    SchemaFactory sf = XmlFactory.createSchemaFactory("http://www.w3.org/2001/XMLSchema", false);
                    this.schema = XmlFactory.allowExternalAccess(sf, "file", false).newSchema(this.source);
                } catch (SAXException e) {
                    throw new AssertionError((Object)e);
                }
            }
        }
        ValidatorHandler handler = this.schema.newValidatorHandler();
        return handler;
    }
}

