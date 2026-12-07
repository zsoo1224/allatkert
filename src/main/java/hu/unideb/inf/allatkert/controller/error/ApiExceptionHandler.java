package hu.unideb.inf.allatkert.controller.error;

import hu.unideb.inf.allatkert.service.exception.HibasKeresException;
import hu.unideb.inf.allatkert.service.exception.NemTalalhatoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

/**
 * Egységes hibaválaszok (RFC 7807 ProblemDetail formátumban).
 * A frontend a "detail" mezőt és validációs hibánál az "errors" listát jeleníti meg.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    public record MezoHiba(String mezo, String uzenet) {
    }

    private ProblemDetail problema(HttpStatus status, String cim, String reszlet, List<MezoHiba> hibak) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, reszlet);
        problem.setTitle(cim);
        problem.setProperty("errors", hibak);
        return problem;
    }

    @ExceptionHandler(NemTalalhatoException.class)
    public ResponseEntity<ProblemDetail> nemTalalhato(NemTalalhatoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(problema(HttpStatus.NOT_FOUND, "Nem található", ex.getMessage(), List.of()));
    }

    @ExceptionHandler(HibasKeresException.class)
    public ResponseEntity<ProblemDetail> hibasKeres(HibasKeresException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(problema(HttpStatus.BAD_REQUEST, "Hibás kérés", ex.getMessage(), List.of()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> nincsJog(AccessDeniedException ex) {
        String uzenet = ex.getMessage() == null || ex.getMessage().equals("Access Denied")
                ? "Nincs jogosultságod ehhez a művelethez."
                : ex.getMessage();
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(problema(HttpStatus.FORBIDDEN, "Hozzáférés megtagadva", uzenet, List.of()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> hitelesitesiHiba(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(problema(HttpStatus.UNAUTHORIZED, "Sikertelen bejelentkezés",
                        "Hibás felhasználónév vagy jelszó.", List.of()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> adatintegritas(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(problema(HttpStatus.CONFLICT, "Ütközés",
                        "A művelet nem hajtható végre: valamelyik egyedi érték (pl. név) már létezik, "
                                + "vagy más adat hivatkozik erre a rekordra.", List.of()));
    }

    /** @Valid hibák: mezőnkénti hibaüzenetek */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<MezoHiba> hibak = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new MezoHiba(f.getField(), f.getDefaultMessage()))
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(problema(HttpStatus.BAD_REQUEST, "Érvénytelen adatok",
                        "Néhány mező hibásan van kitöltve.", hibak));
    }
}
