/*
 * @test
 * @summary JLS 8.1.5 (Java SE 8): if an InterfaceType in an implements clause has type
 *          arguments, none may be wildcard type arguments.
 * @compile/fail/ref=ImplementsWithWildcardTypeArgument.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ImplementsWithWildcardTypeArgument.java
 */
interface I<T> { }
class ImplementsWithWildcardTypeArgument implements I<?> { }   // error: unexpected type (wildcard)
