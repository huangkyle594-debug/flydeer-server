package com.flydeer.service.user.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.CollectionUtils;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.user")
public class UserConfig {

    /**
     * User ids allowed for {@code AuthRequiredLevel.ADMIN} endpoints.
     */
    private List<Long> adminIds = new ArrayList<>();

    public boolean isAdmin(Long userId) {
        return userId != null && !CollectionUtils.isEmpty(adminIds) && adminIds.contains(userId);
    }
}
