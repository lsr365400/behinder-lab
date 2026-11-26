/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.tools.internal.ws.processor.model.AbstractType;
import com.sun.tools.internal.ws.processor.model.AsyncOperationType;
import com.sun.tools.internal.ws.processor.model.Operation;
import com.sun.tools.internal.ws.processor.model.java.JavaSimpleType;
import com.sun.tools.internal.ws.processor.model.java.JavaType;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBTypeAndAnnotation;
import com.sun.tools.internal.ws.wsdl.framework.Entity;
import java.util.concurrent.Future;
import javax.xml.namespace.QName;
import javax.xml.ws.AsyncHandler;
import javax.xml.ws.Response;

public class AsyncOperation
extends Operation {
    private Operation operation;
    private boolean _async;
    private AsyncOperationType _asyncOpType;
    private AbstractType _responseBean;

    public AsyncOperation(Entity entity) {
        super(entity);
    }

    public AsyncOperation(Operation operation, Entity entity) {
        super(operation, entity);
        this.operation = operation;
    }

    public AsyncOperation(QName name, Entity entity) {
        super(name, entity);
    }

    public boolean isAsync() {
        return this._async;
    }

    public void setAsyncType(AsyncOperationType type) {
        this._asyncOpType = type;
        this._async = true;
    }

    public AsyncOperationType getAsyncType() {
        return this._asyncOpType;
    }

    public void setResponseBean(AbstractType type) {
        this._responseBean = type;
    }

    public AbstractType getResponseBeanType() {
        return this._responseBean;
    }

    public JavaType getResponseBeanJavaType() {
        JCodeModel cm = this._responseBean.getJavaType().getType().getType().owner();
        if (this._asyncOpType.equals(AsyncOperationType.CALLBACK)) {
            JClass future = cm.ref(Future.class).narrow(cm.ref(Object.class).wildcard());
            return new JavaSimpleType(new JAXBTypeAndAnnotation(future));
        }
        if (this._asyncOpType.equals(AsyncOperationType.POLLING)) {
            JClass polling = cm.ref(Response.class).narrow(this._responseBean.getJavaType().getType().getType().boxify());
            return new JavaSimpleType(new JAXBTypeAndAnnotation(polling));
        }
        return null;
    }

    public JavaType getCallBackType() {
        if (this._asyncOpType.equals(AsyncOperationType.CALLBACK)) {
            JCodeModel cm = this._responseBean.getJavaType().getType().getType().owner();
            JClass cb = cm.ref(AsyncHandler.class).narrow(this._responseBean.getJavaType().getType().getType().boxify());
            return new JavaSimpleType(new JAXBTypeAndAnnotation(cb));
        }
        return null;
    }

    public Operation getNormalOperation() {
        return this.operation;
    }

    public void setNormalOperation(Operation operation) {
        this.operation = operation;
    }

    @Override
    public String getJavaMethodName() {
        return super.getJavaMethodName() + "Async";
    }
}

