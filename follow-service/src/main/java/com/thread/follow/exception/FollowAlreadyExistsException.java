package com.thread.follow.exception;

public class FollowAlreadyExistsException extends RuntimeException {

    public FollowAlreadyExistsException(String message) {
        super(message);
    }
}