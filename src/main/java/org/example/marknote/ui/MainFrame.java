package org.example.marknote.ui;

import com.formdev.flatlaf.FlatLightLaf;
import org.example.marknote.controller.NoteController;
import org.example.marknote.model.Note;
import org.example.marknote.util.MarkdownRenderer;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {
    private final NoteController controller;
    private Note currentNote;
    private JList<Note> noteList;
    private DefaultListModel<Note> noteListModel;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JToggleButton modeToggle;
    private JTextArea editor;
    private JTextPane preview;
    private boolean isUpdating = false;

    public MainFrame() {
        this.controller = new NoteController();
        this.currentNote = controller.createNewNote();
        
        initComponents();
        setupLayout();
        setupListeners();
        
        refreshNoteList();
        
        // Load first note if available and set to preview mode
        if (noteListModel.getSize() > 0) {
            Note firstNote = noteListModel.getElementAt(0);
            loadNote(firstNote);
            modeToggle.setSelected(true);
            toggleMode();
        } else {
            updatePreview();
        }
    }

    private void initComponents() {
        setTitle("MarkNote - Untitled");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        editor = new JTextArea();
        editor.setFont(new Font("Monospaced", Font.PLAIN, 14));
        editor.setLineWrap(true);
        editor.setWrapStyleWord(true);
        editor.setMargin(new Insets(10, 10, 10, 10));

        preview = new JTextPane();
        preview.setEditable(false);
        preview.setMargin(new Insets(10, 10, 10, 10));
        
        noteListModel = new DefaultListModel<>();
        noteList = new JList<>(noteListModel);
        noteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        noteList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Note note) {
                    String title = note.getTitle();
                    if (title == null || title.isEmpty()) title = "Untitled";
                    label.setText(title);
                }
                label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                return label;
            }
        });
        
        noteList.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int index = noteList.locationToIndex(e.getPoint());
                if (index != -1 && noteList.getCellBounds(index, index).contains(e.getPoint())) {
                    noteList.setToolTipText(noteListModel.getElementAt(index).getTitle());
                } else {
                    noteList.setToolTipText(null);
                }
            }
        });
    }

    private void setupLayout() {
        // Sidebar
        JLayeredPane sidebarLayer = new JLayeredPane();
        
        JButton newBtn = new JButton("New Note");
        newBtn.addActionListener(e -> createNewNote());
        newBtn.setToolTipText("Create New Note");
        newBtn.putClientProperty("JButton.buttonType", "roundRect");
        newBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        newBtn.setPreferredSize(new Dimension(180, 40));
        
        JScrollPane listScrollPane = new JScrollPane(noteList);
        listScrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        sidebarLayer.add(listScrollPane, JLayeredPane.DEFAULT_LAYER);
        sidebarLayer.add(newBtn, JLayeredPane.PALETTE_LAYER);
        
        sidebarLayer.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = sidebarLayer.getWidth();
                int h = sidebarLayer.getHeight();
                listScrollPane.setBounds(0, 0, w, h);
                
                int padding = 20;
                int btnWidth = w - (padding * 2);
                int btnHeight = 40;
                newBtn.setSize(btnWidth, btnHeight);
                newBtn.setLocation(padding, h - btnHeight - padding);
            }
        });

        // Content Area
        JLayeredPane contentLayer = new JLayeredPane();
        
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 5));
        contentPanel.add(new JScrollPane(editor), "EDIT");
        contentPanel.add(new JScrollPane(preview), "PREVIEW");
        
        JButton saveBtn = createRoundedButton("\uD83D\uDCBE", "Save"); // Floppy disk
        saveBtn.addActionListener(e -> saveNote());
        saveBtn.setSize(50, 50);
        
        modeToggle = new JToggleButton("\uD83D\uDC41"); // Eye
        modeToggle.setToolTipText("Toggle Preview");
        modeToggle.putClientProperty("JButton.buttonType", "roundRect");
        modeToggle.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        modeToggle.addActionListener(e -> toggleMode());
        modeToggle.setSize(50, 50);
        
        contentLayer.add(contentPanel, JLayeredPane.DEFAULT_LAYER);
        contentLayer.add(saveBtn, JLayeredPane.PALETTE_LAYER);
        contentLayer.add(modeToggle, JLayeredPane.PALETTE_LAYER);
        
        contentLayer.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = contentLayer.getWidth();
                int h = contentLayer.getHeight();
                contentPanel.setBounds(0, 0, w, h);
                
                int padding = 20;
                int gap = 10;
                
                modeToggle.setLocation(w - modeToggle.getWidth() - padding, h - modeToggle.getHeight() - padding);
                saveBtn.setLocation(w - modeToggle.getWidth() - padding - gap - saveBtn.getWidth(), h - saveBtn.getHeight() - padding);
            }
        });

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, 
                sidebarLayer, contentLayer);
        mainSplit.setDividerLocation(200);

        add(mainSplit, BorderLayout.CENTER);
    }
    
    private JButton createRoundedButton(String text, String tooltip) {
        JButton btn = new JButton(text);
        btn.setToolTipText(tooltip);
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        return btn;
    }

    private void setupListeners() {
        editor.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateContent(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateContent(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateContent(); }
        });
        
        editor.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (currentNote.isModified()) {
                    saveNoteSilent();
                }
            }
        });
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (currentNote.isModified()) {
                    saveNoteSilent();
                }
            }
        });
        
        noteList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Note selected = noteList.getSelectedValue();
                if (selected != null && selected != currentNote) {
                    loadNote(selected);
                }
            }
        });
    }

    private void toggleMode() {
        if (modeToggle.isSelected()) {
            updatePreview();
            cardLayout.show(contentPanel, "PREVIEW");
            modeToggle.setText("✏"); // Pencil
            modeToggle.setToolTipText("Edit Mode");
        } else {
            cardLayout.show(contentPanel, "EDIT");
            modeToggle.setText("\uD83D\uDC41"); // Eye
            modeToggle.setToolTipText("Preview Mode");
        }
    }
    
    private void refreshNoteList() {
        List<Note> notes = controller.searchNotes("");
        noteListModel.clear();
        for (Note note : notes) {
            noteListModel.addElement(note);
        }
    }

    private void updateContent() {
        if (isUpdating) return;
        currentNote.setMarkdown(editor.getText());
        updatePreview();
        updateTitle();
    }

    private void updatePreview() {
        SwingUtilities.invokeLater(() -> MarkdownRenderer.render(preview, currentNote.getMarkdown()));
    }
    
    private void updateTitle() {
        String title = currentNote.getTitle();
        if (title == null || title.isEmpty()) title = "Untitled";
        setTitle("MarkNote - " + title + (currentNote.isModified() ? "*" : ""));
    }

    private void createNewNote() {
        if (currentNote.isModified()) {
            int result = JOptionPane.showConfirmDialog(this, "Save changes?", "Unsaved Changes", JOptionPane.YES_NO_CANCEL_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                saveNote();
            } else if (result == JOptionPane.CANCEL_OPTION) {
                return;
            }
        }
        currentNote = controller.createNewNote();
        isUpdating = true;
        editor.setText("");
        isUpdating = false;
        updatePreview();
        updateTitle();
    }

    private void saveNote() {
        try {
            controller.saveNote(currentNote);
            updateTitle();
            refreshNoteList();
            JOptionPane.showMessageDialog(this, "Note saved!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving note: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void saveNoteSilent() {
        try {
            controller.saveNote(currentNote);
            updateTitle();
            refreshNoteList();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadNote(Note note) {
        if (currentNote.isModified()) {
             int result = JOptionPane.showConfirmDialog(this, "Save changes?", "Unsaved Changes", JOptionPane.YES_NO_CANCEL_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                saveNote();
            } else if (result == JOptionPane.CANCEL_OPTION) {
                // Revert selection if cancelled
                noteList.setSelectedValue(currentNote, true);
                return;
            }
        }
        
        try {
            currentNote = note;
            isUpdating = true;
            editor.setText(currentNote.getMarkdown());
            isUpdating = false;
            updatePreview();
            updateTitle();
            
            // Ensure list selection matches
            if (noteList.getSelectedValue() != currentNote) {
                noteList.setSelectedValue(currentNote, true);
            }
        } catch (Exception e) {
             JOptionPane.showMessageDialog(this, "Error loading note: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
