/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.formats.html.AnnotationTypeFieldWriterImpl;
import com.sun.tools.doclets.formats.html.AnnotationTypeOptionalMemberWriterImpl;
import com.sun.tools.doclets.formats.html.AnnotationTypeRequiredMemberWriterImpl;
import com.sun.tools.doclets.formats.html.AnnotationTypeWriterImpl;
import com.sun.tools.doclets.formats.html.ClassWriterImpl;
import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.ConstantsSummaryWriterImpl;
import com.sun.tools.doclets.formats.html.ConstructorWriterImpl;
import com.sun.tools.doclets.formats.html.EnumConstantWriterImpl;
import com.sun.tools.doclets.formats.html.FieldWriterImpl;
import com.sun.tools.doclets.formats.html.MethodWriterImpl;
import com.sun.tools.doclets.formats.html.NestedClassWriterImpl;
import com.sun.tools.doclets.formats.html.PackageWriterImpl;
import com.sun.tools.doclets.formats.html.ProfilePackageWriterImpl;
import com.sun.tools.doclets.formats.html.ProfileWriterImpl;
import com.sun.tools.doclets.formats.html.PropertyWriterImpl;
import com.sun.tools.doclets.formats.html.SerializedFormWriterImpl;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeFieldWriter;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeOptionalMemberWriter;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeRequiredMemberWriter;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeWriter;
import com.sun.tools.doclets.internal.toolkit.ClassWriter;
import com.sun.tools.doclets.internal.toolkit.ConstantsSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.PackageSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.ProfilePackageSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.ProfileSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.SerializedFormWriter;
import com.sun.tools.doclets.internal.toolkit.WriterFactory;
import com.sun.tools.doclets.internal.toolkit.util.ClassTree;
import com.sun.tools.javac.jvm.Profile;
import java.io.IOException;

public class WriterFactoryImpl
implements WriterFactory {
    private final ConfigurationImpl configuration;

    public WriterFactoryImpl(ConfigurationImpl configurationImpl) {
        this.configuration = configurationImpl;
    }

    @Override
    public ConstantsSummaryWriter getConstantsSummaryWriter() throws Exception {
        return new ConstantsSummaryWriterImpl(this.configuration);
    }

    @Override
    public PackageSummaryWriter getPackageSummaryWriter(PackageDoc packageDoc, PackageDoc packageDoc2, PackageDoc packageDoc3) throws Exception {
        return new PackageWriterImpl(this.configuration, packageDoc, packageDoc2, packageDoc3);
    }

    @Override
    public ProfileSummaryWriter getProfileSummaryWriter(Profile profile, Profile profile2, Profile profile3) throws Exception {
        return new ProfileWriterImpl(this.configuration, profile, profile2, profile3);
    }

    @Override
    public ProfilePackageSummaryWriter getProfilePackageSummaryWriter(PackageDoc packageDoc, PackageDoc packageDoc2, PackageDoc packageDoc3, Profile profile) throws Exception {
        return new ProfilePackageWriterImpl(this.configuration, packageDoc, packageDoc2, packageDoc3, profile);
    }

    @Override
    public ClassWriter getClassWriter(ClassDoc classDoc, ClassDoc classDoc2, ClassDoc classDoc3, ClassTree classTree) throws IOException {
        return new ClassWriterImpl(this.configuration, classDoc, classDoc2, classDoc3, classTree);
    }

    @Override
    public AnnotationTypeWriter getAnnotationTypeWriter(AnnotationTypeDoc annotationTypeDoc, Type type, Type type2) throws Exception {
        return new AnnotationTypeWriterImpl(this.configuration, annotationTypeDoc, type, type2);
    }

    @Override
    public AnnotationTypeFieldWriter getAnnotationTypeFieldWriter(AnnotationTypeWriter annotationTypeWriter) throws Exception {
        return new AnnotationTypeFieldWriterImpl((SubWriterHolderWriter)((Object)annotationTypeWriter), annotationTypeWriter.getAnnotationTypeDoc());
    }

    @Override
    public AnnotationTypeOptionalMemberWriter getAnnotationTypeOptionalMemberWriter(AnnotationTypeWriter annotationTypeWriter) throws Exception {
        return new AnnotationTypeOptionalMemberWriterImpl((SubWriterHolderWriter)((Object)annotationTypeWriter), annotationTypeWriter.getAnnotationTypeDoc());
    }

    @Override
    public AnnotationTypeRequiredMemberWriter getAnnotationTypeRequiredMemberWriter(AnnotationTypeWriter annotationTypeWriter) throws Exception {
        return new AnnotationTypeRequiredMemberWriterImpl((SubWriterHolderWriter)((Object)annotationTypeWriter), annotationTypeWriter.getAnnotationTypeDoc());
    }

    @Override
    public EnumConstantWriterImpl getEnumConstantWriter(ClassWriter classWriter) throws Exception {
        return new EnumConstantWriterImpl((SubWriterHolderWriter)((Object)classWriter), classWriter.getClassDoc());
    }

    @Override
    public FieldWriterImpl getFieldWriter(ClassWriter classWriter) throws Exception {
        return new FieldWriterImpl((SubWriterHolderWriter)((Object)classWriter), classWriter.getClassDoc());
    }

    @Override
    public PropertyWriterImpl getPropertyWriter(ClassWriter classWriter) throws Exception {
        return new PropertyWriterImpl((SubWriterHolderWriter)((Object)classWriter), classWriter.getClassDoc());
    }

    @Override
    public MethodWriterImpl getMethodWriter(ClassWriter classWriter) throws Exception {
        return new MethodWriterImpl((SubWriterHolderWriter)((Object)classWriter), classWriter.getClassDoc());
    }

    @Override
    public ConstructorWriterImpl getConstructorWriter(ClassWriter classWriter) throws Exception {
        return new ConstructorWriterImpl((SubWriterHolderWriter)((Object)classWriter), classWriter.getClassDoc());
    }

    @Override
    public MemberSummaryWriter getMemberSummaryWriter(ClassWriter classWriter, int n) throws Exception {
        switch (n) {
            case 3: {
                return this.getConstructorWriter(classWriter);
            }
            case 1: {
                return this.getEnumConstantWriter(classWriter);
            }
            case 2: {
                return this.getFieldWriter(classWriter);
            }
            case 8: {
                return this.getPropertyWriter(classWriter);
            }
            case 0: {
                return new NestedClassWriterImpl((SubWriterHolderWriter)((Object)classWriter), classWriter.getClassDoc());
            }
            case 4: {
                return this.getMethodWriter(classWriter);
            }
        }
        return null;
    }

    @Override
    public MemberSummaryWriter getMemberSummaryWriter(AnnotationTypeWriter annotationTypeWriter, int n) throws Exception {
        switch (n) {
            case 5: {
                return (AnnotationTypeFieldWriterImpl)this.getAnnotationTypeFieldWriter(annotationTypeWriter);
            }
            case 6: {
                return (AnnotationTypeOptionalMemberWriterImpl)this.getAnnotationTypeOptionalMemberWriter(annotationTypeWriter);
            }
            case 7: {
                return (AnnotationTypeRequiredMemberWriterImpl)this.getAnnotationTypeRequiredMemberWriter(annotationTypeWriter);
            }
        }
        return null;
    }

    @Override
    public SerializedFormWriter getSerializedFormWriter() throws Exception {
        return new SerializedFormWriterImpl(this.configuration);
    }
}

