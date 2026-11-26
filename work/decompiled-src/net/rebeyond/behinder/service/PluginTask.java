/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.service;

import net.rebeyond.behinder.service.PluginService;
import net.rebeyond.behinder.service.Task;
import org.json.JSONObject;

public class PluginTask
extends Task {
    private PluginService pluginService;

    public PluginTask(String name, JSONObject paramObj) {
        super(name, paramObj);
    }

    @Override
    public void update(int progress) {
    }

    @Override
    public void stop() throws Exception {
        String pluginName = this.paramObj.getString("pluginName");
        JSONObject result = this.pluginService.stopTask(pluginName);
        if (!result.getString("status").equals("success")) {
            String errorMsg = result.getString("msg");
            throw new Exception(errorMsg);
        }
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }
}

