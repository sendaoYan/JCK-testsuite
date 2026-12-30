/*
 * @test
 * @summary JLS 7.6 (Java SE 8): a compilation unit may contain at most one public
 *          top-level type.
 * @compile/fail/ref=TwoPublicTypes.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TwoPublicTypes.java
 */

public class TwoPublicTypes {}

public class AlsoPublic {}   // error: class AlsoPublic is public, should be in its own file
