/*
 * @test
 * @summary JLS 9.7.3 (Example 9.7.3-1): a Class-typed element constrained by a
 *          bounded wildcard accepts only a class literal that is commensurate
 *          with the element type; String.class is illegal for
 *          Class<? extends Formatter>.
 * @compile/fail/ref=SingleElementAnnotationClassBound.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SingleElementAnnotationClassBound.java
 */

interface Formatter {}
class GorgeousFormatter implements Formatter {}

@interface PrettyPrinter {
    Class<? extends Formatter> value();
}

@PrettyPrinter(String.class)
class SingleElementAnnotationClassBound {}
