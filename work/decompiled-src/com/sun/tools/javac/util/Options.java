/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

import com.sun.tools.javac.main.Option;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.List;
import java.util.LinkedHashMap;
import java.util.Set;

public class Options {
    private static final long serialVersionUID = 0L;
    public static final Context.Key<Options> optionsKey = new Context.Key();
    private LinkedHashMap<String, String> values;
    private List<Runnable> listeners = List.nil();

    public static Options instance(Context context) {
        Options options = context.get(optionsKey);
        if (options == null) {
            options = new Options(context);
        }
        return options;
    }

    protected Options(Context context) {
        this.values = new LinkedHashMap();
        context.put(optionsKey, this);
    }

    public String get(String string) {
        return this.values.get(string);
    }

    public String get(Option option) {
        return this.values.get(option.text);
    }

    public boolean getBoolean(String string) {
        return this.getBoolean(string, false);
    }

    public boolean getBoolean(String string, boolean bl) {
        String string2 = this.get(string);
        return string2 == null ? bl : Boolean.parseBoolean(string2);
    }

    public boolean isSet(String string) {
        return this.values.get(string) != null;
    }

    public boolean isSet(Option option) {
        return this.values.get(option.text) != null;
    }

    public boolean isSet(Option option, String string) {
        return this.values.get(option.text + string) != null;
    }

    public boolean isUnset(String string) {
        return this.values.get(string) == null;
    }

    public boolean isUnset(Option option) {
        return this.values.get(option.text) == null;
    }

    public boolean isUnset(Option option, String string) {
        return this.values.get(option.text + string) == null;
    }

    public void put(String string, String string2) {
        this.values.put(string, string2);
    }

    public void put(Option option, String string) {
        this.values.put(option.text, string);
    }

    public void putAll(Options options) {
        this.values.putAll(options.values);
    }

    public void remove(String string) {
        this.values.remove(string);
    }

    public Set<String> keySet() {
        return this.values.keySet();
    }

    public int size() {
        return this.values.size();
    }

    public void addListener(Runnable runnable2) {
        this.listeners = this.listeners.prepend(runnable2);
    }

    public void notifyListeners() {
        for (Runnable runnable2 : this.listeners) {
            runnable2.run();
        }
    }

    public boolean lint(String string) {
        return this.isSet(Option.XLINT_CUSTOM, string) || (this.isSet(Option.XLINT) || this.isSet(Option.XLINT_CUSTOM, "all")) && this.isUnset(Option.XLINT_CUSTOM, "-" + string);
    }
}

