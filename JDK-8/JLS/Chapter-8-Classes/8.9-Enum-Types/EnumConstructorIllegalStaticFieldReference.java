/*
 * @test
 * @summary JLS 8.9.2 (Example 8.9.2-2): it is a compile-time error to refer to a
 *          static field of an enum type from a constructor of the enum type
 *          unless the field is a constant variable.
 * @compile/fail/ref=EnumConstructorIllegalStaticFieldReference.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumConstructorIllegalStaticFieldReference.java
 */

import java.util.HashMap;
import java.util.Map;

enum EnumConstructorIllegalStaticFieldReference {
    RED, GREEN, BLUE;
    EnumConstructorIllegalStaticFieldReference() {
        colorMap.put(toString(), this);   // error: illegal reference to static field from initializer
    }
    static final Map<String, EnumConstructorIllegalStaticFieldReference> colorMap =
        new HashMap<String, EnumConstructorIllegalStaticFieldReference>();
}
