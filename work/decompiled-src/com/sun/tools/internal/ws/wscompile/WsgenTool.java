/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wscompile;

import com.oracle.webservices.internal.api.databinding.WSDLResolver;
import com.sun.istack.internal.tools.ParallelWorldClassLoader;
import com.sun.tools.internal.ws.ToolVersion;
import com.sun.tools.internal.ws.processor.modeler.annotation.WebServiceAp;
import com.sun.tools.internal.ws.processor.modeler.wsdl.ConsoleErrorReporter;
import com.sun.tools.internal.ws.resources.WscompileMessages;
import com.sun.tools.internal.ws.wscompile.AbortException;
import com.sun.tools.internal.ws.wscompile.BadCommandLineException;
import com.sun.tools.internal.ws.wscompile.ErrorReceiverFilter;
import com.sun.tools.internal.ws.wscompile.JavaCompilerHelper;
import com.sun.tools.internal.ws.wscompile.Options;
import com.sun.tools.internal.ws.wscompile.WsgenOptions;
import com.sun.tools.internal.ws.wscompile.WsimportListener;
import com.sun.tools.internal.xjc.util.NullStream;
import com.sun.xml.internal.txw2.TXW;
import com.sun.xml.internal.txw2.TypedXmlWriter;
import com.sun.xml.internal.txw2.annotation.XmlAttribute;
import com.sun.xml.internal.txw2.annotation.XmlElement;
import com.sun.xml.internal.txw2.output.StreamSerializer;
import com.sun.xml.internal.ws.api.BindingID;
import com.sun.xml.internal.ws.api.databinding.DatabindingConfig;
import com.sun.xml.internal.ws.api.databinding.DatabindingFactory;
import com.sun.xml.internal.ws.api.databinding.WSDLGenInfo;
import com.sun.xml.internal.ws.api.server.Container;
import com.sun.xml.internal.ws.api.wsdl.writer.WSDLGeneratorExtension;
import com.sun.xml.internal.ws.binding.WebServiceFeatureList;
import com.sun.xml.internal.ws.db.DatabindingImpl;
import com.sun.xml.internal.ws.model.AbstractSEIModelImpl;
import com.sun.xml.internal.ws.model.ExternalMetadataReader;
import com.sun.xml.internal.ws.util.ServiceFinder;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.namespace.QName;
import javax.xml.transform.Result;
import javax.xml.transform.stream.StreamResult;
import javax.xml.ws.EndpointReference;
import javax.xml.ws.Holder;
import org.xml.sax.SAXParseException;

public class WsgenTool {
    private final PrintStream out;
    private final WsgenOptions options = new WsgenOptions();
    private final Container container;

    public WsgenTool(OutputStream out, Container container) {
        this.out = out instanceof PrintStream ? (PrintStream)out : new PrintStream(out);
        this.container = container;
    }

