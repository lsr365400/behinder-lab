/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.jxc.gen.config;

import com.sun.tools.internal.jxc.NGCCRuntimeEx;
import com.sun.tools.internal.jxc.gen.config.NGCCEventSource;
import com.sun.tools.internal.jxc.gen.config.NGCCHandler;
import com.sun.tools.internal.jxc.gen.config.NGCCRuntime;
import java.io.File;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public class Schema
extends NGCCHandler {
    private File baseDir;
    private String loc;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private File location;
    private String namespace;

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public Schema(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie, File _baseDir) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.baseDir = _baseDir;
        this.$_ngcc_current_state = 10;
    }

    public Schema(NGCCRuntimeEx runtime, File _baseDir) {
        this(null, runtime, runtime, -1, _baseDir);
    }

    private void action0() throws SAXException {
        this.location = new File(this.baseDir, this.loc);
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
            case 2: {
                int $ai = this.$runtime.getAttributeIndex("", "location");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 6: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 2;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 10: {
                if ($__uri.equals("") && $__local.equals("schema")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 6;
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
            case 1: {
                if ($__uri.equals("") && $__local.equals("schema")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 2: {
                int $ai = this.$runtime.getAttributeIndex("", "location");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                    break;
                }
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
            case 0: {
                this.revertToParentFromEnterAttribute(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("") && $__local.equals("location")) {
                    this.$_ngcc_current_state = 4;
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 6: {
                if ($__uri.equals("") && $__local.equals("namespace")) {
                    this.$_ngcc_current_state = 8;
                    break;
                }
                this.$_ngcc_current_state = 2;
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
            case 3: {
                if ($__uri.equals("") && $__local.equals("location")) {
                    this.$_ngcc_current_state = 1;
                    break;
                }
                this.unexpectedLeaveAttribute($__qname);
                break;
            }
            case 7: {
                if ($__uri.equals("") && $__local.equals("namespace")) {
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
            case 6: {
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
            case 8: {
                this.namespace = $value;
                this.$_ngcc_current_state = 7;
                break;
            }
            case 4: {
                this.loc = $value;
                this.$_ngcc_current_state = 3;
                this.action0();
                break;
            }
            case 0: {
                this.revertToParentFromText(this, this._cookie, $value);
                break;
            }
            case 2: {
                int $ai = this.$runtime.getAttributeIndex("", "location");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 6: {
                int $ai = this.$runtime.getAttributeIndex("", "namespace");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendText(this._cookie, $value);
                    break;
                }
                this.$_ngcc_current_state = 2;
                this.$runtime.sendText(this._cookie, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object result, int cookie, boolean needAttCheck) throws SAXException {
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }

    public String getNamespace() {
        return this.namespace;
    }

    public File getLocation() {
        return this.location;
    }
}

