/*
 * @test
 * @summary JLS 8.8.9 (Example 8.8.9-2): the default constructor of a protected
 *          inner class has protected access relative to the inner class, so it
 *          is not accessible in a subclass of the outer class declared in
 *          another package, even though the inner class itself is accessible.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p1/Outer.java p2/SonOfOuter.java
 */
