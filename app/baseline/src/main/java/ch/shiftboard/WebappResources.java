package ch.shiftboard;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Finds the web root. In development it is src/main/webapp; in the packaged
 * jar the resources under webapp/ are extracted to a temporary directory
 * because JSP compilation needs real files.
 */
public final class WebappResources {
    private WebappResources() {
    }

    public static Path extract() throws IOException {
        Path dev = Paths.get("src/main/webapp");
        if (Files.isDirectory(dev)) {
            return dev.toAbsolutePath();
        }

        URI location;
        try {
            location = Main.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        } catch (Exception e) {
            throw new IOException("Cannot locate application code", e);
        }
        Path codePath = Paths.get(location);
        Path classesWebapp = codePath.resolve("webapp");
        if (Files.isDirectory(classesWebapp)) {
            return classesWebapp;
        }

        if (!location.getScheme().equals("file")) {
            throw new IOException("Unsupported code location: " + location);
        }
        File jarFile = new File(location);
        if (!jarFile.isFile()) {
            throw new IOException("Cannot find webapp resources at " + location);
        }

        Path target = Files.createTempDirectory("shiftboard-webapp");
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (!name.startsWith("webapp/") || entry.isDirectory()) {
                    continue;
                }
                Path out = target.resolve(name.substring("webapp/".length()));
                Files.createDirectories(out.getParent());
                try (InputStream in = jar.getInputStream(entry)) {
                    Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        return target;
    }
}
