/*
 * @test
 * @summary JLS 15.13 (Java SE 8): "If ClassType denotes a raw type (§4.8),
 *          then it is a compile-time error if TypeArguments is present after
 *          the ::."
 * @compile/fail/ref=MethodReferenceRawTypeArgs.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceRawTypeArgs.java
 */

import java.util.function.Supplier;

class MethodReferenceRawTypeArgs {
    Supplier<java.util.ArrayList> s = java.util.ArrayList::<String>new;   // error: cannot use explicit type arguments with a raw type
}
