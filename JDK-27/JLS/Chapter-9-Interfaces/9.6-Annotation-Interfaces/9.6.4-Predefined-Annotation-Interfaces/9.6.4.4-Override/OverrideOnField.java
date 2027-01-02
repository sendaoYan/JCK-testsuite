/*
 * @test
 * @summary JLS 9.6.4.4: Override is applicable only to methods; annotating a
 *          field with it is a compile-time error.
 * @compile/fail/ref=OverrideOnField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideOnField.java
 */

class OverrideOnField {
    @Override
    int x;
}
