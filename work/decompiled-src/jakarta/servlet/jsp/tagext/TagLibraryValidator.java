/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp.tagext;

import jakarta.servlet.jsp.tagext.PageData;
import jakarta.servlet.jsp.tagext.ValidationMessage;
import java.util.Map;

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

