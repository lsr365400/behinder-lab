/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.PackageDoc;
import com.sun.tools.doclets.formats.html.AbstractProfileIndexWriter;
import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.RawHtml;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import com.sun.tools.doclets.internal.toolkit.util.DocPaths;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import com.sun.tools.doclets.internal.toolkit.util.Util;
import com.sun.tools.javac.sym.Profiles;
import java.io.IOException;

public class ProfilePackageIndexFrameWriter
extends AbstractProfileIndexWriter {
    public ProfilePackageIndexFrameWriter(ConfigurationImpl configurationImpl, DocPath docPath) throws IOException {
        super(configurationImpl, docPath);
    }

    public static void generate(ConfigurationImpl configurationImpl, String string) {
        DocPath docPath = DocPaths.profileFrame(string);
        try {
            ProfilePackageIndexFrameWriter profilePackageIndexFrameWriter = new ProfilePackageIndexFrameWriter(configurationImpl, docPath);
            profilePackageIndexFrameWriter.buildProfilePackagesIndexFile("doclet.Window_Overview", false, string);
            profilePackageIndexFrameWriter.close();
        } catch (IOException iOException) {
            configurationImpl.standardmessage.error("doclet.exception_encountered", iOException.toString(), docPath);
            throw new DocletAbortException(iOException);
        }
    }

    @Override
    protected void addProfilePackagesList(Profiles profiles, String string, String string2, Content content, String string3) {
        StringContent stringContent = new StringContent(string3);
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.PACKAGE_HEADING, true, this.getTargetProfileLink("classFrame", stringContent, string3));
        ((Content)htmlTree).addContent(this.getSpace());
        ((Content)htmlTree).addContent(this.packagesLabel);
        HtmlTree htmlTree2 = HtmlTree.DIV(HtmlStyle.indexContainer, htmlTree);
        HtmlTree htmlTree3 = new HtmlTree(HtmlTag.UL);
        htmlTree3.setTitle(this.packagesLabel);
        PackageDoc[] packageDocArray = (PackageDoc[])this.configuration.profilePackages.get(string3);
        for (int i = 0; i < packageDocArray.length; ++i) {
            if (this.configuration.nodeprecated && Util.isDeprecated(packageDocArray[i])) continue;
            htmlTree3.addContent(this.getPackage(packageDocArray[i], string3));
        }
        ((Content)htmlTree2).addContent(htmlTree3);
        content.addContent(htmlTree2);
    }

    protected Content getPackage(PackageDoc packageDoc, String string) {
        Content content;
        if (packageDoc.name().length() > 0) {
            Content content2 = this.getPackageLabel(packageDoc.name());
            content = this.getHyperLink(this.pathString(packageDoc, DocPaths.profilePackageFrame(string)), content2, "", "packageFrame");
        } else {
            StringContent stringContent = new StringContent("<unnamed package>");
            content = this.getHyperLink(DocPaths.PACKAGE_FRAME, (Content)stringContent, "", "packageFrame");
        }
        HtmlTree htmlTree = HtmlTree.LI(content);
        return htmlTree;
    }

    @Override
    protected void addNavigationBarHeader(Content content) {
        RawHtml rawHtml = this.configuration.packagesheader.length() > 0 ? new RawHtml(this.replaceDocRootDir(this.configuration.packagesheader)) : new RawHtml(this.replaceDocRootDir(this.configuration.header));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.TITLE_HEADING, true, HtmlStyle.bar, rawHtml);
        content.addContent(htmlTree);
    }

    @Override
    protected void addOverviewHeader(Content content) {
    }

    @Override
    protected void addProfilesList(Profiles profiles, String string, String string2, Content content) {
    }

    @Override
    protected void addAllClassesLink(Content content) {
        Content content2 = this.getHyperLink(DocPaths.ALLCLASSES_FRAME, this.allclassesLabel, "", "packageFrame");
        HtmlTree htmlTree = HtmlTree.SPAN(content2);
        content.addContent(htmlTree);
    }

    @Override
    protected void addAllPackagesLink(Content content) {
        Content content2 = this.getHyperLink(DocPaths.OVERVIEW_FRAME, this.allpackagesLabel, "", "packageListFrame");
        HtmlTree htmlTree = HtmlTree.SPAN(content2);
        content.addContent(htmlTree);
    }

    @Override
    protected void addAllProfilesLink(Content content) {
        Content content2 = this.getHyperLink(DocPaths.PROFILE_OVERVIEW_FRAME, this.allprofilesLabel, "", "packageListFrame");
        HtmlTree htmlTree = HtmlTree.SPAN(content2);
        content.addContent(htmlTree);
    }

    @Override
    protected void addNavigationBarFooter(Content content) {
        HtmlTree htmlTree = HtmlTree.P(this.getSpace());
        content.addContent(htmlTree);
    }
}

