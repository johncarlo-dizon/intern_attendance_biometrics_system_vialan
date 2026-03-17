// CLASS: ModelAction
// Purpose: Encapsulates student data and action events (update/delete) for JTable buttons 
package swing.table;

import model.ModelStudent;

 
public class ModelAction {
    
    ModelStudent student;
    EventAction event;

    public ModelAction(ModelStudent student, EventAction event) {
        this.student = student;
        this.event = event;
    }
    public ModelStudent getStudent() {
        return student;
    }

    public void setStudent(ModelStudent student) {
        this.student = student;
    }

    public EventAction getEvent() {
        return event;
    }

    public void setEvent(EventAction event) {
        this.event = event;
    }

    
    
}
