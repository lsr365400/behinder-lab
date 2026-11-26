/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

import com.sun.javadoc.SourcePosition;
import com.sun.tools.doclets.internal.toolkit.Configuration;
import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public class MessageRetriever {
    private final Configuration configuration;
    private final String resourcelocation;
    private ResourceBundle messageRB;

    public MessageRetriever(ResourceBundle resourceBundle) {
        this.configuration = null;
        this.messageRB = resourceBundle;
        this.resourcelocation = null;
    }

    public MessageRetriever(Configuration configuration, String string) {
        this.configuration = configuration;
        this.resourcelocation = string;
    }

    public String getText(String string, Object ... objectArray) throws MissingResourceException {
        if (this.messageRB == null) {
            try {
                this.messageRB = ResourceBundle.getBundle(this.resourcelocation);
            } catch (MissingResourceException missingResourceException) {
                throw new Error("Fatal: Resource (" + this.resourcelocation + ") for javadoc doclets is missing.");
            }
        }
        String string2 = this.messageRB.getString(string);
        return MessageFormat.format(string2, objectArray);
    }

    private void printError(SourcePosition sourcePosition, String string) {
        this.configuration.root.printError(sourcePosition, string);
    }

    private void printError(String string) {
        this.configuration.root.printError(string);
    }

    private void printWarning(SourcePosition sourcePosition, String string) {
        this.configuration.root.printWarning(sourcePosition, string);
    }

    private void printWarning(String string) {
        this.configuration.root.printWarning(string);
    }

    private void printNotice(SourcePosition sourcePosition, String string) {
        this.configuration.root.printNotice(sourcePosition, string);
    }

    private void printNotice(String string) {
        this.configuration.root.printNotice(string);
    }

    public void error(SourcePosition sourcePosition, String string, Object ... objectArray) {
        this.printError(sourcePosition, this.getText(string, objectArray));
    }

    public void error(String string, Object ... objectArray) {
        this.printError(this.getText(string, objectArray));
    }

    public void warning(SourcePosition sourcePosition, String string, Object ... objectArray) {
        if (this.configuration.showMessage(sourcePosition, string)) {
            this.printWarning(sourcePosition, this.getText(string, objectArray));
        }
    }

    public void warning(String string, Object ... objectArray) {
        this.printWarning(this.getText(string, objectArray));
    }

    public void notice(SourcePosition sourcePosition, String string, Object ... objectArray) {
        this.printNotice(sourcePosition, this.getText(string, objectArray));
    }

    public void notice(String string, Object ... objectArray) {
        this.printNotice(this.getText(string, objectArray));
    }
}

