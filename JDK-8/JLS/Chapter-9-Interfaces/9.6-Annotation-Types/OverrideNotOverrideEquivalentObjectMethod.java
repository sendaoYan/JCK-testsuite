/*
 * @test
 * @summary JLS 9.6.4.4 (Java SE 8): Override on a method that is not
 *          override-equivalent to a public method of Object or a supertype
 *          method is a compile-time error; equals(Foo) does not override
 *          Object.equals(Object).
 * @compile/fail/ref=OverrideNotOverrideEquivalentObjectMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideNotOverrideEquivalentObjectMethod.java
 */

class Foo {
    @Override public boolean equals(Foo that) { return false; }   // error: does not override Object.equals
}
