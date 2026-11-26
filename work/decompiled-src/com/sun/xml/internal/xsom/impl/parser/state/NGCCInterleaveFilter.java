/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventReceiver;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource;
import com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public abstract class NGCCInterleaveFilter
implements NGCCEventSource,
NGCCEventReceiver {
    protected NGCCEventReceiver[] _receivers;
    private final NGCCHandler _parent;
    private final int _cookie;
    private int lockedReceiver;
    private int lockCount = 0;
    private boolean isJoining = false;

    protected NGCCInterleaveFilter(NGCCHandler parent, int cookie) {
        this._parent = parent;
        this._cookie = cookie;
    }

    protected void setHandlers(NGCCEventReceiver[] receivers) {
        this._receivers = receivers;
    }

    @Override
    public int replace(NGCCEventReceiver oldHandler, NGCCEventReceiver newHandler) {
        for (int i = 0; i < this._receivers.length; ++i) {
            if (this._receivers[i] != oldHandler) continue;
            this._receivers[i] = newHandler;
            return i;
        }
        throw new InternalError();
    }

    @Override
    public void enterElement(String uri, String localName, String qname2, Attributes atts) throws SAXException {
        if (this.isJoining) {
            return;
        }
        if (this.lockCount++ == 0) {
            this.lockedReceiver = this.findReceiverOfElement(uri, localName);
            if (this.lockedReceiver == -1) {
                this.joinByEnterElement(null, uri, localName, qname2, atts);
                return;
            }
        }
        this._receivers[this.lockedReceiver].enterElement(uri, localName, qname2, atts);
    }

    @Override
    public void leaveElement(String uri, String localName, String qname2) throws SAXException {
        if (this.isJoining) {
            return;
        }
        if (this.lockCount-- == 0) {
            this.joinByLeaveElement(null, uri, localName, qname2);
        } else {
            this._receivers[this.lockedReceiver].leaveElement(uri, localName, qname2);
        }
    }

    @Override
    public void enterAttribute(String uri, String localName, String qname2) throws SAXException {
        if (this.isJoining) {
            return;
        }
        if (this.lockCount++ == 0) {
            this.lockedReceiver = this.findReceiverOfAttribute(uri, localName);
            if (this.lockedReceiver == -1) {
                this.joinByEnterAttribute(null, uri, localName, qname2);
                return;
            }
        }
        this._receivers[this.lockedReceiver].enterAttribute(uri, localName, qname2);
    }

    @Override
    public void leaveAttribute(String uri, String localName, String qname2) throws SAXException {
        if (this.isJoining) {
            return;
        }
        if (this.lockCount-- == 0) {
            this.joinByLeaveAttribute(null, uri, localName, qname2);
        } else {
            this._receivers[this.lockedReceiver].leaveAttribute(uri, localName, qname2);
        }
    }

    @Override
    public void text(String value) throws SAXException {
        if (this.isJoining) {
            return;
        }
        if (this.lockCount != 0) {
            this._receivers[this.lockedReceiver].text(value);
        } else {
            int receiver = this.findReceiverOfText();
            if (receiver != -1) {
                this._receivers[receiver].text(value);
            } else {
                this.joinByText(null, value);
            }
        }
    }

    protected abstract int findReceiverOfElement(String var1, String var2);

    protected abstract int findReceiverOfAttribute(String var1, String var2);

    protected abstract int findReceiverOfText();

    public void joinByEnterElement(NGCCEventReceiver source2, String uri, String local, String qname2, Attributes atts) throws SAXException {
        if (this.isJoining) {
            return;
        }
        this.isJoining = true;
        for (int i = 0; i < this._receivers.length; ++i) {
            if (this._receivers[i] == source2) continue;
            this._receivers[i].enterElement(uri, local, qname2, atts);
        }
        this._parent._source.replace(this, this._parent);
        this._parent.onChildCompleted(null, this._cookie, true);
        this._parent.enterElement(uri, local, qname2, atts);
    }

    public void joinByLeaveElement(NGCCEventReceiver source2, String uri, String local, String qname2) throws SAXException {
        if (this.isJoining) {
            return;
        }
        this.isJoining = true;
        for (int i = 0; i < this._receivers.length; ++i) {
            if (this._receivers[i] == source2) continue;
            this._receivers[i].leaveElement(uri, local, qname2);
        }
        this._parent._source.replace(this, this._parent);
        this._parent.onChildCompleted(null, this._cookie, true);
        this._parent.leaveElement(uri, local, qname2);
    }

    public void joinByEnterAttribute(NGCCEventReceiver source2, String uri, String local, String qname2) throws SAXException {
        if (this.isJoining) {
            return;
        }
        this.isJoining = true;
        for (int i = 0; i < this._receivers.length; ++i) {
            if (this._receivers[i] == source2) continue;
            this._receivers[i].enterAttribute(uri, local, qname2);
        }
        this._parent._source.replace(this, this._parent);
        this._parent.onChildCompleted(null, this._cookie, true);
        this._parent.enterAttribute(uri, local, qname2);
    }

    public void joinByLeaveAttribute(NGCCEventReceiver source2, String uri, String local, String qname2) throws SAXException {
        if (this.isJoining) {
            return;
        }
        this.isJoining = true;
        for (int i = 0; i < this._receivers.length; ++i) {
            if (this._receivers[i] == source2) continue;
            this._receivers[i].leaveAttribute(uri, local, qname2);
        }
        this._parent._source.replace(this, this._parent);
        this._parent.onChildCompleted(null, this._cookie, true);
        this._parent.leaveAttribute(uri, local, qname2);
    }

    public void joinByText(NGCCEventReceiver source2, String value) throws SAXException {
        if (this.isJoining) {
            return;
        }
        this.isJoining = true;
        for (int i = 0; i < this._receivers.length; ++i) {
            if (this._receivers[i] == source2) continue;
            this._receivers[i].text(value);
        }
        this._parent._source.replace(this, this._parent);
        this._parent.onChildCompleted(null, this._cookie, true);
        this._parent.text(value);
    }

    @Override
    public void sendEnterAttribute(int threadId, String uri, String local, String qname2) throws SAXException {
        this._receivers[threadId].enterAttribute(uri, local, qname2);
    }

    @Override
    public void sendEnterElement(int threadId, String uri, String local, String qname2, Attributes atts) throws SAXException {
        this._receivers[threadId].enterElement(uri, local, qname2, atts);
    }

    @Override
    public void sendLeaveAttribute(int threadId, String uri, String local, String qname2) throws SAXException {
        this._receivers[threadId].leaveAttribute(uri, local, qname2);
    }

    @Override
    public void sendLeaveElement(int threadId, String uri, String local, String qname2) throws SAXException {
        this._receivers[threadId].leaveElement(uri, local, qname2);
    }

    @Override
    public void sendText(int threadId, String value) throws SAXException {
        this._receivers[threadId].text(value);
    }
}

