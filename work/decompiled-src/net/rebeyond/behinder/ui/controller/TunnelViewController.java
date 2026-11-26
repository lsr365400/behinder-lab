/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.ui.controller;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.channels.ServerSocketChannel;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.service.TunnelService;
import net.rebeyond.behinder.service.callback.ITunnelCallBack;
import net.rebeyond.behinder.utils.CipherUtils;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONArray;
import org.json.JSONObject;

public class TunnelViewController {
    @FXML
    private Button createPortMapBtn;
    @FXML
    private Button createSocksBtn;
    @FXML
    private Button createReversePortMapBtn;
    @FXML
    private Label portMapListenIPLabel;
    @FXML
    private Label portMapListenPortLabel;
    @FXML
    private Label portMapDescLabel;
    @FXML
    private Label socksListenIPLabel;
    @FXML
    private Label socksListenPortLabel;
    @FXML
    private Label socksDescLabel;
    @FXML
    private TextArea tunnelLogTextarea;
    @FXML
    private RadioButton portmapVPSRadio;
    @FXML
    private RadioButton portmapHTTPRadio;
    @FXML
    private RadioButton socksVPSRadio;
    @FXML
    private RadioButton socksHTTPRadio;
    @FXML
    private TextField portMapTargetIPText;
    @FXML
    private TextField portMapTargetPortText;
    @FXML
    private TextField portMapIPText;
    @FXML
    private TextField portMapPortText;
    @FXML
    private TextField socksIPText;
    @FXML
    private TextField socksPortText;
    @FXML
    private TextField reversePortMapIPText;
    @FXML
    private TextField reversePortMapPortText;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private Map<String, String> basicInfoMap;
    private List<Thread> workList;
    private List<Thread> reversePortMapThreadList = new ArrayList<Thread>();
    private Label statusLabel;
    private ProxyTunnelWorker proxyTunnelWorker;
    private ITunnelCallBack callBack;
    private TunnelService tunnelService;
    private List<ReversePortMapWorker> ReversePortMapWorkerList = new ArrayList<ReversePortMapWorker>();
    private BlockingQueue logRecordQueue = new LinkedBlockingQueue(30);
    private ServerSocketChannel localPortMapSocket;

    public void init(IShellService shellService, List<Thread> workList, Label statusLabel, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.effectShellEntity = shellService.getEffectShellEntity();
        this.basicInfoMap = basicInfoMap;
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.tunnelService = new TunnelService(this.currentShellService, this.workList, this.prepareCallBack());
        this.initTunnelView();
    }

