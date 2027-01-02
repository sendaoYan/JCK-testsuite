/*
 * @test
 * @summary JLS 7.5.4: the TypeName of a static-import-on-demand
 *          declaration must be a canonical name (qualified); an unqualified
 *          type name is a compile-time error. The exact diagnostic text is
 *          javac implementation behavior.
 * @compile/fail/ref=StaticImportOnDemandUnqualified.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticImportOnDemandUnqualified.java
 */

import static Math.*;

class T {
}
