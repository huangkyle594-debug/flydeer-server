package com.flydeer.contract.user.vo;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DelegateVO {

    private Long id;

    private Long delegatorId;

    private String delegatorName;

    private Long delegatedId;

    private String delegatedName;

    private String status;

    private Instant updatedAt;
}
