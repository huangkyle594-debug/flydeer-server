package com.flydeer.service.events.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Published after a user account is deleted (self-cancel).
 * Side effects (e.g. delete delegate rows) should listen asynchronously.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDeletedEvent {

    private long userId;
}
