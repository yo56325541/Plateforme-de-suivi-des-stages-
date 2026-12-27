package com.iit.gestionstages.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice(basePackages = "com.iit.gestionstages.web")
public class WebExceptionHandler {

    @ExceptionHandler(IntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(IntrouvableException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "erreur";
    }

    @ExceptionHandler(AccesRefuseException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String acces(AccesRefuseException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "acces-refuse";
    }

    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String regle(RegleMetierException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "erreur";
    }
}
