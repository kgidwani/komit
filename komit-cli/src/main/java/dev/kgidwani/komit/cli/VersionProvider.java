package dev.kgidwani.komit.cli;

import picocli.CommandLine;

import java.io.InputStream;
import java.util.Properties;

/** Reads the project version from a build-filtered properties file. */
public class VersionProvider implements CommandLine.IVersionProvider {

    @Override
    public String[] getVersion() throws Exception {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/komit-version.properties")) {
            if (in != null) {
                props.load(in);
            }
        }
        return new String[]{"komit " + props.getProperty("version", "unknown")};
    }
}
