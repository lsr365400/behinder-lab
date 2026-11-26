/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.jxc.gen.config;

import com.sun.tools.internal.jxc.NGCCRuntimeEx;
import com.sun.tools.internal.jxc.gen.config.NGCCEventSource;
import com.sun.tools.internal.jxc.gen.config.NGCCHandler;
import com.sun.tools.internal.jxc.gen.config.NGCCRuntime;
import java.util.ArrayList;
import java.util.List;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public class Classes
extends NGCCHandler {
    private String __text;
    private String exclude_content;
    private String include_content;
    protected final NGCCRuntimeEx $runtime;
    private int $_ngcc_current_state;
    protected String $uri;
    protected String $localName;
    protected String $qname;
    private List includes = new ArrayList();
    private List excludes = new ArrayList();

    @Override
    public final NGCCRuntime getRuntime() {
        return this.$runtime;
    }

    public Classes(NGCCHandler parent, NGCCEventSource source2, NGCCRuntimeEx runtime, int cookie) {
        super(source2, parent, cookie);
        this.$runtime = runtime;
        this.$_ngcc_current_state = 12;
    }

    public Classes(NGCCRuntimeEx runtime) {
        this(null, runtime, runtime, -1);
    }

    private void action0() throws SAXException {
        this.excludes.add(this.exclude_content);
    }

    private void action1() throws SAXException {
        this.$runtime.processList(this.__text);
    }

    private void action2() throws SAXException {
        this.includes.add(this.include_content);
    }

    private void action3() throws SAXException {
        this.$runtime.processList(this.__text);
    }

    @Override
    public void enterElement(String $__uri, String $__local, String $__qname, Attributes $attrs) throws SAXException {
        this.$uri = $__uri;
        this.$localName = $__local;
        this.$qname = $__qname;
        switch (this.$_ngcc_current_state) {
            case 12: {
                if ($__uri.equals("") && $__local.equals("classes")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 11;
                    break;
                }
                this.unexpectedEnterElement($__qname);
                break;
            }
            case 2: {
                if ($__uri.equals("") && $__local.equals("excludes")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 6;
                    break;
                }
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 4: {
                this.$_ngcc_current_state = 3;
                this.$runtime.sendEnterElement(this._cookie, $__uri, $__local, $__qname, $attrs);
                break;
            }
            case 11: {
                if ($__uri.equals("") && $__local.equals("includes")) {
                    this.$runtime.onEnterElementConsumed($__uri, $__local, $__qname, $attrs);
                    this.$_ngcc_current_state = 10;
                    break;
                }
                this.unexpectedEnterElement($__qname);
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
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 4: {
                this.$_ngcc_current_state = 3;
                this.$runtime.sendLeaveElement(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 1: {
                if ($__uri.equals("") && $__local.equals("classes")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 0;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 3: {
                if ($__uri.equals("") && $__local.equals("excludes")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 1;
                    break;
                }
                this.unexpectedLeaveElement($__qname);
                break;
            }
            case 0: {
                this.revertToParentFromLeaveElement(this, this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 8: {
                if ($__uri.equals("") && $__local.equals("includes")) {
                    this.$runtime.onLeaveElementConsumed($__uri, $__local, $__qname);
                    this.$_ngcc_current_state = 2;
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
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendEnterAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 4: {
                this.$_ngcc_current_state = 3;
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
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendLeaveAttribute(this._cookie, $__uri, $__local, $__qname);
                break;
            }
            case 4: {
                this.$_ngcc_current_state = 3;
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
            case 2: {
                this.$_ngcc_current_state = 1;
                this.$runtime.sendText(this._cookie, $value);
                break;
            }
            case 4: {
                this.exclude_content = $value;
                this.$_ngcc_current_state = 3;
                this.action0();
                break;
            }
            case 10: {
                this.__text = $value;
                this.$_ngcc_current_state = 9;
                this.action3();
                break;
            }
            case 3: {
                this.exclude_content = $value;
                this.$_ngcc_current_state = 3;
                this.action0();
                break;
            }
            case 6: {
                this.__text = $value;
                this.$_ngcc_current_state = 4;
                this.action1();
                break;
            }
            case 0: {
                this.revertToParentFromText(this, this._cookie, $value);
                break;
            }
            case 9: {
                this.include_content = $value;
                this.$_ngcc_current_state = 8;
                this.action2();
                break;
            }
            case 8: {
                this.include_content = $value;
                this.$_ngcc_current_state = 8;
                this.action2();
            }
        }
    }

    @Override
    public void onChildCompleted(Object result, int cookie, boolean needAttCheck) throws SAXException {
    }

    public boolean accepted() {
        return this.$_ngcc_current_state == 0;
    }

    public List getIncludes() {
        return this.$runtime.getIncludePatterns(this.includes);
    }

    public List getExcludes() {
        return this.$runtime.getExcludePatterns(this.excludes);
    }
}

