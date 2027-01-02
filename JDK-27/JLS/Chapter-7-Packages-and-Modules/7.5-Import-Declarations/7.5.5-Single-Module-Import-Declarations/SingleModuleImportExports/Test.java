/*
 * @test
 * @summary JLS 7.5.5: a single-module-import declaration imports, on demand,
 *          all public top level classes and interfaces of (1) packages
 *          exported by the named module to the current module and (2)
 *          packages exported by modules read due to reading the named module
 *          (through requires transitive). Example 7.5.5-1: p1, p2 and p10 are
 *          imported by import module mone; p3 and p11 are not.
 * @build mzero/* mone/* mthree/* mfour/* mfive/*
 * @run main mzero/q.C
 */
