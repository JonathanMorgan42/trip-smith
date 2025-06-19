package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.exception.EmailSendingException;

public interface EmailService {
    /**
     * Sends an email to the specified recipient with the given content and subject.
     *
     * @param to      the email address of the recipient
     * @param text    the content/body of the email to be sent
     * @param subject the subject line of the email
     * @throws EmailSendingException if the email sending fails due to mail server issues,
     *                              configuration problems, or invalid parameters
     */
    void sendMail(String to, String text, String subject);
}