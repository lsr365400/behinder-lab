/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.dt;

import org.relaxng.datatype.Datatype;
import org.relaxng.datatype.DatatypeBuilder;
import org.relaxng.datatype.DatatypeException;
import org.relaxng.datatype.DatatypeLibrary;
import org.relaxng.datatype.DatatypeLibraryFactory;
import org.relaxng.datatype.DatatypeStreamingValidator;
import org.relaxng.datatype.ValidationContext;
import org.relaxng.datatype.helpers.StreamingValidatorImpl;

public final class DoNothingDatatypeLibraryFactoryImpl
implements DatatypeLibraryFactory {
    @Override
    public DatatypeLibrary createDatatypeLibrary(String s) {
        return new DatatypeLibrary(){

            @Override
            public Datatype createDatatype(String s) throws DatatypeException {
                return this.createDatatypeBuilder(s).createDatatype();
            }

            @Override
            public DatatypeBuilder createDatatypeBuilder(String s) throws DatatypeException {
                return new DatatypeBuilder(){

                    @Override
                    public void addParameter(String s, String s1, ValidationContext validationContext) throws DatatypeException {
                    }

                    @Override
                    public Datatype createDatatype() throws DatatypeException {
                        return new Datatype(){

                            @Override
                            public boolean isValid(String s, ValidationContext validationContext) {
                                return false;
                            }

                            @Override
                            public void checkValid(String s, ValidationContext validationContext) throws DatatypeException {
                            }

                            @Override
                            public DatatypeStreamingValidator createStreamingValidator(ValidationContext validationContext) {
                                return new StreamingValidatorImpl(this, validationContext);
                            }

                            @Override
                            public Object createValue(String s, ValidationContext validationContext) {
                                return null;
                            }

                            @Override
                            public boolean sameValue(Object o, Object o1) {
                                return false;
                            }

                            @Override
                            public int valueHashCode(Object o) {
                                return 0;
                            }

                            @Override
                            public int getIdType() {
                                return 0;
                            }

                            @Override
                            public boolean isContextDependent() {
                                return false;
                            }
                        };
                    }
                };
            }
        };
    }
}

