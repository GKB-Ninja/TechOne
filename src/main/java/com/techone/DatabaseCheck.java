package com.techone;

/** Answers whether the database can be reached right now. Tests replace it with a fake. */
@FunctionalInterface
public interface DatabaseCheck {

    boolean isUp();
}
