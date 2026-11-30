package easteregg;

import java.awt.Color;
import java.awt.Component;
import java.awt.GraphicsDevice;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.function.Supplier;
import javax.swing.*;

final class MiniAppWindow {
    private MiniAppWindow() {
    }

    static void show(Component parent, String title, Supplier<? extends JComponent> content, boolean transparent) {
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        if (owner != null) {
            for (Window child : owner.getOwnedWindows()) {
                if (child instanceof JDialog && child.isShowing() && title.equals(((JDialog) child).getTitle())) {
                    child.toFront();
                    child.requestFocus();
                    return;
                }
            }
        }
        JDialog dialog = new JDialog(owner, title);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel body = new JPanel(new java.awt.BorderLayout());
        JRootPane root = dialog.getRootPane();
        GraphicsDevice screen = dialog.getGraphicsConfiguration().getDevice();
        if (transparent && screen.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)) {
            dialog.setUndecorated(true);
            dialog.setBackground(new Color(0, 0, 0, 0));
            root.setOpaque(false);
            body.setOpaque(false);
        } else {
            body.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        }
        body.add(content.get());
        dialog.setContentPane(body);
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        root.getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                dialog.dispose();
            }
        });
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        if (dialog.isUndecorated()) {
            root.requestFocusInWindow();
        }
    }
}
