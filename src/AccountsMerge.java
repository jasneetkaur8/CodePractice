/*
 * Accounts Merge  (LC 721)
 *
 * You are given a list of accounts. accounts[i][0] is a name; the rest of
 * accounts[i] are emails belonging to that account.
 *
 * Two accounts belong to the SAME person if they share at least one email.
 * (This is transitive: A shares with B, B shares with C -> A, B, C are one
 * person.) Two accounts with the same name may still be different people.
 *
 * Merge the accounts. Return each person as [name, emails...] with the
 * emails SORTED. The accounts themselves may be returned in any order.
 *
 * Example:
 *   [["John","johnsmith@mail.com","john_newyork@mail.com"],
 *    ["John","johnsmith@mail.com","john00@mail.com"],
 *    ["Mary","mary@mail.com"],
 *    ["John","johnnybravo@mail.com"]]
 *
 *   -> [["John","john00@mail.com","john_newyork@mail.com","johnsmith@mail.com"],
 *       ["Mary","mary@mail.com"],
 *       ["John","johnnybravo@mail.com"]]
 *
 *   The first two Johns share johnsmith@mail.com -> merged.
 *   The third John shares nothing -> a different person.
 *
 * Constraints:
 *   1 <= accounts.length <= 1000
 *   2 <= accounts[i].length <= 10
 *   1 <= accounts[i][j].length <= 30
 *
 * Interview follow-ups:
 *   - DFS alternative: build a graph (each email linked to the first email
 *       of its account), then each connected component is one person.
 *   - Union-find details: path compression + union by rank/size gives
 *       near O(1) (inverse Ackermann) per operation.
 *   - Union ACCOUNT indexes instead of emails (map email -> first account
 *       that had it) -- fewer nodes.
 *   - Complexity: O(E log E) where E = total emails; the log is the sort.
 *   - Streaming: accounts arrive one at a time -- union-find handles it
 *       naturally; DFS would have to rebuild.
 *   - Same email under two different names? Clarify which name wins.
 *
 * Run:  java src/AccountsMerge.java
 */
import java.util.*;

public class AccountsMerge {

    // ---------------------------------------------------------------------
    // Union-find over emails. Within each account, union every email with
    // the account's first email. Then group emails by their root, sort each
    // group, and put the owner's name in front.
    //
    // Time O(E log E) (dominated by sorting), Space O(E)
    // ---------------------------------------------------------------------
    public static List<List<String>> accountsMerge(List<List<String>> accounts) {
        Map<String, String> parent = new HashMap<>();
        Map<String, String> owner = new HashMap<>();

        for (List<String> account : accounts) {
            String name = account.get(0), first = account.get(1);
            for (int i = 1; i < account.size(); i++) {
                String email = account.get(i);
                parent.putIfAbsent(email, email);
                owner.put(email, name);
                union(parent, first, email);
            }
        }

        Map<String, List<String>> groups = new HashMap<>();
        for (String email : parent.keySet()) {
            groups.computeIfAbsent(find(parent, email), r -> new ArrayList<>()).add(email);
        }

        List<List<String>> result = new ArrayList<>();
        for (Map.Entry<String, List<String>> group : groups.entrySet()) {
            List<String> emails = group.getValue();
            Collections.sort(emails);
            List<String> merged = new ArrayList<>();
            merged.add(owner.get(group.getKey()));
            merged.addAll(emails);
            result.add(merged);
        }
        return result;
    }

    private static String find(Map<String, String> parent, String x) {
        String root = x;
        while (!parent.get(root).equals(root)) root = parent.get(root);
        while (!x.equals(root)) {                     // path compression
            String next = parent.get(x);
            parent.put(x, root);
            x = next;
        }
        return root;
    }

    private static void union(Map<String, String> parent, String a, String b) {
        String ra = find(parent, a), rb = find(parent, b);
        if (!ra.equals(rb)) parent.put(rb, ra);
    }

    // ---------------------------------------------------------------------
    // Test harness: account order doesn't matter, so both sides are sorted
    // before comparing.
    // ---------------------------------------------------------------------
    public static void main(String[] args) {
        Object[][] tests = {
            {
                new String[][]{
                    {"John", "johnsmith@mail.com", "john_newyork@mail.com"},
                    {"John", "johnsmith@mail.com", "john00@mail.com"},
                    {"Mary", "mary@mail.com"},
                    {"John", "johnnybravo@mail.com"}},
                new String[][]{
                    {"John", "john00@mail.com", "john_newyork@mail.com", "johnsmith@mail.com"},
                    {"Mary", "mary@mail.com"},
                    {"John", "johnnybravo@mail.com"}},
            },
            {   // transitive: accounts 1 and 2 share nothing, account 3 links them
                new String[][]{
                    {"Ann", "a@x", "b@x"},
                    {"Ann", "c@x", "d@x"},
                    {"Ann", "b@x", "c@x"}},          // bridges the first two
                new String[][]{
                    {"Ann", "a@x", "b@x", "c@x", "d@x"}},
            },
            {   // same name, no shared emails -> stays separate
                new String[][]{
                    {"Bob", "b1@x"},
                    {"Bob", "b2@x"}},
                new String[][]{
                    {"Bob", "b1@x"},
                    {"Bob", "b2@x"}},
            },
            {   // duplicate email inside one account
                new String[][]{
                    {"Cat", "c@x", "c@x"}},
                new String[][]{
                    {"Cat", "c@x"}},
            },
            {   // the very same account listed twice
                new String[][]{
                    {"Dan", "d@x", "e@x"},
                    {"Dan", "e@x", "d@x"}},
                new String[][]{
                    {"Dan", "d@x", "e@x"}},
            },
            {   // a long chain built in the "wrong" order
                new String[][]{
                    {"Eve", "e4", "e5"},
                    {"Eve", "e1", "e2"},
                    {"Eve", "e3", "e4"},
                    {"Eve", "e2", "e3"}},
                new String[][]{
                    {"Eve", "e1", "e2", "e3", "e4", "e5"}},
            },
        };

        int passed = 0;
        for (Object[] t : tests) {
            String[][] input = (String[][]) t[0];
            String[][] expectedArr = (String[][]) t[1];
            String expected = canonical(toLists(expectedArr));
            String actual;
            try {
                actual = canonical(accountsMerge(toLists(input)));
            } catch (Exception e) {
                actual = "threw " + e;
            }
            boolean ok = expected.equals(actual);
            if (ok) passed++;
            System.out.printf("%s  input=%s%n      expected=%s%n      actual=  %s%n",
                    ok ? "PASS" : "FAIL", Arrays.deepToString(input), expected, actual);
        }
        System.out.printf("%n%d / %d passed%n", passed, tests.length);
    }

    private static List<List<String>> toLists(String[][] arr) {
        List<List<String>> out = new ArrayList<>();
        for (String[] row : arr) out.add(new ArrayList<>(Arrays.asList(row)));
        return out;
    }

    private static String canonical(List<List<String>> accounts) {
        List<String> rows = new ArrayList<>();
        for (List<String> a : accounts) rows.add(a.toString());
        Collections.sort(rows);
        return rows.toString();
    }
}
