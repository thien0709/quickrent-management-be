package com.bxt.quickrent_management_be.common.utils;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnumUtilsTest {

    @Test
    void parseOrThrow_shouldParseCaseInsensitiveAndTrimmedValue() {
        TransportStatus result = EnumUtils.parseOrThrow(TransportStatus.class, "  in_progress ", ErrorCode.INVALID_REQUEST);
        assertThat(result).isEqualTo(TransportStatus.IN_PROGRESS);
    }

    @Test
    void parseOrThrow_shouldThrowBusinessException_whenValueIsNullOrBlank() {
        assertThatThrownBy(() -> EnumUtils.parseOrThrow(TransportStatus.class, null, ErrorCode.INVALID_REQUEST))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);

        assertThatThrownBy(() -> EnumUtils.parseOrThrow(TransportStatus.class, "   ", ErrorCode.INVALID_REQUEST))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void parseOrThrow_shouldThrowBusinessException_whenValueIsInvalid() {
        assertThatThrownBy(() -> EnumUtils.parseOrThrow(TransportStatus.class, "UNKNOWN_STATE", ErrorCode.INVALID_REQUEST))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("UNKNOWN_STATE")
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }
}
