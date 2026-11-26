/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.bind.WhiteSpaceProcessor;
import com.sun.xml.internal.xsom.XSVariety;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.ListSimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.RestrictionSimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.SimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.UnionSimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.SimpleType_List;
import com.sun.xml.internal.xsom.impl.parser.state.SimpleType_Restriction;
import com.sun.xml.internal.xsom.impl.parser.state.SimpleType_Union;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.StringTokenizer;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

class simpleType
extends NGCCHandler {
    private AnnotationImpl annotation;
    private String name;
    private ForeignAttributesImpl fa;
    private String finalValue;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private SimpleTypeImpl result;
    private Locator locator;
    private Set finalSet;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public simpleType(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 19;
    }

    public simpleType(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        this.finalSet = this.makeFinalSet(this.finalValue);
    }

    private void action1() throws SAXException {
        this.locator = this.$runtime.copyLocator();
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 15: {
                int $ai = this.$runtime.getAttributeIndex("", "final");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 11;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 11: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 10;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 19: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action1();
                    this.$_ngcc_current_state = 15;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 8: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 89, null, AnnotationContext.SIMPLETYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 10: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("union") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("list")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 91, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 7: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this.result, this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    SimpleType_Restriction h = new SimpleType_Restriction(this, this._source, this.$runtime, 85, this.annotation, this.locator, this.fa, this.name, this.finalSet);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("list")) {
                    SimpleType_List h = new SimpleType_List(this, this._source, this.$runtime, 86, this.annotation, this.locator, this.fa, this.name, this.finalSet);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("union")) {
                    SimpleType_Union h = new SimpleType_Union(this, this._source, this.$runtime, 80, this.annotation, this.locator, this.fa, this.name, this.finalSet);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            default: {
                this.unexpectedEnterElement($__qname);
            }
        }
    }

    @Override
    public void leaveElement(String $__uri, String $__local, String $__qname) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 15: {
                int $ai = this.$runtime.getAttributeIndex("", "final");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 11;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 11: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 10;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 8: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 7: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            default: {
                this.unexpectedLeaveElement($__qname);
            }
        }
    }

    @Override
    public void enterAttribute(String $__uri, String $__local, String $__qname) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 15: {
                if ($__uri.equals("") && $__local.equals("final")) {
                    this.$_ngcc_current_state = 17;
                    break;
                }
                this.$_ngcc_current_state = 11;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 11: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 13;
                    break;
                }
                this.$_ngcc_current_state = 10;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 8: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 7: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            default: {
                this.unexpectedEnterAttribute($__qname);
            }
        }
    }

    @Override
    public void leaveAttribute(String $__uri, String $__local, String $__qname) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 15: {
                this.$_ngcc_current_state = 11;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 11: {
                this.$_ngcc_current_state = 10;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 8: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 7: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 12: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 10;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 16: {
                if ($__uri.equals("") && $__local.equals("final")) {
                    this.$_ngcc_current_state = 11;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            default: {
                this.unexpectedLeaveAttribute($__qname);
            }
        }
    }

    @Override
    public void text(String $value) throws SAXException {
        switch (this.$_ngcc_current_state) {
            case 13: {
                this.name = WhiteSpaceProcessor.collapse($value);
                this.$_ngcc_current_state = 12;
                break;
            }
            case 15: {
                int $ai = this.$runtime.getAttributeIndex("", "final");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 11;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 11: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 10;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 8: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 7: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 17: {
                this.finalValue = $value;
                this.$_ngcc_current_state = 16;
                break;
            }
            case 0: {
                this.revertToParentFromText(this.result, this._cookie, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 89: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 7;
                break;
            }
            case 91: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 8;
                break;
            }
            case 85: {
                this.result = (RestrictionSimpleTypeImpl)$__result__;
                this.$_ngcc_current_state = 1;
                break;
            }
            case 86: {
                this.result = (ListSimpleTypeImpl)$__result__;
                this.$_ngcc_current_state = 1;
                break;
            }
            case 80: {
                this.result = (UnionSimpleTypeImpl)$__result__;
                this.$_ngcc_current_state = 1;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }

    private Set makeFinalSet(String finalValue) {
        if (finalValue == null) {
            return Collections.EMPTY_SET;
        }
        HashSet<XSVariety> s = new HashSet<XSVariety>();
        StringTokenizer tokens = new StringTokenizer(finalValue);
        while (tokens.hasMoreTokens()) {
            String token = tokens.nextToken();
            if (token.equals("#all")) {
                s.add(XSVariety.ATOMIC);
                s.add(XSVariety.UNION);
                s.add(XSVariety.LIST);
            }
            if (token.equals("list")) {
                s.add(XSVariety.LIST);
            }
            if (token.equals("union")) {
                s.add(XSVariety.UNION);
            }
            if (!token.equals("restriction")) continue;
            s.add(XSVariety.ATOMIC);
        }
        return s;
    }
}

