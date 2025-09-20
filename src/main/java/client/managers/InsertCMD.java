package client.managers;

import client.exceptions.BuildWorkerEX;
import client.exceptions.IdCopyEX;
import client.exceptions.WrongArgEX;
import client.resources.randomizer.WorkerGenerator;
import org.example.Worker;

public class InsertCMD implements BasicCommand {
    private Worker worker;
    @Override
    public void execute(String[] args) throws Exception {
        System.out.println("Starting execute program");
        if (args.length == 2) {
            try {
                Worker worker = WorkerGenerator.createWorker(0L);
                CollectionManager.add(args[1], worker);
            } catch (WrongArgEX e) {
                System.out.println(e.getMessage());
            } catch (BuildWorkerEX e) {
                System.out.println(e.getMessage());
                System.out.println("Program has returned for a safe state");
            }
        } else {
            throw new WrongArgEX("Error!!!\nPRINT KEY");
        }
    }



    @Override
    public String getDescription() {
        return "insert element into collection";
    }

    @Override
    public String getName() {
        return "insert";
    }

    public Worker getWorker() throws WrongArgEX, IdCopyEX, BuildWorkerEX {
        Worker worker = WorkerGenerator.createWorker(0L);
        return worker;
    }
}
