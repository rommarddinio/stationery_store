package org.example;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.Utils.ClientThread;
import org.example.Utils.HibernateSessionConfig;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Main {
    private static final Logger consoleLogger = LogManager.getLogger("org.example.connection");
    private static final int PORT_NUMBER = 9090;
    private static ServerSocket serverSocket;
    private static ClientThread clientHandler;
    private static Thread thread;
    private static final List<Socket> currentSockets = Collections.synchronizedList(new ArrayList<>());
    public static void main(String[] args) throws IOException {
        HibernateSessionConfig.getSessionFactory();
        serverSocket = new ServerSocket(PORT_NUMBER);
        while (true) {
            synchronized (currentSockets) {
                Iterator<Socket> iterator = currentSockets.iterator();
                while (iterator.hasNext()) {
                    Socket socket = iterator.next();
                    if (socket.isClosed()) {
                        iterator.remove();
                    }
                }
            }
            consoleLogger.info("Количество подключений: {}", currentSockets.size());
            Socket socket = serverSocket.accept();
            synchronized (currentSockets) {
                currentSockets.add(socket);
            }
            clientHandler = new ClientThread(socket);
            thread = new Thread(clientHandler);
            thread.start();
        }
    }
}
