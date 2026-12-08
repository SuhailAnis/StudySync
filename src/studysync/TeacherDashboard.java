package studysync;
import account.*;
import quiz.*;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.awt.*;
import java.io.IOException;
import java.util.Locale;

public class TeacherDashboard extends JFrame {
    private final Teacher teacher;
    private final AccountManager accounts;
    private QuizManager quizzes;
    private final JPanel content=new JPanel(new BorderLayout());
    private final String[] pages={"Dashboard","Student Management","Manage Quizzes","Manage Flashcards","Performance","My Profile"};
    private final JButton[] navigation=new JButton[pages.length];
    public TeacherDashboard(Teacher teacher,AccountManager accounts){
        this.teacher=teacher;this.accounts=accounts;
        setTitle("StudySync - Teacher Portal");setSize(1200,750);setMinimumSize(new Dimension(900,600));setLocationRelativeTo(null);setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel side=new JPanel(new BorderLayout(0,24));side.setBackground(Theme.PRIMARY);side.setPreferredSize(new Dimension(230,0));side.setBorder(BorderFactory.createEmptyBorder(24,16,24,16));
        JPanel brand=new JPanel(new GridLayout(2,1));brand.setOpaque(false);JLabel logo=new JLabel("StudySync");logo.setFont(Theme.TITLE_FONT);logo.setForeground(Color.WHITE);brand.add(logo);JLabel portal=new JLabel("TEACHER PORTAL");portal.setForeground(Theme.LIGHT_SAGE);brand.add(portal);side.add(brand,BorderLayout.NORTH);
        JPanel nav=new JPanel();nav.setOpaque(false);nav.setLayout(new BoxLayout(nav,BoxLayout.Y_AXIS));
        for(int i=0;i<pages.length;i++){final int index=i;JButton b=Theme.createButton(pages[i]);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,46));b.setAlignmentX(Component.LEFT_ALIGNMENT);b.addActionListener(e->open(index));navigation[i]=b;nav.add(b);nav.add(Box.createVerticalStrut(8));}side.add(nav,BorderLayout.CENTER);
        JButton logout=Theme.createButton("Logout");logout.addActionListener(e->{if(JOptionPane.showConfirmDialog(this,"Log out?","StudySync",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){new LoginPage(accounts).setVisible(true);dispose();}});side.add(logout,BorderLayout.SOUTH);add(side,BorderLayout.WEST);add(content,BorderLayout.CENTER);open(0);
    }
    private void open(int index){
        for(int i=0;i<navigation.length;i++)navigation[i].setBackground(i==index?Theme.SELECTED:Theme.ACCENT);
        content.removeAll();
        try{if(index!=5)quizzes=new QuizManager("data",teacher,accounts);
            JPanel page;
            if(index==2||index==3){ManagePanel manage=new ManagePanel(quizzes,()->open(0));if(index==2)manage.showQuestions();else manage.showFlashcards();page=manage;}
            else if(index==1)page=students();else if(index==4)page=performance();else if(index==5)page=profile();else page=home();
            content.add(page,BorderLayout.CENTER);
        }catch(Exception e){content.add(new JLabel("Unable to load page: "+e.getMessage(),SwingConstants.CENTER));}
        content.revalidate();content.repaint();
    }
    private JPanel page(String title,String subtitle){JPanel p=new JPanel(new BorderLayout(16,16));p.setBackground(Theme.BACKGROUND);p.setBorder(BorderFactory.createEmptyBorder(25,25,25,25));JPanel h=new JPanel(new GridLayout(2,1,0,6));h.setOpaque(false);JLabel t=new JLabel(title);t.setFont(Theme.TITLE_FONT);t.setForeground(Theme.TEXT);h.add(t);JLabel s=new JLabel(subtitle);s.setFont(Theme.BODY_FONT);s.setForeground(Theme.SECONDARY_TEXT);h.add(s);p.add(h,BorderLayout.NORTH);return p;}
    private JPanel card(){JPanel p=new JPanel(new BorderLayout(10,10)){protected void paintComponent(Graphics g){Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);a.setColor(Theme.WHITE);a.fillRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);a.setColor(Theme.BORDER);a.drawRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);a.dispose();super.paintComponent(g);}};p.setOpaque(false);p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));return p;}
    private JPanel metric(String name,String value){JPanel p=card();JLabel n=new JLabel(name);n.setFont(Theme.BODY_FONT);n.setForeground(Theme.SECONDARY_TEXT);JLabel v=new JLabel(value);v.setFont(Theme.TITLE_FONT);v.setForeground(Theme.ACCENT);p.add(n,BorderLayout.NORTH);p.add(v,BorderLayout.CENTER);return p;}
    private String average(Student[] students,String subject){double sum=0;int n=0;for(Student s:students)for(QuizResult r:quizzes.getResults(s.getStudentId()))if(subject==null||subject.equalsIgnoreCase(r.getSubject())){sum+=r.getPercentage();n++;}return n==0?"N/A":String.format(Locale.ROOT,"%.1f%%",sum/n);}
    private JPanel home(){Student[] all=accounts.getAllStudents(teacher);JPanel p=page("Welcome back, "+teacher.getName()+"!","Teacher ID: "+teacher.getTeacherId()+"  |  Learning community overview");JPanel body=new JPanel(new BorderLayout(14,14));body.setOpaque(false);JPanel metrics=new JPanel(new GridLayout(1,4,12,12));metrics.setOpaque(false);metrics.add(metric("Total Students",""+all.length));metrics.add(metric("Quiz Questions",""+quizzes.getQuestionCount()));metrics.add(metric("Flashcards",""+quizzes.getCardCount()));metrics.add(metric("Average Score",average(all,null)));body.add(metrics,BorderLayout.NORTH);body.add(chart(all),BorderLayout.CENTER);JPanel actions=new JPanel(new GridLayout(1,4,8,8));actions.setOpaque(false);for(int i:new int[]{2,3,1,4}){JButton b=Theme.createButton(pages[i]);b.addActionListener(e->open(i));actions.add(b);}body.add(actions,BorderLayout.SOUTH);p.add(body,BorderLayout.CENTER);return p;}
    private JPanel chart(Student[] all){JPanel p=card();JLabel title=new JLabel("Average quiz score by subject");title.setFont(Theme.HEADING_FONT);p.add(title,BorderLayout.NORTH);JPanel bars=new JPanel();bars.setBackground(Theme.WHITE);bars.setLayout(new BoxLayout(bars,BoxLayout.Y_AXIS));String[] subjects=quizzes.getSubjects();if(subjects.length==0)bars.add(new JLabel("No learning subjects yet."));for(String subject:subjects){String score=average(all,subject);JLabel label=new JLabel(subject+"  —  "+score);label.setFont(Theme.BODY_FONT);bars.add(label);JProgressBar bar=new JProgressBar(0,100);bar.setForeground(Theme.ACCENT);bar.setValue(score.equals("N/A")?0:(int)Math.round(Double.parseDouble(score.replace("%",""))));bar.setMaximumSize(new Dimension(Integer.MAX_VALUE,20));bars.add(bar);bars.add(Box.createVerticalStrut(14));}JScrollPane scroll=new JScrollPane(bars);scroll.setBorder(null);p.add(scroll,BorderLayout.CENTER);return p;}
    private JPanel students(){Student[] all=accounts.getAllStudents(teacher);JPanel p=page("Student Management","Search registered students and review their quiz progress.");JPanel body=card();JTextField search=new JTextField();search.setToolTipText("Search name or student ID");body.add(search,BorderLayout.NORTH);class Model extends AbstractTableModel{Student[] visible=all;String[] cols={"Student ID","Name","Quizzes","Average Score"};public int getRowCount(){return visible.length;}public int getColumnCount(){return cols.length;}public String getColumnName(int c){return cols[c];}public Object getValueAt(int r,int c){Student s=visible[r];return switch(c){case 0->s.getStudentId();case 1->s.getName();case 2->quizzes.getResults(s.getStudentId()).length;default->average(new Student[]{s},null);};}void filter(){String q=search.getText().trim().toLowerCase(Locale.ROOT);Student[] temp=new Student[all.length];int n=0;for(Student s:all)if(s.getName().toLowerCase(Locale.ROOT).contains(q)||s.getStudentId().toLowerCase(Locale.ROOT).contains(q))temp[n++]=s;visible=new Student[n];System.arraycopy(temp,0,visible,0,n);fireTableDataChanged();}}Model model=new Model();JTable table=new JTable(model);table.setRowHeight(36);table.setFont(Theme.BODY_FONT);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);body.add(new JScrollPane(table),BorderLayout.CENTER);search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){model.filter();}public void removeUpdate(DocumentEvent e){model.filter();}public void changedUpdate(DocumentEvent e){model.filter();}});JButton view=Theme.createButton("View Student Performance");view.addActionListener(e->{int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Select a student first.");return;}Student s=model.visible[table.convertRowIndexToModel(r)];JPanel detail=chart(new Student[]{s});detail.setPreferredSize(new Dimension(520,350));JOptionPane.showMessageDialog(this,detail,s.getName()+" — "+average(new Student[]{s},null),JOptionPane.PLAIN_MESSAGE);});body.add(view,BorderLayout.SOUTH);p.add(body,BorderLayout.CENTER);return p;}
    private JPanel performance(){JPanel p=page("Student Performance","Average scores across registered students; each quiz attempt has equal weight.");p.add(chart(accounts.getAllStudents(teacher)),BorderLayout.CENTER);return p;}
    private JPanel profile() {
        return new TeacherProfile(teacher, accounts);
    }

    private class TeacherProfile extends JPanel {
        private final Teacher student;
        private final AccountManager accountManager;
        private final JTextField nameField;
        private final JTextField emailField;
        private final JLabel studentName = new JLabel();
        private final JLabel studentEmail = new JLabel();
        private final JLabel avatar = new JLabel("", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a = (Graphics2D) g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                a.setColor(Theme.LIGHT_SAGE);
                a.fillOval(0, 0, getWidth(), getHeight());
                a.dispose();
                super.paintComponent(g);
            }
        };

        public TeacherProfile(Teacher student, AccountManager accountManager) {
            this.student = student;
            this.accountManager = accountManager;
            setLayout(new BorderLayout(20, 20));
            setBackground(Theme.BACKGROUND);
            setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

            JPanel header = verticalPanel();
            header.add(label("My Profile", Theme.TITLE_FONT, Theme.TEXT));
            header.add(Box.createVerticalStrut(8));
            header.add(label("Manage your teacher account information.", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
            add(header, BorderLayout.NORTH);

            JPanel content = verticalPanel();
            JPanel identity = card();
            identity.setLayout(new BorderLayout(20, 0));
            avatar.setPreferredSize(new Dimension(80, 80));
            avatar.setFont(new Font("Segoe UI", Font.BOLD, 28));
            avatar.setForeground(Theme.ACCENT);
            JPanel avatarHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            avatarHolder.setOpaque(false);
            avatarHolder.add(avatar);
            identity.add(avatarHolder, BorderLayout.WEST);
            JPanel details = verticalPanel();
            studentName.setFont(Theme.HEADING_FONT);
            studentName.setForeground(Theme.TEXT);
            studentEmail.setFont(Theme.BODY_FONT);
            studentEmail.setForeground(Theme.SECONDARY_TEXT);
            details.add(studentName);
            details.add(Box.createVerticalStrut(6));
            details.add(studentEmail);
            details.add(Box.createVerticalStrut(8));
            details.add(label("TEACHER  |  " + student.getTeacherId(), Theme.BUTTON_FONT, Theme.ACCENT));
            identity.add(details, BorderLayout.CENTER);
            identity.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
            content.add(identity);
            content.add(Box.createVerticalStrut(20));

            JPanel form = card();
            form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
            form.add(label("Personal Information", Theme.HEADING_FONT, Theme.TEXT));
            form.add(Box.createVerticalStrut(8));
            form.add(label("Keep your account details up to date.", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
            form.add(Box.createVerticalStrut(22));
            JTextField idField = new JTextField(student.getTeacherId());
            idField.setEditable(false);
            addField(form, "Teacher ID (read only)", idField);
            nameField = new JTextField(student.getName());
            addField(form, "Full name", nameField);
            emailField = new JTextField(student.getEmail());
            addField(form, "Email address", emailField);
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            actions.setOpaque(false);
            actions.setAlignmentX(Component.LEFT_ALIGNMENT);
            JButton save = Theme.createButton("Save Changes");
            JButton reset = Theme.createButton("Reset Changes");
            reset.setBackground(Theme.PRIMARY);
            save.addActionListener(e -> saveProfile());
            reset.addActionListener(e -> refreshProfile());
            actions.add(save);
            actions.add(reset);
            form.add(actions);
            form.setMaximumSize(new Dimension(Integer.MAX_VALUE, form.getPreferredSize().height + 15));
            content.add(form);
            content.add(Box.createVerticalGlue());
            JScrollPane scroll = new JScrollPane(content);
            scroll.setBorder(null);
            scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.getViewport().setBackground(Theme.BACKGROUND);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            add(scroll, BorderLayout.CENTER);
            refreshProfile();
        }

        private JPanel verticalPanel() {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setOpaque(false);
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            return panel;
        }

        private JPanel card() {
            JPanel panel = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D a = (Graphics2D) g.create();
                    a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    a.setColor(Theme.WHITE);
                    a.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                    a.setColor(Theme.BORDER);
                    a.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                    a.dispose();
                }
            };
            panel.setOpaque(false);
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
            return panel;
        }

        private JLabel label(String text, Font font, Color color) {
            JLabel label = new JLabel(text);
            label.setFont(font);
            label.setForeground(color);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            return label;
        }

        private void addField(JPanel panel, String text, JTextField field) {
            panel.add(label(text, Theme.BUTTON_FONT, Theme.TEXT));
            panel.add(Box.createVerticalStrut(8));
            field.setFont(Theme.BODY_FONT);
            field.setForeground(Theme.TEXT);
            field.setBackground(field.isEditable() ? Theme.WHITE : Theme.BACKGROUND);
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            field.setAlignmentX(Component.LEFT_ALIGNMENT);
            field.setPreferredSize(new Dimension(500, 42));
            field.setMaximumSize(new Dimension(600, 42));
            panel.add(field);
            panel.add(Box.createVerticalStrut(18));
        }

        private void refreshProfile() {
            studentName.setText(student.getName());
            studentEmail.setText(student.getEmail());
            nameField.setText(student.getName());
            emailField.setText(student.getEmail());
            String name = student.getName().trim();
            String[] words = name.split("\\s+");
            String initials = name.isEmpty() ? "T" : words[0].substring(0, 1);
            if (words.length > 1) initials += words[words.length-1].substring(0, 1);
            avatar.setText(initials.toUpperCase(java.util.Locale.ROOT));
        }

        private void saveProfile() {
            try {
                accountManager.updateProfile(student, nameField.getText(), emailField.getText());
                refreshProfile();
                JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Information", JOptionPane.ERROR_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Unable to save profile changes.", "System Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
