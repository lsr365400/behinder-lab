/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.builders;

import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder;
import com.sun.tools.doclets.internal.toolkit.builders.XMLNode;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;

public abstract class AbstractMemberBuilder
extends AbstractBuilder {
    public AbstractMemberBuilder(AbstractBuilder.Context context) {
        super(context);
    }

    @Override
    public void build() throws DocletAbortException {
        throw new DocletAbortException("not supported");
    }

    @Override
    public void build(XMLNode xMLNode, Content content) {
        if (this.hasMembersToDocument()) {
            super.build(xMLNode, content);
        }
    }

    public abstract boolean hasMembersToDocument();
}

