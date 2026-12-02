package omis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApplicationLauncher {
    public static void main(String[] args) {
        launch(args);
    }

    public static void launch(String... args) {
        SpringApplication.run(ApplicationLauncher.class, args);
    }
}
