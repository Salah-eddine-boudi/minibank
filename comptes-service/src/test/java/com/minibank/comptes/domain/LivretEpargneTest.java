package com.minibank.comptes.domain; // Tests du domaine bancaire.

import static org.assertj.core.api.Assertions.assertThat; // Vérifie une valeur.
import static org.assertj.core.api.Assertions.assertThatThrownBy; // Vérifie un refus.

import java.math.BigDecimal; // Décimal exact pour les taux et les intérêts.

import org.junit.jupiter.api.Test; // Un scénario simple.
import org.junit.jupiter.params.ParameterizedTest; // Un scénario rejoué avec plusieurs valeurs.
import org.junit.jupiter.params.provider.CsvSource; // Fournit les couples solde / intérêts attendus.

import com.minibank.comptes.exception.SoldeInsuffisantException; // Motif métier attendu.

class LivretEpargneTest {

    @ParameterizedTest(name = "solde {0} € -> intérêts {1} €") // RG-14 : solde × 2 % ÷ 12.
    @CsvSource({
        "6000.00, 10.00", // L'exemple du cahier des charges.
        "15.00, 0.02",    // 0,025 : au milieu, on arrondit vers le chiffre pair (RG-13), donc 0,02 et pas 0,03.
        "9.00, 0.02",     // 0,015 : au milieu, le chiffre pair est au-dessus.
        "0.01, 0.00"      // Trop petit pour rapporter un centime.
    })
    void RG14_calcule_les_interets_du_mois(String solde, String interetsAttendus) {
        var livret = new LivretEpargne("MB0000000002"); // Livret au taux par défaut, 2 %.
        livret.crediter(Montant.de(solde));             // Solde de fin de mois.

        assertThat(livret.interetsDuMois()).isEqualTo(new BigDecimal(interetsAttendus)); // Valeur exacte, 2 décimales.
    }

    @Test // Décision métier : un calcul peut donner zéro, même si une opération de 0 € n'existe pas.
    void RG14_livret_vide_rapporte_zero() {
        var livret = new LivretEpargne("MB0000000002"); // Aucun dépôt.

        assertThat(livret.interetsDuMois()).isEqualTo(new BigDecimal("0.00")); // Zéro, et pas une erreur.
    }

    @Test // RG-14 : le taux est paramétrable.
    void RG14_utilise_le_taux_du_livret() {
        var livret = new LivretEpargne("MB0000000002", new BigDecimal("0.0300")); // Livret à 3 %.
        livret.crediter(Montant.de("6000.00"));

        assertThat(livret.interetsDuMois()).isEqualTo(new BigDecimal("15.00")); // 6000 × 3 % ÷ 12.
    }

    @Test // Un taux négatif ou absent est une erreur de paramétrage.
    void RG14_refuse_un_taux_invalide() {
        assertThatThrownBy(() -> new LivretEpargne("MB0000000002", new BigDecimal("-0.0100")))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LivretEpargne("MB0000000002", null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test // RG-03 s'applique aussi au livret : pas de solde négatif.
    void RG03_livret_refuse_un_debit_superieur_au_solde() {
        var livret = new LivretEpargne("MB0000000002");
        livret.crediter(Montant.de("100.00")); // 100 € disponibles.

        assertThatThrownBy(() -> livret.debiter(Montant.de("100.01"))) // Un centime de trop.
            .isInstanceOf(SoldeInsuffisantException.class);
        assertThat(livret.solde()).isEqualByComparingTo("100.00"); // Le solde n'a pas bougé.
    }

    @Test // Cas limite : retirer tout le solde est permis.
    void RG03_livret_accepte_un_debit_egal_au_solde() {
        var livret = new LivretEpargne("MB0000000002");
        livret.crediter(Montant.de("100.00"));
        livret.debiter(Montant.de("100.00"));

        assertThat(livret.solde()).isEqualByComparingTo("0.00");
    }
}
