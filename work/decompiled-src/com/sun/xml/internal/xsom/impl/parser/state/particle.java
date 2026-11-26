/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ElementDecl;
import com.sun.xml.internal.xsom.impl.ModelGroupImpl;
import com.sun.xml.internal.xsom.impl.ParticleImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.UName;
import com.sun.xml.internal.xsom.impl.WildcardImpl;
import com.sun.xml.internal.xsom.impl.parser.DelayedRef;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.elementDeclBody;
import com.sun.xml.internal.xsom.impl.parser.state.modelGroupBody;
import com.sun.xml.internal.xsom.impl.parser.state.occurs;
import com.sun.xml.internal.xsom.impl.parser.state.qname;
import com.sun.xml.internal.xsom.impl.parser.state.wildcardBody;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

class particle
extends NGCCHandler {
    private AnnotationImpl annotation;
    private ElementDecl anonymousElementDecl;
    private WildcardImpl wcBody;
    private ModelGroupImpl term;
    private UName elementTypeName;
    private occurs occurs;
    private UName groupName;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private Locator wloc;
    private Locator loc;
    private ParticleImpl result;
    private String compositorName;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public particle(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 1;
    }

    public particle(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        this.result = new ParticleImpl(this.$runtime.document, null, (Ref.Term)this.wcBody, this.wloc, this.occurs.max, this.occurs.min);
    }

    private void action1() throws SAXException {
        this.wloc = this.$runtime.copyLocator();
    }

    private void action2() throws SAXException {
        this.result = new ParticleImpl(this.$runtime.document, null, (Ref.Term)this.anonymousElementDecl, this.loc, this.occurs.max, this.occurs.min);
    }

    private void action3() throws SAXException {
        this.result = new ParticleImpl(this.$runtime.document, this.annotation, (Ref.Term)new DelayedRef.Element(this.$runtime, this.loc, this.$runtime.currentSchema, this.elementTypeName), this.loc, this.occurs.max, this.occurs.min);
    }

    private void action4() throws SAXException {
        this.loc = this.$runtime.copyLocator();
    }

    private void action5() throws SAXException {
        this.result = new ParticleImpl(this.$runtime.document, this.annotation, (Ref.Term)new DelayedRef.ModelGroup(this.$runtime, this.loc, this.$runtime.currentSchema, this.groupName), this.loc, this.occurs.max, this.occurs.min);
    }

    private void action6() throws SAXException {
        this.loc = this.$runtime.copyLocator();
    }

    private void action7() throws SAXException {
        this.result = new ParticleImpl(this.$runtime.document, null, (Ref.Term)this.term, this.loc, this.occurs.max, this.occurs.min);
    }

    private void action8() throws SAXException {
        this.compositorName = this.$localName;
        this.loc = this.$runtime.copyLocator();
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 29: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence")) {
                    modelGroupBody h = new modelGroupBody(this, this._source, this.$runtime, 136, this.loc, this.compositorName);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 4: {
                int $ai;
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "maxOccurs")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "minOccurs")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "namespace")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "processContents")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 107);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 26: {
                int $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "ref")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "minOccurs")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 132);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action8();
                    this.$_ngcc_current_state = 30;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action6();
                    this.$_ngcc_current_state = 26;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action4();
                    this.$_ngcc_current_state = 16;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action1();
                    this.$_ngcc_current_state = 4;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this.result, this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 20: {
                this.action5();
                this.$_ngcc_current_state = 19;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 8: {
                int $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "default");
                if ($ai >= 0 || ($ai = this.$runtime.getAttributeIndex("", "fixed")) >= 0 || ($ai = this.$runtime.getAttributeIndex("", "form")) >= 0 || ($ai = this.$runtime.getAttributeIndex("", "final")) >= 0 || ($ai = this.$runtime.getAttributeIndex("", "block")) >= 0 || ($ai = this.$runtime.getAttributeIndex("", "name")) >= 0 || ($ai = this.$runtime.getAttributeIndex("", "abstract")) >= 0) {
                    elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 11: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 115, null, AnnotationContext.PARTICLE);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 10;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 25: {
                int $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 10: {
                this.action3();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 3: {
                int $ai;
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "namespace")) >= 0 || ($ai = this.$runtime.getAttributeIndex("", "processContents")) >= 0) {
                    wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 106, this.wloc);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 16: {
                int $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || ($ai = this.$runtime.getAttributeIndex("", "default")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || ($ai = this.$runtime.getAttributeIndex("", "fixed")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || ($ai = this.$runtime.getAttributeIndex("", "form")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || ($ai = this.$runtime.getAttributeIndex("", "final")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || ($ai = this.$runtime.getAttributeIndex("", "block")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || ($ai = this.$runtime.getAttributeIndex("", "ref")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || ($ai = this.$runtime.getAttributeIndex("", "minOccurs")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || ($ai = this.$runtime.getAttributeIndex("", "name")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || ($ai = this.$runtime.getAttributeIndex("", "abstract")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation"))) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 21: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 127, null, AnnotationContext.PARTICLE);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 20;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 30: {
                int $ai;
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || ($ai = this.$runtime.getAttributeIndex("", "maxOccurs")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || ($ai = this.$runtime.getAttributeIndex("", "minOccurs")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 137);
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
            case 29: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence")) {
                    modelGroupBody h = new modelGroupBody(this, this._source, this.$runtime, 136, this.loc, this.compositorName);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 4: {
                int $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || ($ai = this.$runtime.getAttributeIndex("", "minOccurs")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || ($ai = this.$runtime.getAttributeIndex("", "namespace")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || ($ai = this.$runtime.getAttributeIndex("", "processContents")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 107);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 26: {
                int $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || ($ai = this.$runtime.getAttributeIndex("", "ref")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || ($ai = this.$runtime.getAttributeIndex("", "minOccurs")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 132);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any")) {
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
            case 8: {
                int $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "default");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "fixed")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "form")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "final")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "block")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "name")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "abstract")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element")) {
                    elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 20: {
                this.action5();
                this.$_ngcc_current_state = 19;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 11: {
                this.$_ngcc_current_state = 10;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 25: {
                int $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 19: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 10: {
                this.action3();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 7: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 3: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || ($ai = this.$runtime.getAttributeIndex("", "processContents")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any")) {
                    wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 106, this.wloc);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 16: {
                int $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "default")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "fixed")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "form")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "final")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "block")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "ref")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "minOccurs")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "name")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || ($ai = this.$runtime.getAttributeIndex("", "abstract")) >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 21: {
                this.$_ngcc_current_state = 20;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 30: {
                int $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence")) || ($ai = this.$runtime.getAttributeIndex("", "minOccurs")) >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence")) || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 137);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 28: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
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
                this.revertToParentFromEnterAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 8: {
                if ($__uri.equals("") && $__local.equals("ref")) {
                    this.$_ngcc_current_state = 14;
                    break;
                }
                if ($__uri.equals("") && $__local.equals("default") || $__uri.equals("") && $__local.equals("fixed") || $__uri.equals("") && $__local.equals("form") || $__uri.equals("") && $__local.equals("final") || $__uri.equals("") && $__local.equals("block") || $__uri.equals("") && $__local.equals("name") || $__uri.equals("") && $__local.equals("abstract")) {
                    elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 20: {
                this.action5();
                this.$_ngcc_current_state = 19;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 11: {
                this.$_ngcc_current_state = 10;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 25: {
                if ($__uri.equals("") && $__local.equals("ref")) {
                    this.$_ngcc_current_state = 24;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 4: {
                if ($__uri.equals("") && $__local.equals("maxOccurs") || $__uri.equals("") && $__local.equals("minOccurs") || $__uri.equals("") && $__local.equals("namespace") || $__uri.equals("") && $__local.equals("processContents")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 107);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 10: {
                this.action3();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 26: {
                if ($__uri.equals("") && $__local.equals("maxOccurs") || $__uri.equals("") && $__local.equals("ref") || $__uri.equals("") && $__local.equals("minOccurs")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 132);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 3: {
                if ($__uri.equals("") && $__local.equals("namespace") || $__uri.equals("") && $__local.equals("processContents")) {
                    wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 106, this.wloc);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 16: {
                if ($__uri.equals("") && $__local.equals("maxOccurs") || $__uri.equals("") && $__local.equals("default") || $__uri.equals("") && $__local.equals("fixed") || $__uri.equals("") && $__local.equals("form") || $__uri.equals("") && $__local.equals("final") || $__uri.equals("") && $__local.equals("block") || $__uri.equals("") && $__local.equals("ref") || $__uri.equals("") && $__local.equals("minOccurs") || $__uri.equals("") && $__local.equals("name") || $__uri.equals("") && $__local.equals("abstract")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 21: {
                this.$_ngcc_current_state = 20;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 30: {
                if ($__uri.equals("") && $__local.equals("maxOccurs") || $__uri.equals("") && $__local.equals("minOccurs")) {
                    occurs h = new occurs(this, this._source, this.$runtime, 137);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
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
            case 23: {
                if ($__uri.equals("") && $__local.equals("ref")) {
                    this.$_ngcc_current_state = 21;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 20: {
                this.action5();
                this.$_ngcc_current_state = 19;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 11: {
                this.$_ngcc_current_state = 10;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                this.action3();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 21: {
                this.$_ngcc_current_state = 20;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 13: {
                if ($__uri.equals("") && $__local.equals("ref")) {
                    this.$_ngcc_current_state = 11;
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
                int $ai = this.$runtime.getAttributeIndex("", "processContents");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 107);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 107);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "minOccurs");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 107);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai < 0) break;
                occurs h = new occurs(this, this._source, this.$runtime, 107);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 26: {
                int $ai = this.$runtime.getAttributeIndex("", "minOccurs");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 132);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 132);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai < 0) break;
                occurs h = new occurs(this, this._source, this.$runtime, 132);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 14: {
                qname h = new qname(this, this._source, this.$runtime, 118);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 24: {
                qname h = new qname(this, this._source, this.$runtime, 130);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 0: {
                this.revertToParentFromText(this.result, this._cookie, $value);
                break;
            }
            case 20: {
                this.action5();
                this.$_ngcc_current_state = 19;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 8: {
                int $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "abstract");
                if ($ai >= 0) {
                    elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "block");
                if ($ai >= 0) {
                    elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "final");
                if ($ai >= 0) {
                    elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "form");
                if ($ai >= 0) {
                    elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "fixed");
                if ($ai >= 0) {
                    elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "default");
                if ($ai < 0) break;
                elementDeclBody h = new elementDeclBody(this, this._source, this.$runtime, 112, this.loc, false);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 11: {
                this.$_ngcc_current_state = 10;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 25: {
                int $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 10: {
                this.action3();
                this.$_ngcc_current_state = 7;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 3: {
                int $ai = this.$runtime.getAttributeIndex("", "processContents");
                if ($ai >= 0) {
                    wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 106, this.wloc);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai < 0) break;
                wildcardBody h = new wildcardBody(this, this._source, this.$runtime, 106, this.wloc);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 16: {
                int $ai = this.$runtime.getAttributeIndex("", "abstract");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "minOccurs");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "ref");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "block");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "final");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "form");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "fixed");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "default");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 121);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai < 0) break;
                occurs h = new occurs(this, this._source, this.$runtime, 121);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 21: {
                this.$_ngcc_current_state = 20;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 30: {
                int $ai = this.$runtime.getAttributeIndex("", "minOccurs");
                if ($ai >= 0) {
                    occurs h = new occurs(this, this._source, this.$runtime, 137);
                    this.spawnChildFromText(h, $value);
                    break;
                }
                $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai < 0) break;
                occurs h = new occurs(this, this._source, this.$runtime, 137);
                this.spawnChildFromText(h, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 136: {
                this.term = (ModelGroupImpl)$__result__;
                this.action7();
                this.$_ngcc_current_state = 28;
                break;
            }
            case 107: {
                this.occurs = (occurs)$__result__;
                this.$_ngcc_current_state = 3;
                break;
            }
            case 106: {
                this.wcBody = (WildcardImpl)$__result__;
                this.action0();
                this.$_ngcc_current_state = 2;
                break;
            }
            case 121: {
                this.occurs = (occurs)$__result__;
                this.$_ngcc_current_state = 8;
                break;
            }
            case 127: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 20;
                break;
            }
            case 137: {
                this.occurs = (occurs)$__result__;
                this.$_ngcc_current_state = 29;
                break;
            }
            case 132: {
                this.occurs = (occurs)$__result__;
                this.$_ngcc_current_state = 25;
                break;
            }
            case 118: {
                this.elementTypeName = (UName)$__result__;
                this.$_ngcc_current_state = 13;
                break;
            }
            case 130: {
                this.groupName = (UName)$__result__;
                this.$_ngcc_current_state = 23;
                break;
            }
            case 112: {
                this.anonymousElementDecl = (ElementDecl)$__result__;
                this.action2();
                this.$_ngcc_current_state = 7;
                break;
            }
            case 115: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 10;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }
}

