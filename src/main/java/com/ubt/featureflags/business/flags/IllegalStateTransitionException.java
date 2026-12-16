package com.ubt.featureflags.business.flags;

public class IllegalStateTransitionException extends IllegalStateException{
    
    private final String currentState;
    private final String operation;

    public IllegalStateTransitionException(String currentState, String operation) {
        super("Operacioni '" + operation + "' nuk lejohen ne gjendjen " + currentState);
        this.currentState = currentState;
        this.operation = operation;
    }

    public String getCurrentState() { 
        return currentState; 
    }

    public String getOperation() {
        return operation;
    }
}