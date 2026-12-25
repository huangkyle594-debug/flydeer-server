package com.flydeer.contract.user.request;

import com.flydeer.contract.common.request.ApiRequest;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateProfileRequest extends ApiRequest {

    /** Null means leave unchanged. */
    private String name;

    /** Null means leave unchanged; empty string clears. */
    private String avatarUrl;

    /** Null means leave unchanged; empty string clears. */
    private String bio;

    public UpdateProfileRequest(ApiRequest auth) {
        super(auth);
    }
}
