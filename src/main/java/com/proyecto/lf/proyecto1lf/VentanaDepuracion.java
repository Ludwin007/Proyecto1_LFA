/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.proyecto.lf.proyecto1lf;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 *
 * @author ludwi
 */

public class VentanaDepuracion extends JDialog {
    private String textoOriginal;
    private Automata automata;
    private int indiceActual;
    private int filaActual;
    private int columnaActual; 
    private JTextArea areaTexto;
    private JTextArea areaEstados;
    private JLabel etiquetaEstadoActual;
    private JLabel etiquetaCaracterActual;
    private JLabel etiquetaLexema;
    private JButton btnSiguiente;
    private JButton btnAnterior;
    private JButton btnFinalizar;
    private JButton btnReiniciar;
    
    private java.util.ArrayList<PasoDepuracion> historialPasos;
    
    public VentanaDepuracion(Frame padre, String texto, Automata automataOriginal) {
        super(padre, "Modo Depuración", true);
        this.textoOriginal = texto;
        this.automata = new Automata();
        this.indiceActual = 0;
        this.filaActual = 1;
        this.columnaActual = 1;
        this.historialPasos = new java.util.ArrayList<>();
        
        setSize(900, 700);
        setLocationRelativeTo(padre);
        inicializarComponentes();
        
        guardarEstadoActual();
    }
    
    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        
        JPanel panelSuperior = new JPanel(new GridLayout(4, 1, 5, 5));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Información del Autómata"));
        
        etiquetaEstadoActual = new JLabel("Estado Actual: INICIAL");
        etiquetaEstadoActual.setFont(new Font("Monospaced", Font.BOLD, 14));
        
        etiquetaCaracterActual = new JLabel("Carácter Actual: -");
        etiquetaCaracterActual.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        etiquetaLexema = new JLabel("Lexema Actual: ");
        etiquetaLexema.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        JLabel etiquetaTexto = new JLabel("Texto a Analizar: " + textoOriginal);
        etiquetaTexto.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        panelSuperior.add(etiquetaEstadoActual);
        panelSuperior.add(etiquetaCaracterActual);
        panelSuperior.add(etiquetaLexema);
        panelSuperior.add(etiquetaTexto);
        
        JPanel panelCentral = new JPanel(new GridLayout(1, 2, 10, 10));
        
        areaTexto = new JTextArea();
        areaTexto.setEditable(false);
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaTexto.setText(textoOriginal);
        JScrollPane scrollTexto = new JScrollPane(areaTexto);
        scrollTexto.setBorder(BorderFactory.createTitledBorder("Texto de Entrada"));
        
        areaEstados = new JTextArea();
        areaEstados.setEditable(false);
        areaEstados.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollEstados = new JScrollPane(areaEstados);
        scrollEstados.setBorder(BorderFactory.createTitledBorder("Historial de Transiciones"));
        
        panelCentral.add(scrollTexto);
        panelCentral.add(scrollEstados);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        btnAnterior = new JButton("← Paso Anterior");
        btnSiguiente = new JButton("Siguiente Paso →");
        btnFinalizar = new JButton("⏭ Finalizar Token");
        btnReiniciar = new JButton("🔄 Reiniciar");
        
        btnAnterior.addActionListener(e -> pasoAnterior());
        btnSiguiente.addActionListener(e -> siguientePaso());
        btnFinalizar.addActionListener(e -> finalizarToken());
        btnReiniciar.addActionListener(e -> reiniciar());
        
        btnAnterior.setEnabled(false);
        
        panelBotones.add(btnAnterior);
        panelBotones.add(btnSiguiente);
        panelBotones.add(btnFinalizar);
        panelBotones.add(btnReiniciar);
        
        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentral, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
        
        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenedor.add(panelSuperior, BorderLayout.NORTH);
        contenedor.add(panelCentral, BorderLayout.CENTER);
        contenedor.add(panelBotones, BorderLayout.SOUTH);
        
