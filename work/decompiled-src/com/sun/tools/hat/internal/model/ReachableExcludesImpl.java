/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.ReachableExcludes;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Hashtable;

public class ReachableExcludesImpl
implements ReachableExcludes {
    private File excludesFile;
    private long lastModified;
    private Hashtable methods;

    public ReachableExcludesImpl(File file) {
        this.excludesFile = file;
        this.readFile();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void readFileIfNeeded() {
        if (this.excludesFile.lastModified() != this.lastModified) {
            ReachableExcludesImpl reachableExcludesImpl = this;
            synchronized (reachableExcludesImpl) {
                if (this.excludesFile.lastModified() != this.lastModified) {
                    this.readFile();
                }
            }
        }
    }

    private void readFile() {
        long l = this.excludesFile.lastModified();
        Hashtable<String, String> hashtable = new Hashtable<String, String>();
        try {
            String string;
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(this.excludesFile)));
            while ((string = bufferedReader.readLine()) != null) {
                hashtable.put(string, string);
            }
            this.lastModified = l;
            this.methods = hashtable;
        } catch (IOException iOException) {
            System.out.println("Error reading " + this.excludesFile + ":  " + iOException);
        }
    }

    @Override
    public boolean isExcluded(String string) {
        this.readFileIfNeeded();
        return this.methods.get(string) != null;
    }
}

