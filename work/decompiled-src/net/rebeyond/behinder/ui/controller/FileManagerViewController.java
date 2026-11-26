/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  netscape.javascript.JSObject
 */
package net.rebeyond.behinder.ui.controller;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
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
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.dao.ShellManager;
import net.rebeyond.behinder.service.FileService;
import net.rebeyond.behinder.service.callback.ICallBack;
import net.rebeyond.behinder.utils.Utils;
import netscape.javascript.JSObject;
import org.json.JSONArray;
import org.json.JSONObject;

public class FileManagerViewController {
    private ShellManager shellManager;
    @FXML
    private TreeView dirTree;
    @FXML
    private ComboBox currentPathCombo;
    @FXML
    private TableView fileListTableView;
    @FXML
    private TableColumn fileNameCol;
    @FXML
    private TableColumn filePermCol;
    @FXML
    private StackPane fileManagerStackPane;
    @FXML
    private StackPane fileContentStackPane;
    @FXML
    private GridPane fileListGridPane;
    @FXML
    private GridPane fileContentGridPane;
    @FXML
    private GridPane fileContentCodeGridPane;
    @FXML
    private GridPane fileContentImageGridPane;
    @FXML
    private TextField filePathText;
    @FXML
    private Button openPathBtn;
    @FXML
    private ComboBox charsetCombo;
    @FXML
    private TextArea fileContentTextArea;
    @FXML
    private HBox fileContentImageViewContainer;
    @FXML
    private WebView fileContentWebview;
    @FXML
    private ImageView fileContentImageView;
    @FXML
    private Button saveFileContentBtn;
    @FXML
    private Button cancelFileContentBtn;
    @FXML
    private Button saveFileImageContentBtn;
    @FXML
    private Button cancelFileImageContentBtn;
    private IShellService currentShellService;
    private FileService fileService;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private List<Thread> workList;
    Map<String, String> basicInfoMap;
    private Label statusLabel;
    private JSObject editor;
    private int listStage;

