/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.HtmlDocletWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import com.sun.tools.doclets.internal.toolkit.util.DocPaths;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import java.io.IOException;

public class FrameOutputWriter
extends HtmlDocletWriter {
    int noOfPackages;
    private final String SCROLL_YES = "yes";

    public FrameOutputWriter(ConfigurationImpl configurationImpl, DocPath docPath) throws IOException {
        super(configurationImpl, docPath);
        this.noOfPackages = configurationImpl.packages.length;
    }

    public static void generate(ConfigurationImpl configurationImpl) {
        DocPath docPath = DocPath.empty;
        try {
            docPath = DocPaths.INDEX;
            FrameOutputWriter frameOutputWriter = new FrameOutputWriter(configurationImpl, docPath);
            frameOutputWriter.generateFrameFile();
            frameOutputWriter.close();
        } catch (IOException iOException) {
            configurationImpl.standardmessage.error("doclet.exception_encountered", iOException.toString(), docPath);
            throw new DocletAbortException(iOException);
        }
    }

    protected void generateFrameFile() throws IOException {
        Content content = this.getFrameDetails();
        if (this.configuration.windowtitle.length() > 0) {
            this.printFramesetDocument(this.configuration.windowtitle, this.configuration.notimestamp, content);
        } else {
            this.printFramesetDocument(this.configuration.getText("doclet.Generated_Docs_Untitled"), this.configuration.notimestamp, content);
        }
    }

    protected void addFrameWarning(Content content) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.NOFRAMES);
        HtmlTree htmlTree2 = HtmlTree.NOSCRIPT(HtmlTree.DIV(this.getResource("doclet.No_Script_Message")));
        ((Content)htmlTree).addContent(htmlTree2);
        HtmlTree htmlTree3 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Frame_Alert"));
        ((Content)htmlTree).addContent(htmlTree3);
        HtmlTree htmlTree4 = HtmlTree.P(this.getResource("doclet.Frame_Warning_Message", this.getHyperLink(this.configuration.topFile, this.configuration.getText("doclet.Non_Frame_Version"))));
        ((Content)htmlTree).addContent(htmlTree4);
        content.addContent(htmlTree);
    }

    protected Content getFrameDetails() {
        HtmlTree htmlTree = HtmlTree.FRAMESET("20%,80%", null, "Documentation frame", "top.loadFrames()");
        if (this.noOfPackages <= 1) {
            this.addAllClassesFrameTag(htmlTree);
        } else if (this.noOfPackages > 1) {
            HtmlTree htmlTree2 = HtmlTree.FRAMESET(null, "30%,70%", "Left frames", "top.loadFrames()");
            this.addAllPackagesFrameTag(htmlTree2);
            this.addAllClassesFrameTag(htmlTree2);
            htmlTree.addContent(htmlTree2);
        }
        this.addClassFrameTag(htmlTree);
        this.addFrameWarning(htmlTree);
        return htmlTree;
    }

    private void addAllPackagesFrameTag(Content content) {
        HtmlTree htmlTree = HtmlTree.FRAME(DocPaths.OVERVIEW_FRAME.getPath(), "packageListFrame", this.configuration.getText("doclet.All_Packages"));
        content.addContent(htmlTree);
    }

    private void addAllClassesFrameTag(Content content) {
        HtmlTree htmlTree = HtmlTree.FRAME(DocPaths.ALLCLASSES_FRAME.getPath(), "packageFrame", this.configuration.getText("doclet.All_classes_and_interfaces"));
        content.addContent(htmlTree);
    }

    private void addClassFrameTag(Content content) {
        HtmlTree htmlTree = HtmlTree.FRAME(this.configuration.topFile.getPath(), "classFrame", this.configuration.getText("doclet.Package_class_and_interface_descriptions"), "yes");
        content.addContent(htmlTree);
    }
}

