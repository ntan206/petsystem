package util;

import java.time.LocalDate;
import java.time.Period;


public final class Validator {

    private Validator() {
    }

    public static String required(String v, String ten) {
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException(ten + " không được để trống");
        }
        return v.trim();
    }

    public static String phone(String v, String ten) {
        String s = required(v, ten);
        if (!s.matches("0\\d{9}")) {
            throw new IllegalArgumentException(ten + " phải gồm 10 chữ số và bắt đầu bằng 0");
        }
        return s;
    }

    public static String email(String v, String ten) {
        String s = required(v, ten);
        if (!s.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException(ten + " không hợp lệ");
        }
        return s;
    }

    public static void positive(double v, String ten) {
        if (!(v > 0)) {
            throw new IllegalArgumentException(ten + " phải lớn hơn 0");
        }
    }

    public static void nonNegative(double v, String ten) {
        if (v < 0 || Double.isNaN(v)) {
            throw new IllegalArgumentException(ten + " không được âm");
        }
    }

    public static void notFuture(LocalDate d, String ten) {
        if (d == null) {
            throw new IllegalArgumentException(ten + " không được để trống");
        }
        if (d.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(ten + " không được ở tương lai");
        }
    }

    public static void adult(LocalDate ngaySinh) {
        if (ngaySinh == null) {
            throw new IllegalArgumentException("Ngày sinh không được để trống");
        }
        if (Period.between(ngaySinh, LocalDate.now()).getYears() < 18) {
            throw new IllegalArgumentException("Nhân viên phải đủ 18 tuổi");
        }
    }
}
