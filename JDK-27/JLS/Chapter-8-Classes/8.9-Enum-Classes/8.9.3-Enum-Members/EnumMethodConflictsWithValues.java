/*
 * @test
 * @summary JLS 8.9.3: an enum declaration cannot contain a method that conflicts
 *          with the implicitly declared values() method.
 * @compile/fail/ref=EnumMethodConflictsWithValues.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumMethodConflictsWithValues.java
 */
enum EnumMethodConflictsWithValues {
    A;
    EnumMethodConflictsWithValues[] values() { return null; }   // error: method values() is already defined
}
