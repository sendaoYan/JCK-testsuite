/*
 * @test
 * @summary JLS 7.5.5: a single-module-import declaration imports, on demand, all
 *          public top level classes and interfaces in the packages exported by
 *          a named module; it can be used in a source file that is not itself
 *          part of a module. The imported types are referenced by simple name.
 * @run main SingleModuleImport
 */

import module java.xml;

public class SingleModuleImport {
    public static void main(String[] args) {
        // DocumentBuilderFactory is exported by module java.xml (package
        // javax.xml.parsers); the simple name is available via the import.
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        if (f == null) throw new AssertionError("DocumentBuilderFactory");

        // InputSource is exported by module java.xml (package org.xml.sax).
        InputSource is = new InputSource("sys-id");
        if (!"sys-id".equals(is.getSystemId()))
            throw new AssertionError("InputSource: " + is.getSystemId());

        System.out.println("PASS");
    }
}
