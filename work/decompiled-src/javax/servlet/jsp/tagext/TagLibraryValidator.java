/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp.tagext;

import java.util.Map;
import javax.servlet.jsp.tagext.PageData;
import javax.servlet.jsp.tagext.ValidationMessage;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public abstract class TagLibraryValidator {
    private Map<String, Object> initParameters;

    public void setInitParameters(Map<String, Object> map) {
        this.initParameters = map;
    }

    public Map<String, Object> getInitParameters() {
        return this.initParameters;
    }

    public ValidationMessage[] validate(String prefix, String uri, PageData page) {
        return null;
    }

    public void release() {
    }
}

