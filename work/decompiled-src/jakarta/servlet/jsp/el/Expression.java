/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp.el;

import jakarta.servlet.jsp.el.ELException;
import jakarta.servlet.jsp.el.VariableResolver;

@Deprecated
public abstract class Expression {
    public abstract Object evaluate(VariableResolver var1) throws ELException;
}

