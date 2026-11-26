/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.tools.ToolInvocationLogDetails;
import com.unboundid.ldap.sdk.unboundidds.tools.ToolInvocationLogShutdownHook;
import com.unboundid.ldap.sdk.unboundidds.tools.ToolInvocationLogger;
import com.unboundid.util.CommandLineToolInteractiveModeProcessor;
import com.unboundid.util.CommandLineToolShutdownHook;
import com.unboundid.util.CryptoHelper;
import com.unboundid.util.Debug;
import com.unboundid.util.DebugType;
import com.unboundid.util.ExampleCommandLineArgument;
import com.unboundid.util.Extensible;
import com.unboundid.util.LDAPSDKUsageException;
import com.unboundid.util.NotNull;
import com.unboundid.util.NullOutputStream;
import com.unboundid.util.Nullable;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.PasswordFileReader;
import com.unboundid.util.SASLUtils;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.TeeOutputStream;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.UtilityMessages;
import com.unboundid.util.args.Argument;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.ArgumentHelper;
import com.unboundid.util.args.ArgumentParser;
import com.unboundid.util.args.BooleanArgument;
import com.unboundid.util.args.FileArgument;
import com.unboundid.util.args.SubCommand;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;

@Extensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public abstract class CommandLineTool {
    @Nullable
    private BooleanArgument appendToOutputFileArgument = null;
    @Nullable
    private BooleanArgument helpArgument = null;
    @Nullable
    private BooleanArgument helpSASLArgument = null;
    @Nullable
    private BooleanArgument helpSubcommandsArgument = null;
    @Nullable
    private BooleanArgument interactiveArgument = null;
    @Nullable
    private BooleanArgument teeOutputArgument = null;
    @Nullable
    private BooleanArgument versionArgument = null;
    @Nullable
    private FileArgument outputFileArgument = null;
    @NotNull
    private final List<BooleanArgument> enableSSLDebuggingArguments;
    @NotNull
    private final PasswordFileReader passwordFileReader;
    @NotNull
    private final PrintStream originalOut;
    @NotNull
    private final PrintStream originalErr;
    @NotNull
    private volatile PrintStream out;
    @NotNull
    private volatile PrintStream err;

    public CommandLineTool(@Nullable OutputStream outStream, @Nullable OutputStream errStream) {
        if (CryptoHelper.usingFIPSMode()) {
            Debug.debug(Level.INFO, DebugType.OTHER, "Running in FIPS 140-2-compliant mode.");
        }
        this.out = outStream == null ? NullOutputStream.getPrintStream() : new PrintStream(outStream);
        this.err = errStream == null ? NullOutputStream.getPrintStream() : new PrintStream(errStream);
        this.originalOut = this.out;
        this.originalErr = this.err;
        this.passwordFileReader = new PasswordFileReader(this.out, this.err);
        this.enableSSLDebuggingArguments = new ArrayList<BooleanArgument>(1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @NotNull
    public final ResultCode runTool(@Nullable String ... args2) {
        ArgumentParser parser;
        try {
            parser = this.createArgumentParser();
            boolean exceptionFromParsingWithNoArgumentsExplicitlyProvided = false;
            if (this.supportsInteractiveMode() && this.defaultsToInteractiveMode() && (args2 == null || args2.length == 0)) {
                try {
                    parser.parse(StaticUtils.NO_STRINGS);
                } catch (Exception e) {
                    Debug.debugException(e);
                    exceptionFromParsingWithNoArgumentsExplicitlyProvided = true;
                }
            } else if (args2 == null) {
                parser.parse(StaticUtils.NO_STRINGS);
            } else {
                parser.parse(args2);
            }
            File generatedPropertiesFile = parser.getGeneratedPropertiesFile();
            if (this.supportsPropertiesFile() && generatedPropertiesFile != null) {
                this.wrapOut(0, StaticUtils.TERMINAL_WIDTH_COLUMNS - 1, UtilityMessages.INFO_CL_TOOL_WROTE_PROPERTIES_FILE.get(generatedPropertiesFile.getAbsolutePath()));
                return ResultCode.SUCCESS;
            }
            if (this.helpArgument.isPresent()) {
                this.out(parser.getUsageString(StaticUtils.TERMINAL_WIDTH_COLUMNS - 1));
                this.displayExampleUsages(parser);
                return ResultCode.SUCCESS;
            }
            if (this.helpSASLArgument != null && this.helpSASLArgument.isPresent()) {
                String mechanism = null;
                Argument saslOptionArgument = parser.getNamedArgument("saslOption");
                if (saslOptionArgument != null && saslOptionArgument.isPresent()) {
                    for (String value : saslOptionArgument.getValueStringRepresentations(false)) {
                        String mech;
                        String lowerValue = StaticUtils.toLowerCase(value);
                        if (!lowerValue.startsWith("mech=") || (mech = value.substring(5).trim()).isEmpty()) continue;
                        mechanism = mech;
                        break;
                    }
                }
                this.out(SASLUtils.getUsageString(mechanism, StaticUtils.TERMINAL_WIDTH_COLUMNS - 1));
                return ResultCode.SUCCESS;
            }
            if (this.helpSubcommandsArgument != null && this.helpSubcommandsArgument.isPresent()) {
                TreeMap<String, SubCommand> subCommands = CommandLineTool.getSortedSubCommands(parser);
                for (SubCommand sc : subCommands.values()) {
                    StringBuilder nameBuffer = new StringBuilder();
                    Iterator<String> nameIterator = sc.getNames(false).iterator();
                    while (nameIterator.hasNext()) {
                        nameBuffer.append(nameIterator.next());
                        if (!nameIterator.hasNext()) continue;
                        nameBuffer.append(", ");
                    }
                    this.out(nameBuffer.toString());
                    for (String descriptionLine : StaticUtils.wrapLine(sc.getDescription(), StaticUtils.TERMINAL_WIDTH_COLUMNS - 3)) {
                        this.out("  " + descriptionLine);
                    }
                    this.out(new Object[0]);
                }
                this.wrapOut(0, StaticUtils.TERMINAL_WIDTH_COLUMNS - 1, UtilityMessages.INFO_CL_TOOL_USE_SUBCOMMAND_HELP.get(this.getToolName()));
                return ResultCode.SUCCESS;
            }
            if (this.versionArgument != null && this.versionArgument.isPresent()) {
                this.out(this.getToolVersion());
                return ResultCode.SUCCESS;
            }
            for (BooleanArgument a : this.enableSSLDebuggingArguments) {
                if (!a.isPresent()) continue;
                StaticUtils.setSystemProperty("javax.net.debug", "all");
            }
            boolean extendedValidationDone = false;
            if (this.interactiveArgument != null && (this.interactiveArgument.isPresent() || this.defaultsToInteractiveMode() && (args2 == null || args2.length == 0) && (parser.getArgumentsSetFromPropertiesFile().isEmpty() || exceptionFromParsingWithNoArgumentsExplicitlyProvided))) {
                try {
                    List<String> interactiveArgs = this.requestToolArgumentsInteractively(parser);
                    if (interactiveArgs == null) {
                        CommandLineToolInteractiveModeProcessor processor = new CommandLineToolInteractiveModeProcessor(this, parser);
                        processor.doInteractiveModeProcessing();
                        extendedValidationDone = true;
                    } else {
                        ArgumentHelper.reset(parser);
                        parser.parse(StaticUtils.toArray(interactiveArgs, String.class));
                    }
                } catch (LDAPException le) {
                    Debug.debugException(le);
                    String message = le.getMessage();
                    if (message != null && !message.isEmpty()) {
                        this.err(message);
                    }
                    return le.getResultCode();
                }
            }
            if (!extendedValidationDone) {
                this.doExtendedArgumentValidation();
            }
        } catch (ArgumentException ae) {
            Debug.debugException(ae);
            this.err(ae.getMessage());
            return ResultCode.PARAM_ERROR;
        }
        PrintStream outputFileStream = null;
        if (this.outputFileArgument != null && this.outputFileArgument.isPresent()) {
            File outputFile = this.outputFileArgument.getValue();
            boolean append = this.appendToOutputFileArgument != null && this.appendToOutputFileArgument.isPresent();
            try {
                FileOutputStream fos = new FileOutputStream(outputFile, append);
                outputFileStream = new PrintStream(fos, true, "UTF-8");
            } catch (Exception e) {
                Debug.debugException(e);
                this.err(UtilityMessages.ERR_CL_TOOL_ERROR_CREATING_OUTPUT_FILE.get(outputFile.getAbsolutePath(), StaticUtils.getExceptionMessage(e)));
                return ResultCode.LOCAL_ERROR;
            }
            if (this.teeOutputArgument != null && this.teeOutputArgument.isPresent()) {
                this.out = new PrintStream(new TeeOutputStream(this.out, outputFileStream));
                this.err = new PrintStream(new TeeOutputStream(this.err, outputFileStream));
            } else {
                this.out = outputFileStream;
                this.err = outputFileStream;
            }
        }
        try {
            List<String> argsSetFromPropertiesFiles = parser.getArgumentsSetFromPropertiesFile();
            if (!argsSetFromPropertiesFiles.isEmpty() && !parser.suppressPropertiesFileComment()) {
                for (String line : StaticUtils.wrapLine(UtilityMessages.INFO_CL_TOOL_ARGS_FROM_PROPERTIES_FILE.get(parser.getPropertiesFileUsed().getPath()), StaticUtils.TERMINAL_WIDTH_COLUMNS - 3)) {
                    this.out("# ", line);
                }
                StringBuilder buffer = new StringBuilder();
                for (String s : argsSetFromPropertiesFiles) {
                    if (s.startsWith("-")) {
                        if (buffer.length() > 0) {
                            this.out(buffer);
                            buffer.setLength(0);
                        }
                        buffer.append("#      ");
                        buffer.append(s);
                        continue;
                    }
                    if (buffer.length() == 0) {
                        buffer.append("#      ");
                    } else {
                        buffer.append(' ');
                    }
                    buffer.append(StaticUtils.cleanExampleCommandLineArgument(s));
                }
                if (buffer.length() > 0) {
                    this.out(buffer);
                }
                this.out(new Object[0]);
            }
            CommandLineToolShutdownHook shutdownHook = null;
            AtomicReference<ResultCode> exitCode = new AtomicReference<ResultCode>();
            if (this.registerShutdownHook()) {
                shutdownHook = new CommandLineToolShutdownHook(this, exitCode);
                Runtime.getRuntime().addShutdownHook(shutdownHook);
            }
            ToolInvocationLogDetails logDetails = ToolInvocationLogger.getLogMessageDetails(this.getToolName(), this.logToolInvocationByDefault(), this.getErr());
            ToolInvocationLogShutdownHook logShutdownHook = null;
            if (logDetails.logInvocation()) {
                File propertiesFile;
                HashSet<Argument> argumentsSetFromPropertiesFile = new HashSet<Argument>(StaticUtils.computeMapCapacity(10));
                ArrayList<ObjectPair<String, String>> propertiesFileArgList = new ArrayList<ObjectPair<String, String>>(10);
                CommandLineTool.getToolInvocationPropertiesFileArguments(parser, argumentsSetFromPropertiesFile, propertiesFileArgList);
                ArrayList<ObjectPair<String, String>> providedArgList = new ArrayList<ObjectPair<String, String>>(10);
                CommandLineTool.getToolInvocationProvidedArguments(parser, argumentsSetFromPropertiesFile, providedArgList);
                logShutdownHook = new ToolInvocationLogShutdownHook(logDetails);
                Runtime.getRuntime().addShutdownHook(logShutdownHook);
                String propertiesFilePath = propertiesFileArgList.isEmpty() ? "" : ((propertiesFile = parser.getPropertiesFileUsed()) == null ? "" : propertiesFile.getAbsolutePath());
                ToolInvocationLogger.logLaunchMessage(logDetails, providedArgList, propertiesFileArgList, propertiesFilePath);
            }
            try {
                exitCode.set(this.doToolProcessing());
            } catch (Exception e) {
                Debug.debugException(e);
                this.err(StaticUtils.getExceptionMessage(e));
                exitCode.set(ResultCode.LOCAL_ERROR);
            } finally {
                if (logShutdownHook != null) {
                    Runtime.getRuntime().removeShutdownHook(logShutdownHook);
                    String completionMessage = this.getToolCompletionMessage();
                    if (completionMessage == null) {
                        completionMessage = exitCode.get().getName();
                    }
                    ToolInvocationLogger.logCompletionMessage(logDetails, exitCode.get().intValue(), completionMessage);
                }
                if (shutdownHook != null) {
                    Runtime.getRuntime().removeShutdownHook(shutdownHook);
                }
            }
            ResultCode resultCode = exitCode.get();
            return resultCode;
        } finally {
            if (outputFileStream != null) {
                outputFileStream.close();
            }
        }
    }

    private static void getToolInvocationProvidedArguments(@NotNull ArgumentParser parser, @NotNull Set<Argument> argumentsSetFromPropertiesFile, @NotNull List<ObjectPair<String, String>> argList) {
        Object noValue = null;
        SubCommand subCommand = parser.getSelectedSubCommand();
        if (subCommand != null) {
            argList.add(new ObjectPair<String, Object>(subCommand.getPrimaryName(), noValue));
        }
        for (Argument arg : parser.getNamedArguments()) {
            if (!arg.isPresent() || argumentsSetFromPropertiesFile.contains(arg)) continue;
            if (arg.takesValue()) {
                for (String value : arg.getValueStringRepresentations(false)) {
                    if (arg.isSensitive()) {
                        argList.add(new ObjectPair<String, String>(arg.getIdentifierString(), "*****REDACTED*****"));
                        continue;
                    }
                    argList.add(new ObjectPair<String, String>(arg.getIdentifierString(), value));
                }
                continue;
            }
            argList.add(new ObjectPair<String, Object>(arg.getIdentifierString(), noValue));
        }
        if (subCommand != null) {
            CommandLineTool.getToolInvocationProvidedArguments(subCommand.getArgumentParser(), argumentsSetFromPropertiesFile, argList);
        }
        for (String trailingArgument : parser.getTrailingArguments()) {
            argList.add(new ObjectPair<String, Object>(trailingArgument, noValue));
        }
    }

    private static void getToolInvocationPropertiesFileArguments(@NotNull ArgumentParser parser, @NotNull Set<Argument> argumentsSetFromPropertiesFile, @NotNull List<ObjectPair<String, String>> argList) {
        SubCommand subCommand = parser.getSelectedSubCommand();
        ArgumentParser subCommandParser = subCommand == null ? null : subCommand.getArgumentParser();
        Object noValue = null;
        Iterator<String> iterator2 = parser.getArgumentsSetFromPropertiesFile().iterator();
        while (iterator2.hasNext()) {
            String arg = iterator2.next();
            if (arg.startsWith("-")) {
                Argument a;
                if (arg.startsWith("--")) {
                    String longIdentifier = arg.substring(2);
                    a = parser.getNamedArgument(longIdentifier);
                    if (a == null && subCommandParser != null) {
                        a = subCommandParser.getNamedArgument(longIdentifier);
                    }
                } else {
                    char shortIdentifier = arg.charAt(1);
                    a = parser.getNamedArgument(Character.valueOf(shortIdentifier));
                    if (a == null && subCommandParser != null) {
                        a = subCommandParser.getNamedArgument(Character.valueOf(shortIdentifier));
                    }
                }
                if (a == null) continue;
                argumentsSetFromPropertiesFile.add(a);
                if (a.takesValue()) {
                    String value = iterator2.next();
                    if (a.isSensitive()) {
                        argList.add(new ObjectPair<String, Object>(a.getIdentifierString(), noValue));
                        continue;
                    }
                    argList.add(new ObjectPair<String, String>(a.getIdentifierString(), value));
                    continue;
                }
                argList.add(new ObjectPair<String, Object>(a.getIdentifierString(), noValue));
                continue;
            }
            argList.add(new ObjectPair<String, Object>(arg, noValue));
        }
    }

    @NotNull
    private static TreeMap<String, SubCommand> getSortedSubCommands(@NotNull ArgumentParser parser) {
        TreeMap<String, SubCommand> m = new TreeMap<String, SubCommand>();
        for (SubCommand sc : parser.getSubCommands()) {
            m.put(sc.getPrimaryName(), sc);
        }
        return m;
    }

    private void displayExampleUsages(@NotNull ArgumentParser parser) {
        LinkedHashMap<String[], String> examples = parser != null && parser.getSelectedSubCommand() != null ? parser.getSelectedSubCommand().getExampleUsages() : this.getExampleUsages();
        if (examples == null || examples.isEmpty()) {
            return;
        }
        this.out(new Object[]{UtilityMessages.INFO_CL_TOOL_LABEL_EXAMPLES});
        int wrapWidth = StaticUtils.TERMINAL_WIDTH_COLUMNS - 1;
        for (Map.Entry<String[], String> e : examples.entrySet()) {
            this.out(new Object[0]);
            this.wrapOut(2, wrapWidth, e.getValue());
            this.out(new Object[0]);
            StringBuilder buffer = new StringBuilder();
            buffer.append("    ");
            buffer.append(this.getToolName());
            String[] args2 = e.getKey();
            for (int i = 0; i < args2.length; ++i) {
                ExampleCommandLineArgument cleanArg;
                buffer.append(' ');
                String arg = args2[i];
                if (arg.startsWith("-")) {
                    if (i < args2.length - 1 && !args2[i + 1].startsWith("-")) {
                        cleanArg = ExampleCommandLineArgument.getCleanArgument(args2[i + 1]);
                        arg = arg + ' ' + cleanArg.getLocalForm();
                        ++i;
                    }
                } else {
                    cleanArg = ExampleCommandLineArgument.getCleanArgument(arg);
                    arg = cleanArg.getLocalForm();
                }
                if (buffer.length() + arg.length() + 2 < wrapWidth) {
                    buffer.append(arg);
                    continue;
                }
                buffer.append(StaticUtils.getCommandLineContinuationString());
                this.out(buffer.toString());
                buffer.setLength(0);
                buffer.append("         ");
                buffer.append(arg);
            }
            this.out(buffer.toString());
        }
    }

    @NotNull
    public abstract String getToolName();

    @Nullable
    public abstract String getToolDescription();

    @Nullable
    public List<String> getAdditionalDescriptionParagraphs() {
        return Collections.emptyList();
    }

    @Nullable
    public String getToolVersion() {
        return null;
    }

    public int getMinTrailingArguments() {
        return 0;
    }

    public int getMaxTrailingArguments() {
        return 0;
    }

    @Nullable
    public String getTrailingArgumentsPlaceholder() {
        return null;
    }

    public boolean supportsInteractiveMode() {
        return false;
    }

    public boolean defaultsToInteractiveMode() {
        return false;
    }

    @Nullable
    protected List<String> requestToolArgumentsInteractively(@NotNull ArgumentParser parser) throws LDAPException {
        return null;
    }

    public boolean supportsPropertiesFile() {
        return false;
    }

    protected boolean supportsOutputFile() {
        return false;
    }

    protected boolean logToolInvocationByDefault() {
        return false;
    }

    @Nullable
    protected String getToolCompletionMessage() {
        return null;
    }

    @NotNull
    public final ArgumentParser createArgumentParser() throws ArgumentException {
        String version2;
        ArgumentParser parser = new ArgumentParser(this.getToolName(), this.getToolDescription(), this.getAdditionalDescriptionParagraphs(), this.getMinTrailingArguments(), this.getMaxTrailingArguments(), this.getTrailingArgumentsPlaceholder());
        parser.setCommandLineTool(this);
        this.addToolArguments(parser);
        if (this.supportsInteractiveMode()) {
            this.interactiveArgument = new BooleanArgument(null, "interactive", UtilityMessages.INFO_CL_TOOL_DESCRIPTION_INTERACTIVE.get());
            this.interactiveArgument.setUsageArgument(true);
            parser.addArgument(this.interactiveArgument);
        }
        if (this.supportsOutputFile()) {
            this.outputFileArgument = new FileArgument(null, "outputFile", false, 1, null, UtilityMessages.INFO_CL_TOOL_DESCRIPTION_OUTPUT_FILE.get(), false, true, true, false);
            this.outputFileArgument.addLongIdentifier("output-file", true);
            this.outputFileArgument.setUsageArgument(true);
            parser.addArgument(this.outputFileArgument);
            this.appendToOutputFileArgument = new BooleanArgument(null, "appendToOutputFile", 1, UtilityMessages.INFO_CL_TOOL_DESCRIPTION_APPEND_TO_OUTPUT_FILE.get(this.outputFileArgument.getIdentifierString()));
            this.appendToOutputFileArgument.addLongIdentifier("append-to-output-file", true);
            this.appendToOutputFileArgument.setUsageArgument(true);
            parser.addArgument(this.appendToOutputFileArgument);
            this.teeOutputArgument = new BooleanArgument(null, "teeOutput", 1, UtilityMessages.INFO_CL_TOOL_DESCRIPTION_TEE_OUTPUT.get(this.outputFileArgument.getIdentifierString()));
            this.teeOutputArgument.addLongIdentifier("tee-output", true);
            this.teeOutputArgument.setUsageArgument(true);
            parser.addArgument(this.teeOutputArgument);
            parser.addDependentArgumentSet(this.appendToOutputFileArgument, this.outputFileArgument, new Argument[0]);
            parser.addDependentArgumentSet(this.teeOutputArgument, this.outputFileArgument, new Argument[0]);
        }
        this.helpArgument = new BooleanArgument(Character.valueOf('H'), "help", UtilityMessages.INFO_CL_TOOL_DESCRIPTION_HELP.get());
        this.helpArgument.addShortIdentifier(Character.valueOf('?'), true);
        this.helpArgument.setUsageArgument(true);
        parser.addArgument(this.helpArgument);
        if (!parser.getSubCommands().isEmpty()) {
            this.helpSubcommandsArgument = new BooleanArgument(null, "helpSubcommands", 1, UtilityMessages.INFO_CL_TOOL_DESCRIPTION_HELP_SUBCOMMANDS.get());
            this.helpSubcommandsArgument.addLongIdentifier("helpSubcommand", true);
            this.helpSubcommandsArgument.addLongIdentifier("help-subcommands", true);
            this.helpSubcommandsArgument.addLongIdentifier("help-subcommand", true);
            this.helpSubcommandsArgument.setUsageArgument(true);
            parser.addArgument(this.helpSubcommandsArgument);
        }
        if ((version2 = this.getToolVersion()) != null && !version2.isEmpty() && parser.getNamedArgument("version") == null) {
            Character shortIdentifier = parser.getNamedArgument(Character.valueOf('V')) == null ? Character.valueOf('V') : null;
            this.versionArgument = new BooleanArgument(shortIdentifier, "version", UtilityMessages.INFO_CL_TOOL_DESCRIPTION_VERSION.get());
            this.versionArgument.setUsageArgument(true);
            parser.addArgument(this.versionArgument);
        }
        if (this.supportsPropertiesFile()) {
            parser.enablePropertiesFileSupport();
        }
        return parser;
    }

    void setHelpSASLArgument(@NotNull BooleanArgument helpSASLArgument) {
        this.helpSASLArgument = helpSASLArgument;
    }

    protected void addEnableSSLDebuggingArgument(@NotNull BooleanArgument enableSSLDebuggingArgument) {
        this.enableSSLDebuggingArguments.add(enableSSLDebuggingArgument);
    }

    @NotNull
    static Set<String> getUsageArgumentIdentifiers(@NotNull CommandLineTool tool) {
        LinkedHashSet<String> ids = new LinkedHashSet<String>(StaticUtils.computeMapCapacity(9));
        ids.add("help");
        ids.add("version");
        ids.add("helpSubcommands");
        if (tool.supportsInteractiveMode()) {
            ids.add("interactive");
        }
        if (tool.supportsPropertiesFile()) {
            ids.add("propertiesFilePath");
            ids.add("generatePropertiesFile");
            ids.add("noPropertiesFile");
            ids.add("suppressPropertiesFileComment");
        }
        if (tool.supportsOutputFile()) {
            ids.add("outputFile");
            ids.add("appendToOutputFile");
            ids.add("teeOutput");
        }
        return Collections.unmodifiableSet(ids);
    }

    public abstract void addToolArguments(@NotNull ArgumentParser var1) throws ArgumentException;

    public void doExtendedArgumentValidation() throws ArgumentException {
    }

    @NotNull
    public abstract ResultCode doToolProcessing();

    protected boolean registerShutdownHook() {
        return false;
    }

    protected void doShutdownHookProcessing(@Nullable ResultCode resultCode) {
        throw new LDAPSDKUsageException(UtilityMessages.ERR_COMMAND_LINE_TOOL_SHUTDOWN_HOOK_NOT_IMPLEMENTED.get(this.getToolName()));
    }

    @ThreadSafety(level=ThreadSafetyLevel.METHOD_THREADSAFE)
    @Nullable
    public LinkedHashMap<String[], String> getExampleUsages() {
        return null;
    }

    @NotNull
    public final PasswordFileReader getPasswordFileReader() {
        return this.passwordFileReader;
    }

    @NotNull
    public final PrintStream getOut() {
        return this.out;
    }

    @NotNull
    public final PrintStream getOriginalOut() {
        return this.originalOut;
    }

    @ThreadSafety(level=ThreadSafetyLevel.METHOD_THREADSAFE)
    public final synchronized void out(@NotNull Object ... msg) {
        CommandLineTool.write(this.out, 0, 0, msg);
    }

    @ThreadSafety(level=ThreadSafetyLevel.METHOD_THREADSAFE)
    public final synchronized void wrapOut(int indent, int wrapColumn, @NotNull Object ... msg) {
        CommandLineTool.write(this.out, indent, wrapColumn, msg);
    }

    final synchronized void wrapStandardOut(int firstLineIndent, int subsequentLineIndent, int wrapColumn, boolean endWithNewline, @NotNull Object ... msg) {
        CommandLineTool.write(this.out, firstLineIndent, subsequentLineIndent, wrapColumn, endWithNewline, msg);
    }

    @NotNull
    public final PrintStream getErr() {
        return this.err;
    }

    @NotNull
    public final PrintStream getOriginalErr() {
        return this.originalErr;
    }

    @ThreadSafety(level=ThreadSafetyLevel.METHOD_THREADSAFE)
    public final synchronized void err(@NotNull Object ... msg) {
        CommandLineTool.write(this.err, 0, 0, msg);
    }

    @ThreadSafety(level=ThreadSafetyLevel.METHOD_THREADSAFE)
    public final synchronized void wrapErr(int indent, int wrapColumn, @NotNull Object ... msg) {
        CommandLineTool.write(this.err, indent, wrapColumn, msg);
    }

    private static void write(@NotNull PrintStream stream, int indent, int wrapColumn, @NotNull Object ... msg) {
        CommandLineTool.write(stream, indent, indent, wrapColumn, true, msg);
    }

    private static void write(@NotNull PrintStream stream, int firstLineIndent, int subsequentLineIndent, int wrapColumn, boolean endWithNewline, @NotNull Object ... msg) {
        StringBuilder buffer = new StringBuilder();
        for (Object o : msg) {
            buffer.append(o);
        }
        if (wrapColumn > 2) {
            boolean firstLine = true;
            for (String line : StaticUtils.wrapLine(buffer.toString(), wrapColumn - firstLineIndent, wrapColumn - subsequentLineIndent)) {
                int indent;
                if (firstLine) {
                    indent = firstLineIndent;
                    firstLine = false;
                } else {
                    stream.println();
                    indent = subsequentLineIndent;
                }
                if (indent > 0) {
                    for (int i = 0; i < indent; ++i) {
                        stream.print(' ');
                    }
                }
                stream.print(line);
            }
        } else {
            if (firstLineIndent > 0) {
                for (int i = 0; i < firstLineIndent; ++i) {
                    stream.print(' ');
                }
            }
            stream.print(buffer.toString());
        }
        if (endWithNewline) {
            stream.println();
        }
        stream.flush();
    }
}

