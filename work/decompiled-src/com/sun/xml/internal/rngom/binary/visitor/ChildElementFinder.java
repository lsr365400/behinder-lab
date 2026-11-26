/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary.visitor;

import com.sun.xml.internal.rngom.binary.Pattern;
import com.sun.xml.internal.rngom.binary.visitor.PatternWalker;
import com.sun.xml.internal.rngom.nc.NameClass;
import java.util.HashSet;
import java.util.Set;

public class ChildElementFinder
extends PatternWalker {
    private final Set children = new HashSet();

    public Set getChildren() {
        return this.children;
    }

    @Override
    public void visitElement(NameClass nc, Pattern content) {
        this.children.add(new Element(nc, content));
    }

    @Override
    public void visitAttribute(NameClass ns, Pattern value) {
    }

    @Override
    public void visitList(Pattern p) {
    }

    public static class Element {
        public final NameClass nc;
        public final Pattern content;

        public Element(NameClass nc, Pattern content) {
            this.nc = nc;
            this.content = content;
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Element)) {
                return false;
            }
            Element element = (Element)o;
            if (this.content != null ? !this.content.equals(element.content) : element.content != null) {
                return false;
            }
            return !(this.nc != null ? !this.nc.equals(element.nc) : element.nc != null);
        }

        public int hashCode() {
            int result = this.nc != null ? this.nc.hashCode() : 0;
            result = 29 * result + (this.content != null ? this.content.hashCode() : 0);
            return result;
        }
    }
}

