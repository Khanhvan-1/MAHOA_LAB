package week_05;
import javax.swing.*;
import java.awt.*;
final class LabUI {
 private LabUI(){}
 static JPanel column(){JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBorder(BorderFactory.createEmptyBorder(14,16,14,16));return p;}
 static JTextArea area(int rows,boolean edit){JTextArea a=new JTextArea(rows,50);a.setLineWrap(true);a.setWrapStyleWord(true);a.setEditable(edit);a.setFont(new Font("Segoe UI",Font.PLAIN,13));return a;}
 static void field(JPanel p,String label,JTextArea a){JLabel l=new JLabel(label);l.setAlignmentX(0);p.add(l);JScrollPane sp=new JScrollPane(a);sp.setAlignmentX(0);sp.setPreferredSize(new Dimension(700,a.getRows()*20+8));p.add(sp);p.add(Box.createVerticalStrut(6));}
 static JPanel row(Component... cs){JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));p.setAlignmentX(0);for(Component c:cs)p.add(c);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,p.getPreferredSize().height));return p;}
 static JButton button(String text,Runnable r){JButton b=new JButton(text);b.addActionListener(e->r.run());return b;}
 static void title(JPanel p,String text){JLabel l=new JLabel(text);l.setFont(new Font("Segoe UI",Font.BOLD,18));l.setAlignmentX(0);p.add(l);p.add(Box.createVerticalStrut(10));}
 static void finish(JFrame f,JPanel p){f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);f.setContentPane(p);f.pack();f.setLocationRelativeTo(null);}
 static <T extends javax.swing.text.JTextComponent> T mono(T c){c.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));return c;}
 static JLabel status(String text,int w){JLabel l=new JLabel(text);l.setPreferredSize(new Dimension(w,40));l.setAlignmentX(0);return l;}
 static JLabel label(String text,int w){JLabel l=new JLabel(text);l.setPreferredSize(new Dimension(w,22));return l;}
 static void error(Component p,String text,Exception ex){JOptionPane.showMessageDialog(p,text+"\n"+ex.getMessage(),"Lỗi",JOptionPane.ERROR_MESSAGE);}
}
