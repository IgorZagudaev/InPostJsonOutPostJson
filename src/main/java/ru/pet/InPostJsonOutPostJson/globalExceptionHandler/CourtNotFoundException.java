package ru.pet.InPostJsonOutPostJson.globalExceptionHandler;

public class CourtNotFoundException extends RuntimeException{
    public CourtNotFoundException(String message) {
        super(message);
    }
}
