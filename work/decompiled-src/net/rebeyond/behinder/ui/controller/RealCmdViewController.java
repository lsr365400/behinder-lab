/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  netscape.javascript.JSObject
 */
package net.rebeyond.behinder.ui.controller;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.dao.ShellManager;
import net.rebeyond.behinder.utils.Utils;
import netscape.javascript.JSObject;
import org.json.JSONObject;

public class RealCmdViewController {
    private ShellManager shellManager;
    @FXML
    private TextField shellPathText;
    @FXML
    private Button realCmdBtn;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private List<Thread> cmdWorkList = new ArrayList<Thread>();
    Map<String, String> basicInfoMap;
    private Label statusLabel;
    private RealCmdViewController me = this;
    @FXML
    private WebView mywebview;
    private LinkedBlockingQueue<String> commandQueue;
    private boolean immediatelyRead = false;
    private int running = Constants.REALCMD_STOPPED;

    public void init(IShellService shellService, List<Thread> workList, Label statusLabel, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.basicInfoMap = basicInfoMap;
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.initRealCmdView();
    }

    public void receive(String input) {
        if (this.running != Constants.REALCMD_RUNNING) {
            this.statusLabel.setText("\u865a\u62df\u7ec8\u7aef\u5df2\u505c\u6b62\uff0c\u8bf7\u5148\u542f\u52a8\u865a\u62df\u7ec8\u7aef.");
            return;
        }
        String osInfo = this.basicInfoMap.get("osInfo");
        if (Utils.getOSType(osInfo) == Constants.OS_TYPE_WINDOWS && input.getBytes()[0] == 127) {
            input = "\b \b";
        }
        this.commandQueue.offer(input);
    }

    private void stopWorkers() {
        for (Thread worker : this.cmdWorkList) {
            while (worker.isAlive()) {
                worker.stop();
            }
        }
        this.cmdWorkList.clear();
    }

    private void initWorkers() {
        Runnable cmdWriter = () -> {
            StringBuilder windowsCommondBuf = new StringBuilder();
            while (true) {
                try {
                    while (true) {
                        String commandToExecute;
                        block14: {
                            block13: {
                                if ((commandToExecute = this.commandQueue.poll(10000L, TimeUnit.MILLISECONDS)) == null) {
                                    continue;
                                }
                                String osInfo = this.basicInfoMap.get("osInfo");
                                if (Utils.getOSType(osInfo) != Constants.OS_TYPE_WINDOWS) break block13;
                                if (commandToExecute.charAt(commandToExecute.length() - 1) == '\r' || commandToExecute.charAt(commandToExecute.length() - 1) == '\n') {
                                    commandToExecute = commandToExecute.replace(new StringBuilder().append('\r'), "" + '\r' + '\n');
                                    windowsCommondBuf.append(commandToExecute);
                                    String commandToEcho = commandToExecute;
                                    Platform.runLater(() -> this.write(commandToEcho));
                                    commandToExecute = windowsCommondBuf.toString();
                                    windowsCommondBuf.setLength(0);
                                    break block14;
                                } else {
                                    int delIndex = commandToExecute.indexOf("\b \b");
                                    if (delIndex == 0) {
                                        windowsCommondBuf.setLength(windowsCommondBuf.length() - 1);
                                        if (commandToExecute.length() > 2) {
                                            windowsCommondBuf.append(commandToExecute.substring(3));
                                        }
                                    } else if (delIndex > 0) {
                                        windowsCommondBuf.append(commandToExecute.substring(0, delIndex - 1) + commandToExecute.substring(delIndex + 3));
                                    } else {
                                        windowsCommondBuf.append(commandToExecute);
                                    }
                                    String commandToEcho = commandToExecute;
                                    Platform.runLater(() -> this.write(commandToEcho));
                                    continue;
                                }
                            }
                            if (commandToExecute.charAt(commandToExecute.length() - 1) == '\r' || commandToExecute.charAt(commandToExecute.length() - 1) == '\n') {
                                commandToExecute = commandToExecute.replace('\n', '\r');
                            }
                        }
                        this.currentShellService.writeRealCMD(commandToExecute);
                        this.immediatelyRead = true;
                    }
                } catch (Exception exception) {
                    continue;
                }
                break;
            }
        };
        Thread cmdWriterWorker = new Thread(cmdWriter);
        cmdWriterWorker.setName("cmdWriterWorker");
        this.cmdWorkList.add(cmdWriterWorker);
        this.workList.add(cmdWriterWorker);
        cmdWriterWorker.start();
        Runnable cmdReader = () -> {
            int blankCount = 0;
            int sleepCount = 0;
            while (true) {
                try {
                    while (true) {
                        JSONObject resultObj = this.currentShellService.readRealCMD();
                        String status = resultObj.getString("status");
                        String msg = resultObj.getString("msg");
                        if (status.equals("fail")) {
                            Platform.runLater(() -> this.statusLabel.setText(msg));
                            Thread.sleep(200L);
                            continue;
                        }
                        if (msg.length() < 1) {
                            Thread.sleep(20L);
                            ++blankCount;
                            while (blankCount > 10 && sleepCount < 20 && !this.immediatelyRead) {
                                Thread.sleep(10 * new Random().nextInt(5));
                                ++sleepCount;
                            }
                            sleepCount = 0;
                            if (this.immediatelyRead) {
                                blankCount = 0;
                                this.immediatelyRead = false;
                            }
                            if (blankCount <= 15) continue;
                            while (sleepCount < 1000 && !this.immediatelyRead) {
                                Thread.sleep(10 * new Random().nextInt(5));
                                ++sleepCount;
                            }
                            sleepCount = 0;
                            this.immediatelyRead = false;
                            continue;
                        }
                        blankCount = 0;
                        Platform.runLater(() -> this.write(msg));
                    }
                } catch (InterruptedException interruptedException) {
                    continue;
                } catch (Exception exception) {
                    continue;
                }
                break;
            }
        };
        Thread cmdReaderWorker = new Thread(cmdReader);
        cmdReaderWorker.setName("cmdReaderWorker");
        this.cmdWorkList.add(cmdReaderWorker);
        this.workList.add(cmdReaderWorker);
        cmdReaderWorker.start();
    }

