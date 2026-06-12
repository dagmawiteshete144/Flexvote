package com.asamen.felexvote.data.repository;

/** Generic result wrapper for repository operations */
public class Result<T> {

    public enum Status {
        SUCCESS,
        ERROR,
        LOADING
    }

    private final T      data;
    private final String error;
    private final boolean isLoading;
    private final Status status;

    private Result(T data, String error, boolean isLoading, Status status) {
        this.data      = data;
        this.error     = error;
        this.isLoading = isLoading;
        this.status    = status;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(data, null, false, Status.SUCCESS);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(null, message, false, Status.ERROR);
    }

    public static <T> Result<T> loading() {
        return new Result<>(null, null, true, Status.LOADING);
    }

    public T      getData()      { return data; }
    public String getError()     { return error; }
    public String getMessage()   { return error != null ? error : "Unknown error (e.g. Permission Denied or Offline)"; }
    public boolean isLoading()   { return isLoading || status == Status.LOADING; }
    public boolean isSuccess()   { return status == Status.SUCCESS; }
    public boolean isError()     { return status == Status.ERROR; }
    public Status  getStatus()    { return status; }
}
