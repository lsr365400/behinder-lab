/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.sg.prism;

import com.sun.javafx.geom.Vec3d;
import com.sun.javafx.sg.prism.NGLightBase;
import javafx.geometry.Point3D;

public class NGDirectionalLight
extends NGLightBase {
    private static final Point3D DEFAULT_DIRECTION = new Point3D(0.0, 0.0, 1.0);
    private Point3D direction = DEFAULT_DIRECTION;
    private final Vec3d effectiveDir = new Vec3d();

    public static Point3D getDefaultDirection() {
        return DEFAULT_DIRECTION;
    }

    public Point3D getDirection() {
        Vec3d vec3d = new Vec3d(this.direction.getX(), this.direction.getY(), this.direction.getZ());
        this.getWorldTransform().deltaTransform(vec3d, this.effectiveDir);
        return new Point3D(this.effectiveDir.x, this.effectiveDir.y, this.effectiveDir.z);
    }

    public void setDirection(Point3D point3D) {
        if (!this.direction.equals(point3D)) {
            this.direction = point3D;
            this.visualsChanged();
        }
    }
}

