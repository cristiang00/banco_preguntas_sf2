package co.edu.unicauca.bancopreguntas.frontend.views;

import co.edu.unicauca.bancopreguntas.contracts.dto.OpcionDTO;
import co.edu.unicauca.bancopreguntas.contracts.dto.PreguntaDTO;
import co.edu.unicauca.bancopreguntas.frontend.client.ApiClient;
import co.edu.unicauca.bancopreguntas.frontend.client.ApiException;
import co.edu.unicauca.bancopreguntas.frontend.utils.QuestionFormSupport;
import co.edu.unicauca.bancopreguntas.frontend.utils.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CrearPreguntaPanel extends JPanel {

    private final JTextArea txtContexto;
    private final JTextArea txtPreguntaDirecta;
    private final JTextField txtOpcionA;
    private final JTextField txtOpcionB;
    private final JTextField txtOpcionC;
    private final JTextField txtOpcionD;
    private final JComboBox<String> cmbRespuestaCorrecta;
    private final JTextArea txtJustificacion;
    private final JTextArea txtBibliografia;
    private final JComboBox<String> cmbCompetencia;
    private final JComboBox<String> cmbTema;
    private final JComboBox<String> cmbSubtema;
    private final JComboBox<String> cmbDificultad;

    private final QuestionFormSupport formSupport = new QuestionFormSupport();

    private final JPanel bannerPanel;
    private final JLabel bannerLabel;
    private final JButton btnGuardar;
    private final JButton btnLimpiar;

    public CrearPreguntaPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIUtils.COLOR_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Banner de retroalimentación (para éxito o errores generales no asociados a un campo)
        bannerPanel = new JPanel(new BorderLayout());
        bannerPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        bannerLabel = new JLabel("", SwingConstants.LEFT);
        bannerLabel.setFont(UIUtils.FONT_SUBTITLE);
        bannerPanel.add(bannerLabel, BorderLayout.CENTER);
        bannerPanel.setVisible(false);

        JLabel lblTitulo = new JLabel("Crear Nueva Pregunta (Borrador)", SwingConstants.CENTER);
        lblTitulo.setFont(UIUtils.FONT_TITLE);
        lblTitulo.setForeground(UIUtils.COLOR_PRIMARY);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setOpaque(false);
        topPanel.add(lblTitulo, BorderLayout.NORTH);
        topPanel.add(bannerPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Formulario
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UIUtils.COLOR_SURFACE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtils.COLOR_BORDER),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        int y = 0;

        txtContexto = new JTextArea(3, 30);
        txtContexto.setLineWrap(true);
        txtContexto.setWrapStyleWord(true);
        UIUtils.stylizeTextField(txtContexto);
        y = formSupport.addInputRow(formPanel, gbc, y, "Contexto / Enunciado: *", new JScrollPane(txtContexto), "contexto", txtContexto);

        txtPreguntaDirecta = new JTextArea(2, 30);
        txtPreguntaDirecta.setLineWrap(true);
        txtPreguntaDirecta.setWrapStyleWord(true);
        UIUtils.stylizeTextField(txtPreguntaDirecta);
        y = formSupport.addInputRow(formPanel, gbc, y, "Pregunta Directa: *", new JScrollPane(txtPreguntaDirecta), "preguntadirecta", txtPreguntaDirecta);

        txtOpcionA = new JTextField();
        UIUtils.stylizeTextField(txtOpcionA);
        y = formSupport.addInputRow(formPanel, gbc, y, "Opción A: *", txtOpcionA, "opciona", txtOpcionA);

        txtOpcionB = new JTextField();
        UIUtils.stylizeTextField(txtOpcionB);
        y = formSupport.addInputRow(formPanel, gbc, y, "Opción B: *", txtOpcionB, "opcionb", txtOpcionB);

        txtOpcionC = new JTextField();
        UIUtils.stylizeTextField(txtOpcionC);
        y = formSupport.addInputRow(formPanel, gbc, y, "Opción C: *", txtOpcionC, "opcionc", txtOpcionC);

        txtOpcionD = new JTextField();
        UIUtils.stylizeTextField(txtOpcionD);
        y = formSupport.addInputRow(formPanel, gbc, y, "Opción D: *", txtOpcionD, "opciond", txtOpcionD);

        cmbRespuestaCorrecta = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        UIUtils.stylizeTextField(cmbRespuestaCorrecta);
        y = formSupport.addInputRow(formPanel, gbc, y, "Respuesta Correcta: *", cmbRespuestaCorrecta, "respuestacorrecta", cmbRespuestaCorrecta);

        txtJustificacion = new JTextArea(2, 30);
        txtJustificacion.setLineWrap(true);
        txtJustificacion.setWrapStyleWord(true);
        UIUtils.stylizeTextField(txtJustificacion);
        y = formSupport.addInputRow(formPanel, gbc, y, "Justificación Pedagógica: *", new JScrollPane(txtJustificacion), "justificacion", txtJustificacion);

        txtBibliografia = new JTextArea(2, 30);
        txtBibliografia.setLineWrap(true);
        txtBibliografia.setWrapStyleWord(true);
        UIUtils.stylizeTextField(txtBibliografia);
        y = formSupport.addInputRow(formPanel, gbc, y, "Bibliografía / Referencias: *", new JScrollPane(txtBibliografia), "bibliografia", txtBibliografia);

        cmbCompetencia = new JComboBox<>(new String[]{
                "Comunicación Escrita", "Razonamiento Cuantitativo", "Lectura Crítica",
                "Competencias Ciudadanas", "Inglés", "Diseño de Software"
        });
        UIUtils.stylizeTextField(cmbCompetencia);
        y = formSupport.addInputRow(formPanel, gbc, y, "Competencia: *", cmbCompetencia, "competencia", cmbCompetencia);

        cmbTema = new JComboBox<>(new String[]{
                "Arquitectura y Patrones", "Algoritmos y Estructuras", "Bases de Datos",
                "Pruebas y Calidad", "Estadística y Probabilidad"
        });
        UIUtils.stylizeTextField(cmbTema);
        y = formSupport.addInputRow(formPanel, gbc, y, "Tema: *", cmbTema, "tema", cmbTema);

        cmbSubtema = new JComboBox<>(new String[]{
                "Patrones GoF", "Microservicios", "Eventos y Mensajería", "Refactorización", "Modelado Relacional"
        });
        UIUtils.stylizeTextField(cmbSubtema);
        y = formSupport.addInputRow(formPanel, gbc, y, "Subtema: *", cmbSubtema, "subtema", cmbSubtema);

        cmbDificultad = new JComboBox<>(new String[]{"Bajo", "Medio", "Alto"});
        UIUtils.stylizeTextField(cmbDificultad);
        y = formSupport.addInputRow(formPanel, gbc, y, "Nivel de Dificultad: *", cmbDificultad, "niveldificultad", cmbDificultad);

        JScrollPane scrollCenter = new JScrollPane(formPanel);
        scrollCenter.setBorder(BorderFactory.createEmptyBorder());
        add(scrollCenter, BorderLayout.CENTER);

        // Botones inferiores
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setOpaque(false);

        btnLimpiar = new JButton("Limpiar Formulario");
        UIUtils.stylizeSecondaryButton(btnLimpiar);
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        btnGuardar = new JButton("Guardar Pregunta");
        UIUtils.stylizePrimaryButton(btnGuardar);
        btnGuardar.addActionListener(e -> guardarPregunta());

        btnPanel.add(btnLimpiar);
        btnPanel.add(btnGuardar);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void limpiarFormulario() {
        limpiarCampos();
        bannerPanel.setVisible(false);
    }

    private void limpiarCampos() {
        txtContexto.setText("");
        txtPreguntaDirecta.setText("");
        txtOpcionA.setText("");
        txtOpcionB.setText("");
        txtOpcionC.setText("");
        txtOpcionD.setText("");
        txtJustificacion.setText("");
        txtBibliografia.setText("");
        cmbRespuestaCorrecta.setSelectedIndex(0);
        cmbDificultad.setSelectedIndex(0);
        formSupport.resetBordersAndErrors();
    }

    private void guardarPregunta() {
        formSupport.resetBordersAndErrors();
        bannerPanel.setVisible(false);

        // Construcción del DTO
        List<OpcionDTO> opciones = new ArrayList<>();
        String respCorrecta = (String) cmbRespuestaCorrecta.getSelectedItem();

        opciones.add(new OpcionDTO("A", txtOpcionA.getText().trim()));
        opciones.add(new OpcionDTO("B", txtOpcionB.getText().trim()));
        opciones.add(new OpcionDTO("C", txtOpcionC.getText().trim()));
        opciones.add(new OpcionDTO("D", txtOpcionD.getText().trim()));

        PreguntaDTO dto = new PreguntaDTO();
        dto.setContexto(txtContexto.getText().trim());
        dto.setPreguntaDirecta(txtPreguntaDirecta.getText().trim());
        dto.setOpciones(opciones);
        dto.setRespuestaCorrecta(respCorrecta);
        dto.setJustificacion(txtJustificacion.getText().trim());
        dto.setBibliografia(txtBibliografia.getText().trim());
        dto.setCompetencia((String) cmbCompetencia.getSelectedItem());
        dto.setTema((String) cmbTema.getSelectedItem());
        dto.setSubtema((String) cmbSubtema.getSelectedItem());
        dto.setNivelDificultad((String) cmbDificultad.getSelectedItem());
        dto.setEstado("BORRADOR");

        btnGuardar.setEnabled(false);

        SwingUtilities.invokeLater(() -> {
            try {
                PreguntaDTO guardada = ApiClient.getInstance().crearPregunta(dto);
                mostrarExitoGuardado(guardada);
            } catch (ApiException ex) {
                mostrarErroresValidacion(ex);
            } catch (Exception ex) {
                mostrarBannerError(UIUtils.formatUserFriendlyError(ex, "guardar la pregunta"));
            } finally {
                btnGuardar.setEnabled(true);
            }
        });
    }

    void mostrarExitoGuardado(PreguntaDTO guardada) {
        limpiarCampos();
        String idTexto = (guardada != null && guardada.getId() != null) ? (" (ID #" + guardada.getId() + ")") : "";
        String mensaje = "Pregunta guardada exitosamente" + idTexto + " en estado BORRADOR.";
        mostrarBannerExito(mensaje);
        if (!GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(this, "Pregunta guardada exitosamente" + idTexto + ".", "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void mostrarBannerExito(String mensaje) {
        bannerPanel.setBackground(new Color(220, 252, 231));
        bannerLabel.setForeground(new Color(22, 101, 52));
        bannerLabel.setText("<html>" + QuestionFormSupport.escapeHtml(mensaje).replace("\n", "<br>") + "</html>");
        bannerPanel.setVisible(true);
    }

    private void mostrarBannerError(String mensaje) {
        bannerPanel.setBackground(new Color(254, 226, 226));
        bannerLabel.setForeground(new Color(153, 27, 27));
        bannerLabel.setText("<html>" + QuestionFormSupport.escapeHtml(mensaje).replace("\n", "<br>") + "</html>");
        bannerPanel.setVisible(true);
    }

    void mostrarErroresValidacion(ApiException ex) {
        boolean todoMapeado = formSupport.applyValidationErrors(ex, this, this::mostrarBannerError);
        if (todoMapeado) {
            bannerPanel.setVisible(false);
        }
    }

    boolean isBannerVisible() {
        return bannerPanel.isVisible();
    }

    String getBannerText() {
        return bannerLabel.getText();
    }

    String getFieldErrorText(String fieldKey) {
        return formSupport.getFieldErrorText(fieldKey);
    }
}
