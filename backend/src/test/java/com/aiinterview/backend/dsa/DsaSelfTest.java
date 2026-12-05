package com.aiinterview.backend.dsa;

import java.util.List;

import com.aiinterview.backend.dsa.model.DescriptiveQuestion;
import com.aiinterview.backend.dsa.model.InterviewQuestion;
import com.aiinterview.backend.dsa.model.McqQuestion;

/**
 * Plain Java test (no framework needed).
 * Run: java -cp target/test-classes;target/classes com.aiinterview.backend.dsa.DsaSelfTest
 */
public class DsaSelfTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    private static boolean throwsEmpty(Runnable r) {
        try {
            r.run();
            return false;
        } catch (EmptyStructureException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        testStack();
        testQueue();
        testPolymorphicDrain();
        testBst();
        testQuestionIndex();
        testMockInterview();
        System.out.println();
        System.out.println("Passed: " + passed + "  Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    static void testStack() {
        LinkedStack<Integer> s = new LinkedStack<>();
        check("stack starts empty", s.isEmpty() && s.size() == 0);
        s.push(1);
        s.push(2);
        s.push(3);
        check("stack push x3 -> size 3", s.size() == 3);
        check("stack peek returns top (3) without removing", s.peek() == 3 && s.size() == 3);
        check("stack pop returns 3 (LIFO)", s.pop() == 3);
        check("stack pop returns 2", s.pop() == 2);
        check("stack size is 1 after two pops", s.size() == 1);
        check("stack pop returns 1", s.pop() == 1);
        check("stack pop on empty throws", throwsEmpty(s::pop));
        check("stack peek on empty throws", throwsEmpty(s::peek));
    }

    static void testQueue() {
        LinkedQueue<String> q = new LinkedQueue<>();
        check("queue starts empty", q.isEmpty());
        q.enqueue("a");
        q.enqueue("b");
        q.enqueue("c");
        check("queue enqueue x3 -> size 3", q.size() == 3);
        check("queue peek returns front (a)", q.peek().equals("a") && q.size() == 3);
        check("queue dequeue returns a (FIFO)", q.dequeue().equals("a"));
        check("queue dequeue returns b", q.dequeue().equals("b"));
        q.enqueue("d");
        check("queue enqueue after dequeues keeps order", q.toList().equals(List.of("c", "d")));
        check("queue dequeue returns c", q.dequeue().equals("c"));
        check("queue dequeue returns d", q.dequeue().equals("d"));
        check("queue empty again", q.isEmpty());
        check("queue dequeue on empty throws", throwsEmpty(q::dequeue));
        q.enqueue("x");
        check("queue reusable after becoming empty (tail reset)", q.dequeue().equals("x"));
    }

    static <T> String drain(LinearStructure<T> structure) {
        StringBuilder sb = new StringBuilder();
        while (!structure.isEmpty()) {
            sb.append(structure.remove());
        }
        return sb.toString();
    }

    static void testPolymorphicDrain() {
        LinearStructure<String> stack = new LinkedStack<>();
        LinearStructure<String> queue = new LinkedQueue<>();
        for (String s : List.of("1", "2", "3")) {
            stack.add(s);
            queue.add(s);
        }
        check("polymorphism: same method drains stack as 321", drain(stack).equals("321"));
        check("polymorphism: same method drains queue as 123", drain(queue).equals("123"));
    }

    static void testBst() {
        BinarySearchTree<Integer, Integer> t = new BinarySearchTree<>();
        check("bst starts empty, height 0", t.isEmpty() && t.height() == 0);
        int[] keys = {50, 30, 70, 20, 40, 60, 80};
        boolean allNew = true;
        for (int k : keys) {
            allNew &= t.insert(k, k);
        }
        check("bst insert 7 keys -> size 7", allNew && t.size() == 7);
        check("bst duplicate key replaces, size unchanged", !t.insert(50, 50) && t.size() == 7);
        check("bst height is 3", t.height() == 3);
        check("bst search finds 60", t.search(60).orElse(-1) == 60);
        check("bst search misses 65", t.search(65).isEmpty());
        check("bst contains 20 / not 99", t.contains(20) && !t.contains(99));
        check("bst min=20 max=80", t.min().get() == 20 && t.max().get() == 80);
        check("bst in-order sorted", t.inOrder().equals(List.of(20, 30, 40, 50, 60, 70, 80)));
        check("bst pre-order", t.preOrder().equals(List.of(50, 30, 20, 40, 70, 60, 80)));
        check("bst post-order", t.postOrder().equals(List.of(20, 40, 30, 60, 80, 70, 50)));
        check("bst level-order", t.levelOrder().equals(List.of(50, 30, 70, 20, 40, 60, 80)));
        check("bst range 35..65", t.rangeSearch(35, 65).equals(List.of(40, 50, 60)));
        check("bst delete leaf 20", t.delete(20) && !t.contains(20) && t.size() == 6);
        check("bst delete node with one child 30", t.delete(30) && t.inOrder().equals(List.of(40, 50, 60, 70, 80)));
        check("bst delete node with two children (root 50)", t.delete(50) && t.inOrder().equals(List.of(40, 60, 70, 80)));
        check("bst delete missing key returns false", !t.delete(999));
        t.clear();
        check("bst clear", t.isEmpty() && t.inOrder().isEmpty());
    }

    private static List<InterviewQuestion> sampleQuestions() {
        return List.of(
                new McqQuestion(1, "Which principle does a stack follow?", "Beginner", List.of("LIFO", "FIFO")),
                new DescriptiveQuestion(2, "Explain how a queue works.", "Beginner"),
                new McqQuestion(3, "What is the time complexity of binary search?", "Beginner", List.of("O(n)", "O(log n)")),
                new DescriptiveQuestion(4, "Explain how merge sort works.", "Intermediate"),
                new McqQuestion(5, "Which collection stores key-value pairs?", "Beginner", List.of("HashMap", "ArrayList")));
    }

    static void testQuestionIndex() {
        QuestionIndex index = new QuestionIndex();
        for (InterviewQuestion q : sampleQuestions()) {
            index.add(q);
        }
        check("index holds 5 questions", index.size() == 5);
        List<InterviewQuestion> sorted = index.allSorted();
        boolean alphabetical = true;
        for (int i = 1; i < sorted.size(); i++) {
            alphabetical &= sorted.get(i - 1).getText().compareToIgnoreCase(sorted.get(i).getText()) <= 0;
        }
        check("index in-order is alphabetical", alphabetical);
        check("prefix 'explain' finds 2", index.searchByPrefix("explain").size() == 2);
        check("prefix is case-insensitive", index.searchByPrefix("WHICH").size() == 2);
        check("prefix with no match is empty", index.searchByPrefix("zzz").isEmpty());
        check("keyword 'binary' finds question 3", index.searchByKeyword("binary").size() == 1);
        check("keyword 'lifo' finds the MCQ via its options (polymorphic matches)",
                index.searchByKeyword("lifo").size() == 1 && index.searchByKeyword("lifo").get(0).getId() == 1);
        check("remove question 2", index.remove(sampleQuestions().get(1)) && index.size() == 4);
        boolean polymorphic = true;
        for (InterviewQuestion q : sampleQuestions()) {
            polymorphic &= q.describe().contains(q.getType());
        }
        check("polymorphism: describe() differs per subclass", polymorphic);
    }

    static void testMockInterview() {
        MockInterviewSession s = new MockInterviewSession(sampleQuestions());
        check("session total 5, remaining 5", s.total() == 5 && s.remaining() == 5);
        check("cannot go back at start", !s.canGoBack() && throwsEmpty(s::previous));
        check("next gives Q1 (FIFO)", s.next().getId() == 1);
        check("next gives Q2", s.next().getId() == 2);
        check("next gives Q3", s.next().getId() == 3);
        check("remaining is 2", s.remaining() == 2);
        check("visited stack holds Q2 then Q1", s.visited().get(0).getId() == 2 && s.visited().get(1).getId() == 1);
        check("previous goes back to Q2 (stack pop)", s.previous().getId() == 2);
        check("previous again goes to Q1", s.previous().getId() == 1);
        check("next after going back returns Q2 (not skipped)", s.next().getId() == 2);
        check("next returns Q3 again", s.next().getId() == 3);
        check("next continues with Q4 from the queue", s.next().getId() == 4);
        check("next gives Q5", s.next().getId() == 5);
        check("no more questions", !s.hasNext() && throwsEmpty(s::next));
        check("current is Q5", s.current().getId() == 5);
    }
}
