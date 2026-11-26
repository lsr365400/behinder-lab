/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  netscape.javascript.JSObject
 */
package net.rebeyond.behinder.ui.controller;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Accordion;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.dao.PluginDao;
import net.rebeyond.behinder.dao.ShellManager;
import net.rebeyond.behinder.entity.AlreadyExistException;
import net.rebeyond.behinder.entity.Host;
import net.rebeyond.behinder.entity.Plugin;
import net.rebeyond.behinder.entity.Service;
import net.rebeyond.behinder.service.PluginService;
import net.rebeyond.behinder.service.PluginTask;
import net.rebeyond.behinder.service.Task;
import net.rebeyond.behinder.service.callback.IPluginCallBack;
import net.rebeyond.behinder.utils.Utils;
import net.rebeyond.behinder.utils.ZipUtil;
import netscape.javascript.JSObject;
import org.json.JSONObject;

public class PluginViewController {
    private ShellManager shellManager;
    @FXML
    private WebView pluginWebView;
    @FXML
    private Hyperlink installLocalBtn;
    @FXML
    private Hyperlink installNetBtn;
    @FXML
    private Accordion pluginFlowPane;
    @FXML
    private GridPane pluginDetailGridPane;
    @FXML
    private Label pluginNameLabel;
    @FXML
    private Label pluginAuthorLabel;
    @FXML
    private Label pluginLinkLabel;
    @FXML
    private Label pluginCommentLabel;
    @FXML
    private ImageView qrcodeImageView;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private Map<String, String> basicInfoMap;
    private IShellService currentShellService;
    private PluginService pluginService;
    private List<Thread> workList;
    private List<Task> taskList;
    private Label statusLabel;
    private String PluginBasePath;
    private String currentPluginName;
    private PluginDao pluginDao = new PluginDao();
    private String currentHost;
    private String currentPort;

    public void init(IShellService shellService, PluginService pluginService, List<Thread> workList, List<Task> taskList, Label statusLabel, ShellManager shellManager, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.basicInfoMap = basicInfoMap;
        this.pluginService = pluginService;
        this.shellEntity = shellService.getShellEntity();
        this.effectShellEntity = shellService.getEffectShellEntity();
        this.workList = workList;
        this.taskList = taskList;
        this.statusLabel = statusLabel;
        this.shellManager = shellManager;
        this.initPluginView();
    }

    private void initPluginView() {
        this.initPluginInstall();
        WebEngine webEngine = this.pluginWebView.getEngine();
        webEngine.documentProperty().addListener((observable2, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }
            JSObject win = (JSObject)webEngine.executeScript("window");
            win.setMember("PluginTools", (Object)new PluginHelper());
            if (this.currentHost != null && !this.currentHost.equals("")) {
                webEngine.executeScript(String.format("$('#host').val('%s');", this.currentHost));
                win.call("onSetHost", new Object[]{this.currentHost});
            }
            if (this.currentPort != null && !this.currentPort.equals("")) {
                webEngine.executeScript(String.format("$('#port').val('%s');", this.currentPort));
                win.call("onSetPort", new Object[]{this.currentPort});
            }
        });
        try {
            this.PluginBasePath = Utils.getSelfPath("UTF-8") + "/Plugins/";
            this.loadPlugins();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.pluginDetailGridPane.setOpacity(0.0);
    }

    private void loadPluginPage(Plugin plugin) {
        String entryFilePath = this.expandPluginPath(plugin.getName(), plugin.getEntryFile());
        entryFilePath = new File(entryFilePath).toURI().toString();
        this.pluginWebView.getEngine().load(entryFilePath);
        this.pluginDetailGridPane.setOpacity(1.0);
        this.statusLabel.setText("\u63d2\u4ef6\u52a0\u8f7d\u5b8c\u6210\u3002");
    }

    private void loadPluginMetaInfo(Plugin plugin) {
        this.pluginNameLabel.setText(String.format(this.pluginNameLabel.getText(), plugin.getName(), plugin.getVersion()));
        this.pluginAuthorLabel.setText(String.format(this.pluginAuthorLabel.getText(), plugin.getAuthor()));
        this.pluginLinkLabel.setText(String.format(this.pluginLinkLabel.getText(), plugin.getLink()));
        this.pluginCommentLabel.setText(String.format(this.pluginCommentLabel.getText(), plugin.getComment()));
        try {
            String qrcodeFilePath = this.expandPluginPath(plugin.getName(), plugin.getQrcode());
            qrcodeFilePath = new File(qrcodeFilePath).toURI().toString();
            this.qrcodeImageView.setImage(new Image(qrcodeFilePath));
        } catch (Exception e) {
            this.statusLabel.setText("\u63d2\u4ef6\u5f00\u53d1\u8005\u8d5e\u8d4f\u4e8c\u7ef4\u7801\u52a0\u8f7d\u5931\u8d25");
            e.printStackTrace();
        }
    }

