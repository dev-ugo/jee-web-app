package com.s4m.jee.studentmanagement.service;

/**
 * Exception métier levée lors d'une violation de règle fonctionnelle ou de validation
 * (capacité atteinte, doublon, livre déjà emprunté, note hors bornes, etc.).
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crée une exception métier avec un message destiné à l'utilisateur final.
     *
     * @param message le message d'erreur explicite en français
     */
    public BusinessException(String message) {
        super(message);
    }
}
