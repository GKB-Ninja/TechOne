package com.techone.user;

/** A signed-in user. The password is never part of this record. */
public record User(long id, String email, Role role) {
}
