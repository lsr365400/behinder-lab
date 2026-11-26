/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.bind.WhiteSpaceProcessor;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.AttGroupDeclImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.attributeUses;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

class attributeGroupDecl
extends NGCCHandler {
    private AnnotationImpl annotation;
    private String name;
    private ForeignAttributesImpl fa;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private AttGroupDeclImpl result;
    private Locator locator;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public attributeGroupDecl(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 14;
    }

    public attributeGroupDecl(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        this.result = new AttGroupDeclImpl(this.$runtime.document, this.annotation, this.locator, this.fa, this.name);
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
            case 6: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 246, this.fa);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 13: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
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
            case 7: {
                int $ai = this.$runtime.getAttributeIndex("", "id");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 6;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 3: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    attributeUses h = new attributeUses(this, this._source, this.$runtime, 241, this.result);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 14: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action1();
                    this.$_ngcc_current_state = 13;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 4: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 244, null, AnnotationContext.ATTRIBUTE_GROUP);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 3;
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
            case 6: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 246, this.fa);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 13: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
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
            case 7: {
                int $ai = this.$runtime.getAttributeIndex("", "id");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 6;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 3: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup")) {
                    attributeUses h = new attributeUses(this, this._source, this.$runtime, 241, this.result);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 4: {
                this.$_ngcc_current_state = 3;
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
            case 13: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 12;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 7: {
                if ($__uri.equals("") && $__local.equals("id")) {
                    this.$_ngcc_current_state = 9;
                    break;
                }
                this.$_ngcc_current_state = 6;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 3: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 4: {
                this.$_ngcc_current_state = 3;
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
                this.revertToParentFromLeaveAttribute(this.result, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 7: {
                this.$_ngcc_current_state = 6;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 3: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 8: {
                if ($__uri.equals("") && $__local.equals("id")) {
                    this.$_ngcc_current_state = 6;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 11: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 7;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 4: {
                this.$_ngcc_current_state = 3;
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
            case 13: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 0: {
                this.revertToParentFromText(this.result, this._cookie, $value);
                break;
            }
            case 7: {
                int $ai = this.$runtime.getAttributeIndex("", "id");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 6;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 12: {
                this.name = WhiteSpaceProcessor.collapse($value);
                this.$_ngcc_current_state = 11;
                break;
            }
            case 9: {
                this.$_ngcc_current_state = 8;
                break;
            }
            case 3: {
                this.action0();
                this.$_ngcc_current_state = 2;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 4: {
                this.$_ngcc_current_state = 3;
                this.$runtime.sendText(this._cookie, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 241: {
                this.$_ngcc_current_state = 1;
                break;
            }
            case 246: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 4;
                break;
            }
            case 244: {
                this.annotation = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 3;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }
}

