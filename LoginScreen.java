package com.mycompany.schoolmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.HashMap;

public class LoginScreen extends JFrame implements ActionListener {

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginBtn;
    private final JButton signUpBtn;

    private static final HashMap<String, String> users = new HashMap<>();
    private static final String USERS_FILE = "users.dat";

    public LoginScreen() {
        setTitle("School Management System - Login");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        loadUsers();
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(230, 240, 250));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        JLabel titleLabel = new JLabel("Welcome to School Management");
        
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.BLACK);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        JPanel userPanel = new JPanel();
        
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBackground(new Color(230, 240, 250));  
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        userPanel.add(userLabel);
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        usernameField.setMaximumSize(new Dimension(250, 35));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        userPanel.add(usernameField);

        mainPanel.add(userPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        JPanel passPanel = new JPanel();
        
        passPanel.setLayout(new BoxLayout(passPanel, BoxLayout.Y_AXIS));
        passPanel.setBackground(new Color(230, 240, 250));
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        passPanel.add(passLabel);
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passwordField.setMaximumSize(new Dimension(250, 35));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passPanel.add(passwordField);

        mainPanel.add(passPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(230, 240, 250));
        btnPanel.setLayout(new GridLayout(1, 2, 20, 0));

        loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginBtn.setPreferredSize(new Dimension(150, 40));
        loginBtn.addActionListener((this));

        signUpBtn = new JButton("Sign Up");
        signUpBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        signUpBtn.setPreferredSize(new Dimension(150, 40));
        signUpBtn.addActionListener((this));

        btnPanel.add(loginBtn);
        btnPanel.add(signUpBtn);

        mainPanel.add(btnPanel);

        add(mainPanel);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (e.getSource() == loginBtn) {
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (users.containsKey(username) && users.get(username).equals(password)) {
                SwingUtilities.invokeLater(() -> new SchoolManagementSystem().setVisible(true));
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        if (e.getSource() == signUpBtn) {
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password to sign up!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (users.containsKey(username)) {
                JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                users.put(username, password);
                saveUsers();
                JOptionPane.showMessageDialog(this, "Account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void loadUsers() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            HashMap<String, String> loaded = (HashMap<String, String>) in.readObject();
            users.putAll(loaded);
        } catch (FileNotFoundException ex) {
        } catch (Exception ex) {
            
            JOptionPane.showMessageDialog(this, "Error loading users!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            out.writeObject(users);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving users!", "Error", JOptionPane.ERROR_MESSAGE);
        }   
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
    }
}
