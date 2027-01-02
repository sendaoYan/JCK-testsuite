/*
 * @test
 * @summary JLS 8.1.6: if a sealed class is associated with a named module,
 *          every class specified in its permits clause must be associated with
 *          the same module; a permitted direct subclass declared in a different
 *          package of the same module is legal.
 * @build m/*
 * @run main m/a.Main
 */
