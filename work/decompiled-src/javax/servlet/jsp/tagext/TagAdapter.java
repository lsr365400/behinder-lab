/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp.tagext;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.JspTag;
import javax.servlet.jsp.tagext.SimpleTag;
import javax.servlet.jsp.tagext.Tag;

public class TagAdapter
implements Tag {
    private SimpleTag simpleTagAdaptee;
    private Tag parent;
    private boolean parentDetermined;

    public TagAdapter(SimpleTag adaptee) {
        if (adaptee == null) {
            throw new IllegalArgumentException();
        }
        this.simpleTagAdaptee = adaptee;
    }

    public void setPageContext(PageContext pc) {
        throw new UnsupportedOperationException("Illegal to invoke setPageContext() on TagAdapter wrapper");
    }

    public void setParent(Tag parentTag) {
        throw new UnsupportedOperationException("Illegal to invoke setParent() on TagAdapter wrapper");
    }

    public Tag getParent() {
        if (!this.parentDetermined) {
            JspTag adapteeParent = this.simpleTagAdaptee.getParent();
            if (adapteeParent != null) {
                this.parent = adapteeParent instanceof Tag ? (Tag)adapteeParent : new TagAdapter((SimpleTag)adapteeParent);
            }
            this.parentDetermined = true;
        }
        return this.parent;
    }

    public JspTag getAdaptee() {
        return this.simpleTagAdaptee;
    }

    public int doStartTag() throws JspException {
        throw new UnsupportedOperationException("Illegal to invoke doStartTag() on TagAdapter wrapper");
    }

    public int doEndTag() throws JspException {
        throw new UnsupportedOperationException("Illegal to invoke doEndTag() on TagAdapter wrapper");
    }

    public void release() {
        throw new UnsupportedOperationException("Illegal to invoke release() on TagAdapter wrapper");
    }
}

