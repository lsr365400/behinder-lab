/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.AttributeDeclImpl;
import com.sun.xml.internal.xsom.impl.AttributeUseImpl;
import com.sun.xml.internal.xsom.impl.AttributesHolder;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.UName;
import com.sun.xml.internal.xsom.impl.WildcardImpl;
import com.sun.xml.internal.xsom.impl.parser.DelayedRef;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.attributeDeclBody;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.impl.parser.state.qname;
import com.sun.xml.internal.xsom.impl.parser.state.wildcardBody;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

class attributeUses
extends NGCCHandler {
    private String use;
    private AttributesHolder owner;
    private ForeignAttributesImpl fa;
    private WildcardImpl wildcard;
    private AnnotationImpl annotation;
    private UName attDeclName;
    private AttributeDeclImpl anonymousDecl;
    private String defaultValue;
    private String fixedValue;
    private UName groupName;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private Ref.Attribute decl;
    private Locator wloc;
    private Locator locator;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public attributeUses(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie, AttributesHolder _owner) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.owner = _owner;
        this.$_ngcc_current_state = 5;
    }

    public attributeUses(NGCCRuntimeEx runtime, AttributesHolder _owner) {
        this(null, runtime, runtime, -1, _owner);
    }

    private void action0() throws SAXException {
        this.owner.setWildcard(this.wildcard);
    }

    private void action1() throws SAXException {
        this.wloc = this.$runtime.copyLocator();
    }

    private void action2() throws SAXException {
        this.owner.addAttGroup(new DelayedRef.AttGroup(this.$runtime, this.locator, this.$runtime.currentSchema, this.groupName));
    }

    private void action3() throws SAXException {
        this.locator = this.$runtime.copyLocator();
    }

    private void action4() throws SAXException {
        if ("prohibited".equals(this.use)) {
            this.owner.addProhibitedAttribute(this.attDeclName);
        } else {
            this.owner.addAttributeUse(this.attDeclName, new AttributeUseImpl(this.$runtime.document, this.annotation, this.locator, this.fa, this.decl, this.$runtime.createXmlString(this.defaultValue), this.$runtime.createXmlString(this.fixedValue), "required".equals(this.use)));
        }
    }

    private void action5() throws SAXException {
        this.decl = new DelayedRef.Attribute(this.$runtime, this.locator, this.$runtime.currentSchema, this.attDeclName);
    }

    private void action6() throws SAXException {
        this.decl = this.anonymousDecl;
        this.attDeclName = new UName(this.anonymousDecl.getTargetNamespace(), this.anonymousDecl.getName());
        this.defaultValue = null;
        this.fixedValue = null;
    }

    private void action7() throws SAXException {
        this.locator = this.$runtime.copyLocator();
        this.use = null;
        this.defaultValue = null;
        this.fixedValue = null;
        this.decl = null;
        this.annotation = null;
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action7();
                    this.$_ngcc_current_state = 33;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action3();
                    this.$_ngcc_current_state = 13;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action1();
                    this.$_ngcc_current_state = 3;
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 8: {
                this.action2();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 3: {
                int $ai;
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "namespace")) >= 0 || ($ai = this.$runtime.getAttributeIndex("", "processContents")) >= 0) {
                    wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 290, this.wloc);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 17: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0 || ($ai = this.$runtime.getAttributeIndex("", "form")) >= 0) {
                    attributeDeclBody h = new attributeDeclBody(this, this._source, this.$runtime, 315, this.locator, true, this.defaultValue, this.fixedValue);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 33: {
                int $ai = this.$runtime.getAttributeIndex("", "use");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 29;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 25: {
                int $ai = this.$runtime.getAttributeIndex("", "fixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 17;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 29: {
                int $ai = this.$runtime.getAttributeIndex("", "default");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 25;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 9: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 297, null, AnnotationContext.ATTRIBUTE_USE);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 8;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 16: {
                this.action4();
                this.$_ngcc_current_state = 15;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 5: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action7();
                    this.$_ngcc_current_state = 33;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action3();
                    this.$_ngcc_current_state = 13;
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 13: {
                int $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 19: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 308, null, AnnotationContext.ATTRIBUTE_USE);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 18;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this, this._cookie, $__uri, $__local, $__qname, $attrs);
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
                this.$_ngcc_current_state = 0;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 8: {
                this.action2();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 3: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || ($ai = this.$runtime.getAttributeIndex("", "processContents")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute")) {
                    wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 290, this.wloc);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 17: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute") || ($ai = this.$runtime.getAttributeIndex("", "form")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    attributeDeclBody h = new attributeDeclBody(this, this._source, this.$runtime, 315, this.locator, true, this.defaultValue, this.fixedValue);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 33: {
                int $ai = this.$runtime.getAttributeIndex("", "use");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 29;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 15: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 1;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 25: {
                int $ai = this.$runtime.getAttributeIndex("", "fixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 17;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 29: {
                int $ai = this.$runtime.getAttributeIndex("", "default");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 25;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 9: {
                this.$_ngcc_current_state = 8;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 16: {
                this.action4();
                this.$_ngcc_current_state = 15;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 13: {
                int $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 7: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 1;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 19: {
                this.$_ngcc_current_state = 18;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 18: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 306, null);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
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
            case 1: {
                this.$_ngcc_current_state = 0;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 8: {
                this.action2();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 3: {
                if ($__uri.equals("") && $__local.equals("namespace") || $__uri.equals("") && $__local.equals("processContents")) {
                    wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 290, this.wloc);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 17: {
                if ($__uri.equals("") && $__local.equals("name") || $__uri.equals("") && $__local.equals("form")) {
                    attributeDeclBody h = new attributeDeclBody(this, this._source, this.$runtime, 315, this.locator, true, this.defaultValue, this.fixedValue);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                if ($__uri.equals("") && $__local.equals("ref")) {
                    this.$_ngcc_current_state = 22;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 33: {
                if ($__uri.equals("") && $__local.equals("use")) {
                    this.$_ngcc_current_state = 35;
                    break;
                }
                this.$_ngcc_current_state = 29;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 25: {
                if ($__uri.equals("") && $__local.equals("fixed")) {
                    this.$_ngcc_current_state = 27;
                    break;
                }
                this.$_ngcc_current_state = 17;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 29: {
                if ($__uri.equals("") && $__local.equals("default")) {
                    this.$_ngcc_current_state = 31;
                    break;
                }
                this.$_ngcc_current_state = 25;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 9: {
                this.$_ngcc_current_state = 8;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 16: {
                this.action4();
                this.$_ngcc_current_state = 15;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 13: {
                if ($__uri.equals("") && $__local.equals("ref")) {
                    this.$_ngcc_current_state = 12;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 19: {
                this.$_ngcc_current_state = 18;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this, this._cookie, $__uri, $__local, $__qname);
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
            case 8: {
                this.action2();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 34: {
                if ($__uri.equals("") && $__local.equals("use")) {
                    this.$_ngcc_current_state = 29;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 26: {
                if ($__uri.equals("") && $__local.equals("fixed")) {
                    this.$_ngcc_current_state = 17;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 11: {
                if ($__uri.equals("") && $__local.equals("ref")) {
                    this.$_ngcc_current_state = 9;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 33: {
                this.$_ngcc_current_state = 29;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 21: {
                if ($__uri.equals("") && $__local.equals("ref")) {
                    this.$_ngcc_current_state = 19;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 25: {
                this.$_ngcc_current_state = 17;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 30: {
                if ($__uri.equals("") && $__local.equals("default")) {
                    this.$_ngcc_current_state = 25;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 29: {
                this.$_ngcc_current_state = 25;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 9: {
                this.$_ngcc_current_state = 8;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 16: {
                this.action4();
                this.$_ngcc_current_state = 15;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 19: {
                this.$_ngcc_current_state = 18;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveAttribute(this, this._cookie, $__uri, $__local, $__qname);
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
            case 31: {
                this.defaultValue = $value;
                this.$_ngcc_current_state = 30;
                break;
            }
            case 1: {
                this.$_ngcc_current_state = 0;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 8: {
                this.action2();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 3: {
                int $ai = this.$runtime.getAttributeIndex("", "processContents");
                if ($ai >= 0) {
                    wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 290, this.wloc);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai < 0) break;
                wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 290, this.wloc);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 17: {
                int $ai = this.$runtime.getAttributeIndex("", "form");
                if ($ai >= 0) {
                    attributeDeclBody h = new attributeDeclBody(this, this._source, this.$runtime, 315, this.locator, true, this.defaultValue, this.fixedValue);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    attributeDeclBody h = new attributeDeclBody(this, this._source, this.$runtime, 315, this.locator, true, this.defaultValue, this.fixedValue);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 33: {
                int $ai = this.$runtime.getAttributeIndex("", "use");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 29;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 25: {
                int $ai = this.$runtime.getAttributeIndex("", "fixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 17;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 22: {
                qname h = new qname(this, this._source, this.$runtime, 311);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 29: {
                int $ai = this.$runtime.getAttributeIndex("", "default");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 25;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 12: {
                qname h = new qname(this, this._source, this.$runtime, 300);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 35: {
                this.use = $value;
                this.$_ngcc_current_state = 34;
                break;
            }
            case 27: {
                this.fixedValue = $value;
                this.$_ngcc_current_state = 26;
                break;
            }
            case 9: {
                this.$_ngcc_current_state = 8;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 16: {
                this.action4();
                this.$_ngcc_current_state = 15;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 5: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 13: {
                int $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 19: {
                this.$_ngcc_current_state = 18;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 0: {
                this.revertToParentFromText(this, this._cookie, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 300: {
                this.groupName = (UName)$__result__;
                this.$_ngcc_current_state = 11;
                break;
            }
            case 297: {
                this.$_ngcc_current_state = 8;
                break;
            }
            case 306: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 16;
                break;
            }
            case 290: {
                this.wildcard = (WildcardImpl)$__result__;
                this.action0();
                this.$_ngcc_current_state = 2;
                break;
            }
            case 315: {
                this.anonymousDecl = (AttributeDeclImpl)$__result__;
                this.action6();
                this.$_ngcc_current_state = 16;
                break;
            }
            case 311: {
                this.attDeclName = (UName)$__result__;
                this.action5();
                this.$_ngcc_current_state = 21;
                break;
            }
            case 308: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 18;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0 || this.$_ngcc_current_state == 1 || this.$_ngcc_current_state == 5;
    }
}

