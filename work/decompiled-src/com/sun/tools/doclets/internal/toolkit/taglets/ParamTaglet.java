/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Doc;
import com.sun.javadoc.ExecutableMemberDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.ParamTag;
import com.sun.javadoc.Parameter;
import com.sun.javadoc.TypeVariable;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;
import com.sun.tools.doclets.internal.toolkit.util.DocFinder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ParamTaglet
extends BaseTaglet
implements InheritableTaglet {
    public ParamTaglet() {
        this.name = "param";
    }

    private static Map<String, String> getRankMap(Object[] objectArray) {
        if (objectArray == null) {
            return null;
        }
        HashMap<String, String> hashMap = new HashMap<String, String>();
        for (int i = 0; i < objectArray.length; ++i) {
            String string = objectArray[i] instanceof Parameter ? ((Parameter)objectArray[i]).name() : ((TypeVariable)objectArray[i]).typeName();
            hashMap.put(string, String.valueOf(i));
        }
        return hashMap;
    }

    @Override
    public void inherit(DocFinder.Input input, DocFinder.Output output) {
        int n;
        Object object;
        Object[] objectArray;
        if (input.tagId == null) {
            input.isTypeVariableParamTag = ((ParamTag)input.tag).isTypeParameter();
            objectArray = input.isTypeVariableParamTag ? (Object[])((MethodDoc)input.tag.holder()).typeParameters() : (Object[])((MethodDoc)input.tag.holder()).parameters();
            object = ((ParamTag)input.tag).parameterName();
            for (n = 0; n < objectArray.length; ++n) {
                String string;
                String string2 = string = objectArray[n] instanceof Parameter ? ((Parameter)objectArray[n]).name() : ((TypeVariable)objectArray[n]).typeName();
                if (!string.equals(object)) continue;
                input.tagId = String.valueOf(n);
                break;
            }
            if (n == objectArray.length) {
                return;
            }
        }
        objectArray = input.isTypeVariableParamTag ? ((MethodDoc)input.element).typeParamTags() : ((MethodDoc)input.element).paramTags();
        object = ParamTaglet.getRankMap(input.isTypeVariableParamTag ? (Object[])((MethodDoc)input.element).typeParameters() : (Object[])((MethodDoc)input.element).parameters());
        for (n = 0; n < objectArray.length; ++n) {
            if (!object.containsKey(objectArray[n].parameterName()) || !((String)object.get(objectArray[n].parameterName())).equals(input.tagId)) continue;
            output.holder = input.element;
            output.holderTag = objectArray[n];
            output.inlineTags = input.isFirstSentence ? objectArray[n].firstSentenceTags() : objectArray[n].inlineTags();
            return;
        }
    }

    @Override
    public boolean inField() {
        return false;
    }

    @Override
    public boolean inMethod() {
        return true;
    }

    @Override
    public boolean inOverview() {
        return false;
    }

    @Override
    public boolean inPackage() {
        return false;
    }

    @Override
    public boolean inType() {
        return true;
    }

    @Override
    public boolean isInlineTag() {
        return false;
    }

    @Override
    public Content getTagletOutput(Doc doc, TagletWriter tagletWriter) {
        if (doc instanceof ExecutableMemberDoc) {
            ExecutableMemberDoc executableMemberDoc = (ExecutableMemberDoc)doc;
            Content content = this.getTagletOutput(false, executableMemberDoc, tagletWriter, executableMemberDoc.typeParameters(), executableMemberDoc.typeParamTags());
            content.addContent(this.getTagletOutput(true, executableMemberDoc, tagletWriter, executableMemberDoc.parameters(), executableMemberDoc.paramTags()));
            return content;
        }
        ClassDoc classDoc = (ClassDoc)doc;
        return this.getTagletOutput(false, classDoc, tagletWriter, classDoc.typeParameters(), classDoc.typeParamTags());
    }

    private Content getTagletOutput(boolean bl, Doc doc, TagletWriter tagletWriter, Object[] objectArray, ParamTag[] paramTagArray) {
        Content content = tagletWriter.getOutputInstance();
        HashSet<String> hashSet = new HashSet<String>();
        if (paramTagArray.length > 0) {
            content.addContent(this.processParamTags(bl, paramTagArray, ParamTaglet.getRankMap(objectArray), tagletWriter, hashSet));
        }
        if (hashSet.size() != objectArray.length) {
            content.addContent(this.getInheritedTagletOutput(bl, doc, tagletWriter, objectArray, hashSet));
        }
        return content;
    }

    private Content getInheritedTagletOutput(boolean bl, Doc doc, TagletWriter tagletWriter, Object[] objectArray, Set<String> set) {
        Content content = tagletWriter.getOutputInstance();
        if (!set.contains(null) && doc instanceof MethodDoc) {
            for (int i = 0; i < objectArray.length; ++i) {
                if (set.contains(String.valueOf(i))) continue;
                DocFinder.Output output = DocFinder.search(new DocFinder.Input((MethodDoc)doc, this, String.valueOf(i), !bl));
                if (output.inlineTags != null && output.inlineTags.length > 0) {
                    content.addContent(this.processParamTag(bl, tagletWriter, (ParamTag)output.holderTag, bl ? ((Parameter)objectArray[i]).name() : ((TypeVariable)objectArray[i]).typeName(), set.size() == 0));
                }
                set.add(String.valueOf(i));
            }
        }
        return content;
    }

    private Content processParamTags(boolean bl, ParamTag[] paramTagArray, Map<String, String> map, TagletWriter tagletWriter, Set<String> set) {
        Content content = tagletWriter.getOutputInstance();
        if (paramTagArray.length > 0) {
            for (int i = 0; i < paramTagArray.length; ++i) {
                String string;
                String string2;
                ParamTag paramTag = paramTagArray[i];
                String string3 = string2 = bl ? paramTag.parameterName() : "<" + paramTag.parameterName() + ">";
                if (!map.containsKey(paramTag.parameterName())) {
                    tagletWriter.getMsgRetriever().warning(paramTag.position(), bl ? "doclet.Parameters_warn" : "doclet.Type_Parameters_warn", string2);
                }
                if ((string = map.get(paramTag.parameterName())) != null && set.contains(string)) {
                    tagletWriter.getMsgRetriever().warning(paramTag.position(), bl ? "doclet.Parameters_dup_warn" : "doclet.Type_Parameters_dup_warn", string2);
                }
                content.addContent(this.processParamTag(bl, tagletWriter, paramTag, paramTag.parameterName(), set.size() == 0));
                set.add(string);
            }
        }
        return content;
    }

    private Content processParamTag(boolean bl, TagletWriter tagletWriter, ParamTag paramTag, String string, boolean bl2) {
        Content content = tagletWriter.getOutputInstance();
        String string2 = tagletWriter.configuration().getText(bl ? "doclet.Parameters" : "doclet.TypeParameters");
        if (bl2) {
            content.addContent(tagletWriter.getParamHeader(string2));
        }
        content.addContent(tagletWriter.paramTagOutput(paramTag, string));
        return content;
    }
}

