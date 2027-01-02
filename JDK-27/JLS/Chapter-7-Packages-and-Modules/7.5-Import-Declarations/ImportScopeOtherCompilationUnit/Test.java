/*
 * @test
 * @summary JLS 7.5: an import declaration makes classes available by simple
 *          name only within the compilation unit that contains it; it is not
 *          visible to other compilation units in the same package.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p/A.java p/B.java
 */
