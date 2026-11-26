/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.binary.visitor;

import com.sun.xml.internal.rngom.binary.AfterPattern;
import com.sun.xml.internal.rngom.binary.AttributePattern;
import com.sun.xml.internal.rngom.binary.ChoicePattern;
import com.sun.xml.internal.rngom.binary.DataExceptPattern;
import com.sun.xml.internal.rngom.binary.DataPattern;
import com.sun.xml.internal.rngom.binary.ElementPattern;
import com.sun.xml.internal.rngom.binary.EmptyPattern;
import com.sun.xml.internal.rngom.binary.ErrorPattern;
import com.sun.xml.internal.rngom.binary.GroupPattern;
import com.sun.xml.internal.rngom.binary.InterleavePattern;
import com.sun.xml.internal.rngom.binary.ListPattern;
import com.sun.xml.internal.rngom.binary.NotAllowedPattern;
import com.sun.xml.internal.rngom.binary.OneOrMorePattern;
import com.sun.xml.internal.rngom.binary.RefPattern;
import com.sun.xml.internal.rngom.binary.TextPattern;
import com.sun.xml.internal.rngom.binary.ValuePattern;

public interface PatternFunction {
    public Object caseEmpty(EmptyPattern var1);

    public Object caseNotAllowed(NotAllowedPattern var1);

    public Object caseError(ErrorPattern var1);

    public Object caseGroup(GroupPattern var1);

    public Object caseInterleave(InterleavePattern var1);

    public Object caseChoice(ChoicePattern var1);

    public Object caseOneOrMore(OneOrMorePattern var1);

    public Object caseElement(ElementPattern var1);

    public Object caseAttribute(AttributePattern var1);

    public Object caseData(DataPattern var1);

    public Object caseDataExcept(DataExceptPattern var1);

    public Object caseValue(ValuePattern var1);

    public Object caseText(TextPattern var1);

    public Object caseList(ListPattern var1);

    public Object caseRef(RefPattern var1);

    public Object caseAfter(AfterPattern var1);
}

