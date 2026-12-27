package com.flydeer.service.events.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Published after a user account is disabled.
 * Side effects (delegate revoke, etc.) should listen asynchronously.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDisabledEvent {

    private long userId;
}
