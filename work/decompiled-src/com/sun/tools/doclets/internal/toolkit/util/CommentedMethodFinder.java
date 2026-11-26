/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

import com.sun.javadoc.MethodDoc;
import com.sun.tools.doclets.internal.toolkit.util.MethodFinder;

public class CommentedMethodFinder
extends MethodFinder {
    @Override
    public boolean isCorrectMethod(MethodDoc methodDoc) {
        return methodDoc.inlineTags().length > 0;
    }
}

