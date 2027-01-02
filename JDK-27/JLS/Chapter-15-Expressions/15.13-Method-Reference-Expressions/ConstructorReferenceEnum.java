/*
 * @test
 * @summary JLS 15.13.1: an enum class cannot be instantiated, so an enum
 *          constructor reference is a compile-time error.
 * @compile/fail/ref=ConstructorReferenceEnum.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorReferenceEnum.java
 */

import java.util.function.Supplier;

enum EnumTarget { ONE }

class ConstructorReferenceEnum {
    Supplier<EnumTarget> s = EnumTarget::new;
}
