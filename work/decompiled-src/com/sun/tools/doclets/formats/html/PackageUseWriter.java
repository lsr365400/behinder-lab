/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.ContentBuilder;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.ClassUseMapper;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import com.sun.tools.doclets.internal.toolkit.util.DocPaths;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import com.sun.tools.doclets.internal.toolkit.util.Util;
import java.io.IOException;
import java.util.Iterator;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

public class PackageUseWriter
extends SubWriterHolderWriter {
    final PackageDoc pkgdoc;
    final SortedMap<String, Set<ClassDoc>> usingPackageToUsedClasses = new TreeMap<String, Set<ClassDoc>>();

    public PackageUseWriter(ConfigurationImpl configurationImpl, ClassUseMapper classUseMapper, DocPath docPath, PackageDoc packageDoc) throws IOException {
        super(configurationImpl, DocPath.forPackage(packageDoc).resolve(docPath));
        this.pkgdoc = packageDoc;
        ClassDoc[] classDocArray = packageDoc.allClasses();
        for (int i = 0; i < classDocArray.length; ++i) {
            ClassDoc classDoc = classDocArray[i];
            Set<ClassDoc> set = classUseMapper.classToClass.get(classDoc.qualifiedName());
            if (set == null) continue;
            for (ClassDoc classDoc2 : set) {
                PackageDoc packageDoc2 = classDoc2.containingPackage();
                TreeSet<ClassDoc> treeSet = (TreeSet<ClassDoc>)this.usingPackageToUsedClasses.get(packageDoc2.name());
                if (treeSet == null) {
                    treeSet = new TreeSet<ClassDoc>();
                    this.usingPackageToUsedClasses.put(Util.getPackageName(packageDoc2), treeSet);
                }
                treeSet.add(classDoc);
            }
        }
    }

    public static void generate(ConfigurationImpl configurationImpl, ClassUseMapper classUseMapper, PackageDoc packageDoc) {
        DocPath docPath = DocPaths.PACKAGE_USE;
        try {
            PackageUseWriter packageUseWriter = new PackageUseWriter(configurationImpl, classUseMapper, docPath, packageDoc);
            packageUseWriter.generatePackageUseFile();
            packageUseWriter.close();
        } catch (IOException iOException) {
            configurationImpl.standardmessage.error("doclet.exception_encountered", iOException.toString(), docPath);
            throw new DocletAbortException(iOException);
        }
    }

    protected void generatePackageUseFile() throws IOException {
        Content content = this.getPackageUseHeader();
        HtmlTree htmlTree = new HtmlTree(HtmlTag.DIV);
        htmlTree.addStyle(HtmlStyle.contentContainer);
        if (this.usingPackageToUsedClasses.isEmpty()) {
            htmlTree.addContent(this.getResource("doclet.ClassUse_No.usage.of.0", this.pkgdoc.name()));
        } else {
            this.addPackageUse(htmlTree);
        }
        content.addContent(htmlTree);
        this.addNavLinks(false, content);
        this.addBottom(content);
        this.printHtmlDocument(null, true, content);
    }

    protected void addPackageUse(Content content) throws IOException {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.UL);
        htmlTree.addStyle(HtmlStyle.blockList);
        if (this.configuration.packages.length > 1) {
            this.addPackageList(htmlTree);
        }
        this.addClassList(htmlTree);
        content.addContent(htmlTree);
    }

    protected void addPackageList(Content content) throws IOException {
        HtmlTree htmlTree = HtmlTree.TABLE(HtmlStyle.useSummary, 0, 3, 0, this.useTableSummary, this.getTableCaption(this.configuration.getResource("doclet.ClassUse_Packages.that.use.0", this.getPackageLink(this.pkgdoc, Util.getPackageName(this.pkgdoc)))));
        ((Content)htmlTree).addContent(this.getSummaryTableHeader(this.packageTableHeader, "col"));
        HtmlTree htmlTree2 = new HtmlTree(HtmlTag.TBODY);
        Iterator<String> iterator2 = this.usingPackageToUsedClasses.keySet().iterator();
        int n = 0;
        while (iterator2.hasNext()) {
            PackageDoc packageDoc = this.configuration.root.packageNamed(iterator2.next());
            HtmlTree htmlTree3 = new HtmlTree(HtmlTag.TR);
            if (n % 2 == 0) {
                htmlTree3.addStyle(HtmlStyle.altColor);
            } else {
                htmlTree3.addStyle(HtmlStyle.rowColor);
            }
            this.addPackageUse(packageDoc, htmlTree3);
            ((Content)htmlTree2).addContent(htmlTree3);
            ++n;
        }
        ((Content)htmlTree).addContent(htmlTree2);
        HtmlTree htmlTree4 = HtmlTree.LI(HtmlStyle.blockList, htmlTree);
        content.addContent(htmlTree4);
    }

    protected void addClassList(Content content) throws IOException {
        String[] stringArray = new String[]{this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Class"), this.configuration.getText("doclet.Description"))};
        for (String string : this.usingPackageToUsedClasses.keySet()) {
            PackageDoc packageDoc = this.configuration.root.packageNamed(string);
            HtmlTree htmlTree = new HtmlTree(HtmlTag.LI);
            htmlTree.addStyle(HtmlStyle.blockList);
            if (packageDoc != null) {
                htmlTree.addContent(this.getMarkerAnchor(packageDoc.name()));
            }
            String string2 = this.configuration.getText("doclet.Use_Table_Summary", this.configuration.getText("doclet.classes"));
            HtmlTree htmlTree2 = HtmlTree.TABLE(HtmlStyle.useSummary, 0, 3, 0, string2, this.getTableCaption(this.configuration.getResource("doclet.ClassUse_Classes.in.0.used.by.1", this.getPackageLink(this.pkgdoc, Util.getPackageName(this.pkgdoc)), this.getPackageLink(packageDoc, Util.getPackageName(packageDoc)))));
            ((Content)htmlTree2).addContent(this.getSummaryTableHeader(stringArray, "col"));
            HtmlTree htmlTree3 = new HtmlTree(HtmlTag.TBODY);
            Iterator iterator2 = ((Set)this.usingPackageToUsedClasses.get(string)).iterator();
            int n = 0;
            while (iterator2.hasNext()) {
                HtmlTree htmlTree4 = new HtmlTree(HtmlTag.TR);
                if (n % 2 == 0) {
                    htmlTree4.addStyle(HtmlStyle.altColor);
                } else {
                    htmlTree4.addStyle(HtmlStyle.rowColor);
                }
                this.addClassRow((ClassDoc)iterator2.next(), string, htmlTree4);
                ((Content)htmlTree3).addContent(htmlTree4);
                ++n;
            }
            ((Content)htmlTree2).addContent(htmlTree3);
            htmlTree.addContent(htmlTree2);
            content.addContent(htmlTree);
        }
    }

    protected void addClassRow(ClassDoc classDoc, String string, Content content) {
        DocPath docPath = this.pathString(classDoc, DocPaths.CLASS_USE.resolve(DocPath.forName(classDoc)));
        HtmlTree htmlTree = HtmlTree.TD(HtmlStyle.colOne, this.getHyperLink(docPath.fragment(string), (Content)new StringContent(classDoc.name())));
        this.addIndexComment(classDoc, htmlTree);
        content.addContent(htmlTree);
    }

    protected void addPackageUse(PackageDoc packageDoc, Content content) throws IOException {
        HtmlTree htmlTree = HtmlTree.TD(HtmlStyle.colFirst, this.getHyperLink(Util.getPackageName(packageDoc), (Content)new StringContent(Util.getPackageName(packageDoc))));
        content.addContent(htmlTree);
        HtmlTree htmlTree2 = new HtmlTree(HtmlTag.TD);
        htmlTree2.addStyle(HtmlStyle.colLast);
        if (packageDoc != null && packageDoc.name().length() != 0) {
            this.addSummaryComment(packageDoc, htmlTree2);
        } else {
            htmlTree2.addContent(this.getSpace());
        }
        content.addContent(htmlTree2);
    }

    protected Content getPackageUseHeader() {
        String string = this.configuration.getText("doclet.Package");
        String string2 = this.pkgdoc.name();
        String string3 = this.configuration.getText("doclet.Window_ClassUse_Header", string, string2);
        HtmlTree htmlTree = this.getBody(true, this.getWindowTitle(string3));
        this.addTop(htmlTree);
        this.addNavLinks(true, htmlTree);
        ContentBuilder contentBuilder = new ContentBuilder();
        contentBuilder.addContent(this.getResource("doclet.ClassUse_Title", string));
        contentBuilder.addContent(new HtmlTree(HtmlTag.BR));
        contentBuilder.addContent(string2);
        HtmlTree htmlTree2 = HtmlTree.HEADING(HtmlConstants.TITLE_HEADING, true, HtmlStyle.title, contentBuilder);
        HtmlTree htmlTree3 = HtmlTree.DIV(HtmlStyle.header, htmlTree2);
        ((Content)htmlTree).addContent(htmlTree3);
        return htmlTree;
    }

    @Override
    protected Content getNavLinkPackage() {
        Content content = this.getHyperLink(DocPaths.PACKAGE_SUMMARY, this.packageLabel);
        HtmlTree htmlTree = HtmlTree.LI(content);
        return htmlTree;
    }

    @Override
    protected Content getNavLinkClassUse() {
        HtmlTree htmlTree = HtmlTree.LI(HtmlStyle.navBarCell1Rev, this.useLabel);
        return htmlTree;
    }

    @Override
    protected Content getNavLinkTree() {
        Content content = this.getHyperLink(DocPaths.PACKAGE_TREE, this.treeLabel);
        HtmlTree htmlTree = HtmlTree.LI(content);
        return htmlTree;
    }
}

