/*
 * @test
 * @summary JLS 15.11.1: if the identifier does not name an accessible member
 *          field in the type of the Primary, the field access is undefined
 *          and a compile-time error occurs.
 * @compile/fail/ref=UndefinedField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UndefinedField.java
 */

class UndefinedField {
    int m() { return noSuchField; }
}
