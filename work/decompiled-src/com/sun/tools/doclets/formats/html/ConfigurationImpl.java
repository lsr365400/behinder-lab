/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.DocErrorReporter;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.RootDoc;
import com.sun.javadoc.SourcePosition;
import com.sun.tools.doclets.formats.html.WriterFactoryImpl;
import com.sun.tools.doclets.formats.html.markup.ContentBuilder;
import com.sun.tools.doclets.internal.toolkit.Configuration;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.WriterFactory;
import com.sun.tools.doclets.internal.toolkit.util.DocFile;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import com.sun.tools.doclets.internal.toolkit.util.DocPaths;
import com.sun.tools.doclets.internal.toolkit.util.FatalError;
import com.sun.tools.doclets.internal.toolkit.util.MessageRetriever;
import com.sun.tools.doclint.DocLint;
import com.sun.tools.javac.file.JavacFileManager;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.StringUtils;
import com.sun.tools.javadoc.JavaScriptScanner;
import com.sun.tools.javadoc.RootDocImpl;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Set;
import javax.tools.JavaFileManager;

public class ConfigurationImpl
extends Configuration {
    public static final String BUILD_DATE = System.getProperty("java.version");
    public String header = "";
    public String packagesheader = "";
    public String footer = "";
    public String doctitle = "";
    public String windowtitle = "";
    public String top = "";
    public String bottom = "";
    public String helpfile = "";
    public String stylesheetfile = "";
    public String docrootparent = "";
    public boolean nohelp = false;
    public boolean splitindex = false;
    public boolean createindex = true;
    public boolean classuse = false;
    public boolean createtree = true;
    public boolean nodeprecatedlist = false;
    public boolean nonavbar = false;
    private boolean nooverview = false;
    public boolean overview = false;
    public boolean createoverview = false;
    public Set<String> doclintOpts = new LinkedHashSet<String>();
    private boolean allowScriptInComments;
    public final MessageRetriever standardmessage;
    public DocPath topFile = DocPath.empty;
    public ClassDoc currentcd = null;
    private final String versionRBName = "com.sun.tools.javadoc.resources.version";
    private ResourceBundle versionRB;
    private JavaFileManager fileManager;

    public ConfigurationImpl() {
        this.standardmessage = new MessageRetriever(this, "com.sun.tools.doclets.formats.html.resources.standard");
    }

    @Override
    public String getDocletSpecificBuildDate() {
        if (this.versionRB == null) {
            try {
                this.versionRB = ResourceBundle.getBundle("com.sun.tools.javadoc.resources.version");
            } catch (MissingResourceException missingResourceException) {
                return BUILD_DATE;
            }
        }
        try {
            return this.versionRB.getString("release");
        } catch (MissingResourceException missingResourceException) {
            return BUILD_DATE;
        }
    }

    @Override
    public void setSpecificDocletOptions(String[][] stringArray) {
        ClassDoc[] classDocArray;
        Object object;
        for (int i = 0; i < stringArray.length; ++i) {
            object = stringArray[i];
            classDocArray = StringUtils.toLowerCase(object[0]);
            if (classDocArray.equals("-footer")) {
                this.footer = object[1];
                continue;
            }
            if (classDocArray.equals("-header")) {
                this.header = object[1];
                continue;
            }
            if (classDocArray.equals("-packagesheader")) {
                this.packagesheader = object[1];
                continue;
            }
            if (classDocArray.equals("-doctitle")) {
                this.doctitle = object[1];
                continue;
            }
            if (classDocArray.equals("-windowtitle")) {
                this.windowtitle = ((String)object[1]).replaceAll("\\<.*?>", "");
                continue;
            }
            if (classDocArray.equals("-top")) {
                this.top = object[1];
                continue;
            }
            if (classDocArray.equals("-bottom")) {
                this.bottom = object[1];
                continue;
            }
            if (classDocArray.equals("-helpfile")) {
                this.helpfile = object[1];
                continue;
            }
            if (classDocArray.equals("-stylesheetfile")) {
                this.stylesheetfile = object[1];
                continue;
            }
            if (classDocArray.equals("-charset")) {
                this.charset = object[1];
                continue;
            }
            if (classDocArray.equals("-xdocrootparent")) {
                this.docrootparent = object[1];
                continue;
            }
            if (classDocArray.equals("-nohelp")) {
                this.nohelp = true;
                continue;
            }
            if (classDocArray.equals("-splitindex")) {
                this.splitindex = true;
                continue;
            }
            if (classDocArray.equals("-noindex")) {
                this.createindex = false;
                continue;
            }
            if (classDocArray.equals("-use")) {
                this.classuse = true;
                continue;
            }
            if (classDocArray.equals("-notree")) {
                this.createtree = false;
                continue;
            }
            if (classDocArray.equals("-nodeprecatedlist")) {
                this.nodeprecatedlist = true;
                continue;
            }
            if (classDocArray.equals("-nonavbar")) {
                this.nonavbar = true;
                continue;
            }
            if (classDocArray.equals("-nooverview")) {
                this.nooverview = true;
                continue;
            }
            if (classDocArray.equals("-overview")) {
                this.overview = true;
                continue;
            }
            if (classDocArray.equals("-xdoclint")) {
                this.doclintOpts.add(null);
                continue;
            }
            if (classDocArray.startsWith("-xdoclint:")) {
                this.doclintOpts.add(classDocArray.substring(classDocArray.indexOf(":") + 1));
                continue;
            }
            if (!classDocArray.equals("--allow-script-in-comments")) continue;
            this.allowScriptInComments = true;
        }
        if (this.root.specifiedClasses().length > 0) {
            HashMap<String, Object> hashMap = new HashMap<String, Object>();
            classDocArray = this.root.classes();
            for (int i = 0; i < classDocArray.length; ++i) {
                object = classDocArray[i].containingPackage();
                if (hashMap.containsKey(object.name())) continue;
                hashMap.put(object.name(), object);
            }
        }
        this.setCreateOverview();
        this.setTopFile(this.root);
        if (this.root instanceof RootDocImpl) {
            ((RootDocImpl)this.root).initDocLint(this.doclintOpts, this.tagletManager.getCustomTagNames());
            JavaScriptScanner javaScriptScanner = ((RootDocImpl)this.root).initJavaScriptScanner(this.isAllowScriptInComments());
            if (javaScriptScanner != null) {
                this.checkJavaScript(javaScriptScanner, "-header", this.header);
                this.checkJavaScript(javaScriptScanner, "-footer", this.footer);
                this.checkJavaScript(javaScriptScanner, "-top", this.top);
                this.checkJavaScript(javaScriptScanner, "-bottom", this.bottom);
                this.checkJavaScript(javaScriptScanner, "-doctitle", this.doctitle);
                this.checkJavaScript(javaScriptScanner, "-packagesheader", this.packagesheader);
            }
        }
    }

    private void checkJavaScript(JavaScriptScanner javaScriptScanner, final String string, String string2) {
        javaScriptScanner.parse(string2, new JavaScriptScanner.Reporter(){

            @Override
            public void report() {
                ConfigurationImpl.this.root.printError(ConfigurationImpl.this.getText("doclet.JavaScript_in_option", string));
                throw new FatalError();
            }
        });
    }

    @Override
    public int optionLength(String string) {
        int n = -1;
        n = super.optionLength(string);
        if (n > 0) {
            return n;
        }
        if ((string = StringUtils.toLowerCase(string)).equals("-nodeprecatedlist") || string.equals("-noindex") || string.equals("-notree") || string.equals("-nohelp") || string.equals("-splitindex") || string.equals("-serialwarn") || string.equals("-use") || string.equals("-nonavbar") || string.equals("-nooverview") || string.equals("-xdoclint") || string.startsWith("-xdoclint:") || string.equals("--allow-script-in-comments")) {
            return 1;
        }
        if (string.equals("-help")) {
            System.out.println(this.getText("doclet.usage"));
            return 1;
        }
        if (string.equals("-x")) {
            System.out.println(this.getText("doclet.X.usage"));
            return 1;
        }
        if (string.equals("-footer") || string.equals("-header") || string.equals("-packagesheader") || string.equals("-doctitle") || string.equals("-windowtitle") || string.equals("-top") || string.equals("-bottom") || string.equals("-helpfile") || string.equals("-stylesheetfile") || string.equals("-charset") || string.equals("-overview") || string.equals("-xdocrootparent")) {
            return 2;
        }
        return 0;
    }

    @Override
    public boolean validOptions(String[][] stringArray, DocErrorReporter docErrorReporter) {
        boolean bl = false;
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;
        boolean bl5 = false;
        boolean bl6 = false;
        if (!this.generalValidOptions(stringArray, docErrorReporter)) {
            return false;
        }
        for (int i = 0; i < stringArray.length; ++i) {
            String[] stringArray2 = stringArray[i];
            String string = StringUtils.toLowerCase(stringArray2[0]);
            if (string.equals("-helpfile")) {
                if (bl2) {
                    docErrorReporter.printError(this.getText("doclet.Option_conflict", "-helpfile", "-nohelp"));
                    return false;
                }
                if (bl) {
                    docErrorReporter.printError(this.getText("doclet.Option_reuse", "-helpfile"));
                    return false;
                }
                DocFile docFile = DocFile.createFileForInput(this, stringArray2[1]);
                if (!docFile.exists()) {
                    docErrorReporter.printError(this.getText("doclet.File_not_found", stringArray2[1]));
                    return false;
                }
                bl = true;
                continue;
            }
            if (string.equals("-nohelp")) {
                if (bl) {
                    docErrorReporter.printError(this.getText("doclet.Option_conflict", "-nohelp", "-helpfile"));
                    return false;
                }
                bl2 = true;
                continue;
            }
            if (string.equals("-xdocrootparent")) {
                try {
                    new URL(stringArray2[1]);
                    continue;
                } catch (MalformedURLException malformedURLException) {
                    docErrorReporter.printError(this.getText("doclet.MalformedURL", stringArray2[1]));
                    return false;
                }
            }
            if (string.equals("-overview")) {
                if (bl4) {
                    docErrorReporter.printError(this.getText("doclet.Option_conflict", "-overview", "-nooverview"));
                    return false;
                }
                if (bl3) {
                    docErrorReporter.printError(this.getText("doclet.Option_reuse", "-overview"));
                    return false;
                }
                bl3 = true;
                continue;
            }
            if (string.equals("-nooverview")) {
                if (bl3) {
                    docErrorReporter.printError(this.getText("doclet.Option_conflict", "-nooverview", "-overview"));
                    return false;
                }
                bl4 = true;
                continue;
            }
            if (string.equals("-splitindex")) {
                if (bl6) {
                    docErrorReporter.printError(this.getText("doclet.Option_conflict", "-splitindex", "-noindex"));
                    return false;
                }
                bl5 = true;
                continue;
            }
            if (string.equals("-noindex")) {
                if (bl5) {
                    docErrorReporter.printError(this.getText("doclet.Option_conflict", "-noindex", "-splitindex"));
                    return false;
                }
                bl6 = true;
                continue;
            }
            if (!string.startsWith("-xdoclint:")) continue;
            if (string.contains("/")) {
                docErrorReporter.printError(this.getText("doclet.Option_doclint_no_qualifiers"));
                return false;
            }
            if (DocLint.isValidOption(string.replace("-xdoclint:", "-Xmsgs:"))) continue;
            docErrorReporter.printError(this.getText("doclet.Option_doclint_invalid_arg"));
            return false;
        }
        return true;
    }

    @Override
    public MessageRetriever getDocletSpecificMsg() {
        return this.standardmessage;
    }

    protected void setTopFile(RootDoc rootDoc) {
        if (!this.checkForDeprecation(rootDoc)) {
            return;
        }
        if (this.createoverview) {
            this.topFile = DocPaths.OVERVIEW_SUMMARY;
        } else if (this.packages.length == 1 && this.packages[0].name().equals("")) {
            if (rootDoc.classes().length > 0) {
                Object[] objectArray = rootDoc.classes();
                Arrays.sort(objectArray);
                ClassDoc classDoc = this.getValidClass((ClassDoc[])objectArray);
                this.topFile = DocPath.forClass(classDoc);
            }
        } else {
            this.topFile = DocPath.forPackage(this.packages[0]).resolve(DocPaths.PACKAGE_SUMMARY);
        }
    }

    protected ClassDoc getValidClass(ClassDoc[] classDocArray) {
        if (!this.nodeprecated) {
            return classDocArray[0];
        }
        for (int i = 0; i < classDocArray.length; ++i) {
            if (classDocArray[i].tags("deprecated").length != 0) continue;
            return classDocArray[i];
        }
        return null;
    }

    protected boolean checkForDeprecation(RootDoc rootDoc) {
        ClassDoc[] classDocArray = rootDoc.classes();
        for (int i = 0; i < classDocArray.length; ++i) {
            if (!this.isGeneratedDoc(classDocArray[i])) continue;
            return true;
        }
        return false;
    }

    protected void setCreateOverview() {
        if ((this.overview || this.packages.length > 1) && !this.nooverview) {
            this.createoverview = true;
        }
    }

    @Override
    public WriterFactory getWriterFactory() {
        return new WriterFactoryImpl(this);
    }

    @Override
    public Comparator<ProgramElementDoc> getMemberComparator() {
        return null;
    }

    @Override
    public Locale getLocale() {
        if (this.root instanceof RootDocImpl) {
            return ((RootDocImpl)this.root).getLocale();
        }
        return Locale.getDefault();
    }

    @Override
    public JavaFileManager getFileManager() {
        if (this.fileManager == null) {
            this.fileManager = this.root instanceof RootDocImpl ? ((RootDocImpl)this.root).getFileManager() : new JavacFileManager(new Context(), false, null);
        }
        return this.fileManager;
    }

    @Override
    public boolean showMessage(SourcePosition sourcePosition, String string) {
        if (this.root instanceof RootDocImpl) {
            return sourcePosition == null || ((RootDocImpl)this.root).showTagMessages();
        }
        return true;
    }

    @Override
    public Content newContent() {
        return new ContentBuilder();
    }

    public boolean isAllowScriptInComments() {
        return this.allowScriptInComments;
    }
}

