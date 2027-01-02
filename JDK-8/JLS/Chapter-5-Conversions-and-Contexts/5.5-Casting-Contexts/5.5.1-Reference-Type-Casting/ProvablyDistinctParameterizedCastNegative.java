/*
 * @test
 * @summary JLS 5.5.1 (Java SE 8): if there exist a supertype X of T and a
 *          supertype Y of S that are provably distinct parameterized types
 *          with the same erasure, a cast from S to T is a compile-time error.
 *          Covers class-to-class, class-to-interface, interface-to-class and
 *          interface-to-final-class combinations.
 * @compile/fail/ref=ProvablyDistinctParameterizedCastNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ProvablyDistinctParameterizedCastNegative.java
 */

import java.util.ArrayList;
import java.util.List;

class ProvablyDistinctParameterizedCastNegative {
    void classToClass(List<Integer> li, ArrayList<Integer> ai) {
        List<String> a = (List<String>) li;
        ArrayList<String> b = (ArrayList<String>) ai;
    }

    void classToInterface(String s) {
        Comparable<Integer> c = (Comparable<Integer>) s;
    }

    void interfaceToClass(List<String> ls) {
        ArrayList<Integer> d = (ArrayList<Integer>) ls;
    }

    void interfaceToFinalClass(Comparable<Integer> ci) {
        String e = (String) ci;
    }
}
