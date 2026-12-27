package com.minibank.comptes.exception; // Erreurs propres au métier bancaire.

public class SoldeInsuffisantException extends RegleMetierException { // Refus précis de RG-03.
    public SoldeInsuffisantException() {
        super("SOLDE_INSUFFISANT", "Le solde disponible ne couvre pas le retrait demandé."); // Motif et message.
    }
}
