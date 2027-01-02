/*
 * @test
 * @summary JLS 8.3.3: reading an instance variable on the right hand side of an
 *          assignment in an instance initializer before its declarator is a
 *          compile-time error (only the left hand side is exempt).
 * @compile/fail/ref=ForwardReferenceSelfAssignmentInInitializer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForwardReferenceSelfAssignmentInInitializer.java
 */
class ForwardReferenceSelfAssignmentInInitializer {
    {
        j = j + 1;   // error: illegal forward reference to j
    }
    int j;
}
