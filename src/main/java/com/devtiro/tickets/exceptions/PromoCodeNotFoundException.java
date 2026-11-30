package com.devtiro.tickets.exceptions;

public class PromoCodeNotFoundException extends EventTicketException{

    public PromoCodeNotFoundException() {
    }

    public PromoCodeNotFoundException(String message) {
        super(message);
    }

    public PromoCodeNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public PromoCodeNotFoundException(Throwable cause) {
        super(cause);
    }

    public PromoCodeNotFoundException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
