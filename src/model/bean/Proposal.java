package model.bean;

import java.math.BigDecimal;
public class Proposal {
    private int id, admissionId, staffId;
    private String reason, requestedDays, status, decisionNote, days, createdAt, decidedAt, staffName, adminName;
    private BigDecimal fee;

    public int getId() { return id; }
    public void setId(int value) { id=value; }
    public int getAdmissionId() { return admissionId; }
    public void setAdmissionId(int value) { admissionId=value; }
    public int getStaffId() { return staffId; }
    public void setStaffId(int value) { staffId=value; }
    public String getReason() { return reason; }
    public void setReason(String value) { reason=value; }
    public String getRequestedDays() { return requestedDays; }
    public void setRequestedDays(String value) { requestedDays=value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { status=value; }
    public String getDecisionNote() { return decisionNote; }
    public void setDecisionNote(String value) { decisionNote=value; }
    public String getDays() { return days; }
    public void setDays(String value) { days=value; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String value) { createdAt=value; }
    public String getDecidedAt() { return decidedAt; }
    public void setDecidedAt(String value) { decidedAt=value; }
    public String getStaffName() { return staffName; }
    public void setStaffName(String value) { staffName=value; }
    public String getAdminName() { return adminName; }
    public void setAdminName(String value) { adminName=value; }
    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal value) { fee=value; }
}
