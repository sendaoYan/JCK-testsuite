/*
 * @test
 * @summary JLS 7.7.6 (run-time supplement): java.sql is observable, so module
 *          m can require it and java.sql is present in the boot layer's
 *          resolved configuration. Compile-time observability is exercised by
 *          RequiresNonexistentModule (negative) and multi-module compilation.
 * @build m/*
 * @run main m/p.Main
 */
