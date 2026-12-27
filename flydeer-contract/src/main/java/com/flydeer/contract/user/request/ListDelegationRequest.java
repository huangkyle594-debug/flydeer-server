package com.flydeer.contract.user.request;

import com.flydeer.common.constants.ValidationMessages;
import com.flydeer.contract.common.request.ApiRequest;
import com.flydeer.contract.user.enums.DelegateRelationEnum;
import com.flydeer.contract.user.enums.DelegateStatusEnum;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ListDelegationRequest extends ApiRequest {

    private List<DelegateStatusEnum> status;

    @NotNull(message = ValidationMessages.RELATION_REQUIRED)
    private DelegateRelationEnum relation;

    public List<String> statusNullIfEmpty() {
        if (status == null || status.isEmpty()) {
            return null;
        }
        return status.stream().map(DelegateStatusEnum::name).toList();
    }
}
