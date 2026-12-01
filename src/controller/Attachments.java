package controller;

import javax.servlet.http.Part;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import model.bean.Admission;

final class Attachments {
    static final long LIMIT=5*1024*1024;
    private static Path root() throws IOException {
        Path dir=Path.of(System.getProperty("admissions.uploadDir",System.getProperty("user.home")+"/QuanLyNhapHoc-data/uploads")).toAbsolutePath().normalize();
        Files.createDirectories(dir); return dir;
    }
    static void save(Part part,Admission a) throws IOException {
        if(part==null||part.getSize()==0) return;
        if(part.getSize()>LIMIT) throw new IllegalArgumentException("Tệp đính kèm tối đa 5 MB.");
        String submitted=part.getSubmittedFileName();
        String name=submitted==null?"":submitted.replace('\\','/'); name=name.substring(name.lastIndexOf('/')+1);
        if(name.length()>150||name.isBlank()) throw new IllegalArgumentException("Tên tệp không hợp lệ hoặc dài quá 150 ký tự.");
        String lower=name.toLowerCase(Locale.ROOT); byte[] magic;
        try(InputStream in=part.getInputStream()) { magic=in.readNBytes(8); }
        String type=null,ext=null;
        if(lower.endsWith(".pdf")&&magic.length>=5&&new String(magic,0,5,java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-")) { type="application/pdf"; ext=".pdf"; }
        else if((lower.endsWith(".jpg")||lower.endsWith(".jpeg"))&&magic.length>=3&&(magic[0]&255)==255&&(magic[1]&255)==216&&(magic[2]&255)==255) { type="image/jpeg"; ext=".jpg"; }
        else if(lower.endsWith(".png")&&Arrays.equals(magic,new byte[]{(byte)137,80,78,71,13,10,26,10})) { type="image/png"; ext=".png"; }
        if(type==null) throw new IllegalArgumentException("Chỉ nhận tệp PDF, JPG hoặc PNG đúng định dạng.");
        a.setAttachmentKey(UUID.randomUUID()+ext); a.setAttachmentName(name); a.setAttachmentType(type);
        try(InputStream in=part.getInputStream()) { Files.copy(in,root().resolve(a.getAttachmentKey())); }
    }
    static Path path(String key) throws IOException {
        if(key==null||!key.matches("[0-9a-f-]{36}\\.(pdf|jpg|png)")) throw new FileNotFoundException();
        Path p=root().resolve(key).normalize(); if(!p.startsWith(root())) throw new FileNotFoundException(); return p;
    }
    static void delete(String key) { if(key!=null) try { Files.deleteIfExists(path(key)); } catch(IOException ignored) { } }
}
