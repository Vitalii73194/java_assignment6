import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class Main {
    private static final String FILE_URL = "https://ewib.nbp.pl/plewibnra?dokNazwa=plewibnra.txt";

    private static String downloadFile() throws Exception {

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FILE_URL))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "HTTP error: " + response.statusCode()
            );
        }

        return response.body();
    }

    private static String findBank(String content, String bankNumber) {

        String[] lines = content.split("\\R");

        for (String line : lines) {
            if(line.length() >= 3 && line.substring(0, 3).equals(bankNumber)) {
                return line.trim();
            }
        }

        return null;
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter first 3 digits: ");
        String bankNumber = scanner.nextLine().trim();

        if (!bankNumber.matches("\\d{3}")) {
            System.out.println("Invalid bank number!");
            return;
        }

        try {
            String content = downloadFile();

            String result = findBank(content, bankNumber);

            if (result != null) {
                System.out.println("Bank found: " + result);
            } else {
                System.out.println("Bank not found.");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}