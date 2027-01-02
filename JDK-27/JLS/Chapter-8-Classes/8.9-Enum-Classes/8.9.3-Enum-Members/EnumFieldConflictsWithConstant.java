/*
 * @test
 * @summary JLS 8.9.3: an enum declaration cannot contain a field that conflicts
 *          with the implicitly declared field corresponding to an enum constant.
 * @compile/fail/ref=EnumFieldConflictsWithConstant.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumFieldConflictsWithConstant.java
 */
enum EnumFieldConflictsWithConstant {
    A;
    static final EnumFieldConflictsWithConstant A = null;   // error: variable A is already defined
}
