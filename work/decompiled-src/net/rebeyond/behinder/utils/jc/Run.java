/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.utils.jc;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import net.rebeyond.behinder.utils.Utils;
import net.rebeyond.behinder.utils.jc.CustomClassloaderJavaFileManager;
import net.rebeyond.behinder.utils.jc.MyJavaFileObject;

public class Run {
    public static void main(String[] args2) {
        new Run().test();
    }

    public void test() {
        String sourceCode = "\r\nimport javax.servlet.jsp.PageContext;\r\nimport javax.servlet.ServletOutputStream;\r\npublic class test\r\n{\r\n\tpublic boolean equals(Object obj){\r\n\r\n\tPageContext page = (PageContext) obj;\r\n\t\t\ttry {\r\n\t\t\t\tServletOutputStream so=page.getResponse().getOutputStream();\r\n\t\t\t\tso.write(\"afsddf\".getBytes(\"UTF-8\"));\r\n\t\t\t\tso.flush();\r\n\t\t\t\tso.close();\r\n\t\t\t\tpage.getOut().clear();  \r\n\t\t\t} catch (Exception e) {\r\n\t\t\t\t// TODO Auto-generated catch block\r\n\t\t\t\te.printStackTrace();\r\n\t\t\t} \r\n\t\treturn true;\r\n}\r\n}";
        try {
            while (true) {
                Thread.sleep(2000L);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
    }

    public static byte[] getClassFromSourceCode(String sourceCode) throws Exception {
        List diagnostics;
        Iterator iterator2;
        byte[] classBytes = null;
        Pattern CLASS_PATTERN = Pattern.compile("class\\s+([$_a-zA-Z][$_a-zA-Z0-9]*)\\s*");
        Matcher matcher = CLASS_PATTERN.matcher(sourceCode);
        if (!matcher.find()) {
            throw new IllegalArgumentException("No such class name in " + sourceCode);
        }
        String cls = matcher.group(1);
        JavaCompiler jc = Utils.getCompiler();
        if (jc == null) {
            throw new Exception("\u672c\u5730\u673a\u5668\u4e0a\u6ca1\u6709\u627e\u5230\u7f16\u8bd1\u73af\u5883\uff0c\u8bf7\u786e\u8ba4:1.\u662f\u5426\u5b89\u88c5\u4e86JDK\u73af\u5883;2." + System.getProperty("java.home") + File.separator + "lib\u76ee\u5f55\u4e0b\u662f\u5426\u6709tools.jar.");
        }
        StandardJavaFileManager standardJavaFileManager = jc.getStandardFileManager(null, null, null);
        CustomClassloaderJavaFileManager fileManager = new CustomClassloaderJavaFileManager(Run.class.getClassLoader(), standardJavaFileManager);
        MyJavaFileObject javaFileObject = new MyJavaFileObject(cls, sourceCode);
        ArrayList<String> options = new ArrayList<String>();
        options.add("-source");
        options.add("8");
        options.add("-target");
        options.add("8");
        DiagnosticCollector collector = new DiagnosticCollector();
        JavaCompiler.CompilationTask cTask = jc.getTask(null, fileManager, collector, options, null, Arrays.asList(javaFileObject));
        boolean result = cTask.call();
        if (!result && (iterator2 = (diagnostics = collector.getDiagnostics()).iterator()).hasNext()) {
            Diagnostic diagnostic = (javax.tools.Diagnostic)iterator2.next();
            throw new Exception(diagnostic.getMessage(null));
        }
        JavaFileObject fileObject = CustomClassloaderJavaFileManager.fileObjects.get(cls);
        if (fileObject != null) {
            classBytes = ((MyJavaFileObject)fileObject).getCompiledBytes();
        }
        return classBytes;
    }
}

