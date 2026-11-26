/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp.el;

@Deprecated
public class ELException
extends Exception {
    private static final long serialVersionUID = -3920470039225321534L;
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

