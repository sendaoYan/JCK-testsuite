/*
 * @test
 * @summary JLS 9.6.4.9: FunctionalInterface is legal on an interface that has
 *          one abstract method besides default methods and Object methods such
 *          as boolean equals(Object).
 * @compile FunctionalInterfaceDefaultAndObjectMethods.java
 */

@FunctionalInterface
interface Pos {
    boolean equals(Object o);
    int m();
    default int helper() { return m() + 1; }
}
