/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.proyecto.lf.proyecto1lf;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

/**
 *
 * @author ludwi
 */

public class VentanaPrincipal extends JFrame {
    private JTextPane areaTexto;
    private JLabel etiquetaPosicion;
    private JTextArea areaResultados;
    private JTextArea areaConsola;
    private JTextField campoBusqueda;
    private Automata automata;
    private boolean coloreando;
    private javax.swing.Timer timerColoreo;
    
    public VentanaPrincipal() {
        setTitle("Analizador Léxico - Proyecto 1");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        automata = new Automata();
        coloreando = false;
        
        inicializarComponentes();
    }
    
    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        panelPrincipal.add(crearPanelSuperior(), BorderLayout.NORTH);
        panelPrincipal.add(crearPanelCentral(), BorderLayout.CENTER);
        panelPrincipal.add(crearPanelInferior(), BorderLayout.SOUTH);
        
        add(panelPrincipal);
    }
    
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton btnCargar = new JButton("Cargar Archivo");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnAnalizar = new JButton("Analizar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnDepurar = new JButton("Modo Depuración");
        
        btnCargar.addActionListener(e -> cargarArchivo());
        btnGuardar.addActionListener(e -> guardarArchivo());
        btnAnalizar.addActionListener(e -> analizarTexto());
        btnLimpiar.addActionListener(e -> limpiarTodo());
        btnDepurar.addActionListener(e -> activarModoDepuracion());
        
        panel.add(btnCargar);
        panel.add(btnGuardar);
        panel.add(btnAnalizar);
        panel.add(btnLimpiar);
        panel.add(btnDepurar);
        
        campoBusqueda = new JTextField(20);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarTexto());
        
        panel.add(new JLabel("Buscar:"));
        panel.add(campoBusqueda);
        panel.add(btnBuscar);
        
        return panel;
    }
    
    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        
        JPanel panelIzquierdo = new JPanel(new BorderLayout(5, 5));
        panelIzquierdo.setBorder(BorderFactory.createTitledBorder("Editor de Texto"));
        
        areaTexto = new JTextPane();
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        areaTexto.addCaretListener(new CaretListener() {
            public void caretUpdate(CaretEvent e) {
                actualizarPosicion();
            }
        });
        
        areaTexto.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                programarColoreo();
            }
            public void removeUpdate(DocumentEvent e) {
                programarColoreo();
            }
            public void changedUpdate(DocumentEvent e) {
            }
        });
        
        JScrollPane scrollTexto = new JScrollPane(areaTexto);
        scrollTexto.setPreferredSize(new Dimension(600, 400));
        
        etiquetaPosicion = new JLabel("Fila: 1, Columna: 1");
        
        panelIzquierdo.add(scrollTexto, BorderLayout.CENTER);
        panelIzquierdo.add(etiquetaPosicion, BorderLayout.SOUTH);
        
        JPanel panelDerecho = new JPanel(new BorderLayout(5, 5));
        panelDerecho.setBorder(BorderFactory.createTitledBorder("Resultados"));
        
        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        areaResultados.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollResultados = new JScrollPane(areaResultados);
        
        panelDerecho.add(scrollResultados, BorderLayout.CENTER);
        
        panel.add(panelIzquierdo);
        panel.add(panelDerecho);
        
        return panel;
    }
    
    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Consola de Movimientos del Autómata"));
        
        areaConsola = new JTextArea(8, 80);
        areaConsola.setEditable(false);
        areaConsola.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollConsola = new JScrollPane(areaConsola);
        
        panel.add(scrollConsola, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void actualizarPosicion() {
        try {
            int posicion = areaTexto.getCaretPosition();
            int fila = 1;
            int columna = 1;
            
            String texto = areaTexto.getText();
            for (int i = 0; i < posicion && i < texto.length(); i++) {
                if (texto.charAt(i) == '\n') {
                    fila++;
                    columna = 1;
                } else {
                    columna++;
                }
            }
            
            etiquetaPosicion.setText("Fila: " + fila + ", Columna: " + columna);
        } catch (Exception e) {
            etiquetaPosicion.setText("Fila: 1, Columna: 1");
        }
    }
    
    private void cargarArchivo() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de texto", "txt"));
        
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File archivo = selector.getSelectedFile();
                BufferedReader lector = new BufferedReader(new FileReader(archivo));
                StringBuilder contenido = new StringBuilder();
                String linea;
                
                while ((linea = lector.readLine()) != null) {
                    contenido.append(linea).append("\n");
                }
                
                lector.close();
                areaTexto.setText(contenido.toString());
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error al cargar el archivo: " + e.getMessage());
            }
        }
    }
    
    private void guardarArchivo() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de texto", "txt"));
        
        if (selector.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File archivo = selector.getSelectedFile();
                if (!archivo.getName().endsWith(".txt")) {
                    archivo = new File(archivo.getAbsolutePath() + ".txt");
                }
                
                BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo));
                escritor.write(areaTexto.getText());
                escritor.close();
                
                JOptionPane.showMessageDialog(this, "Archivo guardado exitosamente");
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error al guardar el archivo: " + e.getMessage());
            }
        }
    }
    
    private void buscarTexto() {
        String textoBuscar = campoBusqueda.getText();
        if (textoBuscar.isEmpty()) {
            return;
        }
        
        String textoCompleto = areaTexto.getText();
        StyledDocument doc = areaTexto.getStyledDocument();
        
        Style estiloResaltado = areaTexto.addStyle("Resaltado", null);
        StyleConstants.setBackground(estiloResaltado, Color.YELLOW);
        
        int indice = 0;
        while ((indice = textoCompleto.indexOf(textoBuscar, indice)) != -1) {
            doc.setCharacterAttributes(indice, textoBuscar.length(), estiloResaltado, false);
            indice += textoBuscar.length();
        }
    }
    
    private void programarColoreo() {
        if (timerColoreo != null && timerColoreo.isRunning()) {
            timerColoreo.stop();
        }
        
        timerColoreo = new javax.swing.Timer(500, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                colorearTexto();
            }
        });
        timerColoreo.setRepeats(false);
        timerColoreo.start();
    }
    
    private void colorearTexto() {
        if (coloreando) {
            return;
        }
        
        coloreando = true;
        
        String texto = areaTexto.getText();
        
        if (texto.length() > 5000) {
            coloreando = false;
            return;
        }
        
        StyledDocument doc = areaTexto.getStyledDocument();
        
        Style estiloNormal = areaTexto.addStyle("Normal", null);
        StyleConstants.setForeground(estiloNormal, Color.BLACK);
        doc.setCharacterAttributes(0, texto.length(), estiloNormal, true);
        
        AnalizadorColoreo analizador = new AnalizadorColoreo();
        analizador.colorear(texto, doc, areaTexto);
        
        coloreando = false;
    }
    
    private void analizarTexto() {
        String texto = areaTexto.getText();
        areaConsola.setText("");
        
        Analizador analizador = new Analizador(automata);
        ResultadoAnalisis resultado = analizador.analizar(texto);
        
        areaConsola.setText(resultado.obtenerMovimientos());
        
        StringBuilder reporte = new StringBuilder();
        
        if (!resultado.obtenerErrores().isEmpty()) {
            reporte.append("========== REPORTE DE ERRORES ==========\n\n");
            for (ErrorLexico error : resultado.obtenerErrores()) {
                reporte.append(error.toString()).append("\n");
            }
            reporte.append("\n");
        }
        
        reporte.append("========== REPORTE DE TOKENS ==========\n\n");
        for (Token token : resultado.obtenerTokens()) {
            reporte.append(token.toString()).append("\n");
        }
        
        if (resultado.obtenerErrores().isEmpty()) {
            reporte.append("\n========== RECUENTO DE LEXEMAS ==========\n\n");
            java.util.Map<String, ContadorLexema> contadores = resultado.obtenerContadores();
            for (ContadorLexema contador : contadores.values()) {
                reporte.append(contador.toString()).append("\n");
            }
        }
        
        areaResultados.setText(reporte.toString());
    }
    
    private void limpiarTodo() {
        areaTexto.setText("");
        areaResultados.setText("");
        areaConsola.setText("");
        campoBusqueda.setText("");
    }
    
    private void activarModoDepuracion() {
        String textoDepurar = JOptionPane.showInputDialog(this, "Ingrese el texto a depurar:");
        if (textoDepurar == null || textoDepurar.isEmpty()) {
            return;
        }
        
        VentanaDepuracion ventanaDepuracion = new VentanaDepuracion(this, textoDepurar, automata);
        ventanaDepuracion.setVisible(true);
    }
}