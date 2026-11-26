/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.internalizer;

import com.sun.istack.internal.NotNull;
import com.sun.istack.internal.Nullable;
import com.sun.istack.internal.SAXParseException2;
import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.reader.internalizer.DOMForest;
import com.sun.tools.internal.xjc.reader.internalizer.Messages;
import com.sun.tools.internal.xjc.reader.internalizer.NamespaceContextImpl;
import com.sun.tools.internal.xjc.reader.internalizer.SCDBasedBindingSet;
import com.sun.tools.internal.xjc.util.DOMUtils;
import com.sun.xml.internal.bind.v2.util.EditDistance;
import com.sun.xml.internal.bind.v2.util.XmlFactory;
import com.sun.xml.internal.xsom.SCD;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

class Internalizer {
    private static final String WSDL_NS = "http://schemas.xmlsoap.org/wsdl/";
    private final XPath xpath;
    private final DOMForest forest;
    private ErrorReceiver errorHandler;
    private boolean enableSCD;
    private static final String EXTENSION_PREFIXES = "extensionBindingPrefixes";

    static SCDBasedBindingSet transform(DOMForest forest, boolean enableSCD, boolean disableSecureProcessing) {
        return new Internalizer(forest, enableSCD, disableSecureProcessing).transform();
    }

    private Internalizer(DOMForest forest, boolean enableSCD, boolean disableSecureProcessing) {
        this.errorHandler = forest.getErrorHandler();
        this.forest = forest;
        this.enableSCD = enableSCD;
        this.xpath = XmlFactory.createXPathFactory(disableSecureProcessing).newXPath();
    }

    private SCDBasedBindingSet transform() {
        HashMap<Element, List<Node>> targetNodes = new HashMap<Element, List<Node>>();
        SCDBasedBindingSet scd = new SCDBasedBindingSet(this.forest);
        for (Element jaxbBindings : this.forest.outerMostBindings) {
            this.buildTargetNodeMap(jaxbBindings, jaxbBindings, null, targetNodes, scd);
        }
        for (Element jaxbBindings : this.forest.outerMostBindings) {
            this.move(jaxbBindings, targetNodes);
        }
        return scd;
    }

    private void validate(Element bindings) {
        NamedNodeMap atts = bindings.getAttributes();
        for (int i = 0; i < atts.getLength(); ++i) {
            Attr a = (Attr)atts.item(i);
            if (a.getNamespaceURI() == null && !a.getLocalName().equals("node") && !a.getLocalName().equals("schemaLocation") && !a.getLocalName().equals("scd") && !a.getLocalName().equals("required") && !a.getLocalName().equals("multiple")) continue;
        }
    }

