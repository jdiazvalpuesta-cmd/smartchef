package es.safareyes.smartchef.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.net.URI;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Único punto de generación de errores. Todas las respuestas usan ProblemDetail (RFC 9457)
 * con el mismo formato: type, title, status, detail, instance y timestamp.
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final Clock clock;

    // ---------- excepciones propias ----------

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ProblemDetail> noEncontrado(RecursoNoEncontradoException ex, HttpServletRequest req) {
        return responder(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), req);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ProblemDetail> reglaNegocio(ReglaNegocioException ex, HttpServletRequest req) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de negocio incumplida", ex.getMessage(), req);
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ProblemDetail> conflicto(ConflictoException ex, HttpServletRequest req) {
        return responder(HttpStatus.CONFLICT, "Conflicto", ex.getMessage(), req);
    }

    @ExceptionHandler(PermisoDenegadoException.class)
    public ResponseEntity<ProblemDetail> permisoDenegado(PermisoDenegadoException ex, HttpServletRequest req) {
        return responder(HttpStatus.FORBIDDEN, "Acceso denegado", ex.getMessage(), req);
    }

    @ExceptionHandler(ParametroInvalidoException.class)
    public ResponseEntity<ProblemDetail> parametroInvalido(ParametroInvalidoException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "Parámetro no válido", ex.getMessage(), req);
    }

    @ExceptionHandler(FicheroNoValidoException.class)
    public ResponseEntity<ProblemDetail> ficheroNoValido(FicheroNoValidoException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "Fichero no válido", ex.getMessage(), req);
    }

    @ExceptionHandler(TipoFicheroNoPermitidoException.class)
    public ResponseEntity<ProblemDetail> tipoNoPermitido(TipoFicheroNoPermitidoException ex, HttpServletRequest req) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de fichero no permitido", ex.getMessage(), req);
    }

    // ---------- validación y peticiones mal formadas ----------

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ProblemDetail> validacion(BindException ex, HttpServletRequest req) {
        List<ErrorCampo> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ErrorCampo(e.getField(), e.getDefaultMessage()))
                .toList();
        List<ErrorCampo> globales = ex.getBindingResult().getGlobalErrors().stream()
                .map(e -> new ErrorCampo(e.getObjectName(), e.getDefaultMessage()))
                .toList();
        ProblemDetail pd = crear(HttpStatus.BAD_REQUEST, "Validación fallida",
                "Hay datos no válidos en la petición", req);
        pd.setProperty("errores", java.util.stream.Stream.concat(errores.stream(), globales.stream()).toList());
        return ResponseEntity.badRequest().body(pd);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> restricciones(ConstraintViolationException ex, HttpServletRequest req) {
        List<ErrorCampo> errores = ex.getConstraintViolations().stream()
                .map(v -> new ErrorCampo(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        ProblemDetail pd = crear(HttpStatus.BAD_REQUEST, "Validación fallida",
                "Hay parámetros no válidos en la petición", req);
        pd.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(pd);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> cuerpoIlegible(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "Cuerpo de la petición no válido",
                "El JSON es incorrecto o contiene un valor no permitido (por ejemplo, un enum desconocido)", req);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> tipoIncorrecto(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "Parámetro no válido",
                "El parámetro '" + ex.getName() + "' tiene un valor no válido: " + ex.getValue(), req);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ProblemDetail> ordenacionInvalida(PropertyReferenceException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "Criterio de ordenación no válido",
                "No se puede ordenar por '" + ex.getPropertyName() + "'", req);
    }

    /** Un ?sort= por una propiedad que no existe en la consulta dinámica llega aquí (IllegalArgumentException traducida). */
    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ResponseEntity<ProblemDetail> usoInvalidoDeConsulta(InvalidDataAccessApiUsageException ex, HttpServletRequest req) {
        log.warn("Consulta no válida: {}", ex.getMostSpecificCause().getMessage());
        return responder(HttpStatus.BAD_REQUEST, "Parámetro no válido",
                "Algún parámetro de filtrado u ordenación no es válido para este recurso", req);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ProblemDetail> ficheroGrande(MaxUploadSizeExceededException ex, HttpServletRequest req) {
        return responder(HttpStatus.PAYLOAD_TOO_LARGE, "Fichero demasiado grande",
                "El fichero supera el tamaño máximo permitido de 5 MB", req);
    }

    // ---------- seguridad ----------

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> noAutenticado(AuthenticationException ex, HttpServletRequest req) {
        return responder(HttpStatus.UNAUTHORIZED, "No autenticado",
                "Credenciales incorrectas o token ausente, inválido o caducado", req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> accesoDenegado(AccessDeniedException ex, HttpServletRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken) {
            return responder(HttpStatus.UNAUTHORIZED, "No autenticado", "Debes iniciar sesión para acceder a este recurso", req);
        }
        return responder(HttpStatus.FORBIDDEN, "Acceso denegado", "No tienes permisos para realizar esta operación", req);
    }

    // ---------- base de datos ----------

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> integridad(DataIntegrityViolationException ex, HttpServletRequest req) {
        log.warn("Violación de integridad: {}", ex.getMostSpecificCause().getMessage());
        return responder(HttpStatus.CONFLICT, "Conflicto",
                "La operación entra en conflicto con datos existentes (duplicado o referencia no válida)", req);
    }

    // ---------- resto ----------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> generica(Exception ex, HttpServletRequest req) {
        // Excepciones estándar de Spring MVC (404, 405, 415, parámetros ausentes...): ya traen su ProblemDetail
        if (ex instanceof ErrorResponse er) {
            ProblemDetail pd = er.getBody();
            if (pd.getInstance() == null) {
                pd.setInstance(URI.create(req.getRequestURI()));
            }
            pd.setProperty("timestamp", ahora());
            return ResponseEntity.status(er.getStatusCode()).headers(er.getHeaders()).body(pd);
        }
        log.error("Error no controlado en {}", req.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno",
                "Se ha producido un error inesperado", req);
    }

    // ---------- utilidades ----------

    private ResponseEntity<ProblemDetail> responder(HttpStatus status, String titulo, String detalle, HttpServletRequest req) {
        return ResponseEntity.status(status).body(crear(status, titulo, detalle, req));
    }

    private ProblemDetail crear(HttpStatus status, String titulo, String detalle, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalle);
        pd.setTitle(titulo);
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("timestamp", ahora());
        return pd;
    }

    private String ahora() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS).toString();
    }
}
