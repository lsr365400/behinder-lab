/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic;

import java.io.File;
import sun.rmi.rmic.BatchEnvironment;
import sun.rmi.rmic.Main;
import sun.tools.java.ClassDefinition;

public interface Generator {
    public boolean parseArgs(String[] var1, Main var2);

    public void generate(BatchEnvironment var1, ClassDefinition var2, File var3);
}

