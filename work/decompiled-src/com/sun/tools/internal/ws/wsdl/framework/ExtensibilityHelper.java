/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.framework;

import com.sun.tools.internal.ws.api.wsdl.TWSDLExtension;
import com.sun.tools.internal.ws.wsdl.framework.Entity;
import com.sun.tools.internal.ws.wsdl.framework.EntityAction;
import com.sun.tools.internal.ws.wsdl.framework.ExtensionImpl;
import com.sun.tools.internal.ws.wsdl.framework.ExtensionVisitor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExtensibilityHelper {
    private List<TWSDLExtension> _extensions;

    public void addExtension(TWSDLExtension e) {
        if (this._extensions == null) {
            this._extensions = new ArrayList<TWSDLExtension>();
        }
        this._extensions.add(e);
    }

    public Iterable<TWSDLExtension> extensions() {
        if (this._extensions == null) {
            return new ArrayList<TWSDLExtension>();
        }
        return this._extensions;
    }

    public void withAllSubEntitiesDo(EntityAction action) {
        if (this._extensions != null) {
            Iterator<TWSDLExtension> iter = this._extensions.iterator();
            while (iter.hasNext()) {
                action.perform((Entity)((Object)iter.next()));
            }
        }
    }

    public void accept(ExtensionVisitor visitor) throws Exception {
        if (this._extensions != null) {
            Iterator<TWSDLExtension> iter = this._extensions.iterator();
            while (iter.hasNext()) {
                ((ExtensionImpl)iter.next()).accept(visitor);
            }
        }
    }
}

