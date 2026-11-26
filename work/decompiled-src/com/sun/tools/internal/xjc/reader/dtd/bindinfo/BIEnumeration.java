/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd.bindinfo;

import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.CClassInfoParent;
import com.sun.tools.internal.xjc.model.CEnumConstant;
import com.sun.tools.internal.xjc.model.CEnumLeafInfo;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIConversion;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIElement;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BindInfo;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMLocator;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import org.w3c.dom.Element;

public final class BIEnumeration
implements BIConversion {
    private final Element e;
    private final TypeUse xducer;

    private BIEnumeration(Element _e, TypeUse _xducer) {
        this.e = _e;
        this.xducer = _xducer;
    }

    @Override
    public String name() {
        return DOMUtil.getAttribute(this.e, "name");
    }

    @Override
    public TypeUse getTransducer() {
        return this.xducer;
    }

    static BIEnumeration create(Element dom, BindInfo parent) {
        return new BIEnumeration(dom, new CEnumLeafInfo(parent.model, null, new CClassInfoParent.Package(parent.getTargetPackage()), DOMUtil.getAttribute(dom, "name"), CBuiltinLeafInfo.STRING, BIEnumeration.buildMemberList(parent.model, dom), null, null, DOMLocator.getLocationInfo(dom)));
    }

    static BIEnumeration create(Element dom, BIElement parent) {
        return new BIEnumeration(dom, new CEnumLeafInfo(parent.parent.model, null, parent.clazz, DOMUtil.getAttribute(dom, "name"), CBuiltinLeafInfo.STRING, BIEnumeration.buildMemberList(parent.parent.model, dom), null, null, DOMLocator.getLocationInfo(dom)));
    }

    private static List<CEnumConstant> buildMemberList(Model model, Element dom) {
        ArrayList<CEnumConstant> r = new ArrayList<CEnumConstant>();
        String members = DOMUtil.getAttribute(dom, "members");
        if (members == null) {
            members = "";
        }
        StringTokenizer tokens = new StringTokenizer(members);
        while (tokens.hasMoreTokens()) {
            String token = tokens.nextToken();
            r.add(new CEnumConstant(model.getNameConverter().toConstantName(token), null, token, null, null, null));
        }
        return r;
    }
}

