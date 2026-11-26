/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.BooleanValue;
import com.sun.jdi.ByteValue;
import com.sun.jdi.CharValue;
import com.sun.jdi.DoubleValue;
import com.sun.jdi.FloatValue;
import com.sun.jdi.IntegerValue;
import com.sun.jdi.LongValue;
import com.sun.jdi.Mirror;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ShortValue;
import com.sun.jdi.StringReference;
import com.sun.jdi.ThreadGroupReference;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.VoidValue;
import com.sun.jdi.event.EventQueue;
import com.sun.jdi.request.EventRequestManager;
import java.util.List;
import java.util.Map;
import jdk.Exported;

@Exported
public interface VirtualMachine
extends Mirror {
    public static final int TRACE_NONE = 0;
    public static final int TRACE_SENDS = 1;
    public static final int TRACE_RECEIVES = 2;
    public static final int TRACE_EVENTS = 4;
    public static final int TRACE_REFTYPES = 8;
    public static final int TRACE_OBJREFS = 16;
    public static final int TRACE_ALL = 0xFFFFFF;

    public List<ReferenceType> classesByName(String var1);

    public List<ReferenceType> allClasses();

    public void redefineClasses(Map<? extends ReferenceType, byte[]> var1);

    public List<ThreadReference> allThreads();

    public void suspend();

    public void resume();

    public List<ThreadGroupReference> topLevelThreadGroups();

    public EventQueue eventQueue();

    public EventRequestManager eventRequestManager();

    public BooleanValue mirrorOf(boolean var1);

    public ByteValue mirrorOf(byte var1);

    public CharValue mirrorOf(char var1);

    public ShortValue mirrorOf(short var1);

    public IntegerValue mirrorOf(int var1);

    public LongValue mirrorOf(long var1);

    public FloatValue mirrorOf(float var1);

    public DoubleValue mirrorOf(double var1);

    public StringReference mirrorOf(String var1);

    public VoidValue mirrorOfVoid();

    public Process process();

    public void dispose();

    public void exit(int var1);

    public boolean canWatchFieldModification();

    public boolean canWatchFieldAccess();

    public boolean canGetBytecodes();

    public boolean canGetSyntheticAttribute();

    public boolean canGetOwnedMonitorInfo();

    public boolean canGetCurrentContendedMonitor();

    public boolean canGetMonitorInfo();

    public boolean canUseInstanceFilters();

    public boolean canRedefineClasses();

    public boolean canAddMethod();

    public boolean canUnrestrictedlyRedefineClasses();

    public boolean canPopFrames();

    public boolean canGetSourceDebugExtension();

    public boolean canRequestVMDeathEvent();

    public boolean canGetMethodReturnValues();

    public boolean canGetInstanceInfo();

    public boolean canUseSourceNameFilters();

    public boolean canForceEarlyReturn();

    public boolean canBeModified();

    public boolean canRequestMonitorEvents();

    public boolean canGetMonitorFrameInfo();

    public boolean canGetClassFileVersion();

    public boolean canGetConstantPool();

    public void setDefaultStratum(String var1);

    public String getDefaultStratum();

    public long[] instanceCounts(List<? extends ReferenceType> var1);

    public String description();

    public String version();

    public String name();

    public void setDebugTraceMode(int var1);
}

