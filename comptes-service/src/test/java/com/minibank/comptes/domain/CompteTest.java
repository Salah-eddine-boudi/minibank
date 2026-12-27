package com.minibank.comptes.domain; // Tests du domaine bancaire.

import org.junit.jupiter.api.Test; // Permet à JUnit de découvrir le test.
import org.junit.jupiter.params.ParameterizedTest; // Rejoue un scénario avec plusieurs valeurs.
import org.junit.jupiter.params.provider.NullAndEmptySource; // Fournit null et le texte vide.
import org.junit.jupiter.params.provider.ValueSource; // Fournit les numéros à refuser.
import static org.assertj.core.api.Assertions.assertThat; // Vérifie une valeur.
import static org.assertj.core.api.Assertions.assertThatThrownBy; // Vérifie un refus.
import com.minibank.comptes.exception.SoldeInsuffisantException; // Motif métier attendu.
import com.minibank.comptes.exception.CompteIndisponibleException; // Refus dû au statut du compte (RG-06).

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

    @Test // RG-06 : un compte bloqué reçoit de l'argent, mais n'en laisse plus sortir.
    void RG06_compte_bloque_accepte_credit_et_refuse_debit() {
        var compte = new CompteCourant("MB0000000001"); // Le compte de Claire, actif à l'ouverture.
        compte.crediter(Montant.de("100.00"));          // Elle a 100 €.
        compte.bloquer();                               // Karim bloque le compte après le vol.

        compte.crediter(Montant.de("50.00"));           // Un virement arrive : il doit être accepté.

        assertThatThrownBy(() -> compte.debiter(Montant.de("20.00"))) // Le voleur tente un retrait.
            .isInstanceOf(CompteIndisponibleException.class);         // Refus à cause du statut.
        assertThat(compte.solde()).isEqualByComparingTo("150.00");    // 100 + 50, rien n'est sorti.
    }

    @Test // RG-07 : un seul centime restant suffit à empêcher la clôture.
    void RG07_cloture_refusee_si_solde_non_nul() {
        var compte = new CompteCourant("MB0000000001"); // Un compte actif.
        compte.crediter(Montant.de("0.01"));            // Il reste 1 centime : le cas limite.

        assertThatThrownBy(() -> compte.cloturer())     // Karim tente de clôturer.
            .hasFieldOrPropertyWithValue("code", "CLOTURE_IMPOSSIBLE"); // Refus pour le bon motif.

        compte.crediter(Montant.de("10.00"));           // Le compte est resté actif : il reçoit encore de l'argent.
        assertThat(compte.solde()).isEqualByComparingTo("10.01"); // 0,01 + 10,00.
    }

    @Test // RG-06 : un compte clôturé n'accepte plus aucune opération.
    void RG06_compte_cloture_refuse_credit_et_debit() {
        var compte = new CompteCourant("MB0000000001"); // Solde à 0 € : la clôture est permise.
        compte.cloturer();                              // Karim clôture le compte.

        assertThatThrownBy(() -> compte.crediter(Montant.de("50.00"))) // Un virement arrive trop tard.
            .isInstanceOf(CompteIndisponibleException.class);          // Refus à cause du statut.
        assertThatThrownBy(() -> compte.debiter(Montant.de("20.00")))  // Quelqu'un tente un retrait.
            .isInstanceOf(CompteIndisponibleException.class);          // Le statut est contrôlé avant le solde.
        assertThat(compte.solde()).isEqualByComparingTo("0.00");       // Le solde n'a pas bougé.
    }

    @Test // Diagramme d'états : la clôture est définitive.
    void RG06_compte_cloture_ne_peut_pas_etre_bloque() {
        var compte = new CompteCourant("MB0000000001"); // Un compte à 0 €.
        compte.cloturer();                              // Il est clôturé.

        assertThatThrownBy(() -> compte.bloquer())      // Le bloquer lui permettrait de recevoir à nouveau de l'argent.
            .isInstanceOf(CompteIndisponibleException.class); // Donc on refuse.
    }

    @Test // Diagramme d'états : aucune flèche ne va de BLOQUE à CLOTURE.
    void RG06_compte_bloque_ne_peut_pas_etre_cloture() {
        var compte = new CompteCourant("MB0000000001"); // Un compte à 0 € : le solde n'est pas l'obstacle.
        compte.bloquer();                               // Il est bloqué.

        assertThatThrownBy(() -> compte.cloturer())     // On tente de le clôturer sans le débloquer.
            .isInstanceOf(CompteIndisponibleException.class); // Refus à cause du statut.
    }

    @Test // RG-06 : une fois débloqué, le compte fonctionne à nouveau normalement.
    void RG06_compte_debloque_accepte_a_nouveau_un_debit() {
        var compte = new CompteCourant("MB0000000001"); // Le compte de Claire.
        compte.crediter(Montant.de("100.00"));          // Elle a 100 €.
        compte.bloquer();                               // Karim bloque le compte après le vol.
        compte.debloquer();                             // Le problème est réglé : il le débloque.

        compte.debiter(Montant.de("20.00"));            // Claire retire 20 € : accepté.
        assertThat(compte.solde()).isEqualByComparingTo("80.00"); // 100 - 20.
    }

    @Test // Diagramme d'états : débloquer ne doit jamais rouvrir un compte clôturé.
    void RG06_compte_cloture_ne_peut_pas_etre_debloque() {
        var compte = new CompteCourant("MB0000000001"); // Un compte à 0 €.
        compte.cloturer();                              // Il est clôturé.

        assertThatThrownBy(() -> compte.debloquer())    // On tente de le réactiver.
            .isInstanceOf(CompteIndisponibleException.class); // Refus : la clôture est définitive.
    }

    @Test // Diagramme d'états : on ne débloque que ce qui est bloqué.
    void RG06_compte_actif_ne_peut_pas_etre_debloque() {
        var compte = new CompteCourant("MB0000000001"); // Un compte actif, jamais bloqué.

        assertThatThrownBy(() -> compte.debloquer())    // L'action n'a pas de sens ici.
            .isInstanceOf(CompteIndisponibleException.class); // Refus à cause du statut.
    }

    @Test // RG-01 : MB suivi de 10 chiffres.
    void RG01_accepte_un_numero_au_bon_format() {
        assertThat(new CompteCourant("MB0001234567").numero()).isEqualTo("MB0001234567"); // Exemple du cahier des charges.
    }

    @ParameterizedTest // RG-01 : chaque valeur casse le format d'une façon différente.
    @NullAndEmptySource // Numéro absent ou vide.
    @ValueSource(strings = {
        "MB000123456",   // 9 chiffres : un de moins.
        "MB00012345678", // 11 chiffres : un de trop.
        "mb0001234567",  // Préfixe en minuscules.
        "FR0001234567",  // Mauvais préfixe.
        "MB00012345A7",  // Une lettre parmi les chiffres.
        " MB0001234567"  // Espace au début.
    })
    void RG01_refuse_un_numero_au_mauvais_format(String numero) {
        assertThatThrownBy(() -> new CompteCourant(numero)) // Le compte ne doit jamais exister.
            .isInstanceOf(IllegalArgumentException.class);
    }
}
