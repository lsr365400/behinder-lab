/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.modeler.wsdl;

import com.sun.tools.internal.ws.api.wsdl.TWSDLExtensible;
import com.sun.tools.internal.ws.api.wsdl.TWSDLExtension;
import com.sun.tools.internal.ws.processor.generator.Names;
import com.sun.tools.internal.ws.processor.model.Fault;
import com.sun.tools.internal.ws.processor.model.Operation;
import com.sun.tools.internal.ws.processor.model.Port;
import com.sun.tools.internal.ws.processor.model.java.JavaException;
import com.sun.tools.internal.ws.processor.modeler.Modeler;
import com.sun.tools.internal.ws.resources.ModelerMessages;
import com.sun.tools.internal.ws.wscompile.AbortException;
import com.sun.tools.internal.ws.wscompile.ErrorReceiver;
import com.sun.tools.internal.ws.wscompile.ErrorReceiverFilter;
import com.sun.tools.internal.ws.wscompile.WsimportOptions;
import com.sun.tools.internal.ws.wsdl.document.BindingFault;
import com.sun.tools.internal.ws.wsdl.document.BindingOperation;
import com.sun.tools.internal.ws.wsdl.document.Kinds;
import com.sun.tools.internal.ws.wsdl.document.Message;
import com.sun.tools.internal.ws.wsdl.document.MessagePart;
import com.sun.tools.internal.ws.wsdl.document.OperationStyle;
import com.sun.tools.internal.ws.wsdl.document.WSDLDocument;
import com.sun.tools.internal.ws.wsdl.document.jaxws.JAXWSBinding;
import com.sun.tools.internal.ws.wsdl.document.mime.MIMEContent;
import com.sun.tools.internal.ws.wsdl.document.mime.MIMEMultipartRelated;
import com.sun.tools.internal.ws.wsdl.document.mime.MIMEPart;
import com.sun.tools.internal.ws.wsdl.document.schema.SchemaKinds;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPBinding;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPBody;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPFault;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPHeader;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPOperation;
import com.sun.tools.internal.ws.wsdl.framework.Entity;
import com.sun.tools.internal.ws.wsdl.framework.GloballyKnown;
import com.sun.tools.internal.ws.wsdl.framework.NoSuchEntityException;
import com.sun.tools.internal.ws.wsdl.parser.MetadataFinder;
import com.sun.tools.internal.ws.wsdl.parser.WSDLParser;
import com.sun.xml.internal.ws.spi.db.BindingHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import javax.xml.namespace.QName;
import org.xml.sax.helpers.LocatorImpl;

