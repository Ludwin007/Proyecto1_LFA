/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.proyecto.lf.proyecto1lf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author ludwi
 */

public class ResultadoAnalisis {
    private ArrayList<Token> tokens;
    private ArrayList<ErrorLexico> errores;
    private String movimientos;
    private Map<String, ContadorLexema> contadores;
    
    public ResultadoAnalisis(ArrayList<Token> tokens, ArrayList<ErrorLexico> errores, String movimientos) {
        this.tokens = tokens;
        this.errores = errores;
        this.movimientos = movimientos;
        this.contadores = new HashMap<>();
        calcularContadores();
    }
    
    private void calcularContadores() {
        for (Token token : tokens) {
            String lexema = token.obtenerLexema();
            String tipo = token.obtenerTipo();
            
            if (contadores.containsKey(lexema)) {
                contadores.get(lexema).incrementar();
            } else {
                contadores.put(lexema, new ContadorLexema(lexema, tipo));
            }
        }
    }
    
    public ArrayList<Token> obtenerTokens() {
        return tokens;
    }
    
    public ArrayList<ErrorLexico> obtenerErrores() {
        return errores;
    }
    
    public String obtenerMovimientos() {
        return movimientos;
    }
    
    public Map<String, ContadorLexema> obtenerContadores() {
        return contadores;
    }
}