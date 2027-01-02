/*
 * @test
 * @summary JLS 9.6: an annotation interface declaration cannot be sealed.
 *          javac rejects "sealed" before an annotation interface during parsing
 *          with compiler.err.class.method.or.field.expected rather than a
 *          dedicated 9.6 semantic check; a "non-sealed" annotation interface is
 *          rejected by the 9.1.1.4 rule (non.sealed.with.no.sealed.supertype)
 *          because an annotation interface has no sealed supertype.
 * @compile/fail/ref=AnnotationInterfaceSealed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationInterfaceSealed.java
 */

sealed @interface AnnotationInterfaceSealed {}   // error: parsed as invalid modifier (class.method.or.field.expected)
