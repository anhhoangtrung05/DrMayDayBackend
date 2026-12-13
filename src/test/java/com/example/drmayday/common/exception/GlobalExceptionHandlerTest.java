package com.example.drmayday.common.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EchoController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @RestController
    static class EchoController {
        @PostMapping("/echo")
        String echo(@RequestBody Body body) {
            return "ok";
        }

        @GetMapping("/db-fail")
        String dbFail() {
            throw new DataAccessResourceFailureException("Simulated connection refused");
        }

        @GetMapping("/sql-fail")
        String sqlFail() {
            throw new BadSqlGrammarException("query", "SELECT * FROM missing_table",
                    new java.sql.SQLException("relation does not exist", "42P01"));
        }

        @GetMapping("/unknown-fail")
        String unknownFail() {
            throw new IllegalStateException("Unexpected runtime state");
        }

        @GetMapping("/internal-fail")
        String internalFail() {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    static class Body {
        @JsonProperty("chi_so")
        public BigDecimal chiSo;
        @JsonProperty("items")
        public List<Item> items;
    }

    static class Item {
        @JsonProperty("so_luong")
        public Integer soLuong;
    }

    @Nested
    @DisplayName("handleHttpMessageNotReadableException")
    class UnreadableBody {

        @Test
        @DisplayName("[Unhappy Path] Field sai kiểu trả về 1003 và chi tiết tên field trong data")
        void topLevelFieldWrongType() throws Exception {
            mockMvc.perform(post("/echo").contentType(MediaType.APPLICATION_JSON).content("{\"chi_so\": \"cao\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("1003"))
                    .andExpect(jsonPath("$.message").value("Parameter type is invalid."))
                    .andExpect(jsonPath("$.data.error_key").value("INVALID_PARAMETER_TYPE"))
                    .andExpect(jsonPath("$.data.detail").value("Giá trị của trường chi_so không đúng kiểu dữ liệu"));
        }

        @Test
        @DisplayName("[Unhappy Path] Field lồng trong danh sách sai kiểu trả về đường dẫn đầy đủ trong data.detail")
        void nestedFieldWrongType() throws Exception {
            mockMvc.perform(post("/echo").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"items\": [{\"so_luong\": 1}, {\"so_luong\": \"hai\"}]}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("1003"))
                    .andExpect(jsonPath("$.message").value("Parameter type is invalid."))
                    .andExpect(jsonPath("$.data.error_key").value("INVALID_PARAMETER_TYPE"))
                    .andExpect(jsonPath("$.data.detail").value("Giá trị của trường items[1].so_luong không đúng kiểu dữ liệu"));
        }

        @Test
        @DisplayName("[Unhappy Path] JSON sai cú pháp trả về 1004 và chi tiết JSON không hợp lệ")
        void malformedJson() throws Exception {
            mockMvc.perform(post("/echo").contentType(MediaType.APPLICATION_JSON).content("{\"chi_so\": "))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("1004"))
                    .andExpect(jsonPath("$.message").value("Parameter value is invalid."))
                    .andExpect(jsonPath("$.data.error_key").value("INVALID_PARAMETER_VALUE"))
                    .andExpect(jsonPath("$.data.detail").value("Nội dung request body không phải JSON hợp lệ"));
        }

        @Test
        @DisplayName("[Unhappy Path] Thiếu request body trả về 1004 và chi tiết thiếu body")
        void missingBody() throws Exception {
            mockMvc.perform(post("/echo").contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("1004"))
                    .andExpect(jsonPath("$.message").value("Parameter value is invalid."))
                    .andExpect(jsonPath("$.data.error_key").value("INVALID_PARAMETER_VALUE"))
                    .andExpect(jsonPath("$.data.detail").value("Thiếu hoặc không đọc được nội dung request body"));
        }
    }

    @Nested
    @DisplayName("handleMethodAndDatabaseExceptions")
    class MethodAndDatabaseExceptions {

        @Test
        @DisplayName("[Unhappy Path] Sai phương thức HTTP trả về 9997 Method is invalid")
        void methodNotSupported() throws Exception {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/echo"))
                    .andExpect(status().isMethodNotAllowed())
                    .andExpect(jsonPath("$.code").value("9997"))
                    .andExpect(jsonPath("$.message").value("Method is invalid"))
                    .andExpect(jsonPath("$.data.error_key").value("METHOD_INVALID"));
        }

        @Test
        @DisplayName("[Exception Path] Lỗi mất kết nối CSDL trả về 1001 Can not connect to DB.")
        void databaseConnectionFailure() throws Exception {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/db-fail"))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.code").value("1001"))
                    .andExpect(jsonPath("$.message").value("Can not connect to DB."))
                    .andExpect(jsonPath("$.data.error_key").value("CANNOT_CONNECT_TO_DB"));
        }

        @Test
        @DisplayName("[Exception Path] Lỗi SQL bất ngờ fallback về 1005 Unknown error.")
        void unexpectedSqlFailure() throws Exception {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/sql-fail"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.code").value("1005"))
                    .andExpect(jsonPath("$.message").value("Unknown error."))
                    .andExpect(jsonPath("$.data.error_key").value("UNKNOWN_ERROR"))
                    .andExpect(jsonPath("$.data.detail").value(
                            matchesPattern("^Lỗi xử lý dữ liệu không xác định \\(Mã tra cứu: [0-9a-f]{8}\\)$")));
        }

        @Test
        @DisplayName("[Exception Path] Ngoại lệ chưa xử lý fallback về 1005 Unknown error.")
        void unhandledRuntimeFailure() throws Exception {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/unknown-fail"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.code").value("1005"))
                    .andExpect(jsonPath("$.message").value("Unknown error."))
                    .andExpect(jsonPath("$.data.error_key").value("UNKNOWN_ERROR"))
                    .andExpect(jsonPath("$.data.detail").value(
                            matchesPattern("^Lỗi không xác định \\(Mã tra cứu: [0-9a-f]{8}\\)$")));
        }

        @Test
        @DisplayName("[Exception Path] AppException INTERNAL_SERVER_ERROR giữ nguyên 9999 Exception error.")
        void explicitInternalError() throws Exception {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/internal-fail"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.code").value("9999"))
                    .andExpect(jsonPath("$.message").value("Exception error."))
                    .andExpect(jsonPath("$.data.error_key").value("INTERNAL_SERVER_ERROR"));
        }
    }
}
