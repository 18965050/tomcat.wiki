package cn.xyz.server.bootstrap;

import org.apache.catalina.startup.Bootstrap;
import org.apache.commons.lang.StringUtils;

/**
 * lvchenggang 2018/1/2
 **/
public class TomcatMountWebServer {

    private static final String RELATIVE_BASE_DIR = "src/main/resources/tomcat";
    private static final String RELATIVE_DUBBO_RESOVE_FILE = "src/main/resources/properties/dubbo-resolve.properties";
    private static final String CONNECTOR_PORT = "84";

    public static void main(String[] args) throws Exception {
        // 设定Spring的profile
        System.setProperty("spring.profiles.active","develop");
        System.setProperty("catalina.home", System.getenv("CATALINA_HOME"));
        System.setProperty("catalina.base", getAbsolutePath() + RELATIVE_BASE_DIR);
        if (StringUtils.isBlank(System.getProperty("tomcat.connector.port"))) {
            System.setProperty("tomcat.connector.port", CONNECTOR_PORT);
        }
        System.setProperty("tomcat.server.shutdownPort",
            String.valueOf(Integer.valueOf(System.getProperty("tomcat.connector.port")) + 10000));
        System.setProperty("dubbo.resolve.file", getAbsolutePath() + RELATIVE_DUBBO_RESOVE_FILE);
        // //启动tomcat 日志记录
        // System.setProperty("java.util.logging.config.file", System.getProperty("catalina.base") +
        // "/conf/logging.properties");
        // System.setProperty("java.util.logging.manager","org.apache.juli.ClassLoaderLogManager");
        Bootstrap.main(new String[0]);
        System.in.read();
    }

    public static String getAbsolutePath() {
        String path = null;
        String folderPath = TomcatMountWebServer.class.getProtectionDomain().getCodeSource().getLocation().getPath()
            .substring(1);
        if (folderPath.indexOf("target") > 0) {
            path = folderPath.substring(0, folderPath.indexOf("target"));
        }
        return path;
    }
}
