/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import sun.jvmstat.monitor.MonitorException;
import sun.tools.jstat.Expression;

interface ExpressionEvaluator {
    public Object evaluate(Expression var1) throws MonitorException;
}

