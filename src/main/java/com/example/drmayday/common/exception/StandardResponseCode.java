package com.example.drmayday.common.exception;

import lombok.Getter;

/**
 * Canonical 19 response codes defined in the course specification.
 */
@Getter
public enum StandardResponseCode {

    OK("1000", "OK"),
    OBJECT_NOT_EXISTED("9992", "Object is not existed"),
    CODE_VERIFY_INCORRECT("9993", "Code verify is incorrect"),
    NO_DATA_OR_END_OF_LIST("9994", "No Data or end of list data"),
    USER_NOT_VALIDATED("9995", "User is not validated"),
    USER_EXISTED("9996", "User existed."),
    METHOD_INVALID("9997", "Method is invalid"),
    TOKEN_INVALID("9998", "Token is invalid."),
    EXCEPTION_ERROR("9999", "Exception error."),
    CANNOT_CONNECT_TO_DB("1001", "Can not connect to DB."),
    PARAMETER_NOT_ENOUGH("1002", "Parameter is not enough"),
    PARAMETER_TYPE_INVALID("1003", "Parameter type is invalid."),
    PARAMETER_VALUE_INVALID("1004", "Parameter value is invalid."),
    UNKNOWN_ERROR("1005", "Unknown error."),
    FILE_SIZE_TOO_BIG("1006", "File size is too big."),
    UPLOAD_FILE_FAILED("1007", "Upload File Failed!."),
    MAXIMUM_NUMBER_OF_IMAGES("1008", "Maximum number of images."),
    NOT_ACCESS("1009", "Not access."),
    ACTION_DONE_PREVIOUSLY("1010", "Action has been done previously by this user.");

    private final String code;
    private final String message;

    StandardResponseCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
