package com.cabinetmedical.exception;

/**
 * Exception thrown when an entity is not found.
 * Follows Spring Boot 4.1 best practices.
 */
public class EntityNotFoundException extends RuntimeException {
    
    public EntityNotFoundException(String message) {
        super(message);
    }
    
    public EntityNotFoundException(String entityName, Long id) {
        super(String.format("%s avec l'ID %d est introuvable", entityName, id));
    }
}
