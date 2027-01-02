/*
 * @test
 * @summary JLS 15.28.1: it is a compile-time error if the switch block of a
 *          switch expression consists of switch labeled statement groups and
 *          the switch block has one or more switch labels after the last
 *          switch labeled statement group.
 * @compile/fail/ref=SwitchExpressionLabelAfterLastGroup.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchExpressionLabelAfterLastGroup.java
 */

class SwitchExpressionLabelAfterLastGroup {
    int x = 1;
    Object f() {
        return switch (x) {
            case 1: yield 1;
            default: yield 2;
            case 2:              // label after the last statement group
        };
    }
}
