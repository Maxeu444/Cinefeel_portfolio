package com.cinefeel.cinefeelapi.shared.exceptions;

import com.cinefeel.cinefeelapi.exceptions.InvalidCredentialsException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gestion des erreurs spécifiques liées à Spring Security ou JWT, avec réponse enrichie.
     */
    @ExceptionHandler({
        BadCredentialsException.class,
        AccountStatusException.class,
        AccessDeniedException.class,
        SignatureException.class,
        ExpiredJwtException.class
    })
    public ProblemDetail handleSecurityException(Exception exception) {
        exception.printStackTrace();
        ProblemDetail errorDetail = null;

        if (exception instanceof BadCredentialsException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, exception.getMessage());
            errorDetail.setProperty("description", "L'identifiant ou le mot de passe est incorrect.");
        } else if (exception instanceof AccountStatusException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
            errorDetail.setProperty("description", "Le compte est désactivé.");
        } else if (exception instanceof AccessDeniedException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
            errorDetail.setProperty("description", "Accès refusé à cette ressource.");
        } else if (exception instanceof SignatureException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
            errorDetail.setProperty("description", "Le token JWT est invalide.");
        } else if (exception instanceof ExpiredJwtException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
            errorDetail.setProperty("description", "Le token JWT a expiré.");
        }

        return errorDetail;
    }

    /**
     * Gestion des erreurs d’argument invalide (par exemple, email déjà utilisé).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    /**
     * Gestion personnalisée pour un cas métier d'identifiants invalides.
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<String> handleInvalidCredentials(InvalidCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getMessage());
    }

    /**
     * Gestion de tout autre type d’exception non anticipée.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(Exception exception) {
        exception.printStackTrace();
        ProblemDetail errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
        errorDetail.setProperty("description", "Erreur serveur inconnue.");
        return errorDetail;
    }
}
