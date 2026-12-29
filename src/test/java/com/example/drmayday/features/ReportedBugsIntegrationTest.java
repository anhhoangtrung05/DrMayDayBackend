package com.example.drmayday.features;

import com.example.drmayday.entity.Medication;
import com.example.drmayday.features.security.JwtTokenProvider;
import com.example.drmayday.repository.MedicationRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Bugs found by the mobile testers that only show up with the real security chain and database. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReportedBugsIntegrationTest {

    private static final String CHANGE_PASSWORD_BODY =
            "{\"current_password\":\"x\",\"new_password\":\"Abc@12345\",\"confirm_password\":\"Abc@12345\"}";

    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private JwtTokenProvider jwtTokenProvider;
    @Autowired private MedicationRepository medicationRepository;
    @Autowired private EntityManager entityManager;

    private String admin;
    private long patientId;
    private long patientAccountId;
    private String patientPhone;
    private String patient;
    private long recordId;

    @BeforeEach
    void setUp() {
        long adminId = givenPerson(newPhone());
        admin = tokenFor(adminId, givenAccount(adminId), "quan_tri");
        patientPhone = newPhone();
        patientId = givenPerson(patientPhone);
        jdbc.update("INSERT INTO benhnhan (ma_benh_nhan) VALUES (?)", patientId);
        patientAccountId = givenAccount(patientId);
        patient = tokenFor(patientId, patientAccountId, "benh_nhan");
        recordId = insert("INSERT INTO hosobenhan (ma_benh_nhan, loai_benh_an, trang_thai) "
                + "VALUES (?, 'MAN', 'draft') RETURNING ma_ho_so", patientId);
        jdbc.update("INSERT INTO benhanmaydayman (ma_ho_so) VALUES (?)", recordId);
    }

    @Test
    @DisplayName("[Unhappy Path] URL không tồn tại trả 404 thay vì 500")
    void unknownUrl_returnsNotFound() throws Exception {
        send(get("/api/v1/clinics"), admin).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("1004"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"prescribed_from=2026-01-01&prescribed_to=2026-12-31", "prescribed_from=2026-01-01",
            "prescribed_to=2026-12-31"})
    @DisplayName("[Happy Path] Lọc đơn thuốc theo ngày kê")
    void prescriptions_dateFilter_filters(String query) throws Exception {
        long doctorId = givenPerson(newPhone());
        jdbc.update("INSERT INTO nhanvien (ma_nhan_vien, ma_chi_nhanh) VALUES (?, ?)", doctorId,
                insert("INSERT INTO chinhanh (ten_chi_nhanh, dia_chi) VALUES (?, 'Hà Nội') RETURNING ma_chi_nhanh",
                        "Bug " + suffix()));
        long examId = insert("INSERT INTO phienkham (ma_ho_so, ma_bac_si, loai_benh_an, ngay_kham, lan_kham_thu) "
                + "VALUES (?, ?, 'MAN', CURRENT_DATE, 1) RETURNING ma_phien_kham", recordId, doctorId);
        jdbc.update("INSERT INTO phienkhamman (ma_phien_kham) VALUES (?)", examId);
        for (String day : new String[]{"2025-06-01", "2026-06-01", "2027-06-01"}) {
            jdbc.update("INSERT INTO donthuoc (ma_ho_so, ma_phien_kham, ngay_ke_don) VALUES (?, ?, ?::date)",
                    recordId, examId, day);
        }
        int expected = query.contains("&") ? 1 : 2;
        String body = send(get("/api/v1/prescriptions?record_id=" + recordId + "&" + query), admin)
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertEquals(expected, body.split("\"prescription_id\"", -1).length - 1, body);
    }

    @ParameterizedTest
    @ValueSource(strings = {"from_date=2026-01-01&to_date=2026-01-31", "from_date=2026-01-01", "to_date=2026-01-31"})
    @DisplayName("[Happy Path] Lọc điểm UAS7 theo ngày")
    void uas7Scores_dateFilter_filters(String query) throws Exception {
        for (String day : new String[]{"2025-12-15", "2026-01-15", "2026-02-15"}) {
            jdbc.update("INSERT INTO nhatkyuashangngay (ma_ho_so_man, ma_benh_nhan, ngay_cham_diem, diem_san_phu_hss, "
                    + "diem_ngua_iss) VALUES (?, ?, ?::date, 1, 1)", recordId, patientId, day);
        }
        send(get("/api/v1/uas7-scores/patient/" + patientId + "?" + query), patient)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(query.contains("&") ? 1 : 2)));
    }

    @Test
    @DisplayName("[Happy Path] Gán, thay, gán trùng rồi xoá hết quyền của vai trò")
    void rolePermissions_replaceAndClear_areSaved() throws Exception {
        long role = givenRole();
        long first = givenPermission();
        long second = givenPermission();
        String url = "/api/v1/roles/" + role + "/permissions";
        String[] bodies = {"[" + first + "]", "[" + first + "," + second + "," + second + "]", "[" + second + "]", "[]"};
        int[] counts = {1, 2, 1, 0};
        for (int i = 0; i < bodies.length; i++) {
            entityManager.clear(); // Each real request has its own persistence context.
            send(put(url), admin, "{\"permission_ids\":" + bodies[i] + "}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.permission_ids", hasSize(counts[i])))
                    .andExpect(jsonPath("$.data.assigned_at").isNotEmpty());
            assertEquals(counts[i], jdbc.queryForObject(
                    "SELECT count(*) FROM vaitroquyenhan WHERE ma_vai_tro = ?", Integer.class, role));
        }
        send(get(url), admin).andExpect(status().isOk());
        send(get(url), patient).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("1003"));
    }

    @Test
    @DisplayName("[Unhappy Path] Đổi mật khẩu thiếu token hoặc token sai trả 401")
    void changePassword_withoutValidToken_returnsUnauthorized() throws Exception {
        send(put("/api/v1/auth/change-password"), null, CHANGE_PASSWORD_BODY)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("1002"));
        send(put("/api/v1/auth/change-password"), "Bearer abc.def.ghi", CHANGE_PASSWORD_BODY)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("1002"));
        // Wrong current password: the request got past authentication.
        send(put("/api/v1/auth/change-password"), patient, CHANGE_PASSWORD_BODY)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("1007"));
    }

    @Test
    @DisplayName("[Unhappy Path] Đặt lại mật khẩu: xác nhận không khớp trả 400 dù mã sai")
    void resetPassword_mismatchedConfirmation_returnsBadRequest() throws Exception {
        send(post("/api/v1/auth/reset-password"), null, "{\"phone_number\":\"" + patientPhone
                + "\",\"reset_token\":\"000000\",\"new_password\":\"Abc@12345\",\"confirm_password\":\"Khac@12345\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("1001"));
    }

    @Test
    @DisplayName("[Unhappy Path] Bệnh nhân không xoá được tệp do bác sĩ tải lên")
    void deleteAttachment_patientOnStaffFile_isForbidden() throws Exception {
        long doctorId = givenPerson(newPhone());
        long staffFile = givenAttachment(givenAccount(doctorId));
        long ownFile = givenAttachment(patientAccountId);
        send(delete("/api/v1/attachments/" + staffFile), patient)
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("1003"));
        send(delete("/api/v1/attachments/" + ownFile), patient).andExpect(status().isOk());
    }

    @Test
    @DisplayName("[Unhappy Path] Hai tài khoản không được trùng số điện thoại; người thân không có tài khoản thì được")
    void phoneNumber_isUniqueAmongAccountsOnly() throws Exception {
        String otherPhone = newPhone();
        long other = givenPerson(otherPhone);
        givenAccount(other);
        String takeOther = "{\"phone_number\":\"" + otherPhone + "\"}";
        send(put("/api/v1/profile/person"), patient, takeOther)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("1005"));
        send(put("/api/v1/admin/persons/" + patientId), admin, takeOther)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("1005"));
        send(put("/api/v1/profile/person"), patient, "{\"phone_number\":\"" + patientPhone + "\"}")
                .andExpect(status().isOk());

        long relative = givenPerson(newPhone());
        send(put("/api/v1/admin/persons/" + relative), admin, takeOther).andExpect(status().isOk());
        send(post("/api/v1/admin/users"), admin, "{\"person_id\":" + relative + ",\"role_id\":" + givenRole()
                + ",\"username\":\"rel-" + suffix() + "\",\"password\":\"Abc@12345\"}")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("1005"));
    }

    @Test
    @DisplayName("[Unhappy Path] Admin tạo lại đúng một người bị từ chối; người thân chung số vẫn tạo được")
    void createPerson_samePersonTwice_isConflict() throws Exception {
        String phone = newPhone();
        createPerson(phone, "Nguyễn Thị Mẹ", "1990-01-02").andExpect(status().isCreated());
        createPerson(phone, " nguyễn thị mẹ ", "1990-01-02")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("1005"));
        createPerson(phone, "Nguyễn Thị Mẹ", null).andExpect(status().isConflict());

        createPerson(phone, "Nguyễn Văn Con", "2015-03-04").andExpect(status().isCreated());
        createPerson(phone, "Nguyễn Thị Mẹ", "2016-03-04").andExpect(status().isCreated());
        createPerson(newPhone(), "Nguyễn Thị Mẹ", "1990-01-02").andExpect(status().isCreated());
    }

    private ResultActions createPerson(String phone, String name, String birthDate) throws Exception {
        return send(post("/api/v1/admin/persons"), admin, "{\"full_name\":\"" + name + "\",\"phone_number\":\"" + phone
                + "\",\"date_of_birth\":" + (birthDate == null ? "null" : "\"" + birthDate + "\"") + "}");
    }

    @Test
    @DisplayName("[Unhappy Path] Tên vai trò trùng chỉ khác chữ hoa/thường bị từ chối")
    void roleName_differingOnlyInCase_isConflict() throws Exception {
        long role = givenRole();
        for (String name : new String[]{"bac_si", "BAC_SI", "Bac_Si"}) {
            send(put("/api/v1/roles/" + role), admin, "{\"role_name\":\"" + name + "\"}")
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("1005"));
            send(post("/api/v1/roles"), admin, "{\"role_name\":\"" + name + "\",\"display_name\":\"X\"}")
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("1005"));
        }
    }

    @Test
    @DisplayName("[Unhappy Path] Tạo hoặc đổi tên chi nhánh trùng bị từ chối")
    void branchName_duplicate_isConflict() throws Exception {
        String name = "Chi nhánh " + suffix();
        String body = "{\"branch_name\":\"" + name + "\",\"address\":\"Hà Nội\"}";
        send(post("/api/v1/branches"), admin, body).andExpect(status().isCreated());
        send(post("/api/v1/branches"), admin, body)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("1005"));
        long other = insert("INSERT INTO chinhanh (ten_chi_nhanh, dia_chi) VALUES (?, 'Hà Nội') "
                + "RETURNING ma_chi_nhanh", "Khác " + suffix());
        send(put("/api/v1/branches/" + other), admin, "{\"branch_name\":\"" + name.toUpperCase() + "\"}")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("1005"));
    }

    @Test
    @DisplayName("[Exception Path] Thuốc mới trùng mã bị DB từ chối, không ghi đè dòng đã có")
    void newMedicine_existingId_neverOverwrites() {
        String id = "BUG-" + suffix();
        jdbc.update("INSERT INTO thuoc (ma_thuoc, ten_thuoc) VALUES (?, 'Thuốc gốc')", id);
        OffsetDateTime now = OffsetDateTime.now();
        // What a second concurrent request does after its existsById check has already passed.
        Medication late = Medication.builder().medicationId(id).medicationName("Ghi đè").createdAt(now).updatedAt(now).build();
        assertThrows(DataIntegrityViolationException.class, () -> medicationRepository.saveAndFlush(late));
    }

    @Test
    @DisplayName("[Happy Path] Thuốc đã có vẫn cập nhật được")
    void updateMedicine_existingId_updates() throws Exception {
        String id = "BUG-" + suffix();
        send(post("/api/v1/medicines"), admin, "{\"medicine_id\":\"" + id + "\",\"medicine_name\":\"Cũ\"}")
                .andExpect(status().isCreated());
        send(put("/api/v1/medicines/" + id), admin, "{\"medicine_name\":\"Mới\"}").andExpect(status().isOk());
        assertEquals("Mới", jdbc.queryForObject("SELECT ten_thuoc FROM thuoc WHERE ma_thuoc = ?", String.class, id));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String token) throws Exception {
        return mockMvc.perform(token == null ? request : request.header("Authorization", token));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String token, String json) throws Exception {
        return send(request.contentType(MediaType.APPLICATION_JSON).content(json), token);
    }

    private long insert(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

    private static String suffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private static String newPhone() {
        return "09" + String.format("%08d", Math.floorMod(UUID.randomUUID().hashCode(), 100_000_000));
    }

    private long givenPerson(String phone) {
        return insert("INSERT INTO nguoi (ho_ten, so_dien_thoai) VALUES ('Bug Test', ?) RETURNING ma_nguoi", phone);
    }

    private long givenAccount(long personId) {
        return insert("INSERT INTO taikhoan (ma_nguoi, ma_vai_tro, ten_dang_nhap, mat_khau_ma_hoa) VALUES (?, "
                + "(SELECT MIN(ma_vai_tro) FROM vaitro), ?, 'x') RETURNING ma_tai_khoan", personId, "bug-" + suffix());
    }

    private String tokenFor(long personId, long accountId, String role) {
        return "Bearer " + jwtTokenProvider.generateToken(accountId, personId, "bug", "0900000000", role);
    }

    private long givenRole() {
        return insert("INSERT INTO vaitro (ten_vai_tro, ten_hien_thi) VALUES (?, 'Bug Test') RETURNING ma_vai_tro",
                "bug_" + suffix());
    }

    private long givenPermission() {
        return insert("INSERT INTO quyenhan (ten_quyen_han, nhom_quyen) VALUES (?, 'BUG') RETURNING ma_quyen_han",
                "bug_" + suffix());
    }

    private long givenAttachment(long accountId) {
        return insert("INSERT INTO tepdinhkem (ma_ho_so, ma_tai_khoan, ten_tep_goc, duong_dan_luu_tru) "
                + "VALUES (?, ?, 'a.jpg', ?) RETURNING ma_tep_dinh_kem", recordId, accountId,
                "attachments/bug-test-" + UUID.randomUUID() + ".jpg");
    }
}
