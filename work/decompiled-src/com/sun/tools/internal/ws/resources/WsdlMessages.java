/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.resources;

import com.sun.istack.internal.localization.Localizable;
import com.sun.istack.internal.localization.LocalizableMessageFactory;
import com.sun.istack.internal.localization.Localizer;

public final class WsdlMessages {
    private static final LocalizableMessageFactory messageFactory = new LocalizableMessageFactory("com.sun.tools.internal.ws.resources.wsdl");
    private static final Localizer localizer = new Localizer();

    public static Localizable localizablePARSING_ELEMENT_EXPECTED() {
        return messageFactory.getMessage("parsing.elementExpected", new Object[0]);
    }

    public static String PARSING_ELEMENT_EXPECTED() {
        return localizer.localize(WsdlMessages.localizablePARSING_ELEMENT_EXPECTED());
    }

    public static Localizable localizableENTITY_NOT_FOUND_BINDING(Object arg0, Object arg1) {
        return messageFactory.getMessage("entity.notFound.binding", arg0, arg1);
    }

    public static String ENTITY_NOT_FOUND_BINDING(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableENTITY_NOT_FOUND_BINDING(arg0, arg1));
    }

    public static Localizable localizablePARSING_UNABLE_TO_GET_METADATA(Object arg0, Object arg1) {
        return messageFactory.getMessage("parsing.unableToGetMetadata", arg0, arg1);
    }

    public static String PARSING_UNABLE_TO_GET_METADATA(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizablePARSING_UNABLE_TO_GET_METADATA(arg0, arg1));
    }

    public static Localizable localizablePARSING_PARSE_FAILED() {
        return messageFactory.getMessage("Parsing.ParseFailed", new Object[0]);
    }

    public static String PARSING_PARSE_FAILED() {
        return localizer.localize(WsdlMessages.localizablePARSING_PARSE_FAILED());
    }

    public static Localizable localizablePARSING_INVALID_ATTRIBUTE_VALUE(Object arg0, Object arg1) {
        return messageFactory.getMessage("parsing.invalidAttributeValue", arg0, arg1);
    }

    public static String PARSING_INVALID_ATTRIBUTE_VALUE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizablePARSING_INVALID_ATTRIBUTE_VALUE(arg0, arg1));
    }

    public static Localizable localizableVALIDATION_INVALID_ATTRIBUTE_VALUE(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.invalidAttributeValue", arg0, arg1);
    }

    public static String VALIDATION_INVALID_ATTRIBUTE_VALUE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_INVALID_ATTRIBUTE_VALUE(arg0, arg1));
    }

    public static Localizable localizablePARSING_INVALID_TAG(Object arg0, Object arg1) {
        return messageFactory.getMessage("parsing.invalidTag", arg0, arg1);
    }

    public static String PARSING_INVALID_TAG(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizablePARSING_INVALID_TAG(arg0, arg1));
    }

    public static Localizable localizableENTITY_NOT_FOUND_PORT_TYPE(Object arg0, Object arg1) {
        return messageFactory.getMessage("entity.notFound.portType", arg0, arg1);
    }

    public static String ENTITY_NOT_FOUND_PORT_TYPE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableENTITY_NOT_FOUND_PORT_TYPE(arg0, arg1));
    }

    public static Localizable localizablePARSING_MISSING_REQUIRED_ATTRIBUTE(Object arg0, Object arg1) {
        return messageFactory.getMessage("parsing.missingRequiredAttribute", arg0, arg1);
    }

    public static String PARSING_MISSING_REQUIRED_ATTRIBUTE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizablePARSING_MISSING_REQUIRED_ATTRIBUTE(arg0, arg1));
    }

    public static Localizable localizablePARSING_INVALID_ELEMENT(Object arg0, Object arg1) {
        return messageFactory.getMessage("parsing.invalidElement", arg0, arg1);
    }

    public static String PARSING_INVALID_ELEMENT(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizablePARSING_INVALID_ELEMENT(arg0, arg1));
    }

    public static Localizable localizableVALIDATION_INVALID_ELEMENT(Object arg0) {
        return messageFactory.getMessage("validation.invalidElement", arg0);
    }

    public static String VALIDATION_INVALID_ELEMENT(Object arg0) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_INVALID_ELEMENT(arg0));
    }

    public static Localizable localizableINTERNALIZER_TWO_VERSION_ATTRIBUTES() {
        return messageFactory.getMessage("Internalizer.TwoVersionAttributes", new Object[0]);
    }

    public static String INTERNALIZER_TWO_VERSION_ATTRIBUTES() {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_TWO_VERSION_ATTRIBUTES());
    }

    public static Localizable localizableVALIDATION_DUPLICATE_PART_NAME(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.duplicatePartName", arg0, arg1);
    }

    public static String VALIDATION_DUPLICATE_PART_NAME(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_DUPLICATE_PART_NAME(arg0, arg1));
    }

    public static Localizable localizablePARSING_INVALID_WSDL_ELEMENT(Object arg0) {
        return messageFactory.getMessage("parsing.invalidWsdlElement", arg0);
    }

    public static String PARSING_INVALID_WSDL_ELEMENT(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_INVALID_WSDL_ELEMENT(arg0));
    }

    public static Localizable localizablePARSING_NON_WHITESPACE_TEXT_FOUND(Object arg0) {
        return messageFactory.getMessage("parsing.nonWhitespaceTextFound", arg0);
    }

    public static String PARSING_NON_WHITESPACE_TEXT_FOUND(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_NON_WHITESPACE_TEXT_FOUND(arg0));
    }

    public static Localizable localizableINTERNALIZER_TARGET_NOT_FOUND(Object arg0) {
        return messageFactory.getMessage("internalizer.targetNotFound", arg0);
    }

    public static String INTERNALIZER_TARGET_NOT_FOUND(Object arg0) {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_TARGET_NOT_FOUND(arg0));
    }

    public static Localizable localizablePARSING_SAX_EXCEPTION_WITH_SYSTEM_ID(Object arg0) {
        return messageFactory.getMessage("parsing.saxExceptionWithSystemId", arg0);
    }

    public static String PARSING_SAX_EXCEPTION_WITH_SYSTEM_ID(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_SAX_EXCEPTION_WITH_SYSTEM_ID(arg0));
    }

    public static Localizable localizablePARSING_REQUIRED_EXTENSIBILITY_ELEMENT(Object arg0, Object arg1) {
        return messageFactory.getMessage("parsing.requiredExtensibilityElement", arg0, arg1);
    }

    public static String PARSING_REQUIRED_EXTENSIBILITY_ELEMENT(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizablePARSING_REQUIRED_EXTENSIBILITY_ELEMENT(arg0, arg1));
    }

    public static Localizable localizableENTITY_NOT_FOUND_BY_ID(Object arg0) {
        return messageFactory.getMessage("entity.notFoundByID", arg0);
    }

    public static String ENTITY_NOT_FOUND_BY_ID(Object arg0) {
        return localizer.localize(WsdlMessages.localizableENTITY_NOT_FOUND_BY_ID(arg0));
    }

    public static Localizable localizableVALIDATION_EXCLUSIVE_ATTRIBUTES(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.exclusiveAttributes", arg0, arg1);
    }

    public static String VALIDATION_EXCLUSIVE_ATTRIBUTES(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_EXCLUSIVE_ATTRIBUTES(arg0, arg1));
    }

    public static Localizable localizableVALIDATION_MISSING_REQUIRED_SUB_ENTITY(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.missingRequiredSubEntity", arg0, arg1);
    }

    public static String VALIDATION_MISSING_REQUIRED_SUB_ENTITY(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_MISSING_REQUIRED_SUB_ENTITY(arg0, arg1));
    }

    public static Localizable localizableINTERNALIZER_INCORRECT_VERSION() {
        return messageFactory.getMessage("Internalizer.IncorrectVersion", new Object[0]);
    }

    public static String INTERNALIZER_INCORRECT_VERSION() {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_INCORRECT_VERSION());
    }

    public static Localizable localizableLOCALIZED_ERROR(Object arg0) {
        return messageFactory.getMessage("localized.error", arg0);
    }

    public static String LOCALIZED_ERROR(Object arg0) {
        return localizer.localize(WsdlMessages.localizableLOCALIZED_ERROR(arg0));
    }

    public static Localizable localizableENTITY_DUPLICATE_WITH_TYPE(Object arg0, Object arg1) {
        return messageFactory.getMessage("entity.duplicateWithType", arg0, arg1);
    }

    public static String ENTITY_DUPLICATE_WITH_TYPE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableENTITY_DUPLICATE_WITH_TYPE(arg0, arg1));
    }

    public static Localizable localizablePARSING_ONLY_ONE_OF_ELEMENT_OR_TYPE_REQUIRED(Object arg0) {
        return messageFactory.getMessage("parsing.onlyOneOfElementOrTypeRequired", arg0);
    }

    public static String PARSING_ONLY_ONE_OF_ELEMENT_OR_TYPE_REQUIRED(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_ONLY_ONE_OF_ELEMENT_OR_TYPE_REQUIRED(arg0));
    }

    public static Localizable localizableVALIDATION_UNSUPPORTED_USE_ENCODED(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.unsupportedUse.encoded", arg0, arg1);
    }

    public static String VALIDATION_UNSUPPORTED_USE_ENCODED(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_UNSUPPORTED_USE_ENCODED(arg0, arg1));
    }

    public static Localizable localizablePARSING_INCORRECT_ROOT_ELEMENT(Object arg0, Object arg1, Object arg2, Object arg3) {
        return messageFactory.getMessage("parsing.incorrectRootElement", arg0, arg1, arg2, arg3);
    }

    public static String PARSING_INCORRECT_ROOT_ELEMENT(Object arg0, Object arg1, Object arg2, Object arg3) {
        return localizer.localize(WsdlMessages.localizablePARSING_INCORRECT_ROOT_ELEMENT(arg0, arg1, arg2, arg3));
    }

    public static Localizable localizableTRY_WITH_MEX(Object arg0) {
        return messageFactory.getMessage("try.with.mex", arg0);
    }

    public static String TRY_WITH_MEX(Object arg0) {
        return localizer.localize(WsdlMessages.localizableTRY_WITH_MEX(arg0));
    }

    public static Localizable localizableVALIDATION_MISSING_REQUIRED_ATTRIBUTE(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.missingRequiredAttribute", arg0, arg1);
    }

    public static String VALIDATION_MISSING_REQUIRED_ATTRIBUTE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_MISSING_REQUIRED_ATTRIBUTE(arg0, arg1));
    }

    public static Localizable localizablePARSING_IO_EXCEPTION(Object arg0) {
        return messageFactory.getMessage("parsing.ioException", arg0);
    }

    public static String PARSING_IO_EXCEPTION(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_IO_EXCEPTION(arg0));
    }

    public static Localizable localizableINTERNALIZER_X_PATH_EVAULATES_TO_TOO_MANY_TARGETS(Object arg0, Object arg1) {
        return messageFactory.getMessage("internalizer.XPathEvaulatesToTooManyTargets", arg0, arg1);
    }

    public static String INTERNALIZER_X_PATH_EVAULATES_TO_TOO_MANY_TARGETS(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_X_PATH_EVAULATES_TO_TOO_MANY_TARGETS(arg0, arg1));
    }

    public static Localizable localizablePARSER_NOT_A_BINDING_FILE(Object arg0, Object arg1) {
        return messageFactory.getMessage("Parser.NotABindingFile", arg0, arg1);
    }

    public static String PARSER_NOT_A_BINDING_FILE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizablePARSER_NOT_A_BINDING_FILE(arg0, arg1));
    }

    public static Localizable localizablePARSING_UNKNOWN_NAMESPACE_PREFIX(Object arg0) {
        return messageFactory.getMessage("parsing.unknownNamespacePrefix", arg0);
    }

    public static String PARSING_UNKNOWN_NAMESPACE_PREFIX(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_UNKNOWN_NAMESPACE_PREFIX(arg0));
    }

    public static Localizable localizablePARSING_FACTORY_CONFIG_EXCEPTION(Object arg0) {
        return messageFactory.getMessage("parsing.factoryConfigException", arg0);
    }

    public static String PARSING_FACTORY_CONFIG_EXCEPTION(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_FACTORY_CONFIG_EXCEPTION(arg0));
    }

    public static Localizable localizableVALIDATION_MISSING_REQUIRED_PROPERTY(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.missingRequiredProperty", arg0, arg1);
    }

    public static String VALIDATION_MISSING_REQUIRED_PROPERTY(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_MISSING_REQUIRED_PROPERTY(arg0, arg1));
    }

    public static Localizable localizablePARSING_INVALID_OPERATION_STYLE(Object arg0) {
        return messageFactory.getMessage("parsing.invalidOperationStyle", arg0);
    }

    public static String PARSING_INVALID_OPERATION_STYLE(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_INVALID_OPERATION_STYLE(arg0));
    }

    public static Localizable localizableINTERNALIZER_X_PATH_EVALUATION_ERROR(Object arg0) {
        return messageFactory.getMessage("internalizer.XPathEvaluationError", arg0);
    }

    public static String INTERNALIZER_X_PATH_EVALUATION_ERROR(Object arg0) {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_X_PATH_EVALUATION_ERROR(arg0));
    }

    public static Localizable localizableVALIDATION_INVALID_SUB_ENTITY(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.invalidSubEntity", arg0, arg1);
    }

    public static String VALIDATION_INVALID_SUB_ENTITY(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_INVALID_SUB_ENTITY(arg0, arg1));
    }

    public static Localizable localizableVALIDATION_SHOULD_NOT_HAPPEN(Object arg0) {
        return messageFactory.getMessage("validation.shouldNotHappen", arg0);
    }

    public static String VALIDATION_SHOULD_NOT_HAPPEN(Object arg0) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_SHOULD_NOT_HAPPEN(arg0));
    }

    public static Localizable localizableABSTRACT_REFERENCE_FINDER_IMPL_UNABLE_TO_PARSE(Object arg0, Object arg1) {
        return messageFactory.getMessage("AbstractReferenceFinderImpl.UnableToParse", arg0, arg1);
    }

    public static String ABSTRACT_REFERENCE_FINDER_IMPL_UNABLE_TO_PARSE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableABSTRACT_REFERENCE_FINDER_IMPL_UNABLE_TO_PARSE(arg0, arg1));
    }

    public static Localizable localizableWARNING_FAULT_EMPTY_ACTION(Object arg0, Object arg1, Object arg2) {
        return messageFactory.getMessage("warning.faultEmptyAction", arg0, arg1, arg2);
    }

    public static String WARNING_FAULT_EMPTY_ACTION(Object arg0, Object arg1, Object arg2) {
        return localizer.localize(WsdlMessages.localizableWARNING_FAULT_EMPTY_ACTION(arg0, arg1, arg2));
    }

    public static Localizable localizablePARSING_INVALID_EXTENSION_ELEMENT(Object arg0, Object arg1) {
        return messageFactory.getMessage("parsing.invalidExtensionElement", arg0, arg1);
    }

    public static String PARSING_INVALID_EXTENSION_ELEMENT(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizablePARSING_INVALID_EXTENSION_ELEMENT(arg0, arg1));
    }

    public static Localizable localizableINTERNALIZER_X_PATH_EVALUATES_TO_NON_ELEMENT(Object arg0) {
        return messageFactory.getMessage("internalizer.XPathEvaluatesToNonElement", arg0);
    }

    public static String INTERNALIZER_X_PATH_EVALUATES_TO_NON_ELEMENT(Object arg0) {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_X_PATH_EVALUATES_TO_NON_ELEMENT(arg0));
    }

    public static Localizable localizableINTERNALIZER_X_PATH_EVALUATES_TO_NO_TARGET(Object arg0) {
        return messageFactory.getMessage("internalizer.XPathEvaluatesToNoTarget", arg0);
    }

    public static String INTERNALIZER_X_PATH_EVALUATES_TO_NO_TARGET(Object arg0) {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_X_PATH_EVALUATES_TO_NO_TARGET(arg0));
    }

    public static Localizable localizablePARSING_SAX_EXCEPTION(Object arg0) {
        return messageFactory.getMessage("parsing.saxException", arg0);
    }

    public static String PARSING_SAX_EXCEPTION(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_SAX_EXCEPTION(arg0));
    }

    public static Localizable localizableINVALID_CUSTOMIZATION_NAMESPACE(Object arg0) {
        return messageFactory.getMessage("invalid.customization.namespace", arg0);
    }

    public static String INVALID_CUSTOMIZATION_NAMESPACE(Object arg0) {
        return localizer.localize(WsdlMessages.localizableINVALID_CUSTOMIZATION_NAMESPACE(arg0));
    }

    public static Localizable localizableVALIDATION_INVALID_ATTRIBUTE(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.invalidAttribute", arg0, arg1);
    }

    public static String VALIDATION_INVALID_ATTRIBUTE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_INVALID_ATTRIBUTE(arg0, arg1));
    }

    public static Localizable localizablePARSING_PARSER_CONFIG_EXCEPTION(Object arg0) {
        return messageFactory.getMessage("parsing.parserConfigException", arg0);
    }

    public static String PARSING_PARSER_CONFIG_EXCEPTION(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_PARSER_CONFIG_EXCEPTION(arg0));
    }

    public static Localizable localizablePARSING_ONLY_ONE_TYPES_ALLOWED(Object arg0) {
        return messageFactory.getMessage("parsing.onlyOneTypesAllowed", arg0);
    }

    public static String PARSING_ONLY_ONE_TYPES_ALLOWED(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_ONLY_ONE_TYPES_ALLOWED(arg0));
    }

    public static Localizable localizablePARSING_INVALID_URI(Object arg0) {
        return messageFactory.getMessage("parsing.invalidURI", arg0);
    }

    public static String PARSING_INVALID_URI(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_INVALID_URI(arg0));
    }

    public static Localizable localizableVALIDATION_INCORRECT_TARGET_NAMESPACE(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.incorrectTargetNamespace", arg0, arg1);
    }

    public static String VALIDATION_INCORRECT_TARGET_NAMESPACE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_INCORRECT_TARGET_NAMESPACE(arg0, arg1));
    }

    public static Localizable localizableENTITY_NOT_FOUND_BY_Q_NAME(Object arg0, Object arg1, Object arg2) {
        return messageFactory.getMessage("entity.notFoundByQName", arg0, arg1, arg2);
    }

    public static String ENTITY_NOT_FOUND_BY_Q_NAME(Object arg0, Object arg1, Object arg2) {
        return localizer.localize(WsdlMessages.localizableENTITY_NOT_FOUND_BY_Q_NAME(arg0, arg1, arg2));
    }

    public static Localizable localizableINVALID_WSDL(Object arg0, Object arg1, Object arg2, Object arg3) {
        return messageFactory.getMessage("invalid.wsdl", arg0, arg1, arg2, arg3);
    }

    public static String INVALID_WSDL(Object arg0, Object arg1, Object arg2, Object arg3) {
        return localizer.localize(WsdlMessages.localizableINVALID_WSDL(arg0, arg1, arg2, arg3));
    }

    public static Localizable localizablePARSING_UNKNOWN_IMPORTED_DOCUMENT_TYPE(Object arg0) {
        return messageFactory.getMessage("parsing.unknownImportedDocumentType", arg0);
    }

    public static String PARSING_UNKNOWN_IMPORTED_DOCUMENT_TYPE(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_UNKNOWN_IMPORTED_DOCUMENT_TYPE(arg0));
    }

    public static Localizable localizablePARSING_IO_EXCEPTION_WITH_SYSTEM_ID(Object arg0) {
        return messageFactory.getMessage("parsing.ioExceptionWithSystemId", arg0);
    }

    public static String PARSING_IO_EXCEPTION_WITH_SYSTEM_ID(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_IO_EXCEPTION_WITH_SYSTEM_ID(arg0));
    }

    public static Localizable localizableVALIDATION_AMBIGUOUS_NAME(Object arg0) {
        return messageFactory.getMessage("validation.ambiguousName", arg0);
    }

    public static String VALIDATION_AMBIGUOUS_NAME(Object arg0) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_AMBIGUOUS_NAME(arg0));
    }

    public static Localizable localizablePARSING_WSDL_NOT_DEFAULT_NAMESPACE(Object arg0) {
        return messageFactory.getMessage("parsing.wsdlNotDefaultNamespace", arg0);
    }

    public static String PARSING_WSDL_NOT_DEFAULT_NAMESPACE(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_WSDL_NOT_DEFAULT_NAMESPACE(arg0));
    }

    public static Localizable localizablePARSING_UNKNOWN_EXTENSIBILITY_ELEMENT_OR_ATTRIBUTE(Object arg0, Object arg1) {
        return messageFactory.getMessage("parsing.unknownExtensibilityElementOrAttribute", arg0, arg1);
    }

    public static String PARSING_UNKNOWN_EXTENSIBILITY_ELEMENT_OR_ATTRIBUTE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizablePARSING_UNKNOWN_EXTENSIBILITY_ELEMENT_OR_ATTRIBUTE(arg0, arg1));
    }

    public static Localizable localizableVALIDATION_DUPLICATED_ELEMENT(Object arg0) {
        return messageFactory.getMessage("validation.duplicatedElement", arg0);
    }

    public static String VALIDATION_DUPLICATED_ELEMENT(Object arg0) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_DUPLICATED_ELEMENT(arg0));
    }

    public static Localizable localizableINTERNALIZER_TARGET_NOT_AN_ELEMENT() {
        return messageFactory.getMessage("internalizer.targetNotAnElement", new Object[0]);
    }

    public static String INTERNALIZER_TARGET_NOT_AN_ELEMENT() {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_TARGET_NOT_AN_ELEMENT());
    }

    public static Localizable localizableWARNING_INPUT_OUTPUT_EMPTY_ACTION(Object arg0, Object arg1) {
        return messageFactory.getMessage("warning.inputOutputEmptyAction", arg0, arg1);
    }

    public static String WARNING_INPUT_OUTPUT_EMPTY_ACTION(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableWARNING_INPUT_OUTPUT_EMPTY_ACTION(arg0, arg1));
    }

    public static Localizable localizablePARSING_INVALID_TAG_NS(Object arg0, Object arg1, Object arg2, Object arg3, Object arg4) {
        return messageFactory.getMessage("parsing.invalidTagNS", arg0, arg1, arg2, arg3, arg4);
    }

    public static String PARSING_INVALID_TAG_NS(Object arg0, Object arg1, Object arg2, Object arg3, Object arg4) {
        return localizer.localize(WsdlMessages.localizablePARSING_INVALID_TAG_NS(arg0, arg1, arg2, arg3, arg4));
    }

    public static Localizable localizableINVALID_WSDL_WITH_DOOC(Object arg0, Object arg1) {
        return messageFactory.getMessage("invalid.wsdl.with.dooc", arg0, arg1);
    }

    public static String INVALID_WSDL_WITH_DOOC(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableINVALID_WSDL_WITH_DOOC(arg0, arg1));
    }

    public static Localizable localizablePARSING_NOT_AWSDL(Object arg0) {
        return messageFactory.getMessage("Parsing.NotAWSDL", arg0);
    }

    public static String PARSING_NOT_AWSDL(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_NOT_AWSDL(arg0));
    }

    public static Localizable localizableENTITY_DUPLICATE(Object arg0) {
        return messageFactory.getMessage("entity.duplicate", arg0);
    }

    public static String ENTITY_DUPLICATE(Object arg0) {
        return localizer.localize(WsdlMessages.localizableENTITY_DUPLICATE(arg0));
    }

    public static Localizable localizableWARNING_WSI_R_2004() {
        return messageFactory.getMessage("warning.wsi.r2004", new Object[0]);
    }

    public static String WARNING_WSI_R_2004() {
        return localizer.localize(WsdlMessages.localizableWARNING_WSI_R_2004());
    }

    public static Localizable localizableWARNING_WSI_R_2003() {
        return messageFactory.getMessage("warning.wsi.r2003", new Object[0]);
    }

    public static String WARNING_WSI_R_2003() {
        return localizer.localize(WsdlMessages.localizableWARNING_WSI_R_2003());
    }

    public static Localizable localizableWARNING_WSI_R_2002(Object arg0, Object arg1) {
        return messageFactory.getMessage("warning.wsi.r2002", arg0, arg1);
    }

    public static String WARNING_WSI_R_2002(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableWARNING_WSI_R_2002(arg0, arg1));
    }

    public static Localizable localizablePARSING_ELEMENT_OR_TYPE_REQUIRED(Object arg0) {
        return messageFactory.getMessage("parsing.elementOrTypeRequired", arg0);
    }

    public static String PARSING_ELEMENT_OR_TYPE_REQUIRED(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_ELEMENT_OR_TYPE_REQUIRED(arg0));
    }

    public static Localizable localizableWARNING_WSI_R_2001() {
        return messageFactory.getMessage("warning.wsi.r2001", new Object[0]);
    }

    public static String WARNING_WSI_R_2001() {
        return localizer.localize(WsdlMessages.localizableWARNING_WSI_R_2001());
    }

    public static Localizable localizableFILE_NOT_FOUND(Object arg0) {
        return messageFactory.getMessage("file.not.found", arg0);
    }

    public static String FILE_NOT_FOUND(Object arg0) {
        return localizer.localize(WsdlMessages.localizableFILE_NOT_FOUND(arg0));
    }

    public static Localizable localizableVALIDATION_INVALID_SIMPLE_TYPE_IN_ELEMENT(Object arg0, Object arg1) {
        return messageFactory.getMessage("validation.invalidSimpleTypeInElement", arg0, arg1);
    }

    public static String VALIDATION_INVALID_SIMPLE_TYPE_IN_ELEMENT(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableVALIDATION_INVALID_SIMPLE_TYPE_IN_ELEMENT(arg0, arg1));
    }

    public static Localizable localizablePARSING_ONLY_ONE_DOCUMENTATION_ALLOWED(Object arg0) {
        return messageFactory.getMessage("parsing.onlyOneDocumentationAllowed", arg0);
    }

    public static String PARSING_ONLY_ONE_DOCUMENTATION_ALLOWED(Object arg0) {
        return localizer.localize(WsdlMessages.localizablePARSING_ONLY_ONE_DOCUMENTATION_ALLOWED(arg0));
    }

    public static Localizable localizableINTERNALIZER_VERSION_NOT_PRESENT() {
        return messageFactory.getMessage("Internalizer.VersionNotPresent", new Object[0]);
    }

    public static String INTERNALIZER_VERSION_NOT_PRESENT() {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_VERSION_NOT_PRESENT());
    }

    public static Localizable localizableFAILED_NOSERVICE(Object arg0) {
        return messageFactory.getMessage("failed.noservice", arg0);
    }

    public static String FAILED_NOSERVICE(Object arg0) {
        return localizer.localize(WsdlMessages.localizableFAILED_NOSERVICE(arg0));
    }

    public static Localizable localizablePARSING_TOO_MANY_ELEMENTS(Object arg0, Object arg1, Object arg2) {
        return messageFactory.getMessage("parsing.tooManyElements", arg0, arg1, arg2);
    }

    public static String PARSING_TOO_MANY_ELEMENTS(Object arg0, Object arg1, Object arg2) {
        return localizer.localize(WsdlMessages.localizablePARSING_TOO_MANY_ELEMENTS(arg0, arg1, arg2));
    }

    public static Localizable localizableINTERNALIZER_INCORRECT_SCHEMA_REFERENCE(Object arg0, Object arg1) {
        return messageFactory.getMessage("Internalizer.IncorrectSchemaReference", arg0, arg1);
    }

    public static String INTERNALIZER_INCORRECT_SCHEMA_REFERENCE(Object arg0, Object arg1) {
        return localizer.localize(WsdlMessages.localizableINTERNALIZER_INCORRECT_SCHEMA_REFERENCE(arg0, arg1));
    }
}

