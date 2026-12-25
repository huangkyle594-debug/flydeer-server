package com.flydeer.api.user;

import com.flydeer.contract.user.AuthContextApi;
import com.flydeer.service.user.UserDelegateService;
import com.flydeer.service.user.config.UserConfig;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthContextApiImpl implements AuthContextApi {

    private final UserConfig userConfig;
    private final UserDelegateService userDelegateService;

    @Override
    public boolean isAdmin(Long userId) {
        return userConfig.isAdmin(userId);
    }

    @Override
    public List<Long> listAcceptedDelegatedIds(Long userId) {
        return userDelegateService.listAcceptedDelegatedIds(userId);
    }
}
