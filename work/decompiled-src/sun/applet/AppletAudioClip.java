/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import com.sun.media.sound.JavaSoundAudioClip;
import java.applet.AudioClip;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

public class AppletAudioClip
implements AudioClip {
    private URL url;
    private AudioClip audioClip;
    boolean DEBUG;

    public AppletAudioClip(URL uRL) {
        block2: {
            this.url = null;
            this.audioClip = null;
            this.DEBUG = false;
            this.url = uRL;
            try {
                InputStream inputStream2 = uRL.openStream();
                this.createAppletAudioClip(inputStream2);
            } catch (IOException iOException) {
                if (!this.DEBUG) break block2;
                System.err.println("IOException creating AppletAudioClip" + iOException);
            }
        }
    }

    public AppletAudioClip(URLConnection uRLConnection) {
        block2: {
            this.url = null;
            this.audioClip = null;
            this.DEBUG = false;
            try {
                this.createAppletAudioClip(uRLConnection.getInputStream());
            } catch (IOException iOException) {
                if (!this.DEBUG) break block2;
                System.err.println("IOException creating AppletAudioClip" + iOException);
            }
        }
    }

    public AppletAudioClip(byte[] byArray) {
        block2: {
            this.url = null;
            this.audioClip = null;
            this.DEBUG = false;
            try {
                ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(byArray);
                this.createAppletAudioClip(byteArrayInputStream);
            } catch (IOException iOException) {
                if (!this.DEBUG) break block2;
                System.err.println("IOException creating AppletAudioClip " + iOException);
            }
        }
    }

    void createAppletAudioClip(InputStream inputStream2) throws IOException {
        try {
            this.audioClip = new JavaSoundAudioClip(inputStream2);
        } catch (Exception exception) {
            throw new IOException("Failed to construct the AudioClip: " + exception);
        }
    }

    @Override
    public synchronized void play() {
        if (this.audioClip != null) {
            this.audioClip.play();
        }
    }

    @Override
    public synchronized void loop() {
        if (this.audioClip != null) {
            this.audioClip.loop();
        }
    }

    @Override
    public synchronized void stop() {
        if (this.audioClip != null) {
            this.audioClip.stop();
        }
    }
}