    private void loadPlugins() throws Exception {
        String scriptType = this.effectShellEntity.getString("type");
        List<Plugin> pluginList = this.pluginDao.findPluginByScriptType(scriptType);
        for (Plugin plugin : pluginList) {
            this.addPluginBox(plugin);
        }
    }

    public void loadPluginFromHost(Plugin plugin, Host host) {
        this.currentHost = host.getIp();
        int type = plugin.getType();
        ((TitledPane)this.pluginFlowPane.getPanes().get(type)).setExpanded(true);
        this.loadPlugin(plugin);
    }

    public void loadPluginFromService(Plugin plugin, Service service) {
        this.currentPort = service.getPort() + "";
        int type = plugin.getType();
        ((TitledPane)this.pluginFlowPane.getPanes().get(type)).setExpanded(true);
        this.loadPlugin(plugin);
    }

    private boolean checkPluginExist(JSONObject pluginObj) throws Exception {
        String pluginName = pluginObj.getString("name");
        String scriptType = pluginObj.getString("scriptType");
        return this.shellManager.findPluginByName(scriptType, pluginName) != null;
    }

    private void loadPlugin(Plugin plugin) {
        this.statusLabel.setText("\u6b63\u5728\u52a0\u8f7d\u63d2\u4ef6\u2026\u2026");
        this.loadPluginPage(plugin);
        this.loadPluginMetaInfo(plugin);
    }

    private String expandPluginPath(String pluginName, String shortPath) {
        this.currentPluginName = pluginName;
        String finalPath = "";
        try {
            String fullPath = String.format(this.PluginBasePath + "%s/%s", pluginName, shortPath);
            finalPath = new File(fullPath).getCanonicalFile().getAbsolutePath();
        } catch (Exception exception) {
            // empty catch block
        }
        return finalPath;
    }

    private void addPluginBox(Plugin plugin) throws Exception {
        String pluginName = plugin.getName();
        String pluginCommnet = plugin.getComment();
        String entryFilePath = this.expandPluginPath(pluginName, plugin.getEntryFile());
        String iconFilePath = this.expandPluginPath(pluginName, plugin.getIcon());
        iconFilePath = new File(iconFilePath).toURI().toString();
        int type = plugin.getType();
        FlowPane flowPane = (FlowPane)((AnchorPane)((TitledPane)this.pluginFlowPane.getPanes().get(type)).getContent()).getChildren().get(0);
        flowPane.setHgap(20.0);
        flowPane.setVgap(10.0);
        VBox box = new VBox();
        ImageView pluginIcon = new ImageView(new Image(iconFilePath));
        pluginIcon.setFitHeight(30.0);
        pluginIcon.setPreserveRatio(true);
        Label pluginLabel = new Label(pluginName);
        box.getChildren().add(pluginIcon);
        box.getChildren().add(pluginLabel);
        box.setPadding(new Insets(5.0));
        box.setAlignment(Pos.CENTER);
        box.setSpacing(10.0);
        Tooltip tip = new Tooltip();
        tip.setText(pluginCommnet);
        Tooltip.install(box, tip);
        box.setOnMouseClicked(e -> {
            try {
                if (pluginLabel.getText().indexOf("HTTP") >= 0) {
                    this.pluginWebView.getEngine().load("file://D:\\\u5de5\u4f5c\u533a\\workspace\\IdeaProjects\\Behinder\\Plugins\\HTTP\u52a9\u624b\\index.htm");
                } else if (pluginLabel.getText().indexOf("SSH") >= 0) {
                    this.pluginWebView.getEngine().load("file://D:\\\u5de5\u4f5c\u533a\\workspace\\IdeaProjects\\Behinder\\Plugins\\SSH\u52a9\u624b\\index.htm");
                } else if (pluginLabel.getText().indexOf("\u7aef\u53e3") >= 0) {
                    this.pluginWebView.getEngine().load("file://D:\\\u5de5\u4f5c\u533a\\workspace\\IdeaProjects\\Behinder\\Plugins\\\u7aef\u53e3\u626b\u63cf\\Scan.htm");
                }
                this.loadPlugin(plugin);
            } catch (Exception exception) {
                // empty catch block
            }
        });
        box.hoverProperty().addListener((observable2, oldValue, newValue) -> {
            if (newValue.booleanValue()) {
                box.setStyle("-fx-background-color:green");
            } else {
                box.setStyle("-fx-background-color:transparent");
            }
        });
        flowPane.getChildren().add(box);
        ((TitledPane)this.pluginFlowPane.getPanes().get(type)).setExpanded(true);
    }

