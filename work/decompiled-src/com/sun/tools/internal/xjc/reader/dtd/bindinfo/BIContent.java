/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd.bindinfo;

import com.sun.codemodel.internal.JClass;
import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.generator.bean.field.FieldRenderer;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIElement;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMUtil;
import java.util.ArrayList;
import org.w3c.dom.Element;

public class BIContent {
    protected final Element element;
    protected final BIElement parent;
    private final Options opts;

    private BIContent(Element e, BIElement _parent) {
        this.element = e;
        this.parent = _parent;
        this.opts = this.parent.parent.model.options;
    }

    public final FieldRenderer getRealization() {
        String v = DOMUtil.getAttribute(this.element, "collection");
        if (v == null) {
            return null;
        }
        if ((v = v.trim()).equals("array")) {
            return this.opts.getFieldRendererFactory().getArray();
        }
        if (v.equals("list")) {
            return this.opts.getFieldRendererFactory().getList(this.parent.parent.codeModel.ref(ArrayList.class));
        }
        throw new InternalError("unexpected collection value: " + v);
    }

    public final String getPropertyName() {
        String r = DOMUtil.getAttribute(this.element, "property");
        if (r != null) {
            return r;
        }
        return DOMUtil.getAttribute(this.element, "name");
    }

    public final JClass getType() {
        try {
            String type = DOMUtil.getAttribute(this.element, "supertype");
            if (type == null) {
                return null;
            }
            int idx = type.lastIndexOf(46);
            if (idx < 0) {
                return this.parent.parent.codeModel.ref(type);
            }
            return this.parent.parent.getTargetPackage().ref(type);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError(e.getMessage());
        }
    }

    static BIContent create(Element e, BIElement _parent) {
        return new BIContent(e, _parent);
    }
}

