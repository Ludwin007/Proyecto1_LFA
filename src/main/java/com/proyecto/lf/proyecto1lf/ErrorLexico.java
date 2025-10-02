/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.proyecto.lf.proyecto1lf;

/**
 *
 * @author ludwi
 */

public class ErrorLexico {
    private String simbolo;
    private int fila;
    private int columna;
    private String descripcion;
    
    public ErrorLexico(String simbolo, int fila, int columna, String descripcion) {
        this.simbolo = simbolo;
        this.fila = fila;
        this.columna = columna;
        this.descripcion = descripcion;
    }
    
    public String obtenerSimbolo() {
        return simbolo;
    }
    
    public int obtenerFila() {
        return fila;
    }
    
    public int obtenerColumna() {
        return columna;
    }
    
    public String obtenerDescripcion() {
        return descripcion;
    }
    
    @Override
    public String toString() {
        return "Error: " + simbolo + " | Posición: Fila " + fila + ", Columna " + columna + " | " + descripcion;
    }
}