package server.managers.commands;

import server.exceptions.WrongArgEX;
import server.managers.CollectionManager;
import server.managers.Validator;
import org.example.Worker;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.TreeMap;

public class LoadCMD implements BasicCommand {
    @Override
    public String execute(String[] args) throws Exception {
        String filename = args[1] + ".json";
        TreeMap<String, Worker> collectionManager = CollectionManager.getTable();

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());

            JavaType mapType = objectMapper.getTypeFactory().constructMapType(TreeMap.class, String.class, Worker.class);
            TreeMap<String, Worker> myMap = objectMapper.readValue(new File(filename), mapType);

            StringBuilder result = new StringBuilder();
            for (String key : myMap.keySet()) {
                try {
                    Validator.WorkerISValid(myMap.get(key));
                    collectionManager.put(key, myMap.get(key));
                    result.append("Loaded worker with key ").append(key).append("\n");
                } catch (WrongArgEX e) {
                    result.append("Error in JSON table at key ").append(key).append(": ").append(e.getMessage()).append("\n");
                }
            }

            System.out.println(result.toString().trim());
            return "Load has completed successfully";

        } catch (IOException | NullPointerException e) {
            System.out.println("Error reading your file: " + e.getMessage());
            return "Error reading your file: " + e.getMessage();
        }
    }

    @Override
    public String getDescription() {
        return "This command loads a list from your saved JSON file";
    }

    @Override
    public String getName() {
        return "load";
    }
}
