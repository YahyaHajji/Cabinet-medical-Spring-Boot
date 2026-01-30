package com.cabinetmedical.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

/**
 * Global exception handler for MVC controllers.
 * Provides user-friendly error messages and proper HTTP status codes.
 * Follows Spring Boot 4.1 best practices with @ControllerAdvice.
 * 
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final String ERROR_MESSAGE_ATTRIBUTE = "errorMessage";
    private static final String REDIRECT_HOME = "redirect:/";
    private static final String REDIRECT_LOGIN_LOGOUT = "redirect:/login?logout=true";
    private static final String THYMELEAF = "thymeleaf";
    private static final String LOGOUT_PATH = "/logout";
    private static final String HOME_PATH = "/";

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleEntityNotFound(EntityNotFoundException ex, RedirectAttributes redirectAttributes) {
        log.warn("Entity not found: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute(ERROR_MESSAGE_ATTRIBUTE, ex.getMessage());
        return "error-404";
    }

    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleMethodArgumentTypeMismatch(
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException ex,
            RedirectAttributes redirectAttributes) {
        log.warn("Invalid path variable type: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute(ERROR_MESSAGE_ATTRIBUTE, "Ressource introuvable ou identifiant invalide.");
        return REDIRECT_HOME;
    }

    @ExceptionHandler(org.springframework.web.servlet.NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoHandlerFound(org.springframework.web.servlet.NoHandlerFoundException ex,
            RedirectAttributes redirectAttributes) {
        log.warn("No handler found for request: {} {}", ex.getHttpMethod(), ex.getRequestURL());
        redirectAttributes.addFlashAttribute(ERROR_MESSAGE_ATTRIBUTE, "La page demandée n'existe pas (404).");
        return "error-404";
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoResourceFound(org.springframework.web.servlet.resource.NoResourceFoundException ex,
            RedirectAttributes redirectAttributes) {
        log.warn("No static resource found for request: {}", ex.getResourcePath());
        redirectAttributes.addFlashAttribute(ERROR_MESSAGE_ATTRIBUTE, "La page demandée n'existe pas (404).");
        return "error-404";
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public String handleDataIntegrityViolation(org.springframework.dao.DataIntegrityViolationException ex,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        log.warn("Data integrity violation: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute(ERROR_MESSAGE_ATTRIBUTE,
                "Impossible de supprimer ce rendez-vous car il est lié à une ou plusieurs consultations existantes.");
        // Redirect to rendezvous or patients list depending on referer
        return "redirect:" + getSafeRefererOrDefault();
    }

    private String getSafeRefererOrDefault() {
        // You may want to improve this to inspect the request and redirect to the
        // appropriate list page
        return "/rendezvous";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgument(IllegalArgumentException ex, RedirectAttributes redirectAttributes) {
        log.warn("Illegal argument: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute(ERROR_MESSAGE_ATTRIBUTE, ex.getMessage());
        return REDIRECT_HOME;
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidationErrors(BindException ex, Model model) {
        log.warn("Validation errors: {}", ex.getMessage());

        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        model.addAttribute(ERROR_MESSAGE_ATTRIBUTE, "Erreurs de validation: " + errors);
        return "error/validation";
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleRuntimeException(RuntimeException ex, HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String requestURI = request.getRequestURI();

        // Ignorer les exceptions pour les ressources statiques (favicon, etc.)
        if (isStaticResource(requestURI)) {
            log.debug("Exception for static resource (ignored): {}", requestURI);
            // Ne pas intercepter - laisser Spring Boot gérer avec une réponse 404
            // Re-lancer l'exception pour que Spring Boot la gère (RuntimeException peut
            // être re-lancée)
            throw ex;
        }

        // Ignorer les exceptions Thymeleaf normales qui ne sont pas des vraies erreurs
        if (ex.getClass().getName().contains(THYMELEAF) ||
                (ex.getMessage() != null && ex.getMessage().toLowerCase().contains(THYMELEAF))) {
            log.debug("Thymeleaf exception (ignored): {}", ex.getMessage());
            return REDIRECT_HOME;
        }

        // Ignorer les exceptions liées au logout - Spring Security les gère
        if (LOGOUT_PATH.equals(requestURI) || requestURI.contains(LOGOUT_PATH)) {
            log.debug("Runtime exception during logout (ignored, handled by Spring Security): {}", ex.getMessage());
            return REDIRECT_LOGIN_LOGOUT;
        }

        // Éviter les redirections en boucle - si on est déjà sur "/", ne pas rediriger
        if (HOME_PATH.equals(requestURI)) {
            log.warn("Exception on home page, not redirecting to avoid loop: {}", ex.getMessage(), ex);
            return "index"; // Retourner directement la vue sans redirection
        }

        log.error("Runtime exception: {}", ex.getMessage(), ex);
        redirectAttributes.addFlashAttribute(ERROR_MESSAGE_ATTRIBUTE,
                "Une erreur inattendue s'est produite. Veuillez réessayer.");
        return REDIRECT_HOME;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGenericException(Exception ex, HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String requestURI = request.getRequestURI();

        // Ignorer les exceptions pour les ressources statiques (favicon, etc.)
        if (isStaticResource(requestURI)) {
            log.debug("Exception for static resource (ignored): {}", requestURI);
            // Ne pas intercepter - laisser Spring Boot gérer avec une réponse 404
            // Retourner null pour que Spring Boot utilise sa gestion d'erreur par défaut
            return null;
        }

        // Ignorer les exceptions Thymeleaf normales qui ne sont pas des vraies erreurs
        if (ex.getClass().getName().contains(THYMELEAF) ||
                (ex.getMessage() != null && ex.getMessage().toLowerCase().contains(THYMELEAF))) {
            log.debug("Thymeleaf exception (ignored): {}", ex.getMessage());
            return REDIRECT_HOME;
        }

        // Ignorer les exceptions liées au logout - Spring Security les gère
        if (LOGOUT_PATH.equals(requestURI) || requestURI.contains(LOGOUT_PATH)) {
            log.debug("Exception during logout (ignored, handled by Spring Security): {}", ex.getMessage());
            return REDIRECT_LOGIN_LOGOUT;
        }

        // Éviter les redirections en boucle - si on est déjà sur "/", ne pas rediriger
        if (HOME_PATH.equals(requestURI)) {
            log.warn("Exception on home page, not redirecting to avoid loop: {}", ex.getMessage(), ex);
            return "index"; // Retourner directement la vue sans redirection
        }

        log.error("Unexpected exception: {}", ex.getMessage(), ex);
        redirectAttributes.addFlashAttribute(ERROR_MESSAGE_ATTRIBUTE,
                "Une erreur technique s'est produite. Veuillez contacter l'administrateur.");
        return REDIRECT_HOME;
    }

    /**
     * Vérifie si la requête concerne une ressource statique.
     */
    private boolean isStaticResource(String requestURI) {
        if (requestURI == null) {
            return false;
        }
        String lowerURI = requestURI.toLowerCase();
        return lowerURI.endsWith(".ico") ||
                lowerURI.endsWith(".png") ||
                lowerURI.endsWith(".jpg") ||
                lowerURI.endsWith(".jpeg") ||
                lowerURI.endsWith(".gif") ||
                lowerURI.endsWith(".svg") ||
                lowerURI.endsWith(".css") ||
                lowerURI.endsWith(".js") ||
                lowerURI.endsWith(".woff") ||
                lowerURI.endsWith(".woff2") ||
                lowerURI.endsWith(".ttf") ||
                lowerURI.endsWith(".eot") ||
                lowerURI.startsWith("/css/") ||
                lowerURI.startsWith("/js/") ||
                lowerURI.startsWith("/images/") ||
                lowerURI.startsWith("/static/") ||
                lowerURI.startsWith("/webjars/");
    }
}
