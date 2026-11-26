/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.service;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.ICrypt;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.entity.BShell;
import net.rebeyond.behinder.service.OfflineHelper;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONObject;

public class OfflineService
implements IShellService {
    public String currentUrl;
    public String currentPassword;
    public String currentKey;
    public String currentType;
    public String childType;
    public String effectType;
    public Map<String, String> currentHeaders;
    public int encryptType = Constants.ENCRYPT_TYPE_AES;
    public int beginIndex = 0;
    public int endIndex = 0;
    public JSONObject shellEntity;
    public static int BUFFSIZE = 46080;
    public static Map<String, Object> currentProxy;
    private boolean needTransfer = false;
    private BShell currentBShell;
    private JSONObject effectShellEntity;
    private OfflineHelper offlineHelper;
    private List<Map<String, Object>> childList;
    private List<JSONObject> shellChains = new ArrayList<JSONObject>();

    @Override
    public void setProxy(Map<String, Object> proxy) {
    }

    @Override
    public Map<String, Object> getProxy(Map<String, Object> proxy) {
        return null;
    }

    @Override
    public List<Map<String, Object>> getChildList() {
        return this.childList;
    }

    @Override
    public void setChildList(List<Map<String, Object>> childList) {
        this.childList = childList;
    }

    @Override
    public ICrypt getCryptor() {
        return null;
    }

    public OfflineService(JSONObject shellEntity) throws Exception {
        this.shellEntity = shellEntity;
        this.effectShellEntity = shellEntity;
        this.currentUrl = shellEntity.getString("url");
        this.currentType = shellEntity.getString("type");
        this.currentPassword = shellEntity.getString("password");
        this.currentHeaders = new HashMap<String, String>();
        this.effectType = this.currentType;
        this.offlineHelper = new OfflineHelper(shellEntity.getInt("id"));
    }

    public OfflineService(JSONObject shellEntity, List<Map<String, Object>> childList) throws Exception {
        this.shellEntity = shellEntity;
        this.currentUrl = shellEntity.getString("url");
        this.currentType = shellEntity.getString("type");
        this.currentPassword = shellEntity.getString("password");
        this.currentHeaders = new HashMap<String, String>();
        this.needTransfer = true;
        this.childList = childList;
        this.shellChains.add(shellEntity);
        for (Map<String, Object> childObj : childList) {
            this.shellChains.add((JSONObject)childObj.get("childShellEntity"));
        }
        this.effectShellEntity = (JSONObject)((Map)Utils.getLastOfList(childList)).get("childShellEntity");
        this.effectType = this.effectShellEntity.getString("type");
        this.currentBShell = (BShell)this.effectShellEntity.get("bShell");
        this.offlineHelper = new OfflineHelper(shellEntity.getInt("id"));
    }

    @Override
    public JSONObject getShellEntity() {
        return this.shellEntity;
    }

    @Override
    public JSONObject getEffectShellEntity() {
        return this.effectShellEntity;
    }

    @Override
    public boolean doConnect() throws Exception {
        return true;
    }

    @Override
    public String evalWithTransProtocol(String sourceCode) throws Exception {
        return null;
    }

    @Override
    public String eval(String sourceCode) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("sourceCode", sourceCode);
        JSONObject record = this.offlineHelper.getRecord("eval", this.effectShellEntity.getString("url"), params);
        return record.getString("msg");
    }

    @Override
    public JSONObject runCmd(String cmd, String path) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("cmd", cmd);
        params.put("path", path);
        JSONObject record = this.offlineHelper.getRecord("runCmd", this.effectShellEntity.getString("url"), params);
        return record;
    }

    @Override
    public JSONObject createBShell(String target) throws Exception {
        return null;
    }

    @Override
    public JSONObject listBShell() throws Exception {
        return null;
    }

    @Override
    public JSONObject listReverseBShell() throws Exception {
        return null;
    }

    @Override
    public JSONObject listenBShell(String listenPort) throws Exception {
        return null;
    }

    @Override
    public JSONObject closeBShell(String target, String type) throws Exception {
        return null;
    }

    @Override
    public JSONObject stopReverseBShell() throws Exception {
        return null;
    }

    @Override
    public JSONObject sendBShellCommand(String target, String action, String actionParams) throws Exception {
        return null;
    }

    @Override
    public JSONObject submitPluginTask(String taskID, String payloadPath, Map<String, String> pluginParams) throws Exception {
        return null;
    }

    @Override
    public JSONObject execPluginTask(String taskID, String payloadPath, Map<String, String> pluginParams) throws Exception {
        HashMap<String, String> params = new HashMap<String, String>();
        params.put("taskID", taskID);
        params.put("action", "exec");
        byte[] pluginData = Utils.getPluginData(this.currentKey, payloadPath, pluginParams, this.currentType);
        params.put("payload", Base64.getEncoder().encodeToString(pluginData));
        JSONObject record = this.offlineHelper.getRecord("execPluginTask", this.effectShellEntity.getString("url"), params);
        return record;
    }

    @Override
    public JSONObject getPluginTaskResult(String taskID) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("taskID", taskID);
        params.put("action", "getResult");
        JSONObject record = this.offlineHelper.getRecord("getPluginTaskResult", this.effectShellEntity.getString("url"), params);
        return record;
    }

    @Override
    public JSONObject stopPluginTask(String taskID) throws Exception {
        return null;
    }

    @Override
    public JSONObject loadJar(String libPath) throws Exception {
        return null;
    }

    @Override
    public JSONObject createRealCMD(String bashPath) throws Exception {
        return null;
    }

    @Override
    public JSONObject stopRealCMD() throws Exception {
        return null;
    }

    @Override
    public JSONObject readRealCMD() throws Exception {
        return null;
    }

    @Override
    public JSONObject writeRealCMD(String cmd) throws Exception {
        return null;
    }

    @Override
    public JSONObject listFiles(String path) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("mode", "list");
        params.put("path", path);
        JSONObject record = this.offlineHelper.getRecord("listFiles", this.effectShellEntity.getString("url"), params);
        return record;
    }

    @Override
    public JSONObject checkFileHash(String path, String hash) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("mode", "check");
        params.put("path", path);
        params.put("hash", hash);
        JSONObject record = this.offlineHelper.getRecord("checkFileHash", this.effectShellEntity.getString("url"), params);
        return record;
    }

    @Override
    public JSONObject getTimeStamp(String path) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("mode", "getTimeStamp");
        params.put("path", path);
        JSONObject record = this.offlineHelper.getRecord("getTimeStamp", this.effectShellEntity.getString("url"), params);
        return record;
    }

    @Override
    public JSONObject updateTimeStamp(String path, String createTimeStamp, String modifyTimeStamp, String accessTimeStamp) throws Exception {
        return null;
    }

    @Override
    public JSONObject updateModifyTimeStamp(String path, String modifyTimeStamp) throws Exception {
        return null;
    }

    @Override
    public JSONObject compress(String path) throws Exception {
        return null;
    }

    @Override
    public JSONObject deleteFile(String path) throws Exception {
        return null;
    }

    @Override
    public JSONObject showFile(String path, String charset) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("mode", "show");
        params.put("path", path);
        if (charset != null) {
            params.put("charset", charset);
        }
        JSONObject record = this.offlineHelper.getRecord("showFile", this.effectShellEntity.getString("url"), params);
        return record;
    }

    @Override
    public JSONObject checkFileExist(String path) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("mode", "checkExist");
        params.put("path", path);
        JSONObject record = this.offlineHelper.getRecord("checkFileExist", this.effectShellEntity.getString("url"), params);
        return record;
    }

    @Override
    public JSONObject renameFile(String oldName, String newName) throws Exception {
        return null;
    }

    @Override
    public JSONObject createFile(String fileName) throws Exception {
        return null;
    }

    @Override
    public JSONObject createDirectory(String dirName) throws Exception {
        return null;
    }

    @Override
    public void downloadFile(String remotePath, String localPath) throws Exception {
    }

    @Override
    public JSONObject downFilePart(String remotePath, long blockIndex, long blockSize) throws Exception {
        return null;
    }

    @Override
    public JSONObject execSQL(String type, String host, String port, String user, String pass, String database, String sql) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("type", type);
        params.put("host", host);
        params.put("port", port);
        params.put("user", user);
        params.put("pass", pass);
        params.put("database", database);
        params.put("sql", sql);
        JSONObject record = this.offlineHelper.getRecord("execSQL", this.effectShellEntity.getString("url"), params);
        return record;
    }

    @Override
    public JSONObject uploadFile(String remotePath, byte[] fileContent, boolean useBlock) throws Exception {
        return null;
    }

    @Override
    public JSONObject uploadFile(String remotePath, byte[] fileContent) throws Exception {
        return null;
    }

    @Override
    public JSONObject appendFile(String remotePath, byte[] fileContent) throws Exception {
        return null;
    }

    @Override
    public JSONObject uploadFilePart(String remotePath, byte[] fileContent, long blockIndex, long blockSize) throws Exception {
        return null;
    }

    @Override
    public boolean checkClassExist(String className) throws Exception {
        return false;
    }

    @Override
    public JSONObject createRemotePortMap(String targetIP, String targetPort, String remoteIP, String remotePort) throws Exception {
        return null;
    }

    @Override
    public JSONObject createRemoteSocks(String targetIP, String targetPort, String remoteIP, String remotePort) throws Exception {
        return null;
    }

    @Override
    public JSONObject createVPSSocks(String remoteIP, String remotePort) throws Exception {
        return null;
    }

    @Override
    public JSONObject stopVPSSocks() throws Exception {
        return null;
    }

    @Override
    public JSONObject createPortMap(String targetIP, String targetPort, String socketHash) throws Exception {
        return null;
    }

    @Override
    public JSONObject readPortMapData(String targetIP, String targetPort, String socketHash) throws Exception {
        return null;
    }

    @Override
    public JSONObject writePortMapData(byte[] proxyData, String targetIP, String targetPort, String socketHash) throws Exception {
        return null;
    }

    @Override
    public JSONObject closeLocalPortMap(String targetIP, String targetPort) throws Exception {
        return null;
    }

    @Override
    public boolean closeLocalPortMapWorker(String socketHash) throws Exception {
        return true;
    }

    @Override
    public boolean closeRemotePortMap() throws Exception {
        return true;
    }

    @Override
    public JSONObject readProxyData(String socketHash) throws Exception {
        return null;
    }

    @Override
    public JSONObject writeProxyData(byte[] proxyData, String socketHash) throws Exception {
        return null;
    }

    @Override
    public JSONObject closeProxy(String socketHash) throws Exception {
        return null;
    }

    @Override
    public JSONObject clearProxy() throws Exception {
        return null;
    }

    @Override
    public JSONObject openProxy(String destHost, String destPort, String socketHash) throws Exception {
        return null;
    }

    @Override
    public JSONObject openProxyAsyc(String destHost, String destPort, String socketHash) throws Exception {
        return null;
    }

    @Override
    public JSONObject echo(String content) throws Exception {
        return null;
    }

    @Override
    public JSONObject getBasicInfo(String whatever) throws Exception {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        params.put("whatever", whatever);
        JSONObject record = this.offlineHelper.getRecord("getBasicInfo", this.effectShellEntity.getString("url"), null);
        return record;
    }

    @Override
    public void keepAlive() throws Exception {
    }

    @Override
    public JSONObject connectBack(String type, String ip, String port) throws Exception {
        return null;
    }

    @Override
    public JSONObject loadNativeLibrary(String libraryPath) throws Exception {
        return null;
    }

    @Override
    public JSONObject executePayload(String uploadLibPath, String payload) throws Exception {
        return null;
    }

    @Override
    public JSONObject loadLibraryAndexecutePayload(String fileContent, String payload) throws Exception {
        return null;
    }

    @Override
    public JSONObject loadLibraryAndfreeFile(String fileContent, String filePath) throws Exception {
        return null;
    }

    @Override
    public JSONObject freeFile(String uploadLibPath, String filePath) throws Exception {
        return null;
    }

    @Override
    public JSONObject loadLibraryAndAntiAgent(String fileContent) throws Exception {
        return null;
    }

    @Override
    public JSONObject antiAgent(String uploadLibPath) throws Exception {
        return null;
    }

    @Override
    public JSONObject loadLibraryAndtest() throws Exception {
        return null;
    }

    @Override
    public JSONObject getMemShellTargetClass() throws Exception {
        return null;
    }

    @Override
    public JSONObject injectAgentNoFileMemShell(String className, String classBody, boolean isAntiAgent) throws Exception {
        return null;
    }

    @Override
    public JSONObject injectAgentMemShell(String libPath, String path, String password, boolean isAntiAgent) throws Exception {
        return null;
    }

    @Override
    public JSONObject createReversePortMap(String listenPort) throws Exception {
        return null;
    }

    @Override
    public JSONObject readReversePortMapData(String socketHash) throws Exception {
        return null;
    }

    @Override
    public boolean writeReversePortMapData(byte[] proxyData, String socketHash) throws Exception {
        return false;
    }

    @Override
    public JSONObject listReversePortMap() throws Exception {
        return null;
    }

    @Override
    public JSONObject stopReversePortMap(String listenPort) throws Exception {
        return null;
    }

    @Override
    public JSONObject closeReversePortMap(String socketHash) throws Exception {
        return null;
    }

    @Override
    public byte[] warpTransferPayload(byte[] payloadBody, String scriptType, String target, String type, String direction, String effectHeaders) throws Exception {
        return null;
    }

    @Override
    public Map<String, Object> transferPayload(byte[] payloadBody) throws Exception {
        return null;
    }

    @Override
    public JSONObject doProxy(String type, String target, String payloadBody) throws Exception {
        return null;
    }

    @Override
    public void setCompareMode(int compareMode) {
    }
}

