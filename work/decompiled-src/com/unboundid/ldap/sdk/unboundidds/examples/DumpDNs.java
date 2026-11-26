/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.examples;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.ldap.sdk.IntermediateResponseListener;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionOptions;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SearchScope;
import com.unboundid.ldap.sdk.unboundidds.extensions.StreamDirectoryValuesExtendedRequest;
import com.unboundid.ldap.sdk.unboundidds.extensions.StreamDirectoryValuesIntermediateResponse;
import com.unboundid.util.LDAPCommandLineTool;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.ArgumentParser;
import com.unboundid.util.args.DNArgument;
import com.unboundid.util.args.FileArgument;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class DumpDNs
extends LDAPCommandLineTool
implements IntermediateResponseListener {
    private static final long serialVersionUID = 774432759537092866L;
    @Nullable
    private DNArgument baseDN = null;
    @Nullable
    private FileArgument outputFile = null;
    @NotNull
    private final AtomicLong dnsWritten = new AtomicLong(0L);
    @Nullable
    private PrintStream outputStream = null;

    public static void main(@NotNull String[] args2) {
        ResultCode resultCode = DumpDNs.main(args2, System.out, System.err);
        if (resultCode != ResultCode.SUCCESS) {
            System.exit(resultCode.intValue());
        }
    }

    @NotNull
    public static ResultCode main(@NotNull String[] args2, @Nullable OutputStream outStream, @Nullable OutputStream errStream) {
        DumpDNs tool = new DumpDNs(outStream, errStream);
        return tool.runTool(args2);
    }

    public DumpDNs(@Nullable OutputStream outStream, @Nullable OutputStream errStream) {
        super(outStream, errStream);
    }

    @Override
    @NotNull
    public String getToolName() {
        return "dump-dns";
    }

    @Override
    @NotNull
    public String getToolDescription() {
        return "Obtain a listing of all of the DNs for all entries below a specified base DN in the Directory Server.";
    }

    @Override
    @NotNull
    public String getToolVersion() {
        return "6.0.3";
    }

    @Override
    public boolean supportsInteractiveMode() {
        return true;
    }

    @Override
    public boolean defaultsToInteractiveMode() {
        return true;
    }

    @Override
    protected boolean defaultToPromptForBindPassword() {
        return true;
    }

    @Override
    public boolean supportsPropertiesFile() {
        return true;
    }

    @Override
    protected boolean includeAlternateLongIdentifiers() {
        return true;
    }

    @Override
    protected boolean supportsSSLDebugging() {
        return true;
    }

    @Override
    public void addNonLDAPArguments(@NotNull ArgumentParser parser) throws ArgumentException {
        this.baseDN = new DNArgument(Character.valueOf('b'), "baseDN", true, 1, "{dn}", "The base DN below which to dump the DNs of all entries in the Directory Server.");
        this.baseDN.addLongIdentifier("base-dn", true);
        parser.addArgument(this.baseDN);
        this.outputFile = new FileArgument(Character.valueOf('f'), "outputFile", false, 1, "{path}", "The path of the output file to which the entry DNs will be written.  If this is not provided, then entry DNs will be written to standard output.", false, true, true, false);
        this.outputFile.addLongIdentifier("output-file", true);
        parser.addArgument(this.outputFile);
    }

    @Override
    @NotNull
    public LDAPConnectionOptions getConnectionOptions() {
        LDAPConnectionOptions options = new LDAPConnectionOptions();
        options.setUseSynchronousMode(true);
        options.setResponseTimeoutMillis(0L);
        return options;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public ResultCode doToolProcessing() {
        LDAPConnection conn;
        File f = this.outputFile.getValue();
        if (f == null) {
            this.outputStream = this.getOut();
        } else {
            try {
                this.outputStream = new PrintStream(new BufferedOutputStream(new FileOutputStream(f)));
            } catch (IOException ioe) {
                this.err("Unable to open output file '", f.getAbsolutePath(), " for writing:  ", StaticUtils.getExceptionMessage(ioe));
                return ResultCode.LOCAL_ERROR;
            }
        }
        try {
            conn = this.getConnection();
        } catch (LDAPException le) {
            this.err("Unable to obtain a connection to the Directory Server:  ", le.getExceptionMessage());
            return le.getResultCode();
        }
        StreamDirectoryValuesExtendedRequest streamValuesRequest = new StreamDirectoryValuesExtendedRequest(this.baseDN.getStringValue(), SearchScope.SUB, false, null, 1000, new Control[0]);
        streamValuesRequest.setIntermediateResponseListener(this);
        streamValuesRequest.setResponseTimeoutMillis(0L);
        try {
            ExtendedResult streamValuesResult = conn.processExtendedOperation(streamValuesRequest);
            this.err("Processing completed.  ", this.dnsWritten.get(), " DNs written.");
            ResultCode resultCode = streamValuesResult.getResultCode();
            return resultCode;
        } catch (LDAPException le) {
            this.err("Unable  to send the stream directory values extended request to the Directory Server:  ", le.getExceptionMessage());
            ResultCode resultCode = le.getResultCode();
            return resultCode;
        } finally {
            if (f != null) {
                this.outputStream.close();
            }
            conn.close();
        }
    }

    @Override
    @NotNull
    public LinkedHashMap<String[], String> getExampleUsages() {
        LinkedHashMap<String[], String> exampleMap = new LinkedHashMap<String[], String>(StaticUtils.computeMapCapacity(1));
        String[] args2 = new String[]{"--hostname", "server.example.com", "--port", "389", "--bindDN", "uid=admin,dc=example,dc=com", "--bindPassword", "password", "--baseDN", "dc=example,dc=com", "--outputFile", "example-dns.txt"};
        exampleMap.put(args2, "Dump all entry DNs at or below 'dc=example,dc=com' to the file 'example-dns.txt'");
        return exampleMap;
    }

    @Override
    public void intermediateResponseReturned(@NotNull IntermediateResponse intermediateResponse) {
        List<ASN1OctetString> values2;
        StreamDirectoryValuesIntermediateResponse streamValuesIR;
        try {
            streamValuesIR = new StreamDirectoryValuesIntermediateResponse(intermediateResponse);
        } catch (LDAPException le) {
            this.err("Unable to parse an intermediate response message as a stream directory values intermediate response:  ", le.getExceptionMessage());
            return;
        }
        String diagnosticMessage = streamValuesIR.getDiagnosticMessage();
        if (diagnosticMessage != null && !diagnosticMessage.isEmpty()) {
            this.err(diagnosticMessage);
        }
        if ((values2 = streamValuesIR.getValues()) != null && !values2.isEmpty()) {
            for (ASN1OctetString s : values2) {
                this.outputStream.println(s.toString());
            }
            long updatedCount = this.dnsWritten.addAndGet(values2.size());
            if (this.outputFile.isPresent()) {
                this.err(updatedCount, " DNs written.");
            }
        }
    }
}

