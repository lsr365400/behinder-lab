/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.addon.locator;

import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JFieldVar;
import com.sun.codemodel.internal.JMethod;
import com.sun.codemodel.internal.JVar;
import com.sun.tools.internal.xjc.BadCommandLineException;
import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.Plugin;
import com.sun.tools.internal.xjc.outline.ClassOutline;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.xml.internal.bind.Locatable;
import com.sun.xml.internal.bind.annotation.XmlLocation;
import java.io.IOException;
import javax.xml.bind.annotation.XmlTransient;
import org.xml.sax.ErrorHandler;
import org.xml.sax.Locator;

public class SourceLocationAddOn
extends Plugin {
    private static final String fieldName = "locator";

    @Override
    public String getOptionName() {
        return "Xlocator";
    }

    @Override
    public String getUsage() {
        return "  -Xlocator          :  enable source location support for generated code";
    }

    @Override
    public int parseArgument(Options opt, String[] args2, int i) throws BadCommandLineException, IOException {
        return 0;
    }

    @Override
    public boolean run(Outline outline, Options opt, ErrorHandler errorHandler) {
        for (ClassOutline classOutline : outline.getClasses()) {
            JDefinedClass impl = classOutline.implClass;
            if (classOutline.getSuperClass() != null) continue;
            JFieldVar $loc = impl.field(2, Locator.class, fieldName);
            $loc.annotate(XmlLocation.class);
            $loc.annotate(XmlTransient.class);
            impl._implements(Locatable.class);
            impl.method(1, Locator.class, "sourceLocation").body()._return($loc);
            JMethod setter = impl.method(1, Void.TYPE, "setSourceLocation");
            JVar $newLoc = setter.param(Locator.class, "newLocator");
            setter.body().assign($loc, $newLoc);
        }
        return true;
    }
}

