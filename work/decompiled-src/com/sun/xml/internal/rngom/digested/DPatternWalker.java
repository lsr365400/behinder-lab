/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DAttributePattern;
import com.sun.xml.internal.rngom.digested.DChoicePattern;
import com.sun.xml.internal.rngom.digested.DContainerPattern;
import com.sun.xml.internal.rngom.digested.DDataPattern;
import com.sun.xml.internal.rngom.digested.DElementPattern;
import com.sun.xml.internal.rngom.digested.DEmptyPattern;
import com.sun.xml.internal.rngom.digested.DGrammarPattern;
import com.sun.xml.internal.rngom.digested.DGroupPattern;
import com.sun.xml.internal.rngom.digested.DInterleavePattern;
import com.sun.xml.internal.rngom.digested.DListPattern;
import com.sun.xml.internal.rngom.digested.DMixedPattern;
import com.sun.xml.internal.rngom.digested.DNotAllowedPattern;
import com.sun.xml.internal.rngom.digested.DOneOrMorePattern;
import com.sun.xml.internal.rngom.digested.DOptionalPattern;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternVisitor;
import com.sun.xml.internal.rngom.digested.DRefPattern;
import com.sun.xml.internal.rngom.digested.DTextPattern;
import com.sun.xml.internal.rngom.digested.DUnaryPattern;
import com.sun.xml.internal.rngom.digested.DValuePattern;
import com.sun.xml.internal.rngom.digested.DXmlTokenPattern;
import com.sun.xml.internal.rngom.digested.DZeroOrMorePattern;

public class DPatternWalker
implements DPatternVisitor<Void> {
    @Override
    public Void onAttribute(DAttributePattern p) {
        return this.onXmlToken(p);
    }

    protected Void onXmlToken(DXmlTokenPattern p) {
        return this.onUnary(p);
    }

    @Override
    public Void onChoice(DChoicePattern p) {
        return this.onContainer(p);
    }

    protected Void onContainer(DContainerPattern p) {
        DPattern c = p.firstChild();
        while (c != null) {
            c.accept(this);
            c = c.next;
        }
        return null;
    }

    @Override
    public Void onData(DDataPattern p) {
        return null;
    }

    @Override
    public Void onElement(DElementPattern p) {
        return this.onXmlToken(p);
    }

    @Override
    public Void onEmpty(DEmptyPattern p) {
        return null;
    }

    @Override
    public Void onGrammar(DGrammarPattern p) {
        return p.getStart().accept(this);
    }

    @Override
    public Void onGroup(DGroupPattern p) {
        return this.onContainer(p);
    }

    @Override
    public Void onInterleave(DInterleavePattern p) {
        return this.onContainer(p);
    }

    @Override
    public Void onList(DListPattern p) {
        return this.onUnary(p);
    }

    @Override
    public Void onMixed(DMixedPattern p) {
        return this.onUnary(p);
    }

    @Override
    public Void onNotAllowed(DNotAllowedPattern p) {
        return null;
    }

    @Override
    public Void onOneOrMore(DOneOrMorePattern p) {
        return this.onUnary(p);
    }

    @Override
    public Void onOptional(DOptionalPattern p) {
        return this.onUnary(p);
    }

    @Override
    public Void onRef(DRefPattern p) {
        return p.getTarget().getPattern().accept(this);
    }

    @Override
    public Void onText(DTextPattern p) {
        return null;
    }

    @Override
    public Void onValue(DValuePattern p) {
        return null;
    }

    @Override
    public Void onZeroOrMore(DZeroOrMorePattern p) {
        return this.onUnary(p);
    }

    protected Void onUnary(DUnaryPattern p) {
        return p.getChild().accept(this);
    }
}

