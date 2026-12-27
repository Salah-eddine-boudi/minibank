package com.minibank.comptes.exception; // Erreurs propres au métier bancaire.

public class RegleMetierException extends RuntimeException { // Un refus métier interrompt l'opération.
    private final String code; // Identifiant stable pour les appelants.

    public RegleMetierException(String code, String message) { // Associe un code à une explication.
        super(message); // RuntimeException conserve le message lisible.
        this.code = code; // Conserve le motif indépendamment de la formulation du message.
    }

    public String getCode() { return code; } // Expose le motif au futur gestionnaire d'erreurs.
}
