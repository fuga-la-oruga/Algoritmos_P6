package dev.reveles.model;

import java.util.Arrays;

public class Ordenamientos
{

    public static final String[] NOMBRES =
    {
        "Quicksort",
        "Shell sort",
        "Selección directa",
        "Mergesort",
        "Arrays.sort()",
        "Arrays.parallelSort()"
    };

    public static void ordenar(int metodo, double[] a)
    {
        if (metodo == 0)
        {
            quicksort(a);
        }
        else if (metodo == 1)
        {
            shellSort(a);
        }
        else if (metodo == 2)
        {
            seleccionDirecta(a);
        }
        else if (metodo == 3)
        {
            mergesort(a);
        }
        else if (metodo == 4)
        {
            Arrays.sort(a);
        }
        else
        {
            Arrays.parallelSort(a);
        }
    }

    public static void quicksort(double[] a)
    {
        if (a.length > 1)
        {
            recursivo(a, 0, a.length - 1);
        }
    }

    private static void recursivo(double[] a, int ini, int fin)
    {
        int izq = ini, der = fin, pos = ini;
        boolean band = true;
        while (band)
        {
            band = false;
            while (a[pos] <= a[der] && pos != der)
            {
                der --;
            }
            if (pos != der)
            {
                double aux = a[pos];
                a[pos] = a[der];
                a[der] = aux;
                pos = der;
                while (a[pos] >= a[izq] && pos != izq)
                {
                    izq ++;
                }
                if (pos != izq)
                {
                    band = true;
                    aux = a[pos];
                    a[pos] = a[izq];
                    a[izq] = aux;
                    pos = izq;
                }
            }
        }
        if (pos - 1 > ini)
        {
            recursivo(a, ini, pos - 1);
        }
        if (fin > pos + 1)
        {
            recursivo(a, pos + 1, fin);
        }
    }

    public static void shellSort(double[] a)
    {
        int n = a.length;
        int inter = n + 1;
        while (inter > 1)
        {
            inter = inter / 2;
            boolean band = true;
            while (band)
            {
                band = false;
                int i = 0;
                while (i + inter < n)
                {
                    if (a[i] > a[i + inter])
                    {
                        double aux = a[i];
                        a[i] = a[i + inter];
                        a[i + inter] = aux;
                        band = true;
                    }
                    i ++;
                }
            }
        }
    }

    public static void seleccionDirecta(double[] a)
    {
        int n = a.length;
        for (int i = 0; i < n - 1; i ++)
        {
            double menor = a[i];
            int k = i;
            for (int j = i + 1; j < n; j ++)
            {
                if (a[j] < menor)
                {
                    menor = a[j];
                    k = j;
                }
            }
            a[k] = a[i];
            a[i] = menor;
        }
    }

    public static void mergesort(double[] a)
    {
        if (a.length > 1)
        {
            dividir(a, new double[a.length], 0, a.length - 1);
        }
    }

    private static void dividir(double[] a, double[] aux, int ini, int fin)
    {
        if (ini < fin)
        {
            int medio = (ini + fin) / 2;
            dividir(a, aux, ini, medio);
            dividir(a, aux, medio + 1, fin);
            mezclar(a, aux, ini, medio, fin);
        }
    }

    private static void mezclar(double[] a, double[] aux, int ini, int medio, int fin)
    {
        for (int k = ini; k <= fin; k ++)
        {
            aux[k] = a[k];
        }
        int i = ini, j = medio + 1;
        for (int k = ini; k <= fin; k ++)
        {
            if (i > medio)
            {
                a[k] = aux[j ++];
            }
            else if (j > fin)
            {
                a[k] = aux[i ++];
            }
            else if (aux[j] < aux[i])
            {
                a[k] = aux[j ++];
            }
            else
            {
                a[k] = aux[i ++];
            }
        }
    }
}
