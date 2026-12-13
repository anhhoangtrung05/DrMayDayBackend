package com.example.drmayday.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Standardized domain error keys mapped to the 19 canonical {@link StandardResponseCode} values.
 */
@Getter
public enum ErrorCode {

    // 1000 - Success
    OK(StandardResponseCode.OK, "Thành công", HttpStatus.OK),
    CREATED(StandardResponseCode.OK, "Tạo thành công", HttpStatus.CREATED),

    // Parameter errors (1002, 1003, 1004)
    MISSING_REQUIRED_PARAMETER(StandardResponseCode.PARAMETER_NOT_ENOUGH, "Thiếu tham số bắt buộc", HttpStatus.BAD_REQUEST),
    INVALID_PARAMETER_TYPE(StandardResponseCode.PARAMETER_TYPE_INVALID, "Kiểu tham số không hợp lệ", HttpStatus.BAD_REQUEST),
    INVALID_PARAMETER_VALUE(StandardResponseCode.PARAMETER_VALUE_INVALID, "Giá trị tham số không hợp lệ", HttpStatus.BAD_REQUEST),
    INVALID_PHONE_NUMBER_FORMAT(StandardResponseCode.PARAMETER_VALUE_INVALID, "Định dạng số điện thoại không hợp lệ", HttpStatus.BAD_REQUEST),
    BAD_REQUEST(StandardResponseCode.PARAMETER_VALUE_INVALID, "Yêu cầu không hợp lệ", HttpStatus.BAD_REQUEST),
    RESOURCE_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy tài nguyên", HttpStatus.NOT_FOUND),
    RESOURCE_CONFLICT(StandardResponseCode.USER_EXISTED, "Resource conflict", HttpStatus.CONFLICT),

    // Facility business errors (branches and clinics)
    BRANCH_HAS_DEPENDENCIES(StandardResponseCode.USER_EXISTED, "Chi nhánh vẫn còn phòng khám hoặc nhân viên", HttpStatus.CONFLICT),
    CLINIC_NAME_ALREADY_EXISTS(StandardResponseCode.USER_EXISTED, "Tên phòng khám đã tồn tại trong chi nhánh này", HttpStatus.CONFLICT),
    CLINIC_HAS_EXAM_SESSIONS(StandardResponseCode.USER_EXISTED, "Phòng khám đang có phiên khám", HttpStatus.CONFLICT),

