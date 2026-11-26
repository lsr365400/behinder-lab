/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.ParamTag;
import com.sun.javadoc.SeeTag;
import com.sun.javadoc.SerialFieldTag;
import com.sun.javadoc.Tag;
import com.sun.javadoc.ThrowsTag;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.DocImpl;
import com.sun.tools.javadoc.DocLocale;
import com.sun.tools.javadoc.ParamTagImpl;
import com.sun.tools.javadoc.SeeTagImpl;
import com.sun.tools.javadoc.SerialFieldTagImpl;
import com.sun.tools.javadoc.TagImpl;
import com.sun.tools.javadoc.ThrowsTagImpl;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Comment {
    private final ListBuffer<Tag> tagList = new ListBuffer();
    private String text;
    private final DocEnv docenv;
    private static final Pattern prePat = Pattern.compile("(?i)<(/?)pre>");

    Comment(final DocImpl docImpl, final String string) {
        this.docenv = docImpl.env;
        class CommentStringParser {
            CommentStringParser() {
            }

            void parseCommentStateMachine() {
                int n = 2;
                boolean bl = true;
                String string2 = null;
                int n2 = 0;
                int n3 = 0;
                int n4 = -1;
                int n5 = string.length();
                for (int i = 0; i < n5; ++i) {
                    char c = string.charAt(i);
                    boolean bl2 = Character.isWhitespace(c);
                    switch (n) {
                        case 3: {
                            if (!bl2) break;
                            string2 = string.substring(n2, i);
                            n = 2;
                            break;
                        }
                        case 2: {
                            if (bl2) break;
                            n3 = i;
                            n = 1;
                        }
                        case 1: {
                            if (!bl || c != '@') break;
                            this.parseCommentComponent(string2, n3, n4 + 1);
                            n2 = i;
                            n = 3;
                        }
                    }
                    if (c == '\n') {
                        bl = true;
                        continue;
                    }
                    if (bl2) continue;
                    n4 = i;
                    bl = false;
                }
                switch (n) {
                    case 3: {
                        string2 = string.substring(n2, n5);
                    }
                    case 2: {
                        n3 = n5;
                    }
                    case 1: {
                        this.parseCommentComponent(string2, n3, n4 + 1);
                    }
                }
            }

            void parseCommentComponent(String string4, int n, int n2) {
                String string2;
                String string3 = string2 = n2 <= n ? "" : string.substring(n, n2);
                if (string4 == null) {
                    Comment.this.text = string2;
                } else {
                    TagImpl tagImpl;
                    if (string4.equals("@exception") || string4.equals("@throws")) {
                        this.warnIfEmpty(string4, string2);
                        tagImpl = new ThrowsTagImpl(docImpl, string4, string2);
                    } else if (string4.equals("@param")) {
                        this.warnIfEmpty(string4, string2);
                        tagImpl = new ParamTagImpl(docImpl, string4, string2);
                    } else if (string4.equals("@see")) {
                        this.warnIfEmpty(string4, string2);
                        tagImpl = new SeeTagImpl(docImpl, string4, string2);
                    } else if (string4.equals("@serialField")) {
                        this.warnIfEmpty(string4, string2);
                        tagImpl = new SerialFieldTagImpl(docImpl, string4, string2);
                    } else if (string4.equals("@return")) {
                        this.warnIfEmpty(string4, string2);
                        tagImpl = new TagImpl(docImpl, string4, string2);
                    } else if (string4.equals("@author")) {
                        this.warnIfEmpty(string4, string2);
                        tagImpl = new TagImpl(docImpl, string4, string2);
                    } else if (string4.equals("@version")) {
                        this.warnIfEmpty(string4, string2);
                        tagImpl = new TagImpl(docImpl, string4, string2);
                    } else {
                        tagImpl = new TagImpl(docImpl, string4, string2);
                    }
                    Comment.this.tagList.append(tagImpl);
                }
            }

            void warnIfEmpty(String string3, String string2) {
                if (string2.length() == 0) {
                    Comment.this.docenv.warning(docImpl, "tag.tag_has_no_arguments", string3);
                }
            }
        }
        new CommentStringParser().parseCommentStateMachine();
    }

    String commentText() {
        return this.text;
    }

    Tag[] tags() {
        return this.tagList.toArray(new Tag[this.tagList.length()]);
    }

    Tag[] tags(String string) {
        ListBuffer<Tag> listBuffer = new ListBuffer<Tag>();
        String string2 = string;
        if (string2.charAt(0) != '@') {
            string2 = "@" + string2;
        }
        for (Tag tag : this.tagList) {
            if (!tag.kind().equals(string2)) continue;
            listBuffer.append(tag);
        }
        return listBuffer.toArray(new Tag[listBuffer.length()]);
    }

    ThrowsTag[] throwsTags() {
        ListBuffer<ThrowsTag> listBuffer = new ListBuffer<ThrowsTag>();
        for (Tag tag : this.tagList) {
            if (!(tag instanceof ThrowsTag)) continue;
            listBuffer.append((ThrowsTag)tag);
        }
        return listBuffer.toArray(new ThrowsTag[listBuffer.length()]);
    }

    ParamTag[] paramTags() {
        return this.paramTags(false);
    }

    ParamTag[] typeParamTags() {
        return this.paramTags(true);
    }

    private ParamTag[] paramTags(boolean bl) {
        ListBuffer<ParamTag> listBuffer = new ListBuffer<ParamTag>();
        for (Tag tag : this.tagList) {
            ParamTag paramTag;
            if (!(tag instanceof ParamTag) || bl != (paramTag = (ParamTag)tag).isTypeParameter()) continue;
            listBuffer.append(paramTag);
        }
        return listBuffer.toArray(new ParamTag[listBuffer.length()]);
    }

    SeeTag[] seeTags() {
        ListBuffer<SeeTag> listBuffer = new ListBuffer<SeeTag>();
        for (Tag tag : this.tagList) {
            if (!(tag instanceof SeeTag)) continue;
            listBuffer.append((SeeTag)tag);
        }
        return listBuffer.toArray(new SeeTag[listBuffer.length()]);
    }

    SerialFieldTag[] serialFieldTags() {
        ListBuffer<SerialFieldTag> listBuffer = new ListBuffer<SerialFieldTag>();
        for (Tag tag : this.tagList) {
            if (!(tag instanceof SerialFieldTag)) continue;
            listBuffer.append((SerialFieldTag)tag);
        }
        return listBuffer.toArray(new SerialFieldTag[listBuffer.length()]);
    }

    static Tag[] getInlineTags(DocImpl docImpl, String string) {
        ListBuffer<TagImpl> listBuffer = new ListBuffer<TagImpl>();
        int n = 0;
        int n2 = 0;
        int n3 = string.length();
        boolean bl = false;
        DocEnv docEnv = docImpl.env;
        if (n3 == 0) {
            return listBuffer.toArray(new Tag[listBuffer.length()]);
        }
        do {
            int n4;
            if ((n4 = Comment.inlineTagFound(docImpl, string, n2)) == -1) {
                listBuffer.append(new TagImpl(docImpl, "Text", string.substring(n2)));
                break;
            }
            bl = Comment.scanForPre(string, n2, n4, bl);
            int n5 = n4;
            for (int i = n4; i < string.length(); ++i) {
                char c = string.charAt(i);
                if (!Character.isWhitespace(c) && c != '}') continue;
                n5 = i;
                break;
            }
            String string2 = string.substring(n4 + 2, n5);
            if (!bl || !string2.equals("code") && !string2.equals("literal")) {
                while (Character.isWhitespace(string.charAt(n5))) {
                    if (string.length() <= n5) {
                        listBuffer.append(new TagImpl(docImpl, "Text", string.substring(n2, n5)));
                        docEnv.warning(docImpl, "tag.Improper_Use_Of_Link_Tag", string);
                        return listBuffer.toArray(new Tag[listBuffer.length()]);
                    }
                    ++n5;
                }
            }
            listBuffer.append(new TagImpl(docImpl, "Text", string.substring(n2, n4)));
            n2 = n5;
            n = Comment.findInlineTagDelim(string, n2);
            if (n == -1) {
                listBuffer.append(new TagImpl(docImpl, "Text", string.substring(n2)));
                docEnv.warning(docImpl, "tag.End_delimiter_missing_for_possible_SeeTag", string);
                return listBuffer.toArray(new Tag[listBuffer.length()]);
            }
            if (string2.equals("see") || string2.equals("link") || string2.equals("linkplain")) {
                listBuffer.append(new SeeTagImpl(docImpl, "@" + string2, string.substring(n2, n)));
                continue;
            }
            listBuffer.append(new TagImpl(docImpl, "@" + string2, string.substring(n2, n)));
        } while ((n2 = n + 1) != string.length());
        return listBuffer.toArray(new Tag[listBuffer.length()]);
    }

    private static boolean scanForPre(String string, int n, int n2, boolean bl) {
        Matcher matcher = prePat.matcher(string).region(n, n2);
        while (matcher.find()) {
            bl = matcher.group(1).isEmpty();
        }
        return bl;
    }

    private static int findInlineTagDelim(String string, int n) {
        int n2 = string.indexOf("}", n);
        if (n2 == -1) {
            return -1;
        }
        int n3 = string.indexOf("{", n);
        if (n3 != -1 && n3 < n2) {
            int n4 = Comment.findInlineTagDelim(string, n3 + 1);
            return n4 != -1 ? Comment.findInlineTagDelim(string, n4 + 1) : -1;
        }
        return n2;
    }

    private static int inlineTagFound(DocImpl docImpl, String string, int n) {
        DocEnv docEnv = docImpl.env;
        int n2 = string.indexOf("{@", n);
        if (n == string.length() || n2 == -1) {
            return -1;
        }
        if (string.indexOf(125, n2) == -1) {
            docEnv.warning(docImpl, "tag.Improper_Use_Of_Link_Tag", string.substring(n2, string.length()));
            return -1;
        }
        return n2;
    }

    static Tag[] firstSentenceTags(DocImpl docImpl, String string) {
        DocLocale docLocale = docImpl.env.doclocale;
        return Comment.getInlineTags(docImpl, docLocale.localeSpecificFirstSentence(docImpl, string));
    }

    public String toString() {
        return this.text;
    }
}

