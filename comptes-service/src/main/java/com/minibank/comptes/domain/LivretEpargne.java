package com.minibank.comptes.domain; // Modèle métier des comptes.

import java.math.BigDecimal; // Décimal exact pour le taux et les intérêts.
import java.math.RoundingMode; // Fournit l'arrondi bancaire HALF_EVEN.

public class LivretEpargne extends Compte { // Un livret est un compte qui rapporte des intérêts.
    private static final BigDecimal TAUX_PAR_DEFAUT = new BigDecimal("0.0200"); // RG-14 : 2,00 % par an.
    private static final BigDecimal MOIS_PAR_AN = new BigDecimal("12"); // Le taux annuel est réparti sur 12 mois.

    private final BigDecimal tauxAnnuel; // Propre au livret : un compte courant n'en a pas.

    public LivretEpargne(String numero) { // Ouvre un livret au taux par défaut.
        this(numero, TAUX_PAR_DEFAUT); // Appelle l'autre constructeur, pour ne pas répéter les contrôles.
    }

    public LivretEpargne(String numero, BigDecimal tauxAnnuel) { // Ouvre un livret avec un taux choisi.
        super(numero); // Le constructeur de Compte contrôle le numéro (RG-01).
        if (tauxAnnuel == null || tauxAnnuel.signum() < 0) { // Un taux absent ou négatif n'a pas de sens ici.
            throw new IllegalArgumentException("Le taux annuel doit être positif ou nul (RG-14)");
        }
        this.tauxAnnuel = tauxAnnuel;
    }

    /** RG-14 : solde × taux annuel ÷ 12, arrondi au centime en HALF_EVEN (RG-13). Le résultat peut valoir 0,00. */
    public BigDecimal interetsDuMois() { // Calcule sans verser : le solde ne change pas.
        return solde().multiply(tauxAnnuel) // Intérêts d'une année, sans arrondi.
            .divide(MOIS_PAR_AN, 2, RoundingMode.HALF_EVEN); // Part d'un mois, arrondie une seule fois, à la fin.
    }

    @Override // Le livret donne sa propre réponse à la question posée par Compte.
    protected boolean peutDebiter(Montant montant) {
        return solde().compareTo(montant.valeur()) >= 0; // RG-03 : jamais de découvert sur un livret.
    }
}
