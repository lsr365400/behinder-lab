/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp.el;

import jakarta.servlet.jsp.el.ELException;
import jakarta.servlet.jsp.el.Expression;
import jakarta.servlet.jsp.el.FunctionMapper;
import jakarta.servlet.jsp.el.VariableResolver;

@Deprecated
public abstract class ExpressionEvaluator {
    public abstract Expression parseExpression(String var1, Class<?> var2, FunctionMapper var3) throws ELException;

    public abstract Object evaluate(String var1, Class<?> var2, VariableResolver var3, FunctionMapper var4) throws ELException;
}

