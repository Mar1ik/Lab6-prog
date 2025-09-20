package client.system;

import client.managers.InsertCMD;
import org.example.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.randomizer.WorkerGenerator;
import server.managers.CollectionManager;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.Scanner;
import java.util.TreeMap;

public class Client {
    private DatagramChannel server;
    private InetSocketAddress serverAddress;

    public Client() throws IOException {
        this.server = DatagramChannel.open();
        this.serverAddress = new InetSocketAddress("localhost", 5000);
    }

    public static void main(String[] args) throws Exception {
        Client client = new Client();
        client.waitForServer();
        client.run();
    }

    public void waitForServer() {
        System.out.println("Waiting for server...");
        while (true) {
            try {
                ByteBuffer buffer = ByteBuffer.wrap("ping".getBytes());
                server.send(buffer, serverAddress);
                buffer.clear();

                ByteBuffer responseBuffer = ByteBuffer.allocate(1024);
                server.receive(responseBuffer);
                String response = new String(responseBuffer.array()).trim();
                if ("pong".equals(response)) {
                    System.out.println("Server is up!");
                    break;
                }
            } catch (IOException e) {
                System.out.println("Server not available, retrying...");
            }
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Client interrupted while waiting for server", e);
            }
        }
    }

    public void run() throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("Enter a command:");
            String command = scanner.nextLine().trim();
            if (command.isEmpty()) {
                System.out.println("Command cannot be empty. Please try again.");
                continue;
            }

            String[] parts = command.split(" ");
            ByteBuffer buffer;

            if (parts[0].equals("exit")) {
                buffer = ByteBuffer.wrap(command.getBytes());
                server.send(buffer, serverAddress);
                System.out.println("Client is exiting...");
                break;
            } else if (parts[0].equals("insert")) {
                if (parts.length < 2) {
                    System.out.println("Command 'insert' requires a key. Please try again.");
                    continue;
                }
                buffer = ByteBuffer.wrap(command.getBytes());
                server.send(buffer, serverAddress);
                buffer.clear();

                InsertCMD insertCMD = new InsertCMD();
                Worker worker = insertCMD.getWorker();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ObjectOutputStream oos = new ObjectOutputStream(baos);
                oos.writeObject(worker);
                oos.flush();

                byte[] workerBytes = baos.toByteArray();
                buffer = ByteBuffer.wrap(workerBytes);
                server.send(buffer, serverAddress);
                buffer.clear();
            } else if (parts[0].equals("update")) {
                if (parts.length < 2) {
                    System.out.println("Command 'update' requires an ID. Please try again.");
                    continue;
                }
                // Request collection from server
                buffer = ByteBuffer.wrap(command.getBytes());
                server.send(buffer, serverAddress);
                buffer.clear();

                ByteBuffer receiveBuffer = ByteBuffer.allocate(4096);
                server.receive(receiveBuffer);

                ByteArrayInputStream bais = new ByteArrayInputStream(receiveBuffer.array());
                ObjectInputStream ois = new ObjectInputStream(bais);
                TreeMap<String, Worker> collection = (TreeMap<String, Worker>) ois.readObject();

                // Update the collection
                Long id = Long.parseLong(parts[1]);
                boolean elementInCollection = false;
                for (String key : collection.keySet()) {
                    if (collection.get(key).getId().equals(id)) {
                        elementInCollection = true;
                        Worker worker = WorkerGenerator.createWorker(id);
                        collection.put(key, worker);
                        System.out.println("Element updated.");
                        break;
                    }
                }
                if (!elementInCollection) {
                    System.out.println("No element with id " + id + " found");
                }

                // Send updated collection back to server
                ByteArrayOutputStream updateBaos = new ByteArrayOutputStream();
                ObjectOutputStream updateOos = new ObjectOutputStream(updateBaos);
                updateOos.writeObject(collection);
                updateOos.flush();

                byte[] updateBytes = updateBaos.toByteArray();
                buffer = ByteBuffer.wrap(updateBytes);
                server.send(buffer, serverAddress);
                buffer.clear();
            } else if (parts[0].equals("show")) {
                buffer = ByteBuffer.wrap(command.getBytes());
                server.send(buffer, serverAddress);
                buffer.clear();

                ByteBuffer responseBuffer = ByteBuffer.allocate(4096);
                server.receive(responseBuffer);
                String response = new String(responseBuffer.array()).trim();
                System.out.println("Collection: \n" + response);
            } else {
                buffer = ByteBuffer.wrap(command.getBytes());
                server.send(buffer, serverAddress);
                buffer.clear();

                ByteBuffer responseBuffer = ByteBuffer.allocate(4096);
                server.receive(responseBuffer);
                String response = new String(responseBuffer.array()).trim();
                System.out.println("FROM SERVER: " + response);
            }
        }
    }
}
