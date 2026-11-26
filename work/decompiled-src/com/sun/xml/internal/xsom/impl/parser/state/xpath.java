/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.XPathImpl;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

class xpath
extends NGCCHandler {
    private String xpath;
    private ForeignAttributesImpl fa;
    private AnnotationImpl ann;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public xpath(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 6;
    }

    public xpath(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 0: {
                this.revertToParentFromEnterElement(this.makeResult(), this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 6: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 77, null);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 72, null, AnnotationContext.XPATH);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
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
            case 0: {
                this.revertToParentFromLeaveElement(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai >= 0) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 77, null);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 1: {
                this.$_ngcc_current_state = 0;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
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
            case 0: {
                this.revertToParentFromEnterAttribute(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                if ($__uri.equals("") && $__local.equals("xpath")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 77, null);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 1: {
                this.$_ngcc_current_state = 0;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                if ($__uri.equals("") && $__local.equals("xpath")) {
                    this.$_ngcc_current_state = 4;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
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
            case 0: {
                this.revertToParentFromLeaveAttribute(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 1: {
                this.$_ngcc_current_state = 0;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 3: {
                if ($__uri.equals("") && $__local.equals("xpath")) {
                    this.$_ngcc_current_state = 1;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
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
            case 4: {
                this.xpath = $value;
                this.$_ngcc_current_state = 3;
                break;
            }
            case 0: {
                this.revertToParentFromText(this.makeResult(), this._cookie, $value);
                break;
            }
            case 6: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai < 0) break;
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 77, null);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 1: {
                this.$_ngcc_current_state = 0;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 77: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 5;
                break;
            }
            case 72: {
                this.ann = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 0;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 1 || this.$_ngcc_current_state == 0;
    }

    private XPathImpl makeResult() {
        return new XPathImpl(this.$runtime.document, this.ann, this.$runtime.copyLocator(), this.fa, this.$runtime.createXmlString(this.xpath));
    }
}

