/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.awt.Button;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.Frame;
import java.awt.Label;
import java.awt.Panel;
import java.awt.Rectangle;

class AppletPropsErrorDialog
extends Dialog {
    public AppletPropsErrorDialog(Frame frame, String string, String string2, String string3) {
        super(frame, string, true);
        Panel panel = new Panel();
        this.add("Center", new Label(string2));
        panel.add(new Button(string3));
        this.add("South", panel);
        this.pack();
        Dimension dimension = this.size();
        Rectangle rectangle = frame.bounds();
        this.move(rectangle.x + (rectangle.width - dimension.width) / 2, rectangle.y + (rectangle.height - dimension.height) / 2);
    }

    @Override
    public boolean action(Event event, Object object) {
        this.hide();
        this.dispose();
        return true;
    }
}

