/*
 * @test
 * @summary JLS 16.1.4 / 16.1.2: !a is definitely assigned when true iff a is
 *          definitely assigned when false, and a && b is definitely assigned
 *          when false iff both a and b are definitely assigned when false; a
 *          variable assigned only in the right operand of && is therefore not
 *          definitely assigned in the then-branch of "if (!(a && b))".
 * @compile/fail/ref=ConditionalAndComplementUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndComplementUnassignedFail.java
 */

class ConditionalAndComplementUnassignedFail {
    int m(boolean b) {
        int x;
        if (!(b && (x = 1) == 1)) {
            return x;   // error: variable x might not have been initialized
        }
        return 0;
    }
}
