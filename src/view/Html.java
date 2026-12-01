package view;

import javax.servlet.http.HttpServletRequest;
import model.bean.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.*;

public final class Html {
    private Html() { }
    public static String e(Object value) {
        if(value==null) return "";
        return value.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");
    }
    public static String url(HttpServletRequest r,String action,String... pairs) {
        StringBuilder b=new StringBuilder(r.getContextPath()+"/app?action="+encode(action));
        for(int i=0;i<pairs.length;i+=2) b.append("&").append(encode(pairs[i])).append("=").append(encode(pairs[i+1])); return b.toString();
    }
    private static String encode(String v) { return URLEncoder.encode(v,StandardCharsets.UTF_8); }
    public static String csrf(HttpServletRequest r) { return "<input type=\"hidden\" name=\"csrf\" value=\""+e(r.getSession().getAttribute("csrf"))+"\">"; }
    public static String hidden(String name,Object value) { return "<input type=\"hidden\" name=\""+e(name)+"\" value=\""+e(value)+"\">"; }
    public static String val(HttpServletRequest r,String name,Object fallback) { String v=r.getParameter(name); return e(v==null?fallback:v); }
    public static String sel(Object a,Object b) { return Objects.equals(a,b)?" selected":""; }
    public static String money(Object amount) { return amount==null?"—":NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(amount)+" đ"; }
    public static String days(String value) {
        if(value==null) return "—";
        List<String> names=new ArrayList<>(); for(String d:value.split(",")) names.add("8".equals(d)?"Chủ nhật":"Thứ "+d); return String.join(", ",names);
    }
    public static String status(String v) {
        if(v==null) return "";
        switch(v) {
            case "PENDING": return "Chờ kiểm tra";
            case "NEEDS_INFO": return "Cần bổ sung";
            case "WAITING_ADMIN": return "Chờ quản trị viên";
            case "WAITING_CONFIRMATION": return "Chờ xác nhận";
            case "APPROVED": return "Đã duyệt";
            case "CANCELLED": return "Đã hủy";
            default: return v;
        }
    }
    public static String proposalStatus(String v) { return "APPROVED".equals(v)?"Đã chấp thuận":"REJECTED".equals(v)?"Đã từ chối":"Đang chờ xét duyệt"; }
    public static String date(String v) { if(v==null) return "—"; return v.length()>=10?v.substring(8,10)+"/"+v.substring(5,7)+"/"+v.substring(0,4)+(v.length()>10?" "+v.substring(11,16):""):v; }
    public static String dayChecks(String name,String available,String checked) {
        Set<String> chosen=new HashSet<>(Arrays.asList((checked==null?"":checked).split(",")));
        StringBuilder b=new StringBuilder("<div class=\"day-options\">");
        for(String d:available.split(",")) b.append("<label><input type=\"checkbox\" name=\"").append(e(name)).append("\" value=\"").append(e(d)).append("\"").append(chosen.contains(d)?" checked":"").append("> ").append(days(d)).append("</label>");
        return b.append("</div>").toString();
    }
}
