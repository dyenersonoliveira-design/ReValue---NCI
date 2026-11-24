
package ie.nci.revalue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ReValueApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReValueApplication.class, args);
    }

}
