/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.main;

import com.sun.tools.javac.main.Option;
import com.sun.tools.javac.util.Log;
import java.io.File;

public abstract class OptionHelper {
    public abstract String get(Option var1);

    public abstract void put(String var1, String var2);

    public abstract void remove(String var1);

    public abstract Log getLog();

    public abstract String getOwnName();

    abstract void error(String var1, Object ... var2);

    abstract void addFile(File var1);

    abstract void addClassName(String var1);

    public static class GrumpyHelper
    extends OptionHelper {
        private final Log log;

        public GrumpyHelper(Log log) {
            this.log = log;
        }

        @Override
        public Log getLog() {
            return this.log;
        }

        @Override
        public String getOwnName() {
            throw new IllegalStateException();
        }

        @Override
        public String get(Option option) {
            throw new IllegalArgumentException();
        }

        @Override
        public void put(String string, String string2) {
            throw new IllegalArgumentException();
        }

        @Override
        public void remove(String string) {
            throw new IllegalArgumentException();
        }

        @Override
        void error(String string, Object ... objectArray) {
            throw new IllegalArgumentException(this.log.localize(Log.PrefixKind.JAVAC, string, objectArray));
        }

        @Override
        public void addFile(File file) {
            throw new IllegalArgumentException(file.getPath());
        }

        @Override
        public void addClassName(String string) {
            throw new IllegalArgumentException(string);
        }
    }
}

