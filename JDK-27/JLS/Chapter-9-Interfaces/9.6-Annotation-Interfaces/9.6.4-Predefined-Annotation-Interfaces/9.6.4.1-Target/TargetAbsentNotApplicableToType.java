/*
 * @test
 * @summary JLS 9.6.4.1: if the Target meta-annotation is not present on the
 *          declaration of an annotation interface A, then A is not applicable in type contexts.
 * @compile/fail/ref=TargetAbsentNotApplicableToType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TargetAbsentNotApplicableToType.java
 */

@interface N {}

class TargetAbsentNotApplicableToType {
    java.util.List<@N String> x;   // error: N is not applicable in type contexts
}
