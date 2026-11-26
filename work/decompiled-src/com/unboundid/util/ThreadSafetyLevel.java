/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;

public enum ThreadSafetyLevel {
    COMPLETELY_THREADSAFE,
    MOSTLY_THREADSAFE,
    MOSTLY_NOT_THREADSAFE,
    NOT_THREADSAFE,
    INTERFACE_THREADSAFE,
    INTERFACE_NOT_THREADSAFE,
    METHOD_THREADSAFE,
    METHOD_NOT_THREADSAFE;


    @Nullable
    public static ThreadSafetyLevel forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "completelythreadsafe": 
            case "completely-threadsafe": 
            case "completely_threadsafe": {
                return COMPLETELY_THREADSAFE;
            }
            case "mostlythreadsafe": 
            case "mostly-threadsafe": 
            case "mostly_threadsafe": {
                return MOSTLY_THREADSAFE;
            }
            case "mostlynotthreadsafe": 
            case "mostly-not-threadsafe": 
            case "mostly_not_threadsafe": {
                return MOSTLY_NOT_THREADSAFE;
            }
            case "notthreadsafe": 
            case "not-threadsafe": 
            case "not_threadsafe": {
                return NOT_THREADSAFE;
            }
            case "interfacethreadsafe": 
            case "interface-threadsafe": 
            case "interface_threadsafe": {
                return INTERFACE_THREADSAFE;
            }
            case "interfacenotthreadsafe": 
            case "interface-not-threadsafe": 
            case "interface_not_threadsafe": {
                return INTERFACE_NOT_THREADSAFE;
            }
            case "methodthreadsafe": 
            case "method-threadsafe": 
            case "method_threadsafe": {
                return METHOD_THREADSAFE;
            }
            case "methodnotthreadsafe": 
            case "method-not-threadsafe": 
            case "method_not_threadsafe": {
                return METHOD_NOT_THREADSAFE;
            }
        }
        return null;
    }
}

