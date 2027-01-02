/*
 * @test
 * @summary JVMS 4.1: a class file starts with the magic number 0xCAFEBABE
 *          followed by minor_version and major_version.  The magic number is
 *          version-independent; the major_version matches the class file
 *          version emitted by the JDK under test (Java SE feature release + 44).
 * @run main ClassFileMagicTest
 */
import java.io.*;

public class ClassFileMagicTest {
    public static void main(String[] args) throws Exception {
        InputStream in = ClassFileMagicTest.class.getResourceAsStream("ClassFileMagicTest.class");
        DataInputStream d = new DataInputStream(in);
        int magic = d.readInt();
        int minor = d.readUnsignedShort();
        int major = d.readUnsignedShort();
        d.close();

        if (magic != 0xCAFEBABE) throw new AssertionError("bad magic: " + Integer.toHexString(magic));
        if (minor != 0) throw new AssertionError("minor version: " + minor);
        int expectedMajor = Runtime.version().feature() + 44;
        if (major != expectedMajor) throw new AssertionError("major version: " + major + ", expected " + expectedMajor);
        System.out.println("PASS");
    }
}
