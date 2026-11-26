/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model.jaxb;

import com.sun.tools.internal.ws.processor.model.jaxb.JAXBProperty;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBTypeAndAnnotation;
import com.sun.tools.internal.xjc.api.Mapping;
import com.sun.tools.internal.xjc.api.Property;
import com.sun.tools.internal.xjc.api.TypeAndAnnotation;
import java.util.ArrayList;
import java.util.List;
import javax.xml.namespace.QName;

public class JAXBMapping {
    private QName elementName;
    private JAXBTypeAndAnnotation type;
    private List<JAXBProperty> wrapperStyleDrilldown;

    public JAXBMapping() {
    }

    JAXBMapping(Mapping rawModel) {
        this.elementName = rawModel.getElement();
        TypeAndAnnotation typeAndAnno = rawModel.getType();
        this.type = new JAXBTypeAndAnnotation(typeAndAnno);
        List<? extends Property> list = rawModel.getWrapperStyleDrilldown();
        if (list == null) {
            this.wrapperStyleDrilldown = null;
        } else {
            this.wrapperStyleDrilldown = new ArrayList<JAXBProperty>(list.size());
            for (Property property : list) {
                this.wrapperStyleDrilldown.add(new JAXBProperty(property));
            }
        }
    }

    public QName getElementName() {
        return this.elementName;
    }

    public void setElementName(QName elementName) {
        this.elementName = elementName;
    }

    public JAXBTypeAndAnnotation getType() {
        return this.type;
    }

    public List<JAXBProperty> getWrapperStyleDrilldown() {
        return this.wrapperStyleDrilldown;
    }
}

