/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ExecutableMemberDoc;
import com.sun.javadoc.Tag;
import com.sun.javadoc.ThrowsTag;
import com.sun.javadoc.Type;
import com.sun.tools.javadoc.ClassDocImpl;
import com.sun.tools.javadoc.Comment;
import com.sun.tools.javadoc.DocImpl;
import com.sun.tools.javadoc.ExecutableMemberDocImpl;
import com.sun.tools.javadoc.TagImpl;

class ThrowsTagImpl
extends TagImpl
implements ThrowsTag {
    private final String exceptionName;
    private final String exceptionComment;
    private Tag[] inlineTags;

    ThrowsTagImpl(DocImpl docImpl, String string, String string2) {
        super(docImpl, string, string2);
        String[] stringArray = this.divideAtWhite();
        this.exceptionName = stringArray[0];
        this.exceptionComment = stringArray[1];
    }

    @Override
    public String exceptionName() {
        return this.exceptionName;
    }

    @Override
    public String exceptionComment() {
        return this.exceptionComment;
    }

    @Override
    public ClassDoc exception() {
        ClassDocImpl classDocImpl;
        if (!(this.holder instanceof ExecutableMemberDoc)) {
            classDocImpl = null;
        } else {
            ExecutableMemberDocImpl executableMemberDocImpl = (ExecutableMemberDocImpl)this.holder;
            ClassDocImpl classDocImpl2 = (ClassDocImpl)executableMemberDocImpl.containingClass();
            classDocImpl = (ClassDocImpl)classDocImpl2.findClass(this.exceptionName);
        }
        return classDocImpl;
    }

    @Override
    public Type exceptionType() {
        return this.exception();
    }

    @Override
    public String kind() {
        return "@throws";
    }

    @Override
    public Tag[] inlineTags() {
        if (this.inlineTags == null) {
            this.inlineTags = Comment.getInlineTags(this.holder, this.exceptionComment());
        }
        return this.inlineTags;
    }
}

