import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException; // For handling date input errors
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Vector; // Needed for DefaultTableModel if using setDataVector

public class HealthcareApp extends JFrame {

    private JTabbedPane tabbedPane;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public HealthcareApp() {
        setTitle("Healthcare Management System");
        setSize(1200, 750); // Increased size for better layout
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        // Main Content Panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(60, 141, 188)); // A nice blue color
        JLabel titleLabel = new JLabel("Healthcare Dashboard");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane for Modules
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Inter", Font.PLAIN, 16));

        // Add modules to the tabbed pane (only requested modules)
        tabbedPane.addTab("Patients", createPatientModule());
        tabbedPane.addTab("Doctors", createDoctorModule());
        tabbedPane.addTab("Appointments", createAppointmentModule());
        tabbedPane.addTab("Medical History", createMedicalHistoryModule());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        add(mainPanel); // Add the main panel to the frame
    }

    // --- Patient Module Panel ---
    private JPanel createPatientModule() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel moduleTitle = new JLabel("Patient Management");
        moduleTitle.setFont(new Font("Inter", Font.BOLD, 24));
        panel.add(moduleTitle, BorderLayout.NORTH);

        // Patient List (Table) - Updated column names
        String[] patientColumnNames = {"ID", "First Name", "Last Name", "DOB", "Gender", "Address", "Phone", "Insurance Info"};
        DefaultTableModel patientTableModel = new DefaultTableModel(patientColumnNames, 0);
        JTable patientTable = new JTable(patientTableModel);
        patientTable.setFont(new Font("Inter", Font.PLAIN, 14));
        patientTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(patientTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Load actual patient data from the database
        PatientDAO patientDAO = new PatientDAO();
        List<Patient> patients = patientDAO.getAllPatients();

        for (Patient p : patients) {
            patientTableModel.addRow(new Object[]{
                    p.getId(),
                    p.getFirstName(),
                    p.getLastName(),
                    p.getDob() != null ? p.getDob().format(DATE_FORMATTER) : "", // Format LocalDate for display
                    p.getGender(),
                    p.getAddress(),
                    p.getPhone(),
                    p.getInsuranceInfo() // New field
            });
        }

        // Action Panel (Buttons for CRUD)
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addPatientBtn = createStyledButton("Add New Patient");
        JButton editPatientBtn = createStyledButton("Edit Patient");
        JButton deletePatientBtn = createStyledButton("Delete Patient");
        JButton viewPatientHistoryBtn = createStyledButton("View History");

        addPatientBtn.addActionListener(e -> {
            System.out.println("Add New Patient button clicked. Attempting to open dialog.");
            new PatientFormDialog(this, patientTableModel, -1); // -1 for new patient
        });

        editPatientBtn.addActionListener(e -> {
            int selectedRow = patientTable.getSelectedRow();
            if (selectedRow != -1) {
                int patientId = (int) patientTableModel.getValueAt(selectedRow, 0);
                new PatientFormDialog(this, patientTableModel, patientId);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a patient to edit.", "No Patient Selected", JOptionPane.WARNING_MESSAGE);
            }
        });
        deletePatientBtn.addActionListener(e -> {
            int selectedRow = patientTable.getSelectedRow();
            if (selectedRow != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this patient?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    int patientIdToDelete = (int) patientTableModel.getValueAt(selectedRow, 0);
                    PatientDAO deleteDAO = new PatientDAO();
                    boolean success = deleteDAO.deletePatient(patientIdToDelete);
                    if (success) {
                        patientTableModel.removeRow(selectedRow);
                        JOptionPane.showMessageDialog(this, "Patient deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete patient from database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please select a patient to delete.", "No Patient Selected", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        viewPatientHistoryBtn.addActionListener(e -> {
            int selectedRow = patientTable.getSelectedRow();
            if (selectedRow != -1) {
                int patientId = (int) patientTableModel.getValueAt(selectedRow, 0);
                String patientFirstName = patientTableModel.getValueAt(selectedRow, 1).toString();
                String patientLastName = patientTableModel.getValueAt(selectedRow, 2).toString();
                String patientName = patientFirstName + " " + patientLastName; // Combine first and last name
                new MedicalHistoryDialog(this, patientId, patientName);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a patient to view history.", "No Patient Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        actionPanel.add(addPatientBtn);
        actionPanel.add(editPatientBtn);
        actionPanel.add(deletePatientBtn);
        actionPanel.add(viewPatientHistoryBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- Doctor Module Panel ---
    private JPanel createDoctorModule() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel moduleTitle = new JLabel("Doctor Management");
        moduleTitle.setFont(new Font("Inter", Font.BOLD, 24));
        panel.add(moduleTitle, BorderLayout.NORTH);

        // Updated column names for Doctor table
        String[] doctorColumnNames = {"ID", "First Name", "Last Name", "Specialization", "Schedule"};
        DefaultTableModel doctorTableModel = new DefaultTableModel(doctorColumnNames, 0);
        JTable doctorTable = new JTable(doctorTableModel);
        doctorTable.setFont(new Font("Inter", Font.PLAIN, 14));
        doctorTable.setRowHeight(25);
        panel.add(new JScrollPane(doctorTable), BorderLayout.CENTER);

        // Load actual doctor data from the database
        DoctorDAO doctorDAO = new DoctorDAO();
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        for (Doctor d : doctors) {
            doctorTableModel.addRow(new Object[]{
                    d.getId(),
                    d.getFirstName(),
                    d.getLastName(),
                    d.getSpecialization(),
                    d.getSchedule() // New field
            });
        }

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addDoctorBtn = createStyledButton("Add New Doctor");
        JButton editDoctorBtn = createStyledButton("Edit Doctor");
        JButton deleteDoctorBtn = createStyledButton("Delete Doctor");

        addDoctorBtn.addActionListener(e -> new DoctorFormDialog(this, doctorTableModel, -1));
        editDoctorBtn.addActionListener(e -> {
            int selectedRow = doctorTable.getSelectedRow();
            if (selectedRow != -1) {
                int doctorId = (int) doctorTableModel.getValueAt(selectedRow, 0);
                new DoctorFormDialog(this, doctorTableModel, doctorId);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a doctor to edit.", "No Doctor Selected", JOptionPane.WARNING_MESSAGE);
            }
        });
        deleteDoctorBtn.addActionListener(e -> {
            int selectedRow = doctorTable.getSelectedRow();
            if (selectedRow != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this doctor?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    int doctorIdToDelete = (int) doctorTableModel.getValueAt(selectedRow, 0);
                    DoctorDAO deleteDoctorDAO = new DoctorDAO();
                    boolean success = deleteDoctorDAO.deleteDoctor(doctorIdToDelete);
                    if (success) {
                        doctorTableModel.removeRow(selectedRow);
                        JOptionPane.showMessageDialog(this, "Doctor deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete doctor from database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please select a doctor to delete.", "No Doctor Selected", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        actionPanel.add(addDoctorBtn);
        actionPanel.add(editDoctorBtn);
        actionPanel.add(deleteDoctorBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- Appointment Module Panel ---
    private JPanel createAppointmentModule() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel moduleTitle = new JLabel("Appointment Scheduling");
        moduleTitle.setFont(new Font("Inter", Font.BOLD, 24));
        panel.add(moduleTitle, BorderLayout.NORTH);

        // Updated column names for Appointment table (removed 'Reason' and 'appointment_date' to 'appointment_d')
        String[] appointmentColumnNames = {"ID", "Patient ID", "Doctor ID", "Appointment Date", "Status"};
        DefaultTableModel appointmentTableModel = new DefaultTableModel(appointmentColumnNames, 0);
        JTable appointmentTable = new JTable(appointmentTableModel);
        appointmentTable.setFont(new Font("Inter", Font.PLAIN, 14));
        appointmentTable.setRowHeight(25);
        panel.add(new JScrollPane(appointmentTable), BorderLayout.CENTER);

        // Load actual appointment data from the database
        AppointmentDAO appointmentDAO = new AppointmentDAO();
        List<Appointment> appointments = appointmentDAO.getAllAppointments();
        for (Appointment a : appointments) {
            appointmentTableModel.addRow(new Object[]{
                    a.getId(),
                    a.getPatientId(),
                    a.getDoctorId(),
                    a.getAppointmentDate() != null ? a.getAppointmentDate().format(DATE_FORMATTER) : "", // Format LocalDate for display
                    a.getStatus()
            });
        }

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addAppointmentBtn = createStyledButton("Schedule New Appointment");
        JButton editAppointmentBtn = createStyledButton("Edit Appointment");
        JButton deleteAppointmentBtn = createStyledButton("Cancel Appointment");

        addAppointmentBtn.addActionListener(e -> new AppointmentFormDialog(this, appointmentTableModel, -1));
        editAppointmentBtn.addActionListener(e -> {
            int selectedRow = appointmentTable.getSelectedRow();
            if (selectedRow != -1) {
                int appointmentId = (int) appointmentTableModel.getValueAt(selectedRow, 0);
                new AppointmentFormDialog(this, appointmentTableModel, appointmentId);
            } else {
                JOptionPane.showMessageDialog(this, "Please select an appointment to edit.", "No Appointment Selected", JOptionPane.WARNING_MESSAGE);
            }
        });
        deleteAppointmentBtn.addActionListener(e -> {
            int selectedRow = appointmentTable.getSelectedRow();
            if (selectedRow != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this appointment?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    int appointmentIdToDelete = (int) appointmentTableModel.getValueAt(selectedRow, 0);
                    AppointmentDAO deleteAppointmentDAO = new AppointmentDAO();
                    boolean success = deleteAppointmentDAO.deleteAppointment(appointmentIdToDelete);
                    if (success) {
                        appointmentTableModel.removeRow(selectedRow); // Or update status
                        JOptionPane.showMessageDialog(this, "Appointment cancelled successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to cancel appointment from database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please select an appointment to cancel.", "No Appointment Selected", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        actionPanel.add(addAppointmentBtn);
        actionPanel.add(editAppointmentBtn);
        actionPanel.add(deleteAppointmentBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- Medical History Module Panel ---
    private JPanel createMedicalHistoryModule() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel moduleTitle = new JLabel("Medical History Records");
        moduleTitle.setFont(new Font("Inter", Font.BOLD, 24));
        panel.add(moduleTitle, BorderLayout.NORTH);

        // Column names for Medical History table
        String[] historyColumnNames = {"ID", "Patient ID", "Visit Date", "Diagnosis", "Treatment", "Doctor ID"};
        DefaultTableModel historyTableModel = new DefaultTableModel(historyColumnNames, 0);
        JTable historyTable = new JTable(historyTableModel);
        historyTable.setFont(new Font("Inter", Font.PLAIN, 14));
        historyTable.setRowHeight(25);
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        // Load actual medical history data from the database
        MedicalHistoryDAO historyDAO = new MedicalHistoryDAO();
        List<MedicalHistory> medicalHistories = historyDAO.getAllMedicalHistory();
        for (MedicalHistory mh : medicalHistories) {
            historyTableModel.addRow(new Object[]{
                    mh.getId(),
                    mh.getPatientId(),
                    mh.getVisitDate() != null ? mh.getVisitDate().format(DATE_FORMATTER) : "", // Format LocalDate for display
                    mh.getDiagnosis(),
                    mh.getTreatment(),
                    mh.getDoctorId()
            });
        }

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addHistoryBtn = createStyledButton("Add New Record");
        JButton editHistoryBtn = createStyledButton("Edit Record");
        JButton deleteHistoryBtn = createStyledButton("Delete Record");

        addHistoryBtn.addActionListener(e -> new MedicalHistoryFormDialog(this, historyTableModel, -1));
        editHistoryBtn.addActionListener(e -> {
            int selectedRow = historyTable.getSelectedRow();
            if (selectedRow != -1) {
                int historyId = (int) historyTableModel.getValueAt(selectedRow, 0);
                new MedicalHistoryFormDialog(this, historyTableModel, historyId);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a record to edit.", "No Record Selected", JOptionPane.WARNING_MESSAGE);
            }
        });
        deleteHistoryBtn.addActionListener(e -> {
            int selectedRow = historyTable.getSelectedRow();
            if (selectedRow != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this medical record?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    int historyIdToDelete = (int) historyTableModel.getValueAt(selectedRow, 0);
                    MedicalHistoryDAO deleteHistoryDAO = new MedicalHistoryDAO();
                    boolean success = deleteHistoryDAO.deleteMedicalHistory(historyIdToDelete);
                    if (success) {
                        historyTableModel.removeRow(selectedRow);
                        JOptionPane.showMessageDialog(this, "Medical record deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete medical record from database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please select a record to delete.", "No Record Selected", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        actionPanel.add(addHistoryBtn);
        actionPanel.add(editHistoryBtn);
        actionPanel.add(deleteHistoryBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }


    // Helper method to create styled buttons
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Inter", Font.BOLD, 14));
        button.setBackground(new Color(92, 184, 92)); // Green color
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setRolloverEnabled(true);
        return button;
    }

    // --- Dialogs for CRUD Operations (Patient, Doctor, Appointment, Medical History) ---

    // Base dialog for forms
    private abstract class BaseFormDialog extends JDialog {
        protected DefaultTableModel tableModel;
        protected int id; // -1 for new, actual ID for edit
        protected JTextField[] fields;
        protected JButton saveButton;
        protected JButton cancelButton;

        public BaseFormDialog(JFrame parent, DefaultTableModel tableModel, int id, String title, int fieldCount) {
            super(parent, title, true); // Modal dialog
            this.tableModel = tableModel;
            this.id = id;
            fields = new JTextField[fieldCount];
            setSize(450, 400); // Adjusted general size,
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());
            setResizable(false);
            initComponents();
            setVisible(true);
        }

        protected void addFormField(JPanel panel, String labelText, JTextField field) {
            JPanel fieldPanel = new JPanel(new BorderLayout(5, 5));
            JLabel label = new JLabel(labelText);
            label.setFont(new Font("Inter", Font.PLAIN, 14));
            field.setFont(new Font("Inter", Font.PLAIN, 14));
            fieldPanel.add(label, BorderLayout.WEST);
            fieldPanel.add(field, BorderLayout.CENTER);
            panel.add(fieldPanel);
        }

        protected void createButtons(JPanel buttonPanel) {
            saveButton = createStyledButton("Save");
            cancelButton = createStyledButton("Cancel");

            saveButton.addActionListener(e -> onSave());
            cancelButton.addActionListener(e -> dispose()); // Close dialog

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
        }

        protected abstract void initComponents();
        protected abstract void onSave();
        protected abstract void loadDataForEdit();
    }


    // Patient Form Dialog (Updated based on ERD)
    private class PatientFormDialog extends BaseFormDialog {
        public PatientFormDialog(JFrame parent, DefaultTableModel tableModel, int patientId) {
            super(parent, tableModel, patientId, patientId == -1 ? "Add New Patient" : "Edit Patient", 7); // 7 fields: first, last, dob, gender, address, phone, insurance_info
        }

        @Override
        protected void initComponents() {
            JPanel formPanel = new JPanel(new GridLayout(0, 1, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            fields[0] = new JTextField(); // First Name
            fields[1] = new JTextField(); // Last Name
            fields[2] = new JTextField(); // Date of Birth (YYYY-MM-DD)
            fields[3] = new JTextField(); // Gender
            fields[4] = new JTextField(); // Address
            fields[5] = new JTextField(); // Phone Number
            fields[6] = new JTextField(); // Insurance Info (NEW from ERD)

            addFormField(formPanel, "First Name:", fields[0]);
            addFormField(formPanel, "Last Name:", fields[1]);
            addFormField(formPanel, "Date of Birth (YYYY-MM-DD):", fields[2]);
            addFormField(formPanel, "Gender:", fields[3]);
            addFormField(formPanel, "Address:", fields[4]);
            addFormField(formPanel, "Phone Number:", fields[5]);
            addFormField(formPanel, "Insurance Info:", fields[6]); // NEW field

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            createButtons(buttonPanel);

            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            if (id != -1) {
                loadDataForEdit();
            }
        }

        @Override
        protected void onSave() {
            String firstName = fields[0].getText();
            String lastName = fields[1].getText();
            String dobStr = fields[2].getText();
            String gender = fields[3].getText();
            String address = fields[4].getText();
            String phone = fields[5].getText();
            String insuranceInfo = fields[6].getText(); // NEW

            if (firstName.isEmpty() || lastName.isEmpty() || dobStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "First Name, Last Name, and Date of Birth are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            LocalDate dob;
            try {
                dob = LocalDate.parse(dobStr, DATE_FORMATTER);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Date of Birth format. Please use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            PatientDAO patientDAO = new PatientDAO();
            if (id == -1) { // New Patient
                Patient newPatient = new Patient(firstName, lastName, dob, gender, address, phone, insuranceInfo);
                int generatedId = patientDAO.addPatient(newPatient);
                if (generatedId != -1) {
                    tableModel.addRow(new Object[]{generatedId, firstName, lastName, dob.format(DATE_FORMATTER), gender, address, phone, insuranceInfo});
                    JOptionPane.showMessageDialog(this, "Patient added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add patient to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } else { // Edit Patient
                Patient updatedPatient = new Patient(id, firstName, lastName, dob, gender, address, phone, insuranceInfo);
                boolean success = patientDAO.updatePatient(updatedPatient);

                if (success) {
                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        if ((int) tableModel.getValueAt(i, 0) == id) {
                            tableModel.setValueAt(firstName, i, 1);
                            tableModel.setValueAt(lastName, i, 2);
                            tableModel.setValueAt(dob.format(DATE_FORMATTER), i, 3);
                            tableModel.setValueAt(gender, i, 4);
                            tableModel.setValueAt(address, i, 5);
                            tableModel.setValueAt(phone, i, 6);
                            tableModel.setValueAt(insuranceInfo, i, 7); // NEW
                            break;
                        }
                    }
                    JOptionPane.showMessageDialog(this, "Patient updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update patient in database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            dispose();
        }

        @Override
        protected void loadDataForEdit() {
            PatientDAO patientDAO = new PatientDAO();
            Patient existingPatient = patientDAO.getPatientById(id);

            if (existingPatient != null) {
                fields[0].setText(existingPatient.getFirstName());
                fields[1].setText(existingPatient.getLastName());
                fields[2].setText(existingPatient.getDob() != null ? existingPatient.getDob().format(DATE_FORMATTER) : "");
                fields[3].setText(existingPatient.getGender());
                fields[4].setText(existingPatient.getAddress());
                fields[5].setText(existingPatient.getPhone());
                fields[6].setText(existingPatient.getInsuranceInfo()); // NEW
            } else {
                JOptionPane.showMessageDialog(this, "Could not load patient data.", "Error", JOptionPane.ERROR_MESSAGE);
                dispose();
            }
        }
    }

    // Doctor Form Dialog (Updated based on ERD)
    private class DoctorFormDialog extends BaseFormDialog {
        public DoctorFormDialog(JFrame parent, DefaultTableModel tableModel, int doctorId) {
            super(parent, tableModel, doctorId, doctorId == -1 ? "Add New Doctor" : "Edit Doctor", 4); // 4 fields: first, last, specialization, schedule
        }

        @Override
        protected void initComponents() {
            JPanel formPanel = new JPanel(new GridLayout(0, 1, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            fields[0] = new JTextField(); // First Name
            fields[1] = new JTextField(); // Last Name
            fields[2] = new JTextField(); // Specialization
            fields[3] = new JTextField(); // Schedule (NEW from ERD)

            addFormField(formPanel, "First Name:", fields[0]);
            addFormField(formPanel, "Last Name:", fields[1]);
            addFormField(formPanel, "Specialization:", fields[2]);
            addFormField(formPanel, "Schedule:", fields[3]); // NEW field

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            createButtons(buttonPanel);

            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            if (id != -1) {
                loadDataForEdit();
            }
        }

        @Override
        protected void onSave() {
            String firstName = fields[0].getText();
            String lastName = fields[1].getText();
            String specialization = fields[2].getText();
            String schedule = fields[3].getText(); // NEW

            if (firstName.isEmpty() || lastName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "First Name and Last Name are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            DoctorDAO doctorDAO = new DoctorDAO();
            if (id == -1) {
                Doctor newDoctor = new Doctor(firstName, lastName, specialization, schedule);
                int generatedId = doctorDAO.addDoctor(newDoctor);
                if (generatedId != -1) {
                    tableModel.addRow(new Object[]{generatedId, firstName, lastName, specialization, schedule});
                    JOptionPane.showMessageDialog(this, "Doctor added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add doctor to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                Doctor updatedDoctor = new Doctor(id, firstName, lastName, specialization, schedule);
                boolean success = doctorDAO.updateDoctor(updatedDoctor);
                if (success) {
                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        if ((int) tableModel.getValueAt(i, 0) == id) {
                            tableModel.setValueAt(firstName, i, 1);
                            tableModel.setValueAt(lastName, i, 2);
                            tableModel.setValueAt(specialization, i, 3);
                            tableModel.setValueAt(schedule, i, 4); // NEW
                            break;
                        }
                    }
                    JOptionPane.showMessageDialog(this, "Doctor updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update doctor in database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            dispose();
        }

        @Override
        protected void loadDataForEdit() {
            DoctorDAO doctorDAO = new DoctorDAO();
            Doctor existingDoctor = doctorDAO.getDoctorById(id);
            if (existingDoctor != null) {
                fields[0].setText(existingDoctor.getFirstName());
                fields[1].setText(existingDoctor.getLastName());
                fields[2].setText(existingDoctor.getSpecialization());
                fields[3].setText(existingDoctor.getSchedule()); // NEW
            } else {
                JOptionPane.showMessageDialog(this, "Could not load doctor data.", "Error", JOptionPane.ERROR_MESSAGE);
                dispose();
            }
        }
    }

    // Appointment Form Dialog (Updated based on ERD)
    private class AppointmentFormDialog extends BaseFormDialog {
        public AppointmentFormDialog(JFrame parent, DefaultTableModel tableModel, int appointmentId) {
            super(parent, tableModel, appointmentId, appointmentId == -1 ? "Schedule New Appointment" : "Edit Appointment", 4); // 4 fields: patient_id, doctor_id, appointment_d, status
        }

        @Override
        protected void initComponents() {
            JPanel formPanel = new JPanel(new GridLayout(0, 1, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            fields[0] = new JTextField(); // Patient ID
            fields[1] = new JTextField(); // Doctor ID
            fields[2] = new JTextField(); // Appointment Date (YYYY-MM-DD)
            fields[3] = new JTextField(); // Status

            addFormField(formPanel, "Patient ID:", fields[0]);
            addFormField(formPanel, "Doctor ID:", fields[1]);
            addFormField(formPanel, "Appointment Date (YYYY-MM-DD):", fields[2]);
            addFormField(formPanel, "Status:", fields[3]);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            createButtons(buttonPanel);

            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            if (id != -1) {
                loadDataForEdit();
            }
        }

        @Override
        protected void onSave() {
            String patientIdStr = fields[0].getText();
            String doctorIdStr = fields[1].getText();
            String appointmentDateStr = fields[2].getText();
            String status = fields[3].getText();

            if (patientIdStr.isEmpty() || doctorIdStr.isEmpty() || appointmentDateStr.isEmpty() || status.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int patientId = Integer.parseInt(patientIdStr);
                int doctorId = Integer.parseInt(doctorIdStr);
                LocalDate appointmentDate = LocalDate.parse(appointmentDateStr, DATE_FORMATTER);

                AppointmentDAO appointmentDAO = new AppointmentDAO();
                if (id == -1) {
                    Appointment newAppointment = new Appointment(patientId, doctorId, appointmentDate, status);
                    int generatedId = appointmentDAO.addAppointment(newAppointment);
                    if (generatedId != -1) {
                        tableModel.addRow(new Object[]{generatedId, patientId, doctorId, appointmentDate.format(DATE_FORMATTER), status});
                        JOptionPane.showMessageDialog(this, "Appointment scheduled successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to schedule appointment to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    Appointment updatedAppointment = new Appointment(id, patientId, doctorId, appointmentDate, status);
                    boolean success = appointmentDAO.updateAppointment(updatedAppointment);
                    if (success) {
                        for (int i = 0; i < tableModel.getRowCount(); i++) {
                            if ((int) tableModel.getValueAt(i, 0) == id) {
                                tableModel.setValueAt(patientId, i, 1);
                                tableModel.setValueAt(doctorId, i, 2);
                                tableModel.setValueAt(appointmentDate.format(DATE_FORMATTER), i, 3);
                                tableModel.setValueAt(status, i, 4);
                                break;
                            }
                        }
                        JOptionPane.showMessageDialog(this, "Appointment updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to update appointment in database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Patient ID and Doctor ID must be numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Appointment Date format. Please use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        @Override
        protected void loadDataForEdit() {
            AppointmentDAO appointmentDAO = new AppointmentDAO();
            Appointment existingAppointment = appointmentDAO.getAppointmentById(id);
            if (existingAppointment != null) {
                fields[0].setText(String.valueOf(existingAppointment.getPatientId()));
                fields[1].setText(String.valueOf(existingAppointment.getDoctorId()));
                fields[2].setText(existingAppointment.getAppointmentDate() != null ? existingAppointment.getAppointmentDate().format(DATE_FORMATTER) : "");
                fields[3].setText(existingAppointment.getStatus());
            } else {
                JOptionPane.showMessageDialog(this, "Could not load appointment data.", "Error", JOptionPane.ERROR_MESSAGE);
                dispose();
            }
        }
    }

    // Medical History Form Dialog (No changes in fields from prior version)
    private class MedicalHistoryFormDialog extends BaseFormDialog {
        public MedicalHistoryFormDialog(JFrame parent, DefaultTableModel tableModel, int historyId) {
            super(parent, tableModel, historyId, historyId == -1 ? "Add New Medical Record" : "Edit Medical Record", 5); // 5 fields
        }

        @Override
        protected void initComponents() {
            JPanel formPanel = new JPanel(new GridLayout(0, 1, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            fields[0] = new JTextField(); // Patient ID
            fields[1] = new JTextField(); // Visit Date (YYYY-MM-DD)
            fields[2] = new JTextField(); // Diagnosis
            fields[3] = new JTextField(); // Treatment
            fields[4] = new JTextField(); // Doctor ID

            addFormField(formPanel, "Patient ID:", fields[0]);
            addFormField(formPanel, "Visit Date (YYYY-MM-DD):", fields[1]);
            addFormField(formPanel, "Diagnosis:", fields[2]);
            addFormField(formPanel, "Treatment:", fields[3]);
            addFormField(formPanel, "Doctor ID:", fields[4]);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            createButtons(buttonPanel);

            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);

            if (id != -1) {
                loadDataForEdit();
            }
        }

        @Override
        protected void onSave() {
            String patientIdStr = fields[0].getText();
            String visitDateStr = fields[1].getText();
            String diagnosis = fields[2].getText();
            String treatment = fields[3].getText();
            String doctorIdStr = fields[4].getText();

            if (patientIdStr.isEmpty() || visitDateStr.isEmpty() || diagnosis.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Patient ID, Visit Date, and Diagnosis are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int patientId = Integer.parseInt(patientIdStr);
                LocalDate visitDate = LocalDate.parse(visitDateStr, DATE_FORMATTER);
                Integer doctorId = null;
                if (!doctorIdStr.isEmpty()) {
                    doctorId = Integer.parseInt(doctorIdStr);
                }

                MedicalHistoryDAO medicalHistoryDAO = new MedicalHistoryDAO();
                if (id == -1) {
                    MedicalHistory newHistory = new MedicalHistory(patientId, visitDate, diagnosis, treatment, doctorId);
                    int generatedId = medicalHistoryDAO.addMedicalHistory(newHistory);
                    if (generatedId != -1) {
                        tableModel.addRow(new Object[]{generatedId, patientId, visitDate.format(DATE_FORMATTER), diagnosis, treatment, doctorId});
                        JOptionPane.showMessageDialog(this, "Medical record added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to add medical record to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    MedicalHistory updatedHistory = new MedicalHistory(id, patientId, visitDate, diagnosis, treatment, doctorId);
                    boolean success = medicalHistoryDAO.updateMedicalHistory(updatedHistory);
                    if (success) {
                        for (int i = 0; i < tableModel.getRowCount(); i++) {
                            if ((int) tableModel.getValueAt(i, 0) == id) {
                                tableModel.setValueAt(patientId, i, 1);
                                tableModel.setValueAt(visitDate.format(DATE_FORMATTER), i, 2);
                                tableModel.setValueAt(diagnosis, i, 3);
                                tableModel.setValueAt(treatment, i, 4);
                                tableModel.setValueAt(doctorId, i, 5);
                                break;
                            }
                        }
                        JOptionPane.showMessageDialog(this, "Medical record updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to update medical record in database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Patient ID and Doctor ID (if provided) must be numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Visit Date format. Please use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        @Override
        protected void loadDataForEdit() {
            MedicalHistoryDAO medicalHistoryDAO = new MedicalHistoryDAO();
            MedicalHistory existingHistory = medicalHistoryDAO.getMedicalHistoryById(id);
            if (existingHistory != null) {
                fields[0].setText(String.valueOf(existingHistory.getPatientId()));
                fields[1].setText(existingHistory.getVisitDate() != null ? existingHistory.getVisitDate().format(DATE_FORMATTER) : "");
                fields[2].setText(existingHistory.getDiagnosis());
                fields[3].setText(existingHistory.getTreatment());
                fields[4].setText(existingHistory.getDoctorId() != null ? String.valueOf(existingHistory.getDoctorId()) : "");
            } else {
                JOptionPane.showMessageDialog(this, "Could not load medical history record.", "Error", JOptionPane.ERROR_MESSAGE);
                dispose();
            }
        }
    }


    // Medical History Dialog (for viewing a patient's history) - No major changes
    private class MedicalHistoryDialog extends JDialog {
        private int patientId;
        private String patientName;
        private DefaultTableModel historyTableModel;

        public MedicalHistoryDialog(JFrame parent, int patientId, String patientName) {
            super(parent, "Medical History for " + patientName, true);
            this.patientId = patientId;
            this.patientName = patientName;
            setSize(700, 500);
            setLocationRelativeTo(parent);
            setResizable(true);
            initComponents();
        }

        private void initComponents() {
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            JLabel title = new JLabel("Medical History for " + patientName);
            title.setFont(new Font("Inter", Font.BOLD, 22));
            panel.add(title, BorderLayout.NORTH);

            String[] columnNames = {"ID", "Visit Date", "Diagnosis", "Treatment", "Doctor ID"};
            historyTableModel = new DefaultTableModel(columnNames, 0);
            JTable historyTable = new JTable(historyTableModel);
            historyTable.setFont(new Font("Inter", Font.PLAIN, 14));
            historyTable.setRowHeight(25);
            panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

            MedicalHistoryDAO historyDAO = new MedicalHistoryDAO();
            List<MedicalHistory> patientHistory = historyDAO.getMedicalHistoryByPatientId(patientId);
            for (MedicalHistory mh : patientHistory) {
                historyTableModel.addRow(new Object[]{
                        mh.getId(),
                        mh.getVisitDate() != null ? mh.getVisitDate().format(DATE_FORMATTER) : "",
                        mh.getDiagnosis(),
                        mh.getTreatment(),
                        mh.getDoctorId()
                });
            }


            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton closeButton = createStyledButton("Close");
            closeButton.addActionListener(e -> dispose());
            buttonPanel.add(closeButton);
            panel.add(buttonPanel, BorderLayout.SOUTH);

            add(panel);
            setVisible(true);
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HealthcareApp());
    }
}
