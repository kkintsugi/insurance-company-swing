package gui;

import controller.DataStorage;
import controller.InsuranceManager;
import model.Policy;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class MainFrame extends JFrame {

    private final InsuranceManager manager;
    private final PersonPanel agentsPanel;
    private final PersonPanel clientsPanel;
    private final PolicyPanel policiesPanel;
    private final RequestsPanel requestsPanel;
    private boolean modified = false;

    public static final String DIRECTORY_PATH = "files";

    public MainFrame(InsuranceManager manager) {
        this.manager = manager;

        setTitle(Policy.COMPANY_NAME);
        setSize(925, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
        setJMenuBar(createMenuBar());

        agentsPanel = new PersonPanel(manager, this, true);
        clientsPanel = new PersonPanel(manager, this, false);
        policiesPanel = new PolicyPanel(manager, this);
        requestsPanel = new RequestsPanel(manager);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Агенти", agentsPanel);
        tabs.addTab("Клієнти", clientsPanel);
        tabs.addTab("Поліси", policiesPanel);
        tabs.addTab("Запити", requestsPanel);
        add(tabs);

        refreshAll();
    }

    private void exitApplication() {
        if (modified) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Є незбережені зміни. Вийти без збереження?",
                    "Підтвердження виходу", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        System.exit(0);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Файл");

        JMenuItem saveItem = new JMenuItem("Зберегти");
        saveItem.addActionListener(e -> saveData());

        JMenuItem loadItem = new JMenuItem("Завантажити");
        loadItem.addActionListener(e -> loadData());

        JMenuItem exitItem = new JMenuItem("Вихід");
        exitItem.addActionListener(e -> exitApplication());

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        return menuBar;
    }

    // Оновлює всі вкладки (викликається після будь-якої зміни даних і після завантаження)
    public void refreshAll() {
        agentsPanel.refresh();
        clientsPanel.refresh();
        policiesPanel.refresh();
        requestsPanel.refresh();
    }

    // Викликається панелями після додавання / зміни / видалення
    public void dataChanged() {
        modified = true;
        refreshAll();
    }

    private void saveData() {
        JFileChooser fileChooser = new JFileChooser(DIRECTORY_PATH);
        fileChooser.setDialogTitle("Зберегти дані у файл");

        // Додаємо фільтр, щоб показувати тільки .txt файли
        fileChooser.setFileFilter(new FileNameExtensionFilter("Текстові файли (*.txt)", "txt"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            Path path = fileToSave.toPath();

            // Якщо користувач не написав розширення .txt, додаємо його автоматично
            if (!path.toString().toLowerCase().endsWith(".txt")) {
                path = Path.of(path + ".txt");
            }

            if (Files.exists(path)) {
                int answer = JOptionPane.showConfirmDialog(this,
                        "Файл уже існує:\n" + path.toAbsolutePath() + "\nПерезаписати?",
                        "Підтвердження перезапису", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (answer != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                DataStorage.save(path, manager);
                modified = false;
                JOptionPane.showMessageDialog(this,
                        "Дані успішно збережено у файл:\n" + path.toAbsolutePath(),
                        "Збереження", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Помилка збереження", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadData() {
        JFileChooser fileChooser = new JFileChooser(DIRECTORY_PATH);
        fileChooser.setDialogTitle("Завантажити дані з файлу");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Текстові файли (*.txt)", "txt"));

        int userSelection = fileChooser.showOpenDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            if (modified) {
                int answer = JOptionPane.showConfirmDialog(this,
                        "Є незбережені зміни. Завантаження замінить поточні дані. Продовжити?",
                        "Підтвердження завантаження", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (answer != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            Path path = fileChooser.getSelectedFile().toPath();

            try {
                DataStorage.load(path, manager);
                modified = false;
                refreshAll(); // Оновлюємо всі вкладки після успішного завантаження
                JOptionPane.showMessageDialog(this,
                        "Дані успішно завантажено з файлу:\n" + path.toAbsolutePath(),
                        "Завантаження", JOptionPane.INFORMATION_MESSAGE);
            } catch (NoSuchFileException _) {
                JOptionPane.showMessageDialog(this,
                        "Файл не знайдено:\n" + path.toAbsolutePath(),
                        "Помилка завантаження", JOptionPane.ERROR_MESSAGE);
            } catch (IOException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this,
                        e.getMessage() + "\nДані не змінено.",
                        "Помилка завантаження", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
