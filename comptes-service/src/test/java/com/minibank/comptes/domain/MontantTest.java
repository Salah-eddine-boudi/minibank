package com.minibank.comptes.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest; // Rejoue un scénario pour chaque jeu de données.
import org.junit.jupiter.params.provider.CsvSource; // Fournit une saisie et son résultat attendu.
import org.junit.jupiter.params.provider.ValueSource; // Fournit plusieurs valeurs à contrôler.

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
		assertThatThrownBy(() -> Montant.de((String) null)) // Vise explicitement la fabrique de(String).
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

	@ParameterizedTest // Exécute ce scénario pour chaque couple fourni ci-dessous.
	@CsvSource({"12, 12.00", "12.3, 12.30", "12.34, 12.34"}) // Zéro, une ou deux décimales en entrée.
	void RG02_accepte_et_normalise_un_bigdecimal(String saisie, String attendu) { // Vérifie la fabrique manquante.
		assertThat(Montant.de(new BigDecimal(saisie)).valeur()) // Construit le nombre depuis du texte, jamais un double.
			.isEqualTo(new BigDecimal(attendu)); // Exige la valeur exacte avec deux décimales.
	}

	@Test // Contrôle la valeur absente pour la surcharge BigDecimal.
	void RG02_refuse_un_bigdecimal_absent() { // Distingue ce cas du null String déjà testé.
		assertThatThrownBy(() -> Montant.de((BigDecimal) null)) // Indique la surcharge à appeler sans ambiguïté.
			.isInstanceOf(MontantInvalideException.class) // Exige l'exception métier convenue.
			.hasMessageContaining("obligatoire"); // Vérifie que le motif du refus est compréhensible.
	}

	@ParameterizedTest // Chaque valeur doit être refusée indépendamment.
	@ValueSource(strings = {"0", "0.00", "-0.01", "12.345", "12.340"}) // Couvre la positivité et la limite stricte de décimales.
	void RG02_refuse_un_bigdecimal_invalide(String saisie) { // La fabrique BigDecimal doit garantir la même règle que String.
		assertThatThrownBy(() -> Montant.de(new BigDecimal(saisie))) // Présente une valeur invalide sans approximation binaire.
			.isInstanceOf(MontantInvalideException.class); // Le domaine doit refuser la création.
	}

	@ParameterizedTest // Vérifie plusieurs écritures comportant une décimale superflue nulle.
	@ValueSource(strings = {"12.340", "12.300", "1.000"}) // RG-02 est stricte même quand le dernier chiffre est zéro.
	void RG02_refuse_une_troisieme_decimale_meme_nulle(String saisie) { // Empêche une tolérance implicite sur les saisies.
		assertThatThrownBy(() -> Montant.de(saisie)) // Passe par la saisie String utilisée par les futurs appelants.
			.isInstanceOf(MontantInvalideException.class) // Exige un refus métier.
			.hasMessageContaining("2 décimales"); // Identifie la règle de précision violée.
	}

	@ParameterizedTest // Rejoue le contrôle pour différentes saisies vides.
	@ValueSource(strings = {"", " ", "\t"}) // Une saisie vide ou uniquement composée d'espaces n'est pas un montant.
	void RG02_refuse_une_saisie_vide_ou_blanche(String saisie) { // Complète le cas null déjà couvert.
		assertThatThrownBy(() -> Montant.de(saisie)) // Tente de créer le montant depuis la saisie vide.
			.isInstanceOf(MontantInvalideException.class) // Exige l'exception du domaine.
			.hasMessageContaining("obligatoire"); // Signale l'absence de valeur.
	}

	@Test // Vérifie aussi les saisies sans partie décimale.
	void RG02_normalise_une_saisie_entiere() { // Douze euros doivent être représentés au centime.
		assertThat(Montant.de("12").valeur()).isEqualTo(new BigDecimal("12.00")); // Exige deux décimales même pour un entier.
	}

	@ParameterizedTest // Le constructeur public du record doit protéger tous les accès au domaine.
	@ValueSource(strings = {"0.00", "-0.01", "12.345", "12.340"}) // Couvre les mêmes invariants sans passer par une fabrique.
	void RG02_refuse_un_constructeur_direct_invalide(String saisie) { // Empêche de contourner les fabriques avec new.
		assertThatThrownBy(() -> new Montant(new BigDecimal(saisie))) // Appelle directement le constructeur du record.
			.isInstanceOf(MontantInvalideException.class); // Un montant invalide ne doit jamais être créé.
	}

	@Test // Couvre l'absence de valeur lors d'une construction directe.
	void RG02_refuse_un_constructeur_direct_sans_valeur() { // Le record conserve sa protection indépendamment des fabriques.
		assertThatThrownBy(() -> new Montant(null)) // Le constructeur a un seul type de paramètre : aucun cast nécessaire.
			.isInstanceOf(MontantInvalideException.class); // Vérifie le refus métier attendu.
	}

	@Test // Vérifie que la normalisation s'applique aussi au constructeur public.
	void RG02_normalise_un_constructeur_direct() { // Toutes les créations doivent produire la même représentation.
		assertThat(new Montant(new BigDecimal("12.0")).valeur()) // Crée directement un montant avec une seule décimale.
			.isEqualTo(new BigDecimal("12.00")); // Exige une représentation normalisée à deux décimales.
	}

	@Test // Vérifie le contrat d'égalité nécessaire aux objets valeurs et aux collections Java.
	void RG13_garantit_egalite_et_hashcode_independants_des_decimales_initiales() { // Les écritures équivalentes représentent le même montant.
		Montant uneDecimale = Montant.de("12.0"); // Crée douze euros avec une décimale en entrée.
		Montant deuxDecimales = Montant.de("12.00"); // Crée la même somme avec deux décimales en entrée.
		assertThat(uneDecimale).isEqualTo(deuxDecimales); // Vérifie equals sur le record, pas seulement la valeur numérique.
		assertThat(uneDecimale.hashCode()).isEqualTo(deuxDecimales.hashCode()); // Deux objets égaux doivent avoir le même hashCode.
		assertThat(uneDecimale).isNotEqualTo(Montant.de("12.01")); // Une somme différente reste un objet valeur différent.
	}

	@Test // Vérifie un calcul monétaire décimal représentatif de RG-13.
	void RG13_conserve_la_precision_decimale_exacte() { // Dix centimes plus vingt centimes doivent donner exactement trente centimes.
		BigDecimal somme = Montant.de("0.10").valeur().add(Montant.de("0.20").valeur()); // Additionne deux valeurs décimales exactes.
		assertThat(Montant.de(somme)).isEqualTo(Montant.de("0.30")); // Réutilise le résultat via la fabrique BigDecimal.
	}

	@Test // Contrôle la valeur absente pour la fabrique réservée aux calculs.
	void RG13_refuse_un_resultat_de_calcul_absent() { // L'arrondi ne doit pas masquer une absence de résultat.
		assertThatThrownBy(() -> Montant.arrondi(null)) // Présente un résultat absent.
			.isInstanceOf(MontantInvalideException.class) // Exige le refus métier prévu.
			.hasMessageContaining("obligatoire"); // Vérifie le motif du refus.
	}

	@ParameterizedTest // Vérifie que RG-02 reste applicable après l'arrondi RG-13.
	@ValueSource(strings = {"0.00", "-1.005"}) // Un résultat nul ou négatif reste interdit après calcul.
	void RG13_refuse_un_resultat_de_calcul_non_positif(String resultat) { // Complète le petit résultat positif arrondi à zéro déjà testé.
		assertThatThrownBy(() -> Montant.arrondi(new BigDecimal(resultat))) // Arrondit un résultat exact construit depuis une String.
			.isInstanceOf(MontantInvalideException.class) // Exige l'exception métier après validation du résultat arrondi.
			.hasMessageContaining("strictement positif"); // Confirme l'application de RG-02.
	}

}
