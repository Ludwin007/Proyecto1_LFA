/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.proyecto.lf.proyecto1lf;
import java.util.ArrayList;

/**
 *
 * @author ludwi
 */

public class Analizador {
    private Automata automata;
    private ArrayList<Token> tokens;
    private ArrayList<ErrorLexico> errores;
    private StringBuilder movimientos;
    private int filaActual;
    private int columnaActual;
    
    public Analizador(Automata automata) {
        this.automata = automata;
        this.tokens = new ArrayList<>();
        this.errores = new ArrayList<>();
        this.movimientos = new StringBuilder();
        this.filaActual = 1;
        this.columnaActual = 1;
    }
    
    public ResultadoAnalisis analizar(String texto) {
        tokens.clear();
        errores.clear();
        movimientos = new StringBuilder();
        filaActual = 1;
        columnaActual = 1;
        
        automata.reiniciar();
        automata.limpiarMovimientos();
        
        int indice = 0;
        int filaInicio = 1;
        int columnaInicio = 1;
        
        while (indice < texto.length()) {
            char caracter = texto.charAt(indice);
            
            if (automata.obtenerEstadoActual() == Automata.ESTADO_INICIAL) {
                filaInicio = filaActual;
                columnaInicio = columnaActual;
            }
            
            int resultado = automata.transitar(caracter);
            
            if (resultado != -1) {
                String lexema = automata.obtenerLexemaActual();
                String tipo = automata.obtenerTipoToken(resultado, lexema);
                
                if (resultado == Automata.ESTADO_ERROR) {
                    String esperado = obtenerCaracterEsperado(automata.obtenerEstadoActual());
                    ErrorLexico error = new ErrorLexico(lexema, filaInicio, columnaInicio, esperado);
                    errores.add(error);
                    
                    movimientos.append("ERROR detectado: ").append(lexema)
                              .append(" en Fila ").append(filaInicio)
                              .append(", Columna ").append(columnaInicio).append("\n");
                } else if (!tipo.equals("COMENTARIO_LINEA") && !tipo.equals("COMENTARIO_BLOQUE")) {
                    Token token = new Token(tipo, lexema, filaInicio, columnaInicio);
                    tokens.add(token);
                    
                    movimientos.append("Guardando token ").append(tipo)
                              .append(" Lexema: ").append(lexema).append("\n");
                }
                
                movimientos.append(automata.obtenerMovimientos());
                movimientos.append("Reiniciando Automata...\n\n");
                
                automata.reiniciar();
                automata.limpiarMovimientos();
                continue;
            }
            
            indice++;
            if (caracter == '\n') {
                filaActual++;
                columnaActual = 1;
            } else {
                columnaActual++;
            }
        }
        
        if (automata.obtenerEstadoActual() != Automata.ESTADO_INICIAL) {
            String lexema = automata.obtenerLexemaActual();
            int estado = automata.obtenerEstadoActual();
            
            if (automata.esEstadoAceptacion(estado)) {
                String tipo = automata.obtenerTipoToken(estado, lexema);
                if (!tipo.equals("COMENTARIO_LINEA") && !tipo.equals("COMENTARIO_BLOQUE")) {
                    Token token = new Token(tipo, lexema, filaInicio, columnaInicio);
                    tokens.add(token);
                    movimientos.append("Guardando token ").append(tipo)
                              .append(" Lexema: ").append(lexema).append("\n");
                }
            } else {
                String esperado = obtenerCaracterEsperado(estado);
                ErrorLexico error = new ErrorLexico(lexema, filaInicio, columnaInicio, esperado);
                errores.add(error);
            }
        }
        
        return new ResultadoAnalisis(tokens, errores, movimientos.toString());
    }
    
    private String obtenerCaracterEsperado(int estado) {
        switch (estado) {
            case Automata.ESTADO_DECIMAL_PUNTO:
                return "Se esperaba un dígito después del punto";
            case Automata.ESTADO_CADENA:
                return "Se esperaba cerrar la cadena con comillas";
            case Automata.ESTADO_COMENTARIO_BLOQUE:
            case Automata.ESTADO_COMENTARIO_BLOQUE_ASTERISCO:
                return "Se esperaba cerrar el comentario con */";
            default:
                return "Carácter no válido en el alfabeto";
        }
    }
}
