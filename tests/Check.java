// Helper for all tests and scripts. Do not edit.
// The tests load your classes by their FULL name with reflection
// (for example "com.campus.shop.model.Product"), so every test compiles
// even before you move the files.
public class Check {
    // One check. Return null when it passes, or a short reason when it fails.
    interface Body {
        String run() throws Exception;
    }

    // Code that prints something (used by captureOut).
    interface Code {
        void run() throws Exception;
    }

    static int checks = 0;
    static int passed = 0;

    static void check(String name, boolean ok, String detail) {
        checks++;
        if (ok) {
            passed++;
            System.out.println("[x] " + name);
        } else {
            System.out.println("[ ] " + name + (detail == null ? "" : " - " + detail));
        }
    }

    // Runs one check. An exception is a failed check, not a crash.
    static void test(String name, Body body) {
        String detail;
        try {
            detail = body.run();
        } catch (Throwable e) {
            detail = reason(e);
        }
        check(name, detail == null, detail);
    }

    static String reason(Throwable e) {
        while ((e instanceof java.lang.reflect.InvocationTargetException
                || e.getClass() == RuntimeException.class && e.getCause() != null)
                && e.getCause() != null) {
            e = e.getCause();
        }
        if (e.getClass() == RuntimeException.class) {
            return e.getMessage();
        }
        return "threw " + e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
    }

    // Returns null when equal, or "expected X, got Y".
    static String same(Object expected, Object got) {
        boolean ok = expected == null ? got == null : expected.equals(got);
        return ok ? null : "expected " + show(expected) + ", got " + show(got);
    }

    static String show(Object o) {
        return o instanceof String ? "\"" + o + "\"" : String.valueOf(o);
    }

    // ---------- classes and members (reflection) ----------

    // Loads a class by its full name, or returns null when it is not there.
    static Class<?> loadClass(String fullName) {
        try {
            return Class.forName(fullName, false, Check.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            return null;
        }
    }

    // Loads a class by its full name, or fails with a clear reason.
    static Class<?> need(String fullName) {
        Class<?> c = loadClass(fullName);
        if (c == null) {
            throw new RuntimeException("class " + fullName + " not found - check the package line");
        }
        return c;
    }

    static java.lang.reflect.Field field(Class<?> c, String name) {
        try {
            return c.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    static java.lang.reflect.Method method(Class<?> c, String name, Class<?>... types) {
        try {
            return c.getDeclaredMethod(name, types);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    static java.lang.reflect.Constructor<?> constructor(Class<?> c, Class<?>... types) {
        try {
            return c.getDeclaredConstructor(types);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    static boolean isPublic(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isPublic(m.getModifiers());
    }

    static boolean isPublic(Class<?> c) {
        return java.lang.reflect.Modifier.isPublic(c.getModifiers());
    }

    static boolean isStatic(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isStatic(m.getModifiers());
    }

    static boolean isFinal(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isFinal(m.getModifiers());
    }

    static boolean isPrivate(java.lang.reflect.Member m) {
        return java.lang.reflect.Modifier.isPrivate(m.getModifiers());
    }

    // "it has no access keyword", "it is private" ... (used when something is not public)
    static String accessOf(int modifiers) {
        if (java.lang.reflect.Modifier.isPrivate(modifiers)) return "it is private";
        if (java.lang.reflect.Modifier.isProtected(modifiers)) return "it is protected";
        if (java.lang.reflect.Modifier.isPublic(modifiers)) return "it is public";
        return "it has no access keyword";
    }

    // "addProduct(Product)"
    static String signature(String name, Class<?>... types) {
        String list = "";
        for (int i = 0; i < types.length; i++) {
            list += (i > 0 ? ", " : "") + types[i].getSimpleName();
        }
        return name + "(" + list + ")";
    }

    // Calls a constructor that may not be public (the test is in another package).
    static Object create(Class<?> c, Class<?>[] types, Object... args) throws Exception {
        java.lang.reflect.Constructor<?> k = constructor(c, types);
        if (k == null) {
            throw new RuntimeException("constructor " + signature(c.getSimpleName(), types) + " not found");
        }
        k.setAccessible(true);
        return k.newInstance(args);
    }

    // ---------- files and source code ----------

    static boolean exists(String path) {
        return java.nio.file.Files.isRegularFile(java.nio.file.Paths.get(path));
    }

    // Source code of a file without comments. Line breaks are kept, so line numbers stay the same.
    static String sourceOf(String path) {
        String text;
        try {
            text = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path)), "UTF-8");
        } catch (java.io.IOException e) {
            return "";
        }
        text = text.replace("\r\n", "\n");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?s)/\\*.*?\\*/").matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(m.group().replaceAll("[^\n]", " ")));
        }
        m.appendTail(sb);
        return sb.toString().replaceAll("//[^\n]*", " ");
    }

    // The first line of code (no comments, no empty lines), or "" when there is none.
    static String firstCodeLine(String path) {
        for (String line : sourceOf(path).split("\n")) {
            if (!line.trim().isEmpty()) {
                return line.trim().replaceAll("\\s+", " ");
            }
        }
        return "";
    }

    // Returns null when the first code line is "package <pkg>;", or a short reason.
    static String packageLine(String path, String pkg) {
        String file = path.substring(path.lastIndexOf('/') + 1);
        if (!exists(path)) {
            return path + " not found";
        }
        String want = "package " + pkg + ";";
        String got = firstCodeLine(path).replaceAll("\\s*;$", ";");
        if (got.equals(want)) {
            return null;
        }
        if (!got.startsWith("package ")) {
            return file + " has no package line first - add " + want;
        }
        return file + ": expected " + want + ", got " + got;
    }

    static int count(String text, String regex) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(regex).matcher(text);
        int n = 0;
        while (m.find()) {
            n++;
        }
        return n;
    }

    // ---------- output ----------

    // Runs code and returns what it printed. System.out is always restored.
    static String captureOut(Code code) throws Exception {
        java.io.PrintStream original = System.out;
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(buffer, true));
        try {
            code.run();
        } finally {
            System.out.flush();
            System.setOut(original);
        }
        return buffer.toString().replace("\r\n", "\n");
    }

