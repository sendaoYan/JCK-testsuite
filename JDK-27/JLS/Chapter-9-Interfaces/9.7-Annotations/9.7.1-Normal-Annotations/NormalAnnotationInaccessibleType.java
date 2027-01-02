/*
 * @test
 * @summary JLS 9.7.1: the TypeName in an annotation must name an accessible
 *          annotation interface, or a compile-time error occurs.
 * @compile/fail/ref=NormalAnnotationInaccessibleType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NormalAnnotationInaccessibleType.java
 */

class Holder {
    private @interface P {}
}

@Holder.P
class NormalAnnotationInaccessibleType {}
