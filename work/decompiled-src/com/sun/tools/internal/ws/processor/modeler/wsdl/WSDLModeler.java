/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.modeler.wsdl;

import com.sun.codemodel.internal.JClass;
import com.sun.istack.internal.NotNull;
import com.sun.istack.internal.SAXParseException2;
import com.sun.tools.internal.ws.api.wsdl.TWSDLExtensible;
import com.sun.tools.internal.ws.processor.generator.Names;
import com.sun.tools.internal.ws.processor.model.AsyncOperation;
import com.sun.tools.internal.ws.processor.model.AsyncOperationType;
import com.sun.tools.internal.ws.processor.model.Block;
import com.sun.tools.internal.ws.processor.model.Fault;
import com.sun.tools.internal.ws.processor.model.Model;
import com.sun.tools.internal.ws.processor.model.ModelException;
import com.sun.tools.internal.ws.processor.model.ModelObject;
import com.sun.tools.internal.ws.processor.model.Operation;
import com.sun.tools.internal.ws.processor.model.Parameter;
import com.sun.tools.internal.ws.processor.model.Port;
import com.sun.tools.internal.ws.processor.model.Request;
import com.sun.tools.internal.ws.processor.model.Response;
import com.sun.tools.internal.ws.processor.model.Service;
import com.sun.tools.internal.ws.processor.model.java.JavaException;
import com.sun.tools.internal.ws.processor.model.java.JavaInterface;
import com.sun.tools.internal.ws.processor.model.java.JavaMethod;
import com.sun.tools.internal.ws.processor.model.java.JavaParameter;
import com.sun.tools.internal.ws.processor.model.java.JavaSimpleType;
import com.sun.tools.internal.ws.processor.model.java.JavaStructureMember;
import com.sun.tools.internal.ws.processor.model.java.JavaType;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBElementMember;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBProperty;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBStructuredType;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBType;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBTypeAndAnnotation;
import com.sun.tools.internal.ws.processor.model.jaxb.RpcLitMember;
import com.sun.tools.internal.ws.processor.model.jaxb.RpcLitStructure;
import com.sun.tools.internal.ws.processor.modeler.JavaSimpleTypeCreator;
import com.sun.tools.internal.ws.processor.modeler.wsdl.JAXBModelBuilder;
import com.sun.tools.internal.ws.processor.modeler.wsdl.ModelerUtils;
import com.sun.tools.internal.ws.processor.modeler.wsdl.PseudoSchemaBuilder;
import com.sun.tools.internal.ws.processor.modeler.wsdl.WSDLModelerBase;
import com.sun.tools.internal.ws.processor.util.ClassNameCollector;
import com.sun.tools.internal.ws.resources.ModelerMessages;
import com.sun.tools.internal.ws.wscompile.ErrorReceiver;
import com.sun.tools.internal.ws.wscompile.WsimportOptions;
import com.sun.tools.internal.ws.wsdl.document.Binding;
import com.sun.tools.internal.ws.wsdl.document.BindingFault;
import com.sun.tools.internal.ws.wsdl.document.BindingOperation;
import com.sun.tools.internal.ws.wsdl.document.Documentation;
import com.sun.tools.internal.ws.wsdl.document.Kinds;
import com.sun.tools.internal.ws.wsdl.document.Message;
import com.sun.tools.internal.ws.wsdl.document.MessagePart;
import com.sun.tools.internal.ws.wsdl.document.OperationStyle;
import com.sun.tools.internal.ws.wsdl.document.PortType;
import com.sun.tools.internal.ws.wsdl.document.WSDLConstants;
import com.sun.tools.internal.ws.wsdl.document.WSDLDocument;
import com.sun.tools.internal.ws.wsdl.document.jaxws.CustomName;
import com.sun.tools.internal.ws.wsdl.document.jaxws.JAXWSBinding;
import com.sun.tools.internal.ws.wsdl.document.mime.MIMEContent;
import com.sun.tools.internal.ws.wsdl.document.schema.SchemaKinds;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAP12Binding;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPAddress;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPBinding;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPBody;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPFault;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPHeader;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPOperation;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPStyle;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPUse;
import com.sun.tools.internal.ws.wsdl.framework.Entity;
import com.sun.tools.internal.ws.wsdl.framework.NoSuchEntityException;
import com.sun.tools.internal.ws.wsdl.framework.ParseException;
import com.sun.tools.internal.ws.wsdl.framework.ParserListener;
import com.sun.tools.internal.ws.wsdl.framework.ValidationException;
import com.sun.tools.internal.ws.wsdl.parser.MetadataFinder;
import com.sun.tools.internal.ws.wsdl.parser.WSDLParser;
import com.sun.tools.internal.xjc.api.S2JJAXBModel;
import com.sun.tools.internal.xjc.api.TypeAndAnnotation;
import com.sun.tools.internal.xjc.api.XJC;
import com.sun.xml.internal.ws.spi.db.BindingHelper;
import com.sun.xml.internal.ws.util.xml.XmlUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import javax.jws.WebParam;
import javax.xml.namespace.QName;
import javax.xml.ws.Holder;
import org.xml.sax.InputSource;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.LocatorImpl;

