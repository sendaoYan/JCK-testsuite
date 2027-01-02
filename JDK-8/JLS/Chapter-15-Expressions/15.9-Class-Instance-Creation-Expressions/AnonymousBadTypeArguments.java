/*
 * @test
 * @summary JLS 15.9.1 (Java SE 8): for an anonymous class creation whose
 *          ClassOrInterfaceTypeToInstantiate ends with TypeArguments, "must
 *          denote a well-formed parameterized type (§4.5), or a compile-time
 *          error occurs."
 * @compile/fail/ref=AnonymousBadTypeArguments.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousBadTypeArguments.java
 */

class AnonymousBadTypeArguments {
    Object o = new java.util.ArrayList<String, Integer>() { };   // error: wrong number of type arguments
}
