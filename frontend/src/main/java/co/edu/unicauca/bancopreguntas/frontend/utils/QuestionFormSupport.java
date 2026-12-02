package co.edu.unicauca.bancopreguntas.frontend.utils;

import co.edu.unicauca.bancopreguntas.contracts.dto.ErrorValidacionDTO;
import co.edu.unicauca.bancopreguntas.frontend.client.ApiException;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Helper reutilizable para formularios de creación y edición de preguntas.
 * Mantiene el diseño de filas GridBagLayout y muestra cada error de validación
 * debajo del campo correspondiente con borde rojo, sin duplicar lógica entre pantallas.
 */
public class QuestionFormSupport {

    private final Map<String, JComponent> fieldComponents = new LinkedHashMap<>();
    private final Map<String, JLabel> fieldErrorLabels = new LinkedHashMap<>();

    public int addInputRow(JPanel panel, GridBagConstraints gbc, int row, String label,
                           JComponent visualComp, String fieldKey, JComponent targetField) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIUtils.FONT_SUBTITLE);
        lbl.setForeground(UIUtils.COLOR_TEXT_PRIMARY);
        panel.add(lbl, gbc);

        JLabel errLabel = new JLabel();
        errLabel.setFont(UIUtils.FONT_SMALL);
        errLabel.setForeground(UIUtils.COLOR_ERROR);
        errLabel.setVisible(false);

        JPanel fieldWrapper = new JPanel(new BorderLayout(0, 3));
        fieldWrapper.setOpaque(false);
        fieldWrapper.add(visualComp, BorderLayout.CENTER);
        fieldWrapper.add(errLabel, BorderLayout.SOUTH);

        if (fieldKey != null && targetField != null) {
            fieldComponents.put(fieldKey, targetField);
            fieldErrorLabels.put(fieldKey, errLabel);
        }

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        panel.add(fieldWrapper, gbc);
        return row + 1;
    }

    public void resetBordersAndErrors() {
        for (JComponent comp : fieldComponents.values()) {
            comp.setBorder(UIUtils.BORDER_DEFAULT);
        }
        for (JLabel errLabel : fieldErrorLabels.values()) {
            errLabel.putClientProperty("rawErrorText", null);
            errLabel.setText("");
            errLabel.setVisible(false);
        }
    }

    /**
     * Aplica errores de validación directamente debajo de cada campo afectado.
     *
     * @return true si todos los errores fueron asignados a campos; false si hubo errores generales.
     */
    public boolean applyValidationErrors(ApiException ex, Container containerToRevalidate, Consumer<String> onGeneralError) {
        resetBordersAndErrors();
        List<ErrorValidacionDTO> errores = ex.getErroresValidacion();

        if (errores == null || errores.isEmpty()) {
            if (onGeneralError != null) {
                onGeneralError.accept(UIUtils.formatUserFriendlyError(ex, "guardar los datos"));
            }
            return false;
        }

        List<String> erroresGenerales = new ArrayList<>();
        JComponent primerCampoConError = null;

        for (ErrorValidacionDTO err : errores) {
            String key = resolveFieldKey(err.getCampo());
            if (key != null && fieldComponents.containsKey(key)) {
                JComponent comp = fieldComponents.get(key);
                comp.setBorder(UIUtils.BORDER_ERROR);
                if (primerCampoConError == null) {
                    primerCampoConError = comp;
                }
                appendFieldError(key, err.getMensaje());
            } else {
                erroresGenerales.add(err.getMensaje());
            }
        }

        if (!erroresGenerales.isEmpty() && onGeneralError != null) {
            StringBuilder sb = new StringBuilder();
            for (String msg : erroresGenerales) {
                if (sb.length() > 0) sb.append("\n");
                sb.append("- ").append(msg);
            }
            onGeneralError.accept(sb.toString());
        }

        if (containerToRevalidate != null) {
            containerToRevalidate.revalidate();
            containerToRevalidate.repaint();
        }

        if (primerCampoConError != null) {
            JComponent target = primerCampoConError;
            SwingUtilities.invokeLater(() -> target.scrollRectToVisible(
                    new Rectangle(0, 0, target.getWidth(), target.getHeight() + 30)));
        }

        return erroresGenerales.isEmpty();
    }

    private void appendFieldError(String fieldKey, String mensaje) {
        JLabel errLabel = fieldErrorLabels.get(fieldKey);
        if (errLabel == null || mensaje == null || mensaje.isBlank()) return;

        String existing = (String) errLabel.getClientProperty("rawErrorText");
        String combined = (existing == null || existing.isBlank()) ? mensaje : (existing + " • " + mensaje);
        errLabel.putClientProperty("rawErrorText", combined);
        errLabel.setText("<html>" + escapeHtml(combined) + "</html>");
        errLabel.setVisible(true);
    }

    public static String resolveFieldKey(String campo) {
        if (campo == null) return null;
        return switch (campo.trim().toLowerCase()) {
            case "contexto" -> "contexto";
            case "preguntadirecta" -> "preguntadirecta";
            case "opciones[0]", "opciona" -> "opciona";
            case "opciones[1]", "opcionb" -> "opcionb";
            case "opciones[2]", "opcionc" -> "opcionc";
            case "opciones[3]", "opciond" -> "opciond";
            case "opciones" -> "opciona";
            case "respuestacorrecta" -> "respuestacorrecta";
            case "justificacion" -> "justificacion";
            case "bibliografia" -> "bibliografia";
            case "competencia" -> "competencia";
            case "tema" -> "tema";
            case "subtema" -> "subtema";
            case "niveldificultad" -> "niveldificultad";
            default -> null;
        };
    }

    public static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public String getFieldErrorText(String fieldKey) {
        JLabel lbl = fieldErrorLabels.get(fieldKey);
        return (lbl != null && lbl.isVisible()) ? (String) lbl.getClientProperty("rawErrorText") : "";
    }
}
