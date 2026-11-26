/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.examples;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionOptions;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.controls.AssertionRequestControl;
import com.unboundid.ldap.sdk.controls.PermissiveModifyRequestControl;
import com.unboundid.ldap.sdk.controls.PostReadRequestControl;
import com.unboundid.ldap.sdk.controls.PreReadRequestControl;
import com.unboundid.ldap.sdk.examples.ModRateThread;
import com.unboundid.util.ColumnFormatter;
import com.unboundid.util.Debug;
import com.unboundid.util.FixedRateBarrier;
import com.unboundid.util.FormattableColumn;
import com.unboundid.util.HorizontalAlignment;
import com.unboundid.util.LDAPCommandLineTool;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.OutputFormat;
import com.unboundid.util.RateAdjustor;
import com.unboundid.util.ResultCodeCounter;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.ValuePattern;
import com.unboundid.util.WakeableSleeper;
import com.unboundid.util.args.Argument;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.ArgumentParser;
import com.unboundid.util.args.BooleanArgument;
import com.unboundid.util.args.ControlArgument;
import com.unboundid.util.args.FileArgument;
import com.unboundid.util.args.FilterArgument;
import com.unboundid.util.args.IntegerArgument;
import com.unboundid.util.args.StringArgument;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class ModRate
extends LDAPCommandLineTool
implements Serializable {
    private static final long serialVersionUID = 2709717414202815822L;
    @NotNull
    private final AtomicBoolean stopRequested = new AtomicBoolean(false);
    @NotNull
    private final AtomicInteger runningThreads = new AtomicInteger(0);
    @Nullable
    private BooleanArgument csvFormat;
    @Nullable
    private BooleanArgument increment;
    @Nullable
    private BooleanArgument permissiveModify;
    @Nullable
    private BooleanArgument suppressErrorsArgument;
    @Nullable
    private ControlArgument control;
    @Nullable
    private FileArgument sampleRateFile;
    @Nullable
    private FileArgument variableRateData;
    @Nullable
    private FilterArgument assertionFilter;
    @Nullable
    private IntegerArgument collectionInterval;
    @Nullable
    private IntegerArgument incrementAmount;
    @Nullable
    private IntegerArgument iterationsBeforeReconnect;
    @Nullable
    private IntegerArgument numIntervals;
    @Nullable
    private IntegerArgument numThreads;
    @Nullable
    private IntegerArgument randomSeed;
    @Nullable
    private IntegerArgument ratePerSecond;
    @Nullable
    private IntegerArgument valueCount;
    @Nullable
    private IntegerArgument valueLength;
    @Nullable
    private IntegerArgument warmUpIntervals;
    @Nullable
    private StringArgument attribute;
    @Nullable
    private StringArgument characterSet;
    @Nullable
    private StringArgument entryDN;
    @Nullable
    private StringArgument postReadAttribute;
    @Nullable
    private StringArgument preReadAttribute;
    @Nullable
    private StringArgument proxyAs;
    @Nullable
    private StringArgument timestampFormat;
    @Nullable
    private StringArgument valuePattern;
    @NotNull
    private final WakeableSleeper sleeper = new WakeableSleeper();

    public static void main(@NotNull String[] args2) {
        ResultCode resultCode = ModRate.main(args2, System.out, System.err);
        if (resultCode != ResultCode.SUCCESS) {
            System.exit(resultCode.intValue());
        }
    }

    @NotNull
    public static ResultCode main(@NotNull String[] args2, @Nullable OutputStream outStream, @Nullable OutputStream errStream) {
        ModRate modRate = new ModRate(outStream, errStream);
        return modRate.runTool(args2);
    }

    public ModRate(@Nullable OutputStream outStream, @Nullable OutputStream errStream) {
        super(outStream, errStream);
    }

    @Override
    @NotNull
    public String getToolName() {
        return "modrate";
    }

    @Override
    @NotNull
    public String getToolDescription() {
        return "Perform repeated modifications against an LDAP directory server.";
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
    protected boolean supportsOutputFile() {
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
    protected boolean logToolInvocationByDefault() {
        return true;
    }

    @Override
    public void addNonLDAPArguments(@NotNull ArgumentParser parser) throws ArgumentException {
        String description = "The DN of the entry to modify.  It may be a simple DN or a value pattern to specify a range of DN (e.g., \"uid=user.[1-1000],ou=People,dc=example,dc=com\").  See https://docs.ldap.com/ldap-sdk/docs/javadoc/index.html?com/unboundid/util/ValuePattern.html for complete details about the value pattern syntax.  This must be provided.";
        this.entryDN = new StringArgument(Character.valueOf('b'), "entryDN", true, 1, "{dn}", description);
        this.entryDN.setArgumentGroupName("Modification Arguments");
        this.entryDN.addLongIdentifier("entry-dn", true);
        parser.addArgument(this.entryDN);
        description = "The name of the attribute to modify.  Multiple attributes may be specified by providing this argument multiple times.  At least one attribute must be specified.";
        this.attribute = new StringArgument(Character.valueOf('A'), "attribute", true, 0, "{name}", description);
        this.attribute.setArgumentGroupName("Modification Arguments");
        parser.addArgument(this.attribute);
        description = "The pattern to use to generate values for the replace modifications.  If this is provided, then neither the --valueLength argument nor the --characterSet arguments may be provided.";
        this.valuePattern = new StringArgument(null, "valuePattern", false, 1, "{pattern}", description);
        this.valuePattern.setArgumentGroupName("Modification Arguments");
        this.valuePattern.addLongIdentifier("value-pattern", true);
        parser.addArgument(this.valuePattern);
        description = "The length in bytes to use when generating values for the replace modifications.  If this is not provided, then a default length of ten bytes will be used.";
        this.valueLength = new IntegerArgument(Character.valueOf('l'), "valueLength", false, 1, "{num}", description, 1, Integer.MAX_VALUE);
        this.valueLength.setArgumentGroupName("Modification Arguments");
        this.valueLength.addLongIdentifier("value-length", true);
        parser.addArgument(this.valueLength);
        description = "The number of values to include in replace modifications.  If this is not provided, then a default of one value will be used.";
        this.valueCount = new IntegerArgument(null, "valueCount", false, 1, "{num}", description, 0, Integer.MAX_VALUE, 1);
        this.valueCount.setArgumentGroupName("Modification Arguments");
        this.valueCount.addLongIdentifier("value-count", true);
        parser.addArgument(this.valueCount);
        description = "Indicates that the tool should use the increment modification type rather than the replace modification type.";
        this.increment = new BooleanArgument(null, "increment", 1, description);
        this.increment.setArgumentGroupName("Modification Arguments");
        parser.addArgument(this.increment);
        description = "The amount by which to increment values when using the increment modification type.  The amount may be negative if values should be decremented rather than incremented.  If this is not provided, then a default increment amount of one will be used.";
        this.incrementAmount = new IntegerArgument(null, "incrementAmount", false, 1, null, description, Integer.MIN_VALUE, Integer.MAX_VALUE, 1);
        this.incrementAmount.setArgumentGroupName("Modification Arguments");
        this.incrementAmount.addLongIdentifier("increment-amount", true);
        parser.addArgument(this.incrementAmount);
        description = "The set of characters to use to generate the values for the modifications.  It should only include ASCII characters.  If this is not provided, then a default set of lowercase alphabetic characters will be used.";
        this.characterSet = new StringArgument(Character.valueOf('C'), "characterSet", false, 1, "{chars}", description);
        this.characterSet.setArgumentGroupName("Modification Arguments");
        this.characterSet.addLongIdentifier("character-set", true);
        parser.addArgument(this.characterSet);
        description = "Indicates that modify requests should include the assertion request control with the specified filter.";
        this.assertionFilter = new FilterArgument(null, "assertionFilter", false, 1, "{filter}", description);
        this.assertionFilter.setArgumentGroupName("Request Control Arguments");
        this.assertionFilter.addLongIdentifier("assertion-filter", true);
        parser.addArgument(this.assertionFilter);
        description = "Indicates that modify requests should include the permissive modify request control.";
        this.permissiveModify = new BooleanArgument(null, "permissiveModify", 1, description);
        this.permissiveModify.setArgumentGroupName("Request Control Arguments");
        this.permissiveModify.addLongIdentifier("permissive-modify", true);
        parser.addArgument(this.permissiveModify);
        description = "Indicates that modify requests should include the pre-read request control with the specified requested attribute.  This argument may be provided multiple times to indicate that multiple requested attributes should be included in the pre-read request control.";
        this.preReadAttribute = new StringArgument(null, "preReadAttribute", false, 0, "{attribute}", description);
        this.preReadAttribute.setArgumentGroupName("Request Control Arguments");
        this.preReadAttribute.addLongIdentifier("pre-read-attribute", true);
        parser.addArgument(this.preReadAttribute);
        description = "Indicates that modify requests should include the post-read request control with the specified requested attribute.  This argument may be provided multiple times to indicate that multiple requested attributes should be included in the post-read request control.";
        this.postReadAttribute = new StringArgument(null, "postReadAttribute", false, 0, "{attribute}", description);
        this.postReadAttribute.setArgumentGroupName("Request Control Arguments");
        this.postReadAttribute.addLongIdentifier("post-read-attribute", true);
        parser.addArgument(this.postReadAttribute);
        description = "Indicates that the proxied authorization control (as defined in RFC 4370) should be used to request that operations be processed using an alternate authorization identity.  This may be a simple authorization ID or it may be a value pattern to specify a range of identities.  See https://docs.ldap.com/ldap-sdk/docs/javadoc/index.html?com/unboundid/util/ValuePattern.html for complete details about the value pattern syntax.";
        this.proxyAs = new StringArgument(Character.valueOf('Y'), "proxyAs", false, 1, "{authzID}", description);
        this.proxyAs.setArgumentGroupName("Request Control Arguments");
        this.proxyAs.addLongIdentifier("proxy-as", true);
        parser.addArgument(this.proxyAs);
        description = "Indicates that modify requests should include the specified request control.  This may be provided multiple times to include multiple request controls.";
        this.control = new ControlArgument(Character.valueOf('J'), "control", false, 0, null, description);
        this.control.setArgumentGroupName("Request Control Arguments");
        parser.addArgument(this.control);
        description = "The number of threads to use to perform the modifications.  If this is not provided, a single thread will be used.";
        this.numThreads = new IntegerArgument(Character.valueOf('t'), "numThreads", true, 1, "{num}", description, 1, Integer.MAX_VALUE, 1);
        this.numThreads.setArgumentGroupName("Rate Management Arguments");
        this.numThreads.addLongIdentifier("num-threads", true);
        parser.addArgument(this.numThreads);
        description = "The length of time in seconds between output lines.  If this is not provided, then a default interval of five seconds will be used.";
        this.collectionInterval = new IntegerArgument(Character.valueOf('i'), "intervalDuration", true, 1, "{num}", description, 1, Integer.MAX_VALUE, 5);
        this.collectionInterval.setArgumentGroupName("Rate Management Arguments");
        this.collectionInterval.addLongIdentifier("interval-duration", true);
        parser.addArgument(this.collectionInterval);
        description = "The maximum number of intervals for which to run.  If this is not provided, then the tool will run until it is interrupted.";
        this.numIntervals = new IntegerArgument(Character.valueOf('I'), "numIntervals", true, 1, "{num}", description, 1, Integer.MAX_VALUE, Integer.MAX_VALUE);
        this.numIntervals.setArgumentGroupName("Rate Management Arguments");
        this.numIntervals.addLongIdentifier("num-intervals", true);
        parser.addArgument(this.numIntervals);
        description = "The number of modify iterations that should be processed on a connection before that connection is closed and replaced with a newly-established (and authenticated, if appropriate) connection.  If this is not provided, then connections will not be periodically closed and re-established.";
        this.iterationsBeforeReconnect = new IntegerArgument(null, "iterationsBeforeReconnect", false, 1, "{num}", description, 0);
        this.iterationsBeforeReconnect.setArgumentGroupName("Rate Management Arguments");
        this.iterationsBeforeReconnect.addLongIdentifier("iterations-before-reconnect", true);
        parser.addArgument(this.iterationsBeforeReconnect);
        description = "The target number of modifies to perform per second.  It is still necessary to specify a sufficient number of threads for achieving this rate.  If neither this option nor --variableRateData is provided, then the tool will run at the maximum rate for the specified number of threads.";
        this.ratePerSecond = new IntegerArgument(Character.valueOf('r'), "ratePerSecond", false, 1, "{modifies-per-second}", description, 1, Integer.MAX_VALUE);
        this.ratePerSecond.setArgumentGroupName("Rate Management Arguments");
        this.ratePerSecond.addLongIdentifier("rate-per-second", true);
        parser.addArgument(this.ratePerSecond);
        String variableRateDataArgName = "variableRateData";
        String generateSampleRateFileArgName = "generateSampleRateFile";
        description = RateAdjustor.getVariableRateDataArgumentDescription("generateSampleRateFile");
        this.variableRateData = new FileArgument(null, "variableRateData", false, 1, "{path}", description, true, true, true, false);
        this.variableRateData.setArgumentGroupName("Rate Management Arguments");
        this.variableRateData.addLongIdentifier("variable-rate-data", true);
        parser.addArgument(this.variableRateData);
        description = RateAdjustor.getGenerateSampleVariableRateFileDescription("variableRateData");
        this.sampleRateFile = new FileArgument(null, "generateSampleRateFile", false, 1, "{path}", description, false, true, true, false);
        this.sampleRateFile.setArgumentGroupName("Rate Management Arguments");
        this.sampleRateFile.addLongIdentifier("generate-sample-rate-file", true);
        this.sampleRateFile.setUsageArgument(true);
        parser.addArgument(this.sampleRateFile);
        parser.addExclusiveArgumentSet(this.variableRateData, this.sampleRateFile, new Argument[0]);
        description = "The number of intervals to complete before beginning overall statistics collection.  Specifying a nonzero number of warm-up intervals gives the client and server a chance to warm up without skewing performance results.";
        this.warmUpIntervals = new IntegerArgument(null, "warmUpIntervals", true, 1, "{num}", description, 0, Integer.MAX_VALUE, 0);
        this.warmUpIntervals.setArgumentGroupName("Rate Management Arguments");
        this.warmUpIntervals.addLongIdentifier("warm-up-intervals", true);
        parser.addArgument(this.warmUpIntervals);
        description = "Indicates the format to use for timestamps included in the output.  A value of 'none' indicates that no timestamps should be included.  A value of 'with-date' indicates that both the date and the time should be included.  A value of 'without-date' indicates that only the time should be included.";
        Set<String> allowedFormats = StaticUtils.setOf("none", "with-date", "without-date");
        this.timestampFormat = new StringArgument(null, "timestampFormat", true, 1, "{format}", description, allowedFormats, "none");
        this.timestampFormat.addLongIdentifier("timestamp-format", true);
        parser.addArgument(this.timestampFormat);
        description = "Indicates that information about the result codes for failed operations should not be displayed.";
        this.suppressErrorsArgument = new BooleanArgument(null, "suppressErrorResultCodes", 1, description);
        this.suppressErrorsArgument.addLongIdentifier("suppress-error-result-codes", true);
        parser.addArgument(this.suppressErrorsArgument);
        description = "Generate output in CSV format rather than a display-friendly format";
        this.csvFormat = new BooleanArgument(Character.valueOf('c'), "csv", 1, description);
        parser.addArgument(this.csvFormat);
        description = "Specifies the seed to use for the random number generator.";
        this.randomSeed = new IntegerArgument(Character.valueOf('R'), "randomSeed", false, 1, "{value}", description);
        this.randomSeed.addLongIdentifier("random-seed", true);
        parser.addArgument(this.randomSeed);
        parser.addDependentArgumentSet(this.incrementAmount, this.increment, new Argument[0]);
        parser.addExclusiveArgumentSet(this.increment, this.valueLength, new Argument[0]);
        parser.addExclusiveArgumentSet(this.increment, this.valueCount, new Argument[0]);
        parser.addExclusiveArgumentSet(this.increment, this.characterSet, new Argument[0]);
        parser.addExclusiveArgumentSet(this.increment, this.valuePattern, new Argument[0]);
        parser.addExclusiveArgumentSet(this.valuePattern, this.valueLength, new Argument[0]);
        parser.addExclusiveArgumentSet(this.valuePattern, this.characterSet, new Argument[0]);
    }

    @Override
    protected boolean supportsMultipleServers() {
        return true;
    }

    @Override
    @NotNull
    public LDAPConnectionOptions getConnectionOptions() {
        LDAPConnectionOptions options = new LDAPConnectionOptions();
        options.setUseSynchronousMode(true);
        return options;
    }

    @Override
    @NotNull
    public ResultCode doToolProcessing() {
        long totalIntervals;
        boolean warmUp;
        String timeFormat;
        boolean includeTimestamp;
        String[] attrArray;
        List<String> attrList;
        ValuePattern authzIDPattern;
        ValuePattern dnPattern;
        if (this.sampleRateFile.isPresent()) {
            try {
                RateAdjustor.writeSampleVariableRateFile(this.sampleRateFile.getValue());
                return ResultCode.SUCCESS;
            } catch (Exception e) {
                Debug.debugException(e);
                this.err("An error occurred while trying to write sample variable data rate file '", this.sampleRateFile.getValue().getAbsolutePath(), "':  ", StaticUtils.getExceptionMessage(e));
                return ResultCode.LOCAL_ERROR;
            }
        }
        Long seed = this.randomSeed.isPresent() ? Long.valueOf(this.randomSeed.getValue().intValue()) : null;
        try {
            dnPattern = new ValuePattern(this.entryDN.getValue(), seed);
        } catch (ParseException pe) {
            Debug.debugException(pe);
            this.err("Unable to parse the entry DN value pattern:  ", pe.getMessage());
            return ResultCode.PARAM_ERROR;
        }
        if (this.proxyAs.isPresent()) {
            try {
                authzIDPattern = new ValuePattern(this.proxyAs.getValue(), seed);
            } catch (ParseException pe) {
                Debug.debugException(pe);
                this.err("Unable to parse the proxied authorization pattern:  ", pe.getMessage());
                return ResultCode.PARAM_ERROR;
            }
        } else {
            authzIDPattern = null;
        }
        ArrayList<Control> controlList = new ArrayList<Control>(5);
        if (this.assertionFilter.isPresent()) {
            controlList.add(new AssertionRequestControl(this.assertionFilter.getValue()));
        }
        if (this.permissiveModify.isPresent()) {
            controlList.add(new PermissiveModifyRequestControl());
        }
        if (this.preReadAttribute.isPresent()) {
            attrList = this.preReadAttribute.getValues();
            attrArray = new String[attrList.size()];
            attrList.toArray(attrArray);
            controlList.add(new PreReadRequestControl(attrArray));
        }
        if (this.postReadAttribute.isPresent()) {
            attrList = this.postReadAttribute.getValues();
            attrArray = new String[attrList.size()];
            attrList.toArray(attrArray);
            controlList.add(new PostReadRequestControl(attrArray));
        }
        if (this.control.isPresent()) {
            controlList.addAll(this.control.getValues());
        }
        Control[] controlArray = new Control[controlList.size()];
        controlList.toArray(controlArray);
        String[] attrs = new String[this.attribute.getValues().size()];
        this.attribute.getValues().toArray(attrs);
        FixedRateBarrier fixedRateBarrier = null;
        if (this.ratePerSecond.isPresent() || this.variableRateData.isPresent()) {
            int intervalSeconds = this.collectionInterval.getValue();
            int ratePerInterval = this.ratePerSecond.getValue() == null ? Integer.MAX_VALUE : this.ratePerSecond.getValue() * intervalSeconds;
            fixedRateBarrier = new FixedRateBarrier(1000L * (long)intervalSeconds, ratePerInterval);
        }
        RateAdjustor rateAdjustor = null;
        if (this.variableRateData.isPresent()) {
            try {
                rateAdjustor = RateAdjustor.newInstance(fixedRateBarrier, this.ratePerSecond.getValue(), this.variableRateData.getValue());
            } catch (IOException | IllegalArgumentException e) {
                Debug.debugException(e);
                this.err("Initializing the variable rates failed: " + e.getMessage());
                return ResultCode.PARAM_ERROR;
            }
        }
        if (this.timestampFormat.getValue().equalsIgnoreCase("with-date")) {
            includeTimestamp = true;
            timeFormat = "dd/MM/yyyy HH:mm:ss";
        } else if (this.timestampFormat.getValue().equalsIgnoreCase("without-date")) {
            includeTimestamp = true;
            timeFormat = "HH:mm:ss";
        } else {
            includeTimestamp = false;
            timeFormat = null;
        }
        int remainingWarmUpIntervals = this.warmUpIntervals.getValue();
        if (remainingWarmUpIntervals > 0) {
            warmUp = true;
            totalIntervals = 0L + (long)this.numIntervals.getValue().intValue() + (long)remainingWarmUpIntervals;
        } else {
            warmUp = true;
            totalIntervals = 0L + (long)this.numIntervals.getValue().intValue();
        }
        OutputFormat outputFormat = this.csvFormat.isPresent() ? OutputFormat.CSV : OutputFormat.COLUMNS;
        ColumnFormatter formatter = new ColumnFormatter(includeTimestamp, timeFormat, outputFormat, " ", new FormattableColumn(12, HorizontalAlignment.RIGHT, "Recent", "Mods/Sec"), new FormattableColumn(12, HorizontalAlignment.RIGHT, "Recent", "Avg Dur ms"), new FormattableColumn(12, HorizontalAlignment.RIGHT, "Recent", "Errors/Sec"), new FormattableColumn(12, HorizontalAlignment.RIGHT, "Overall", "Mods/Sec"), new FormattableColumn(12, HorizontalAlignment.RIGHT, "Overall", "Avg Dur ms"));
        AtomicLong modCounter = new AtomicLong(0L);
        AtomicLong errorCounter = new AtomicLong(0L);
        AtomicLong modDurations = new AtomicLong(0L);
        ResultCodeCounter rcCounter = new ResultCodeCounter();
        long intervalMillis = 1000L * (long)this.collectionInterval.getValue().intValue();
        CyclicBarrier barrier = new CyclicBarrier(this.numThreads.getValue() + 1);
        ModRateThread[] threads = new ModRateThread[this.numThreads.getValue().intValue()];
        for (int i = 0; i < threads.length; ++i) {
            ValuePattern parsedValuePattern;
            String valuePatternString;
            LDAPConnection connection;
            try {
                connection = this.getConnection();
            } catch (LDAPException le) {
                Debug.debugException(le);
                this.err("Unable to connect to the directory server:  ", StaticUtils.getExceptionMessage(le));
                return le.getResultCode();
            }
            if (this.valuePattern.isPresent()) {
                valuePatternString = this.valuePattern.getValue();
            } else {
                int length = this.valueLength.isPresent() ? this.valueLength.getValue() : 10;
                String charSet = this.characterSet.isPresent() ? this.characterSet.getValue().replace("]", "]]").replace("[", "[[") : "abcdefghijklmnopqrstuvwxyz";
                valuePatternString = "[random:" + length + ':' + charSet + ']';
            }
            try {
                parsedValuePattern = new ValuePattern(valuePatternString);
            } catch (ParseException e) {
                Debug.debugException(e);
                this.err(e.getMessage());
                return ResultCode.PARAM_ERROR;
            }
            threads[i] = new ModRateThread(this, i, connection, dnPattern, attrs, parsedValuePattern, this.valueCount.getValue(), this.increment.isPresent(), this.incrementAmount.getValue(), controlArray, authzIDPattern, this.iterationsBeforeReconnect.getValue().intValue(), this.runningThreads, barrier, modCounter, modDurations, errorCounter, rcCounter, fixedRateBarrier);
            threads[i].start();
        }
        for (String headerLine : formatter.getHeaderLines(true)) {
            this.out(headerLine);
        }
        if (rateAdjustor != null && remainingWarmUpIntervals <= 0) {
            rateAdjustor.start();
        }
        try {
            barrier.await();
        } catch (Exception e) {
            Debug.debugException(e);
        }
        long overallStartTime = System.nanoTime();
        long nextIntervalStartTime = System.currentTimeMillis() + intervalMillis;
        boolean setOverallStartTime = false;
        long lastDuration = 0L;
        long lastNumErrors = 0L;
        long lastNumMods = 0L;
        long lastEndTime = System.nanoTime();
        for (long i = 0L; i < totalIntervals; ++i) {
            long totalDuration;
            long numErrors;
            long numMods;
            if (rateAdjustor != null && !rateAdjustor.isAlive()) {
                this.out("All of the rates in " + this.variableRateData.getValue().getName() + " have been completed.");
                break;
            }
            long startTimeMillis = System.currentTimeMillis();
            long sleepTimeMillis = nextIntervalStartTime - startTimeMillis;
            nextIntervalStartTime += intervalMillis;
            if (sleepTimeMillis > 0L) {
                this.sleeper.sleep(sleepTimeMillis);
            }
            if (this.stopRequested.get()) break;
            long endTime = System.nanoTime();
            long intervalDuration = endTime - lastEndTime;
            if (warmUp && remainingWarmUpIntervals > 0) {
                numMods = modCounter.getAndSet(0L);
                numErrors = errorCounter.getAndSet(0L);
                totalDuration = modDurations.getAndSet(0L);
            } else {
                numMods = modCounter.get();
                numErrors = errorCounter.get();
                totalDuration = modDurations.get();
            }
            long recentNumMods = numMods - lastNumMods;
            long recentNumErrors = numErrors - lastNumErrors;
            long recentDuration = totalDuration - lastDuration;
            double numSeconds = (double)intervalDuration / 1.0E9;
            double recentModRate = (double)recentNumMods / numSeconds;
            double recentErrorRate = (double)recentNumErrors / numSeconds;
            double recentAvgDuration = recentNumMods > 0L ? 1.0 * (double)recentDuration / (double)recentNumMods / 1000000.0 : 0.0;
            if (warmUp && remainingWarmUpIntervals > 0) {
                this.out(formatter.formatRow(recentModRate, recentAvgDuration, recentErrorRate, "warming up", "warming up"));
                if (--remainingWarmUpIntervals == 0) {
                    this.out("Warm-up completed.  Beginning overall statistics collection.");
                    setOverallStartTime = true;
                    if (rateAdjustor != null) {
                        rateAdjustor.start();
                    }
                }
            } else {
                if (setOverallStartTime) {
                    overallStartTime = lastEndTime;
                    setOverallStartTime = false;
                }
                double numOverallSeconds = (double)(endTime - overallStartTime) / 1.0E9;
                double overallAuthRate = (double)numMods / numOverallSeconds;
                double overallAvgDuration = numMods > 0L ? 1.0 * (double)totalDuration / (double)numMods / 1000000.0 : 0.0;
                this.out(formatter.formatRow(recentModRate, recentAvgDuration, recentErrorRate, overallAuthRate, overallAvgDuration));
                lastNumMods = numMods;
                lastNumErrors = numErrors;
                lastDuration = totalDuration;
            }
            List<ObjectPair<ResultCode, Long>> rcCounts = rcCounter.getCounts(true);
            if (!this.suppressErrorsArgument.isPresent() && !rcCounts.isEmpty()) {
                this.err("\tError Results:");
                for (ObjectPair<ResultCode, Long> p : rcCounts) {
                    this.err("\t", p.getFirst().getName(), ":  ", p.getSecond());
                }
            }
            lastEndTime = endTime;
        }
        if (rateAdjustor != null) {
            rateAdjustor.shutDown();
        }
        ResultCode resultCode = ResultCode.SUCCESS;
        for (ModRateThread t2 : threads) {
            ResultCode r = t2.stopRunning();
            if (resultCode != ResultCode.SUCCESS) continue;
            resultCode = r;
        }
        return resultCode;
    }

    public void stopRunning() {
        int stillRunning;
        this.stopRequested.set(true);
        this.sleeper.wakeup();
        while ((stillRunning = this.runningThreads.get()) > 0) {
            try {
                Thread.sleep(1L);
            } catch (Exception exception) {}
        }
    }

    @Override
    @NotNull
    public LinkedHashMap<String[], String> getExampleUsages() {
        LinkedHashMap<String[], String> examples = new LinkedHashMap<String[], String>(StaticUtils.computeMapCapacity(2));
        String[] args2 = new String[]{"--hostname", "server.example.com", "--port", "389", "--bindDN", "uid=admin,dc=example,dc=com", "--bindPassword", "password", "--entryDN", "uid=user.[1-1000000],ou=People,dc=example,dc=com", "--attribute", "description", "--valueLength", "12", "--numThreads", "10"};
        String description = "Test modify performance by randomly selecting entries across a set of one million users located below 'ou=People,dc=example,dc=com' with ten concurrent threads and replacing the values for the description attribute with a string of 12 randomly-selected lowercase alphabetic characters.";
        examples.put(args2, description);
        args2 = new String[]{"--generateSampleRateFile", "variable-rate-data.txt"};
        description = "Generate a sample variable rate definition file that may be used in conjunction with the --variableRateData argument.  The sample file will include comments that describe the format for data to be included in this file.";
        examples.put(args2, description);
        return examples;
    }
}

