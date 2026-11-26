/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.AttributesHolder;
import com.sun.xml.internal.xsom.impl.ContentTypeImpl;
import com.sun.xml.internal.xsom.impl.ParticleImpl;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import com.sun.xml.internal.xsom.impl.parser.state.attributeUses;
import com.sun.xml.internal.xsom.impl.parser.state.particle;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

class complexType_complexContent_body
extends NGCCHandler {
    private AttributesHolder owner;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private ContentTypeImpl particle;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public complexType_complexContent_body(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie, AttributesHolder _owner) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.owner = _owner;
        this.$_ngcc_current_state = 2;
    }

    public complexType_complexContent_body(NGCCRuntimeEx runtime, AttributesHolder _owner) {
        this(null, runtime, runtime, -1, _owner);
    }

    private void action0() throws SAXException {
        if (this.particle == null) {
            this.particle = this.$runtime.parser.schemaSet.empty;
        }
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 1: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attributeGroup") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("anyAttribute") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("attribute")) {
                    attributeUses h = new attributeUses(this, this._source, this.$runtime, 1, this.owner);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                attributeUses h = new attributeUses(this, this._source, this.$runtime, 1, this.owner);
                this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 0: {
                this.revertToParentFromEnterElement(this.particle, this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 2: {
                if ($__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("group") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("element") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("all") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("choice") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("sequence") || $__uri.equals("http://www.w3.org/2001/XMLSchema") && $__local.equals("any")) {
                    particle h = new particle(this, this._source, this.$runtime, 3);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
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
                attributeUses h = new attributeUses(this, this._source, this.$runtime, 1, this.owner);
                this.spawnChildFromLeaveElement(h, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this.particle, this._cookie, $__uri, $__local, $__qname);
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
            case 1: {
                attributeUses h = new attributeUses(this, this._source, this.$runtime, 1, this.owner);
                this.spawnChildFromEnterAttribute(h, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromEnterAttribute(this.particle, this._cookie, $__uri, $__local, $__qname);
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
            case 1: {
                attributeUses h = new attributeUses(this, this._source, this.$runtime, 1, this.owner);
                this.spawnChildFromLeaveAttribute(h, $__uri, $__local, $__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveAttribute(this.particle, this._cookie, $__uri, $__local, $__qname);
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
            case 1: {
                attributeUses h = new attributeUses(this, this._source, this.$runtime, 1, this.owner);
                this.spawnChildFromText(h, $value);
                break;
            }
            case 0: {
                this.revertToParentFromText(this.particle, this._cookie, $value);
                break;
            }
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object $__result__, int $__cookie__, boolean $__needAttCheck__) throws SAXException {
        switch ($__cookie__) {
            case 1: {
                this.action0();
                this.$_ngcc_current_state = 0;
                break;
            }
            case 3: {
                this.particle = (ParticleImpl)$__result__;
                this.$_ngcc_current_state = 1;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }
}

