/*
 * @test
 * @summary JLS 7.7.2: an exports directive grants compile-time and run-time
 *          access to public types and members of a package and reflective
 *          access to those public members only, while an opens directive
 *          grants reflective access to all types and members of a package.
 *          A client module can access an exported package at compile time and
 *          reflectively open an opened package, but cannot deeply reflect on
 *          a package that is only exported.
 * @build m/* client/*
 * @run main client/app.Main
 */
