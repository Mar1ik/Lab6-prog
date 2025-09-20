package server.managers.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import server.managers.CollectionManager;
import org.example.Worker;

import java.io.File;
import java.io.IOException;
import java.util.TreeMap;

public class SaveCMD implements BasicCommand {
    @Override
    public String execute(String[] args) throws IOException {
        String filename = "collection.json"; // Имя файла по умолчанию
        if (args.length > 1) {
            filename = args[1] + ".json";
        }

        TreeMap<String, Worker> collection = CollectionManager.getTable();

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.writeValue(new File(filename), collection);
            System.out.println("Collection saved successfully to " + filename);
        } catch (IOException e) {
            e.printStackTrace();
            throw new IOException("Error saving the collection to file: " + e.getMessage());
        }

        return "Collection saved successfully.";
    }

    @Override
    public String getDescription() {
        return "Saves the collection to a file.";
    }

    @Override
    public String getName() {
        return "save";
    }
}
