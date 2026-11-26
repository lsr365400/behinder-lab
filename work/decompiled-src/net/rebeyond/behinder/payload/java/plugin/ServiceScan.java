/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.payload.java.plugin;

import java.io.Closeable;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.UnsupportedEncodingException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ServiceScan
implements Runnable {
    public static String hostList;
    public static String portList;
    public static String probeFilePath;
    public static String threadSize;
    private BlockingQueue blockingQueue = new LinkedBlockingQueue();
    private Map<String, Object> taskResult;
    public static List probeArr;
    private static int SOCKET_READ_TIME_OUT;
    private static int SOCKET_NULL_PROBE_READ_TIME_OUT;

    public ServiceScan(BlockingQueue blockingQueue, Map<String, Object> taskResult) {
        this.blockingQueue = blockingQueue;
        this.taskResult = taskResult;
    }

    public ServiceScan() {
    }

    public void dispatch() {
        portList = this.extendPorts(portList);
        for (String host : hostList.split(",")) {
            for (String port : portList.split(",")) {
                String taskLine = host.trim() + ":" + port.trim();
                try {
                    this.blockingQueue.put(taskLine);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void execute(Map<String, Object> taskResult) throws Exception {
        this.dispatch();
        try {
            this.initProbes();
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("\u670d\u52a1\u6307\u7eb9\u521d\u59cb\u5316\u5f02\u5e38:" + e.getMessage());
        }
        ArrayList serviceList = new ArrayList();
        taskResult.put("running", "true");
        taskResult.put("result", serviceList);
        int taskQueueSize = this.blockingQueue.size();
        ExecutorService executorService = Executors.newCachedThreadPool();
        int threadSizeInt = Integer.parseInt(threadSize);
        if (threadSizeInt > taskQueueSize) {
            threadSizeInt = taskQueueSize;
        }
        ServiceScan serviceScan = new ServiceScan(this.blockingQueue, taskResult);
        for (int i = 0; i < threadSizeInt; ++i) {
            executorService.submit(serviceScan);
        }
        executorService.shutdown();
        executorService.awaitTermination(24L, TimeUnit.HOURS);
        taskResult.put("running", "false");
    }

    private void initProbes() throws Exception {
        FileInputStream fis = new FileInputStream(probeFilePath);
        ObjectInputStream ois = new ObjectInputStream(fis);
        probeArr = (List)ois.readObject();
        ois.close();
        fis.close();
    }

    public static void main(String[] args2) throws Exception {
        ServiceScan serviceScan = new ServiceScan();
    }

    private void sendChallenge(Closeable socket, SocketAddress socketAddress, byte[] data) throws IOException {
        if (socket instanceof Socket) {
            this.sendChallengeTCP((Socket)socket, data);
        } else {
            this.sendChallengeUDP((DatagramSocket)socket, socketAddress, data);
        }
    }

    private String readResponse(Closeable socket) throws IOException {
        if (socket instanceof Socket) {
            return this.readResponseTCP((Socket)socket);
        }
        return this.readResponseUDP((DatagramSocket)socket);
    }

    private void sendChallengeTCP(Socket socket, byte[] data) throws IOException {
        socket.getOutputStream().write(data);
        socket.getOutputStream().flush();
    }

    private void sendChallengeUDP(DatagramSocket socket, SocketAddress socketAddress, byte[] data) throws IOException {
        DatagramPacket sendPacket = new DatagramPacket(data, data.length, socketAddress);
        socket.send(sendPacket);
    }

    private String readResponseTCP(Socket socket) throws IOException {
        byte[] buf = new byte[10240];
        int length = socket.getInputStream().read(buf);
        String content = new String(buf, 0, length, "ISO-8859-1");
        return content;
    }

    private String readResponseUDP(DatagramSocket socket) throws IOException {
        byte[] buf = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(buf, buf.length);
        socket.receive(receivePacket);
        int length = receivePacket.getLength();
        String content = null;
        try {
            content = new String(buf, 0, length, "ISO-8859-1");
        } catch (Exception e) {
            e.printStackTrace();
        } catch (Error r) {
            r.printStackTrace();
        }
        return content;
    }

    private Map<String, String> checkProbe(Closeable socket, SocketAddress socketAddress, Map<String, Object> probe) throws Exception {
        HashMap<String, String> result = new HashMap<String, String>();
        result.put("status", "fail");
        String challenge = probe.get("challenge").toString();
        List matchArr = (List)probe.get("matches");
        if (challenge.length() > 1) {
            byte[] data = this.warpChallenge(challenge);
            this.sendChallenge(socket, socketAddress, data);
        }
        String content = this.readResponse(socket);
        result.put("banner", content);
        for (int i = 0; i < matchArr.size(); ++i) {
            Map matchObj = (Map)matchArr.get(i);
            String regex = matchObj.get("regex").toString();
            String option = matchObj.get("option").toString();
            try {
                Pattern pattern = null;
                pattern = option.equals("i") ? Pattern.compile(regex, 2) : (option.equals("s") ? Pattern.compile(regex, 32) : (option.equals("si") || option.equals("is") ? Pattern.compile(regex, 34) : Pattern.compile(regex)));
                Matcher matcher = pattern.matcher(content);
                if (!matcher.find()) continue;
                result.put("status", "success");
                result.put("service", matchObj.get("service").toString());
                result.put("version", this.fillVersion(matcher, (Map)matchObj.get("version")));
                return result;
            } catch (Exception exception) {
                // empty catch block
            }
        }
        return result;
    }

    private byte[] warpChallenge(String challenge) throws UnsupportedEncodingException {
        challenge = challenge.replace("\\r", "\r").replace("\\n", "\n");
        Pattern pattern = Pattern.compile("\\\\x([0-9a-fA-F]{2})");
        Matcher matcher = pattern.matcher(challenge);
        while (matcher.find()) {
            String hex = matcher.group(1);
            int c = Integer.parseInt(hex, 16);
            try {
                challenge = challenge.replace("\\x" + hex, new String(new byte[]{(byte)c}, "ISO-8859-1"));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }
        return challenge.getBytes("ISO-8859-1");
    }

    private List buildProbeIndexList(List probeArr, int port) {
        ArrayList<Integer> result = new ArrayList<Integer>();
        for (int i = 0; i < probeArr.size(); ++i) {
            Map probeObj = (Map)probeArr.get(i);
            if (probeObj.containsKey("ports") || probeObj.containsKey("sslports")) {
                String ports = "," + probeObj.get("ports") + "," + probeObj.get("sslports") + ",";
                if ((ports = this.extendPorts(ports)).indexOf("," + port + ",") >= 0) {
                    result.add(0, i);
                    continue;
                }
            }
            result.add(i);
        }
        return result;
    }

    private String extendPorts(String portList) {
        if (portList.indexOf("-") > 0) {
            Pattern pattern = Pattern.compile("(\\d*)-(\\d*)");
            Matcher matcher = pattern.matcher(portList);
            while (matcher.find()) {
                int stop = Integer.parseInt(matcher.group(2));
                StringBuilder sb = new StringBuilder();
                for (int start = Integer.parseInt(matcher.group(1)); start <= stop; ++start) {
                    sb.append(start + ",");
                }
                portList = portList.replace(matcher.group(), sb.toString());
            }
        }
        return portList;
    }

    private String fillVersion(Matcher matcher, Map<String, String> versionObj) {
        for (String key : versionObj.keySet()) {
            String value = versionObj.get(key).toString();
            int index = value.indexOf("$");
            if (index < 0) continue;
            Pattern pattern = Pattern.compile("\\$(\\d*)");
            Matcher m = pattern.matcher(value);
            while (m.find()) {
                int seq = Integer.parseInt(m.group(1));
                value = value.replace("$" + m.group(1), matcher.group(seq));
                versionObj.put(key, value);
            }
        }
        return versionObj.toString();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void run() {
        while (!this.taskResult.get("running").equals("false")) {
            String taskLine = null;
            try {
                taskLine = (String)this.blockingQueue.poll(1500L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                continue;
            }
            if (taskLine == null) {
                return;
            }
            String host = taskLine.split(":")[0];
            int port = Integer.parseInt(taskLine.split(":")[1]);
            InetSocketAddress socketAddress = new InetSocketAddress(host, port);
            List probeIndexList = this.buildProbeIndexList(probeArr, port);
            try {
                Socket nullProbeSocket = null;
                DatagramSocket udpSocket = null;
                String finalBanner = "";
                Iterator iterator2 = probeIndexList.iterator();
                while (iterator2.hasNext()) {
                    Map<String, String> result;
                    int index = (Integer)iterator2.next();
                    Map probeObj = (Map)probeArr.get(index);
                    String type = probeObj.get("type").toString();
                    if (type.equals("TCP")) {
                        Socket tcpSocket;
                        if (nullProbeSocket == null) {
                            tcpSocket = new Socket();
                            tcpSocket.connect(socketAddress);
                        } else {
                            tcpSocket = nullProbeSocket;
                        }
                        if (probeObj.get("name").equals("NULL")) {
                            nullProbeSocket = tcpSocket;
                            tcpSocket.setSoTimeout(SOCKET_NULL_PROBE_READ_TIME_OUT);
                        } else {
                            tcpSocket.setSoTimeout(SOCKET_READ_TIME_OUT);
                            nullProbeSocket = null;
                        }
                        try {
                            result = this.checkProbe(tcpSocket, null, probeObj);
                            result.put("type", "tcp");
                            if (result.get("status").equals("success")) {
                                result.put("host", socketAddress.getHostString());
                                result.put("port", socketAddress.getPort() + "");
                                ServiceScan serviceScan = this;
                                synchronized (serviceScan) {
                                    ((List)this.taskResult.get("result")).add(result);
                                }
                                System.out.println("[!]Found Service:" + result.get("service") + result.get("version") + socketAddress);
                                return;
                            }
                            if (result.get("banner").equals("")) continue;
                            finalBanner = result.get("banner");
                        } catch (Exception exception) {
                            if (!(exception instanceof SocketTimeoutException)) continue;
                        }
                        continue;
                    }
                    udpSocket = new DatagramSocket();
                    udpSocket.setSoTimeout(SOCKET_READ_TIME_OUT);
                    try {
                        result = this.checkProbe(udpSocket, socketAddress, probeObj);
                        result.put("type", "udp");
                        if (result.get("status").equals("success")) {
                            result.put("host", socketAddress.getHostString());
                            result.put("port", socketAddress.getPort() + "");
                            ServiceScan serviceScan = this;
                            synchronized (serviceScan) {
                                ((List)this.taskResult.get("result")).add(result);
                            }
                            System.out.println("[!]Found Service:" + result.get("service") + result.get("version") + socketAddress);
                            return;
                        }
                        if (result.get("banner").equals("")) continue;
                        finalBanner = result.get("banner");
                    } catch (Exception exception) {
                        if (!(exception instanceof SocketTimeoutException)) continue;
                    }
                }
                HashMap<String, String> fallBackResult = new HashMap<String, String>();
                fallBackResult.put("status", "fail");
                fallBackResult.put("banner", finalBanner);
                fallBackResult.put("host", socketAddress.getHostString());
                fallBackResult.put("port", socketAddress.getPort() + "");
                ServiceScan serviceScan = this;
                synchronized (serviceScan) {
                    ((List)this.taskResult.get("result")).add(fallBackResult);
                    continue;
                }
            } catch (Exception exception) {
                continue;
            }
            break;
        }
        return;
    }

    static {
        SOCKET_READ_TIME_OUT = 5000;
        SOCKET_NULL_PROBE_READ_TIME_OUT = 6000;
    }
}