    // Account, profile, topology resource, and authorization errors
    TOKEN_INVALID(StandardResponseCode.TOKEN_INVALID, "Token không hợp lệ", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED(StandardResponseCode.TOKEN_INVALID, "Token đã hết hạn", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID(StandardResponseCode.TOKEN_INVALID, "Refresh token không hợp lệ hoặc đã hết hạn", HttpStatus.UNAUTHORIZED),
    USER_NOT_AUTHENTICATED(StandardResponseCode.TOKEN_INVALID, "Người dùng chưa được xác thực", HttpStatus.UNAUTHORIZED),
    CODE_VERIFY_INCORRECT(StandardResponseCode.CODE_VERIFY_INCORRECT, "Mã xác thực không đúng", HttpStatus.BAD_REQUEST),
    NO_DATA_OR_END_OF_LIST(StandardResponseCode.NO_DATA_OR_END_OF_LIST, "Không có dữ liệu hoặc đã hết danh sách", HttpStatus.NOT_FOUND),
    USER_PHONE_ALREADY_EXISTS(StandardResponseCode.USER_EXISTED, "Số điện thoại người dùng đã tồn tại", HttpStatus.CONFLICT),
    USERNAME_ALREADY_EXISTS(StandardResponseCode.USER_EXISTED, "Tên đăng nhập đã tồn tại", HttpStatus.CONFLICT),
    PATIENT_ROLE_NOT_CONFIGURED(StandardResponseCode.EXCEPTION_ERROR, "Hệ thống chưa cấu hình vai trò bệnh nhân", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_ACCOUNT_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy tài khoản người dùng", HttpStatus.NOT_FOUND),
    PASSWORD_INCORRECT(StandardResponseCode.USER_NOT_VALIDATED, "Mật khẩu không chính xác", HttpStatus.UNAUTHORIZED),
    PATIENT_PROFILE_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy hồ sơ bệnh nhân", HttpStatus.NOT_FOUND),
    EMPLOYEE_PROFILE_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy hồ sơ nhân viên", HttpStatus.NOT_FOUND),
    PERSON_ALREADY_HAS_USER_ACCOUNT(StandardResponseCode.USER_EXISTED, "Người đã có tài khoản", HttpStatus.CONFLICT),
    PERSON_ALREADY_REGISTERED_AS_PATIENT(StandardResponseCode.USER_EXISTED, "Người đã có hồ sơ bệnh nhân", HttpStatus.CONFLICT),
    PERSON_ALREADY_REGISTERED_AS_EMPLOYEE(StandardResponseCode.USER_EXISTED, "Người đã có hồ sơ nhân viên", HttpStatus.CONFLICT),
    PERSON_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy người", HttpStatus.NOT_FOUND),
    PATIENT_HIS_CODE_ALREADY_EXISTS(StandardResponseCode.USER_EXISTED, "Mã HIS bệnh nhân đã tồn tại", HttpStatus.CONFLICT),
    ROLE_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy vai trò", HttpStatus.NOT_FOUND),
    PERMISSION_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy quyền hạn", HttpStatus.NOT_FOUND),
    CLINIC_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy phòng khám", HttpStatus.NOT_FOUND),
    BRANCH_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy chi nhánh", HttpStatus.NOT_FOUND),
    PASSWORD_RESET_TOKEN_INVALID(StandardResponseCode.CODE_VERIFY_INCORRECT, "Mã khôi phục mật khẩu không hợp lệ hoặc đã hết hạn", HttpStatus.UNAUTHORIZED),
    PASSWORD_RESET_RATE_LIMIT_EXCEEDED(StandardResponseCode.ACTION_DONE_PREVIOUSLY, "Quá nhiều yêu cầu khôi phục mật khẩu", HttpStatus.TOO_MANY_REQUESTS),
    ADMIN_ROLE_REQUIRED(StandardResponseCode.NOT_ACCESS, "Yêu cầu quyền quản trị viên", HttpStatus.FORBIDDEN),
    DOCTOR_ROLE_REQUIRED(StandardResponseCode.NOT_ACCESS, "Yêu cầu quyền bác sĩ", HttpStatus.FORBIDDEN),
    DOCTOR_NOT_ASSIGNED(StandardResponseCode.NOT_ACCESS, "Bác sĩ chưa được phân công vào hồ sơ", HttpStatus.BAD_REQUEST),
    CANNOT_ACCESS_ANOTHER_USER_DATA(StandardResponseCode.NOT_ACCESS, "Không thể truy cập dữ liệu của người dùng khác", HttpStatus.FORBIDDEN),
    ROLE_ALREADY_EXISTS(StandardResponseCode.USER_EXISTED, "Tên vai trò đã tồn tại", HttpStatus.CONFLICT),
    PERMISSION_ALREADY_EXISTS(StandardResponseCode.USER_EXISTED, "Tên quyền hạn đã tồn tại", HttpStatus.CONFLICT),
    ROLE_IN_USE(StandardResponseCode.USER_EXISTED, "Vai trò đang được sử dụng bởi tài khoản", HttpStatus.CONFLICT),

    // Medical record and form builder errors
    MEDICAL_RECORD_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy hồ sơ bệnh án", HttpStatus.NOT_FOUND),
    ACTIVE_MEDICAL_RECORD_REQUIRED(StandardResponseCode.NO_DATA_OR_END_OF_LIST, "Yêu cầu hồ sơ bệnh án đang hoạt động", HttpStatus.BAD_REQUEST),
    MEDICAL_RECORD_ALREADY_COMPLETED(StandardResponseCode.ACTION_DONE_PREVIOUSLY, "Hồ sơ bệnh án đã hoàn tất", HttpStatus.BAD_REQUEST),
    PATIENT_ALREADY_HAS_ACTIVE_RECORD(StandardResponseCode.USER_EXISTED, "Bệnh nhân đã có hồ sơ bệnh án đang hoạt động", HttpStatus.CONFLICT),
    MEDICAL_RECORD_HAS_CHILD_DATA(StandardResponseCode.USER_EXISTED, "Hồ sơ bệnh án vẫn còn dữ liệu con", HttpStatus.CONFLICT),
    RECORD_TYPE_MISMATCH(StandardResponseCode.PARAMETER_VALUE_INVALID, "Loại bệnh án không khớp", HttpStatus.BAD_REQUEST),
    DUPLICATE_EXAM_SEQUENCE(StandardResponseCode.USER_EXISTED, "Số thứ tự phiên khám đã tồn tại trong hồ sơ", HttpStatus.CONFLICT),
    TEMPLATE_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy biểu mẫu", HttpStatus.NOT_FOUND),

    // UAS7 score errors
    UAS7_RECORD_ALREADY_EXISTS_TODAY(StandardResponseCode.ACTION_DONE_PREVIOUSLY, "Đã tồn tại bản ghi điểm UAS7 trong ngày hôm nay", HttpStatus.CONFLICT),
    UAS7_SCORE_OUT_OF_RANGE(StandardResponseCode.PARAMETER_VALUE_INVALID, "Điểm ISS7 hoặc HSS7 nằm ngoài khoảng cho phép (0-3)", HttpStatus.BAD_REQUEST),
    UAS7_NO_ACTIVE_RECORD(StandardResponseCode.PARAMETER_VALUE_INVALID, "Bệnh nhân không có hồ sơ bệnh án đang hoạt động để ghi điểm UAS7", HttpStatus.BAD_REQUEST),
    UAS7_CYCLE_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy chu kỳ theo dõi UAS7", HttpStatus.NOT_FOUND),
    UAS7_OVERLAPPING_CYCLE(StandardResponseCode.USER_EXISTED, "Đã tồn tại chu kỳ theo dõi UAS7 đang hoạt động bị trùng thời gian", HttpStatus.CONFLICT),
    UAS7_INVALID_CYCLE_STATUS_TRANSITION(StandardResponseCode.PARAMETER_VALUE_INVALID, "Chuyển đổi trạng thái chu kỳ UAS7 không hợp lệ", HttpStatus.BAD_REQUEST),
    EXAM_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy phiên khám", HttpStatus.NOT_FOUND),

    // Media & attachment errors
    IMAGE_FILE_REQUIRED(StandardResponseCode.PARAMETER_NOT_ENOUGH, "Tệp hình ảnh là bắt buộc", HttpStatus.BAD_REQUEST),
    FILE_SIZE_EXCEEDS_LIMIT(StandardResponseCode.FILE_SIZE_TOO_BIG, "Dung lượng tệp vượt quá giới hạn", HttpStatus.CONTENT_TOO_LARGE),
    ATTACHMENT_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy tệp đính kèm", HttpStatus.NOT_FOUND),
    ATTACHMENT_IN_USE(StandardResponseCode.USER_EXISTED, "Tệp đính kèm đang được sử dụng bởi ảnh tổn thương", HttpStatus.CONFLICT),
    UPLOAD_FILE_FAILED(StandardResponseCode.UPLOAD_FILE_FAILED, "Tải tệp lên thất bại", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_URL_SIGNATURE_INVALID(StandardResponseCode.NOT_ACCESS, "Đường dẫn tải tệp không hợp lệ hoặc đã hết hạn", HttpStatus.FORBIDDEN),
    MAXIMUM_NUMBER_OF_IMAGES(StandardResponseCode.MAXIMUM_NUMBER_OF_IMAGES, "Số lượng ảnh vượt quá giới hạn cho phép", HttpStatus.BAD_REQUEST),

    // Lesion tracking & detail errors
    LESION_EPISODE_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy đợt tổn thương da", HttpStatus.NOT_FOUND),
    LESION_LOCATION_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy vị trí tổn thương", HttpStatus.NOT_FOUND),
    LESION_PHOTO_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy ảnh tổn thương", HttpStatus.NOT_FOUND),
    LESION_NAME_CANNOT_BE_EMPTY(StandardResponseCode.PARAMETER_NOT_ENOUGH, "Tên đợt tổn thương không được để trống", HttpStatus.BAD_REQUEST),
    BODY_PART_CANNOT_BE_EMPTY(StandardResponseCode.PARAMETER_NOT_ENOUGH, "Vị trí cơ thể tổn thương không được để trống", HttpStatus.BAD_REQUEST),
    INVALID_MILESTONE_VALUE(StandardResponseCode.PARAMETER_VALUE_INVALID, "Mốc tiến triển không hợp lệ (Phải là start, peak, hoặc normal)", HttpStatus.BAD_REQUEST),
    SYMPTOM_SCORE_OUT_OF_RANGE(StandardResponseCode.PARAMETER_VALUE_INVALID, "Điểm số triệu chứng (ngứa, đau, rát) nằm ngoài khoảng 0-10", HttpStatus.BAD_REQUEST),
    PHOTO_NEEDS_EPISODE_OR_LOCATION(StandardResponseCode.PARAMETER_NOT_ENOUGH, "Ảnh phải gắn với đợt hoặc vị trí tổn thương", HttpStatus.BAD_REQUEST),
    EPISODE_HAS_CHILD_DATA(StandardResponseCode.USER_EXISTED, "Đợt tổn thương vẫn còn vị trí hoặc hình ảnh đính kèm", HttpStatus.CONFLICT),
    LESION_DETAIL_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy chi tiết tổn thương", HttpStatus.NOT_FOUND),

    // Prescription errors
    PRESCRIPTION_ITEMS_EMPTY(StandardResponseCode.PARAMETER_NOT_ENOUGH, "Đơn thuốc phải có ít nhất một thuốc", HttpStatus.BAD_REQUEST),
    PRESCRIPTION_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy đơn thuốc", HttpStatus.NOT_FOUND),
    PRESCRIPTION_ITEM_MEDICATION_CONFLICT(StandardResponseCode.PARAMETER_VALUE_INVALID, "Mỗi thuốc trong đơn phải có đúng một trong hai trường ma_thuoc hoặc ten_thuoc_bo_sung", HttpStatus.BAD_REQUEST),
    MEDICATION_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Mã thuốc không tồn tại trong danh mục thuốc", HttpStatus.NOT_FOUND),

    // Lab result errors
    LAB_RESULT_FIELD_TYPE_MISMATCH(StandardResponseCode.PARAMETER_VALUE_INVALID, "Trường kết quả cận lâm sàng không khớp loại phiên khám", HttpStatus.BAD_REQUEST),
    LAB_RESULT_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy kết quả cận lâm sàng", HttpStatus.NOT_FOUND),
    ASST_REQUIRES_POSITIVE_SERUM_TEST(StandardResponseCode.PARAMETER_VALUE_INVALID, "Chỉ được nhập asst_duong_kinh_mm khi test_huyet_thanh_tu_than = Duong tinh", HttpStatus.BAD_REQUEST),

    // Stop-medication instruction errors
    STOP_PURPOSE_OTHER_DESCRIPTION_REQUIRED(StandardResponseCode.PARAMETER_NOT_ENOUGH, "Mục đích ngừng thuốc là Khac thì bắt buộc nhập muc_dich_khac_ghi_ro", HttpStatus.BAD_REQUEST),
    STOP_PURPOSE_INVALID(StandardResponseCode.PARAMETER_VALUE_INVALID, "Mục đích ngừng thuốc không hợp lệ, chỉ chấp nhận: Test huyet thanh tu than, Test kich thich, Khac", HttpStatus.BAD_REQUEST),

    // Provocation test types & CIndU stimulation tests
    TEST_TYPE_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy loại nghiệm pháp kích thích", HttpStatus.NOT_FOUND),
    TEST_TYPE_ALREADY_EXISTS(StandardResponseCode.USER_EXISTED, "Tên loại nghiệm pháp kích thích đã tồn tại", HttpStatus.CONFLICT),
    TEST_TYPE_IN_USE(StandardResponseCode.USER_EXISTED, "Loại nghiệm pháp đang được kết quả test tham chiếu", HttpStatus.CONFLICT),
    STIMULATION_TEST_RESULT_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy dòng kết quả test kích thích", HttpStatus.NOT_FOUND),

    // Triage & red-flag screening errors
    RED_ALERT_SCREENING_NOT_FOUND(StandardResponseCode.OBJECT_NOT_EXISTED, "Không tìm thấy lượt sàng lọc báo động đỏ", HttpStatus.NOT_FOUND),
    RED_ALERT_ALREADY_ATTACHED(StandardResponseCode.ACTION_DONE_PREVIOUSLY, "Lượt sàng lọc báo động đỏ đã được gắn cho bệnh nhân khác", HttpStatus.CONFLICT),
    RED_ALERT_NO_ANAPHYLAXIS_RISK(StandardResponseCode.PARAMETER_VALUE_INVALID, "Lượt sàng lọc không có nguy cơ phản vệ nên không thể ghi nhận gọi cấp cứu", HttpStatus.BAD_REQUEST),

    // General HTTP, database & system errors
    METHOD_INVALID(StandardResponseCode.METHOD_INVALID, "Phương thức HTTP không hợp lệ", HttpStatus.METHOD_NOT_ALLOWED),
    CANNOT_CONNECT_TO_DB(StandardResponseCode.CANNOT_CONNECT_TO_DB, "Không thể kết nối cơ sở dữ liệu", HttpStatus.SERVICE_UNAVAILABLE),
    UNKNOWN_ERROR(StandardResponseCode.UNKNOWN_ERROR, "Lỗi không xác định", HttpStatus.INTERNAL_SERVER_ERROR),
    INTERNAL_SERVER_ERROR(StandardResponseCode.EXCEPTION_ERROR, "Lỗi hệ thống nội bộ", HttpStatus.INTERNAL_SERVER_ERROR);

    private final StandardResponseCode standardCode;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(StandardResponseCode standardCode, String message, HttpStatus httpStatus) {
        this.standardCode = standardCode;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    /** Returns the canonical response code string from {@link StandardResponseCode}. */
    public String getCode() {
        return standardCode.getCode();
    }

    /** Returns the canonical English message defined by {@link StandardResponseCode}. */
    public String getStandardMessage() {
        return standardCode.getMessage();
    }
}
