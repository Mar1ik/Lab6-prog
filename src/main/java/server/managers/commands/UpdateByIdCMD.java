package server.managers.commands;

import server.exceptions.NoElementException;
import server.managers.CollectionManager;
import org.example.*;
import org.example.randomizer.WorkerGenerator;

import java.util.Scanner;

public class UpdateByIdCMD implements BasicCommand {
    @Override
    public String execute(String[] args) throws Exception {
        return "Data get from client";
    }

    @Override
    public String getDescription() {
        return "this command change you data by ID";
    }

    @Override
    public String getName() {
        return "update";
    }
}
