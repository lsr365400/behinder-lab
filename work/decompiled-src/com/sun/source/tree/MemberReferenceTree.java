/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import java.util.List;
import javax.lang.model.element.Name;
import jdk.Exported;

@Exported
public interface MemberReferenceTree
extends ExpressionTree {
    public ReferenceMode getMode();

    public ExpressionTree getQualifierExpression();

    public Name getName();

    public List<? extends ExpressionTree> getTypeArguments();

    @Exported
    public static enum ReferenceMode {
        INVOKE,
        NEW;

    }
}

