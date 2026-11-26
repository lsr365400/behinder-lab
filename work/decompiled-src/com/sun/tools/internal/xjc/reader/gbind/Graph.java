/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.gbind;

import com.sun.tools.internal.xjc.reader.gbind.ConnectedComponent;
import com.sun.tools.internal.xjc.reader.gbind.Element;
import com.sun.tools.internal.xjc.reader.gbind.ElementSet;
import com.sun.tools.internal.xjc.reader.gbind.Expression;
import com.sun.tools.internal.xjc.reader.gbind.Sequence;
import com.sun.tools.internal.xjc.reader.gbind.SinkNode;
import com.sun.tools.internal.xjc.reader.gbind.SourceNode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

public final class Graph
implements Iterable<ConnectedComponent> {
    private final Element source = new SourceNode();
    private final Element sink = new SinkNode();
    private final List<ConnectedComponent> ccs = new ArrayList<ConnectedComponent>();

    public Graph(Expression body) {
        Sequence whole = new Sequence(new Sequence(this.source, body), this.sink);
        ((Expression)whole).buildDAG(ElementSet.EMPTY_SET);
        this.source.assignDfsPostOrder(this.sink);
        this.source.buildStronglyConnectedComponents(this.ccs);
        HashSet<Element> visited = new HashSet<Element>();
        for (ConnectedComponent cc : this.ccs) {
            visited.clear();
            if (!this.source.checkCutSet(cc, visited)) continue;
            cc.isRequired = true;
        }
    }

    @Override
    public Iterator<ConnectedComponent> iterator() {
        return this.ccs.iterator();
    }

    public String toString() {
        return this.ccs.toString();
    }
}