    private void setBtnIcon(String type) {
        try {
            ImageView icon = new ImageView();
            if (type.equals("start")) {
                icon.setImage(new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/start.png"))));
            } else if (type.equals("stop")) {
                icon.setImage(new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/stop.png"))));
            }
            icon.setFitHeight(14.0);
            icon.setPreserveRatio(true);
            this.realCmdBtn.setGraphic(icon);
        } catch (Exception exception) {
            // empty catch block
        }
    }

    private void initRealCmdView() {
        String osInfo = this.basicInfoMap.get("osInfo");
        if (osInfo.indexOf("windows") >= 0 || osInfo.indexOf("winnt") >= 0) {
            this.shellPathText.setText("cmd.exe");
        } else {
            this.shellPathText.setText("/bin/bash");
        }
        this.setBtnIcon("start");
        this.realCmdBtn.setOnAction(event -> {
            if (this.realCmdBtn.getText().equals("\u542f\u52a8")) {
                this.statusLabel.setText("\u6b63\u5728\u542f\u52a8\u865a\u62df\u7ec8\u7aef\u2026\u2026");
                this.initCmdQueue();
                this.createRealCmd();
            } else {
                this.stopRealCmd();
                this.stopWorkers();
                this.destroyCmdQueue();
            }
        });
        WebEngine webEngine = this.mywebview.getEngine();
        this.mywebview.setContextMenuEnabled(false);
        this.createContextMenu(this.mywebview);
        webEngine.documentProperty().addListener((observable2, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }
            JSObject window = (JSObject)webEngine.executeScript("window");
            window.setMember("app", (Object)this.me);
        });
        this.mywebview.getEngine().load(this.getClass().getResource("/net/rebeyond/behinder/resource/x.htm").toExternalForm());
    }

    private void initCmdQueue() {
        this.commandQueue = new LinkedBlockingQueue();
    }

    private void destroyCmdQueue() {
        if (this.commandQueue != null) {
            this.commandQueue = null;
        }
    }

    public void copyText(String text) {
        Utils.setClipboardString(text);
    }

    private void pasteText() {
        JSObject window = (JSObject)this.mywebview.getEngine().executeScript("window");
        JSObject terminal = (JSObject)window.getMember("term");
        terminal.call("paste", new Object[]{Utils.getClipboardString()});
    }

    private void write(String text) {
        try {
            JSObject window = (JSObject)this.mywebview.getEngine().executeScript("window");
            JSObject terminal = (JSObject)window.getMember("term");
            String osInfo = this.basicInfoMap.get("osInfo");
            if (Utils.getOSType(osInfo) != Constants.OS_TYPE_WINDOWS) {
                text = text.replaceFirst("\r[^\n]", "\r\n");
            }
            terminal.call("write", new Object[]{text});
        } catch (Exception exception) {
            // empty catch block
        }
    }

    private void delete(String text) {
        try {
            JSObject window = (JSObject)this.mywebview.getEngine().executeScript("window");
            JSObject terminal = (JSObject)window.getMember("t");
            JSObject htermIO = (JSObject)terminal.getMember("io");
            htermIO.call("print", new Object[]{text});
        } catch (Exception exception) {
            // empty catch block
        }
    }

    @FXML
    private void createRealCmd() {
        Runnable runner = () -> {
            try {
                String bashPath = this.shellPathText.getText();
                new Thread(){

                    @Override
                    public void run() {
                        try {
                            JSONObject jSONObject = RealCmdViewController.this.currentShellService.createRealCMD(bashPath);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }.start();
                Thread.sleep(2000L);
                this.running = Constants.REALCMD_RUNNING;
                JSONObject resultObj = this.currentShellService.readRealCMD();
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("success")) {
                        this.statusLabel.setText("\u865a\u62df\u7ec8\u7aef\u542f\u52a8\u5b8c\u6210\u3002");
                        this.initWorkers();
                        this.mywebview.requestFocus();
                        this.realCmdBtn.setText("\u505c\u6b62");
                        this.setBtnIcon("stop");
                        this.running = Constants.REALCMD_RUNNING;
                        this.write(msg);
                    } else {
                        this.statusLabel.setText("\u865a\u62df\u7ec8\u7aef\u542f\u52a8\u5931\u8d25:" + msg);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> this.statusLabel.setText("\u865a\u62df\u7ec8\u7aef\u542f\u52a8\u5931\u8d25:" + e.getMessage()));
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private void stopRealCmd() {
        this.statusLabel.setText("\u6b63\u5728\u505c\u6b62\u865a\u62df\u7ec8\u7aef\u2026\u2026");
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.stopRealCMD();
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("success")) {
                        this.statusLabel.setText("\u865a\u62df\u7ec8\u7aef\u5df2\u505c\u6b62\u3002");
                        this.realCmdBtn.setText("\u542f\u52a8");
                        this.running = Constants.REALCMD_STOPPED;
                        this.setBtnIcon("start");
                    } else {
                        this.statusLabel.setText("\u865a\u62df\u7ec8\u7aef\u542f\u52a8\u5931\u8d25:" + msg);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25:" + e.getMessage()));
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private void createContextMenu(WebView webView) {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem copyItem = new MenuItem("\u590d\u5236");
        copyItem.setOnAction(e -> this.copyText(webView.getEngine().executeScript("window.term.getSelection()").toString()));
        MenuItem pastItem = new MenuItem("\u7c98\u8d34");
        pastItem.setOnAction(e -> this.pasteText());
        SeparatorMenuItem sep = new SeparatorMenuItem();
        MenuItem reload = new MenuItem("\u6e05\u5c4f");
        reload.setOnAction(e -> webView.getEngine().reload());
        contextMenu.getItems().addAll((MenuItem[])new MenuItem[]{copyItem, pastItem, sep, reload});
        webView.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                contextMenu.show(webView, e.getScreenX(), e.getScreenY());
            } else {
                contextMenu.hide();
            }
        });
    }

    static /* synthetic */ IShellService access$000(RealCmdViewController x0) {
        return x0.currentShellService;
    }
}

