package org.example.agregador.models.entities.spam;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import weka.classifiers.Classifier;
import weka.classifiers.meta.FilteredClassifier;
import weka.core.*;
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
public class DetectorSpam {
    //TODO: Implementar un Logger en utils q usen todos
    private static final Logger Logger = java.util.logging.Logger.getLogger(DetectorSpam.class.getName());

    //TODO: No harcodear la direccion del dataset de solicitudes.arff
    public static final String ARFF_PATH = "/home/ramabalbo/UTN/DDSI/2025-tpa-mi-no-grupo-06/Agregador/src/main/resources/solicitudes.arff";
    public static Instances data;
    public static Classifier classifier;
    public static String[] options;
    public static StringToWordVector filter;

    //TODO: Nose q tan optimo es el manejo de errores, y si esta bien q haya un try catch en el dominio

    // Default
    public static void init() {
        try {
            DataSource source = new DataSource(ARFF_PATH);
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

    public static boolean esSpam(String descripcion) throws Exception {
        Instance instance = new DenseInstance(2);
        instance.setDataset(data); // Usamos el dataset original

        instance.setValue(data.attribute("descripcion"), descripcion);

        Instances predictionInstance = new Instances(data, 0);
        predictionInstance.add(instance);
        predictionInstance.setClassIndex(data.classIndex());

        Instances filteredPrediction = Filter.useFilter(predictionInstance, filter);

        double result = classifier.classifyInstance(filteredPrediction.firstInstance());
        String label = data.classAttribute().value((int) result);

        System.out.println("Predicted: " + label);
        return label.equals("spam");
    }

    public static void agregarSolicitudSpam(String descripcion) {
        try {
            String nuevaLinea = "\"" + descripcion.replace("\"", "'") + "\"," + "spam" + "\n";

            // Abrir el archivo en modo append para agregar al final
            BufferedWriter bw = new BufferedWriter(new FileWriter(ARFF_PATH, true));
            bw.write(nuevaLinea);
        } catch (Exception e) {
            Logger.severe(e.getMessage());
        }
    }
}

