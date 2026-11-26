/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.serialver;

import java.awt.Event;
import java.awt.Frame;
import java.awt.Menu;
import java.awt.MenuBar;
import java.awt.MenuItem;
import sun.tools.serialver.Res;

class SerialVerFrame
extends Frame {
    MenuBar menu_mb;
    Menu file_m = new Menu(Res.getText("File"));
    MenuItem exit_i = new MenuItem(Res.getText("Exit"));
    private static final long serialVersionUID = -7248105987187532533L;

    SerialVerFrame() {
        super(Res.getText("SerialVersionInspector"));
        this.file_m.add(this.exit_i);
        this.menu_mb = new MenuBar();
        this.menu_mb.add(this.file_m);
    }

    @Override
    public boolean handleEvent(Event event) {
        if (event.id == 201) {
            this.exit(0);
        }
        return super.handleEvent(event);
    }

    @Override
    public boolean action(Event event, Object object) {
        if (event.target == this.exit_i) {
            this.exit(0);
        }
        return false;
    }

    void exit(int n) {
        System.exit(n);
    }
}

