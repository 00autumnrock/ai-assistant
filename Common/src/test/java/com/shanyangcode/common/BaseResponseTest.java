package com.shanyangcode.common;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shanyangcode.small_common.BaseResponse;
import com.shanyangcode.common.model.dto.validation.UserStatusResponse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BaseResponseTest {
    @Test void decodesInternalUserValidationResponseForFeign() throws Exception {
        var result = new ObjectMapper().readValue("{\"code\":200,\"data\":{\"userId\":880000000000000001,\"state\":0},\"message\":\"ok\"}", new TypeReference<BaseResponse<UserStatusResponse>>() {});
        assertEquals(200, result.getCode());
        assertEquals(880000000000000001L, result.getData().getUserId());
        assertEquals(0, result.getData().getState());
    }
}
