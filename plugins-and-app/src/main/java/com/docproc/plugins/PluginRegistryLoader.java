package com.docproc.plugins;

import com.docproc.api.Strategy;
import com.docproc.domain.Document;
import com.docproc.domain.ProcessingResult;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
/**
 * @brief Descubre, valida e instancia estrategias de procesamiento mediante Reflection.
 */

public class PluginRegistryLoader {

    private static final String PLUGINS_PACKAGE = "com.docproc.plugins";
    private static final List<String> FALLBACK_CLASS_NAMES = List.of(
            "com.docproc.plugins.FastSummaryStrategy",
            "com.docproc.plugins.KeywordExtractStrategy",
            "com.docproc.plugins.ScalaDeepAnalyticsStrategy"
    );
    /**
     * @brief Busca clases candidatas, valida su contrato y construye las estrategias.
     * @return Lista inmutable de estrategias listas para usarse en AdaptiveProcessor.
     */
    public List<Strategy<Document, ProcessingResult>> loadPlugins() {
        Set<String> candidateNames = discoverCandidateClassNames();
        List<Strategy<Document, ProcessingResult>> loaded = new ArrayList<>();

        for (String className : candidateNames) {
            try {
                Class<?> rawClass = Class.forName(className);
                if (!isValidStrategyClass(rawClass)) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                Class<? extends Strategy<Document, ProcessingResult>> strategyClass =
                        (Class<? extends Strategy<Document, ProcessingResult>>) rawClass;

                Constructor<? extends Strategy<Document, ProcessingResult>> ctor =
                        strategyClass.getDeclaredConstructor();
                ctor.setAccessible(true);
                Strategy<Document, ProcessingResult> instance = ctor.newInstance();

                if (instance.id() != null && !instance.id().isBlank()) {
                    loaded.add(instance);
                }
            } catch (ReflectiveOperationException | RuntimeException ex) {
                System.err.println("Plugin omitido por validacion/instanciacion (" + className + "): " + ex.getMessage());
            }
        }

        return List.copyOf(loaded);
    }

    private Set<String> discoverCandidateClassNames() {
        Set<String> names = new LinkedHashSet<>(FALLBACK_CLASS_NAMES);
        String path = PLUGINS_PACKAGE.replace('.', '/');
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        if (classLoader == null) {
            classLoader = PluginRegistryLoader.class.getClassLoader();
        }

        try {
            Enumeration<URL> resources = classLoader.getResources(path);
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                if ("file".equals(resource.getProtocol())) {
                    File dir = new File(resource.getFile());
                    File[] files = dir.listFiles();
                    if (files != null) {
                        for (File file : files) {
                            if (file.isFile() && file.getName().endsWith(".class") && !file.getName().contains("$")) {
                                String simpleName = file.getName().substring(0, file.getName().length() - 6);
                                names.add(PLUGINS_PACKAGE + "." + simpleName);
                            }
                        }
                    }
                }
            }
        } catch (IOException ignored) {
            // Mantiene los nombres de respaldo si el recurso no es un directorio local
        }

        return names;
    }

    private boolean isValidStrategyClass(Class<?> clazz) {
        int mods = clazz.getModifiers();
        return !Modifier.isInterface(mods)
                && !Modifier.isAbstract(mods)
                && Strategy.class.isAssignableFrom(clazz);
    }
}