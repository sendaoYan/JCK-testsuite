/*
 * @test
 * @summary JLS 7.3 (Java SE 8): import declarations must precede top level type
 *          declarations; a type declaration before an import declaration is a
 *          compile-time error (class, interface, or enum expected).
 * @compile/fail/ref=TypeDeclarationBeforeImport.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeDeclarationBeforeImport.java
 */

class First {}

import java.util.Vector;
