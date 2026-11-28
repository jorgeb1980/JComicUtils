package comics.utils;

import org.apache.commons.io.FileUtils;
import test.Sandbox;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

import static java.lang.String.format;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

public class Tools {

    public enum TestLevel { SERVICE, COMMAND; }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    public static Sandbox sandbox() {
        var sb = Sandbox.sandbox();
        // Terrible hacks used to avoid having to use mockito
        System.setProperty("user.home", sb.getSandbox().getAbsolutePath());
        return sb;
    }

    public static String md5(File f) {
        var ret = "";
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(Files.readAllBytes(f.toPath()));
            byte[] digest = md.digest();
            ret = Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            fail(e);
        }
        return ret;
    }

    public static void createNewFile(File f) throws IOException {
        if (!f.createNewFile()) fail(String.format("Could not create file %s", f));
    }

    public static void mkdir(File f) throws IOException {
        if (!f.mkdir()) fail(String.format("Could not create directory %s", f));
    }

    public static void assertSameListIgnoringOrder(List<String> expected, File[] actual) {
        assertSameListIgnoringOrder(expected, Arrays.stream(actual).map(File::getName).collect(toList()));
    }

    public static void assertSameListIgnoringOrder(List<String> expected, List<String> actual) {
        assertNotNull(actual);
        assertNotNull(expected);
        var missing = new LinkedList<String>();
        var unexpected = new LinkedList<String>();
        expected.forEach(s -> { if (!actual.contains(s)) missing.add(s); });
        actual.forEach(s -> { if (!expected.contains(s)) unexpected.add(s); });
        if (!missing.isEmpty() || !unexpected.isEmpty()) {
            fail(
                    format(
                            "%s%s",
                            missing.isEmpty() ? "" : format(
                                    "Missing expected values:%n%s%n",
                                    missing.stream().map(s -> format("'%s'", s)).collect(joining("\n"))
                            ),
                            unexpected.isEmpty() ? "" : format(
                                    "Unexpected values:%n%s%n",
                                    unexpected.stream().map(s -> format("'%s'", s)).collect(joining("\n"))
                            )
                    )
            );
        }

    }

    public static void createChildDirectory(File tempDir, String name) {
        try {
            FileUtils.forceMkdir(new File(tempDir, name));
        } catch (IOException ioe) {
            System.err.printf("Error creating directory '%s': %s%n", name, ioe.getMessage());
        }
    }
}
