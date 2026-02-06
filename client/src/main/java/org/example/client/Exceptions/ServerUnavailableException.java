package org.example.client.Exceptions;

public class ServerUnavailableException extends RuntimeException {
    public ServerUnavailableException() {
        super("Сервер не был запущен. Попробуйте позже");
    }
}
