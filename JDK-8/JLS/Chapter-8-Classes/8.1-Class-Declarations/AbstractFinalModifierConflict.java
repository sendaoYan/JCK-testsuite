/*
 * @test
 * @summary JLS 8.1.1.1 / 8.1.1.2 (Java SE 8): a class may not be declared both
 *          abstract and final.
 * @compile/fail/ref=AbstractFinalModifierConflict.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractFinalModifierConflict.java
 */
abstract final class AbstractFinalModifierConflict { }
