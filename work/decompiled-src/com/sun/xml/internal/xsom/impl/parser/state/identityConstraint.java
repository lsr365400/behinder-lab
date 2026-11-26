/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.bind.WhiteSpaceProcessor;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.IdentityConstraintImpl;
import com.sun.xml.internal.xsom.impl.UName;
import com.sun.xml.internal.xsom.impl.XPathImpl;
import com.sun.xml.internal.xsom.impl.parser.DelayedRef;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.annotation;
import com.sun.xml.internal.xsom.impl.parser.state.foreignAttributes;
import com.sun.xml.internal.xsom.impl.parser.state.qname;
import com.sun.xml.internal.xsom.impl.parser.state.xpath;
import com.sun.xml.internal.xsom.parser.AnnotationContext;
import java.util.ArrayList;
import java.util.List;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

class identityConstraint
extends NGCCHandler {
    private String name;
    private UName ref;
    private ForeignAttributesImpl fa;
    private AnnotationImpl ann;
    private XPathImpl field;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private short category;
    private List fields = new ArrayList();
    private XPathImpl selector;
    private DelayedRef.IdentityConstraint refer = null;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public identityConstraint(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 18;
    }

    public identityConstraint(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        this.fields.add(this.field);
    }

    private void action1() throws SAXException {
        this.refer = new DelayedRef.IdentityConstraint(this.$runtime, this.$runtime.copyLocator(), this.$runtime.currentSchema, this.ref);
    }

    private void action2() throws SAXException {
        if (this.$localName.equals("key")) {
            this.category = 0;
        } else if (this.$localName.equals("keyref")) {
            this.category = 1;
        } else if (this.$localName.equals("unique")) {
            this.category = (short)2;
        }
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 16: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("field")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 3;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this.makeResult(), this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 17: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0 && ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("selector") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation"))) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 287, null);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 7: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("selector")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 6;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 18: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.action2();
                    this.$_ngcc_current_state = 17;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 3: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai >= 0) {
                    xpath h = new xpath(this, this._source, this.$runtime, 270);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 4: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("field")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 3;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 8: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("annotation")) {
                    annotation h = new annotation(this, this._source, this.$runtime, 277, null, AnnotationContext.IDENTITY_CONSTRAINT);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 10: {
                int $ai = this.$runtime.getAttributeIndex("", "refer");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 8;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 6: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai >= 0) {
                    xpath h = new xpath(this, this._source, this.$runtime, 274);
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
            case 5: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("selector")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 4;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 16: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("key") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("keyref") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("unique")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("field")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 1;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 17: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai >= 0) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 287, null);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 3: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("field")) {
                    xpath h = new xpath(this, this._source, this.$runtime, 270);
                    this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 8: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                int $ai = this.$runtime.getAttributeIndex("", "refer");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 8;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai >= 0 && $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("selector")) {
                    xpath h = new xpath(this, this._source, this.$runtime, 274);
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
            case 16: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 15;
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 17: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 287, null);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 3: {
                if ($__uri.equals("") && $__local.equals("xpath")) {
                    xpath h = new xpath(this, this._source, this.$runtime, 270);
                    this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                    break;
                }
                this.unexpectedEnterAttribute($__qname);
                break;
            }
            case 8: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                if ($__uri.equals("") && $__local.equals("refer")) {
                    this.$_ngcc_current_state = 12;
                    break;
                }
                this.$_ngcc_current_state = 8;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                if ($__uri.equals("") && $__local.equals("xpath")) {
                    xpath h = new xpath(this, this._source, this.$runtime, 274);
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
            case 0: {
                this.revertToParentFromLeaveAttribute(this.makeResult(), this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 14: {
                if ($__uri.equals("") && $__local.equals("name")) {
                    this.$_ngcc_current_state = 10;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 8: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 10: {
                this.$_ngcc_current_state = 8;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 11: {
                if ($__uri.equals("") && $__local.equals("refer")) {
                    this.$_ngcc_current_state = 8;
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
            case 15: {
                this.name = WhiteSpaceProcessor.collapse($value);
                this.$_ngcc_current_state = 14;
                break;
            }
            case 16: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 0: {
                this.revertToParentFromText(this.makeResult(), this._cookie, $value);
                break;
            }
            case 12: {
                qname h = new qname(this, this._source, this.$runtime, 280);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 17: {
                int $ai = this.$runtime.getAttributeIndex("", "name");
                if ($ai < 0) break;
                foreignAttributes h = new foreignAttributes(this, this._source, this.$runtime, 287, null);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 3: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai < 0) break;
                xpath h = new xpath(this, this._source, this.$runtime, 270);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 8: {
                this.$_ngcc_current_state = 7;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 10: {
                int $ai = this.$runtime.getAttributeIndex("", "refer");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 8;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 6: {
                int $ai = this.$runtime.getAttributeIndex("", "xpath");
                if ($ai < 0) break;
                xpath h = new xpath(this, this._source, this.$runtime, 274);
                this.spawnChildFromText(h, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 270: {
                this.field = (XPathImpl)$__result__;
                this.action0();
                this.$_ngcc_current_state = 2;
                break;
            }
            case 287: {
                this.fa = (ForeignAttributesImpl)$__result__;
                this.$_ngcc_current_state = 16;
                break;
            }
            case 280: {
                this.ref = (UName)$__result__;
                this.action1();
                this.$_ngcc_current_state = 11;
                break;
            }
            case 277: {
                this.ann = (AnnotationImpl)$__result__;
                this.$_ngcc_current_state = 7;
                break;
            }
            case 274: {
                this.selector = (XPathImpl)$__result__;
                this.$_ngcc_current_state = 5;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }

    private IdentityConstraintImpl makeResult() {
        return new IdentityConstraintImpl(this.$runtime.document, this.ann, this.$runtime.copyLocator(), this.fa, this.category, this.name, this.selector, this.fields, this.refer);
    }
}

