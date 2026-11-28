package com.minibank.comptes.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.minibank.comptes.exception.MontantInvalideException;

/**
 * Tests de l'objet valeur Montant.
 * Règles couvertes : RG-02 (montant strictement positif, au plus 2 décimales)
 * et RG-13 (décimal exact, arrondi bancaire HALF_EVEN pour les calculs).
 */
class MontantTest {

	@Test
	void RG02_accepte_un_montant_positif_a_deux_decimales() {
		// Étant donné une saisie valide de Claire
		Montant montant = Montant.de("12.34");

		// Alors le montant est créé et vaut exactement 12.34
		assertThat(montant.valeur()).isEqualTo(new BigDecimal("12.34"));
	}

	@Test
	void RG02_normalise_a_deux_decimales() {
		// "7.5" a une seule décimale : accepté, et rangé sous la forme 7.50
		assertThat(Montant.de("7.5").valeur()).isEqualTo(new BigDecimal("7.50"));
	}

	@Test
	void RG02_refuse_un_montant_negatif() {
		// Étant donné une saisie négative de Claire, alors le Montant est refusé
		assertThatThrownBy(() -> Montant.de("-12.34"))
			.isInstanceOf(MontantInvalideException.class)
			.hasMessageContaining("strictement positif");
	}

	@Test
	void RG02_refuse_zero() {
		assertThatThrownBy(() -> Montant.de("0.00"))
			.isInstanceOf(MontantInvalideException.class)
			.hasMessageContaining("strictement positif");
	}

	@Test
	void RG02_refuse_plus_de_deux_decimales() {
		assertThatThrownBy(() -> Montant.de("12.345"))
			.isInstanceOf(MontantInvalideException.class)
			.hasMessageContaining("2 décimales");
	}

	@Test
	void RG02_refuse_une_saisie_absente() {
		assertThatThrownBy(() -> Montant.de(null))
			.isInstanceOf(MontantInvalideException.class)
			.hasMessageContaining("obligatoire");
	}

	@Test
	void RG02_refuse_une_saisie_non_numerique() {
		assertThatThrownBy(() -> Montant.de("abc"))
			.isInstanceOf(MontantInvalideException.class)
			.hasMessageContaining("illisible");
	}

	// ---------- RG-13 : arrondi bancaire HALF_EVEN des résultats de calcul ----------

	@Test
	void RG13_arrondit_vers_le_pair_inferieur() {
		// 1.005 : pile au milieu, chiffre des centimes 0 (pair) -> on garde
		assertThat(Montant.arrondi(new BigDecimal("1.005")).valeur()).isEqualTo(new BigDecimal("1.00"));
		// 3.125 : chiffre des centimes 2 (pair) -> on garde
		assertThat(Montant.arrondi(new BigDecimal("3.125")).valeur()).isEqualTo(new BigDecimal("3.12"));
	}

	@Test
	void RG13_arrondit_vers_le_pair_superieur() {
		// 1.015 : chiffre des centimes 1 (impair) -> on monte au pair 2
		assertThat(Montant.arrondi(new BigDecimal("1.015")).valeur()).isEqualTo(new BigDecimal("1.02"));
		// 3.135 : chiffre des centimes 3 (impair) -> on monte au pair 4
		assertThat(Montant.arrondi(new BigDecimal("3.135")).valeur()).isEqualTo(new BigDecimal("3.14"));
	}

	@Test
	void RG13_arrondit_au_plus_proche_hors_milieu() {
		// Pas pile au milieu : arrondi classique au plus proche
		assertThat(Montant.arrondi(new BigDecimal("1.006")).valeur()).isEqualTo(new BigDecimal("1.01"));
		assertThat(Montant.arrondi(new BigDecimal("1.004")).valeur()).isEqualTo(new BigDecimal("1.00"));
	}

	@Test
	void RG13_garde_un_calcul_deja_au_centime() {
		assertThat(Montant.arrondi(new BigDecimal("12.34")).valeur()).isEqualTo(new BigDecimal("12.34"));
	}

	@Test
	void RG13_refuse_un_calcul_arrondi_a_zero() {
		// 0.004 s'arrondit à 0.00 : un versement de 0 € n'existe pas (RG-02 reste vraie)
		assertThatThrownBy(() -> Montant.arrondi(new BigDecimal("0.004")))
			.isInstanceOf(MontantInvalideException.class)
			.hasMessageContaining("strictement positif");
	}

	@Test
	void RG02_refuse_une_virgule_decimale() {
		// BigDecimal n'accepte que le point : la virgule française est convertie par le front, pas par le domaine
		assertThatThrownBy(() -> Montant.de("12,50"))
			.isInstanceOf(MontantInvalideException.class)
			.hasMessageContaining("illisible");
	}

}
