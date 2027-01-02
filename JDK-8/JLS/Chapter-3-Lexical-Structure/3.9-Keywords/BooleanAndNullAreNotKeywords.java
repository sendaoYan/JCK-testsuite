/*
 * @test
 * @summary JLS 3.9 (Java SE 8): true and false are technically boolean
 *          literals (JLS 3.10.3) and null is technically the null literal
 *          (JLS 3.10.7), not keywords, but like keywords they cannot be used
 *          as identifiers (JLS 3.8).
 * @compile/fail/ref=BooleanAndNullAreNotKeywords.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BooleanAndNullAreNotKeywords.java
 */

public class BooleanAndNullAreNotKeywords {
    int true;
    int false;
    int null;
}
