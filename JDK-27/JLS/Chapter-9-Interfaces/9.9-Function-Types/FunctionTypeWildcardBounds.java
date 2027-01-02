/*
 * @test
 * @summary JLS 9.9: the function type of a parameterized functional interface
 *          type with wildcard arguments uses the bounds of the corresponding
 *          type parameters to derive the non-wildcard parameterization.
 * @compile FunctionTypeWildcardBounds.java
 */

interface Box<T extends Number> {
    void accept(T t);
}

class FunctionTypeWildcardBounds {
    Box<?> b1 = (Number n) -> {};             // unbound wildcard uses bound Number
    Box<? extends Integer> b2 = (Integer i) -> {};   // glb(Integer, Number) = Integer
    Box<? super Integer> b3 = (Integer i) -> {};     // lower bound Integer
}
