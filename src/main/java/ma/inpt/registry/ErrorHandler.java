package ma.inpt.registry;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
@RestControllerAdvice
class ErrorHandler {
 ResponseEntity<Map<String,String>> response(int status,String code,String msg){return ResponseEntity.status(status).body(Map.of("error",code,"message",msg));}
 @ExceptionHandler(ApiError.class) ResponseEntity<?> api(ApiError e){return response(e.status,e.code,e.getMessage());}
 @ExceptionHandler({HttpMessageNotReadableException.class,HttpMediaTypeNotSupportedException.class}) ResponseEntity<?> body(Exception e){return response(400,"BODY_NOT_VALID","Invalid request body or content type");}
 @ExceptionHandler(MethodArgumentTypeMismatchException.class) ResponseEntity<?> params(Exception e){return response(400,"PARAMS_NOT_VALID","Invalid URL parameter");}
 @ExceptionHandler({NoHandlerFoundException.class,NoResourceFoundException.class}) ResponseEntity<?> path(Exception e){return response(404,"PATH_NOT_FOUND","Unknown API path");}
 @ExceptionHandler(HttpRequestMethodNotSupportedException.class) ResponseEntity<?> method(Exception e){return response(405,"METHOD_NOT_ALLOWED","HTTP method not supported");}
 @ExceptionHandler(Exception.class) ResponseEntity<?> server(Exception e){return response(500,"SERVER_ERROR","Unexpected server error");}
}
