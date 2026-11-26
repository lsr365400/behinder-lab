/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.connect;

import com.sun.jdi.connect.Transport;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import jdk.Exported;

@Exported
public interface Connector {
    public String name();

    public String description();

    public Transport transport();

    public Map<String, Argument> defaultArguments();

    @Exported
    public static interface Argument
    extends Serializable {
        public String name();

        public String label();

        public String description();

        public String value();

        public void setValue(String var1);

        public boolean isValid(String var1);

        public boolean mustSpecify();
    }

    @Exported
    public static interface BooleanArgument
    extends Argument {
        public void setValue(boolean var1);

        @Override
        public boolean isValid(String var1);

        public String stringValueOf(boolean var1);

        public boolean booleanValue();
    }

    @Exported
    public static interface IntegerArgument
    extends Argument {
        public void setValue(int var1);

        @Override
        public boolean isValid(String var1);

        public boolean isValid(int var1);

        public String stringValueOf(int var1);

        public int intValue();

        public int max();

        public int min();
    }

    @Exported
    public static interface SelectedArgument
    extends Argument {
        public List<String> choices();

        @Override
        public boolean isValid(String var1);
    }

    @Exported
    public static interface StringArgument
    extends Argument {
        @Override
        public boolean isValid(String var1);
    }
}

