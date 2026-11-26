/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.bind.WhiteSpaceProcessor;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ComplexTypeImpl;
import com.sun.xml.internal.xsom.impl.ContentTypeImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.ModelGroupImpl;
import com.sun.xml.internal.xsom.impl.ParticleImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.RestrictionSimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.SimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.UName;
import com.sun.xml.internal.xsom.impl.parser.BaseContentRef;
import com.sun.xml.internal.xsom.impl.parser.DelayedRef;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.attributeUses;
import com.sun.xml.internal.xsom.impl.parser.state.complexType_complexContent_body;
import com.sun.xml.internal.xsom.impl.parser.state.erSet;
import com.sun.xml.internal.xsom.impl.parser.state.facet;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.impl.parser.state.qname;
import com.sun.xml.internal.xsom.impl.parser.state.simpleType;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import java.util.Collections;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

class complexType
extends NGCCHandler {
    private Integer finalValue;
    private String name;
    private String abstractValue;
    private Integer blockValue;
    private XSFacet facet;
    private ForeignAttributesImpl fa;
    private AnnotationImpl annotation;
    private ContentTypeImpl explicitContent;
    private UName baseTypeName;
    private String mixedValue;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private ComplexTypeImpl result;
    private Ref.Type baseType;
    private Ref.ContentType contentType;
    private Ref.SimpleType baseContentType;
    private RestrictionSimpleTypeImpl contentSimpleType;
    private Locator locator;
    private Locator locator2;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public complexType(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 88;
    }

    public complexType(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        this.result.setContentType(this.explicitContent);
    }

    private void action1() throws SAXException {
        this.baseType = this.$runtime.parser.schemaSet.anyType;
        this.makeResult(2);
    }

    private void action2() throws SAXException {
        this.result.setExplicitContent(this.explicitContent);
        this.result.setContentType(this.buildComplexExtensionContentModel(this.explicitContent));
    }

    private void action3() throws SAXException {
        this.baseType = new DelayedRef.Type(this.$runtime, this.locator2, this.$runtime.currentSchema, this.baseTypeName);
        this.makeResult(1);
    }

    private void action4() throws SAXException {
        this.locator2 = this.$runtime.copyLocator();
    }

    private void action5() throws SAXException {
        this.result.setContentType(this.explicitContent);
    }

    private void action6() throws SAXException {
        this.baseType = new DelayedRef.Type(this.$runtime, this.locator2, this.$runtime.currentSchema, this.baseTypeName);
        this.makeResult(2);
    }

    private void action7() throws SAXException {
        this.locator2 = this.$runtime.copyLocator();
    }

    private void action8() throws SAXException {
        this.contentType = new BaseContentRef(this.$runtime, this.baseType);
        this.makeResult(1);
        this.result.setContentType(this.contentType);
    }

    private void action9() throws SAXException {
        this.baseType = new DelayedRef.Type(this.$runtime, this.locator2, this.$runtime.currentSchema, this.baseTypeName);
    }

    private void action10() throws SAXException {
        this.locator2 = this.$runtime.copyLocator();
    }

    private void action11() throws SAXException {
        this.makeResult(2);
        this.result.setContentType(this.contentType);
    }

    private void action12() throws SAXException {
        this.contentSimpleType.addFacet(this.facet);
    }

    private void action13() throws SAXException {
        if (this.baseContentType == null) {
            this.baseContentType = new BaseContentSimpleTypeRef(this.baseType);
        }
        this.contentSimpleType = new RestrictionSimpleTypeImpl(this.$runtime.document, null, this.locator2, null, null, true, Collections.EMPTY_SET, this.baseContentType);
        this.contentType = this.contentSimpleType;
    }

    private void action14() throws SAXException {
        this.baseType = new DelayedRef.Type(this.$runtime, this.locator2, this.$runtime.currentSchema, this.baseTypeName);
    }

    private void action15() throws SAXException {
        this.locator2 = this.$runtime.copyLocator();
    }

    private void action16() throws SAXException {
        this.locator = this.$runtime.copyLocator();
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 54: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 617, this.annotation, AnnotationContext.COMPLEXTYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 52;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 76: {
                int $ai = this.$runtime.getAttributeIndex("", "final");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 72;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 49: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("totalDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("fractionDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("length") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("enumeration") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("whiteSpace") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("pattern")) {
                    facet h = new facet(this, this._source, this.$runtime, 610);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 48;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 7: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action7();
                    this.$_ngcc_current_state = 24;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action4();
                    this.$_ngcc_current_state = 15;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 61: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 626, this.annotation, AnnotationContext.COMPLEXTYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 35;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 18: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    complexType_complexContent_body h = new complexType_complexContent_body(this, this._source, this.$runtime, 571, this.result);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 12: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 564, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 26: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 582, this.annotation, AnnotationContext.COMPLEXTYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 38: {
                this.action8();
                this.$_ngcc_current_state = 37;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 44: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 68: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 67;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 35: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action15();
                    this.$_ngcc_current_state = 59;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action10();
                    this.$_ngcc_current_state = 44;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 80: {
                int $ai = this.$runtime.getAttributeIndex("", "block");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 76;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 63: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 628, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 88: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action16();
                    this.$_ngcc_current_state = 84;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 84: {
                int $ai = this.$runtime.getAttributeIndex("", "abstract");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 80;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 37: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    attributeUses h = new attributeUses(this, this._source, this.$runtime, 594, this.result);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 9: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    complexType_complexContent_body h = new complexType_complexContent_body(this, this._source, this.$runtime, 560, this.result);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 19: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 573, this.annotation, AnnotationContext.COMPLEXTYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 18;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 15: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 48: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("totalDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("fractionDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("length") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("enumeration") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("whiteSpace") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("pattern")) {
                    facet h = new facet(this, this._source, this.$runtime, 609);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.action11();
                this.$_ngcc_current_state = 47;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 47: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    attributeUses h = new attributeUses(this, this._source, this.$runtime, 606, this.result);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 24: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 28: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 584, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 29: {
                int $ai = this.$runtime.getAttributeIndex("", "mixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 28;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 67: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleContent") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexContent") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 636, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 10: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 562, this.annotation, AnnotationContext.COMPLEXTYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 9;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 41: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 599, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleContent")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 63;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexContent")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 29;
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    this.action1();
                    complexType_complexContent_body h = new complexType_complexContent_body(this, this._source, this.$runtime, 557, this.result);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 21: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 575, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 72: {
                int $ai = this.$runtime.getAttributeIndex("", "mixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 68;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 56: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxExclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxInclusive") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("totalDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("fractionDigits") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("length") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("maxLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("minLength") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("enumeration") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("whiteSpace") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("pattern") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 619, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 39: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 597, this.annotation, AnnotationContext.COMPLEXTYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 38;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 59: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 52: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType")) {
                    simpleType h = new simpleType(this, this._source, this.$runtime, 614);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 51;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this.result, this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 51: {
                this.action13();
                this.$_ngcc_current_state = 49;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 65: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 634, null, AnnotationContext.COMPLEXTYPE_DECL);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 2;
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
            case 54: {
                this.$_ngcc_current_state = 52;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 76: {
                int $ai = this.$runtime.getAttributeIndex("", "final");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 72;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 49: {
                this.$_ngcc_current_state = 48;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexContent")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 1;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 61: {
                this.$_ngcc_current_state = 35;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 46: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 34;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 36: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 34;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 18: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    complexType_complexContent_body h = new complexType_complexContent_body(this, this._source, this.$runtime, 571, this.result);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 12: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 564, this.fa);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 26: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 34: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleContent")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 1;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 38: {
                this.action8();
                this.$_ngcc_current_state = 37;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 44: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 68: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 67;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 80: {
                int $ai = this.$runtime.getAttributeIndex("", "block");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 76;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 37: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension")) {
                    attributeUses h = new attributeUses(this, this._source, this.$runtime, 594, this.result);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 84: {
                int $ai = this.$runtime.getAttributeIndex("", "abstract");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 80;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 9: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension")) {
                    complexType_complexContent_body h = new complexType_complexContent_body(this, this._source, this.$runtime, 560, this.result);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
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
            case 15: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 48: {
                this.action11();
                this.$_ngcc_current_state = 47;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 47: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    attributeUses h = new attributeUses(this, this._source, this.$runtime, 606, this.result);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 8: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 6;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 24: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 29: {
                int $ai = this.$runtime.getAttributeIndex("", "mixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 28;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 67: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 636, this.fa);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 9;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 41: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("extension")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 599, this.fa);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType")) {
                    this.action1();
                    complexType_complexContent_body h = new complexType_complexContent_body(this, this._source, this.$runtime, 557, this.result);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 21: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 575, this.fa);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 72: {
                int $ai = this.$runtime.getAttributeIndex("", "mixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 68;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 56: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 619, this.fa);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 39: {
                this.$_ngcc_current_state = 38;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 59: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 52: {
                this.$_ngcc_current_state = 51;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 17: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("restriction")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 6;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 51: {
                this.action13();
                this.$_ngcc_current_state = 49;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 65: {
                this.$_ngcc_current_state = 2;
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
            case 29: {
                if ($__uri.equals("") && $__local.equals("mixed")) {
                    this.$_ngcc_current_state = 31;
                    break;
                }
                this.$_ngcc_current_state = 28;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 54: {
                this.$_ngcc_current_state = 52;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 9;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 76: {
                if ($__uri.equals("") && $__local.equals("final")) {
                    this.$_ngcc_current_state = 78;
                    break;
                }
                this.$_ngcc_current_state = 72;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 49: {
                this.$_ngcc_current_state = 48;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 61: {
                this.$_ngcc_current_state = 35;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 72: {
                if ($__uri.equals("") && $__local.equals("mixed")) {
                    this.$_ngcc_current_state = 74;
                    break;
                }
                this.$_ngcc_current_state = 68;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 39: {
                this.$_ngcc_current_state = 38;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 59: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 58;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 26: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 38: {
                this.action8();
                this.$_ngcc_current_state = 37;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 44: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 43;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 68: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 70;
                    break;
                }
                this.$_ngcc_current_state = 67;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 52: {
                this.$_ngcc_current_state = 51;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 51: {
                this.action13();
                this.$_ngcc_current_state = 49;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 80: {
                if ($__uri.equals("") && $__local.equals("block")) {
                    this.$_ngcc_current_state = 82;
                    break;
                }
                this.$_ngcc_current_state = 76;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 84: {
                if ($__uri.equals("") && $__local.equals("abstract")) {
                    this.$_ngcc_current_state = 86;
                    break;
                }
                this.$_ngcc_current_state = 80;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 19: {
                this.$_ngcc_current_state = 18;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 15: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 14;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 65: {
                this.$_ngcc_current_state = 2;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 48: {
                this.action11();
                this.$_ngcc_current_state = 47;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 24: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 23;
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
            case 54: {
                this.$_ngcc_current_state = 52;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 76: {
                this.$_ngcc_current_state = 72;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 49: {
                this.$_ngcc_current_state = 48;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 30: {
                if ($__uri.equals("") && $__local.equals("mixed")) {
                    this.$_ngcc_current_state = 28;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 73: {
                if ($__uri.equals("") && $__local.equals("mixed")) {
                    this.$_ngcc_current_state = 68;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 61: {
                this.$_ngcc_current_state = 35;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 26: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 38: {
                this.action8();
                this.$_ngcc_current_state = 37;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 68: {
                this.$_ngcc_current_state = 67;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 13: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 12;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 85: {
                if ($__uri.equals("") && $__local.equals("abstract")) {
                    this.$_ngcc_current_state = 80;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 80: {
                this.$_ngcc_current_state = 76;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 84: {
                this.$_ngcc_current_state = 80;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 19: {
                this.$_ngcc_current_state = 18;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 48: {
                this.action11();
                this.$_ngcc_current_state = 47;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 29: {
                this.$_ngcc_current_state = 28;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 9;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 77: {
                if ($__uri.equals("") && $__local.equals("final")) {
                    this.$_ngcc_current_state = 72;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 72: {
                this.$_ngcc_current_state = 68;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 69: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 67;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 39: {
                this.$_ngcc_current_state = 38;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 22: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 21;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 81: {
                if ($__uri.equals("") && $__local.equals("block")) {
                    this.$_ngcc_current_state = 76;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 42: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 41;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 52: {
                this.$_ngcc_current_state = 51;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 51: {
                this.action13();
                this.$_ngcc_current_state = 49;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 57: {
                if ($__uri.equals("") && $__local.equals("base")) {
                    this.$_ngcc_current_state = 56;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 65: {
                this.$_ngcc_current_state = 2;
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
            case 58: {
                qname h = new qname(this, this._source, this.$runtime, 621);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 54: {
                this.$_ngcc_current_state = 52;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 31: {
                this.mixedValue = $value;
                this.$_ngcc_current_state = 30;
                break;
            }
            case 76: {
                int $ai = this.$runtime.getAttributeIndex("", "final");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 72;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 49: {
                this.$_ngcc_current_state = 48;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 61: {
                this.$_ngcc_current_state = 35;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 26: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 38: {
                this.action8();
                this.$_ngcc_current_state = 37;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 44: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 68: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 67;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 80: {
                int $ai = this.$runtime.getAttributeIndex("", "block");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 76;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 84: {
                int $ai = this.$runtime.getAttributeIndex("", "abstract");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 80;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 19: {
                this.$_ngcc_current_state = 18;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 15: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 86: {
                this.abstractValue = $value;
                this.$_ngcc_current_state = 85;
                break;
            }
            case 48: {
                this.action11();
                this.$_ngcc_current_state = 47;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 24: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 29: {
                int $ai = this.$runtime.getAttributeIndex("", "mixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 28;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 9;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 72: {
                int $ai = this.$runtime.getAttributeIndex("", "mixed");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 68;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 43: {
                qname h = new qname(this, this._source, this.$runtime, 601);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 39: {
                this.$_ngcc_current_state = 38;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 59: {
                int $ai = this.$runtime.getAttributeIndex("", "base");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 23: {
                qname h = new qname(this, this._source, this.$runtime, 577);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 52: {
                this.$_ngcc_current_state = 51;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 78: {
                erSet h = new erSet(this, this._source, this.$runtime, 648);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 70: {
                this.name = WhiteSpaceProcessor.collapse($value);
                this.$_ngcc_current_state = 69;
                break;
            }
            case 82: {
                erSet h = new erSet(this, this._source, this.$runtime, 653);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 0: {
                this.revertToParentFromText(this.result, this._cookie, $value);
                break;
            }
            case 51: {
                this.action13();
                this.$_ngcc_current_state = 49;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 65: {
                this.$_ngcc_current_state = 2;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 74: {
                this.mixedValue = $value;
                this.$_ngcc_current_state = 73;
                break;
            }
            case 14: {
                qname h = new qname(this, this._source, this.$runtime, 566);
                this.spawnChildFromText(h, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 573: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 18;
                break;
            }
            case 636: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 65;
                break;
            }
            case 562: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 9;
                break;
            }
            case 577: {
                this.baseTypeName = (UName)$__result__;
                this.action6();
                this.$_ngcc_current_state = 22;
                break;
            }
            case 648: {
                this.finalValue = (Integer)$__result__;
                this.$_ngcc_current_state = 77;
                break;
            }
            case 614: {
                this.baseContentType = (SimpleTypeImpl)$__result__;
                this.$_ngcc_current_state = 51;
                break;
            }
            case 653: {
                this.blockValue = (Integer)$__result__;
                this.$_ngcc_current_state = 81;
                break;
            }
            case 566: {
                this.baseTypeName = (UName)$__result__;
                this.action3();
                this.$_ngcc_current_state = 13;
                break;
            }
            case 621: {
                this.baseTypeName = (UName)$__result__;
                this.action14();
                this.$_ngcc_current_state = 57;
                break;
            }
            case 617: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 52;
                break;
            }
            case 610: {
                this.facet = (XSFacet)$__result__;
                this.action12();
                this.$_ngcc_current_state = 48;
                break;
            }
            case 626: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 35;
                break;
            }
            case 571: {
                this.explicitContent = (ContentTypeImpl)$__result__;
                this.action5();
                this.$_ngcc_current_state = 17;
                break;
            }
            case 564: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 10;
                break;
            }
            case 582: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 7;
                break;
            }
            case 628: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 61;
                break;
            }
            case 594: {
                this.$_ngcc_current_state = 36;
                break;
            }
            case 560: {
                this.explicitContent = (ContentTypeImpl)$__result__;
                this.action2();
                this.$_ngcc_current_state = 8;
                break;
            }
            case 606: {
                this.$_ngcc_current_state = 46;
                break;
            }
            case 609: {
                this.facet = (XSFacet)$__result__;
                this.action12();
                this.$_ngcc_current_state = 48;
                break;
            }
            case 584: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 26;
                break;
            }
            case 599: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 39;
                break;
            }
            case 557: {
                this.explicitContent = (ContentTypeImpl)$__result__;
                this.action0();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 575: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 19;
                break;
            }
            case 601: {
                this.baseTypeName = (UName)$__result__;
                this.action9();
                this.$_ngcc_current_state = 42;
                break;
            }
            case 619: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 54;
                break;
            }
            case 597: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 38;
                break;
            }
            case 634: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 2;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }

    private void makeResult(int derivationMethod) {
        if (this.finalValue == null) {
            this.finalValue = this.$runtime.finalDefault;
        }
        if (this.blockValue == null) {
            this.blockValue = this.$runtime.blockDefault;
        }
        this.result = new ComplexTypeImpl(this.$runtime.document, this.annotation, this.locator, this.fa, this.name, this.name == null, this.$runtime.parseBoolean(this.abstractValue), derivationMethod, this.baseType, this.finalValue, this.blockValue, this.$runtime.parseBoolean(this.mixedValue));
    }

    private Ref.ContentType buildComplexExtensionContentModel(XSContentType explicitContent) {
        if (explicitContent == this.$runtime.parser.schemaSet.empty) {
            return new BaseComplexTypeContentRef(this.baseType);
        }
        return new InheritBaseContentTypeRef(this.baseType, explicitContent, this.$runtime);
    }

    private static class BaseComplexTypeContentRef
    implements Ref.ContentType {
        private final Ref.Type baseType;

        private BaseComplexTypeContentRef(Ref.Type _baseType) {
            this.baseType = _baseType;
        }

        @Override
        public XSContentType getContentType() {
            return ((XSComplexType)this.baseType.getType()).getContentType();
        }
    }

    private static class BaseContentSimpleTypeRef
    implements Ref.SimpleType {
        private final Ref.Type baseType;

        private BaseContentSimpleTypeRef(Ref.Type _baseType) {
            this.baseType = _baseType;
        }

        @Override
        public XSSimpleType getType() {
            return (XSSimpleType)((XSComplexType)this.baseType.getType()).getContentType();
        }
    }

    private static class InheritBaseContentTypeRef
    implements Ref.ContentType {
        private final Ref.Type baseType;
        private final XSContentType empty;
        private final XSContentType expContent;
        private final SchemaDocumentImpl currentDocument;

        private InheritBaseContentTypeRef(Ref.Type _baseType, XSContentType _explicitContent, NGCCRuntimeEx $runtime) {
            this.baseType = _baseType;
            this.currentDocument = $runtime.document;
            this.expContent = _explicitContent;
            this.empty = $runtime.parser.schemaSet.empty;
        }

        @Override
        public XSContentType getContentType() {
            XSContentType baseContentType = ((XSComplexType)this.baseType.getType()).getContentType();
            if (baseContentType == this.empty) {
                return this.expContent;
            }
            return new ParticleImpl(this.currentDocument, null, new ModelGroupImpl(this.currentDocument, null, null, null, XSModelGroup.SEQUENCE, new ParticleImpl[]{(ParticleImpl)baseContentType, (ParticleImpl)this.expContent}), null);
        }
    }
}

