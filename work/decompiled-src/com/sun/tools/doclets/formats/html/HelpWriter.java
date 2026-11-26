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
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import com.sun.tools.doclets.internal.toolkit.util.DocPaths;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import java.io.IOException;

public class HelpWriter
extends HtmlDocletWriter {
    public HelpWriter(ConfigurationImpl configurationImpl, DocPath docPath) throws IOException {
        super(configurationImpl, docPath);
    }

    public static void generate(ConfigurationImpl configurationImpl) {
        DocPath docPath = DocPath.empty;
        try {
            docPath = DocPaths.HELP_DOC;
            HelpWriter helpWriter = new HelpWriter(configurationImpl, docPath);
            helpWriter.generateHelpFile();
            helpWriter.close();
        } catch (IOException iOException) {
            configurationImpl.standardmessage.error("doclet.exception_encountered", iOException.toString(), docPath);
            throw new DocletAbortException(iOException);
        }
    }

    protected void generateHelpFile() throws IOException {
        String string = this.configuration.getText("doclet.Window_Help_title");
        HtmlTree htmlTree = this.getBody(true, this.getWindowTitle(string));
        this.addTop(htmlTree);
        this.addNavLinks(true, htmlTree);
        this.addHelpFileContents(htmlTree);
        this.addNavLinks(false, htmlTree);
        this.addBottom(htmlTree);
        this.printHtmlDocument(null, true, htmlTree);
    }

    protected void addHelpFileContents(Content content) {
        HtmlTree htmlTree;
        Content content2;
        Content content3;
        HtmlTree htmlTree2;
        Content content4;
        HtmlTree htmlTree3;
        Content content5;
        HtmlTree htmlTree4;
        HtmlTree htmlTree5;
        HtmlTree htmlTree6 = HtmlTree.HEADING(HtmlConstants.TITLE_HEADING, false, HtmlStyle.title, this.getResource("doclet.Help_line_1"));
        HtmlTree htmlTree7 = HtmlTree.DIV(HtmlStyle.header, htmlTree6);
        HtmlTree htmlTree8 = HtmlTree.DIV(HtmlStyle.subTitle, this.getResource("doclet.Help_line_2"));
        ((Content)htmlTree7).addContent(htmlTree8);
        content.addContent(htmlTree7);
        HtmlTree htmlTree9 = new HtmlTree(HtmlTag.UL);
        htmlTree9.addStyle(HtmlStyle.blockList);
        if (this.configuration.createoverview) {
            htmlTree5 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Overview"));
            htmlTree4 = HtmlTree.LI(HtmlStyle.blockList, htmlTree5);
            content5 = this.getResource("doclet.Help_line_3", this.getHyperLink(DocPaths.OVERVIEW_SUMMARY, this.configuration.getText("doclet.Overview")));
            htmlTree3 = HtmlTree.P(content5);
            ((Content)htmlTree4).addContent(htmlTree3);
            htmlTree9.addContent(htmlTree4);
        }
        htmlTree5 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Package"));
        htmlTree4 = HtmlTree.LI(HtmlStyle.blockList, htmlTree5);
        content5 = this.getResource("doclet.Help_line_4");
        htmlTree3 = HtmlTree.P(content5);
        ((Content)htmlTree4).addContent(htmlTree3);
        HtmlTree htmlTree10 = new HtmlTree(HtmlTag.UL);
        htmlTree10.addContent(HtmlTree.LI(this.getResource("doclet.Interfaces_Italic")));
        htmlTree10.addContent(HtmlTree.LI(this.getResource("doclet.Classes")));
        htmlTree10.addContent(HtmlTree.LI(this.getResource("doclet.Enums")));
        htmlTree10.addContent(HtmlTree.LI(this.getResource("doclet.Exceptions")));
        htmlTree10.addContent(HtmlTree.LI(this.getResource("doclet.Errors")));
        htmlTree10.addContent(HtmlTree.LI(this.getResource("doclet.AnnotationTypes")));
        ((Content)htmlTree4).addContent(htmlTree10);
        htmlTree9.addContent(htmlTree4);
        HtmlTree htmlTree11 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Help_line_5"));
        HtmlTree htmlTree12 = HtmlTree.LI(HtmlStyle.blockList, htmlTree11);
        Content content6 = this.getResource("doclet.Help_line_6");
        HtmlTree htmlTree13 = HtmlTree.P(content6);
        ((Content)htmlTree12).addContent(htmlTree13);
        HtmlTree htmlTree14 = new HtmlTree(HtmlTag.UL);
        htmlTree14.addContent(HtmlTree.LI(this.getResource("doclet.Help_line_7")));
        htmlTree14.addContent(HtmlTree.LI(this.getResource("doclet.Help_line_8")));
        htmlTree14.addContent(HtmlTree.LI(this.getResource("doclet.Help_line_9")));
        htmlTree14.addContent(HtmlTree.LI(this.getResource("doclet.Help_line_10")));
        htmlTree14.addContent(HtmlTree.LI(this.getResource("doclet.Help_line_11")));
        htmlTree14.addContent(HtmlTree.LI(this.getResource("doclet.Help_line_12")));
        ((Content)htmlTree12).addContent(htmlTree14);
        HtmlTree htmlTree15 = new HtmlTree(HtmlTag.UL);
        htmlTree15.addContent(HtmlTree.LI(this.getResource("doclet.Nested_Class_Summary")));
        htmlTree15.addContent(HtmlTree.LI(this.getResource("doclet.Field_Summary")));
        htmlTree15.addContent(HtmlTree.LI(this.getResource("doclet.Constructor_Summary")));
        htmlTree15.addContent(HtmlTree.LI(this.getResource("doclet.Method_Summary")));
        ((Content)htmlTree12).addContent(htmlTree15);
        HtmlTree htmlTree16 = new HtmlTree(HtmlTag.UL);
        htmlTree16.addContent(HtmlTree.LI(this.getResource("doclet.Field_Detail")));
        htmlTree16.addContent(HtmlTree.LI(this.getResource("doclet.Constructor_Detail")));
        htmlTree16.addContent(HtmlTree.LI(this.getResource("doclet.Method_Detail")));
        ((Content)htmlTree12).addContent(htmlTree16);
        Content content7 = this.getResource("doclet.Help_line_13");
        HtmlTree htmlTree17 = HtmlTree.P(content7);
        ((Content)htmlTree12).addContent(htmlTree17);
        htmlTree9.addContent(htmlTree12);
        HtmlTree htmlTree18 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.AnnotationType"));
        HtmlTree htmlTree19 = HtmlTree.LI(HtmlStyle.blockList, htmlTree18);
        Content content8 = this.getResource("doclet.Help_annotation_type_line_1");
        HtmlTree htmlTree20 = HtmlTree.P(content8);
        ((Content)htmlTree19).addContent(htmlTree20);
        HtmlTree htmlTree21 = new HtmlTree(HtmlTag.UL);
        htmlTree21.addContent(HtmlTree.LI(this.getResource("doclet.Help_annotation_type_line_2")));
        htmlTree21.addContent(HtmlTree.LI(this.getResource("doclet.Help_annotation_type_line_3")));
        htmlTree21.addContent(HtmlTree.LI(this.getResource("doclet.Annotation_Type_Required_Member_Summary")));
        htmlTree21.addContent(HtmlTree.LI(this.getResource("doclet.Annotation_Type_Optional_Member_Summary")));
        htmlTree21.addContent(HtmlTree.LI(this.getResource("doclet.Annotation_Type_Member_Detail")));
        ((Content)htmlTree19).addContent(htmlTree21);
        htmlTree9.addContent(htmlTree19);
        HtmlTree htmlTree22 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Enum"));
        HtmlTree htmlTree23 = HtmlTree.LI(HtmlStyle.blockList, htmlTree22);
        Content content9 = this.getResource("doclet.Help_enum_line_1");
        HtmlTree htmlTree24 = HtmlTree.P(content9);
        ((Content)htmlTree23).addContent(htmlTree24);
        HtmlTree htmlTree25 = new HtmlTree(HtmlTag.UL);
        htmlTree25.addContent(HtmlTree.LI(this.getResource("doclet.Help_enum_line_2")));
        htmlTree25.addContent(HtmlTree.LI(this.getResource("doclet.Help_enum_line_3")));
        htmlTree25.addContent(HtmlTree.LI(this.getResource("doclet.Enum_Constant_Summary")));
        htmlTree25.addContent(HtmlTree.LI(this.getResource("doclet.Enum_Constant_Detail")));
        ((Content)htmlTree23).addContent(htmlTree25);
        htmlTree9.addContent(htmlTree23);
        if (this.configuration.classuse) {
            content4 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Help_line_14"));
            htmlTree2 = HtmlTree.LI(HtmlStyle.blockList, content4);
            content3 = this.getResource("doclet.Help_line_15");
            content2 = HtmlTree.P(content3);
            ((Content)htmlTree2).addContent(content2);
            htmlTree9.addContent(htmlTree2);
        }
        if (this.configuration.createtree) {
            content4 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Help_line_16"));
            htmlTree2 = HtmlTree.LI(HtmlStyle.blockList, content4);
            content3 = this.getResource("doclet.Help_line_17_with_tree_link", this.getHyperLink(DocPaths.OVERVIEW_TREE, this.configuration.getText("doclet.Class_Hierarchy")), HtmlTree.CODE(new StringContent("java.lang.Object")));
            content2 = HtmlTree.P(content3);
            ((Content)htmlTree2).addContent(content2);
            htmlTree = new HtmlTree(HtmlTag.UL);
            htmlTree.addContent(HtmlTree.LI(this.getResource("doclet.Help_line_18")));
            htmlTree.addContent(HtmlTree.LI(this.getResource("doclet.Help_line_19")));
            ((Content)htmlTree2).addContent(htmlTree);
            htmlTree9.addContent(htmlTree2);
        }
        if (!this.configuration.nodeprecatedlist && !this.configuration.nodeprecated) {
            content4 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Deprecated_API"));
            htmlTree2 = HtmlTree.LI(HtmlStyle.blockList, content4);
            content3 = this.getResource("doclet.Help_line_20_with_deprecated_api_link", this.getHyperLink(DocPaths.DEPRECATED_LIST, this.configuration.getText("doclet.Deprecated_API")));
            content2 = HtmlTree.P(content3);
            ((Content)htmlTree2).addContent(content2);
            htmlTree9.addContent(htmlTree2);
        }
        if (this.configuration.createindex) {
            content4 = this.configuration.splitindex ? this.getHyperLink(DocPaths.INDEX_FILES.resolve(DocPaths.indexN(1)), this.configuration.getText("doclet.Index")) : this.getHyperLink(DocPaths.INDEX_ALL, this.configuration.getText("doclet.Index"));
            htmlTree2 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Help_line_21"));
            content3 = HtmlTree.LI(HtmlStyle.blockList, htmlTree2);
            content2 = this.getResource("doclet.Help_line_22", content4);
            htmlTree = HtmlTree.P(content2);
            content3.addContent(htmlTree);
            htmlTree9.addContent(content3);
        }
        content4 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Help_line_23"));
        htmlTree2 = HtmlTree.LI(HtmlStyle.blockList, content4);
        content3 = this.getResource("doclet.Help_line_24");
        content2 = HtmlTree.P(content3);
        ((Content)htmlTree2).addContent(content2);
        htmlTree9.addContent(htmlTree2);
        htmlTree = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Help_line_25"));
        HtmlTree htmlTree26 = HtmlTree.LI(HtmlStyle.blockList, htmlTree);
        Content content10 = this.getResource("doclet.Help_line_26");
        HtmlTree htmlTree27 = HtmlTree.P(content10);
        ((Content)htmlTree26).addContent(htmlTree27);
        htmlTree9.addContent(htmlTree26);
        HtmlTree htmlTree28 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.All_Classes"));
        HtmlTree htmlTree29 = HtmlTree.LI(HtmlStyle.blockList, htmlTree28);
        Content content11 = this.getResource("doclet.Help_line_27", this.getHyperLink(DocPaths.ALLCLASSES_NOFRAME, this.configuration.getText("doclet.All_Classes")));
        HtmlTree htmlTree30 = HtmlTree.P(content11);
        ((Content)htmlTree29).addContent(htmlTree30);
        htmlTree9.addContent(htmlTree29);
        HtmlTree htmlTree31 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Serialized_Form"));
        HtmlTree htmlTree32 = HtmlTree.LI(HtmlStyle.blockList, htmlTree31);
        Content content12 = this.getResource("doclet.Help_line_28");
        HtmlTree htmlTree33 = HtmlTree.P(content12);
        ((Content)htmlTree32).addContent(htmlTree33);
        htmlTree9.addContent(htmlTree32);
        HtmlTree htmlTree34 = HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, this.getResource("doclet.Constants_Summary"));
        HtmlTree htmlTree35 = HtmlTree.LI(HtmlStyle.blockList, htmlTree34);
        Content content13 = this.getResource("doclet.Help_line_29", this.getHyperLink(DocPaths.CONSTANT_VALUES, this.configuration.getText("doclet.Constants_Summary")));
        HtmlTree htmlTree36 = HtmlTree.P(content13);
        ((Content)htmlTree35).addContent(htmlTree36);
        htmlTree9.addContent(htmlTree35);
        HtmlTree htmlTree37 = HtmlTree.DIV(HtmlStyle.contentContainer, htmlTree9);
        HtmlTree htmlTree38 = HtmlTree.SPAN(HtmlStyle.emphasizedPhrase, this.getResource("doclet.Help_line_30"));
        ((Content)htmlTree37).addContent(htmlTree38);
        content.addContent(htmlTree37);
    }

    @Override
    protected Content getNavLinkHelp() {
        HtmlTree htmlTree = HtmlTree.LI(HtmlStyle.navBarCell1Rev, this.helpLabel);
        return htmlTree;
    }
}

