/*
 * @test
 * @summary JLS 9.6.4.6: no deprecation warning or removal warning is produced
 *          when a local variable or formal parameter is used (referenced by
 *          name), even if its declaration is annotated with Deprecated.
 * @compile/ref=DeprecatedLocalVariableNoWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DeprecatedLocalVariableNoWarning.java
 */

class DeprecatedLocalVariableNoWarning {
    void m(@Deprecated int p) {
        @Deprecated int x = 1;
        int y = x + p;
        if (y < 0) throw new AssertionError();
    }
}
