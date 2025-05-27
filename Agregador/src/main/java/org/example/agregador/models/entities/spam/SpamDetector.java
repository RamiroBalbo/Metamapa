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
import java.util.ArrayList;
import java.util.logging.Logger;

@Builder
@Setter
@Getter
public class SpamDetector {
    //TODO: Implementar un Logger en utils q usen todos
    private static final Logger Logger = java.util.logging.Logger.getLogger(SpamDetector.class.getName());

    private static final String ARFF_PATH = "../../resources/solicitudes.arff";
    public static DataSource source;
    public static Instances data;
    public static Classifier classifier;
    public static String[] options;
    public static StringToWordVector filter;

    //TODO: Nose q tan optimo es el manejo de errores, y si esta bien q haya un try catch en el dominio

    // Default
    public static void init() {
        try {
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
        } catch (Exception e) {
            Logger.severe(e.getMessage());
        }
    }

    public static void entrenarModelo() {
        try {
            filter.setInputFormat(data);

            J48 tree = new J48();
            ((OptionHandler) tree).setOptions(options);

            FilteredClassifier filteredClassifier = new FilteredClassifier();
            filteredClassifier.setFilter(filter);
            filteredClassifier.setClassifier(tree);

            filteredClassifier.buildClassifier(data);

            classifier = filteredClassifier;
        } catch (Exception e) {
            Logger.severe(e.getMessage());
        }
    }

    public static boolean esSpam(String descripcion) {
        try {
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
        } catch (Exception e) {
            Logger.severe(e.getMessage());
        }
    }

    public static void agregarSolicitudSpam(String descripcion) {
        try {
            // Formatear la línea ARFF: el texto entre comillas dobles, separado por coma y el estado
            String nuevaLinea = "\"" + descripcion.replace("\"", "'") + "\"," + "spam" + "\n";

            // Abrir el archivo en modo append para agregar al final
            BufferedWriter bw = new BufferedWriter(new FileWriter(ARFF_PATH, true));
            bw.write(nuevaLinea);
        } catch (Exception e) {
            Logger.severe(e.getMessage());
        }
    }
}

