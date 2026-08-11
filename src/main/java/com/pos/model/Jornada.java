package com.pos.model;

public class Jornada {
    private int idJornada;
    private String estado;
    private double subtotalSabado;
    private double subtotalDomingo;

    public int getIdJornada() { return idJornada; }
    public void setIdJornada(int idJornada) { this.idJornada = idJornada; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public double getSubtotalSabado() { return subtotalSabado; }
    public void setSubtotalSabado(double subtotalSabado) { this.subtotalSabado = subtotalSabado; }
    public double getSubtotalDomingo() { return subtotalDomingo; }
    public void setSubtotalDomingo(double subtotalDomingo) { this.subtotalDomingo = subtotalDomingo; }
}