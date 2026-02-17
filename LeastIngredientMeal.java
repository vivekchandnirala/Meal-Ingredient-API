import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class LeastIngredientMeal {

    public static void main(String[] args) throws Exception {

        String alphabet = "abcdefghijklmnopqrstuvwxyz";
        int minCount = Integer.MAX_VALUE;
        String minMealName = "";

        HttpClient client = HttpClient.newHttpClient();

        for (char letter : alphabet.toCharArray()) {

            String url = "https://www.themealdb.com/api/json/v1/1/search.php?f=" + letter;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            String body = response.body();

            if (!body.contains("\"meals\":")) continue;
            if (body.contains("\"meals\":null")) continue;

            // Split meals manually (simple parsing)
            String[] meals = body.split("\"strMeal\"");

            for (int i = 1; i < meals.length; i++) {

                String mealPart = meals[i];

                // Get meal name
                String mealName = mealPart.split("\"")[1];

                int count = 0;

                for (int j = 1; j <= 20; j++) {
                    if (mealPart.contains("\"strIngredient" + j + "\":\"")
                            && !mealPart.contains("\"strIngredient" + j + "\":\"\"")) {
                        count++;
                    }
                }

                if (count < minCount) {
                    minCount = count;
                    minMealName = mealName;
                }
            }
        }

        System.out.println("Meal with Least Ingredients:");
        System.out.println("Meal Name: " + minMealName);
        System.out.println("Ingredient Count: " + minCount);
    }
}