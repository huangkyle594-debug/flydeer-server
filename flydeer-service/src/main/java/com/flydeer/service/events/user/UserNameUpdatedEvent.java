package com.flydeer.service.events.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Published after a user display name is updated.
 * Side effects (denormalized name sync, etc.) should listen asynchronously.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserNameUpdatedEvent {

    private long userId;

    private String oldName;

    private String newName;
}
