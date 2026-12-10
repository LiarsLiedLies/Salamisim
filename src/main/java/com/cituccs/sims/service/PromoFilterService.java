package com.cituccs.sims.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.regex.Pattern;

// blocks ads and promotional posts, salamisim is only for personal memories.
// each sign of an ad adds points, and the post is rejected if the total reaches the limit.
// one word alone (like "sale" in a real story) is not enough to block a post.
@Service
public class PromoFilterService {

    public static final int BLOCK_SCORE = 4;

    // common english and tagalog/taglish selling phrases
    private static final List<String> PROMO_WORDS = List.of(
            "promo", "discount", "for sale", "on sale", "buy now", "order now", "shop now",
            "dm for price", "pm for price", "dm me", "pm me", "pm sent", "free shipping", "free delivery",
            "limited offer", "limited time", "best price", "cash on delivery", "cod", "click here",
            "subscribe", "follow us", "follow our page", "visit our", "giveaway", "legit seller",
            "mura", "benta", "bili na", "pabili", "available na", "order na", "sale na"
    );

    private static final List<Pattern> PROMO_PATTERNS = PROMO_WORDS.stream()
            // \b means word boundary, so "cod" does not match words like "code"
            .map(word -> Pattern.compile("\\b" + Pattern.quote(word) + "\\b", Pattern.CASE_INSENSITIVE))
            .toList();

    private static final Pattern LINK = Pattern.compile(
            "(https?://|www\\.)\\S+|\\b\\S+\\.(com|net|ph|shop|store)\\b", Pattern.CASE_INSENSITIVE);

    // philippine mobile numbers like 09171234567, 0917 123 4567 or +639171234567
    private static final Pattern PHONE = Pattern.compile("(\\+63|\\b0)9\\d{2}[\\s-]?\\d{3}[\\s-]?\\d{4}\\b");

    // prices like P500, PHP 1,200 or the peso sign (₱)
    private static final Pattern PRICE = Pattern.compile(
            "(₱\\s?\\d|\\bphp\\s?\\d|\\bp\\d{2,})", Pattern.CASE_INSENSITIVE);

    private static final Pattern MANY_EXCLAMATIONS = Pattern.compile("!{3,}");

    public int score(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        int score = 0;

        for (Pattern pattern : PROMO_PATTERNS) {
            if (pattern.matcher(text).find()) {
                score += 2;
            }
        }
        if (LINK.matcher(text).find()) {
            score += 3;
        }
        if (PHONE.matcher(text).find()) {
            score += 3;
        }
        if (PRICE.matcher(text).find()) {
            score += 2;
        }
        if (MANY_EXCLAMATIONS.matcher(text).find()) {
            score += 1;
        }
        if (isMostlyCapitals(text)) {
            score += 1;
        }
        return score;
    }

    public boolean isPromotional(String text) {
        return score(text) >= BLOCK_SCORE;
    }

    // checks all the given text together, for example the place name, title and story
    public void check(String... parts) {
        StringBuilder text = new StringBuilder();
        for (String part : parts) {
            if (part != null) {
                text.append(part).append(" ");
            }
        }
        if (isPromotional(text.toString())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "This looks like an ad or promotional post. Salamisim is only for personal memories.");
        }
    }

    // shouting in all caps is common in ads, but only count it for longer text
    private boolean isMostlyCapitals(String text) {
        int letters = 0;
        int capitals = 0;
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                letters++;
                if (Character.isUpperCase(c)) {
                    capitals++;
                }
            }
        }
        return letters >= 20 && capitals * 2 > letters;
    }
}
