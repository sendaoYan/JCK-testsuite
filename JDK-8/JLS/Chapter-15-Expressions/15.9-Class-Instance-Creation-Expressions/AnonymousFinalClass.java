/*
 * @test
 * @summary JLS 15.9.1 (Java SE 8): for an unqualified anonymous class
 *          creation, the ClassOrInterfaceTypeToInstantiate "must denote a
 *          class that is accessible, non-final, and not an enum type; or
 *          denote an interface that is accessible. Otherwise a compile-time
 *          error occurs."
 * @compile/fail/ref=AnonymousFinalClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousFinalClass.java
 */

class AnonymousFinalClass {
    Object o = new String("x") { };   // error: cannot inherit from final java.lang.String
}
