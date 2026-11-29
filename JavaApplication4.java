/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package javaapplication4;


import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 *
 * @author A
 */
public class JavaApplication4 {

    public static void main(String[] args) {
        Scanner input=new Scanner(System.in);
        System.out.println("Enter 1 to encrypt \n"
                + "Enter 2 to decrpt with known key \n"
                + "Enter 3 decrypt with unknown key and know key length\n "
        +"Enter 4 decrypt with unknown  key and known plaintext\n"
         +"Enter 5  decrypt with unknown  key (will take a lot of time if the decrypt has no meaning )");
        int choose=input.nextInt();
        String leftover=input.nextLine();
        switch (choose){
            case 1:
                System.out.println("Enter text ");
                String text=input.nextLine().toUpperCase();
                System.out.println("Enter key word");
                String key=input.next().toUpperCase();
                 encrypt(text, key);
                break;
            case 2:
                  System.out.println("Enter cipher ");
                String cipher=input.nextLine().toUpperCase();
                System.out.println("Enter key word");
                String key_case2=input.next().toUpperCase();
                decrypt(cipher,key_case2);
                break;
            case 3:
                System.out.println("Enter cipher  ");
                  String cipher_case3=input.nextLine().toUpperCase();
                  System.out.println("Enter key length (must be in 5letter or less have meaing)");
                  int keylen=input.nextInt();
                  hillclimbing(cipher_case3,keylen);
                  break;
            case 4:
                System.out.println("Enter cipher text ");
                String cipher_case4 = input.nextLine().toUpperCase();
                System.out.println("Enter known plaintext");
                String plaintext = input.nextLine().toUpperCase().replaceAll("[^A-Z]", "").replace('J', 'I');
              
                hillclimbingKnownPlain(cipher_case4, plaintext);
                break;
            case 5:
                System.out.println("Enter cipher ");
                String cipher_case5 = input.nextLine().toUpperCase();
               
                System.out.println("--- Starting Brute Force Hill Climbing on multiple lengths ---");
                for(int i=3; i<=6; i++) {
                    System.out.println("\n>>> Testing Key Length: " + i);
                    hillclimbing(cipher_case5, i);
                }
               break;
                       default:
                           System.out.println("wrong enter  ");
        }
    }
   
 public static void hillclimbingKnownPlain(String cipher, String knownPlain) {
     Random random=new Random();
        System.out.println("Starting Known Plaintext Attack (Searching for key length automatically)...");

      
        String target = knownPlain.toUpperCase().replaceAll("[^A-Z]", "").replace("J", "I");//delelet all space or sympols 

        // Try Key Lengths 3, 4, and 5
        for (int len = 3; len <= 5; len++) {
            System.out.println("\n>>> Testing Key Length: " + len);

            String currentKey = generateRandomKeyword(len);
            
            // Initial Check
            String currentDec = decryptForScore(cipher, currentKey);
            double maxScore = scoreAgainstKnown(currentDec, target);
            double currentScore = maxScore;
            String bestKeyForLen = currentKey;

            int iterations = 100000; 
            double temperature = 1000.0;

            for (int i = 0; i < iterations; i++) {
                // swap and replace
                String newKey = mutateKeyword(currentKey);
                String newDec = decryptForScore(cipher, newKey);
                double newScore = scoreAgainstKnown(newDec, target);

                // condition is better replace 
                if (newScore >= currentScore) {
                    currentKey = newKey;
                    currentScore = newScore;
                    
                    if (currentScore > maxScore) {
                        maxScore = currentScore;
                        bestKeyForLen = currentKey;
                        
                        System.out.println("New Best Match! Key: " + bestKeyForLen + 
                                           " | Matches: " + (int)maxScore + "/" + target.length());

                        
                        if (maxScore >= 4) {
                            String perfectKey = checkAllPermutations(cipher, target, bestKeyForLen);
                            if (perfectKey != null) {
                                System.out.println("\n!!! Perfect Match Found via Permutation !!!");
                                System.out.println("Key: " + perfectKey);
                                System.out.println("Decrypted: " + decryptForScore(cipher, perfectKey));
                                return; // STOP EVERYTHING
                            }
                        }// inner if 
                    }//block inner if
                } //block if
                // scoring annuling 
                else {
                     double probability = Math.exp((newScore - currentScore) / temperature);
                     if (random.nextDouble() < probability) {
                        currentKey = newKey;
                        currentScore = newScore;
                     }
                }
                
              
                if (i % 1000 == 0) temperature *= 0.99;
            }//block inner for
        }//block 
    }

    
    public static String checkAllPermutations(String cipher, String target, String key) {
        List<String> perms = new ArrayList<>();
        permuteHelper("", key, perms); 
        
        for (String p : perms) {
            String dec = decryptForScore(cipher, p);
           // short for and check 
            if (dec.equals(target)) {
                return p; 
            }
        }
        return null;
    }

    
    public static void permuteHelper(String prefix, String str, List<String> perms) {
        int n = str.length();
        if (n == 0) perms.add(prefix);
        else {
            for (int i = 0; i < n; i++)
                permuteHelper(prefix + str.charAt(i), str.substring(0, i) + str.substring(i + 1, n), perms);
        }
    }

public static double scoreAgainstKnown(String decrypted, String known) {
    int matches = 0;
    int len = Math.min(decrypted.length(), known.length());
    for (int i = 0; i < len; i++) {
        if (decrypted.charAt(i) == known.charAt(i)) matches++;
    }
    return matches; // return number of matching characters
}

