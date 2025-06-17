package at.ac.tuwien.sepr.groupphase.backend.service;


public interface EmailService {
    void sendMail(String to, String text);
}