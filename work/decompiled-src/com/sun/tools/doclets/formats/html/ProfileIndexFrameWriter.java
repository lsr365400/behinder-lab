/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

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
import com.sun.tools.javac.jvm.Profile;
import com.sun.tools.javac.sym.Profiles;
import java.io.IOException;

public class ProfileIndexFrameWriter
extends AbstractProfileIndexWriter {
    public ProfileIndexFrameWriter(ConfigurationImpl configurationImpl, DocPath docPath) throws IOException {
        super(configurationImpl, docPath);
    }

    public static void generate(ConfigurationImpl configurationImpl) {
        DocPath docPath = DocPaths.PROFILE_OVERVIEW_FRAME;
        try {
            ProfileIndexFrameWriter profileIndexFrameWriter = new ProfileIndexFrameWriter(configurationImpl, docPath);
            profileIndexFrameWriter.buildProfileIndexFile("doclet.Window_Overview", false);
            profileIndexFrameWriter.close();
        } catch (IOException iOException) {
            configurationImpl.standardmessage.error("doclet.exception_encountered", iOException.toString(), docPath);
            throw new DocletAbortException(iOException);
        }
    }

    @Override
    protected void addProfilesList(Profiles profiles, String string, String string2, Content content) {
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.PROFILE_HEADING, true, this.profilesLabel);
        HtmlTree htmlTree2 = HtmlTree.DIV(HtmlStyle.indexContainer, htmlTree);
        HtmlTree htmlTree3 = new HtmlTree(HtmlTag.UL);
        htmlTree3.setTitle(this.profilesLabel);
        for (int i = 1; i < profiles.getProfileCount(); ++i) {
            String string3 = Profile.lookup((int)i).name;
            if (!this.configuration.shouldDocumentProfile(string3)) continue;
            htmlTree3.addContent(this.getProfile(string3));
        }
        ((Content)htmlTree2).addContent(htmlTree3);
        content.addContent(htmlTree2);
    }

    protected Content getProfile(String string) {
        StringContent stringContent = new StringContent(string);
        Content content = this.getHyperLink(DocPaths.profileFrame(string), (Content)stringContent, "", "packageListFrame");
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
    protected void addNavigationBarFooter(Content content) {
        HtmlTree htmlTree = HtmlTree.P(this.getSpace());
        content.addContent(htmlTree);
    }

    @Override
    protected void addProfilePackagesList(Profiles profiles, String string, String string2, Content content, String string3) {
    }
}

