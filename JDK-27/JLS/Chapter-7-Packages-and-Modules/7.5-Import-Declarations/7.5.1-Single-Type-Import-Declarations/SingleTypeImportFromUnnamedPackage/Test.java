/*
 * @test
 * @summary JLS 7.5.1: the class or interface named by a single-type-import
 *          declaration must be a member of a named package (or a member of a
 *          class whose outermost enclosing class is in a named package);
 *          importing a class from the unnamed package is a compile-time error.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Outer.java Test.java
 */

import Outer.Inner;

class Test {}
