/*
 * @test
 * @summary JLS 7.5: the scope of an import declaration does not include the
 *          package declaration of the current compilation unit except for
 *          the annotations of the package declaration; an imported annotation
 *          can annotate the package declaration in package-info.java.
 * @compile ann/MyAnno.java p/package-info.java p/A.java
 * @run main p.A
 */
