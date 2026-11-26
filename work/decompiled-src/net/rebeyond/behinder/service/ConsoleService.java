/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.service;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONObject;

public class ConsoleService {
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private Map<String, Method> methodCache = new HashMap<String, Method>();
    private int historyIndex;
    private List<String> history = new ArrayList<String>();

    public ConsoleService(IShellService shellService, JSONObject shellEntity, List<Thread> workList) {
        this.currentShellService = shellService;
        this.shellEntity = shellEntity;
        this.workList = workList;
        this.initMethodCache();
        this.initHistory();
    }

    private void initMethodCache() {
        for (Method shellMethod : this.currentShellService.getClass().getDeclaredMethods()) {
            this.methodCache.put(shellMethod.getName().toLowerCase(), shellMethod);
        }
    }

    private void initHistory() {
        this.history.add("help");
    }

    public String showHelp() {
        StringBuilder helpContent = new StringBuilder();
        helpContent.append("Commands:\n");
        for (Method shellMethod : this.currentShellService.getClass().getDeclaredMethods()) {
            helpContent.append(shellMethod.getName() + "\t");
        }
        return helpContent.toString();
    }

    public String parseParams() {
        return "";
    }

    public String parseCommand(String command) throws Exception {
        Pattern pattern = Pattern.compile("[\"]([^\"]+)[\"]([\\s]+|$)|([\\S]+)");
        Matcher matcher = pattern.matcher(command);
        ArrayList<String> paramList = new ArrayList<String>();
        while (matcher.find()) {
            String value = matcher.group(1);
            if (value == null) {
                value = matcher.group(0);
            }
            paramList.add(value);
        }
        String shellAction = (String)paramList.get(0);
        List subList = paramList.subList(1, paramList.size());
        String[] params = subList.toArray(new String[subList.size()]);
        switch (shellAction) {
            case "runcmd": {
                if (params.length != 1) break;
                params = Utils.appendArray(params, ".");
                break;
            }
        }
        String result = this.doInvoke(shellAction, params);
        return result + "\nBShell >";
    }

    private String getBasicInfo() throws Exception {
        JSONObject responseObj = this.currentShellService.getBasicInfo(Utils.getRandomString(new Random().nextInt(20)));
        String status = responseObj.getString("status");
        String msg = responseObj.getString("msg");
        if (status.equals("success")) {
            JSONObject basicInfoObj = Utils.DecodeJsonObj(new JSONObject(responseObj.getString("msg")));
            return basicInfoObj.toString();
        }
        throw new Exception(msg);
    }

    private String doInvoke(String shellAction, String ... params) throws Exception {
        String result = "";
        Method shellMethod = this.methodCache.get(shellAction);
        if (shellMethod == null) {
            throw new Exception("invalid command");
        }
        JSONObject responseObj = (JSONObject)shellMethod.invoke(this.currentShellService, params);
        String status = responseObj.getString("status");
        String msg = responseObj.getString("msg");
        if (!status.equals("success")) {
            throw new Exception(msg);
        }
        result = responseObj.getString("msg");
        return result;
    }

    public void addHistory(String cmd) {
        String lastCmd;
        if (!(cmd = cmd.trim()).equals(lastCmd = this.history.get(0)) && !cmd.equals("")) {
            this.history.add(0, cmd);
        }
        this.historyIndex = 0;
    }

    public String loadHistoryCmd(int direction) {
        String currentHistoryCmd = this.history.get(this.historyIndex);
        if (direction == Constants.HISTORY_DIRECTION_UP) {
            int maxHistory = this.history.size() - 1;
            if (this.historyIndex < maxHistory) {
                ++this.historyIndex;
            }
        } else if (direction == Constants.HISTORY_DIRECTION_DOWN && this.historyIndex > 0) {
            --this.historyIndex;
        }
        return currentHistoryCmd;
    }
}

