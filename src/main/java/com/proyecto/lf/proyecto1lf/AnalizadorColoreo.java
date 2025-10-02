/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.proyecto.lf.proyecto1lf;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.Color;
import java.util.ArrayList;

/**
 *
 * @author ludwi
 */

public class AnalizadorColoreo {
    public void colorear(String texto, StyledDocument doc, JTextPane areaTexto) {
        if (texto == null || texto.isEmpty()) {
            return;
        }      
        Automata automata = new Automata();
        ArrayList<InfoColor> colores = new ArrayList<InfoColor>();
        
        int indice = 0;
        int inicioToken = 0;
        
        while (indice < texto.length()) {
            char caracter = texto.charAt(indice);
            
            if (automata.obtenerEstadoActual() == Automata.ESTADO_INICIAL) {
                inicioToken = indice;
            }           
            int resultado = automata.transitar(caracter);
            
            if (resultado != -1) {
                String lexema = automata.obtenerLexemaActual();
                
                if (lexema != null && !lexema.isEmpty()) {
                    String tipo = automata.obtenerTipoToken(resultado, lexema);
                    Color color = obtenerColor(tipo, resultado);
                    
                    colores.add(new InfoColor(inicioToken, lexema.length(), color));
                }           
                automata.reiniciar();
                continue;
            }       
            indice++;
        }
        
        if (automata.obtenerEstadoActual() != Automata.ESTADO_INICIAL) {
            String lexema = automata.obtenerLexemaActual();
            
            if (lexema != null && !lexema.isEmpty()) {
                int estado = automata.obtenerEstadoActual();
                
                if (automata.esEstadoAceptacion(estado)) {
                    String tipo = automata.obtenerTipoToken(estado, lexema);
                    Color color = obtenerColor(tipo, estado);
                    colores.add(new InfoColor(inicioToken, lexema.length(), color));
                } else {
                    colores.add(new InfoColor(inicioToken, lexema.length(), Color.RED));
                }
            }
        }
        
        aplicarColores(colores, doc, areaTexto);
    }
    
    private Color obtenerColor(String tipo, int estado) {
        if (estado == Automata.ESTADO_ERROR) {
            return Color.RED;
        }
        
        if (tipo == null) {
            return Color.BLACK;
        }
        
        if (tipo.equals("PALABRA_RESERVADA")) {
            return Color.BLUE;
        } else if (tipo.equals("IDENTIFICADOR")) {
            return new Color(139, 69, 19);
        } else if (tipo.equals("NUMERO")) {
            return new Color(0, 150, 0);
        } else if (tipo.equals("DECIMAL")) {
            return Color.BLACK;
        } else if (tipo.equals("COMENTARIO_LINEA")) {
            return new Color(0, 100, 0);
        } else if (tipo.equals("COMENTARIO_BLOQUE")) {
            return new Color(0, 100, 0);
        } else if (tipo.equals("OPERADOR")) {
            return new Color(180, 180, 0);
        } else if (tipo.equals("AGRUPACION")) {
            return new Color(128, 0, 128);
        } else if (tipo.equals("PUNTUACION")) {
            return Color.BLACK;
        } else if (tipo.equals("CADENA")) {
            return new Color(200, 0, 200);
        } else {
            return Color.BLACK;
        }
    }
    
    private void aplicarColores(ArrayList<InfoColor> colores, StyledDocument doc, JTextPane areaTexto) {
        try {
            for (int i = 0; i < colores.size(); i++) {
                InfoColor info = colores.get(i);
                
                if (info.inicio >= 0 && info.inicio < doc.getLength() && 
                    info.longitud > 0 && (info.inicio + info.longitud) <= doc.getLength()) {
                    
                    Style estilo = areaTexto.addStyle("Color" + i, null);
                    StyleConstants.setForeground(estilo, info.color);
                    doc.setCharacterAttributes(info.inicio, info.longitud, estilo, false);
                }
            }
        } catch (Exception e) {
            System.err.println("Error aplicando colores: " + e.getMessage());
        }
    }
    
    private static class InfoColor {
        int inicio;
        int longitud;
        Color color;
        
        InfoColor(int inicio, int longitud, Color color) {
            this.inicio = inicio;
            this.longitud = longitud;
            this.color = color;
        }
    }
}