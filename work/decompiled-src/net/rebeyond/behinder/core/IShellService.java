/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.core;

import java.util.List;
import java.util.Map;
import net.rebeyond.behinder.core.ICrypt;
import org.json.JSONObject;

public interface IShellService {
    public void setProxy(Map<String, Object> var1);

    public Map<String, Object> getProxy(Map<String, Object> var1);

    public List<Map<String, Object>> getChildList();

    public void setChildList(List<Map<String, Object>> var1);

    public ICrypt getCryptor();

    public JSONObject getShellEntity();

    public JSONObject getEffectShellEntity();

    public boolean doConnect() throws Exception;

    public String evalWithTransProtocol(String var1) throws Exception;

    public String eval(String var1) throws Exception;

    public JSONObject runCmd(String var1, String var2) throws Exception;

    public JSONObject createBShell(String var1) throws Exception;

    public JSONObject listBShell() throws Exception;

    public JSONObject listReverseBShell() throws Exception;

    public JSONObject listenBShell(String var1) throws Exception;

    public JSONObject closeBShell(String var1, String var2) throws Exception;

    public JSONObject stopReverseBShell() throws Exception;

    public JSONObject sendBShellCommand(String var1, String var2, String var3) throws Exception;

    public JSONObject submitPluginTask(String var1, String var2, Map<String, String> var3) throws Exception;

    public JSONObject execPluginTask(String var1, String var2, Map<String, String> var3) throws Exception;

    public JSONObject getPluginTaskResult(String var1) throws Exception;

    public JSONObject stopPluginTask(String var1) throws Exception;

    public JSONObject loadJar(String var1) throws Exception;

    public JSONObject createRealCMD(String var1) throws Exception;

    public JSONObject stopRealCMD() throws Exception;

    public JSONObject readRealCMD() throws Exception;

    public JSONObject writeRealCMD(String var1) throws Exception;

    public JSONObject listFiles(String var1) throws Exception;

    public JSONObject checkFileHash(String var1, String var2) throws Exception;

    public JSONObject getTimeStamp(String var1) throws Exception;

    public JSONObject updateTimeStamp(String var1, String var2, String var3, String var4) throws Exception;

    public JSONObject updateModifyTimeStamp(String var1, String var2) throws Exception;

    public JSONObject compress(String var1) throws Exception;

    public JSONObject deleteFile(String var1) throws Exception;

    public JSONObject showFile(String var1, String var2) throws Exception;

    public JSONObject checkFileExist(String var1) throws Exception;

    public JSONObject renameFile(String var1, String var2) throws Exception;

    public JSONObject createFile(String var1) throws Exception;

    public JSONObject createDirectory(String var1) throws Exception;

    public void downloadFile(String var1, String var2) throws Exception;

    public JSONObject downFilePart(String var1, long var2, long var4) throws Exception;

    public JSONObject execSQL(String var1, String var2, String var3, String var4, String var5, String var6, String var7) throws Exception;

    public JSONObject uploadFile(String var1, byte[] var2, boolean var3) throws Exception;

    public JSONObject uploadFile(String var1, byte[] var2) throws Exception;

    public JSONObject appendFile(String var1, byte[] var2) throws Exception;

    public JSONObject uploadFilePart(String var1, byte[] var2, long var3, long var5) throws Exception;

    public boolean checkClassExist(String var1) throws Exception;

    public JSONObject createRemotePortMap(String var1, String var2, String var3, String var4) throws Exception;

    public JSONObject createRemoteSocks(String var1, String var2, String var3, String var4) throws Exception;

    public JSONObject createVPSSocks(String var1, String var2) throws Exception;

    public JSONObject stopVPSSocks() throws Exception;

    public JSONObject createPortMap(String var1, String var2, String var3) throws Exception;

    public JSONObject readPortMapData(String var1, String var2, String var3) throws Exception;

    public JSONObject writePortMapData(byte[] var1, String var2, String var3, String var4) throws Exception;

    public JSONObject closeLocalPortMap(String var1, String var2) throws Exception;

    public boolean closeLocalPortMapWorker(String var1) throws Exception;

    public boolean closeRemotePortMap() throws Exception;

    public JSONObject readProxyData(String var1) throws Exception;

    public JSONObject writeProxyData(byte[] var1, String var2) throws Exception;

    public JSONObject clearProxy() throws Exception;

    public JSONObject closeProxy(String var1) throws Exception;

    public JSONObject openProxy(String var1, String var2, String var3) throws Exception;

    public JSONObject openProxyAsyc(String var1, String var2, String var3) throws Exception;

    public JSONObject echo(String var1) throws Exception;

    public JSONObject getBasicInfo(String var1) throws Exception;

    public void keepAlive() throws Exception;

    public JSONObject connectBack(String var1, String var2, String var3) throws Exception;

    public JSONObject loadNativeLibrary(String var1) throws Exception;

    public JSONObject executePayload(String var1, String var2) throws Exception;

    public JSONObject loadLibraryAndexecutePayload(String var1, String var2) throws Exception;

    public JSONObject loadLibraryAndfreeFile(String var1, String var2) throws Exception;

    public JSONObject freeFile(String var1, String var2) throws Exception;

    public JSONObject loadLibraryAndAntiAgent(String var1) throws Exception;

    public JSONObject antiAgent(String var1) throws Exception;

    public JSONObject loadLibraryAndtest() throws Exception;

    public JSONObject getMemShellTargetClass() throws Exception;

    public JSONObject injectAgentNoFileMemShell(String var1, String var2, boolean var3) throws Exception;

    public JSONObject injectAgentMemShell(String var1, String var2, String var3, boolean var4) throws Exception;

    public JSONObject createReversePortMap(String var1) throws Exception;

    public JSONObject readReversePortMapData(String var1) throws Exception;

    public boolean writeReversePortMapData(byte[] var1, String var2) throws Exception;

    public JSONObject listReversePortMap() throws Exception;

    public JSONObject stopReversePortMap(String var1) throws Exception;

    public JSONObject closeReversePortMap(String var1) throws Exception;

    public byte[] warpTransferPayload(byte[] var1, String var2, String var3, String var4, String var5, String var6) throws Exception;

    public Map<String, Object> transferPayload(byte[] var1) throws Exception;

    public JSONObject doProxy(String var1, String var2, String var3) throws Exception;

    public void setCompareMode(int var1);
}

