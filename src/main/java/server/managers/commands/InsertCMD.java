package server.managers.commands;

import server.exceptions.BuildWorkerEX;
import server.exceptions.WrongArgEX;
import server.managers.CollectionManager;
import server.resources.Worker;
import server.resources.randomizer.*;

import java.util.Scanner;

public class InsertCMD implements BasicCommand {
    @Override
    public String execute(String[] args) throws Exception {
        return "Data get from client";
    }

    @Override
    public String getDescription() {
        return "insert element into collection";
    }

    @Override
    public String getName() {
        return "insert";
    }
}