public abstract class WSDLModelerBase
implements Modeler {
    protected final ErrorReceiverFilter errReceiver;
    protected final WsimportOptions options;
    protected MetadataFinder forest;
    int numPasses = 0;
    protected static final String OPERATION_HAS_VOID_RETURN_TYPE = "com.sun.xml.internal.ws.processor.modeler.wsdl.operationHasVoidReturnType";
    protected static final String WSDL_PARAMETER_ORDER = "com.sun.xml.internal.ws.processor.modeler.wsdl.parameterOrder";
    public static final String WSDL_RESULT_PARAMETER = "com.sun.xml.internal.ws.processor.modeler.wsdl.resultParameter";
    public static final String MESSAGE_HAS_MIME_MULTIPART_RELATED_BINDING = "com.sun.xml.internal.ws.processor.modeler.wsdl.mimeMultipartRelatedBinding";
    protected ProcessSOAPOperationInfo info;
    private Set _conflictingClassNames;
    protected Map<String, JavaException> _javaExceptions;
    protected Map _faultTypeToStructureMap;
    protected Map<QName, Port> _bindingNameToPortMap;
    private final Set<String> reqResNames = new HashSet<String>();
    protected WSDLParser parser;
    protected WSDLDocument document;
    protected static final LocatorImpl NULL_LOCATOR = new LocatorImpl();

    public WSDLModelerBase(WsimportOptions options, ErrorReceiver receiver, MetadataFinder forest) {
        this.options = options;
        this.errReceiver = new ErrorReceiverFilter(receiver);
        this.forest = forest;
    }

    protected void applyPortMethodCustomization(Port port, com.sun.tools.internal.ws.wsdl.document.Port wsdlPort) {
        String portMethodName;
        if (this.isProvider(wsdlPort)) {
            return;
        }
        JAXWSBinding jaxwsBinding = (JAXWSBinding)WSDLModelerBase.getExtensionOfType(wsdlPort, JAXWSBinding.class);
        String string = jaxwsBinding != null ? (jaxwsBinding.getMethodName() != null ? jaxwsBinding.getMethodName().getName() : null) : (portMethodName = null);
        if (portMethodName != null) {
            port.setPortGetter(portMethodName);
        } else {
            portMethodName = Names.getPortName(port);
            portMethodName = BindingHelper.mangleNameToClassName(portMethodName);
            port.setPortGetter("get" + portMethodName);
        }
    }

    protected boolean isProvider(com.sun.tools.internal.ws.wsdl.document.Port wsdlPort) {
        Boolean isProvider;
        JAXWSBinding portCustomization = (JAXWSBinding)WSDLModelerBase.getExtensionOfType(wsdlPort, JAXWSBinding.class);
        Boolean bl = isProvider = portCustomization != null ? portCustomization.isProvider() : null;
        if (isProvider != null) {
            return isProvider;
        }
        JAXWSBinding jaxwsGlobalCustomization = (JAXWSBinding)WSDLModelerBase.getExtensionOfType(this.document.getDefinitions(), JAXWSBinding.class);
        Boolean bl2 = isProvider = jaxwsGlobalCustomization != null ? jaxwsGlobalCustomization.isProvider() : null;
        if (isProvider != null) {
            return isProvider;
        }
        return false;
    }

    protected SOAPBody getSOAPRequestBody() {
        SOAPBody requestBody = (SOAPBody)this.getAnyExtensionOfType(this.info.bindingOperation.getInput(), SOAPBody.class);
        if (requestBody == null) {
            this.error(this.info.bindingOperation.getInput(), ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_INPUT_MISSING_SOAP_BODY(this.info.bindingOperation.getName()));
        }
        return requestBody;
    }

    protected boolean isRequestMimeMultipart() {
        for (TWSDLExtension extension : this.info.bindingOperation.getInput().extensions()) {
            if (!extension.getClass().equals(MIMEMultipartRelated.class)) continue;
            return true;
        }
        return false;
    }

    protected boolean isResponseMimeMultipart() {
        for (TWSDLExtension extension : this.info.bindingOperation.getOutput().extensions()) {
            if (!extension.getClass().equals(MIMEMultipartRelated.class)) continue;
            return true;
        }
        return false;
    }

    protected SOAPBody getSOAPResponseBody() {
        SOAPBody responseBody = (SOAPBody)this.getAnyExtensionOfType(this.info.bindingOperation.getOutput(), SOAPBody.class);
        if (responseBody == null) {
            this.error(this.info.bindingOperation.getOutput(), ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_OUTPUT_MISSING_SOAP_BODY(this.info.bindingOperation.getName()));
        }
        return responseBody;
    }

    protected Message getOutputMessage() {
        if (this.info.portTypeOperation.getOutput() == null) {
            return null;
        }
        return this.info.portTypeOperation.getOutput().resolveMessage(this.info.document);
    }

    protected Message getInputMessage() {
        return this.info.portTypeOperation.getInput().resolveMessage(this.info.document);
    }

    protected List<MessagePart> getMessageParts(SOAPBody body, Message message, boolean isInput) {
        String bodyParts = body.getParts();
        ArrayList<MessagePart> partsList = new ArrayList<MessagePart>();
        ArrayList<MessagePart> parts = new ArrayList<MessagePart>();
        List<MessagePart> mimeParts = isInput ? this.getMimeContentParts(message, this.info.bindingOperation.getInput()) : this.getMimeContentParts(message, this.info.bindingOperation.getOutput());
        if (bodyParts != null) {
            StringTokenizer in = new StringTokenizer(bodyParts.trim(), " ");
            while (in.hasMoreTokens()) {
                String part = in.nextToken();
                MessagePart mPart = message.getPart(part);
                if (null == mPart) {
                    this.error(message, ModelerMessages.WSDLMODELER_ERROR_PARTS_NOT_FOUND(part, message.getName()));
                }
                mPart.setBindingExtensibilityElementKind(1);
                partsList.add(mPart);
            }
        } else {
            for (MessagePart mPart : message.getParts()) {
                if (!mimeParts.contains(mPart)) {
                    mPart.setBindingExtensibilityElementKind(1);
                }
                partsList.add(mPart);
            }
        }
        for (MessagePart mPart : message.getParts()) {
            if (mimeParts.contains(mPart)) {
                mPart.setBindingExtensibilityElementKind(5);
                parts.add(mPart);
                continue;
            }
            if (!partsList.contains(mPart)) continue;
            mPart.setBindingExtensibilityElementKind(1);
            parts.add(mPart);
        }
        return parts;
    }

    protected List<MessagePart> getMimeContentParts(Message message, TWSDLExtensible ext) {
        ArrayList<MessagePart> mimeContentParts = new ArrayList<MessagePart>();
        for (MIMEPart mimePart : this.getMimeParts(ext)) {
            MessagePart part = this.getMimeContentPart(message, mimePart);
            if (part == null) continue;
            mimeContentParts.add(part);
        }
        return mimeContentParts;
    }

    protected boolean validateMimeParts(Iterable<MIMEPart> mimeParts) {
        boolean gotRootPart = false;
        ArrayList<MIMEContent> mimeContents = new ArrayList<MIMEContent>();
        for (MIMEPart mPart : mimeParts) {
            for (TWSDLExtension obj : mPart.extensions()) {
                if (obj instanceof SOAPBody) {
                    if (gotRootPart) {
                        this.warning(mPart, ModelerMessages.MIMEMODELER_INVALID_MIME_PART_MORE_THAN_ONE_SOAP_BODY(this.info.operation.getName().getLocalPart()));
                        return false;
                    }
                    gotRootPart = true;
                    continue;
                }
                if (!(obj instanceof MIMEContent)) continue;
                mimeContents.add((MIMEContent)obj);
            }
            if (!this.validateMimeContentPartNames(mimeContents)) {
                return false;
            }
            if (mPart.getName() == null) continue;
            this.warning(mPart, ModelerMessages.MIMEMODELER_INVALID_MIME_PART_NAME_NOT_ALLOWED(this.info.portTypeOperation.getName()));
        }
        return true;
    }

    private MessagePart getMimeContentPart(Message message, MIMEPart part) {
        Iterator<MIMEContent> iterator2 = this.getMimeContents(part).iterator();
        if (iterator2.hasNext()) {
            MIMEContent mimeContent = iterator2.next();
            String mimeContentPartName = mimeContent.getPart();
            MessagePart mPart = message.getPart(mimeContentPartName);
            if (null == mPart) {
                this.error(mimeContent, ModelerMessages.WSDLMODELER_ERROR_PARTS_NOT_FOUND(mimeContentPartName, message.getName()));
            }
            mPart.setBindingExtensibilityElementKind(5);
            return mPart;
        }
        return null;
    }

    protected List<String> getAlternateMimeTypes(List<MIMEContent> mimeContents) {
        ArrayList<String> mimeTypes = new ArrayList<String>();
        for (MIMEContent mimeContent : mimeContents) {
            String mimeType = this.getMimeContentType(mimeContent);
            if (mimeTypes.contains(mimeType)) continue;
            mimeTypes.add(mimeType);
        }
        return mimeTypes;
    }

    private boolean validateMimeContentPartNames(List<MIMEContent> mimeContents) {
        for (MIMEContent mimeContent : mimeContents) {
            String mimeContnetPart = this.getMimeContentPartName(mimeContent);
            if (mimeContnetPart != null) continue;
            this.warning(mimeContent, ModelerMessages.MIMEMODELER_INVALID_MIME_CONTENT_MISSING_PART_ATTRIBUTE(this.info.operation.getName().getLocalPart()));
            return false;
        }
        return true;
    }

    protected Iterable<MIMEPart> getMimeParts(TWSDLExtensible ext) {
        MIMEMultipartRelated multiPartRelated = (MIMEMultipartRelated)this.getAnyExtensionOfType(ext, MIMEMultipartRelated.class);
        if (multiPartRelated == null) {
            return Collections.emptyList();
        }
        return multiPartRelated.getParts();
    }

    protected List<MIMEContent> getMimeContents(MIMEPart part) {
        ArrayList<MIMEContent> mimeContents = new ArrayList<MIMEContent>();
        for (TWSDLExtension mimeContent : part.extensions()) {
            if (!(mimeContent instanceof MIMEContent)) continue;
            mimeContents.add((MIMEContent)mimeContent);
        }
        return mimeContents;
    }

    private String getMimeContentPartName(MIMEContent mimeContent) {
        return mimeContent.getPart();
    }

    private String getMimeContentType(MIMEContent mimeContent) {
        String mimeType = mimeContent.getType();
        if (mimeType == null) {
            this.error(mimeContent, ModelerMessages.MIMEMODELER_INVALID_MIME_CONTENT_MISSING_TYPE_ATTRIBUTE(this.info.operation.getName().getLocalPart()));
        }
        return mimeType;
    }

    protected boolean isStyleAndPartMatch(SOAPOperation soapOperation, MessagePart part) {
        return !(soapOperation != null && soapOperation.getStyle() != null ? soapOperation.isDocument() && part.getDescriptorKind() != SchemaKinds.XSD_ELEMENT || soapOperation.isRPC() && part.getDescriptorKind() != SchemaKinds.XSD_TYPE : this.info.soapBinding.isDocument() && part.getDescriptorKind() != SchemaKinds.XSD_ELEMENT || this.info.soapBinding.isRPC() && part.getDescriptorKind() != SchemaKinds.XSD_TYPE);
    }

    protected String getRequestNamespaceURI(SOAPBody body) {
        String namespaceURI = body.getNamespace();
        if (namespaceURI == null) {
            if (this.options.isExtensionMode()) {
                return this.info.modelPort.getName().getNamespaceURI();
            }
            this.error(body, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_INPUT_SOAP_BODY_MISSING_NAMESPACE(this.info.bindingOperation.getName()));
        }
        return namespaceURI;
    }

    protected String getResponseNamespaceURI(SOAPBody body) {
        String namespaceURI = body.getNamespace();
        if (namespaceURI == null) {
            if (this.options.isExtensionMode()) {
                return this.info.modelPort.getName().getNamespaceURI();
            }
            this.error(body, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_OUTPUT_SOAP_BODY_MISSING_NAMESPACE(this.info.bindingOperation.getName()));
        }
        return namespaceURI;
    }

    protected List<SOAPHeader> getHeaderExtensions(TWSDLExtensible extensible) {
        ArrayList<SOAPHeader> headerList = new ArrayList<SOAPHeader>();
        for (TWSDLExtension tWSDLExtension : extensible.extensions()) {
            if (tWSDLExtension.getClass() == MIMEMultipartRelated.class) {
                for (MIMEPart part : ((MIMEMultipartRelated)tWSDLExtension).getParts()) {
                    boolean isRootPart = this.isRootPart(part);
                    for (TWSDLExtension obj : part.extensions()) {
                        if (!(obj instanceof SOAPHeader)) continue;
                        if (!isRootPart) {
                            this.warning((Entity)((Object)obj), ModelerMessages.MIMEMODELER_WARNING_IGNORINGINVALID_HEADER_PART_NOT_DECLARED_IN_ROOT_PART(this.info.bindingOperation.getName()));
                            return new ArrayList<SOAPHeader>();
                        }
                        headerList.add((SOAPHeader)obj);
                    }
                }
                continue;
            }
            if (!(tWSDLExtension instanceof SOAPHeader)) continue;
            headerList.add((SOAPHeader)tWSDLExtension);
        }
        return headerList;
    }

    private boolean isRootPart(MIMEPart part) {
        for (TWSDLExtension twsdlExtension : part.extensions()) {
            if (!(twsdlExtension instanceof SOAPBody)) continue;
            return true;
        }
        return false;
    }

    protected Set getDuplicateFaultNames() {
        HashSet<QName> faultNames = new HashSet<QName>();
        HashSet<QName> duplicateNames = new HashSet<QName>();
        for (BindingFault bindingFault : this.info.bindingOperation.faults()) {
            String faultName;
            String faultNamespaceURI;
            QName faultQName;
            Message faultMessage;
            SOAPFault soapFault;
            com.sun.tools.internal.ws.wsdl.document.Fault portTypeFault = null;
            for (com.sun.tools.internal.ws.wsdl.document.Fault aFault : this.info.portTypeOperation.faults()) {
                if (!aFault.getName().equals(bindingFault.getName())) continue;
                if (portTypeFault != null) {
                    this.error(bindingFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_NOT_UNIQUE(bindingFault.getName(), this.info.bindingOperation.getName()));
                    continue;
                }
                portTypeFault = aFault;
            }
            if (portTypeFault == null) {
                this.error(bindingFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_NOT_FOUND(bindingFault.getName(), this.info.bindingOperation.getName()));
            }
            if ((soapFault = (SOAPFault)WSDLModelerBase.getExtensionOfType(bindingFault, SOAPFault.class)) == null) {
                if (this.options.isExtensionMode()) {
                    this.warning(bindingFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_OUTPUT_MISSING_SOAP_FAULT(bindingFault.getName(), this.info.bindingOperation.getName()));
                } else {
                    this.error(bindingFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_OUTPUT_MISSING_SOAP_FAULT(bindingFault.getName(), this.info.bindingOperation.getName()));
                }
            }
            if ((faultMessage = portTypeFault.resolveMessage(this.info.document)).getParts().isEmpty()) {
                this.error(faultMessage, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_EMPTY_MESSAGE(bindingFault.getName(), faultMessage.getName()));
            }
            if (!this.options.isExtensionMode() && soapFault != null && soapFault.getNamespace() != null) {
                this.warning(soapFault, ModelerMessages.WSDLMODELER_WARNING_R_2716_R_2726("soapbind:fault", soapFault.getName()));
            }
            if (faultNames.contains(faultQName = new QName(faultNamespaceURI = soapFault != null && soapFault.getNamespace() != null ? soapFault.getNamespace() : portTypeFault.getMessage().getNamespaceURI(), faultName = faultMessage.getName()))) {
                duplicateNames.add(faultQName);
                continue;
            }
            faultNames.add(faultQName);
        }
        return duplicateNames;
    }

    protected boolean validateBodyParts(BindingOperation operation) {
        List<MessagePart> outputParts;
        boolean isRequestResponse = this.info.portTypeOperation.getStyle() == OperationStyle.REQUEST_RESPONSE;
        List<MessagePart> inputParts = this.getMessageParts(this.getSOAPRequestBody(), this.getInputMessage(), true);
        if (!this.validateStyleAndPart(operation, inputParts)) {
            return false;
        }
        return !isRequestResponse || this.validateStyleAndPart(operation, outputParts = this.getMessageParts(this.getSOAPResponseBody(), this.getOutputMessage(), false));
    }

    private boolean validateStyleAndPart(BindingOperation operation, List<MessagePart> parts) {
        SOAPOperation soapOperation = (SOAPOperation)WSDLModelerBase.getExtensionOfType(operation, SOAPOperation.class);
        for (MessagePart part : parts) {
            if (part.getBindingExtensibilityElementKind() != 1 || this.isStyleAndPartMatch(soapOperation, part)) continue;
            return false;
        }
        return true;
    }

    protected String getLiteralJavaMemberName(Fault fault) {
        QName memberName = fault.getElementName();
        String javaMemberName = fault.getJavaMemberName();
        if (javaMemberName == null) {
            javaMemberName = memberName.getLocalPart();
        }
        return javaMemberName;
    }

    protected List<MIMEContent> getMimeContents(TWSDLExtensible ext, Message message, String name) {
        for (MIMEPart mimePart : this.getMimeParts(ext)) {
            List<MIMEContent> mimeContents = this.getMimeContents(mimePart);
            for (MIMEContent mimeContent : mimeContents) {
                if (!mimeContent.getPart().equals(name)) continue;
                return mimeContents;
            }
        }
        return null;
    }

    protected String makePackageQualified(String s) {
        if (s.indexOf(".") != -1) {
            return s;
        }
        if (this.options.defaultPackage != null && !this.options.defaultPackage.equals("")) {
            return this.options.defaultPackage + "." + s;
        }
        return s;
    }

    protected String getUniqueName(com.sun.tools.internal.ws.wsdl.document.Operation operation, boolean hasOverloadedOperations) {
        if (hasOverloadedOperations) {
            return operation.getUniqueKey().replace(' ', '_');
        }
        return operation.getName();
    }

    protected static QName getQNameOf(GloballyKnown entity) {
        return new QName(entity.getDefining().getTargetNamespaceURI(), entity.getName());
    }

    protected static TWSDLExtension getExtensionOfType(TWSDLExtensible extensible, Class type) {
        for (TWSDLExtension tWSDLExtension : extensible.extensions()) {
            if (!tWSDLExtension.getClass().equals(type)) continue;
            return tWSDLExtension;
        }
        return null;
    }

    protected TWSDLExtension getAnyExtensionOfType(TWSDLExtensible extensible, Class type) {
        if (extensible == null) {
            return null;
        }
        for (TWSDLExtension tWSDLExtension : extensible.extensions()) {
            if (tWSDLExtension.getClass().equals(type)) {
                return tWSDLExtension;
            }
            if (!tWSDLExtension.getClass().equals(MIMEMultipartRelated.class) || !type.equals(SOAPBody.class) && !type.equals(MIMEContent.class) && !type.equals(MIMEPart.class)) continue;
            for (MIMEPart part : ((MIMEMultipartRelated)tWSDLExtension).getParts()) {
                TWSDLExtension extn = WSDLModelerBase.getExtensionOfType(part, type);
                if (extn == null) continue;
                return extn;
            }
        }
        return null;
    }

    protected static Message findMessage(QName messageName, WSDLDocument document) {
        Message message = null;
        try {
            message = (Message)document.find(Kinds.MESSAGE, messageName);
        } catch (NoSuchEntityException noSuchEntityException) {
            // empty catch block
        }
        return message;
    }

    protected static boolean tokenListContains(String tokenList, String target) {
        if (tokenList == null) {
            return false;
        }
        StringTokenizer tokenizer = new StringTokenizer(tokenList, " ");
        while (tokenizer.hasMoreTokens()) {
            String s = tokenizer.nextToken();
            if (!target.equals(s)) continue;
            return true;
        }
        return false;
    }

    protected String getUniqueClassName(String className) {
        int cnt = 2;
        String uniqueName = className;
        while (this.reqResNames.contains(uniqueName.toLowerCase(Locale.ENGLISH))) {
            uniqueName = className + cnt;
            ++cnt;
        }
        this.reqResNames.add(uniqueName.toLowerCase(Locale.ENGLISH));
        return uniqueName;
    }

    protected boolean isConflictingClassName(String name) {
        if (this._conflictingClassNames == null) {
            return false;
        }
        return this._conflictingClassNames.contains(name);
    }

    protected boolean isConflictingServiceClassName(String name) {
        return this.isConflictingClassName(name);
    }

    protected boolean isConflictingStubClassName(String name) {
        return this.isConflictingClassName(name);
    }

    protected boolean isConflictingTieClassName(String name) {
        return this.isConflictingClassName(name);
    }

    protected boolean isConflictingPortClassName(String name) {
        return this.isConflictingClassName(name);
    }

    protected boolean isConflictingExceptionClassName(String name) {
        return this.isConflictingClassName(name);
    }

    protected void warning(Entity entity, String message) {
        if (this.numPasses > 1) {
            return;
        }
        if (entity == null) {
            this.errReceiver.warning(null, message);
        } else {
            this.errReceiver.warning(entity.getLocator(), message);
        }
    }

    protected void error(Entity entity, String message) {
        if (entity == null) {
            this.errReceiver.error(null, message);
        } else {
            this.errReceiver.error(entity.getLocator(), message);
        }
        throw new AbortException();
    }

    public static class ProcessSOAPOperationInfo {
        public Port modelPort;
        public com.sun.tools.internal.ws.wsdl.document.Port port;
        public com.sun.tools.internal.ws.wsdl.document.Operation portTypeOperation;
        public BindingOperation bindingOperation;
        public SOAPBinding soapBinding;
        public WSDLDocument document;
        public boolean hasOverloadedOperations;
        public Map headers;
        public Operation operation;

        public ProcessSOAPOperationInfo(Port modelPort, com.sun.tools.internal.ws.wsdl.document.Port port, com.sun.tools.internal.ws.wsdl.document.Operation portTypeOperation, BindingOperation bindingOperation, SOAPBinding soapBinding, WSDLDocument document, boolean hasOverloadedOperations, Map headers) {
            this.modelPort = modelPort;
            this.port = port;
            this.portTypeOperation = portTypeOperation;
            this.bindingOperation = bindingOperation;
            this.soapBinding = soapBinding;
            this.document = document;
            this.hasOverloadedOperations = hasOverloadedOperations;
            this.headers = headers;
        }
    }
}

