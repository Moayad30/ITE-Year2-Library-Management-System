








import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class LibraryFrame extends JFrame {
    private LibraryService service = new LibraryService();
    private Font mainFont = new Font("Tahoma", Font.PLAIN, 14);

    private JTextField isbnField    = new JTextField(14);
    private JTextField titleField   = new JTextField(18);
    private JTextField authorField  = new JTextField(18);
    private JTextField copiesField  = new JTextField(8);
    private JTable booksTable = createTable();

    private JTextField memberIdField   = new JTextField(12);
    private JTextField memberNameField = new JTextField(18);
    private JComboBox<String> memberTypeCombo = new JComboBox<String>(
            new String[]{Member.STUDENT, Member.GRADUATE});
    private JTable membersTable = createTable();

    private JTextField borrowIsbnField   = new JTextField(12);
    private JTextField borrowMemberField = new JTextField(12);
    private JTextField borrowDaysField   = new JTextField("14", 6);
    private JTable recordsTable = createTable();

    private JTable waitingTable = createTable();

    private JTextField searchField      = new JTextField(14);
    private JTextArea  searchResultArea = new JTextArea(7, 40);

    private JTabbedPane reportTabs     = new JTabbedPane();
    private JTextArea   summaryArea    = new JTextArea();
    private JTable      overdueTable   = createTable();
    private JTable      topReadTable   = createTable();
    private JTable      activeRepTable = createTable();
    private JTable      availTable     = createTable();

    private JLabel statusLabel = new JLabel("جاهز");



    public LibraryFrame() {
        setTitle("Digital Library System - نظام إدارة مكتبة رقمية");
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("الكتب",              buildBooksPanel());
        tabs.addTab("المستعيرون",          buildMembersPanel());
        tabs.addTab("الاستعارة والإرجاع", buildBorrowPanel());
        tabs.addTab("قائمة الانتظار",     buildWaitingPanel());
        tabs.addTab("البحث",              buildSearchPanel());
        tabs.addTab("التقارير",           buildReportsPanel());

        add(tabs, BorderLayout.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        add(statusLabel, BorderLayout.SOUTH);

        applyStyle(this);
        refreshAll();
    }



    private JPanel buildBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        addField(form, 0, "ISBN:", isbnField);
        addField(form, 1, "عنوان الكتاب:", titleField);
        addField(form, 2, "المؤلف:", authorField);
        addField(form, 3, "عدد النسخ:", copiesField);


        JLabel hint = new JLabel("");
        hint.setForeground(new Color(100, 100, 100));
        hint.setFont(mainFont.deriveFont(Font.ITALIC, 11f));
        hint.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton    = new JButton("إضافة");
        JButton updateButton = new JButton("تعديل");
        JButton deleteButton = new JButton("حذف");
        JButton clearButton  = new JButton("تنظيف");
        buttons.add(addButton); buttons.add(updateButton);
        buttons.add(deleteButton); buttons.add(clearButton);

        JPanel north = new JPanel(new BorderLayout(4, 4));
        north.add(form, BorderLayout.CENTER);
        north.add(hint, BorderLayout.NORTH);
        north.add(buttons, BorderLayout.SOUTH);
        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(booksTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> {

            String isbnErr = Validator.validateIsbn(isbnField.getText());
            if (isbnErr != null) { showError(isbnErr); isbnField.requestFocus(); return; }

            String titleErr = Validator.validateTitle(titleField.getText());
            if (titleErr != null) { showError(titleErr); titleField.requestFocus(); return; }

            String authorErr = Validator.validateAuthorName(authorField.getText());
            if (authorErr != null) { showError(authorErr); authorField.requestFocus(); return; }

            String copiesErr = Validator.validateCopiesText(copiesField.getText());
            if (copiesErr != null) { showError(copiesErr); copiesField.requestFocus(); return; }

            int copies = Integer.parseInt(copiesField.getText().trim());
            showSuccess(service.addBook(isbnField.getText(), titleField.getText(),
                    authorField.getText(), copies));
            refreshAll();
        });

        updateButton.addActionListener(e -> {
            String isbnErr = Validator.validateIsbn(isbnField.getText());
            if (isbnErr != null) { showError(isbnErr); isbnField.requestFocus(); return; }

            String titleErr = Validator.validateTitle(titleField.getText());
            if (titleErr != null) { showError(titleErr); titleField.requestFocus(); return; }

            String authorErr = Validator.validateAuthorName(authorField.getText());
            if (authorErr != null) { showError(authorErr); authorField.requestFocus(); return; }

            String copiesErr = Validator.validateCopiesText(copiesField.getText());
            if (copiesErr != null) { showError(copiesErr); copiesField.requestFocus(); return; }

            int copies = Integer.parseInt(copiesField.getText().trim());
            showSuccess(service.updateBook(isbnField.getText().trim(), titleField.getText(),
                    authorField.getText(), copies));
            refreshAll();
        });

        deleteButton.addActionListener(e -> {
            String isbnErr = Validator.validateIsbn(isbnField.getText());
            if (isbnErr != null) { showError(isbnErr); isbnField.requestFocus(); return; }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "هل تريد حذف الكتاب بـ ISBN: " + isbnField.getText().trim() + "؟",
                    "تأكيد الحذف", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;

            showSuccess(service.deleteBook(isbnField.getText().trim()));
            clearBookFields();
            refreshAll();
        });

        clearButton.addActionListener(e -> clearBookFields());

        booksTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && booksTable.getSelectedRow() >= 0) {
                int row = booksTable.getSelectedRow();
                isbnField.setText(valueAt(booksTable, row, 0));
                titleField.setText(valueAt(booksTable, row, 1));
                authorField.setText(valueAt(booksTable, row, 2));
                copiesField.setText(valueAt(booksTable, row, 3));
            }
        });
        return panel;
    }



    private JPanel buildMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        addField(form, 0, " المستعير id:", memberIdField);
        addField(form, 1, "الاسم:", memberNameField);
        addField(form, 2, "النوع:", memberTypeCombo);

        JLabel hint = new JLabel("");
        hint.setForeground(new Color(100, 100, 100));
        hint.setFont(mainFont.deriveFont(Font.ITALIC, 11f));
        hint.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton    = new JButton("إضافة");
        JButton updateButton = new JButton("تعديل");
        JButton deleteButton = new JButton("حذف");
        JButton clearButton  = new JButton("تنظيف");
        buttons.add(addButton); buttons.add(updateButton);
        buttons.add(deleteButton); buttons.add(clearButton);

        JPanel north = new JPanel(new BorderLayout(4, 4));
        north.add(form, BorderLayout.CENTER);
        north.add(hint, BorderLayout.NORTH);
        north.add(buttons, BorderLayout.SOUTH);
        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(membersTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> {
            String idErr = Validator.validateMemberId(memberIdField.getText());
            if (idErr != null) { showError(idErr); memberIdField.requestFocus(); return; }

            String nameErr = Validator.validateMemberName(memberNameField.getText());
            if (nameErr != null) { showError(nameErr); memberNameField.requestFocus(); return; }

            showSuccess(service.addMember(memberIdField.getText(),
                    memberNameField.getText(), selectedMemberType()));
            refreshAll();
        });

        updateButton.addActionListener(e -> {
            String idErr = Validator.validateMemberId(memberIdField.getText());
            if (idErr != null) { showError(idErr); memberIdField.requestFocus(); return; }

            String nameErr = Validator.validateMemberName(memberNameField.getText());
            if (nameErr != null) { showError(nameErr); memberNameField.requestFocus(); return; }

            showSuccess(service.updateMember(memberIdField.getText().trim(),
                    memberNameField.getText(), selectedMemberType()));
            refreshAll();
        });

        deleteButton.addActionListener(e -> {
            String idErr = Validator.validateMemberId(memberIdField.getText());
            if (idErr != null) { showError(idErr); memberIdField.requestFocus(); return; }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "هل تريد حذف المستعير: " + memberIdField.getText().trim() + "؟",
                    "تأكيد الحذف", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;

            showSuccess(service.deleteMember(memberIdField.getText().trim()));
            clearMemberFields();
            refreshAll();
        });

        clearButton.addActionListener(e -> clearMemberFields());

        membersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && membersTable.getSelectedRow() >= 0) {
                int row = membersTable.getSelectedRow();
                memberIdField.setText(valueAt(membersTable, row, 0));
                memberNameField.setText(valueAt(membersTable, row, 1));
                memberTypeCombo.setSelectedItem(valueAt(membersTable, row, 2));
            }
        });
        return panel;
    }



    private JPanel buildBorrowPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        addField(form, 0, "ISBN الكتاب:", borrowIsbnField);
        addField(form, 1, "  id المستعير:", borrowMemberField);
        addField(form, 2, "مدة الاستعارة (أيام):", borrowDaysField);

        JLabel hint = new JLabel();
        hint.setForeground(new Color(100, 100, 100));
        hint.setFont(mainFont.deriveFont(Font.ITALIC, 11f));
        hint.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton borrowButton  = new JButton("استعارة");
        JButton returnButton  = new JButton("إرجاع السجل المحدد");
        JButton refreshButton = new JButton("تحديث");
        buttons.add(borrowButton); buttons.add(returnButton); buttons.add(refreshButton);

        JPanel north = new JPanel(new BorderLayout(4, 4));
        north.add(form, BorderLayout.CENTER);
        north.add(hint, BorderLayout.NORTH);
        north.add(buttons, BorderLayout.SOUTH);
        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(recordsTable), BorderLayout.CENTER);

        borrowButton.addActionListener(e -> {

            String isbnErr = Validator.validateIsbn(borrowIsbnField.getText());
            if (isbnErr != null) { showError(isbnErr); borrowIsbnField.requestFocus(); return; }

            String idErr = Validator.validateMemberId(borrowMemberField.getText());
            if (idErr != null) { showError(idErr); borrowMemberField.requestFocus(); return; }


            String daysErr = Validator.validateBorrowDaysText(borrowDaysField.getText());
            if (daysErr != null) { showError(daysErr); borrowDaysField.requestFocus(); return; }

            int days = Integer.parseInt(borrowDaysField.getText().trim());
            showSuccess(service.borrowBook(borrowIsbnField.getText().trim(),
                    borrowMemberField.getText().trim(), days));
            refreshAll();
        });

        returnButton.addActionListener(e -> {
            int row = recordsTable.getSelectedRow();
            if (row < 0) {
                showError("اختر سجل استعارة من الجدول أولاً بالضغط عليه.");
                return;
            }
            String recordId = valueAt(recordsTable, row, 0);

            String recErr = Validator.validateRecordId(recordId);
            if (recErr != null) { showError(recErr); return; }

            showSuccess(service.returnBook(recordId));
            refreshAll();
        });

        refreshButton.addActionListener(e -> refreshAll());

        recordsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && recordsTable.getSelectedRow() >= 0) {
                int row = recordsTable.getSelectedRow();
                borrowIsbnField.setText(valueAt(recordsTable, row, 1));
                borrowMemberField.setText(valueAt(recordsTable, row, 2));
            }
        });
        return panel;
    }



    private JPanel buildWaitingPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel label = new JLabel("قائمة الانتظار مرتبة حسب الأولوية: GRADUATE (أولوية 2) ثم STUDENT (أولوية 1)");
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        JButton refreshButton = new JButton("تحديث");
        refreshButton.addActionListener(e -> refreshAll());
        JPanel top = new JPanel(new BorderLayout());
        top.add(label, BorderLayout.CENTER);
        top.add(refreshButton, BorderLayout.WEST);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(waitingTable), BorderLayout.CENTER);
        return panel;
    }



    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton searchButton = new JButton("بحث");
        form.add(searchButton);
        form.add(searchField);
        form.add(new JLabel(":ISBN"));

        JLabel infoLabel = new JLabel();
        infoLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        infoLabel.setForeground(new Color(0, 100, 0));
        infoLabel.setFont(mainFont.deriveFont(Font.ITALIC, 12f));

        JPanel topPanel = new JPanel(new BorderLayout(4, 4));
        topPanel.add(form, BorderLayout.NORTH);
        topPanel.add(infoLabel, BorderLayout.SOUTH);

        searchResultArea.setEditable(false);
        searchResultArea.setLineWrap(true);
        searchResultArea.setWrapStyleWord(true);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(searchResultArea), BorderLayout.CENTER);

        searchButton.addActionListener(e -> {
            String searchErr = Validator.validateSearchIsbn(searchField.getText());
            if (searchErr != null) {
                searchResultArea.setText("⚠ " + searchErr);
                searchField.requestFocus();
                return;
            }

            String isbnErr = Validator.validateIsbn(searchField.getText());
            if (isbnErr != null) {
                searchResultArea.setText("⚠ " + isbnErr);
                searchField.requestFocus();
                return;
            }

            Book book = service.getBookByIsbn(searchField.getText().trim());
            if (book == null) {
                searchResultArea.setText("لم يتم العثور على كتاب برقم ISBN: \""
                        + searchField.getText().trim() + "\"\n\n"
                        + "تأكد من صحة الرقم أو تحقق من قائمة الكتب.");
            } else {
                searchResultArea.setText(
                        "✓ تم العثور على الكتاب باستخدام شجرة AVL المتوازنة\n"
                        + "══════════════════════════════\n"
                        + "ISBN:               " + book.getIsbn()            + "\n"
                        + "العنوان:            " + book.getTitle()           + "\n"
                        + "المؤلف:             " + book.getAuthorName()      + "\n"
                        + "إجمالي النسخ:       " + book.getTotalCopies()     + "\n"
                        + "النسخ المتوفرة:     " + book.getAvailableCopies() + "\n"
                        + "النسخ المستعارة:    " + book.getBorrowedCopies()  + "\n"
                        + "مرات الاستعارة:     " + book.getBorrowCount());
            }
        });
        return panel;
    }


    private JPanel buildReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton refreshButton = new JButton("تحديث جميع التقارير");
        refreshButton.addActionListener(e -> refreshAll());
        panel.add(refreshButton, BorderLayout.NORTH);

        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);

        reportTabs.addTab("الملخص العام",     new JScrollPane(summaryArea));
        reportTabs.addTab("كتب متأخرة",       buildOverdueTab());
        reportTabs.addTab("أنشط المستعيرين",  buildTopReadersTab());
        reportTabs.addTab("مستعار حالياً",    buildActiveRecordsTab());
        reportTabs.addTab("أكثر توفراً",      buildMostAvailableTab());

        panel.add(reportTabs, BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane buildOverdueTab()        { return new JScrollPane(overdueTable); }
    private JScrollPane buildTopReadersTab()     { return new JScrollPane(topReadTable); }
    private JScrollPane buildActiveRecordsTab()  { return new JScrollPane(activeRepTable); }
    private JScrollPane buildMostAvailableTab()  { return new JScrollPane(availTable); }



    private void refreshAll() {
        refreshBooksTable();
        refreshMembersTable();
        refreshRecordsTable();
        refreshWaitingTable();
        refreshReports();
    }

    private void refreshReports() {
        summaryArea.setText(service.getSummary());

        DefaultTableModel overdueModel = tableModel(new String[]{
                "رقم السجل", "ISBN", "رقم المستعير", "الاسم", "تاريخ الاستعارة", "يجب الإرجاع قبل"});
        for (BorrowRecord rec : service.getOverdueRecords()) {
            overdueModel.addRow(new Object[]{
                    rec.getRecordId(), rec.getIsbn(), rec.getMemberId(), rec.getMemberName(),
                    rec.formatDate(rec.getBorrowDate()),
                    rec.formatDate(rec.getExpectedReturnDate())});
        }
        overdueTable.setModel(overdueModel);
        decorateTableWarning(overdueTable);

        DefaultTableModel topModel = tableModel(new String[]{
                "رقم المستعير", "الاسم", "النوع", "الاستعارات الحالية", "الحد الأقصى"});
        for (Member m : service.getTopReaders()) {
            topModel.addRow(new Object[]{
                    m.getMemberId(), m.getName(), m.getType(),
                    m.getCurrentBorrows(), m.getMaxBorrows()});
        }
        topReadTable.setModel(topModel);
        decorateTable(topReadTable);

        DefaultTableModel activeModel = tableModel(new String[]{
                "رقم السجل", "ISBN", "رقم المستعير", "الاسم", "تاريخ الاستعارة", "الإرجاع المتوقع"});
        for (BorrowRecord rec : service.getActiveRecordsReport()) {
            activeModel.addRow(new Object[]{
                    rec.getRecordId(), rec.getIsbn(), rec.getMemberId(), rec.getMemberName(),
                    rec.formatDate(rec.getBorrowDate()),
                    rec.formatDate(rec.getExpectedReturnDate())});
        }
        activeRepTable.setModel(activeModel);
        decorateTable(activeRepTable);


        DefaultTableModel availModel = tableModel(new String[]{
                "ISBN", "العنوان", "المؤلف", "المتوفر", "إجمالي النسخ"});
        for (Book b : service.getMostAvailable()) {
            availModel.addRow(new Object[]{
                    b.getIsbn(), b.getTitle(), b.getAuthorName(),
                    b.getAvailableCopies(), b.getTotalCopies()});
        }
        availTable.setModel(availModel);
        decorateTable(availTable);
    }

    private void refreshBooksTable() {
        DefaultTableModel model = tableModel(new String[]{
                "ISBN", "العنوان", "المؤلف", "إجمالي النسخ", "المتوفر", "الاستعارات(طول تاريخ الكتاب)"});
        for (Book book : service.getBooks()) {
            model.addRow(new Object[]{
                    book.getIsbn(), book.getTitle(), book.getAuthorName(),
                    book.getTotalCopies(), book.getAvailableCopies(), book.getBorrowCount()});
        }
        booksTable.setModel(model);
        decorateTable(booksTable);
    }

    private void refreshMembersTable() {
        DefaultTableModel model = tableModel(new String[]{
                "الرقم", "الاسم", "النوع", "الاستعارات الحالية", "الحد الأقصى"});
        for (Member member : service.getMembers()) {
            model.addRow(new Object[]{
                    member.getMemberId(), member.getName(), member.getType(),
                    member.getCurrentBorrows(), member.getMaxBorrows()});
        }
        membersTable.setModel(model);
        decorateTable(membersTable);
    }

    private void refreshRecordsTable() {
        DefaultTableModel model = tableModel(new String[]{
                "رقم السجل", "ISBN", "المستعير", "اسم المستعير", "تاريخ الاستعارة",
                "الإرجاع المتوقع", "الإرجاع الفعلي", "الحالة"});
        for (BorrowRecord record : service.getAllRecords()) {
            model.addRow(new Object[]{
                    record.getRecordId(), record.getIsbn(), record.getMemberId(),
                    record.getMemberName(), record.formatDate(record.getBorrowDate()),
                    record.formatDate(record.getExpectedReturnDate()),
                    record.formatDate(record.getActualReturnDate()), record.getStatus()});
        }
        recordsTable.setModel(model);
        decorateTable(recordsTable);
    }

    private void refreshWaitingTable() {
        DefaultTableModel model = tableModel(new String[]{
                "ISBN", "رقم المستعير", "الاسم", "النوع", "الأولوية", "وقت الطلب"});
        for (WaitingRequest request : service.getWaitingRequests()) {
            model.addRow(new Object[]{
                    request.getIsbn(), request.getMemberId(), request.getMemberName(),
                    request.getMemberType(), request.getPriority(), request.getFormattedDate()});
        }
        waitingTable.setModel(model);
        decorateTable(waitingTable);
    }




    private void addField(JPanel panel, int row, String label, Component field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = row; gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private JTable createTable() {
        JTable table = new JTable();
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        return table;
    }

    private DefaultTableModel tableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void decorateTable(JTable table) {
        table.setFont(mainFont);
        table.getTableHeader().setFont(mainFont.deriveFont(Font.BOLD));
        table.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    private void decorateTableWarning(JTable table) {
        table.setFont(mainFont);
        table.getTableHeader().setFont(mainFont.deriveFont(Font.BOLD));
        table.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected) c.setBackground(new Color(255, 220, 220));
                return c;
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    private void applyStyle(Component component) {
        component.setFont(mainFont);
        component.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        if (component instanceof JTextField)
            ((JTextField) component).setHorizontalAlignment(JTextField.RIGHT);
        if (component instanceof JTextArea) {
            ((JTextArea) component).setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            ((JTextArea) component).setFont(mainFont);
        }
        if (component instanceof java.awt.Container) {
            for (Component child : ((java.awt.Container) component).getComponents())
                applyStyle(child);
        }
    }

    private String selectedMemberType() {
        return String.valueOf(memberTypeCombo.getSelectedItem());
    }

    private String valueAt(JTable table, int row, int column) {
        return String.valueOf(table.getValueAt(row, column));
    }

    private void showError(String message) {
        statusLabel.setText("✗ " + message);
        statusLabel.setForeground(new Color(180, 0, 0));
        JOptionPane.showMessageDialog(this, message, "خطأ في الإدخال",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        if (message != null && (message.contains("غير موجود") || message.contains("لا يمكن")
                || message.contains("موجود مسبقاً") || message.contains("خطأ")
                || message.contains("يجب") || message.contains("أقل من"))) {
            statusLabel.setText("✗ " + message);
            statusLabel.setForeground(new Color(180, 0, 0));
            JOptionPane.showMessageDialog(this, message, "تنبيه", JOptionPane.WARNING_MESSAGE);
        } else {
            statusLabel.setText("✓ " + message);
            statusLabel.setForeground(new Color(0, 120, 0));
            JOptionPane.showMessageDialog(this, message, "نجاح", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearBookFields() {
        isbnField.setText(""); titleField.setText("");
        authorField.setText(""); copiesField.setText("");
        booksTable.clearSelection();
    }

    private void clearMemberFields() {
        memberIdField.setText(""); memberNameField.setText("");
        memberTypeCombo.setSelectedIndex(0);
        membersTable.clearSelection();
    }
}
