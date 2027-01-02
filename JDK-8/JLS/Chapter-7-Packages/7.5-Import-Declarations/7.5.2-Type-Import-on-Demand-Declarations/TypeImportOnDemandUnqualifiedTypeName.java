/*
 * @test
 * @summary JLS 7.5.2 (Java SE 8): if the PackageOrTypeName of a
 *          type-import-on-demand denotes a type, the name must be qualified;
 *          import Outer.*; where Outer is a same-package type is a compile-time
 *          error (Outer does not exist as a package), and the cascading
 *          reference to Inner cannot be resolved.
 * @compile/fail/ref=TypeImportOnDemandUnqualifiedTypeName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Outer.java TypeImportOnDemandUnqualifiedTypeName.java
 */

import Outer.*;

class TypeImportOnDemandUnqualifiedTypeName {
    Inner i;   // error: Inner cannot be resolved
}
