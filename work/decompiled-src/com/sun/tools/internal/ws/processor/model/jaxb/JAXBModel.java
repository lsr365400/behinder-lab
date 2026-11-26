/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model.jaxb;

import com.sun.tools.internal.ws.processor.model.jaxb.JAXBMapping;
import com.sun.tools.internal.xjc.api.J2SJAXBModel;
import com.sun.tools.internal.xjc.api.Mapping;
import com.sun.tools.internal.xjc.api.S2JJAXBModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.xml.namespace.QName;

public class JAXBModel {
    private List<JAXBMapping> mappings;
    private final Map<QName, JAXBMapping> byQName = new HashMap<QName, JAXBMapping>();
    private final Map<String, JAXBMapping> byClassName = new HashMap<String, JAXBMapping>();
    private com.sun.tools.internal.xjc.api.JAXBModel rawJAXBModel;
    private Set<String> generatedClassNames;

    public com.sun.tools.internal.xjc.api.JAXBModel getRawJAXBModel() {
        return this.rawJAXBModel;
    }

    public S2JJAXBModel getS2JJAXBModel() {
        if (this.rawJAXBModel instanceof S2JJAXBModel) {
            return (S2JJAXBModel)this.rawJAXBModel;
        }
        return null;
    }

    public J2SJAXBModel getJ2SJAXBModel() {
        if (this.rawJAXBModel instanceof J2SJAXBModel) {
            return (J2SJAXBModel)this.rawJAXBModel;
        }
        return null;
    }

    public JAXBModel() {
    }

    public JAXBModel(com.sun.tools.internal.xjc.api.JAXBModel rawModel) {
        this.rawJAXBModel = rawModel;
        if (rawModel instanceof S2JJAXBModel) {
            S2JJAXBModel model = (S2JJAXBModel)rawModel;
            ArrayList<JAXBMapping> ms = new ArrayList<JAXBMapping>(model.getMappings().size());
            for (Mapping mapping : model.getMappings()) {
                ms.add(new JAXBMapping(mapping));
            }
            this.setMappings(ms);
        }
    }

    public List<JAXBMapping> getMappings() {
        return this.mappings;
    }

    public void setMappings(List<JAXBMapping> mappings) {
        this.mappings = mappings;
        this.byQName.clear();
        this.byClassName.clear();
        for (JAXBMapping m : mappings) {
            this.byQName.put(m.getElementName(), m);
            this.byClassName.put(m.getType().getName(), m);
        }
    }

    public JAXBMapping get(QName elementName) {
        return this.byQName.get(elementName);
    }

    public JAXBMapping get(String className) {
        return this.byClassName.get(className);
    }

    public Set<String> getGeneratedClassNames() {
        return this.generatedClassNames;
    }

    public void setGeneratedClassNames(Set<String> generatedClassNames) {
        this.generatedClassNames = generatedClassNames;
    }
}

