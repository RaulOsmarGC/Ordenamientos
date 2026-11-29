package com.clase.ordenamiento;

import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Consumer;

public class GUI extends Application {

    private static final String ARCHIVO_CSV = "billboard_hot_100_spotify_audio_features_enriched.csv";
    private static final int MAX_TAMANIO = 1_000_000;
    private static final String ESTILO_BOTON =
            "-fx-background-color:#4f46e5; -fx-text-fill:white; -fx-font-weight:bold;"
                    + "-fx-background-radius:6; -fx-padding:8 14 8 14; -fx-cursor:hand;";

    private final AdministradorOrdenamiento administrador = new AdministradorOrdenamiento();
    private Cancion[] dataset;
    private GeneradorEntradas generador;

    //Controles
    private TableView<Cancion> tablaDatos;
    private Label lblInfo;
    private ComboBox<Criterio> comboCriterio;
    private CheckBox chkTodasColumnas;
    private CheckBox[] chkAlgoritmos;
    private TextField txtTamanio, txtTamanios, txtRepeticiones;
    private Button btnCargar, btnComparar, btnEscalar, btnOrdenarTabla;
    private ProgressBar progreso;
    private Label lblEstado;
    private TabPane pestanias;
    private Tab tabComparacion, tabEscalamiento;

    //Gráficas
    private BarChart<String, Number> chartAnios, chartPopularidad, chartGeneros, chartExito, chartAnimo, chartAudio, chartBarras;
    private LineChart<Number, Number> chartLineas;

    private final ObservableList<ResultadoMedicion> resultadosComp = FXCollections.observableArrayList();
    private final ObservableList<ResultadoMedicion> resultadosEsc = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        stage.setTitle("Práctica #6 - Ordenamientos: Billboard Hot 100 + Spotify");

        BorderPane root = new BorderPane();
        root.setLeft(construirPanelControl(stage));
        root.setCenter(construirPestanias());
        root.setBottom(construirBarraEstado());
        root.setStyle("-fx-font-family:'Segoe UI',sans-serif; -fx-background-color:#f4f6fb;");

