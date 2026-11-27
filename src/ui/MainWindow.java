package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.ExecutionException;
import model.*;
import service.*;
import easteregg.*;

public class MainWindow extends JFrame {
    private DictionaryService service;
    private JTextField input = new JTextField();
    private JTextArea result = new JTextArea();
    private DefaultListModel<String> suggestions = new DefaultListModel<String>();
    private JList<String> list = new JList<String>(suggestions);
    private JLabel status = new JLabel("Memuat dataset...");

    public MainWindow() {
        setTitle("KamusIN - Indonesian English Dictionary");
        setSize(760, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        build();
        loadData();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel title = new JLabel("KamusIN");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        JLabel sub = new JLabel("Kamus interaktif Bahasa Indonesia – English");
        JPanel head = new JPanel(new GridLayout(2, 1));
        head.add(title);
        head.add(sub);
        JPanel search = new JPanel(new BorderLayout(8, 8));
        search.add(input, BorderLayout.CENTER);
        JButton find = new JButton("Cari");
        search.add(find, BorderLayout.EAST);
        JPanel north = new JPanel(new BorderLayout(8, 12));
        north.add(head, BorderLayout.NORTH);
        north.add(search, BorderLayout.SOUTH);
        root.add(north, BorderLayout.NORTH);
        result.setEditable(false);
        result.setFont(new Font("Arial", Font.PLAIN, 15));
        result.setLineWrap(true);
        result.setWrapStyleWord(true);
        result.setText("Ketik kata bahasa Indonesia, lalu tekan Cari.");
        root.add(new JScrollPane(result), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(8, 5));
        bottom.add(status, BorderLayout.CENTER);
        JButton apps = new JButton("14 Mini Apps ✦");
        bottom.add(apps, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);
        add(root);
        find.addActionListener(e -> search());
        input.addActionListener(e -> search());
        apps.addActionListener(e -> EasterEggs.show(this));
        input.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                suggest();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                suggest();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                suggest();
            }
        });
        list.setVisibleRowCount(5);
        list.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    input.setText(list.getSelectedValue());
                    search();
                }
            }
        });
    }

    private void loadData() {
        File f = new File("resources/kamus-indonesia.jsonl");
        if (!f.exists()) {
            f = new File("resources/kaikki.org-dictionary-Indonesian.jsonl");
        }
        final File data = f;
        status.setText("Mencari dataset di folder resources...");
        new SwingWorker<DictionaryService, Void>() {
            protected DictionaryService doInBackground() throws IOException {
                if (!data.exists())
                    throw new FileNotFoundException("File JSONL tidak ditemukan di resources.");
                DictionaryService loaded = new DictionaryService();
                loaded.load(data);
                return loaded;
            }

            protected void done() {
                try {
                    service = get();
                    status.setText("Dataset siap: " + service.size() + " kata | " + service.getLines()
                            + " baris dibaca");
                } catch (ExecutionException ex) {
                    status.setText("Dataset belum termuat: " + ex.getCause().getMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Pemuatan dataset terhenti.");
                }
            }
        }.execute();
    }

    private void suggest() {
        if (service == null)
            return;
        String q = input.getText().trim();
        if (q.length() < 2)
            return;
        java.util.List<String> s = service.suggestions(q);
        if (!s.isEmpty())
            status.setText("Saran: " + String.join(", ", s.subList(0, Math.min(5, s.size()))));
    }

    private void search() {
        String q = input.getText().trim();
        if (service == null || q.isEmpty())
            return;
        DictionaryEntry e = service.find(q);
        if (e == null) {
            java.util.List<String> s = service.suggestions(q);
            result.setText("Kata '" + q + "' belum ditemukan.\n\nSaran kata:\n" + String.join("\n", s));
        } else
            result.setText(e.toDisplayString());
    }
}
