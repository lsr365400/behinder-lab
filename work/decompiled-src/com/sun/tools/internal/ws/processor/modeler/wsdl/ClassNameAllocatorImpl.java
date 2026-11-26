/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.modeler.wsdl;

import com.sun.tools.internal.ws.processor.util.ClassNameCollector;
import com.sun.tools.internal.xjc.api.ClassNameAllocator;
import java.util.HashSet;
import java.util.Set;

public class ClassNameAllocatorImpl
implements ClassNameAllocator {
    private static final String TYPE_SUFFIX = "_Type";
    private ClassNameCollector classNameCollector;
    private Set<String> jaxbClasses;

    public ClassNameAllocatorImpl(ClassNameCollector classNameCollector) {
        this.classNameCollector = classNameCollector;
        this.jaxbClasses = new HashSet<String>();
    }

    @Override
    public String assignClassName(String packageName, String className) {
        if (packageName == null || className == null) {
            return className;
        }
        if (packageName.equals("") || className.equals("")) {
            return className;
        }
        String fullClassName = packageName + "." + className;
        Set<String> seiClassNames = this.classNameCollector.getSeiClassNames();
        if (seiClassNames != null && seiClassNames.contains(fullClassName)) {
            className = className + TYPE_SUFFIX;
        }
        this.jaxbClasses.add(packageName + "." + className);
        return className;
    }

    public Set<String> getJaxbGeneratedClasses() {
        return this.jaxbClasses;
    }
}

