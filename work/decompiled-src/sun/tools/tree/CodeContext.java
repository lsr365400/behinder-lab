/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Label;
import sun.tools.tree.Context;
import sun.tools.tree.Node;
import sun.tools.tree.Statement;

class CodeContext
extends Context {
    Label breakLabel;
    Label contLabel;

    CodeContext(Context context, Node node) {
        super(context, node);
        switch (node.op) {
            case 92: 
            case 93: 
            case 94: 
            case 103: 
            case 126: {
                this.breakLabel = new Label();
                this.contLabel = new Label();
                break;
            }
            case 95: 
            case 101: 
            case 150: 
            case 151: {
                this.breakLabel = new Label();
                break;
            }
            default: {
                if (!(node instanceof Statement) || ((Statement)node).labels == null) break;
                this.breakLabel = new Label();
            }
        }
    }
}

