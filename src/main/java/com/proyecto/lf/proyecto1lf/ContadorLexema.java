/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.proyecto.lf.proyecto1lf;

/**
 *
 * @author ludwi
 */

public class ContadorLexema {
    private String lexema;
    private String tipo;
    private int cantidad;
    
    public ContadorLexema(String lexema, String tipo) {
        this.lexema = lexema;
        this.tipo = tipo;
        this.cantidad = 1;
    }
    
    public void incrementar() {
        this.cantidad++;
    }
    
    public String obtenerLexema() {
        return this.lexema;
    }
    
    public String obtenerTipo() {
        return this.tipo;
    }
    
    public int obtenerCantidad() {
        return this.cantidad;
    }
    
    public String toString() {
        return "Lexema: " + this.lexema + " | Tipo: " + this.tipo + " | Cantidad: " + this.cantidad;
    }
}
