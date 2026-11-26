/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.newrmic;

import com.sun.javadoc.ClassDoc;
import java.io.File;
import java.util.Set;
import sun.rmi.rmic.newrmic.BatchEnvironment;
import sun.rmi.rmic.newrmic.Main;

public interface Generator {
    public boolean parseArgs(String[] var1, Main var2);

    public Class<? extends BatchEnvironment> envClass();

    public Set<String> bootstrapClassNames();

    public void generate(BatchEnvironment var1, ClassDoc var2, File var3);
}

