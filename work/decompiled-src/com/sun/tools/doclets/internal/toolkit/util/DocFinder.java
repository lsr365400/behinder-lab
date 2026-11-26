/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Doc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet;
import com.sun.tools.doclets.internal.toolkit.util.ImplementedMethods;
import java.util.ArrayList;
import java.util.List;

public class DocFinder {
    public static Output search(Input input) {
        ClassDoc classDoc;
        Output output = new Output();
        if (!input.isInheritDocTag) {
            if (input.taglet == null) {
                output.inlineTags = input.isFirstSentence ? input.element.firstSentenceTags() : input.element.inlineTags();
                output.holder = input.element;
            } else {
                input.taglet.inherit(input, output);
            }
        }
        if (output.inlineTags != null && output.inlineTags.length > 0) {
            return output;
        }
        output.isValidInheritDocTag = false;
        Input input2 = input.copy();
        input2.isInheritDocTag = false;
        if (input.element instanceof MethodDoc) {
            MethodDoc methodDoc = ((MethodDoc)input.element).overriddenMethod();
            if (methodDoc != null) {
                input2.element = methodDoc;
                output = DocFinder.search(input2);
                output.isValidInheritDocTag = true;
                if (output.inlineTags.length > 0) {
                    return output;
                }
            }
            MethodDoc[] methodDocArray = new ImplementedMethods((MethodDoc)input.element, null).build(false);
            for (int i = 0; i < methodDocArray.length; ++i) {
                input2.element = methodDocArray[i];
                output = DocFinder.search(input2);
                output.isValidInheritDocTag = true;
                if (output.inlineTags.length <= 0) continue;
                return output;
            }
        } else if (input.element instanceof ClassDoc && (classDoc = ((ClassDoc)input.element).superclass()) != null) {
            input2.element = classDoc;
            output = DocFinder.search(input2);
            output.isValidInheritDocTag = true;
            if (output.inlineTags.length > 0) {
                return output;
            }
        }
        return output;
    }

    public static class Input {
        public ProgramElementDoc element;
        public InheritableTaglet taglet = null;
        public String tagId = null;
        public Tag tag = null;
        public boolean isFirstSentence = false;
        public boolean isInheritDocTag = false;
        public boolean isTypeVariableParamTag = false;

        public Input(ProgramElementDoc programElementDoc, InheritableTaglet inheritableTaglet, Tag tag, boolean bl, boolean bl2) {
            this(programElementDoc);
            this.taglet = inheritableTaglet;
            this.tag = tag;
            this.isFirstSentence = bl;
            this.isInheritDocTag = bl2;
        }

        public Input(ProgramElementDoc programElementDoc, InheritableTaglet inheritableTaglet, String string) {
            this(programElementDoc);
            this.taglet = inheritableTaglet;
            this.tagId = string;
        }

        public Input(ProgramElementDoc programElementDoc, InheritableTaglet inheritableTaglet, String string, boolean bl) {
            this(programElementDoc);
            this.taglet = inheritableTaglet;
            this.tagId = string;
            this.isTypeVariableParamTag = bl;
        }

        public Input(ProgramElementDoc programElementDoc, InheritableTaglet inheritableTaglet) {
            this(programElementDoc);
            this.taglet = inheritableTaglet;
        }

        public Input(ProgramElementDoc programElementDoc) {
            if (programElementDoc == null) {
                throw new NullPointerException();
            }
            this.element = programElementDoc;
        }

        public Input(ProgramElementDoc programElementDoc, boolean bl) {
            this(programElementDoc);
            this.isFirstSentence = bl;
        }

        public Input copy() {
            Input input = new Input(this.element);
            input.taglet = this.taglet;
            input.tagId = this.tagId;
            input.tag = this.tag;
            input.isFirstSentence = this.isFirstSentence;
            input.isInheritDocTag = this.isInheritDocTag;
            input.isTypeVariableParamTag = this.isTypeVariableParamTag;
            if (input.element == null) {
                throw new NullPointerException();
            }
            return input;
        }
    }

    public static class Output {
        public Tag holderTag;
        public Doc holder;
        public Tag[] inlineTags = new Tag[0];
        public boolean isValidInheritDocTag = true;
        public List<Tag> tagList = new ArrayList<Tag>();
    }
}

