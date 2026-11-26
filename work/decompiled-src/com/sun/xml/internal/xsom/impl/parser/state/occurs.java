/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import java.math.BigInteger;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

class occurs
extends NGCCHandler {
    private String v;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    BigInteger max = BigInteger.valueOf(1L);
    BigInteger min = BigInteger.valueOf(1L);

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public occurs(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 5;
    }

    public occurs(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        this.min = new BigInteger(this.v);
    }

    private void action1() throws SAXException {
        this.max = BigInteger.valueOf(-1L);
    }

    private void action2() throws SAXException {
        this.max = new BigInteger(this.v);
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 1: {
                int $ai = this.$runtime.getAttributeIndex("", "minOccurs");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this, this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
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
            case 1: {
                int $ai = this.$runtime.getAttributeIndex("", "minOccurs");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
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
            case 1: {
                if ($__uri.equals("") && $__local.equals("minOccurs")) {
                    this.$_ngcc_current_state = 3;
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                if ($__uri.equals("") && $__local.equals("maxOccurs")) {
                    this.$_ngcc_current_state = 7;
                    break;
                }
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
            case 1: {
                this.$_ngcc_current_state = 0;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveAttribute(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("") && $__local.equals("minOccurs")) {
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 5: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                if ($__uri.equals("") && $__local.equals("maxOccurs")) {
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
            case 1: {
                int $ai = this.$runtime.getAttributeIndex("", "minOccurs");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 0;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 0: {
                this.revertToParentFromText(this, this._cookie, $value);
                break;
            }
            case 3: {
                this.v = $value;
                this.$_ngcc_current_state = 2;
                this.action0();
                break;
            }
            case 5: {
                int $ai = this.$runtime.getAttributeIndex("", "maxOccurs");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 7: {
                if ($value.equals("unbounded")) {
                    this.$_ngcc_current_state = 6;
                    this.action1();
                    break;
                }
                this.v = $value;
                this.$_ngcc_current_state = 6;
                this.action2();
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 5 || this.$_ngcc_current_state == 0 || this.$_ngcc_current_state == 1;
    }
}

