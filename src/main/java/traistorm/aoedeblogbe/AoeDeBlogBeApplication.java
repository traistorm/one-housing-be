package traistorm.aoedeblogbe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class AoeDeBlogBeApplication {

    public static void main(String[] args) {
        SpringApplication.run(AoeDeBlogBeApplication.class, args);
    }

}
