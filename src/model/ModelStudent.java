package model;
 
import java.text.DecimalFormat;
import javax.swing.Icon;
import swing.table.EventAction;
import swing.table.ModelAction;
import swing.table.ModelProfile;

public class ModelStudent {

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getFees() {
        return fees;
    }

    public void setFees(double fees) {
        this.fees = fees;
    }

    public ModelStudent() {
    }

    public ModelStudent(Icon icon, String name, String gender, String course,  double fees) {
        this.icon = icon;
        this.name = name;
        this.gender = gender;
        this.course = course;
        this.fees = fees;
    }
    
    
    
    Icon icon;
    String gender;
    String course;
    String name;
    double fees;
    
    // Convert student data into an Object array for displaying in a JTable row
    public Object[]toRowTable(EventAction event){
       
        // Format fees as currency (e.g., $1,200.0)
        DecimalFormat df = new DecimalFormat("$#,##0.0");
        
        
        // Return table row data in column order
        return new Object[]{
            new ModelProfile(icon, name), // Student profile (icon + name)
            gender, 
            course, 
            df.format(fees),   // Formatted fees
            new ModelAction(this, event)}; // Action buttons (update / delete)
    
    }
    
    
    
            
            
}
    
