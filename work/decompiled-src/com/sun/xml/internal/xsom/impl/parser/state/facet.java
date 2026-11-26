/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.FacetImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

class facet
extends NGCCHandler {
    private AnnotationImpl annotation;
    private String fixed;
    private String value;
    private ForeignAttributesImpl fa;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private FacetImpl result;
    private Locator locator;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public facet(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 12;
    }

    public facet(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        this.result = new FacetImpl(this.$runtime.document, this.annotation, this.locator, this.fa, this.$localName, this.$runtime.createXmlString(this.value), this.$runtime.parseBoolean(this.fixed));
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
            case 12: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("totalDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("fractionDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("length") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("enumeration") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("whiteSpace") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("pattern")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action1();
                    this.$_ngcc_current_state = 11;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 4: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 230, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "fixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 4;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 11: {
                int $ai = this.$runtime.getAttributeIndex("", "value");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this.result, this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 228, null, AnnotationContext.SIMPLETYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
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
            case 4: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("totalDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("fractionDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("length") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("enumeration") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("whiteSpace") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("pattern")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 230, this.fa);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "fixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 4;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("totalDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("fractionDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("length") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("enumeration") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("whiteSpace") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("pattern")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    this.action0();
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 11: {
                int $ai = this.$runtime.getAttributeIndex("", "value");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this.result, this._cookie, $__uri, $__local, $__qname);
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
            case 5: {
                if ($__uri.equals("") && $__local.equals("fixed")) {
                    this.$_ngcc_current_state = 7;
                    break;
                }
                this.$_ngcc_current_state = 4;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 11: {
                if ($__uri.equals("") && $__local.equals("value")) {
                    this.$_ngcc_current_state = 10;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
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
            case 5: {
                this.$_ngcc_current_state = 4;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 9: {
                if ($__uri.equals("") && $__local.equals("value")) {
                    this.$_ngcc_current_state = 5;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                if ($__uri.equals("") && $__local.equals("fixed")) {
                    this.$_ngcc_current_state = 4;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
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
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "fixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 4;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 7: {
                this.fixed = $value;
                this.$_ngcc_current_state = 6;
                break;
            }
            case 11: {
                int $ai = this.$runtime.getAttributeIndex("", "value");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 10: {
                this.value = $value;
                this.$_ngcc_current_state = 9;
                break;
            }
            case 0: {
                this.revertToParentFromText(this.result, this._cookie, $value);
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
            case 230: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 2;
                break;
            }
            case 228: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 1;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }
}

