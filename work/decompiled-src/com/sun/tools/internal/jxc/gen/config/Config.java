/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.jxc.gen.config;

import com.sun.tools.internal.jxc.NGCCRuntimeEx;
import com.sun.tools.internal.jxc.gen.config.Classes;
import com.sun.tools.internal.jxc.gen.config.NGCCEventSource;
import com.sun.tools.internal.jxc.gen.config.NGCCHandler;
import com.sun.tools.internal.jxc.gen.config.NGCCRuntime;
import com.sun.tools.internal.jxc.gen.config.Schema;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public class Config
extends NGCCHandler {
    private String bd;
    private Schema _schema;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private File baseDir;
    private Classes classes;
    private List schema = new ArrayList();

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public Config(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 8;
    }

    public Config(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        this.schema.add(this._schema);
    }

    private void action1() throws SAXException {
        this.baseDir = this.$runtime.getBaseDir(this.bd);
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
                if ($__uri.equals("") && $__local.equals("schema")) {
                    Schema h = new Schema(this, this._source, this.$runtime, 19, this.baseDir);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 8: {
                if ($__uri.equals("") && $__local.equals("config")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 7;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 4: {
                if ($__uri.equals("") && $__local.equals("classes")) {
                    Classes h = new Classes(this, this._source, this.$runtime, 22);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("") && $__local.equals("schema")) {
                    Schema h = new Schema(this, this._source, this.$runtime, 20, this.baseDir);
                    this.spawnChildFromEnterElement(h, $__uri, $__local, $__qname, $attrs);
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 7: {
                int $ai = this.$runtime.getAttributeIndex("", "baseDir");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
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
                if ($__uri.equals("") && $__local.equals("config")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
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
            case 7: {
                int $ai = this.$runtime.getAttributeIndex("", "baseDir");
                if ($ai >= 0) {
                    this.$runtime.consumeAttribute($ai);
                    this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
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
                this.revertToParentFromEnterAttribute(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 7: {
                if ($__uri.equals("") && $__local.equals("baseDir")) {
                    this.$_ngcc_current_state = 6;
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
                this.revertToParentFromLeaveAttribute(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 5: {
                if ($__uri.equals("") && $__local.equals("baseDir")) {
                    this.$_ngcc_current_state = 4;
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
            case 6: {
                this.bd = $value;
                this.$_ngcc_current_state = 5;
                this.action1();
                break;
            }
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 7: {
                int $ai = this.$runtime.getAttributeIndex("", "baseDir");
                if ($ai < 0) break;
                this.$runtime.consumeAttribute($ai);
                this.$runtime.sendText(this._cookie, $value);
            }
        }
    }

    @Override
    public void onChildCompleted(Object result, int cookie, boolean needAttCheck) throws SAXException {
        switch (cookie) {
            case 19: {
                this._schema = (Schema)result;
                this.action0();
                this.$_ngcc_current_state = 1;
                break;
            }
            case 22: {
                this.classes = (Classes)result;
                this.$_ngcc_current_state = 2;
                break;
            }
            case 20: {
                this._schema = (Schema)result;
                this.action0();
                this.$_ngcc_current_state = 1;
            }
        }
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }

    public Classes getClasses() {
        return this.classes;
    }

    public File getBaseDir() {
        return this.baseDir;
    }

    public List getSchema() {
        return this.schema;
    }
}

