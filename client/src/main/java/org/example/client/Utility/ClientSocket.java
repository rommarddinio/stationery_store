package org.example.client.Utility;
import lombok.Getter;
import lombok.Setter;
import org.example.client.Models.Entities.User;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


@Getter
@Setter
public class ClientSocket {
    private static final ClientSocket SINGLE_INSTANCE = new ClientSocket();
    private static Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private static User user = new User();
    private ClientSocket() {
        try {
            socket = new Socket("localhost", 9090);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream());
        } catch (Exception e) {
        }
    }

    public static ClientSocket getInstance() {
        return SINGLE_INSTANCE;
    }

    public static Socket getSocket() {return socket; }

    public static User getUser() { return user; }

    public static void setUser(User user1 ) { user = user1; }

}
