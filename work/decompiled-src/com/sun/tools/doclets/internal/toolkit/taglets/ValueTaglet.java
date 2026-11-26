/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.internal.toolkit.Configuration;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseInlineTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;
import java.util.StringTokenizer;

public class ValueTaglet
extends BaseInlineTaglet {
    public ValueTaglet() {
        this.name = "value";
    }

    @Override
    public boolean inMethod() {
        return true;
    }

    @Override
    public boolean inConstructor() {
        return true;
    }

    @Override
    public boolean inOverview() {
        return true;
    }

    @Override
    public boolean inPackage() {
        return true;
    }

    @Override
    public boolean inType() {
        return true;
    }

    private FieldDoc getFieldDoc(Configuration configuration, Tag tag, String string) {
        FieldDoc[] fieldDocArray;
        if (string == null || string.length() == 0) {
            if (tag.holder() instanceof FieldDoc) {
                return (FieldDoc)tag.holder();
            }
            return null;
        }
        StringTokenizer stringTokenizer = new StringTokenizer(string, "#");
        String string2 = null;
        ClassDoc classDoc = null;
        if (stringTokenizer.countTokens() == 1) {
            fieldDocArray = tag.holder();
            if (fieldDocArray instanceof MemberDoc) {
                classDoc = ((MemberDoc)fieldDocArray).containingClass();
            } else if (fieldDocArray instanceof ClassDoc) {
                classDoc = (ClassDoc)fieldDocArray;
            }
            string2 = stringTokenizer.nextToken();
        } else {
            classDoc = configuration.root.classNamed(stringTokenizer.nextToken());
            string2 = stringTokenizer.nextToken();
        }
        if (classDoc == null) {
            return null;
        }
        fieldDocArray = classDoc.fields();
        for (int i = 0; i < fieldDocArray.length; ++i) {
            if (!fieldDocArray[i].name().equals(string2)) continue;
            return fieldDocArray[i];
        }
        return null;
    }

    @Override
    public Content getTagletOutput(Tag tag, TagletWriter tagletWriter) {
        FieldDoc fieldDoc = this.getFieldDoc(tagletWriter.configuration(), tag, tag.text());
        if (fieldDoc == null) {
            if (tag.text().isEmpty()) {
                tagletWriter.getMsgRetriever().warning(tag.holder().position(), "doclet.value_tag_invalid_use", new Object[0]);
            } else {
                tagletWriter.getMsgRetriever().warning(tag.holder().position(), "doclet.value_tag_invalid_reference", tag.text());
            }
        } else {
            if (fieldDoc.constantValue() != null) {
                return tagletWriter.valueTagOutput(fieldDoc, fieldDoc.constantValueExpression(), !fieldDoc.equals(tag.holder()));
            }
            tagletWriter.getMsgRetriever().warning(tag.holder().position(), "doclet.value_tag_invalid_constant", fieldDoc.name());
        }
        return tagletWriter.getOutputInstance();
    }
}

