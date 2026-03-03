# ISS Tracker: Manual JSON Parser (JavaBasics_Task_203_V0.1)

## 📖 Description
This project focuses on extracting specific data from a JSON response without using third-party parsing libraries. By sending a request to the ISS Current Location API, the application retrieves a raw JSON string and manually identifies the positions of coordinates using `String` methods. This exercise strengthens foundational knowledge of text processing in Java.

## 📋 Requirements Compliance
- **HttpClient**: Perform a GET request to the ISS API.
- **Manual Parsing**: Locate the `iss_position` object within the raw string.
- **String Manipulation**: Use `indexOf` and `substring` to isolate latitude and longitude values.
- **Formatting**: Output the results in a clean, user-friendly format.
- **Error Handling**: Use `try-catch` blocks to manage potential network and parsing issues.

## 🚀 Architectural Stack
- Java 11+ (Standard HTTP Client and String API)

## 🏗️ Implementation Details
The core logic involves finding the `iss_position` block first to narrow down the search area. Then, a helper method `extractQuotedValue` is used to find the keys and extract the values enclosed in quotes. This approach avoids the overhead of large libraries for simple one-off tasks.

## 📋 Expected result
```text
Connection status: 200 OK
Current ISS Coordinates: latitude = -15.4231, longitude = 124.9821
```

## 💻 Code Example

Project Structure:

    src/com/yurii/pavlenko/
                    └── Solution.java

Code
```java
package com.yurii.pavlenko;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Solution {

    public static void main(String[] args) {
        String issApiUrl = "http://api.open-notify.org/iss-now.json";
        processIssLocation(issApiUrl);
    }

    public static void processIssLocation(String urlSpec) {
        HttpClient client = HttpClient.newHttpClient();

        try {
            URI uri = URI.create(urlSpec);
            HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                System.out.println("Connection status: 200 OK");
                String jsonBody = response.body();

                int startPos = jsonBody.indexOf("iss_position");
                int startBrace = jsonBody.indexOf('{', startPos);
                int endBrace = jsonBody.indexOf('}', startBrace);

                String positionFragment = jsonBody.substring(startBrace, endBrace + 1);
                String latitude = extractQuotedValue(positionFragment, "latitude");
                String longitude = extractQuotedValue(positionFragment, "longitude");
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

    private static String extractQuotedValue(String jsonFragment, String fieldName) {
        int keyPos = jsonFragment.indexOf("\"" + fieldName + "\"");
        int colonPos = jsonFragment.indexOf(':', keyPos);
        int firstQuote = jsonFragment.indexOf('"', colonPos + 1);
        int secondQuote = jsonFragment.indexOf('"', firstQuote + 1);

        return jsonFragment.substring(firstQuote + 1, secondQuote);
    }
}
```

## ⚖️ License
This project is licensed under the **MIT License**.

Copyright (c) 2026 Yurii Pavlenko

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files...

License: [MIT](LICENSE)
