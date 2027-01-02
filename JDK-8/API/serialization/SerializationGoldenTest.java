/*
 * @test
 * @summary W3-B 跨版本黄金 .ser 序列化兼容库：对 12 个核心 Serializable 类
 *          (java.util.Date/Currency/UUID, java.net.URI, ArrayList, HashMap,
 *          TreeMap, java.io.File, java.awt.Color, BigInteger, BigDecimal,
 *          java.util.regex.Pattern) 校验：
 *          (1) 黄金字节流反序列化后对象 equals 预期构造值（真值比对，有鉴别力）；
 *          (2) 再序列化字节流与黄金字节流逐字节一致（File 仅归一化结尾平台分隔符）；
 *          (3) ObjectStreamClass.lookup(clazz).getSerialVersionUID() 与黄金 suid 一致。
 *          类不可用或不可序列化时抛 jtreg.SkippedException，绝不静默 PASS。
 * @library /lib
 * @run main SerializationGoldenTest
 */

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Currency;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Pattern;

public class SerializationGoldenTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static byte[] decode(String b64) {
        return Base64.getDecoder().decode(b64);
    }

    // 黄金文件存放在 <test.src>/golden/<Name>.b64（单行 base64）。jtreg 保证 test.src
    // 指向测试源目录；golden 子目录数据文件不会被打包进 classes 目录，故走文件系统。
    static byte[] golden(String name) {
        String dir = System.getProperty("test.src");
        if (dir == null) dir = ".";
        try {
            StringBuilder sb = new StringBuilder();
            for (String line : Files.readAllLines(Paths.get(dir, "golden", name + ".b64"))) {
                sb.append(line.trim());
            }
            return decode(sb.toString());
        } catch (java.io.IOException e) {
            throw new AssertionError("cannot read golden file " + name + ": " + e);
        }
    }

    static Object deserialize(byte[] b) {
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(b))) {
            return ois.readObject();
        } catch (Exception e) {
            throw new AssertionError("deserialize failed: " + e, e);
        }
    }

    static byte[] serialize(Object o) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(o);
        } catch (java.io.IOException e) {
            throw new AssertionError("serialize failed: " + e, e);
        }
        return bos.toByteArray();
    }

    // 公共校验：类可用/可序列化 → 校验 SUID → 反序列化黄金流 → 再序列化逐字节一致。
    // 返回反序列化对象，供调用方做真值比对（equals + 字段级鉴别）。
    static Object verifyStream(String name, String className, long goldenSuid) {
        Class<?> clazz;
        try {
            clazz = Class.forName(className, false, SerializationGoldenTest.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new jtreg.SkippedException("class unavailable: " + className);
        }
        if (!Serializable.class.isAssignableFrom(clazz)) {
            throw new jtreg.SkippedException("class not Serializable: " + className);
        }

        ObjectStreamClass osc = ObjectStreamClass.lookup(clazz);
        check(osc != null, name + ": ObjectStreamClass.lookup non-null");
        check(osc.getSerialVersionUID() == goldenSuid,
              name + ": serialVersionUID == " + goldenSuid + " (got " + osc.getSerialVersionUID() + ")");

        byte[] g = golden(name);
        Object revived = deserialize(g);
        check(revived != null, name + ": deserialized non-null");
        check(clazz.isInstance(revived), name + ": deserialized instance of " + className);

        byte[] round = serialize(revived);
        byte[] want = normalize(name, g);
        check(Arrays.equals(round, want),
              name + ": re-serialized bytes identical to golden (round=" + round.length
              + " golden=" + want.length + " bytes)");
        return revived;
    }

    // File 的序列化形式在结尾以 writeChar 写入平台 separatorChar（Linux='/'、Windows='\\'）。
    // 黄金文件按 Linux '/' 形式存储；比较前把结尾分隔符归一到当前平台分隔符，其余字节必须一致。
    // 尾部结构固定为：... 0x77 0x02 <hi=0x00> <lo=separatorChar> 0x78（blockdata + 结束符）。
    static byte[] normalize(String name, byte[] g) {
        if (!name.equals("File")) return g;
        byte[] n = g.clone();
        int len = n.length;
        if (len < 3) throw new AssertionError("File golden stream too short");
        if (n[len - 1] != 0x78) throw new AssertionError("File golden tail: expected endblock 0x78");
        if (n[len - 3] != 0x00 || n[len - 2] != '/') throw new AssertionError("File golden tail: expected separator '/'");
        n[len - 3] = 0x00;
        n[len - 2] = (byte) File.separatorChar;
        return n;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        // java.util.Date：单个 long 时间戳。
        Date d = (Date) verifyStream("Date", "java.util.Date", 7523967970034938905L);
        check(d.equals(new Date(1700000000123L)), "Date: revived equals expected");
        check(d.getTime() == 1700000000123L, "Date: epoch millis == 1700000000123");

        // java.util.Currency：ISO 4217 货币代码字符串。
        Currency cu = (Currency) verifyStream("Currency", "java.util.Currency", -158308464356906721L);
        check(cu.equals(Currency.getInstance("USD")), "Currency: revived equals USD");
        check("USD".equals(cu.getCurrencyCode()), "Currency: currency code == USD");

        // java.util.UUID：两个 long（mostSigBits/leastSigBits）。
        UUID u = (UUID) verifyStream("UUID", "java.util.UUID", -4856846361193249489L);
        check(u.equals(UUID.fromString("00112233-4455-6677-8899-aabbccddeeff")), "UUID: revived equals expected");
        check(u.getMostSignificantBits() == 0x0011223344556677L
              && u.getLeastSignificantBits() == 0x8899aabbccddeeffL, "UUID: 128 bits preserved");

        // java.net.URI：原始字符串。
        URI uri = (URI) verifyStream("URI", "java.net.URI", -6052424284110960213L);
        check(uri.equals(URI.create("https://example.com:8443/a/b?q=hello%20world#frag")), "URI: revived equals expected");
        check("https://example.com:8443/a/b?q=hello%20world#frag".equals(uri.toString()), "URI: string preserved");

        // java.util.ArrayList：size + 元素顺序。
        List<String> al = (List<String>) verifyStream("ArrayList", "java.util.ArrayList", 8683452581122892189L);
        check(al.equals(new ArrayList<String>(Arrays.asList("alpha", "beta", "gamma"))), "ArrayList: revived equals expected");
        check(al.size() == 3 && "alpha".equals(al.get(0)) && "beta".equals(al.get(1)) && "gamma".equals(al.get(2)),
              "ArrayList: size==3 and element order preserved");

        // java.util.HashMap：键值对（含 null 之外的映射）。
        Map<Object, Object> hm = (Map<Object, Object>) verifyStream("HashMap", "java.util.HashMap", 362498820763181265L);
        check(hm.size() == 3, "HashMap: size == 3");
        check(hm.containsKey("one") && hm.get("one").equals(1)
              && hm.containsKey("two") && hm.get("two").equals(2)
              && hm.containsKey("three") && hm.get("three").equals(3),
              "HashMap: keys/values preserved");

        // java.util.TreeMap：自然序中序遍历。
        Map<Object, Object> tm = (Map<Object, Object>) verifyStream("TreeMap", "java.util.TreeMap", 919286545866124006L);
        check(tm.size() == 3, "TreeMap: size == 3");
        check(new ArrayList<Object>(tm.keySet()).equals(Arrays.<Object>asList("a", "b", "c")),
              "TreeMap: natural order [a,b,c] preserved");
        check(tm.get("a").equals(1) && tm.get("b").equals(2) && tm.get("c").equals(3),
              "TreeMap: values preserved");

        // java.io.File：路径 + 平台分隔符。
        File f = (File) verifyStream("File", "java.io.File", 301077366599181567L);
        check(f.equals(new File("golden.txt")), "File: revived equals expected");
        check("golden.txt".equals(f.getName()), "File: path name preserved");

        // java.awt.Color：RGBA。
        Color c = (Color) verifyStream("Color", "java.awt.Color", 118526816881161077L);
        check(c.equals(new Color(255, 128, 64)), "Color: revived equals expected");
        check(c.getRed() == 255 && c.getGreen() == 128 && c.getBlue() == 64 && c.getAlpha() == 255,
              "Color: RGBA components preserved");

        // java.math.BigInteger：符号 + 幅值。
        BigInteger bi = (BigInteger) verifyStream("BigInteger", "java.math.BigInteger", -8287574255936472291L);
        check(bi.equals(new BigInteger("123456789012345678901234567890")), "BigInteger: revived equals expected");
        check("123456789012345678901234567890".equals(bi.toString()), "BigInteger: decimal digits preserved");

        // java.math.BigDecimal：scale + unscaledValue。
        BigDecimal bd = (BigDecimal) verifyStream("BigDecimal", "java.math.BigDecimal", 6108874887143696463L);
        check(bd.equals(new BigDecimal("12345.6789")), "BigDecimal: revived equals expected");
        check(bd.scale() == 4 && "123456789".equals(bd.unscaledValue().toString()),
              "BigDecimal: scale==4 and unscaledValue preserved");

        // java.util.regex.Pattern：注意 Pattern 未覆写 equals（身份相等），故不可以用
        // .equals 比对象，必须比对可观测值 pattern()/flags() + 实际匹配行为。
        Pattern p = (Pattern) verifyStream("Pattern", "java.util.regex.Pattern", 5073258162644648461L);
        check("a+b*c?".equals(p.pattern()), "Pattern: pattern string preserved");
        check(p.flags() == 0, "Pattern: flags preserved");
        check(p.matcher("aaab").matches() && !p.matcher("b").matches(),
              "Pattern: matcher still discriminates 'a+b*c?' (aaab=true, b=false)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
