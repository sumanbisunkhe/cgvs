package com.techcrushers.nishpachhya.exception;

public class NotFoundException extends RuntimeException {
        public NotFoundException( String thing, String message) {
            super(thing+" "+message);
        }

}
