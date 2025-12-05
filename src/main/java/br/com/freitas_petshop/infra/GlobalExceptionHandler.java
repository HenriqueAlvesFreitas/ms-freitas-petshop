package br.com.freitas_petshop.infra;

import br.com.freitas_petshop.enums.RestResponseStatus;
import br.com.freitas_petshop.exceptions.userExceptions.UserAlreadyExistsException;
import br.com.freitas_petshop.exceptions.userExceptions.UserNotFoundException;
import br.com.freitas_petshop.exceptions.valueObjectsExceptions.EmailValidationException;
import br.com.freitas_petshop.exceptions.valueObjectsExceptions.PhoneValidationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid( MethodArgumentNotValidException ex,
            HttpHeaders headers,HttpStatusCode status, WebRequest request) {

        Map<String, String> errorMap = ex.getBindingResult().getAllErrors().stream()
                .collect(Collectors.groupingBy(
                        error -> (error instanceof FieldError fe) ? fe.getField() : "field",
                        Collectors.mapping(
                                error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : "value",
                                Collectors.collectingAndThen(
                                        Collectors.toList(),
                                        list -> list.isEmpty() ? null : list.getFirst()
                                )
                        )
                ));
        RestResponse<Map<String, String>> responseBody = RestResponse.<Map<String, String>>builder()
                .status(RestResponseStatus.ERROR)
                .data(errorMap)
                .message("Validation error")
                .build();

        return ResponseEntity.badRequest().body(responseBody);
    }


    @ExceptionHandler(RuntimeException.class)
    private ResponseEntity<?> runtimeErrorHandler(RuntimeException ex){
        Object requestBody = CaptureRequestBodyAdvice.getRequestBody();
        CaptureRequestBodyAdvice.clear();

        StackTraceElement[] stack = ex.getStackTrace();
        StackTraceElement origem = Arrays.stream(stack)
                .filter(e -> e.getClassName().contains(".service."))
                .reduce((first, last) -> last)
                .orElse(stack[0]);

        HashMap<String, Object> trace = new HashMap<>();

        trace.put("class", origem.getClassName().substring(origem.getClassName().lastIndexOf('.') + 1));
        trace.put("method", origem.getMethodName());
        trace.put("line", origem.getLineNumber());
        trace.put("message", ex.getMessage());
        trace.put("payload", requestBody);

        return RestResponse.error(trace, "code error", HttpStatus.INTERNAL_SERVER_ERROR);
    };

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> handleUserNotFound(UserNotFoundException ex) {
        return RestResponse.error(ex.getUserInfo(), ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<?> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        return RestResponse.error(ex.getUserInfo(), ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EmailValidationException.class)
    public ResponseEntity<?> handleEmailError(EmailValidationException ex) {
        return RestResponse.error(ex.getValue(), ex.getMessage());
    }

    @ExceptionHandler(PhoneValidationException.class)
    public ResponseEntity<?> handlePhoneError(PhoneValidationException ex) {
        return RestResponse.error(ex.getValue(), ex.getMessage());
    }
}
