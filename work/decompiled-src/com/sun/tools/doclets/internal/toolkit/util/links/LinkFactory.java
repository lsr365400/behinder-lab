/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util.links;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.links.LinkInfo;

public abstract class LinkFactory {
    protected abstract Content newContent();

    public Content getLink(LinkInfo linkInfo) {
        if (linkInfo.type != null) {
            Object object;
            Type type = linkInfo.type;
            Object object2 = this.newContent();
            if (type.isPrimitive()) {
                ((Content)object2).addContent(type.typeName());
            } else {
                Object object3;
                if (type.asAnnotatedType() != null && type.dimension().length() == 0) {
                    ((Content)object2).addContent(this.getTypeAnnotationLinks(linkInfo));
                    linkInfo.type = type.asAnnotatedType().underlyingType();
                    ((Content)object2).addContent(this.getLink(linkInfo));
                    return object2;
                }
                if (type.asWildcardType() != null) {
                    linkInfo.isTypeBound = true;
                    ((Content)object2).addContent("?");
                    object = type.asWildcardType();
                    object3 = object.extendsBounds();
                    for (int i = 0; i < ((Type[])object3).length; ++i) {
                        ((Content)object2).addContent(i > 0 ? ", " : " extends ");
                        this.setBoundsLinkInfo(linkInfo, object3[i]);
                        ((Content)object2).addContent(this.getLink(linkInfo));
                    }
                    Type[] typeArray = object.superBounds();
                    for (int i = 0; i < typeArray.length; ++i) {
                        ((Content)object2).addContent(i > 0 ? ", " : " super ");
                        this.setBoundsLinkInfo(linkInfo, typeArray[i]);
                        ((Content)object2).addContent(this.getLink(linkInfo));
                    }
                } else if (type.asTypeVariable() != null) {
                    ((Content)object2).addContent(this.getTypeAnnotationLinks(linkInfo));
                    linkInfo.isTypeBound = true;
                    object = type.asTypeVariable().owner();
                    if (!linkInfo.excludeTypeParameterLinks && object instanceof ClassDoc) {
                        linkInfo.classDoc = (ClassDoc)object;
                        object3 = this.newContent();
                        ((Content)object3).addContent(type.typeName());
                        linkInfo.label = object3;
                        ((Content)object2).addContent(this.getClassLink(linkInfo));
                    } else {
                        ((Content)object2).addContent(type.typeName());
                    }
                    object3 = type.asTypeVariable().bounds();
                    if (!linkInfo.excludeTypeBounds) {
                        linkInfo.excludeTypeBounds = true;
                        for (int i = 0; i < ((Object)object3).length; ++i) {
                            ((Content)object2).addContent(i > 0 ? " & " : " extends ");
                            this.setBoundsLinkInfo(linkInfo, (Type)object3[i]);
                            ((Content)object2).addContent(this.getLink(linkInfo));
                        }
                    }
                } else if (type.asClassDoc() != null) {
                    if (linkInfo.isTypeBound && linkInfo.excludeTypeBoundsLinks) {
                        ((Content)object2).addContent(type.typeName());
                        ((Content)object2).addContent(this.getTypeParameterLinks(linkInfo));
                        return object2;
                    }
                    linkInfo.classDoc = type.asClassDoc();
                    object2 = this.newContent();
                    ((Content)object2).addContent(this.getClassLink(linkInfo));
                    if (linkInfo.includeTypeAsSepLink) {
                        ((Content)object2).addContent(this.getTypeParameterLinks(linkInfo, false));
                    }
                }
            }
            if (linkInfo.isVarArg) {
                if (type.dimension().length() > 2) {
                    ((Content)object2).addContent(type.dimension().substring(2));
                }
                ((Content)object2).addContent("...");
            } else {
                while (type != null && type.dimension().length() > 0) {
                    if (type.asAnnotatedType() != null) {
                        linkInfo.type = type;
                        ((Content)object2).addContent(" ");
                        ((Content)object2).addContent(this.getTypeAnnotationLinks(linkInfo));
                        ((Content)object2).addContent("[]");
                        type = type.asAnnotatedType().underlyingType().getElementType();
                        continue;
                    }
                    ((Content)object2).addContent("[]");
                    type = type.getElementType();
                }
                linkInfo.type = type;
                object = this.newContent();
                ((Content)object).addContent(this.getTypeAnnotationLinks(linkInfo));
                ((Content)object).addContent((Content)object2);
                object2 = object;
            }
            return object2;
        }
        if (linkInfo.classDoc != null) {
            Content content = this.newContent();
            content.addContent(this.getClassLink(linkInfo));
            if (linkInfo.includeTypeAsSepLink) {
                content.addContent(this.getTypeParameterLinks(linkInfo, false));
            }
            return content;
        }
        return null;
    }

    private void setBoundsLinkInfo(LinkInfo linkInfo, Type type) {
        linkInfo.classDoc = null;
        linkInfo.label = null;
        linkInfo.type = type;
    }

    protected abstract Content getClassLink(LinkInfo var1);

    protected abstract Content getTypeParameterLink(LinkInfo var1, Type var2);

    protected abstract Content getTypeAnnotationLink(LinkInfo var1, AnnotationDesc var2);

    public Content getTypeParameterLinks(LinkInfo linkInfo) {
        return this.getTypeParameterLinks(linkInfo, true);
    }

    public Content getTypeParameterLinks(LinkInfo linkInfo, boolean bl) {
        Type[] typeArray;
        Content content = this.newContent();
        if (linkInfo.executableMemberDoc != null) {
            typeArray = linkInfo.executableMemberDoc.typeParameters();
        } else if (linkInfo.type != null && linkInfo.type.asParameterizedType() != null) {
            typeArray = linkInfo.type.asParameterizedType().typeArguments();
        } else if (linkInfo.classDoc != null) {
            typeArray = linkInfo.classDoc.typeParameters();
        } else {
            return content;
        }
        if ((linkInfo.includeTypeInClassLinkLabel && bl || linkInfo.includeTypeAsSepLink && !bl) && typeArray.length > 0) {
            content.addContent("<");
            for (int i = 0; i < typeArray.length; ++i) {
                if (i > 0) {
                    content.addContent(",");
                }
                content.addContent(this.getTypeParameterLink(linkInfo, typeArray[i]));
            }
            content.addContent(">");
        }
        return content;
    }

    public Content getTypeAnnotationLinks(LinkInfo linkInfo) {
        Content content = this.newContent();
        if (linkInfo.type.asAnnotatedType() == null) {
            return content;
        }
        AnnotationDesc[] annotationDescArray = linkInfo.type.asAnnotatedType().annotations();
        for (int i = 0; i < annotationDescArray.length; ++i) {
            if (i > 0) {
                content.addContent(" ");
            }
            content.addContent(this.getTypeAnnotationLink(linkInfo, annotationDescArray[i]));
        }
        content.addContent(" ");
        return content;
    }
}

