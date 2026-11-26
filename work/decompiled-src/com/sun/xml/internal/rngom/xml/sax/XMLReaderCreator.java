/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.xml.sax;

import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

public interface XMLReaderCreator {
    public XMLReader createXMLReader() throws SAXException;
}