public class WSDLModeler
extends WSDLModelerBase {
    private final Map<QName, Operation> uniqueBodyBlocks = new HashMap<QName, Operation>();
    private final QName VOID_BODYBLOCK = new QName("");
    private final ClassNameCollector classNameCollector = new ClassNameCollector();
    private final String explicitDefaultPackage;
    private JAXBModelBuilder jaxbModelBuilder;

    public WSDLModeler(WsimportOptions options, ErrorReceiver receiver, MetadataFinder forest) {
        super(options, receiver, forest);
        this.explicitDefaultPackage = options.defaultPackage;
    }

    @Override
    public Model buildModel() {
        try {
            this.parser = new WSDLParser(this.options, this.errReceiver, this.forest);
            this.parser.addParserListener(new ParserListener(){

                @Override
                public void ignoringExtension(Entity entity, QName name, QName parent) {
                    if (parent.equals(WSDLConstants.QNAME_TYPES) && name.getLocalPart().equals("schema") && !name.getNamespaceURI().equals("")) {
                        WSDLModeler.this.warning(entity, ModelerMessages.WSDLMODELER_WARNING_IGNORING_UNRECOGNIZED_SCHEMA_EXTENSION(name.getNamespaceURI()));
                    }
                }

                @Override
                public void doneParsingEntity(QName element, Entity entity) {
                }
            });
            this.document = this.parser.parse();
            if (this.document == null || this.document.getDefinitions() == null) {
                return null;
            }
            this.document.validateLocally();
            Model model = this.internalBuildModel(this.document);
            if (model == null || this.errReceiver.hadError()) {
                return null;
            }
            this.classNameCollector.process(model);
            if (this.classNameCollector.getConflictingClassNames().isEmpty()) {
                if (this.errReceiver.hadError()) {
                    return null;
                }
                return model;
            }
            model = this.internalBuildModel(this.document);
            this.classNameCollector.process(model);
            if (this.classNameCollector.getConflictingClassNames().isEmpty()) {
                if (this.errReceiver.hadError()) {
                    return null;
                }
                return model;
            }
            StringBuilder conflictList = new StringBuilder();
            boolean first = true;
            Iterator iter = this.classNameCollector.getConflictingClassNames().iterator();
            while (iter.hasNext()) {
                if (!first) {
                    conflictList.append(", ");
                } else {
                    first = false;
                }
                conflictList.append((String)iter.next());
            }
            this.error(this.document.getDefinitions(), ModelerMessages.WSDLMODELER_UNSOLVABLE_NAMING_CONFLICTS(conflictList.toString()));
        } catch (ModelException e) {
            this.reportError(this.document.getDefinitions(), e.getMessage(), e);
        } catch (ParseException e) {
            this.errReceiver.error(e);
        } catch (ValidationException e) {
            this.errReceiver.error(e.getMessage(), e);
        } catch (SAXException e) {
            this.errReceiver.error(e);
        } catch (IOException e) {
            this.errReceiver.error(e);
        }
        return null;
    }

    private Model internalBuildModel(WSDLDocument document) {
        ++this.numPasses;
        this.buildJAXBModel(document);
        QName modelName = new QName(document.getDefinitions().getTargetNamespaceURI(), document.getDefinitions().getName() == null ? "model" : document.getDefinitions().getName());
        Model model = new Model(modelName, document.getDefinitions());
        model.setJAXBModel(this.getJAXBModelBuilder().getJAXBModel());
        model.setProperty("com.sun.xml.internal.ws.processor.model.ModelerName", "com.sun.xml.internal.ws.processor.modeler.wsdl.WSDLModeler");
        this._javaExceptions = new HashMap();
        this._bindingNameToPortMap = new HashMap();
        model.setTargetNamespaceURI(document.getDefinitions().getTargetNamespaceURI());
        WSDLModeler.setDocumentationIfPresent(model, document.getDefinitions().getDocumentation());
        boolean hasServices = document.getDefinitions().services().hasNext();
        if (hasServices) {
            Iterator<com.sun.tools.internal.ws.wsdl.document.Service> iter = document.getDefinitions().services();
            while (iter.hasNext()) {
                this.processService(iter.next(), model, document);
            }
        } else {
            this.warning(model.getEntity(), ModelerMessages.WSDLMODELER_WARNING_NO_SERVICE_DEFINITIONS_FOUND());
        }
        return model;
    }

    protected void processService(com.sun.tools.internal.ws.wsdl.document.Service wsdlService, Model model, WSDLDocument document) {
        QName serviceQName = WSDLModeler.getQNameOf(wsdlService);
        String serviceInterface = this.getServiceInterfaceName(serviceQName, wsdlService);
        if (this.isConflictingServiceClassName(serviceInterface)) {
            serviceInterface = serviceInterface + "_Service";
        }
        Service service = new Service(serviceQName, new JavaInterface(serviceInterface, serviceInterface + "Impl"), wsdlService);
        WSDLModeler.setDocumentationIfPresent(service, wsdlService.getDocumentation());
        boolean hasPorts = false;
        Iterator<com.sun.tools.internal.ws.wsdl.document.Port> iter = wsdlService.ports();
        while (iter.hasNext()) {
            boolean processed = this.processPort(iter.next(), service, document);
            hasPorts = hasPorts || processed;
        }
        if (!hasPorts) {
            this.warning(wsdlService, ModelerMessages.WSDLMODELER_WARNING_NO_PORTS_IN_SERVICE(wsdlService.getName()));
        } else {
            model.addService(service);
        }
    }

    protected boolean processPort(com.sun.tools.internal.ws.wsdl.document.Port wsdlPort, Service service, WSDLDocument document) {
        try {
            this.uniqueBodyBlocks.clear();
            QName portQName = WSDLModeler.getQNameOf(wsdlPort);
            Port port = new Port(portQName, wsdlPort);
            WSDLModeler.setDocumentationIfPresent(port, wsdlPort.getDocumentation());
            SOAPAddress soapAddress = (SOAPAddress)WSDLModeler.getExtensionOfType(wsdlPort, SOAPAddress.class);
            if (soapAddress == null) {
                if (this.options.isExtensionMode()) {
                    this.warning(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_NO_SOAP_ADDRESS(wsdlPort.getName()));
                } else {
                    this.warning(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_IGNORING_NON_SOAP_PORT_NO_ADDRESS(wsdlPort.getName()));
                    return false;
                }
            }
            if (soapAddress != null) {
                port.setAddress(soapAddress.getLocation());
            }
            Binding binding = wsdlPort.resolveBinding(document);
            QName bindingName = WSDLModeler.getQNameOf(binding);
            PortType portType = binding.resolvePortType(document);
            port.setProperty("com.sun.xml.internal.ws.processor.model.WSDLPortName", WSDLModeler.getQNameOf(wsdlPort));
            port.setProperty("com.sun.xml.internal.ws.processor.model.WSDLPortTypeName", WSDLModeler.getQNameOf(portType));
            port.setProperty("com.sun.xml.internal.ws.processor.model.WSDLBindingName", bindingName);
            boolean isProvider = this.isProvider(wsdlPort);
            if (this._bindingNameToPortMap.containsKey(bindingName) && !isProvider) {
                Port existingPort = (Port)this._bindingNameToPortMap.get(bindingName);
                port.setOperations(existingPort.getOperations());
                port.setJavaInterface(existingPort.getJavaInterface());
                port.setStyle(existingPort.getStyle());
                port.setWrapped(existingPort.isWrapped());
            } else {
                BindingOperation bindingOperation;
                SOAPBinding soapBinding = (SOAPBinding)WSDLModeler.getExtensionOfType(binding, SOAPBinding.class);
                if (soapBinding == null) {
                    soapBinding = (SOAPBinding)WSDLModeler.getExtensionOfType(binding, SOAP12Binding.class);
                    if (soapBinding == null) {
                        if (!this.options.isExtensionMode()) {
                            this.warning(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_IGNORING_NON_SOAP_PORT(wsdlPort.getName()));
                            return false;
                        }
                        this.warning(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_NON_SOAP_PORT(wsdlPort.getName()));
                    } else if (this.options.isExtensionMode()) {
                        this.warning(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_PORT_SOAP_BINDING_12(wsdlPort.getName()));
                    } else {
                        this.warning(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_IGNORING_SOAP_BINDING_12(wsdlPort.getName()));
                        return false;
                    }
                }
                if (!(soapBinding == null || soapBinding.getTransport() != null && (soapBinding.getTransport().equals("http://schemas.xmlsoap.org/soap/http") || soapBinding.getTransport().equals("http://www.w3.org/2003/05/soap/bindings/HTTP/")) || this.options.isExtensionMode())) {
                    this.warning(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_IGNORING_SOAP_BINDING_NON_HTTP_TRANSPORT(wsdlPort.getName()));
                    return false;
                }
                if (soapBinding != null && !this.validateWSDLBindingStyle(binding)) {
                    if (this.options.isExtensionMode()) {
                        this.warning(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_PORT_SOAP_BINDING_MIXED_STYLE(wsdlPort.getName()));
                    } else {
                        this.error(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_IGNORING_SOAP_BINDING_MIXED_STYLE(wsdlPort.getName()));
                    }
                }
                if (soapBinding != null) {
                    port.setStyle(soapBinding.getStyle());
                }
                boolean hasOverloadedOperations = false;
                HashSet<String> operationNames = new HashSet<String>();
                Iterator iter = portType.operations();
                block2: while (iter.hasNext()) {
                    com.sun.tools.internal.ws.wsdl.document.Operation operation = (com.sun.tools.internal.ws.wsdl.document.Operation)iter.next();
                    if (operationNames.contains(operation.getName())) {
                        hasOverloadedOperations = true;
                        break;
                    }
                    operationNames.add(operation.getName());
                    Iterator itr = binding.operations();
                    while (iter.hasNext()) {
                        bindingOperation = (BindingOperation)itr.next();
                        if (operation.getName().equals(bindingOperation.getName())) continue block2;
                        if (itr.hasNext()) continue;
                        this.error(bindingOperation, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_NOT_FOUND(operation.getName(), bindingOperation.getName()));
                    }
                }
                HashMap headers = new HashMap();
                boolean hasOperations = false;
                Iterator iter2 = binding.operations();
                while (iter2.hasNext()) {
                    bindingOperation = (BindingOperation)iter2.next();
                    com.sun.tools.internal.ws.wsdl.document.Operation portTypeOperation = null;
                    Set operations = portType.getOperationsNamed(bindingOperation.getName());
                    if (operations.isEmpty()) {
                        this.error(bindingOperation, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_NOT_IN_PORT_TYPE(bindingOperation.getName(), binding.getName()));
                    } else if (operations.size() == 1) {
                        portTypeOperation = (com.sun.tools.internal.ws.wsdl.document.Operation)operations.iterator().next();
                    } else {
                        boolean found = false;
                        String expectedInputName = bindingOperation.getInput().getName();
                        String expectedOutputName = bindingOperation.getOutput().getName();
                        for (com.sun.tools.internal.ws.wsdl.document.Operation candidateOperation : operations) {
                            if (expectedInputName == null) {
                                this.error(bindingOperation, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_MISSING_INPUT_NAME(bindingOperation.getName()));
                            }
                            if (expectedOutputName == null) {
                                this.error(bindingOperation, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_MISSING_OUTPUT_NAME(bindingOperation.getName()));
                            }
                            if (!expectedInputName.equals(candidateOperation.getInput().getName()) || !expectedOutputName.equals(candidateOperation.getOutput().getName())) continue;
                            if (found) {
                                this.error(bindingOperation, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_MULTIPLE_MATCHING_OPERATIONS(bindingOperation.getName(), bindingOperation.getName()));
                            }
                            found = true;
                            portTypeOperation = candidateOperation;
                        }
                        if (!found) {
                            this.error(bindingOperation, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_NOT_FOUND(bindingOperation.getName(), binding.getName()));
                        }
                    }
                    if (isProvider) continue;
                    this.info = new WSDLModelerBase.ProcessSOAPOperationInfo(port, wsdlPort, portTypeOperation, bindingOperation, soapBinding, document, hasOverloadedOperations, headers);
                    Operation operation = soapBinding != null ? this.processSOAPOperation() : this.processNonSOAPOperation();
                    if (operation == null) continue;
                    port.addOperation(operation);
                    hasOperations = true;
                }
                if (!isProvider && !hasOperations) {
                    this.warning(wsdlPort, ModelerMessages.WSDLMODELER_WARNING_NO_OPERATIONS_IN_PORT(wsdlPort.getName()));
                    return false;
                }
                this.createJavaInterfaceForPort(port, isProvider);
                PortType pt = binding.resolvePortType(document);
                String jd = pt.getDocumentation() != null ? pt.getDocumentation().getContent() : null;
                port.getJavaInterface().setJavaDoc(jd);
                this._bindingNameToPortMap.put(bindingName, port);
            }
            service.addPort(port);
            this.applyPortMethodCustomization(port, wsdlPort);
            this.applyWrapperStyleCustomization(port, binding.resolvePortType(document));
            return true;
        } catch (NoSuchEntityException e) {
            this.warning(document.getDefinitions(), e.getMessage());
            return false;
        }
    }

    private Operation processNonSOAPOperation() {
        Response response;
        Operation operation = new Operation(new QName(null, this.info.bindingOperation.getName()), (Entity)this.info.bindingOperation);
        WSDLModeler.setDocumentationIfPresent(operation, this.info.portTypeOperation.getDocumentation());
        if (this.info.portTypeOperation.getStyle() != OperationStyle.REQUEST_RESPONSE && this.info.portTypeOperation.getStyle() != OperationStyle.ONE_WAY) {
            if (this.options.isExtensionMode()) {
                this.warning(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_WARNING_IGNORING_OPERATION_NOT_SUPPORTED_STYLE(this.info.portTypeOperation.getName()));
                return null;
            }
            this.error(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_INVALID_OPERATION_NOT_SUPPORTED_STYLE(this.info.portTypeOperation.getName(), this.info.port.resolveBinding(this.document).resolvePortType(this.document).getName()));
        }
        boolean isRequestResponse = this.info.portTypeOperation.getStyle() == OperationStyle.REQUEST_RESPONSE;
        Message inputMessage = this.getInputMessage();
        Request request = new Request(inputMessage, this.errReceiver);
        request.setErrorReceiver(this.errReceiver);
        this.info.operation = operation;
        this.info.operation.setWSDLPortTypeOperation(this.info.portTypeOperation);
        Message outputMessage = null;
        if (isRequestResponse) {
            outputMessage = this.getOutputMessage();
            response = new Response(outputMessage, this.errReceiver);
        } else {
            response = new Response(null, this.errReceiver);
        }
        this.setNonSoapStyle(inputMessage, outputMessage);
        List<MessagePart> parameterList = this.getParameterOrder();
        boolean unwrappable = this.isUnwrappable();
        this.info.operation.setWrapped(unwrappable);
        List<Parameter> params = this.getDoclitParameters(request, response, parameterList);
        if (!this.validateParameterName(params)) {
            return null;
        }
        ArrayList<Parameter> definitiveParameterList = new ArrayList<Parameter>();
        for (Parameter param : params) {
            if (param.isReturn()) {
                this.info.operation.setProperty("com.sun.xml.internal.ws.processor.modeler.wsdl.resultParameter", param);
                response.addParameter(param);
                continue;
            }
            if (param.isIN()) {
                request.addParameter(param);
            } else if (param.isOUT()) {
                response.addParameter(param);
            } else if (param.isINOUT()) {
                request.addParameter(param);
                response.addParameter(param);
            }
            definitiveParameterList.add(param);
        }
        this.info.operation.setRequest(request);
        if (isRequestResponse) {
            this.info.operation.setResponse(response);
        }
        Set duplicateNames = this.getDuplicateFaultNames();
        this.handleLiteralSOAPFault(response, duplicateNames);
        this.info.operation.setProperty("com.sun.xml.internal.ws.processor.modeler.wsdl.parameterOrder", definitiveParameterList);
        Binding binding = this.info.port.resolveBinding(this.document);
        PortType portType = binding.resolvePortType(this.document);
        if (this.isAsync(portType, this.info.portTypeOperation)) {
            this.warning(portType, "Can not generate Async methods for non-soap binding!");
        }
        return this.info.operation;
    }

    private void setNonSoapStyle(Message inputMessage, Message outputMessage) {
        SOAPStyle style = SOAPStyle.DOCUMENT;
        for (MessagePart part : inputMessage.getParts()) {
            if (part.getDescriptorKind() == SchemaKinds.XSD_TYPE) {
                style = SOAPStyle.RPC;
                continue;
            }
            style = SOAPStyle.DOCUMENT;
        }
        if (outputMessage != null) {
            for (MessagePart part : outputMessage.getParts()) {
                if (part.getDescriptorKind() == SchemaKinds.XSD_TYPE) {
                    style = SOAPStyle.RPC;
                    continue;
                }
                style = SOAPStyle.DOCUMENT;
            }
        }
        this.info.modelPort.setStyle(style);
    }

    protected Operation processSOAPOperation() {
        Operation operation = new Operation(new QName(null, this.info.bindingOperation.getName()), (Entity)this.info.bindingOperation);
        WSDLModeler.setDocumentationIfPresent(operation, this.info.portTypeOperation.getDocumentation());
        if (this.info.portTypeOperation.getStyle() != OperationStyle.REQUEST_RESPONSE && this.info.portTypeOperation.getStyle() != OperationStyle.ONE_WAY) {
            if (this.options.isExtensionMode()) {
                this.warning(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_WARNING_IGNORING_OPERATION_NOT_SUPPORTED_STYLE(this.info.portTypeOperation.getName()));
                return null;
            }
            this.error(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_INVALID_OPERATION_NOT_SUPPORTED_STYLE(this.info.portTypeOperation.getName(), this.info.port.resolveBinding(this.document).resolvePortType(this.document).getName()));
        }
        SOAPStyle soapStyle = this.info.soapBinding.getStyle();
        SOAPOperation soapOperation = (SOAPOperation)WSDLModeler.getExtensionOfType(this.info.bindingOperation, SOAPOperation.class);
        if (soapOperation != null) {
            if (soapOperation.getStyle() != null) {
                soapStyle = soapOperation.getStyle();
            }
            if (soapOperation.getSOAPAction() != null) {
                operation.setSOAPAction(soapOperation.getSOAPAction());
            }
        }
        operation.setStyle(soapStyle);
        String uniqueOperationName = this.getUniqueName(this.info.portTypeOperation, this.info.hasOverloadedOperations);
        if (this.info.hasOverloadedOperations) {
            operation.setUniqueName(uniqueOperationName);
        }
        this.info.operation = operation;
        SOAPBody soapRequestBody = this.getSOAPRequestBody();
        if (soapRequestBody == null) {
            this.error(this.info.bindingOperation, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_INPUT_MISSING_SOAP_BODY(this.info.bindingOperation.getName()));
        }
        if (soapStyle == SOAPStyle.RPC) {
            if (soapRequestBody.isEncoded()) {
                if (this.options.isExtensionMode()) {
                    this.warning(soapRequestBody, ModelerMessages.WSDLMODELER_20_RPCENC_NOT_SUPPORTED());
                    this.processNonSOAPOperation();
                } else {
                    this.error(soapRequestBody, ModelerMessages.WSDLMODELER_20_RPCENC_NOT_SUPPORTED());
                }
            }
            return this.processLiteralSOAPOperation(StyleAndUse.RPC_LITERAL);
        }
        return this.processLiteralSOAPOperation(StyleAndUse.DOC_LITERAL);
    }

    protected Operation processLiteralSOAPOperation(StyleAndUse styleAndUse) {
        Operation thatOp;
        QName body;
        Iterator<Block> bb;
        Response response;
        if (!this.applyOperationNameCustomization()) {
            return null;
        }
        boolean isRequestResponse = this.info.portTypeOperation.getStyle() == OperationStyle.REQUEST_RESPONSE;
        Message inputMessage = this.getInputMessage();
        Request request = new Request(inputMessage, this.errReceiver);
        request.setErrorReceiver(this.errReceiver);
        this.info.operation.setUse(SOAPUse.LITERAL);
        this.info.operation.setWSDLPortTypeOperation(this.info.portTypeOperation);
        SOAPBody soapRequestBody = this.getSOAPRequestBody();
        if (StyleAndUse.DOC_LITERAL == styleAndUse && soapRequestBody.getNamespace() != null) {
            this.warning(soapRequestBody, ModelerMessages.WSDLMODELER_WARNING_R_2716("soapbind:body", this.info.bindingOperation.getName()));
        }
        SOAPBody soapResponseBody = null;
        Message outputMessage = null;
        if (isRequestResponse) {
            soapResponseBody = this.getSOAPResponseBody();
            if (this.isOperationDocumentLiteral(styleAndUse) && soapResponseBody.getNamespace() != null) {
                this.warning(soapResponseBody, ModelerMessages.WSDLMODELER_WARNING_R_2716("soapbind:body", this.info.bindingOperation.getName()));
            }
            outputMessage = this.getOutputMessage();
            response = new Response(outputMessage, this.errReceiver);
        } else {
            response = new Response(null, this.errReceiver);
        }
        if (!this.validateMimeParts(this.getMimeParts(this.info.bindingOperation.getInput())) || !this.validateMimeParts(this.getMimeParts(this.info.bindingOperation.getOutput()))) {
            return null;
        }
        if (!this.validateBodyParts(this.info.bindingOperation)) {
            if (this.isOperationDocumentLiteral(styleAndUse)) {
                if (this.options.isExtensionMode()) {
                    this.warning(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_WARNING_IGNORING_OPERATION_CANNOT_HANDLE_TYPE_MESSAGE_PART(this.info.portTypeOperation.getName()));
                } else {
                    this.error(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_INVALID_DOCLITOPERATION(this.info.portTypeOperation.getName()));
                }
            } else if (this.isOperationRpcLiteral(styleAndUse)) {
                if (this.options.isExtensionMode()) {
                    this.warning(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_WARNING_IGNORING_OPERATION_CANNOT_HANDLE_ELEMENT_MESSAGE_PART(this.info.portTypeOperation.getName()));
                } else {
                    this.error(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_INVALID_RPCLITOPERATION(this.info.portTypeOperation.getName()));
                }
            }
            return null;
        }
        List<MessagePart> parameterList = this.getParameterOrder();
        if (!this.setMessagePartsBinding(styleAndUse)) {
            return null;
        }
        List<Parameter> params = null;
        boolean unwrappable = this.isUnwrappable();
        this.info.operation.setWrapped(unwrappable);
        if (this.isOperationDocumentLiteral(styleAndUse)) {
            params = this.getDoclitParameters(request, response, parameterList);
        } else if (this.isOperationRpcLiteral(styleAndUse)) {
            String operationName = this.info.bindingOperation.getName();
            Object reqBlock = null;
            if (inputMessage != null) {
                QName name = new QName(this.getRequestNamespaceURI(soapRequestBody), operationName);
                RpcLitStructure rpcStruct = new RpcLitStructure(name, this.getJAXBModelBuilder().getJAXBModel());
                rpcStruct.setJavaType(new JavaSimpleType("com.sun.xml.internal.ws.encoding.jaxb.RpcLitPayload", null));
                reqBlock = new Block(name, rpcStruct, inputMessage);
                request.addBodyBlock((Block)reqBlock);
            }
            Block resBlock = null;
            if (isRequestResponse && outputMessage != null) {
                QName name = new QName(this.getResponseNamespaceURI(soapResponseBody), operationName + "Response");
                RpcLitStructure rpcStruct = new RpcLitStructure(name, this.getJAXBModelBuilder().getJAXBModel());
                rpcStruct.setJavaType(new JavaSimpleType("com.sun.xml.internal.ws.encoding.jaxb.RpcLitPayload", null));
                resBlock = new Block(name, rpcStruct, outputMessage);
                response.addBodyBlock(resBlock);
            }
            params = this.getRpcLitParameters(request, response, (Block)reqBlock, resBlock, parameterList);
        }
        if (!this.validateParameterName(params)) {
            return null;
        }
        ArrayList<Parameter> definitiveParameterList = new ArrayList<Parameter>();
        for (Parameter param : params) {
            if (param.isReturn()) {
                this.info.operation.setProperty("com.sun.xml.internal.ws.processor.modeler.wsdl.resultParameter", param);
                response.addParameter(param);
                continue;
            }
            if (param.isIN()) {
                request.addParameter(param);
            } else if (param.isOUT()) {
                response.addParameter(param);
            } else if (param.isINOUT()) {
                request.addParameter(param);
                response.addParameter(param);
            }
            definitiveParameterList.add(param);
        }
        this.info.operation.setRequest(request);
        if (isRequestResponse) {
            this.info.operation.setResponse(response);
        }
        if ((bb = request.getBodyBlocks()).hasNext()) {
            body = bb.next().getName();
            thatOp = this.uniqueBodyBlocks.get(body);
        } else {
            body = this.VOID_BODYBLOCK;
            thatOp = this.uniqueBodyBlocks.get(this.VOID_BODYBLOCK);
        }
        if (thatOp != null) {
            if (this.options.isExtensionMode()) {
                this.warning(this.info.port, ModelerMessages.WSDLMODELER_NON_UNIQUE_BODY_WARNING(this.info.port.getName(), this.info.operation.getName(), thatOp.getName(), body));
            } else {
                this.error(this.info.port, ModelerMessages.WSDLMODELER_NON_UNIQUE_BODY_ERROR(this.info.port.getName(), this.info.operation.getName(), thatOp.getName(), body));
            }
        } else {
            this.uniqueBodyBlocks.put(body, this.info.operation);
        }
        if (this.options.additionalHeaders) {
            ArrayList<Parameter> additionalHeaders = new ArrayList<Parameter>();
            if (inputMessage != null) {
                for (MessagePart messagePart : this.getAdditionHeaderParts(this.info.bindingOperation, inputMessage, true)) {
                    QName name = messagePart.getDescriptor();
                    JAXBType jaxbType = this.getJAXBType(messagePart);
                    Block block = new Block(name, jaxbType, messagePart);
                    Parameter param = ModelerUtils.createParameter(messagePart.getName(), jaxbType, block);
                    additionalHeaders.add(param);
                    request.addHeaderBlock(block);
                    request.addParameter(param);
                    definitiveParameterList.add(param);
                }
            }
            if (isRequestResponse && outputMessage != null) {
                ArrayList<Parameter> outParams = new ArrayList<Parameter>();
                for (MessagePart part : this.getAdditionHeaderParts(this.info.bindingOperation, outputMessage, false)) {
                    QName name = part.getDescriptor();
                    JAXBType jaxbType = this.getJAXBType(part);
                    Block block = new Block(name, jaxbType, part);
                    Parameter param = ModelerUtils.createParameter(part.getName(), jaxbType, block);
                    param.setMode(WebParam.Mode.OUT);
                    outParams.add(param);
                    response.addHeaderBlock(block);
                    response.addParameter(param);
                }
                for (Parameter outParam : outParams) {
                    for (Parameter inParam : additionalHeaders) {
                        if (!inParam.getName().equals(outParam.getName()) || !inParam.getBlock().getName().equals(outParam.getBlock().getName())) continue;
                        inParam.setMode(WebParam.Mode.INOUT);
                        outParam.setMode(WebParam.Mode.INOUT);
                        break;
                    }
                    if (!outParam.isOUT()) continue;
                    definitiveParameterList.add(outParam);
                }
            }
        }
        Set duplicateNames = this.getDuplicateFaultNames();
        this.handleLiteralSOAPFault(response, duplicateNames);
        this.info.operation.setProperty("com.sun.xml.internal.ws.processor.modeler.wsdl.parameterOrder", definitiveParameterList);
        Binding binding = this.info.port.resolveBinding(this.document);
        PortType portType = binding.resolvePortType(this.document);
        if (this.isAsync(portType, this.info.portTypeOperation)) {
            this.addAsyncOperations(this.info.operation, styleAndUse);
        }
        return this.info.operation;
    }

    private boolean validateParameterName(List<Parameter> params) {
        boolean isRequestResponse;
        if (this.options.isExtensionMode()) {
            return true;
        }
        Message msg = this.getInputMessage();
        for (Parameter param : params) {
            if (param.isOUT()) continue;
            if (param.getCustomName() != null) {
                if (Names.isJavaReservedWord(param.getCustomName())) {
                    this.error(param.getEntity(), ModelerMessages.WSDLMODELER_INVALID_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_CUSTOM_NAME(this.info.operation.getName(), param.getCustomName()));
                    return false;
                }
                return true;
            }
            if (param.isEmbedded() && !(param.getBlock().getType() instanceof RpcLitStructure)) {
                if (!Names.isJavaReservedWord(param.getName())) continue;
                this.error(param.getEntity(), ModelerMessages.WSDLMODELER_INVALID_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_WRAPPER_STYLE(this.info.operation.getName(), param.getName(), param.getBlock().getName()));
                return false;
            }
            if (!Names.isJavaReservedWord(param.getName())) continue;
            this.error(param.getEntity(), ModelerMessages.WSDLMODELER_INVALID_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_NON_WRAPPER_STYLE(this.info.operation.getName(), msg.getName(), param.getName()));
            return false;
        }
        boolean bl = isRequestResponse = this.info.portTypeOperation.getStyle() == OperationStyle.REQUEST_RESPONSE;
        if (isRequestResponse) {
            msg = this.getOutputMessage();
            for (Parameter param : params) {
                if (param.isIN()) continue;
                if (param.getCustomName() != null) {
                    if (Names.isJavaReservedWord(param.getCustomName())) {
                        this.error(param.getEntity(), ModelerMessages.WSDLMODELER_INVALID_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_CUSTOM_NAME(this.info.operation.getName(), param.getCustomName()));
                        return false;
                    }
                    return true;
                }
                if (param.isEmbedded() && !(param.getBlock().getType() instanceof RpcLitStructure)) {
                    if (param.isReturn() || param.getName().equals("return") || !Names.isJavaReservedWord(param.getName())) continue;
                    this.error(param.getEntity(), ModelerMessages.WSDLMODELER_INVALID_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_WRAPPER_STYLE(this.info.operation.getName(), param.getName(), param.getBlock().getName()));
                    return false;
                }
                if (param.isReturn() || !Names.isJavaReservedWord(param.getName())) continue;
                this.error(param.getEntity(), ModelerMessages.WSDLMODELER_INVALID_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_NON_WRAPPER_STYLE(this.info.operation.getName(), msg.getName(), param.getName()));
                return false;
            }
        }
        return true;
    }

    private boolean enableMimeContent() {
        Boolean mimeContentMapping;
        JAXWSBinding jaxwsCustomization = (JAXWSBinding)WSDLModeler.getExtensionOfType(this.info.bindingOperation, JAXWSBinding.class);
        Boolean bl = mimeContentMapping = jaxwsCustomization != null ? jaxwsCustomization.isEnableMimeContentMapping() : null;
        if (mimeContentMapping != null) {
            return mimeContentMapping;
        }
        Binding binding = this.info.port.resolveBinding(this.info.document);
        jaxwsCustomization = (JAXWSBinding)WSDLModeler.getExtensionOfType(binding, JAXWSBinding.class);
        Boolean bl2 = mimeContentMapping = jaxwsCustomization != null ? jaxwsCustomization.isEnableMimeContentMapping() : null;
        if (mimeContentMapping != null) {
            return mimeContentMapping;
        }
        jaxwsCustomization = (JAXWSBinding)WSDLModeler.getExtensionOfType(this.info.document.getDefinitions(), JAXWSBinding.class);
        Boolean bl3 = mimeContentMapping = jaxwsCustomization != null ? jaxwsCustomization.isEnableMimeContentMapping() : null;
        if (mimeContentMapping != null) {
            return mimeContentMapping;
        }
        return false;
    }

    private boolean applyOperationNameCustomization() {
        String operationName;
        JAXWSBinding jaxwsCustomization = (JAXWSBinding)WSDLModeler.getExtensionOfType(this.info.portTypeOperation, JAXWSBinding.class);
        String string = jaxwsCustomization != null ? (jaxwsCustomization.getMethodName() != null ? jaxwsCustomization.getMethodName().getName() : null) : (operationName = null);
        if (operationName != null) {
            if (Names.isJavaReservedWord(operationName)) {
                if (this.options.isExtensionMode()) {
                    this.warning(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_WARNING_IGNORING_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_CUSTOMIZED_OPERATION_NAME(this.info.operation.getName(), operationName));
                } else {
                    this.error(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_INVALID_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_CUSTOMIZED_OPERATION_NAME(this.info.operation.getName(), operationName));
                }
                return false;
            }
            this.info.operation.setCustomizedName(operationName);
        }
        if (Names.isJavaReservedWord(this.info.operation.getJavaMethodName())) {
            if (this.options.isExtensionMode()) {
                this.warning(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_WARNING_IGNORING_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_OPERATION_NAME(this.info.operation.getName()));
            } else {
                this.error(this.info.portTypeOperation, ModelerMessages.WSDLMODELER_INVALID_OPERATION_JAVA_RESERVED_WORD_NOT_ALLOWED_OPERATION_NAME(this.info.operation.getName()));
            }
            return false;
        }
        return true;
    }

    protected String getAsyncOperationName(Operation operation) {
        String name = operation.getCustomizedName();
        if (name == null) {
            name = operation.getUniqueName();
        }
        return name;
    }

    private void addAsyncOperations(Operation syncOperation, StyleAndUse styleAndUse) {
        Operation operation = this.createAsyncOperation(syncOperation, styleAndUse, AsyncOperationType.POLLING);
        if (operation != null) {
            this.info.modelPort.addOperation(operation);
        }
        if ((operation = this.createAsyncOperation(syncOperation, styleAndUse, AsyncOperationType.CALLBACK)) != null) {
            this.info.modelPort.addOperation(operation);
        }
    }

    private Operation createAsyncOperation(Operation syncOperation, StyleAndUse styleAndUse, AsyncOperationType asyncType) {
        boolean isRequestResponse;
        boolean bl = isRequestResponse = this.info.portTypeOperation.getStyle() == OperationStyle.REQUEST_RESPONSE;
        if (!isRequestResponse) {
            return null;
        }
        AsyncOperation operation = new AsyncOperation(this.info.operation, (Entity)this.info.bindingOperation);
        if (asyncType.equals(AsyncOperationType.CALLBACK)) {
            operation.setUniqueName(this.info.operation.getUniqueName() + "_async_callback");
        } else if (asyncType.equals(AsyncOperationType.POLLING)) {
            operation.setUniqueName(this.info.operation.getUniqueName() + "_async_polling");
        }
        WSDLModeler.setDocumentationIfPresent(operation, this.info.portTypeOperation.getDocumentation());
        operation.setAsyncType(asyncType);
        operation.setSOAPAction(this.info.operation.getSOAPAction());
        boolean unwrappable = this.info.operation.isWrapped();
        operation.setWrapped(unwrappable);
        SOAPBody soapRequestBody = this.getSOAPRequestBody();
        Message inputMessage = this.getInputMessage();
        Request request = new Request(inputMessage, this.errReceiver);
        SOAPBody soapResponseBody = this.getSOAPResponseBody();
        Message outputMessage = this.getOutputMessage();
        Response response = new Response(outputMessage, this.errReceiver);
        List<String> parameterList = this.getAsynParameterOrder();
        List<Parameter> inParameters = null;
        if (this.isOperationDocumentLiteral(styleAndUse)) {
            inParameters = this.getRequestParameters(request, parameterList);
            if (unwrappable) {
                Iterator<MessagePart> parts;
                ArrayList<String> unwrappedParameterList = new ArrayList<String>();
                if (inputMessage != null && (parts = inputMessage.parts()).hasNext()) {
                    MessagePart part = parts.next();
                    JAXBType jaxbType = this.getJAXBType(part);
                    List<JAXBProperty> memberList = jaxbType.getWrapperChildren();
                    for (JAXBProperty prop : memberList) {
                        unwrappedParameterList.add(prop.getElementName().getLocalPart());
                    }
                }
                parameterList.clear();
                parameterList.addAll(unwrappedParameterList);
            }
        } else if (this.isOperationRpcLiteral(styleAndUse)) {
            String operationName = this.info.bindingOperation.getName();
            Block reqBlock = null;
            if (inputMessage != null) {
                QName name = new QName(this.getRequestNamespaceURI(soapRequestBody), operationName);
                RpcLitStructure rpcStruct = new RpcLitStructure(name, this.getJAXBModelBuilder().getJAXBModel());
                rpcStruct.setJavaType(new JavaSimpleType("com.sun.xml.internal.ws.encoding.jaxb.RpcLitPayload", null));
                reqBlock = new Block(name, rpcStruct, inputMessage);
                request.addBodyBlock(reqBlock);
            }
            inParameters = this.createRpcLitRequestParameters(request, parameterList, reqBlock);
        }
        Iterator<Block> blocks = this.info.operation.getResponse().getBodyBlocks();
        while (blocks.hasNext()) {
            response.addBodyBlock(blocks.next());
        }
        blocks = this.info.operation.getResponse().getHeaderBlocks();
        while (blocks.hasNext()) {
            response.addHeaderBlock(blocks.next());
        }
        blocks = this.info.operation.getResponse().getAttachmentBlocks();
        while (blocks.hasNext()) {
            response.addAttachmentBlock(blocks.next());
        }
        List<MessagePart> outputParts = outputMessage.getParts();
        int numOfOutMsgParts = outputParts.size();
        if (numOfOutMsgParts == 1) {
            MessagePart part = outputParts.get(0);
            if (this.isOperationDocumentLiteral(styleAndUse)) {
                JAXBType type = this.getJAXBType(part);
                operation.setResponseBean(type);
            } else if (this.isOperationRpcLiteral(styleAndUse)) {
                String operationName = this.info.bindingOperation.getName();
                Block resBlock = this.info.operation.getResponse().getBodyBlocksMap().get(new QName(this.getResponseNamespaceURI(soapResponseBody), operationName + "Response"));
                RpcLitStructure resBean = (RpcLitStructure)resBlock.getType();
                List<RpcLitMember> members = resBean.getRpcLitMembers();
                operation.setResponseBean(members.get(0));
            }
        } else {
            String nspace = "";
            QName responseBeanName = new QName(nspace, this.getAsyncOperationName(this.info.operation) + "Response");
            JAXBType responseBeanType = this.getJAXBModelBuilder().getJAXBType(responseBeanName);
            if (responseBeanType == null) {
                this.error(this.info.operation.getEntity(), ModelerMessages.WSDLMODELER_RESPONSEBEAN_NOTFOUND(this.info.operation.getName()));
            }
            operation.setResponseBean(responseBeanType);
        }
        QName respBeanName = new QName(soapResponseBody.getNamespace(), this.getAsyncOperationName(this.info.operation) + "Response");
        Block block = new Block(respBeanName, operation.getResponseBeanType(), outputMessage);
        JavaType respJavaType = operation.getResponseBeanJavaType();
        JAXBType respType = new JAXBType(respBeanName, respJavaType);
        Parameter respParam = ModelerUtils.createParameter(this.info.operation.getName() + "Response", respType, block);
        respParam.setParameterIndex(-1);
        response.addParameter(respParam);
        operation.setProperty("com.sun.xml.internal.ws.processor.modeler.wsdl.resultParameter", respParam.getName());
        int parameterOrderPosition = 0;
        for (String name : parameterList) {
            Parameter inParameter = ModelerUtils.getParameter(name, inParameters);
            if (inParameter == null) {
                if (this.options.isExtensionMode()) {
                    this.warning(this.info.operation.getEntity(), ModelerMessages.WSDLMODELER_WARNING_IGNORING_OPERATION_PART_NOT_FOUND(this.info.operation.getName().getLocalPart(), name));
                } else {
                    this.error(this.info.operation.getEntity(), ModelerMessages.WSDLMODELER_ERROR_PART_NOT_FOUND(this.info.operation.getName().getLocalPart(), name));
                }
                return null;
            }
            request.addParameter(inParameter);
            inParameter.setParameterIndex(parameterOrderPosition);
            ++parameterOrderPosition;
        }
        operation.setResponse(response);
        if (operation.getAsyncType().equals(AsyncOperationType.CALLBACK)) {
            JavaType cbJavaType = operation.getCallBackType();
            JAXBType callbackType = new JAXBType(respBeanName, cbJavaType);
            Parameter cbParam = ModelerUtils.createParameter("asyncHandler", callbackType, block);
            request.addParameter(cbParam);
        }
        operation.setRequest(request);
        return operation;
    }

    protected boolean isAsync(PortType portType, com.sun.tools.internal.ws.wsdl.document.Operation wsdlOperation) {
        Boolean isAsync;
        JAXWSBinding jaxwsCustomization = (JAXWSBinding)WSDLModeler.getExtensionOfType(wsdlOperation, JAXWSBinding.class);
        Boolean bl = isAsync = jaxwsCustomization != null ? jaxwsCustomization.isEnableAsyncMapping() : null;
        if (isAsync != null) {
            return isAsync;
        }
        jaxwsCustomization = (JAXWSBinding)WSDLModeler.getExtensionOfType(portType, JAXWSBinding.class);
        Boolean bl2 = isAsync = jaxwsCustomization != null ? jaxwsCustomization.isEnableAsyncMapping() : null;
        if (isAsync != null) {
            return isAsync;
        }
        jaxwsCustomization = (JAXWSBinding)WSDLModeler.getExtensionOfType(this.document.getDefinitions(), JAXWSBinding.class);
        Boolean bl3 = isAsync = jaxwsCustomization != null ? jaxwsCustomization.isEnableAsyncMapping() : null;
        if (isAsync != null) {
            return isAsync;
        }
        return false;
    }

    protected void handleLiteralSOAPHeaders(Request request, Response response, Iterator headerParts, Set duplicateNames, @NotNull List<String> definitiveParameterList, boolean processRequest) {
        int parameterOrderPosition = definitiveParameterList.size();
        while (headerParts.hasNext()) {
            MessagePart part = (MessagePart)headerParts.next();
            QName headerName = part.getDescriptor();
            JAXBType jaxbType = this.getJAXBType(part);
            Block headerBlock = new Block(headerName, jaxbType, part);
            Entity ext = processRequest ? this.info.bindingOperation.getInput() : this.info.bindingOperation.getOutput();
            Message headerMessage = this.getHeaderMessage(part, (TWSDLExtensible)((Object)ext));
            if (processRequest) {
                request.addHeaderBlock(headerBlock);
            } else {
                response.addHeaderBlock(headerBlock);
            }
            Parameter parameter = ModelerUtils.createParameter(part.getName(), jaxbType, headerBlock);
            parameter.setParameterIndex(parameterOrderPosition);
            this.setCustomizedParameterName(this.info.bindingOperation, headerMessage, part, parameter, false);
            if (processRequest) {
                request.addParameter(parameter);
                definitiveParameterList.add(parameter.getName());
            } else {
                for (String inParamName : definitiveParameterList) {
                    if (!inParamName.equals(parameter.getName())) continue;
                    Parameter inParam = request.getParameterByName(inParamName);
                    parameter.setLinkedParameter(inParam);
                    inParam.setLinkedParameter(parameter);
                    parameter.setParameterIndex(inParam.getParameterIndex());
                }
                if (!definitiveParameterList.contains(parameter.getName())) {
                    definitiveParameterList.add(parameter.getName());
                }
                response.addParameter(parameter);
            }
            ++parameterOrderPosition;
        }
    }

    protected void handleLiteralSOAPFault(Response response, Set duplicateNames) {
        for (BindingFault bindingFault : this.info.bindingOperation.faults()) {
            com.sun.tools.internal.ws.wsdl.document.Fault portTypeFault = null;
            for (com.sun.tools.internal.ws.wsdl.document.Fault aFault : this.info.portTypeOperation.faults()) {
                if (!aFault.getName().equals(bindingFault.getName())) continue;
                if (portTypeFault != null) {
                    this.error(portTypeFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_NOT_UNIQUE(bindingFault.getName(), this.info.bindingOperation.getName()));
                }
                portTypeFault = aFault;
            }
            if (portTypeFault != null) continue;
            this.error(bindingFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_NOT_FOUND(bindingFault.getName(), this.info.bindingOperation.getName()));
        }
        for (com.sun.tools.internal.ws.wsdl.document.Fault portTypeFault : this.info.portTypeOperation.faults()) {
            MessagePart faultPart;
            QName faultQName;
            Message faultMessage;
            Iterator<MessagePart> iter2;
            BindingFault bindingFault = null;
            for (BindingFault bFault : this.info.bindingOperation.faults()) {
                if (!bFault.getName().equals(portTypeFault.getName())) continue;
                bindingFault = bFault;
            }
            if (bindingFault == null) {
                this.warning(portTypeFault, ModelerMessages.WSDLMODELER_INVALID_PORT_TYPE_FAULT_NOT_FOUND(portTypeFault.getName(), this.info.portTypeOperation.getName()));
            }
            String faultName = this.getFaultClassName(portTypeFault);
            Fault fault = new Fault(faultName, portTypeFault);
            fault.setWsdlFaultName(portTypeFault.getName());
            WSDLModeler.setDocumentationIfPresent(fault, portTypeFault.getDocumentation());
            if (bindingFault != null) {
                SOAPFault soapFault = (SOAPFault)WSDLModeler.getExtensionOfType(bindingFault, SOAPFault.class);
                if (soapFault == null) {
                    if (this.options.isExtensionMode()) {
                        this.warning(bindingFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_OUTPUT_MISSING_SOAP_FAULT(bindingFault.getName(), this.info.bindingOperation.getName()));
                        soapFault = new SOAPFault(new LocatorImpl());
                    } else {
                        this.error(bindingFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_OUTPUT_MISSING_SOAP_FAULT(bindingFault.getName(), this.info.bindingOperation.getName()));
                    }
                }
                if (!soapFault.isLiteral()) {
                    if (this.options.isExtensionMode()) {
                        this.warning(soapFault, ModelerMessages.WSDLMODELER_WARNING_IGNORING_FAULT_NOT_LITERAL(bindingFault.getName(), this.info.bindingOperation.getName()));
                        continue;
                    }
                    this.error(soapFault, ModelerMessages.WSDLMODELER_INVALID_OPERATION_FAULT_NOT_LITERAL(bindingFault.getName(), this.info.bindingOperation.getName()));
                    continue;
                }
                if (soapFault.getName() == null) {
                    this.warning(bindingFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_NO_SOAP_FAULT_NAME(bindingFault.getName(), this.info.bindingOperation.getName()));
                } else if (!soapFault.getName().equals(bindingFault.getName())) {
                    this.warning(soapFault, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_WRONG_SOAP_FAULT_NAME(soapFault.getName(), bindingFault.getName(), this.info.bindingOperation.getName()));
                } else if (soapFault.getNamespace() != null) {
                    this.warning(soapFault, ModelerMessages.WSDLMODELER_WARNING_R_2716_R_2726("soapbind:fault", soapFault.getName()));
                }
            }
            if (!(iter2 = (faultMessage = portTypeFault.resolveMessage(this.info.document)).parts()).hasNext()) {
                this.error(faultMessage, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_EMPTY_MESSAGE(portTypeFault.getName(), faultMessage.getName()));
            }
            if (duplicateNames.contains(faultQName = (faultPart = iter2.next()).getDescriptor())) {
                this.warning(faultPart, ModelerMessages.WSDLMODELER_DUPLICATE_FAULT_SOAP_NAME(portTypeFault.getName(), this.info.portTypeOperation.getName(), faultPart.getName()));
                continue;
            }
            if (iter2.hasNext()) {
                this.error(faultMessage, ModelerMessages.WSDLMODELER_INVALID_BINDING_FAULT_MESSAGE_HAS_MORE_THAN_ONE_PART(portTypeFault.getName(), faultMessage.getName()));
            }
            if (faultPart.getDescriptorKind() != SchemaKinds.XSD_ELEMENT) {
                if (this.options.isExtensionMode()) {
                    this.warning(faultPart, ModelerMessages.WSDLMODELER_INVALID_MESSAGE_PART_MUST_HAVE_ELEMENT_DESCRIPTOR(faultMessage.getName(), faultPart.getName()));
                } else {
                    this.error(faultPart, ModelerMessages.WSDLMODELER_INVALID_MESSAGE_PART_MUST_HAVE_ELEMENT_DESCRIPTOR(faultMessage.getName(), faultPart.getName()));
                }
            }
            JAXBType jaxbType = this.getJAXBType(faultPart);
            fault.setElementName(faultPart.getDescriptor());
            fault.setJavaMemberName(Names.getExceptionClassMemberName());
            Block faultBlock = new Block(faultQName, jaxbType, faultPart);
            fault.setBlock(faultBlock);
            if (!response.getFaultBlocksMap().containsKey(faultBlock.getName())) {
                response.addFaultBlock(faultBlock);
            }
            this.info.operation.addFault(fault);
        }
    }

    private String getFaultClassName(com.sun.tools.internal.ws.wsdl.document.Fault portTypeFault) {
        CustomName className;
        JAXWSBinding jaxwsBinding = (JAXWSBinding)WSDLModeler.getExtensionOfType(portTypeFault, JAXWSBinding.class);
        if (jaxwsBinding != null && (className = jaxwsBinding.getClassName()) != null) {
            return this.makePackageQualified(className.getName());
        }
        return this.makePackageQualified(BindingHelper.mangleNameToClassName(portTypeFault.getMessage().getLocalPart()));
    }

    protected boolean setMessagePartsBinding(StyleAndUse styleAndUse) {
        Message outMessage;
        SOAPBody outBody;
        Message inMessage;
        SOAPBody inBody = this.getSOAPRequestBody();
        if (!this.setMessagePartsBinding(inBody, inMessage = this.getInputMessage(), styleAndUse, true)) {
            return false;
        }
        return !this.isRequestResponse() || this.setMessagePartsBinding(outBody = this.getSOAPResponseBody(), outMessage = this.getOutputMessage(), styleAndUse, false);
    }

    protected boolean setMessagePartsBinding(SOAPBody body, Message message, StyleAndUse styleAndUse, boolean isInput) {
        MessagePart mPart;
        Iterator<MessagePart> iter;
        List<MessagePart> mimeParts;
        List<MessagePart> headerParts;
        List<MessagePart> bodyParts = this.getBodyParts(body, message);
        if (isInput) {
            headerParts = this.getHeaderPartsFromMessage(message, isInput);
            mimeParts = this.getMimeContentParts(message, this.info.bindingOperation.getInput());
        } else {
            headerParts = this.getHeaderPartsFromMessage(message, isInput);
            mimeParts = this.getMimeContentParts(message, this.info.bindingOperation.getOutput());
        }
        if (bodyParts == null) {
            bodyParts = new ArrayList<MessagePart>();
            iter = message.parts();
            while (iter.hasNext()) {
                mPart = iter.next();
                if (mimeParts.contains(mPart) || headerParts.contains(mPart) || this.boundToFault(mPart.getName())) {
                    if (this.options.isExtensionMode()) {
                        this.warning(mPart, ModelerMessages.WSDLMODELER_WARNING_BINDING_OPERATION_MULTIPLE_PART_BINDING(this.info.bindingOperation.getName(), mPart.getName()));
                    } else {
                        this.error(mPart, ModelerMessages.WSDLMODELER_INVALID_BINDING_OPERATION_MULTIPLE_PART_BINDING(this.info.bindingOperation.getName(), mPart.getName()));
                    }
                }
                bodyParts.add(mPart);
            }
        }
        iter = message.parts();
        while (iter.hasNext()) {
            mPart = iter.next();
            if (mimeParts.contains(mPart)) {
                mPart.setBindingExtensibilityElementKind(5);
                continue;
            }
            if (headerParts.contains(mPart)) {
                mPart.setBindingExtensibilityElementKind(2);
                continue;
            }
            if (bodyParts.contains(mPart)) {
                mPart.setBindingExtensibilityElementKind(1);
                continue;
            }
            mPart.setBindingExtensibilityElementKind(-1);
        }
        if (this.isOperationDocumentLiteral(styleAndUse) && bodyParts.size() > 1) {
            if (this.options.isExtensionMode()) {
                this.warning(message, ModelerMessages.WSDLMODELER_WARNING_OPERATION_MORE_THAN_ONE_PART_IN_MESSAGE(this.info.portTypeOperation.getName()));
            } else {
                this.error(message, ModelerMessages.WSDLMODELER_INVALID_OPERATION_MORE_THAN_ONE_PART_IN_MESSAGE(this.info.portTypeOperation.getName()));
            }
            return false;
        }
        return true;
    }

    private boolean boundToFault(String partName) {
        for (BindingFault bindingFault : this.info.bindingOperation.faults()) {
            if (!partName.equals(bindingFault.getName())) continue;
            return true;
        }
        return false;
    }

    private List<MessagePart> getBodyParts(SOAPBody body, Message message) {
        String bodyParts = body.getParts();
        if (bodyParts != null) {
            ArrayList<MessagePart> partsList = new ArrayList<MessagePart>();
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
            return partsList;
        }
        return null;
    }

    List<MessagePart> getAdditionHeaderParts(BindingOperation bindingOperation, Message message, boolean isInput) {
        ArrayList<MessagePart> headerParts = new ArrayList<MessagePart>();
        List<MessagePart> parts = message.getParts();
        List<MessagePart> headers = this.getHeaderParts(bindingOperation, isInput);
        for (MessagePart part : headers) {
            if (parts.contains(part)) continue;
            headerParts.add(part);
        }
        return headerParts;
    }

    private List<MessagePart> getHeaderPartsFromMessage(Message message, boolean isInput) {
        ArrayList<MessagePart> headerParts = new ArrayList<MessagePart>();
        Iterator<MessagePart> parts = message.parts();
        List<MessagePart> headers = this.getHeaderParts(this.info.bindingOperation, isInput);
        while (parts.hasNext()) {
            MessagePart part = parts.next();
            if (!headers.contains(part)) continue;
            headerParts.add(part);
        }
        return headerParts;
    }

    private Message getHeaderMessage(MessagePart part, TWSDLExtensible ext) {
        for (SOAPHeader header : this.getHeaderExtensions(ext)) {
            MessagePart headerPart;
            Message headerMessage;
            if (!header.isLiteral() || (headerMessage = WSDLModeler.findMessage(header.getMessage(), this.document)) == null || (headerPart = headerMessage.getPart(header.getPart())) != part) continue;
            return headerMessage;
        }
        return null;
    }

    private List<MessagePart> getHeaderParts(BindingOperation bindingOperation, boolean isInput) {
        Entity ext = isInput ? bindingOperation.getInput() : bindingOperation.getOutput();
        ArrayList<MessagePart> parts = new ArrayList<MessagePart>();
        for (SOAPHeader header : this.getHeaderExtensions((TWSDLExtensible)((Object)ext))) {
            MessagePart part;
            Message headerMessage;
            if (!header.isLiteral()) {
                this.error(header, ModelerMessages.WSDLMODELER_INVALID_HEADER_NOT_LITERAL(header.getPart(), bindingOperation.getName()));
            }
            if (header.getNamespace() != null) {
                this.warning(header, ModelerMessages.WSDLMODELER_WARNING_R_2716_R_2726("soapbind:header", bindingOperation.getName()));
            }
            if ((headerMessage = WSDLModeler.findMessage(header.getMessage(), this.document)) == null) {
                this.error(header, ModelerMessages.WSDLMODELER_INVALID_HEADER_CANT_RESOLVE_MESSAGE(header.getMessage(), bindingOperation.getName()));
            }
            if ((part = headerMessage.getPart(header.getPart())) == null) {
                this.error(header, ModelerMessages.WSDLMODELER_INVALID_HEADER_NOT_FOUND(header.getPart(), bindingOperation.getName()));
            }
            if (part.getDescriptorKind() != SchemaKinds.XSD_ELEMENT) {
                if (this.options.isExtensionMode()) {
                    this.warning(part, ModelerMessages.WSDLMODELER_INVALID_HEADER_MESSAGE_PART_MUST_HAVE_ELEMENT_DESCRIPTOR(part.getName(), bindingOperation.getName()));
                } else {
                    this.error(part, ModelerMessages.WSDLMODELER_INVALID_HEADER_MESSAGE_PART_MUST_HAVE_ELEMENT_DESCRIPTOR(part.getName(), bindingOperation.getName()));
                }
            }
            part.setBindingExtensibilityElementKind(2);
            parts.add(part);
        }
        return parts;
    }

    private boolean isOperationDocumentLiteral(StyleAndUse styleAndUse) {
        return StyleAndUse.DOC_LITERAL == styleAndUse;
    }

    private boolean isOperationRpcLiteral(StyleAndUse styleAndUse) {
        return StyleAndUse.RPC_LITERAL == styleAndUse;
    }

    private JAXBType getJAXBType(MessagePart part) {
        JAXBType type;
        QName name = part.getDescriptor();
        if (part.getDescriptorKind().equals(SchemaKinds.XSD_ELEMENT)) {
            type = this.getJAXBModelBuilder().getJAXBType(name);
            if (type == null) {
                this.error(part, ModelerMessages.WSDLMODELER_JAXB_JAVATYPE_NOTFOUND(name, part.getName()));
            }
        } else {
            S2JJAXBModel jaxbModel = this.getJAXBModelBuilder().getJAXBModel().getS2JJAXBModel();
            TypeAndAnnotation typeAnno = jaxbModel.getJavaType(name);
            if (typeAnno == null) {
                this.error(part, ModelerMessages.WSDLMODELER_JAXB_JAVATYPE_NOTFOUND(name, part.getName()));
            }
            JavaSimpleType javaType = new JavaSimpleType(new JAXBTypeAndAnnotation(typeAnno));
            type = new JAXBType(new QName("", part.getName()), javaType);
        }
        return type;
    }

    private List<Parameter> getDoclitParameters(Request req, Response res, List<MessagePart> parameterList) {
        if (parameterList.isEmpty()) {
            return new ArrayList<Parameter>();
        }
        List<Parameter> params = new ArrayList<Parameter>();
        Message inMsg = this.getInputMessage();
        Message outMsg = this.getOutputMessage();
        boolean unwrappable = this.isUnwrappable();
        List<Parameter> outParams = null;
        int pIndex = 0;
        for (MessagePart part : parameterList) {
            QName reqBodyName = part.getDescriptor();
            JAXBType jaxbType = this.getJAXBType(part);
            Block block = new Block(reqBodyName, jaxbType, part);
            if (unwrappable) {
                JAXBStructuredType jaxbStructType = ModelerUtils.createJAXBStructureType(jaxbType);
                block = new Block(reqBodyName, jaxbStructType, part);
                if (ModelerUtils.isBoundToSOAPBody(part)) {
                    if (part.isIN()) {
                        req.addBodyBlock(block);
                    } else if (part.isOUT()) {
                        res.addBodyBlock(block);
                    } else if (part.isINOUT()) {
                        req.addBodyBlock(block);
                        res.addBodyBlock(block);
                    }
                } else if (ModelerUtils.isUnbound(part)) {
                    if (part.isIN()) {
                        req.addUnboundBlock(block);
                    } else if (part.isOUT()) {
                        res.addUnboundBlock(block);
                    } else if (part.isINOUT()) {
                        req.addUnboundBlock(block);
                        res.addUnboundBlock(block);
                    }
                }
                if (part.isIN() || part.isINOUT()) {
                    params = ModelerUtils.createUnwrappedParameters(jaxbStructType, block);
                    int index = 0;
                    WebParam.Mode mode = part.isINOUT() ? WebParam.Mode.INOUT : WebParam.Mode.IN;
                    for (Parameter param : params) {
                        param.setParameterIndex(index++);
                        param.setMode(mode);
                        this.setCustomizedParameterName(this.info.portTypeOperation, inMsg, part, param, unwrappable);
                    }
                    continue;
                }
                if (!part.isOUT()) continue;
                outParams = ModelerUtils.createUnwrappedParameters(jaxbStructType, block);
                for (Parameter param : outParams) {
                    param.setMode(WebParam.Mode.OUT);
                    this.setCustomizedParameterName(this.info.portTypeOperation, outMsg, part, param, unwrappable);
                }
                continue;
            }
            if (ModelerUtils.isBoundToSOAPBody(part)) {
                if (part.isIN()) {
                    req.addBodyBlock(block);
                } else if (part.isOUT()) {
                    res.addBodyBlock(block);
                } else if (part.isINOUT()) {
                    req.addBodyBlock(block);
                    res.addBodyBlock(block);
                }
            } else if (ModelerUtils.isBoundToSOAPHeader(part)) {
                if (part.isIN()) {
                    req.addHeaderBlock(block);
                } else if (part.isOUT()) {
                    res.addHeaderBlock(block);
                } else if (part.isINOUT()) {
                    req.addHeaderBlock(block);
                    res.addHeaderBlock(block);
                }
            } else if (ModelerUtils.isBoundToMimeContent(part)) {
                List<MIMEContent> mimeContents;
                if (part.isIN()) {
                    mimeContents = this.getMimeContents(this.info.bindingOperation.getInput(), this.getInputMessage(), part.getName());
                    jaxbType = this.getAttachmentType(mimeContents, part);
                    block = new Block(jaxbType.getName(), jaxbType, part);
                    req.addAttachmentBlock(block);
                } else if (part.isOUT()) {
                    mimeContents = this.getMimeContents(this.info.bindingOperation.getOutput(), this.getOutputMessage(), part.getName());
                    jaxbType = this.getAttachmentType(mimeContents, part);
                    block = new Block(jaxbType.getName(), jaxbType, part);
                    res.addAttachmentBlock(block);
                } else if (part.isINOUT()) {
                    mimeContents = this.getMimeContents(this.info.bindingOperation.getInput(), this.getInputMessage(), part.getName());
                    jaxbType = this.getAttachmentType(mimeContents, part);
                    block = new Block(jaxbType.getName(), jaxbType, part);
                    req.addAttachmentBlock(block);
                    res.addAttachmentBlock(block);
                    mimeContents = this.getMimeContents(this.info.bindingOperation.getOutput(), this.getOutputMessage(), part.getName());
                    JAXBType outJaxbType = this.getAttachmentType(mimeContents, part);
                    String inType = jaxbType.getJavaType().getType().getName();
                    String outType = outJaxbType.getJavaType().getType().getName();
                    TypeAndAnnotation inTa = jaxbType.getJavaType().getType().getTypeAnn();
                    TypeAndAnnotation outTa = outJaxbType.getJavaType().getType().getTypeAnn();
                    if (inTa != null && outTa != null && inTa.equals(outTa) && !inType.equals(outType)) {
                        String javaType = "javax.activation.DataHandler";
                        JClass jt = this.options.getCodeModel().ref(javaType);
                        JAXBTypeAndAnnotation jaxbTa = jaxbType.getJavaType().getType();
                        jaxbTa.setType(jt);
                    }
                }
            } else if (ModelerUtils.isUnbound(part)) {
                if (part.isIN()) {
                    req.addUnboundBlock(block);
                } else if (part.isOUT()) {
                    res.addUnboundBlock(block);
                } else if (part.isINOUT()) {
                    req.addUnboundBlock(block);
                    res.addUnboundBlock(block);
                }
            }
            Parameter param = ModelerUtils.createParameter(part.getName(), jaxbType, block);
            param.setMode(part.getMode());
            if (part.isReturn()) {
                param.setParameterIndex(-1);
            } else {
                param.setParameterIndex(pIndex++);
            }
            if (part.isIN()) {
                this.setCustomizedParameterName(this.info.bindingOperation, inMsg, part, param, false);
            } else if (outMsg != null) {
                this.setCustomizedParameterName(this.info.bindingOperation, outMsg, part, param, false);
            }
            params.add(param);
        }
        if (unwrappable && outParams != null) {
            int index = params.size();
            for (Parameter param : outParams) {
                if (BindingHelper.mangleNameToVariableName(param.getName()).equals("return")) {
                    param.setParameterIndex(-1);
                } else {
                    Parameter inParam = ModelerUtils.getParameter(param.getName(), params);
                    if (inParam != null && inParam.isIN()) {
                        QName inElementName = inParam.getType().getName();
                        QName outElementName = param.getType().getName();
                        String inJavaType = inParam.getTypeName();
                        String outJavaType = param.getTypeName();
                        TypeAndAnnotation inTa = inParam.getType().getJavaType().getType().getTypeAnn();
                        TypeAndAnnotation outTa = param.getType().getJavaType().getType().getTypeAnn();
                        QName inRawTypeName = ModelerUtils.getRawTypeName(inParam);
                        QName outRawTypeName = ModelerUtils.getRawTypeName(param);
                        if (inElementName.getLocalPart().equals(outElementName.getLocalPart()) && inJavaType.equals(outJavaType) && (inTa == null || outTa == null || inTa.equals(outTa)) && (inRawTypeName == null || outRawTypeName == null || inRawTypeName.equals(outRawTypeName))) {
                            inParam.setMode(WebParam.Mode.INOUT);
                            continue;
                        }
                    }
                    if (outParams.size() == 1) {
                        param.setParameterIndex(-1);
                    } else {
                        param.setParameterIndex(index++);
                    }
                }
                params.add(param);
            }
        }
        return params;
    }

    private List<Parameter> getRpcLitParameters(Request req, Response res, Block reqBlock, Block resBlock, List<MessagePart> paramList) {
        ArrayList<Parameter> params = new ArrayList<Parameter>();
        Message inMsg = this.getInputMessage();
        Message outMsg = this.getOutputMessage();
        S2JJAXBModel jaxbModel = ((RpcLitStructure)reqBlock.getType()).getJaxbModel().getS2JJAXBModel();
        List<Parameter> inParams = ModelerUtils.createRpcLitParameters(inMsg, reqBlock, jaxbModel, this.errReceiver);
        List<Parameter> outParams = null;
        if (outMsg != null) {
            outParams = ModelerUtils.createRpcLitParameters(outMsg, resBlock, jaxbModel, this.errReceiver);
        }
        int index = 0;
        for (MessagePart part : paramList) {
            JAXBType type;
            Parameter param = null;
            if (ModelerUtils.isBoundToSOAPBody(part)) {
                if (part.isIN()) {
                    param = ModelerUtils.getParameter(part.getName(), inParams);
                } else if (outParams != null) {
                    param = ModelerUtils.getParameter(part.getName(), outParams);
                }
            } else if (ModelerUtils.isBoundToSOAPHeader(part)) {
                QName headerName = part.getDescriptor();
                JAXBType jaxbType = this.getJAXBType(part);
                Block headerBlock = new Block(headerName, jaxbType, part);
                param = ModelerUtils.createParameter(part.getName(), jaxbType, headerBlock);
                if (part.isIN()) {
                    req.addHeaderBlock(headerBlock);
                } else if (part.isOUT()) {
                    res.addHeaderBlock(headerBlock);
                } else if (part.isINOUT()) {
                    req.addHeaderBlock(headerBlock);
                    res.addHeaderBlock(headerBlock);
                }
            } else if (ModelerUtils.isBoundToMimeContent(part)) {
                List<MIMEContent> mimeContents = part.isIN() || part.isINOUT() ? this.getMimeContents(this.info.bindingOperation.getInput(), this.getInputMessage(), part.getName()) : this.getMimeContents(this.info.bindingOperation.getOutput(), this.getOutputMessage(), part.getName());
                type = this.getAttachmentType(mimeContents, part);
                Block mimeBlock = new Block(type.getName(), type, part);
                param = ModelerUtils.createParameter(part.getName(), type, mimeBlock);
                if (part.isIN()) {
                    req.addAttachmentBlock(mimeBlock);
                } else if (part.isOUT()) {
                    res.addAttachmentBlock(mimeBlock);
                } else if (part.isINOUT()) {
                    String outType;
                    mimeContents = this.getMimeContents(this.info.bindingOperation.getOutput(), this.getOutputMessage(), part.getName());
                    JAXBType outJaxbType = this.getAttachmentType(mimeContents, part);
                    String inType = type.getJavaType().getType().getName();
                    if (!inType.equals(outType = outJaxbType.getJavaType().getType().getName())) {
                        String javaType = "javax.activation.DataHandler";
                        JClass jt = this.options.getCodeModel().ref(javaType);
                        JAXBTypeAndAnnotation jaxbTa = type.getJavaType().getType();
                        jaxbTa.setType(jt);
                    }
                    req.addAttachmentBlock(mimeBlock);
                    res.addAttachmentBlock(mimeBlock);
                }
            } else if (ModelerUtils.isUnbound(part)) {
                QName name = part.getDescriptor();
                type = this.getJAXBType(part);
                Block unboundBlock = new Block(name, type, part);
                if (part.isIN()) {
                    req.addUnboundBlock(unboundBlock);
                } else if (part.isOUT()) {
                    res.addUnboundBlock(unboundBlock);
                } else if (part.isINOUT()) {
                    req.addUnboundBlock(unboundBlock);
                    res.addUnboundBlock(unboundBlock);
                }
                param = ModelerUtils.createParameter(part.getName(), type, unboundBlock);
            }
            if (param == null) continue;
            if (part.isReturn()) {
                param.setParameterIndex(-1);
            } else {
                param.setParameterIndex(index++);
            }
            param.setMode(part.getMode());
            params.add(param);
        }
        for (Parameter param : params) {
            if (param.isIN()) {
                this.setCustomizedParameterName(this.info.portTypeOperation, inMsg, inMsg.getPart(param.getName()), param, false);
                continue;
            }
            if (outMsg == null) continue;
            this.setCustomizedParameterName(this.info.portTypeOperation, outMsg, outMsg.getPart(param.getName()), param, false);
        }
        return params;
    }

    private List<Parameter> getRequestParameters(Request request, List<String> parameterList) {
        Message inputMessage = this.getInputMessage();
        if (inputMessage != null && !inputMessage.parts().hasNext()) {
            return new ArrayList<Parameter>();
        }
        List<Parameter> inParameters = null;
        boolean unwrappable = this.isUnwrappable();
        boolean doneSOAPBody = false;
        for (String inParamName : parameterList) {
            Block reqBlock;
            MessagePart part = inputMessage.getPart(inParamName);
            if (part == null) continue;
            QName reqBodyName = part.getDescriptor();
            JAXBType jaxbReqType = this.getJAXBType(part);
            if (unwrappable) {
                JAXBStructuredType jaxbRequestType = ModelerUtils.createJAXBStructureType(jaxbReqType);
                reqBlock = new Block(reqBodyName, jaxbRequestType, part);
                if (ModelerUtils.isBoundToSOAPBody(part)) {
                    request.addBodyBlock(reqBlock);
                } else if (ModelerUtils.isUnbound(part)) {
                    request.addUnboundBlock(reqBlock);
                }
                inParameters = ModelerUtils.createUnwrappedParameters(jaxbRequestType, reqBlock);
                for (Parameter param : inParameters) {
                    this.setCustomizedParameterName(this.info.portTypeOperation, inputMessage, part, param, unwrappable);
                }
                continue;
            }
            reqBlock = new Block(reqBodyName, jaxbReqType, part);
            if (ModelerUtils.isBoundToSOAPBody(part) && !doneSOAPBody) {
                doneSOAPBody = true;
                request.addBodyBlock(reqBlock);
            } else if (ModelerUtils.isBoundToSOAPHeader(part)) {
                request.addHeaderBlock(reqBlock);
            } else if (ModelerUtils.isBoundToMimeContent(part)) {
                List<MIMEContent> mimeContents = this.getMimeContents(this.info.bindingOperation.getInput(), this.getInputMessage(), part.getName());
                jaxbReqType = this.getAttachmentType(mimeContents, part);
                reqBlock = new Block(jaxbReqType.getName(), jaxbReqType, part);
                request.addAttachmentBlock(reqBlock);
            } else if (ModelerUtils.isUnbound(part)) {
                request.addUnboundBlock(reqBlock);
            }
            if (inParameters == null) {
                inParameters = new ArrayList<Parameter>();
            }
            Parameter param = ModelerUtils.createParameter(part.getName(), jaxbReqType, reqBlock);
            this.setCustomizedParameterName(this.info.portTypeOperation, inputMessage, part, param, false);
            inParameters.add(param);
        }
        return inParameters;
    }

    private void setCustomizedParameterName(TWSDLExtensible extension, Message msg, MessagePart part, Parameter param, boolean wrapperStyle) {
        String customName;
        JAXWSBinding jaxwsBinding = (JAXWSBinding)WSDLModeler.getExtensionOfType(extension, JAXWSBinding.class);
        if (jaxwsBinding == null) {
            return;
        }
        String paramName = part.getName();
        QName elementName = part.getDescriptor();
        if (wrapperStyle) {
            elementName = param.getType().getName();
        }
        if ((customName = jaxwsBinding.getParameterName(msg.getName(), paramName, elementName, wrapperStyle)) != null && !customName.equals("")) {
            param.setCustomName(customName);
        }
    }

    @Override
    protected boolean isConflictingPortClassName(String name) {
        return false;
    }

    protected boolean isUnwrappable() {
        if (!this.getWrapperStyleCustomization()) {
            return false;
        }
        Message inputMessage = this.getInputMessage();
        Message outputMessage = this.getOutputMessage();
        if (inputMessage != null && inputMessage.numParts() != 1 || outputMessage != null && outputMessage.numParts() != 1) {
            return false;
        }
        MessagePart inputPart = inputMessage != null ? inputMessage.parts().next() : null;
        MessagePart outputPart = outputMessage != null ? outputMessage.parts().next() : null;
        String operationName = this.info.portTypeOperation.getName();
        if (inputPart != null && !inputPart.getDescriptor().getLocalPart().equals(operationName) || outputPart != null && outputPart.getDescriptorKind() != SchemaKinds.XSD_ELEMENT) {
            return false;
        }
        if (inputPart != null && inputPart.getBindingExtensibilityElementKind() != 1 || outputPart != null && outputPart.getBindingExtensibilityElementKind() != 1) {
            return false;
        }
        if (inputPart != null) {
            boolean inputWrappable = false;
            JAXBType inputType = this.getJAXBType(inputPart);
            if (inputType != null) {
                inputWrappable = inputType.isUnwrappable();
            }
            if (outputPart == null) {
                return inputWrappable;
            }
            JAXBType outputType = this.getJAXBType(outputPart);
            if (inputType != null && outputType != null) {
                return inputType.isUnwrappable() && outputType.isUnwrappable();
            }
        }
        return false;
    }

    private boolean getWrapperStyleCustomization() {
        Boolean isWrappable;
        Boolean isWrappable2;
        com.sun.tools.internal.ws.wsdl.document.Operation portTypeOperation = this.info.portTypeOperation;
        JAXWSBinding jaxwsBinding = (JAXWSBinding)WSDLModeler.getExtensionOfType(portTypeOperation, JAXWSBinding.class);
        if (jaxwsBinding != null && (isWrappable2 = jaxwsBinding.isEnableWrapperStyle()) != null) {
            return isWrappable2;
        }
        PortType portType = this.info.port.resolveBinding(this.document).resolvePortType(this.document);
        jaxwsBinding = (JAXWSBinding)WSDLModeler.getExtensionOfType(portType, JAXWSBinding.class);
        if (jaxwsBinding != null && (isWrappable = jaxwsBinding.isEnableWrapperStyle()) != null) {
            return isWrappable;
        }
        jaxwsBinding = (JAXWSBinding)WSDLModeler.getExtensionOfType(this.document.getDefinitions(), JAXWSBinding.class);
        if (jaxwsBinding != null && (isWrappable = jaxwsBinding.isEnableWrapperStyle()) != null) {
            return isWrappable;
        }
        return true;
    }

    protected boolean isSingleInOutPart(Set inputParameterNames, MessagePart outputPart) {
        SOAPOperation soapOperation = (SOAPOperation)WSDLModeler.getExtensionOfType(this.info.bindingOperation, SOAPOperation.class);
        if (soapOperation != null && (soapOperation.isDocument() || this.info.soapBinding.isDocument())) {
            Iterator<MessagePart> iter = this.getInputMessage().parts();
            while (iter.hasNext()) {
                MessagePart part = iter.next();
                if (!outputPart.getName().equals(part.getName()) || !outputPart.getDescriptor().equals(part.getDescriptor())) continue;
                return true;
            }
        } else if (soapOperation != null && soapOperation.isRPC() || this.info.soapBinding.isRPC()) {
            Message inputMessage = this.getInputMessage();
            if (inputParameterNames.contains(outputPart.getName()) && inputMessage.getPart(outputPart.getName()).getDescriptor().equals(outputPart.getDescriptor())) {
                return true;
            }
        }
        return false;
    }

    private List<Parameter> createRpcLitRequestParameters(Request request, List<String> parameterList, Block block) {
        Message message = this.getInputMessage();
        S2JJAXBModel jaxbModel = ((RpcLitStructure)block.getType()).getJaxbModel().getS2JJAXBModel();
        List<Parameter> parameters = ModelerUtils.createRpcLitParameters(message, block, jaxbModel, this.errReceiver);
        for (String paramName : parameterList) {
            JAXBType type;
            Parameter param;
            MessagePart part = message.getPart(paramName);
            if (part == null) continue;
            if (ModelerUtils.isBoundToSOAPHeader(part)) {
                if (parameters == null) {
                    parameters = new ArrayList<Parameter>();
                }
                QName headerName = part.getDescriptor();
                JAXBType jaxbType = this.getJAXBType(part);
                Block headerBlock = new Block(headerName, jaxbType, part);
                request.addHeaderBlock(headerBlock);
                param = ModelerUtils.createParameter(part.getName(), jaxbType, headerBlock);
                if (param == null) continue;
                parameters.add(param);
                continue;
            }
            if (ModelerUtils.isBoundToMimeContent(part)) {
                if (parameters == null) {
                    parameters = new ArrayList<Parameter>();
                }
                List<MIMEContent> mimeContents = this.getMimeContents(this.info.bindingOperation.getInput(), this.getInputMessage(), paramName);
                type = this.getAttachmentType(mimeContents, part);
                Block mimeBlock = new Block(type.getName(), type, part);
                request.addAttachmentBlock(mimeBlock);
                param = ModelerUtils.createParameter(part.getName(), type, mimeBlock);
                if (param == null) continue;
                parameters.add(param);
                continue;
            }
            if (!ModelerUtils.isUnbound(part)) continue;
            if (parameters == null) {
                parameters = new ArrayList<Parameter>();
            }
            QName name = part.getDescriptor();
            type = this.getJAXBType(part);
            Block unboundBlock = new Block(name, type, part);
            request.addUnboundBlock(unboundBlock);
            param = ModelerUtils.createParameter(part.getName(), type, unboundBlock);
            if (param == null) continue;
            parameters.add(param);
        }
        for (Parameter param : parameters) {
            this.setCustomizedParameterName(this.info.portTypeOperation, message, message.getPart(param.getName()), param, false);
        }
        return parameters;
    }

    private String getJavaTypeForMimeType(String mimeType) {
        if (mimeType.equals("image/jpeg") || mimeType.equals("image/gif")) {
            return "java.awt.Image";
        }
        if (mimeType.equals("text/xml") || mimeType.equals("application/xml")) {
            return "javax.xml.transform.Source";
        }
        return "javax.activation.DataHandler";
    }

    private JAXBType getAttachmentType(List<MIMEContent> mimeContents, MessagePart part) {
        if (!this.enableMimeContent()) {
            return this.getJAXBType(part);
        }
        List<String> mimeTypes = this.getAlternateMimeTypes(mimeContents);
        String javaType = mimeTypes.size() > 1 ? "javax.activation.DataHandler" : this.getJavaTypeForMimeType(mimeTypes.get(0));
        S2JJAXBModel jaxbModel = this.getJAXBModelBuilder().getJAXBModel().getS2JJAXBModel();
        JClass jt = this.options.getCodeModel().ref(javaType);
        QName desc = part.getDescriptor();
        TypeAndAnnotation typeAnno = null;
        if (part.getDescriptorKind() == SchemaKinds.XSD_TYPE) {
            typeAnno = jaxbModel.getJavaType(desc);
            desc = new QName("", part.getName());
        } else if (part.getDescriptorKind() == SchemaKinds.XSD_ELEMENT) {
            typeAnno = this.getJAXBModelBuilder().getElementTypeAndAnn(desc);
            if (typeAnno == null) {
                this.error(part, ModelerMessages.WSDLMODELER_JAXB_JAVATYPE_NOTFOUND(part.getDescriptor(), part.getName()));
            }
            for (String mimeType : mimeTypes) {
                if (mimeType.equals("text/xml") || mimeType.equals("application/xml")) continue;
                this.warning(part, ModelerMessages.MIMEMODELER_ELEMENT_PART_INVALID_ELEMENT_MIME_TYPE(part.getName(), mimeType));
            }
        }
        if (typeAnno == null) {
            this.error(part, ModelerMessages.WSDLMODELER_JAXB_JAVATYPE_NOTFOUND(desc, part.getName()));
        }
        return new JAXBType(desc, new JavaSimpleType(new JAXBTypeAndAnnotation(typeAnno, jt)), null, this.getJAXBModelBuilder().getJAXBModel());
    }

    protected void buildJAXBModel(WSDLDocument wsdlDocument) {
        JAXBModelBuilder tempJaxbModelBuilder = new JAXBModelBuilder(this.options, this.classNameCollector, this.forest, this.errReceiver);
        if (this.explicitDefaultPackage != null) {
            tempJaxbModelBuilder.getJAXBSchemaCompiler().forcePackageName(this.options.defaultPackage);
        } else {
            this.options.defaultPackage = this.getJavaPackage();
        }
        List<InputSource> schemas = PseudoSchemaBuilder.build(this, this.options, this.errReceiver);
        for (InputSource schema : schemas) {
            tempJaxbModelBuilder.getJAXBSchemaCompiler().parseSchema(schema);
        }
        tempJaxbModelBuilder.bind();
        this.jaxbModelBuilder = tempJaxbModelBuilder;
    }

    protected String getJavaPackage() {
        String jaxwsPackage = null;
        JAXWSBinding jaxwsCustomization = (JAXWSBinding)WSDLModeler.getExtensionOfType(this.document.getDefinitions(), JAXWSBinding.class);
        if (jaxwsCustomization != null && jaxwsCustomization.getJaxwsPackage() != null) {
            jaxwsPackage = jaxwsCustomization.getJaxwsPackage().getName();
        }
        if (jaxwsPackage != null) {
            return jaxwsPackage;
        }
        String wsdlUri = this.document.getDefinitions().getTargetNamespaceURI();
        return XJC.getDefaultPackageName(wsdlUri);
    }

    protected void createJavaInterfaceForProviderPort(Port port) {
        String interfaceName = "javax.xml.ws.Provider";
        JavaInterface intf = new JavaInterface(interfaceName);
        port.setJavaInterface(intf);
    }

    protected void createJavaInterfaceForPort(Port port, boolean isProvider) {
        if (isProvider) {
            this.createJavaInterfaceForProviderPort(port);
            return;
        }
        String interfaceName = this.getJavaNameOfSEI(port);
        if (this.isConflictingPortClassName(interfaceName)) {
            interfaceName = interfaceName + "_PortType";
        }
        JavaInterface intf = new JavaInterface(interfaceName);
        for (Operation operation : port.getOperations()) {
            this.createJavaMethodForOperation(port, operation, intf);
            for (JavaParameter jParam : operation.getJavaMethod().getParametersList()) {
                Parameter param = jParam.getParameter();
                if (param.getCustomName() == null) continue;
                jParam.setName(param.getCustomName());
            }
        }
        port.setJavaInterface(intf);
    }

    protected String getServiceInterfaceName(QName serviceQName, com.sun.tools.internal.ws.wsdl.document.Service wsdlService) {
        CustomName name;
        String serviceName = wsdlService.getName();
        JAXWSBinding jaxwsCust = (JAXWSBinding)WSDLModeler.getExtensionOfType(wsdlService, JAXWSBinding.class);
        if (jaxwsCust != null && jaxwsCust.getClassName() != null && (name = jaxwsCust.getClassName()) != null && !name.getName().equals("")) {
            return this.makePackageQualified(name.getName());
        }
        return this.makePackageQualified(BindingHelper.mangleNameToClassName(serviceName));
    }

    protected String getJavaNameOfSEI(Port port) {
        CustomName name;
        QName portTypeName = (QName)port.getProperty("com.sun.xml.internal.ws.processor.model.WSDLPortTypeName");
        PortType pt = (PortType)this.document.find(Kinds.PORT_TYPE, portTypeName);
        port.portTypes.put(portTypeName, pt);
        JAXWSBinding jaxwsCust = (JAXWSBinding)WSDLModeler.getExtensionOfType(pt, JAXWSBinding.class);
        if (jaxwsCust != null && jaxwsCust.getClassName() != null && (name = jaxwsCust.getClassName()) != null && !name.getName().equals("")) {
            return this.makePackageQualified(name.getName());
        }
        String interfaceName = portTypeName != null ? this.makePackageQualified(BindingHelper.mangleNameToClassName(portTypeName.getLocalPart())) : this.makePackageQualified(BindingHelper.mangleNameToClassName(port.getName().getLocalPart()));
        return interfaceName;
    }

    private void createJavaMethodForAsyncOperation(Port port, Operation operation, JavaInterface intf) {
        String candidateName = this.getJavaNameForOperation(operation);
        JavaMethod method = new JavaMethod(candidateName, this.options, this.errReceiver);
        assert (operation.getRequest() != null);
        Response response = operation.getResponse();
        Iterator<Parameter> iter = operation.getRequest().getParameters();
        while (iter.hasNext()) {
            Parameter parameter = iter.next();
            if (parameter.getJavaParameter() != null) {
                this.error(operation.getEntity(), ModelerMessages.WSDLMODELER_INVALID_OPERATION(operation.getName().getLocalPart()));
            }
            JavaType parameterType = parameter.getType().getJavaType();
            JavaParameter javaParameter = new JavaParameter(BindingHelper.mangleNameToVariableName(parameter.getName()), parameterType, parameter, parameter.getLinkedParameter() != null);
            if (javaParameter.isHolder()) {
                javaParameter.setHolderName(Holder.class.getName());
            }
            method.addParameter(javaParameter);
            parameter.setJavaParameter(javaParameter);
        }
        if (response != null) {
            String resultParameterName = (String)operation.getProperty("com.sun.xml.internal.ws.processor.modeler.wsdl.resultParameter");
            Parameter resultParameter = response.getParameterByName(resultParameterName);
            JavaType returnType = resultParameter.getType().getJavaType();
            method.setReturnType(returnType);
        }
        operation.setJavaMethod(method);
        intf.addMethod(method);
    }

    protected void createJavaMethodForOperation(Port port, Operation operation, JavaInterface intf) {
        Fault fault;
        if (operation instanceof AsyncOperation) {
            this.createJavaMethodForAsyncOperation(port, operation, intf);
            return;
        }
        String candidateName = this.getJavaNameForOperation(operation);
        JavaMethod method = new JavaMethod(candidateName, this.options, this.errReceiver);
        Parameter returnParam = (Parameter)operation.getProperty("com.sun.xml.internal.ws.processor.modeler.wsdl.resultParameter");
        if (returnParam != null) {
            JavaType parameterType = returnParam.getType().getJavaType();
            method.setReturnType(parameterType);
        } else {
            method.setReturnType(JavaSimpleTypeCreator.VOID_JAVATYPE);
        }
        List parameterOrder = (List)operation.getProperty("com.sun.xml.internal.ws.processor.modeler.wsdl.parameterOrder");
        for (Parameter param : parameterOrder) {
            JavaParameter javaParameter;
            JavaType parameterType = param.getType().getJavaType();
            String name = param.getCustomName() != null ? param.getCustomName() : param.getName();
            if (Names.isJavaReservedWord(name = BindingHelper.mangleNameToVariableName(name))) {
                name = "_" + name;
            }
            if ((javaParameter = new JavaParameter(name, parameterType, param, param.isINOUT() || param.isOUT())).isHolder()) {
                javaParameter.setHolderName(Holder.class.getName());
            }
            method.addParameter(javaParameter);
            param.setJavaParameter(javaParameter);
        }
        operation.setJavaMethod(method);
        intf.addMethod(method);
        String opName = BindingHelper.mangleNameToVariableName(operation.getName().getLocalPart());
        Iterator<Fault> iter = operation.getFaults();
        while (iter != null && iter.hasNext()) {
            fault = iter.next();
            this.createJavaExceptionFromLiteralType(fault, port, opName);
        }
        Iterator<Fault> iter2 = operation.getFaults();
        while (iter2.hasNext()) {
            fault = iter2.next();
            JavaException javaException = fault.getJavaException();
            method.addException(javaException.getName());
        }
    }

    protected boolean createJavaExceptionFromLiteralType(Fault fault, Port port, String operationName) {
        JavaException existingJavaException;
        JAXBType faultType = (JAXBType)fault.getBlock().getType();
        String exceptionName = fault.getName();
        JAXBStructuredType jaxbStruct = new JAXBStructuredType(new QName(fault.getBlock().getName().getNamespaceURI(), fault.getName()));
        QName memberName = fault.getElementName();
        JAXBElementMember jaxbMember = new JAXBElementMember(memberName, faultType);
        String javaMemberName = this.getLiteralJavaMemberName(fault);
        JavaStructureMember javaMember = new JavaStructureMember(javaMemberName, faultType.getJavaType(), jaxbMember);
        jaxbMember.setJavaStructureMember(javaMember);
        javaMember.setReadMethod(Names.getJavaMemberReadMethod(javaMember));
        javaMember.setInherited(false);
        jaxbMember.setJavaStructureMember(javaMember);
        jaxbStruct.add(jaxbMember);
        if (this.isConflictingExceptionClassName(exceptionName)) {
            exceptionName = exceptionName + "_Exception";
        }
        if ((existingJavaException = (JavaException)this._javaExceptions.get(exceptionName)) != null && existingJavaException.getName().equals(exceptionName) && (((JAXBType)existingJavaException.getOwner()).getName().equals(jaxbStruct.getName()) || ModelerUtils.isEquivalentLiteralStructures(jaxbStruct, (JAXBStructuredType)existingJavaException.getOwner()))) {
            if (faultType instanceof JAXBStructuredType) {
                fault.getBlock().setType((JAXBType)existingJavaException.getOwner());
            }
            fault.setJavaException(existingJavaException);
            return false;
        }
        JavaException javaException = new JavaException(exceptionName, false, jaxbStruct);
        javaException.add(javaMember);
        jaxbStruct.setJavaType(javaException);
        this._javaExceptions.put(javaException.getName(), javaException);
        fault.setJavaException(javaException);
        return true;
    }

    protected boolean isRequestResponse() {
        return this.info.portTypeOperation.getStyle() == OperationStyle.REQUEST_RESPONSE;
    }

    protected List<String> getAsynParameterOrder() {
        ArrayList<String> parameterList = new ArrayList<String>();
        Message inputMessage = this.getInputMessage();
        List<MessagePart> inputParts = inputMessage.getParts();
        for (MessagePart part : inputParts) {
            parameterList.add(part.getName());
        }
        return parameterList;
    }

    protected List<MessagePart> getParameterOrder() {
        List<Object> parameterList;
        ArrayList<MessagePart> params = new ArrayList<MessagePart>();
        String parameterOrder = this.info.portTypeOperation.getParameterOrder();
        boolean parameterOrderPresent = false;
        if (parameterOrder != null && !parameterOrder.trim().equals("")) {
            parameterList = XmlUtil.parseTokenList(parameterOrder);
            parameterOrderPresent = true;
        } else {
            parameterList = new ArrayList();
        }
        Message inputMessage = this.getInputMessage();
        Message outputMessage = this.getOutputMessage();
        List<MessagePart> outputParts = null;
        List<MessagePart> inputParts = inputMessage.getParts();
        for (MessagePart part : inputParts) {
            part.setMode(WebParam.Mode.IN);
            part.setReturn(false);
        }
        if (this.isRequestResponse()) {
            outputParts = outputMessage.getParts();
            for (MessagePart part : outputParts) {
                part.setMode(WebParam.Mode.OUT);
                part.setReturn(false);
            }
        }
        if (parameterOrderPresent) {
            boolean validParameterOrder = true;
            for (String string : parameterList) {
                boolean partFound = false;
                for (MessagePart messagePart : inputParts) {
                    if (!string.equals(messagePart.getName())) continue;
                    partFound = true;
                    break;
                }
                if (!partFound) {
                    for (MessagePart messagePart : outputParts) {
                        if (!string.equals(messagePart.getName())) continue;
                        partFound = true;
                        break;
                    }
                }
                if (partFound) continue;
                this.warning(this.info.operation.getEntity(), ModelerMessages.WSDLMODELER_INVALID_PARAMETERORDER_PARAMETER(string, this.info.operation.getName().getLocalPart()));
                validParameterOrder = false;
            }
            ArrayList<MessagePart> arrayList = new ArrayList<MessagePart>();
            ArrayList<MessagePart> outputUnlistedParts = new ArrayList<MessagePart>();
            if (validParameterOrder) {
                for (String string : parameterList) {
                    MessagePart outPart;
                    MessagePart part = inputMessage.getPart(string);
                    if (part != null) {
                        params.add(part);
                        continue;
                    }
                    if (!this.isRequestResponse() || (outPart = outputMessage.getPart(string)) == null) continue;
                    params.add(outPart);
                }
                for (MessagePart messagePart : inputParts) {
                    if (parameterList.contains(messagePart.getName())) continue;
                    arrayList.add(messagePart);
                }
                if (this.isRequestResponse()) {
                    for (MessagePart messagePart : outputParts) {
                        MessagePart inPart;
                        if (!parameterList.contains(messagePart.getName())) {
                            inPart = inputMessage.getPart(messagePart.getName());
                            if (inPart != null && inPart.getDescriptor().equals(messagePart.getDescriptor())) {
                                inPart.setMode(WebParam.Mode.INOUT);
                                continue;
                            }
                            outputUnlistedParts.add(messagePart);
                            continue;
                        }
                        inPart = inputMessage.getPart(messagePart.getName());
                        if (inPart != null && inPart.getDescriptor().equals(messagePart.getDescriptor())) {
                            inPart.setMode(WebParam.Mode.INOUT);
                            continue;
                        }
                        if (params.contains(messagePart)) continue;
                        params.add(messagePart);
                    }
                    if (outputUnlistedParts.size() == 1) {
                        MessagePart resultPart = (MessagePart)outputUnlistedParts.get(0);
                        resultPart.setReturn(true);
                        params.add(resultPart);
                        outputUnlistedParts.clear();
                    }
                }
                for (MessagePart messagePart : arrayList) {
                    params.add(messagePart);
                }
                for (MessagePart messagePart : outputUnlistedParts) {
                    params.add(messagePart);
                }
                return params;
            }
            this.warning(this.info.operation.getEntity(), ModelerMessages.WSDLMODELER_INVALID_PARAMETER_ORDER_INVALID_PARAMETER_ORDER(this.info.operation.getName().getLocalPart()));
            parameterList.clear();
        }
        ArrayList<MessagePart> outParts = new ArrayList<MessagePart>();
        for (MessagePart messagePart : inputParts) {
            params.add(messagePart);
        }
        if (this.isRequestResponse()) {
            for (MessagePart messagePart : outputParts) {
                MessagePart inPart = inputMessage.getPart(messagePart.getName());
                if (inPart != null && messagePart.getDescriptorKind() == inPart.getDescriptorKind() && messagePart.getDescriptor().equals(inPart.getDescriptor())) {
                    inPart.setMode(WebParam.Mode.INOUT);
                    continue;
                }
                outParts.add(messagePart);
            }
            for (MessagePart messagePart : outParts) {
                if (outParts.size() == 1) {
                    messagePart.setReturn(true);
                }
                params.add(messagePart);
            }
        }
        return params;
    }

    protected String getClassName(Port port, String suffix) {
        String prefix = BindingHelper.mangleNameToClassName(port.getName().getLocalPart());
        return this.options.defaultPackage + "." + prefix + suffix;
    }

    @Override
    protected boolean isConflictingServiceClassName(String name) {
        return this.conflictsWithSEIClass(name) || this.conflictsWithJAXBClass(name) || this.conflictsWithExceptionClass(name);
    }

    private boolean conflictsWithSEIClass(String name) {
        Set<String> seiNames = this.classNameCollector.getSeiClassNames();
        return seiNames != null && seiNames.contains(name);
    }

    private boolean conflictsWithJAXBClass(String name) {
        Set<String> jaxbNames = this.classNameCollector.getJaxbGeneratedClassNames();
        return jaxbNames != null && jaxbNames.contains(name);
    }

    private boolean conflictsWithExceptionClass(String name) {
        Set<String> exceptionNames = this.classNameCollector.getExceptionClassNames();
        return exceptionNames != null && exceptionNames.contains(name);
    }

    @Override
    protected boolean isConflictingExceptionClassName(String name) {
        return this.conflictsWithSEIClass(name) || this.conflictsWithJAXBClass(name);
    }

    protected JAXBModelBuilder getJAXBModelBuilder() {
        return this.jaxbModelBuilder;
    }

    protected boolean validateWSDLBindingStyle(Binding binding) {
        SOAPBinding soapBinding = (SOAPBinding)WSDLModeler.getExtensionOfType(binding, SOAPBinding.class);
        if (soapBinding == null) {
            soapBinding = (SOAPBinding)WSDLModeler.getExtensionOfType(binding, SOAP12Binding.class);
        }
        if (soapBinding == null) {
            return false;
        }
        if (soapBinding.getStyle() == null) {
            soapBinding.setStyle(SOAPStyle.DOCUMENT);
        }
        SOAPStyle opStyle = soapBinding.getStyle();
        Iterator iter = binding.operations();
        while (iter.hasNext()) {
            SOAPStyle currOpStyle;
            BindingOperation bindingOperation = (BindingOperation)iter.next();
            SOAPOperation soapOperation = (SOAPOperation)WSDLModeler.getExtensionOfType(bindingOperation, SOAPOperation.class);
            if (soapOperation == null || (currOpStyle = soapOperation.getStyle() != null ? soapOperation.getStyle() : soapBinding.getStyle()).equals(opStyle)) continue;
            return false;
        }
        return true;
    }

    private void applyWrapperStyleCustomization(Port port, PortType portType) {
        Boolean wrapperStyle;
        JAXWSBinding jaxwsBinding = (JAXWSBinding)WSDLModeler.getExtensionOfType(portType, JAXWSBinding.class);
        Boolean bl = wrapperStyle = jaxwsBinding != null ? jaxwsBinding.isEnableWrapperStyle() : null;
        if (wrapperStyle != null) {
            port.setWrapped(wrapperStyle);
        }
    }

    protected static void setDocumentationIfPresent(ModelObject obj, Documentation documentation) {
        if (documentation != null && documentation.getContent() != null) {
            obj.setJavaDoc(documentation.getContent());
        }
    }

    protected String getJavaNameForOperation(Operation operation) {
        String name = operation.getJavaMethodName();
        if (Names.isJavaReservedWord(name)) {
            name = "_" + name;
        }
        return name;
    }

    private void reportError(Entity entity, String formattedMsg, Exception nestedException) {
        Locator locator = entity == null ? null : entity.getLocator();
        SAXParseException2 e = new SAXParseException2(formattedMsg, locator, nestedException);
        this.errReceiver.error(e);
    }

    protected static enum StyleAndUse {
        RPC_LITERAL,
        DOC_LITERAL;

    }
}

