package com.duoc.gamerzone.web.controller;

import com.duoc.gamerzone.web.api.ApiException;
import com.duoc.gamerzone.web.api.ApiNoDisponibleException;
import com.duoc.gamerzone.web.api.SesionExpiradaException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

// Manejo de errores del sitio cuando falla la API
@ControllerAdvice
public class ErroresWebHandler {

    // Token vencido: Se cierra la sesion y se vuelve al login
    @ExceptionHandler(SesionExpiradaException.class)
    public String sesionExpirada(HttpServletRequest req, HttpServletResponse res) {
        new SecurityContextLogoutHandler().logout(req, res, null);
        return "redirect:/login?expirada";
    }

    @ExceptionHandler(ApiNoDisponibleException.class)
    public ModelAndView apiCaida(HttpServletResponse res) {
        return vistaError(res, 503, "El servicio de eventos no está disponible. Intenta en unos minutos.");
    }

    @ExceptionHandler(ApiException.class)
    public ModelAndView errorApi(ApiException e, HttpServletResponse res) {
        return vistaError(res, e.getStatus(), e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView archivoGrande(HttpServletResponse res) {
        return vistaError(res, 413, "El archivo es muy grande. Las fotos pueden pesar hasta 2 MB y los videos hasta 20 MB.");
    }

    private ModelAndView vistaError(HttpServletResponse res, int status, String mensaje) {
        res.setStatus(status);
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("status", status);
        mv.addObject("mensaje", mensaje);
        return mv;
    }
}
