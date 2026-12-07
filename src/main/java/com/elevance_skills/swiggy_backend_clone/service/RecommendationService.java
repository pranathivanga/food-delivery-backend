
package com.elevance_skills.swiggy_backend_clone.service;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RecommendationService {

    private final MongoTemplate mongoTemplate;

    public RecommendationService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public List<Document> recommend(String userEmail) {

        List<Document> orders = mongoTemplate.find(
                Query.query(Criteria.where("userEmail").is(userEmail)),
                Document.class,
                "orders"
        );

        List<Document> restaurants =
                mongoTemplate.findAll(Document.class, "restaurants");

        Map<String, Integer> cuisineCounts = new HashMap<>();
        Map<String, Integer> itemCounts = new HashMap<>();
        Set<String> orderedRestaurantIds = new HashSet<>();

        // Collect the user's order history.
        for (Document order : orders) {

            String restaurantId = stringValue(order.get("restaurantId"));

            if (restaurantId != null) {
                orderedRestaurantIds.add(restaurantId);
            }

            for (Object rawItem : listValue(order.get("items"))) {

                if (!(rawItem instanceof Document item)) {
                    continue;
                }

                String itemName = normalize(item.get("itemName"));

                if (itemName != null) {
                    itemCounts.merge(itemName, 1, Integer::sum);
                }
            }
        }

        // Match ordered restaurant IDs with restaurant documents.
        Map<String, Document> restaurantById = new HashMap<>();

        for (Document restaurant : restaurants) {

            String id = stringValue(restaurant.get("_id"));

            if (id != null) {
                restaurantById.put(id, restaurant);
            }
        }

        // Calculate cuisine preferences from order history.
        for (Document order : orders) {

            String restaurantId = stringValue(order.get("restaurantId"));

            Document restaurant = restaurantById.get(restaurantId);

            if (restaurant == null) {
                continue;
            }

            String cuisine = normalize(restaurant.get("cuisine"));

            if (cuisine != null) {
                cuisineCounts.merge(cuisine, 1, Integer::sum);
            }
        }

        List<Document> results = new ArrayList<>();

        // Prevent duplicate restaurant recommendations.
        Set<String> seenRestaurants = new HashSet<>();

        for (Document restaurant : restaurants) {

            if (Boolean.FALSE.equals(restaurant.getBoolean("active"))) {
                continue;
            }

            String id = stringValue(restaurant.get("_id"));

            // Do not recommend restaurants the user has already ordered from.
            if (id != null && orderedRestaurantIds.contains(id)) {
                continue;
            }

            String name = normalize(restaurant.get("name"));

            if (name == null || !seenRestaurants.add(name)) {
                continue;
            }

            String cuisine = normalize(restaurant.get("cuisine"));

            int cuisineScore = cuisine == null
                    ? 0
                    : cuisineCounts.getOrDefault(cuisine, 0) * 20;

            double rating = numberValue(restaurant.get("rating"));
            double popularity = numberValue(restaurant.get("popularity"));

            // Match ordered food items against restaurant tags.
            int itemScore = 0;

            Object tagsRaw = restaurant.get("tags");

            if (tagsRaw instanceof Collection<?> tags) {

                for (Object tag : tags) {

                    String normalizedTag = normalize(tag);

                    if (normalizedTag == null) {
                        continue;
                    }

                    for (Map.Entry<String, Integer> entry : itemCounts.entrySet()) {

                        if (matchesItem(entry.getKey(), normalizedTag)) {
                            itemScore += entry.getValue() * 5;
                        }
                    }
                }
            }

            double score = cuisineScore
                    + (rating * 10.0)
                    + (Math.min(popularity, 100.0) * 0.1)
                    + itemScore;

            Document recommendation = new Document(restaurant);

            recommendation.put("recommendationScore", score);

            String reason;

            if (cuisineScore > 0 && itemScore > 0) {
                reason = "Matches your preferred cuisine and previously ordered food";
            } else if (cuisineScore > 0) {
                reason = "Matches cuisines from your order history";
            } else if (itemScore > 0) {
                reason = "Matches food items from your order history";
            } else {
                reason = "Recommended based on rating and popularity";
            }

            recommendation.put("recommendationReason", reason);

            results.add(recommendation);
        }

        // Highest-scoring restaurants first.
        results.sort((a, b) ->
                Double.compare(
                        numberValue(b.get("recommendationScore")),
                        numberValue(a.get("recommendationScore"))
                )
        );

        return results;
    }

    private static String stringValue(Object value) {
        return value == null ? null : value.toString();
    }

    private static String normalize(Object value) {
        return value == null
                ? null
                : value.toString().trim().toLowerCase(Locale.ROOT);
    }

    private static boolean matchesItem(String itemName, String tag) {
        return itemName.equals(tag)
                || itemName.contains(tag)
                || tag.contains(itemName);
    }

    private static List<?> listValue(Object value) {
        return value instanceof List<?> list
                ? list
                : Collections.emptyList();
    }

    private static double numberValue(Object value) {
        return value instanceof Number number
                ? number.doubleValue()
                : 0.0;
    }
}
