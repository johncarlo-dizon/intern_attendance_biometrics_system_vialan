package model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model class representing an Intern
 */
public class Intern {
    
    private int internId;
    private String biometricsId;
    private String firstName;
    private String lastName;
    private String middleName;
    private String email;
    private String phone;
    private String address;
    private String department;
    private Date startDate;
    private Date endDate;
    private String university;
    private String course;
    private String supervisor;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private int createdBy;
    
    // Constructors
    public Intern() {
    }
    
    public Intern(String biometricsId, String firstName, String lastName, String department, 
                  Date startDate, String status) {
        this.biometricsId = biometricsId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.department = department;
        this.startDate = startDate;
        this.status = status;
    }
    
    // Getters and Setters
    public int getInternId() {
        return internId;
    }
    
    public void setInternId(int internId) {
        this.internId = internId;
    }
    
    public String getBiometricsId() {
        return biometricsId;
    }
    
    public void setBiometricsId(String biometricsId) {
        this.biometricsId = biometricsId;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getMiddleName() {
        return middleName;
    }
    
    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public Date getStartDate() {
        return startDate;
    }
    
    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }
    
    public Date getEndDate() {
        return endDate;
    }
    
    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
    
    public String getUniversity() {
        return university;
    }
    
    public void setUniversity(String university) {
        this.university = university;
    }
    
    public String getCourse() {
        return course;
    }
    
    public void setCourse(String course) {
        this.course = course;
    }
    
    public String getSupervisor() {
        return supervisor;
    }
    
    public void setSupervisor(String supervisor) {
        this.supervisor = supervisor;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public Timestamp getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public int getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }
    
    // Utility methods
    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        fullName.append(lastName).append(", ").append(firstName);
        if (middleName != null && !middleName.isEmpty()) {
            fullName.append(" ").append(middleName);
        }
        return fullName.toString();
    }
    
    public boolean isActive() {
        return "Active".equalsIgnoreCase(status);
    }
    
    @Override
    public String toString() {
        return "Intern{" +
                "internId=" + internId +
                ", biometricsId='" + biometricsId + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", department='" + department + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}