        stage.setScene(new Scene(root, 1300, 820));
        stage.show();
    }

    private Node construirPanelControl(Stage stage) {
        btnCargar = botonPrimario("Cargar dataset (CSV)");
        btnCargar.setMaxWidth(Double.MAX_VALUE);
        btnCargar.setOnAction(e -> cargarDatos(stage));

        lblInfo = new Label("Sin datos cargados");
        lblInfo.setWrapText(true);

        comboCriterio = new ComboBox<>(FXCollections.observableArrayList(Criterio.values()));
        comboCriterio.setValue(Criterio.POPULARIDAD);
        comboCriterio.setMaxWidth(Double.MAX_VALUE);

        chkTodasColumnas = new CheckBox("Comparar todas las columnas (solo en Comparación)");
        chkTodasColumnas.setWrapText(true);

        VBox boxAlgoritmos = new VBox(4);
        chkAlgoritmos = new CheckBox[AdministradorOrdenamiento.ALGORITMOS.length];
        for (int i = 0; i < chkAlgoritmos.length; i++) {
            String alg = AdministradorOrdenamiento.ALGORITMOS[i];
            chkAlgoritmos[i] = new CheckBox(alg);
            chkAlgoritmos[i].setSelected(!alg.equals("Selección Directa"));
            boxAlgoritmos.getChildren().add(chkAlgoritmos[i]);
        }
        Button btnTodos = new Button("Todos");
        btnTodos.setOnAction(e -> Arrays.stream(chkAlgoritmos).forEach(c -> c.setSelected(true)));
        Button btnNinguno = new Button("Ninguno");
        btnNinguno.setOnAction(e -> Arrays.stream(chkAlgoritmos).forEach(c -> c.setSelected(false)));

        txtTamanio = new TextField();
        txtTamanio.setPromptText("n");
        txtTamanios = new TextField("100, 500, 1000, 2500, 5000, 10000");
        txtRepeticiones = new TextField("3");

        btnComparar = botonPrimario("Comparar algoritmos (tamaño n)");
        btnComparar.setMaxWidth(Double.MAX_VALUE);
        btnComparar.setDisable(true);
        btnComparar.setOnAction(e -> alComparar());

        btnEscalar = botonPrimario("Analizar escalamiento (varios n)");
        btnEscalar.setMaxWidth(Double.MAX_VALUE);
        btnEscalar.setDisable(true);
        btnEscalar.setOnAction(e -> alEscalar());

        btnOrdenarTabla = botonPrimario("Ordenar la tabla de datos");
        btnOrdenarTabla.setMaxWidth(Double.MAX_VALUE);
        btnOrdenarTabla.setDisable(true);
        btnOrdenarTabla.setTooltip(new Tooltip("Ordena la tabla de la pestaña Datos por la columna elegida, "
                + "usando el primer algoritmo marcado, y muestra el tiempo que tardó."));
        btnOrdenarTabla.setOnAction(e -> alOrdenarTabla());

        VBox panel = new VBox(8,
                seccion("1. Datos"), btnCargar, lblInfo,
                seccion("2. Columna a ordenar"), comboCriterio, chkTodasColumnas,
                seccion("3. Algoritmos"), new HBox(6, btnTodos, btnNinguno), boxAlgoritmos,
                seccion("4. Dimensión de la entrada"),
                new Label("Tamaño n (comparación):"), txtTamanio,
                new Label("Tamaños n (escalamiento, separados por coma):"), txtTamanios,
                new Label("Repeticiones (se promedian):"), txtRepeticiones,
                btnComparar, btnEscalar,
                seccion("5. Visualizar el orden"), btnOrdenarTabla);
        panel.setPadding(new Insets(14));
        panel.setPrefWidth(300);

        ScrollPane scroll = new ScrollPane(panel);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefWidth(320);
        scroll.setStyle("-fx-background-color:white;");
        return scroll;
    }

    private TabPane construirPestanias() {
        pestanias = new TabPane();

        tablaDatos = construirTablaCanciones();
        chartAnios = crearBarras("Canciones por año de debut", "Año", "Canciones");
        chartAnios.getXAxis().setTickLabelRotation(90);
        chartPopularidad = crearBarras("Distribución de popularidad en Spotify", "Popularidad", "Canciones");
        chartGeneros = crearBarras("Top 10 géneros", "Género", "Canciones");
        chartGeneros.getXAxis().setTickLabelRotation(45);
        chartExito = crearBarras("Canciones por nivel de éxito", "Nivel", "Canciones");
        chartAnimo = crearBarras("Canciones por clúster de ánimo", "Clúster", "Canciones");
        chartAudio = crearBarras("Promedio de características de audio", "Característica", "Promedio (0-1)");
        chartAudio.getXAxis().setTickLabelRotation(45);

        GridPane graficas = new GridPane();
        graficas.setHgap(8);
        graficas.setVgap(8);
        graficas.setPadding(new Insets(8));
        BarChart<?, ?>[] charts = {chartAnios, chartPopularidad, chartGeneros, chartExito, chartAnimo, chartAudio};
        for (int i = 0; i < charts.length; i++) {
            charts[i].setPrefSize(420, 320);
            charts[i].setLegendVisible(false);
            graficas.add(charts[i], i % 3, i / 3);
        }
        for (int c = 0; c < 3; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 3);
            graficas.getColumnConstraints().add(cc);
        }
        ScrollPane scrollGraficas = new ScrollPane(graficas);
        scrollGraficas.setFitToWidth(true);
        SplitPane splitDatos = new SplitPane(tablaDatos, scrollGraficas);
        splitDatos.setOrientation(Orientation.VERTICAL);
        splitDatos.setDividerPositions(0.45);
        Tab tabDatos = new Tab("Datos", splitDatos);

        chartBarras = crearBarras("Tiempos de ejecución", "Algoritmo", "Tiempo (ns)");
        VBox boxComp = new VBox(8, chartBarras, construirTablaResultados(resultadosComp));
        VBox.setVgrow(chartBarras, Priority.ALWAYS);
        tabComparacion = new Tab("Comparación", boxComp);

        NumberAxis ejeX = new NumberAxis();
        ejeX.setLabel("Tamaño de la entrada (n)");
        NumberAxis ejeY = new NumberAxis();
        ejeY.setLabel("Tiempo (ms)");
        chartLineas = new LineChart<>(ejeX, ejeY);
        chartLineas.setAnimated(false);
        chartLineas.setTitle("Tiempo de ejecución vs. tamaño de la entrada");
        VBox boxEsc = new VBox(8, chartLineas, construirTablaResultados(resultadosEsc));
        VBox.setVgrow(chartLineas, Priority.ALWAYS);
        tabEscalamiento = new Tab("Escalamiento", boxEsc);

        pestanias.getTabs().addAll(tabDatos, tabComparacion, tabEscalamiento);
        pestanias.getTabs().forEach(t -> t.setClosable(false));
        return pestanias;
    }

    private Node construirBarraEstado() {
        progreso = new ProgressBar(0);
        progreso.setPrefWidth(220);
        lblEstado = new Label("Carga el archivo CSV de Billboard Hot 100 para comenzar.");
        HBox barra = new HBox(12, progreso, lblEstado);
        barra.setPadding(new Insets(8, 14, 8, 14));
        barra.setStyle("-fx-background-color:white; -fx-border-color:#dde1ea; -fx-border-width:1 0 0 0;");
        return barra;
    }

    private TableView<Cancion> construirTablaCanciones() {
        TableView<Cancion> tabla = new TableView<>();
        for (Criterio c : Criterio.values()) {
            TableColumn<Cancion, String> col = new TableColumn<>(c.toString());
            col.setCellValueFactory(d -> new SimpleStringProperty(c.valorComoTexto(d.getValue())));
            col.setSortable(false);
            col.setPrefWidth(c.esNumerico() ? 110 : 170);
            tabla.getColumns().add(col);
        }
        return tabla;
    }

    private TableView<ResultadoMedicion> construirTablaResultados(ObservableList<ResultadoMedicion> datos) {
        TableView<ResultadoMedicion> t = new TableView<>(datos);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPrefHeight(210);

        TableColumn<ResultadoMedicion, String> cAlg = new TableColumn<>("Algoritmo");
        cAlg.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAlgoritmo()));
        TableColumn<ResultadoMedicion, String> cCri = new TableColumn<>("Columna");
        cCri.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCriterio().toString()));
        TableColumn<ResultadoMedicion, Number> cN = new TableColumn<>("n");
        cN.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getTamanio()));
        TableColumn<ResultadoMedicion, Number> cNs = new TableColumn<>("Tiempo (ns)");
        cNs.setCellValueFactory(d -> new SimpleLongProperty(d.getValue().getNanos()));
        TableColumn<ResultadoMedicion, String> cMs = new TableColumn<>("Tiempo (ms)");
        cMs.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.3f", d.getValue().getMilisegundos())));

        t.getColumns().addAll(cAlg, cCri, cN, cNs, cMs);
        return t;
    }

    private BarChart<String, Number> crearBarras(String titulo, String ejeX, String ejeY) {
        CategoryAxis x = new CategoryAxis();
        x.setLabel(ejeX);
        NumberAxis y = new NumberAxis();
        y.setLabel(ejeY);
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setAnimated(false);
        chart.setTitle(titulo);
        return chart;
    }

    private Button botonPrimario(String texto) {
        Button b = new Button(texto);
        b.setStyle(ESTILO_BOTON);
        return b;
    }

    private Label seccion(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-weight:bold; -fx-font-size:14px; -fx-text-fill:#4f46e5; -fx-padding:8 0 0 0;");
        return l;
    }

    private void cargarDatos(Stage stage) {
        File archivo = new File(ARCHIVO_CSV);
        if (!archivo.exists()) {
            FileChooser fc = new FileChooser();
            fc.setTitle("Selecciona el CSV de Billboard Hot 100");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
            archivo = fc.showOpenDialog(stage);
            if (archivo == null) return;
        }
        final String ruta = archivo.getAbsolutePath();

        Task<Cancion[]> tarea = new Task<>() {
            @Override
            protected Cancion[] call() {
                updateMessage("Leyendo " + ruta + "…");
                updateProgress(-1, 1);
                return LectorCSV.leer(ruta);
            }
        };
        ejecutar(tarea, datos -> {
            if (datos == null || datos.length == 0) {
                alerta(Alert.AlertType.ERROR, "No se pudo leer ninguna canción de:\n" + ruta);
                return;
            }
            dataset = datos;
            generador = new GeneradorEntradas(dataset);
            tablaDatos.setItems(FXCollections.observableArrayList(dataset));
            txtTamanio.setText(String.valueOf(dataset.length));
            lblInfo.setText(EstadisticasDataset.resumen(dataset));
            actualizarGraficasDatos();
            btnComparar.setDisable(false);
            btnEscalar.setDisable(false);
            btnOrdenarTabla.setDisable(false);
        });
    }

    private void actualizarGraficasDatos() {
        chartAnios.getData().setAll(serie("Canciones", EstadisticasDataset.cancionesPorAnio(dataset)));
        chartPopularidad.getData().setAll(serie("Canciones", EstadisticasDataset.histogramaPopularidad(dataset)));
        chartGeneros.getData().setAll(serie("Canciones", EstadisticasDataset.topGeneros(dataset, 10)));
        chartExito.getData().setAll(serie("Canciones", EstadisticasDataset.conteoPor(dataset, Cancion::getNivelExito)));
        chartAnimo.getData().setAll(serie("Canciones", EstadisticasDataset.conteoPor(dataset, Cancion::getClusterAnimo)));
        XYChart.Series<String, Number> audio = new XYChart.Series<>();
        EstadisticasDataset.promediosAudio(dataset).forEach((k, v) -> audio.getData().add(new XYChart.Data<>(k, v)));
        chartAudio.getData().setAll(audio);
    }

    private XYChart.Series<String, Number> serie(String nombre, Map<String, Integer> datos) {
        XYChart.Series<String, Number> s = new XYChart.Series<>();
        s.setName(nombre);
        datos.forEach((k, v) -> s.getData().add(new XYChart.Data<>(k, v)));
        return s;
    }

    private void alComparar() {
        try {
            List<String> algs = algoritmosSeleccionados();
            int n = leerEntero(txtTamanio.getText(), "Tamaño n", MAX_TAMANIO);
            int reps = leerEntero(txtRepeticiones.getText(), "Repeticiones", 50);
            List<Criterio> criterios = chkTodasColumnas.isSelected()
                    ? Arrays.asList(Criterio.values())
                    : Collections.singletonList(comboCriterio.getValue());
            if (!confirmarCostoSeleccion(algs, n)) return;

            Task<List<ResultadoMedicion>> tarea = new Task<>() {
                @Override
                protected List<ResultadoMedicion> call() {
                    updateMessage("Calentando la JVM…");
                    administrador.calentar(generador.crear(1000));
                    Cancion[] entrada = generador.crear(n);
                    List<ResultadoMedicion> out = new ArrayList<>();
                    int total = algs.size() * criterios.size(), hecho = 0;
                    for (Criterio c : criterios) {
                        for (String a : algs) {
                            updateMessage("Ordenando " + fmt(n) + " elementos con " + a + " por " + c + "…");
                            out.add(new ResultadoMedicion(a, c, n,
                                    administrador.medirPromedio(entrada, a, c, reps)));
                            updateProgress(++hecho, total);
                        }
                    }
                    return out;
                }
            };
            ejecutar(tarea, res -> mostrarComparacion(res, n, reps));
        } catch (IllegalArgumentException ex) {
            alerta(Alert.AlertType.WARNING, ex.getMessage());
        }
    }

    private void alEscalar() {
        try {
            List<String> algs = algoritmosSeleccionados();
            List<Integer> tamanios = parsearTamanios(txtTamanios.getText());
            int reps = leerEntero(txtRepeticiones.getText(), "Repeticiones", 50);
            Criterio criterio = comboCriterio.getValue();
            if (!confirmarCostoSeleccion(algs, Collections.max(tamanios))) return;

            Task<List<ResultadoMedicion>> tarea = new Task<>() {
                @Override
                protected List<ResultadoMedicion> call() {
                    updateMessage("Calentando la JVM…");
                    administrador.calentar(generador.crear(1000));
                    List<ResultadoMedicion> out = new ArrayList<>();
                    int total = tamanios.size() * algs.size(), hecho = 0;
                    for (int n : tamanios) {
                        Cancion[] entrada = generador.crear(n);
                        for (String a : algs) {
                            updateMessage("n = " + fmt(n) + " · " + a + " · " + criterio + "…");
                            out.add(new ResultadoMedicion(a, criterio, n,
                                    administrador.medirPromedio(entrada, a, criterio, reps)));
                            updateProgress(++hecho, total);
                        }
                    }
                    return out;
                }
            };
            ejecutar(tarea, res -> mostrarEscalamiento(res, criterio, reps));
        } catch (IllegalArgumentException ex) {
            alerta(Alert.AlertType.WARNING, ex.getMessage());
        }
    }

    private void alOrdenarTabla() {
        try {
            String alg = algoritmosSeleccionados().get(0);
            Criterio criterio = comboCriterio.getValue();
            if (!confirmarCostoSeleccion(Collections.singletonList(alg), dataset.length)) return;

            final long[] nanos = new long[1];
            Task<Cancion[]> tarea = new Task<>() {
                @Override
                protected Cancion[] call() {
                    updateMessage("Ordenando " + fmt(dataset.length) + " canciones con " + alg + " por " + criterio + "…");
                    updateProgress(-1, 1);
                    Cancion[] copia = Arrays.copyOf(dataset, dataset.length);
                    long inicio = System.nanoTime();
                    administrador.ordenar(copia, alg, criterio);
                    nanos[0] = System.nanoTime() - inicio;
                    return copia;
                }
            };
            ejecutar(tarea, ordenado -> {
                tablaDatos.setItems(FXCollections.observableArrayList(ordenado));
                tablaDatos.scrollTo(0);
                pestanias.getSelectionModel().select(0);
                lblEstado.setText(String.format("Tabla ordenada por «%s» con %s: %,d ns (%.3f ms).",
                        criterio, alg, nanos[0], nanos[0] / 1_000_000.0));
            });
        } catch (IllegalArgumentException ex) {
            alerta(Alert.AlertType.WARNING, ex.getMessage());
        }
    }

    private void mostrarComparacion(List<ResultadoMedicion> res, int n, int reps) {
        Map<Criterio, XYChart.Series<String, Number>> series = new LinkedHashMap<>();
        for (ResultadoMedicion r : res) {
            XYChart.Series<String, Number> s = series.computeIfAbsent(r.getCriterio(), c -> {
                XYChart.Series<String, Number> nueva = new XYChart.Series<>();
                nueva.setName(c.toString());
                return nueva;
            });
            XYChart.Data<String, Number> dato = new XYChart.Data<>(r.getAlgoritmo(), r.getNanos());
            String texto = String.format("%s%n%,d ns (%.3f ms)", r.getAlgoritmo(), r.getNanos(), r.getMilisegundos());
            dato.nodeProperty().addListener((o, viejo, nodo) -> {
                if (nodo != null) Tooltip.install(nodo, new Tooltip(texto));
            });
            s.getData().add(dato);
        }
        chartBarras.getData().setAll(series.values());
        chartBarras.setTitle("Tiempos de ejecución — n = " + fmt(n) + " — promedio de " + reps + " repetición(es)");
        resultadosComp.setAll(res);
        pestanias.getSelectionModel().select(tabComparacion);
    }

    private void mostrarEscalamiento(List<ResultadoMedicion> res, Criterio criterio, int reps) {
        Map<String, XYChart.Series<Number, Number>> series = new LinkedHashMap<>();
        for (ResultadoMedicion r : res) {
            series.computeIfAbsent(r.getAlgoritmo(), a -> {
                XYChart.Series<Number, Number> nueva = new XYChart.Series<>();
                nueva.setName(a);
                return nueva;
            }).getData().add(new XYChart.Data<>(r.getTamanio(), r.getMilisegundos()));
        }
        chartLineas.getData().setAll(series.values());
        chartLineas.setTitle("Tiempo vs. tamaño de entrada — " + criterio + " — promedio de " + reps + " repetición(es)");
        resultadosEsc.setAll(res);
        pestanias.getSelectionModel().select(tabEscalamiento);
    }

    private <T> void ejecutar(Task<T> tarea, Consumer<T> alTerminar) {
        ocupado(true);
        progreso.progressProperty().bind(tarea.progressProperty());
        lblEstado.textProperty().bind(tarea.messageProperty());

        tarea.setOnSucceeded(e -> {
            desenlazar();
            ocupado(false);
            lblEstado.setText("Listo.");
            alTerminar.accept(tarea.getValue());
        });
        tarea.setOnFailed(e -> {
            desenlazar();
            ocupado(false);
            Throwable ex = tarea.getException();
            lblEstado.setText("Error.");
            alerta(Alert.AlertType.ERROR, "Falló la ejecución: " + ex);
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }

    private void desenlazar() {
        progreso.progressProperty().unbind();
        lblEstado.textProperty().unbind();
        progreso.setProgress(0);
    }

    private void ocupado(boolean b) {
        btnCargar.setDisable(b);
        btnComparar.setDisable(b || dataset == null);
        btnEscalar.setDisable(b || dataset == null);
        btnOrdenarTabla.setDisable(b || dataset == null);
    }

    private List<String> algoritmosSeleccionados() {
        List<String> algs = new ArrayList<>();
        for (CheckBox c : chkAlgoritmos)
            if (c.isSelected()) algs.add(c.getText());
        if (algs.isEmpty()) throw new IllegalArgumentException("Selecciona al menos un algoritmo.");
        return algs;
    }

    private int leerEntero(String texto, String campo, int max) {
        try {
            int v = Integer.parseInt(texto.trim().replace(",", ""));
            if (v < 1 || v > max) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("«" + campo + "» debe ser un entero entre 1 y " + fmt(max) + ".");
        }
    }

    private List<Integer> parsearTamanios(String texto) {
        TreeSet<Integer> set = new TreeSet<>();
        for (String parte : texto.trim().split("[,;\\s]+"))
            if (!parte.isEmpty()) set.add(leerEntero(parte, "Tamaños n", MAX_TAMANIO));
        if (set.isEmpty()) throw new IllegalArgumentException("Escribe al menos un tamaño n.");
        return new ArrayList<>(set);
    }

    private boolean confirmarCostoSeleccion(List<String> algs, int maxN) {
        if (!algs.contains("Selección Directa") || maxN <= 30_000) return true;
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Selección Directa es O(n²); con n = " + fmt(maxN) + " puede tardar bastante tiempo. ¿Continuar?",
                ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void alerta(Alert.AlertType tipo, String mensaje) {
        Alert a = new Alert(tipo, mensaje);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private String fmt(int n) { return String.format("%,d", n); }

    public static void main(String[] args) { launch(args); }
}