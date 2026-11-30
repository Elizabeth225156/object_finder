
import java.util.Scanner;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

public class Main {
    public static void main(String[] args)
            throws IOException, InterruptedException {

        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter a sky object (301 for Moon): ");
        String obj = scanner.nextLine().strip();

        if (obj.isEmpty()) {
            System.out.println("Did not enter object.");
            scanner.close();
            return;
        }

        System.out.println("Chosen object: " + obj);

        String startDate = LocalDate.now().toString();
        String stopDate = LocalDate.now().plusDays(1).toString();

        String params =
                "format=json" +
                "&COMMAND=" + encode("'" + obj + "'") +
                "&OBJ_DATA=" + encode("'YES'") +
                "&MAKE_EPHEM=" + encode("'YES'") +
                "&EPHEM_TYPE=" + encode("'OBSERVER'") +
                "&CENTER=" + encode("'500@399'") +
                "&START_TIME=" + encode("'" + startDate + "'") +
                "&STOP_TIME=" + encode("'" + stopDate + "'") +
                "&STEP_SIZE=" + encode("'1 d'") +
                "&QUANTITIES=" + encode("'1,9,20'");

        String url = "https://ssd.jpl.nasa.gov/api/horizons.api?"
                + params;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        System.out.println("\nConnecting to NASA JPL Horizons");

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("\nStatus Code: " + response.statusCode());

        if (response.statusCode() == 200) {
            System.out.println("\nAPI Response:");
            System.out.println(response.body());
        } else {
            System.out.println("\nRequest failed:");
            System.out.println(response.body());
        }

        scanner.close();
    }

    public static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