    private void buildTargetNodeMap(Element bindings, @NotNull Node inheritedTarget, @Nullable SCDBasedBindingSet.Target inheritedSCD, Map<Element, List<Node>> result, SCDBasedBindingSet scdResult) {
        Element[] children;
        String requiredAttr;
        Node target = inheritedTarget;
        ArrayList<Node> targetMultiple = null;
        this.validate(bindings);
        boolean required = true;
        boolean multiple = false;
        if (bindings.getAttribute("required") != null && ((requiredAttr = bindings.getAttribute("required")).equals("no") || requiredAttr.equals("false") || requiredAttr.equals("0"))) {
            required = false;
        }
        if (bindings.getAttribute("multiple") != null && ((requiredAttr = bindings.getAttribute("multiple")).equals("yes") || requiredAttr.equals("true") || requiredAttr.equals("1"))) {
            multiple = true;
        }
        if (bindings.getAttributeNode("schemaLocation") != null) {
            String schemaLocation = bindings.getAttribute("schemaLocation");
            if (schemaLocation.equals("*")) {
                for (String systemId : this.forest.listSystemIDs()) {
                    Element[] children2;
                    if (result.get(bindings) == null) {
                        result.put(bindings, new ArrayList());
                    }
                    result.get(bindings).add(this.forest.get(systemId).getDocumentElement());
                    for (Element value : children2 = DOMUtils.getChildElements(bindings, "http://java.sun.com/xml/ns/jaxb", "bindings")) {
                        this.buildTargetNodeMap(value, this.forest.get(systemId).getDocumentElement(), inheritedSCD, result, scdResult);
                    }
                }
                return;
            }
            try {
                URL loc = new URL(new URL(this.forest.getSystemId(bindings.getOwnerDocument())), schemaLocation);
                schemaLocation = loc.toExternalForm();
                target = this.forest.get(schemaLocation);
                if (target == null && loc.getProtocol().startsWith("file")) {
                    File f = new File(loc.getFile());
                    schemaLocation = new File(f.getCanonicalPath()).toURI().toString();
                }
            } catch (MalformedURLException loc) {
            } catch (IOException e) {
                Logger.getLogger(Internalizer.class.getName()).log(Level.FINEST, e.getLocalizedMessage());
            }
            target = this.forest.get(schemaLocation);
            if (target == null) {
                this.reportError(bindings, Messages.format("Internalizer.IncorrectSchemaReference", schemaLocation, EditDistance.findNearest(schemaLocation, this.forest.listSystemIDs())));
                return;
            }
            target = ((Document)target).getDocumentElement();
        }
        if (bindings.getAttributeNode("node") != null) {
            NodeList nlst;
            String nodeXPath = bindings.getAttribute("node");
            try {
                this.xpath.setNamespaceContext(new NamespaceContextImpl(bindings));
                nlst = (NodeList)this.xpath.evaluate(nodeXPath, target, XPathConstants.NODESET);
            } catch (XPathExpressionException e) {
                if (required) {
                    this.reportError(bindings, Messages.format("Internalizer.XPathEvaluationError", e.getMessage()), e);
                    return;
                }
                return;
            }
            if (nlst.getLength() == 0) {
                if (required) {
                    this.reportError(bindings, Messages.format("Internalizer.XPathEvaluatesToNoTarget", nodeXPath));
                }
                return;
            }
            if (nlst.getLength() != 1) {
                if (!multiple) {
                    this.reportError(bindings, Messages.format("Internalizer.XPathEvaulatesToTooManyTargets", nodeXPath, nlst.getLength()));
                    return;
                }
                if (targetMultiple == null) {
                    targetMultiple = new ArrayList<Node>();
                }
                for (int i = 0; i < nlst.getLength(); ++i) {
                    targetMultiple.add(nlst.item(i));
                }
            }
            if (!multiple || nlst.getLength() == 1) {
                Node rnode = nlst.item(0);
                if (!(rnode instanceof Element)) {
                    this.reportError(bindings, Messages.format("Internalizer.XPathEvaluatesToNonElement", nodeXPath));
                    return;
                }
                if (!this.forest.logic.checkIfValidTargetNode(this.forest, bindings, (Element)rnode)) {
                    this.reportError(bindings, Messages.format("Internalizer.XPathEvaluatesToNonSchemaElement", nodeXPath, rnode.getNodeName()));
                    return;
                }
                target = rnode;
            } else {
                for (Node rnode : targetMultiple) {
                    if (!(rnode instanceof Element)) {
                        this.reportError(bindings, Messages.format("Internalizer.XPathEvaluatesToNonElement", nodeXPath));
                        return;
                    }
                    if (this.forest.logic.checkIfValidTargetNode(this.forest, bindings, (Element)rnode)) continue;
                    this.reportError(bindings, Messages.format("Internalizer.XPathEvaluatesToNonSchemaElement", nodeXPath, rnode.getNodeName()));
                    return;
                }
            }
        }
        if (bindings.getAttributeNode("scd") != null) {
            String scdPath = bindings.getAttribute("scd");
            if (!this.enableSCD) {
                this.reportError(bindings, Messages.format("SCD_NOT_ENABLED", new Object[0]));
                this.enableSCD = true;
            }
            try {
                inheritedSCD = scdResult.createNewTarget(inheritedSCD, bindings, SCD.create(scdPath, new NamespaceContextImpl(bindings)));
            } catch (ParseException e) {
                this.reportError(bindings, Messages.format("ERR_SCD_EVAL", e.getMessage()), e);
                return;
            }
        }
        if (inheritedSCD != null) {
            inheritedSCD.addBinidng(bindings);
        } else if (!multiple || targetMultiple == null) {
            if (result.get(bindings) == null) {
                result.put(bindings, new ArrayList());
            }
            result.get(bindings).add(target);
        } else {
            for (Node rnode : targetMultiple) {
                if (result.get(bindings) == null) {
                    result.put(bindings, new ArrayList());
                }
                result.get(bindings).add(rnode);
            }
        }
        for (Element value : children = DOMUtils.getChildElements(bindings, "http://java.sun.com/xml/ns/jaxb", "bindings")) {
            if (!multiple || targetMultiple == null) {
                this.buildTargetNodeMap(value, target, inheritedSCD, result, scdResult);
                continue;
            }
            for (Node rnode : targetMultiple) {
                this.buildTargetNodeMap(value, rnode, inheritedSCD, result, scdResult);
            }
        }
    }

    private void move(Element bindings, Map<Element, List<Node>> targetNodes) {
        List<Node> nodelist = targetNodes.get(bindings);
        if (nodelist == null) {
            return;
        }
        for (Node target : nodelist) {
            if (target == null) {
                return;
            }
            for (Element item : DOMUtils.getChildElements(bindings)) {
                String localName = item.getLocalName();
                if ("bindings".equals(localName)) {
                    this.move(item, targetNodes);
                    continue;
                }
                if ("globalBindings".equals(localName)) {
                    Element root = this.forest.getOneDocument().getDocumentElement();
                    if (root.getNamespaceURI().equals(WSDL_NS)) {
                        NodeList elements = root.getElementsByTagNameNS("http://www.w3.org/2001/XMLSchema", "schema");
                        if (elements == null || elements.getLength() < 1) {
                            this.reportError(item, Messages.format("Internalizer.OrphanedCustomization", item.getNodeName()));
                            return;
                        }
                        this.moveUnder(item, (Element)elements.item(0));
                        continue;
                    }
                    this.moveUnder(item, root);
                    continue;
                }
                if (!(target instanceof Element)) {
                    this.reportError(item, Messages.format("Internalizer.ContextNodeIsNotElement", new Object[0]));
                    return;
                }
                if (!this.forest.logic.checkIfValidTargetNode(this.forest, item, (Element)target)) {
                    this.reportError(item, Messages.format("Internalizer.OrphanedCustomization", item.getNodeName()));
                    return;
                }
                this.moveUnder(item, (Element)target);
            }
        }
    }

