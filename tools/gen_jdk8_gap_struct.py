#!/usr/bin/env python3
"""Generate structural-coverage jtreg tests for every JDK-8 gap type.

Reads tools/out/jdk8.struct.jsonl (produced by the one-shot probe
tools/out/StructProbe.java) and tools/out/jdk8.gap.txt, and writes one
<Simple>Test.java per type under JDK-8/API/<pkg dots->slashes>/<SimpleName>/.

The emitted test is a *subset* structural assertion: it reflects the type's
binary name, kind (interface/enum/annotation), abstract flag, public/protected
visibility, superclass, direct interfaces, and declared method/field/constructor
names -- asserting `contains(...)` membership rather than exact member counts,
so a newer JDK 8 update that adds members (8u502 vs 8u372) still passes.

Usage:
  python3 tools/gen_jdk8_gap_struct.py
  python3 tools/gen_jdk8_gap_struct.py --struct tools/out/jdk8.struct.jsonl \
      --gap tools/out/jdk8.gap.txt --out JDK-8/API \
      --manifest tools/out/jdk8.struct.manifest.txt
"""
import argparse
import json
import os
import sys

REPO = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
DEFAULT_STRUCT = os.path.join(REPO, "tools", "out", "jdk8.struct.jsonl")
DEFAULT_GAP = os.path.join(REPO, "tools", "out", "jdk8.gap.txt")
DEFAULT_OUT = os.path.join(REPO, "JDK-8", "API")
DEFAULT_MANIFEST = os.path.join(REPO, "tools", "out", "jdk8.struct.manifest.txt")
DEFAULT_SKIP = os.path.join(REPO, "tools", "out", "jdk8.struct.gen-skip.txt")


def jstr(s):
    """Escape a value for inclusion inside a Java double-quoted string literal."""
    if s is None:
        return "null"
    out = ['"']
    for ch in s:
        if ch == '\\' or ch == '"':
            out.append('\\')
        elif ch == '\n':
            out.append('\\n')
            continue
        elif ch == '\r':
            out.append('\\r')
            continue
        elif ch == '\t':
            out.append('\\t')
            continue
        elif ord(ch) < 0x20:
            out.append('\\u%04x' % ord(ch))
            continue
        out.append(ch)
    out.append('"')
    return ''.join(out)


def java_bool(b):
    return "true" if b else "false"


