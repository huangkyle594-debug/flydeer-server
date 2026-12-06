package com.flydeer.service.events.user;

/**
 * Published after a user account is disabled.
 * Side effects (delegate revoke, etc.) should listen asynchronously.
 */
public record UserDisabledEvent(long userId) {
}
