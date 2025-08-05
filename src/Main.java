import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Main{

    public void init() throws IOException {
        ServerSocket server = new ServerSocket(8080);

        var isAlive = true;
        while (isAlive) {
            System.out.println("Esperando cliente...");
            var socket = server.accept();
            System.out.println("¡Cliente conectado!");
            dispatchWorker(socket);
        }
    }
    public void dispatchWorker(Socket socket) throws IOException{
          new Thread(
                  ()->{
                      try{
                          handleRequest(socket);
                      }catch (IOException e){
                          throw new RuntimeException(e);
                      }
                  }
          ).start();
    }

    public void handleRequest(Socket socket) throws IOException{
        var reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
           if (line.startsWith("GET")) {
               var resource = line.split(" ")[1].replace("\"", "");
             System.out.println("El cliente esta pidiendo: " + resource);
             //enviar resppnse
           sendResponse(socket, resource);
           }
        }
    }

    public String getContentType(String filename) {
        filename = filename.toLowerCase();
        if (filename.endsWith(".html") || filename.endsWith(".htm")) {
            return "text/html";
        } else if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (filename.endsWith(".gif")) {
            return "image/gif";
        } else if (filename.endsWith(".png")) {
            return "image/png";
        } else if (filename.endsWith(".css")) {
            return "text/css";
        } else if (filename.endsWith(".js")) {
            return "application/javascript";
        } else if (filename.endsWith(".json")) {
            return "application/json";
        } else if (filename.endsWith(".mp4")) {
            return "video/mp4";
        } else {
            return "application/octet-stream";
        }
    }


    public void sendResponse(Socket socket, String resource) throws IOException {

        if (!resource.startsWith("/")) {
            resource = "/" + resource;
        }

        File res = new File("resources" + resource);

        OutputStream output = socket.getOutputStream();

        if (res.exists() && res.isFile()) {
            String contentType = getContentType(res.getName());

            String header = "HTTP/1.1 200 OK\r\n" +
                    "Content-Type: " + contentType + "\r\n" +
                    "Content-Length: " + res.length() + "\r\n" +
                    "Connection: close\r\n\r\n";

            output.write(header.getBytes());

            FileInputStream fis = new FileInputStream(res);
            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = fis.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }

            fis.close();
        } else {
            String body404 = "<html><head><title>404 Not Found</title></head>" +
                    "<body><h1>404 - Archivo no encontrado</h1></body></html>";

            String header = "HTTP/1.1 404 Not Found\r\n" +
                    "Content-Type: text/html\r\n" +
                    "Content-Length: " + body404.getBytes().length + "\r\n" +
                    "Connection: close\r\n\r\n";

            output.write(header.getBytes());
            output.write(body404.getBytes());
        }

        output.close();
        socket.close();
    }



    public static void main(String[] args) throws IOException {
        Main main = new Main();
        main.init();

    }




}
/*
            //Response

        }
        server.close();
 */