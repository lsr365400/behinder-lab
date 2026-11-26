/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.service;

import java.util.ArrayList;
import java.util.List;
import net.rebeyond.behinder.service.Task;
import org.json.JSONObject;

public class ThreadTask
extends Task {
    private List<Thread> threadList = new ArrayList<Thread>();

    public ThreadTask(String name, JSONObject paramObj) {
        super(name, paramObj);
    }

    @Override
    public void update(int progress) {
    }

    @Override
    public void stop() throws Exception {
        for (Thread thread2 : this.threadList) {
            thread2.stop();
        }
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }
}

