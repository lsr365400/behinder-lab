/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.ui.controller;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.URI;
import java.nio.ByteBuffer;
import java.security.ProtectionDomain;
import java.security.SecureClassLoader;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Skin;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.dao.ShellManager;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONArray;
import org.json.JSONObject;

public class DatabaseViewController {
    private ShellManager shellManager;
    @FXML
    private GridPane databaseGridPane;
    @FXML
    private ComboBox databaseTypeCombo;
    @FXML
    private ComboBox connStrCombo;
    @FXML
    private TextArea sqlText;
    @FXML
    private TreeView schemaTree;
    @FXML
    private TableView dataTable;
    @FXML
    private Button connectBtn;
    @FXML
    private Button executeSqlBtn;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private JSONObject effectShellEntity;
    private List<Thread> workList;
    private Label statusLabel;
    private int shellId;

    public void init(IShellService shellService, List<Thread> workList, Label statusLabel, ShellManager shellManager) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.shellId = this.shellEntity.getInt("id");
        this.effectShellEntity = shellService.getEffectShellEntity();
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.shellManager = shellManager;
        this.initDatabaseView();
    }

    private void initDatabaseView() {
        this.initConnStrCombo();
        this.schemaTree.setOnMouseClicked(event -> {
            TreeItem currentTreeItem = (TreeItem)this.schemaTree.getSelectionModel().getSelectedItem();
            if (currentTreeItem == null) {
                return;
            }
            if (currentTreeItem.isExpanded()) {
                currentTreeItem.setExpanded(false);
            } else if (event.getButton() == MouseButton.PRIMARY && !currentTreeItem.isExpanded()) {
                if (currentTreeItem.getGraphic().getUserData().toString().equals("database")) {
                    try {
                        this.showTables(currentTreeItem);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else if (currentTreeItem.getGraphic().getUserData().toString().equals("table")) {
                    try {
                        this.showColumns(currentTreeItem);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
        this.executeSqlBtn.setOnAction(event -> {
            try {
                Map<String, String> connParams = this.parseConnURI(this.connStrCombo.getValue().toString());
                Runnable runner = () -> {
                    try {
                        String resultText = this.executeSQL(connParams, this.sqlText.getText());
                        Platform.runLater(() -> {
                            try {
                                this.fillTable(resultText);
                                this.statusLabel.setText("SQL\u6267\u884c\u6210\u529f\u3002");
                            } catch (Exception e) {
                                this.statusLabel.setText("SQL\u6267\u884c\u5931\u8d25:" + e.getMessage());
                            }
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> this.statusLabel.setText("SQL\u6267\u884c\u5931\u8d25:" + e.getMessage()));
                    }
                };
                Thread worker = new Thread(runner);
                this.workList.add(worker);
                worker.start();
            } catch (Exception ex) {
                this.statusLabel.setText(ex.getMessage());
            }
        });
        this.initDatabaseType();
        this.loadContextMenu();
    }

    private void loadContextMenu() {
        this.loadTreeContextMenu();
        this.loadTableContextMenu();
    }

    private void initConnStrCombo() {
        this.connStrCombo = new ComboBox();
        this.connStrCombo.setEditable(true);
        this.connStrCombo.setPromptText("\u8fde\u63a5\u5bc6\u7801\u4e2d\u5982\u6709\u7279\u6b8a\u5b57\u7b26\u53ef\u5c06\u5bc6\u7801\u8fdb\u884cURL\u7f16\u7801");
        this.connStrCombo.setMaxWidth(Double.MAX_VALUE);
        try {
            JSONObject configObj;
            JSONObject shell = this.shellManager.findShell(this.shellId);
            if (shell.has("config") && (configObj = new JSONObject(shell.getString("config"))).has("dbConfig")) {
                JSONArray dbConfigArr = configObj.getJSONArray("dbConfig");
                this.connStrCombo.getItems().addAll(dbConfigArr.toList());
                for (int i = 0; i < dbConfigArr.length(); ++i) {
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Class skinCls = null;
        try {
            skinCls = Class.forName("javafx.scene.control.skin.ComboBoxListViewSkin");
        } catch (ClassNotFoundException | UnsupportedClassVersionError error) {
            byte[] skinClsBytes = Base64.getDecoder().decode("yv66vgAAADQAFAoAAwARBwASBwATAQAGPGluaXQ+AQAiKExqYXZhZngvc2NlbmUvY29udHJvbC9Db21ib0JveDspVgEABENvZGUBAA9MaW5lTnVtYmVyVGFibGUBABJMb2NhbFZhcmlhYmxlVGFibGUBAAR0aGlzAQAaTEN1c3RDb21ib0JveExpc3RWaWV3U2tpbjsBAAhjb21ib0JveAEAH0xqYXZhZngvc2NlbmUvY29udHJvbC9Db21ib0JveDsBABRpc0hpZGVPbkNsaWNrRW5hYmxlZAEAAygpWgEAClNvdXJjZUZpbGUBAB1DdXN0Q29tYm9Cb3hMaXN0Vmlld1NraW4uamF2YQwABAAFAQAYQ3VzdENvbWJvQm94TGlzdFZpZXdTa2luAQA2Y29tL3N1bi9qYXZhZngvc2NlbmUvY29udHJvbC9za2luL0NvbWJvQm94TGlzdFZpZXdTa2luACEAAgADAAAAAAACAAEABAAFAAEABgAAAD4AAgACAAAABiortwABsQAAAAIABwAAAAoAAgAAAAwABQANAAgAAAAWAAIAAAAGAAkACgAAAAAABgALAAwAAQAEAA0ADgABAAYAAAAsAAEAAQAAAAIDrAAAAAIABwAAAAYAAQAAABEACAAAAAwAAQAAAAIACQAKAAAAAQAPAAAAAgAQ");
            try {
                ClassLoader loader = this.getClass().getClassLoader();
                Method defineMethod = ClassLoader.class.getDeclaredMethod("defineClass", String.class, ByteBuffer.class, ProtectionDomain.class);
                defineMethod.setAccessible(true);
                Constructor constructor = SecureClassLoader.class.getDeclaredConstructor(ClassLoader.class);
                constructor.setAccessible(true);
                ClassLoader cl = (ClassLoader)constructor.newInstance(loader);
                skinCls = (Class)defineMethod.invoke(cl, null, ByteBuffer.wrap(skinClsBytes), null);
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
        if (skinCls != null) {
            try {
                Object skinObj = skinCls.getDeclaredConstructor(ComboBox.class).newInstance(this.connStrCombo);
                this.connStrCombo.setSkin((Skin)skinObj);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.connStrCombo.setCellFactory(lv -> new ListCell<String>(){
            private HBox graphic;
            {
                Label label = new Label();
                label.textProperty().bind(this.itemProperty());
                label.setMaxWidth(Double.POSITIVE_INFINITY);
                label.setOnMouseClicked(event -> {
                    DatabaseViewController.this.connStrCombo.hide();
                    String value = label.getText();
                    DatabaseViewController.this.connStrCombo.getEditor().setText(value);
                });
                Hyperlink cross = new Hyperlink("X");
                cross.setVisited(true);
                cross.setOnAction(event -> {
                    String item = (String)this.getItem();
                    if (this.isSelected()) {
                        // empty if block
                    }
                    DatabaseViewController.this.removeConnStr(item);
                });
                this.graphic = new HBox(label, cross);
                HBox.setHgrow(label, Priority.ALWAYS);
                this.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    this.setGraphic(null);
                } else {
                    this.setGraphic(this.graphic);
                }
            }
        });
        this.databaseGridPane.add(this.connStrCombo, 3, 0);
    }

    private boolean addDBConfig(String dbConfig) throws Exception {
        JSONObject configObj;
        JSONObject shell = this.shellManager.findShell(this.shellId);
        if (!shell.has("config")) {
            configObj = new JSONObject();
        } else {
            String config = shell.getString("config");
            configObj = new JSONObject(config);
        }
        if (configObj.has("dbConfig")) {
            configObj.getJSONArray("dbConfig").put(dbConfig);
        } else {
            JSONArray dbConfigArr = new JSONArray();
            dbConfigArr.put(dbConfig);
            configObj.put("dbConfig", dbConfigArr);
        }
        return this.shellManager.updateConfig(this.shellId, configObj.toString()) > 0;
    }

    private void delDBConfig(String dbConfig) throws Exception {
        int shellId = this.shellEntity.getInt("id");
        JSONObject shell = this.shellManager.findShell(shellId);
        if (!shell.has("config")) {
            return;
        }
        String config = shell.getString("config");
        JSONObject configObj = new JSONObject(config);
        if (configObj.has("dbConfig")) {
            JSONArray dbConfigArr = configObj.getJSONArray("dbConfig");
            for (int i = 0; i < dbConfigArr.length(); ++i) {
                if (!dbConfigArr.getString(i).equals(dbConfig)) continue;
                dbConfigArr.remove(i);
                this.shellManager.updateConfig(shellId, configObj.toString());
                return;
            }
        }
    }

    private void loadTreeContextMenu() {
        ContextMenu treeContextMenu = new ContextMenu();
        MenuItem queryHeadBtn = new MenuItem("\u67e5\u8be2\u524d10\u6761");
        treeContextMenu.getItems().add(queryHeadBtn);
        MenuItem queryAllBtn = new MenuItem("\u67e5\u8be2\u5168\u90e8");
        treeContextMenu.getItems().add(queryAllBtn);
        MenuItem exportBtn = new MenuItem("\u5bfc\u51fa\u5f53\u524d\u8868");
        treeContextMenu.getItems().add(exportBtn);
        queryHeadBtn.setOnAction(event -> {
            TreeItem currentTreeItem = (TreeItem)this.schemaTree.getSelectionModel().getSelectedItem();
            String tableName = currentTreeItem.getValue().toString();
            String dataBaseName = currentTreeItem.getParent().getValue().toString();
            Runnable runner = () -> {
                try {
                    Map<String, String> connParams = this.parseConnURI(this.connStrCombo.getValue().toString());
                    String databaseType = connParams.get("type");
                    String sql = null;
                    if (databaseType.equals("mysql")) {
                        sql = String.format("select * from %s.%s limit 10", dataBaseName, tableName);
                    } else if (databaseType.equals("sqlserver")) {
                        sql = String.format("select top 10 * from %s..%s", dataBaseName, tableName);
                    } else if (databaseType.equals("oracle")) {
                        sql = String.format("select * from %s where rownum<=10", tableName);
                    }
                    String resultText = this.executeSQL(connParams, sql);
                    Platform.runLater(() -> {
                        try {
                            this.fillTable(resultText);
                        } catch (Exception e) {
                            this.statusLabel.setText(e.getMessage());
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> this.statusLabel.setText(e.getMessage()));
                }
            };
            Thread worker = new Thread(runner);
            this.workList.add(worker);
            worker.start();
        });
        queryAllBtn.setOnAction(event -> {
            TreeItem currentTreeItem = (TreeItem)this.schemaTree.getSelectionModel().getSelectedItem();
            String tableName = currentTreeItem.getValue().toString();
            String dataBaseName = currentTreeItem.getParent().getValue().toString();
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("\u786e\u8ba4");
            alert.setHeaderText("");
            alert.setContentText("\u67e5\u8be2\u6240\u6709\u8bb0\u5f55\u53ef\u80fd\u8017\u65f6\u8f83\u957f\uff0c\u786e\u5b9a\u67e5\u8be2\u6240\u6709\u8bb0\u5f55\uff1f");
            Optional result = alert.showAndWait();
            if (result.get() == ButtonType.OK) {
                Runnable runner = () -> {
                    try {
                        Map<String, String> connParams = this.parseConnURI(this.connStrCombo.getValue().toString());
                        String databaseType = connParams.get("type");
                        String sql = null;
                        if (databaseType.equals("mysql")) {
                            sql = String.format("select * from %s.%s", dataBaseName, tableName);
                        } else if (databaseType.equals("sqlserver")) {
                            sql = String.format("select * from %s..%s", dataBaseName, tableName);
                        } else if (databaseType.equals("oracle")) {
                            sql = String.format("select * from %s", tableName);
                        }
                        String resultText = this.executeSQL(connParams, sql);
                        Platform.runLater(() -> {
                            try {
                                this.fillTable(resultText);
                            } catch (Exception e) {
                                this.statusLabel.setText(e.getMessage());
                            }
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> this.statusLabel.setText(e.getMessage()));
                    }
                };
                Thread worker = new Thread(runner);
                this.workList.add(worker);
                worker.start();
            }
        });
        exportBtn.setOnAction(event -> {
            TreeItem currentTreeItem = (TreeItem)this.schemaTree.getSelectionModel().getSelectedItem();
            String tableName = currentTreeItem.getValue().toString();
            String dataBaseName = currentTreeItem.getParent().getValue().toString();
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("\u8bf7\u9009\u62e9\u4fdd\u5b58\u8def\u5f84");
            fileChooser.setInitialFileName("export_table.csv");
            File selectedFile = fileChooser.showSaveDialog(this.schemaTree.getScene().getWindow());
            String selected = selectedFile.getAbsolutePath();
            if (selected == null || selected.equals("")) {
                return;
            }
            Runnable runner = () -> {
                try {
                    int i;
                    Map<String, String> connParams = this.parseConnURI(this.connStrCombo.getValue().toString());
                    String databaseType = connParams.get("type");
                    String sql = null;
                    if (databaseType.equals("mysql")) {
                        sql = String.format("select * from %s.%s", dataBaseName, tableName);
                    } else if (databaseType.equals("sqlserver")) {
                        sql = String.format("select * from %s..%s", dataBaseName, tableName);
                    } else if (databaseType.equals("oracle")) {
                        sql = String.format("select * from %s", tableName);
                    }
                    String resultText = this.executeSQL(connParams, sql);
                    StringBuilder rows = new StringBuilder();
                    JSONArray arr = new JSONArray(resultText);
                    String colsLine = "";
                    JSONArray cols = arr.getJSONArray(0);
                    for (i = 0; i < cols.length(); ++i) {
                        JSONObject colObj = cols.getJSONObject(i);
                        colsLine = colsLine + colObj.getString("name") + ",";
                    }
                    rows.append(colsLine + "\n");
                    for (i = 1; i < arr.length(); ++i) {
                        JSONArray cells = arr.getJSONArray(i);
                        for (int j = 0; j < cells.length(); ++j) {
                            rows.append(cells.get(j) + ",");
                        }
                        rows.append("\n");
                    }
                    FileOutputStream fso = new FileOutputStream(selected);
                    fso.write(rows.toString().getBytes());
                    fso.flush();
                    fso.close();
                    Platform.runLater(() -> this.statusLabel.setText("\u5bfc\u51fa\u5b8c\u6210\uff0c\u6587\u4ef6\u5df2\u4fdd\u5b58\u81f3" + selected));
                } catch (Exception e) {
                    Platform.runLater(() -> this.statusLabel.setText(e.getMessage()));
                    e.printStackTrace();
                }
            };
            Thread worker = new Thread(runner);
            this.workList.add(worker);
            worker.start();
        });
        this.schemaTree.setOnContextMenuRequested(event -> {
            TreeItem currentTreeItem = (TreeItem)this.schemaTree.getSelectionModel().getSelectedItem();
            if (currentTreeItem.getGraphic().getUserData().toString().equals("table")) {
                treeContextMenu.show(this.schemaTree.getScene().getWindow(), event.getScreenX(), event.getScreenY());
            }
        });
    }

    private void loadTableContextMenu() {
        ContextMenu tableContextMenu = new ContextMenu();
        MenuItem copyCellBtn = new MenuItem("\u590d\u5236\u5355\u5143\u683c");
        tableContextMenu.getItems().add(copyCellBtn);
        MenuItem copyRowBtn = new MenuItem("\u590d\u5236\u6574\u884c");
        tableContextMenu.getItems().add(copyRowBtn);
        MenuItem exportBtn = new MenuItem("\u5bfc\u51fa\u5168\u90e8\u67e5\u8be2\u7ed3\u679c");
        tableContextMenu.getItems().add(exportBtn);
        copyCellBtn.setOnAction(event -> {
            TablePosition position = (TablePosition)this.dataTable.getSelectionModel().getSelectedCells().get(0);
            int row = position.getRow();
            int column = position.getColumn();
            String selectedValue = "";
            if (this.dataTable.getItems().size() > row && ((List)this.dataTable.getItems().get(row)).size() > column) {
                selectedValue = ((StringProperty)((List)this.dataTable.getItems().get(row)).get(column)).getValue();
                Utils.setClipboardString(selectedValue);
            }
        });
        copyRowBtn.setOnAction(event -> {
            TablePosition position = (TablePosition)this.dataTable.getSelectionModel().getSelectedCells().get(0);
            int row = position.getRow();
            int column = position.getColumn();
            String selectedValue = "";
            int rowSize = this.dataTable.getItems().size();
            int columnSize = ((List)this.dataTable.getItems().get(row)).size();
            if (rowSize > row && columnSize > column) {
                String lineContent = "";
                for (int i = 0; i < columnSize; ++i) {
                    selectedValue = ((StringProperty)((List)this.dataTable.getItems().get(row)).get(i)).getValue();
                    lineContent = lineContent + selectedValue + "|";
                }
                Utils.setClipboardString(lineContent);
            }
        });
        exportBtn.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("\u8bf7\u9009\u62e9\u4fdd\u5b58\u8def\u5f84");
            fileChooser.setInitialFileName("export_table.csv");
            File selectedFile = fileChooser.showSaveDialog(this.schemaTree.getScene().getWindow());
            String selected = selectedFile.getAbsolutePath();
            if (selected == null || selected.equals("")) {
                return;
            }
            int rowSize = this.dataTable.getItems().size();
            int columnSize = ((List)this.dataTable.getItems().get(0)).size();
            this.statusLabel.setText("\u6b63\u5728\u51c6\u5907\u6570\u636e\u2026\u2026");
            Runnable runner = () -> {
                int i;
                StringBuilder sb = new StringBuilder();
                for (i = 0; i < columnSize; ++i) {
                    TableColumn col = (TableColumn)this.dataTable.getColumns().get(i);
                    sb.append(col.getText() + ",");
                }
                sb.append("\n");
                for (i = 0; i < rowSize; ++i) {
                    for (int j = 0; j < columnSize; ++j) {
                        String cellString = ((StringProperty)((List)this.dataTable.getItems().get(i)).get(j)).getValue();
                        sb.append(cellString + ",");
                    }
                    sb.append("\n");
                }
                Platform.runLater(() -> this.statusLabel.setText("\u6b63\u5728\u5199\u5165\u6587\u4ef6\u2026\u2026" + selected));
                try {
                    FileOutputStream fso = new FileOutputStream(selected);
                    fso.write(sb.toString().getBytes());
                    fso.flush();
                    fso.close();
                    Platform.runLater(() -> this.statusLabel.setText("\u5bfc\u51fa\u5b8c\u6210\uff0c\u6587\u4ef6\u5df2\u4fdd\u5b58\u81f3" + selected));
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> this.statusLabel.setText("\u5bfc\u51fa\u5931\u8d25:" + e.getMessage()));
                }
            };
            Thread worker = new Thread(runner);
            this.workList.add(worker);
            worker.start();
        });
        this.dataTable.setContextMenu(tableContextMenu);
    }

    private void initDatabaseType() {
        ObservableList<String> typeList = FXCollections.observableArrayList("MySQL", "SQLServer", "Oracle");
        this.databaseTypeCombo.setItems(typeList);
        this.databaseTypeCombo.setOnAction(event -> {
            String type = this.databaseTypeCombo.getValue().toString();
            String connStr = this.formatConnectString(type);
            this.connStrCombo.setValue(connStr);
        });
        this.connectBtn.setOnAction(event -> {
            try {
                String currentConnStr = this.connStrCombo.getValue().toString();
                this.saveConnStr(currentConnStr);
                this.showDatabases(currentConnStr);
            } catch (Exception e) {
                e.printStackTrace();
                Utils.showErrorMessage("\u9519\u8bef", "\u8fde\u63a5\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u8fde\u63a5\u5b57\u7b26\u4e32");
                this.statusLabel.setText("\u8fde\u63a5\u5931\u8d25:" + e.getMessage());
            }
        });
    }

    private void saveConnStr(String connStr) {
        if (!this.connStrCombo.getItems().contains(connStr)) {
            this.connStrCombo.getItems().add(connStr);
            try {
                this.addDBConfig(connStr);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void removeConnStr(String connStr) {
        if (this.connStrCombo.getItems().contains(connStr)) {
            this.connStrCombo.getItems().remove(connStr);
        }
        try {
            this.delDBConfig(connStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String formatConnectString(String type) {
        String result = "%s://%s:password@127.0.0.1:%s/%s";
        switch (type) {
            case "MySQL": {
                result = String.format(result, "mysql", "root", "3306", "mysql");
                break;
            }
            case "SQLServer": {
                result = String.format(result, "sqlserver", "sa", "1433", "master");
                break;
            }
            case "Oracle": {
                result = String.format(result, "oracle", "sys", "1521", "orcl");
            }
        }
        return result;
    }

    private void showTables(TreeItem currentTreeItem) throws Exception {
        Map<String, String> connParams = this.parseConnURI(this.connStrCombo.getValue().toString());
        String sql = null;
        String databaseName = currentTreeItem.getValue().toString();
        String databaseType = connParams.get("type");
        if (databaseType.equals("mysql")) {
            sql = String.format("select table_name,a.* from information_schema.tables as a where table_schema='%s' and table_type='base table'", databaseName);
        } else if (databaseType.equals("sqlserver")) {
            sql = String.format("select name,* from %s..sysobjects  where xtype='U'", databaseName);
        } else if (databaseType.equals("oracle")) {
            sql = "select table_name,num_rows from user_tables";
        }
        String finalSql = sql;
        Runnable runner = () -> {
            try {
                String resultText = this.executeSQL(connParams, finalSql);
                Platform.runLater(() -> {
                    try {
                        this.fillTable(resultText);
                        this.fillTree(resultText, currentTreeItem);
                    } catch (Exception e) {
                        this.statusLabel.setText(e.getMessage());
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> this.statusLabel.setText(e.getMessage()));
            }
        };
        Thread worker = new Thread(runner);
        this.workList.add(worker);
        worker.start();
    }

    private void showColumns(TreeItem currentTreeItem) {
        try {
            String tableName = currentTreeItem.getValue().toString();
            String databaseName = currentTreeItem.getParent().getValue().toString();
            Map<String, String> connParams = this.parseConnURI(this.connStrCombo.getValue().toString());
            String sql = null;
            String databaseType = connParams.get("type");
            if (databaseType.equals("mysql")) {
                sql = String.format("select COLUMN_NAME,a.* from information_schema.columns as a where table_schema='%s' and table_name='%s'", databaseName, tableName);
            } else if (databaseType.equals("sqlserver")) {
                sql = String.format("SELECT Name,* FROM %s..SysColumns WHERE id=Object_Id('%s')", databaseName, tableName);
            } else if (databaseType.equals("oracle")) {
                sql = String.format("select COLUMN_NAME,a.* from user_tab_columns a where Table_Name='%s' ", tableName);
            }
            String resultText = this.executeSQL(connParams, sql);
            this.fillTable(resultText);
            this.fillTree(resultText, currentTreeItem);
        } catch (Exception ex) {
            this.statusLabel.setText(ex.getMessage());
        }
    }

    private void showDatabases(String connString) throws Exception {
        TreeItem<String> rootItem = new TreeItem<String>("\u6570\u636e\u5e93\u5217\u8868", new ImageView());
        rootItem.getGraphic().setUserData("root");
        this.schemaTree.setRoot(rootItem);
        this.schemaTree.setShowRoot(false);
        String shellType = this.currentShellService.getShellEntity().getString("type");
        Map<String, String> connParams = this.parseConnURI(connString);
        String databaseType = connParams.get("type").toLowerCase();
        String sql = null;
        if (databaseType.equals("mysql")) {
            sql = "show databases";
        } else if (databaseType.equals("sqlserver")) {
            sql = "SELECT name FROM  master..sysdatabases";
        } else if (databaseType.equals("oracle")) {
            sql = "select sys_context('userenv','db_name') as db_name from dual";
        }
        String finalSql = sql;
        Runnable runner = () -> {
            try {
                String resultText;
                if (shellType.equals("aspx")) {
                    this.loadDriver("aspx", "mysql");
                    this.loadDriver("aspx", "oracle");
                }
                if ((resultText = this.executeSQL(connParams, finalSql)).equals("NoDriver")) {
                    this.loadDriver(shellType, (String)connParams.get("type"));
                    return;
                }
                Platform.runLater(() -> {
                    try {
                        this.fillTable(resultText);
                        this.fillTree(resultText, rootItem);
                    } catch (Exception e) {
                        e.printStackTrace();
                        this.statusLabel.setText(e.getMessage());
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    Utils.showErrorMessage("\u9519\u8bef", e.getMessage());
                    this.statusLabel.setText(e.getMessage());
                });
            }
        };
        Thread worker = new Thread(runner);
        this.workList.add(worker);
        worker.start();
    }

    private Map<String, String> parseConnURI(String url) throws Exception {
        HashMap<String, String> connParams = new HashMap<String, String>();
        URI connUrl = new URI(url);
        String type = connUrl.getScheme();
        String host = connUrl.getHost();
        String port = connUrl.getPort() + "";
        String authority = connUrl.getUserInfo();
        String user = authority.substring(0, authority.indexOf(":"));
        String pass = authority.substring(authority.indexOf(":") + 1);
        String database = connUrl.getPath().replaceFirst("/", "");
        String coding = "UTF-8";
        if (connUrl.getQuery() != null && connUrl.getQuery().indexOf("coding=") >= 0) {
            coding = connUrl.getQuery();
            Pattern p = Pattern.compile("([a-zA-Z]*)=([a-zA-Z0-9\\-]*)");
            Matcher m = p.matcher(connUrl.getQuery());
            while (m.find()) {
                String key = m.group(1).toLowerCase();
                if (!key.equals("coding")) continue;
                coding = m.group(2).trim();
            }
        }
        connParams.put("type", type);
        connParams.put("host", host);
        connParams.put("port", port);
        connParams.put("user", user);
        connParams.put("pass", pass);
        connParams.put("database", database);
        connParams.put("coding", coding);
        return connParams;
    }

    private void loadDriver(String scriptType, String databaseType) throws Exception {
        String driverPath = "net/rebeyond/behinder/resource/driver/";
        Platform.runLater(() -> this.statusLabel.setText("\u6b63\u5728\u4e0a\u4f20\u6570\u636e\u5e93\u9a71\u52a8\u2026\u2026"));
        String os = this.effectShellEntity.getString("os").toLowerCase();
        String remoteDir = os.indexOf("windows") >= 0 ? "c:/windows/temp/" : "/tmp/";
        String libName = null;
        if (scriptType.equals("jsp")) {
            if (databaseType.equals("sqlserver")) {
                libName = "sqljdbc41.jar";
                libName = "sqljdbc4-3.0.jar";
            } else if (databaseType.equals("mysql")) {
                libName = "mysql-connector-java-5.1.36.jar";
            } else if (databaseType.equals("oracle")) {
                libName = "ojdbc5.jar";
            }
        } else if (scriptType.equals("aspx")) {
            if (databaseType.equals("mysql")) {
                libName = "mysql.data.dll";
            } else if (databaseType.equals("oracle")) {
                libName = "Oracle.ManagedDataAccess.dll";
            }
        }
        byte[] driverFileContent = Utils.getResourceData(driverPath + libName);
        String remotePath = remoteDir + libName;
        this.currentShellService.uploadFile(remotePath, driverFileContent, true);
        Platform.runLater(() -> this.statusLabel.setText("\u9a71\u52a8\u4e0a\u4f20\u6210\u529f\uff0c\u6b63\u5728\u52a0\u8f7d\u9a71\u52a8\u2026\u2026"));
        JSONObject loadRes = this.currentShellService.loadJar(remotePath);
        if (loadRes.getString("status").equals("fail")) {
            throw new Exception("\u9a71\u52a8\u52a0\u8f7d\u5931\u8d25:" + loadRes.getString("msg"));
        }
        Platform.runLater(() -> {
            if (scriptType.equals("jsp")) {
                this.statusLabel.setText("\u9a71\u52a8\u52a0\u8f7d\u6210\u529f\uff0c\u8bf7\u518d\u6b21\u70b9\u51fb\u201c\u8fde\u63a5\u201d\u3002");
            }
            this.statusLabel.setText("\u9a71\u52a8\u52a0\u8f7d\u6210\u529f\u3002");
        });
    }

    private String executeSQL(Map<String, String> connParams, String sql) throws Exception {
        Platform.runLater(() -> {
            this.statusLabel.setText("\u6b63\u5728\u67e5\u8be2\uff0c\u8bf7\u7a0d\u540e\u2026\u2026");
            this.sqlText.setText(sql);
        });
        String type = connParams.get("type");
        String host = connParams.get("host");
        String port = connParams.get("port");
        String user = connParams.get("user");
        String pass = connParams.get("pass");
        String database = connParams.get("database");
        JSONObject resultObj = this.currentShellService.execSQL(type, host, port, user, pass, database, sql);
        String status = resultObj.getString("status");
        String msg = resultObj.getString("msg");
        Platform.runLater(() -> {
            if (status.equals("success")) {
                this.statusLabel.setText("\u67e5\u8be2\u5b8c\u6210\u3002");
            } else if (status.equals("fail") && !msg.equals("NoDriver")) {
                this.statusLabel.setText("\u67e5\u8be2\u5931\u8d25:" + msg);
            }
        });
        return msg;
    }

    private void fillTree(String resultText, TreeItem currentTreeItem) throws Exception {
        currentTreeItem.getChildren().clear();
        JSONArray result = new JSONArray(resultText);
        int childNums = result.length() - 1;
        String childIconPath = "";
        String childType = "";
        switch (currentTreeItem.getGraphic().getUserData().toString()) {
            case "root": {
                childIconPath = "net/rebeyond/behinder/resource/database.png";
                childType = "database";
                break;
            }
            case "database": {
                childIconPath = "net/rebeyond/behinder/resource/database_table.png";
                childType = "table";
                break;
            }
            case "table": {
                childIconPath = "net/rebeyond/behinder/resource/database_column.png";
                childType = "column";
            }
        }
        Image icon = new Image(new ByteArrayInputStream(Utils.getResourceData(childIconPath)));
        for (int i = 1; i <= childNums; ++i) {
            JSONArray row = result.getJSONArray(i);
            String childName = row.get(0).toString();
            TreeItem<String> treeItem = new TreeItem<String>(childName, new ImageView(icon));
            treeItem.getGraphic().setUserData(childType);
            treeItem.setValue(childName);
            currentTreeItem.getChildren().add(treeItem);
        }
        currentTreeItem.setExpanded(true);
    }

    private void fillTable(String resultText) throws Exception {
        JSONArray result;
        try {
            result = new JSONArray(resultText);
        } catch (Exception e) {
            throw new Exception(resultText);
        }
        if (!result.get(0).getClass().toString().equals("class org.json.JSONArray")) {
            return;
        }
        JSONArray fieldArray = result.getJSONArray(0);
        int rows = result.length() - 1;
        ObservableList tableViewColumns = FXCollections.observableArrayList();
        int i = 0;
        while (i < fieldArray.length()) {
            JSONObject field = fieldArray.getJSONObject(i);
            String fieldName = field.get("name").toString();
            TableColumn col = new TableColumn(fieldName);
            tableViewColumns.add(col);
            int valueIndex = i++;
            col.setCellValueFactory(data -> (ObservableValue)((List)data.getValue()).get(valueIndex));
        }
        this.dataTable.getColumns().setAll(tableViewColumns);
        ObservableList data2 = FXCollections.observableArrayList();
        for (int i2 = 1; i2 < rows + 1; ++i2) {
            JSONArray rowArr = result.getJSONArray(i2);
            ArrayList<SimpleStringProperty> row = new ArrayList<SimpleStringProperty>();
            for (int j = 0; j < rowArr.length(); ++j) {
                row.add(j, new SimpleStringProperty(rowArr.get(j).toString()));
            }
            data2.add(row);
        }
        this.dataTable.setItems(data2);
    }
}

