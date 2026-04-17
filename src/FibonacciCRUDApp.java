import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class FibonacciCRUDApp extends JFrame {
    private JTextField nField, timeField, fibField;
    private JTable dataTable;
    private DefaultTableModel tableModel;
    private List<Record> records = new ArrayList<>();
    private int nextId = 1;

    static class Record {
        int id, nValue;
        double time;
        long fibNumber;

        Record(int id, int nValue, double time, long fibNumber) {
            this.id = id;
            this.nValue = nValue;
            this.time = time;
            this.fibNumber = fibNumber;
        }
    }

    public FibonacciCRUDApp() {
        initUI();
        loadData();
        setupHotkeys();
    }

    private void initUI() {
        setTitle("Fibonacci Performance Logger");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);  // Уменьшил высоту окна
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Кнопки
        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("➕ Добавить");
        JButton deleteBtn = new JButton("🗑 Удалить");
        JButton clearBtn = new JButton("🧹 Очистить");

        addBtn.addActionListener(e -> addRecord());
        deleteBtn.addActionListener(e -> deleteRecord());
        clearBtn.addActionListener(e -> clearFields());

        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        // Поля ввода - сделал компактнее
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 5));  // Уменьшил вертикальный отступ
        inputPanel.setBorder(new TitledBorder("Ввод данных"));
        inputPanel.add(new JLabel("Число N (5-30):"));
        nField = new JTextField();
        inputPanel.add(nField);
        inputPanel.add(new JLabel("Время (сек):"));
        timeField = new JTextField();
        inputPanel.add(timeField);
        inputPanel.add(new JLabel("Получившееся число:"));
        fibField = new JTextField();
        inputPanel.add(fibField);

        // Таблица с маленькими строками
        String[] columns = {"ID", "Число N", "Время (сек)", "Получившееся число"};
        tableModel = new DefaultTableModel(columns, 0);
        dataTable = new JTable(tableModel);

        // Устанавливаем маленькую высоту строк
        dataTable.setRowHeight(22);  // Маленькая высота строк

        // Уменьшаем шрифт в таблице
        dataTable.setFont(new Font("Arial", Font.PLAIN, 11));
        dataTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));

        // Убираем лишние отступы в ячейках
        dataTable.setIntercellSpacing(new Dimension(5, 2));

        // Уменьшаем ширину колонки ID
        dataTable.getColumnModel().getColumn(0).setMaxWidth(50);
        dataTable.getColumnModel().getColumn(0).setMinWidth(50);

        JScrollPane scrollPane = new JScrollPane(dataTable);
        scrollPane.setBorder(new TitledBorder("Сохраненные результаты"));
        scrollPane.getViewport().setBackground(Color.WHITE);

        // Клик по строке
        dataTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = dataTable.getSelectedRow();
                if (row != -1) {
                    nField.setText(tableModel.getValueAt(row, 1).toString());
                    timeField.setText(tableModel.getValueAt(row, 2).toString());
                    fibField.setText(tableModel.getValueAt(row, 3).toString());
                }
            }
        });

        add(buttonPanel, BorderLayout.NORTH);
        add(inputPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        setupValidation();
    }

    private void setupHotkeys() {
        getRootPane().registerKeyboardAction(
                e -> clearFields(),
                KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        getRootPane().registerKeyboardAction(
                e -> deleteRecord(),
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        getRootPane().registerKeyboardAction(
                e -> addRecord(),
                KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void setupValidation() {
        nField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                }
            }
        });

        timeField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '.' && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                }
                if (c == '.' && timeField.getText().contains(".")) {
                    e.consume();
                }
            }
        });

        fibField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                }
            }
        });
    }

    private void addRecord() {
        try {
            int n = Integer.parseInt(nField.getText());
            double time = Double.parseDouble(timeField.getText());
            long fib = Long.parseLong(fibField.getText());

            if (n < 5 || n > 30) {
                JOptionPane.showMessageDialog(this, "Число N должно быть от 5 до 30");
                return;
            }
            if (time <= 0) {
                JOptionPane.showMessageDialog(this, "Время должно быть положительным");
                return;
            }
            if (fib < 0) {
                JOptionPane.showMessageDialog(this, "Число не может быть отрицательным");
                return;
            }

            records.add(new Record(nextId++, n, time, fib));
            loadData();
            clearFields();

            JOptionPane.showMessageDialog(this, "Запись добавлена!");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Заполните все поля числами");
        }
    }

    private void deleteRecord() {
        int row = dataTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите запись для удаления");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Удалить выбранную запись?", "Подтверждение",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(row, 0);
            records.removeIf(r -> r.id == id);
            loadData();
            clearFields();
        }
    }

    private void clearFields() {
        nField.setText("");
        timeField.setText("");
        fibField.setText("");
        dataTable.clearSelection();
        nField.requestFocus();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        for (Record r : records) {
            tableModel.addRow(new Object[]{r.id, r.nValue, r.time, r.fibNumber});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new FibonacciCRUDApp().setVisible(true);
        });
    }
}