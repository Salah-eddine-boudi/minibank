package com.minibank.comptes.exception;

/**
 * Levée quand une saisie ne respecte pas RG-02 (montant absent, nul, négatif,
 * illisible ou avec plus de 2 décimales).
 * RuntimeException : exception « non vérifiée », l'appelant n'est pas obligé de l'attraper.
 * Plus tard, l'API la traduira en réponse HTTP 400 au format Problem Details.
 */
public class MontantInvalideException extends RuntimeException {

	/** Exception avec un message lisible par un humain. */
	public MontantInvalideException(String message) {
		super(message);
	}

	/** Même chose, en gardant l'erreur d'origine (la « cause ») pour le diagnostic. */
	public MontantInvalideException(String message, Throwable cause) {
		super(message, cause);
	}

}