   public static void hillclimbing(String cipher, int keylen) {
        Random random=new Random();
        // random key  
        String currentKeyword = generateRandomKeyword(keylen);
        String bestKeyword = currentKeyword;
        
      
        String currentDec = decryptForScore(cipher, currentKeyword);
        double maxScore = scoreText(currentDec);
        double currentScore = maxScore;

        System.out.println("Analyzing... (Running 100,000,000 iterations for length " + keylen + ")");

        long iterations = 100000000; // iteration 
        double temperature = 1000.0;

        for (long i = 0; i < iterations; i++) {
           
            String newKeyword = mutateKeyword(currentKeyword);
            
            
            String newDecryption = decryptForScore(cipher, newKeyword);
            double newScore = scoreText(newDecryption);

         
            if (newScore > currentScore) {
                currentScore = newScore;
                currentKeyword = newKeyword;
                
                
                if(currentScore > maxScore){
                     maxScore = currentScore;
                     bestKeyword = currentKeyword;
                     
                    
                     // If the score is decent (we found  words), try shuffling the key
                   
                     if (maxScore > 300) { 
                         String bestPerm = tryPermutationsForEnglish(cipher, bestKeyword);
                         double permScore = scoreText(decryptForScore(cipher, bestPerm));
                         
                         if (permScore > maxScore) {
                             maxScore = permScore;
                             bestKeyword = bestPerm;
                             System.out.println("!!! Permutation Found Better Key !!!");
                         }
                     }

                     // Print progress
                     if (maxScore > 100) {
                        String preview = decryptForScore(cipher, bestKeyword);
                        preview = preview.length() > 40 ? preview.substring(0, 40) : preview;
                        System.out.println("Gen " + i + " | Key: " + bestKeyword + " | Score: " + (int) maxScore + " | Result: " + preview);
                     }
                     
                     // If score is HUGE (found UNIVERSITY or similar), stop.
                     if (maxScore > 5000) break;
                }// inner if
            }//outer if  
            // 6. Simulated Annealing
            else {
                double probability = Math.exp((newScore - currentScore) / temperature);
                if (random.nextDouble() < probability) {
                    currentKeyword = newKeyword;
                    currentScore = newScore;
                }
            }
          
            if (i % 10000 == 0) temperature *= 0.999;
        }// block for 

        System.out.println("\n=== RESULT FOR LENGTH " + keylen + " ===");
        System.out.println("Best Key Found : " + bestKeyword);
        decrypt(cipher, bestKeyword); // Print final output nicely
    }

   
    public static String tryPermutationsForEnglish(String cipher, String key) {
        List<String> perms = new ArrayList<>();
        generatePermutations("", key, perms);
        
        String bestPerm = key;
        double bestScore = -1;

        for (String p : perms) {
            String dec = decryptForScore(cipher, p);
            double score = scoreText(dec);
            if (score > bestScore) {
                bestScore = score;
                bestPerm = p;
            }
        }
        return bestPerm;
    }





   

  
   

public static void generatePermutations(String prefix, String str, List<String> perms) {
    int n = str.length();
    if (n == 0) {
        perms.add(prefix);
    } else {
        for (int i = 0; i < n; i++) {
            generatePermutations(prefix + str.charAt(i), str.substring(0, i) + str.substring(i + 1, n), perms);
        }
    }
}

