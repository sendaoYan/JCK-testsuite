/*
 * @test
 * @summary JLS 9.8 (Example 9.8-1): the FunctionalInterface annotation applied to an interface
 *          whose only abstract method is a public method of Object is a
 *          compile-time error.
 * @compile/fail/ref=FunctionalInterfaceOnlyObjectMethodAnnotated.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceOnlyObjectMethodAnnotated.java
 */

@FunctionalInterface
interface NonFuncAnnotated {
    boolean equals(Object obj);   // error: no abstract method outside Object
}
