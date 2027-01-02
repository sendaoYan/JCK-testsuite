/*
 * @test
 * @summary JLS 7.6 (Java SE 8): if and only if packages are stored in a file
 *          system, the host system may choose to enforce that there is at most
 *          one public top-level type per compilation unit. javac enforces this
 *          optional restriction, so two public top-level types in one file are
 *          rejected.
 * @compile/fail/ref=TwoPublicTypes.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TwoPublicTypes.java
 */

public class TwoPublicTypes {}

public class AlsoPublic {}   // error: class AlsoPublic is public, should be in its own file
