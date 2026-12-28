package com.techone.returns;

/** RETURN-05: a return can't move to this status from the one it has now (state diagram). */
public final class InvalidReturnStepException extends RuntimeException {

    public InvalidReturnStepException(long returnId, ReturnStatus to) {
        super("Return " + returnId + " can't move to " + to + " now");
    }
}
