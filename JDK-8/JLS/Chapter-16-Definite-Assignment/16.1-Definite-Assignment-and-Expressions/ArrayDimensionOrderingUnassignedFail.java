/*
 * @test
 * @summary JLS 16.1.10 (Java SE 8): for an array instance creation
 *          expression, a dimension expression other than the first is
 *          [un]assigned before it iff it is [un]assigned after the dimension
 *          expression to its left; the first dimension x is not definitely
 *          assigned before the second dimension assigns it.
 * @compile/fail/ref=ArrayDimensionOrderingUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayDimensionOrderingUnassignedFail.java
 */

class ArrayDimensionOrderingUnassignedFail {
    void m() {
        int x;
        int[][] b = new int[x][(x = 1)];   // error: variable x might not have been initialized
    }
}
