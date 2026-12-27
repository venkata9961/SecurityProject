package com.example.SecurityPages;

public class SqlInjectionDemo {

    public static void main(String[] args) {
        String[][] inputs = {
                {"alice", "secret"},               // normal login
                {"admin' --", "anything"},         // comment out the password check
                {"x' OR '1'='1", "x' OR '1'='1"}   // condition that is always true
        };

        for (String[] in : inputs) {
            String username = in[0];
            String password = in[1];

            // VULNERABLE: user input glued into the SQL text
            String unsafe = "SELECT * FROM users WHERE username = '" + username
                    + "' AND password = '" + password + "'";
            System.out.println("UNSAFE : " + unsafe);
        }

        // SAFE: the SQL structure is fixed, values are bound separately
        System.out.println("\nSAFE   : SELECT * FROM users WHERE username = ? AND password = ?");
        System.out.println("         values are bound as data and can never change the query.");
    }
}