/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.impl.AttGroupDeclImpl;
import com.sun.xml.internal.xsom.impl.ComplexTypeImpl;
import com.sun.xml.internal.xsom.impl.ModelGroupDeclImpl;
import com.sun.xml.internal.xsom.impl.SimpleTypeImpl;
import com.sun.xml.internal.xsom.impl.parser.Messages;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.attributeGroupDecl;
import com.sun.xml.internal.xsom.impl.parser.state.complexType;
import com.sun.xml.internal.xsom.impl.parser.state.group;
import com.sun.xml.internal.xsom.impl.parser.state.simpleType;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

class redefine
extends NGCCHandler {
    private String schemaLocation;
    private ModelGroupDeclImpl newGrp;
    private AttGroupDeclImpl newAg;
    private SimpleTypeImpl newSt;
    private ComplexTypeImpl newCt;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public redefine(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 15;
    }

    public redefine(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        XSAttGroupDecl oldAg = this.$runtime.currentSchema.getAttGroupDecl(this.newAg.getName());
        if (oldAg == null) {
            this.$runtime.reportError(Messages.format("UndefinedAttributeGroup", this.newAg.getName()));
        } else {
            this.newAg.redefine((AttGroupDeclImpl)oldAg);
            this.$runtime.currentSchema.addAttGroupDecl(this.newAg, true);
        }
    }

    private void action1() throws SAXException {
        XSModelGroupDecl oldGrp = this.$runtime.currentSchema.getModelGroupDecl(this.newGrp.getName());
        if (oldGrp == null) {
            this.$runtime.reportError(Messages.format("UndefinedModelGroup", this.newGrp.getName()));
        } else {
            this.newGrp.redefine((ModelGroupDeclImpl)oldGrp);
            this.$runtime.currentSchema.addModelGroupDecl(this.newGrp, true);
        }
    }

    private void action2() throws SAXException {
        XSComplexType oldCt = this.$runtime.currentSchema.getComplexType(this.newCt.getName());
        if (oldCt == null) {
            this.$runtime.reportError(Messages.format("UndefinedCompplexType", this.newCt.getName()));
        } else {
            this.newCt.redefine((ComplexTypeImpl)oldCt);
            this.$runtime.currentSchema.addComplexType(this.newCt, true);
        }
    }

    private void action3() throws SAXException {
        XSSimpleType oldSt = this.$runtime.currentSchema.getSimpleType(this.newSt.getName());
        if (oldSt == null) {
            this.$runtime.reportError(Messages.format("UndefinedSimpleType", this.newSt.getName()));
        } else {
            this.newSt.redefine((SimpleTypeImpl)oldSt);
            this.$runtime.currentSchema.addSimpleType(this.newSt, true);
        }
    }

    private void action4() throws SAXException {
        this.$runtime.includeSchema(this.schemaLocation);
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 0: {
                this.revertToParentFromEnterElement(this, this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 684, null, AnnotationContext.SCHEMA);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType")) {
                    simpleType h = new simpleType(this, this._source, this.$runtime, 685);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType")) {
                    complexType h = new complexType(this, this._source, this.$runtime, 686);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group")) {
                    group h = new group(this, this._source, this.$runtime, 687);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup")) {
                    attributeGroupDecl h = new attributeGroupDecl(this, this._source, this.$runtime, 688);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 14: {
                int $ai = this.$runtime.getAttributeIndex("", "schemaLocation");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 689, null, AnnotationContext.SCHEMA);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("simpleType")) {
                    simpleType h = new simpleType(this, this._source, this.$runtime, 690);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("complexType")) {
                    complexType h = new complexType(this, this._source, this.$runtime, 691);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group")) {
                    group h = new group(this, this._source, this.$runtime, 692);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup")) {
                    attributeGroupDecl h = new attributeGroupDecl(this, this._source, this.$runtime, 693);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 15: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("redefine")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 14;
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
                this.revertToParentFromLeaveElement(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("redefine")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 14: {
                int $ai = this.$runtime.getAttributeIndex("", "schemaLocation");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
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
            case 0: {
                this.revertToParentFromEnterAttribute(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 14: {
                if ($__uri.equals("") && $__local.equals("schemaLocation")) {
                    this.$_ngcc_current_state = 13;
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
            case 0: {
                this.revertToParentFromLeaveAttribute(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 12: {
                if ($__uri.equals("") && $__local.equals("schemaLocation")) {
                    this.$_ngcc_current_state = 2;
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
            case 0: {
                this.revertToParentFromText(this, this._cookie, $value);
                break;
            }
            case 14: {
                int $ai = this.$runtime.getAttributeIndex("", "schemaLocation");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 13: {
                this.schemaLocation = $value;
                this.$_ngcc_current_state = 12;
                this.action4();
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 689: {
                this.$_ngcc_current_state = 1;
                break;
            }
            case 690: {
                this.newSt = (SimpleTypeImpl)$__result__;
                this.action3();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 691: {
                this.newCt = (ComplexTypeImpl)$__result__;
                this.action2();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 692: {
                this.newGrp = (ModelGroupDeclImpl)$__result__;
                this.action1();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 693: {
                this.newAg = (AttGroupDeclImpl)$__result__;
                this.action0();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 684: {
                this.$_ngcc_current_state = 1;
                break;
            }
            case 685: {
                this.newSt = (SimpleTypeImpl)$__result__;
                this.action3();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 686: {
                this.newCt = (ComplexTypeImpl)$__result__;
                this.action2();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 687: {
                this.newGrp = (ModelGroupDeclImpl)$__result__;
                this.action1();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 688: {
                this.newAg = (AttGroupDeclImpl)$__result__;
                this.action0();
                this.$_ngcc_current_state = 1;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }
}

