package pe.com.calixtore.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.validation.BindingResult;

import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;

/**
 * Guarda un formulario y convierte los errores de negocio en mensajes
 * que se muestran en el mismo formulario, sin perder lo que se escribió.
 */
final class FormularioHelper {

    private FormularioHelper() {
    }

    /** Devuelve true si se guardó; false si hay errores que mostrar. */
    static boolean guardar(BindingResult bindingResult, Runnable accion) {
        if (bindingResult.hasErrors()) {
            return false;
        }
        try {
            accion.run();
            return true;
        } catch (BusinessRuleException
            | ResourceNotFoundException ex) {
            bindingResult.reject("negocio", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            bindingResult.reject("duplicado",
                "Ya existe otro registro con esos datos");
        }
        return false;
    }
}
