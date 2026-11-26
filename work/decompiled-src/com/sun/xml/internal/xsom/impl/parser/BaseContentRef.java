/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser;

import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.parser.Messages;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.Patch;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

public final class BaseContentRef
implements Ref.ContentType,
Patch {
    private final Ref.Type baseType;
    private final Locator loc;

    public BaseContentRef(final NGCCRuntimeEx $runtime, Ref.Type _baseType) {
        this.baseType = _baseType;
        $runtime.addPatcher(this);
        $runtime.addErrorChecker(new Patch(){

            @Override
            public void run() throws SAXException {
                XSType t2 = BaseContentRef.this.baseType.getType();
                if (t2.isComplexType() && t2.asComplexType().getContentType().asParticle() != null) {
                    $runtime.reportError(Messages.format("SimpleContentExpected", t2.getTargetNamespace(), t2.getName()), BaseContentRef.this.loc);
                }
            }
        });
        this.loc = $runtime.copyLocator();
    }

    @Override
    public XSContentType getContentType() {
        XSType t2 = this.baseType.getType();
        if (t2.asComplexType() != null) {
            return t2.asComplexType().getContentType();
        }
        return t2.asSimpleType();
    }

    @Override
    public void run() throws SAXException {
        if (this.baseType instanceof Patch) {
            ((Patch)((Object)this.baseType)).run();
        }
    }
}