    private void moveUnder(Element decl, Element target) {
        Element realTarget = this.forest.logic.refineTarget(target);
        this.declExtensionNamespace(decl, target);
        Element p = decl;
        HashSet<String> inscopes = new HashSet<String>();
        while (true) {
            NamedNodeMap atts = p.getAttributes();
            for (int i = 0; i < atts.getLength(); ++i) {
                String prefix;
                Attr a = (Attr)atts.item(i);
                if (!"http://www.w3.org/2000/xmlns/".equals(a.getNamespaceURI()) || !inscopes.add(prefix = a.getName().indexOf(58) == -1 ? "" : a.getLocalName()) || p == decl) continue;
                decl.setAttributeNodeNS((Attr)a.cloneNode(true));
            }
            if (p.getParentNode() instanceof Document) break;
            p = (Element)p.getParentNode();
        }
        if (!inscopes.contains("")) {
            decl.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns", "");
        }
        if (realTarget.getOwnerDocument() != decl.getOwnerDocument()) {
            Element original = decl;
            decl = (Element)realTarget.getOwnerDocument().importNode(decl, true);
            this.copyLocators(original, decl);
        }
        realTarget.appendChild(decl);
    }

    private void declExtensionNamespace(Element decl, Element target) {
        if (!"http://java.sun.com/xml/ns/jaxb".equals(decl.getNamespaceURI())) {
            this.declareExtensionNamespace(target, decl.getNamespaceURI());
        }
        NodeList lst = decl.getChildNodes();
        for (int i = 0; i < lst.getLength(); ++i) {
            Node n = lst.item(i);
            if (!(n instanceof Element)) continue;
            this.declExtensionNamespace((Element)n, target);
        }
    }

    private void declareExtensionNamespace(Element target, String nsUri) {
        Element root = target.getOwnerDocument().getDocumentElement();
        Attr att = root.getAttributeNodeNS("http://java.sun.com/xml/ns/jaxb", EXTENSION_PREFIXES);
        if (att == null) {
            String jaxbPrefix = this.allocatePrefix(root, "http://java.sun.com/xml/ns/jaxb");
            att = target.getOwnerDocument().createAttributeNS("http://java.sun.com/xml/ns/jaxb", jaxbPrefix + ':' + EXTENSION_PREFIXES);
            root.setAttributeNodeNS(att);
        }
        String prefix = this.allocatePrefix(root, nsUri);
        if (att.getValue().indexOf(prefix) == -1) {
            att.setValue(att.getValue() + ' ' + prefix);
        }
    }

    private String allocatePrefix(Element e, String nsUri) {
        String prefix;
        NamedNodeMap atts = e.getAttributes();
        for (int i = 0; i < atts.getLength(); ++i) {
            Attr a = (Attr)atts.item(i);
            if (!"http://www.w3.org/2000/xmlns/".equals(a.getNamespaceURI()) || a.getName().indexOf(58) == -1 || !a.getValue().equals(nsUri)) continue;
            return a.getLocalName();
        }
        while (e.getAttributeNodeNS("http://www.w3.org/2000/xmlns/", prefix = "p" + (int)(Math.random() * 1000000.0) + '_') != null) {
        }
        e.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:" + prefix, nsUri);
        return prefix;
    }

    private void copyLocators(Element src, Element dst) {
        this.forest.locatorTable.storeStartLocation(dst, this.forest.locatorTable.getStartLocation(src));
        this.forest.locatorTable.storeEndLocation(dst, this.forest.locatorTable.getEndLocation(src));
        Element[] srcChilds = DOMUtils.getChildElements(src);
        Element[] dstChilds = DOMUtils.getChildElements(dst);
        for (int i = 0; i < srcChilds.length; ++i) {
            this.copyLocators(srcChilds[i], dstChilds[i]);
        }
    }

    private void reportError(Element errorSource, String formattedMsg) {
        this.reportError(errorSource, formattedMsg, null);
    }

    private void reportError(Element errorSource, String formattedMsg, Exception nestedException) {
        SAXParseException2 e = new SAXParseException2(formattedMsg, this.forest.locatorTable.getStartLocation(errorSource), nestedException);
        this.errorHandler.error(e);
    }
}

