/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.dtdparser;

import com.sun.xml.internal.dtdparser.EntityDecl;
import com.sun.xml.internal.dtdparser.InputEntity;
import com.sun.xml.internal.dtdparser.Resolver;
import java.io.IOException;
import java.net.URL;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

final class ExternalEntity
extends EntityDecl {
    String systemId;
    String publicId;
    String notation;

    public ExternalEntity(InputEntity in) {
    }

    public InputSource getInputSource(EntityResolver r) throws IOException, SAXException {
        InputSource retval = r.resolveEntity(this.publicId, this.systemId);
        if (retval == null) {
            retval = Resolver.createInputSource(new URL(this.systemId), false);
        }
        return retval;
    }
}

