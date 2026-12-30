package labs;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class Health {
    @Value("${lab.role}")
    private String role;

    @GetMapping("/health")
    Map<String, String> health() {
        return Map.of("role", role);
    }
}
