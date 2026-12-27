package com.minibank.comptes.domain; // Modèle métier des comptes.

public class CompteCourant extends Compte { // Le compte courant hérite du solde et des opérations.
    public CompteCourant(String numero) { // Ouvre un compte courant.
        super(numero); // Confie au constructeur commun le numéro et l'initialisation du compte.
    }

    @Override // Spécialise la décision de débit pour le compte courant.
    protected boolean peutDebiter(Montant montant) {
        return solde().compareTo(montant.valeur()) >= 0; // RG-03 : le solde couvre la somme, égalité comprise.
    }
}
