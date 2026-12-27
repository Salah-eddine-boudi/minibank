package com.minibank.comptes.exception; // Erreurs propres au métier bancaire.

import com.minibank.comptes.domain.StatutCompte; // Le statut qui explique le refus.

public class CompteIndisponibleException extends RegleMetierException { // Refus précis de RG-06.
    public CompteIndisponibleException(StatutCompte statut) { // Reçoit le statut au moment du refus.
        super("COMPTE_INDISPONIBLE", "Opération refusée : le compte est au statut " + statut + "."); // Code et message.
    }
}
