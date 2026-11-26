/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeFieldWriter;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeOptionalMemberWriter;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeRequiredMemberWriter;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeWriter;
import com.sun.tools.doclets.internal.toolkit.ClassWriter;
import com.sun.tools.doclets.internal.toolkit.ConstantsSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.ConstructorWriter;
import com.sun.tools.doclets.internal.toolkit.EnumConstantWriter;
import com.sun.tools.doclets.internal.toolkit.FieldWriter;
import com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.MethodWriter;
import com.sun.tools.doclets.internal.toolkit.PackageSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.ProfilePackageSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.ProfileSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.PropertyWriter;
import com.sun.tools.doclets.internal.toolkit.SerializedFormWriter;
import com.sun.tools.doclets.internal.toolkit.util.ClassTree;
import com.sun.tools.javac.jvm.Profile;

public interface WriterFactory {
    public ConstantsSummaryWriter getConstantsSummaryWriter() throws Exception;

    public PackageSummaryWriter getPackageSummaryWriter(PackageDoc var1, PackageDoc var2, PackageDoc var3) throws Exception;

    public ProfileSummaryWriter getProfileSummaryWriter(Profile var1, Profile var2, Profile var3) throws Exception;

    public ProfilePackageSummaryWriter getProfilePackageSummaryWriter(PackageDoc var1, PackageDoc var2, PackageDoc var3, Profile var4) throws Exception;

    public ClassWriter getClassWriter(ClassDoc var1, ClassDoc var2, ClassDoc var3, ClassTree var4) throws Exception;

    public AnnotationTypeWriter getAnnotationTypeWriter(AnnotationTypeDoc var1, Type var2, Type var3) throws Exception;

    public MethodWriter getMethodWriter(ClassWriter var1) throws Exception;

    public AnnotationTypeFieldWriter getAnnotationTypeFieldWriter(AnnotationTypeWriter var1) throws Exception;

    public AnnotationTypeOptionalMemberWriter getAnnotationTypeOptionalMemberWriter(AnnotationTypeWriter var1) throws Exception;

    public AnnotationTypeRequiredMemberWriter getAnnotationTypeRequiredMemberWriter(AnnotationTypeWriter var1) throws Exception;

    public EnumConstantWriter getEnumConstantWriter(ClassWriter var1) throws Exception;

    public FieldWriter getFieldWriter(ClassWriter var1) throws Exception;

    public PropertyWriter getPropertyWriter(ClassWriter var1) throws Exception;

    public ConstructorWriter getConstructorWriter(ClassWriter var1) throws Exception;

    public MemberSummaryWriter getMemberSummaryWriter(ClassWriter var1, int var2) throws Exception;

    public MemberSummaryWriter getMemberSummaryWriter(AnnotationTypeWriter var1, int var2) throws Exception;

    public SerializedFormWriter getSerializedFormWriter() throws Exception;
}

