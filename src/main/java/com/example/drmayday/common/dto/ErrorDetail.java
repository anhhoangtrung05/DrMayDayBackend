package com.example.drmayday.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Detailed domain error metadata placed inside BaseResponse.data when an API returns an error.
 */
public record ErrorDetail(
        @JsonProperty("error_key") String errorKey,
        @JsonProperty("detail") String detail
) {
}
