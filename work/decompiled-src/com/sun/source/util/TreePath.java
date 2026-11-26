/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.TreePathScanner;
import java.util.Iterator;
import jdk.Exported;

@Exported
public class TreePath
implements Iterable<Tree> {
    private CompilationUnitTree compilationUnit;
    private Tree leaf;
    private TreePath parent;

    public static TreePath getPath(CompilationUnitTree compilationUnitTree, Tree tree) {
        return TreePath.getPath(new TreePath(compilationUnitTree), tree);
    }

    public static TreePath getPath(TreePath treePath, Tree tree) {
        class Result
        extends Error {
            static final long serialVersionUID = -5942088234594905625L;
            TreePath path;

            Result(TreePath treePath) {
                this.path = treePath;
            }
        }
        treePath.getClass();
        tree.getClass();
        if (treePath.getLeaf() == tree) {
            return treePath;
        }
        try {
            class PathFinder
            extends TreePathScanner<TreePath, Tree> {
                PathFinder() {
                }

                @Override
                public TreePath scan(Tree tree, Tree tree2) {
                    if (tree == tree2) {
                        throw new Result(new TreePath(this.getCurrentPath(), tree2));
                    }
                    return (TreePath)super.scan(tree, tree2);
                }
            }
            new PathFinder().scan(treePath, tree);
        } catch (Result result) {
            return result.path;
        }
        return null;
    }

    public TreePath(CompilationUnitTree compilationUnitTree) {
        this(null, compilationUnitTree);
    }

    public TreePath(TreePath treePath, Tree tree) {
        if (tree.getKind() == Tree.Kind.COMPILATION_UNIT) {
            this.compilationUnit = (CompilationUnitTree)tree;
            this.parent = null;
        } else {
            this.compilationUnit = treePath.compilationUnit;
            this.parent = treePath;
        }
        this.leaf = tree;
    }

    public CompilationUnitTree getCompilationUnit() {
        return this.compilationUnit;
    }

    public Tree getLeaf() {
        return this.leaf;
    }

    public TreePath getParentPath() {
        return this.parent;
    }

    @Override
    public Iterator<Tree> iterator() {
        return new Iterator<Tree>(){
            private TreePath next;
            {
                this.next = TreePath.this;
            }

            @Override
            public boolean hasNext() {
                return this.next != null;
            }

            @Override
            public Tree next() {
                Tree tree = this.next.leaf;
                this.next = this.next.parent;
                return tree;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }
}

