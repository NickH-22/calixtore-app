package pe.com.calixtore.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/** Errores de las pantallas web: se muestran como página, no como JSON. */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice(basePackages = "pe.com.calixtore.controller")
public class WebExceptionHandler {

    /** Eliminar, habilitar o anular no permitido: vuelve con el mensaje. */
    @ExceptionHandler(BusinessRuleException.class)
    public String handleBusiness(
        BusinessRuleException ex,
        HttpServletRequest request,
        RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", ex.getMessage());
        String ruta = request.getRequestURI()
            .substring(request.getContextPath().length());
        String registro = ruta.substring(0, ruta.lastIndexOf('/'));
        if ("true".equals(request.getParameter("desdeHabilitar"))) {
            return "redirect:"
                + registro.substring(0, registro.lastIndexOf('/'))
                + "/habilitar";
        }
        return "redirect:" + registro;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(ResourceNotFoundException ex) {
        return pagina(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ModelAndView handleTypeMismatch() {
        return pagina(HttpStatus.NOT_FOUND, "La página solicitada no existe");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied() {
        return pagina(HttpStatus.FORBIDDEN,
            "No tienes permiso para realizar esta acción");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpected(Exception ex) {
        log.error("Error inesperado en la aplicación web", ex);
        return pagina(HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocurrió un error inesperado. Inténtalo nuevamente");
    }

    static ModelAndView pagina(HttpStatus status, String mensaje) {
        var vista = new ModelAndView("error", status);
        vista.addObject("status", status.value());
        vista.addObject("detalle", mensaje);
        return vista;
    }
}
