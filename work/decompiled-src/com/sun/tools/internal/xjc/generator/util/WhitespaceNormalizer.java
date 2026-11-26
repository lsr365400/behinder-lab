/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.util;

import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JStringLiteral;
import com.sun.xml.internal.bind.WhiteSpaceProcessor;

public abstract class WhitespaceNormalizer {
    public static final WhitespaceNormalizer PRESERVE = new WhitespaceNormalizer(){

        @Override
        public JExpression generate(JCodeModel codeModel, JExpression literal) {
            return literal;
        }
    };
    public static final WhitespaceNormalizer REPLACE = new WhitespaceNormalizer(){

        @Override
        public JExpression generate(JCodeModel codeModel, JExpression literal) {
            if (literal instanceof JStringLiteral) {
                return JExpr.lit(WhiteSpaceProcessor.replace(((JStringLiteral)literal).str));
            }
            return codeModel.ref(WhiteSpaceProcessor.class).staticInvoke("replace").arg(literal);
        }
    };
    public static final WhitespaceNormalizer COLLAPSE = new WhitespaceNormalizer(){

        @Override
        public JExpression generate(JCodeModel codeModel, JExpression literal) {
            if (literal instanceof JStringLiteral) {
                return JExpr.lit(WhiteSpaceProcessor.collapse(((JStringLiteral)literal).str));
            }
            return codeModel.ref(WhiteSpaceProcessor.class).staticInvoke("collapse").arg(literal);
        }
    };

    public abstract JExpression generate(JCodeModel var1, JExpression var2);

    public static WhitespaceNormalizer parse(String method) {
        if (method.equals("preserve")) {
            return PRESERVE;
        }
        if (method.equals("replace")) {
            return REPLACE;
        }
        if (method.equals("collapse")) {
            return COLLAPSE;
        }
        throw new IllegalArgumentException(method);
    }
}

