package com.minibank.comptes.domain; // Modèle métier des comptes.

import java.math.BigDecimal; // Représente le solde en décimal exact.
import java.util.regex.Pattern; // Décrit le format attendu du numéro.

import com.minibank.comptes.exception.CompteIndisponibleException; // Refus dû au statut du compte.
import com.minibank.comptes.exception.RegleMetierException; // Refus métier identifié par un code.
import com.minibank.comptes.exception.SoldeInsuffisantException; // Motif métier d'un retrait trop élevé.

public abstract class Compte { // Comportement commun aux types de comptes.
    private static final Pattern FORMAT_NUMERO = Pattern.compile("MB[0-9]{10}"); // RG-01 : MB + 10 chiffres.

    private final String numero; // L'identifiant est fixé à l'ouverture.
    private BigDecimal solde = new BigDecimal("0.00"); // Un compte neuf commence à zéro euro.
    private StatutCompte statut = StatutCompte.ACTIF; // Un compte neuf est actif.

    protected Compte(String numero) { // La sous-classe fournit le numéro du compte.
        if (numero == null || !FORMAT_NUMERO.matcher(numero).matches()) { // matches() contrôle le texte entier.
            throw new IllegalArgumentException("Numéro de compte invalide, format attendu : MB + 10 chiffres (RG-01)");
        }
        this.numero = numero; // Le numéro est valide et ne changera plus.
    }

    public String numero() { return numero; } // Donne accès au numéro en lecture.
    public BigDecimal solde() { return solde; } // BigDecimal est immuable : l'appelant peut lire le solde.

    public void crediter(Montant montant) { // Le montant de l'opération a été validé à sa création.
        if (statut == StatutCompte.CLOTURE) { // RG-06 : actif ou bloqué, le compte reçoit ; clôturé, non.
            throw new CompteIndisponibleException(statut); // Refus : le solde ne change pas.
        }
        solde = solde.add(montant.valeur()); // Affecte le résultat de l'addition exacte.
    }

    public void debiter(Montant montant) { // Applique RG-06 puis RG-03 avant toute modification.
        verifierActif(); // RG-06 : seul un compte actif peut être débité.
        if (!peutDebiter(montant)) { // Demande au type de compte si le solde suffit.
            throw new SoldeInsuffisantException(); // Un refus conserve le solde actuel.
        }
        solde = solde.subtract(montant.valeur()); // Seul le débit accepté change le solde.
    }

    public void bloquer() { // Action du conseiller, par exemple après un vol.
        verifierActif(); // Un compte clôturé ne peut pas revenir en arrière.
        statut = StatutCompte.BLOQUE; // Le compte change d'état.
    }

    public void debloquer() { // Action du conseiller, quand le problème est réglé.
        if (statut != StatutCompte.BLOQUE) { // Seul un compte bloqué peut être débloqué.
            throw new CompteIndisponibleException(statut); // Actif ou clôturé : refus, le statut ne change pas.
        }
        statut = StatutCompte.ACTIF; // Le compte fonctionne à nouveau normalement.
    }

    public void cloturer() { // Fin de vie du compte.
        verifierActif(); // Un compte bloqué ou déjà clôturé ne peut pas être clôturé.
        if (solde.signum() != 0) { // RG-07 : signum() vaut 0 seulement si le solde est nul.
            throw new RegleMetierException("CLOTURE_IMPOSSIBLE", "Le solde doit être à 0,00 € pour clôturer le compte.");
        }
        statut = StatutCompte.CLOTURE; // Le compte est définitivement fermé.
    }

    private void verifierActif() { // Contrôle commun à debiter, bloquer et cloturer.
        if (statut != StatutCompte.ACTIF) { // Bloqué ou clôturé : l'action est interdite.
            throw new CompteIndisponibleException(statut); // Le refus indique le statut du compte.
        }
    }

    protected abstract boolean peutDebiter(Montant montant); // Chaque type de compte décide du débit permis.
}
