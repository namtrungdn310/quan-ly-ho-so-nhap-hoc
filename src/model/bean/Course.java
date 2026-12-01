package model.bean;

import java.math.BigDecimal;
public class Course {
    private int id;
    private String name, program, audience, days, time, startDate, description;
    private BigDecimal fee;
    private boolean open;

    public int getId() { return id; }
    public void setId(int value) { id=value; }
    public String getName() { return name; }
    public void setName(String value) { name=value; }
    public String getProgram() { return program; }
    public void setProgram(String value) { program=value; }
    public String getAudience() { return audience; }
    public void setAudience(String value) { audience=value; }
    public String getDays() { return days; }
    public void setDays(String value) { days=value; }
    public String getTime() { return time; }
    public void setTime(String value) { time=value; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String value) { startDate=value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description=value; }
    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal value) { fee=value; }
    public boolean getOpen() { return open; }
    public void setOpen(boolean value) { open=value; }
}
