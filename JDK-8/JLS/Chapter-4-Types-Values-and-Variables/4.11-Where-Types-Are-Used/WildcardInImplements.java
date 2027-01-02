/*
 * @test
 * @summary JLS 4.11 (Java SE 8): an implements clause of a class declaration
 *          requires a parameterized reference type to have no wildcard type
 *          arguments; implementing List<?> is a compile-time error.
 * @compile/fail/ref=WildcardInImplements.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardInImplements.java
 */

import java.util.List;

class WildcardInImplements implements List<?> {}
