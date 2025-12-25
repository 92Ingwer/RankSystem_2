package org.kim.rankSystem.utility;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.kim.rankSystem.RankSystem;

import java.io.File;
import java.util.HashMap;

public class FileUtil {

    public static final File MAIN_DIR = new File(RankSystem.getInstance().getDataFolder().getPath());
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void init() {
        if (!MAIN_DIR.exists()) {
            MAIN_DIR.mkdir();
        }
    }

    public static void createFile(String name) {
        File file = new File(MAIN_DIR, name + ".json");
        if (!fileExists(file)) {
            try {
                file.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean fileExists(File file) {
        return file.exists();
    }

    public static void write(File file, HashMap<String, String> val) {
        ObjectNode jsonNode = objectMapper.createObjectNode();
        for (String key : val.keySet()) {
            jsonNode.put(key, val.get(key));
        }
        try {
            objectMapper.writeValue(file, jsonNode);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String read(File file, String key) {
        String value = "";
        try {
            JsonNode jsonNode = objectMapper.readTree(file);
            value = jsonNode.get(key).asText();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return value;
    }
}

