package lk.ijse.drras.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.net.URISyntaxException;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads a gitignored {@code .env} when the process working directory is not the backend module.
 * Cursor and Maven start in {@code DRRAS-Back-End}, so {@code spring.config.import} already finds
 * {@code .env}. IntelliJ's default working directory is the parent project, so that import misses
 * the file and {@code JWT_SECRET} is unresolved. This processor also checks the compiled module
 * ({@code target/classes}) and {@code DRRAS-Back-End/.env} under the working directory.
 * Operating-system variables and anything already imported win. Docker has no {@code .env} in the
 * image and injects the variables itself, so nothing is added there. Values are not logged.
 */
public final class DotEnvEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    static final String PROPERTY_SOURCE_NAME = "drrasDotEnv";
    private static final long MAX_BYTES = 64 * 1024;

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        apply(environment, candidateFiles(Path.of(System.getProperty("user.dir", "")), codeSource()));
    }

    @Override
    public int getOrder() {
        return ConfigDataEnvironmentPostProcessor.ORDER + 1;
    }

    static void apply(ConfigurableEnvironment environment, List<Path> candidates) {
        Path file = firstRegularFile(candidates);
        if (file == null) {
            return;
        }
        Map<String, Object> missing = new LinkedHashMap<>();
        try {
            if (Files.size(file) > MAX_BYTES) {
                throw new IllegalStateException("Refusing to load .env because it is unexpectedly large.");
            }
            for (Map.Entry<String, String> entry : parse(file).entrySet()) {
                if (!environment.containsProperty(entry.getKey())) {
                    missing.put(entry.getKey(), entry.getValue());
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read .env. The file contents are not written here.");
        }
        if (!missing.isEmpty()) {
            environment.getPropertySources().addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, missing));
        }
    }

    static List<Path> candidateFiles(Path userDir, Path codeSource) {
        List<Path> candidates = new ArrayList<>();
        if (userDir != null) {
            candidates.add(userDir.resolve(".env"));
        }
        Path module = moduleDirectory(codeSource);
        if (module != null) {
            candidates.add(module.resolve(".env"));
        }
        if (userDir != null) {
            candidates.add(userDir.resolve("DRRAS-Back-End").resolve(".env"));
        }
        return candidates;
    }

    static Path moduleDirectory(Path codeSource) {
        if (codeSource == null) {
            return null;
        }
        Path location = codeSource.normalize();
        Path parent = location.getParent();
        if (parent != null
                && "classes".equals(fileName(location))
                && "target".equals(fileName(parent))) {
            return parent.getParent();
        }
        return null;
    }

    static Path firstRegularFile(List<Path> candidates) {
        if (candidates == null) {
            return null;
        }
        for (Path candidate : candidates) {
            if (candidate != null && Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    static Map<String, String> parse(Path file) throws IOException {
        Map<String, String> values = new LinkedHashMap<>();
        boolean firstLine = true;
        for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String line = raw;
            if (firstLine) {
                line = stripBom(line);
                firstLine = false;
            }
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).trim();
            }
            int separator = line.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            String key = line.substring(0, separator).trim();
            if (key.isEmpty() || key.chars().anyMatch(Character::isWhitespace)) {
                continue;
            }
            values.put(key, line.substring(separator + 1));
        }
        return values;
    }

    private static Path codeSource() {
        try {
            ProtectionDomain domain = DotEnvEnvironmentPostProcessor.class.getProtectionDomain();
            if (domain == null) {
                return null;
            }
            CodeSource source = domain.getCodeSource();
            if (source == null || source.getLocation() == null) {
                return null;
            }
            return Path.of(source.getLocation().toURI());
        } catch (URISyntaxException | IllegalArgumentException ex) {
            return null;
        }
    }

    private static String stripBom(String line) {
        if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
            return line.substring(1);
        }
        return line;
    }

    private static String fileName(Path path) {
        Path name = path.getFileName();
        return name == null ? "" : name.toString();
    }
}
