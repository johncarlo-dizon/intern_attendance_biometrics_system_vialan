 
package swing.table;

import model.ModelStudent;

// Interface defining actions (events) that can be performed on a student row
public interface EventAction {
    public void delete(ModelStudent student);
    public void update(ModelStudent student);
}
