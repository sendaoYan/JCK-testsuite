/*
 * @test
 * @summary JLS 8.4.8.1 (Example 8.4.8.1-2): putstr declared in BufferOutput
 *          invokes the overriding putchar of LineBufferOutput; the program
 *          produces the output "lbo", "print", "lbo".
 * @run main BufferOutputExample
 */

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

class BufferOutput {
    private OutputStream o;
    BufferOutput(OutputStream o) { this.o = o; }
    protected byte[] buf = new byte[512];
    protected int pos = 0;
    public void putchar(char c) throws IOException {
        if (pos == buf.length) flush();
        buf[pos++] = (byte)c;
    }
    public void putstr(String s) throws IOException {
        for (int i = 0; i < s.length(); i++)
            putchar(s.charAt(i));
    }
    public void flush() throws IOException {
        o.write(buf, 0, pos);
        pos = 0;
    }
}

class LineBufferOutput extends BufferOutput {
    LineBufferOutput(OutputStream o) { super(o); }
    public void putchar(char c) throws IOException {
        super.putchar(c);
        if (c == '\n') flush();
    }
}

public class BufferOutputExample {
    public static void main(String[] args) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(baos, true, "UTF-8"));
        try {
            LineBufferOutput lbo = new LineBufferOutput(System.out);
            lbo.putstr("lbo\nlbo");
            System.out.print("print\n");
            lbo.putstr("\n");
        } finally {
            System.setOut(original);
        }
        String out = baos.toString("UTF-8");
        if (!out.equals("lbo\nprint\nlbo\n"))
            throw new AssertionError("unexpected output: [" + out + "]");
        System.out.println("PASS");
    }
}
