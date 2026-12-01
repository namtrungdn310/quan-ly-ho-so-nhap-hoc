package model.bean;

import java.math.BigDecimal;
public class Admission {
    private int id, userId, courseId, version;
    private String lastname, firstname, birthday, audience, school, schoolClass, phone, email, notes;
    private String courseName, originalDays, originalTime, requestedDays, status, createdAt, updatedAt;
    private String originalStartDate;
    private String attachmentKey, attachmentName, attachmentType;
    private BigDecimal originalFee;
    private Proposal proposal;
    public String getFullname() { return (lastname + " " + firstname).trim(); }
    public BigDecimal getAppliedFee() { return proposal != null && "APPROVED".equals(proposal.getStatus()) ? proposal.getFee() : originalFee; }
    public String getAppliedDays() { return proposal != null && "APPROVED".equals(proposal.getStatus()) ? proposal.getDays() : originalDays; }
    public String getOriginalStartDate() { return originalStartDate; }
    public void setOriginalStartDate(String value) { originalStartDate=value; }
    public boolean isFinal() { return "APPROVED".equals(status) || "CANCELLED".equals(status); }

    public int getId() { return id; }
    public void setId(int value) { id=value; }
    public int getUserId() { return userId; }
    public void setUserId(int value) { userId=value; }
    public int getCourseId() { return courseId; }
    public void setCourseId(int value) { courseId=value; }
    public int getVersion() { return version; }
    public void setVersion(int value) { version=value; }
    public String getLastname() { return lastname; }
    public void setLastname(String value) { lastname=value; }
    public String getFirstname() { return firstname; }
    public void setFirstname(String value) { firstname=value; }
    public String getBirthday() { return birthday; }
    public void setBirthday(String value) { birthday=value; }
    public String getAudience() { return audience; }
    public void setAudience(String value) { audience=value; }
    public String getSchool() { return school; }
    public void setSchool(String value) { school=value; }
    public String getSchoolClass() { return schoolClass; }
    public void setSchoolClass(String value) { schoolClass=value; }
    public String getPhone() { return phone; }
    public void setPhone(String value) { phone=value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email=value; }
    public String getNotes() { return notes; }
    public void setNotes(String value) { notes=value; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String value) { courseName=value; }
    public String getOriginalDays() { return originalDays; }
    public void setOriginalDays(String value) { originalDays=value; }
    public String getOriginalTime() { return originalTime; }
    public void setOriginalTime(String value) { originalTime=value; }
    public String getRequestedDays() { return requestedDays; }
    public void setRequestedDays(String value) { requestedDays=value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { status=value; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String value) { createdAt=value; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String value) { updatedAt=value; }
    public String getAttachmentKey() { return attachmentKey; }
    public void setAttachmentKey(String value) { attachmentKey=value; }
    public String getAttachmentName() { return attachmentName; }
    public void setAttachmentName(String value) { attachmentName=value; }
    public String getAttachmentType() { return attachmentType; }
    public void setAttachmentType(String value) { attachmentType=value; }
    public BigDecimal getOriginalFee() { return originalFee; }
    public void setOriginalFee(BigDecimal value) { originalFee=value; }
    public Proposal getProposal() { return proposal; }
    public void setProposal(Proposal value) { proposal=value; }
}
