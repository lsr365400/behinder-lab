/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.BindingComponent;
import com.sun.tools.internal.xjc.reader.xmlschema.Messages;
import org.xml.sax.Locator;
import org.xml.sax.SAXParseException;

public final class ErrorReporter
extends BindingComponent {
    private final ErrorReceiver errorReceiver = Ring.get(ErrorReceiver.class);

    void error(Locator loc, String prop, Object ... args2) {
        this.errorReceiver.error(loc, Messages.format(prop, args2));
    }

    void warning(Locator loc, String prop, Object ... args2) {
        this.errorReceiver.warning(new SAXParseException(Messages.format(prop, args2), loc));
    }
}

