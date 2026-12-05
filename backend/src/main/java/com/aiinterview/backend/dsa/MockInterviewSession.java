package com.aiinterview.backend.dsa;

import java.util.List;

import com.aiinterview.backend.dsa.model.InterviewQuestion;

/**
 * One mock interview.
 * - queue:   questions waiting to be asked, in FIFO order
 * - back:    stack of questions already visited, so the user can go back
 * - forward: stack of questions the user stepped back from, so they can go forward again
 */
public class MockInterviewSession {

    private final LinkedQueue<InterviewQuestion> queue = new LinkedQueue<>();
    private final LinkedStack<InterviewQuestion> back = new LinkedStack<>();
    private final LinkedStack<InterviewQuestion> forward = new LinkedStack<>();
    private InterviewQuestion current;
    private final int total;

    public MockInterviewSession(List<InterviewQuestion> questions) {
        for (InterviewQuestion q : questions) {
            queue.enqueue(q);
        }
        this.total = questions.size();
    }

    public boolean hasNext() {
        return !forward.isEmpty() || !queue.isEmpty();
    }

    public boolean canGoBack() {
        return !back.isEmpty();
    }

    /** Moves to the next question: first one we stepped back from, otherwise the front of the queue. */
    public InterviewQuestion next() {
        if (!hasNext()) {
            throw new EmptyStructureException("No more questions in this interview");
        }
        if (current != null) {
            back.push(current);
        }
        current = forward.isEmpty() ? queue.dequeue() : forward.pop();
        return current;
    }

    /** Goes back to the previously visited question. */
    public InterviewQuestion previous() {
        if (!canGoBack()) {
            throw new EmptyStructureException("No previous question");
        }
        forward.push(current);
        current = back.pop();
        return current;
    }

    public InterviewQuestion current() {
        return current;
    }

    public int remaining() {
        return queue.size() + forward.size();
    }

    public int total() {
        return total;
    }

    /** Questions visited before the current one, most recent first. */
    public List<InterviewQuestion> visited() {
        return back.toList();
    }
}
