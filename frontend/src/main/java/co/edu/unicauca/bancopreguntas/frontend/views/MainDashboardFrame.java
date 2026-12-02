package co.edu.unicauca.bancopreguntas.frontend.views;

import co.edu.unicauca.bancopreguntas.contracts.dto.TokenResponseDTO;
import co.edu.unicauca.bancopreguntas.frontend.client.ApiClient;
import co.edu.unicauca.bancopreguntas.frontend.client.NotificacionItemDTO;
import co.edu.unicauca.bancopreguntas.frontend.utils.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.prefs.Preferences;

public class MainDashboardFrame extends JFrame {

    private static final int NOTIFICATION_POLL_INTERVAL_MS = 5000;
    private static final String PREF_LAST_SEEN_PREFIX = "notif_last_seen_id_";

    private final TokenResponseDTO usuario;
    private final JTabbedPane tabbedPane;
    private NotificacionesPanel notificacionesPanel;
    private NotificationTabHeader notifTabHeader;
    private Timer notificationTimer;

    public MainDashboardFrame(TokenResponseDTO usuario) {
        super("Banco de Preguntas Saber Pro - Sistema Distribuido 2.0");
        this.usuario = usuario;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 768);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 600));

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(UIUtils.COLOR_BACKGROUND);

        // Cabecera superior con información del usuario y logout
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(UIUtils.COLOR_SURFACE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIUtils.COLOR_BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        userPanel.setOpaque(false);

        JLabel lblLogo = new JLabel("Saber Pro");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(UIUtils.COLOR_PRIMARY);

        JLabel lblUserInfo = new JLabel("Usuario: " + usuario.getNombreCompleto() + " (" + usuario.getNombreUsuario() + ")");
        lblUserInfo.setFont(UIUtils.FONT_REGULAR);
        lblUserInfo.setForeground(UIUtils.COLOR_TEXT_PRIMARY);

        JLabel lblRoleBadge = new JLabel(" " + usuario.getRol() + " ");
        lblRoleBadge.setFont(UIUtils.FONT_SUBTITLE);
        lblRoleBadge.setOpaque(true);
        lblRoleBadge.setBackground(new Color(224, 231, 255));
        lblRoleBadge.setForeground(new Color(67, 56, 202));
        lblRoleBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        userPanel.add(lblLogo);
        userPanel.add(Box.createHorizontalStrut(15));
        userPanel.add(lblUserInfo);
        userPanel.add(lblRoleBadge);
        headerPanel.add(userPanel, BorderLayout.WEST);

        JButton btnLogout = new JButton("Cerrar Sesión");
        UIUtils.stylizeSecondaryButton(btnLogout);
        btnLogout.addActionListener(e -> {
            detenerMonitorNotificaciones();
            ApiClient.getInstance().logout();
            dispose();
            new LoginFrame().setVisible(true);
        });
        headerPanel.add(btnLogout, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Pestañas dinámicas según el Rol
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIUtils.FONT_SUBTITLE);

        configurarPestanasPorRol();

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(mainPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                detenerMonitorNotificaciones();
            }
        });

        iniciarMonitorNotificaciones();
    }

    private void configurarPestanasPorRol() {
        String role = usuario.getRol() != null ? usuario.getRol().toUpperCase() : "";

        ListarPreguntasPanel listarPreguntasPanel = new ListarPreguntasPanel();
        notificacionesPanel = new NotificacionesPanel(this::marcarNotificacionesComoVistas);
        notifTabHeader = new NotificationTabHeader("Notificaciones");

        if ("AUTOR".equals(role)) {
            CrearPreguntaPanel crearPreguntaPanel = new CrearPreguntaPanel();
            tabbedPane.addTab("Mis Preguntas", listarPreguntasPanel);
            tabbedPane.addTab("Crear Pregunta", crearPreguntaPanel);
            agregarTabNotificaciones();
            listarPreguntasPanel.cargarDatos();

        } else if ("ADMINISTRADOR".equals(role)) {
            AsignarRevisoresPanel asignarRevisoresPanel = new AsignarRevisoresPanel();
            AuditoriaPanel auditoriaPanel = new AuditoriaPanel();
            tabbedPane.addTab("Asignar Revisores", asignarRevisoresPanel);
            tabbedPane.addTab("Banco de Preguntas", listarPreguntasPanel);
            tabbedPane.addTab("Bitácora de Auditoría", auditoriaPanel);
            agregarTabNotificaciones();
            asignarRevisoresPanel.cargarDatos();

        } else if ("REVISOR".equals(role)) {
            RevisionesAsignadasPanel revisionesPanel = new RevisionesAsignadasPanel();
            tabbedPane.addTab("Mis Revisiones Asignadas", revisionesPanel);
            agregarTabNotificaciones();
            revisionesPanel.cargarDatos();

        } else {
            tabbedPane.addTab("Preguntas", listarPreguntasPanel);
            agregarTabNotificaciones();
            listarPreguntasPanel.cargarDatos();
        }

        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected instanceof ListarPreguntasPanel lp) {
                lp.cargarDatos();
            } else if (selected instanceof AsignarRevisoresPanel ap) {
                ap.cargarDatos();
            } else if (selected instanceof RevisionesAsignadasPanel rp) {
                rp.cargarDatos();
            } else if (selected instanceof AuditoriaPanel aup) {
                aup.cargarDatos();
            } else if (selected instanceof NotificacionesPanel np) {
                notifTabHeader.setUnread(false);
                np.cargarDatos();
            }
        });
    }

    private void agregarTabNotificaciones() {
        tabbedPane.addTab("Notificaciones", notificacionesPanel);
        int idx = tabbedPane.indexOfComponent(notificacionesPanel);
        if (idx >= 0) {
            tabbedPane.setTabComponentAt(idx, notifTabHeader);
        }
    }

    private void iniciarMonitorNotificaciones() {
        if (GraphicsEnvironment.isHeadless() || !ApiClient.getInstance().isAuthenticated()) {
            return;
        }
        verificarNotificacionesNuevasAsync();
        notificationTimer = new Timer(NOTIFICATION_POLL_INTERVAL_MS, e -> verificarNotificacionesNuevasAsync());
        notificationTimer.setRepeats(true);
        notificationTimer.start();
    }

    private void detenerMonitorNotificaciones() {
        if (notificationTimer != null) {
            notificationTimer.stop();
            notificationTimer = null;
        }
    }

    private void verificarNotificacionesNuevasAsync() {
        ApiClient client = ApiClient.getInstance();
        String userEmail = client.getCurrentUserEmail();
        if (!client.isAuthenticated() || userEmail == null || userEmail.isBlank()) {
            return;
        }
        new SwingWorker<Long, Void>() {
            @Override
            protected Long doInBackground() throws Exception {
                List<NotificacionItemDTO> lista = client.listarNotificaciones(userEmail);
                long maxId = 0L;
                for (NotificacionItemDTO n : lista) {
                    if (n.getId() != null && n.getId() > maxId) {
                        maxId = n.getId();
                    }
                }
                return maxId;
            }

            @Override
            protected void done() {
                try {
                    long maxId = get();
                    if (tabbedPane.getSelectedComponent() == notificacionesPanel) {
                        marcarNotificacionesComoVistas(maxId);
                    } else {
                        actualizarEstadoBadgeConMaxId(maxId);
                    }
                } catch (Exception ignored) {
                    // Silencioso para no interrumpir la sesión ante microcortes de red
                }
            }
        }.execute();
    }

    void actualizarEstadoBadgeConMaxId(long maxId) {
        long lastSeen = getLastSeenNotificationId();
        notifTabHeader.setUnread(maxId > lastSeen);
    }

    void marcarNotificacionesComoVistas(Long maxId) {
        if (maxId != null && maxId > getLastSeenNotificationId()) {
            saveLastSeenNotificationId(maxId);
        }
        if (notifTabHeader != null) {
            notifTabHeader.setUnread(false);
        }
    }

    boolean isNotificacionBadgeVisible() {
        return notifTabHeader != null && notifTabHeader.isUnread();
    }

    private long getLastSeenNotificationId() {
        String key = buildLastSeenPrefKey();
        return Preferences.userNodeForPackage(MainDashboardFrame.class).getLong(key, 0L);
    }

    private void saveLastSeenNotificationId(long id) {
        String key = buildLastSeenPrefKey();
        Preferences.userNodeForPackage(MainDashboardFrame.class).putLong(key, id);
    }

    private String buildLastSeenPrefKey() {
        String username = (usuario != null && usuario.getNombreUsuario() != null)
                ? usuario.getNombreUsuario().trim().toLowerCase()
                : "anon";
        return PREF_LAST_SEEN_PREFIX + username;
    }

    static class NotificationTabHeader extends JPanel {
        private final JComponent redDot;
        private boolean unread;

        NotificationTabHeader(String titleText) {
            super(new FlowLayout(FlowLayout.CENTER, 6, 2));
            setOpaque(false);

            JLabel lblTitle = new JLabel(titleText);
            lblTitle.setFont(UIUtils.FONT_SUBTITLE);
            lblTitle.setForeground(UIUtils.COLOR_TEXT_PRIMARY);
            add(lblTitle);

            redDot = new JComponent() {
                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(10, 10);
                }

                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(UIUtils.COLOR_ERROR);
                    g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                    g2.dispose();
                }
            };
            redDot.setVisible(false);
            add(redDot);
        }

        void setUnread(boolean unread) {
            this.unread = unread;
            redDot.setVisible(unread);
            revalidate();
            repaint();
        }

        boolean isUnread() {
            return unread;
        }
    }
}
