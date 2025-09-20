package server;

import server.managers.CollectionManager;
import server.managers.CommandManager;
import org.example.*;
import server.managers.commands.SaveCMD;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.TreeMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

public class UDPserver {
    public static void main(String[] args) throws Exception {
        CommandManager commandManager = new CommandManager();
        DatagramSocket serverSocket = new DatagramSocket(5000);
        CollectionManager collectionManager = new CollectionManager();

        // Load saved collection if available
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            TypeReference<TreeMap<String, Worker>> typeRef = new TypeReference<TreeMap<String, Worker>>() {};
            TreeMap<String, Worker> loadedTable = objectMapper.readValue(new File("backup.json"), typeRef);
            CollectionManager.setTable(loadedTable);
            System.out.println("Collection loaded from backup.json");
        } catch (IOException e) {
            System.out.println("No saved collection found, starting with an empty collection");
        }

        byte[] receiveData = new byte[4096];
        byte[] sendData;
        while (true) {
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
            serverSocket.receive(receivePacket);
            String command = new String(receivePacket.getData(), 0, receivePacket.getLength());
            String[] parts = command.split(" ");

            InetAddress IPAddress = receivePacket.getAddress();
            int port = receivePacket.getPort();

            if (parts[0].equals("ping")) {
                sendData = "pong".getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, IPAddress, port);
                serverSocket.send(sendPacket);
            } else if (parts[0].equals("insert")) {
                // Receive and deserialize the Worker object
                byte[] workerData = new byte[4096];
                DatagramPacket workerPacket = new DatagramPacket(workerData, workerData.length);
                serverSocket.receive(workerPacket);

                ByteArrayInputStream bais = new ByteArrayInputStream(workerPacket.getData());
                ObjectInputStream ois = new ObjectInputStream(bais);
                Worker worker = (Worker) ois.readObject();

                collectionManager.add(parts[1], worker);
                System.out.println("Received object: " + worker);
            } else if (parts[0].equals("update")) {
                // Send collection to client
                ObjectMapper objectMapper = new ObjectMapper();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ObjectOutputStream oos = new ObjectOutputStream(baos);
                oos.writeObject(CollectionManager.getTable());
                oos.flush();
                byte[] collectionData = baos.toByteArray();

                DatagramPacket sendPacket = new DatagramPacket(collectionData, collectionData.length, IPAddress, port);
                serverSocket.send(sendPacket);

                // Receive updated collection from client
                byte[] updateReceiveData = new byte[4096];
                DatagramPacket updateReceivePacket = new DatagramPacket(updateReceiveData, updateReceiveData.length);
                serverSocket.receive(updateReceivePacket);

                ByteArrayInputStream updateBais = new ByteArrayInputStream(updateReceivePacket.getData());
                ObjectInputStream updateOis = new ObjectInputStream(updateBais);
                TreeMap<String, Worker> updatedCollection = (TreeMap<String, Worker>) updateOis.readObject();

                CollectionManager.setTable(updatedCollection);
                System.out.println("Collection updated by client.");
            } else if (parts[0].equals("show")) {
                // Execute show command and send result to client
                String result = commandManager.startExecuting(command);
                sendData = result.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, IPAddress, port);
                serverSocket.send(sendPacket);
            } else if (parts[0].equals("exit")) {
                System.out.println("Received exit command from client. Saving collection...");
                SaveCMD saveCMD = new SaveCMD();
                saveCMD.execute(new String[]{"save", "backup"});
                System.out.println("Collection saved.");
            } else {
                System.out.println("Received command: " + command);
                String result;
                try {
                    result = commandManager.startExecuting(command);
                    sendData = result.getBytes();
                    DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, IPAddress, port);
                    serverSocket.send(sendPacket);
                } catch (Exception e) {
                    result = "Error executing command: " + e.getMessage();
                    sendData = result.getBytes();
                    DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, IPAddress, port);
                    serverSocket.send(sendPacket);
                }
            }
        }
    }
}
