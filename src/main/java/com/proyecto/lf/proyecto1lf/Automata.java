/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.proyecto.lf.proyecto1lf;

/**
 *
 * @author ludwi
 */
public class Automata {
    private int estadoActual;
    private StringBuilder lexemaActual;
    private StringBuilder registroMovimientos;
    
    public static final int ESTADO_INICIAL = 0;
    public static final int ESTADO_IDENTIFICADOR = 1;
    public static final int ESTADO_NUMERO = 2;
    public static final int ESTADO_DECIMAL = 3;
    public static final int ESTADO_DECIMAL_PUNTO = 4;
    public static final int ESTADO_CADENA = 5;
    public static final int ESTADO_COMENTARIO_LINEA = 6;
    public static final int ESTADO_COMENTARIO_BLOQUE = 7;
    public static final int ESTADO_COMENTARIO_BLOQUE_ASTERISCO = 8;
    public static final int ESTADO_OPERADOR = 9;
    public static final int ESTADO_PUNTUACION = 10;
    public static final int ESTADO_AGRUPACION = 11;
    public static final int ESTADO_DIAGONAL = 12;
    public static final int ESTADO_ERROR = -1;
    
    public Automata() {
        reiniciar();
    }
    
    public void reiniciar() {
        estadoActual = ESTADO_INICIAL;
        lexemaActual = new StringBuilder();
        registroMovimientos = new StringBuilder();
    }
    
    public int obtenerEstadoActual() {
        return estadoActual;
    }
    
    public String obtenerLexemaActual() {
        return lexemaActual.toString();
    }
    
    public String obtenerMovimientos() {
        return registroMovimientos.toString();
    }
    
    public void limpiarMovimientos() {
        registroMovimientos = new StringBuilder();
    }
    
    public int transitar(char caracter) {
        int estadoAnterior = estadoActual;
        
        switch (estadoActual) {
            case ESTADO_INICIAL:
                if (esLetra(caracter)) {
                    estadoActual = ESTADO_IDENTIFICADOR;
                    lexemaActual.append(caracter);
                } else if (esDigito(caracter)) {
                    estadoActual = ESTADO_NUMERO;
                    lexemaActual.append(caracter);
                } else if (caracter == '"') {
                    estadoActual = ESTADO_CADENA;
                    lexemaActual.append(caracter);
                } else if (caracter == '/') {
                    estadoActual = ESTADO_DIAGONAL;
                    lexemaActual.append(caracter);
                } else if (esOperador(caracter)) {
                    estadoActual = ESTADO_OPERADOR;
                    lexemaActual.append(caracter);
                } else if (esPuntuacion(caracter)) {
                    estadoActual = ESTADO_PUNTUACION;
                    lexemaActual.append(caracter);
                } else if (esAgrupacion(caracter)) {
                    estadoActual = ESTADO_AGRUPACION;
                    lexemaActual.append(caracter);
                } else if (esEspacio(caracter)) {
                    estadoActual = ESTADO_INICIAL;
                } else {
                    estadoActual = ESTADO_ERROR;
                    lexemaActual.append(caracter);
                }
                break;
                
            case ESTADO_IDENTIFICADOR:
                if (esLetra(caracter) || esDigito(caracter)) {
                    estadoActual = ESTADO_IDENTIFICADOR;
                    lexemaActual.append(caracter);
                } else {
                    return ESTADO_IDENTIFICADOR;
                }
                break;
                
            case ESTADO_NUMERO:
                if (esDigito(caracter)) {
                    estadoActual = ESTADO_NUMERO;
                    lexemaActual.append(caracter);
                } else if (caracter == '.') {
                    estadoActual = ESTADO_DECIMAL_PUNTO;
                    lexemaActual.append(caracter);
                } else {
                    return ESTADO_NUMERO;
                }
                break;
                
            case ESTADO_DECIMAL_PUNTO:
                if (esDigito(caracter)) {
                    estadoActual = ESTADO_DECIMAL;
                    lexemaActual.append(caracter);
                } else {
                    estadoActual = ESTADO_ERROR;
                    return ESTADO_ERROR;
                }
                break;
                
            case ESTADO_DECIMAL:
                if (esDigito(caracter)) {
                    estadoActual = ESTADO_DECIMAL;
                    lexemaActual.append(caracter);
                } else {
                    return ESTADO_DECIMAL;
                }
                break;
                
            case ESTADO_CADENA:
                lexemaActual.append(caracter);
                if (caracter == '"' && lexemaActual.length() > 1) {
                    return ESTADO_CADENA;
                } else if (caracter == '\n') {
                    estadoActual = ESTADO_ERROR;
                    return ESTADO_ERROR;
                }
                break;
                
            case ESTADO_DIAGONAL:
                if (caracter == '/') {
                    estadoActual = ESTADO_COMENTARIO_LINEA;
                    lexemaActual.append(caracter);
                } else if (caracter == '*') {
                    estadoActual = ESTADO_COMENTARIO_BLOQUE;
                    lexemaActual.append(caracter);
                } else {
                    return ESTADO_OPERADOR;
                }
                break;
                
            case ESTADO_COMENTARIO_LINEA:
                if (caracter == '\n') {
                    return ESTADO_COMENTARIO_LINEA;
                } else {
                    lexemaActual.append(caracter);
                }
                break;
                
            case ESTADO_COMENTARIO_BLOQUE:
                lexemaActual.append(caracter);
                if (caracter == '*') {
                    estadoActual = ESTADO_COMENTARIO_BLOQUE_ASTERISCO;
                }
                break;
                
            case ESTADO_COMENTARIO_BLOQUE_ASTERISCO:
                lexemaActual.append(caracter);
                if (caracter == '/') {
                    return ESTADO_COMENTARIO_BLOQUE;
                } else if (caracter != '*') {
                    estadoActual = ESTADO_COMENTARIO_BLOQUE;
                }
                break;
                
            case ESTADO_OPERADOR:
            case ESTADO_PUNTUACION:
            case ESTADO_AGRUPACION:
                return estadoActual;
                
            case ESTADO_ERROR:
                if (esEspacio(caracter)) {
                    return ESTADO_ERROR;
                } else {
                    lexemaActual.append(caracter);
                }
                break;
        }
        
        registrarMovimiento(estadoAnterior, estadoActual, caracter);
        return -1;
    }
    
