/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.proyecto.lf.proyecto1lf;

/**
 *
 * @author ludwi
 */

public class Token {
    private String tipo;
    private String lexema;
    private int fila;
    private int columna;
    
    public Token(String tipo, String lexema, int fila, int columna) {
        this.tipo = tipo;
        this.lexema = lexema;
        this.fila = fila;
        this.columna = columna;
    }
    
    public String obtenerTipo() {
        return tipo;
    }
    
    public String obtenerLexema() {
        return lexema;
    }
    
    public int obtenerFila() {
        return fila;
    }
    
    public int obtenerColumna() {
        return columna;
    }
    
    @Override
    public String toString() {
        return "Token: " + tipo + " | Lexema: " + lexema + " | Posición: Fila " + fila + ", Columna " + columna;
    }
}
