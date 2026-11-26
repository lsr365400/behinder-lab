/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import sun.jvmstat.monitor.MonitorException;
import sun.tools.jstat.Closure;
import sun.tools.jstat.ColumnFormat;
import sun.tools.jstat.Expression;
import sun.tools.jstat.ExpressionEvaluator;

public class SymbolResolutionClosure
implements Closure {
    private static final boolean debug = Boolean.getBoolean("SymbolResolutionClosure.debug");
    private ExpressionEvaluator ee;

    public SymbolResolutionClosure(ExpressionEvaluator expressionEvaluator) {
        this.ee = expressionEvaluator;
    }

    @Override
    public void visit(Object object, boolean bl) throws MonitorException {
        if (!(object instanceof ColumnFormat)) {
            return;
        }
        ColumnFormat columnFormat = (ColumnFormat)object;
        Expression expression = columnFormat.getExpression();
        String string = expression.toString();
        expression = (Expression)this.ee.evaluate(expression);
        if (debug) {
            System.out.print("Expression: " + string + " resolved to " + expression.toString());
        }
        columnFormat.setExpression(expression);
    }
}

