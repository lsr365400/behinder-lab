/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventReceiver;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCRuntime;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public abstract class NGCCHandler
implements NGCCEventReceiver {
    protected final NGCCHandler _parent;
    protected final NGCCEventSource _source;
    protected final int _cookie;

    protected NGCCHandler(NGCCEventSource source2, NGCCHandler parent, int parentCookie) {
        this._parent = parent;
        this._source = source2;
        this._cookie = parentCookie;
    }

    protected abstract NGCCRuntime getRuntime();

    protected abstract void onChildCompleted(Object var1, int var2, boolean var3) throws SAXException;

    public void spawnChildFromEnterElement(NGCCEventReceiver child, String uri, String localname, String qname2, Attributes atts) throws SAXException {
        int id = this._source.replace(this, child);
        this._source.sendEnterElement(id, uri, localname, qname2, atts);
    }

    public void spawnChildFromEnterAttribute(NGCCEventReceiver child, String uri, String localname, String qname2) throws SAXException {
        int id = this._source.replace(this, child);
        this._source.sendEnterAttribute(id, uri, localname, qname2);
    }

    public void spawnChildFromLeaveElement(NGCCEventReceiver child, String uri, String localname, String qname2) throws SAXException {
        int id = this._source.replace(this, child);
        this._source.sendLeaveElement(id, uri, localname, qname2);
    }

    public void spawnChildFromLeaveAttribute(NGCCEventReceiver child, String uri, String localname, String qname2) throws SAXException {
        int id = this._source.replace(this, child);
        this._source.sendLeaveAttribute(id, uri, localname, qname2);
    }

    public void spawnChildFromText(NGCCEventReceiver child, String value) throws SAXException {
        int id = this._source.replace(this, child);
        this._source.sendText(id, value);
    }

    public void revertToParentFromEnterElement(Object result, int cookie, String uri, String local, String qname2, Attributes atts) throws SAXException {
        int id = this._source.replace(this, this._parent);
        this._parent.onChildCompleted(result, cookie, true);
        this._source.sendEnterElement(id, uri, local, qname2, atts);
    }

    public void revertToParentFromLeaveElement(Object result, int cookie, String uri, String local, String qname2) throws SAXException {
        if (uri == "\u0000" && uri == local && uri == qname2 && this._parent == null) {
            return;
        }
        int id = this._source.replace(this, this._parent);
        this._parent.onChildCompleted(result, cookie, true);
        this._source.sendLeaveElement(id, uri, local, qname2);
    }

    public void revertToParentFromEnterAttribute(Object result, int cookie, String uri, String local, String qname2) throws SAXException {
        int id = this._source.replace(this, this._parent);
        this._parent.onChildCompleted(result, cookie, true);
        this._source.sendEnterAttribute(id, uri, local, qname2);
    }

    public void revertToParentFromLeaveAttribute(Object result, int cookie, String uri, String local, String qname2) throws SAXException {
        int id = this._source.replace(this, this._parent);
        this._parent.onChildCompleted(result, cookie, true);
        this._source.sendLeaveAttribute(id, uri, local, qname2);
    }

    public void revertToParentFromText(Object result, int cookie, String text) throws SAXException {
        int id = this._source.replace(this, this._parent);
        this._parent.onChildCompleted(result, cookie, true);
        this._source.sendText(id, text);
    }

    public void unexpectedEnterElement(String qname2) throws SAXException {
        this.getRuntime().unexpectedX('<' + qname2 + '>');
    }

    public void unexpectedLeaveElement(String qname2) throws SAXException {
        this.getRuntime().unexpectedX("</" + qname2 + '>');
    }

    public void unexpectedEnterAttribute(String qname2) throws SAXException {
        this.getRuntime().unexpectedX('@' + qname2);
    }

    public void unexpectedLeaveAttribute(String qname2) throws SAXException {
        this.getRuntime().unexpectedX("/@" + qname2);
    }
}

