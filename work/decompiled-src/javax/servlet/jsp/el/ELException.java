/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp.el;

public class ELException
extends Exception {
    private Throwable mRootCause;

    public ELException() {
    }

    public ELException(String pMessage) {
        super(pMessage);
    }

    public ELException(Throwable pRootCause) {
        super(pRootCause.getLocalizedMessage());
        this.mRootCause = pRootCause;
    }

    public ELException(String pMessage, Throwable pRootCause) {
        super(pMessage);
        this.mRootCause = pRootCause;
    }

    public Throwable getRootCause() {
        return this.mRootCause;
    }
}

