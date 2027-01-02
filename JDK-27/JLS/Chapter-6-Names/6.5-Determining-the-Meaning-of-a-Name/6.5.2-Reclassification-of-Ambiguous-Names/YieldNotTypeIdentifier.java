/*
 * @test
 * @summary JLS 6.5.2: a potential type name must be a valid TypeIdentifier.
 *          yield is a restricted identifier and cannot be used as the name of a
 *          type declaration.
 * @compile/fail/ref=YieldNotTypeIdentifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US YieldNotTypeIdentifier.java
 */

class yield {}
