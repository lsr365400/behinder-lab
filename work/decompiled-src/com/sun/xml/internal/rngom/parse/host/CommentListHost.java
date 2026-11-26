/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.parse.host;

import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.CommentList;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.parse.host.Base;
import com.sun.xml.internal.rngom.parse.host.LocationHost;

class CommentListHost
extends Base
implements CommentList {
    final CommentList lhs;
    final CommentList rhs;

    CommentListHost(CommentList lhs, CommentList rhs) {
        this.lhs = lhs;
        this.rhs = rhs;
    }

    public void addComment(String value, Location _loc) throws BuildException {
        LocationHost loc = this.cast(_loc);
        if (this.lhs != null) {
            this.lhs.addComment(value, loc.lhs);
        }
        if (this.rhs != null) {
            this.rhs.addComment(value, loc.rhs);
        }
    }
}

