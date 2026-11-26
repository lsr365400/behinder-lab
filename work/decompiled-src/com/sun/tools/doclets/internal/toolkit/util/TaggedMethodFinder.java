/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

import com.sun.javadoc.MethodDoc;
import com.sun.tools.doclets.internal.toolkit.util.MethodFinder;

public class TaggedMethodFinder
extends MethodFinder {
    @Override
    public boolean isCorrectMethod(MethodDoc methodDoc) {
        return methodDoc.paramTags().length + methodDoc.tags("return").length + methodDoc.throwsTags().length + methodDoc.seeTags().length > 0;
    }
}

