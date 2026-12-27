package com.flydeer.controller.advice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.flydeer.common.exception.ErrorCodes;
import com.flydeer.common.exception.auth.NeedLoginException;
import com.flydeer.common.exception.auth.NeedVerifyException;
import com.flydeer.common.exception.business.AtlasForbiddenException;
import com.flydeer.common.exception.business.UserNotFoundException;
import com.flydeer.common.exception.request.DelegateSelfException;
import com.flydeer.common.exception.request.GraphRevConflictException;
import com.flydeer.common.exception.request.OauthProviderInvalidException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProbeController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void needLoginMapsTo401() throws Exception {
        mockMvc.perform(post("/probe/need-login"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(ErrorCodes.NEED_LOGIN));
    }

    @Test
    void needVerifyMapsTo403() throws Exception {
        mockMvc.perform(post("/probe/need-verify"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(ErrorCodes.NEED_VERIFY));
    }

    @Test
    void userNotFoundMapsTo404() throws Exception {
        mockMvc.perform(post("/probe/user-missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCodes.USER_NOT_FOUND));
    }

    @Test
    void atlasForbiddenMapsTo403() throws Exception {
        mockMvc.perform(post("/probe/atlas-forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(ErrorCodes.ATLAS_FORBIDDEN));
    }

    @Test
    void graphRevConflictMapsTo409WithRev() throws Exception {
        mockMvc.perform(post("/probe/rev-conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(ErrorCodes.GRAPH_REV_CONFLICT))
                .andExpect(jsonPath("$.data.rev").value(7));
    }

    @Test
    void businessRuleMapsTo422() throws Exception {
        mockMvc.perform(post("/probe/delegate-self"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(ErrorCodes.DELEGATE_SELF));
    }

    @Test
    void oauthProviderInvalidMapsTo400() throws Exception {
        mockMvc.perform(post("/probe/oauth-provider"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCodes.OAUTH_PROVIDER_INVALID));
    }

    @Test
    void validationFailureMapsTo10001() throws Exception {
        mockMvc.perform(post("/probe/valid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCodes.VALIDATION_FAILED))
                .andExpect(jsonPath("$.data[0].field").value("name"));
    }

    @Test
    void malformedBodyMapsTo10002() throws Exception {
        mockMvc.perform(post("/probe/valid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCodes.MALFORMED_BODY));
    }

    @RestController
    static class ProbeController {

        @PostMapping("/probe/need-login")
        void needLogin() throws NeedLoginException {
            throw new NeedLoginException();
        }

        @PostMapping("/probe/need-verify")
        void needVerify() throws NeedVerifyException {
            throw new NeedVerifyException();
        }

        @PostMapping("/probe/user-missing")
        void userMissing() throws UserNotFoundException {
            throw new UserNotFoundException();
        }

        @PostMapping("/probe/atlas-forbidden")
        void atlasForbidden() throws AtlasForbiddenException {
            throw new AtlasForbiddenException();
        }

        @PostMapping("/probe/rev-conflict")
        void revConflict() throws GraphRevConflictException {
            throw new GraphRevConflictException(7);
        }

        @PostMapping("/probe/delegate-self")
        void delegateSelf() throws DelegateSelfException {
            throw new DelegateSelfException();
        }

        @PostMapping("/probe/oauth-provider")
        void oauthProvider() throws OauthProviderInvalidException {
            throw new OauthProviderInvalidException();
        }

        @PostMapping("/probe/valid")
        void valid(@Valid @RequestBody ProbeRequest request) {
            // probe endpoint for validation mapping
        }
    }

    static class ProbeRequest {

        @NotBlank
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
