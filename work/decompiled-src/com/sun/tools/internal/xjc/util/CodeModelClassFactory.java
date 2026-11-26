/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.util;

import com.sun.codemodel.internal.ClassType;
import com.sun.codemodel.internal.JClassAlreadyExistsException;
import com.sun.codemodel.internal.JClassContainer;
import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JJavaName;
import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.util.Messages;
import com.sun.tools.internal.xjc.util.Util;
import org.xml.sax.Locator;
import org.xml.sax.SAXParseException;

public final class CodeModelClassFactory {
    private ErrorReceiver errorReceiver;
    private int ticketMaster = 0;

    public CodeModelClassFactory(ErrorReceiver _errorReceiver) {
        this.errorReceiver = _errorReceiver;
    }

    public JDefinedClass createClass(JClassContainer parent, String name, Locator source2) {
        return this.createClass(parent, 1, name, source2);
    }

    public JDefinedClass createClass(JClassContainer parent, int mod, String name, Locator source2) {
        return this.createClass(parent, mod, name, source2, ClassType.CLASS);
    }

    public JDefinedClass createInterface(JClassContainer parent, String name, Locator source2) {
        return this.createInterface(parent, 1, name, source2);
    }

    public JDefinedClass createInterface(JClassContainer parent, int mod, String name, Locator source2) {
        return this.createClass(parent, mod, name, source2, ClassType.INTERFACE);
    }

    public JDefinedClass createClass(JClassContainer parent, String name, Locator source2, ClassType kind) {
        return this.createClass(parent, 1, name, source2, kind);
    }

    public JDefinedClass createClass(JClassContainer parent, int mod, String name, Locator source2, ClassType kind) {
        if (!JJavaName.isJavaIdentifier(name)) {
            this.errorReceiver.error(new SAXParseException(Messages.format("ERR_INVALID_CLASSNAME", name), source2));
            return this.createDummyClass(parent);
        }
        try {
            if (parent.isClass() && kind == ClassType.CLASS) {
                mod |= 0x10;
            }
            JDefinedClass r = parent._class(mod, name, kind);
            r.metadata = source2;
            return r;
        } catch (JClassAlreadyExistsException e) {
            JDefinedClass cls = e.getExistingClass();
            this.errorReceiver.error(new SAXParseException(Messages.format("CodeModelClassFactory.ClassNameCollision", cls.fullName()), (Locator)cls.metadata));
            this.errorReceiver.error(new SAXParseException(Messages.format("CodeModelClassFactory.ClassNameCollision.Source", name), source2));
            if (!name.equals(cls.name())) {
                this.errorReceiver.error(new SAXParseException(Messages.format("CodeModelClassFactory.CaseSensitivityCollision", name, cls.name()), null));
            }
            if (Util.equals((Locator)cls.metadata, source2)) {
                this.errorReceiver.error(new SAXParseException(Messages.format("ERR_CHAMELEON_SCHEMA_GONE_WILD", new Object[0]), source2));
            }
            return this.createDummyClass(parent);
        }
    }

    private JDefinedClass createDummyClass(JClassContainer parent) {
        try {
            return parent._class("$$$garbage$$$" + this.ticketMaster++);
        } catch (JClassAlreadyExistsException ee) {
            return ee.getExistingClass();
        }
    }
}