   // scor method 
public static double scoreText(String text) {
        double score = 0;
        for (String word : words) {
            String w = word.toUpperCase();
            if (text.contains(w)) {
                // Power of 3: Finds "UNIVERSITY" (1000pts) vs "IS" (8pts)
                // This ensures we don't get stuck on small words
                score += Math.pow(w.length(), 3) * 10; 
                
                if (text.equals(w)) score += 10000; 
            }
        }
        return score;
    }
    
    
    public static String mutateKeyword(String key) {
        char[] chars = key.toCharArray();
        Random rand = new Random();
        
     
        if (rand.nextBoolean() && chars.length > 1) {
            // Swap
            int a = rand.nextInt(chars.length);
            int b = rand.nextInt(chars.length);
            char temp = chars[a];
            chars[a] = chars[b];
            chars[b] = temp;
        } else {
          
            int index = rand.nextInt(chars.length);
            chars[index] = (char)('A' + rand.nextInt(26));
        }
        return new String(chars);
    }
  
    
  
    public static String generateRandomKeyword(int length) {
        Random rand = new Random();
        StringBuilder sb = new StringBuilder();
        for(int i=0; i<length; i++) {
            char c = (char)('A' + rand.nextInt(26));
            sb.append(c);
        }
        return sb.toString();
    }
    
    
    public static String decryptForScore(String cipher, String key) {
        char[][] grid = generateGrid(key); // Generates grid from Keyword
        String plain = "";
        String text = cipher.toUpperCase().replaceAll("[^A-Z]", "");

        for (int i = 0; i < text.length(); i += 2) {
            if (i + 1 >= text.length()) break;
            char c1 = text.charAt(i);
            char c2 = text.charAt(i + 1);
            int r1 = 0, c1pos = 0, r2 = 0, c2pos = 0;

            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    if (grid[r][c] == c1) { r1 = r; c1pos = c; }
                    if (grid[r][c] == c2) { r2 = r; c2pos = c; }
                }
            }
            if (r1 == r2) { 
                plain += grid[r1][(c1pos + 4) % 5];
                plain += grid[r2][(c2pos + 4) % 5];
            } else if (c1pos == c2pos) { 
                plain += grid[(r1 + 4) % 5][c1pos];
                plain += grid[(r2 + 4) % 5][c2pos];
            } else { 
                plain += grid[r1][c2pos];
                plain += grid[r2][c1pos];
            }
        }//outer for
        return plain;
    }
    
  
    public  static char[][] generateGrid(String key) {
        char[][] grid = new char[5][5];
        String alpha = "ABCDEFGHIKLMNOPQRSTUVWXYZ";
        String uniqueKey = "";
        key = key.toUpperCase().replace("J", "I").replaceAll("[^A-Z]", "");

        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (!uniqueKey.contains(String.valueOf(c))) uniqueKey += c;
        }
        for (int i = 0; i < alpha.length(); i++) {
            char c = alpha.charAt(i);
            if (!uniqueKey.contains(String.valueOf(c))) uniqueKey += c;
        }
        int index = 0;
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                grid[r][c] = uniqueKey.charAt(index++);
            }
        }
        return grid;
    }

   
   
   public static void encrypt(String text,String key){
       char[][] grid = generateGrid(key); 
        String plain = "";

       
        text = text.toUpperCase().replace("J", "I").replaceAll("[^A-Z]", "");

        // this for dublicate letter 
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            sb.append(c);
           // thid for if 2 letter the same add x 
            if (i < text.length() - 1 && sb.length() % 2 != 0 && text.charAt(i + 1) == c) {
                sb.append('X');
            }
        }
        if (sb.length() % 2 != 0) sb.append('X'); // Padding for odd length
        text = sb.toString();

        // Loop through pairs
        for (int i = 0; i < text.length(); i += 2) {
            char c1 = text.charAt(i);
            char c2 = text.charAt(i + 1);
            int r1 = 0, c1pos = 0, r2 = 0, c2pos = 0;

            // Find positions 
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    if (grid[r][c] == c1) {
                        r1 = r;
                        c1pos = c; }
                    
                    if (grid[r][c] == c2) {
                        r2 = r;
                        c2pos = c; }
                }
            }

            // playfair now  
            if (r1 == r2) { // Same Row
                plain += grid[r1][(c1pos + 1) % 5];
                plain += grid[r2][(c2pos + 1) % 5];
            } else if (c1pos == c2pos) { // Same Column
                plain += grid[(r1 + 1) % 5][c1pos];
                plain += grid[(r2 + 1) % 5][c2pos];
            } else { // Rectangle
                plain += grid[r1][c2pos];
                plain += grid[r2][c1pos];
            }
        }
        System.out.println("Encrypted Text: " + plain);
   }
     public static void decrypt(String cipher,String key){
       char[][] grid = generateGrid(key);
        String plain = "";
        
      
        String text = cipher.toUpperCase().replaceAll("[^A-Z]", "");

        for (int i = 0; i < text.length(); i += 2) {
            if (i + 1 >= text.length()) break; 
            char c1 = text.charAt(i);
            char c2 = text.charAt(i + 1);
            int r1 = 0, c1pos = 0, r2 = 0, c2pos = 0;

            // Find positions 
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    if (grid[r][c] == c1) { r1 = r;
                    c1pos = c; }
                    if (grid[r][c] == c2) { r2 = r;
                    c2pos = c; }
                }
            }

            //playfair reverse
            if (r1 == r2) { // Same Row
                plain += grid[r1][(c1pos + 4) % 5]; // +4 is like -1
                plain += grid[r2][(c2pos + 4) % 5];
            } else if (c1pos == c2pos) { // Same Column
                plain += grid[(r1 + 4) % 5][c1pos];
                plain += grid[(r2 + 4) % 5][c2pos];
            } else { // Rectangle
                plain += grid[r1][c2pos];
                plain += grid[r2][c1pos];
            }
        }
        System.out.println("Decrypted Text: " + plain);
   }
    
   
    

  
   static  String words[] = {
  
  "the", "of", "and", "a", "to", "in", "is", "you", "that", "it", 
  "he", "was", "for", "on", "are", "as", "with", "his", "they", "I", 
  "at", "be", "this", "have", "from", "or", "one", "had", "by", "word", 
  "but", "not", "what", "all", "were", "we", "when", "your", "can", "said", 
  "there", "use", "an", "each", "which", "she", "do", "how", "their", "if", 
  "will", "up", "other", "about", "out", "many", "then", "them", "these", "so", 
  "some", "her", "would", "make", "like", "him", "into", "time", "has", "look", 
  "two", "more", "write", "go", "see", "number", "no", "way", "could", "people", 
  "my", "than", "first", "water", "been", "call", "who", "oil", "its", "now", 
  "find", "am", "pm", "long", "down", "day", "did", "get", "come", "made", "may", "part","university","at","MAJED","ESSAM","MOHAMMED",

 
  "over", "new", "sound", "take", "only", "little", "work", "know", "place", "year", 
  "live", "me", "back", "give", "most", "very", "after", "thing", "our", "just", 
  "name", "good", "sentence", "man", "think", "say", "great", "where", "help", "through", 
  "much", "before", "line", "right", "too", "mean", "old", "any", "same", "tell", 
  "boy", "follow", "came", "want", "show", "also", "around", "farm", "three", "small", 
  "set", "put", "end", "does", "another", "well", "large", "must", "big", "even", 
  "such", "because", "turn", "here", "why", "ask", "went", "men", "read", "need", 
  "land", "different", "home", "us", "move", "try", "kind", "hand", "picture", "again", 
  "change", "off", "play", "spell", "air", "away", "animal", "house", "point", "page", 
  "letter", "mother", "answer", "found", "study", "still", "learn", "should", "world", "high",

  
  "every", "near", "add", "food", "between", "own", "below", "country", "plant", "last", 
  "school", "father", "keep", "tree", "never", "start", "city", "earth", "eyes", "light", 
  "thought", "head", "under", "story", "saw", "left", "don't", "few", "while", "along", 
  "might", "close", "something", "seem", "next", "hard", "open", "example", "begin", "life", 
  "always", "those", "both", "paper", "together", "got", "group", "often", "run", "important", 
  "until", "children", "side", "feet", "car", "mile", "night", "walk", "white", "sea", 
  "began", "grow", "took", "river", "four", "carry", "state", "once", "book", "hear", 
  "stop", "without", "second", "late", "miss", "idea", "enough", "eat", "face", "watch", 
  "far", "indian", "real", "almost", "let", "above", "girl", "sometimes", "mountains", "cut", 
  "young", "talk", "soon", "list", "song", "being", "leave", "family", "it’s","earth","war",

 
  "done", "English", "road", "half", "ten", "fly", "gave", "box", "finally", "wait", 
  "correct", "oh", "quickly", "person", "became", "shown", "minutes", "strong", "verb", "stars", 
  "front", "feel", "fact", "inches", "street", "decided", "contain", "course", "surface", "produce", 
  "building", "ocean", "class", "note", "nothing", "rest", "carefully", "scientists", "inside", "wheels", 
  "stay", "green", "known", "island", "week", "less", "machine", "base", "ago", "stood", "plane", 
  "system", "behind", "ran", "round", "boat", "game", "force", "brought", "understand", "warm", "common", 
  "bring", "explain", "dry", "though", "language", "shape", "deep", "thousands", "yes", "clear", 
  "equation", "yet", "government", "filled", "heat", "full", "hot", "check", "object", "am", 
  "rule", "among", "noun", "power", "cannot", "able", "six", "size", "dark", "ball", "material", 
  "special", "heavy", "fine", "pair", "circle", "include", "built",

  
  "body", "music", "color", "stand", "sun", "questions", "fish", "area", "mark", "dog", 
  "horse", "birds", "problem", "complete", "room", "knew", "since", "ever", "piece", "told", 
  "usually", "didn't", "friends", "easy", "heard", "order", "red", "door", "sure", "become", 
  "top", "ship", "across", "today", "during", "short", "better", "best", "however", "low", 
  "hours", "black", "products", "happened", "whole", "measure", "remember", "early", "waves", 
  "reached", "listen", "wind", "rock", "space", "covered", "fast", "several", "hold", "himself", 
  "toward", "five", "step", "morning", "passed", "vowel", "true", "hundred", "against", "pattern", 
  "numeral", "table", "north", "slowly", "money", "map", "farm", "pull", "draw", "voice", 
  "seen", "cold", "cried", "plan", "notice", "south", "sing", "war", "ground", "fall", 
  "king", "town", "I’ll", "unit", "figure", "certain", "field", "travel", "wood", "fire", "upon"};


}
    