        add(contenedor);
    }
    
    private void siguientePaso() {
        if (indiceActual >= textoOriginal.length()) {
            JOptionPane.showMessageDialog(this, "Se ha llegado al final del texto");
            return;
        }
        
        char caracterActual = textoOriginal.charAt(indiceActual);
        int estadoAnterior = automata.obtenerEstadoActual();
        
        int resultado = automata.transitar(caracterActual);
        
        if (resultado != -1) {
            String lexema = automata.obtenerLexemaActual();
            String tipo = automata.obtenerTipoToken(resultado, lexema);
            
            areaEstados.append("\n=== TOKEN RECONOCIDO ===\n");
            areaEstados.append("Tipo: " + tipo + "\n");
            areaEstados.append("Lexema: " + lexema + "\n");
            areaEstados.append("Posición: Fila " + filaActual + ", Columna " + columnaActual + "\n");
            areaEstados.append("========================\n\n");
            
            automata.reiniciar();
            indiceActual++;
            
            if (caracterActual == '\n') {
                filaActual++;
                columnaActual = 1;
            } else {
                columnaActual++;
            }
        } else {
            indiceActual++;
            if (caracterActual == '\n') {
                filaActual++;
                columnaActual = 1;
            } else {
                columnaActual++;
            }
        }
        
        guardarEstadoActual();
        actualizarInterfaz();
        
        if (indiceActual >= textoOriginal.length()) {
            btnSiguiente.setEnabled(false);
            btnFinalizar.setEnabled(false);
        }
        
        btnAnterior.setEnabled(historialPasos.size() > 1);
    }
    
    private void pasoAnterior() {
        if (historialPasos.size() <= 1) {
            return;
        }
        
        historialPasos.remove(historialPasos.size() - 1);
        
        PasoDepuracion pasoAnterior = historialPasos.get(historialPasos.size() - 1);
        restaurarEstado(pasoAnterior);
        
        btnAnterior.setEnabled(historialPasos.size() > 1);
        btnSiguiente.setEnabled(true);
        btnFinalizar.setEnabled(true);
    }
    
    private void finalizarToken() {
        while (indiceActual < textoOriginal.length()) {
            char caracterActual = textoOriginal.charAt(indiceActual);
            int resultado = automata.transitar(caracterActual);
            
            if (resultado != -1) {
                siguientePaso();
                break;
            }
            
            indiceActual++;
            if (caracterActual == '\n') {
                filaActual++;
                columnaActual = 1;
            } else {
                columnaActual++;
            }
        }
        
        actualizarInterfaz();
    }
    
    private void reiniciar() {
        automata.reiniciar();
        indiceActual = 0;
        filaActual = 1;
        columnaActual = 1;
        historialPasos.clear();
        areaEstados.setText("");
        
        guardarEstadoActual();
        actualizarInterfaz();
        
        btnSiguiente.setEnabled(true);
        btnFinalizar.setEnabled(true);
        btnAnterior.setEnabled(false);
    }
    
    private void guardarEstadoActual() {
        PasoDepuracion paso = new PasoDepuracion();
        paso.indice = indiceActual;
        paso.fila = filaActual;
        paso.columna = columnaActual;
        paso.estadoAutomata = automata.obtenerEstadoActual();
        paso.lexemaActual = automata.obtenerLexemaActual();
        paso.textoEstados = areaEstados.getText();
        
        historialPasos.add(paso);
    }
    
    private void restaurarEstado(PasoDepuracion paso) {
        indiceActual = paso.indice;
        filaActual = paso.fila;
        columnaActual = paso.columna;
        areaEstados.setText(paso.textoEstados);
        
        actualizarInterfaz();
    }
    
    private void actualizarInterfaz() {
        etiquetaEstadoActual.setText("Estado Actual: " + obtenerNombreEstado(automata.obtenerEstadoActual()));
        
        if (indiceActual < textoOriginal.length()) {
            char caracterActual = textoOriginal.charAt(indiceActual);
            etiquetaCaracterActual.setText("Carácter Actual: '" + 
                (caracterActual == '\n' ? "\\n" : caracterActual) + 
                "' (Posición: " + indiceActual + ")");
        } else {
            etiquetaCaracterActual.setText("Carácter Actual: FIN DEL TEXTO");
        }
        
        etiquetaLexema.setText("Lexema Actual: " + automata.obtenerLexemaActual());
    }
    
    private String obtenerNombreEstado(int estado) {
        switch (estado) {
            case Automata.ESTADO_INICIAL: return "INICIAL";
            case Automata.ESTADO_IDENTIFICADOR: return "IDENTIFICADOR";
            case Automata.ESTADO_NUMERO: return "NUMERO";
            case Automata.ESTADO_DECIMAL: return "DECIMAL";
            case Automata.ESTADO_DECIMAL_PUNTO: return "DECIMAL_PUNTO";
            case Automata.ESTADO_CADENA: return "CADENA";
            case Automata.ESTADO_COMENTARIO_LINEA: return "COMENTARIO_LINEA";
            case Automata.ESTADO_COMENTARIO_BLOQUE: return "COMENTARIO_BLOQUE";
            case Automata.ESTADO_OPERADOR: return "OPERADOR";
            case Automata.ESTADO_PUNTUACION: return "PUNTUACION";
            case Automata.ESTADO_AGRUPACION: return "AGRUPACION";
            case Automata.ESTADO_ERROR: return "ERROR";
            default: return "DESCONOCIDO";
        }
    }
    
    private static class PasoDepuracion {
        int indice;
        int fila;
        int columna;
        int estadoAutomata;
        String lexemaActual;
        String textoEstados;
    }
}
