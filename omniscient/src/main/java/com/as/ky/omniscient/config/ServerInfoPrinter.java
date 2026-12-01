package com.as.ky.omniscient.config;

import com.as.ky.omniscient.common.utils.dataUtils.DateTimeUtil;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.net.InetAddress;

/**
 * @ClassName ServerInfoPrinter
 * @Description TODO 项目启动后信息输出
 * @Author ***shenjinwen***
 * @Date 2025/12/11
 * @Version 1.0
 */
@Component
public class ServerInfoPrinter implements ApplicationRunner {
    private final Environment environment;

    public ServerInfoPrinter(Environment environment) {
        this.environment = environment;
    }

    // 彩虹颜色序列
    private static final String[] RAINBOW_COLORS = {
            "\u001B[31m", // 红
            "\u001B[33m", // 黄
            "\u001B[32m", // 绿
            "\u001B[36m", // 青
            "\u001B[34m", // 蓝
            "\u001B[35m"  // 紫
    };
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";

    @Override
    public void run(org.springframework.boot.ApplicationArguments args) throws Exception {
        String port = environment.getProperty("server.port", "8080");
        String contextPath = environment.getProperty("server.servlet.context-path", "");
        String appName = environment.getProperty("spring.application.name", "omniscient");

        String ip = InetAddress.getLocalHost().getHostAddress();
        String hostName = InetAddress.getLocalHost().getHostName();

        printRainbowBanner(appName, ip, hostName, port, contextPath);
    }

    private void printRainbowBanner(String appName, String ip, String hostName,
                                    String port, String contextPath) {

        System.out.println();

        // 彩虹标题
        String title = "          ✨ " + appName + " ✨";
        printRainbowText(title);

        // 信息行
        printColoredLine("🌐 服务器地址", ip + ":" + port + (contextPath.isEmpty() ? "" : contextPath), 0);
        printColoredLine("💻 本地访问", "http://localhost:" + port + (contextPath.isEmpty() ? "" : contextPath), 1);
        printColoredLine("🚀 启动状态", "服务运行中...", 2);
        printColoredLine("🚀 数据库", "SQL监控已启动", 3);
        String dataTime = DateTimeUtil.getDetailedBeijingTime();
        printColoredLine("⏰ 启动时间",dataTime, 4);
        // 添加撒花庆祝信息
        printCelebrationMessage();
        System.out.println("");
    }

    private void printRainbowText(String text) {
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            String color = RAINBOW_COLORS[i % RAINBOW_COLORS.length];
            System.out.print(color + BOLD + chars[i] + RESET);
        }
        System.out.println();
    }

    private void printColoredLine(String label, String value, int colorIndex) {
        String color = RAINBOW_COLORS[colorIndex % RAINBOW_COLORS.length];
        System.out.println(color + "  " + label + ": " + BOLD + value + RESET);
    }

    private void printCelebrationMessage() {
        String[] celebrationLines = {
                "  ✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨",
                "    ✨     太棒啦， 项目启动成功啦！！！    ✨",
                "  ✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨✨"
        };
        for (String line : celebrationLines) {
            printRainbowText(line);
        }
    }


}