    // Trimmed lines, without empty lines at the end.
    static String[] lines(String text) {
        String[] raw = text.replace("\r\n", "\n").split("\n", -1);
        int n = raw.length;
        while (n > 0 && raw[n - 1].trim().isEmpty()) {
            n--;
        }
        String[] result = new String[n];
        for (int i = 0; i < n; i++) {
            result[i] = raw[i].trim();
        }
        return result;
    }

    // Returns null when the output has exactly these lines.
    static String sameLines(String[] expected, String output) {
        String[] got = lines(output);
        for (int i = 0; i < expected.length; i++) {
            if (i >= got.length) {
                return "line " + (i + 1) + ": expected \"" + expected[i] + "\", got nothing";
            }
            if (!expected[i].equals(got[i])) {
                return "line " + (i + 1) + ": expected \"" + expected[i] + "\", got \"" + got[i] + "\"";
            }
        }
        if (got.length > expected.length) {
            return "extra line " + (expected.length + 1) + ": \"" + got[expected.length] + "\"";
        }
        return null;
    }

    // ---------- status ----------

    // The task has nothing yet. Prints the reason and NOT STARTED.
    static void notStarted(String why) {
        System.out.println(why);
        System.out.println();
        System.out.println("NOT STARTED");
        System.exit(1);
    }

    // Prints the task status as the last line. Exit code 0 only for DONE.
    static void finish() {
        System.out.println();
        if (checks > 0 && passed == checks) {
            System.out.println("DONE");
            System.exit(0);
        }
        System.out.println("INCOMPLETE (" + passed + "/" + checks + " checks)");
        System.exit(1);
    }

    // Used by check-run.sh:
    //   java Check --run <classFile> <outputFile> <line...>
    //   checks that the class file exists, then compares the output line by line.
    public static void main(String[] args) throws Exception {
        if (args.length >= 3 && args[0].equals("--run")) {
            String classFile = args[1];
            check(classFile + " exists (out mirrors src)", exists(classFile),
                    "not found - is the package line of Main.java right?");
            String output = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(args[2])), "UTF-8");
            String[] got = lines(output);
            int n = args.length - 3;
            for (int i = 0; i < n; i++) {
                String want = args[i + 3];
                String have = i < got.length ? got[i] : null;
                check("line " + (i + 1) + ": " + want, want.equals(have),
                        "expected \"" + want + "\", got " + (have == null ? "nothing" : "\"" + have + "\""));
            }
            check("no extra lines", got.length <= n,
                    got.length > n ? "got extra line \"" + got[n] + "\"" : null);
            finish();
        }
        System.out.println("Usage: java Check --run <classFile> <outputFile> <line...>");
        System.exit(2);
    }
}