    private void registrarMovimiento(int estadoOrigen, int estadoDestino, char caracter) {
        registroMovimientos.append("Me moví del estado ")
                           .append(nombreEstado(estadoOrigen))
                           .append(" al estado ")
                           .append(nombreEstado(estadoDestino))
                           .append(" con el carácter '")
                           .append(caracter == '\n' ? "\\n" : caracter)
                           .append("'\n");
    }
    
    private String nombreEstado(int estado) {
        switch (estado) {
            case ESTADO_INICIAL: return "INICIAL";
            case ESTADO_IDENTIFICADOR: return "IDENTIFICADOR";
            case ESTADO_NUMERO: return "NUMERO";
            case ESTADO_DECIMAL: return "DECIMAL";
            case ESTADO_DECIMAL_PUNTO: return "DECIMAL_PUNTO";
            case ESTADO_CADENA: return "CADENA";
            case ESTADO_COMENTARIO_LINEA: return "COMENTARIO_LINEA";
            case ESTADO_COMENTARIO_BLOQUE: return "COMENTARIO_BLOQUE";
            case ESTADO_COMENTARIO_BLOQUE_ASTERISCO: return "COMENTARIO_BLOQUE_ASTERISCO";
            case ESTADO_OPERADOR: return "OPERADOR";
            case ESTADO_PUNTUACION: return "PUNTUACION";
            case ESTADO_AGRUPACION: return "AGRUPACION";
            case ESTADO_DIAGONAL: return "DIAGONAL";
            case ESTADO_ERROR: return "ERROR";
            default: return "DESCONOCIDO";
        }
    }
    
    public boolean esEstadoAceptacion(int estado) {
        return estado == ESTADO_IDENTIFICADOR ||
               estado == ESTADO_NUMERO ||
               estado == ESTADO_DECIMAL ||
               estado == ESTADO_CADENA ||
               estado == ESTADO_COMENTARIO_LINEA ||
               estado == ESTADO_COMENTARIO_BLOQUE ||
               estado == ESTADO_OPERADOR ||
               estado == ESTADO_PUNTUACION ||
               estado == ESTADO_AGRUPACION;
    }
    
    public String obtenerTipoToken(int estado, String lexema) {
        if (estado == ESTADO_IDENTIFICADOR) {
            if (esPalabraReservada(lexema)) {
                return "PALABRA_RESERVADA";
            }
            return "IDENTIFICADOR";
        } else if (estado == ESTADO_NUMERO) {
            return "NUMERO";
        } else if (estado == ESTADO_DECIMAL) {
            return "DECIMAL";
        } else if (estado == ESTADO_CADENA) {
            return "CADENA";
        } else if (estado == ESTADO_COMENTARIO_LINEA) {
            return "COMENTARIO_LINEA";
        } else if (estado == ESTADO_COMENTARIO_BLOQUE) {
            return "COMENTARIO_BLOQUE";
        } else if (estado == ESTADO_OPERADOR) {
            return "OPERADOR";
        } else if (estado == ESTADO_PUNTUACION) {
            return "PUNTUACION";
        } else if (estado == ESTADO_AGRUPACION) {
            return "AGRUPACION";
        }
        return "DESCONOCIDO";
    }
    
    private boolean esLetra(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }
    
    private boolean esDigito(char c) {
        return c >= '0' && c <= '9';
    }
    
    private boolean esOperador(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '%' || c == '=';
    }
    
    private boolean esPuntuacion(char c) {
        return c == '.' || c == ',' || c == ';' || c == ':';
    }
    
    private boolean esAgrupacion(char c) {
        return c == '(' || c == ')' || c == '[' || c == ']' || c == '{' || c == '}';
    }
    
    private boolean esEspacio(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }
    
    private boolean esPalabraReservada(String palabra) {
        String palabraMin = palabra.toLowerCase();
        return palabraMin.equals("si") || 
               palabraMin.equals("entonces") || 
               palabraMin.equals("para") || 
               palabraMin.equals("escribir");
    }
}
