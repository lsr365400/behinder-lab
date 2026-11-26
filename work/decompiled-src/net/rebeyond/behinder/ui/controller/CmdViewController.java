/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.ui.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.dao.ShellManager;
import net.rebeyond.behinder.service.PortScanService;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONObject;

public class CmdViewController {
    private ShellManager shellManager;
    @FXML
    private TextArea cmdTextArea;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    Map<String, String> basicInfoMap;
    private List<Thread> workList;
    private Label statusLabel;
    private int running;
    private int currentPos;
    private int historyIndex;
    private List<String> history = new ArrayList<String>();

    public void init(IShellService shellService, List<Thread> workList, Label statusLabel, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.basicInfoMap = basicInfoMap;
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.initCmdView();
        HashMap taskResult = new HashMap();
        try {
            PortScanService portScanService = new PortScanService();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initCmdView() {
        String currentPath = this.basicInfoMap.get("currentPath");
        this.cmdTextArea.setText(currentPath + " >");
        this.currentPos = this.cmdTextArea.getLength();
        this.initHistory();
    }

    private void initHistory() {
        String[] presetCmdWindows = new String[]{"ipconfig", "netstat -an", "whoami", "ver", "net user", "net localgroup administrators"};
        String[] presetCmdLinux = new String[]{"ifconfig", "id", "uname -a", "ps aux", "netstat -an"};
        if (this.getCurrentOSType() == Constants.OS_TYPE_WINDOWS) {
            this.history.addAll(Arrays.asList(presetCmdWindows));
        } else {
            this.history.addAll(Arrays.asList(presetCmdLinux));
        }
    }

    private void loadHistoryCmd(int index, int direction) {
        String currentHistoryCmd = this.history.get(index);
        this.removeCurrentCmd();
        if (direction == Constants.HISTORY_DIRECTION_UP) {
            int maxHistory = this.history.size() - 1;
            this.cmdTextArea.appendText(currentHistoryCmd);
            if (this.historyIndex < maxHistory) {
                ++this.historyIndex;
            }
        } else if (direction == Constants.HISTORY_DIRECTION_DOWN) {
            this.cmdTextArea.appendText(currentHistoryCmd);
            if (this.historyIndex > 0) {
                --this.historyIndex;
            }
        }
    }

    private void addHistory(String cmd) {
        String lastCmd;
        if (!(cmd = cmd.trim()).equals(lastCmd = this.history.get(0)) && !cmd.equals("")) {
            this.history.add(0, cmd);
        }
        this.historyIndex = 0;
    }

    public void onCMDKeyPressed(KeyEvent keyEvent) {
        KeyCode keyCode = keyEvent.getCode();
        if (keyCode == KeyCode.BACK_SPACE) {
            if (this.currentPos >= this.cmdTextArea.getCaretPosition()) {
                keyEvent.consume();
            }
        } else {
            if (keyCode == KeyCode.KP_UP || keyCode == KeyCode.UP) {
                this.loadHistoryCmd(this.historyIndex, Constants.HISTORY_DIRECTION_UP);
                keyEvent.consume();
                return;
            }
            if (keyCode == KeyCode.KP_DOWN || keyCode == KeyCode.DOWN) {
                this.loadHistoryCmd(this.historyIndex, Constants.HISTORY_DIRECTION_DOWN);
                keyEvent.consume();
                return;
            }
        }
        if (!this.isEditable()) {
            this.cmdTextArea.positionCaret(this.cmdTextArea.getLength());
        }
        if (keyCode == KeyCode.ENTER) {
            this.statusLabel.setText("[!]\u6b63\u5728\u6267\u884c\u547d\u4ee4\uff0c\u8bf7\u7a0d\u540e\u2026\u2026");
            String cmd = this.getCurrentCmd();
            String cdPath = "";
            if (cmd.startsWith("cd ")) {
                cdPath = cmd.substring(2).trim();
                if (cdPath.equals("..")) {
                    cdPath = this.getParentPath(this.getCurrnetPath());
                    this.setCurrnetPath(cdPath);
                } else {
                    if (cdPath.equals(".")) {
                        this.cmdTextArea.appendText("\n" + this.getCurrnetPath() + " >");
                        keyEvent.consume();
                        return;
                    }
                    if (cdPath.equals("\\")) {
                        if (this.getCurrentOSType() == Constants.OS_TYPE_WINDOWS) {
                            cdPath = Utils.getRootPath(this.getCurrnetPath());
                        }
                    } else {
                        if (cdPath.equals("~")) {
                            String workPath = this.basicInfoMap.get("workPath");
                            this.cmdTextArea.appendText("\n" + workPath + " >");
                            this.setCurrnetPath(workPath);
                            keyEvent.consume();
                            return;
                        }
                        cdPath = !cdPath.startsWith("/") && !cdPath.matches("[A-Za-z]:[\\S]*") ? Utils.formatPath(this.getCurrnetPath()) + cdPath : Utils.formatPath(cdPath);
                    }
                }
            }
            this.addHistory(cmd);
            String finalCdPath = cdPath;
            Runnable runner = () -> {
                try {
                    String statusText;
                    final JSONObject resultObj = this.currentShellService.runCmd(this.addPathInfo(cmd), this.getCurrnetPath());
                    String string = statusText = resultObj.getString("status").equals("fail") ? "[-]\u547d\u4ee4\u6267\u884c\u5931\u8d25\u3002" : "[+]\u547d\u4ee4\u6267\u884c\u6210\u529f\u3002";
                    if (cmd.startsWith("cd ") && resultObj.getString("status").equals("success")) {
                        this.setCurrnetPath(finalCdPath);
                    }
                    Platform.runLater(new Runnable(){

                        @Override
                        public void run() {
                            CmdViewController.this.statusLabel.setText(statusText);
                            CmdViewController.this.cmdTextArea.appendText("\n" + resultObj.getString("msg") + "\n");
                            CmdViewController.this.cmdTextArea.appendText(CmdViewController.this.basicInfoMap.get("currentPath") + " >");
                            CmdViewController.this.currentPos = CmdViewController.this.cmdTextArea.getLength();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(new Runnable(){

                        @Override
                        public void run() {
                            CmdViewController.this.statusLabel.setText("[-]\u64cd\u4f5c\u5931\u8d25:" + e.getMessage());
                        }
                    });
                }
            };
            Thread workThrad = new Thread(runner);
            this.workList.add(workThrad);
            workThrad.start();
            keyEvent.consume();
        }
    }

    public int getCurrentOSType() {
        String osInfo = this.basicInfoMap.get("osInfo");
        if (osInfo.indexOf("windows") >= 0 || osInfo.indexOf("winnt") >= 0) {
            return Constants.OS_TYPE_WINDOWS;
        }
        return Constants.OS_TYPE_LINUX;
    }

    private String getCurrentCmd() {
        int lineCount = this.cmdTextArea.getParagraphs().size();
        String lastLine = ((CharSequence)this.cmdTextArea.getParagraphs().get(lineCount - 1)).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = ((CharSequence)this.cmdTextArea.getParagraphs().get(lineCount - 2)).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        return cmd;
    }

    private boolean isEditable() {
        int lineCount = this.cmdTextArea.getParagraphs().size();
        String lastLine = ((CharSequence)this.cmdTextArea.getParagraphs().get(lineCount - 1)).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = ((CharSequence)this.cmdTextArea.getParagraphs().get(lineCount - 2)).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        int totalLength = this.cmdTextArea.getText().length();
        return this.cmdTextArea.getCaretPosition() >= totalLength - cmd.length();
    }

    private void removeCurrentCmd() {
        int lineCount = this.cmdTextArea.getParagraphs().size();
        String lastLine = ((CharSequence)this.cmdTextArea.getParagraphs().get(lineCount - 1)).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = ((CharSequence)this.cmdTextArea.getParagraphs().get(lineCount - 2)).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        int totalLength = this.cmdTextArea.getText().length();
        this.cmdTextArea.deleteText(totalLength - cmd.length(), totalLength);
    }

    private String getCurrnetPath() {
        int lineCount = this.cmdTextArea.getParagraphs().size();
        String lastLine = ((CharSequence)this.cmdTextArea.getParagraphs().get(lineCount - 1)).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = ((CharSequence)this.cmdTextArea.getParagraphs().get(lineCount - 2)).toString();
        }
        return lastLine.substring(0, lastLine.indexOf(">")).trim();
    }

    private void setCurrnetPath(String currentPath) {
        this.basicInfoMap.put("currentPath", currentPath);
    }

    private String getParentPath(String currentPath) {
        File parentFile;
        String parentPath = currentPath;
        if (!this.isRootPath(currentPath) && (parentFile = new File(currentPath).getParentFile()) != null) {
            parentPath = parentFile.getPath();
        }
        return Utils.formatPath(parentPath);
    }

    private boolean isRootPath(String path) {
        boolean result = false;
        if (path.equals("/") || path.matches("^[A-Za-z]:/$")) {
            result = true;
        }
        return result;
    }

    private String addPathInfo(String cmd) {
        cmd = this.getCurrentOSType() == Constants.OS_TYPE_WINDOWS ? String.format("cd /d \"%s\"&%s", this.getCurrnetPath().replace("/", "\\"), cmd) : "cd " + this.getCurrnetPath() + " ;" + cmd;
        return cmd;
    }
}

