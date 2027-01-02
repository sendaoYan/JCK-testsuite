/*
 * @test
 * @summary JLS 5.5.1 (Java SE 8): when T is a type variable the rules are
 *          applied recursively with its upper bound; when S is a type variable
 *          they are applied recursively with its upper bound (including an
 *          intersection bound, whose components must all be castable to T).
 * @compile/fail/ref=TypeVariableCastNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeVariableCastNegative.java
 */

class TypeVariableCastNegative {
    <T extends String> T targetBoundFromClass(Integer i) {
        return (T) i;
    }

    <T extends String> T targetBoundFromInterface(Runnable r) {
        return (T) r;
    }

    <T extends String> T targetBoundFromArray(int[] a) {
        return (T) a;
    }

    <T extends Number> String sourceBound(T t) {
        return (String) t;
    }

    <T extends Runnable & java.io.Serializable> String sourceIntersectionBound(T t) {
        return (String) t;
    }
}
