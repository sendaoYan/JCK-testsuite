/*
 * @test
 * @summary JLS 7.5.3 (Java SE 8): the Identifier of a single-static-import must
 *          name at least one accessible static member; a package-access static
 *          field is not accessible from another package, so the import is a
 *          compile-time error.
 * @compile/fail/ref=SingleStaticImportInaccessibleMember.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US api/Api.java SingleStaticImportInaccessibleMember.java
 */

package p;

import static api.Api.pack;   // error: pack has package access in api

class SingleStaticImportInaccessibleMember {}
