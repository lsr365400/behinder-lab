/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.bind.WhiteSpaceProcessor;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.AttributeDeclImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.SimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.UName;
import com.sun.xml.internal.xsom.impl.parser.DelayedRef;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.impl.parser.state.qname;
import com.sun.xml.internal.xsom.impl.parser.state.qualification;
import com.sun.xml.internal.xsom.impl.parser.state.simpleType;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

class attributeDeclBody
extends NGCCHandler {
    private String name;
    private ForeignAttributesImpl fa;
    private AnnotationImpl annotation;
    private Locator locator;
    private boolean isLocal;
    private String defaultValue;
    private UName typeName;
    private String fixedValue;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private boolean form;
    private boolean formSpecified = false;
    private Ref.SimpleType type;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public attributeDeclBody(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie, Locator _locator, boolean _isLocal, String _defaultValue, String _fixedValue) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.locator = _locator;
        this.isLocal = _isLocal;
        this.defaultValue = _defaultValue;
        this.fixedValue = _fixedValue;
        this.$_ngcc_current_state = 13;
    }

    public attributeDeclBody(NGCCRuntimeEx runtime, Locator _locator, boolean _isLocal, String _defaultValue, String _fixedValue) {
        this(null, runtime, runtime, -1, _locator, _isLocal, _defaultValue, _fixedValue);
    }

    private void action0() throws SAXException {
        this.type = new DelayedRef.SimpleType(this.$runtime, this.locator, this.$runtime.currentSchema, this.typeName);
    }

    private void action1() throws SAXException {
        this.formSpecified = true;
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
            case 12: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 7: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 388, null, AnnotationContext.ATTRIBUTE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 9: {
                int $ai;
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "type")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 390, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 390, this.fa);
                this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 13: {
                int $ai = this.$runtime.getAttributeIndex("", "form");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 12;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 1: {
                int $ai = this.$runtime.getAttributeIndex("", "type");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType")) {
                    simpleType h = new simpleType(this, this._source, this.$runtime, 379);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 0;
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
            case 0: {
                this.revertToParentFromLeaveElement(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 12: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 7: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 9: {
                int $ai = this.$runtime.getAttributeIndex("", "type");
                if ($ai >= 0) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 390, this.fa);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 390, this.fa);
                this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                break;
            }
            case 13: {
                int $ai = this.$runtime.getAttributeIndex("", "form");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 12;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 1: {
                int $ai = this.$runtime.getAttributeIndex("", "type");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 0;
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
            case 0: {
                this.revertToParentFromEnterAttribute(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 12: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 11;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 7: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 9: {
                if ($__uri.equals("") && $__local.equals("type")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 390, this.fa);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 390, this.fa);
                this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                break;
            }
            case 13: {
                if ($__uri.equals("") && $__local.equals("form")) {
                    this.$_ngcc_current_state = 15;
                    break;
                }
                this.$_ngcc_current_state = 12;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("") && $__local.equals("type")) {
                    this.$_ngcc_current_state = 5;
                    break;
                }
                this.$_ngcc_current_state = 0;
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
            case 0: {
                this.revertToParentFromLeaveAttribute(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 14: {
                if ($__uri.equals("") && $__local.equals("form")) {
                    this.$_ngcc_current_state = 12;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 7: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 9;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 9: {
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 390, this.fa);
                this.spawnChildFromLeaveAttribute(h, $__uri, $__local, $__qname);
                break;
            }
            case 13: {
                this.$_ngcc_current_state = 12;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 1: {
                this.$_ngcc_current_state = 0;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 4: {
                if ($__uri.equals("") && $__local.equals("type")) {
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
            case 0: {
                this.revertToParentFromText(this.makeResult(), this._cookie, $value);
                break;
            }
            case 12: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 7: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 9: {
                int $ai = this.$runtime.getAttributeIndex("", "type");
                if ($ai >= 0) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 390, this.fa);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 390, this.fa);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 13: {
                int $ai = this.$runtime.getAttributeIndex("", "form");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 12;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 15: {
                if ($value.equals("unqualified")) {
                    qualification h = new qualification(this, this._source, this.$runtime, 395);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                if (!$value.equals("qualified")) break;
                qualification h = new qualification(this, this._source, this.$runtime, 395);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 1: {
                int $ai = this.$runtime.getAttributeIndex("", "type");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 11: {
                this.name = WhiteSpaceProcessor.collapse($value);
                this.$_ngcc_current_state = 10;
                break;
            }
            case 5: {
                qname h = new qname(this, this._source, this.$runtime, 381);
                this.spawnChildFromText(h, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 388: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 1;
                break;
            }
            case 379: {
                this.type = (SimpleTypeImpl)$__result__;
                this.$_ngcc_current_state = 0;
                break;
            }
            case 390: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 7;
                break;
            }
            case 395: {
                this.form = (Boolean)$__result__;
                this.action1();
                this.$_ngcc_current_state = 14;
                break;
            }
            case 381: {
                this.typeName = (UName)$__result__;
                this.action0();
                this.$_ngcc_current_state = 4;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0 || this.$_ngcc_current_state == 1 || this.$_ngcc_current_state == 7;
    }

    private AttributeDeclImpl makeResult() {
        if (this.type == null) {
            this.type = this.$runtime.parser.schemaSet.anySimpleType;
        }
        if (!this.formSpecified) {
            this.form = this.$runtime.attributeFormDefault;
        }
        if (!this.isLocal) {
            this.form = true;
        }
        String tns = this.form ? this.$runtime.currentSchema.getTargetNamespace() : "";
        return new AttributeDeclImpl(this.$runtime.document, tns, this.name, this.annotation, this.locator, this.fa, this.isLocal, this.$runtime.createXmlString(this.defaultValue), this.$runtime.createXmlString(this.fixedValue), this.type);
    }
}

