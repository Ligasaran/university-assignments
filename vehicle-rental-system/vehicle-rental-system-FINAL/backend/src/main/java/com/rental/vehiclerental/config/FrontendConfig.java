package com.rental.vehiclerental.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Serves the plain HTML/CSS/JS frontend straight from this Spring Boot app,
 * so once the backend starts, the whole site is available at
 * http://localhost:8080/ (same origin as the API at /api).
 *
 * Where the files come from (first match wins):
 *   1. The project's "frontend" folder on disk, found relative to the working
 *      directory (works when run from IntelliJ or "mvn spring-boot:run").
 *      Edits to HTML/CSS/JS show up on a browser refresh, no restart needed.
 *   2. classpath:/static/ - the copy Maven puts inside the jar at build time,
 *      so "java -jar target/vehicle-rental-system-1.0.0.jar" also works.
 *
 * API routes (/api/**) and the H2 console are unaffected: controllers and the
 * H2 servlet always take priority over this static-file handler.
 */
@Configuration
public class FrontendConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(FrontendConfig.class);

    /** Candidate locations of the frontend folder, relative to the working directory. */
    private static final String[] CANDIDATES = { "../frontend", "frontend", "../../frontend" };

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        List<String> locations = new ArrayList<>();

        File frontendDir = findFrontendDir();
        if (frontendDir != null) {
            // Must end with "/" so Spring treats it as a directory
            locations.add(frontendDir.toURI().toString());
            log.info("Serving frontend from folder: {}", frontendDir.getAbsolutePath());
        } else {
            log.info("Frontend folder not found on disk - serving the copy packaged in the jar (classpath:/static/)");
        }
        locations.add("classpath:/static/");

        registry.addResourceHandler("/**")
                .addResourceLocations(locations.toArray(new String[0]))
                .setCachePeriod(0); // always serve the latest file while developing
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // http://localhost:8080/  ->  index.html
        registry.addViewController("/").setViewName("forward:/index.html");
    }

    private File findFrontendDir() {
        for (String candidate : CANDIDATES) {
            File dir = new File(candidate).getAbsoluteFile();
            if (new File(dir, "index.html").isFile()) {
                try {
                    return dir.getCanonicalFile();
                } catch (Exception e) {
                    return dir;
                }
            }
        }
        return null;
    }
}
