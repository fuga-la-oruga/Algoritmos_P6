package dev.reveles.model;


import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;

public class LectorCSV {

    private final ArrayList<String> encabezados = new ArrayList<>();
    private final ArrayList<String[]> filas = new ArrayList<>();

    public void cargar(File archivo) throws IOException
    {
        cargar(Files.newInputStream(archivo.toPath()));
    }

    public void cargar(InputStream entrada) throws IOException {
        encabezados.clear();
        filas.clear();
        BufferedReader lector = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        String linea = lector.readLine();
        if (linea != null)
        {
            for (String campo : dividirLinea(linea))
            {
                encabezados.add(campo.replace("\uFEFF", ""));
            }
            linea = lector.readLine();
            while (linea != null)
            {
                if (!linea.isBlank())
                {
                    String[] campos = dividirLinea(linea);
                    String[] fila = new String[encabezados.size()];
                    for (int i = 0; i < fila.length; i++)
                    {
                        fila[i] = i < campos.length ? campos[i] : "";
                    }
                    filas.add(fila);
                }
                linea = lector.readLine();
            }
        }
        lector.close();
    }

    private String[] dividirLinea(String linea)
    {
        ArrayList<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i ++)
        {
            char c = linea.charAt(i);
            if (c == '"')
            {
                entreComillas = !entreComillas;
            }
            else if (c == ',' && !entreComillas)
            {
                campos.add(actual.toString());
                actual = new StringBuilder();
            }
            else
            {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos.toArray(new String[0]);
    }

    public ArrayList<String> getEncabezados()
    {
        return encabezados;
    }

    public ArrayList<String[]> getFilas()
    {
        return filas;
    }

    public boolean esNumerica(int columna)
    {
        int cantidad = 0;
        for (String[] fila : filas)
        {
            String valor = fila[columna].trim();
            if (!valor.isEmpty())
            {
                try
                {
                    Double.parseDouble(valor);
                    cantidad++;
                } catch (NumberFormatException e)
                {
                    return false;
                }
            }
        }
        return cantidad > 0;
    }

    public double[] columnaNumerica(int columna)
    {
        ArrayList<Double> valores = new ArrayList<>();
        for (String[] fila : filas)
        {
            String valor = fila[columna].trim();
            if (!valor.isEmpty())
            {
                valores.add(Double.parseDouble(valor));
            }
        }
        double[] arreglo = new double[valores.size()];
        for (int i = 0; i < arreglo.length; i ++)
        {
            arreglo[i] = valores.get(i);
        }
        return arreglo;
    }
}