/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.service;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javafx.application.Platform;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.service.callback.IPluginCallBack;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONObject;

public class PluginService {
    private IShellService currentShellService;
    private String PluginBasePath = "./Plugins/";
    private JSONObject shellEntity;
    private List<Thread> workList;

    public PluginService(IShellService shellService, JSONObject shellEntity, List<Thread> workList) {
        this.currentShellService = shellService;
        this.shellEntity = shellEntity;
        this.workList = workList;
    }

    public void sendTask(String pluginName, String paramStr, IPluginCallBack callBack) throws Exception {
        String type = this.shellEntity.getString("type");
        String payloadPath = this.getPayloadPath(pluginName, type);
        JSONObject paramObj = new JSONObject(paramStr);
        Map<String, String> params = Utils.jsonToMap(paramObj);
        String taskID = pluginName;
        params.put("taskID", taskID);
        Runnable runner = () -> {
            try {
                JSONObject resultObj;
                if (type.equals("php")) {
                    new Thread(() -> {
                        try {
                            this.currentShellService.submitPluginTask(taskID, payloadPath, params);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }).start();
                    Thread.sleep(2000L);
                    resultObj = new JSONObject();
                    resultObj.put("status", "success");
                    resultObj.put("msg", "ok");
                } else {
                    resultObj = this.currentShellService.submitPluginTask(taskID, payloadPath, params);
                }
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                if (status.equals("success")) {
                    callBack.onSuccess(status, msg);
                } else {
                    callBack.onFail(msg);
                }
            } catch (Exception e) {
                e.printStackTrace();
                callBack.onFail(e.getMessage());
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private String getPayloadPath(String pluginName, String type) {
        if (type.equals("jsp")) {
            type = "java";
        }
        String payloadPath = String.format(this.PluginBasePath + "/%s/payload/payload.%s", pluginName, type);
        return payloadPath;
    }

    public void execTask(String pluginName, String paramStr, IPluginCallBack callBack) throws Exception {
        String type = this.shellEntity.getString("type");
        String payloadPath = this.getPayloadPath(pluginName, type);
        JSONObject paramObj = new JSONObject(paramStr);
        Map<String, String> params = Utils.jsonToMap(paramObj);
        String taskID = pluginName;
        params.put("taskID", taskID);
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.execPluginTask(taskID, payloadPath, params);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                if (!status.equals("success")) {
                    callBack.onFail(msg);
                    throw new Exception(msg);
                }
                callBack.onSuccess(status, msg);
            } catch (Exception e) {
                e.printStackTrace();
                callBack.onFail(e.getMessage());
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    public JSONObject execTask(String pluginName, String paramStr) throws Exception {
        String type = this.shellEntity.getString("type");
        String payloadPath = this.getPayloadPath(pluginName, type);
        JSONObject paramObj = new JSONObject(paramStr);
        Map<String, String> params = Utils.jsonToMap(paramObj);
        String taskID = pluginName;
        params.put("taskID", taskID);
        return this.currentShellService.execPluginTask(taskID, payloadPath, params);
    }

    public JSONObject getTaskResultSync(String pluginName) throws ExecutionException, InterruptedException {
        Callable<JSONObject> runner = () -> {
            JSONObject resultObj = null;
            try {
                resultObj = this.currentShellService.getPluginTaskResult(pluginName);
                String msg = resultObj.getString("msg");
                JSONObject msgObj = new JSONObject(msg);
                String pluginResult = new String(Base64.getDecoder().decode(msgObj.getString("result")), "UTF-8");
                String pluginRunning = new String(Base64.getDecoder().decode(msgObj.getString("running")), "UTF-8");
                msgObj.put("result", pluginResult);
                msgObj.put("running", pluginRunning);
                resultObj.put("msg", msgObj);
                return resultObj;
            } catch (Exception e) {
                e.printStackTrace();
                resultObj.put("status", "fail");
                resultObj.put("status", e.getMessage());
                return resultObj;
            }
        };
        FutureTask<JSONObject> futureTask = new FutureTask<JSONObject>(runner);
        Thread workThrad = new Thread(futureTask);
        this.workList.add(workThrad);
        workThrad.start();
        return futureTask.get();
    }

    public void getTaskResult(String pluginName, IPluginCallBack callBack) {
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.getPluginTaskResult(pluginName);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                JSONObject msgObj = new JSONObject(msg);
                String pluginResult = new String(Base64.getDecoder().decode(msgObj.getString("result")), "UTF-8");
                String pluginRunning = new String(Base64.getDecoder().decode(msgObj.getString("running")), "UTF-8");
                Platform.runLater(() -> {
                    if (status.equals("success")) {
                        callBack.onSuccess(status, msg);
                    } else {
                        callBack.onFail(msg);
                    }
                });
            } catch (Exception e) {
                callBack.onFail(e.getMessage());
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    public JSONObject stopTask(String pluginName) throws Exception {
        JSONObject result = this.currentShellService.stopPluginTask(pluginName);
        return result;
    }
}

