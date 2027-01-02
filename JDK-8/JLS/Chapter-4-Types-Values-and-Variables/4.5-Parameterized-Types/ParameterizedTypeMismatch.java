/*
 * @test
 * @summary JLS 4.5.2 (Java SE 8): the type of a member of a parameterized type
 *          is the declared type with the type argument substituted for the
 *          type parameter; Holder<String>.get() has type String, so assigning
 *          it to Integer is a compile-time error.
 * @compile/fail/ref=ParameterizedTypeMismatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ParameterizedTypeMismatch.java
 */

class Holder<T> {
    T value;
    Holder(T v) { value = v; }
    T get() { return value; }
}

class ParameterizedTypeMismatch {
    void m() {
        Holder<String> hs = new Holder<String>("hello");
        Integer i = hs.get();   // error: String cannot be converted to Integer
    }
}
