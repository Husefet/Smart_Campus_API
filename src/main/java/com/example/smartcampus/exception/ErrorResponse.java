package com.example.smartcampus.exception;

public class ErrorResponse {
    private String error;
    private int status;
    private String path;

    public ErrorResponse() {
    }

    public ErrorResponse(String error, int status, String path) {
        this.error = error;
        this.status = status;
        this.path = path;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
