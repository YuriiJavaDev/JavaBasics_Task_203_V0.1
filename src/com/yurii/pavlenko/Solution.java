package com.yurii.pavlenko;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * ISS coordinate extractor using manual string parsing.
 * Description: Fetches ISS location and extracts latitude/longitude using String methods.
 */
public class Solution {

    public static void main(String[] args) {
        String issApiUrl = "http://api.open-notify.org/iss-now.json";

        processIssLocation(issApiUrl);
    }

    /**
     * Orchestrates the download and manual parsing of the ISS JSON response.
     * @param urlSpec the target API URL string
     */
    public static void processIssLocation(String urlSpec) {
        HttpClient client = HttpClient.newHttpClient();

        try {
            URI uri = URI.create(urlSpec);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .GET()
                    .build();

            // Send request and get response as a full string
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                System.out.println("Connection status: 200 OK");
                String jsonBody = response.body();

                // Find the boundaries of the "iss_position" object
                int startPos = jsonBody.indexOf("iss_position");
                int startBrace = jsonBody.indexOf('{', startPos);
                int endBrace = jsonBody.indexOf('}', startBrace);

                // Narrow down the search to just the content inside the braces
                String positionFragment = jsonBody.substring(startBrace, endBrace + 1);

                // Extract values using the helper method
                String latitude = extractQuotedValue(positionFragment, "latitude");
                String longitude = extractQuotedValue(positionFragment, "longitude");

                // Final formatted output
                System.out.println("Current ISS Coordinates: latitude = " + latitude + ", longitude = " + longitude);
            } else {
                System.out.println("API Error: Received status code " + response.statusCode());
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Error: Invalid URL format.");
        } catch (IOException e) {
            System.out.println("Network Error: Could not connect to ISS service.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Process was interrupted.");
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    /**
     * Extracts a quoted string value from a JSON fragment based on the field name.
     * @param jsonFragment The part of JSON to search in
     * @param fieldName    The key to find (e.g., "latitude")
     * @return The value between the quotes following the key
     */
    private static String extractQuotedValue(String jsonFragment, String fieldName) {
        // Find the position of the key including quotes
        int keyPos = jsonFragment.indexOf("\"" + fieldName + "\"");
        // Find the colon after the key
        int colonPos = jsonFragment.indexOf(':', keyPos);
        // Find the first and second quote marks for the value
        int firstQuote = jsonFragment.indexOf('"', colonPos + 1);
        int secondQuote = jsonFragment.indexOf('"', firstQuote + 1);

        // Return only the text between quotes
        return jsonFragment.substring(firstQuote + 1, secondQuote);
    }
}