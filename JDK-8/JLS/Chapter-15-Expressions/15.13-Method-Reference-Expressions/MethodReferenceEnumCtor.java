/*
 * @test
 * @summary JLS 15.13 (Java SE 8): for ClassType :: new, "ClassType must
 *          denote a class that is accessible, non-abstract, and not an enum
 *          type, or a compile-time error occurs."
 * @compile/fail/ref=MethodReferenceEnumCtor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceEnumCtor.java
 */

import java.util.function.Supplier;

enum MrEnum { X }

class MethodReferenceEnumCtor {
    Supplier<MrEnum> e = MrEnum::new;   // error: enum types cannot be instantiated
}
