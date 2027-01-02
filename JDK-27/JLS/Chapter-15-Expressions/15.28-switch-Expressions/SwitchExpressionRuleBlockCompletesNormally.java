/*
 * @test
 * @summary JLS 15.28.1: it is a compile-time error if the switch block of a
 *          switch expression consists of switch rules but one or more switch
 *          rule blocks can complete normally.
 * @compile/fail/ref=SwitchExpressionRuleBlockCompletesNormally.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchExpressionRuleBlockCompletesNormally.java
 */

class SwitchExpressionRuleBlockCompletesNormally {
    int x = 1;
    Object f() {
        return switch (x) {
            case 1 -> { yield 1; }
            default -> { int y = 2; }   // can complete normally
        };
    }
}
