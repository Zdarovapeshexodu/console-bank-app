package com.bankapp.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;




public class JsonFileManager {
    private static final String DATA_DIR = "data";
    private final ObjectMapper objectMapper;

    public JsonFileManager() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        createDataDirectory();
    }

    private void createDataDirectory() {
        try {
            Path path = Paths.get(DATA_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);

            }
        } catch (IOException e) {

        }
    }

    public <T> T readFromFile(String filename, TypeReference<T> typeReference) {
        File file = new File(DATA_DIR + File.separator + filename);
        if (!file.exists()) {
            return null;
        }

        try {
            return objectMapper.readValue(file, typeReference);
        } catch (IOException e) {

            return null;
        }
    }

    public <T> void writeToFile(String filename, T data) {
        File file = new File(DATA_DIR + File.separator + filename);
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            objectMapper.writeValue(file, data);
        } catch (IOException e) {

        }
    }

    public void deleteFile(String filename) {
        File file = new File(DATA_DIR + File.separator + filename);
        if (file.exists()) {
            boolean deleted = file.delete();
            if (deleted) {

            }
        }
    }
}