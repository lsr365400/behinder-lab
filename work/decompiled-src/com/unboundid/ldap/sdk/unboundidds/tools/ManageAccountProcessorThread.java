/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tools;

import com.unboundid.ldap.sdk.unboundidds.extensions.PasswordPolicyStateExtendedRequest;
import com.unboundid.ldap.sdk.unboundidds.tools.ManageAccountProcessor;
import com.unboundid.util.NotNull;

final class ManageAccountProcessorThread
extends Thread {
    @NotNull
    private final ManageAccountProcessor processor;

    ManageAccountProcessorThread(int threadNumber, @NotNull ManageAccountProcessor processor) {
        this.setName("manage-account Processor Thread " + threadNumber);
        this.processor = processor;
    }

    @Override
    public void run() {
        PasswordPolicyStateExtendedRequest request;
        while ((request = this.processor.getRequest()) != null) {
            this.processor.process(request);
        }
        return;
    }
}

