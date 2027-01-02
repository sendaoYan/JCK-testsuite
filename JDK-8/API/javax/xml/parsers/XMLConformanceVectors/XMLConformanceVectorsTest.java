/*
 * @test
 * @summary W3C XML 1.0 conformance vectors exercised through JAXP
 *          (javax.xml.parsers SAXParser + DocumentBuilder and org.xml.sax):
 *          well-formedness violations, illegal characters, character
 *          references and entities, namespaces, and DTD validity all report
 *          SAXParseException (fatal) or error() (validity) consistently.
 * @run main/othervm XMLConformanceVectorsTest
 */

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.StringReader;

public class XMLConformanceVectorsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static InputSource in(String s) {
        return new InputSource(new StringReader(s));
    }

    // Parse a document through a namespace-aware, non-validating SAXParser.
    // Return the fatal SAXParseException, or null if the document parsed.
    static SAXParseException saxFatal(String xml) {
        try {
            SAXParserFactory f = SAXParserFactory.newInstance();
            f.setNamespaceAware(true);
            SAXParser p = f.newSAXParser();
            p.parse(in(xml), new DefaultHandler());
            return null;
        } catch (SAXParseException e) {
            return e;
        } catch (Exception e) {
            return null;
        }
    }

    // Same through a namespace-aware, non-validating DocumentBuilder.
    static SAXParseException domFatal(String xml) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            DocumentBuilder db = f.newDocumentBuilder();
            db.parse(in(xml));
            return null;
        } catch (SAXParseException e) {
            return e;
        } catch (Exception e) {
            return null;
        }
    }

    // A malformed/illegal document must fail as a SAXParseException carrying a
    // positive line and column, identically through SAX and DOM entry points.
    static void expectFatal(String name, String xml) {
        SAXParseException s = saxFatal(xml);
        check(s != null && s.getLineNumber() > 0 && s.getColumnNumber() > 0,
              name + ": SAX must throw SAXParseException with position");
        SAXParseException d = domFatal(xml);
        check(d != null && d.getLineNumber() > 0 && d.getColumnNumber() > 0,
              name + ": DOM must throw SAXParseException with position");
    }

    public static void main(String[] args) throws Exception {
        testWellFormedness();
        testIllegalCharacters();
        testCharacterReferences();
        testEntities();
        testNamespaces();
        testDtdValidity();

        System.out.println("PASS (" + passed + " assertions)");
    }

    // ---- WFC: well-formedness constraints (fatal) ----
    static void testWellFormedness() {
        expectFatal("mismatched end tag", "<a></b>");
        expectFatal("unclosed element", "<a><b></a>");
        expectFatal("multiple root elements", "<a/><b/>");
        expectFatal("text after root element", "<a/>tail");
        expectFatal("duplicate attribute", "<a x=\"1\" x=\"2\"/>");
        expectFatal("unterminated attribute quote", "<a x=\"1>");
        expectFatal("invalid element name", "<1a/>");
        expectFatal("undeclared namespace prefix", "<p:a/>");
    }

    // ---- XML 1.0 production [2] Char: illegal characters are fatal ----
    static void testIllegalCharacters() {
        expectFatal("control char in content", "<a>\u0001</a>");
        expectFatal("control char in attribute", "<a x=\"\u0001\"/>");
        expectFatal("non-character U+FFFF", "<a>\uFFFF</a>");
        expectFatal("non-character U+FFFE", "<a>\uFFFE</a>");
        expectFatal("']]>' in content", "<a>]]></a>");
        // U+FFFD (REPLACEMENT CHARACTER) is a legal Char and must parse.
        check(saxFatal("<a>\uFFFD</a>") == null, "U+FFFD is legal character content");
    }

    // ---- WFC: character references and predefined entities ----
    static void testCharacterReferences() throws Exception {
        SAXParserFactory f = SAXParserFactory.newInstance();
        f.setNamespaceAware(true);
        SAXParser p = f.newSAXParser();
        final StringBuilder sb = new StringBuilder();
        p.parse(in("<a>&#65;&#x41;&amp;&lt;&gt;&quot;&apos;</a>"), new DefaultHandler() {
            public void characters(char[] ch, int s, int l) {
                sb.append(new String(ch, s, l));
            }
        });
        check(sb.toString().equals("AA&<>\"'"),
              "numeric + predefined entity decoding: " + sb);

        // Character references that are not legal Char values are fatal.
        expectFatal("character reference to U+0000", "<a>&#0;</a>");
        expectFatal("character reference beyond U+10FFFF", "<a>&#x110000;</a>");
    }

    // ---- entities: undefined entity is fatal; external entity resolvable ----
    static void testEntities() throws Exception {
        expectFatal("undefined entity", "<a>&foo;</a>");

        SAXParserFactory f = SAXParserFactory.newInstance();
        f.setNamespaceAware(true);
        SAXParser p = f.newSAXParser();
        final StringBuilder sb = new StringBuilder();
        p.parse(in("<!DOCTYPE r SYSTEM 'http://example.invalid/x.dtd'><r>&e;</r>"),
                new DefaultHandler() {
                    public InputSource resolveEntity(String pub, String sys) {
                        return new InputSource(new StringReader("<!ENTITY e 'RESOLVED'>"));
                    }
                    public void characters(char[] ch, int s, int l) {
                        sb.append(new String(ch, s, l));
                    }
                });
        check(sb.toString().equals("RESOLVED"), "external entity resolved by EntityResolver");
    }

    // ---- namespaces: declared prefix binds to URI ----
    static void testNamespaces() throws Exception {
        SAXParserFactory f = SAXParserFactory.newInstance();
        f.setNamespaceAware(true);
        SAXParser p = f.newSAXParser();
        final String[] uri = { null };
        p.parse(in("<r xmlns:p='urn:parts'><p:c/></r>"), new DefaultHandler() {
            public void startElement(String u, String l, String q, Attributes a) {
                if ("c".equals(l)) uri[0] = u;
            }
        });
        check("urn:parts".equals(uri[0]), "declared prefix resolves to namespace URI");
    }

    // ---- DTD: validating parser accepts valid doc, reports invalid one ----
    static void testDtdValidity() throws Exception {
        SAXParserFactory f = SAXParserFactory.newInstance();
        f.setNamespaceAware(true);
        f.setValidating(true);
        SAXParser p = f.newSAXParser();

        String dtd = "<!DOCTYPE r [<!ELEMENT r (a,b)><!ELEMENT a (#PCDATA)><!ELEMENT b (#PCDATA)>]>";

        final int[] errors = { 0 };
        final boolean[] fatal = { false };
        p.parse(in(dtd + "<r><a>1</a><b>2</b></r>"), new DefaultHandler() {
            public void error(SAXParseException e) { errors[0]++; }
            public void fatalError(SAXParseException e) throws SAXException {
                fatal[0] = true;
                throw e;
            }
        });
        check(errors[0] == 0 && !fatal[0], "validating parser accepts DTD-valid document");

        final int[] errors2 = { 0 };
        final boolean[] fatal2 = { false };
        p.parse(in(dtd + "<r><b>2</b></r>"), new DefaultHandler() {
            public void error(SAXParseException e) { errors2[0]++; }
            public void fatalError(SAXParseException e) throws SAXException {
                fatal2[0] = true;
                throw e;
            }
        });
        check(errors2[0] > 0, "DTD-invalid document reported via error()");
        check(!fatal2[0], "validity error is recoverable, not fatal");
    }
}
