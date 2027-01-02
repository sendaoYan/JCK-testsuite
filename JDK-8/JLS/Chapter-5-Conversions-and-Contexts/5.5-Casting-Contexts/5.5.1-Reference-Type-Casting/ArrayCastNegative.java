/*
 * @test
 * @summary JLS 5.5.1 (Java SE 8): if S is an array type, then: to a class
 *          type T only Object is allowed; to an interface type T only
 *          Serializable or Cloneable is allowed; to an array type TC[] the
 *          component types must be the same primitive type or SC must be
 *          cast-convertible to TC.
 * @compile/fail/ref=ArrayCastNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayCastNegative.java
 */

class ArrayCastNegative {
    void toClass() {
        String a = (String) new String[1];   // T not Object
    }

    void toInterface() {
        CharSequence b = (CharSequence) new String[1];                 // not Serializable/Cloneable
        String[] c = (String[]) (CharSequence) new StringBuilder();    // interface S -> array T
    }

    void toArray() {
        long[] d = (long[]) new int[1];              // different primitive component types
        String[] e = (String[]) new Integer[1];      // Integer cannot be cast to String
    }
}
