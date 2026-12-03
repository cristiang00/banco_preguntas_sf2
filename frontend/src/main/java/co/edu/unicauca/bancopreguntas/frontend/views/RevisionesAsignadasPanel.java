package co.edu.unicauca.bancopreguntas.frontend.views;

import co.edu.unicauca.bancopreguntas.contracts.dto.OpcionDTO;
import co.edu.unicauca.bancopreguntas.contracts.dto.PreguntaDTO;
import co.edu.unicauca.bancopreguntas.frontend.client.ApiClient;
import co.edu.unicauca.bancopreguntas.frontend.client.RevisionItemDTO;
import co.edu.unicauca.bancopreguntas.frontend.utils.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class RevisionesAsignadasPanel extends JPanel {

    private final JTable tablaRevisiones;
    private final DefaultTableModel modelRevisiones;
    private final List<RevisionItemDTO> revisionesActuales = new ArrayList<>();

    private final JComboBox<String> cmbEstado;
    private final JComboBox<String> cmbDificultad;
    private final JTextField txtCompetencia;
    private final JLabel lblPagina;
    private final JButton btnAnterior;
    private final JButton btnSiguiente;
    private int paginaActual = 0;
    private final int tamanoPagina = 10;
    private int totalPaginas = 1;

    public RevisionesAsignadasPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Cabecera y Filtros (HU12)
        JPanel pnlNorte = new JPanel(new BorderLayout(5, 5));
        pnlNorte.setOpaque(false);

        JLabel lblTitulo = new JLabel("Mis Revisiones Asignadas (Rol Revisor)", SwingConstants.CENTER);
        lblTitulo.setFont(UIUtils.FONT_TITLE);
        lblTitulo.setForeground(UIUtils.COLOR_PRIMARY);
        pnlNorte.add(lblTitulo, BorderLayout.NORTH);

        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnlFiltros.setBackground(UIUtils.COLOR_SURFACE);
        pnlFiltros.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtils.COLOR_BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        cmbEstado = new JComboBox<>(
                new String[] { "Todos", "ASIGNADA", "EVALUADA", "APROBADA", "RECHAZADA", "CERRADA_POR_RECHAZO" });
        UIUtils.stylizeTextField(cmbEstado);

        cmbDificultad = new JComboBox<>(new String[] { "Todos", "Bajo", "Medio", "Alto" });
        UIUtils.stylizeTextField(cmbDificultad);

        txtCompetencia = new JTextField(12);
        UIUtils.stylizeTextField(txtCompetencia);

        JButton btnFiltrar = new JButton("Filtrar");
        UIUtils.stylizePrimaryButton(btnFiltrar);
        btnFiltrar.addActionListener(e -> {
            paginaActual = 0;
            cargarDatos();
        });

        JButton btnLimpiar = new JButton("Limpiar");
        UIUtils.stylizeSecondaryButton(btnLimpiar);
        btnLimpiar.addActionListener(e -> {
            cmbEstado.setSelectedIndex(0);
            cmbDificultad.setSelectedIndex(0);
            txtCompetencia.setText("");
            paginaActual = 0;
            cargarDatos();
        });

        pnlFiltros.add(new JLabel("Estado:"));
        pnlFiltros.add(cmbEstado);
        pnlFiltros.add(new JLabel("Dificultad:"));
        pnlFiltros.add(cmbDificultad);
        pnlFiltros.add(new JLabel("Competencia:"));
        pnlFiltros.add(txtCompetencia);
        pnlFiltros.add(btnFiltrar);
        pnlFiltros.add(btnLimpiar);

        pnlNorte.add(pnlFiltros, BorderLayout.SOUTH);
        add(pnlNorte, BorderLayout.NORTH);

        modelRevisiones = new DefaultTableModel(new Object[] {
                "ID Revisión", "ID Pregunta", "Título / Contexto", "Estado Revisión", "Fecha Asignación"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaRevisiones = new JTable(modelRevisiones);
        tablaRevisiones.setRowHeight(32);
        tablaRevisiones.setFont(UIUtils.FONT_REGULAR);
        tablaRevisiones.setSelectionBackground(new Color(219, 234, 254));
        tablaRevisiones.setSelectionForeground(UIUtils.COLOR_TEXT_PRIMARY);
        tablaRevisiones.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tablaRevisiones.getSelectedRow() != -1) {
                    abrirDetallePreguntaRevisor();
                }
            }
        });

        add(new JScrollPane(tablaRevisiones), BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(5, 5));
        panelInferior.setOpaque(false);

        // Controles de Paginación
        JPanel pnlPaginacion = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pnlPaginacion.setOpaque(false);

        btnAnterior = new JButton("< Anterior");
        UIUtils.stylizeSecondaryButton(btnAnterior);
        btnAnterior.addActionListener(e -> {
            if (paginaActual > 0) {
                paginaActual--;
                cargarDatos();
            }
        });

        lblPagina = new JLabel("Página 1 de 1");
        lblPagina.setFont(UIUtils.FONT_SUBTITLE);

        btnSiguiente = new JButton("Siguiente >");
        UIUtils.stylizeSecondaryButton(btnSiguiente);
        btnSiguiente.addActionListener(e -> {
            if (paginaActual < totalPaginas - 1) {
                paginaActual++;
                cargarDatos();
            }
        });

        pnlPaginacion.add(btnAnterior);
        pnlPaginacion.add(lblPagina);
        pnlPaginacion.add(btnSiguiente);
        panelInferior.add(pnlPaginacion, BorderLayout.WEST);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelAcciones.setOpaque(false);

        JButton btnRefrescar = new JButton("Actualizar");
        UIUtils.stylizeSecondaryButton(btnRefrescar);
        btnRefrescar.addActionListener(e -> cargarDatos());

        JButton btnVerPregunta = new JButton("Ver Pregunta");
        UIUtils.stylizeSecondaryButton(btnVerPregunta);
        btnVerPregunta.addActionListener(e -> abrirDetallePreguntaRevisor());

        JButton btnEvaluar = new JButton("Evaluar / Emitir Decisión");
        UIUtils.stylizePrimaryButton(btnEvaluar);
        btnEvaluar.addActionListener(e -> abrirDialogoEvaluacion());

        panelAcciones.add(btnRefrescar);
        panelAcciones.add(btnVerPregunta);
        panelAcciones.add(btnEvaluar);
        panelInferior.add(panelAcciones, BorderLayout.EAST);

        add(panelInferior, BorderLayout.SOUTH);
    }

    @SuppressWarnings("unchecked")
    public void cargarDatos() {
        SwingUtilities.invokeLater(() -> {
            try {
                String estado = (String) cmbEstado.getSelectedItem();
                String dificultad = (String) cmbDificultad.getSelectedItem();
                String competencia = txtCompetencia.getText().trim();

                java.util.Map<String, Object> pageData = ApiClient.getInstance().listarRevisionesAsignadasPaginado(
                        paginaActual, tamanoPagina, estado, dificultad, competencia);
                List<RevisionItemDTO> lista = (List<RevisionItemDTO>) pageData.getOrDefault("content", java.util.Collections.emptyList());
                Number totalPagesNum = (Number) pageData.getOrDefault("totalPages", 1);
                Number totalElemsNum = (Number) pageData.getOrDefault("totalElements", lista.size());

                revisionesActuales.clear();
                revisionesActuales.addAll(lista);

                totalPaginas = Math.max(1, totalPagesNum.intValue());
                lblPagina.setText("Página " + (paginaActual + 1) + " de " + totalPaginas
                        + " (" + totalElemsNum.longValue() + " total)");
                btnAnterior.setEnabled(paginaActual > 0);
                btnSiguiente.setEnabled(paginaActual < totalPaginas - 1);

                modelRevisiones.setRowCount(0);
                for (RevisionItemDTO r : lista) {
                    modelRevisiones.addRow(new Object[] {
                            r.getId(),
                            r.getPreguntaId(),
                            r.getContexto() != null ? r.getContexto() : r.getTituloPregunta(),
                            r.getEstadoRevision(),
                            r.getFechaAsignacion()
                    });
                }
            } catch (Exception ex) {
                UIUtils.showFriendlyError(this, ex, "cargar tus revisiones asignadas");
            }
        });
    }

    static boolean esRevisionFinalizada(String estado) {
        return "APROBADA".equalsIgnoreCase(estado)
                || "RECHAZADA".equalsIgnoreCase(estado)
                || "CERRADA_POR_RECHAZO".equalsIgnoreCase(estado);
    }

    private RevisionItemDTO obtenerRevisionSeleccionada() {
        int row = tablaRevisiones.getSelectedRow();
        if (row == -1 || row >= revisionesActuales.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione una revisión de la tabla.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return revisionesActuales.get(row);
    }

    private PreguntaDTO cargarPreguntaCompleta(RevisionItemDTO rev) {
        try {
            return ApiClient.getInstance().obtenerPregunta(rev.getPreguntaId());
        } catch (Exception ex) {
            UIUtils.showFriendlyError(this, ex, "cargar el detalle de la pregunta #" + rev.getPreguntaId());
            return null;
        }
    }

    private void abrirDetallePreguntaRevisor() {
        RevisionItemDTO rev = obtenerRevisionSeleccionada();
        if (rev == null) return;

        PreguntaDTO pregunta = cargarPreguntaCompleta(rev);
        if (pregunta == null) return;

        JDialog detalleDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Pregunta #" + pregunta.getId() + " - Revisión #" + rev.getId(), true);
        detalleDialog.setSize(720, 620);
        detalleDialog.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(UIUtils.COLOR_BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTitulo = new JLabel("Pregunta #" + pregunta.getId() + " (Versión " + pregunta.getVersion() + ")");
        lblTitulo.setFont(UIUtils.FONT_TITLE);
        lblTitulo.setForeground(UIUtils.COLOR_PRIMARY);

        JLabel lblEstadoRev = new JLabel(" Revisión: " + rev.getEstadoRevision() + " ");
        lblEstadoRev.setFont(UIUtils.FONT_SUBTITLE);
        lblEstadoRev.setOpaque(true);
        lblEstadoRev.setBackground(new Color(224, 231, 255));
        lblEstadoRev.setForeground(new Color(67, 56, 202));
        lblEstadoRev.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        header.add(lblTitulo, BorderLayout.WEST);
        header.add(lblEstadoRev, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        root.add(construirPanelDetallePregunta(pregunta), BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        pnlBtns.setOpaque(false);

        JButton btnEvaluarAhora = new JButton("Evaluar Pregunta");
        UIUtils.stylizePrimaryButton(btnEvaluarAhora);
        boolean finalizada = esRevisionFinalizada(rev.getEstadoRevision());
        btnEvaluarAhora.setEnabled(!finalizada);
        if (finalizada) {
            btnEvaluarAhora.setToolTipText("Esta revisión ya fue finalizada (" + rev.getEstadoRevision() + ")");
        }
        btnEvaluarAhora.addActionListener(e -> {
            detalleDialog.dispose();
            abrirDialogoEvaluacion(rev, pregunta);
        });

        JButton btnCerrar = new JButton("Cerrar");
        UIUtils.stylizeSecondaryButton(btnCerrar);
        btnCerrar.addActionListener(e -> detalleDialog.dispose());

        pnlBtns.add(btnEvaluarAhora);
        pnlBtns.add(btnCerrar);
        root.add(pnlBtns, BorderLayout.SOUTH);

        detalleDialog.setContentPane(root);
        detalleDialog.setVisible(true);
    }

    static JScrollPane construirPanelDetallePregunta(PreguntaDTO pregunta) {
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(UIUtils.COLOR_SURFACE);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        int y = 0;
        addReadOnlyRow(infoPanel, gbc, y++, "Competencia / Tema:",
                safeText(pregunta.getCompetencia()) + "  |  " + safeText(pregunta.getTema()) + " / " + safeText(pregunta.getSubtema()));
        addReadOnlyRow(infoPanel, gbc, y++, "Dificultad / Versión:",
                safeText(pregunta.getNivelDificultad()) + "  |  v" + pregunta.getVersion()
                        + (pregunta.getAutorNombre() != null ? "  |  Autor: " + pregunta.getAutorNombre() : ""));
        addReadOnlyRow(infoPanel, gbc, y++, "Contexto / Enunciado:", safeText(pregunta.getContexto()));
        addReadOnlyRow(infoPanel, gbc, y++, "Pregunta Directa:", safeText(pregunta.getPreguntaDirecta()));

        StringBuilder sbOpciones = new StringBuilder();
        if (pregunta.getOpciones() != null && !pregunta.getOpciones().isEmpty()) {
            for (OpcionDTO op : pregunta.getOpciones()) {
                boolean esCorrecta = op.getClave() != null
                        && op.getClave().equalsIgnoreCase(pregunta.getRespuestaCorrecta());
                sbOpciones.append(op.getClave()).append(") ").append(safeText(op.getTexto()))
                        .append(esCorrecta ? "  [Respuesta Correcta]" : "").append("\n");
            }
        }
        addReadOnlyRow(infoPanel, gbc, y++, "Opciones de Respuesta:", sbOpciones.toString().trim());
        addReadOnlyRow(infoPanel, gbc, y++, "Respuesta Correcta:", safeText(pregunta.getRespuestaCorrecta()));
        addReadOnlyRow(infoPanel, gbc, y++, "Justificación:", safeText(pregunta.getJustificacion()));
        addReadOnlyRow(infoPanel, gbc, y++, "Bibliografía:", safeText(pregunta.getBibliografia()));

        JScrollPane scroll = new JScrollPane(infoPanel);
        scroll.setBorder(BorderFactory.createLineBorder(UIUtils.COLOR_BORDER));
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    private static void addReadOnlyRow(JPanel panel, GridBagConstraints gbc, int row, String label, String text) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.24;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIUtils.FONT_SUBTITLE);
        lbl.setForeground(UIUtils.COLOR_TEXT_PRIMARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.76;
        JTextArea area = new JTextArea(text);
        area.setFont(UIUtils.FONT_REGULAR);
        area.setForeground(UIUtils.COLOR_TEXT_PRIMARY);
        area.setWrapStyleWord(true);
        area.setLineWrap(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 4));
        panel.add(area, gbc);
    }

    private static String safeText(String value) {
        return value != null ? value : "";
    }

    private void abrirDialogoEvaluacion() {
        RevisionItemDTO rev = obtenerRevisionSeleccionada();
        if (rev == null) return;
        abrirDialogoEvaluacion(rev, null);
    }

    private void abrirDialogoEvaluacion(RevisionItemDTO rev, PreguntaDTO preguntaPrecargada) {
        String estadoActual = rev.getEstadoRevision();
        if (esRevisionFinalizada(estadoActual)) {
            JOptionPane.showMessageDialog(this,
                    "Esta revisión ya ha sido finalizada con estado: " + estadoActual + ".",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        PreguntaDTO pregunta = preguntaPrecargada;
        if (pregunta == null) {
            try {
                pregunta = ApiClient.getInstance().obtenerPregunta(rev.getPreguntaId());
            } catch (Exception ignored) {
                // Si no responde temporalmente, continúa mostrando el contexto resumido de la revisión
            }
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Evaluación de Pregunta #" + rev.getPreguntaId(), true);
        dialog.setSize(760, 680);
        dialog.setMinimumSize(new Dimension(620, 560));
        dialog.setLocationRelativeTo(this);

        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        pnl.setBackground(UIUtils.COLOR_BACKGROUND);

        JLabel lblD = new JLabel("Evaluación de Pregunta #" + rev.getPreguntaId() + " — Criterios y Decisión", SwingConstants.CENTER);
        lblD.setFont(UIUtils.FONT_TITLE);
        lblD.setForeground(UIUtils.COLOR_PRIMARY);
        pnl.add(lblD, BorderLayout.NORTH);

        JPanel pnlFormEval = new JPanel(new BorderLayout(8, 8));
        pnlFormEval.setBackground(UIUtils.COLOR_SURFACE);
        pnlFormEval.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtils.COLOR_BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JPanel pnlChecks = new JPanel(new GridLayout(3, 1, 4, 4));
        pnlChecks.setOpaque(false);
        JCheckBox chkPedagogico = new JCheckBox("Cumple Criterio Pedagógico y Curricular", true);
        chkPedagogico.setOpaque(false);
        chkPedagogico.setFont(UIUtils.FONT_REGULAR);
        JCheckBox chkTecnico = new JCheckBox("Cumple Criterio Técnico y Respuesta Correcta Única", true);
        chkTecnico.setOpaque(false);
        chkTecnico.setFont(UIUtils.FONT_REGULAR);
        JCheckBox chkRedaccion = new JCheckBox("Redacción Clara y Sin Ambigüedades", true);
        chkRedaccion.setOpaque(false);
        chkRedaccion.setFont(UIUtils.FONT_REGULAR);
        pnlChecks.add(chkPedagogico);
        pnlChecks.add(chkTecnico);
        pnlChecks.add(chkRedaccion);

        JPanel pnlObs = new JPanel(new BorderLayout(4, 6));
        pnlObs.setOpaque(false);
        JLabel lblObs = new JLabel("Observaciones / Retroalimentación (Obligatorio en Rechazo):");
        lblObs.setFont(UIUtils.FONT_SUBTITLE);
        JTextArea txtObs = new JTextArea(4, 30);
        txtObs.setLineWrap(true);
        txtObs.setWrapStyleWord(true);
        UIUtils.stylizeTextField(txtObs);
        pnlObs.add(lblObs, BorderLayout.NORTH);
        pnlObs.add(new JScrollPane(txtObs), BorderLayout.CENTER);

        pnlFormEval.add(pnlChecks, BorderLayout.NORTH);
        pnlFormEval.add(pnlObs, BorderLayout.CENTER);

        if (pregunta != null) {
            JScrollPane detalleScroll = construirPanelDetallePregunta(pregunta);
            JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, detalleScroll, pnlFormEval);
            split.setResizeWeight(0.55);
            split.setDividerSize(6);
            split.setBorder(null);
            pnl.add(split, BorderLayout.CENTER);
        } else {
            JPanel resumenFallback = new JPanel(new BorderLayout(5, 5));
            resumenFallback.setOpaque(false);
            JTextArea txtContexto = new JTextArea(rev.getContexto() != null ? rev.getContexto() : safeText(rev.getTituloPregunta()));
            txtContexto.setLineWrap(true);
            txtContexto.setWrapStyleWord(true);
            txtContexto.setEditable(false);
            txtContexto.setBorder(BorderFactory.createTitledBorder("Contexto de la Pregunta"));
            resumenFallback.add(new JScrollPane(txtContexto), BorderLayout.NORTH);
            resumenFallback.add(pnlFormEval, BorderLayout.CENTER);
            pnl.add(resumenFallback, BorderLayout.CENTER);
        }

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        pnlBtns.setOpaque(false);

        JButton btnAprobar = new JButton("Aprobar Pregunta");
        btnAprobar.setBackground(UIUtils.COLOR_SUCCESS);
        btnAprobar.setForeground(Color.WHITE);
        btnAprobar.setFont(UIUtils.FONT_SUBTITLE);
        btnAprobar.setOpaque(true);
        btnAprobar.setBorderPainted(false);
        btnAprobar.setFocusPainted(false);
        btnAprobar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAprobar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btnAprobar.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(dialog,
                    "¿Confirma la APROBACIÓN de la pregunta #" + rev.getPreguntaId() + "?", "Confirmar Aprobación",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    String obs = txtObs.getText().trim();
                    double calif = calcularCalificacion(chkPedagogico, chkTecnico, chkRedaccion);
                    String comentarioEval = obs.isEmpty() ? "Cumple todos los criterios pedagógicos y técnicos." : obs;
                    ApiClient.getInstance().registrarEvaluacion(rev.getId(),
                            "Evaluación Integral (Pedagógico, Técnico, Redacción)", calif, comentarioEval,
                            obs.isEmpty() ? java.util.Collections.emptyList() : List.of(obs));
                    ApiClient.getInstance().emitirDecision(rev.getId(), "APROBADA", comentarioEval);
                    JOptionPane.showMessageDialog(dialog, "Pregunta aprobada exitosamente.", "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    cargarDatos();
                } catch (Exception ex) {
                    UIUtils.showFriendlyError(dialog, ex, "registrar la aprobación");
                }
            }
        });

        JButton btnRechazar = new JButton("Rechazar Pregunta");
        btnRechazar.setBackground(UIUtils.COLOR_ERROR);
        btnRechazar.setForeground(Color.WHITE);
        btnRechazar.setFont(UIUtils.FONT_SUBTITLE);
        btnRechazar.setOpaque(true);
        btnRechazar.setBorderPainted(false);
        btnRechazar.setFocusPainted(false);
        btnRechazar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRechazar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btnRechazar.addActionListener(e -> {
            String obs = txtObs.getText().trim();
            if (obs.isEmpty()) {
                txtObs.setBorder(UIUtils.BORDER_ERROR);
                JOptionPane.showMessageDialog(dialog,
                        "Debe ingresar observaciones detalladas que justifiquen el rechazo de la pregunta.",
                        "Validación Requerida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(dialog,
                    "¿Confirma el RECHAZO de la pregunta #" + rev.getPreguntaId() + "?", "Confirmar Rechazo",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    double calif = calcularCalificacion(chkPedagogico, chkTecnico, chkRedaccion);
                    ApiClient.getInstance().registrarEvaluacion(rev.getId(),
                            "Evaluación Integral (Pedagógico, Técnico, Redacción)", calif, obs, List.of());
                    ApiClient.getInstance().emitirDecision(rev.getId(), "RECHAZADA", obs);
                    JOptionPane.showMessageDialog(dialog, "Pregunta rechazada con observaciones registradas.", "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    cargarDatos();
                } catch (Exception ex) {
                    UIUtils.showFriendlyError(dialog, ex, "registrar el rechazo");
                }
            }
        });

        JButton btnCancelar = new JButton("Cancelar");
        UIUtils.stylizeSecondaryButton(btnCancelar);
        btnCancelar.addActionListener(e -> dialog.dispose());

        pnlBtns.add(btnAprobar);
        pnlBtns.add(btnRechazar);
        pnlBtns.add(btnCancelar);

        pnl.add(pnlBtns, BorderLayout.SOUTH);
        dialog.setContentPane(pnl);
        dialog.setVisible(true);
    }

    private static double calcularCalificacion(JCheckBox... criterios) {
        int cumplidos = 0;
        for (JCheckBox chk : criterios) {
            if (chk.isSelected()) cumplidos++;
        }
        return Math.round(((double) cumplidos / criterios.length) * 50.0) / 10.0;
    }
}
