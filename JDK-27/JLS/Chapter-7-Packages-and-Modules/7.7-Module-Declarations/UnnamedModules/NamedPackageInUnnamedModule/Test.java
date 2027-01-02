/*
 * @test
 * @summary JLS 7.7.5: the host system may associate ordinary compilation
 *          units in a named package with an unnamed module; such a module is
 *          not named and exports and opens every package associated with it.
 * @compile p/X.java
 * @run main p.X
 */
