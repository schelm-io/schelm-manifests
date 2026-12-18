// SPDX-License-Identifier: Apache-2.0
package io.schelm.targets
import com.blackbuild.klum.ast.*

/** Test-only reproduction: public KlumAST annotations and JDK scalar types only. */
@DSL
class MinimalScalarUnion {
    @Field(FieldType.PROTECTED) @Struct.Ignore Integer numericSlot
    @Field(FieldType.PROTECTED) @Struct.Ignore String textSlot
    Integer getNumericPort() { numericSlot }
    String getNamedPort() { textSlot }
    @Builder.Method void port(Integer value) { numericSlot = value; textSlot = null }
    @Builder.Method void port(String value) { textSlot = value; numericSlot = null }
}
