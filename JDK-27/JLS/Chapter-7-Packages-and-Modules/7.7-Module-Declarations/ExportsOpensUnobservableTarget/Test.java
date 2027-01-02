/*
 * @test
 * @summary JLS 7.7.2: it is permitted for the to clause of an exports or
 *          opens directive to specify a module which is not observable, and
 *          exports and opens may name the same package (the unqualified
 *          exports and the opens directive grant different kinds of access).
 * @compile m/module-info.java m/p/X.java
 */
