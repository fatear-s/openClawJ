package com.fatears.openclawj;

import org.springframework.boot.Banner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import com.fatears.openclawj.config.AppProperties;
import picocli.CommandLine;
import picocli.CommandLine.IFactory;

/**
 * Spring Boot entry point for OpenClawJ.
 * Configured as a non-web CLI application.
 */
@EnableConfigurationProperties(AppProperties.class)
@SpringBootApplication
public class OpenClawJApplication {

    public static void main(String[] args) {
        new SpringApplicationBuilder(OpenClawJApplication.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .run(args);
    }

    /**
     * Picocli integration: scan for @Command beans and execute.
     */
    @Bean
    public CommandLineRunner picocliRunner(IFactory factory, CommandLine commandLine) {
        return args -> {
            int exitCode = commandLine.execute(args);
            // For interactive CLI (chat loop), we don't exit immediately
            // The chat command manages its own lifecycle
            if (exitCode != 0) {
                System.exit(exitCode);
            }
        };
    }
}
