/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.sym;

import com.sun.tools.javac.Main;
import com.sun.tools.javac.api.JavacTaskImpl;
import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Symtab;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.Types;
import com.sun.tools.javac.jvm.ClassWriter;
import com.sun.tools.javac.jvm.Pool;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.sym.Profiles;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javac.util.Names;
import com.sun.tools.javac.util.Pair;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedOptions;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;

@SupportedOptions(value={"com.sun.tools.javac.sym.Jar", "com.sun.tools.javac.sym.Dest", "com.sun.tools.javac.sym.Profiles"})
@SupportedAnnotationTypes(value={"*"})
public class CreateSymbols
extends AbstractProcessor {
    static Set<String> getLegacyPackages() {
        ResourceBundle resourceBundle = ResourceBundle.getBundle("com.sun.tools.javac.resources.legacy");
        HashSet<String> hashSet = new HashSet<String>();
        Enumeration<String> enumeration = resourceBundle.getKeys();
        while (enumeration.hasMoreElements()) {
            hashSet.add(enumeration.nextElement());
        }
        return hashSet;
    }

    @Override
    public boolean process(Set<? extends TypeElement> set, RoundEnvironment roundEnvironment) {
        try {
            if (roundEnvironment.processingOver()) {
                this.createSymbols();
            }
        } catch (IOException iOException) {
            String string = iOException.getLocalizedMessage();
            if (string == null) {
                string = iOException.toString();
            }
            this.processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, string);
        } catch (Throwable throwable) {
            String string;
            throwable.printStackTrace();
            Throwable throwable2 = throwable.getCause();
            if (throwable2 == null) {
                throwable2 = throwable;
            }
            if ((string = throwable2.getLocalizedMessage()) == null) {
                string = throwable2.toString();
            }
            this.processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, string);
        }
        return true;
    }

    void createSymbols() throws IOException {
        Object object;
        Set<String> set = CreateSymbols.getLegacyPackages();
        Set<String> set2 = CreateSymbols.getLegacyPackages();
        HashSet<Object> hashSet = new HashSet<Object>();
        Set<Symbol.PackageSymbol> set3 = ((JavacProcessingEnvironment)this.processingEnv).getSpecifiedPackages();
        Map<String, String> map = this.processingEnv.getOptions();
        String string = map.get("com.sun.tools.javac.sym.Jar");
        if (string == null) {
            throw new RuntimeException("Must use -Acom.sun.tools.javac.sym.Jar=LOCATION_OF_JAR");
        }
        String string2 = map.get("com.sun.tools.javac.sym.Dest");
        if (string2 == null) {
            throw new RuntimeException("Must use -Acom.sun.tools.javac.sym.Dest=LOCATION_OF_JAR");
        }
        String string3 = map.get("com.sun.tools.javac.sym.Profiles");
        if (string3 == null) {
            throw new RuntimeException("Must use -Acom.sun.tools.javac.sym.Profiles=PROFILES_SPEC");
        }
        Profiles profiles = Profiles.read(new File(string3));
        for (Symbol.PackageSymbol object22 : set3) {
            object = object22.getQualifiedName().toString();
            set2.remove(object);
            hashSet.add(object);
        }
        JavaCompiler javaCompiler = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager standardJavaFileManager = javaCompiler.getStandardFileManager(null, null, null);
        object = StandardLocation.locationFor(string);
        File file = new File(string);
        standardJavaFileManager.setLocation((JavaFileManager.Location)object, List.of(file));
        standardJavaFileManager.setLocation(StandardLocation.CLASS_PATH, List.nil());
        standardJavaFileManager.setLocation(StandardLocation.SOURCE_PATH, List.nil());
        Serializable serializable = new ArrayList<File>();
        ((ArrayList)serializable).add(file);
        for (File file2 : standardJavaFileManager.getLocation(StandardLocation.PLATFORM_CLASS_PATH)) {
            if (new File(file2.getName()).equals(new File("rt.jar"))) continue;
            ((ArrayList)serializable).add(file2);
        }
        System.err.println("Using boot class path = " + serializable);
        standardJavaFileManager.setLocation(StandardLocation.PLATFORM_CLASS_PATH, (Iterable<? extends File>)((Object)serializable));
        serializable = new File(string2);
        if (!((File)serializable).exists() && !((File)serializable).mkdirs()) {
            throw new RuntimeException("Could not create " + serializable);
        }
        standardJavaFileManager.setLocation(StandardLocation.CLASS_OUTPUT, List.of(serializable));
        HashSet hashSet2 = new HashSet();
        HashSet<String> hashSet3 = new HashSet<String>();
        List<String> list = List.of("-XDdev");
        JavacTaskImpl javacTaskImpl = (JavacTaskImpl)javaCompiler.getTask(null, standardJavaFileManager, null, list, null, null);
        com.sun.tools.javac.main.JavaCompiler javaCompiler2 = com.sun.tools.javac.main.JavaCompiler.instance(javacTaskImpl.getContext());
        ClassWriter classWriter = ClassWriter.instance(javacTaskImpl.getContext());
        Symtab symtab = Symtab.instance(javacTaskImpl.getContext());
        Names names = Names.instance(javacTaskImpl.getContext());
        Attribute.Compound compound = new Attribute.Compound(symtab.proprietaryType, List.nil());
        Attribute.Compound[] compoundArray = new Attribute.Compound[profiles.getProfileCount() + 1];
        Symbol.MethodSymbol methodSymbol = (Symbol.MethodSymbol)symtab.profileType.tsym.members().lookup((Name)names.value).sym;
        for (int i = 1; i < compoundArray.length; ++i) {
            compoundArray[i] = new Attribute.Compound(symtab.profileType, List.of(new Pair<Symbol.MethodSymbol, Attribute.Constant>(methodSymbol, new Attribute.Constant(symtab.intType, i))));
        }
        Type.moreInfo = true;
        Types types = Types.instance(javacTaskImpl.getContext());
        Pool pool = new Pool(types);
        for (JavaFileObject javaFileObject : standardJavaFileManager.list((JavaFileManager.Location)object, "", EnumSet.of(JavaFileObject.Kind.CLASS), true)) {
            int n;
            String string4 = standardJavaFileManager.inferBinaryName((JavaFileManager.Location)object, javaFileObject);
            int n2 = string4.lastIndexOf(46);
            String string5 = n2 == -1 ? "" : string4.substring(0, n2);
            boolean bl = false;
            if (hashSet.contains(string5)) {
                if (!set.contains(string5)) {
                    hashSet3.add(string5);
                }
            } else if (set2.contains(string5)) {
                bl = true;
            } else {
                hashSet2.add(string5);
                continue;
            }
            Symbol.TypeSymbol typeSymbol = (Symbol.TypeSymbol)javaCompiler2.resolveIdent(string4);
            if (typeSymbol.kind != 2) {
                if (string4.indexOf(36) >= 0) continue;
                System.err.println("Ignoring (other) " + string4 + " : " + typeSymbol);
                System.err.println("   " + typeSymbol.getClass().getSimpleName() + " " + typeSymbol.type);
                continue;
            }
            typeSymbol.complete();
            if (((Symbol)typeSymbol.getEnclosingElement()).getKind() != ElementKind.PACKAGE) {
                System.err.println("Ignoring (bad) " + typeSymbol.getQualifiedName());
                continue;
            }
            Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)typeSymbol;
            if (bl) {
                classSymbol.prependAttributes(List.of(compound));
            }
            if (0 < (n = profiles.getProfile(classSymbol.fullname.toString().replace(".", "/"))) && n < compoundArray.length) {
                classSymbol.prependAttributes(List.of(compoundArray[n]));
            }
            this.writeClass(pool, classSymbol, classWriter);
        }
    }

    void writeClass(Pool pool, Symbol.ClassSymbol classSymbol, ClassWriter classWriter) throws IOException {
        try {
            pool.reset();
            classSymbol.pool = pool;
            classWriter.writeClass(classSymbol);
            Scope.Entry entry = classSymbol.members().elems;
            while (entry != null) {
                if (entry.sym.kind == 2) {
                    Symbol.ClassSymbol classSymbol2 = (Symbol.ClassSymbol)entry.sym;
                    classSymbol2.complete();
                    this.writeClass(pool, classSymbol2, classWriter);
                }
                entry = entry.sibling;
            }
        } catch (ClassWriter.StringOverflow stringOverflow) {
            throw new RuntimeException(stringOverflow);
        } catch (ClassWriter.PoolOverflow poolOverflow) {
            throw new RuntimeException(poolOverflow);
        }
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latest();
    }

    public static void main(String ... stringArray) {
        String string = stringArray[0];
        String string2 = stringArray[1];
        stringArray = new String[]{"-Xbootclasspath:" + string, "-XDprocess.packages", "-proc:only", "-processor", "com.sun.tools.javac.sym.CreateSymbols", "-Acom.sun.tools.javac.sym.Jar=" + string, "-Acom.sun.tools.javac.sym.Dest=" + string2, "java.applet", "java.awt", "java.awt.color", "java.awt.datatransfer", "java.awt.dnd", "java.awt.event", "java.awt.font", "java.awt.geom", "java.awt.im", "java.awt.im.spi", "java.awt.image", "java.awt.image.renderable", "java.awt.print", "java.beans", "java.beans.beancontext", "java.io", "java.lang", "java.lang.annotation", "java.lang.instrument", "java.lang.management", "java.lang.ref", "java.lang.reflect", "java.math", "java.net", "java.nio", "java.nio.channels", "java.nio.channels.spi", "java.nio.charset", "java.nio.charset.spi", "java.rmi", "java.rmi.activation", "java.rmi.dgc", "java.rmi.registry", "java.rmi.server", "java.security", "java.security.acl", "java.security.cert", "java.security.interfaces", "java.security.spec", "java.sql", "java.text", "java.text.spi", "java.util", "java.util.concurrent", "java.util.concurrent.atomic", "java.util.concurrent.locks", "java.util.jar", "java.util.logging", "java.util.prefs", "java.util.regex", "java.util.spi", "java.util.zip", "javax.accessibility", "javax.activation", "javax.activity", "javax.annotation", "javax.annotation.processing", "javax.crypto", "javax.crypto.interfaces", "javax.crypto.spec", "javax.imageio", "javax.imageio.event", "javax.imageio.metadata", "javax.imageio.plugins.jpeg", "javax.imageio.plugins.bmp", "javax.imageio.spi", "javax.imageio.stream", "javax.jws", "javax.jws.soap", "javax.lang.model", "javax.lang.model.element", "javax.lang.model.type", "javax.lang.model.util", "javax.management", "javax.management.loading", "javax.management.monitor", "javax.management.relation", "javax.management.openmbean", "javax.management.timer", "javax.management.modelmbean", "javax.management.remote", "javax.management.remote.rmi", "javax.naming", "javax.naming.directory", "javax.naming.event", "javax.naming.ldap", "javax.naming.spi", "javax.net", "javax.net.ssl", "javax.print", "javax.print.attribute", "javax.print.attribute.standard", "javax.print.event", "javax.rmi", "javax.rmi.CORBA", "javax.rmi.ssl", "javax.script", "javax.security.auth", "javax.security.auth.callback", "javax.security.auth.kerberos", "javax.security.auth.login", "javax.security.auth.spi", "javax.security.auth.x500", "javax.security.cert", "javax.security.sasl", "javax.sound.sampled", "javax.sound.sampled.spi", "javax.sound.midi", "javax.sound.midi.spi", "javax.sql", "javax.sql.rowset", "javax.sql.rowset.serial", "javax.sql.rowset.spi", "javax.swing", "javax.swing.border", "javax.swing.colorchooser", "javax.swing.filechooser", "javax.swing.event", "javax.swing.table", "javax.swing.text", "javax.swing.text.html", "javax.swing.text.html.parser", "javax.swing.text.rtf", "javax.swing.tree", "javax.swing.undo", "javax.swing.plaf", "javax.swing.plaf.basic", "javax.swing.plaf.metal", "javax.swing.plaf.multi", "javax.swing.plaf.synth", "javax.tools", "javax.transaction", "javax.transaction.xa", "javax.xml.parsers", "javax.xml.bind", "javax.xml.bind.annotation", "javax.xml.bind.annotation.adapters", "javax.xml.bind.attachment", "javax.xml.bind.helpers", "javax.xml.bind.util", "javax.xml.soap", "javax.xml.ws", "javax.xml.ws.handler", "javax.xml.ws.handler.soap", "javax.xml.ws.http", "javax.xml.ws.soap", "javax.xml.ws.spi", "javax.xml.transform", "javax.xml.transform.sax", "javax.xml.transform.dom", "javax.xml.transform.stax", "javax.xml.transform.stream", "javax.xml", "javax.xml.crypto", "javax.xml.crypto.dom", "javax.xml.crypto.dsig", "javax.xml.crypto.dsig.dom", "javax.xml.crypto.dsig.keyinfo", "javax.xml.crypto.dsig.spec", "javax.xml.datatype", "javax.xml.validation", "javax.xml.namespace", "javax.xml.xpath", "javax.xml.stream", "javax.xml.stream.events", "javax.xml.stream.util", "org.ietf.jgss", "org.omg.CORBA", "org.omg.CORBA.DynAnyPackage", "org.omg.CORBA.ORBPackage", "org.omg.CORBA.TypeCodePackage", "org.omg.stub.java.rmi", "org.omg.CORBA.portable", "org.omg.CORBA_2_3", "org.omg.CORBA_2_3.portable", "org.omg.CosNaming", "org.omg.CosNaming.NamingContextExtPackage", "org.omg.CosNaming.NamingContextPackage", "org.omg.SendingContext", "org.omg.PortableServer", "org.omg.PortableServer.CurrentPackage", "org.omg.PortableServer.POAPackage", "org.omg.PortableServer.POAManagerPackage", "org.omg.PortableServer.ServantLocatorPackage", "org.omg.PortableServer.portable", "org.omg.PortableInterceptor", "org.omg.PortableInterceptor.ORBInitInfoPackage", "org.omg.Messaging", "org.omg.IOP", "org.omg.IOP.CodecFactoryPackage", "org.omg.IOP.CodecPackage", "org.omg.Dynamic", "org.omg.DynamicAny", "org.omg.DynamicAny.DynAnyPackage", "org.omg.DynamicAny.DynAnyFactoryPackage", "org.w3c.dom", "org.w3c.dom.events", "org.w3c.dom.bootstrap", "org.w3c.dom.ls", "org.xml.sax", "org.xml.sax.ext", "org.xml.sax.helpers", "com.sun.java.browser.dom", "org.w3c.dom", "org.w3c.dom.bootstrap", "org.w3c.dom.ls", "org.w3c.dom.ranges", "org.w3c.dom.traversal", "org.w3c.dom.html", "org.w3c.dom.stylesheets", "org.w3c.dom.css", "org.w3c.dom.events", "org.w3c.dom.views", "com.sun.management", "com.sun.security.auth", "com.sun.security.auth.callback", "com.sun.security.auth.login", "com.sun.security.auth.module", "com.sun.security.jgss", "com.sun.net.httpserver", "com.sun.net.httpserver.spi", "javax.smartcardio"};
        Main.compile(stringArray);
    }
}

