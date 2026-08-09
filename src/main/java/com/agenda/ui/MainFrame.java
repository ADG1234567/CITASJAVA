package com.agenda.ui;

import com.agenda.dao.CitaDAO;
import com.agenda.model.Cita;
import com.agenda.model.User;
import com.agenda.session.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EventObject;
import java.util.List;

public class MainFrame extends JFrame {
    private final CitaDAO citaDAO = new CitaDAO();
    private final DefaultTableModel tableModel;
    private final JLabel sessionNameLabel;
    private final JLabel avatarLabel;

    public MainFrame() {
        User user = SessionManager.getCurrentUser();

        setTitle("Agenda App");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(32, 46, 70));
        topBar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel appTitle = new JLabel("Agenda de citas");
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        topBar.add(appTitle, BorderLayout.WEST);

        JPanel sessionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sessionPanel.setOpaque(false);

        avatarLabel = new JLabel();
        avatarLabel.setPreferredSize(new Dimension(40, 40));
        avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        avatarLabel.setOpaque(true);
        avatarLabel.setBackground(new Color(104, 168, 255));
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 2));
        avatarLabel.setText("A");
        avatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sessionPanel.add(avatarLabel);

        sessionNameLabel = new JLabel(user != null ? user.getFullName() : "Usuario");
        sessionNameLabel.setForeground(Color.WHITE);
        sessionNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        sessionPanel.add(sessionNameLabel);

        JButton editUserButton = new JButton("Editar sesión");
        editUserButton.setFocusPainted(false);
        editUserButton.addActionListener(e -> openEditUserDialog());
        sessionPanel.add(editUserButton);

        JButton logoutButton = new JButton("Cerrar sesión");
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> logout());
        sessionPanel.add(logoutButton);

        topBar.add(sessionPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(new EmptyBorder(18, 18, 18, 18));

        JButton createButton = new JButton("Nueva cita");
        createButton.setBackground(new Color(76, 175, 80));
        createButton.setForeground(Color.WHITE);
        createButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createButton.addActionListener(e -> openCreateCitaDialog());
        content.add(createButton, BorderLayout.NORTH);

        String[] columns = {"ID", "Nombre", "Fecha", "Hora", "Comentarios", "Editar", "Eliminar"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5 || column == 6;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(36);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getColumn("Editar").setCellRenderer(new ButtonRenderer("Editar"));
        table.getColumn("Eliminar").setCellRenderer(new ButtonRenderer("Eliminar"));
        table.getColumn("Editar").setCellEditor(new ButtonEditor("Editar", this::editCita));
        table.getColumn("Eliminar").setCellEditor(new ButtonEditor("Eliminar", this::deleteCita));

        JScrollPane scrollPane = new JScrollPane(table);
        content.add(scrollPane, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);

        loadCitas();
        refreshSessionInfo();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logout();
            }
        });
    }

    private void refreshSessionInfo() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }
        sessionNameLabel.setText(user.getFullName());
        String initials = user.getFullName() == null || user.getFullName().isBlank()
                ? "U"
                : user.getFullName().trim().substring(0, 1).toUpperCase();
        avatarLabel.setText(initials);
    }

    private void openEditUserDialog() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }

        JDialog dialog = new JDialog(this, "Editar sesión", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel usernameLabel = new JLabel("Usuario:");
        JTextField usernameField = new JTextField(user.getUsername());
        JLabel nameLabel = new JLabel("Nombre:");
        JTextField nameField = new JTextField(user.getFullName());
        JLabel passwordLabel = new JLabel("Contraseña:");
        JPasswordField passwordField = new JPasswordField(user.getPassword());

        JLabel photoLabel = new JLabel("Ruta de foto:");
        JTextField photoField = new JTextField(user.getProfileImagePath() != null ? user.getProfileImagePath() : "");

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; dialog.add(usernameLabel, gbc);
        gbc.gridx = 1; dialog.add(usernameField, gbc);
        y++;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(nameLabel, gbc);
        gbc.gridx = 1; dialog.add(nameField, gbc);
        y++;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(passwordLabel, gbc);
        gbc.gridx = 1; dialog.add(passwordField, gbc);
        y++;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(photoLabel, gbc);
        gbc.gridx = 1; dialog.add(photoField, gbc);
        y++;

        JButton saveButton = new JButton("Guardar");
        saveButton.addActionListener(e -> {
            String newUsername = usernameField.getText().trim();
            String newName = nameField.getText().trim();
            String newPassword = new String(passwordField.getPassword());
            String newPhoto = photoField.getText().trim();

            if (newUsername.isEmpty() || newPassword.isEmpty() || newName.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Completa todos los campos obligatorios.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            user.setUsername(newUsername);
            user.setPassword(newPassword);
            user.setFullName(newName);
            user.setProfileImagePath(newPhoto.isEmpty() ? null : newPhoto);

            boolean updated = new com.agenda.dao.UserDAO().updateUser(user);
            if (updated) {
                SessionManager.setCurrentUser(user);
                refreshSessionInfo();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Sesión actualizada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog, "No se pudo actualizar la sesión.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2;
        dialog.add(saveButton, gbc);
        dialog.setVisible(true);
    }

    private void openCreateCitaDialog() {
        JDialog dialog = new JDialog(this, "Nueva cita", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nombreLabel = new JLabel("Nombre:");
        JTextField nombreField = new JTextField();
        JLabel fechaLabel = new JLabel("Fecha:");
        JTextField fechaField = new JTextField();
        JLabel horaLabel = new JLabel("Hora:");
        JTextField horaField = new JTextField("09:00");
        JLabel comentariosLabel = new JLabel("Comentarios:");
        JTextArea comentariosArea = new JTextArea(5, 20);
        JScrollPane commentsScroll = new JScrollPane(comentariosArea);

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(nombreLabel, gbc);
        gbc.gridx = 1; dialog.add(nombreField, gbc);
        y++;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(fechaLabel, gbc);
        gbc.gridx = 1; dialog.add(fechaField, gbc);
        y++;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(horaLabel, gbc);
        gbc.gridx = 1; dialog.add(horaField, gbc);
        y++;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(comentariosLabel, gbc);
        gbc.gridx = 1; dialog.add(commentsScroll, gbc);
        y++;

        JButton saveButton = new JButton("Guardar cita");
        saveButton.addActionListener(e -> {
            try {
                String nombre = nombreField.getText().trim();
                String fechaTexto = fechaField.getText().trim();
                String horaTexto = horaField.getText().trim();
                String comentarios = comentariosArea.getText().trim();

                if (nombre.isEmpty() || fechaTexto.isEmpty() || horaTexto.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Nombre, fecha y hora son obligatorios.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Cita cita = new Cita();
                cita.setUserId(SessionManager.getCurrentUser().getId());
                cita.setNombre(nombre);
                cita.setFecha(LocalDate.parse(fechaTexto));
                cita.setHora(LocalTime.parse(horaTexto));
                cita.setComentarios(comentarios);

                boolean ok = citaDAO.insert(cita);
                if (ok) {
                    loadCitas();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Cita creada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "No se pudo guardar la cita.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Verifica el formato de fecha (yyyy-MM-dd) y hora (HH:mm).", "Formato inválido", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; dialog.add(saveButton, gbc);
        dialog.setVisible(true);
    }

    private void loadCitas() {
        tableModel.setRowCount(0);
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }

        List<Cita> citas = citaDAO.findByUserId(user.getId());
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (Cita cita : citas) {
            JButton editButton = new JButton("Editar");
            JButton deleteButton = new JButton("Eliminar");
            editButton.addActionListener(e -> editCita(cita.getId()));
            deleteButton.addActionListener(e -> deleteCita(cita.getId()));

            Object[] row = {
                    cita.getId(),
                    cita.getNombre(),
                    cita.getFecha().format(dateFormatter),
                    cita.getHora().format(timeFormatter),
                    cita.getComentarios() == null ? "" : cita.getComentarios(),
                    editButton,
                    deleteButton
            };
            tableModel.addRow(row);
        }
    }

    private void editCita(int citaId) {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }

        Cita cita = citaDAO.findById(citaId, user.getId());
        if (cita == null) {
            JOptionPane.showMessageDialog(this, "No se encontró la cita.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Editar cita", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nombreField = new JTextField(cita.getNombre());
        JTextField fechaField = new JTextField(cita.getFecha().toString());
        JTextField horaField = new JTextField(cita.getHora().toString());
        JTextArea comentariosArea = new JTextArea(cita.getComentarios() == null ? "" : cita.getComentarios(), 5, 20);
        JScrollPane comentariosScroll = new JScrollPane(comentariosArea);

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; dialog.add(nombreField, gbc);
        y++;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(new JLabel("Fecha:"), gbc);
        gbc.gridx = 1; dialog.add(fechaField, gbc);
        y++;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(new JLabel("Hora:"), gbc);
        gbc.gridx = 1; dialog.add(horaField, gbc);
        y++;
        gbc.gridx = 0; gbc.gridy = y; dialog.add(new JLabel("Comentarios:"), gbc);
        gbc.gridx = 1; dialog.add(comentariosScroll, gbc);
        y++;

        JButton saveButton = new JButton("Guardar cambios");
        saveButton.addActionListener(e -> {
            try {
                cita.setNombre(nombreField.getText().trim());
                cita.setFecha(LocalDate.parse(fechaField.getText().trim()));
                cita.setHora(LocalTime.parse(horaField.getText().trim()));
                cita.setComentarios(comentariosArea.getText().trim());

                if (cita.getNombre().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "El nombre no puede estar vacío.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                boolean updated = citaDAO.update(cita);
                if (updated) {
                    loadCitas();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Cita editada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "No se pudo editar la cita.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Verifica la fecha y hora. Formatos esperados: yyyy-MM-dd y HH:mm.", "Formato inválido", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; dialog.add(saveButton, gbc);
        dialog.setVisible(true);
    }

    private void deleteCita(int citaId) {
        int confirm = JOptionPane.showConfirmDialog(this, "¿Deseas eliminar esta cita?", "Confirmación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }

        boolean deleted = citaDAO.delete(citaId, user.getId());
        if (deleted) {
            loadCitas();
            JOptionPane.showMessageDialog(this, "Cita eliminada.", "Eliminada", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo eliminar la cita.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        SessionManager.logout();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private static class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer(String label) {
            setText(label);
            setOpaque(true);
            setFocusPainted(false);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                                                               boolean isSelected, boolean hasFocus,
                                                               int row, int column) {
            return this;
        }
    }

    private static class ButtonEditor extends AbstractCellEditor implements TableCellEditor, ActionListener {
        private final JButton button;
        private final java.util.function.IntConsumer action;

        public ButtonEditor(String label, java.util.function.IntConsumer action) {
            this.button = new JButton(label);
            this.action = action;
            this.button.addActionListener(this);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            Object idValue = table.getValueAt(row, 0);
            if (idValue instanceof Number number) {
                button.putClientProperty("rowId", number.intValue());
            }
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return null;
        }

        @Override
        public boolean isCellEditable(EventObject e) {
            return true;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            Object maybeId = button.getClientProperty("rowId");
            if (maybeId instanceof Integer id) {
                action.accept(id);
            }
            fireEditingStopped();
        }
    }
}
