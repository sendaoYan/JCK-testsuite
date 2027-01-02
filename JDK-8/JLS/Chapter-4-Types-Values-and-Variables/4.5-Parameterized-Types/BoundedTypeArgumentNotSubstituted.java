/*
 * @test
 * @summary JLS 4.5 (Java SE 8): each type argument Ti must be a subtype of
 *          S[F1:=T1,...,Fn:=Tn] for every bound type S; in
 *          Bounded<Object, ArrayList<String>>, U's bound List<T> becomes
 *          List<Object>, which ArrayList<String> does not satisfy.
 * @compile/fail/ref=BoundedTypeArgumentNotSubstituted.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BoundedTypeArgumentNotSubstituted.java
 */

import java.util.ArrayList;
import java.util.List;

class Bounded<T, U extends List<T>> {}

class BoundedTypeArgumentNotSubstituted {
    Bounded<Object, ArrayList<String>> bad;
}
