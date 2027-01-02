/*
 * @test
 * @summary JLS 7.5.3 (Java SE 8): the Identifier of a single-static-import must
 *          name at least one accessible static member; a private static field
 *          is not accessible, so the import is a compile-time error.
 * @compile/fail/ref=SingleStaticImportPrivateMember.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US api/Api.java SingleStaticImportPrivateMember.java
 */

package p;

import static api.Api.priv;   // error: priv is private static

class SingleStaticImportPrivateMember {}
