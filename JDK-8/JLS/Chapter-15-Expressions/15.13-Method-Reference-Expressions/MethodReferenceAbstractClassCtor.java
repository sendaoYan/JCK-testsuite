/*
 * @test
 * @summary JLS 15.13 (Java SE 8): for ClassType :: new, "ClassType must
 *          denote a class that is accessible, non-abstract, and not an enum
 *          type, or a compile-time error occurs."
 * @compile/fail/ref=MethodReferenceAbstractClassCtor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceAbstractClassCtor.java
 */

import java.util.function.Supplier;

abstract class MrAbstractBase { }

class MethodReferenceAbstractClassCtor {
    Supplier<MrAbstractBase> a = MrAbstractBase::new;   // error: MrAbstractBase is abstract; cannot be instantiated
}
