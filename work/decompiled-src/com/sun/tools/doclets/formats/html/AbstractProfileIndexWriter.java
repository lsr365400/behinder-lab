/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.HtmlDocletWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.RawHtml;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import com.sun.tools.javac.sym.Profiles;
import java.io.IOException;

public abstract class AbstractProfileIndexWriter
extends HtmlDocletWriter {
    protected Profiles profiles;

    public AbstractProfileIndexWriter(ConfigurationImpl configurationImpl, DocPath docPath) throws IOException {
        super(configurationImpl, docPath);
        this.profiles = configurationImpl.profiles;
    }

    protected abstract void addNavigationBarHeader(Content var1);

    protected abstract void addNavigationBarFooter(Content var1);

    protected abstract void addOverviewHeader(Content var1);

    protected abstract void addProfilesList(Profiles var1, String var2, String var3, Content var4);

    protected abstract void addProfilePackagesList(Profiles var1, String var2, String var3, Content var4, String var5);

    protected void buildProfileIndexFile(String string, boolean bl) throws IOException {
        String string2 = this.configuration.getText(string);
        HtmlTree htmlTree = this.getBody(bl, this.getWindowTitle(string2));
        this.addNavigationBarHeader(htmlTree);
        this.addOverviewHeader(htmlTree);
        this.addIndex(htmlTree);
        this.addOverview(htmlTree);
        this.addNavigationBarFooter(htmlTree);
        this.printHtmlDocument(this.configuration.metakeywords.getOverviewMetaKeywords(string, this.configuration.doctitle), bl, htmlTree);
    }

    protected void buildProfilePackagesIndexFile(String string, boolean bl, String string2) throws IOException {
        String string3 = this.configuration.getText(string);
        HtmlTree htmlTree = this.getBody(bl, this.getWindowTitle(string3));
        this.addNavigationBarHeader(htmlTree);
        this.addOverviewHeader(htmlTree);
        this.addProfilePackagesIndex(htmlTree, string2);
        this.addOverview(htmlTree);
        this.addNavigationBarFooter(htmlTree);
        this.printHtmlDocument(this.configuration.metakeywords.getOverviewMetaKeywords(string, this.configuration.doctitle), bl, htmlTree);
    }

    protected void addOverview(Content content) throws IOException {
    }

    protected void addIndex(Content content) {
        this.addIndexContents(this.profiles, "doclet.Profile_Summary", this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Profile_Summary"), this.configuration.getText("doclet.profiles")), content);
    }

    protected void addProfilePackagesIndex(Content content, String string) {
        this.addProfilePackagesIndexContents(this.profiles, "doclet.Profile_Summary", this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Profile_Summary"), this.configuration.getText("doclet.profiles")), content, string);
    }

    protected void addIndexContents(Profiles profiles, String string, String string2, Content content) {
        if (profiles.getProfileCount() > 0) {
            HtmlTree htmlTree = new HtmlTree(HtmlTag.DIV);
            htmlTree.addStyle(HtmlStyle.indexHeader);
            this.addAllClassesLink(htmlTree);
            this.addAllPackagesLink(htmlTree);
            content.addContent(htmlTree);
            this.addProfilesList(profiles, string, string2, content);
        }
    }

    protected void addProfilePackagesIndexContents(Profiles profiles, String string, String string2, Content content, String string3) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.DIV);
        htmlTree.addStyle(HtmlStyle.indexHeader);
        this.addAllClassesLink(htmlTree);
        this.addAllPackagesLink(htmlTree);
        this.addAllProfilesLink(htmlTree);
        content.addContent(htmlTree);
        this.addProfilePackagesList(profiles, string, string2, content, string3);
    }

    protected void addConfigurationTitle(Content content) {
        if (this.configuration.doctitle.length() > 0) {
            RawHtml rawHtml = new RawHtml(this.configuration.doctitle);
            HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.TITLE_HEADING, HtmlStyle.title, (Content)rawHtml);
            HtmlTree htmlTree2 = HtmlTree.DIV(HtmlStyle.header, htmlTree);
            content.addContent(htmlTree2);
        }
    }

    @Override
    protected Content getNavLinkContents() {
        HtmlTree htmlTree = HtmlTree.LI(HtmlStyle.navBarCell1Rev, this.overviewLabel);
        return htmlTree;
    }

    protected void addAllClassesLink(Content content) {
    }

    protected void addAllPackagesLink(Content content) {
    }

    protected void addAllProfilesLink(Content content) {
    }
}

