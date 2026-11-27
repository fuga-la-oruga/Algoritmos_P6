package dev.reveles.view;

import dev.reveles.model.LectorCSV;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

public class GraficasColumna
{
    public static VBox crear(LectorCSV lector, int columna)
    {
        ArrayList<String[]> filas = lector.getFilas();

        VBox caja = new VBox(4);

        if (esBooleana(filas, columna))
        {
            caja.getChildren().add(hacerPastel(filas, columna));
        }
        else if (lector.esNumerica(columna))
        {
            double[] valores = lector.columnaNumerica(columna);
            caja.getChildren().add(hacerHistograma(valores, false));
        }
        else if (esFecha(filas, columna))
        {
            caja.getChildren().add(hacerHistograma(fechasADias(filas, columna), true));
        }
        else
        {
            caja.getChildren().add(hacerResumenTexto(filas, columna));
        }
        return caja;
    }

    static boolean esBooleana(ArrayList<String[]> filas, int columna)
    {
        int cantidad = 0;
        for (String[] fila : filas)
        {
            String valor = fila[columna].trim().toLowerCase();
            if (!valor.isEmpty())
            {
                if (!valor.equals("true") && !valor.equals("false"))
                {
                    return false;
                }
                cantidad ++;
            }
        }
        return cantidad > 0;
    }

    static boolean esFecha(ArrayList<String[]> filas, int columna)
    {
        int cantidad = 0;
        for (String[] fila : filas)
        {
            String valor = fila[columna].trim();
            if (!valor.isEmpty())
            {
                if (!valor.matches("\\d{4}-\\d{2}-\\d{2}"))
                {
                    return false;
                }
                cantidad ++;
            }
        }
        return cantidad > 0;
    }

    static double[] fechasADias(ArrayList<String[]> filas, int columna)
    {
        ArrayList<Double> dias = new ArrayList<>();
        for (String[] fila : filas)
        {
            String valor = fila[columna].trim();
            if (!valor.isEmpty())
            {
                dias.add((double) LocalDate.parse(valor).toEpochDay());
            }
        }
        double[] arreglo = new double[dias.size()];
        for (int i = 0; i < arreglo.length; i ++)
        {
            arreglo[i] = dias.get(i);
        }
        return arreglo;
    }

    static Node hacerHistograma(double[] valores, boolean sonFechas)
    {
        double min = valores[0];
        double max = valores[0];
        for (double v : valores)
        {
            if (v < min)
            {
                min = v;
            }
            if (v > max)
            {
                max = v;
            }
        }

        int cajas = 20;
        int[] cuenta = new int[cajas];
        double ancho = (max - min) / cajas;
        for (double v : valores)
        {
            int indice = 0;
            if (ancho > 0)
            {
                indice = (int) ((v - min) / ancho);
            }
            if (indice >= cajas)
            {
                indice = cajas - 1;
            }
            cuenta[indice] ++;
        }
        int mayor = 0;
        for (int c : cuenta)
        {
            if (c > mayor)
            {
                mayor = c;
            }
        }

        HBox barras = new HBox(1);
        barras.setAlignment(Pos.BOTTOM_LEFT);
        barras.setPrefHeight(60);
        barras.setMinHeight(60);
        barras.setMaxHeight(60);
        for (int i = 0; i < cajas; i++) {
            double alto = 60.0 * cuenta[i] / mayor;
            if (cuenta[i] > 0 && alto < 1)
            {
                alto = 1;
            }
            Rectangle barra = new Rectangle(7, alto);
            barra.setFill(Color.web("#4285f4"));
            barras.getChildren().add(barra);
        }

        String textoMin;
        String textoMax;
        if (sonFechas)
        {
            textoMin = LocalDate.ofEpochDay((long) min).toString();
            textoMax = LocalDate.ofEpochDay((long) max).toString();
        }
        else
        {
            textoMin = formato(min);
            textoMax = formato(max);
        }
        Label limites = new Label(textoMin + "  a  " + textoMax);
        limites.setStyle("-fx-font-size: 10px;");

        return new VBox(2, barras, limites);
    }

    static Node hacerPastel(ArrayList<String[]> filas, int columna)
    {
        int verdaderos = 0;
        int falsos = 0;
        int nulos = 0;
        for (String[] fila : filas)
        {
            String valor = fila[columna].trim().toLowerCase();
            if (valor.equals("true"))
            {
                verdaderos ++;
            } else if (valor.equals("false"))
            {
                falsos ++;
            }
            else
            {
                nulos ++;
            }
        }
        PieChart pastel = new PieChart();
        pastel.getData().add(new PieChart.Data("true (" + verdaderos + ")", verdaderos));
        pastel.getData().add(new PieChart.Data("false (" + falsos + ")", falsos));
        pastel.getData().add(new PieChart.Data("[null] (" + nulos + ")", nulos));
        pastel.setLabelsVisible(false);
        pastel.setAnimated(false);
        pastel.setPrefSize(160, 110);
        pastel.setMaxSize(160, 110);
        return pastel;
    }

    static Node hacerResumenTexto(ArrayList<String[]> filas, int columna)
    {
        HashMap<String, Integer> cuentas = new HashMap<>();
        for (String[] fila : filas)
        {
            String valor = fila[columna].trim();
            if (valor.isEmpty())
            {
                valor = "[null]";
            }
            if (cuentas.containsKey(valor))
            {
                cuentas.put(valor, cuentas.get(valor) + 1);
            }
            else
            {
                cuentas.put(valor, 1);
            }
        }

        String primero = "";
        String segundo = "";
        int cuentaPrimero = 0;
        int cuentaSegundo = 0;
        for (String valor : cuentas.keySet())
        {
            int cuenta = cuentas.get(valor);
            if (cuenta > cuentaPrimero)
            {
                segundo = primero;
                cuentaSegundo = cuentaPrimero;
                primero = valor;
                cuentaPrimero = cuenta;
            }
            else if (cuenta > cuentaSegundo)
            {
                segundo = valor;
                cuentaSegundo = cuenta;
            }
        }

        int total = filas.size();
        VBox caja = new VBox(4);
        caja.setPrefHeight(60);
        if (100.0 * cuentaPrimero / total < 3)
        {
            Label distintos = new Label(cuentas.size() + " valores distintos");
            distintos.setStyle("-fx-font-size: 14px;");
            caja.getChildren().add(distintos);
        }
        else
        {
            int otros = total - cuentaPrimero - cuentaSegundo;
            caja.getChildren().add(hacerLinea(primero, cuentaPrimero, total));
            caja.getChildren().add(hacerLinea(segundo, cuentaSegundo, total));
            caja.getChildren().add(hacerLinea("Otros (" + (cuentas.size() - 2) + ")", otros, total));
        }
        return caja;
    }

    static Label hacerLinea(String texto, int cantidad, int total)
    {
        if (texto.length() > 22)
        {
            texto = texto.substring(0, 22) + "...";
        }
        int porcentaje = Math.round(100f * cantidad / total);
        Label linea = new Label(texto + "   " + porcentaje + "%");
        linea.setStyle("-fx-font-size: 11px;");
        return linea;
    }

    static String formato(double numero)
    {
        if (numero == (long) numero)
        {
            return String.valueOf((long) numero);
        }
        return String.format("%.2f", numero);
    }
}