/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DAttributePattern;
import com.sun.xml.internal.rngom.digested.DChoicePattern;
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
import com.sun.xml.internal.rngom.digested.DRefPattern;
import com.sun.xml.internal.rngom.digested.DTextPattern;
import com.sun.xml.internal.rngom.digested.DValuePattern;
import com.sun.xml.internal.rngom.digested.DZeroOrMorePattern;

public interface DPatternVisitor<V> {
    public V onAttribute(DAttributePattern var1);

    public V onChoice(DChoicePattern var1);

    public V onData(DDataPattern var1);

    public V onElement(DElementPattern var1);

    public V onEmpty(DEmptyPattern var1);

    public V onGrammar(DGrammarPattern var1);

    public V onGroup(DGroupPattern var1);

    public V onInterleave(DInterleavePattern var1);

    public V onList(DListPattern var1);

    public V onMixed(DMixedPattern var1);

    public V onNotAllowed(DNotAllowedPattern var1);

    public V onOneOrMore(DOneOrMorePattern var1);

    public V onOptional(DOptionalPattern var1);

    public V onRef(DRefPattern var1);

    public V onText(DTextPattern var1);

    public V onValue(DValuePattern var1);

    public V onZeroOrMore(DZeroOrMorePattern var1);
}

