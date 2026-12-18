package dev.anonclient.launcher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public final class LauncherApp {
    private static final Color BG = new Color(13, 11, 19);
    private static final Color PANEL = new Color(27, 23, 38);
    private static final Color PURPLE = new Color(155, 104, 232);
    private static final Color TEXT = new Color(238, 232, 247);
    private File selectedJar;
    private final JLabel fileLabel = new JLabel("Файл клиента не выбран");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LauncherApp().show());
    }

    private void show() {
        JFrame frame = new JFrame("AnonClient Launcher");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(560, 390);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("ANONCLIENT");
        title.setForeground(TEXT);
        title.setFont(new Font("Dialog", Font.BOLD, 27));
        JLabel subtitle = new JLabel("Minecraft 1.21.11  •  Fabric  •  Purple Edition");
        subtitle.setForeground(new Color(175, 160, 194));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setBackground(PANEL);
        center.setBorder(new EmptyBorder(20, 20, 20, 20));
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel section = new JLabel("Установка клиента");
        section.setForeground(TEXT);
        section.setFont(new Font("Dialog", Font.BOLD, 17));
        fileLabel.setForeground(new Color(190, 180, 205));
        fileLabel.setBorder(new EmptyBorder(12, 0, 12, 0));

        JButton choose = button("Выбрать JAR");
        choose.addActionListener(e -> chooseJar(frame));
        JButton install = button("Установить в папку mods");
        install.addActionListener(e -> installJar(frame));
        JButton folder = button("Открыть папку .minecraft");
        folder.addActionListener(e -> openGameFolder(frame));

        center.add(section);
        center.add(fileLabel);
        center.add(choose);
        center.add(Box.createVerticalStrut(8));
        center.add(install);
        center.add(Box.createVerticalStrut(8));
        center.add(folder);
        root.add(center, BorderLayout.CENTER);

        JButton launch = button("Открыть официальный Minecraft Launcher");
        launch.addActionListener(e -> openOfficialLauncher(frame));
        root.add(launch, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setVisible(true);
    }

    private JButton button(String label) {
        JButton b = new JButton(label);
        b.setFocusPainted(false);
        b.setForeground(TEXT);
        b.setBackground(new Color(65, 43, 91));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PURPLE.darker()),
                new EmptyBorder(9, 12, 9, 12)));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    private void chooseJar(JFrame frame) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выбери AnonClient JAR");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Java Archive (*.jar)", "jar"));
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            selectedJar = chooser.getSelectedFile();
            fileLabel.setText(selectedJar.getName());
        }
    }

    private void installJar(JFrame frame) {
        if (selectedJar == null || !selectedJar.isFile()) {
            JOptionPane.showMessageDialog(frame, "Сначала выбери JAR-файл клиента.");
            return;
        }
        try {
            File mods = new File(gameDirectory(), "mods");
            Files.createDirectories(mods.toPath());
            File target = new File(mods, selectedJar.getName());
            Files.copy(selectedJar.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            JOptionPane.showMessageDialog(frame, "AnonClient установлен:\n" + target);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Не удалось установить мод: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openGameFolder(JFrame frame) {
        try {
            File dir = gameDirectory();
            Files.createDirectories(dir.toPath());
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(dir);
            else JOptionPane.showMessageDialog(frame, dir.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Не удалось открыть папку: " + ex.getMessage());
        }
    }

    private void openOfficialLauncher(JFrame frame) {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win")) {
                String local = System.getenv("LOCALAPPDATA");
                File launcher = local == null ? null :
                        new File(local, "Programs/Minecraft Launcher/MinecraftLauncher.exe");
                if (launcher != null && launcher.exists()) new ProcessBuilder(launcher.getAbsolutePath()).start();
                else new ProcessBuilder("cmd", "/c", "start", "", "minecraft://").start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", "-a", "Minecraft").start();
            } else {
                new ProcessBuilder("sh", "-lc", "minecraft-launcher").start();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                    "Не удалось автоматически открыть лаунчер. Запусти Minecraft Launcher вручную.\n" + ex.getMessage());
        }
    }

    private File gameDirectory() {
        String home = System.getProperty("user.home");
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) return new File(System.getenv("APPDATA"), ".minecraft");
        if (os.contains("mac")) return new File(home, "Library/Application Support/minecraft");
        return new File(home, ".minecraft");
    }
}
