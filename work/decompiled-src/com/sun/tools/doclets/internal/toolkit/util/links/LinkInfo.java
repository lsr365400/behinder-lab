/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util.links;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ExecutableMemberDoc;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.internal.toolkit.Configuration;
import com.sun.tools.doclets.internal.toolkit.Content;

public abstract class LinkInfo {
    public ClassDoc classDoc;
    public ExecutableMemberDoc executableMemberDoc;
    public Type type;
    public boolean isVarArg = false;
    public boolean isTypeBound = false;
    public boolean isJava5DeclarationLocation = true;
    public Content label;
    public boolean isStrong = false;
    public boolean includeTypeInClassLinkLabel = true;
    public boolean includeTypeAsSepLink = false;
    public boolean excludeTypeBounds = false;
    public boolean excludeTypeParameterLinks = false;
    public boolean excludeTypeBoundsLinks = false;
    public boolean linkToSelf = true;

    protected abstract Content newContent();

    public abstract boolean isLinkable();

    public Content getClassLinkLabel(Configuration configuration) {
        if (this.label != null && !this.label.isEmpty()) {
            return this.label;
        }
        if (this.isLinkable()) {
            Content content = this.newContent();
            content.addContent(this.classDoc.name());
            return content;
        }
        Content content = this.newContent();
        content.addContent(configuration.getClassName(this.classDoc));
        return content;
    }
}

