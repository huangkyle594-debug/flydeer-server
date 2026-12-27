package com.flydeer.controller;

import com.flydeer.common.constants.ApiPaths;
import com.flydeer.contract.common.CommonApi;
import com.flydeer.contract.common.response.ApiResult;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping(ApiPaths.COMMON)
public class CommonController {

    private final CommonApi commonApi;

    @GetMapping(ApiPaths.COMMON_NOTICE)
    public ApiResult<String> notice() {
        return ApiResult.ok(commonApi.getNotice());
    }
}
