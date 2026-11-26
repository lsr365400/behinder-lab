/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.PackageDoc;
import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.HtmlDocletWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.RawHtml;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import java.io.IOException;
import java.util.Arrays;

public abstract class AbstractPackageIndexWriter
extends HtmlDocletWriter {
    protected PackageDoc[] packages;

    public AbstractPackageIndexWriter(ConfigurationImpl configurationImpl, DocPath docPath) throws IOException {
        super(configurationImpl, docPath);
        this.packages = configurationImpl.packages;
    }

    protected abstract void addNavigationBarHeader(Content var1);

    protected abstract void addNavigationBarFooter(Content var1);

    protected abstract void addOverviewHeader(Content var1);

    protected abstract void addPackagesList(PackageDoc[] var1, String var2, String var3, Content var4);

    protected void buildPackageIndexFile(String string, boolean bl) throws IOException {
        String string2 = this.configuration.getText(string);
        HtmlTree htmlTree = this.getBody(bl, this.getWindowTitle(string2));
        this.addNavigationBarHeader(htmlTree);
        this.addOverviewHeader(htmlTree);
        this.addIndex(htmlTree);
        this.addOverview(htmlTree);
        this.addNavigationBarFooter(htmlTree);
        this.printHtmlDocument(this.configuration.metakeywords.getOverviewMetaKeywords(string, this.configuration.doctitle), bl, htmlTree);
    }

    protected void addOverview(Content content) throws IOException {
    }

    protected void addIndex(Content content) {
        this.addIndexContents(this.packages, "doclet.Package_Summary", this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Package_Summary"), this.configuration.getText("doclet.packages")), content);
    }

    protected void addIndexContents(PackageDoc[] packageDocArray, String string, String string2, Content content) {
        if (packageDocArray.length > 0) {
            Arrays.sort(packageDocArray);
            HtmlTree htmlTree = new HtmlTree(HtmlTag.DIV);
            htmlTree.addStyle(HtmlStyle.indexHeader);
            this.addAllClassesLink(htmlTree);
            if (this.configuration.showProfiles) {
                this.addAllProfilesLink(htmlTree);
            }
            content.addContent(htmlTree);
            if (this.configuration.showProfiles && this.configuration.profilePackages.size() > 0) {
                Content content2 = this.configuration.getResource("doclet.Profiles");
                this.addProfilesList(content2, content);
            }
            this.addPackagesList(packageDocArray, string, string2, content);
        }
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

    protected void addAllProfilesLink(Content content) {
    }

    protected void addProfilesList(Content content, Content content2) {
    }
}

