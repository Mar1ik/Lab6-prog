package client.managers;

import org.example.Worker;
import org.example.randomizer.WorkerGenerator;
import server.exceptions.NoElementException;
import server.managers.CollectionManager;

public class UpdateByIdCMD implements BasicCommand {
    @Override
    public void execute(String[] args) throws Exception {
        boolean elementInCollection = false;
        Long id = Long.parseLong(args[1]);

        for (String key : CollectionManager.getTable().keySet()) {
            if (CollectionManager.getTable().get(key).getId().equals(id)) {
                elementInCollection = true;
                Worker worker = WorkerGenerator.createWorker(id);
                CollectionManager.remove(key);
                CollectionManager.add(key, worker);
                worker.setId(id);
            }
        }
        if (!elementInCollection) {
            try {
                throw new NoElementException(id);
            } catch (NoElementException e) {
                System.out.println("No element with id " + id + " found");
            }
        }
        System.out.println("Invalid arguments");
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
