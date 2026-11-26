/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.payload.java.plugin;

import java.io.IOException;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class CheckAlive
implements Runnable {
    public static String ipList;
    public static String threadSize;
    private ExecutorService executorService;
    private Map<String, String> taskResult;
    private BlockingQueue targetQueue;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void run() {
        while (!this.taskResult.get("running").equals("false")) {
            int taskLine;
            try {
                taskLine = (Integer)this.targetQueue.poll(1500L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                continue;
            }
            if (taskLine == 0) {
                return;
            }
            try {
                InetAddress address = InetAddress.getByName(CheckAlive.int2ip(taskLine));
                if (!address.isReachable(3000)) continue;
                CheckAlive checkAlive = this;
                synchronized (checkAlive) {
                    this.taskResult.put("result", this.taskResult.get("result") + address.getHostAddress() + ",");
                    continue;
                }
            } catch (IOException e) {
                e.printStackTrace();
                continue;
            } finally {
                CheckAlive checkAlive = this;
                synchronized (checkAlive) {
                    if (this.targetQueue.size() == 0) {
                        this.taskResult.put("running", "false");
                    }
                }
                continue;
            }
            break;
        }
        return;
    }

    public CheckAlive(Map<String, String> taskResult, BlockingQueue targetQueue) {
        this.taskResult = taskResult;
        this.targetQueue = targetQueue;
    }

    public CheckAlive() {
    }

    public void execute(Map<String, String> taskResult) throws Exception {
        taskResult.put("running", "true");
        String[] range = ipList.split(",");
        this.targetQueue = new LinkedBlockingQueue();
        for (String singleRange : range) {
            if ((singleRange = singleRange.trim()).indexOf("-") > 0) {
                int stop = CheckAlive.ip2int(singleRange.split("-")[1]);
                for (int start = CheckAlive.ip2int(singleRange.split("-")[0]); start <= stop; ++start) {
                    this.targetQueue.add(start);
                }
                continue;
            }
            this.targetQueue.add(singleRange);
        }
        int effectThreadSize = Integer.parseInt(threadSize);
        if (effectThreadSize > this.targetQueue.size()) {
            effectThreadSize = this.targetQueue.size();
        }
        this.executorService = Executors.newFixedThreadPool(effectThreadSize);
        CheckAlive checkAlive = new CheckAlive(taskResult, this.targetQueue);
        for (int i = 0; i < effectThreadSize; ++i) {
            this.executorService.submit(checkAlive);
        }
        this.executorService.shutdown();
        this.executorService.awaitTermination(24L, TimeUnit.HOURS);
        taskResult.put("running", "false");
    }

    private static int ip2int(String ip) throws UnknownHostException {
        int result = 0;
        InetAddress addr = InetAddress.getByName(ip);
        for (byte b : addr.getAddress()) {
            result = result << 8 | b & 0xFF;
        }
        return result;
    }

    private static String int2ip(int value) throws UnknownHostException {
        byte[] bytes = BigInteger.valueOf(value).toByteArray();
        InetAddress address = InetAddress.getByAddress(bytes);
        return address.getHostAddress();
    }
}

