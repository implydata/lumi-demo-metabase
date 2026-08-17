package io.imply.lumi;

import java.sql.*;
import java.util.Properties;
import java.util.logging.Logger;

public class LumiDriver implements Driver {
    private static final String URL_PREFIX = "jdbc:lumi:";

    static {
        try {
            DriverManager.registerDriver(new LumiDriver());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to register LumiDriver", e);
        }
    }

    @Override
    public Connection connect(String url, Properties info) throws SQLException {
        if (!acceptsURL(url)) {
            return null;
        }

        // Parse host, port, and endpoint from URL
        String target = url.substring(URL_PREFIX.length());
        while (target.startsWith("/")) {
            target = target.substring(1);
        }

        // Handle potential https:// embedded in target
        String scheme = "https";
        if (target.startsWith("http://")) {
            scheme = "http";
            target = target.substring(7);
        } else if (target.startsWith("https://")) {
            scheme = "https";
            target = target.substring(8);
        }

        // Strip path if present
        int slashIdx = target.indexOf('/');
        if (slashIdx != -1) {
            target = target.substring(0, slashIdx);
        }

        // Parse host:port
        String host = target;
        int port = 443;
        int colonIdx = target.indexOf(':');
        if (colonIdx != -1) {
            host = target.substring(0, colonIdx);
            try {
                port = Integer.parseInt(target.substring(colonIdx + 1));
            } catch (NumberFormatException ignored) {
            }
        }

        String endpointUrl = scheme + "://" + host + (port != 443 && port != 80 ? ":" + port : "") + "/druid/v2/sql/";

        // Resolve credentials
        String apiKey = "";
        if (info != null) {
            if (info.containsKey("password")) {
                apiKey = info.getProperty("password");
            } else if (info.containsKey("api-key")) {
                apiKey = info.getProperty("api-key");
            } else if (info.containsKey("api_key")) {
                apiKey = info.getProperty("api_key");
            } else if (info.containsKey("user")) {
                apiKey = info.getProperty("user");
            }
        }

        return new LumiConnection(endpointUrl, apiKey);
    }

    @Override
    public boolean acceptsURL(String url) {
        return url != null && url.startsWith(URL_PREFIX);
    }

    @Override
    public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) {
        DriverPropertyInfo hostProp = new DriverPropertyInfo("host", "");
        hostProp.description = "Lumi SQL API Host";
        hostProp.required = true;

        DriverPropertyInfo keyProp = new DriverPropertyInfo("password", "");
        keyProp.description = "Lumi API Key";
        keyProp.required = true;

        return new DriverPropertyInfo[]{hostProp, keyProp};
    }

    @Override
    public int getMajorVersion() {
        return 1;
    }

    @Override
    public int getMinorVersion() {
        return 0;
    }

    @Override
    public boolean jdbcCompliant() {
        return false;
    }

    @Override
    public Logger getParentLogger() {
        return Logger.getLogger("io.imply.lumi");
    }
}
