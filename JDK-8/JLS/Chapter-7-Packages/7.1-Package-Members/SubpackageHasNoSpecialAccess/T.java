/*
 * @test
 * @summary JLS 7.1 (Java SE 8): there is no special access relationship between
 *          a package and its subpackages; oliver.twist has no better access to
 *          oliver.Hidden's package-access field than any other package.
 * @compile/fail/ref=T.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US oliver/Hidden.java T.java
 */

package oliver.twist;

class T {
    int x = new oliver.Hidden().v;   // error: v is not public
}
