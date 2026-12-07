package com.lockerline.error;

public class DomainException extends RuntimeException {

    private final int status;
    private final String type;
    private final String title;

    public DomainException(String message) {
        this(400, "about:blank", "Error", message);
    }

    public DomainException(int status, String type, String title, String detail) {
        super(detail);
        this.status = status;
        this.type = type;
        this.title = title;
    }

    public int status() {
        return status;
    }

    public String type() {
        return type;
    }

    public String title() {
        return title;
    }
}