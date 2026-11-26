/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.awt.Button;
import java.awt.Frame;
import java.awt.Panel;
import java.awt.TextArea;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import sun.applet.AppletMessageHandler;

final class TextFrame
extends Frame {
    private static AppletMessageHandler amh = new AppletMessageHandler("textframe");

    TextFrame(int n, int n2, String string, String string2) {
        this.setTitle(string);
        TextArea textArea = new TextArea(20, 60);
        textArea.setText(string2);
        textArea.setEditable(false);
        this.add("Center", textArea);
        Panel panel = new Panel();
        this.add("South", panel);
        Button button = new Button(amh.getMessage("button.dismiss", "Dismiss"));
        panel.add(button);
        class ActionEventListener
        implements ActionListener {
            ActionEventListener() {
            }

            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                TextFrame.this.dispose();
            }
        }
        button.addActionListener(new ActionEventListener());
        this.pack();
        this.move(n, n2);
        this.setVisible(true);
        WindowAdapter windowAdapter = new WindowAdapter(){

            @Override
            public void windowClosing(WindowEvent windowEvent) {
                TextFrame.this.dispose();
            }
        };
        this.addWindowListener(windowAdapter);
    }
}

