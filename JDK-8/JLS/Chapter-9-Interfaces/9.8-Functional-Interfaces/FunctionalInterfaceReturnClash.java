/*
 * @test
 * @summary JLS 9.8 (Example 9.8-2): an interface hierarchy inheriting two
 *          override-equivalent abstract methods whose return types are not
 *          return-type-substitutable is a compile-time error and is not
 *          functional.
 * @compile/fail/ref=FunctionalInterfaceReturnClash.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceReturnClash.java
 */

interface XR { long m(); }

interface YR { int m(); }

interface ZR extends XR, YR {}   // error: int is not return-type-substitutable for long