def emit_test(rec, out_root):
    fqcn = rec["fqcn"]
    binary = rec["binary"]
    simple = rec["simple"]
    lines = []
    lines.append("/*")
    lines.append(" * @test")
    lines.append(" * @summary %s conformance: hierarchy and declared members via reflection." % fqcn)
    lines.append(" * @run main %sTest" % simple)
    lines.append(" */")
    lines.append("")
    lines.append("import java.io.File;")
    lines.append("import java.lang.reflect.*;")
    lines.append("import java.net.*;")
    lines.append("import java.util.*;")
    lines.append("")
    lines.append("public class %sTest {" % simple)
    lines.append("    static int passed;")
    lines.append("    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }")
    lines.append("    static Class<?> load(String n) throws Exception {")
    lines.append("        try { return Class.forName(n, false, null); } catch (Throwable t) {}")
    lines.append("        try { return Class.forName(n, false, ClassLoader.getSystemClassLoader()); } catch (Throwable t) {}")
    lines.append("        File jdk = new File(System.getProperty(\"java.home\")).getParentFile();")
    lines.append("        File sa = new File(new File(jdk, \"lib\"), \"sa-jdi.jar\");")
    lines.append("        return Class.forName(n, false, new URLClassLoader(new URL[]{sa.toURI().toURL()}, ClassLoader.getSystemClassLoader()));")
    lines.append("    }")
    lines.append("    static boolean hasCtor(Class<?> c, String... p) {")
    lines.append("        for (Constructor<?> k : c.getDeclaredConstructors()) {")
    lines.append("            if (k.isSynthetic()) continue;")
    lines.append("            Class<?>[] a = k.getParameterTypes();")
    lines.append("            if (a.length != p.length) continue;")
    lines.append("            boolean ok = true;")
    lines.append("            for (int i = 0; i < a.length; i++) if (!a[i].getName().equals(p[i])) { ok = false; break; }")
    lines.append("            if (ok) return true;")
    lines.append("        }")
    lines.append("        return false;")
    lines.append("    }")
    lines.append("    public static void main(String[] args) throws Exception {")
    lines.append("        Class<?> c = load(%s);" % jstr(binary))
    lines.append("        check(c.getName().equals(%s), \"binary name\");" % jstr(binary))
    lines.append("        check(c.isInterface() == %s, \"is interface\");" % java_bool(rec["isInterface"]))
    lines.append("        check(c.isEnum() == %s, \"is enum\");" % java_bool(rec["isEnum"]))
    lines.append("        check(c.isAnnotation() == %s, \"is annotation\");" % java_bool(rec["isAnnotation"]))
    lines.append("        check(Modifier.isAbstract(c.getModifiers()) == %s, \"is abstract\");" % java_bool(rec["isAbstract"]))
    lines.append("        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), \"public/protected\");")
    sup = rec["superclass"]
    if sup is None:
        lines.append("        check(c.getSuperclass() == null, \"no superclass\");")
    else:
        lines.append("        check(c.getSuperclass() != null && c.getSuperclass().getName().equals(%s), \"superclass %s\");" % (jstr(sup), sup))

    interfaces = rec["interfaces"]
    if interfaces:
        lines.append("        Set<String> in = new HashSet<String>();")
        lines.append("        for (Class<?> i : c.getInterfaces()) in.add(i.getName());")
        for it in interfaces:
            lines.append("        check(in.contains(%s), \"implements %s\");" % (jstr(it), it))

    methods = rec["methods"]
    if methods:
        lines.append("        Set<String> ms = new HashSet<String>();")
        lines.append("        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());")
        for m in methods:
            lines.append("        check(ms.contains(%s), \"declares %s\");" % (jstr(m), m))

    fields = rec["fields"]
    if fields:
        lines.append("        Set<String> fs = new HashSet<String>();")
        lines.append("        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());")
        for f in fields:
            lines.append("        check(fs.contains(%s), \"declares field %s\");" % (jstr(f), f))

    ctors = rec["ctors"]
    for params in ctors:
        sig = ",".join(params)
        args = ", ".join(jstr(p) for p in params)
        lines.append("        check(hasCtor(c%s), \"declares ctor(%s)\");" % (", " + args if args else "", sig))

    lines.append("        System.out.println(\"PASS (\" + passed + \" assertions)\");")
    lines.append("    }")
    lines.append("}")
    lines.append("")

    # directory: pkg dots->slashes, then <SimpleName>
    pkg = fqcn[:fqcn.rfind(".")] if "." in fqcn else ""
    rel_dir = os.path.join(*pkg.split(".")) if pkg else ""
    rel_dir = os.path.join(rel_dir, simple)
    target_dir = os.path.join(out_root, rel_dir)
    target_file = os.path.join(target_dir, simple + "Test.java")
    content = "\n".join(lines)
    return target_file, content


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--struct", default=DEFAULT_STRUCT)
    ap.add_argument("--gap", default=DEFAULT_GAP)
    ap.add_argument("--out", default=DEFAULT_OUT)
    ap.add_argument("--manifest", default=DEFAULT_MANIFEST)
    ap.add_argument("--skip", default=DEFAULT_SKIP)
    args = ap.parse_args()

    recs = {}
    with open(args.struct, "r", encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if not line:
                continue
            d = json.loads(line)
            recs[d["fqcn"]] = d

    gap = []
    with open(args.gap, "r", encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if line:
                gap.append(line)

    written = 0
    skipped = 0
    already = 0
    manifest = []
    skip_lines = []
    for fqcn in gap:
        if fqcn not in recs:
            skip_lines.append(fqcn + "\tNO-STRUCT-RECORD")
            skipped += 1
            continue
        target_file, content = emit_test(recs[fqcn], args.out)
        if os.path.exists(target_file):
            skip_lines.append(fqcn + "\tALREADY-EXISTS\t" + target_file)
            already += 1
            continue
        os.makedirs(os.path.dirname(target_file), exist_ok=True)
        with open(target_file, "w", encoding="utf-8") as fh:
            fh.write(content)
        manifest.append(os.path.relpath(target_file, REPO))
        written += 1

    manifest.sort()
    with open(args.manifest, "w", encoding="utf-8") as fh:
        for p in manifest:
            fh.write(p + "\n")
    with open(args.skip, "w", encoding="utf-8") as fh:
        for line in skip_lines:
            fh.write(line + "\n")

    print("written=%d skipped=%d already-exists=%d" % (written, skipped, already))
    print("manifest=%s" % args.manifest)
    print("skip=%s" % args.skip)


if __name__ == "__main__":
    main()
