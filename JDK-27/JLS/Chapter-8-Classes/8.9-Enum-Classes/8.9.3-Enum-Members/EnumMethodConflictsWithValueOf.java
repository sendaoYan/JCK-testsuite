/*
 * @test
 * @summary JLS 8.9.3: an enum declaration cannot contain a method that conflicts
 *          with the implicitly declared valueOf(String) method.
 * @compile/fail/ref=EnumMethodConflictsWithValueOf.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumMethodConflictsWithValueOf.java
 */
enum EnumMethodConflictsWithValueOf {
    A;
    static EnumMethodConflictsWithValueOf valueOf(String name) { return null; }   // error: already defined
}
