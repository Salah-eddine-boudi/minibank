package com.minibank.comptes.domain; // Tests du domaine bancaire.

import org.junit.jupiter.api.Test; // Permet à JUnit de découvrir le test.
import static org.assertj.core.api.Assertions.assertThat; // Vérifie une valeur.
import static org.assertj.core.api.Assertions.assertThatThrownBy; // Vérifie un refus.
import com.minibank.comptes.exception.SoldeInsuffisantException; // Motif métier attendu.

class CompteTest {
    @Test // Un scénario indépendant, sans base de données.
    void RG03_debit_refuse_si_solde_insuffisant() {
        var compte = new CompteCourant("MB0000000001"); // Ouvre un compte fictif.
        compte.crediter(Montant.de("100.00")); // Prépare le solde de départ.

        assertThatThrownBy(() -> compte.debiter(Montant.de("120.00"))) // Tente le retrait.
            .isInstanceOf(SoldeInsuffisantException.class); // Exige le bon motif de refus.
        assertThat(compte.solde()).isEqualByComparingTo("100.00"); // Vérifie le solde après le refus.
    }

    @Test // Vérifie la limite autorisée par RG-03.
    void RG03_debit_accepte_si_montant_egal_au_solde() {
        var compte = new CompteCourant("MB0000000001"); // Ouvre un compte pour ce test.
        compte.crediter(Montant.de("100.00")); // Prépare les 100 € disponibles.
        compte.debiter(Montant.de("100.00")); // Un retrait de la totalité doit réussir.
        assertThat(compte.solde()).isEqualByComparingTo("0.00"); // Vérifie le solde final.
    }
}
