/*
 * @test
 * @summary JLS 7.7: an open module grants reflective access to types in all
 *          its packages, as if all packages had been opened, while a normal
 *          module grants such reflective access only to explicitly opened
 *          packages. A client module sees private members of a non-exported
 *          package in an open module, but not of an exported package in a
 *          normal module.
 * @build openmod/* normalmod/* client/*
 * @run main client/app.Main
 */
