package lk.jiat.slsmartfashion.validation;

public class Validator {
    public static final String EMAIL_VALIDATION = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$";
    public static final String PASSWORD_VALIDATION = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
    public static final String VERIFICATION_CODE_VALIDATION = "^\\d{6}$";
    public static final String IS_INTEGER = "^\\d+$";
    public static final String MOBILE_VALIDATION = "^(\\+94|0)[0-9]{9}$";
    public static final String POSTAL_CODE_VALIDATION = "^\\d{5}$";
}
