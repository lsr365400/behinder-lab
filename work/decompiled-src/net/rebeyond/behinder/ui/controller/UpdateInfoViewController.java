/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.ui.controller;

import java.net.URI;
import java.net.URLEncoder;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.web.WebView;
import net.rebeyond.behinder.core.Constants;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.dao.ShellManager;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONObject;

public class UpdateInfoViewController {
    private ShellManager shellManager;
    @FXML
    private TextArea realCmdTextArea;
    @FXML
    private TextField shellPathText;
    @FXML
    private Button realCmdBtn;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private Label statusLabel;
    @FXML
    private WebView updateInfoWebview;

    public void init(IShellService shellService, List<Thread> workList, Label statusLabel) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.initUpdateInfoView();
    }

    private void initUpdateInfoView() {
        this.checkUpdate();
    }

    private void checkUpdate() {
        Runnable runner = () -> {
            try {
                String updateInfoText = Utils.sendGetRequest("https://www.rebeyond.net/Behinder/update.htm?ver=" + URLEncoder.encode(Constants.VERSION, "utf-8"), "");
                JSONObject updateInfoObj = new JSONObject(updateInfoText);
                if (updateInfoObj.getString("needUpdate").equals("true")) {
                    String latestVersion = updateInfoObj.getString("latestVersion");
                    Platform.runLater(() -> {
                        this.statusLabel.setText("\u53d1\u73b0\u65b0\u7248\u672c\uff1a" + latestVersion + "\uff0c\u70b9\u51fb\u4e0b\u8f7d");
                        this.statusLabel.setOnMouseClicked(event -> {
                            if (this.statusLabel.getText().startsWith("\u53d1\u73b0\u65b0\u7248\u672c\uff1a")) {
                                try {
                                    Utils.openWebpage(new URI("https://github.com/rebeyond/Behinder/releases"));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                        if (updateInfoObj.has("msg")) {
                            String msg = updateInfoObj.getString("msg");
                            Utils.showInfoMessage("\u63d0\u9192", msg);
                        }
                    });
                }
                Platform.runLater(() -> this.updateInfoWebview.getEngine().loadContent(updateInfoObj.getString("body")));
            } catch (Exception e) {
                Platform.runLater(() -> this.statusLabel.setText("\u68c0\u67e5\u66f4\u65b0\u51fa\u9519\u3002"));
            }
        };
        Thread workThrad = new Thread(runner);
        this.workList.add(workThrad);
        workThrad.start();
    }
}

