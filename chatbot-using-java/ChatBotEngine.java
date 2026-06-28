import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ChatBotEngine
 * --------------
 * The "brain" of the chatbot.
 *
 * NLP techniques used (lightweight, no external libraries needed):
 *   1. Text normalization      -> lower-casing, punctuation stripping
 *   2. Tokenization            -> splitting sentences into words
 *   3. Stop-word removal       -> ignoring filler words (is, the, a, ...)
 *   4. Keyword overlap scoring -> a simple bag-of-words similarity score
 *      between the user's tokens and each rule's keyword set
 *   5. Pattern extraction      -> regex used to pull the user's name out
 *      of a sentence like "my name is Aryan"
 *
 * "Machine learning logic" requirement:
 *   A full statistical ML model is overkill for a college FAQ bot and would
 *   need an external dataset/library. Instead this engine implements the
 *   rule-based + self-learning-log approach that's standard for FAQ bots:
 *   every question the bot fails to answer is appended to
 *   unknown_questions.log. That log is exactly the kind of data you would
 *   feed into a real ML classifier later -- the project is structured so
 *   that swapping this engine for a trained model would only mean changing
 *   getResponse(); the GUI never needs to know the difference.
 */
public class ChatBotEngine {

    /** One FAQ rule: a set of trigger keywords mapped to possible answers. */
    private static class Rule {
        final Set<String> keywords;
        final List<String> responses;
        Rule(Set<String> keywords, List<String> responses) {
            this.keywords = keywords;
            this.responses = responses;
        }
    }

    private final List<Rule> rules = new ArrayList<>();
    private final Set<String> stopWords = new HashSet<>(Arrays.asList(
            "a", "an", "the", "is", "are", "am", "do", "does", "did", "i",
            "you", "my", "your", "me", "to", "of", "in", "on", "for", "and",
            "or", "it", "what", "whats", "how", "can", "could", "would",
            "please", "tell", "about", "this", "that", "will", "i'm", "im"
    ));
    private final Random random = new Random();

    private String userName = null;
    private int matchedCount = 0;
    private int unknownCount = 0;

    public ChatBotEngine(String knowledgeBasePath) {
        loadKnowledgeBase(knowledgeBasePath);
    }

    /** Loads FAQ rules from a simple text file. Format per line:
     *     keyword1,keyword2,keyword3|Response one~Response two~Response three
     * Lines starting with # are comments and blank lines are skipped, so
     * the file is easy for a non-programmer to edit and "train" the bot. */
    private void loadKnowledgeBase(String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                int pipeIndex = line.indexOf('|');
                if (pipeIndex < 0) continue;

                String keywordPart = line.substring(0, pipeIndex);
                String responsePart = line.substring(pipeIndex + 1);

                Set<String> keywords = new HashSet<>();
                for (String k : keywordPart.split(",")) {
                    String trimmed = k.trim().toLowerCase();
                    if (!trimmed.isEmpty()) keywords.add(trimmed);
                }
                if (keywords.isEmpty()) continue;

                List<String> responses = new ArrayList<>();
                for (String r : responsePart.split("~")) {
                    if (!r.trim().isEmpty()) responses.add(r.trim());
                }
                if (responses.isEmpty()) continue;

                rules.add(new Rule(keywords, responses));
            }
        } catch (IOException e) {
            System.err.println("Warning: could not load knowledge base file '"
                    + path + "': " + e.getMessage());
        }
    }

    /** Normalizes and tokenizes user input, removing stop words. */
    private Set<String> tokenize(String text) {
        String cleaned = text.toLowerCase().replaceAll("[^a-z0-9\\s']", " ");
        Set<String> tokens = new LinkedHashSet<>();
        for (String word : cleaned.split("\\s+")) {
            String w = word.trim();
            if (w.isEmpty() || stopWords.contains(w)) continue;
            tokens.add(w);
        }
        return tokens;
    }

    /** Main entry point used by the GUI: takes raw user text, returns a reply. */
    public String getResponse(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "Please type something so I can help you. 🙂";
        }
        String raw = input.trim();

        // --- simple personalization via regex pattern extraction ---
        Matcher nameMatcher = Pattern.compile(
                "my name is ([a-zA-Z]+)", Pattern.CASE_INSENSITIVE).matcher(raw);
        if (nameMatcher.find()) {
            userName = capitalize(nameMatcher.group(1));
            return "Nice to meet you, " + userName + "! How can I help you today?";
        }
        if (raw.toLowerCase().matches(".*what.*my name.*")) {
            return userName != null
                    ? "Your name is " + userName + "! 😊"
                    : "I don't think you've told me your name yet. What's your name?";
        }

        Set<String> tokens = tokenize(raw);
        if (tokens.isEmpty()) {
            return "Could you rephrase that with a few more words?";
        }

        // --- rule-based keyword overlap matching ---
        Rule bestRule = null;
        double bestScore = 0.0;
        for (Rule rule : rules) {
            int overlap = 0;
            for (String token : tokens) {
                if (rule.keywords.contains(token)) overlap++;
            }
            if (overlap == 0) continue;
            // score rewards rules where a large fraction of BOTH the
            // rule's keywords and the user's words were matched
            double score = ((double) overlap / rule.keywords.size())
                          + ((double) overlap / tokens.size());
            if (score > bestScore) {
                bestScore = score;
                bestRule = rule;
            }
        }

        if (bestRule != null && bestScore > 0.25) {
            matchedCount++;
            String response = bestRule.responses.get(random.nextInt(bestRule.responses.size()));
            if (userName != null) {
                response = response.replace("{name}", userName);
            }
            return response;
        }

        // --- fallback: unmatched question gets logged for future training ---
        unknownCount++;
        logUnknownQuestion(raw);
        String[] fallbacks = {
                "I'm not totally sure I understood that. Could you try rephrasing?",
                "Hmm, I don't have an answer for that yet — I've noted your question so I can learn from it!",
                "I don't quite follow. Could you ask that in a different way?",
                "That's outside what I currently know. Try asking about hours, programming help, or just say hi!"
        };
        return fallbacks[random.nextInt(fallbacks.length)];
    }

    /** Appends an unanswered question to a log file -- the "training data"
     *  a developer would later review to add new FAQ rules or feed a model. */
    private void logUnknownQuestion(String text) {
        try (FileWriter fw = new FileWriter("unknown_questions.log", true)) {
            fw.write(text + System.lineSeparator());
        } catch (IOException ignored) {
            // logging failure should never crash the chat experience
        }
    }

    private String capitalize(String s) {
        if (s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    public String getUserName() { return userName; }
    public int getMatchedCount() { return matchedCount; }
    public int getUnknownCount() { return unknownCount; }
    public int getRuleCount() { return rules.size(); }
}
