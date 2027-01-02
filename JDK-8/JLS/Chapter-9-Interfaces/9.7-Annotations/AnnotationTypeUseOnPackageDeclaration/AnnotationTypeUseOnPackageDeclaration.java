/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): it is a compile-time error if an annotation of
 *          type T is syntactically a modifier for a package declaration, but T
 *          is not applicable to package declarations (TYPE_USE is not PACKAGE).
 * @compile/fail/ref=AnnotationTypeUseOnPackageDeclaration.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US pkg/PackageTA.java pkg/package-info.java
 */
