/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.rebeyond.behinder.core.IShellService;
import net.rebeyond.behinder.service.callback.ICallBack;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONObject;

public class FileService {
    private IShellService currentShellService;
    private JSONObject shellEntity;
    private List<Thread> workList;
    private static int UPLOAD_BLOCK_SIZE = 30720;
    private static int DOWNLOAD_BLOCK_SIZE = 0x100000;
    private static int THREAD_NUM = 10;

    public FileService(IShellService shellService, JSONObject shellEntity, List<Thread> workList) {
        this.currentShellService = shellService;
        this.shellEntity = shellEntity;
        this.workList = workList;
    }

    public void uploadFile(String localFilePath, String remoteFilePath, ICallBack callBack) throws Exception {
        File file = new File(localFilePath);
        long blockCount = file.length() / (long)UPLOAD_BLOCK_SIZE;
        long remainSize = file.length() % (long)UPLOAD_BLOCK_SIZE;
        if (remainSize > 0L) {
            ++blockCount;
        }
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_NUM);
        FileInputStream fis = new FileInputStream(localFilePath);
        FileChannel fileChannel = fis.getChannel();
        ArrayList errList = new ArrayList();
        HashSet errorMsg = new HashSet();
        int[] currentCount = new int[]{0};
        int i = 0;
        while ((long)i < blockCount) {
            int finalI = i++;
            long finalBlockCount = blockCount;
            Runnable runner = () -> {
                try {
                    int size;
                    ByteBuffer byteBuffer = ByteBuffer.allocate(UPLOAD_BLOCK_SIZE);
                    FileChannel fileChannel2 = fileChannel;
                    synchronized (fileChannel2) {
                        fileChannel.position(finalI * UPLOAD_BLOCK_SIZE);
                        size = fileChannel.read(byteBuffer);
                    }
                    JSONObject responseObj = this.currentShellService.uploadFilePart(remoteFilePath, Arrays.copyOfRange(byteBuffer.array(), 0, size), finalI, UPLOAD_BLOCK_SIZE);
                    String status = responseObj.getString("status");
                    String msg = responseObj.getString("msg");
                    if (!status.equals("success")) {
                        errorMsg.add(msg);
                        executorService.shutdownNow();
                        return;
                    }
                    currentCount[0] = currentCount[0] + 1;
                    String progress = Utils.getPercent(currentCount[0], (int)finalBlockCount);
                    callBack.onSuccess("success", progress);
                } catch (SocketTimeoutException e) {
                    errList.add(finalI);
                } catch (SocketException e) {
                    errList.add(finalI);
                } catch (Exception e) {
                    errList.add(finalI);
                    e.printStackTrace();
                }
            };
            executorService.submit(runner);
        }
        while (errList.size() > 0) {
            int finalI = (Integer)errList.get(0);
            long finalBlockCount = blockCount;
            Runnable runner = () -> {
                try {
                    int size;
                    ByteBuffer byteBuffer = ByteBuffer.allocate(UPLOAD_BLOCK_SIZE);
                    FileChannel fileChannel2 = fileChannel;
                    synchronized (fileChannel2) {
                        fileChannel.position(finalI * UPLOAD_BLOCK_SIZE);
                        size = fileChannel.read(byteBuffer);
                    }
                    JSONObject responseObj = this.currentShellService.uploadFilePart(remoteFilePath, Arrays.copyOfRange(byteBuffer.array(), 0, size), finalI, UPLOAD_BLOCK_SIZE);
                    String status = responseObj.getString("status");
                    String msg = responseObj.getString("msg");
                    if (!status.equals("success")) {
                        errorMsg.add(msg);
                        executorService.shutdownNow();
                        return;
                    }
                    currentCount[0] = currentCount[0] + 1;
                    String progress = Utils.getPercent(currentCount[0], (int)finalBlockCount);
                    callBack.onSuccess("success", progress);
                } catch (SocketTimeoutException e) {
                    e.printStackTrace();
                    errList.add(finalI);
                } catch (SocketException e) {
                    e.printStackTrace();
                    errList.add(finalI);
                } catch (Exception e) {
                    errList.add(finalI);
                    e.printStackTrace();
                }
            };
            executorService.submit(runner);
        }
        executorService.shutdown();
        executorService.awaitTermination(24L, TimeUnit.HOURS);
        fis.close();
        if (errorMsg.size() > 0) {
            throw new Exception((String)errorMsg.iterator().next());
        }
        try {
            String localHash = Utils.getFileMD5(localFilePath);
            JSONObject resObj = this.currentShellService.checkFileHash(remoteFilePath, localHash);
            if (!resObj.getString("status").equals("success")) {
                throw new Exception("\u54c8\u5e0c\u4e0d\u5339\u914d");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void downloadFile(String localFilePath, String remoteFilePath, long remoteFileSize, ICallBack callBack) throws Exception {
        long blockCount = remoteFileSize / (long)DOWNLOAD_BLOCK_SIZE;
        long remainSize = remoteFileSize % (long)DOWNLOAD_BLOCK_SIZE;
        if (remainSize > 0L) {
            ++blockCount;
        }
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_NUM);
        FileOutputStream fos = new FileOutputStream(localFilePath);
        FileChannel fileChannel = fos.getChannel();
        HashSet errorMsg = new HashSet();
        ArrayList errList = new ArrayList();
        int[] currentCount = new int[]{0};
        int i = 0;
        while ((long)i < blockCount) {
            int finalI = i++;
            long finalBlockCount = blockCount;
            Runnable runner = () -> {
                block8: {
                    try {
                        JSONObject responseObj = this.currentShellService.downFilePart(remoteFilePath, finalI, DOWNLOAD_BLOCK_SIZE);
                        String status = responseObj.getString("status");
                        String msg = responseObj.getString("msg");
                        if (status.equals("success")) {
                            byte[] content = Base64.getDecoder().decode(msg);
                            currentCount[0] = currentCount[0] + 1;
                            String progress = Utils.getPercent(currentCount[0], (int)finalBlockCount);
                            callBack.onSuccess("success", progress);
                            FileChannel fileChannel2 = fileChannel;
                            synchronized (fileChannel2) {
                                fileChannel.position((long)finalI * (long)DOWNLOAD_BLOCK_SIZE);
                                fileChannel.write(ByteBuffer.wrap(content));
                                break block8;
                            }
                        }
                        executorService.shutdownNow();
                        errorMsg.add(msg);
                    } catch (SocketTimeoutException e) {
                        errList.add(finalI);
                    } catch (SocketException e) {
                        errList.add(finalI);
                    } catch (Exception e) {
                        errList.add(finalI);
                        e.printStackTrace();
                    }
                }
            };
            executorService.submit(runner);
        }
        while (errList.size() > 0) {
            int finalI = (Integer)errList.get(0);
            long finalBlockCount = blockCount;
            Runnable runner = () -> {
                try {
                    JSONObject responseObj = this.currentShellService.downFilePart(remoteFilePath, finalI, DOWNLOAD_BLOCK_SIZE);
                    String status = responseObj.getString("status");
                    String msg = responseObj.getString("msg");
                    if (status.equals("success")) {
                        byte[] content = Base64.getDecoder().decode(msg);
                        currentCount[0] = currentCount[0] + 1;
                        String progress = Utils.getPercent(currentCount[0], (int)finalBlockCount);
                        callBack.onSuccess("success", progress);
                        FileChannel fileChannel2 = fileChannel;
                        synchronized (fileChannel2) {
                            fileChannel.position((long)finalI * (long)DOWNLOAD_BLOCK_SIZE);
                            fileChannel.write(ByteBuffer.wrap(content));
                        }
                    } else {
                        executorService.shutdownNow();
                        errorMsg.add(msg);
                        return;
                    }
                    errList.remove(finalI);
                } catch (SocketTimeoutException e) {
                    return;
                } catch (SocketException e) {
                    errList.add(finalI);
                } catch (Exception e) {
                    errList.add(finalI);
                    e.printStackTrace();
                }
            };
            executorService.submit(runner);
        }
        executorService.shutdown();
        executorService.awaitTermination(24L, TimeUnit.HOURS);
        fos.close();
        if (errorMsg.size() > 0) {
            throw new Exception((String)errorMsg.iterator().next());
        }
        try {
            String localHash = Utils.getFileMD5(localFilePath);
            JSONObject resObj = this.currentShellService.checkFileHash(remoteFilePath, localHash);
            if (!resObj.getString("status").equals("success")) {
                throw new Exception("\u54c8\u5e0c\u4e0d\u5339\u914d");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args2) {
    }
}

