/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.ui.controller;

import java.util.List;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.dao.ShellManager;
import org.json.JSONObject;

public class MemoViewController {
    private ShellManager shellManager;
    @FXML
    private TextArea memoTextArea;
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private Label statusLabel;

    public void init(IShellService shellService, List<Thread> workList, Label statusLabel, ShellManager shellManager) {
        this.currentShellService = shellService;
        this.shellEntity = shellService.getShellEntity();
        this.workList = workList;
        this.statusLabel = statusLabel;
        this.shellManager = shellManager;
        this.initMemoView();
    }

    private void initMemoView() {
        this.loadMemoContent();
        this.memoTextArea.textProperty().addListener(new ChangeListener<String>(){

            @Override
            public void changed(ObservableValue<? extends String> observableValue, String s, String memoContent) {
                try {
                    MemoViewController.this.statusLabel.setText("\u6b63\u5728\u4fdd\u5b58\u5907\u5fd8\u5f55\u2026\u2026");
                    MemoViewController.this.shellManager.updateMemo(MemoViewController.this.shellEntity.getInt("id"), memoContent);
                    MemoViewController.this.statusLabel.setText("\u5907\u5fd8\u5f55\u5df2\u81ea\u52a8\u4fdd\u5b58");
                } catch (Exception e) {
                    MemoViewController.this.statusLabel.setText("\u5907\u5fd8\u5f55\u81ea\u52a8\u4fdd\u5b58\u5931\u8d25\uff1a" + e.getMessage());
                }
            }
        });
    }

    private void loadMemoContent() {
        String memoContent = this.shellEntity.getString("memo");
        this.memoTextArea.setText(memoContent);
    }
}

