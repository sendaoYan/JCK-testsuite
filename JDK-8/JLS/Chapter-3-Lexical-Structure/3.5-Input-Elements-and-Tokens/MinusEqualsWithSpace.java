/*
 * @test
 * @summary JLS 3.5 (Java SE 8): the characters - and = can form the operator
 *          token -= only if there is no intervening white space or comment;
 *          with a space between them they are separate tokens and the
 *          expression is invalid.
 * @compile/fail/ref=MinusEqualsWithSpace.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MinusEqualsWithSpace.java
 */
public class MinusEqualsWithSpace {
    public static void main(String[] args) {
        int x = 5;
        x - = 2;
    }
}
