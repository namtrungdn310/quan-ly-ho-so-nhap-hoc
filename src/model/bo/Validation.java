package model.bo;

import java.time.*;
import java.math.BigDecimal;
import java.util.*;

public final class Validation {
    private Validation() { }
    public static String text(String value,String label,int max,boolean required) {
        value=value==null?"":value.trim();
        if(required && value.isEmpty()) throw new IllegalArgumentException("Vui lòng nhập "+label+".");
        if(value.length()>max) throw new IllegalArgumentException(label+" tối đa "+max+" ký tự."); return value;
    }
    public static String email(String value) {
        value=text(value,"email",120,true);
        if(!value.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Email không hợp lệ."); return value;
    }
    public static String phone(String value) {
        value=text(value,"số điện thoại",20,true).replace(" ","");
        if(!value.matches("\\+?[0-9]{8,15}")) throw new IllegalArgumentException("Số điện thoại phải có 8–15 chữ số, có thể bắt đầu bằng +."); return value;
    }
    public static String birthday(String value) {
        try {
            LocalDate d=LocalDate.parse(value);
            if(d.isBefore(LocalDate.of(1900,1,1)) || !d.isBefore(LocalDate.now())) throw new Exception(); return d.toString();
        } catch(Exception e) { throw new IllegalArgumentException("Ngày sinh không hợp lệ."); }
    }
    public static String days(String value) {
        TreeSet<String> days=new TreeSet<>();
        if(value!=null) for(String d:value.split(",")) { if(!d.matches("[2-8]")) throw new IllegalArgumentException("Lịch học không hợp lệ."); days.add(d); }
        if(days.isEmpty()) throw new IllegalArgumentException("Chọn ít nhất một ngày học."); return String.join(",",days);
    }
    public static String subset(String value,String original) {
        String selected=days(value);
        if(!Arrays.asList(original.split(",")).containsAll(Arrays.asList(selected.split(",")))) throw new IllegalArgumentException("Ngày đề nghị phải nằm trong lịch học của khóa."); return selected;
    }
    public static BigDecimal fee(String value) {
        try { BigDecimal n=new BigDecimal(value); if(n.signum()<0 || n.compareTo(new BigDecimal("999999999"))>0 || n.stripTrailingZeros().scale()>0) throw new Exception(); return n; }
        catch(Exception e) { throw new IllegalArgumentException("Học phí phải là số nguyên từ 0 đến 999.999.999 đồng."); }
    }
    public static void require(boolean condition,String message) { if(!condition) throw new IllegalArgumentException(message); }
}
