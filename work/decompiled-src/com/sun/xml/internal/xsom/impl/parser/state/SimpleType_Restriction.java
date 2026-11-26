/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.RestrictionSimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.SimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.UName;
import com.sun.xml.internal.xsom.impl.parser.DelayedRef;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.facet;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.impl.parser.state.qname;
import com.sun.xml.internal.xsom.impl.parser.state.simpleType;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import java.util.Set;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

class SimpleType_Restriction
extends NGCCHandler {
    private Locator locator;
    private AnnotationImpl annotation;
    private String name;
    private UName baseTypeName;
    private Set finalSet;
    private ForeignAttributesImpl fa;
    private XSFacet facet;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private RestrictionSimpleTypeImpl result;
    private Ref.SimpleType baseType;
    private Locator rloc;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public SimpleType_Restriction(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie, AnnotationImpl _annotation, Locator _locator, ForeignAttributesImpl _fa, String _name, Set _finalSet) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.annotation = _annotation;
        this.locator = _locator;
        this.fa = _fa;
        this.name = _name;
        this.finalSet = _finalSet;
        this.$_ngcc_current_state = 13;
    }

    public SimpleType_Restriction(NGCCRuntimeEx runtime, AnnotationImpl _annotation, Locator _locator, ForeignAttributesImpl _fa, String _name, Set _finalSet) {
        this(null, runtime, runtime, -1, _annotation, _locator, _fa, _name, _finalSet);
    }

    private void action0() throws SAXException {
        this.result.addFacet(this.facet);
    }

    private void action1() throws SAXException {
        this.result = new RestrictionSimpleTypeImpl(this.$runtime.document, this.annotation, this.locator, this.fa, this.name, this.name == null, this.finalSet, this.baseType);
    }

    private void action2() throws SAXException {
        this.baseType = new DelayedRef.SimpleType(this.$runtime, this.rloc, this.$runtime.currentSchema, this.baseTypeName);
    }

    private void action3() throws SAXException {
        this.rloc = this.$runtime.copyLocator();
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 12: {
                int $ai;
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "base")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("totalDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("fractionDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("length") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("enumeration") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("whiteSpace") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("pattern") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 166, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 10: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 164, this.annotation, AnnotationContext.SIMPLETYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 5;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 4: {
                this.action1();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this.result, this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType")) {
                    simpleType h = new simpleType(this, this._source, this.$runtime, 158);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("totalDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("fractionDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("length") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("enumeration") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("whiteSpace") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("pattern")) {
                    facet h = new facet(this, this._source, this.$runtime, 153);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("totalDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("fractionDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("length") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("enumeration") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("whiteSpace") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("pattern")) {
                    facet h = new facet(this, this._source, this.$runtime, 154);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 13: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action3();
                    this.$_ngcc_current_state = 12;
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
            case 12: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 166, this.fa);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 5;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 4: {
                this.action1();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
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
            case 12: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 166, this.fa);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 5;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 4: {
                this.action1();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 8;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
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
            case 7: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 4;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 5;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 4: {
                this.action1();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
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
            case 8: {
                qname h = new qname(this, this._source, this.$runtime, 160);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 12: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai < 0) break;
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 166, this.fa);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 5;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 4: {
                this.action1();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 0: {
                this.revertToParentFromText(this.result, this._cookie, $value);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 160: {
                this.baseTypeName = (UName)$__result__;
                this.action2();
                this.$_ngcc_current_state = 7;
                break;
            }
            case 164: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 5;
                break;
            }
            case 154: {
                this.facet = (XSFacet)$__result__;
                this.action0();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 166: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 10;
                break;
            }
            case 158: {
                this.baseType = (SimpleTypeImpl)$__result__;
                this.$_ngcc_current_state = 4;
                break;
            }
            case 153: {
                this.facet = (XSFacet)$__result__;
                this.action0();
                this.$_ngcc_current_state = 1;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }
}

