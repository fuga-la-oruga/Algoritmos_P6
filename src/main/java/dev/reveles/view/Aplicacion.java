package dev.reveles.view;

import dev.reveles.model.LectorCSV;
import dev.reveles.model.Ordenamientos;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.ArrayList;

public class Aplicacion extends Application
{
    String archivoCSV = "billboard_hot_100_spotify_audio_features_enriched.csv";

    LectorCSV lector = new LectorCSV();
    ArrayList<Integer> columnasNumericas = new ArrayList<>();

    TableView<String[]> tablaDatos = new TableView<>();
    TableView<String[]> tablaTiempos = new TableView<>();
    BarChart<String, Number> grafica = new BarChart<>(new CategoryAxis(), new NumberAxis());

    ComboBox<String> comboColumna = new ComboBox<>();
    CheckBox[] checks = new CheckBox[Ordenamientos.NOMBRES.length];
    Label etiqueta = new Label("Cargando CSV...");
    Button botonGrafica = new Button("Ver gráfica de tiempos");
    Button botonTabla = new Button("Ver tabla de tiempos");

    Stage ventanaGrafica;
    Stage ventanaTabla;

    @Override
    public void start(Stage ventana)
    {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.getChildren().add(etiqueta);
        panel.getChildren().add(new Label("Columna a ordenar"));
        panel.getChildren().add(comboColumna);
        panel.getChildren().add(new Label("Métodos"));
        for (int i = 0; i < checks.length; i ++)
        {
            checks[i] = new CheckBox(Ordenamientos.NOMBRES[i]);
            checks[i].setSelected(true);
            panel.getChildren().add(checks[i]);
        }
        Button botonOrdenar = new Button("Ordenar y medir");
        botonOrdenar.setOnAction(e -> ordenar());
        botonGrafica.setDisable(true);
        botonTabla.setDisable(true);
        panel.getChildren().add(botonOrdenar);
        panel.getChildren().add(botonGrafica);
        panel.getChildren().add(botonTabla);

        grafica.setAnimated(false);
        grafica.setTitle("Tiempo de ordenamiento (ms)");

        ventanaGrafica = new Stage();
        ventanaGrafica.setTitle("Gráfica de tiempos");
        ventanaGrafica.setScene(new Scene(grafica, 900, 600));
        ventanaTabla = new Stage();
        ventanaTabla.setTitle("Tabla de tiempos");
        ventanaTabla.setScene(new Scene(tablaTiempos, 700, 500));
        botonGrafica.setOnAction(e ->
        {
            ventanaGrafica.show();
            ventanaGrafica.toFront();
        });
        botonTabla.setOnAction(e ->
        {
            ventanaTabla.show();
            ventanaTabla.toFront();
        });

        BorderPane raiz = new BorderPane();
        raiz.setLeft(panel);
        raiz.setCenter(tablaDatos);
        ventana.setTitle("Práctica 6 - Ordenamientos");
        ventana.setScene(new Scene(raiz, 1100, 700));
        ventana.show();

        cargarDatos();
    }

    void cargarDatos()
    {
        try
        {
            InputStream entrada = Aplicacion.class.getResourceAsStream("/" + archivoCSV);
            lector.cargar(entrada);
            assert entrada != null;
            entrada.close();
        }
        catch (Exception e)
        {
            etiqueta.setText("No se pudo cargar el CSV");
            return;
        }

        for (int i = 0; i < lector.getEncabezados().size(); i ++)
        {
            final int indice = i;
            TableColumn<String[], String> columnaNombre = new TableColumn<>(lector.getEncabezados().get(i));
            TableColumn<String[], String> columna = new TableColumn<>();
            columna.setGraphic(GraficasColumna.crear(lector, i));
            columna.setPrefWidth(170);
            columna.setSortable(false);
            columna.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[indice]));
            columnaNombre.getColumns().add(columna);
            tablaDatos.getColumns().add(columnaNombre);
        }
        tablaDatos.setItems(FXCollections.observableArrayList(lector.getFilas()));

        ArrayList<String> nombres = new ArrayList<>();
        nombres.add("(Todas las columnas numéricas)");
        for (int i = 0; i < lector.getEncabezados().size(); i++)
        {
            if (lector.esNumerica(i))
            {
                columnasNumericas.add(i);
                nombres.add(lector.getEncabezados().get(i));
            }
        }
        comboColumna.setItems(FXCollections.observableArrayList(nombres));
        comboColumna.getSelectionModel().select(1);

        etiqueta.setText(archivoCSV + " - " + lector.getFilas().size() + " filas");
    }

    void ordenar()
    {
        int posicion = comboColumna.getSelectionModel().getSelectedIndex();
        ArrayList<Integer> columnas = new ArrayList<>();
        if (posicion <= 0)
        {
            columnas.addAll(columnasNumericas);
        }
        else
        {
            columnas.add(columnasNumericas.get(posicion - 1));
        }

        ArrayList<String[]> filasTiempos = new ArrayList<>();
        for (int columna : columnas)
        {
            String nombre = lector.getEncabezados().get(columna);
            double[] original = lector.columnaNumerica(columna);
            for (int metodo = 0; metodo < checks.length; metodo++)
            {
                if (checks[metodo].isSelected())
                {
                    long ns = medir(original, metodo);
                    double ms = ns / 1000000.0;
                    String[] fila =
                    {
                        nombre,
                        Ordenamientos.NOMBRES[metodo],
                        String.valueOf(ns),
                        String.format("%.3f", ms)
                    };
                    filasTiempos.add(fila);
                }
            }
        }

        hacerTabla(filasTiempos);
        hacerGrafica(filasTiempos);
        botonGrafica.setDisable(false);
        botonTabla.setDisable(false);
    }

    long medir(double[] original, int metodo)
    {
        double[] copia = original.clone();
        long inicio = System.nanoTime();
        Ordenamientos.ordenar(metodo, copia);
        long fin = System.nanoTime();
        return fin - inicio;
    }

    void hacerTabla(ArrayList<String[]> filas)
    {
        tablaTiempos.getColumns().clear();
        String[] titulos = {"Columna", "Método", "Nanosegundos", "Milisegundos"};
        for (int i = 0; i < titulos.length; i ++)
        {
            final int indice = i;
            TableColumn<String[], String> columna = new TableColumn<>(titulos[i]);
            columna.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[indice]));
            tablaTiempos.getColumns().add(columna);
        }
        tablaTiempos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablaTiempos.setItems(FXCollections.observableArrayList(filas));
    }

    void hacerGrafica(ArrayList<String[]> filas)
    {
        grafica.getData().clear();
        XYChart.Series<String, Number> serie = null;
        String columnaActual = "";
        for (String[] fila : filas)
        {
            if (!fila[0].equals(columnaActual))
            {
                columnaActual = fila[0];
                serie = new XYChart.Series<>();
                serie.setName(columnaActual);
                grafica.getData().add(serie);
            }
            double ms = Long.parseLong(fila[2]) / 1000000.0;
            assert serie != null;
            serie.getData().add(new XYChart.Data<>(fila[1], ms));
        }
    }
}