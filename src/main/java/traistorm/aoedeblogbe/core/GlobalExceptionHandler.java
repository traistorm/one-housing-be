package traistorm.aoedeblogbe.core;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.zalando.problem.Problem;
import traistorm.aoedeblogbe.core.BadRequestAlertException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadRequestAlertException.class)
    public ResponseEntity<Map<String, String>> handleBadRequestAlertException(BadRequestAlertException badRequestAlertException) {
        // Xử lý ngoại lệ và tạo response JSON chứa các dữ liệu tùy chỉnh
        Map<String, String> data = new HashMap<>();
        data.put("entityName", badRequestAlertException.getEntityName());
        data.put("errorKey", badRequestAlertException.getErrorKey());
        data.put("message", badRequestAlertException.getMessage());
        return new ResponseEntity<>(data, HttpStatus.BAD_REQUEST);
    }
}

