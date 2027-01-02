/*
 * @test
 * @summary JLS 9.8 (Example 9.8-2): an interface hierarchy that inherits two
 *          abstract methods with the same erasure but non-override-equivalent
 *          signatures is a compile-time error and is not functional.
 * @compile/fail/ref=FunctionalInterfaceErasureClash.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceErasureClash.java
 */

interface XI { int m(Iterable<String> arg); }

interface YI { int m(Iterable<Integer> arg); }

interface ZI extends XI, YI {}   // error: same erasure, neither subsignature of the other