    private ITunnelCallBack prepareCallBack() {
        ITunnelCallBack callBack = new ITunnelCallBack(){

            @Override
            public void onInfo(String message) {
                TunnelViewController.this.logRecordQueue.add("[INFO]" + message + "\n");
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < TunnelViewController.this.logRecordQueue.size(); ++i) {
                    sb.append(TunnelViewController.this.logRecordQueue.poll());
                }
                Platform.runLater(() -> TunnelViewController.this.appendLogRecord("[INFO]" + message + "\n"));
            }

            @Override
            public void onError(String message) {
                TunnelViewController.this.logRecordQueue.add("[ERROR]" + message + "\n");
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < TunnelViewController.this.logRecordQueue.size(); ++i) {
                    sb.append(TunnelViewController.this.logRecordQueue.poll());
                }
                Platform.runLater(() -> TunnelViewController.this.appendLogRecord("[ERROR]" + message + "\n"));
            }
        };
        return callBack;
    }

    private void initTunnelView() {
        final ToggleGroup portmapTypeGroup = new ToggleGroup();
        this.portmapVPSRadio.setToggleGroup(portmapTypeGroup);
        this.portmapHTTPRadio.setToggleGroup(portmapTypeGroup);
        this.portmapVPSRadio.setUserData("remote");
        this.portmapHTTPRadio.setUserData("local");
        ToggleGroup socksTypeGroup = new ToggleGroup();
        this.socksVPSRadio.setToggleGroup(socksTypeGroup);
        this.socksHTTPRadio.setToggleGroup(socksTypeGroup);
        this.socksVPSRadio.setUserData("remote");
        this.socksHTTPRadio.setUserData("local");
        portmapTypeGroup.selectedToggleProperty().addListener(new ChangeListener<Toggle>(){

            @Override
            public void changed(ObservableValue<? extends Toggle> ov, Toggle oldToggle, Toggle newToggle) {
                if (portmapTypeGroup.getSelectedToggle() != null) {
                    String portMapType = newToggle.getUserData().toString();
                    if (portMapType.equals("local")) {
                        TunnelViewController.this.portMapDescLabel.setText("*\u63d0\u4f9b\u57fa\u4e8eHTTP\u96a7\u9053\u7684\u5355\u7aef\u53e3\u6620\u5c04\uff0c\u5c06\u8fdc\u7a0b\u76ee\u6807\u5185\u7f51\u7aef\u53e3\u6620\u5c04\u5230\u672c\u5730\uff0c\u9002\u7528\u4e8e\u76ee\u6807\u4e0d\u80fd\u51fa\u7f51\u7684\u60c5\u51b5\u3002");
                        TunnelViewController.this.portMapListenIPLabel.setText("\u672c\u5730\u76d1\u542cIP\u5730\u5740\uff1a");
                        TunnelViewController.this.portMapListenPortLabel.setText("\u672c\u5730\u76d1\u542c\u7aef\u53e3\uff1a");
                        TunnelViewController.this.portMapIPText.setText("0.0.0.0");
                    } else if (portMapType.equals("remote")) {
                        TunnelViewController.this.portMapDescLabel.setText("*\u63d0\u4f9b\u57fa\u4e8eVPS\u4e2d\u8f6c\u7684\u5355\u7aef\u53e3\u6620\u5c04\uff0c\u5c06\u8fdc\u7a0b\u76ee\u6807\u5185\u7f51\u7aef\u53e3\u6620\u5c04\u5230VPS\uff0c\u76ee\u6807\u673a\u5668\u9700\u8981\u80fd\u51fa\u7f51\u3002");
                        TunnelViewController.this.portMapListenIPLabel.setText("VPS\u76d1\u542cIP\u5730\u5740\uff1a");
                        TunnelViewController.this.portMapListenPortLabel.setText("VPS\u76d1\u542c\u7aef\u53e3\uff1a");
                        TunnelViewController.this.portMapIPText.setText("124.70.138.134");
                    }
                }
            }
        });
        this.portMapListenIPLabel.setText("VPS\u76d1\u542cIP\u5730\u5740\uff1a");
        this.portMapListenPortLabel.setText("VPS\u76d1\u542c\u7aef\u53e3\uff1a");
        socksTypeGroup.selectedToggleProperty().addListener(new ChangeListener<Toggle>(){

            @Override
            public void changed(ObservableValue<? extends Toggle> ov, Toggle oldToggle, Toggle newToggle) {
                if (portmapTypeGroup.getSelectedToggle() != null) {
                    String portMapType = newToggle.getUserData().toString();
                    if (portMapType.equals("local")) {
                        TunnelViewController.this.socksDescLabel.setText("*\u63d0\u4f9b\u57fa\u4e8eHTTP\u96a7\u9053\u7684\u5168\u5c40socks\u4ee3\u7406\uff0c\u5c06\u8fdc\u7a0b\u76ee\u6807\u5185\u7f51\u7684socks\u4ee3\u7406\u670d\u52a1\u5f00\u5230\u672c\u5730\uff0c\u9002\u7528\u4e8e\u76ee\u6807\u4e0d\u80fd\u51fa\u7f51\u7684\u60c5\u51b5\u3002");
                        TunnelViewController.this.socksListenIPLabel.setText("\u672c\u5730\u76d1\u542cIP\u5730\u5740\uff1a");
                        TunnelViewController.this.socksListenPortLabel.setText("\u672c\u5730\u76d1\u542c\u7aef\u53e3\uff1a");
                        TunnelViewController.this.socksIPText.setText("0.0.0.0");
                    } else if (portMapType.equals("remote")) {
                        TunnelViewController.this.socksDescLabel.setText("*\u63d0\u4f9b\u57fa\u4e8eVPS\u4e2d\u8f6c\u7684\u5168\u5c40socks\u4ee3\u7406\uff0c\u5c06\u8fdc\u7a0b\u76ee\u6807\u5185\u7f51\u7684socks\u4ee3\u7406\u670d\u52a1\u5f00\u5230\u5916\u7f51VPS\uff0c\u76ee\u6807\u673a\u5668\u9700\u8981\u80fd\u51fa\u7f51\u3002");
                        TunnelViewController.this.socksListenIPLabel.setText("VPS\u76d1\u542cIP\u5730\u5740\uff1a");
                        TunnelViewController.this.socksListenPortLabel.setText("VPS\u76d1\u542c\u7aef\u53e3\uff1a");
                        TunnelViewController.this.socksIPText.setText("124.70.138.134");
                    }
                }
            }
        });
        this.createPortMapBtn.setOnAction(event -> {
            if (this.createPortMapBtn.getText().equals("\u5f00\u542f")) {
                RadioButton currentTypeRadio = (RadioButton)portmapTypeGroup.getSelectedToggle();
                if (currentTypeRadio.getUserData().toString().equals("local")) {
                    this.createLocalPortMap();
                } else if (currentTypeRadio.getUserData().toString().equals("remote")) {
                    this.createRemotePortMap();
                }
            } else {
                RadioButton currentTypeRadio = (RadioButton)portmapTypeGroup.getSelectedToggle();
                if (currentTypeRadio.getUserData().toString().equals("local")) {
                    this.stoplocalPortMap();
                } else if (currentTypeRadio.getUserData().toString().equals("remote")) {
                    this.stopRemotePortMap();
                }
            }
        });
        this.createReversePortMapBtn.setOnAction(event -> {
            String listenIP = this.reversePortMapIPText.getText().trim();
            String listenPort = this.reversePortMapPortText.getText().trim();
            if (this.createReversePortMapBtn.getText().equals("\u5f00\u542f")) {
                this.createReversePortMapBtn.setText("\u5173\u95ed");
                this.startReversePortMap(listenIP, listenPort);
            } else {
                this.createReversePortMapBtn.setText("\u5f00\u542f");
                this.stopReversePortMap(listenIP, listenPort);
            }
        });
        this.createSocksBtn.setOnAction(event -> {
            if (this.createSocksBtn.getText().equals("\u5f00\u542f")) {
                RadioButton currentTypeRadio = (RadioButton)socksTypeGroup.getSelectedToggle();
                if (currentTypeRadio.getUserData().toString().equals("local")) {
                    this.createLocalSocks();
                } else if (currentTypeRadio.getUserData().toString().equals("remote")) {
                    this.createRemoteSocks();
                }
            } else {
                RadioButton currentTypeRadio = (RadioButton)socksTypeGroup.getSelectedToggle();
                if (currentTypeRadio.getUserData().toString().equals("local")) {
                    this.stopLocalSocks();
                } else if (currentTypeRadio.getUserData().toString().equals("remote")) {
                    this.stopRemoteSocks();
                }
            }
        });
    }

    private void miniLogView() {
        int lines = this.tunnelLogTextarea.getText().split("\n").length;
        if (lines > 30) {
            this.tunnelLogTextarea.deleteText(0, this.tunnelLogTextarea.getText().indexOf("\n"));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void appendLogRecord(String message) {
        TextArea textArea = this.tunnelLogTextarea;
        synchronized (textArea) {
            int lines = this.tunnelLogTextarea.getText().split("\n").length;
            if (lines > 30) {
                this.tunnelLogTextarea.deleteText(0, this.tunnelLogTextarea.getText().indexOf("\n"));
                this.tunnelLogTextarea.appendText(message);
            } else {
                this.tunnelLogTextarea.appendText(message);
            }
        }
    }

    private void createLocalPortMap() {
        this.createPortMapBtn.setText("\u5173\u95ed");
        String targetIp = this.portMapTargetIPText.getText();
        String targetPort = this.portMapTargetPortText.getText();
        String localIp = this.portMapIPText.getText();
        String localPort = this.portMapPortText.getText();
        this.tunnelService.createLocalPortMap(localIp, localPort, targetIp, targetPort);
    }

    private void stoplocalPortMap() {
        this.createPortMapBtn.setText("\u5f00\u542f");
        String targetIp = this.portMapTargetIPText.getText();
        String targetPort = this.portMapTargetPortText.getText();
        String localPort = this.portMapPortText.getText();
        this.tunnelService.stoplocalPortMap(localPort, targetIp, targetPort);
    }

    private void stopRemotePortMap() {
        this.createPortMapBtn.setText("\u5f00\u542f");
        this.tunnelService.stopRemotePortMap();
    }

    private void createRemotePortMap() {
        this.createPortMapBtn.setText("\u5173\u95ed");
        String targetIp = this.portMapTargetIPText.getText();
        String targetPort = this.portMapTargetPortText.getText();
        String remoteIp = this.portMapIPText.getText();
        String remotePort = this.portMapPortText.getText();
        this.tunnelService.createRemotePortMap(remoteIp, remotePort, targetIp, targetPort);
    }

    private void createLocalSocks() {
        this.createSocksBtn.setText("\u5173\u95ed");
        HashMap paramMap = new HashMap();
        String socksIP = this.socksIPText.getText();
        String socksPort = this.socksPortText.getText();
        this.tunnelService.createLocalSocksProxy(socksIP, socksPort);
    }

    private void stopLocalSocks() {
        String socksPort = this.socksPortText.getText();
        this.tunnelService.stopLocalSocksProxy(socksPort);
        this.createSocksBtn.setText("\u5f00\u542f");
    }

    private void createRemoteSocks() {
        this.createSocksBtn.setText("\u5173\u95ed");
        String remoteIp = this.socksIPText.getText();
        String remotePort = this.socksPortText.getText();
        this.tunnelService.createRemoteSocks(remoteIp, remotePort);
    }

    private void stopRemoteSocks() {
        this.createSocksBtn.setText("\u5f00\u542f");
        this.tunnelService.stopRemoteSocks();
    }

    private void startReversePortMap(String listenIP, String listenPort) {
        Runnable worker = () -> {
            try {
                Runnable runner = () -> {
                    JSONObject result = null;
                    try {
                        result = this.currentShellService.createReversePortMap(listenPort);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                };
                Thread createWorker = new Thread(runner);
                createWorker.start();
                Thread.sleep(1000L);
                this.currentShellService.listReversePortMap();
                HashMap<String, Object> paramMap = new HashMap<String, Object>();
                paramMap.put("listenIP", listenIP);
                paramMap.put("listenPort", listenPort);
                ReversePortMapWorker reversePortMapWorkerDaemon = new ReversePortMapWorker("daemon", paramMap);
                Thread reversePortMapWorker = new Thread(reversePortMapWorkerDaemon);
                reversePortMapWorker.start();
                this.ReversePortMapWorkerList.add(reversePortMapWorkerDaemon);
                this.reversePortMapThreadList.add(reversePortMapWorker);
                this.workList.add(reversePortMapWorker);
                Platform.runLater(() -> this.tunnelLogTextarea.appendText("[INFO]\u901a\u4fe1\u96a7\u9053\u521b\u5efa\u6210\u529f\u3002\n"));
            } catch (Exception e) {
                Platform.runLater(() -> this.tunnelLogTextarea.appendText("[ERROR]\u901a\u4fe1\u96a7\u9053\u521b\u5efa\u5931\u8d25\uff1a" + e.getMessage()));
            }
        };
        Thread woker = new Thread(worker);
        woker.start();
        this.workList.add(woker);
    }

    private void stopReversePortMap(String listenIP, String listenPort) {
        this.tunnelLogTextarea.appendText("[INFO]\u6b63\u5728\u5173\u95ed\u901a\u4fe1\u96a7\u9053\u2026\u2026\n");
        Runnable worker = () -> {
            try {
                for (ReversePortMapWorker reversePortMapWorker : this.ReversePortMapWorkerList) {
                    reversePortMapWorker.stop();
                }
                for (Thread thread2 : this.reversePortMapThreadList) {
                    thread2.stop();
                }
                this.ReversePortMapWorkerList.clear();
                JSONObject result = this.currentShellService.stopReversePortMap(listenPort);
                if (result.get("status").equals("success")) {
                    Platform.runLater(() -> this.tunnelLogTextarea.appendText("[INFO]\u901a\u4fe1\u96a7\u9053\u5173\u95ed\u6210\u529f\u3002\n"));
                } else {
                    String msg = result.getString("msg");
                    Platform.runLater(() -> this.tunnelLogTextarea.appendText("[ERROR]\u901a\u4fe1\u96a7\u9053\u5173\u95ed\u5931\u8d25\uff1a" + msg + "\n"));
                }
            } catch (Exception e) {
                Platform.runLater(() -> this.tunnelLogTextarea.appendText("[ERROR]\u901a\u4fe1\u96a7\u9053\u5173\u95ed\u5931\u8d25\uff1a" + e.getMessage() + "\n"));
            }
        };
        Thread woker = new Thread(worker);
        woker.start();
        this.workList.add(woker);
    }

    class ProxyTunnelWorker
    implements Runnable {
        private String threadType;
        private Map<String, Object> paramMap;
        private ServerSocket serverSocket;
        private Map<String, List<Thread>> proxyTunnelWorkerListMap = new HashMap<String, List<Thread>>();

        public ProxyTunnelWorker(String threadType, Map<String, Object> paramMap) {
            this.threadType = threadType;
            this.paramMap = paramMap;
        }

        private void log(String type, String log) {
            String logLine = "[" + type + "]" + log + "\n";
            Platform.runLater(() -> TunnelViewController.this.tunnelLogTextarea.appendText(logLine));
        }

        private void shutDown() {
            this.log("INFO", "\u6b63\u5728\u5173\u95ed\u4ee3\u7406\u670d\u52a1");
            for (String socketHash : this.proxyTunnelWorkerListMap.keySet()) {
                List<Thread> workerList = this.proxyTunnelWorkerListMap.get(socketHash);
                for (Thread thread2 : workerList) {
                    thread2.stop();
                }
            }
            if (this.serverSocket != null && !this.serverSocket.isClosed()) {
                try {
                    this.serverSocket.close();
                    this.log("INFO", "\u4ee3\u7406\u670d\u52a1\u5df2\u505c\u6b62");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        /*
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
        public void run() {
            if (this.threadType.equals("daemon")) {
                try {
                    String socksIP = this.paramMap.get("socksIP").toString();
                    String socksPort = this.paramMap.get("socksPort").toString();
                    ServerSocket serverSocket = new ServerSocket(Integer.parseInt(socksPort), 50, InetAddress.getByName(socksIP));
                    serverSocket.setReuseAddress(true);
                    this.serverSocket = serverSocket;
                    this.log("INFO", "\u6b63\u5728\u76d1\u542c\u7aef\u53e3" + socksPort);
                    while (true) {
                        try {
                            while (true) {
                                Socket socket = serverSocket.accept();
                                this.log("INFO", "\u6536\u5230\u5ba2\u6237\u7aef\u8fde\u63a5\u8bf7\u6c42.");
                                this.paramMap.put("socket", socket);
                                String socketHash = Utils.getMD5(socket.getInetAddress() + socket.getPort() + "");
                                this.paramMap.put("socketHash", socketHash);
                                ArrayList<Thread> proxyTunnelWorkList = new ArrayList<Thread>();
                                this.paramMap.put("workerList", proxyTunnelWorkList);
                                ProxyTunnelWorker sessionWorker = new ProxyTunnelWorker("session", this.paramMap);
                                Thread sessionWorkerThread = new Thread(sessionWorker);
                                sessionWorkerThread.start();
                                proxyTunnelWorkList.add(sessionWorkerThread);
                                this.proxyTunnelWorkerListMap.put(socketHash, proxyTunnelWorkList);
                            }
                        } catch (NoSuchAlgorithmException e) {
                            this.log("ERROR", "\u4f1a\u8bdd\u542f\u52a8\u5931\u8d25\uff1a" + e.getMessage());
                            continue;
                        } catch (SocketException e) {
                            this.log("INFO", "\u672c\u5730\u76d1\u542c\u7aef\u53e3\u5df2\u5173\u95ed.");
                            return;
                        }
                        break;
                    }
                } catch (IOException e) {
                    this.log("ERROR", "\u7aef\u53e3\u76d1\u542c\u5931\u8d25\uff1a" + e.getMessage() + e.getClass());
                    return;
                }
            }
            if (this.threadType.equals("session")) {
                Socket socket = (Socket)this.paramMap.get("socket");
                String socketHash = this.paramMap.get("socketHash").toString();
                List proxyTunnelWorkerList = (List)this.paramMap.get("workerList");
                try {
                    socketHash = Utils.getMD5(socket.getInetAddress() + socket.getPort() + "");
                    if (!this.handleSocks(socket, socketHash)) return;
                    this.log("INFO", "\u6b63\u5728\u901a\u4fe1...");
                    this.paramMap.put("idleCount", 0);
                    ProxyTunnelWorker readWorker = new ProxyTunnelWorker("read", this.paramMap);
                    Thread readWorkerThread = new Thread(readWorker);
                    TunnelViewController.this.workList.add(readWorkerThread);
                    readWorkerThread.start();
                    proxyTunnelWorkerList.add(readWorkerThread);
                    ProxyTunnelWorker writeWorker = new ProxyTunnelWorker("write", this.paramMap);
                    Thread writeWorkerThread = new Thread(writeWorker);
                    TunnelViewController.this.workList.add(writeWorkerThread);
                    writeWorkerThread.start();
                    proxyTunnelWorkerList.add(writeWorkerThread);
                    return;
                } catch (Exception e) {
                    try {
                        TunnelViewController.this.currentShellService.closeProxy(socketHash);
                        return;
                    } catch (Exception readWorkerThread) {
                        return;
                    }
                }
            }
            if (this.threadType.equals("read")) {
                Socket socket = (Socket)this.paramMap.get("socket");
                String targetIp = this.paramMap.get("targetIp").toString();
                String targetPort = this.paramMap.get("targetPort").toString();
                String socketHash = this.paramMap.get("socketHash").toString();
                List proxyTunnelWorkList = (List)this.paramMap.get("workerList");
                int idleCount = (Integer)this.paramMap.get("idleCount");
                try {
                    while (true) {
                        if (socket == null) {
                            this.stopSession(proxyTunnelWorkList);
                            return;
                        }
                        try {
                            JSONObject responseObj = TunnelViewController.this.currentShellService.readProxyData(socketHash);
                            if (responseObj.getString("status").equals("success")) {
                                byte[] data = Base64.getDecoder().decode(responseObj.getString("msg"));
                                if (data == null) {
                                    this.stopSession(proxyTunnelWorkList);
                                    return;
                                }
                                if (data.length == 0) {
                                    if (++idleCount > 300) {
                                        Thread.sleep(3000L);
                                        continue;
                                    }
                                    if (idleCount <= 150) continue;
                                    Thread.sleep(1000L);
                                    continue;
                                }
                                idleCount = 0;
                                socket.getOutputStream().write(data);
                                socket.getOutputStream().flush();
                                continue;
                            }
                            this.log("ERROR", "\u6570\u636e\u8bfb\u53d6\u5f02\u5e38:" + responseObj.getString("msg"));
                        } catch (Exception e) {
                            e.printStackTrace();
                            this.log("ERROR", "\u6570\u636e\u8bfb\u53d6\u8bf7\u6c42\u5f02\u5e38:" + e.getMessage());
                            this.stopSession(proxyTunnelWorkList);
                        }
                    }
                } catch (Exception e) {
                    this.stopSession(proxyTunnelWorkList);
                    return;
                }
            }
            if (!this.threadType.equals("write")) return;
            Socket socket = (Socket)this.paramMap.get("socket");
            String targetIp = this.paramMap.get("targetIp").toString();
            String targetPort = this.paramMap.get("targetPort").toString();
            String socketHash = this.paramMap.get("socketHash").toString();
            List proxyTunnelWorkList = (List)this.paramMap.get("workerList");
            while (true) {
                if (socket == null) {
                    this.stopSession(proxyTunnelWorkList);
                    break;
                }
                try {
                    socket.setSoTimeout(10000);
                    byte[] data = new byte[65535];
                    int length = socket.getInputStream().read(data);
                    if (length == -1) {
                        this.stopSession(proxyTunnelWorkList);
                        break;
                    }
                    this.paramMap.put("idleCount", 0);
                    data = Arrays.copyOfRange(data, 0, length);
                    TunnelViewController.this.currentShellService.writeProxyData(data, socketHash);
                    continue;
                } catch (SocketTimeoutException e) {
                    continue;
                } catch (Exception e) {
                    this.log("ERROR", "\u6570\u636e\u5199\u5165\u5f02\u5e38:" + e.getMessage());
                }
                break;
            }
            try {
                TunnelViewController.this.currentShellService.closeProxy(socketHash);
                socket.close();
                this.stopSession(proxyTunnelWorkList);
                return;
            } catch (Exception e) {
                this.log("ERROR", "\u96a7\u9053\u5173\u95ed\u5931\u8d25:" + e.getMessage());
            }
        }

        private void stopSession(List<Thread> proxyTunnelWorkList) {
            Runnable runner = () -> {
                for (Thread thread2 : proxyTunnelWorkList) {
                    thread2.stop();
                }
            };
            new Thread(runner).start();
            this.log("INFO", "\u4f1a\u8bdd\u5173\u95ed\u6210\u529f\u3002");
        }

        private boolean handleSocks(Socket socket, String socketHash) throws Exception {
            int ver = socket.getInputStream().read();
            if (ver == 5) {
                return this.parseSocks5(socket, socketHash);
            }
            if (ver == 4) {
                return this.parseSocks4(socket, socketHash);
            }
            return false;
        }

        private boolean parseSocks5(Socket socket, String socketHash) throws Exception {
            int atyp;
            int rsv;
            int cmd;
            DataInputStream ins = new DataInputStream(socket.getInputStream());
            DataOutputStream os = new DataOutputStream(socket.getOutputStream());
            int nmethods = ins.read();
            for (int i = 0; i < nmethods; ++i) {
                int n = ins.read();
            }
            os.write(new byte[]{5, 0});
            int version2 = ins.read();
            if (version2 == 2) {
                version2 = ins.read();
                cmd = ins.read();
                rsv = ins.read();
                atyp = ins.read();
            } else {
                cmd = ins.read();
                rsv = ins.read();
                atyp = ins.read();
            }
            byte[] targetPort = new byte[2];
            String host = "";
            if (atyp == 1) {
                byte[] target = new byte[4];
                ins.readFully(target);
                ins.readFully(targetPort);
                String[] tempArray = new String[4];
                for (int i = 0; i < target.length; ++i) {
                    int temp = target[i] & 0xFF;
                    tempArray[i] = temp + "";
                }
                for (String temp : tempArray) {
                    host = host + temp + ".";
                }
                host = host.substring(0, host.length() - 1);
            } else if (atyp == 3) {
                int targetLen = ins.read();
                byte[] target = new byte[targetLen];
                ins.readFully(target);
                ins.readFully(targetPort);
                host = new String(target);
            } else if (atyp == 4) {
                byte[] target = new byte[16];
                ins.readFully(target);
                ins.readFully(targetPort);
                host = new String(target);
            }
            int port = (targetPort[0] & 0xFF) * 256 + (targetPort[1] & 0xFF);
            if (cmd == 2 || cmd == 3) {
                throw new Exception("not implemented");
            }
            if (cmd == 1) {
                JSONObject responseObj;
                host = InetAddress.getByName(host).getHostAddress();
                this.paramMap.put("targetIp", host);
                this.paramMap.put("targetPort", port);
                if (TunnelViewController.this.effectShellEntity.getString("type").equals("php")) {
                    responseObj = TunnelViewController.this.currentShellService.openProxyAsyc(host, port + "", socketHash);
                    Thread.sleep(2000L);
                } else {
                    responseObj = TunnelViewController.this.currentShellService.openProxy(host, port + "", socketHash);
                }
                if (responseObj.getString("status").equals("success")) {
                    os.write(CipherUtils.mergeByteArray({5, 0, 0, 1}, InetAddress.getByName(host).getAddress(), targetPort));
                    this.log("INFO", "\u96a7\u9053\u5efa\u7acb\u6210\u529f\uff0c\u8bf7\u6c42\u8fdc\u7a0b\u5730\u5740" + host + ":" + port);
                    return true;
                }
                os.write(CipherUtils.mergeByteArray({5, 5, 0, 1}, InetAddress.getByName(host).getAddress(), targetPort));
                throw new Exception(String.format("[%s:%d] Remote failed", host, port));
            }
            throw new Exception("Socks5 - Unknown CMD");
        }

        private boolean parseSocks4(Socket socket, String socketHash) {
            return false;
        }
    }

    class ReversePortMapWorker
    implements Runnable {
        private String threadType;
        private Map<String, Object> paramMap;
        private Map<String, Map<String, Object>> socketMetaList = new HashMap<String, Map<String, Object>>();

        public ReversePortMapWorker(String threadType, Map<String, Object> paramMap) {
            this.threadType = threadType;
            this.paramMap = paramMap;
        }

        public void stop() {
            for (String key : this.socketMetaList.keySet()) {
                Socket socket = (Socket)this.socketMetaList.get(key).get("socket");
                try {
                    socket.close();
                } catch (Exception exception) {}
            }
            this.socketMetaList = null;
        }

        @Override
        public void run() {
            if (this.threadType.equals("daemon")) {
                String listenIP = this.paramMap.get("listenIP").toString();
                int listenPort = Integer.parseInt(this.paramMap.get("listenPort").toString());
                try {
                    while (true) {
                        JSONObject result = TunnelViewController.this.currentShellService.listReversePortMap();
                        JSONArray socketArr = new JSONArray(result.getString("msg"));
                        for (int i = 0; i < socketArr.length(); ++i) {
                            JSONObject socketObj = socketArr.getJSONObject(i);
                            String socketHash = socketObj.getString("socketHash");
                            if (!socketHash.startsWith("reverseportmap_socket") || this.socketMetaList.containsKey(socketHash)) continue;
                            HashMap<String, Object> socketMeta = new HashMap<String, Object>();
                            socketMeta.put("status", "ready");
                            Socket socket = new Socket();
                            socket.connect(new InetSocketAddress(listenIP, listenPort), 5000);
                            socket.setSoTimeout(5000);
                            socketMeta.put("status", "connected");
                            socketMeta.put("socket", socket);
                            socketMeta.put("socketHash", socketHash);
                            this.socketMetaList.put(socketHash, socketMeta);
                            HashMap<String, Object> paramMap = new HashMap<String, Object>();
                            paramMap.put("socketMeta", socketMeta);
                            ReversePortMapWorker reversePortMapWorkerReader = new ReversePortMapWorker("read", paramMap);
                            ReversePortMapWorker reversePortMapWorkerWriter = new ReversePortMapWorker("write", paramMap);
                            TunnelViewController.this.ReversePortMapWorkerList.add(reversePortMapWorkerReader);
                            TunnelViewController.this.ReversePortMapWorkerList.add(reversePortMapWorkerWriter);
                            Thread reader = new Thread(reversePortMapWorkerReader);
                            Thread writer = new Thread(reversePortMapWorkerWriter);
                            TunnelViewController.this.reversePortMapThreadList.add(reader);
                            TunnelViewController.this.reversePortMapThreadList.add(writer);
                            TunnelViewController.this.workList.add(reader);
                            TunnelViewController.this.workList.add(writer);
                            reader.start();
                            writer.start();
                        }
                        Thread.sleep(3000L);
                    }
                } catch (Exception e) {}
            } else if (this.threadType.equals("read")) {
                Map socketMeta = (Map)this.paramMap.get("socketMeta");
                String socketHash = socketMeta.get("socketHash").toString();
                Socket socket = (Socket)socketMeta.get("socket");
                try {
                    Object msg2;
                    while (true) {
                        Thread.sleep(100L);
                        JSONObject responseObj = TunnelViewController.this.currentShellService.readReversePortMapData(socketHash);
                        if (!responseObj.getString("status").equals("success")) break;
                        msg2 = responseObj.getString("msg");
                        byte[] data = Base64.getDecoder().decode((String)msg2);
                        socket.getOutputStream().write(data);
                        socket.getOutputStream().flush();
                    }
                    try {
                        msg2 = TunnelViewController.this.currentShellService.closeReversePortMap(socketHash);
                    } catch (Exception msg2) {
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    try {
                        JSONObject msg2 = TunnelViewController.this.currentShellService.closeReversePortMap(socketHash);
                    } catch (Exception msg2) {}
                }
            } else if (this.threadType.equals("write")) {
                Map socketMeta = (Map)this.paramMap.get("socketMeta");
                String socketHash = socketMeta.get("socketHash").toString();
                Socket socket = (Socket)socketMeta.get("socket");
                while (true) {
                    try {
                        block17: while (true) {
                            byte[] buf = new byte[20480];
                            int bytesRead = socket.getInputStream().read(buf);
                            while (true) {
                                if (bytesRead <= 0) continue block17;
                                TunnelViewController.this.currentShellService.writeReversePortMapData(Arrays.copyOfRange(buf, 0, bytesRead), socketHash);
                                bytesRead = socket.getInputStream().read(buf);
                            }
                            break;
                        }
                    } catch (SocketTimeoutException e) {
                        continue;
                    } catch (Exception e) {
                        e.printStackTrace();
                        try {
                            JSONObject jSONObject = TunnelViewController.this.currentShellService.closeReversePortMap(socketHash);
                        } catch (Exception exception) {}
                    }
                    break;
                }
            }
        }

        public void close(String listenIP, String listenPort) {
        }
    }
}

