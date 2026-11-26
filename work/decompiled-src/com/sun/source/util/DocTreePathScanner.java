/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.doctree.DocTree;
import com.sun.source.util.DocTreePath;
import com.sun.source.util.DocTreeScanner;
import jdk.Exported;

@Exported
public class DocTreePathScanner<R, P>
extends DocTreeScanner<R, P> {
    private DocTreePath path;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public R scan(DocTreePath docTreePath, P p) {
        this.path = docTreePath;
        try {
            Object r = docTreePath.getLeaf().accept(this, p);
            return r;
        } finally {
            this.path = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public R scan(DocTree docTree, P p) {
        if (docTree == null) {
            return null;
        }
        DocTreePath docTreePath = this.path;
        this.path = new DocTreePath(this.path, docTree);
        try {
            Object r = docTree.accept(this, p);
            return r;
        } finally {
            this.path = docTreePath;
        }
    }

    public DocTreePath getCurrentPath() {
        return this.path;
    }
}

