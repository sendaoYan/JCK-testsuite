/*
 * @test
 * @summary JLS 8.9.2 (Example 8.9.2-2): it is a compile-time error to refer to
 *          a static field of an enum class from a constructor of the enum
 *          declaration unless the field is a constant variable.
 * @compile/fail/ref=EnumConstructorIllegalStaticReference.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumConstructorIllegalStaticReference.java
 */
import java.util.HashMap;
import java.util.Map;

enum EnumConstructorIllegalStaticReference {
    RED, GREEN, BLUE;
    EnumConstructorIllegalStaticReference() {
        colorMap.put(toString(), this);   // error: illegal reference to static field from initializer
    }
    static final Map<String, EnumConstructorIllegalStaticReference> colorMap =
        new HashMap<String, EnumConstructorIllegalStaticReference>();
}