    private void initPluginInstall() {
        this.installLocalBtn.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("\u8bf7\u9009\u62e9\u9700\u8981\u5b89\u88c5\u7684\u63d2\u4ef6\u5305");
            fileChooser.getExtensionFilters().addAll((FileChooser.ExtensionFilter[])new FileChooser.ExtensionFilter[]{new FileChooser.ExtensionFilter("All ZIP Files", "*.zip")});
            File pluginFile = fileChooser.showOpenDialog(this.pluginFlowPane.getScene().getWindow());
            if (pluginFile == null) {
                return;
            }
            try {
                Plugin plugin = this.parsePluginZip(pluginFile.getAbsolutePath());
                try {
                    this.pluginDao.addEntity(plugin);
                    this.addPluginBox(plugin);
                } catch (AlreadyExistException alreadyExistException) {
                    Utils.showErrorMessage("\u9519\u8bef", "\u5b89\u88c5\u5931\u8d25\uff0c\u63d2\u4ef6\u5df2\u5b58\u5728");
                    return;
                }
                this.statusLabel.setText("\u63d2\u4ef6\u5b89\u88c5\u6210\u529f\u3002");
            } catch (Exception e) {
                e.printStackTrace();
                this.statusLabel.setText("\u63d2\u4ef6\u5b89\u88c5\u5931\u8d25:" + e.getMessage());
            }
        });
        this.installNetBtn.setOnAction(event -> this.pluginWebView.getEngine().load("https://www.rebeyond.net/Behinder/plugins.html"));
    }

    private Plugin parsePluginZip(String zipFilePath) throws Exception {
        ZipEntry ze;
        String pluginRootPath = Utils.getSelfPath() + "/Plugins";
        String pluginName = "";
        ZipFile zf = new ZipFile(zipFilePath);
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(zipFilePath));
        ZipInputStream zin = new ZipInputStream(in);
        while ((ze = zin.getNextEntry()) != null) {
            if (!ze.getName().equals("plugin.config")) continue;
            BufferedReader br = new BufferedReader(new InputStreamReader(zf.getInputStream(ze)));
            Properties pluginConfig = new Properties();
            pluginConfig.load(br);
            pluginName = pluginConfig.getProperty("name");
            br.close();
        }
        zin.closeEntry();
        String pluginPath = pluginRootPath + "/" + pluginName;
        ZipUtil.unZipFiles(zipFilePath, pluginPath);
        FileInputStream fis = new FileInputStream(pluginPath + "/plugin.config");
        Properties pluginConfig = new Properties();
        pluginConfig.load(fis);
        Plugin plugin = new Plugin();
        plugin.setName(pluginName);
        plugin.setVersion(pluginConfig.getProperty("version", "v1.0"));
        plugin.setEntryFile(pluginConfig.getProperty("entry", "index.htm"));
        plugin.setIcon(pluginConfig.getProperty("icon", "/Users/rebeyond/host.png"));
        plugin.setScriptType(pluginConfig.getProperty("scriptType"));
        plugin.setType(Integer.parseInt(pluginConfig.getProperty("type")));
        plugin.setAuthor(pluginConfig.getProperty("author"));
        plugin.setLink(pluginConfig.getProperty("link"));
        plugin.setQrcode(pluginConfig.getProperty("qrcode"));
        plugin.setComment(pluginConfig.getProperty("comment"));
        return plugin;
    }

    public class PluginHelper {
        private JSObject pluginWindow;

        public PluginHelper() {
            this.pluginWindow = (JSObject)PluginViewController.this.pluginWebView.getEngine().executeScript("window");
        }

        public JSONObject uploadFile(String remotePath, String localPath) {
            String fullLocalPath = PluginViewController.this.expandPluginPath(PluginViewController.this.currentPluginName, "file" + File.separator + localPath);
            JSONObject responseObj = null;
            try {
                byte[] content = Utils.getFileData(fullLocalPath);
                responseObj = PluginViewController.this.currentShellService.uploadFile(remotePath, content, true);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return responseObj;
        }

        public JSONObject loadJar(String remotePath) {
            JSONObject responseObj = null;
            try {
                responseObj = PluginViewController.this.currentShellService.loadJar(remotePath);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return responseObj;
        }

        public String getCurrentDecryptClsBytes() throws Exception {
            return Base64.getEncoder().encodeToString(PluginViewController.this.currentShellService.getCryptor().getDecodeClsBytes());
        }

        public void sendTask(String paramStr) throws Exception {
            String pluginName = PluginViewController.this.currentPluginName;
            PluginTask pluginTask = new PluginTask(pluginName, new JSONObject(paramStr));
            IPluginCallBack callBack = new IPluginCallBack(){

                @Override
                public void onSuccess(String status, String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText(message);
                        PluginHelper.this.pluginWindow.call("onResult", new Object[]{Base64.getEncoder().encodeToString(URLEncoder.encode(message).getBytes())});
                    });
                }

                @Override
                public void onFail(String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText("\u63d2\u4ef6\u8fd0\u884c\u5931\u8d25:" + message);
                        PluginHelper.this.pluginWindow.call("onResult", new Object[]{Base64.getEncoder().encodeToString(URLEncoder.encode(message).getBytes())});
                    });
                }
            };
            PluginViewController.this.pluginService.sendTask(pluginName, paramStr, callBack);
            PluginViewController.this.taskList.add(pluginTask);
        }

        public String execTask(String paramStr) throws Exception {
            String pluginName = PluginViewController.this.currentPluginName;
            PluginViewController.this.statusLabel.setText("\u6b63\u5728\u6267\u884c\u63d2\u4ef6\uff1a" + pluginName + "...");
            JSONObject resObj = PluginViewController.this.pluginService.execTask(pluginName, paramStr);
            String status = resObj.getString("status");
            String msg = resObj.getString("msg");
            if (status.equals("success")) {
                PluginViewController.this.statusLabel.setText("\u63d2\u4ef6\u6267\u884c\u6210\u529f\u3002");
                JSONObject taskResultObj = Utils.DecodeJsonObj(new JSONObject(msg));
                return taskResultObj.getString("result");
            }
            PluginViewController.this.statusLabel.setText("\u63d2\u4ef6\u8fd0\u884c\u5931\u8d25:" + msg);
            return null;
        }

        public boolean checkClassExist(String className) throws Exception {
            return PluginViewController.this.currentShellService.checkClassExist(className);
        }

        public void sendHTTP(String host, String port, String body) throws Exception {
            PluginViewController.this.statusLabel.setText(String.format("\u6b63\u5728\u53d1\u9001\u8bf7\u6c42\u81f3%s:%s...", host, port));
            IPluginCallBack callBack = new IPluginCallBack(){

                @Override
                public void onSuccess(String status, String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText(message);
                        try {
                            PluginViewController.this.statusLabel.setText("\u8bf7\u6c42\u5df2\u5b8c\u6210\u3002");
                            PluginHelper.this.pluginWindow.call("onResult", new Object[]{message});
                        } catch (Exception e) {
                            PluginViewController.this.statusLabel.setText("\u7ed3\u679c\u5237\u65b0\u6210\u529f\uff0c\u4f46\u662f\u63d2\u4ef6\u89e3\u6790\u7ed3\u679c\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u63d2\u4ef6:" + e.getMessage());
                        }
                    });
                }

                @Override
                public void onFail(String message) {
                    Platform.runLater(() -> PluginViewController.this.statusLabel.setText("\u63d2\u4ef6\u8fd0\u884c\u5931\u8d25:" + message));
                }
            };
            Thread runner = new Thread(() -> {
                try {
                    JSONObject resObj = PluginViewController.this.currentShellService.doProxy("TCP", host + ":" + port, Base64.getEncoder().encodeToString(body.replace("\n", "\r\n").getBytes()));
                    String status = resObj.getString("status");
                    String msg = resObj.getString("msg");
                    if (status.equals("success")) {
                        callBack.onSuccess(status, msg);
                    } else {
                        callBack.onFail(msg);
                    }
                } catch (Exception e) {
                    Platform.runLater(() -> PluginViewController.this.statusLabel.setText("\u8bf7\u6c42\u5931\u8d25:" + e.getMessage()));
                    e.printStackTrace();
                }
            });
            runner.start();
            PluginViewController.this.workList.add(runner);
        }

        public void sendHTTPS(String host, String port, String body) throws Exception {
            PluginViewController.this.statusLabel.setText(String.format("\u6b63\u5728\u53d1\u9001\u8bf7\u6c42\u81f3%s:%s...", host, port));
            IPluginCallBack callBack = new IPluginCallBack(){

                @Override
                public void onSuccess(String status, String message) {
                    Platform.runLater(() -> {
                        PluginViewController.this.statusLabel.setText(message);
                        try {
                            PluginViewController.this.statusLabel.setText("\u8bf7\u6c42\u5df2\u5b8c\u6210\u3002");
                            PluginHelper.this.pluginWindow.call("onResult", new Object[]{message});
                        } catch (Exception e) {
                            PluginViewController.this.statusLabel.setText("\u7ed3\u679c\u5237\u65b0\u6210\u529f\uff0c\u4f46\u662f\u63d2\u4ef6\u89e3\u6790\u7ed3\u679c\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u63d2\u4ef6:" + e.getMessage());
                        }
                    });
                }

                @Override
                public void onFail(String message) {
                    Platform.runLater(() -> PluginViewController.this.statusLabel.setText("\u63d2\u4ef6\u8fd0\u884c\u5931\u8d25:" + message));
                }
            };
            Thread runner = new Thread(() -> {
                try {
                    JSONObject resObj = PluginViewController.this.currentShellService.doProxy("SSL", host + ":" + port, Base64.getEncoder().encodeToString(body.replace("\n", "\r\n").getBytes()));
                    String status = resObj.getString("status");
                    String msg = resObj.getString("msg");
                    if (status.equals("success")) {
                        callBack.onSuccess(status, msg);
                    } else {
                        callBack.onFail(msg);
                    }
                } catch (Exception e) {
                    Platform.runLater(() -> PluginViewController.this.statusLabel.setText("\u8bf7\u6c42\u5931\u8d25:" + e.getMessage()));
                    e.printStackTrace();
                }
            });
            runner.start();
            PluginViewController.this.workList.add(runner);
        }

        public String getTaskResultSync() throws Exception {
            String pluginName = PluginViewController.this.currentPluginName;
            JSONObject responseObj = PluginViewController.this.pluginService.getTaskResultSync(pluginName);
            return responseObj.toString();
        }

        public void getTaskResult() {
            String pluginName = PluginViewController.this.currentPluginName;
            IPluginCallBack callBack = new IPluginCallBack(){

                @Override
                public void onSuccess(String status, String message) {
                    JSONObject msgObj = new JSONObject(message);
                    try {
                        String pluginResult = new String(Base64.getDecoder().decode(msgObj.getString("result")), "UTF-8");
                        String pluginRunning = new String(Base64.getDecoder().decode(msgObj.getString("running")), "UTF-8");
                        Platform.runLater(() -> {
                            if (status.equals("success")) {
                                PluginViewController.this.statusLabel.setText("\u7ed3\u679c\u5237\u65b0\u6210\u529f");
                                try {
                                    PluginHelper.this.pluginWindow.call("onResult", new Object[]{status, pluginResult, pluginRunning});
                                } catch (Exception e) {
                                    PluginViewController.this.statusLabel.setText("\u7ed3\u679c\u5237\u65b0\u6210\u529f\uff0c\u4f46\u662f\u63d2\u4ef6\u89e3\u6790\u7ed3\u679c\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u63d2\u4ef6:" + e.getMessage());
                                }
                            } else {
                                PluginViewController.this.statusLabel.setText("\u7ed3\u679c\u5237\u65b0\u5931\u8d25");
                            }
                        });
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFail(String message) {
                    Platform.runLater(() -> PluginViewController.this.statusLabel.setText("\u63d2\u4ef6\u8fd0\u884c\u5931\u8d25:" + message));
                }
            };
            PluginViewController.this.pluginService.getTaskResult(pluginName, callBack);
        }
    }
}

