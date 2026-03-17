package form;

import chart.ModelChartLine;
import chart.ModelChartPie;
import java.awt.Color;
import java.util.List;
import java.util.ArrayList;

public class XXXXXForm_Chart extends javax.swing.JPanel {

  
    public XXXXXForm_Chart() {
        initComponents();
        initData();
        setOpaque(false);
    }

    private void initData(){
        List<ModelChartPie> list1 =  new ArrayList<>();
        List<ModelChartLine> list2 =  new ArrayList<>();
        list1.add(new ModelChartPie("Monday", 30, new Color(4,174,243)));
        list1.add(new ModelChartPie("Tuesday", 70, new Color(215,39,250)));
        list1.add(new ModelChartPie("Wednesday", 80, new Color(44,88,236)));
        list1.add(new ModelChartPie("Thursday", 90, new Color(21,202,87)));
        list1.add(new ModelChartPie("Friday", 100, new Color(127,63,255)));
        list1.add(new ModelChartPie("Saturday", 120, new Color(238,167,35)));
        list1.add(new ModelChartPie("Sunday", 150, new Color(245,79,99)));
        
        
        list2.add(new ModelChartLine("Monday", 10));
        list2.add(new ModelChartLine("Tuesday", 150));
        list2.add(new ModelChartLine("Wednesday", 80));
        list2.add(new ModelChartLine("Thursday", 90 ));
        list2.add(new ModelChartLine("Friday", 100));
        list2.add(new ModelChartLine("Saturday", 80));
        list2.add(new ModelChartLine("Sunday", 150));
        chartPie2.setModel(list1);
        chartLine1.setModel(list2);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        chartPie2 = new chart.ChartPie();
        chartLine1 = new chart.ChartLine();

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(4, 72, 210));
        jLabel1.setText("Dashboard / Chart");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addContainerGap(774, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addComponent(chartLine1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chartPie2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(chartPie2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chartLine1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(246, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private chart.ChartLine chartLine1;
    private chart.ChartPie chartPie2;
    private javax.swing.JLabel jLabel1;
    // End of variables declaration//GEN-END:variables
}
