package mg.ituprom16.controller;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import mg.ituprom16.annotation.Get;
import mg.ituprom16.utils.Mapping;

public class PackageUtils {

    public static List<Class<?>> getAllClasses(String packageSource) throws Exception {
        Path classpathDirectory = Paths.get(packageSource);
        List<Class<?>> toReturn = new ArrayList<>();

        if (Files.exists(classpathDirectory)) {
            Files.walk(classpathDirectory)
                 .filter(Files::isRegularFile)
                 .filter(path -> path.toString().endsWith(".class"))
                 .forEach(path -> {
                     try {
                         String className = getClassName(packageSource, path);
                         Class<?> clazz = Class.forName(className);
                         toReturn.add(clazz);
                     } catch (ClassNotFoundException e) {
                         // Handle exception as needed
                         e.printStackTrace();
                     }
                 });
        }

        return toReturn;
    }

    private static String getClassName(String packageSource, Path path) {
        String relativePath = packageSource + File.separator + path.getFileName().toString();
        String className = relativePath.replace(File.separator, ".")
                                       .substring(packageSource.indexOf("classes") + 8, relativePath.lastIndexOf("."));
        return className;
    }

    public static List<Class<?>> getClassesByAnnotation(String packageSource, Class<? extends Annotation> annotationClass) throws Exception {
        List<Class<?>> toReturn = new ArrayList<>();
        List<Class<?>> allClasses = getAllClasses(packageSource);

        for (Class<?> tempoClass : allClasses) {
            if (tempoClass.isAnnotationPresent(annotationClass)) {
                toReturn.add(tempoClass);
            }
        }

        return toReturn;
    }

    public static void scan_url(Class<?> annotedClass, HashMap<String, Mapping> map, String key) throws Exception {
        Method[] methods = annotedClass.getDeclaredMethods();

        for (Method method : methods) {
            if (method.isAnnotationPresent(Get.class)) {
                Get annotation = method.getAnnotation(Get.class);
                if (map.containsKey(annotation.url())) {
                    throw new Exception("TOO MUCH CONTROLLER FOUND");
                }
                if (annotation.url().equals(key)) {
                    map.put(annotation.url(), new Mapping(annotedClass.getName(), method.getName()));
                }
            }
        }
    }

    public static void scan_all_url(List<Class<?>> listClasses, HashMap<String, Mapping> map, String key) throws Exception {
        for (Class<?> clazz : listClasses) {
            scan_url(clazz, map, key);
        }
    }
}
