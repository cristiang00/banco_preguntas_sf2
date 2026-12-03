package co.edu.unicauca.bancopreguntas.frontend.views;

import co.edu.unicauca.bancopreguntas.contracts.dto.ErrorValidacionDTO;
import co.edu.unicauca.bancopreguntas.contracts.dto.PreguntaDTO;
import co.edu.unicauca.bancopreguntas.frontend.client.ApiException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CrearPreguntaPanelTest {

    @BeforeAll
    static void initHeadless() {
        System.setProperty("java.awt.headless", "true");
    }

    @Test
    @DisplayName("Errores de validación se muestran junto a cada campo y no en el banner superior")
    void testErroresPorCampoSinBannerSuperior() {
        CrearPreguntaPanel panel = new CrearPreguntaPanel();

        ApiException ex = new ApiException(
                400,
                "Por favor corrige los campos señalados antes de continuar.",
                "",
                List.of(
                        new ErrorValidacionDTO("contexto", "El contexto es obligatorio", "CAMPO_OBLIGATORIO_FALTANTE"),
                        new ErrorValidacionDTO("preguntaDirecta", "La pregunta directa es obligatoria", "CAMPO_OBLIGATORIO_FALTANTE"),
                        new ErrorValidacionDTO("opciones[0]", "El texto de la opción no puede estar vacío", "OPCION_TEXTO_VACIO"),
                        new ErrorValidacionDTO("opciones[1]", "El texto de la opción no puede estar vacío", "OPCION_TEXTO_VACIO"),
                        new ErrorValidacionDTO("opciones[2]", "El texto de la opción no puede estar vacío", "OPCION_TEXTO_VACIO"),
                        new ErrorValidacionDTO("opciones[3]", "El texto de la opción no puede estar vacío", "OPCION_TEXTO_VACIO"),
                        new ErrorValidacionDTO("justificacion", "La justificación es obligatoria", "CAMPO_OBLIGATORIO_FALTANTE"),
                        new ErrorValidacionDTO("bibliografia", "La bibliografía es obligatoria", "BIBLIOGRAFIA_INVALIDA")
                )
        );

        panel.mostrarErroresValidacion(ex);

        assertFalse(panel.isBannerVisible(), "El banner superior no debe mostrarse cuando todos los errores corresponden a campos");
        assertEquals("El contexto es obligatorio", panel.getFieldErrorText("contexto"));
        assertEquals("La pregunta directa es obligatoria", panel.getFieldErrorText("preguntadirecta"));
        assertEquals("El texto de la opción no puede estar vacío", panel.getFieldErrorText("opciona"));
        assertEquals("El texto de la opción no puede estar vacío", panel.getFieldErrorText("opcionb"));
        assertEquals("El texto de la opción no puede estar vacío", panel.getFieldErrorText("opcionc"));
        assertEquals("El texto de la opción no puede estar vacío", panel.getFieldErrorText("opciond"));
        assertEquals("La justificación es obligatoria", panel.getFieldErrorText("justificacion"));
        assertEquals("La bibliografía es obligatoria", panel.getFieldErrorText("bibliografia"));

        // Al revalidar con menos errores no debe duplicar mensajes previos
        panel.mostrarErroresValidacion(new ApiException(
                400, "Error", "", List.of(new ErrorValidacionDTO("contexto", "El contexto es obligatorio", "CAMPO_OBLIGATORIO_FALTANTE"))
        ));
        assertEquals("El contexto es obligatorio", panel.getFieldErrorText("contexto"));
    }

    @Test
    @DisplayName("Al guardar exitosamente muestra 'Pregunta guardada exitosamente' sin ocultar el mensaje")
    void testMensajeExitoAlGuardarPregunta() {
        CrearPreguntaPanel panel = new CrearPreguntaPanel();
        PreguntaDTO guardada = new PreguntaDTO();
        guardada.setId(8L);
        guardada.setEstado("BORRADOR");

        panel.mostrarExitoGuardado(guardada);

        assertTrue(panel.isBannerVisible(), "El banner de éxito debe permanecer visible tras limpiar campos");
        assertTrue(panel.getBannerText().contains("Pregunta guardada exitosamente"));
        assertTrue(panel.getBannerText().contains("#8"));
    }

    @Test
    @DisplayName("QuestionFormSupport asigna errores inline también en modo edición de borrador")
    void testQuestionFormSupportParaEdicionBorrador() {
        co.edu.unicauca.bancopreguntas.frontend.utils.QuestionFormSupport support =
                new co.edu.unicauca.bancopreguntas.frontend.utils.QuestionFormSupport();
        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        javax.swing.JTextField txtA = new javax.swing.JTextField();
        javax.swing.JTextField txtB = new javax.swing.JTextField();
        support.addInputRow(form, gbc, 0, "Opción A:", txtA, "opciona", txtA);
        support.addInputRow(form, gbc, 1, "Opción B:", txtB, "opcionb", txtB);

        ApiException ex = new ApiException(400, "Error", "", List.of(
                new ErrorValidacionDTO("opciones[0]", "Falta opción A", "OPCION_TEXTO_VACIO"),
                new ErrorValidacionDTO("opciones[1]", "Falta opción B", "OPCION_TEXTO_VACIO")
        ));

        boolean allMapped = support.applyValidationErrors(ex, form, null);
        assertTrue(allMapped);
        assertEquals("Falta opción A", support.getFieldErrorText("opciona"));
        assertEquals("Falta opción B", support.getFieldErrorText("opcionb"));
        assertEquals(co.edu.unicauca.bancopreguntas.frontend.utils.UIUtils.BORDER_ERROR, txtA.getBorder());
    }

    @Test
    @DisplayName("NotificationTabHeader muestra punto rojo con notificaciones nuevas y lo oculta al entrar")
    void testNotificationTabBadgeToggle() {
        MainDashboardFrame.NotificationTabHeader header = new MainDashboardFrame.NotificationTabHeader("Notificaciones");
        assertFalse(header.isUnread());

        header.setUnread(true);
        assertTrue(header.isUnread());

        header.setUnread(false);
        assertFalse(header.isUnread());
    }

    @Test
    @DisplayName("RevisionesAsignadasPanel renderiza el detalle completo de pregunta y detecta estados finalizados")
    void testDetallePreguntaParaRevisor() {
        PreguntaDTO p = new PreguntaDTO();
        p.setId(3L);
        p.setVersion(1);
        p.setCompetencia("Competencias Ciudadanas");
        p.setTema("Constitución y Ciudadanía");
        p.setSubtema("Mecanismos de Participación Ciudadana");
        p.setNivelDificultad("Medio");
        p.setContexto("Contexto ciudadano completo");
        p.setPreguntaDirecta("¿Qué mecanismo aplica?");
        p.setOpciones(List.of(
                new co.edu.unicauca.bancopreguntas.contracts.dto.OpcionDTO("A", "Referendo"),
                new co.edu.unicauca.bancopreguntas.contracts.dto.OpcionDTO("B", "Tutela"),
                new co.edu.unicauca.bancopreguntas.contracts.dto.OpcionDTO("C", "Cabildo"),
                new co.edu.unicauca.bancopreguntas.contracts.dto.OpcionDTO("D", "Revocatoria")
        ));
        p.setRespuestaCorrecta("A");
        p.setJustificacion("Justificación completa");
        p.setBibliografia("Constitución 1991");

        javax.swing.JScrollPane scroll = RevisionesAsignadasPanel.construirPanelDetallePregunta(p);
        assertNotNull(scroll);
        assertNotNull(scroll.getViewport().getView());

        assertFalse(RevisionesAsignadasPanel.esRevisionFinalizada("ASIGNADA"));
        assertFalse(RevisionesAsignadasPanel.esRevisionFinalizada("EVALUADA"));
        assertTrue(RevisionesAsignadasPanel.esRevisionFinalizada("APROBADA"));
        assertTrue(RevisionesAsignadasPanel.esRevisionFinalizada("RECHAZADA"));
        assertTrue(RevisionesAsignadasPanel.esRevisionFinalizada("CERRADA_POR_RECHAZO"));
    }
}
