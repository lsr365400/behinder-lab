/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.ClassNotFound;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.Imports;

final class ImportEnvironment
extends Environment {
    Imports imports;

    ImportEnvironment(Environment environment, Imports imports) {
        super(environment, environment.getSource());
        this.imports = imports;
    }

    @Override
    public Identifier resolve(Identifier identifier) throws ClassNotFound {
        return this.imports.resolve(this, identifier);
    }

    @Override
    public Imports getImports() {
        return this.imports;
    }
}

