/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.tree.Tree;
import com.sun.source.util.TreePath;
import com.sun.source.util.TreeScanner;
import jdk.Exported;

@Exported
public class TreePathScanner<R, P>
extends TreeScanner<R, P> {
    private TreePath path;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public R scan(TreePath treePath, P p) {
        this.path = treePath;
        try {
            Object r = treePath.getLeaf().accept(this, p);
            return r;
        } finally {
            this.path = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public R scan(Tree tree, P p) {
        if (tree == null) {
            return null;
        }
        TreePath treePath = this.path;
        this.path = new TreePath(this.path, tree);
        try {
            Object r = tree.accept(this, p);
            return r;
        } finally {
            this.path = treePath;
        }
    }

    public TreePath getCurrentPath() {
        return this.path;
    }
}

