/*
 * @test
 * @summary JLS 15.20 (Java SE 8): the relational operators are syntactically
 *          left-associative and their result type is always boolean; a < b < c
 *          parses as (a < b) < c, and < is not an operator on boolean values,
 *          so it is a compile-time error.
 * @compile/fail/ref=RelationalChainedComparison.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RelationalChainedComparison.java
 */

class RelationalChainedComparison {
    boolean m() { return 1 < 2 < 3; }
}
