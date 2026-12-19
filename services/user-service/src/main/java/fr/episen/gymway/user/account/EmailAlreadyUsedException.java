package fr.episen.gymway.user.account;

public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException(String email) {
        super("Un compte existe déjà avec l'e-mail " + email);
    }
}
