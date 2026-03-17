package model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Model class representing an Attendance record
 */
public class Attendance {
    
    private int attendanceId;
    private String biometricsId;
    private int internId;
    private Date logDate;
    private Time logTime;
    private Timestamp logDatetime;
    private int verifyMode;
    private int inoutMode;
    private int workCode;
    private Timestamp uploadedAt;
    private int uploadedBy;
    
    // Additional fields for display
    private String internName;
    
    // Constructors
    public Attendance() {
    }
    
    public Attendance(String biometricsId, int internId, Timestamp logDatetime, 
                     int verifyMode, int inoutMode) {
        this.biometricsId = biometricsId;
        this.internId = internId;
        this.logDatetime = logDatetime;
        this.verifyMode = verifyMode;
        this.inoutMode = inoutMode;
        this.workCode = 1; // Default work code
    }
    
    // Getters and Setters
    public int getAttendanceId() {
        return attendanceId;
    }
    
    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }
    
    public String getBiometricsId() {
        return biometricsId;
    }
    
    public void setBiometricsId(String biometricsId) {
        this.biometricsId = biometricsId;
    }
    
    public int getInternId() {
        return internId;
    }
    
    public void setInternId(int internId) {
        this.internId = internId;
    }
    
    public Date getLogDate() {
        return logDate;
    }
    
    public void setLogDate(Date logDate) {
        this.logDate = logDate;
    }
    
    public Time getLogTime() {
        return logTime;
    }
    
    public void setLogTime(Time logTime) {
        this.logTime = logTime;
    }
    
    public Timestamp getLogDatetime() {
        return logDatetime;
    }
    
    public void setLogDatetime(Timestamp logDatetime) {
        this.logDatetime = logDatetime;
        // Automatically set date and time from datetime
        if (logDatetime != null) {
            this.logDate = new Date(logDatetime.getTime());
            this.logTime = new Time(logDatetime.getTime());
        }
    }
    
    public int getVerifyMode() {
        return verifyMode;
    }
    
    public void setVerifyMode(int verifyMode) {
        this.verifyMode = verifyMode;
    }
    
    public int getInoutMode() {
        return inoutMode;
    }
    
    public void setInoutMode(int inoutMode) {
        this.inoutMode = inoutMode;
    }
    
    public int getWorkCode() {
        return workCode;
    }
    
    public void setWorkCode(int workCode) {
        this.workCode = workCode;
    }
    
    public Timestamp getUploadedAt() {
        return uploadedAt;
    }
    
    public void setUploadedAt(Timestamp uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
    
    public int getUploadedBy() {
        return uploadedBy;
    }
    
    public void setUploadedBy(int uploadedBy) {
        this.uploadedBy = uploadedBy;
    }
    
    public String getInternName() {
        return internName;
    }
    
    public void setInternName(String internName) {
        this.internName = internName;
    }
    
    // Utility methods
    public String getInoutModeText() {
        switch (inoutMode) {
            case 0:
                return "Check In";
            case 1:
                return "Check Out";
            case 2:
                return "Break Out";
            case 3:
                return "Break In";
            case 4:
                return "Overtime In";
            case 5:
                return "Overtime Out";
            default:
                return "Unknown";
        }
    }
    
    public String getVerifyModeText() {
        switch (verifyMode) {
            case 0:
                return "Password";
            case 1:
                return "Fingerprint";
            case 2:
                return "Card";
            case 3:
                return "Fingerprint + Password";
            case 4:
                return "Fingerprint + Card";
            case 15:
                return "Face";
            default:
                return "Other";
        }
    }
    
    public boolean isCheckIn() {
        return inoutMode == 0;
    }
    
    public boolean isCheckOut() {
        return inoutMode == 1;
    }
    
    @Override
    public String toString() {
        return "Attendance{" +
                "attendanceId=" + attendanceId +
                ", biometricsId='" + biometricsId + '\'' +
                ", internId=" + internId +
                ", logDatetime=" + logDatetime +
                ", inoutMode=" + getInoutModeText() +
                ", verifyMode=" + getVerifyModeText() +
                '}';
    }
}