package com.rest.models.response;

public class ErrorResponse {
    public int status;
    public String title;
    public String detail;

    public ErrorResponse(int status, String title, String detail) {
        this.status = status;
        this.title = title;
        this.detail = detail;
    }
}