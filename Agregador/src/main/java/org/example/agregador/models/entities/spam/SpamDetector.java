package org.example.agregador.models.entities.spam;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import weka.classifiers.Classifier;
import weka.classifiers.meta.FilteredClassifier;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;
import weka.core.OptionHandler;
import weka.core.converters.ConverterUtils.DataSource;

import weka.classifiers.trees.J48;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.StringToWordVector;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

@Builder
@Setter
@Getter
public class SpamDetector {
    private static final String ARFF_FILE_NAME = "spam.arff";
    public static DataSource source;
    public static Instances data;
    public static Classifier classifier;
    public static String[] options;
    public static StringToWordVector filter;

    // Default
    public void init() throws Exception {
        source = new DataSource("../../resources/solicitudes.arff");
        data = source.getDataSet();

        if (data.classIndex() == -1) {
            data.setClassIndex(data.numAttributes() - 1);
        }

        options = weka.core.Utils.splitOptions("-C 0.25 -M 2");

        filter = new StringToWordVector();
        filter.setTFTransform(true);
        filter.setIDFTransform(true);
        filter.setLowerCaseTokens(true);

        entrenarModelo();
    }

    public void entrenarModelo() throws Exception {
        filter.setInputFormat(data);

        J48 tree = new J48();
        ((OptionHandler) tree).setOptions(options);

        FilteredClassifier filteredClassifier = new FilteredClassifier();
        filteredClassifier.setFilter(filter);
        filteredClassifier.setClassifier(tree);

        filteredClassifier.buildClassifier(data);

        classifier = filteredClassifier;
    }

    public boolean esSpam(String descripcion) throws Exception {
        // 1. Crear atributos (descripcion + clase)
        ArrayList<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("descripcion", (ArrayList<String>) null)); // texto

        // Nuevos valores de clase
        ArrayList<String> classValues = new ArrayList<>();
        classValues.add("no_spam");
        classValues.add("spam");
        attributes.add(new Attribute("estado", classValues)); // clase

        // 2. Crear estructura de datos
        Instances instances = new Instances("TestInstance", attributes, 1);
        instances.setClassIndex(1); // "estado" es la clase

        // 3. Crear nueva instancia con el texto
        DenseInstance instance = new DenseInstance(2);
        // Al primer atributo 0 seteale la descripciom
        instance.setValue(attributes.get(0), descripcion);
        instances.add(instance);

        // 4. Aplicar filtro TF-IDF
        Instances filteredInstances = Filter.useFilter(instances, filter);

        // 5. Clasificar
        double result = classifier.classifyInstance(filteredInstances.firstInstance());

        // 6. Verificar si la clase predicha es "spam"
        return filteredInstances.classAttribute().value((int) result).equals("spam");
    }

    // Esto va en repository, en el service agregarSOlicitud
    public void agregarSolicitud(String descripcion) throws IOException {
        // Formatear la línea ARFF: el texto entre comillas dobles, separado por coma y el estado
        String nuevaLinea = "\"" + descripcion.replace("\"", "'") + "\"," + "spam" + "\n";

        // Abrir el archivo en modo append para agregar al final
        BufferedWriter bw = new BufferedWriter(new FileWriter(ARFF_FILE_NAME, true));
        bw.write(nuevaLinea);
    }


    public Classifier entrenarModelo(String pathArff) throws Exception {
        // 1. Cargar datos
        DataSource source = new DataSource(pathArff);
        Instances data = source.getDataSet();

        // 2. Definir el índice de la clase
        if (data.classIndex() == -1) {
            data.setClassIndex(data.numAttributes() - 1);
        }

        // 3. Configurar filtro TF-IDF para texto
        StringToWordVector filter = new StringToWordVector();
        filter.setTFTransform(true);
        filter.setIDFTransform(true);
        filter.setLowerCaseTokens(true);
        filter.setInputFormat(data);

        // 4. Crear clasificador base y setear opciones
        J48 tree = new J48();
        String[] options = weka.core.Utils.splitOptions("-C 0.25 -M 2");
        ((OptionHandler) tree).setOptions(options);

        // 5. Crear clasificador filtrado
        FilteredClassifier filteredClassifier = new FilteredClassifier();
        filteredClassifier.setFilter(filter);
        filteredClassifier.setClassifier(tree);

        // 6. Entrenar modelo
        filteredClassifier.buildClassifier(data);

        return filteredClassifier;
    }
}

