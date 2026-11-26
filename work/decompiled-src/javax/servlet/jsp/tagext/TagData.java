/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp.tagext;

import java.util.Enumeration;
import java.util.Hashtable;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class TagData
implements Cloneable {
    public static final Object REQUEST_TIME_VALUE = new Object();
    private Hashtable<String, Object> attributes;

    public TagData(Object[][] atts) {
        this.attributes = atts == null ? new Hashtable() : new Hashtable(atts.length);
        if (atts != null) {
            for (int i = 0; i < atts.length; ++i) {
                this.attributes.put((String)atts[i][0], atts[i][1]);
            }
        }
    }

    public TagData(Hashtable<String, Object> attrs) {
        this.attributes = attrs;
    }

    public String getId() {
        return this.getAttributeString("id");
    }

    public Object getAttribute(String attName) {
        return this.attributes.get(attName);
    }

    public void setAttribute(String attName, Object value) {
        this.attributes.put(attName, value);
    }

    public String getAttributeString(String attName) {
        Object o = this.attributes.get(attName);
        if (o == null) {
            return null;
        }
        return (String)o;
    }

    public Enumeration<String> getAttributes() {
        return this.attributes.keys();
    }
}

