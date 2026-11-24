
package ie.nci.revalue;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/revalue_test_db",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
class ReValueApplicationTests {

    @Test
    void contextLoads() {
    }
}
