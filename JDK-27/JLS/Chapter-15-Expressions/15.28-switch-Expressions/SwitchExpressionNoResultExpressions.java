/*
 * @test
 * @summary JLS 15.28.1: it is a compile-time error if a switch expression has
 *          no result expressions. This holds for a rule block without yield,
 *          for a throw-only rule, and for a labeled statement group without
 *          yield.
 * @compile/fail/ref=SwitchExpressionNoResultExpressions.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchExpressionNoResultExpressions.java
 */

class SwitchExpressionNoResultExpressions {
    int x = 1;
    Object a() { return switch (x) { default -> { } }; }
    Object b() { return switch (x) { default -> throw new RuntimeException(); }; }
    Object c() { return switch (x) { default: }; }
}
