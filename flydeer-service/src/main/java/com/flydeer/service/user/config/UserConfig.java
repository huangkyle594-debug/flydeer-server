package com.flydeer.service.user.config;

import com.flydeer.common.constants.ConfigPrefixes;
import com.flydeer.common.constants.UserConstants;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.CollectionUtils;

@Getter
@Setter
@ConfigurationProperties(prefix = ConfigPrefixes.USER)
public class UserConfig {

    /**
     * User ids allowed for {@code AuthRequiredLevel.ADMIN} endpoints.
     */
    private List<Long> adminIds = new ArrayList<>();

    private int maxNameLength = UserConstants.DEFAULT_MAX_NAME_LENGTH;

    private int maxAvatarUrlLength = UserConstants.DEFAULT_MAX_AVATAR_URL_LENGTH;

    private int maxBioLength = UserConstants.DEFAULT_MAX_BIO_LENGTH;

    public boolean isAdmin(Long userId) {
        return userId != null && !CollectionUtils.isEmpty(adminIds) && adminIds.contains(userId);
    }
}
