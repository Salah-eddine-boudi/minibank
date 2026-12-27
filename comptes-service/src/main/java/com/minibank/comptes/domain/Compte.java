package com.minibank.comptes.domain; // Modèle métier des comptes.

import java.math.BigDecimal; // Représente le solde en décimal exact.
import java.util.Objects; // Contrôle la présence du numéro à la création.

import com.minibank.comptes.exception.CompteIndisponibleException; // Refus dû au statut du compte.
import com.minibank.comptes.exception.SoldeInsuffisantException; // Motif métier d'un retrait trop élevé.

public abstract class Compte { // Comportement commun aux types de comptes.
    private final String numero; // L'identifiant est fixé à l'ouverture.
    private BigDecimal solde = new BigDecimal("0.00"); // Un compte neuf commence à zéro euro.
    private StatutCompte statut = StatutCompte.ACTIF; // Un compte neuf est actif.

    protected Compte(String numero) { // La sous-classe fournit le numéro du compte.
        this.numero = Objects.requireNonNull(numero, "Le numéro de compte est obligatoire");
    }

    public String numero() { return numero; } // Donne accès au numéro en lecture.
    public BigDecimal solde() { return solde; } // BigDecimal est immuable : l'appelant peut lire le solde.

    public void crediter(Montant montant) { // Le montant de l'opération a été validé à sa création.
        solde = solde.add(montant.valeur()); // Affecte le résultat de l'addition exacte.
    }

    public void debiter(Montant montant) { // Applique RG-06 puis RG-03 avant toute modification.
        if (statut != StatutCompte.ACTIF) { // RG-06 : seul un compte actif peut être débité.
            throw new CompteIndisponibleException(statut); // Refus : le solde ne change pas.
        }
        if (!peutDebiter(montant)) { // Demande au type de compte si le solde suffit.
            throw new SoldeInsuffisantException(); // Un refus conserve le solde actuel.
        }
        solde = solde.subtract(montant.valeur()); // Seul le débit accepté change le solde.
    }

    public void bloquer() { // Action du conseiller, par exemple après un vol.
        statut = StatutCompte.BLOQUE; // Le compte change d'état.
    }

    protected abstract boolean peutDebiter(Montant montant); // Chaque type de compte décide du débit permis.
}