    public void init(IShellService shellService, List<Thread> workList, Label statusLabel, Map<String, String> basicInfoMap) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.effectShellEntity = shellService.getEffectShellEntity();
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.basicInfoMap = basicInfoMap;
        try {
            this.initFileManagerView();
        } catch (Exception exception) {
            // empty catch block
        }
        this.fileService = new FileService(this.currentShellService, this.shellEntity, workList);
    }

    private void initFileManagerView() throws Exception {
        this.initFileListTableColumns();
        this.initDirTree();
        this.initCurrentPathCombo();
        this.initCharsetCombo();
        this.loadContextMenu();
        this.initFileContentWebview();
        this.cancelFileContentBtn.setOnAction(event -> this.switchPane("list"));
        this.cancelFileImageContentBtn.setOnAction(event -> this.switchPane("list"));
        this.saveFileContentBtn.setOnAction(event -> {
            String filePath = this.filePathText.getText();
            try {
                this.saveFileContent(filePath);
            } catch (UnsupportedEncodingException unsupportedEncodingException) {
                // empty catch block
            }
        });
        this.openPathBtn.setOnAction(event -> this.expandByPath(this.currentPathCombo.getValue().toString()));
        this.switchPane("list");
    }

    private void initDirTree() throws Exception {
        String driveList = this.basicInfoMap.get("driveList");
        TreeItem<String> rootItem = new TreeItem<String>("\u6587\u4ef6\u7cfb\u7edf", new ImageView());
        rootItem.getGraphic().setUserData("base");
        Image icon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/drive.png")));
        for (String drive : driveList.split(";")) {
            TreeItem<String> driveItem = new TreeItem<String>(drive, new ImageView(icon));
            driveItem.getGraphic().setUserData("root");
            driveItem.setValue(drive);
            rootItem.getChildren().add(driveItem);
            this.dirTree.setRoot(rootItem);
        }
        this.dirTree.getSelectionModel().selectedItemProperty().addListener(new ChangeListener(){

            public void changed(ObservableValue observable2, Object oldValue, Object newValue) {
                TreeItem currentTreeItem = (TreeItem)newValue;
                if (currentTreeItem != null) {
                    String pathString = FileManagerViewController.this.getFullPath(currentTreeItem);
                    FileManagerViewController.this.expandByPath(pathString);
                }
            }
        });
    }

    private void initCharsetCombo() {
        this.charsetCombo.setItems(FXCollections.observableArrayList("\u81ea\u52a8", "GBK", "UTF-8"));
        this.charsetCombo.getSelectionModel().select(0);
        this.charsetCombo.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            String filePath = this.filePathText.getText();
            String charset = newValue.toString().equals("\u81ea\u52a8") ? null : this.charsetCombo.getValue().toString();
            this.showFile(filePath, charset);
        });
    }

    private void initCurrentPathCombo() {
        this.currentPathCombo.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if (this.currentPathCombo.isFocused()) {
                String newPath = newValue.toString();
                if (!newPath.endsWith("/")) {
                    newPath = newPath + "/";
                }
                this.currentPathCombo.setValue(newPath);
                if (newPath.indexOf(":") == 1) {
                    String driveName = newPath.substring(0, 1);
                    newPath = newPath.replaceFirst(driveName, driveName.toUpperCase());
                }
                this.expandByPath(newPath);
            }
        });
        String currentPath = this.basicInfoMap.get("currentPath");
        ObservableList<String> pathList = FXCollections.observableArrayList(currentPath);
        this.currentPathCombo.setItems(pathList);
        this.currentPathCombo.getSelectionModel().select(0);
    }

    private void uploadFile() throws Exception {
        String currentPath = this.currentPathCombo.getValue().toString();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("\u8bf7\u9009\u62e9\u9700\u8981\u4e0a\u4f20\u7684\u6587\u4ef6");
        File selectdFile = fileChooser.showOpenDialog(this.fileListGridPane.getScene().getWindow());
        if (selectdFile == null) {
            return;
        }
        String fileName = selectdFile.getName();
        Runnable runner = () -> {
            try {
                final String remotePath = currentPath + fileName;
                Platform.runLater(() -> this.statusLabel.setText("\u6b63\u5728\u4e0a\u4f20" + remotePath + "\u2026\u2026"));
                ICallBack uploadCallBack = new ICallBack(){

                    @Override
                    public void onSuccess(String status, String message) {
                        Platform.runLater(() -> FileManagerViewController.this.statusLabel.setText(String.format("(%s)\u6b63\u5728\u4e0a\u4f20%s\u2026\u2026", message, remotePath)));
                    }

                    @Override
                    public void onFail(String message) {
                    }
                };
                this.fileService.uploadFile(selectdFile.getAbsolutePath(), remotePath, uploadCallBack);
                Platform.runLater(() -> {
                    this.expandByPath(currentPath);
                    boolean isAsp = this.effectShellEntity.getString("type").equals("asp");
                    this.statusLabel.setText(remotePath + (isAsp ? "\u4e0a\u4f20\u5b8c\u6210" : "\u4e0a\u4f20\u5b8c\u6210\uff0c\u54c8\u5e0c\u6821\u9a8c\u901a\u8fc7"));
                });
            } catch (Exception e) {
                Platform.runLater(() -> this.statusLabel.setText("\u4e0a\u4f20\u5931\u8d25:" + e.getMessage()));
                e.printStackTrace();
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private void rename(String oldFileName, String newFileName) {
        String currentDir = this.currentPathCombo.getValue().toString();
        String oldFullName = currentDir + oldFileName;
        String newFullName = currentDir + newFileName;
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.renameFile(oldFullName, newFullName);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("fail")) {
                        this.statusLabel.setText(msg);
                        return;
                    }
                    this.statusLabel.setText(msg);
                    this.expandByPath(this.currentPathCombo.getValue().toString());
                });
            } catch (Exception e) {
                this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25:" + e.getMessage());
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private void saveFileContent(String pathString) throws UnsupportedEncodingException {
        String charset = null;
        if (this.charsetCombo.getSelectionModel().getSelectedIndex() > 0) {
            charset = this.charsetCombo.getValue().toString();
        }
        String fileContentText = this.editor.call("getValue", new Object[0]).toString();
        byte[] fileContent = charset == null ? fileContentText.getBytes() : fileContentText.getBytes(charset);
        this.statusLabel.setText("\u6b63\u5728\u4fdd\u5b58\u2026\u2026");
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.uploadFile(pathString, fileContent, false);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("success")) {
                        this.switchPane("list");
                        this.expandByPathSilent(this.currentPathCombo.getValue().toString());
                        this.statusLabel.setText("\u4fdd\u5b58\u6210\u529f\u3002");
                    } else {
                        this.statusLabel.setText("\u4fdd\u5b58\u5931\u8d25:" + msg);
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

    private void switchPane(String show) {
        if (show.equals("list")) {
            this.fileListGridPane.setOpacity(1.0);
            this.fileContentGridPane.setOpacity(0.0);
            this.fileListGridPane.toFront();
        } else if (show.equals("content")) {
            this.fileListGridPane.toBack();
            this.fileListGridPane.setOpacity(0.0);
            this.fileContentGridPane.setOpacity(1.0);
            this.fileContentGridPane.toFront();
        }
    }

    private void switchContentPane(String show) {
        if (show.equals("code")) {
            this.fileContentImageGridPane.setOpacity(0.0);
            this.fileContentCodeGridPane.setOpacity(1.0);
            this.fileContentImageGridPane.toBack();
            this.fileContentCodeGridPane.toFront();
        } else if (show.equals("image")) {
            this.fileContentCodeGridPane.setOpacity(0.0);
            this.fileContentImageGridPane.setOpacity(1.0);
            this.fileContentCodeGridPane.toBack();
            this.fileContentImageGridPane.toFront();
        }
    }

    private String getFullPath(TreeItem currentTreeItem) {
        String fileSep = "/";
        String currentPath = currentTreeItem.getValue().toString();
        TreeItem parent = currentTreeItem;
        while (!(parent = parent.getParent()).getGraphic().getUserData().equals("base")) {
            String parentText = parent.getValue().toString();
            if (parent.getGraphic().getUserData().equals("root")) {
                currentPath = parentText + currentPath;
                continue;
            }
            currentPath = parentText + fileSep + currentPath;
        }
        if (!parent.getGraphic().getUserData().equals("directory") && !currentPath.endsWith(fileSep)) {
            currentPath = currentPath + fileSep;
        }
        return currentPath;
    }

    private void initFileListTableColumns() {
        ObservableList tcs = this.fileListTableView.getColumns();
        ((TableColumn)tcs.get(0)).setCellValueFactory(data -> (ObservableValue)((List)data.getValue()).get(0));
        ((TableColumn)tcs.get(1)).setCellValueFactory(data -> (ObservableValue)((List)data.getValue()).get(1));
        ((TableColumn)tcs.get(1)).setComparator((o1, o2) -> Long.compare(Long.parseLong(o1), Long.parseLong(o2)));
        ((TableColumn)tcs.get(2)).setCellValueFactory(data -> (ObservableValue)((List)data.getValue()).get(2));
        ((TableColumn)tcs.get(3)).setCellValueFactory(data -> (ObservableValue)((List)data.getValue()).get(4));
        this.fileListTableView.setRowFactory(tv -> {
            TableRow row = new TableRow();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    event.consume();
                    String path = this.currentPathCombo.getValue().toString();
                    String name = ((StringProperty)((List)row.getItem()).get(0)).getValue().toString();
                    String size = ((StringProperty)((List)row.getItem()).get(1)).getValue().toString();
                    String type = ((StringProperty)((List)row.getItem()).get(3)).getValue().toString();
                    if (!path.endsWith("/")) {
                        path = path + "/";
                    }
                    if (type.equals("file")) {
                        Optional<ButtonType> result;
                        if (Long.parseLong(size) > 0x200000L && (result = Utils.showConfirmMessage("\u786e\u8ba4", "\u8be5\u6587\u4ef6\u5927\u4e8e2M\uff0c\u786e\u8ba4\u6253\u5f00\uff1f")).get() != ButtonType.OK) {
                            return;
                        }
                        String fileName = path + name;
                        this.filePathText.setText(fileName);
                        this.showFile(fileName, null);
                    } else if (type.equals("directory")) {
                        this.expandByPath(path + name);
                    }
                }
            });
            return row;
        });
        this.fileNameCol.setCellFactory(column -> new TableCell<StringProperty, String>(){

            @Override
            public void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null | empty) {
                    this.setGraphic(null);
                    this.setText(null);
                } else {
                    String type = null;
                    try {
                        type = (String)((StringProperty)((List)this.getTableRow().getItem()).get(3)).get();
                    } catch (Exception e) {
                        return;
                    }
                    if (type.equals("directory")) {
                        try {
                            Image icon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/folder.png")));
                            this.setGraphic(new ImageView(icon));
                        } catch (Exception icon) {}
                    } else if (type.equals("file")) {
                        try {
                            String name = (String)((StringProperty)((List)this.getTableRow().getItem()).get(0)).get();
                            String fileType = Utils.getFileType(name);
                            Image icon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/filetype/" + fileType + ".png")));
                            ImageView iconView = new ImageView(icon);
                            iconView.setFitHeight(16.0);
                            iconView.setFitWidth(16.0);
                            this.setGraphic(iconView);
                        } catch (Exception e) {
                            try {
                                Image icon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/filetype/unknown.png")));
                                ImageView iconView = new ImageView(icon);
                                iconView.setFitHeight(16.0);
                                iconView.setFitWidth(16.0);
                                this.setGraphic(iconView);
                            } catch (Exception exception) {
                                // empty catch block
                            }
                        }
                    }
                    this.setText(item);
                }
            }
        });
        this.filePermCol.setCellFactory(column -> new TableCell<StringProperty, String>(){

            @Override
            public void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                this.setText(item);
                this.setAlignment(Pos.CENTER);
            }
        });
    }

    private TreeItem findTreeItemByPath(Path path) {
        String osInfo = this.basicInfoMap.get("osInfo");
        TreeItem<String> currentItem = null;
        ArrayList<String> pathParts = new ArrayList<String>();
        String pathString = path.toString().replace("\\", "/");
        if (pathString.equals("/")) {
            pathParts.add("/");
        } else {
            pathParts.addAll(Arrays.asList(pathString.split("/|\\\\")));
            if (osInfo.indexOf("linux") >= 0) {
                pathParts.set(0, "/");
            } else {
                pathParts.set(0, (String)pathParts.get(0) + "/");
            }
        }
        Image icon = null;
        try {
            icon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/folder.png")));
        } catch (Exception exception) {
            // empty catch block
        }
        for (String childPath : pathParts) {
            TreeItem<String> childItem;
            if (currentItem == null) {
                currentItem = childItem = this.findTreeItem(this.dirTree.getRoot(), childPath);
            } else {
                childItem = this.findTreeItem(currentItem, childPath);
                if (childItem == null) {
                    childItem = new TreeItem<String>(childPath, new ImageView(icon));
                    childItem.getGraphic().setUserData("directory");
                    currentItem.getChildren().add(childItem);
                }
                currentItem = childItem;
            }
            currentItem.setExpanded(true);
        }
        this.dirTree.getSelectionModel().select(currentItem);
        return currentItem;
    }

    private void insertTreeItems(JSONArray rows, TreeItem currentTreeItem) {
        currentTreeItem.getChildren().clear();
        for (int i = 0; i < rows.length(); ++i) {
            try {
                JSONObject fileObj = rows.getJSONObject(i);
                String type = new String(Base64.getDecoder().decode(fileObj.getString("type")), "UTF-8");
                String name = new String(Base64.getDecoder().decode(fileObj.getString("name")), "UTF-8");
                if (name.equals(".") || name.equals("..") || !type.equals("directory")) continue;
                Image icon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/folder.png")));
                TreeItem<String> treeItem = new TreeItem<String>(name, new ImageView(icon));
                treeItem.getGraphic().setUserData("directory");
                currentTreeItem.getChildren().add(treeItem);
                continue;
            } catch (Exception exception) {
                // empty catch block
            }
        }
        currentTreeItem.setExpanded(true);
    }

    private TreeItem findTreeItem(TreeItem treeItem, String text) {
        ObservableList childItemList = treeItem.getChildren();
        for (Object e : childItemList) {
            if (!((TreeItem)e).getValue().toString().equals(text)) continue;
            return (TreeItem)e;
        }
        if (treeItem.getParent() == null) {
            Image icon = null;
            try {
                icon = new Image(new ByteArrayInputStream(Utils.getResourceData("net/rebeyond/behinder/resource/drive.png")));
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            TreeItem<String> treeItem2 = new TreeItem<String>(text, new ImageView(icon));
            treeItem2.getGraphic().setUserData("directory");
            treeItem.getChildren().add(treeItem2);
            return treeItem2;
        }
        return null;
    }

    private void insertFileRows(JSONArray jsonArray) {
        this.fileListTableView.getItems().clear();
        ObservableList data = FXCollections.observableArrayList();
        for (int i = 0; i < jsonArray.length(); ++i) {
            JSONObject rowObj = jsonArray.getJSONObject(i);
            try {
                String type = new String(Base64.getDecoder().decode(rowObj.getString("type")), "UTF-8");
                String name = new String(Base64.getDecoder().decode(rowObj.getString("name")), "UTF-8");
                String size = new String(Base64.getDecoder().decode(rowObj.getString("size")), "UTF-8");
                String perm = "";
                if (rowObj.has("perm")) {
                    perm = new String(Base64.getDecoder().decode(rowObj.getString("perm")), "UTF-8");
                }
                String lastModified = new String(Base64.getDecoder().decode(rowObj.getString("lastModified")));
                ArrayList<SimpleStringProperty> row = new ArrayList<SimpleStringProperty>();
                row.add(0, new SimpleStringProperty(name));
                row.add(1, new SimpleStringProperty(size));
                row.add(2, new SimpleStringProperty(lastModified));
                row.add(3, new SimpleStringProperty(type));
                row.add(4, new SimpleStringProperty(perm));
                data.add(row);
                continue;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.fileListTableView.setItems(data);
    }

    private void expandByPath(String pathStr) {
        this.expandByPathInner(pathStr, false);
    }

    private void expandByPathSilent(String pathStr) {
        this.expandByPathInner(pathStr, true);
    }

    private void expandByPathInner(String pathStr, boolean silent) {
        Path path = Paths.get(pathStr, new String[0]).normalize();
        String pathString = (pathStr = path.toString().replace("\\", "/")).endsWith("/") ? pathStr : pathStr + "/";
        TreeItem currentTreeItem = this.findTreeItemByPath(path);
        if (!silent) {
            this.statusLabel.setText("\u6b63\u5728\u52a0\u8f7d\u76ee\u5f55\u2026\u2026");
        }
        this.listStage = Constants.LIST_STAGE_STARTED;
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.listFiles(pathString);
                Platform.runLater(() -> {
                    try {
                        String status = resultObj.getString("status");
                        String msg = resultObj.getString("msg");
                        if (status.equals("fail")) {
                            this.listStage = Constants.LIST_STAGE_FAIL;
                            this.statusLabel.setText("\u76ee\u5f55\u8bfb\u53d6\u5931\u8d25:" + msg.trim());
                            return;
                        }
                        this.listStage = Constants.LIST_STAGE_DONE;
                        if (!silent) {
                            this.statusLabel.setText("\u76ee\u5f55\u52a0\u8f7d\u6210\u529f");
                        }
                        if (!this.currentPathCombo.isFocused()) {
                            this.currentPathCombo.setValue(pathString);
                        }
                        msg = msg.replace("},]", "}]");
                        JSONArray objArr = new JSONArray(msg.trim());
                        this.insertFileRows(objArr);
                        this.insertTreeItems(objArr, currentTreeItem);
                    } catch (Exception e) {
                        this.listStage = Constants.LIST_STAGE_FAIL;
                        this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25\uff1a" + e.getMessage());
                    }
                    this.switchPane("list");
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private boolean isImage(String fileType) {
        for (String type : Constants.IMAGE_EXT_ARRAY) {
            if (!fileType.equals(type)) continue;
            return true;
        }
        return false;
    }

    private void fillFileContent(String fileType, byte[] content, String charset) {
        if (this.isImage(fileType)) {
            this.switchContentPane("image");
            Image image = new Image(new ByteArrayInputStream(content));
            this.fileContentImageView.setImage(image);
            this.fileContentImageView.setPreserveRatio(true);
            this.fileContentImageView.fitWidthProperty().bind(this.fileContentImageViewContainer.widthProperty());
            this.fileContentImageView.fitHeightProperty().bind(this.fileContentImageViewContainer.heightProperty());
        } else {
            this.fillFileContentWebview("");
            this.switchContentPane("code");
            try {
                this.fillFileContentWebview(new String(content, charset == null ? "UTF-8" : charset));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }
    }

    private void showFile(String filePath, String charset) {
        this.statusLabel.setText("\u6b63\u5728\u52a0\u8f7d\u6587\u4ef6\u5185\u5bb9\u2026\u2026");
        this.switchPane("content");
        this.fileContentWebview.toFront();
        this.switchContentPane("code");
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.showFile(filePath, charset);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                if (status.equals("fail")) {
                    Platform.runLater(() -> this.statusLabel.setText("\u6587\u4ef6\u6253\u5f00\u5931\u8d25:" + msg));
                    return;
                }
                byte[] fileContentBytes = Base64.getDecoder().decode(msg);
                Platform.runLater(() -> {
                    String fileType = Utils.getFileType(filePath);
                    this.fillFileContent(fileType, fileContentBytes, charset);
                    this.statusLabel.setText("\u6587\u4ef6\u5185\u5bb9\u52a0\u8f7d\u6210\u529f\u3002");
                });
            } catch (Exception e) {
                Platform.runLater(() -> this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25:" + e.getMessage()));
                e.printStackTrace();
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private void loadContextMenu() {
        ContextMenu cm = new ContextMenu();
        MenuItem refreshBtn = new MenuItem("\u5237\u65b0");
        refreshBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.REFRESH));
        cm.getItems().add(refreshBtn);
        MenuItem openBtn = new MenuItem("\u6253\u5f00");
        openBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.FOLDER_OPEN));
        cm.getItems().add(openBtn);
        MenuItem renameBtn = new MenuItem("\u91cd\u547d\u540d");
        renameBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.EXCHANGE));
        if (!this.effectShellEntity.getString("type").equals("asp")) {
            cm.getItems().add(renameBtn);
        }
        MenuItem compressBtn = new MenuItem("\u6253\u5305\u538b\u7f29");
        compressBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.FILE_ZIP_ALT));
        if (!this.effectShellEntity.getString("type").equals("asp")) {
            cm.getItems().add(compressBtn);
        }
        MenuItem delBtn = new MenuItem("\u5220\u9664");
        delBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.REMOVE));
        cm.getItems().add(delBtn);
        cm.getItems().add(new SeparatorMenuItem());
        MenuItem downloadBtn = new MenuItem("\u4e0b\u8f7d");
        downloadBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.DOWNLOAD));
        cm.getItems().add(downloadBtn);
        MenuItem uploadBtn = new MenuItem("\u4e0a\u4f20");
        uploadBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.UPLOAD));
        cm.getItems().add(uploadBtn);
        Menu createMenu = new Menu("\u65b0\u5efa");
        createMenu.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.PLUS_SQUARE));
        MenuItem createFileBtn = new MenuItem("\u6587\u4ef6...");
        createFileBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.FILE_ALT));
        createFileBtn.setOnAction(event -> {
            this.filePathText.setText(this.currentPathCombo.getValue() + "new.txt");
            this.editor.call("setValue", new Object[]{""});
            this.switchPane("content");
            this.switchContentPane("code");
        });
        MenuItem createDirectoryBtn = new MenuItem("\u6587\u4ef6\u5939");
        createDirectoryBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.FOLDER_ALT));
        createDirectoryBtn.setOnAction(event -> this.createDirectory());
        createMenu.getItems().add(createFileBtn);
        createMenu.getItems().add(createDirectoryBtn);
        cm.getItems().add(createMenu);
        MenuItem changeTimeStampBtn = new MenuItem("\u4fee\u6539\u65f6\u95f4\u6233");
        changeTimeStampBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.CLOCK_ALT));
        if (!this.effectShellEntity.getString("type").equals("asp")) {
            cm.getItems().add(new SeparatorMenuItem());
            cm.getItems().add(changeTimeStampBtn);
        }
        changeTimeStampBtn.setOnAction(event -> this.showChangeTimeStamp());
        MenuItem cloneTimeStampBtn = new MenuItem("\u514b\u9686\u65f6\u95f4\u6233");
        cloneTimeStampBtn.setGraphic(new FontAwesomeIconView(FontAwesomeIcon.CLONE));
        this.fileListTableView.setContextMenu(cm);
        openBtn.setOnAction(event -> {
            Optional<ButtonType> result;
            List selectedRow = this.getSelectedRow();
            if (selectedRow == null) {
                return;
            }
            String type = ((StringProperty)selectedRow.get(3)).getValue();
            String name = ((StringProperty)selectedRow.get(0)).getValue();
            String size = ((StringProperty)selectedRow.get(1)).getValue();
            if (Long.parseLong(size) > 0x200000L && (result = Utils.showConfirmMessage("\u786e\u8ba4", "\u8be5\u6587\u4ef6\u5927\u4e8e2M\uff0c\u786e\u8ba4\u6253\u5f00\uff1f")).get() != ButtonType.OK) {
                return;
            }
            String pathString = this.currentPathCombo.getValue().toString();
            if (!pathString.endsWith("/")) {
                pathString = pathString + "/";
            }
            pathString = pathString + name;
            if (type.equals("directory")) {
                this.expandByPath(pathString);
            } else {
                String filePathString = pathString;
                this.filePathText.setText(pathString);
                this.showFile(filePathString, null);
            }
        });
        refreshBtn.setOnAction(event -> {
            this.statusLabel.setText("\u6b63\u5728\u5237\u65b0\u2026\u2026");
            this.expandByPath(this.currentPathCombo.getValue().toString());
            this.statusLabel.setText("\u5237\u65b0\u5b8c\u6210\u3002");
        });
        renameBtn.setOnAction(event -> {
            List selectedRow = this.getSelectedRow();
            if (selectedRow == null) {
                return;
            }
            String oldFileName = ((StringProperty)selectedRow.get(0)).getValue();
            Alert confirmDialog = new Alert(Alert.AlertType.NONE);
            confirmDialog.setResizable(true);
            confirmDialog.setHeaderText("");
            confirmDialog.setTitle("\u91cd\u547d\u540d");
            Window window = confirmDialog.getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(e -> window.hide());
            HBox panel = new HBox();
            Label renameLabel = new Label("\u91cd\u547d\u540d\uff1a");
            renameLabel.setAlignment(Pos.BASELINE_CENTER);
            TextField renameTxt = new TextField(oldFileName);
            renameTxt.setPrefWidth(300.0);
            panel.getChildren().addAll((Node[])new Node[]{renameLabel, renameTxt});
            confirmDialog.getDialogPane().setContent(panel);
            renameTxt.selectAll();
            renameTxt.setOnKeyPressed(keyEvent -> {
                if (keyEvent.getCode() == KeyCode.ENTER) {
                    String newFileName = renameTxt.getText();
                    this.rename(oldFileName, newFileName);
                    confirmDialog.getDialogPane().getScene().getWindow().hide();
                }
            });
            confirmDialog.showAndWait();
        });
        delBtn.setOnAction(event -> {
            String name = ((StringProperty)((List)this.fileListTableView.getSelectionModel().getSelectedItem()).get(0)).getValue();
            String fileFullPath = this.currentPathCombo.getValue().toString() + name;
            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
            confirmDialog.setResizable(true);
            confirmDialog.setHeaderText("");
            confirmDialog.setTitle("\u5220\u9664\u6587\u4ef6");
            confirmDialog.setContentText("\u786e\u8ba4\u5220\u9664\"" + fileFullPath + "\" ?");
            Window window = confirmDialog.getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(e -> window.hide());
            Optional result = confirmDialog.showAndWait();
            if (result.get() == ButtonType.OK) {
                Runnable runner = () -> {
                    try {
                        JSONObject resultObj = this.currentShellService.deleteFile(fileFullPath);
                        String status = resultObj.getString("status");
                        String msg = resultObj.getString("msg");
                        Platform.runLater(() -> {
                            if (status.equals("success")) {
                                this.expandByPath(this.currentPathCombo.getValue().toString());
                            }
                            this.statusLabel.setText(msg);
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25:" + e.getMessage()));
                    }
                };
                Thread workThrad = new Thread(runner);
                this.workList.add(workThrad);
                workThrad.start();
            }
        });
        compressBtn.setOnAction(event -> {
            List selectedRow = this.getSelectedRow();
            if (selectedRow == null) {
                return;
            }
            String name = ((StringProperty)selectedRow.get(0)).getValue();
            String fileFullPath = this.currentPathCombo.getValue().toString() + name;
            Runnable runner = () -> {
                try {
                    JSONObject resultObj = this.currentShellService.compress(fileFullPath);
                    String status = resultObj.getString("status");
                    String msg = resultObj.getString("msg");
                    Platform.runLater(() -> {
                        if (status.equals("success")) {
                            this.expandByPath(this.currentPathCombo.getValue().toString());
                            this.statusLabel.setText("\u538b\u7f29\u5b8c\u6210");
                        } else {
                            this.statusLabel.setText(msg);
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25:" + e.getMessage()));
                }
            };
            Thread workThrad = new Thread(runner);
            this.workList.add(workThrad);
            workThrad.start();
        });
        uploadBtn.setOnAction(event -> {
            try {
                this.uploadFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        downloadBtn.setOnAction(event -> this.downloadFile());
    }

    private void createDirectory() {
        Alert inputDialog = new Alert(Alert.AlertType.NONE);
        inputDialog.setResizable(true);
        inputDialog.setHeaderText("");
        inputDialog.setTitle("\u65b0\u5efa\u76ee\u5f55");
        Window window = inputDialog.getDialogPane().getScene().getWindow();
        window.setOnCloseRequest(e -> window.hide());
        HBox hBox = new HBox();
        Label newDirectoryLabel = new Label("\u65b0\u5efa\u76ee\u5f55\u540d\u79f0\uff1a");
        TextField newDirectoryTxt = new TextField("\u65b0\u5efa\u6587\u4ef6\u5939");
        newDirectoryTxt.setPrefWidth(300.0);
        newDirectoryTxt.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == KeyCode.ENTER) {
                inputDialog.getDialogPane().getScene().getWindow().hide();
                String directoryName = newDirectoryTxt.getText();
                this.doCreateDirectory(directoryName);
            }
        });
        hBox.getChildren().addAll((Node[])new Node[]{newDirectoryLabel, newDirectoryTxt});
        inputDialog.getDialogPane().setContent(hBox);
        newDirectoryTxt.requestFocus();
        newDirectoryTxt.selectAll();
        inputDialog.showAndWait();
    }

    private void doCreateDirectory(String directoryName) {
        String currentPath = this.currentPathCombo.getValue().toString();
        String directoryPath = currentPath + directoryName;
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.createDirectory(directoryPath);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("fail")) {
                        this.statusLabel.setText(msg);
                        return;
                    }
                    this.statusLabel.setText(msg);
                    this.expandByPath(this.currentPathCombo.getValue().toString());
                });
            } catch (Exception e) {
                Platform.runLater(() -> this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25:" + e.getMessage()));
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private void doChangeTimeStamp(String filePath, String createTimeStamp, String modifyTimeStamp, String accessTimeStamp) {
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.updateTimeStamp(filePath, createTimeStamp, accessTimeStamp, modifyTimeStamp);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("fail")) {
                        this.statusLabel.setText(msg);
                        return;
                    }
                    this.statusLabel.setText(msg);
                    this.expandByPath(this.currentPathCombo.getValue().toString());
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25:" + e.getMessage()));
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private void showChangeTimeStamp() {
        List selectedRow = this.getSelectedRow();
        if (selectedRow == null) {
            return;
        }
        Alert inputDialog = Utils.getAlert(Alert.AlertType.NONE);
        String currentPath = this.currentPathCombo.getValue().toString();
        String name = ((StringProperty)selectedRow.get(0)).getValue();
        String filePath = currentPath + name;
        GridPane panel = new GridPane();
        panel.setPadding(new Insets(20.0, 10.0, 0.0, 10.0));
        panel.setHgap(20.0);
        panel.setVgap(10.0);
        Label fileNameLabel = new Label("\u6587\u4ef6\uff1a");
        fileNameLabel.setAlignment(Pos.CENTER_RIGHT);
        Label fileNameTxtLabel = new Label(name);
        Label createTimeLabel = new Label("\u521b\u5efa\u65f6\u95f4\uff1a");
        TextField createTimeTxt = new TextField();
        Label accessTimeLabel = new Label("\u8bbf\u95ee\u65f6\u95f4\uff1a");
        TextField accessTimeTxt = new TextField();
        Label modifyTimeLabel = new Label("\u4fee\u6539\u65f6\u95f4\uff1a");
        TextField modifyTimeTxt = new TextField();
        HBox buttonBox = new HBox();
        Button saveBtn = new Button("\u4fdd\u5b58");
        saveBtn.setOnAction(event -> {
            this.doChangeTimeStamp(filePath, createTimeTxt.getText(), accessTimeTxt.getText(), modifyTimeTxt.getText());
            inputDialog.getDialogPane().getScene().getWindow().hide();
        });
        Button cancelBtn = new Button("\u53d6\u6d88");
        cancelBtn.setOnAction(event -> inputDialog.getDialogPane().getScene().getWindow().hide());
        buttonBox.setSpacing(20.0);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll((Node[])new Node[]{saveBtn, cancelBtn});
        panel.add(fileNameLabel, 0, 0);
        panel.add(fileNameTxtLabel, 1, 0);
        panel.add(createTimeLabel, 0, 1);
        panel.add(createTimeTxt, 1, 1);
        panel.add(modifyTimeLabel, 0, 2);
        panel.add(modifyTimeTxt, 1, 2);
        panel.add(accessTimeLabel, 0, 3);
        panel.add(accessTimeTxt, 1, 3);
        panel.add(buttonBox, 0, 4, 2, 1);
        inputDialog.getDialogPane().setContent(panel);
        inputDialog.show();
        Runnable runner = () -> {
            try {
                JSONObject resultObj = this.currentShellService.getTimeStamp(filePath);
                String status = resultObj.getString("status");
                String msg = resultObj.getString("msg");
                Platform.runLater(() -> {
                    if (status.equals("fail")) {
                        this.statusLabel.setText(msg);
                        return;
                    }
                    JSONObject timeStampObj = new JSONObject(msg);
                    String createTimeStamp = new String(Base64.getDecoder().decode(timeStampObj.getString("createTime")));
                    String accessTimeStamp = new String(Base64.getDecoder().decode(timeStampObj.getString("lastAccessTime")));
                    String modifyTimeStamp = new String(Base64.getDecoder().decode(timeStampObj.getString("lastModifiedTime")));
                    createTimeTxt.setText(createTimeStamp);
                    accessTimeTxt.setText(accessTimeStamp);
                    modifyTimeTxt.setText(modifyTimeStamp);
                });
            } catch (Exception e) {
                Platform.runLater(() -> this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25:" + e.getMessage()));
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }

    private void fillFileContentWebview(String content) {
        this.editor.call("setValue", new Object[]{content});
    }

    private void initFileContentWebview() {
        WebEngine webEngine = this.fileContentWebview.getEngine();
        webEngine.load(this.getClass().getResource("/net/rebeyond/behinder/resource/codeEditor/editor_aspx.html").toExternalForm());
        webEngine.setOnAlert(event -> Utils.setClipboardString((String)event.getData()));
        webEngine.documentProperty().addListener((observable2, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }
            this.editor = (JSObject)webEngine.executeScript("window.editor");
        });
    }

    private List getSelectedRow() {
        List selectedRow = (List)this.fileListTableView.getSelectionModel().getSelectedItem();
        return selectedRow;
    }

    private void downloadFile() {
        List selectedRow = this.getSelectedRow();
        if (selectedRow == null) {
            return;
        }
        String fileName = ((StringProperty)selectedRow.get(0)).getValue();
        long fileSize = Long.parseLong(((StringProperty)selectedRow.get(1)).getValue());
        final String fileFullPath = this.currentPathCombo.getValue().toString() + fileName;
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("\u8bf7\u9009\u62e9\u4fdd\u5b58\u8def\u5f84");
        fileChooser.setInitialFileName(fileName);
        File selectedFile = fileChooser.showSaveDialog(this.fileListGridPane.getScene().getWindow());
        if (selectedFile == null) {
            return;
        }
        String localFilePath = selectedFile.getAbsolutePath();
        this.statusLabel.setText("\u6b63\u5728\u4e0b\u8f7d" + fileFullPath + "\u2026\u2026");
        ICallBack downloadCallBack = new ICallBack(){

            @Override
            public void onSuccess(String status, String message) {
                Platform.runLater(() -> FileManagerViewController.this.statusLabel.setText(String.format("(%s)\u6b63\u5728\u4e0b\u8f7d%s\u2026\u2026", message, fileFullPath)));
            }

            @Override
            public void onFail(String message) {
            }
        };
        Runnable runner = () -> {
            try {
                this.fileService.downloadFile(localFilePath, fileFullPath, fileSize, downloadCallBack);
                boolean isAsp = this.effectShellEntity.getString("type").equals("asp");
                String result = selectedFile.getName() + (isAsp ? "\u4e0b\u8f7d\u5b8c\u6210\uff0c\u6587\u4ef6\u5927\u5c0f:" : "\u4e0b\u8f7d\u5b8c\u6210\uff0c\u54c8\u5e0c\u6821\u9a8c\u901a\u8fc7\uff0c\u6587\u4ef6\u5927\u5c0f:") + selectedFile.length();
                Platform.runLater(() -> this.statusLabel.setText(result));
            } catch (Exception e) {
                Platform.runLater(() -> this.statusLabel.setText("\u64cd\u4f5c\u5931\u8d25:" + e.getMessage()));
                e.printStackTrace();
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }
}

