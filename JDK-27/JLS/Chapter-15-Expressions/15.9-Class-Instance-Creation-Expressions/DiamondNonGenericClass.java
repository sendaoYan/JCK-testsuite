/*
 * @test
 * @summary JLS 15.9.1: if ClassOrInterfaceTypeToInstantiate ends with <>,
 *          but the class denoted is not generic, a compile-time error occurs.
 * @compile/fail/ref=DiamondNonGenericClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DiamondNonGenericClass.java
 */

class DiamondNonGenericClass {
    Object o = new String<>();
}
