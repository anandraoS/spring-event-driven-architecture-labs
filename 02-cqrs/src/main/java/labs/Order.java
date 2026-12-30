package labs;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

record Order(String id, String product, int quantity) {
    void validate() {
        if (id == null || id.isBlank() || id.length() > 100 || product == null || product.isBlank()
                || product.length() > 200 || quantity < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order");
        }
    }
}
