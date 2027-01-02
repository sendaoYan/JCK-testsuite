/*
 * @test
 * @summary JLS 6.4.2 (Java SE 8): a variable is chosen in preference to a
 *          package. A field named java obscures the package java in an
 *          expression context, so java.lang.String cannot be resolved through
 *          the package; the qualifier java is an expression name of type
 *          Object and has no member lang. (The field is reference-typed so the
 *          resolution error is reported; with a primitive-typed field javac
 *          instead reports that int cannot be dereferenced.)
 * @compile/fail/ref=FieldObscuresPackageNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FieldObscuresPackageNegative.java
 */

class FieldObscuresPackageNegative {
    static Object java = "field";

    void m() {
        int x = java.lang.String.valueOf(1).length();
    }
}
