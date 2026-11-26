/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.css;

public enum Combinator {
    CHILD{

        public String toString() {
            return ">";
        }
    }
    ,
    DESCENDANT{

        public String toString() {
            return " ";
        }
    };

}

