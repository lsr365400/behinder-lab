/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Doc;
import com.sun.javadoc.ExecutableMemberDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.Tag;
import com.sun.javadoc.ThrowsTag;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseExecutableMemberTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;
import com.sun.tools.doclets.internal.toolkit.util.DocFinder;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

public class ThrowsTaglet
extends BaseExecutableMemberTaglet
implements InheritableTaglet {
    public ThrowsTaglet() {
        this.name = "throws";
    }

    @Override
    public void inherit(DocFinder.Input input, DocFinder.Output output) {
        ClassDoc classDoc;
        ThrowsTag[] throwsTagArray;
        if (input.tagId == null) {
            throwsTagArray = (ThrowsTag[])input.tag;
            classDoc = throwsTagArray.exception();
            input.tagId = classDoc == null ? throwsTagArray.exceptionName() : throwsTagArray.exception().qualifiedName();
        } else {
            classDoc = input.element.containingClass().findClass(input.tagId);
        }
        throwsTagArray = ((MethodDoc)input.element).throwsTags();
        for (int i = 0; i < throwsTagArray.length; ++i) {
            if (input.tagId.equals(throwsTagArray[i].exceptionName()) || throwsTagArray[i].exception() != null && input.tagId.equals(throwsTagArray[i].exception().qualifiedName())) {
                output.holder = input.element;
                output.holderTag = throwsTagArray[i];
                output.inlineTags = input.isFirstSentence ? throwsTagArray[i].firstSentenceTags() : throwsTagArray[i].inlineTags();
                output.tagList.add(throwsTagArray[i]);
                continue;
            }
            if (classDoc == null || throwsTagArray[i].exception() == null || !throwsTagArray[i].exception().subclassOf(classDoc)) continue;
            output.tagList.add(throwsTagArray[i]);
        }
    }

    private Content linkToUndocumentedDeclaredExceptions(Type[] typeArray, Set<String> set, TagletWriter tagletWriter) {
        Content content = tagletWriter.getOutputInstance();
        for (int i = 0; i < typeArray.length; ++i) {
            if (typeArray[i].asClassDoc() == null || set.contains(typeArray[i].asClassDoc().name()) || set.contains(typeArray[i].asClassDoc().qualifiedName())) continue;
            if (set.size() == 0) {
                content.addContent(tagletWriter.getThrowsHeader());
            }
            content.addContent(tagletWriter.throwsTagOutput(typeArray[i]));
            set.add(typeArray[i].asClassDoc().name());
        }
        return content;
    }

    private Content inheritThrowsDocumentation(Doc doc, Type[] typeArray, Set<String> set, TagletWriter tagletWriter) {
        Content content = tagletWriter.getOutputInstance();
        if (doc instanceof MethodDoc) {
            LinkedHashSet<Tag> linkedHashSet = new LinkedHashSet<Tag>();
            for (int i = 0; i < typeArray.length; ++i) {
                DocFinder.Output output = DocFinder.search(new DocFinder.Input((MethodDoc)doc, this, typeArray[i].typeName()));
                if (output.tagList.size() == 0) {
                    output = DocFinder.search(new DocFinder.Input((MethodDoc)doc, this, typeArray[i].qualifiedTypeName()));
                }
                linkedHashSet.addAll(output.tagList);
            }
            content.addContent(this.throwsTagsOutput(linkedHashSet.toArray(new ThrowsTag[0]), tagletWriter, set, false));
        }
        return content;
    }

    @Override
    public Content getTagletOutput(Doc doc, TagletWriter tagletWriter) {
        ExecutableMemberDoc executableMemberDoc = (ExecutableMemberDoc)doc;
        ThrowsTag[] throwsTagArray = executableMemberDoc.throwsTags();
        Content content = tagletWriter.getOutputInstance();
        HashSet<String> hashSet = new HashSet<String>();
        if (throwsTagArray.length > 0) {
            content.addContent(this.throwsTagsOutput(executableMemberDoc.throwsTags(), tagletWriter, hashSet, true));
        }
        content.addContent(this.inheritThrowsDocumentation(doc, executableMemberDoc.thrownExceptionTypes(), hashSet, tagletWriter));
        content.addContent(this.linkToUndocumentedDeclaredExceptions(executableMemberDoc.thrownExceptionTypes(), hashSet, tagletWriter));
        return content;
    }

    protected Content throwsTagsOutput(ThrowsTag[] throwsTagArray, TagletWriter tagletWriter, Set<String> set, boolean bl) {
        Content content = tagletWriter.getOutputInstance();
        if (throwsTagArray.length > 0) {
            for (int i = 0; i < throwsTagArray.length; ++i) {
                ThrowsTag throwsTag = throwsTagArray[i];
                ClassDoc classDoc = throwsTag.exception();
                if (!bl && (set.contains(throwsTag.exceptionName()) || classDoc != null && set.contains(classDoc.qualifiedName()))) continue;
                if (set.size() == 0) {
                    content.addContent(tagletWriter.getThrowsHeader());
                }
                content.addContent(tagletWriter.throwsTagOutput(throwsTag));
                set.add(classDoc != null ? classDoc.qualifiedName() : throwsTag.exceptionName());
            }
        }
        return content;
    }
}

