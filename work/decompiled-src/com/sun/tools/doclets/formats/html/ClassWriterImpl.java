/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Tag;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.formats.html.AbstractMemberWriter;
import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.ClassWriter;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.builders.MemberSummaryBuilder;
import com.sun.tools.doclets.internal.toolkit.taglets.ParamTaglet;
import com.sun.tools.doclets.internal.toolkit.util.ClassTree;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import com.sun.tools.doclets.internal.toolkit.util.DocPaths;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import com.sun.tools.doclets.internal.toolkit.util.DocletConstants;
import com.sun.tools.doclets.internal.toolkit.util.Util;
import com.sun.tools.javac.jvm.Profile;
import com.sun.tools.javadoc.RootDocImpl;
import java.io.IOException;
import java.util.List;

public class ClassWriterImpl
extends SubWriterHolderWriter
implements ClassWriter {
    protected final ClassDoc classDoc;
    protected final ClassTree classtree;
    protected final ClassDoc prev;
    protected final ClassDoc next;

    public ClassWriterImpl(ConfigurationImpl configurationImpl, ClassDoc classDoc, ClassDoc classDoc2, ClassDoc classDoc3, ClassTree classTree) throws IOException {
        super(configurationImpl, DocPath.forClass(classDoc));
        this.classDoc = classDoc;
        configurationImpl.currentcd = classDoc;
        this.classtree = classTree;
        this.prev = classDoc2;
        this.next = classDoc3;
    }

    @Override
    protected Content getNavLinkPackage() {
        Content content = this.getHyperLink(DocPaths.PACKAGE_SUMMARY, this.packageLabel);
        HtmlTree htmlTree = HtmlTree.LI(content);
        return htmlTree;
    }

    @Override
    protected Content getNavLinkClass() {
        HtmlTree htmlTree = HtmlTree.LI(HtmlStyle.navBarCell1Rev, this.classLabel);
        return htmlTree;
    }

    @Override
    protected Content getNavLinkClassUse() {
        Content content = this.getHyperLink(DocPaths.CLASS_USE.resolve(this.filename), this.useLabel);
        HtmlTree htmlTree = HtmlTree.LI(content);
        return htmlTree;
    }

    @Override
    public Content getNavLinkPrevious() {
        HtmlTree htmlTree;
        if (this.prev != null) {
            Content content = this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS, this.prev).label(this.prevclassLabel).strong(true));
            htmlTree = HtmlTree.LI(content);
        } else {
            htmlTree = HtmlTree.LI(this.prevclassLabel);
        }
        return htmlTree;
    }

    @Override
    public Content getNavLinkNext() {
        HtmlTree htmlTree;
        if (this.next != null) {
            Content content = this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS, this.next).label(this.nextclassLabel).strong(true));
            htmlTree = HtmlTree.LI(content);
        } else {
            htmlTree = HtmlTree.LI(this.nextclassLabel);
        }
        return htmlTree;
    }

    @Override
    public Content getHeader(String string) {
        Content content;
        Object object;
        String string2 = this.classDoc.containingPackage() != null ? this.classDoc.containingPackage().name() : "";
        String string3 = this.classDoc.name();
        HtmlTree htmlTree = this.getBody(true, this.getWindowTitle(string3));
        this.addTop(htmlTree);
        this.addNavLinks(true, htmlTree);
        ((Content)htmlTree).addContent(HtmlConstants.START_OF_CLASS_DATA);
        HtmlTree htmlTree2 = new HtmlTree(HtmlTag.DIV);
        htmlTree2.addStyle(HtmlStyle.header);
        if (this.configuration.showProfiles) {
            object = "";
            int n = this.configuration.profiles.getProfile(this.getTypeNameForProfile(this.classDoc));
            if (n > 0) {
                content = new StringContent();
                for (int i = n; i < this.configuration.profiles.getProfileCount(); ++i) {
                    content.addContent((String)object);
                    content.addContent(Profile.lookup((int)i).name);
                    object = ", ";
                }
                HtmlTree htmlTree3 = HtmlTree.DIV(HtmlStyle.subTitle, content);
                htmlTree2.addContent(htmlTree3);
            }
        }
        if (string2.length() > 0) {
            object = new StringContent(string2);
            HtmlTree htmlTree4 = HtmlTree.DIV(HtmlStyle.subTitle, (Content)object);
            htmlTree2.addContent(htmlTree4);
        }
        object = new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS_HEADER, this.classDoc);
        ((LinkInfoImpl)object).linkToSelf = false;
        StringContent stringContent = new StringContent(string);
        content = HtmlTree.HEADING(HtmlConstants.CLASS_PAGE_HEADING, true, HtmlStyle.title, stringContent);
        content.addContent(this.getTypeParameterLinks((LinkInfoImpl)object));
        htmlTree2.addContent(content);
        ((Content)htmlTree).addContent(htmlTree2);
        return htmlTree;
    }

    @Override
    public Content getClassContentHeader() {
        return this.getContentHeader();
    }

    @Override
    public void addFooter(Content content) {
        content.addContent(HtmlConstants.END_OF_CLASS_DATA);
        this.addNavLinks(false, content);
        this.addBottom(content);
    }

    @Override
    public void printDocument(Content content) throws IOException {
        this.printHtmlDocument(this.configuration.metakeywords.getMetaKeywords(this.classDoc), true, content);
    }

    @Override
    public Content getClassInfoTreeHeader() {
        return this.getMemberTreeHeader();
    }

    @Override
    public Content getClassInfo(Content content) {
        return this.getMemberTree(HtmlStyle.description, content);
    }

    @Override
    public void addClassSignature(String string, Content content) {
        Object object;
        boolean bl = this.classDoc.isInterface();
        content.addContent(new HtmlTree(HtmlTag.BR));
        HtmlTree htmlTree = new HtmlTree(HtmlTag.PRE);
        this.addAnnotationInfo(this.classDoc, (Content)htmlTree);
        ((Content)htmlTree).addContent(string);
        LinkInfoImpl linkInfoImpl = new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS_SIGNATURE, this.classDoc);
        linkInfoImpl.linkToSelf = false;
        StringContent stringContent = new StringContent(this.classDoc.name());
        Content content2 = this.getTypeParameterLinks(linkInfoImpl);
        if (this.configuration.linksource) {
            this.addSrcLink(this.classDoc, stringContent, htmlTree);
            ((Content)htmlTree).addContent(content2);
        } else {
            object = HtmlTree.SPAN(HtmlStyle.typeNameLabel, stringContent);
            object.addContent(content2);
            ((Content)htmlTree).addContent((Content)object);
        }
        if (!bl && (object = Util.getFirstVisibleSuperClass(this.classDoc, this.configuration)) != null) {
            ((Content)htmlTree).addContent(DocletConstants.NL);
            ((Content)htmlTree).addContent("extends ");
            Content content3 = this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS_SIGNATURE_PARENT_NAME, (Type)object));
            ((Content)htmlTree).addContent(content3);
        }
        if ((object = this.classDoc.interfaceTypes()) != null && ((Type[])object).length > 0) {
            int n = 0;
            for (int i = 0; i < ((Type[])object).length; ++i) {
                ClassDoc classDoc = object[i].asClassDoc();
                if (!classDoc.isPublic() && !Util.isLinkable(classDoc, this.configuration)) continue;
                if (n == 0) {
                    ((Content)htmlTree).addContent(DocletConstants.NL);
                    ((Content)htmlTree).addContent(bl ? "extends " : "implements ");
                } else {
                    ((Content)htmlTree).addContent(", ");
                }
                Content content4 = this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS_SIGNATURE_PARENT_NAME, object[i]));
                ((Content)htmlTree).addContent(content4);
                ++n;
            }
        }
        content.addContent(htmlTree);
    }

    @Override
    public void addClassDescription(Content content) {
        if (!this.configuration.nocomment && this.classDoc.inlineTags().length > 0) {
            this.addInlineComment(this.classDoc, content);
        }
    }

    @Override
    public void addClassTagInfo(Content content) {
        if (!this.configuration.nocomment) {
            this.addTagsInfo(this.classDoc, content);
        }
    }

    private Content getClassInheritenceTree(Type type) {
        Type type2;
        HtmlTree htmlTree = new HtmlTree(HtmlTag.UL);
        htmlTree.addStyle(HtmlStyle.inheritance);
        HtmlTree htmlTree2 = null;
        do {
            if ((type2 = Util.getFirstVisibleSuperClass(type instanceof ClassDoc ? (ClassDoc)type : type.asClassDoc(), this.configuration)) != null) {
                HtmlTree htmlTree3;
                HtmlTree htmlTree4 = new HtmlTree(HtmlTag.UL);
                htmlTree4.addStyle(HtmlStyle.inheritance);
                htmlTree4.addContent(this.getTreeForClassHelper(type));
                if (htmlTree2 != null) {
                    htmlTree4.addContent(htmlTree2);
                }
                htmlTree2 = htmlTree3 = HtmlTree.LI(htmlTree4);
                type = type2;
                continue;
            }
            htmlTree.addContent(this.getTreeForClassHelper(type));
        } while (type2 != null);
        if (htmlTree2 != null) {
            htmlTree.addContent(htmlTree2);
        }
        return htmlTree;
    }

    private Content getTreeForClassHelper(Type type) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.LI);
        if (type.equals(this.classDoc)) {
            Content content = this.getTypeParameterLinks(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.TREE, this.classDoc));
            if (this.configuration.shouldExcludeQualifier(this.classDoc.containingPackage().name())) {
                ((Content)htmlTree).addContent(type.asClassDoc().name());
                ((Content)htmlTree).addContent(content);
            } else {
                ((Content)htmlTree).addContent(type.asClassDoc().qualifiedName());
                ((Content)htmlTree).addContent(content);
            }
        } else {
            Content content = this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS_TREE_PARENT, type).label(this.configuration.getClassName(type.asClassDoc())));
            ((Content)htmlTree).addContent(content);
        }
        return htmlTree;
    }

    @Override
    public void addClassTree(Content content) {
        if (!this.classDoc.isClass()) {
            return;
        }
        content.addContent(this.getClassInheritenceTree(this.classDoc));
    }

    @Override
    public void addTypeParamInfo(Content content) {
        if (this.classDoc.typeParamTags().length > 0) {
            Content content2 = new ParamTaglet().getTagletOutput(this.classDoc, this.getTagletWriterInstance(false));
            HtmlTree htmlTree = HtmlTree.DL(content2);
            content.addContent(htmlTree);
        }
    }

    @Override
    public void addSubClassInfo(Content content) {
        if (this.classDoc.isClass()) {
            if (this.classDoc.qualifiedName().equals("java.lang.Object") || this.classDoc.qualifiedName().equals("org.omg.CORBA.Object")) {
                return;
            }
            List<ClassDoc> list = this.classtree.subs(this.classDoc, false);
            if (list.size() > 0) {
                Content content2 = this.getResource("doclet.Subclasses");
                HtmlTree htmlTree = HtmlTree.DT(content2);
                HtmlTree htmlTree2 = HtmlTree.DL(htmlTree);
                ((Content)htmlTree2).addContent(this.getClassLinks(LinkInfoImpl.Kind.SUBCLASSES, list));
                content.addContent(htmlTree2);
            }
        }
    }

    @Override
    public void addSubInterfacesInfo(Content content) {
        List<ClassDoc> list;
        if (this.classDoc.isInterface() && (list = this.classtree.allSubs(this.classDoc, false)).size() > 0) {
            Content content2 = this.getResource("doclet.Subinterfaces");
            HtmlTree htmlTree = HtmlTree.DT(content2);
            HtmlTree htmlTree2 = HtmlTree.DL(htmlTree);
            ((Content)htmlTree2).addContent(this.getClassLinks(LinkInfoImpl.Kind.SUBINTERFACES, list));
            content.addContent(htmlTree2);
        }
    }

    @Override
    public void addInterfaceUsageInfo(Content content) {
        if (!this.classDoc.isInterface()) {
            return;
        }
        if (this.classDoc.qualifiedName().equals("java.lang.Cloneable") || this.classDoc.qualifiedName().equals("java.io.Serializable")) {
            return;
        }
        List<ClassDoc> list = this.classtree.implementingclasses(this.classDoc);
        if (list.size() > 0) {
            Content content2 = this.getResource("doclet.Implementing_Classes");
            HtmlTree htmlTree = HtmlTree.DT(content2);
            HtmlTree htmlTree2 = HtmlTree.DL(htmlTree);
            ((Content)htmlTree2).addContent(this.getClassLinks(LinkInfoImpl.Kind.IMPLEMENTED_CLASSES, list));
            content.addContent(htmlTree2);
        }
    }

    @Override
    public void addImplementedInterfacesInfo(Content content) {
        List<Type> list = Util.getAllInterfaces(this.classDoc, this.configuration);
        if (this.classDoc.isClass() && list.size() > 0) {
            Content content2 = this.getResource("doclet.All_Implemented_Interfaces");
            HtmlTree htmlTree = HtmlTree.DT(content2);
            HtmlTree htmlTree2 = HtmlTree.DL(htmlTree);
            ((Content)htmlTree2).addContent(this.getClassLinks(LinkInfoImpl.Kind.IMPLEMENTED_INTERFACES, list));
            content.addContent(htmlTree2);
        }
    }

    @Override
    public void addSuperInterfacesInfo(Content content) {
        List<Type> list = Util.getAllInterfaces(this.classDoc, this.configuration);
        if (this.classDoc.isInterface() && list.size() > 0) {
            Content content2 = this.getResource("doclet.All_Superinterfaces");
            HtmlTree htmlTree = HtmlTree.DT(content2);
            HtmlTree htmlTree2 = HtmlTree.DL(htmlTree);
            ((Content)htmlTree2).addContent(this.getClassLinks(LinkInfoImpl.Kind.SUPER_INTERFACES, list));
            content.addContent(htmlTree2);
        }
    }

    @Override
    public void addNestedClassInfo(Content content) {
        ClassDoc classDoc = this.classDoc.containingClass();
        if (classDoc != null) {
            Content content2 = classDoc.isInterface() ? this.getResource("doclet.Enclosing_Interface") : this.getResource("doclet.Enclosing_Class");
            HtmlTree htmlTree = HtmlTree.DT(content2);
            HtmlTree htmlTree2 = HtmlTree.DL(htmlTree);
            HtmlTree htmlTree3 = new HtmlTree(HtmlTag.DD);
            ((Content)htmlTree3).addContent(this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS, classDoc)));
            ((Content)htmlTree2).addContent(htmlTree3);
            content.addContent(htmlTree2);
        }
    }

    @Override
    public void addFunctionalInterfaceInfo(Content content) {
        if (this.isFunctionalInterface()) {
            HtmlTree htmlTree = HtmlTree.DT(this.getResource("doclet.Functional_Interface"));
            HtmlTree htmlTree2 = HtmlTree.DL(htmlTree);
            HtmlTree htmlTree3 = new HtmlTree(HtmlTag.DD);
            ((Content)htmlTree3).addContent(this.getResource("doclet.Functional_Interface_Message"));
            ((Content)htmlTree2).addContent(htmlTree3);
            content.addContent(htmlTree2);
        }
    }

    public boolean isFunctionalInterface() {
        if (this.configuration.root instanceof RootDocImpl) {
            AnnotationDesc[] annotationDescArray;
            RootDocImpl rootDocImpl = (RootDocImpl)this.configuration.root;
            for (AnnotationDesc annotationDesc : annotationDescArray = this.classDoc.annotations()) {
                if (!rootDocImpl.isFunctionalInterface(annotationDesc)) continue;
                return true;
            }
        }
        return false;
    }

    @Override
    public void addClassDeprecationInfo(Content content) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.HR);
        content.addContent(htmlTree);
        Tag[] tagArray = this.classDoc.tags("deprecated");
        if (Util.isDeprecated(this.classDoc)) {
            Tag[] tagArray2;
            HtmlTree htmlTree2 = HtmlTree.SPAN(HtmlStyle.deprecatedLabel, this.deprecatedPhrase);
            HtmlTree htmlTree3 = HtmlTree.DIV(HtmlStyle.block, htmlTree2);
            if (tagArray.length > 0 && (tagArray2 = tagArray[0].inlineTags()).length > 0) {
                ((Content)htmlTree3).addContent(this.getSpace());
                this.addInlineDeprecatedComment(this.classDoc, tagArray[0], htmlTree3);
            }
            content.addContent(htmlTree3);
        }
    }

    private Content getClassLinks(LinkInfoImpl.Kind kind, List<?> list) {
        Object[] objectArray = list.toArray();
        HtmlTree htmlTree = new HtmlTree(HtmlTag.DD);
        for (int i = 0; i < list.size(); ++i) {
            Content content;
            if (i > 0) {
                content = new StringContent(", ");
                ((Content)htmlTree).addContent(content);
            }
            if (objectArray[i] instanceof ClassDoc) {
                content = this.getLink(new LinkInfoImpl(this.configuration, kind, (ClassDoc)objectArray[i]));
                ((Content)htmlTree).addContent(content);
                continue;
            }
            content = this.getLink(new LinkInfoImpl(this.configuration, kind, (Type)objectArray[i]));
            ((Content)htmlTree).addContent(content);
        }
        return htmlTree;
    }

    @Override
    protected Content getNavLinkTree() {
        Content content = this.getHyperLink(DocPaths.PACKAGE_TREE, this.treeLabel, "", "");
        HtmlTree htmlTree = HtmlTree.LI(content);
        return htmlTree;
    }

    @Override
    protected void addSummaryDetailLinks(Content content) {
        try {
            HtmlTree htmlTree = HtmlTree.DIV(this.getNavSummaryLinks());
            ((Content)htmlTree).addContent(this.getNavDetailLinks());
            content.addContent(htmlTree);
        } catch (Exception exception) {
            exception.printStackTrace();
            throw new DocletAbortException(exception);
        }
    }

    protected Content getNavSummaryLinks() throws Exception {
        HtmlTree htmlTree = HtmlTree.LI(this.summaryLabel);
        ((Content)htmlTree).addContent(this.getSpace());
        HtmlTree htmlTree2 = HtmlTree.UL(HtmlStyle.subNavList, htmlTree);
        MemberSummaryBuilder memberSummaryBuilder = (MemberSummaryBuilder)this.configuration.getBuilderFactory().getMemberSummaryBuilder(this);
        String[] stringArray = new String[]{"doclet.navNested", "doclet.navEnum", "doclet.navField", "doclet.navConstructor", "doclet.navMethod"};
        for (int i = 0; i < stringArray.length; ++i) {
            HtmlTree htmlTree3 = new HtmlTree(HtmlTag.LI);
            if (i == 1 && !this.classDoc.isEnum() || i == 3 && this.classDoc.isEnum()) continue;
            AbstractMemberWriter abstractMemberWriter = (AbstractMemberWriter)((Object)memberSummaryBuilder.getMemberSummaryWriter(i));
            if (abstractMemberWriter == null) {
                ((Content)htmlTree3).addContent(this.getResource(stringArray[i]));
            } else {
                abstractMemberWriter.addNavSummaryLink(memberSummaryBuilder.members(i), memberSummaryBuilder.getVisibleMemberMap(i), htmlTree3);
            }
            if (i < stringArray.length - 1) {
                this.addNavGap(htmlTree3);
            }
            ((Content)htmlTree2).addContent(htmlTree3);
        }
        return htmlTree2;
    }

    protected Content getNavDetailLinks() throws Exception {
        HtmlTree htmlTree = HtmlTree.LI(this.detailLabel);
        ((Content)htmlTree).addContent(this.getSpace());
        HtmlTree htmlTree2 = HtmlTree.UL(HtmlStyle.subNavList, htmlTree);
        MemberSummaryBuilder memberSummaryBuilder = (MemberSummaryBuilder)this.configuration.getBuilderFactory().getMemberSummaryBuilder(this);
        String[] stringArray = new String[]{"doclet.navNested", "doclet.navEnum", "doclet.navField", "doclet.navConstructor", "doclet.navMethod"};
        for (int i = 1; i < stringArray.length; ++i) {
            HtmlTree htmlTree3 = new HtmlTree(HtmlTag.LI);
            AbstractMemberWriter abstractMemberWriter = (AbstractMemberWriter)((Object)memberSummaryBuilder.getMemberSummaryWriter(i));
            if (i == 1 && !this.classDoc.isEnum() || i == 3 && this.classDoc.isEnum()) continue;
            if (abstractMemberWriter == null) {
                ((Content)htmlTree3).addContent(this.getResource(stringArray[i]));
            } else {
                abstractMemberWriter.addNavDetailLink(memberSummaryBuilder.members(i), (Content)htmlTree3);
            }
            if (i < stringArray.length - 1) {
                this.addNavGap(htmlTree3);
            }
            ((Content)htmlTree2).addContent(htmlTree3);
        }
        return htmlTree2;
    }

    protected void addNavGap(Content content) {
        content.addContent(this.getSpace());
        content.addContent("|");
        content.addContent(this.getSpace());
    }

    @Override
    public ClassDoc getClassDoc() {
        return this.classDoc;
    }
}

