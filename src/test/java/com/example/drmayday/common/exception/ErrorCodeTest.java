package com.example.drmayday.common.exception;

import com.example.drmayday.common.dto.BaseResponse;
import com.example.drmayday.common.dto.ErrorDetail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErrorCodeTest {

    private static final Map<String, String> EXPECTED_STANDARD_CODES = Map.ofEntries(
            Map.entry("1000", "OK"),
            Map.entry("9992", "Object is not existed"),
            Map.entry("9993", "Code verify is incorrect"),
            Map.entry("9994", "No Data or end of list data"),
            Map.entry("9995", "User is not validated"),
            Map.entry("9996", "User existed."),
            Map.entry("9997", "Method is invalid"),
            Map.entry("9998", "Token is invalid."),
            Map.entry("9999", "Exception error."),
            Map.entry("1001", "Can not connect to DB."),
            Map.entry("1002", "Parameter is not enough"),
            Map.entry("1003", "Parameter type is invalid."),
            Map.entry("1004", "Parameter value is invalid."),
            Map.entry("1005", "Unknown error."),
            Map.entry("1006", "File size is too big."),
            Map.entry("1007", "Upload File Failed!."),
            Map.entry("1008", "Maximum number of images."),
            Map.entry("1009", "Not access."),
            Map.entry("1010", "Action has been done previously by this user.")
    );

    @Nested
    @DisplayName("StandardResponseCode & ErrorCode Mapping")
    class StandardCodeMappingTests {

        @Test
        @DisplayName("[Happy Path] StandardResponseCode chứa đúng 19 mã lỗi và thông điệp chuẩn")
        void standardResponseCode_containsExact19Codes() {
            assertEquals(19, StandardResponseCode.values().length);
            for (StandardResponseCode code : StandardResponseCode.values()) {
                assertTrue(EXPECTED_STANDARD_CODES.containsKey(code.getCode()),
                        "Unexpected code: " + code.getCode());
                assertEquals(EXPECTED_STANDARD_CODES.get(code.getCode()), code.getMessage());
            }
        }

        @Test
        @DisplayName("[Happy Path] Mọi ErrorCode đều ánh xạ về 1 trong 19 mã chuẩn và có HttpStatus + chi tiết hợp lệ")
        void everyErrorCode_mapsToValidStandardCodeAndDetail() {
            for (ErrorCode errorCode : ErrorCode.values()) {
                assertNotNull(errorCode.getStandardCode());
                assertTrue(EXPECTED_STANDARD_CODES.containsKey(errorCode.getCode()),
                        errorCode.name() + " mapped to unknown code " + errorCode.getCode());
                assertEquals(EXPECTED_STANDARD_CODES.get(errorCode.getCode()), errorCode.getStandardMessage());
                assertNotNull(errorCode.getMessage());
                assertFalse(errorCode.getMessage().isBlank());
                assertNotNull(errorCode.getHttpStatus());
            }
        }
    }

    @Nested
    @DisplayName("BaseResponse Factory Methods")
    class BaseResponseFactoryTests {

        @Test
        @DisplayName("[Happy Path] BaseResponse.created trả mã 1000 thay vì 1001 để dành 1001 cho lỗi kết nối DB")
        void baseResponseCreated_returnsCode1000() {
            BaseResponse<String> response = BaseResponse.created("payload");
            assertEquals("1000", response.getCode());
            assertEquals("Tạo thành công", response.getMessage());
            assertEquals("payload", response.getData());

            BaseResponse<String> customMsgResponse = BaseResponse.created("Tạo mới OK", "payload");
            assertEquals("1000", customMsgResponse.getCode());
            assertEquals("Tạo mới OK", customMsgResponse.getMessage());
            assertEquals("payload", customMsgResponse.getData());
        }

        @Test
        @DisplayName("[Happy Path] BaseResponse.error đưa mã chuẩn ra ngoài và lưu error_key + detail vào data")
        void baseResponseError_putsDomainKeyAndDetailInsideData() {
            BaseResponse<ErrorDetail> response = BaseResponse.error(
                    ErrorCode.MEDICAL_RECORD_NOT_FOUND,
                    "Không tìm thấy hồ sơ #99"
            );

            assertEquals("9992", response.getCode());
            assertEquals("Object is not existed", response.getMessage());
            assertNotNull(response.getData());
            assertEquals("MEDICAL_RECORD_NOT_FOUND", response.getData().errorKey());
            assertEquals("Không tìm thấy hồ sơ #99", response.getData().detail());
        }

        @Test
        @DisplayName("[Happy Path] BaseResponse.paged trả về 9994 khi trang > 1 hết dữ liệu và giữ 1000 ở trang 1")
        void baseResponsePaged_returnsNoDataOnlyPastFirstPageWhenEmpty() {
            BaseResponse<String> emptyPage1 = BaseResponse.paged("empty-page-1", 1, true);
            assertEquals("1000", emptyPage1.getCode());
            assertEquals("Thành công", emptyPage1.getMessage());

            BaseResponse<String> nonEmptyPage2 = BaseResponse.paged("items-page-2", 2, false);
            assertEquals("1000", nonEmptyPage2.getCode());

            BaseResponse<String> emptyPage2 = BaseResponse.paged("empty-page-2", 2, true);
            assertEquals("9994", emptyPage2.getCode());
            assertEquals("No Data or end of list data", emptyPage2.getMessage());
            assertEquals("empty-page-2", emptyPage2.getData());
        }
    }
}