    public WsgenTool(OutputStream out) {
        this(out, null);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean run(String[] args2) {
        Listener listener = new Listener();
        for (String arg : args2) {
            if (arg.equals("-version")) {
                listener.message(WscompileMessages.WSGEN_VERSION(ToolVersion.VERSION.MAJOR_VERSION));
                return true;
            }
            if (!arg.equals("-fullversion")) continue;
            listener.message(WscompileMessages.WSGEN_FULLVERSION(ToolVersion.VERSION.toString()));
            return true;
        }
        try {
            this.options.parseArguments(args2);
            this.options.validate();
            if (!this.buildModel(this.options.endpoint.getName(), listener)) {
                boolean bl = false;
                return bl;
            }
        } catch (Options.WeAreDone done) {
            this.usage(done.getOptions());
        } catch (BadCommandLineException e) {
            if (e.getMessage() != null) {
                System.out.println(e.getMessage());
                System.out.println();
            }
            this.usage(e.getOptions());
            int n = 0;
            return n != 0;
        } catch (AbortException abortException) {
        } finally {
            if (!this.options.keep) {
                this.options.removeGeneratedFiles();
            }
        }
        return true;
    }

    private static boolean useBootClasspath(Class clazz) {
        try {
            ParallelWorldClassLoader.toJarUrl(clazz.getResource('/' + clazz.getName().replace('.', '/') + ".class"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean buildModel(String endpoint, Listener listener) throws BadCommandLineException {
        final ErrorReceiverFilter errReceiver = new ErrorReceiverFilter(listener);
        boolean bootCP = WsgenTool.useBootClasspath(EndpointReference.class) || WsgenTool.useBootClasspath(XmlSeeAlso.class);
        ArrayList<String> args2 = new ArrayList<String>(6 + (bootCP ? 1 : 0) + (this.options.nocompile ? 1 : 0) + (this.options.encoding != null ? 2 : 0));
        args2.add("-d");
        args2.add(this.options.destDir.getAbsolutePath());
        args2.add("-classpath");
        args2.add(this.options.classpath);
        args2.add("-s");
        args2.add(this.options.sourceDir.getAbsolutePath());
        if (this.options.nocompile) {
            args2.add("-proc:only");
        }
        if (this.options.encoding != null) {
            args2.add("-encoding");
            args2.add(this.options.encoding);
        }
        if (bootCP) {
            args2.add("-Xbootclasspath/p:" + JavaCompilerHelper.getJarFile(EndpointReference.class) + File.pathSeparator + JavaCompilerHelper.getJarFile(XmlSeeAlso.class));
        }
        if (this.options.javacOptions != null) {
            args2.addAll(this.options.getJavacOptions(args2, listener));
        }
        JavaCompiler compiler2 = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector diagnostics = new DiagnosticCollector();
        StandardJavaFileManager fileManager = compiler2.getStandardFileManager(diagnostics, null, null);
        JavaCompiler.CompilationTask task = compiler2.getTask(null, fileManager, diagnostics, args2, Collections.singleton(endpoint.replaceAll("\\$", ".")), null);
        task.setProcessors(Collections.singleton(new WebServiceAp(this.options, this.out)));
        boolean result = task.call();
        if (!result) {
            this.out.println(WscompileMessages.WSCOMPILE_ERROR(WscompileMessages.WSCOMPILE_COMPILATION_FAILED()));
            return false;
        }
        if (this.options.genWsdl) {
            Class<?> endpointClass;
            DatabindingConfig config = new DatabindingConfig();
            List<String> externalMetadataFileNames = this.options.externalMetadataFiles;
            boolean disableXmlSecurity = this.options.disableXmlSecurity;
            if (externalMetadataFileNames != null && externalMetadataFileNames.size() > 0) {
                config.setMetadataReader(new ExternalMetadataReader(this.getExternalFiles(externalMetadataFileNames), null, null, true, disableXmlSecurity));
            }
            String tmpPath = this.options.destDir.getAbsolutePath() + File.pathSeparator + this.options.classpath;
            URLClassLoader classLoader = new URLClassLoader(Options.pathToURLs(tmpPath), this.getClass().getClassLoader());
            try {
                endpointClass = classLoader.loadClass(endpoint);
            } catch (ClassNotFoundException e) {
                throw new BadCommandLineException(WscompileMessages.WSGEN_CLASS_NOT_FOUND(endpoint));
            }
            BindingID bindingID = this.options.getBindingID(this.options.protocol);
            if (!this.options.protocolSet) {
                bindingID = BindingID.parse(endpointClass);
            }
            WebServiceFeatureList wsfeatures = new WebServiceFeatureList(endpointClass);
            if (this.options.portName != null) {
                config.getMappingInfo().setPortName(this.options.portName);
            }
            DatabindingFactory fac = DatabindingFactory.newInstance();
            config.setEndpointClass(endpointClass);
            config.getMappingInfo().setServiceName(this.options.serviceName);
            config.setFeatures(wsfeatures.toArray());
            config.setClassLoader(classLoader);
            config.getMappingInfo().setBindingID(bindingID);
            DatabindingImpl rt = (DatabindingImpl)fac.createRuntime(config);
            final File[] wsdlFileName = new File[1];
            final HashMap<String, File> schemaFiles = new HashMap<String, File>();
            WSDLGenInfo wsdlGenInfo = new WSDLGenInfo();
            wsdlGenInfo.setSecureXmlProcessingDisabled(disableXmlSecurity);
            wsdlGenInfo.setWsdlResolver(new WSDLResolver(){

                private File toFile(String suggestedFilename) {
                    return new File(((WsgenTool)WsgenTool.this).options.nonclassDestDir, suggestedFilename);
                }

                private Result toResult(File file) {
                    StreamResult result;
                    try {
                        result = new StreamResult(new FileOutputStream(file));
                        result.setSystemId(file.getPath().replace('\\', '/'));
                    } catch (FileNotFoundException e) {
                        errReceiver.error(e);
                        return null;
                    }
                    return result;
                }

                @Override
                public Result getWSDL(String suggestedFilename) {
                    File f;
                    wsdlFileName[0] = f = this.toFile(suggestedFilename);
                    return this.toResult(f);
                }

                public Result getSchemaOutput(String namespace, String suggestedFilename) {
                    if (namespace == null) {
                        return null;
                    }
                    File f = this.toFile(suggestedFilename);
                    schemaFiles.put(namespace, f);
                    return this.toResult(f);
                }

                @Override
                public Result getAbstractWSDL(Holder<String> filename) {
                    return this.toResult(this.toFile((String)filename.value));
                }

                @Override
                public Result getSchemaOutput(String namespace, Holder<String> filename) {
                    return this.getSchemaOutput(namespace, (String)filename.value);
                }
            });
            wsdlGenInfo.setContainer(this.container);
            wsdlGenInfo.setExtensions(ServiceFinder.find(WSDLGeneratorExtension.class).toArray());
            wsdlGenInfo.setInlineSchemas(this.options.inlineSchemas);
            rt.generateWSDL(wsdlGenInfo);
            if (this.options.wsgenReport != null) {
                this.generateWsgenReport(endpointClass, (AbstractSEIModelImpl)rt.getModel(), wsdlFileName[0], schemaFiles);
            }
        }
        return true;
    }

    private List<File> getExternalFiles(List<String> exts) {
        ArrayList<File> files = new ArrayList<File>();
        for (String ext : exts) {
            File file = new File(ext);
            if (!file.exists()) {
                file = new File(this.options.sourceDir.getAbsolutePath() + File.separator + ext);
            }
            files.add(file);
        }
        return files;
    }

    private void generateWsgenReport(Class<?> endpointClass, AbstractSEIModelImpl rtModel, File wsdlFile, Map<String, File> schemaFiles) {
        try {
            ReportOutput.Report report = TXW.create(ReportOutput.Report.class, new StreamSerializer(new BufferedOutputStream(new FileOutputStream(this.options.wsgenReport))));
            report.wsdl(wsdlFile.getAbsolutePath());
            ReportOutput.writeQName(rtModel.getServiceQName(), report.service());
            ReportOutput.writeQName(rtModel.getPortName(), report.port());
            ReportOutput.writeQName(rtModel.getPortTypeName(), report.portType());
            report.implClass(endpointClass.getName());
            for (Map.Entry<String, File> e : schemaFiles.entrySet()) {
                ReportOutput.Schema s = report.schema();
                s.ns(e.getKey());
                s.location(e.getValue().getAbsolutePath());
            }
            report.commit();
        } catch (IOException e) {
            throw new Error(e);
        }
    }

    protected void usage(Options options) {
        if (options == null) {
            options = this.options;
        }
        if (options instanceof WsgenOptions) {
            System.out.println(WscompileMessages.WSGEN_HELP("WSGEN", ((WsgenOptions)options).protocols, ((WsgenOptions)options).nonstdProtocols.keySet()));
            System.out.println(WscompileMessages.WSGEN_USAGE_EXTENSIONS());
            System.out.println(WscompileMessages.WSGEN_USAGE_EXAMPLES());
        }
    }

    class Listener
    extends WsimportListener {
        ConsoleErrorReporter cer;

        Listener() {
            this.cer = new ConsoleErrorReporter(WsgenTool.this.out == null ? new PrintStream(new NullStream()) : WsgenTool.this.out);
        }

        @Override
        public void generatedFile(String fileName) {
            this.message(fileName);
        }

        @Override
        public void message(String msg) {
            WsgenTool.this.out.println(msg);
        }

        @Override
        public void error(SAXParseException exception) {
            this.cer.error(exception);
        }

        @Override
        public void fatalError(SAXParseException exception) {
            this.cer.fatalError(exception);
        }

        @Override
        public void warning(SAXParseException exception) {
            this.cer.warning(exception);
        }

        @Override
        public void info(SAXParseException exception) {
            this.cer.info(exception);
        }
    }

    static class ReportOutput {
        ReportOutput() {
        }

        private static void writeQName(QName n, QualifiedName w) {
            w.uri(n.getNamespaceURI());
            w.localName(n.getLocalPart());
        }

        static interface QualifiedName
        extends TypedXmlWriter {
            @XmlAttribute
            public void uri(String var1);

            @XmlAttribute
            public void localName(String var1);
        }

        @XmlElement(value="report")
        static interface Report
        extends TypedXmlWriter {
            @XmlElement
            public void wsdl(String var1);

            @XmlElement
            public QualifiedName portType();

            @XmlElement
            public QualifiedName service();

            @XmlElement
            public QualifiedName port();

            @XmlElement
            public void implClass(String var1);

            @XmlElement
            public Schema schema();
        }

        static interface Schema
        extends TypedXmlWriter {
            @XmlAttribute
            public void ns(String var1);

            @XmlAttribute
            public void location(String var1);
        }
    }
}

