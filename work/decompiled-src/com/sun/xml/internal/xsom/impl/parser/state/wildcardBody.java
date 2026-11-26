/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.WildcardImpl;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import java.util.HashSet;
import java.util.StringTokenizer;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

class wildcardBody
extends NGCCHandler {
    private AnnotationImpl annotation;
    private Locator locator;
    private String modeValue;
    private String ns;
    private ForeignAttributesImpl fa;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public wildcardBody(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie, Locator _locator) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.locator = _locator;
        this.$_ngcc_current_state = 10;
    }

    public wildcardBody(NGCCRuntimeEx runtime, Locator _locator) {
        this(null, runtime, runtime, -1, _locator);
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 1: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "processContents");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 9: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0 || ($ai = this.$runtime.getAttributeIndex("", "processContents")) >= 0) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 10: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 411, null, AnnotationContext.WILDCARD);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 9;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this.makeResult(), this._cookie, $__uri, $__local, $__qname, $attrs);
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
            case 1: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "processContents");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 9: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0 || ($ai = this.$runtime.getAttributeIndex("", "processContents")) >= 0) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 9;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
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
            case 1: {
                if ($__uri.equals("") && $__local.equals("namespace")) {
                    this.$_ngcc_current_state = 3;
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                if ($__uri.equals("") && $__local.equals("processContents")) {
                    this.$_ngcc_current_state = 7;
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 9: {
                if ($__uri.equals("") && $__local.equals("namespace") || $__uri.equals("") && $__local.equals("processContents")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 9;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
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
            case 1: {
                this.$_ngcc_current_state = 0;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                if ($__uri.equals("") && $__local.equals("processContents")) {
                    this.$_ngcc_current_state = 1;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 9: {
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                this.spawnChildFromLeaveAttribute(h, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 9;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveAttribute(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("") && $__local.equals("namespace")) {
                    this.$_ngcc_current_state = 0;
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
            case 1: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 3: {
                this.ns = $value;
                this.$_ngcc_current_state = 2;
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "processContents");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 9: {
                int $ai = this.$runtime.getAttributeIndex("", "processContents");
                if ($ai >= 0) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 409, null);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 9;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 0: {
                this.revertToParentFromText(this.makeResult(), this._cookie, $value);
                break;
            }
            case 7: {
                this.modeValue = $value;
                this.$_ngcc_current_state = 6;
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 409: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 5;
                break;
            }
            case 411: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 9;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0 || this.$_ngcc_current_state == 5 || this.$_ngcc_current_state == 1;
    }

    private WildcardImpl makeResult() {
        if (this.modeValue == null) {
            this.modeValue = "strict";
        }
        int mode = -1;
        if (this.modeValue.equals("strict")) {
            mode = 2;
        }
        if (this.modeValue.equals("lax")) {
            mode = 1;
        }
        if (this.modeValue.equals("skip")) {
            mode = 3;
        }
        if (mode == -1) {
            throw new InternalError();
        }
        if (this.ns == null || this.ns.equals("##any")) {
            return new WildcardImpl.Any(this.$runtime.document, this.annotation, this.locator, this.fa, mode);
        }
        if (this.ns.equals("##other")) {
            return new WildcardImpl.Other(this.$runtime.document, this.annotation, this.locator, this.fa, this.$runtime.currentSchema.getTargetNamespace(), mode);
        }
        StringTokenizer tokens = new StringTokenizer(this.ns);
        HashSet<String> s = new HashSet<String>();
        while (tokens.hasMoreTokens()) {
            String ns = tokens.nextToken();
            if (ns.equals("##local")) {
                ns = "";
            }
            if (ns.equals("##targetNamespace")) {
                ns = this.$runtime.currentSchema.getTargetNamespace();
            }
            s.add(ns);
        }
        return new WildcardImpl.Finite(this.$runtime.document, this.annotation, this.locator, this.fa, s, mode);
    }
}

