/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.dom;

import com.sun.webkit.dom.TextImpl;
import org.w3c.dom.CDATASection;

public class CDATASectionImpl
extends TextImpl
implements CDATASection {
    CDATASectionImpl(long l) {
        super(l);
    }

    static CDATASection getImpl(long l) {
        return (CDATASection)CDATASectionImpl.create(l);
    }
}

