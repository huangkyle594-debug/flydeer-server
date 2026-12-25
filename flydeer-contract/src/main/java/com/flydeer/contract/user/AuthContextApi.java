package com.flydeer.contract.user;

import java.util.List;

/**
 * Auth-context lookups used by the HTTP layer. Keeps controllers off service / repository types.
 */
public interface AuthContextApi {

    boolean isAdmin(Long userId);

    List<Long> listAcceptedDelegatedIds(Long userId);
}
