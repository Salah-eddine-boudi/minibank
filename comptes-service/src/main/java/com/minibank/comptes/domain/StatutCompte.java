package com.minibank.comptes.domain; // Modèle métier des comptes.

public enum StatutCompte { // Liste fermée : aucune autre valeur n'est possible.
    ACTIF,  // Le compte fonctionne normalement.
    BLOQUE, // L'argent peut arriver, mais plus sortir (RG-06).
    CLOTURE // Plus aucune opération, définitivement (RG-06).
}
