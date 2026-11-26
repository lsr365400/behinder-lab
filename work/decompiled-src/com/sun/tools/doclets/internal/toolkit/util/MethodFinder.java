/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.tools.doclets.internal.toolkit.util.ImplementedMethods;
import com.sun.tools.doclets.internal.toolkit.util.Util;

public abstract class MethodFinder {
    abstract boolean isCorrectMethod(MethodDoc var1);

    public MethodDoc search(ClassDoc classDoc, MethodDoc methodDoc) {
        MethodDoc methodDoc2 = this.searchInterfaces(classDoc, methodDoc);
        if (methodDoc2 != null) {
            return methodDoc2;
        }
        ClassDoc classDoc2 = classDoc.superclass();
        if (classDoc2 != null) {
            methodDoc2 = Util.findMethod(classDoc2, methodDoc);
            if (methodDoc2 != null && this.isCorrectMethod(methodDoc2)) {
                return methodDoc2;
            }
            return this.search(classDoc2, methodDoc);
        }
        return null;
    }

    public MethodDoc searchInterfaces(ClassDoc classDoc, MethodDoc methodDoc) {
        MethodDoc[] methodDocArray = new ImplementedMethods(methodDoc, null).build();
        for (int i = 0; i < methodDocArray.length; ++i) {
            if (!this.isCorrectMethod(methodDocArray[i])) continue;
            return methodDocArray[i];
        }
        return null;
    }
}

