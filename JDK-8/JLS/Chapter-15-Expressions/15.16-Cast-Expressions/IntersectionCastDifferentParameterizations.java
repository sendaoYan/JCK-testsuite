/*
 * @test
 * @summary JLS 15.16 (Java SE 8): in an intersection cast no two listed
 *          types may be subtypes of different parameterizations of the same
 *          generic interface.
 * @compile/fail/ref=IntersectionCastDifferentParameterizations.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntersectionCastDifferentParameterizations.java
 */

interface A extends java.util.List<String> { }
interface B extends java.util.List<Integer> { }

class IntersectionCastDifferentParameterizations {
    Object o(Object x) {
        return (A & B) x;   // error: A and B are subtypes of different List parameterizations
    }
}
