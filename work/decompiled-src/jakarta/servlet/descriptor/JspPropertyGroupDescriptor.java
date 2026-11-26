/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.descriptor;

import java.util.Collection;

public interface JspPropertyGroupDescriptor {
    public Collection<String> getUrlPatterns();

    public String getElIgnored();

    public String getPageEncoding();

    public String getScriptingInvalid();

    public String getIsXml();

    public Collection<String> getIncludePreludes();

    public Collection<String> getIncludeCodas();

    public String getDeferredSyntaxAllowedAsLiteral();

    public String getTrimDirectiveWhitespaces();

    public String getDefaultContentType();

    public String getBuffer();

    public String getErrorOnUndeclaredNamespace();
}

