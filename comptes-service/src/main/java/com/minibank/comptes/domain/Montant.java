package com.minibank.comptes.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.minibank.comptes.exception.MontantInvalideException;

/**
 * Objet valeur représentant une somme d'argent en euros.
 * Immuable : une fois créé, un Montant ne change jamais.
 * Invariant (RG-02) : un Montant est toujours strictement positif, avec exactement 2 décimales.
 */
public record Montant(BigDecimal valeur) {

	/**
	 * Constructeur « compact » du record : il s'exécute à CHAQUE création,
	 * y compris un appel direct à new Montant(...). Aucun Montant invalide ne peut donc exister.
	 */
	public Montant {
		if (valeur == null) {
			throw new MontantInvalideException("Le montant est obligatoire (RG-02)");
		}
		if (valeur.signum() <= 0) {                               // signum() : -1 négatif, 0 nul, 1 positif
			throw new MontantInvalideException("Le montant doit être strictement positif (RG-02) : " + valeur);
		}
		if (valeur.scale() > 2) {                                // RG-02 stricte : 12.340 et 12.345 sont refusés, sans arrondi.
			throw new MontantInvalideException("Le montant a plus de 2 décimales (RG-02) : " + valeur);
		}
		valeur = valeur.setScale(2);                              // normalisation : 7.5 devient 7.50 (sans perte)
	}

	/** Fabrique un Montant à partir d'une saisie texte, par exemple "12.34". */
	public static Montant de(String saisie) {
		if (saisie == null || saisie.isBlank()) {                 // rien de saisi
			throw new MontantInvalideException("Le montant est obligatoire (RG-02)");
		}
		try {
			return new Montant(new BigDecimal(saisie.trim()));    // trim() enlève les espaces autour
		} catch (NumberFormatException e) {                       // "abc", "12,34" : pas un nombre lisible
			throw new MontantInvalideException("Montant illisible (RG-02) : " + saisie, e);
		}
	}

	/** Fabrique un Montant depuis un décimal exact déjà disponible, sans arrondir une saisie invalide. */
	public static Montant de(BigDecimal valeur) { // Surcharge de de(String) : même nom, autre type d'entrée.
		return new Montant(valeur); // Le constructeur garantit RG-02 et normalise la valeur à deux décimales.
	}
	/**
	 * Fabrique un Montant à partir d'un RÉSULTAT DE CALCUL (intérêts, frais…), qui peut avoir plus de 2 décimales.
	 * RG-13 : arrondi au centime selon l'arrondi bancaire HALF_EVEN (1.005 → 1.00 ; 1.015 → 1.02).
	 * Le résultat passe ensuite par le constructeur : RG-02 s'applique toujours (un calcul arrondi à 0.00 est refusé).
	 */
	public static Montant arrondi(BigDecimal resultatDeCalcul) {
		if (resultatDeCalcul == null) {
			throw new MontantInvalideException("Le montant est obligatoire (RG-02)");
		}
		return new Montant(resultatDeCalcul.setScale(2, RoundingMode.HALF_EVEN));   // arrondi au centime, puis contrôle RG-02
	}

}
